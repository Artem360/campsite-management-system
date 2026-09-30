package com.booking.model;

import com.booking.structures.CustomLinkedList;

/** An area groups plots; its ID will be unique within its campsite. */
public class CampingArea {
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

    public CustomLinkedList<Plot> getPlots() {
        return plots;
    }
}
