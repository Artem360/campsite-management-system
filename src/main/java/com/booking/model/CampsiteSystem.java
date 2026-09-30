package com.booking.model;

import com.booking.structures.CustomLinkedList;

/** Top-level custom storage; registration and ID generation come in Step 3. */
public class CampsiteSystem {
    private final CustomLinkedList<Campsite> campsites = new CustomLinkedList<>();
    private final CustomLinkedList<Guest> guests = new CustomLinkedList<>();

    public CustomLinkedList<Campsite> getCampsites() {
        return campsites;
    }

    public CustomLinkedList<Guest> getGuests() {
        return guests;
    }
}
