package com.booking.model;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;
import java.time.LocalDate;

/** Read-only proposal; confirmation validates all references again before mutation. */
public final class PlotRemovalPlan {
    final CampsiteSystem owner;
    private final Plot plot;
    private final LocalDate asOf;
    private final ListView<PlotReassignment> assignments;
    PlotRemovalPlan(CampsiteSystem owner, Plot plot, LocalDate asOf, CustomLinkedList<PlotReassignment> input) {
        this.owner = owner; this.plot = plot; this.asOf = asOf;
        CustomLinkedList<PlotReassignment> copy = new CustomLinkedList<>();
        ListCursor<PlotReassignment> cursor = input.cursor(); while (cursor.hasNext()) { copy.add(cursor.next()); }
        assignments = new ListView<>(copy);
    }
    public Plot getPlot() { return plot; }
    public LocalDate getAsOf() { return asOf; }
    public ListView<PlotReassignment> getAssignments() { return assignments; }
}
