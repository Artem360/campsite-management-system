package com.booking.reporting;

import com.booking.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookingReportsTest {
    private final LocalDate today = LocalDate.of(2027, 6, 1);
    private final CampsiteSystem system = new CampsiteSystem();
    private final BookingReports reports = new BookingReports(system);
    private final Campsite campsite = new Campsite(1, "Lake", "Address", 3, "Contact");
    private final CampingArea quiet = new CampingArea("Q", "Quiet");
    private final CampingArea family = new CampingArea("F", "Family");
    private final Guest guest = guest(1);
    private final Plot shared = plot("P1");

    private Guest guest(long id) {
        return new Guest(id, "Sample Guest " + id, LocalDate.of(2000, 1, 1), "Contact", "");
    }
    private Plot plot(String id) {
        return new Plot(id, PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("12.35"), null);
    }
    private void setup() {
        system.registerCampsite(campsite);
        system.registerArea(campsite, quiet);
        system.registerArea(campsite, family);
        system.registerPlot(campsite, quiet, shared);
        system.registerPlot(campsite, family, shared);
        system.registerGuest(guest);
    }
    private Booking book(long id, Guest guest, Plot plot, int start, int end, int guests) {
        Booking booking = new Booking(id, guest, plot, today.plusDays(start), today.plusDays(end),
                new BookingPreferences(PlotType.PITCH, guests, false, 0, 0, new BigDecimal("20")),
                new BigDecimal("12.35"));
        system.registerBooking(booking, today.minusDays(10));
        return booking;
    }

    @Test void emptySystemHasExactZeroTotals() {
        PendingBookingsReport report = reports.pendingBookings(today);
        assertEquals(today, report.getAsOf());
        assertTrue(report.getCampsites().isEmpty());
        assertEquals(0, report.getSummary().getBookingCount());
        assertEquals(0, report.getSummary().getUniqueGuestCount());
        assertEquals(0, report.getSummary().getBookedGuestPlaces());
        assertEquals(new BigDecimal("0.00"), report.getSummary().getTotalStayValue());
    }

    @Test void sharedPlotAppearsInBothZonesButParentTotalsAreUnique() {
        setup();
        book(1, guest, shared, 0, 3, 2);
        PendingBookingsReport report = reports.pendingBookings(today);
        CampsiteBookingGroup site = report.getCampsites().get(0);
        assertSame(campsite, site.getCampsite());
        assertEquals(2, site.getAreas().size());
        assertSame(shared, site.getAreas().get(0).getPlots().get(0).getPlot());
        assertSame(shared, site.getAreas().get(1).getPlots().get(0).getPlot());
        assertEquals(1, site.getAreas().get(0).getSummary().getBookingCount());
        assertEquals(1, site.getAreas().get(1).getSummary().getBookingCount());
        assertEquals(1, site.getSummary().getBookingCount());
        assertEquals(1, report.getSummary().getBookingCount());
        assertEquals(new BigDecimal("37.05"), report.getSummary().getTotalStayValue());
    }

    @Test void sameGuestAcrossPlotsIsCountedOnceButPartyPlacesCountPerStay() {
        setup();
        Plot other = plot("P2");
        system.registerPlot(campsite, quiet, other);
        book(1, guest, shared, 0, 3, 2);
        book(2, guest, other, 0, 2, 3);
        BookingSummary summary = reports.pendingBookings(today).getSummary();
        assertEquals(2, summary.getBookingCount());
        assertEquals(1, summary.getUniqueGuestCount());
        assertEquals(5, summary.getBookedGuestPlaces());
        assertEquals(new BigDecimal("61.75"), summary.getTotalStayValue());
    }

    @Test void distinctGuestsAndCampsitesWithRepeatedPlotLabelsStaySeparate() {
        setup();
        Guest secondGuest = guest(2);
        system.registerGuest(secondGuest);
        Campsite secondSite = new Campsite(2, "Forest", "Address", 0, "Contact");
        CampingArea secondArea = new CampingArea("Q", "");
        Plot secondPlot = plot("P1");
        system.registerCampsite(secondSite);
        system.registerArea(secondSite, secondArea);
        system.registerPlot(secondSite, secondArea, secondPlot);
        book(1, guest, shared, 0, 1, 1);
        book(2, secondGuest, secondPlot, 0, 1, 2);
        PendingBookingsReport report = reports.pendingBookings(today);
        assertEquals(2, report.getCampsites().size());
        assertEquals(2, report.getSummary().getBookingCount());
        assertEquals(2, report.getSummary().getUniqueGuestCount());
        assertEquals(1, reports.pendingBookings(1, today).getSummary().getBookingCount());
        assertEquals(1, reports.pendingBookings(2, today).getSummary().getBookingCount());
    }

    @Test void pendingReportExcludesCompletedAndCancelledButIncludesOngoingStays() {
        setup();
        book(1, guest, shared, -5, -1, 2);
        book(2, guest, shared, -1, 2, 2);
        Booking cancelled = book(3, guest, shared, 3, 4, 2);
        system.cancelBooking(cancelled, today);
        PendingBookingsReport report = reports.pendingBookings(today);
        assertEquals(1, report.getSummary().getBookingCount());
        assertEquals(2, report.getCampsites().get(0).getAreas().get(0).getPlots().get(0).getBookings().get(0).getBookingId());
    }

    @Test void guestLookupAndHistoryCoverAllStatusesAcrossCampsites() {
        setup();
        book(1, guest, shared, -5, 0, 2);
        book(2, guest, shared, 0, 2, 2);
        Booking cancelled = book(3, guest, shared, 3, 4, 2);
        system.cancelBooking(cancelled, today);
        Campsite secondSite = new Campsite(2, "Forest", "Address", 0, "Contact");
        CampingArea secondArea = new CampingArea("A", "");
        Plot secondPlot = plot("P1");
        system.registerCampsite(secondSite);
        system.registerArea(secondSite, secondArea);
        system.registerPlot(secondSite, secondArea, secondPlot);
        book(4, guest, secondPlot, 4, 5, 1);
        assertSame(guest, reports.findGuest(1));
        GuestBookingHistory history = reports.guestHistory(1, today);
        assertSame(guest, history.getGuest());
        assertEquals(2, history.getPending().size());
        assertEquals(1, history.getCompleted().size());
        assertEquals(1, history.getCancelled().size());
        assertEquals(2, history.getPending().get(1).getCampsiteId());
        assertEquals(new BigDecimal("37.05"), history.getPendingSummary().getTotalStayValue());
        assertEquals(new BigDecimal("61.75"), history.getCompletedSummary().getTotalStayValue());
        assertEquals(new BigDecimal("12.35"), history.getCancelledSummary().getTotalStayValue());
    }

    @Test void bookingEntriesContainDatesPricesGuestAndRequestedPartySize() {
        setup();
        book(7, guest, shared, 0, 3, 3);
        BookingReportEntry entry = reports.guestHistory(1, today).getPending().get(0);
        assertEquals(7, entry.getBookingId());
        assertEquals(1, entry.getGuestId());
        assertEquals(guest.getName(), entry.getGuestName());
        assertEquals("P1", entry.getPlotId());
        assertEquals(today, entry.getArrival());
        assertEquals(today.plusDays(3), entry.getDeparture());
        assertEquals(3, entry.getGuestCount());
        assertEquals(new BigDecimal("12.35"), entry.getAgreedNightlyPrice());
        assertEquals(new BigDecimal("37.05"), entry.getTotalStayValue());
        assertEquals(BookingStatus.PENDING, entry.getStatus());
    }

    @Test void generatedReportsAreStableAfterCancellationAndRegistration() {
        setup();
        Booking booking = book(1, guest, shared, 0, 2, 2);
        PendingBookingsReport before = reports.pendingBookings(today);
        GuestBookingHistory history = reports.guestHistory(1, today);
        system.cancelBooking(booking, today);
        book(2, guest, shared, 0, 1, 1);
        assertEquals(1, before.getSummary().getBookingCount());
        assertEquals(BookingStatus.PENDING, history.getPending().get(0).getStatus());
        assertTrue(history.getCancelled().isEmpty());
        assertEquals(2, reports.guestHistory(1, today).getPending().get(0).getBookingId());
        assertEquals(1, reports.guestHistory(1, today).getCancelled().size());
    }

    @Test void departureDateMovesEntriesToCompletedUsingOneReportDate() {
        setup();
        book(1, guest, shared, 0, 2, 2);
        assertEquals(1, reports.pendingBookings(today.plusDays(1)).getSummary().getBookingCount());
        assertEquals(0, reports.pendingBookings(today.plusDays(2)).getSummary().getBookingCount());
        GuestBookingHistory history = reports.guestHistory(1, today.plusDays(2));
        assertTrue(history.getPending().isEmpty());
        assertEquals(BookingStatus.COMPLETED, history.getCompleted().get(0).getStatus());
    }

    @Test void emptyGroupsAndUnbookedGuestsRemainVisible() {
        setup();
        CampingArea empty = new CampingArea("Empty", "");
        system.registerArea(campsite, empty);
        PendingBookingsReport report = reports.pendingBookings(1, today);
        assertEquals(3, report.getCampsites().get(0).getAreas().size());
        assertTrue(report.getCampsites().get(0).getAreas().get(2).getPlots().isEmpty());
        GuestBookingHistory history = reports.guestHistory(1, today);
        assertTrue(history.getPending().isEmpty());
        assertTrue(history.getCompleted().isEmpty());
        assertTrue(history.getCancelled().isEmpty());
        assertEquals(0, history.getPendingSummary().getUniqueGuestCount());
    }

    @Test void unknownIdsAndMissingDatesAreRejected() {
        setup();
        assertThrows(IllegalArgumentException.class, () -> new BookingReports(null));
        assertThrows(IllegalArgumentException.class, () -> reports.findGuest(0));
        assertThrows(IllegalArgumentException.class, () -> reports.findGuest(99));
        assertThrows(IllegalArgumentException.class, () -> reports.pendingBookings(0, today));
        assertThrows(IllegalArgumentException.class, () -> reports.pendingBookings(99, today));
        assertThrows(IllegalArgumentException.class, () -> reports.pendingBookings(null));
        assertThrows(IllegalArgumentException.class, () -> reports.pendingBookings(1, null));
        assertThrows(IllegalArgumentException.class, () -> reports.guestHistory(1, null));
    }

    @Test void defaultDateOverloadsUseCurrentDate() {
        setup();
        assertEquals(LocalDate.now(), reports.pendingBookings().getAsOf());
        assertEquals(LocalDate.now(), reports.pendingBookings(1).getAsOf());
        assertEquals(LocalDate.now(), reports.guestHistory(1).getAsOf());
    }
}
