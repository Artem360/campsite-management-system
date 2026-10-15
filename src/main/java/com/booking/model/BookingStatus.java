package com.booking.model;

/** Cancellation is explicit; pending/completed status is derived from the departure date. */
public enum BookingStatus {
    PENDING,
    COMPLETED,
    CANCELLED
}
