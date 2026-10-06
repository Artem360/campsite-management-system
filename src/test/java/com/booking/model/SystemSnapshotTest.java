package com.booking.model;

import com.booking.reporting.BookingReports;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class SystemSnapshotTest {
    @TempDir Path folder;
    private final CampsiteSystem system = new CampsiteSystem();
    private final LocalDate today = LocalDate.now();
    private ListView<String> names(String... names) {
        CustomLinkedList<String> values = new CustomLinkedList<>();
        for (String name : names) { values.add(name); } return new ListView<>(values);
    }
    private Plot setup() {
        Campsite site = system.createCampsite("Lake ☀", "Example address", 3, "Contact");
        site.addFacility(new Facility("Pool"));
        CampingArea a = new CampingArea("A", "First"), b = new CampingArea("B", "Second");
        system.registerArea(site, a); system.registerArea(site, b);
        Plot shared = new Plot("P1", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("12.35"), "https://example.invalid/photo");
        shared.addFacility(new Facility("Water")); system.registerPlot(site, a, shared); system.registerPlot(site, b, shared);
        system.createGuest("Sample\nGuest", LocalDate.of(2000, 1, 1), "Contact", "Line 1\nLine 2; ✓");
        return shared;
    }
    private Booking book(Plot plot, int first, int last) {
        Booking booking = new Booking(system.getBookings().size() + 1, system.getGuests().get(0), plot,
                today.plusDays(first), today.plusDays(last), new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal("25")), new BigDecimal("12.35"));
        system.registerBooking(booking, today.plusDays(Math.min(first, -20))); return booking;
    }
    private CampsiteSystem roundTrip() throws IOException {
        Path file = folder.resolve("example.cbs"); SystemSnapshot.save(system, file, false); return SystemSnapshot.load(file);
    }
    @Test void emptyRoundTripAndNonAsciiFields() throws Exception {
        assertTrue(roundTrip().getCampsites().isEmpty());
        setup(); Path file = folder.resolve("unicode.cbs"); SystemSnapshot.save(system, file, false);
        CampsiteSystem loaded = SystemSnapshot.load(file);
        assertEquals("Lake ☀", loaded.getCampsites().get(0).getName());
        assertEquals("Line 1\nLine 2; ✓", loaded.getGuests().get(0).getNotes());
        assertEquals("https://example.invalid/photo", loaded.getCampsites().get(0).getAreas().get(0).getPlots().get(0).getPhotoUrl());
    }
    @Test void sharedIdentityAndAllBookingLinksSurvive() throws Exception {
        Plot shared = setup(); book(shared, 1, 4); CampsiteSystem loaded = roundTrip();
        Plot one = loaded.getCampsites().get(0).getAreas().get(0).getPlots().get(0);
        assertSame(one, loaded.getCampsites().get(0).getAreas().get(1).getPlots().get(0));
        Booking booking = loaded.getBookings().get(0);
        assertSame(one, booking.getPlot()); assertSame(booking, one.getBookings().get(0));
        assertSame(booking, loaded.getGuests().get(0).getBookingHistory().get(0));
        assertEquals(new BigDecimal("37.05"), booking.getTotalPrice());
        assertEquals(1, new BookingReports(loaded).pendingBookings(today).getSummary().getBookingCount());
    }
    @Test void cancelledOverlapAndCompletedHistorySurvive() throws Exception {
        Plot shared = setup(); Booking cancelled = book(shared, 1, 3); system.cancelBooking(cancelled);
        book(shared, 1, 3); book(shared, -4, -2); CampsiteSystem loaded = roundTrip();
        var history = new BookingReports(loaded).guestHistory(1);
        assertEquals(1, history.getCancelled().size()); assertEquals(1, history.getCompleted().size());
        assertEquals(1, history.getPending().size());
    }
    @Test void archiveRetainsHistoryCampsiteAndReservedId() throws Exception {
        Plot old = setup(); book(old, -4, -2); Booking cancelled = book(old, 1, 3); system.cancelBooking(cancelled);
        system.removePlot(old); CampsiteSystem loaded = roundTrip();
        assertTrue(loaded.getCampsites().get(0).getAreas().get(0).getPlots().isEmpty());
        Plot archived = loaded.getRetiredPlots().get(0); assertTrue(archived.isRetired());
        assertSame(loaded.getCampsites().get(0), archived.getCampsite());
        assertEquals(2, loaded.getGuests().get(0).getBookingHistory().size());
        assertEquals(1, new BookingReports(loaded).guestHistory(1).getCompleted().size());
        assertThrows(IllegalArgumentException.class, () -> loaded.registerPlot(archived.getCampsite(), archived.getCampsite().getAreas().get(0),
                new Plot("p1", PlotType.PITCH, false, 0, 0, 20, 2, new BigDecimal("10"), null)));
    }
    @Test void searchCriteriaAndReassignmentQuoteSurvive() throws Exception {
        Plot old = setup(); Guest guest = system.getGuests().get(0);
        SmartSearchRequest request = new SmartSearchRequest(today.plusDays(1), today.plusDays(3),
                new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal("25")), 3,
                names("Pool"), names("Water"), names("Wi-Fi"), names("View"));
        system.createBooking(guest, system.findBestPlot(request));
        Plot replacement = new Plot("P2", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("20"), null);
        replacement.addFacility(new Facility("Water")); system.registerPlot(old.getCampsite(), old.getCampsite().getAreas().get(0), replacement);
        system.removePlot(old); Booking loaded = roundTrip().getBookings().get(0);
        assertEquals("P2", loaded.getPlot().getId()); assertEquals(new BigDecimal("12.35"), loaded.getAgreedNightlyPrice());
        assertEquals("Water", loaded.getSearchRequest().getRequiredPlotFacilities().get(0));
        assertEquals("Wi-Fi", loaded.getSearchRequest().getPreferredCampsiteFacilities().get(0));
        assertSame(loaded.getPreferences(), loaded.getSearchRequest().getPreferences());
    }
    @Test void preservesAreaAndPlotBookingOrderAfterMoves() throws Exception {
        Plot old = setup(); Campsite site = old.getCampsite(); CampingArea a = site.getAreas().get(0), b = site.getAreas().get(1);
        Plot second = new Plot("P2", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("10"), null);
        system.registerPlot(site, a, second); system.registerPlot(site, b, second);
        book(old, 1, 2); book(second, 3, 4); system.removePlot(old);
        assertEquals(2, second.getBookings().get(0).getId());
        CampsiteSystem loaded = roundTrip(); Plot target = loaded.getCampsites().get(0).getAreas().get(0).getPlots().get(0);
        assertEquals(2, target.getBookings().get(0).getId()); assertEquals(1, target.getBookings().get(1).getId());
        assertEquals(1, loaded.getBookings().get(0).getId());
        assertEquals(1, loaded.getGuests().get(0).getBookingHistory().get(0).getId());
    }
    @Test void generatedIdsContinueAboveSavedExplicitIds() throws Exception {
        Plot plot = setup(); system.registerGuest(new Guest(50, "Other", LocalDate.of(1990, 1, 1), "Contact", ""));
        system.registerBooking(new Booking(80, system.getGuests().get(0), plot, today.plusDays(1), today.plusDays(2),
                new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, new BigDecimal("20")), new BigDecimal("12.35")));
        CampsiteSystem loaded = roundTrip(); assertEquals(51, loaded.createGuest("Next", LocalDate.of(2000, 1, 1), "Contact", "").getId());
        assertEquals(2, loaded.createCampsite("Next", "Address", 0, "Contact").getId());
        assertEquals(81, loaded.createBooking(loaded.getGuests().get(0), loaded.getCampsites().get(0).getAreas().get(0),
                today.plusDays(2), today.plusDays(3), loaded.getBookings().get(0).getPreferences()).getId());
    }
    @Test void refusesOverwriteUntilExplicitlyAllowed() throws Exception {
        Path file = folder.resolve("existing.cbs"); Files.writeString(file, "keep original"); setup();
        assertThrows(IOException.class, () -> SystemSnapshot.save(system, file, false));
        assertEquals("keep original", Files.readString(file));
        SystemSnapshot.save(system, file, true); assertEquals(1, SystemSnapshot.load(file).getCampsites().size());
    }
    @Test void failedSavePreservesExistingFileAndCleansTemporaryFile() throws Exception {
        Path file = folder.resolve("existing.cbs"); Files.writeString(file, "keep original"); setup();
        system.createGuest("Long", LocalDate.of(2000, 1, 1), "Contact", "x".repeat(70000));
        assertThrows(IOException.class, () -> SystemSnapshot.save(system, file, true));
        assertEquals("keep original", Files.readString(file));
        try (var files = Files.list(folder)) { assertEquals(1, files.count()); }
    }
    @Test void sessionOnlyReplacesAfterSuccessfulLoadAndResetLeavesFileAlone() throws Exception {
        setup(); BookingSession session = new BookingSession(system); Path file = folder.resolve("saved.cbs"); session.save(file, false);
        Path invalid = folder.resolve("bad.cbs"); Files.writeString(invalid, "invalid");
        assertThrows(IOException.class, () -> session.load(invalid)); assertSame(system, session.getSystem());
        session.reset(false); assertSame(system, session.getSystem()); session.reset(true);
        assertTrue(session.getSystem().getCampsites().isEmpty()); assertTrue(Files.exists(file));
        session.load(file); assertEquals(1, session.getSystem().getCampsites().size()); assertNotSame(system, session.getSystem());
    }
    @Test void rejectsTruncationTrailingBytesAndIntegrityMismatch() throws Exception {
        setup(); Path file = folder.resolve("saved.cbs"); SystemSnapshot.save(system, file, false); byte[] valid = Files.readAllBytes(file);
        Path bad = folder.resolve("bad.cbs"); Files.write(bad, java.util.Arrays.copyOf(valid, valid.length - 5));
        assertThrows(IOException.class, () -> SystemSnapshot.load(bad));
        Files.write(bad, valid); Files.write(bad, new byte[]{1}, StandardOpenOption.APPEND);
        assertThrows(IOException.class, () -> SystemSnapshot.load(bad));
        valid[valid.length - 1] ^= 1; Files.write(bad, valid); assertThrows(IOException.class, () -> SystemSnapshot.load(bad));
    }
    @Test void rejectsUnsupportedVersionAndNegativeOrExcessiveCounts() throws Exception {
        Path file = folder.resolve("bad.cbs");
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) { out.writeInt(0x43425331); out.writeInt(99); }
        assertThrows(IOException.class, () -> SystemSnapshot.load(file));
        for (int count : new int[]{-1, 100001}) {
            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) { out.writeInt(0x43425331); out.writeInt(1); out.writeInt(count); }
            assertThrows(IOException.class, () -> SystemSnapshot.load(file));
        }
    }
    private void site(DataOutputStream out, long id, int stars) throws IOException {
        out.writeLong(id); out.writeUTF("Site"); out.writeUTF("Address"); out.writeInt(stars); out.writeUTF("Contact");
        out.writeInt(0); out.writeInt(0); // No facilities or areas.
    }
    @Test void rejectsDuplicateIdsAndInvalidDomainFieldsEvenWithValidChecksum() throws Exception {
        for (boolean duplicate : new boolean[]{true, false}) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                out.writeInt(0x43425331); out.writeInt(1); out.writeInt(duplicate ? 2 : 1);
                site(out, 1, duplicate ? 3 : 6); if (duplicate) { site(out, 1, 3); }
                out.writeInt(0); out.writeInt(0); out.writeInt(0);
            }
            Path file = folder.resolve("bad.cbs");
            byte[] body = bytes.toByteArray();
            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
                out.write(body); out.writeUTF(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body)));
            }
            assertThrows(IOException.class, () -> SystemSnapshot.load(file));
        }
    }
    @Test void rejectsTooLargeAndMissingFiles() throws Exception {
        Path missing = folder.resolve("missing.cbs"); assertThrows(IOException.class, () -> SystemSnapshot.load(missing));
        Path huge = folder.resolve("huge.cbs");
        try (RandomAccessFile file = new RandomAccessFile(huge.toFile(), "rw")) { file.setLength(16L * 1024 * 1024 + 1); }
        assertThrows(IOException.class, () -> SystemSnapshot.load(huge));
    }
    private Path rawSnapshot(String defect) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(0x43425331); out.writeInt(1); out.writeInt(1);
            out.writeLong(1); out.writeUTF("Site"); out.writeUTF("Address"); out.writeInt(3); out.writeUTF("Contact");
            out.writeInt(0); out.writeInt(1); out.writeUTF("A"); out.writeUTF("");
            out.writeInt(1); out.writeLong(defect.equals("site") ? 99 : 1); out.writeBoolean(defect.equals("retired"));
            out.writeUTF("P1"); out.writeUTF("PITCH"); out.writeBoolean(false); out.writeInt(0); out.writeInt(0);
            out.writeDouble(30); out.writeInt(4); out.writeUTF("12.35"); out.writeUTF(""); out.writeInt(0);
            int members = defect.equals("orphan") ? 0 : defect.equals("duplicateMember") ? 2 : 1;
            out.writeInt(members);
            for (int j = 0; j < members; j++) { out.writeInt(defect.equals("plot") ? 99 : 0); }
            out.writeInt(1); out.writeLong(1); out.writeUTF("Guest"); out.writeUTF("2000-01-01"); out.writeUTF("Contact"); out.writeUTF("");
            int bookings = defect.equals("overlap") ? 2 : 1; out.writeInt(bookings);
            for (int j = 0; j < bookings; j++) {
                out.writeLong(j + 1); out.writeLong(defect.equals("guest") ? 99 : 1); out.writeInt(0);
                out.writeUTF(defect.equals("date") ? "2030-02-30" : today.plusDays(1).toString()); out.writeUTF(today.plusDays(2).toString());
                out.writeUTF("PITCH"); out.writeInt(2); out.writeBoolean(false); out.writeDouble(0); out.writeInt(0); out.writeUTF("20");
                out.writeUTF("12.35"); out.writeBoolean(false); out.writeBoolean(false);
            }
            out.writeInt(defect.equals("order") ? 0 : bookings);
            if (!defect.equals("order")) { for (int j = 0; j < bookings; j++) { out.writeInt(j); } }
        }
        Path file = folder.resolve("raw.cbs"); byte[] body = bytes.toByteArray();
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
            out.write(body); out.writeUTF(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body)));
        }
        return file;
    }
    @Test void validatesGraphReferencesMembershipsAndOverlapsBeyondChecksum() throws Exception {
        assertEquals(1, SystemSnapshot.load(rawSnapshot("")).getBookings().size());
        for (String defect : new String[]{"site", "plot", "guest", "orphan", "retired", "duplicateMember", "overlap", "order", "date"}) {
            Path invalid = rawSnapshot(defect);
            assertThrows(IOException.class, () -> SystemSnapshot.load(invalid), defect);
        }
    }

}
