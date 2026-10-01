package com.booking.reporting;

import com.booking.model.Booking;
import com.booking.model.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Immutable report values, including the status at the report's reference date. */
public final class BookingReportEntry {
    private final long bookingId;
    private final long campsiteId;
    private final long guestId;
    private final String guestName;
    private final String plotId;
    private final LocalDate arrival;
    private final LocalDate departure;
    private final int guestCount;
    private final BigDecimal agreedNightlyPrice;
    private final BigDecimal totalStayValue;
    private final BookingStatus status;

    BookingReportEntry(Booking booking, long campsiteId, LocalDate asOf) {
        this.bookingId = booking.getId();
        this.campsiteId = campsiteId;
        this.guestId = booking.getGuest().getId();
        this.guestName = booking.getGuest().getName();
        this.plotId = booking.getPlot().getId();
        this.arrival = booking.getArrival();
        this.departure = booking.getDeparture();
        this.guestCount = booking.getPreferences().getGuestCount();
        this.agreedNightlyPrice = booking.getAgreedNightlyPrice();
        this.totalStayValue = booking.getTotalPrice();
        this.status = booking.getStatus(asOf);
    }

    public long getBookingId() { return bookingId; }

    public long getCampsiteId() { return campsiteId; }

    public long getGuestId() { return guestId; }

    public String getGuestName() { return guestName; }

    public String getPlotId() { return plotId; }

    public LocalDate getArrival() { return arrival; }

    public LocalDate getDeparture() { return departure; }

    public int getGuestCount() { return guestCount; }

    public BigDecimal getAgreedNightlyPrice() { return agreedNightlyPrice; }

    public BigDecimal getTotalStayValue() { return totalStayValue; }

    public BookingStatus getStatus() { return status; }
}
