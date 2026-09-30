package com.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A booking record; construction alone does not reserve or register a plot. */
public class Booking {
    private final BookingStatus status = BookingStatus.PENDING;
    private final long id;
    private final Guest guest;
    private final Plot plot;
    private final LocalDate arrival;
    private final LocalDate departure;
    private final BookingPreferences preferences;
    private final BigDecimal agreedNightlyPrice;

    public Booking(
            long id,
            Guest guest,
            Plot plot,
            LocalDate arrival,
            LocalDate departure,
            BookingPreferences preferences,
            BigDecimal agreedNightlyPrice) {
        ModelValidation.positive(id, "Booking ID");
        ModelValidation.required(guest, "Guest");
        ModelValidation.required(plot, "Plot");
        ModelValidation.required(arrival, "Arrival");
        ModelValidation.required(departure, "Departure");
        ModelValidation.required(preferences, "Preferences");
        ModelValidation.money(agreedNightlyPrice, "Agreed nightly price");
        if (!departure.isAfter(arrival)) {
            throw new IllegalArgumentException("Departure must be after arrival.");
        }
        this.id = id;
        this.guest = guest;
        this.plot = plot;
        this.arrival = arrival;
        this.departure = departure;
        this.preferences = preferences;
        this.agreedNightlyPrice = agreedNightlyPrice;
    }

    public long getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Plot getPlot() {
        return plot;
    }

    public LocalDate getArrival() {
        return arrival;
    }

    public LocalDate getDeparture() {
        return departure;
    }

    public BookingPreferences getPreferences() {
        return preferences;
    }

    public BigDecimal getAgreedNightlyPrice() {
        return agreedNightlyPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(arrival, departure);
    }

    public BigDecimal getTotalPrice() {
        return agreedNightlyPrice.multiply(BigDecimal.valueOf(getNumberOfNights()));
    }
}
