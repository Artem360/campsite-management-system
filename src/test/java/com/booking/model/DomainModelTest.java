package com.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DomainModelTest {
    @Test
    void hierarchyUsesCustomListsAndSharedReferences() {
        CampsiteSystem system = new CampsiteSystem();
        Campsite campsite = campsite(3);
        CampingArea area = new CampingArea("A1", "Quiet area");
        Plot plot = pitch();
        Guest guest = guest();
        system.registerCampsite(campsite);
        system.registerGuest(guest);
        system.registerArea(campsite, area);
        system.registerPlot(campsite, area, plot);
        Booking booking = booking(guest, plot);
        system.registerBooking(booking, LocalDate.of(2027, 6, 1));
        assertSame(campsite, system.getCampsites().get(0));
        assertSame(area, campsite.getAreas().get(0));
        assertSame(plot, area.getPlots().get(0));
        assertSame(booking, guest.getBookingHistory().get(0));
        assertSame(booking, plot.getBookings().get(0));
        assertSame(guest, booking.getGuest());
        assertSame(plot, booking.getPlot());
    }

    @Test
    void blankRequiredTextIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Facility("  "));
        assertThrows(IllegalArgumentException.class, () -> new CampingArea("", "Area"));
        assertThrows(IllegalArgumentException.class,
                () -> new Campsite(1, " ", "Address", 3, "Contact"));
    }

    @Test
    void requiredTextIsTrimmed() {
        assertEquals("Pool", new Facility(" Pool ").getName());
        assertEquals("A1", new CampingArea(" A1 ", "Quiet").getId());
    }

    @Test
    void campsiteRejectsStarsOutsideZeroToFive() {
        assertThrows(IllegalArgumentException.class, () -> campsite(-1));
        assertThrows(IllegalArgumentException.class, () -> campsite(6));
        assertEquals(0, campsite(0).getStars());
        assertEquals(5, campsite(5).getStars());
    }

    @Test
    void numericIdentifiersMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> new Campsite(0, "Lake View", "Address", 3, "Contact"));
        assertThrows(IllegalArgumentException.class,
                () -> new Guest(-1, "Sample Guest", LocalDate.of(2000, 1, 1), "Contact", ""));
    }

    @Test
    void facilitiesAreKeptInCustomLists() {
        Campsite campsite = campsite(3);
        Facility pool = new Facility("Pool");
        campsite.addFacility(pool);
        assertSame(pool, campsite.getFacilities().get(0));
        assertTrue(pitch().getFacilities().isEmpty());
    }

    @Test
    void staticDwellingRequiresElectricity() {
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.STATIC_DWELLING, false, 2, 4, 40, 4, "50"));
        assertTrue(plot(PlotType.STATIC_DWELLING, true, 2, 4, 40, 4, "50").hasElectricity());
        assertFalse(pitch().hasElectricity());
    }

    @Test
    void plotRejectsInvalidDimensionsAndCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, -1, 0, 20, 2, "20"));
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, 0, -1, 20, 2, "20"));
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, 0, 0, 0, 2, "20"));
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, 0, 0, Double.NaN, 2, "20"));
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, 0, 0, Double.POSITIVE_INFINITY, 2, "20"));
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, 0, 0, 20, 0, "20"));
    }

    @Test
    void negativePricesAreRejectedButZeroIsAllowed() {
        assertThrows(IllegalArgumentException.class,
                () -> plot(PlotType.PITCH, false, 0, 0, 20, 2, "-0.01"));
        assertEquals(new BigDecimal("0.00"),
                plot(PlotType.PITCH, false, 0, 0, 20, 2, "0").getNightlyPrice());
    }

    @Test
    void guestRejectsMissingOrFutureBirthDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new Guest(1, "Sample Guest", null, "Contact", ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Guest(1, "Sample Guest", LocalDate.now().plusDays(1), "Contact", ""));
    }

    @Test
    void optionalTextDefaultsToEmpty() {
        assertEquals("", new Guest(1, "Sample Guest", LocalDate.of(2000, 1, 1), "Contact", null).getNotes());
        assertEquals("", new CampingArea("A1", null).getDescription());
        assertEquals("", pitch().getPhotoUrl());
    }

    @Test
    void preferencesRejectInvalidNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 0, false, 0, 0, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 2, false, -1, 0, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 2, false, Double.NaN, 0, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 2, false, 0, -1, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, new BigDecimal("-1")));
    }

    @Test
    void nullTypesAndMoneyAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(null, 2, false, 0, 0, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Plot("P1", null, false, 0, 0, 20, 2, BigDecimal.TEN, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Plot("P1", PlotType.PITCH, false, 0, 0, 20, 2, null, null));
    }

    @Test
    void bookingRejectsEqualOrReversedDates() {
        LocalDate arrival = LocalDate.of(2027, 6, 1);
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), pitch(), arrival, arrival, preferences(), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), pitch(), arrival, arrival.minusDays(1), preferences(), BigDecimal.TEN));
    }

    @Test
    void bookingRejectsMissingReferencesDatesAndInvalidPrice() {
        LocalDate arrival = LocalDate.of(2027, 6, 1);
        LocalDate departure = arrival.plusDays(1);
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, null, pitch(), arrival, departure, preferences(), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), null, arrival, departure, preferences(), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), pitch(), null, departure, preferences(), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), pitch(), arrival, null, preferences(), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), pitch(), arrival, departure, null, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, guest(), pitch(), arrival, departure, preferences(), new BigDecimal("-1")));
    }

    @Test
    void bookingKeepsOriginalPreferencesAndAgreedPrice() {
        Plot plot = pitch();
        BookingPreferences preferences = preferences();
        Booking booking = new Booking(1, guest(), plot, LocalDate.of(2027, 6, 1),
                LocalDate.of(2027, 6, 4), preferences, new BigDecimal("12.35"));
        assertSame(preferences, booking.getPreferences());
        assertEquals(new BigDecimal("12.35"), booking.getAgreedNightlyPrice());
        assertEquals(3, booking.getNumberOfNights());
        assertEquals(new BigDecimal("37.05"), booking.getTotalPrice());
        assertEquals(BookingStatus.PENDING, booking.getStatus(LocalDate.of(2027, 6, 1)));
    }

    @Test
    void modelConstructionDoesNotAutomaticallyRegisterBookings() {
        Guest guest = guest();
        Plot plot = pitch();
        booking(guest, plot);
        assertTrue(guest.getBookingHistory().isEmpty());
        assertTrue(plot.getBookings().isEmpty());
    }

    @Test
    void separateSystemsDoNotShareStorage() {
        CampsiteSystem first = new CampsiteSystem();
        CampsiteSystem second = new CampsiteSystem();
        first.registerCampsite(campsite(3));
        assertTrue(second.getCampsites().isEmpty());
        assertTrue(first.getGuests().isEmpty());
    }

    private Campsite campsite(int stars) {
        return new Campsite(1, "Lake View", "Sample address", stars, "Sample contact");
    }

    private Guest guest() {
        return new Guest(1, "Sample Guest", LocalDate.of(2000, 1, 1), "Sample contact", "");
    }

    private Plot pitch() {
        return plot(PlotType.PITCH, false, 0, 0, 20, 2, "20.00");
    }

    private Plot plot(PlotType type, boolean power, int bedrooms, int beds,
                      double area, int capacity, String price) {
        return new Plot("P1", type, power, bedrooms, beds, area, capacity, new BigDecimal(price), null);
    }

    private BookingPreferences preferences() {
        return new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, new BigDecimal("100"));
    }

    private Booking booking(Guest guest, Plot plot) {
        return new Booking(1, guest, plot, LocalDate.of(2027, 6, 1),
                LocalDate.of(2027, 6, 4), preferences(), new BigDecimal("20.00"));
    }
}
