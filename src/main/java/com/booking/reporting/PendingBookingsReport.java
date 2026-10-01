package com.booking.reporting;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.time.LocalDate;

/** Pending stays grouped by campsite, area and physical plot at one reference date. */
public final class PendingBookingsReport {
    private final LocalDate asOf;
    private final ListView<CampsiteBookingGroup> campsites;
    private final BookingSummary summary;

    PendingBookingsReport(LocalDate asOf, CustomLinkedList<CampsiteBookingGroup> campsites,
                          BookingSummary summary) {
        this.asOf = asOf;
        this.campsites = new ListView<>(campsites);
        this.summary = summary;
    }

    public LocalDate getAsOf() { return asOf; }
    public ListView<CampsiteBookingGroup> getCampsites() { return campsites; }
    public BookingSummary getSummary() { return summary; }
}
