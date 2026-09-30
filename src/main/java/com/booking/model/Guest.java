package com.booking.model;

import java.time.LocalDate;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;

/** Guest details and history; history shares the original booking objects. */
public class Guest {
    CampsiteSystem owner;
    private final long id;
    private final String name;
    private final LocalDate dateOfBirth;
    private final String contactDetails;
    private final String notes;
    private final CustomLinkedList<Booking> bookingHistory = new CustomLinkedList<>();

    public Guest(long id, String name, LocalDate dateOfBirth, String contactDetails, String notes) {
        ModelValidation.positive(id, "Guest ID");
        ModelValidation.required(dateOfBirth, "Date of birth");
        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth must not be in the future.");
        }
        this.id = id;
        this.name = ModelValidation.requiredText(name, "name");
        this.dateOfBirth = dateOfBirth;
        this.contactDetails = ModelValidation.requiredText(contactDetails, "contactDetails");
        this.notes = ModelValidation.optionalText(notes);
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public String getNotes() {
        return notes;
    }

    public ListView<Booking> getBookingHistory() {
        return new ListView<>(bookingHistory);
    }
    void addBooking(Booking value) {
        bookingHistory.add(value);
    }
}
