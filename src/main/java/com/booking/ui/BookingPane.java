package com.booking.ui;

import com.booking.model.*;
import java.time.LocalDate;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** A requested stay delegates automatic allocation to the model. */
final class BookingPane extends VBox {
    private final CampsiteSystem system;
    private boolean refreshing;
    private final Label message = UiSupport.label("Add guests, campsites, areas and plots first. The first suitable free plot in the selected area will be assigned.");
    private final ComboBox<Guest> guest = UiSupport.choice("bookingGuest", value -> "#" + value.getId() + " — " + value.getName());
    private final ComboBox<Campsite> campsite = UiSupport.choice("bookingCampsite", value -> "#" + value.getId() + " — " + value.getName());
    private final ComboBox<CampingArea> area = UiSupport.choice("bookingArea", CampingArea::getId);
    private final ComboBox<PlotType> type = UiSupport.types("bookingType");
    private final DatePicker arrival = UiSupport.datePicker("arrivalDate", LocalDate.now().plusDays(1));
    private final DatePicker departure = UiSupport.datePicker("departureDate", LocalDate.now().plusDays(2));
    private final TextField count = UiSupport.field("bookingGuestCount", "2");
    private final CheckBox power = new CheckBox("Electricity required");
    private final TextField size = UiSupport.field("bookingMinimumArea", "0");
    private final TextField bedrooms = UiSupport.field("bookingMinimumBedrooms", "0");
    private final TextField budget = UiSupport.field("bookingBudget", "20.00");

    BookingPane(CampsiteSystem system) {
        this.system = system; message.setId("bookingMessage"); power.setId("bookingElectricity");
        getChildren().addAll(UiSupport.heading("New booking"), message, UiSupport.row("Guest", guest),
                UiSupport.row("Campsite", campsite), UiSupport.row("Requested area", area), UiSupport.row("Accommodation type", type),
                UiSupport.row("Arrival (YYYY-MM-DD, included)", arrival), UiSupport.row("Departure (YYYY-MM-DD, excluded)", departure),
                UiSupport.row("Number of guests", count), power, UiSupport.row("Minimum area in square metres (0 = no minimum)", size),
                UiSupport.row("Minimum bedrooms (0 = no minimum)", bedrooms), UiSupport.row("Maximum nightly budget in EUR", budget),
                UiSupport.button("createBooking", "Find plot and create booking", message, this::createBooking), UiSupport.result(message));
        campsite.valueProperty().addListener((observable, old, value) -> { if (!refreshing) { refresh(); } });
    }
    void refresh() {
        refreshing = true;
        try {
            UiSupport.populate(guest, system.getGuests()); UiSupport.populate(campsite, system.getCampsites());
            UiSupport.populate(area, campsite.getValue() == null ? null : campsite.getValue().getAreas());
        } finally { refreshing = false; }
    }
    private void createBooking() {
        Guest selectedGuest = UiSupport.selected(guest, "Guest"); CampingArea selectedArea = UiSupport.selected(area, "Area");
        BookingPreferences preferences = new BookingPreferences(UiSupport.selected(type, "Type"),
                FormInput.integer(count.getText(), "Guest count"), power.isSelected(),
                FormInput.number(size.getText(), "Minimum area"), FormInput.integer(bedrooms.getText(), "Minimum bedrooms"),
                FormInput.money(budget.getText(), "Nightly budget"));
        Booking booking = system.createBooking(selectedGuest, selectedArea, UiSupport.readDate(arrival, "Arrival"),
                UiSupport.readDate(departure, "Departure"), preferences);
        UiSupport.success(message, "Booking #" + booking.getId() + " created for " + selectedGuest.getName()
                + ". Assigned plot: " + booking.getPlot().getId() + ". EUR " + booking.getAgreedNightlyPrice()
                + " per night; " + booking.getNumberOfNights() + " nights; full stay: EUR " + booking.getTotalPrice()
                + ". View Reports or Guests for details and cancellation.");
    }
}
