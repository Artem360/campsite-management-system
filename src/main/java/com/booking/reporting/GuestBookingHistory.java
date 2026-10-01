package com.booking.reporting;

import com.booking.model.Guest;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.time.LocalDate;

/** Read-only guest history, separated by status at one reference date. */
public final class GuestBookingHistory {
    private final Guest guest;
    private final LocalDate asOf;
    private final ListView<BookingReportEntry> pending;
    private final ListView<BookingReportEntry> completed;
    private final ListView<BookingReportEntry> cancelled;
    private final BookingSummary pendingSummary;
    private final BookingSummary completedSummary;
    private final BookingSummary cancelledSummary;

    GuestBookingHistory(Guest guest, LocalDate asOf, CustomLinkedList<BookingReportEntry> pending,
                        CustomLinkedList<BookingReportEntry> completed,
                        CustomLinkedList<BookingReportEntry> cancelled) {
        this.guest = guest;
        this.asOf = asOf;
        this.pending = new ListView<>(pending);
        this.completed = new ListView<>(completed);
        this.cancelled = new ListView<>(cancelled);
        this.pendingSummary = new BookingSummary(pending);
        this.completedSummary = new BookingSummary(completed);
        this.cancelledSummary = new BookingSummary(cancelled);
    }

    public Guest getGuest() { return guest; }
    public LocalDate getAsOf() { return asOf; }
    public ListView<BookingReportEntry> getPending() { return pending; }
    public ListView<BookingReportEntry> getCompleted() { return completed; }
    public ListView<BookingReportEntry> getCancelled() { return cancelled; }
    public BookingSummary getPendingSummary() { return pendingSummary; }
    public BookingSummary getCompletedSummary() { return completedSummary; }
    public BookingSummary getCancelledSummary() { return cancelledSummary; }
}
