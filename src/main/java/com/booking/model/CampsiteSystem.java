package com.booking.model;

import java.time.LocalDate;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;

/** Owns registration so relationships cannot be changed independently. */
public class CampsiteSystem {
    private final CustomLinkedList<Campsite> campsites = new CustomLinkedList<>();
    private final CustomLinkedList<Guest> guests = new CustomLinkedList<>();
    private final CustomLinkedList<Booking> bookings = new CustomLinkedList<>();

    public ListView<Campsite> getCampsites() { return new ListView<>(campsites); }
    public ListView<Guest> getGuests() { return new ListView<>(guests); }
    public ListView<Booking> getBookings() { return new ListView<>(bookings); }

    public void registerCampsite(Campsite campsite) {
        ModelValidation.required(campsite, "Campsite");
        if (campsite.owner != null) { throw invalid("Campsite already belongs to a system."); }
        ListCursor<Campsite> cursor = campsites.cursor();
        while (cursor.hasNext()) {
            if (cursor.next().getId() == campsite.getId()) { throw invalid("Duplicate campsite ID."); }
        }
        campsites.add(campsite);
        campsite.owner = this;
    }

    public void registerGuest(Guest guest) {
        ModelValidation.required(guest, "Guest");
        if (guest.owner != null) { throw invalid("Guest already belongs to a system."); }
        ListCursor<Guest> cursor = guests.cursor();
        while (cursor.hasNext()) {
            if (cursor.next().getId() == guest.getId()) { throw invalid("Duplicate guest ID."); }
        }
        guests.add(guest);
        guest.owner = this;
    }

    public void registerArea(Campsite campsite, CampingArea area) {
        requireCampsite(campsite);
        ModelValidation.required(area, "Area");
        if (area.owner != null) { throw invalid("Area already belongs to a campsite."); }
        ListCursor<CampingArea> cursor = campsite.getAreas().cursor();
        while (cursor.hasNext()) {
            if (cursor.next().getId().equalsIgnoreCase(area.getId())) { throw invalid("Duplicate area ID."); }
        }
        campsite.addArea(area);
        area.owner = campsite;
    }

    /** The same physical plot may be referenced by several zones of its campsite. */
    public void registerPlot(Campsite campsite, CampingArea area, Plot plot) {
        requireCampsite(campsite);
        ModelValidation.required(area, "Area");
        ModelValidation.required(plot, "Plot");
        if (area.owner != campsite || !campsite.getAreas().contains(area)) {
            throw invalid("Area must be registered in this campsite.");
        }
        if (plot.owner != null && plot.owner != campsite) { throw invalid("Plot belongs to another campsite."); }
        if (area.getPlots().contains(plot)) { throw invalid("Plot is already in this area."); }
        ListCursor<CampingArea> areas = campsite.getAreas().cursor();
        while (areas.hasNext()) {
            ListCursor<Plot> plots = areas.next().getPlots().cursor();
            while (plots.hasNext()) {
                Plot existing = plots.next();
                if (existing != plot && existing.getId().equalsIgnoreCase(plot.getId())) {
                    throw invalid("Plot ID must be unique throughout the campsite.");
                }
            }
        }
        area.addPlot(plot);
        plot.owner = campsite;
    }

    public void registerBooking(Booking booking) { registerBooking(booking, LocalDate.now()); }

    /** Checks all business rules before updating the three shared references. */
    public void registerBooking(Booking booking, LocalDate today) {
        ModelValidation.required(booking, "Booking");
        ModelValidation.required(today, "Today");
        Guest guest = booking.getGuest();
        Plot plot = booking.getPlot();
        if (guest.owner != this || plot.owner == null || plot.owner.owner != this) {
            throw invalid("Guest and plot must be registered in this system.");
        }
        if (booking.getStatus(today) != BookingStatus.PENDING) { throw invalid("Booking has already ended or been cancelled."); }
        ListCursor<Booking> registered = bookings.cursor();
        while (registered.hasNext()) {
            if (registered.next().getId() == booking.getId()) { throw invalid("Duplicate booking ID."); }
        }
        requireMatch(booking);
        ListCursor<Booking> existing = plot.getBookings().cursor();
        while (existing.hasNext()) {
            Booking other = existing.next();
            if (other.getStatus(today) != BookingStatus.CANCELLED
                    && booking.getArrival().isBefore(other.getDeparture())
                    && other.getArrival().isBefore(booking.getDeparture())) {
                throw invalid("Plot already has an overlapping booking.");
            }
        }
        bookings.add(booking);
        guest.addBooking(booking);
        plot.addBooking(booking);
    }

    private void requireMatch(Booking booking) {
        Plot plot = booking.getPlot();
        BookingPreferences requested = booking.getPreferences();
        if (plot.getType() != requested.getType()
                || plot.getMaximumGuests() < requested.getGuestCount()
                || (requested.isElectricityRequired() && !plot.hasElectricity())
                || plot.getAreaSquareMetres() < requested.getMinimumAreaSquareMetres()
                || plot.getBedrooms() < requested.getMinimumBedrooms()
                || booking.getAgreedNightlyPrice().compareTo(requested.getMaximumNightlyPrice()) > 0) {
            throw invalid("Plot or agreed nightly price does not meet the booking preferences.");
        }
    }

    public void cancelBooking(Booking booking) { cancelBooking(booking, LocalDate.now()); }

    public void cancelBooking(Booking booking, LocalDate today) {
        ModelValidation.required(booking, "Booking");
        ModelValidation.required(today, "Today");
        if (!bookings.contains(booking)) { throw invalid("Booking must be registered in this system."); }
        if (booking.getStatus(today) != BookingStatus.PENDING) { throw invalid("Only unfinished bookings can be cancelled."); }
        booking.cancel();
    }

    private void requireCampsite(Campsite campsite) {
        ModelValidation.required(campsite, "Campsite");
        if (campsite.owner != this) { throw invalid("Campsite must be registered in this system."); }
    }

    private IllegalArgumentException invalid(String message) { return new IllegalArgumentException(message); }
}
