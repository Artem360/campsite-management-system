package com.booking.model;

/** One proposed move. Identity, dates, preferences and agreed price stay unchanged. */
public final class PlotReassignment {
    private final Booking booking;
    private final Plot replacement;
    PlotReassignment(Booking booking, Plot replacement) { this.booking = booking; this.replacement = replacement; }
    public Booking getBooking() { return booking; }
    public Plot getReplacement() { return replacement; }
}
