package com.booking.model;

import java.time.LocalDate;
import java.math.BigDecimal;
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

    /** Construct and register a campsite with the next system-local numeric ID. */
    public Campsite createCampsite(String name, String address, int stars, String contactDetails) {
        long maximum = 0;
        ListCursor<Campsite> cursor = campsites.cursor();
        while (cursor.hasNext()) {
            long id = cursor.next().getId();
            if (id > maximum) { maximum = id; }
        }
        Campsite campsite = new Campsite(nextId(maximum, "Campsite"), name, address, stars, contactDetails);
        registerCampsite(campsite);
        return campsite;
    }

    /** Construct and register a guest; failed validation never consumes an ID. */
    public Guest createGuest(String name, LocalDate dateOfBirth, String contactDetails, String notes) {
        long maximum = 0;
        ListCursor<Guest> cursor = guests.cursor();
        while (cursor.hasNext()) {
            long id = cursor.next().getId();
            if (id > maximum) { maximum = id; }
        }
        Guest guest = new Guest(nextId(maximum, "Guest"), name, dateOfBirth, contactDetails, notes);
        registerGuest(guest);
        return guest;
    }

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
        if (!matches(plot, booking.getPreferences(), booking.getAgreedNightlyPrice())) {
            throw invalid("Plot or agreed nightly price does not meet the booking preferences.");
        }
        if (!isAvailable(plot, booking.getArrival(), booking.getDeparture(), today)) {
            throw invalid("Plot already has an overlapping booking.");
        }
        bookings.add(booking);
        guest.addBooking(booking);
        plot.addBooking(booking);
    }

    /** Selects the first matching free plot in the area's insertion order. */
    public Booking createBooking(Guest guest, CampingArea area, LocalDate arrival,
                                 LocalDate departure, BookingPreferences preferences) {
        return createBooking(guest, area, arrival, departure, preferences, LocalDate.now());
    }

    public Booking createBooking(Guest guest, CampingArea area, LocalDate arrival,
                                 LocalDate departure, BookingPreferences preferences, LocalDate today) {
        ModelValidation.required(guest, "Guest");
        ModelValidation.required(area, "Area");
        ModelValidation.required(arrival, "Arrival");
        ModelValidation.required(departure, "Departure");
        ModelValidation.required(preferences, "Preferences");
        ModelValidation.required(today, "Today");
        if (guest.owner != this || area.owner == null || area.owner.owner != this) {
            throw invalid("Guest and selected area must be registered in this system.");
        }
        if (!departure.isAfter(arrival)) { throw invalid("Departure must be after arrival."); }
        if (!departure.isAfter(today)) { throw invalid("Requested stay has already ended."); }

        ListCursor<Plot> plots = area.getPlots().cursor();
        while (plots.hasNext()) {
            Plot plot = plots.next();
            if (matches(plot, preferences, plot.getNightlyPrice())
                    && isAvailable(plot, arrival, departure, today)) {
                Booking booking = new Booking(nextBookingId(), guest, plot, arrival, departure,
                        preferences, plot.getNightlyPrice());
                registerBooking(booking, today);
                return booking;
            }
        }
        throw invalid("No available plot in the selected area meets all booking requirements.");
    }

    private long nextBookingId() {
        long maximum = 0;
        ListCursor<Booking> cursor = bookings.cursor();
        while (cursor.hasNext()) {
            long id = cursor.next().getId();
            if (id > maximum) { maximum = id; }
        }
        return nextId(maximum, "Booking");
    }

    private long nextId(long maximum, String entity) {
        if (maximum == Long.MAX_VALUE) { throw invalid("No further " + entity + " IDs are available."); }
        return maximum + 1;
    }

    private boolean matches(Plot plot, BookingPreferences requested, BigDecimal nightlyPrice) {
        return plot.getType() == requested.getType()
                && plot.getMaximumGuests() >= requested.getGuestCount()
                && (!requested.isElectricityRequired() || plot.hasElectricity())
                && plot.getAreaSquareMetres() >= requested.getMinimumAreaSquareMetres()
                && plot.getBedrooms() >= requested.getMinimumBedrooms()
                && nightlyPrice.compareTo(requested.getMaximumNightlyPrice()) <= 0;
    }

    private boolean isAvailable(Plot plot, LocalDate arrival, LocalDate departure, LocalDate today) {
        ListCursor<Booking> cursor = plot.getBookings().cursor();
        while (cursor.hasNext()) {
            Booking existing = cursor.next();
            if (existing.getStatus(today) != BookingStatus.CANCELLED
                    && arrival.isBefore(existing.getDeparture())
                    && existing.getArrival().isBefore(departure)) {
                return false;
            }
        }
        return true;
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
