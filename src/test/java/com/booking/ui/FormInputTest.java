package com.booking.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FormInputTest {
    @Test void integersRejectMissingFractionsAndOverflow() {
        assertEquals(12, FormInput.integer(" 12 ", "Guests"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.integer("", "Guests"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.integer("1.5", "Guests"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.integer("999999999999", "Guests"));
    }
    @Test void identifiersDoNotLoseLongPrecision() {
        assertEquals(Long.MAX_VALUE, FormInput.identifier("9223372036854775807", "ID"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.identifier("1e3", "ID"));
    }
    @Test void dimensionsRejectNonFiniteValues() {
        assertEquals(12.5, FormInput.number("12.5", "Area"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.number("NaN", "Area"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.number("Infinity", "Area"));
    }
    @Test void moneyPreservesDecimalPrecisionAndRejectsCommaInput() {
        assertEquals(new BigDecimal("12.35"), FormInput.money("12.35", "EUR price"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.money("12,35", "EUR price"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.money("", "EUR price"));
    }
    @Test void datesRejectInvalidDraftInsteadOfUsingAnOldPickerValue() {
        assertEquals(LocalDate.of(2027, 6, 1), FormInput.date("2027-06-01", "Arrival"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.date("2027-02-30", "Arrival"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.date("01/06/2027", "Arrival"));
        assertThrows(IllegalArgumentException.class, () -> FormInput.date("", "Arrival"));
    }
    @Test void optionalFacilitySegmentsUseDomainWhitespaceRules() {
        var values = FormInput.facilityNames("\u00a0; ;\u202f;\u2003Pool\u00a0; Water point ;;");
        assertEquals(2, values.size()); assertEquals("Pool", values.get(0)); assertEquals("Water point", values.get(1));
        assertTrue(FormInput.facilityNames(null).isEmpty()); assertTrue(FormInput.facilityNames("\u00a0").isEmpty());
    }

}
