package com.booking.model;

import java.time.LocalDate;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;

/** Immutable criteria; campsite and plot facilities are separate requirements. */
public final class SmartSearchRequest {
    private final LocalDate arrival;
    private final LocalDate departure;
    private final BookingPreferences preferences;
    private final int minimumStars;
    private final ListView<String> requiredCampsiteFacilities;
    private final ListView<String> requiredPlotFacilities;
    private final ListView<String> preferredCampsiteFacilities;
    private final ListView<String> preferredPlotFacilities;

    public SmartSearchRequest(LocalDate arrival, LocalDate departure, BookingPreferences preferences,
            int minimumStars, ListView<String> requiredCampsiteFacilities, ListView<String> requiredPlotFacilities,
            ListView<String> preferredCampsiteFacilities, ListView<String> preferredPlotFacilities) {
        ModelValidation.required(arrival, "Arrival"); ModelValidation.required(departure, "Departure");
        ModelValidation.required(preferences, "Preferences");
        if (!departure.isAfter(arrival)) { throw new IllegalArgumentException("Departure must be after arrival."); }
        if (minimumStars < 0 || minimumStars > 5) { throw new IllegalArgumentException("Minimum stars must be between 0 and 5."); }
        this.arrival = arrival; this.departure = departure; this.preferences = preferences; this.minimumStars = minimumStars;
        this.requiredCampsiteFacilities = copy(requiredCampsiteFacilities);
        this.requiredPlotFacilities = copy(requiredPlotFacilities);
        this.preferredCampsiteFacilities = copy(preferredCampsiteFacilities);
        this.preferredPlotFacilities = copy(preferredPlotFacilities);
    }
    private ListView<String> copy(ListView<String> input) {
        ModelValidation.required(input, "Facility criteria");
        CustomLinkedList<String> copy = new CustomLinkedList<>(); ListCursor<String> cursor = input.cursor();
        while (cursor.hasNext()) {
            String name = ModelValidation.requiredText(cursor.next(), "Facility name");
            boolean duplicate = false; ListCursor<String> existing = copy.cursor();
            while (existing.hasNext()) { if (existing.next().equalsIgnoreCase(name)) { duplicate = true; break; } }
            if (!duplicate) { copy.add(name); }
        }
        return new ListView<>(copy);
    }
    public LocalDate getArrival() { return arrival; }
    public LocalDate getDeparture() { return departure; }
    public BookingPreferences getPreferences() { return preferences; }
    public int getMinimumStars() { return minimumStars; }
    public ListView<String> getRequiredCampsiteFacilities() { return requiredCampsiteFacilities; }
    public ListView<String> getRequiredPlotFacilities() { return requiredPlotFacilities; }
    public ListView<String> getPreferredCampsiteFacilities() { return preferredCampsiteFacilities; }
    public ListView<String> getPreferredPlotFacilities() { return preferredPlotFacilities; }
}
