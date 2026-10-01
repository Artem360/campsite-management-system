package com.booking.ui;

import com.booking.model.*;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.time.LocalDate;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Search previews are separate from the operation that reserves the chosen plot. */
final class SmartSearchPane extends VBox {
    private final CampsiteSystem system;
    private SmartSearchResult preview;
    private final Label message = UiSupport.label("Search all campsites, review the best match, then book it for a registered guest.");
    private final Label result = UiSupport.label("No search result yet.");
    private final ComboBox<Guest> guest = UiSupport.choice("searchGuest", value -> "#" + value.getId() + " — " + value.getName());
    private final ComboBox<PlotType> type = UiSupport.types("searchType");
    private final DatePicker arrival = UiSupport.datePicker("searchArrivalDate", LocalDate.now().plusDays(1));
    private final DatePicker departure = UiSupport.datePicker("searchDepartureDate", LocalDate.now().plusDays(2));
    private final TextField count = UiSupport.field("searchGuestCount", "2");
    private final CheckBox power = new CheckBox("Electricity required");
    private final TextField size = UiSupport.field("searchMinimumArea", "0");
    private final TextField bedrooms = UiSupport.field("searchMinimumBedrooms", "0");
    private final TextField budget = UiSupport.field("searchBudget", "20.00");
    private final TextField stars = UiSupport.field("searchStars", "0");
    private final TextField requiredSite = UiSupport.field("requiredCampsiteFacilities", "");
    private final TextField requiredPlot = UiSupport.field("requiredPlotFacilities", "");
    private final TextField preferredSite = UiSupport.field("preferredCampsiteFacilities", "");
    private final TextField preferredPlot = UiSupport.field("preferredPlotFacilities", "");
    private final Button book;

    SmartSearchPane(CampsiteSystem system) {
        this.system = system; message.setId("searchMessage"); result.setId("searchResult"); power.setId("searchElectricity");
        book = UiSupport.button("bookSearchResult", "Book this plot", message, this::book); book.setDisable(true);
        getChildren().addAll(UiSupport.heading("Smart search across campsites"), message,
                UiSupport.row("Accommodation type", type), UiSupport.row("Arrival (YYYY-MM-DD, included)", arrival),
                UiSupport.row("Departure (YYYY-MM-DD, excluded)", departure), UiSupport.row("Number of guests", count), power,
                UiSupport.row("Minimum area in square metres", size), UiSupport.row("Minimum bedrooms", bedrooms),
                UiSupport.row("Maximum nightly budget in EUR", budget), UiSupport.row("Minimum campsite stars (0–5)", stars),
                UiSupport.label("Separate facility names with semicolons. Matching ignores case and surrounding spaces. Required facilities filter; preferred facilities add one point each."),
                UiSupport.row("Required campsite facilities", requiredSite), UiSupport.row("Required plot facilities", requiredPlot),
                UiSupport.row("Preferred campsite facilities", preferredSite), UiSupport.row("Preferred plot facilities", preferredPlot),
                UiSupport.button("findBestPlot", "Find best plot", message, this::search), result,
                UiSupport.row("Guest for this booking", guest), book, UiSupport.result(message));
        watch(count); watch(size); watch(bedrooms); watch(budget); watch(stars);
        watch(requiredSite); watch(requiredPlot); watch(preferredSite); watch(preferredPlot);
        watch(arrival.getEditor()); watch(departure.getEditor());
        type.valueProperty().addListener((observable, old, value) -> invalidate());
        power.selectedProperty().addListener((observable, old, value) -> invalidate());
    }
    void refresh() { UiSupport.populate(guest, system.getGuests()); invalidate(); }
    private void watch(TextField field) { field.textProperty().addListener((observable, old, value) -> invalidate()); }
    private void invalidate() {
        if (preview != null) { result.setText("The request or session view changed. Search again before booking."); }
        preview = null; book.setDisable(true);
    }
    private ListView<String> facilities(String text) {
        CustomLinkedList<String> names = new CustomLinkedList<>(); StringBuilder name = new StringBuilder();
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == ';') {
                String value = name.toString();
                // Facility performs the same Unicode-aware normalization as the domain.
                if (!value.isBlank()) { names.add(new Facility(value).getName()); }
                name.setLength(0);
            } else { name.append(text.charAt(i)); }
        }
        return new ListView<>(names);
    }
    private void search() {
        invalidate(); result.setText("No current result.");
        BookingPreferences preferences = new BookingPreferences(UiSupport.selected(type, "Type"),
                FormInput.integer(count.getText(), "Guest count"), power.isSelected(),
                FormInput.number(size.getText(), "Minimum area"), FormInput.integer(bedrooms.getText(), "Minimum bedrooms"),
                FormInput.money(budget.getText(), "Nightly budget"));
        SmartSearchRequest request = new SmartSearchRequest(UiSupport.readDate(arrival, "Arrival"),
                UiSupport.readDate(departure, "Departure"), preferences, FormInput.integer(stars.getText(), "Minimum stars"),
                facilities(requiredSite.getText()), facilities(requiredPlot.getText()), facilities(preferredSite.getText()), facilities(preferredPlot.getText()));
        preview = system.findBestPlot(request); book.setDisable(false);
        result.setText(preview.getCampsite().getName() + " (" + preview.getCampsite().getStars() + " stars), area "
                + preview.getArea().getId() + ", plot " + preview.getPlot().getId() + ". " + request.getArrival() + " to " + request.getDeparture()
                + "; " + request.getPreferences().getGuestCount() + " guests. EUR " + preview.getNightlyPrice() + " per night; "
                + preview.getNumberOfNights() + " nights; full stay EUR " + preview.getTotalPrice() + ". " + preview.getExplanation());
        UiSupport.success(message, "Best matching plot found. Review the result before booking.");
    }
    private void book() {
        if (preview == null) { throw new IllegalArgumentException("Search again before booking."); }
        Guest selected = UiSupport.selected(guest, "Guest");
        try {
            Booking booking = system.createBooking(selected, preview);
            invalidate(); result.setText("Booking #" + booking.getId() + " created for " + selected.getName()
                    + " on plot " + booking.getPlot().getId() + ". Full stay EUR " + booking.getTotalPrice() + ".");
            UiSupport.success(message, "Booking created. View Reports or Guests for details. Search again for another booking.");
        } catch (IllegalArgumentException exception) {
            invalidate(); throw exception;
        }
    }
}
