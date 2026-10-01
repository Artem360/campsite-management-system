package com.booking.reporting;

import com.booking.model.CampingArea;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;

/** Read-only report group with a snapshot of its children and unique totals. */
public final class AreaBookingGroup {
    private final CampingArea area;
    private final ListView<PlotBookingGroup> plots;
    private final BookingSummary summary;

    AreaBookingGroup(CampingArea area, CustomLinkedList<PlotBookingGroup> plots, BookingSummary summary) {
        this.area = area;
        this.plots = new ListView<>(plots);
        this.summary = summary;
    }

    public CampingArea getArea() { return area; }
    public ListView<PlotBookingGroup> getPlots() { return plots; }
    public BookingSummary getSummary() { return summary; }
}
