package com.booking.reporting;

import com.booking.model.Plot;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;

/** Read-only report group with a snapshot of its children and unique totals. */
public final class PlotBookingGroup {
    private final Plot plot;
    private final ListView<BookingReportEntry> bookings;
    private final BookingSummary summary;

    PlotBookingGroup(Plot plot, CustomLinkedList<BookingReportEntry> bookings, BookingSummary summary) {
        this.plot = plot;
        this.bookings = new ListView<>(bookings);
        this.summary = summary;
    }

    public Plot getPlot() { return plot; }
    public ListView<BookingReportEntry> getBookings() { return bookings; }
    public BookingSummary getSummary() { return summary; }
}
