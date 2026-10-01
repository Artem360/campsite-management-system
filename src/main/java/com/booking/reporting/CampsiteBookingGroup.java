package com.booking.reporting;

import com.booking.model.Campsite;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;

/** Read-only report group with a snapshot of its children and unique totals. */
public final class CampsiteBookingGroup {
    private final Campsite campsite;
    private final ListView<AreaBookingGroup> areas;
    private final BookingSummary summary;

    CampsiteBookingGroup(Campsite campsite, CustomLinkedList<AreaBookingGroup> areas, BookingSummary summary) {
        this.campsite = campsite;
        this.areas = new ListView<>(areas);
        this.summary = summary;
    }

    public Campsite getCampsite() { return campsite; }
    public ListView<AreaBookingGroup> getAreas() { return areas; }
    public BookingSummary getSummary() { return summary; }
}
