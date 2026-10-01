package com.booking.reporting;

import com.booking.model.*;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import java.time.LocalDate;

/** Builds report snapshots without changing the registered system. */
public final class BookingReports {
    private final CampsiteSystem system;

    public BookingReports(CampsiteSystem system) {
        if (system == null) { throw new IllegalArgumentException("System is required."); }
        this.system = system;
    }

    public Guest findGuest(long guestId) {
        requirePositiveId(guestId);
        ListCursor<Guest> cursor = system.getGuests().cursor();
        while (cursor.hasNext()) {
            Guest guest = cursor.next();
            if (guest.getId() == guestId) { return guest; }
        }
        throw new IllegalArgumentException("Guest ID was not found.");
    }

    public PendingBookingsReport pendingBookings() { return pendingBookings(LocalDate.now()); }

    public PendingBookingsReport pendingBookings(LocalDate asOf) {
        requireDate(asOf);
        CustomLinkedList<CampsiteBookingGroup> groups = new CustomLinkedList<>();
        CustomLinkedList<BookingReportEntry> entries = new CustomLinkedList<>();
        ListCursor<Campsite> cursor = system.getCampsites().cursor();
        while (cursor.hasNext()) {
            groups.add(campsiteGroup(cursor.next(), asOf, entries));
        }
        return new PendingBookingsReport(asOf, groups, new BookingSummary(entries));
    }

    public PendingBookingsReport pendingBookings(long campsiteId) {
        return pendingBookings(campsiteId, LocalDate.now());
    }

    public PendingBookingsReport pendingBookings(long campsiteId, LocalDate asOf) {
        requirePositiveId(campsiteId);
        requireDate(asOf);
        ListCursor<Campsite> cursor = system.getCampsites().cursor();
        while (cursor.hasNext()) {
            Campsite campsite = cursor.next();
            if (campsite.getId() == campsiteId) {
                CustomLinkedList<CampsiteBookingGroup> groups = new CustomLinkedList<>();
                CustomLinkedList<BookingReportEntry> entries = new CustomLinkedList<>();
                groups.add(campsiteGroup(campsite, asOf, entries));
                return new PendingBookingsReport(asOf, groups, new BookingSummary(entries));
            }
        }
        throw new IllegalArgumentException("Campsite ID was not found.");
    }

    private CampsiteBookingGroup campsiteGroup(Campsite campsite, LocalDate asOf,
                                                CustomLinkedList<BookingReportEntry> reportEntries) {
        CustomLinkedList<AreaBookingGroup> areas = new CustomLinkedList<>();
        CustomLinkedList<BookingReportEntry> entries = new CustomLinkedList<>();
        ListCursor<CampingArea> cursor = campsite.getAreas().cursor();
        while (cursor.hasNext()) {
            areas.add(areaGroup(campsite, cursor.next(), asOf, entries));
        }
        append(entries, reportEntries);
        return new CampsiteBookingGroup(campsite, areas, new BookingSummary(entries));
    }

    private AreaBookingGroup areaGroup(Campsite campsite, CampingArea area, LocalDate asOf,
                                        CustomLinkedList<BookingReportEntry> campsiteEntries) {
        CustomLinkedList<PlotBookingGroup> plots = new CustomLinkedList<>();
        CustomLinkedList<BookingReportEntry> entries = new CustomLinkedList<>();
        ListCursor<Plot> cursor = area.getPlots().cursor();
        while (cursor.hasNext()) {
            Plot plot = cursor.next();
            CustomLinkedList<BookingReportEntry> plotEntries = new CustomLinkedList<>();
            ListCursor<Booking> bookings = plot.getBookings().cursor();
            while (bookings.hasNext()) {
                Booking booking = bookings.next();
                if (booking.getStatus(asOf) == BookingStatus.PENDING) {
                    plotEntries.add(new BookingReportEntry(booking, campsite.getId(), asOf));
                }
            }
            plots.add(new PlotBookingGroup(plot, plotEntries, new BookingSummary(plotEntries)));
            append(plotEntries, entries);
        }
        append(entries, campsiteEntries);
        return new AreaBookingGroup(area, plots, new BookingSummary(entries));
    }

    public GuestBookingHistory guestHistory(long guestId) { return guestHistory(guestId, LocalDate.now()); }

    public GuestBookingHistory guestHistory(long guestId, LocalDate asOf) {
        requireDate(asOf);
        Guest guest = findGuest(guestId);
        CustomLinkedList<BookingReportEntry> pending = new CustomLinkedList<>();
        CustomLinkedList<BookingReportEntry> completed = new CustomLinkedList<>();
        CustomLinkedList<BookingReportEntry> cancelled = new CustomLinkedList<>();
        ListCursor<Booking> cursor = guest.getBookingHistory().cursor();
        while (cursor.hasNext()) {
            Booking booking = cursor.next();
            BookingReportEntry entry = new BookingReportEntry(booking, campsiteFor(booking.getPlot()).getId(), asOf);
            switch (entry.getStatus()) {
                case PENDING -> pending.add(entry);
                case COMPLETED -> completed.add(entry);
                case CANCELLED -> cancelled.add(entry);
            }
        }
        return new GuestBookingHistory(guest, asOf, pending, completed, cancelled);
    }

    private Campsite campsiteFor(Plot plot) {
        ListCursor<Campsite> campsites = system.getCampsites().cursor();
        while (campsites.hasNext()) {
            Campsite campsite = campsites.next();
            ListCursor<CampingArea> areas = campsite.getAreas().cursor();
            while (areas.hasNext()) {
                if (areas.next().getPlots().contains(plot)) { return campsite; }
            }
        }
        throw new IllegalStateException("Booking plot has no registered campsite.");
    }

    private void append(CustomLinkedList<BookingReportEntry> source,
                        CustomLinkedList<BookingReportEntry> destination) {
        ListCursor<BookingReportEntry> cursor = source.cursor();
        while (cursor.hasNext()) { destination.add(cursor.next()); }
    }

    private void requirePositiveId(long id) {
        if (id <= 0) { throw new IllegalArgumentException("Identifier must be positive."); }
    }

    private void requireDate(LocalDate date) {
        if (date == null) { throw new IllegalArgumentException("Report date is required."); }
    }
}
