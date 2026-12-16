# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

- **Овог нэр:** А.Төгөлдөр
- **Оюутны код:** B242270001
- **Сургууль:** ШУТИС, Software Engineering

Орчин (`results/versions.txt`):

```text
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

Кино театрын тасалбарын үнийн логик (TicketPricing): спецификаци нь Javadoc-д бичигдсэн,
гэхдээ хэрэгжүүлэлтэд хэд хэдэн алдаа нуугдсан байсан.

## Урсгал

1. **Тест дизайн.** [`test-design.md`](test-design.md)-д EP/BVA хүснэгт бөглөсөн (тестээс ӨМНӨ commit хийсэн)
2. **Репо + CI.** Branch protection тохируулсан ([`results/direct-push-rejected.txt`](results/direct-push-rejected.txt)), гурван хаалгатай `mvn -B verify`
3. **PR #1.** Спецификациас тест бичсэн → улаан → алдааг баримтжуулж зассан → ногоон
4. **PR #2.** PIT mutation score хэмжиж сайжруулсан
5. **Review.** [`review-checklist.md`](review-checklist.md)-ээр хийсэн

## Эхлэлийн байдал (Алхам 1)

| Хэмжүүр | Утга | Нотолгоо |
|---------|------|----------|
| Тест | 8 ажилласан, 0 унасан | `results/mvn-verify-start.txt` |
| Мөрийн хамралт | 18/18 (LINE_MISSED = 0), салаа 15/16 | `results/jacoco-start.csv` |
| Mutation score | Generated 31 mutations Killed 23 (74%) | `results/pit-start.txt` |

100% мөрийн хамралттай, бүх тест ногоон байсан ч код алдаатай байсан.

## PR #1: Тестүүд алдааг илчилсэн нь

`test-design.md`-ийн төлөвлөгөөний (T1–T24) дагуу 26 шинэ тест нэмсэн. Эдгээр нь `@ParameterizedTest`,
`@CsvSource` ба `@ValueSource` ашигласан. Эхлэлийн 8 тестийг регресс болгон хэвээр үлдээсэн.
Нийт 34 тестээс 9 нь унасан (`results/mvn-test-red.txt`): `Tests run: 34, Failures: 9`.

### Алдааны хүснэгт

| Алдаа № | Мөр/код (засварын өмнө) | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл |
|---------|-------------------------|----------------------|---------------------------------------------|-------|
| 1 | `TicketPricing.java:36` — `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries[3]` (age=6): `expected: <5000> but was: <0>`; `combinedSurchargeAndDiscount[3]` (6, false, 10): `expected: <4250> but was: <0>` | Зааг (off-by-one, 5/6) |
| 2 | `TicketPricing.java:42` — `if (age > 65)` | 65-120 нас (ахмад) 4000 | `basePriceAtBoundaries[7]` (age=65): `expected: <4000> but was: <10000>`; `combinedSurchargeAndDiscount[4]` (65, false, 1): `expected: <4000> but was: <10000>` | Зааг (`>` ба `>=` андуурсан, 64/65) |
| 3 | `TicketPricing.java:55` — `price = price + price / 20` | weekend үнэн бол суурь үнэ дээр **20%** нэмэгдэл | `weekendSurchargeIsTwentyPercent[1]` (30): `expected: <12000> but was: <10500>`; `[2]` (12): `expected: <6000> but was: <5250>`; `[3]` (70): `expected: <4800> but was: <4200>`; `combinedSurchargeAndDiscount[1]`: `expected: <10200> but was: <8925>`; `[2]`: `expected: <4080> but was: <3570>` | Тогтмол (`/20` = 5%, `/5` = 20% байх ёстой) |

Унасан тест 9 боловч алдаа 3. Нэг алдаа хэд хэдэн тестийг унагааж болно:
алдаа #1 нь 2 тест, алдаа #2 нь 2 тест, алдаа #3 нь 5 тестийг унагаасан.

### Засвар

Алдаа бүрийг зөвхөн `src/main`-ийг өөрчилсөн тусдаа commit-оор зассан:

- `fix: bug #1 toddler range ends at age 5, not 6`: `age <= 6` → `age <= 5`
- `fix: bug #2 senior price starts at age 65, not 66`: `age > 65` → `age >= 65`
- `fix: bug #3 weekend surcharge must be 20%`: `price / 20` → `price / 5`

Засварын дараах үр дүн (`results/mvn-verify-fixed.txt`): `Tests run: 34, Failures: 0`,
Checkstyle 0 зөрчил, `All coverage checks have been met.`, `BUILD SUCCESS`.

## Командууд

```bash
mvn verify                                     # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html
```
