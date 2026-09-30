package com.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationTest {
    private final LocalDate today = LocalDate.of(2027, 6, 1);
    private final CampsiteSystem system = new CampsiteSystem();
    private final Campsite campsite = new Campsite(1, "Lake", "Address", 3, "Contact");
    private final CampingArea quiet = new CampingArea("Q", "Quiet");
    private final CampingArea family = new CampingArea("F", "Family");
    private final Plot plot = pitch("P1");
    private final Guest guest = new Guest(1, "Guest", LocalDate.of(2000, 1, 1), "Contact", "");

    private void register() {
        system.registerCampsite(campsite);
        system.registerArea(campsite, quiet);
        system.registerArea(campsite, family);
        system.registerPlot(campsite, quiet, plot);
        system.registerGuest(guest);
    }

    private Plot pitch(String id) {
        return new Plot(id, PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("20"), null);
    }

    private Booking booking(long id, LocalDate arrival, LocalDate departure) {
        return new Booking(id, guest, plot, arrival, departure,
                new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal("20")),
                new BigDecimal("20"));
    }

    @Test void sharedPlotKeepsOneBookingListAcrossZones() {
        register();
        system.registerPlot(campsite, family, plot);
        Booking booking = booking(1, today, today.plusDays(3));
        system.registerBooking(booking, today);
        assertSame(plot, family.getPlots().get(0));
        assertSame(booking, quiet.getPlots().get(0).getBookings().get(0));
        assertSame(booking, guest.getBookingHistory().get(0));
        assertSame(booking, system.getBookings().get(0));
        assertThrows(IllegalArgumentException.class,
                () -> system.registerBooking(booking(2, today.plusDays(1), today.plusDays(4)), today));
        assertEquals(1, system.getBookings().size());
        assertEquals(1, guest.getBookingHistory().size());
        assertEquals(1, plot.getBookings().size());
    }

    @Test void plotIdIsUniqueAcrossCampsiteAndRepeatedMembershipRejected() {
        register();
        assertThrows(IllegalArgumentException.class, () -> system.registerPlot(campsite, family, pitch(" p1 ")));
        assertThrows(IllegalArgumentException.class, () -> system.registerPlot(campsite, quiet, plot));
        assertTrue(family.getPlots().isEmpty());
    }

    @Test void physicalPlotCannotBeSharedAcrossCampsitesButIdsCan() {
        register();
        Campsite other = new Campsite(2, "Other", "Address", 0, "Contact");
        CampingArea area = new CampingArea("Q", "");
        system.registerCampsite(other);
        system.registerArea(other, area);
        assertThrows(IllegalArgumentException.class, () -> system.registerPlot(other, area, plot));
        system.registerPlot(other, area, pitch("P1"));
        assertEquals(1, area.getPlots().size());
    }

    @Test void areaIdsAndOwnershipAreChecked() {
        register();
        assertThrows(IllegalArgumentException.class,
                () -> system.registerArea(campsite, new CampingArea("\u00a0q\u2003", "")));
        Campsite other = new Campsite(2, "Other", "Address", 0, "Contact");
        system.registerCampsite(other);
        assertThrows(IllegalArgumentException.class, () -> system.registerArea(other, quiet));
        assertThrows(IllegalArgumentException.class,
                () -> system.registerPlot(campsite, new CampingArea("Unknown", ""), pitch("P2")));
    }

    @Test void numericRegistrationIdsCannotBeReused() {
        register();
        assertThrows(IllegalArgumentException.class, () -> system.registerCampsite(campsite));
        assertThrows(IllegalArgumentException.class, () -> system.registerGuest(guest));
        system.registerBooking(booking(1, today, today.plusDays(1)), today);
        assertThrows(IllegalArgumentException.class,
                () -> system.registerBooking(booking(1, today.plusDays(1), today.plusDays(2)), today));
    }

    @Test void unregisteredReferencesCauseNoPartialWrites() {
        register();
        Guest unknown = new Guest(2, "Other", LocalDate.of(2000, 1, 1), "Contact", "");
        Booking booking = new Booking(1, unknown, plot, today, today.plusDays(1),
                new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, BigDecimal.TEN), BigDecimal.TEN);
        assertThrows(IllegalArgumentException.class, () -> system.registerBooking(booking, today));
        assertTrue(unknown.getBookingHistory().isEmpty());
        assertTrue(plot.getBookings().isEmpty());
        assertTrue(system.getBookings().isEmpty());
        Booking unknownPlot = new Booking(2, guest, pitch("P2"), today, today.plusDays(1),
                booking.getPreferences(), BigDecimal.TEN);
        assertThrows(IllegalArgumentException.class, () -> system.registerBooking(unknownPlot, today));
        assertTrue(guest.getBookingHistory().isEmpty());
    }

    @Test void budgetIsPerNightAndAdjacentStaysAreAllowed() {
        register();
        Booking first = booking(1, today, today.plusDays(3));
        system.registerBooking(first, today);
        system.registerBooking(booking(2, today.plusDays(3), today.plusDays(4)), today);
        assertEquals(new BigDecimal("60.00"), first.getTotalPrice());
        assertEquals(2, plot.getBookings().size());
    }

    @Test void eachPreferenceMustMatchBeforeRegistration() {
        register();
        rejectPreference(new BookingPreferences(PlotType.STATIC_DWELLING, 2, false, 0, 0, new BigDecimal("20")));
        rejectPreference(new BookingPreferences(PlotType.PITCH, 5, false, 0, 0, new BigDecimal("20")));
        rejectPreference(new BookingPreferences(PlotType.PITCH, 2, true, 0, 0, new BigDecimal("20")));
        rejectPreference(new BookingPreferences(PlotType.PITCH, 2, false, 31, 0, new BigDecimal("20")));
        rejectPreference(new BookingPreferences(PlotType.PITCH, 2, false, 0, 1, new BigDecimal("20")));
        rejectPreference(new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, new BigDecimal("19.99")));
        assertTrue(system.getBookings().isEmpty());
    }

    private void rejectPreference(BookingPreferences preferences) {
        Booking booking = new Booking(1, guest, plot, today, today.plusDays(2), preferences, new BigDecimal("20"));
        assertThrows(IllegalArgumentException.class, () -> system.registerBooking(booking, today));
    }

    @Test void cancellationRetainsHistoryAndFreesDatesIncludingStartedStay() {
        register();
        Booking first = booking(1, today.minusDays(1), today.plusDays(2));
        system.registerBooking(first, today);
        system.cancelBooking(first, today);
        assertEquals(BookingStatus.CANCELLED, first.getStatus(today.plusDays(10)));
        system.registerBooking(booking(2, today, today.plusDays(2)), today);
        assertEquals(2, guest.getBookingHistory().size());
        assertEquals(2, plot.getBookings().size());
        assertThrows(IllegalArgumentException.class, () -> system.cancelBooking(first, today));
    }

    @Test void departureCompletesBookingAutomaticallyAndPreventsCancellation() {
        register();
        Booking booking = booking(1, today, today.plusDays(1));
        system.registerBooking(booking, today);
        assertEquals(BookingStatus.PENDING, booking.getStatus(today));
        assertEquals(BookingStatus.COMPLETED, booking.getStatus(today.plusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> system.cancelBooking(booking, today.plusDays(1)));
        assertThrows(IllegalArgumentException.class,
                () -> system.registerBooking(booking(2, today.minusDays(1), today), today));
        assertThrows(IllegalArgumentException.class,
                () -> system.cancelBooking(booking(3, today, today.plusDays(1)), today));
    }

    @Test void unicodeAndControlPaddingIsNormalizedBeforeBlankCheck() {
        assertEquals("Pool", new Facility("\u2003\u00a0Pool\u0000 ").getName());
        assertEquals("Quiet", new CampingArea("Q", "\u00a0Quiet\u2003").getDescription());
        assertThrows(IllegalArgumentException.class, () -> new Facility("\u0000\u00a0\u2003"));
    }

    @Test void eurosHaveTwoDecimalsWithoutSilentRounding() {
        assertEquals(new BigDecimal("20.00"), pitch("P1").getNightlyPrice());
        assertThrows(IllegalArgumentException.class,
                () -> new BookingPreferences(PlotType.PITCH, 1, false, 0, 0, new BigDecimal("20.001")));
        assertEquals(new BigDecimal("20.00"),
                new BookingPreferences(PlotType.PITCH, 1, false, 0, 0, new BigDecimal("20.000")).getMaximumNightlyPrice());
    }

    @Test void sleepingPlacesLimitDwellingsWhilePitchesHaveNoBeds() {
        assertThrows(IllegalArgumentException.class,
                () -> new Plot("D", PlotType.STATIC_DWELLING, true, 1, 2, 30, 3, BigDecimal.TEN, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Plot("D", PlotType.STATIC_DWELLING, true, 0, 2, 30, 2, BigDecimal.TEN, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Plot("P", PlotType.PITCH, false, 1, 2, 30, 2, BigDecimal.TEN, null));
        assertEquals(2, new Plot("D", PlotType.STATIC_DWELLING, true, 1, 2, 30, 2, BigDecimal.TEN, null).getMaximumGuests());
    }
}
