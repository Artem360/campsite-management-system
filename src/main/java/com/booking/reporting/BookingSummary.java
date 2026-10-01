package com.booking.reporting;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import java.math.BigDecimal;

/** Unique bookings and guests; stay values are not payments or realised revenue. */
public final class BookingSummary {
    private final int bookingCount;
    private final int uniqueGuestCount;
    private final long bookedGuestPlaces;
    private final BigDecimal totalStayValue;

    BookingSummary(CustomLinkedList<BookingReportEntry> entries) {
        CustomLinkedList<Long> bookingIds = new CustomLinkedList<>();
        CustomLinkedList<Long> guestIds = new CustomLinkedList<>();
        long places = 0;
        BigDecimal value = new BigDecimal("0.00");
        ListCursor<BookingReportEntry> cursor = entries.cursor();
        while (cursor.hasNext()) {
            BookingReportEntry entry = cursor.next();
            if (!bookingIds.contains(entry.getBookingId())) {
                bookingIds.add(entry.getBookingId());
                if (!guestIds.contains(entry.getGuestId())) { guestIds.add(entry.getGuestId()); }
                places += entry.getGuestCount();
                value = value.add(entry.getTotalStayValue());
            }
        }
        bookingCount = bookingIds.size();
        uniqueGuestCount = guestIds.size();
        bookedGuestPlaces = places;
        totalStayValue = value;
    }

    public int getBookingCount() { return bookingCount; }
    public int getUniqueGuestCount() { return uniqueGuestCount; }
    public long getBookedGuestPlaces() { return bookedGuestPlaces; }
    public BigDecimal getTotalStayValue() { return totalStayValue; }
}
