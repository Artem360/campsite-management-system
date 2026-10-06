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
    private final CustomLinkedList<Plot> retiredPlots = new CustomLinkedList<>();
    private final CustomLinkedList<Booking> bookings = new CustomLinkedList<>();

    public ListView<Plot> getRetiredPlots() { return new ListView<>(retiredPlots); }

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
        if (plot.isRetired()) { throw invalid("Retired plots cannot be registered again."); }
        ListCursor<Plot> archived = retiredPlots.cursor();
        while (archived.hasNext()) {
            Plot previous = archived.next();
            if (previous.owner == campsite && previous.getId().equalsIgnoreCase(plot.getId())) {
                throw invalid("Plot ID is reserved by retired history in this campsite.");
            }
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
        linkBooking(booking, today, false);
    }

    /** Only the snapshot reader may restore historical/cancelled registrations. */
    void restoreBooking(Booking booking, boolean cancelled) {
        if (cancelled) { booking.cancel(); }
        linkBooking(booking, LocalDate.now(), true);
    }

    private void linkBooking(Booking booking, LocalDate today, boolean restoring) {
        ModelValidation.required(booking, "Booking");
        ModelValidation.required(today, "Today");
        Guest guest = booking.getGuest();
        Plot plot = booking.getPlot();
        if (guest.owner != this || plot.owner == null || plot.owner.owner != this
                || (plot.isRetired() && (!restoring || booking.getStatus(today) == BookingStatus.PENDING))) {
            throw invalid("Guest and plot must be registered in this system.");
        }
        if (!restoring && booking.getStatus(today) != BookingStatus.PENDING) { throw invalid("Booking has already ended or been cancelled."); }
        ListCursor<Booking> registered = bookings.cursor();
        while (registered.hasNext()) {
            if (registered.next().getId() == booking.getId()) { throw invalid("Duplicate booking ID."); }
        }
        if (!matches(plot, booking.getPreferences(), booking.getAgreedNightlyPrice())) {
            throw invalid("Plot or agreed nightly price does not meet the booking preferences.");
        }
        SmartSearchRequest search = booking.getSearchRequest();
        if (search != null && (!search.getArrival().equals(booking.getArrival()) || !search.getDeparture().equals(booking.getDeparture())
                || !matchesSite(plot.owner, search)
                || facilityMatches(plot.getFacilities(), search.getRequiredPlotFacilities()) != search.getRequiredPlotFacilities().size())) {
            throw invalid("Stored search requirements do not match the booking plot or dates.");
        }
        if (booking.getStatus(today) != BookingStatus.CANCELLED
                && !isAvailable(plot, booking.getArrival(), booking.getDeparture(), today)) {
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

    public SmartSearchResult findBestPlot(SmartSearchRequest request) {
        return findBestPlot(request, LocalDate.now());
    }

    /** Read-only search across all sites, considering each physical plot once. */
    public SmartSearchResult findBestPlot(SmartSearchRequest request, LocalDate today) {
        requireSearchDates(request, today);
        SmartSearchResult best = null;
        CustomLinkedList<Plot> visited = new CustomLinkedList<>();
        ListCursor<Campsite> sites = campsites.cursor();
        while (sites.hasNext()) {
            Campsite site = sites.next();
            if (!matchesSite(site, request)) { continue; }
            ListCursor<CampingArea> areas = site.getAreas().cursor();
            while (areas.hasNext()) {
                CampingArea area = areas.next(); ListCursor<Plot> plots = area.getPlots().cursor();
                while (plots.hasNext()) {
                    Plot plot = plots.next();
                    if (visited.contains(plot)) { continue; }
                    visited.add(plot);
                    if (!matchesSearchPlot(plot, request)
                            || !isAvailable(plot, request.getArrival(), request.getDeparture(), today)) { continue; }
                    int score = facilityMatches(site.getFacilities(), request.getPreferredCampsiteFacilities())
                            + facilityMatches(plot.getFacilities(), request.getPreferredPlotFacilities());
                    if (best == null || score > best.getPreferenceScore()
                            || (score == best.getPreferenceScore() && plot.getNightlyPrice().compareTo(best.getNightlyPrice()) < 0)) {
                        String matched = matchedNames("campsite", site.getFacilities(), request.getPreferredCampsiteFacilities())
                                + matchedNames("plot", plot.getFacilities(), request.getPreferredPlotFacilities());
                        best = new SmartSearchResult(this, request, site, area, plot, score, matched.isEmpty() ? "none" : matched);
                    }
                }
            }
        }
        if (best == null) { throw invalid("No available plot across the campsites meets all search requirements."); }
        return best;
    }

    public Booking createBooking(Guest guest, SmartSearchResult result) {
        return createBooking(guest, result, LocalDate.now());
    }

    /** Reserve exactly the reviewed plot; never silently substitute a stale preview. */
    public Booking createBooking(Guest guest, SmartSearchResult result, LocalDate today) {
        ModelValidation.required(guest, "Guest"); ModelValidation.required(result, "Search result");
        if (guest.owner != this || result.owner != this) { throw invalid("Guest and search result must belong to this system."); }
        SmartSearchRequest request = result.getRequest(); requireSearchDates(request, today);
        if (result.getCampsite().owner != this || result.getArea().owner != result.getCampsite()
                || !result.getArea().getPlots().contains(result.getPlot())
                || !matchesSite(result.getCampsite(), request) || !matchesSearchPlot(result.getPlot(), request)
                || result.getNightlyPrice().compareTo(result.getPlot().getNightlyPrice()) != 0) {
            throw invalid("Search result is no longer valid. Search again.");
        }
        Booking booking = new Booking(nextBookingId(), guest, result.getPlot(), request.getArrival(),
                request.getDeparture(), request.getPreferences(), result.getNightlyPrice(), request);
        registerBooking(booking, today);
        return booking;
    }

    private void requireSearchDates(SmartSearchRequest request, LocalDate today) {
        ModelValidation.required(request, "Search request"); ModelValidation.required(today, "Today");
        if (!request.getDeparture().isAfter(today)) { throw invalid("Requested stay has already ended."); }
    }
    private boolean matchesSite(Campsite site, SmartSearchRequest request) {
        return site.getStars() >= request.getMinimumStars()
                && facilityMatches(site.getFacilities(), request.getRequiredCampsiteFacilities()) == request.getRequiredCampsiteFacilities().size();
    }
    private boolean matchesSearchPlot(Plot plot, SmartSearchRequest request) {
        return matches(plot, request.getPreferences(), plot.getNightlyPrice())
                && facilityMatches(plot.getFacilities(), request.getRequiredPlotFacilities()) == request.getRequiredPlotFacilities().size();
    }
    private boolean hasFacility(ListView<Facility> facilities, String name) {
        ListCursor<Facility> cursor = facilities.cursor();
        while (cursor.hasNext()) { if (cursor.next().getName().equalsIgnoreCase(name)) { return true; } }
        return false;
    }
    private int facilityMatches(ListView<Facility> facilities, ListView<String> requested) {
        int count = 0; ListCursor<String> cursor = requested.cursor();
        while (cursor.hasNext()) { if (hasFacility(facilities, cursor.next())) { count++; } }
        return count;
    }
    private String matchedNames(String level, ListView<Facility> facilities, ListView<String> requested) {
        StringBuilder names = new StringBuilder(); ListCursor<String> cursor = requested.cursor();
        while (cursor.hasNext()) {
            String name = cursor.next();
            if (hasFacility(facilities, name)) { names.append(level).append(": ").append(name).append("; "); }
        }
        return names.toString();
    }

    void restoreArchivedPlot(Campsite site, Plot plot) {
        requireCampsite(site); ModelValidation.required(plot, "Archived plot");
        if (plot.owner != null) { throw invalid("Archived plot must not have active memberships."); }
        ListCursor<CampingArea> areas = site.getAreas().cursor();
        while (areas.hasNext()) {
            ListCursor<Plot> active = areas.next().getPlots().cursor();
            while (active.hasNext()) {
                if (active.next().getId().equalsIgnoreCase(plot.getId())) { throw invalid("Duplicate archived plot ID."); }
            }
        }
        ListCursor<Plot> archived = retiredPlots.cursor();
        while (archived.hasNext()) {
            Plot previous = archived.next();
            if (previous.owner == site && previous.getId().equalsIgnoreCase(plot.getId())) { throw invalid("Duplicate archived plot ID."); }
        }
        plot.owner = site; plot.retire(); retiredPlots.add(plot);
    }

    public PlotRemovalPlan planPlotRemoval(Plot plot) { return planPlotRemoval(plot, LocalDate.now()); }

    /** Build the entire proposal without changing memberships or reservations. */
    public PlotRemovalPlan planPlotRemoval(Plot plot, LocalDate today) {
        requireActivePlot(plot); ModelValidation.required(today, "Today");
        CustomLinkedList<Plot> candidates = replacementPlots(plot);
        CustomLinkedList<PlotReassignment> assignments = new CustomLinkedList<>();
        ListCursor<Booking> affected = plot.getBookings().cursor();
        while (affected.hasNext()) {
            Booking booking = affected.next();
            if (booking.getStatus(today) != BookingStatus.PENDING) { continue; }
            Plot target = null; ListCursor<Plot> choices = candidates.cursor();
            while (choices.hasNext()) {
                Plot candidate = choices.next();
                if (canReassign(booking, candidate, today) && fitsPlan(booking, candidate, new ListView<>(assignments))) {
                    target = candidate; break;
                }
            }
            if (target == null) { throw invalid("Cannot remove plot: no suitable free replacement for booking #" + booking.getId() + ". No data changed."); }
            assignments.add(new PlotReassignment(booking, target));
        }
        return new PlotRemovalPlan(this, plot, today, assignments);
    }

    public PlotRemovalPlan removePlot(Plot plot) { return removePlot(plot, LocalDate.now()); }
    public PlotRemovalPlan removePlot(Plot plot, LocalDate today) {
        PlotRemovalPlan plan = planPlotRemoval(plot, today); removePlot(plan, today); return plan;
    }
    public void removePlot(PlotRemovalPlan plan) { removePlot(plan, LocalDate.now()); }

    /** All expected failures are checked before applying any part of the proposal. */
    public void removePlot(PlotRemovalPlan plan, LocalDate today) {
        ModelValidation.required(plan, "Removal plan"); ModelValidation.required(today, "Today");
        if (plan.owner != this) { throw invalid("Removal plan must belong to this system."); }
        Plot source = plan.getPlot(); requireActivePlot(source);
        int pending = 0; ListCursor<Booking> sourceBookings = source.getBookings().cursor();
        while (sourceBookings.hasNext()) {
            Booking booking = sourceBookings.next();
            if (booking.getStatus(today) == BookingStatus.PENDING) {
                pending++;
                if (!containsAssignment(plan, booking)) { throw invalid("Removal plan changed. Review a new plan."); }
            }
        }
        if (pending != plan.getAssignments().size()) { throw invalid("Removal plan changed. Review a new plan."); }
        ListCursor<PlotReassignment> moves = plan.getAssignments().cursor();
        while (moves.hasNext()) {
            PlotReassignment move = moves.next(); Booking booking = move.getBooking(); Plot target = move.getReplacement();
            if (booking.getPlot() != source || booking.getStatus(today) != BookingStatus.PENDING
                    || !source.getBookings().contains(booking) || !bookings.contains(booking)
                    || target == source || target.owner != source.owner || !isActivePlot(target)
                    || !canReassign(booking, target, today) || !fitsPlan(booking, target, plan.getAssignments())) {
                throw invalid("Removal plan is no longer valid. Review a new plan. No data changed.");
            }
        }
        moves = plan.getAssignments().cursor();
        while (moves.hasNext()) {
            PlotReassignment move = moves.next(); Booking booking = move.getBooking();
            source.removeBooking(booking); booking.reassign(move.getReplacement()); move.getReplacement().addBooking(booking);
        }
        ListCursor<CampingArea> areas = source.owner.getAreas().cursor();
        while (areas.hasNext()) { areas.next().removePlot(source); }
        source.retire(); retiredPlots.add(source);
    }

    private boolean containsAssignment(PlotRemovalPlan plan, Booking booking) {
        ListCursor<PlotReassignment> moves = plan.getAssignments().cursor();
        while (moves.hasNext()) { if (moves.next().getBooking() == booking) { return true; } }
        return false;
    }
    private boolean fitsPlan(Booking booking, Plot target, ListView<PlotReassignment> assignments) {
        ListCursor<PlotReassignment> moves = assignments.cursor();
        while (moves.hasNext()) {
            PlotReassignment move = moves.next(); Booking other = move.getBooking();
            if (other != booking && move.getReplacement() == target
                    && booking.getArrival().isBefore(other.getDeparture()) && other.getArrival().isBefore(booking.getDeparture())) { return false; }
        }
        return true;
    }
    private boolean canReassign(Booking booking, Plot target, LocalDate today) {
        if (!matches(target, booking.getPreferences(), target.getNightlyPrice())
                || !matches(target, booking.getPreferences(), booking.getAgreedNightlyPrice())
                || !isAvailable(target, booking.getArrival(), booking.getDeparture(), today)) { return false; }
        SmartSearchRequest request = booking.getSearchRequest();
        return request == null || (matchesSite(target.owner, request) && matchesSearchPlot(target, request));
    }
    private CustomLinkedList<Plot> replacementPlots(Plot source) {
        CustomLinkedList<Plot> candidates = new CustomLinkedList<>(); ListCursor<CampingArea> areas = source.owner.getAreas().cursor();
        while (areas.hasNext()) {
            ListCursor<Plot> plots = areas.next().getPlots().cursor();
            while (plots.hasNext()) {
                Plot candidate = plots.next();
                if (candidate != source && !candidate.isRetired() && !candidates.contains(candidate)) { candidates.add(candidate); }
            }
        }
        return candidates;
    }
    private boolean isActivePlot(Plot plot) {
        if (plot == null || plot.owner == null || plot.owner.owner != this || plot.isRetired()) { return false; }
        ListCursor<CampingArea> areas = plot.owner.getAreas().cursor();
        while (areas.hasNext()) { if (areas.next().getPlots().contains(plot)) { return true; } }
        return false;
    }
    private void requireActivePlot(Plot plot) {
        if (!isActivePlot(plot)) { throw invalid("Plot must be active and registered in this system."); }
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
