package com.booking.ui;

/** Presentation-only tree value; optional booking ID links back to model operations. */
final class ReportItem {
    private final String title;
    private final String details;
    private final Long bookingId;

    ReportItem(String title, String details, Long bookingId) {
        this.title = title; this.details = details; this.bookingId = bookingId;
    }
    String getDetails() { return details; }
    Long getBookingId() { return bookingId; }
    @Override public String toString() { return title; }
}
