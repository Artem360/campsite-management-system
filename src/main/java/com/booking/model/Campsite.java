package com.booking.model;

import com.booking.structures.CustomLinkedList;

/** A campsite contains areas and campsite-level facilities. */
public class Campsite {
    private final long id;
    private final String name;
    private final String address;
    private final int stars;
    private final String contactDetails;
    private final CustomLinkedList<CampingArea> areas = new CustomLinkedList<>();
    private final CustomLinkedList<Facility> facilities = new CustomLinkedList<>();

    public Campsite(long id, String name, String address, int stars, String contactDetails) {
        ModelValidation.positive(id, "Campsite ID");
        if (stars < 0 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between zero and five.");
        }
        this.id = id;
        this.name = ModelValidation.requiredText(name, "name");
        this.address = ModelValidation.requiredText(address, "address");
        this.stars = stars;
        this.contactDetails = ModelValidation.requiredText(contactDetails, "contactDetails");
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public int getStars() {
        return stars;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public CustomLinkedList<CampingArea> getAreas() {
        return areas;
    }

    public CustomLinkedList<Facility> getFacilities() {
        return facilities;
    }
}
