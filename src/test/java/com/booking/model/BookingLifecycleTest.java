package com.booking.model;

import com.booking.reporting.BookingReports;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Cross-feature checks use one session through booking, removal, reports and persistence. */
class BookingLifecycleTest {
    @TempDir Path directory;
    private final LocalDate today = LocalDate.now();
    private final CampsiteSystem system = new CampsiteSystem();
    private final Campsite site = system.createCampsite("Sample Lake", "Example address", 3, "Example contact");
    private final CampingArea area = new CampingArea("A", "First zone");
    private final Guest guest = system.createGuest("Sample Guest", LocalDate.of(2000, 1, 1), "Example contact", "");

    private Plot plot(String id, String price, boolean water) {
        Plot plot = new Plot(id, PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal(price), null);
        if (water) { plot.addFacility(new Facility("Water")); }
        system.registerPlot(site, area, plot); return plot;
    }
    private ListView<String> names(String... names) {
        CustomLinkedList<String> values = new CustomLinkedList<>();
        for (String name : names) { values.add(name); } return new ListView<>(values);
    }
    private SmartSearchRequest request() {
        return new SmartSearchRequest(today.plusDays(7), today.plusDays(10),
                new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal("20")),
                3, names("Pool"), names("Water"), names(), names("Water"));
    }
    private Plot setup() {
        system.registerArea(site, area); site.addFacility(new Facility("Pool"));
        Plot source = plot("P1", "12.35", true);
        CampingArea shared = new CampingArea("B", "Shared zone"); system.registerArea(site, shared); system.registerPlot(site, shared, source);
        return source;
    }
    @Test void bookingReassignmentArchiveReloadCancellationAndRebookingKeepOneGraph() throws Exception {
        Plot source = setup(); Plot replacement = plot("P2", "15.00", true);
        Booking active = system.createBooking(guest, system.findBestPlot(request()));
        Booking cancelled = new Booking(2, guest, source, today.plusDays(10), today.plusDays(11), active.getPreferences(), new BigDecimal("12.35"));
        system.registerBooking(cancelled); system.cancelBooking(cancelled);
        Booking completed = new Booking(3, guest, source, today.minusDays(4), today.minusDays(2), active.getPreferences(), new BigDecimal("12.35"));
        system.registerBooking(completed, today.minusDays(5));
        var originalReport = new BookingReports(system).pendingBookings();
        assertEquals(1, originalReport.getSummary().getBookingCount());
        assertEquals(new BigDecimal("37.05"), originalReport.getSummary().getTotalStayValue());
        system.removePlot(system.planPlotRemoval(source));
        assertSame(replacement, active.getPlot()); assertEquals(2, source.getBookings().size());
        assertEquals("P1", originalReport.getCampsites().get(0).getAreas().get(0).getPlots().get(0).getBookings().get(0).getPlotId());
        BookingSession session = new BookingSession(system); Path save = directory.resolve("lifecycle.cbs"); session.save(save, false);
        session.reset(true); session.load(save); CampsiteSystem loaded = session.getSystem();
        Booking restored = loaded.getBookings().get(0); Plot archive = loaded.getRetiredPlots().get(0);
        assertEquals("P2", restored.getPlot().getId()); assertSame(restored, loaded.getGuests().get(0).getBookingHistory().get(0));
        assertSame(restored, restored.getPlot().getBookings().get(0));
        assertSame(archive, loaded.getBookings().get(1).getPlot()); assertSame(archive, loaded.getBookings().get(2).getPlot());
        var history = new BookingReports(loaded).guestHistory(guest.getId());
        assertEquals(1, history.getPending().size()); assertEquals(1, history.getCompleted().size()); assertEquals(1, history.getCancelled().size());
        assertEquals("Water", restored.getSearchRequest().getRequiredPlotFacilities().get(0));
        assertEquals(new BigDecimal("37.05"), new BookingReports(loaded).pendingBookings().getSummary().getTotalStayValue());
        loaded.cancelBooking(restored);
        Booking next = loaded.createBooking(loaded.getGuests().get(0), loaded.getCampsites().get(0).getAreas().get(0),
                restored.getArrival(), restored.getDeparture(), restored.getPreferences());
        assertEquals(4, next.getId()); assertEquals(new BigDecimal("45.00"), next.getTotalPrice());
        assertEquals(1, new BookingReports(loaded).pendingBookings().getSummary().getBookingCount());
        assertEquals(2, new BookingReports(loaded).guestHistory(guest.getId()).getCancelled().size());
        Path corrupt = directory.resolve("corrupt.cbs"); Files.copy(save, corrupt); Files.write(corrupt, new byte[]{1}, StandardOpenOption.APPEND);
        assertThrows(java.io.IOException.class, () -> session.load(corrupt)); assertSame(loaded, session.getSystem());
        assertEquals(4, session.getSystem().getBookings().size());
    }
    @Test void failedRemovalAfterReloadKeepsSnapshotUntilRequiredFacilityIsAdded() throws Exception {
        Plot source = setup(); plot("P2", "15.00", false);
        system.createBooking(guest, system.findBestPlot(request()));
        Path before = directory.resolve("before.cbs"); SystemSnapshot.save(system, before, false);
        CampsiteSystem loaded = SystemSnapshot.load(before); Plot restoredSource = loaded.getBookings().get(0).getPlot();
        assertThrows(IllegalArgumentException.class, () -> loaded.removePlot(restoredSource));
        Path after = directory.resolve("after.cbs"); SystemSnapshot.save(loaded, after, false);
        assertArrayEquals(Files.readAllBytes(before), Files.readAllBytes(after));
        Plot replacement = loaded.getCampsites().get(0).getAreas().get(0).getPlots().get(1);
        replacement.addFacility(new Facility("water")); loaded.removePlot(restoredSource);
        assertSame(replacement, loaded.getBookings().get(0).getPlot());
        assertEquals(new BigDecimal("12.35"), loaded.getBookings().get(0).getAgreedNightlyPrice());
    }
}
