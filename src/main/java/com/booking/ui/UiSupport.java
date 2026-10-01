package com.booking.ui;

import com.booking.model.*;
import com.booking.reporting.*;
import com.booking.structures.ListView;
import com.booking.structures.ListCursor;
import java.time.LocalDate;
import java.util.function.Function;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Small presentation helpers; all stored records belong to CampsiteSystem. */
final class UiSupport {
    private UiSupport() { }

    static Label label(String text) {
        Label label = new Label(text);
        label.setWrapText(true); label.setMinWidth(0);
        return label;
    }

    static Label result(Label message) {
        Label result = label("");
        result.textProperty().bind(message.textProperty());
        result.styleProperty().bind(message.styleProperty());
        return result;
    }

    static Label heading(String text) {
        Label label = label(text);
        label.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        return label;
    }

    static TextField field(String id, String initial) {
        TextField field = new TextField(initial);
        field.setId(id); field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    static VBox row(String text, Control control) {
        Label label = label(text);
        label.setLabelFor(control); control.setAccessibleText(text);
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, label, control);
    }

    static Button button(String id, String text, Label message, Runnable action) {
        Button button = new Button(text);
        button.setId(id); button.setWrapText(true);
        button.setOnAction(event -> run(message, action));
        return button;
    }

    static void run(Label message, Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException exception) {
            message.setStyle("-fx-text-fill: #a12622;");
            message.setText(exception.getMessage());
        }
    }

    static void success(Label message, String text) {
        message.setStyle("-fx-text-fill: #205c37;"); message.setText(text);
    }

    static <T> T selected(ComboBox<T> choice, String field) {
        T value = choice.getValue();
        if (value == null) { throw new IllegalArgumentException(field + " must be selected. Add the required records first."); }
        return value;
    }

    static <T> ComboBox<T> choice(String id, Function<T, String> display) {
        ComboBox<T> choice = new ComboBox<>();
        choice.setId(id); choice.setMaxWidth(Double.MAX_VALUE);
        choice.setConverter(new StringConverter<>() {
            @Override public String toString(T value) { return value == null ? "" : display.apply(value); }
            @Override public T fromString(String text) { throw new UnsupportedOperationException("Select an existing record."); }
        });
        return choice;
    }

    static <T> void populate(ComboBox<T> choice, ListView<T> records) {
        T previous = choice.getValue();
        choice.getItems().clear(); // Display references, never authoritative storage.
        if (records != null) {
            ListCursor<T> cursor = records.cursor();
            while (cursor.hasNext()) { choice.getItems().add(cursor.next()); }
        }
        if (previous != null && choice.getItems().contains(previous)) { choice.setValue(previous); }
        else { choice.getSelectionModel().selectFirst(); }
    }

    static ComboBox<PlotType> types(String id) {
        ComboBox<PlotType> choice = choice(id, type -> type == PlotType.PITCH ? "Empty pitch" : "Static dwelling");
        choice.getItems().add(PlotType.PITCH); choice.getItems().add(PlotType.STATIC_DWELLING);
        choice.setValue(PlotType.PITCH);
        return choice;
    }

    static DatePicker datePicker(String id, LocalDate initial) {
        DatePicker picker = new DatePicker(); picker.setId(id);
        picker.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate date) { return date == null ? "" : date.toString(); }
            @Override public LocalDate fromString(String text) {
                return text == null || text.isBlank() ? null : FormInput.date(text, "Date");
            }
        });
        picker.setValue(initial); picker.getEditor().setText(initial == null ? "" : initial.toString());
        picker.setPromptText("YYYY-MM-DD");
        return picker;
    }

    static LocalDate readDate(DatePicker picker, String field) {
        // Read the current editor draft, not a previously committed picker value.
        return FormInput.date(picker.getEditor().getText(), field);
    }

    static String summary(BookingSummary value) {
        return "Bookings: " + value.getBookingCount() + " | Registered guests: " + value.getUniqueGuestCount()
                + " | Party places across stays: " + value.getBookedGuestPlaces()
                + " | Full stay value: EUR " + value.getTotalStayValue();
    }

    static String bookingDetails(BookingReportEntry entry) {
        return "Booking #" + entry.getBookingId() + " | " + entry.getStatus()
                + "\nGuest #" + entry.getGuestId() + ": " + entry.getGuestName()
                + "\nCampsite #" + entry.getCampsiteId() + " | Plot " + entry.getPlotId()
                + "\nArrival: " + entry.getArrival() + " | Departure: " + entry.getDeparture()
                + "\nParty: " + entry.getGuestCount() + " | EUR " + entry.getAgreedNightlyPrice()
                + " per night | Full stay value: EUR " + entry.getTotalStayValue();
    }

    static TreeItem<ReportItem> entryNode(BookingReportEntry entry) {
        return new TreeItem<>(new ReportItem("Booking #" + entry.getBookingId() + " — " + entry.getGuestName()
                + " — " + entry.getStatus(), bookingDetails(entry), entry.getBookingId()));
    }

    static Booking bookingById(CampsiteSystem system, long id) {
        ListCursor<Booking> cursor = system.getBookings().cursor();
        while (cursor.hasNext()) {
            Booking booking = cursor.next();
            if (booking.getId() == id) { return booking; }
        }
        throw new IllegalArgumentException("Booking ID was not found.");
    }
}
