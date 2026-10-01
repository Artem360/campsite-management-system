package com.booking.ui;

import com.booking.model.*;
import com.booking.reporting.*;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;
import java.time.LocalDate;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Guest registration, identifier lookup, history and cancellation. */
final class GuestPane extends VBox {
    private final CampsiteSystem system;
    private final BookingReports reports;
    private boolean refreshing;
    private final Label message = UiSupport.label("Create a guest or look up a registered guest by ID.");
    private final Label profile = UiSupport.label("No history loaded.");
    private final Label details = UiSupport.label("Select a booking to view its details.");
    private final TextField name = UiSupport.field("guestName", "");
    private final DatePicker birthDate = UiSupport.datePicker("guestBirthDate", null);
    private final TextField contact = UiSupport.field("guestContact", "");
    private final TextField notes = UiSupport.field("guestNotes", "");
    private final TextField lookupId = UiSupport.field("guestLookupId", "");
    private final ComboBox<Guest> guest = UiSupport.choice("selectedGuest", value -> "#" + value.getId() + " — " + value.getName());
    private final DatePicker asOf = UiSupport.datePicker("guestHistoryDate", LocalDate.now());
    private final TreeView<ReportItem> history = new TreeView<>();
    private final Button cancel;

    GuestPane(CampsiteSystem system) {
        this.system = system; this.reports = new BookingReports(system);
        message.setId("guestMessage"); history.setId("guestHistoryTree"); details.setId("guestBookingDetails");
        history.setPrefHeight(320); history.setMinWidth(0);
        cancel = UiSupport.button("cancelGuestBooking", "Cancel selected unfinished booking", message, this::cancelBooking);
        cancel.setDisable(true);
        getChildren().addAll(UiSupport.heading("Guest history"), message, UiSupport.row("Registered guest", guest),
                UiSupport.row("Guest ID", lookupId), UiSupport.row("History as of (YYYY-MM-DD)", asOf),
                UiSupport.button("loadGuestHistory", "Load guest history", message, this::loadHistory), profile, history,
                details, cancel, UiSupport.result(message), new Separator(), UiSupport.heading("Create guest"),
                UiSupport.row("Name", name), UiSupport.row("Date of birth (YYYY-MM-DD)", birthDate),
                UiSupport.row("Contact details", contact), UiSupport.row("Notes (optional)", notes),
                UiSupport.button("createGuest", "Create guest", message, this::createGuest), UiSupport.result(message));
        guest.valueProperty().addListener((observable, old, value) -> {
            if (!refreshing && value != null) { lookupId.setText(Long.toString(value.getId())); UiSupport.run(message, this::loadHistory); }
        });
        history.getSelectionModel().selectedItemProperty().addListener((observable, old, selected) -> {
            details.setText(selected == null ? "Select a booking to view its details." : selected.getValue().getDetails());
            Long id = selected == null ? null : selected.getValue().getBookingId();
            cancel.setDisable(id == null || UiSupport.bookingById(system, id).getStatus() != BookingStatus.PENDING);
        });
    }
    void refresh() {
        refreshing = true;
        try { UiSupport.populate(guest, system.getGuests()); }
        finally { refreshing = false; }
        if (lookupId.getText().isBlank() && guest.getValue() != null) { lookupId.setText(Long.toString(guest.getValue().getId())); }
        if (!lookupId.getText().isBlank()) { UiSupport.run(message, this::loadHistory); }
    }
    private void createGuest() {
        Guest value = system.createGuest(name.getText(), UiSupport.readDate(birthDate, "Date of birth"), contact.getText(), notes.getText());
        lookupId.setText(Long.toString(value.getId())); refresh(); guest.setValue(value);
        UiSupport.success(message, "Guest #" + value.getId() + " created: " + value.getName());
    }
    private void loadHistory() {
        GuestBookingHistory value = reports.guestHistory(FormInput.identifier(lookupId.getText(), "Guest ID"), UiSupport.readDate(asOf, "History date"));
        TreeItem<ReportItem> root = new TreeItem<>(new ReportItem("Guest #" + value.getGuest().getId(), "History as of " + value.getAsOf(), null));
        root.setExpanded(true);
        root.getChildren().add(group("Pending", value.getPending(), value.getPendingSummary()));
        root.getChildren().add(group("Completed", value.getCompleted(), value.getCompletedSummary()));
        root.getChildren().add(group("Cancelled", value.getCancelled(), value.getCancelledSummary()));
        history.setRoot(root); history.getSelectionModel().select(root);
        Guest record = value.getGuest();
        profile.setText("Showing guest #" + record.getId() + ": " + record.getName() + " | History as of " + value.getAsOf()
                + "\nBorn: " + record.getDateOfBirth() + " | Contact: " + record.getContactDetails() + "\nNotes: " + record.getNotes());
        UiSupport.success(message, "Guest #" + record.getId() + " history loaded. Cancelled stay values are separate from pending/completed values.");
    }
    private TreeItem<ReportItem> group(String title, ListView<BookingReportEntry> entries, BookingSummary summary) {
        TreeItem<ReportItem> group = new TreeItem<>(new ReportItem(title + " (" + summary.getBookingCount() + ")", UiSupport.summary(summary), null));
        group.setExpanded(true); ListCursor<BookingReportEntry> cursor = entries.cursor();
        while (cursor.hasNext()) { group.getChildren().add(UiSupport.entryNode(cursor.next())); }
        return group;
    }
    private void cancelBooking() {
        TreeItem<ReportItem> selected = history.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getValue().getBookingId() == null) { throw new IllegalArgumentException("Select an unfinished booking first."); }
        long id = selected.getValue().getBookingId();
        UiSupport.readDate(asOf, "History date");
        long requestedGuest = FormInput.identifier(lookupId.getText(), "Guest ID");
        if (requestedGuest != UiSupport.bookingById(system, id).getGuest().getId()) {
            throw new IllegalArgumentException("Load the requested guest's history before cancelling a booking.");
        }
        system.cancelBooking(UiSupport.bookingById(system, id)); loadHistory();
        UiSupport.success(message, "Booking #" + id + " cancelled. History is retained and the plot's dates are available again.");
    }
}
