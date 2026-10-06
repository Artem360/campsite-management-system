package com.booking.model;

import com.booking.reporting.BookingReports;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlotRemovalTest {
    private final CampsiteSystem system = new CampsiteSystem();
    private final LocalDate today = LocalDate.of(2030, 1, 10);
    private final Campsite site = system.createCampsite("Site", "Address", 3, "Contact");
    private final CampingArea area = zone("A");
    private final Guest guest = system.createGuest("Example", LocalDate.of(2000, 1, 1), "Contact", "");
    private CampingArea zone(String id) {
        CampingArea zone = new CampingArea(id, ""); system.registerArea(site, zone); return zone;
    }
    private Plot plot(String id, String price) {
        Plot plot = new Plot(id, PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal(price), null);
        system.registerPlot(site, area, plot); return plot;
    }
    private BookingPreferences preferences(String budget) {
        return new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal(budget));
    }
    private Booking booking(Plot plot, int arrival, int departure, String budget) {
        Booking booking = new Booking(system.getBookings().size() + 1, guest, plot,
                today.plusDays(arrival), today.plusDays(departure), preferences(budget), new BigDecimal("10"));
        system.registerBooking(booking, today.plusDays(Math.min(arrival, -10))); return booking;
    }
    private ListView<String> names(String... input) {
        CustomLinkedList<String> list = new CustomLinkedList<>(); for (String value : input) { list.add(value); }
        return new ListView<>(list);
    }

    @Test void emptyPlotRemovalRemovesAllMembershipsAndArchivesIdentity() {
        Plot source = plot("P", "10"); CampingArea second = zone("B"); system.registerPlot(site, second, source);
        system.removePlot(source, today);
        assertTrue(area.getPlots().isEmpty()); assertTrue(second.getPlots().isEmpty());
        assertTrue(source.isRetired()); assertSame(site, source.getCampsite()); assertSame(source, system.getRetiredPlots().get(0));
    }
    @Test void movesPendingBookingWithoutChangingIdGuestDatesCriteriaOrQuote() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "20"); Booking booking = booking(source, 1, 4, "25");
        PlotRemovalPlan plan = system.planPlotRemoval(source, today);
        assertSame(source, booking.getPlot()); assertEquals(1, plan.getAssignments().size());
        assertSame(target, plan.getAssignments().get(0).getReplacement()); system.removePlot(plan, today);
        assertSame(target, booking.getPlot()); assertSame(booking, target.getBookings().get(0));
        assertTrue(source.getBookings().isEmpty()); assertSame(booking, guest.getBookingHistory().get(0));
        assertEquals(1, booking.getId()); assertEquals(new BigDecimal("30.00"), booking.getTotalPrice());
        assertEquals(today.plusDays(1), booking.getArrival()); assertEquals(1, system.getBookings().size());
    }
    @Test void failureOnLaterBookingLeavesEveryRelationshipUnchanged() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "10");
        Booking first = booking(source, 1, 2, "20"); Booking second = booking(source, 3, 4, "20"); booking(target, 3, 4, "20");
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
        assertSame(source, first.getPlot()); assertSame(source, second.getPlot());
        assertEquals(2, source.getBookings().size()); assertEquals(1, target.getBookings().size());
        assertFalse(source.isRetired()); assertTrue(area.getPlots().contains(source)); assertTrue(system.getRetiredPlots().isEmpty());
    }
    @Test void reusesOneReplacementForAdjacentAffectedStays() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "10");
        Booking first = booking(source, 1, 2, "20"); Booking second = booking(source, 2, 3, "20");
        system.removePlot(source, today); assertSame(target, first.getPlot()); assertSame(target, second.getPlot());
        assertEquals(2, target.getBookings().size());
    }
    @Test void respectsCurrentReplacementBudgetAndBaseRequirements() {
        Plot source = plot("Old", "10"); plot("Expensive", "30"); booking(source, 1, 2, "20");
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
        Plot tooSmall = new Plot("Small", PlotType.PITCH, false, 0, 0, 10, 1, new BigDecimal("10"), null);
        system.registerPlot(site, area, tooSmall);
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
    }
    @Test void considersOtherZonesButNeverOtherCampsites() {
        Plot source = plot("Old", "10"); booking(source, 1, 2, "20");
        Campsite other = system.createCampsite("Other", "Address", 3, "Contact"); CampingArea otherZone = new CampingArea("A", "");
        system.registerArea(other, otherZone);
        system.registerPlot(other, otherZone, new Plot("P", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("10"), null));
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
        CampingArea second = zone("B"); Plot target = new Plot("New", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("10"), null);
        system.registerPlot(site, second, target); system.removePlot(source, today);
        assertSame(target, system.getBookings().get(0).getPlot());
    }
    @Test void preservesCompletedAndCancelledHistoryAfterLastMembershipRemoved() {
        Plot source = plot("Old", "10"); Booking completed = booking(source, -4, -2, "20");
        Booking cancelled = booking(source, 1, 2, "20"); system.cancelBooking(cancelled, today);
        system.removePlot(source, today);
        var history = new BookingReports(system).guestHistory(guest.getId(), today);
        assertEquals(1, history.getCompleted().size()); assertEquals(1, history.getCancelled().size());
        assertSame(source, completed.getPlot()); assertSame(source, cancelled.getPlot());
        assertEquals(site.getId(), history.getCompleted().get(0).getCampsiteId()); assertEquals(2, source.getBookings().size());
    }
    @Test void retiredObjectAndItsIdCannotBeRegisteredAgainOrBooked() {
        Plot source = plot("Old", "10");
        SmartSearchRequest request = new SmartSearchRequest(today.plusDays(1), today.plusDays(2), preferences("20"),
                0, names(), names(), names(), names());
        SmartSearchResult preview = system.findBestPlot(request, today);
        system.removePlot(source, today);
        assertThrows(IllegalArgumentException.class, () -> system.findBestPlot(request, today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, preview, today));
        assertThrows(IllegalArgumentException.class, () -> system.registerPlot(site, area, source));
        assertThrows(IllegalArgumentException.class, () -> plot("old", "10"));
        assertThrows(IllegalArgumentException.class, () -> booking(source, 1, 2, "20"));
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
    }
    @Test void ongoingStayMovesWithEntireOriginalDateRangePreserved() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "10"); Booking ongoing = booking(source, -2, 2, "20");
        system.removePlot(source, today); assertSame(target, ongoing.getPlot()); assertEquals(today.minusDays(2), ongoing.getArrival());
    }
    @Test void historicalTargetOverlapBlocksOngoingReassignment() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "10"); booking(source, -2, 2, "20"); booking(target, -4, -1, "20");
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
    }
    @Test void rejectsStalePlanIfReplacementBecameOccupied() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "10"); Booking original = booking(source, 1, 2, "20");
        PlotRemovalPlan plan = system.planPlotRemoval(source, today); booking(target, 1, 2, "20");
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(plan, today));
        assertSame(source, original.getPlot()); assertFalse(source.isRetired());
    }
    @Test void rejectsStalePlanIfSourceBookingWasAddedCancelledOrCompleted() {
        Plot source = plot("Old", "10"); plot("New", "10"); Booking original = booking(source, 1, 2, "20");
        PlotRemovalPlan plan = system.planPlotRemoval(source, today); booking(source, 3, 4, "20");
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(plan, today));
        PlotRemovalPlan latest = system.planPlotRemoval(source, today); system.cancelBooking(original, today); assertThrows(IllegalArgumentException.class, () -> system.removePlot(latest, today));
        PlotRemovalPlan pending = system.planPlotRemoval(source, today);
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(pending, today.plusDays(4)));
        assertFalse(source.isRetired());
    }
    @Test void enforcesRequiredSearchFacilitiesButNotPreferredOnReassignment() {
        Plot source = plot("Old", "10"); source.addFacility(new Facility("Water")); source.addFacility(new Facility("View"));
        SmartSearchRequest request = new SmartSearchRequest(today.plusDays(1), today.plusDays(2), preferences("20"),
                3, names(), names("Water"), names(), names("View"));
        Booking booking = system.createBooking(guest, system.findBestPlot(request, today), today);
        Plot wrong = plot("Wrong", "10"); assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, today));
        Plot right = plot("Right", "15"); right.addFacility(new Facility("water"));
        system.removePlot(source, today); assertSame(right, booking.getPlot()); assertSame(request, booking.getSearchRequest());
        assertTrue(wrong.getBookings().isEmpty());
    }
    @Test void sharedSourceAndReplacementDoNotDuplicateAssignmentsOrReports() {
        Plot source = plot("Old", "10"); Plot target = plot("New", "10"); CampingArea second = zone("B");
        system.registerPlot(site, second, source); system.registerPlot(site, second, target); booking(source, 1, 2, "20");
        PlotRemovalPlan plan = system.planPlotRemoval(source, today); assertEquals(1, plan.getAssignments().size()); system.removePlot(plan, today);
        assertEquals(1, target.getBookings().size()); assertFalse(second.getPlots().contains(source));
        assertEquals(1, new BookingReports(system).pendingBookings(today).getSummary().getBookingCount());
    }
    @Test void rejectsNullForeignObjectsAndForeignPlan() {
        Plot source = plot("Old", "10"); PlotRemovalPlan plan = system.planPlotRemoval(source, today);
        CampsiteSystem other = new CampsiteSystem();
        assertThrows(IllegalArgumentException.class, () -> other.planPlotRemoval(source, today));
        assertThrows(IllegalArgumentException.class, () -> other.removePlot(plan, today));
        assertThrows(IllegalArgumentException.class, () -> system.planPlotRemoval(null, today));
        assertThrows(IllegalArgumentException.class, () -> system.removePlot(source, null));
        assertThrows(IllegalArgumentException.class, () -> system.removePlot((PlotRemovalPlan) null, today));
    }
}
