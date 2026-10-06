package com.booking.model;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;

/** An area groups plots; its ID is unique within its campsite. */
public class CampingArea {
    Campsite owner;
    private final String id;
    private final String description;
    private final CustomLinkedList<Plot> plots = new CustomLinkedList<>();

    public CampingArea(String id, String description) {
        this.id = ModelValidation.requiredText(id, "id");
        this.description = ModelValidation.optionalText(description);
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public ListView<Plot> getPlots() {
        return new ListView<>(plots);
    }
    void removePlot(Plot value) { plots.remove(value); }

    void addPlot(Plot value) {
        plots.add(value);
    }
}
