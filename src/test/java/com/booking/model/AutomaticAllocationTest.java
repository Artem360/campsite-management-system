package com.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AutomaticAllocationTest {
    private final LocalDate today = LocalDate.of(2027, 6, 1);
    private final CampsiteSystem system = new CampsiteSystem();
    private final Campsite campsite = new Campsite(1, "Lake", "Address", 3, "Contact");
    private final CampingArea area = new CampingArea("A", "Selected area");
    private final Guest guest = new Guest(1, "Guest", LocalDate.of(2000, 1, 1), "Contact", "");

    private void setup() {
        system.registerCampsite(campsite);
        system.registerArea(campsite, area);
        system.registerGuest(guest);
    }

    private Plot pitch(String id, boolean power, int capacity, double size, String price) {
        return new Plot(id, PlotType.PITCH, power, 0, 0, size, capacity, new BigDecimal(price), null);
    }

    private BookingPreferences preferences() {
        return new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal("20"));
    }

    private Booking create() {
        return system.createBooking(guest, area, today, today.plusDays(3), preferences(), today);
    }

    @Test void firstMatchingPlotWinsRatherThanCheapestPlot() {
        setup();
        Plot first = pitch("P1", false, 2, 20, "20");
        system.registerPlot(campsite, area, first);
        system.registerPlot(campsite, area, pitch("P2", false, 4, 30, "10"));
        Booking booking = create();
        assertSame(first, booking.getPlot());
        assertSame(booking, system.getBookings().get(0));
        assertSame(booking, guest.getBookingHistory().get(0));
        assertSame(booking, first.getBookings().get(0));
        assertEquals(new BigDecimal("20.00"), booking.getAgreedNightlyPrice());
        assertEquals(new BigDecimal("60.00"), booking.getTotalPrice());
    }

    @Test void searchSkipsEveryMismatchAndPreservesOriginalPreferences() {
        setup();
        system.registerPlot(campsite, area, new Plot("D", PlotType.STATIC_DWELLING, true, 1, 2, 30, 2, BigDecimal.TEN, null));
        system.registerPlot(campsite, area, pitch("SmallCapacity", true, 1, 30, "10"));
        system.registerPlot(campsite, area, pitch("NoPower", false, 2, 30, "10"));
        system.registerPlot(campsite, area, pitch("SmallArea", true, 2, 19, "10"));
        system.registerPlot(campsite, area, pitch("Expensive", true, 2, 30, "20.01"));
        Plot match = pitch("Match", true, 2, 20, "20");
        system.registerPlot(campsite, area, match);
        BookingPreferences requested = new BookingPreferences(PlotType.PITCH, 2, true, 20, 0, new BigDecimal("20"));
        Booking booking = system.createBooking(guest, area, today, today.plusDays(1), requested, today);
        assertSame(match, booking.getPlot());
        assertSame(requested, booking.getPreferences());
    }

    @Test void dwellingSearchChecksBedroomsAndSleepingCapacity() {
        setup();
        system.registerPlot(campsite, area, new Plot("D1", PlotType.STATIC_DWELLING, true, 1, 4, 30, 4, BigDecimal.TEN, null));
        Plot match = new Plot("D2", PlotType.STATIC_DWELLING, true, 2, 4, 30, 4, BigDecimal.TEN, null);
        system.registerPlot(campsite, area, match);
        BookingPreferences requested = new BookingPreferences(PlotType.STATIC_DWELLING, 4, true, 30, 2, BigDecimal.TEN);
        assertSame(match, system.createBooking(guest, area, today, today.plusDays(1), requested, today).getPlot());
    }

    @Test void occupiedPlotIsSkippedAndSharedZonesCannotDoubleBookIt() {
        setup();
        Plot shared = pitch("Shared", false, 2, 20, "20");
        Plot free = pitch("Free", false, 2, 20, "20");
        CampingArea other = new CampingArea("B", "Other zone");
        system.registerArea(campsite, other);
        system.registerPlot(campsite, other, shared);
        system.registerPlot(campsite, area, shared);
        system.registerPlot(campsite, area, free);
        system.createBooking(guest, other, today, today.plusDays(3), preferences(), today);
        assertSame(free, create().getPlot());
        assertEquals(1, shared.getBookings().size());
    }

    @Test void adjacencyWorksBeforeAndAfterExistingStay() {
        setup();
        Plot plot = pitch("P", false, 2, 20, "20");
        system.registerPlot(campsite, area, plot);
        system.createBooking(guest, area, today.plusDays(3), today.plusDays(6), preferences(), today);
        assertSame(plot, create().getPlot());
        assertSame(plot, system.createBooking(guest, area, today.plusDays(6), today.plusDays(7), preferences(), today).getPlot());
    }

    @Test void cancelledStayReleasesItsPlotForAutomaticAllocation() {
        setup();
        Plot plot = pitch("P", false, 2, 20, "20");
        system.registerPlot(campsite, area, plot);
        Booking first = create();
        system.cancelBooking(first, today);
        Booking second = create();
        assertSame(plot, second.getPlot());
        assertNotEquals(first.getId(), second.getId());
        assertEquals(2, guest.getBookingHistory().size());
    }

    @Test void noMatchDoesNotWriteHistoryOrConsumeAnIdentifier() {
        setup();
        assertThrows(IllegalArgumentException.class, this::create);
        assertTrue(system.getBookings().isEmpty());
        assertTrue(guest.getBookingHistory().isEmpty());
        Plot tooSmall = pitch("Small", false, 1, 20, "20");
        system.registerPlot(campsite, area, tooSmall);
        assertThrows(IllegalArgumentException.class, this::create);
        assertTrue(tooSmall.getBookings().isEmpty());
        system.registerPlot(campsite, area, pitch("Match", false, 2, 20, "20"));
        assertEquals(1, create().getId());
    }

    @Test void occupiedOnlyAreaFailsWithoutPartialWrites() {
        setup();
        Plot plot = pitch("P", false, 2, 20, "20");
        system.registerPlot(campsite, area, plot);
        create();
        assertThrows(IllegalArgumentException.class, this::create);
        assertEquals(1, system.getBookings().size());
        assertEquals(1, guest.getBookingHistory().size());
        assertEquals(1, plot.getBookings().size());
    }

    @Test void onlySelectedAreaIsSearched() {
        setup();
        CampingArea other = new CampingArea("B", "");
        system.registerArea(campsite, other);
        system.registerPlot(campsite, other, pitch("P", false, 2, 20, "20"));
        assertThrows(IllegalArgumentException.class, this::create);
        assertTrue(system.getBookings().isEmpty());
    }

    @Test void invalidReferencesAndDatesAreRejectedWithoutWrites() {
        setup();
        system.registerPlot(campsite, area, pitch("P", false, 2, 20, "20"));
        Guest unknown = new Guest(2, "Other", LocalDate.of(2000, 1, 1), "Contact", "");
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(unknown, area, today, today.plusDays(1), preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, new CampingArea("A", ""), today, today.plusDays(1), preferences(), today));
        CampsiteSystem foreign = new CampsiteSystem();
        assertThrows(IllegalArgumentException.class, () -> foreign.createBooking(guest, area, today, today.plusDays(1), preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, area, today, today, preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, area, today.minusDays(2), today, preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(null, area, today, today.plusDays(1), preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, null, today, today.plusDays(1), preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, area, null, today.plusDays(1), preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, area, today, null, preferences(), today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, area, today, today.plusDays(1), null, today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, area, today, today.plusDays(1), preferences(), null));
        assertTrue(system.getBookings().isEmpty());
    }

    @Test void generatedIdsFollowManualIdsAndIncludeCancelledHistory() {
        setup();
        Plot plot = pitch("P", false, 2, 20, "20");
        system.registerPlot(campsite, area, plot);
        Booking manual = new Booking(40, guest, plot, today, today.plusDays(1), preferences(), BigDecimal.TEN);
        system.registerBooking(manual, today);
        system.cancelBooking(manual, today);
        assertEquals(41, create().getId());
        assertEquals(42, system.createBooking(guest, area, today.plusDays(3), today.plusDays(4), preferences(), today).getId());
    }

    @Test void identifierExhaustionIsReportedWithoutOverflowOrWrites() {
        setup();
        Plot plot = pitch("P", false, 2, 20, "20");
        system.registerPlot(campsite, area, plot);
        system.registerBooking(new Booking(Long.MAX_VALUE, guest, plot, today.plusDays(4), today.plusDays(5), preferences(), BigDecimal.TEN), today);
        assertThrows(IllegalArgumentException.class, this::create);
        assertEquals(1, system.getBookings().size());
        assertEquals(1, guest.getBookingHistory().size());
        assertEquals(1, plot.getBookings().size());
    }

    @Test void defaultDateOverloadCreatesAFutureStay() {
        setup();
        system.registerPlot(campsite, area, pitch("P", false, 2, 20, "20"));
        LocalDate arrival = LocalDate.now().plusDays(2);
        assertEquals(arrival, system.createBooking(guest, area, arrival, arrival.plusDays(1), preferences()).getArrival());
    }
}
