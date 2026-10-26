package com.booking.model;

import com.booking.reporting.BookingReports;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class DemoDataTest {
    @TempDir Path directory;
    private final LocalDate reference = LocalDate.of(2030, 4, 15);

    private CustomLinkedList<Plot> activePlots(CampsiteSystem system) {
        CustomLinkedList<Plot> unique = new CustomLinkedList<>(); ListCursor<Campsite> sites = system.getCampsites().cursor();
        while (sites.hasNext()) {
            ListCursor<CampingArea> areas = sites.next().getAreas().cursor();
            while (areas.hasNext()) {
                ListCursor<Plot> plots = areas.next().getPlots().cursor();
                while (plots.hasNext()) { Plot plot = plots.next(); if (!unique.contains(plot)) { unique.add(plot); } }
            }
        }
        return unique;
    }
    private ListView<String> names(String... input) {
        CustomLinkedList<String> list = new CustomLinkedList<>(); for (String name : input) { list.add(name); }
        return new ListView<>(list);
    }
    private SmartSearchRequest request(PlotType type, int guests, boolean power, int bedrooms, String budget, int stars, int start,
            ListView<String> siteFacilities, ListView<String> plotFacilities) {
        return new SmartSearchRequest(reference.plusDays(start), reference.plusDays(start + 3),
                new BookingPreferences(type, guests, power, 20, bedrooms, new BigDecimal(budget)),
                stars, siteFacilities, plotFacilities, names(), names());
    }
    @Test void createsFictionalRecordsWithEightDistinctActiveOptionsAndSharedIdentity() {
        CampsiteSystem system = DemoData.create(reference);
        assertEquals(3, system.getCampsites().size()); assertEquals(6, system.getGuests().size());
        assertEquals(8, activePlots(system).size()); assertEquals(1, system.getRetiredPlots().size()); assertEquals(6, system.getBookings().size());
        Campsite lake = system.getCampsites().get(0);
        assertSame(lake.getAreas().get(0).getPlots().get(0), lake.getAreas().get(1).getPlots().get(0));
        ListCursor<Guest> guests = system.getGuests().cursor();
        while (guests.hasNext()) { Guest guest = guests.next(); assertTrue(guest.getContactDetails().endsWith("@example.invalid")); assertTrue(guest.getNotes().contains("Fictional")); }
        int pitches = 0, dwellings = 0; ListCursor<Plot> plots = activePlots(system).cursor();
        while (plots.hasNext()) { if (plots.next().getType() == PlotType.PITCH) { pitches++; } else { dwellings++; } }
        assertEquals(5, pitches); assertEquals(3, dwellings);
    }
    @Test void providesUpcomingOngoingCompletedAndCancelledStaysWithUniqueTotals() {
        CampsiteSystem system = DemoData.create(reference); int pending = 0, completed = 0, cancelled = 0;
        ListCursor<Booking> cursor = system.getBookings().cursor();
        while (cursor.hasNext()) {
            switch (cursor.next().getStatus(reference)) { case PENDING -> pending++; case COMPLETED -> completed++; case CANCELLED -> cancelled++; }
        }
        assertEquals(3, pending); assertEquals(2, completed); assertEquals(1, cancelled);
        Booking ongoing = system.getBookings().get(2); assertTrue(ongoing.getArrival().isBefore(reference)); assertTrue(ongoing.getDeparture().isAfter(reference));
        var summary = new BookingReports(system).pendingBookings(reference).getSummary();
        assertEquals(3, summary.getBookingCount()); assertEquals(3, summary.getUniqueGuestCount()); assertEquals(8, summary.getBookedGuestPlaces());
        assertEquals(new BigDecimal("365.05"), summary.getTotalStayValue());
    }
    @Test void readyOptionsDemonstrateFacilitiesElectricityBudgetAndFamilyAccommodation() {
        CampsiteSystem system = DemoData.create(reference);
        assertEquals("P1", system.findBestPlot(request(PlotType.PITCH, 2, false, 0, "25", 4, 1, names("Pool"), names("Water")), reference).getPlot().getId());
        assertEquals("P2", system.findBestPlot(request(PlotType.PITCH, 2, true, 0, "25", 4, 1, names("Pool"), names("Water")), reference).getPlot().getId());
        assertEquals("S2", system.findBestPlot(request(PlotType.STATIC_DWELLING, 4, true, 2, "80", 4, 1, names("Pool"), names()), reference).getPlot().getId());
        assertEquals("P4", system.findBestPlot(request(PlotType.PITCH, 2, false, 0, "10", 0, 5, names(), names()), reference).getPlot().getId());
        assertEquals(6, system.getBookings().size());
    }
    @Test void seededOccupiedSharedPlotRejectsOverlapWithoutWrites() {
        CampsiteSystem system = DemoData.create(reference); Booking original = system.getBookings().get(0);
        Booking overlap = new Booking(100, system.getGuests().get(1), original.getPlot(), original.getArrival(), original.getDeparture(),
                original.getPreferences(), original.getAgreedNightlyPrice());
        assertThrows(IllegalArgumentException.class, () -> system.registerBooking(overlap, reference));
        assertEquals(6, system.getBookings().size()); assertEquals(1, original.getPlot().getBookings().size());
        assertEquals(1, system.getGuests().get(1).getBookingHistory().size());
    }
    @Test void archiveHistoryAndReadyReplacementWorkWithSeededSearchRequirements() {
        CampsiteSystem system = DemoData.create(reference); Plot archived = system.getRetiredPlots().get(0);
        assertEquals("P0", archived.getId()); assertEquals("P0", new BookingReports(system).guestHistory(6, reference).getCompleted().get(0).getPlotId());
        Booking original = system.getBookings().get(0); assertNotNull(original.getSearchRequest());
        PlotRemovalPlan plan = system.planPlotRemoval(original.getPlot(), reference); assertEquals("P2", plan.getAssignments().get(0).getReplacement().getId());
        system.removePlot(plan, reference); assertEquals("P2", original.getPlot().getId()); assertEquals(new BigDecimal("37.05"), original.getTotalPrice());
        assertEquals(new BigDecimal("365.05"), new BookingReports(system).pendingBookings(reference).getSummary().getTotalStayValue());
    }
    @Test void completeDatasetCanBeSavedAndLoadedUsingExistingSnapshotFormat() throws Exception {
        CampsiteSystem system = DemoData.create(); Path file = directory.resolve("demo.cbs"); SystemSnapshot.save(system, file, false);
        CampsiteSystem loaded = SystemSnapshot.load(file);
        assertEquals(3, loaded.getCampsites().size()); assertEquals(6, loaded.getGuests().size()); assertEquals(8, activePlots(loaded).size());
        assertEquals(6, loaded.getBookings().size()); assertEquals(1, loaded.getRetiredPlots().size());
        assertEquals("P0", new BookingReports(loaded).guestHistory(6).getCompleted().get(0).getPlotId());
        assertSame(loaded.getBookings().get(0), loaded.getGuests().get(0).getBookingHistory().get(0));
        assertEquals(new BigDecimal("365.05"), new BookingReports(loaded).pendingBookings().getSummary().getTotalStayValue());
    }
    @Test void confirmedLoadingReplacesRatherThanDuplicatesAndFalseKeepsOriginalSession() {
        CampsiteSystem original = new CampsiteSystem(); BookingSession session = new BookingSession(original);
        session.loadDemo(false); assertSame(original, session.getSystem()); session.loadDemo(true);
        CampsiteSystem first = session.getSystem(); first.createGuest("Extra", LocalDate.of(2000, 1, 1), "extra@example.invalid", "Fictional");
        session.loadDemo(false); assertSame(first, session.getSystem()); assertEquals(7, first.getGuests().size());
        session.loadDemo(true); assertNotSame(first, session.getSystem()); assertEquals(6, session.getSystem().getGuests().size());
        session.reset(true); assertTrue(session.getSystem().getCampsites().isEmpty()); assertTrue(original.getCampsites().isEmpty());
    }
    @Test void datesShiftWithReferenceDateAndEachBuildIsIndependent() {
        CampsiteSystem first = DemoData.create(reference), later = DemoData.create(reference.plusMonths(6));
        assertEquals(reference.plusDays(7), first.getBookings().get(0).getArrival());
        assertEquals(reference.plusMonths(6).plusDays(7), later.getBookings().get(0).getArrival());
        assertEquals(3, new BookingReports(later).pendingBookings(reference.plusMonths(6)).getSummary().getBookingCount());
        assertNotSame(first.getCampsites().get(0), later.getCampsites().get(0));
        assertThrows(IllegalArgumentException.class, () -> DemoData.create(null));
    }
}
