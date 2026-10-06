package com.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A booking record; construction alone does not reserve or register a plot. */
public class Booking {
    private boolean cancelled;
    private final long id;
    private final Guest guest;
    private Plot plot;
    private final LocalDate arrival;
    private final LocalDate departure;
    private final BookingPreferences preferences;
    private final BigDecimal agreedNightlyPrice;
    private final SmartSearchRequest searchRequest;

    public Booking(
            long id,
            Guest guest,
            Plot plot,
            LocalDate arrival,
            LocalDate departure,
            BookingPreferences preferences,
            BigDecimal agreedNightlyPrice) {
        this(id, guest, plot, arrival, departure, preferences, agreedNightlyPrice, null);
    }

    Booking(long id, Guest guest, Plot plot, LocalDate arrival, LocalDate departure,
            BookingPreferences preferences, BigDecimal agreedNightlyPrice, SmartSearchRequest searchRequest) {
        this.searchRequest = searchRequest;
        ModelValidation.positive(id, "Booking ID");
        ModelValidation.required(guest, "Guest");
        ModelValidation.required(plot, "Plot");
        ModelValidation.required(arrival, "Arrival");
        ModelValidation.required(departure, "Departure");
        ModelValidation.required(preferences, "Preferences");
        if (!departure.isAfter(arrival)) {
            throw new IllegalArgumentException("Departure must be after arrival.");
        }
        this.id = id;
        this.guest = guest;
        this.plot = plot;
        this.arrival = arrival;
        this.departure = departure;
        this.preferences = preferences;
        this.agreedNightlyPrice = ModelValidation.money(agreedNightlyPrice, "Agreed nightly price");
    }

    /** Null for area-only bookings; otherwise preserves the original search constraints. */
    public SmartSearchRequest getSearchRequest() { return searchRequest; }

    public long getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    void reassign(Plot replacement) { plot = replacement; }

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
        return getStatus(LocalDate.now());
    }

    /** Departure is exclusive; no scheduler is needed to update stored records. */
    public BookingStatus getStatus(LocalDate today) {
        ModelValidation.required(today, "Today");
        if (cancelled) { return BookingStatus.CANCELLED; }
        return today.isBefore(departure) ? BookingStatus.PENDING : BookingStatus.COMPLETED;
    }

    void cancel() {
        cancelled = true;
    }

    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(arrival, departure);
    }

    public BigDecimal getTotalPrice() {
        return agreedNightlyPrice.multiply(BigDecimal.valueOf(getNumberOfNights()));
    }
}
