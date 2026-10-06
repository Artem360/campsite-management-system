package com.booking.model;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;
import java.io.*;
import java.math.BigDecimal;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.*;
import java.time.LocalDate;
import java.util.HexFormat;

/** Versioned value records, never Java object deserialization. Custom lists retain identity. */
public final class SystemSnapshot {
    private static final int MAGIC = 0x43425331;
    private static final int VERSION = 1;
    private static final int MAX_COUNT = 100000;
    private static final long MAX_BYTES = 16L * 1024 * 1024;
    private SystemSnapshot() { }

    public static void save(CampsiteSystem system, Path file, boolean allowOverwrite) throws IOException {
        ModelValidation.required(system, "System"); ModelValidation.required(file, "File");
        Path target = file.toAbsolutePath().normalize();
        if (Files.exists(target) && !allowOverwrite) { throw new IOException("Save file exists. Confirm overwrite or choose another path."); }
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), ".campsite-", ".tmp");
        try {
            write(system, temporary);
            // Validate the complete written graph and checksum before publishing the file.
            load(temporary);
            if (allowOverwrite) {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.move(temporary, target); // Refuses an existing destination, including a competing new save.
            }
        } finally { Files.deleteIfExists(temporary); }
    }

    public static CampsiteSystem load(Path file) throws IOException {
        ModelValidation.required(file, "File");
        if (Files.size(file) > MAX_BYTES) { throw new IOException("Snapshot exceeds the 16 MiB limit."); }
        MessageDigest checksum = checksum();
        try (DigestInputStream digest = new DigestInputStream(new BufferedInputStream(Files.newInputStream(file)), checksum);
             DataInputStream in = new DataInputStream(digest)) {
            if (in.readInt() != MAGIC) { throw new IOException("Not a campsite snapshot."); }
            if (in.readInt() != VERSION) { throw new IOException("Unsupported snapshot version."); }
            CampsiteSystem system = new CampsiteSystem();
            readCampsites(in, system);
            CustomLinkedList<SavedPlot> plots = readPlots(in, system);
            readMemberships(in, system, plots);
            readGuests(in, system);
            readBookings(in, system, plots);
            readBookingOrder(in, system, plots);
            digest.on(false);
            String actual = HexFormat.of().formatHex(checksum.digest());
            if (!actual.equals(in.readUTF())) { throw new IOException("Snapshot integrity check failed."); }
            if (in.read() != -1) { throw new IOException("Snapshot has unexpected trailing data."); }
            return system;
        } catch (EOFException exception) {
            throw new IOException("Snapshot is incomplete or truncated.", exception);
        } catch (IllegalArgumentException | java.time.DateTimeException exception) {
            throw new IOException("Invalid snapshot data: " + exception.getMessage(), exception);
        }
    }

    private static void write(CampsiteSystem system, Path file) throws IOException {
        MessageDigest checksum = checksum();
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE);
             DigestOutputStream digest = new DigestOutputStream(new BufferedOutputStream(Channels.newOutputStream(channel)), checksum);
             DataOutputStream out = new DataOutputStream(digest)) {
            out.writeInt(MAGIC); out.writeInt(VERSION);
            writeCampsites(out, system);
            CustomLinkedList<Plot> plots = plotPool(system);
            writePlots(out, plots); writeMemberships(out, system, plots);
            writeGuests(out, system); writeBookings(out, system, plots); writeBookingOrder(out, system, plots);
            digest.on(false); out.writeUTF(HexFormat.of().formatHex(checksum.digest()));
            out.flush(); channel.force(true);
        }
        if (Files.size(file) > MAX_BYTES) { throw new IOException("Snapshot exceeds the 16 MiB limit."); }
    }
    private static MessageDigest checksum() {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException exception) { throw new IllegalStateException("SHA-256 is unavailable.", exception); }
    }
    private static int count(DataInputStream in) throws IOException {
        int count = in.readInt();
        if (count < 0 || count > MAX_COUNT) { throw new IOException("Invalid snapshot record count."); }
        return count;
    }
    private static void count(DataOutputStream out, int count) throws IOException {
        if (count > MAX_COUNT) { throw new IOException("Too many snapshot records in one section."); }
        out.writeInt(count);
    }
    private static void writeFacilities(DataOutputStream out, ListView<Facility> facilities) throws IOException {
        count(out, facilities.size()); ListCursor<Facility> cursor = facilities.cursor();
        while (cursor.hasNext()) { out.writeUTF(cursor.next().getName()); }
    }
    private static CustomLinkedList<Facility> readFacilities(DataInputStream in) throws IOException {
        CustomLinkedList<Facility> values = new CustomLinkedList<>(); int count = count(in);
        for (int i = 0; i < count; i++) { values.add(new Facility(in.readUTF())); } return values;
    }
    private static void writeCampsites(DataOutputStream out, CampsiteSystem system) throws IOException {
        count(out, system.getCampsites().size()); ListCursor<Campsite> sites = system.getCampsites().cursor();
        while (sites.hasNext()) {
            Campsite site = sites.next(); out.writeLong(site.getId()); out.writeUTF(site.getName()); out.writeUTF(site.getAddress());
            out.writeInt(site.getStars()); out.writeUTF(site.getContactDetails()); writeFacilities(out, site.getFacilities());
            count(out, site.getAreas().size()); ListCursor<CampingArea> areas = site.getAreas().cursor();
            while (areas.hasNext()) { CampingArea area = areas.next(); out.writeUTF(area.getId()); out.writeUTF(area.getDescription()); }
        }
    }
    private static void readCampsites(DataInputStream in, CampsiteSystem system) throws IOException {
        int count = count(in);
        for (int i = 0; i < count; i++) {
            Campsite site = new Campsite(in.readLong(), in.readUTF(), in.readUTF(), in.readInt(), in.readUTF());
            system.registerCampsite(site); ListCursor<Facility> facilities = readFacilities(in).cursor();
            while (facilities.hasNext()) { site.addFacility(facilities.next()); }
            int areas = count(in);
            for (int j = 0; j < areas; j++) { system.registerArea(site, new CampingArea(in.readUTF(), in.readUTF())); }
        }
    }
    private static CustomLinkedList<Plot> plotPool(CampsiteSystem system) {
        CustomLinkedList<Plot> plots = new CustomLinkedList<>(); ListCursor<Campsite> sites = system.getCampsites().cursor();
        while (sites.hasNext()) {
            ListCursor<CampingArea> areas = sites.next().getAreas().cursor();
            while (areas.hasNext()) {
                ListCursor<Plot> members = areas.next().getPlots().cursor();
                while (members.hasNext()) { Plot plot = members.next(); if (!plots.contains(plot)) { plots.add(plot); } }
            }
        }
        ListCursor<Plot> archived = system.getRetiredPlots().cursor(); while (archived.hasNext()) { plots.add(archived.next()); }
        return plots;
    }
    private static void writePlots(DataOutputStream out, CustomLinkedList<Plot> plots) throws IOException {
        count(out, plots.size()); ListCursor<Plot> cursor = plots.cursor();
        while (cursor.hasNext()) {
            Plot plot = cursor.next(); out.writeLong(plot.getCampsite().getId()); out.writeBoolean(plot.isRetired());
            out.writeUTF(plot.getId()); out.writeUTF(plot.getType().name()); out.writeBoolean(plot.hasElectricity());
            out.writeInt(plot.getBedrooms()); out.writeInt(plot.getBeds()); out.writeDouble(plot.getAreaSquareMetres());
            out.writeInt(plot.getMaximumGuests()); out.writeUTF(plot.getNightlyPrice().toPlainString()); out.writeUTF(plot.getPhotoUrl());
            writeFacilities(out, plot.getFacilities());
        }
    }
    private static CustomLinkedList<SavedPlot> readPlots(DataInputStream in, CampsiteSystem system) throws IOException {
        CustomLinkedList<SavedPlot> plots = new CustomLinkedList<>(); int count = count(in);
        for (int i = 0; i < count; i++) {
            Campsite site = campsite(system, in.readLong()); boolean retired = in.readBoolean();
            Plot plot = new Plot(in.readUTF(), PlotType.valueOf(in.readUTF()), in.readBoolean(), in.readInt(), in.readInt(),
                    in.readDouble(), in.readInt(), new BigDecimal(in.readUTF()), in.readUTF());
            ListCursor<Facility> facilities = readFacilities(in).cursor(); while (facilities.hasNext()) { plot.addFacility(facilities.next()); }
            plots.add(new SavedPlot(plot, site, retired));
        }
        return plots;
    }
    private static int index(CustomLinkedList<Plot> plots, Plot value) throws IOException {
        int index = 0; ListCursor<Plot> cursor = plots.cursor();
        while (cursor.hasNext()) { if (cursor.next() == value) { return index; } index++; }
        throw new IOException("Plot reference is missing from snapshot pool.");
    }
    private static SavedPlot plot(CustomLinkedList<SavedPlot> plots, int index) throws IOException {
        if (index < 0 || index >= plots.size()) { throw new IOException("Invalid plot reference."); } return plots.get(index);
    }
    private static void writeMemberships(DataOutputStream out, CampsiteSystem system, CustomLinkedList<Plot> plots) throws IOException {
        ListCursor<Campsite> sites = system.getCampsites().cursor();
        while (sites.hasNext()) {
            ListCursor<CampingArea> areas = sites.next().getAreas().cursor();
            while (areas.hasNext()) {
                CampingArea area = areas.next(); count(out, area.getPlots().size()); ListCursor<Plot> members = area.getPlots().cursor();
                while (members.hasNext()) { out.writeInt(index(plots, members.next())); }
            }
        }
    }
    private static void readMemberships(DataInputStream in, CampsiteSystem system, CustomLinkedList<SavedPlot> plots) throws IOException {
        ListCursor<Campsite> sites = system.getCampsites().cursor();
        while (sites.hasNext()) {
            Campsite site = sites.next(); ListCursor<CampingArea> areas = site.getAreas().cursor();
            while (areas.hasNext()) {
                CampingArea area = areas.next(); int members = count(in);
                for (int i = 0; i < members; i++) {
                    SavedPlot saved = plot(plots, in.readInt());
                    if (saved.site != site || saved.retired) { throw new IOException("Invalid campsite or retired plot membership."); }
                    system.registerPlot(site, area, saved.plot);
                }
            }
        }
        ListCursor<SavedPlot> cursor = plots.cursor();
        while (cursor.hasNext()) {
            SavedPlot saved = cursor.next();
            if (saved.retired) { system.restoreArchivedPlot(saved.site, saved.plot); }
            else if (saved.plot.getCampsite() == null) { throw new IOException("Active plot has no area membership."); }
        }
    }
    private static Campsite campsite(CampsiteSystem system, long id) throws IOException {
        ListCursor<Campsite> cursor = system.getCampsites().cursor();
        while (cursor.hasNext()) { Campsite site = cursor.next(); if (site.getId() == id) { return site; } }
        throw new IOException("Unknown campsite reference.");
    }
    private static Guest guest(CampsiteSystem system, long id) throws IOException {
        ListCursor<Guest> cursor = system.getGuests().cursor();
        while (cursor.hasNext()) { Guest guest = cursor.next(); if (guest.getId() == id) { return guest; } }
        throw new IOException("Unknown guest reference.");
    }
    private static void writeGuests(DataOutputStream out, CampsiteSystem system) throws IOException {
        count(out, system.getGuests().size()); ListCursor<Guest> cursor = system.getGuests().cursor();
        while (cursor.hasNext()) {
            Guest guest = cursor.next(); out.writeLong(guest.getId()); out.writeUTF(guest.getName()); out.writeUTF(guest.getDateOfBirth().toString());
            out.writeUTF(guest.getContactDetails()); out.writeUTF(guest.getNotes());
        }
    }
    private static void readGuests(DataInputStream in, CampsiteSystem system) throws IOException {
        int count = count(in);
        for (int i = 0; i < count; i++) {
            system.registerGuest(new Guest(in.readLong(), in.readUTF(), LocalDate.parse(in.readUTF()), in.readUTF(), in.readUTF()));
        }
    }
    private static void writePreferences(DataOutputStream out, BookingPreferences preferences) throws IOException {
        out.writeUTF(preferences.getType().name()); out.writeInt(preferences.getGuestCount()); out.writeBoolean(preferences.isElectricityRequired());
        out.writeDouble(preferences.getMinimumAreaSquareMetres()); out.writeInt(preferences.getMinimumBedrooms());
        out.writeUTF(preferences.getMaximumNightlyPrice().toPlainString());
    }
    private static BookingPreferences readPreferences(DataInputStream in) throws IOException {
        return new BookingPreferences(PlotType.valueOf(in.readUTF()), in.readInt(), in.readBoolean(), in.readDouble(), in.readInt(), new BigDecimal(in.readUTF()));
    }
    private static void writeNames(DataOutputStream out, ListView<String> names) throws IOException {
        count(out, names.size()); ListCursor<String> cursor = names.cursor(); while (cursor.hasNext()) { out.writeUTF(cursor.next()); }
    }
    private static ListView<String> readNames(DataInputStream in) throws IOException {
        int count = count(in); CustomLinkedList<String> names = new CustomLinkedList<>();
        for (int i = 0; i < count; i++) { names.add(in.readUTF()); } return new ListView<>(names);
    }
    private static void writeBookings(DataOutputStream out, CampsiteSystem system, CustomLinkedList<Plot> plots) throws IOException {
        count(out, system.getBookings().size()); ListCursor<Booking> cursor = system.getBookings().cursor();
        while (cursor.hasNext()) {
            Booking booking = cursor.next(); out.writeLong(booking.getId()); out.writeLong(booking.getGuest().getId());
            out.writeInt(index(plots, booking.getPlot())); out.writeUTF(booking.getArrival().toString()); out.writeUTF(booking.getDeparture().toString());
            writePreferences(out, booking.getPreferences()); out.writeUTF(booking.getAgreedNightlyPrice().toPlainString());
            out.writeBoolean(booking.getStatus() == BookingStatus.CANCELLED); SmartSearchRequest search = booking.getSearchRequest();
            out.writeBoolean(search != null);
            if (search != null) {
                out.writeInt(search.getMinimumStars()); writeNames(out, search.getRequiredCampsiteFacilities()); writeNames(out, search.getRequiredPlotFacilities());
                writeNames(out, search.getPreferredCampsiteFacilities()); writeNames(out, search.getPreferredPlotFacilities());
            }
        }
    }
    private static void readBookings(DataInputStream in, CampsiteSystem system, CustomLinkedList<SavedPlot> plots) throws IOException {
        int count = count(in);
        for (int i = 0; i < count; i++) {
            long id = in.readLong(); Guest guest = guest(system, in.readLong()); Plot plot = plot(plots, in.readInt()).plot;
            LocalDate arrival = LocalDate.parse(in.readUTF()), departure = LocalDate.parse(in.readUTF());
            BookingPreferences preferences = readPreferences(in); BigDecimal quote = new BigDecimal(in.readUTF()); boolean cancelled = in.readBoolean();
            SmartSearchRequest search = null;
            if (in.readBoolean()) { search = new SmartSearchRequest(arrival, departure, preferences, in.readInt(), readNames(in), readNames(in), readNames(in), readNames(in)); }
            system.restoreBooking(new Booking(id, guest, plot, arrival, departure, preferences, quote, search), cancelled);
        }
    }
    private static int bookingIndex(CampsiteSystem system, Booking booking) throws IOException {
        int index = 0; ListCursor<Booking> cursor = system.getBookings().cursor();
        while (cursor.hasNext()) { if (cursor.next() == booking) { return index; } index++; }
        throw new IOException("Missing booking reference.");
    }
    private static void writeBookingOrder(DataOutputStream out, CampsiteSystem system, CustomLinkedList<Plot> plots) throws IOException {
        ListCursor<Plot> cursor = plots.cursor();
        while (cursor.hasNext()) {
            Plot plot = cursor.next(); count(out, plot.getBookings().size()); ListCursor<Booking> bookings = plot.getBookings().cursor();
            while (bookings.hasNext()) { out.writeInt(bookingIndex(system, bookings.next())); }
        }
    }
    private static void readBookingOrder(DataInputStream in, CampsiteSystem system, CustomLinkedList<SavedPlot> plots) throws IOException {
        ListCursor<SavedPlot> cursor = plots.cursor();
        while (cursor.hasNext()) {
            Plot plot = cursor.next().plot; int count = count(in);
            if (count != plot.getBookings().size()) { throw new IOException("Incomplete plot booking links."); }
            CustomLinkedList<Booking> order = new CustomLinkedList<>();
            for (int i = 0; i < count; i++) {
                int index = in.readInt();
                if (index < 0 || index >= system.getBookings().size()) { throw new IOException("Invalid booking reference."); }
                Booking booking = system.getBookings().get(index);
                if (booking.getPlot() != plot || order.contains(booking)) { throw new IOException("Duplicate or wrong plot booking link."); }
                order.add(booking);
            }
            plot.restoreBookingOrder(new ListView<>(order));
        }
    }
    private static final class SavedPlot {
        final Plot plot; final Campsite site; final boolean retired;
        SavedPlot(Plot plot, Campsite site, boolean retired) { this.plot = plot; this.site = site; this.retired = retired; }
    }
}
