package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 *
 * <p>Доод хэсэгт test-design.md-ийн төлөвлөгөөний (T1-T24) спецификацид
 * суурилсан EP/BVA тестүүд нэмэгдсэн.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    // ---------------------------------------------------------------
    // Эхлэлийн 8 тест (регресс) — өөрчлөхгүй
    // ---------------------------------------------------------------

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------------------------------------------------------------
    // Спецификацид суурилсан BVA тестүүд (test-design.md, T1-T24)
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "T2-T9: basePrice({0}) = {1}")
    @DisplayName("basePrice: ангийн зааг бүрийн хоёр тал (BVA)")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "T1, T10: basePrice({0}) exception")
    @DisplayName("basePrice: хүчингүй насны зааг (-1, 121)")
    @ValueSource(ints = {-1, 121, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "T11, T12: finalPrice(30, false, {0}) exception")
    @DisplayName("finalPrice: groupSize < 1 бол exception")
    @ValueSource(ints = {0, -5})
    void finalPriceRejectsInvalidGroupSize(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("T24: finalPrice хүчингүй насанд basePrice-ийн exception дамжина")
    void finalPriceRejectsInvalidAge() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(121, false, 1));
    }

    @ParameterizedTest(name = "T13-T15: finalPrice(30, false, {0}) = {1}")
    @DisplayName("finalPrice: бүлгийн хөнгөлөлтийн зааг 9/10")
    @CsvSource({
        "1, 10000",
        "9, 10000",
        "10, 8500"
    })
    void groupDiscountAtBoundary(int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, false, groupSize));
    }

    @ParameterizedTest(name = "T16-T19: finalPrice({0}, true, 1) = {1}")
    @DisplayName("finalPrice: амралтын өдрийн нэмэгдэл яг 20%")
    @CsvSource({
        "30, 12000",
        "12, 6000",
        "70, 4800",
        "3, 0"
    })
    void weekendSurchargeIsTwentyPercent(int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 1));
    }

    @ParameterizedTest(name = "T20-T23: finalPrice({0}, {1}, {2}) = {3}")
    @DisplayName("finalPrice: нэмэгдэл ба хөнгөлөлтийн хослол, насны заагтай")
    @CsvSource({
        "30, true, 10, 10200",
        "70, true, 10, 4080",
        "6, false, 10, 4250",
        "65, false, 1, 4000"
    })
    void combinedSurchargeAndDiscount(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    // ---------------------------------------------------------------
    // PR #2: property-based шинжүүд (нэмэлт даалгавар б).
    // Хүчинтэй бүх нас (0-120) x weekend x groupSize (1-20)-ийг бүрэн гүйлгэнэ.
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Шинж: эцсийн үнэ хэзээ ч сөрөг биш")
    void finalPriceIsNeverNegative() {
        for (int age = 0; age <= 120; age++) {
            for (int group = 1; group <= 20; group++) {
                assertTrue(tp.finalPrice(age, false, group) >= 0, "age=" + age + ", group=" + group);
                assertTrue(tp.finalPrice(age, true, group) >= 0, "age=" + age + ", group=" + group);
            }
        }
    }

    @Test
    @DisplayName("Шинж: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш")
    void groupPriceNeverExceedsSinglePrice() {
        for (int age = 0; age <= 120; age++) {
            for (int group = 10; group <= 20; group++) {
                assertTrue(tp.finalPrice(age, false, group) <= tp.finalPrice(age, false, 1), "age=" + age);
                assertTrue(tp.finalPrice(age, true, group) <= tp.finalPrice(age, true, 1), "age=" + age);
            }
        }
    }

    @Test
    @DisplayName("Шинж: эцсийн үнэ спецификацийн томьёотой бүх оролт дээр таарна")
    void finalPriceMatchesSpecFormulaForAllValidInputs() {
        for (int age = 0; age <= 120; age++) {
            int base = tp.basePrice(age);
            for (int group = 1; group <= 20; group++) {
                int weekday = group >= 10 ? base * 85 / 100 : base;
                int weekendBase = base * 120 / 100;
                int weekend = group >= 10 ? weekendBase * 85 / 100 : weekendBase;
                assertEquals(weekday, tp.finalPrice(age, false, group), "age=" + age + ", group=" + group);
                assertEquals(weekend, tp.finalPrice(age, true, group), "age=" + age + ", group=" + group);
            }
        }
    }
}
