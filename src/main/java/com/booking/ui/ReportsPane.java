package com.booking.ui;

import com.booking.model.*;
import com.booking.reporting.*;
import com.booking.structures.ListCursor;
import java.time.LocalDate;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Pending report drill-down uses snapshot totals, never sums overlapping zones. */
final class ReportsPane extends VBox {
    private final CampsiteSystem system;
    private final BookingReports reports;
    private final Label message = UiSupport.label("Refresh the report, then expand campsite, area and plot groups.");
    private final Label summary = UiSupport.label("");
    private final Label details = UiSupport.label("Select a group or booking to view details.");
    private final CheckBox all = new CheckBox("All campsites");
    private final ComboBox<Campsite> campsite = UiSupport.choice("reportCampsite", value -> "#" + value.getId() + " — " + value.getName());
    private final DatePicker asOf = UiSupport.datePicker("reportDate", LocalDate.now());
    private final TreeView<ReportItem> tree = new TreeView<>();
    private final Button cancel;

    ReportsPane(CampsiteSystem system) {
        this.system = system; reports = new BookingReports(system);
        message.setId("reportMessage"); summary.setId("reportSummary"); details.setId("reportDetails");
        all.setId("reportAllCampsites"); all.setSelected(true); campsite.setDisable(true);
        tree.setId("pendingTree"); tree.setPrefHeight(380); tree.setMinWidth(0);
        cancel = UiSupport.button("cancelReportedBooking", "Cancel selected unfinished booking", message, this::cancelBooking);
        cancel.setDisable(true);
        getChildren().addAll(UiSupport.heading("Pending bookings"), message, all, UiSupport.row("Campsite", campsite),
                UiSupport.row("Report as of (YYYY-MM-DD)", asOf),
                UiSupport.button("refreshReport", "Refresh report", message, this::loadReport), summary,
                UiSupport.label("Shared plots appear in each zone. Use parent totals; do not add overlapping zone totals. Full stay value is not payment or revenue."),
                tree, details, cancel, UiSupport.result(message));
        all.selectedProperty().addListener((observable, old, selected) -> campsite.setDisable(selected));
        tree.getSelectionModel().selectedItemProperty().addListener((observable, old, selected) -> {
            details.setText(selected == null ? "Select a group or booking to view details." : selected.getValue().getDetails());
            Long id = selected == null ? null : selected.getValue().getBookingId();
            cancel.setDisable(id == null || UiSupport.bookingById(system, id).getStatus() != BookingStatus.PENDING);
        });
    }
    void refresh() { UiSupport.populate(campsite, system.getCampsites()); UiSupport.run(message, this::loadReport); }
    private void loadReport() {
        LocalDate date = UiSupport.readDate(asOf, "Report date");
        PendingBookingsReport report = all.isSelected() ? reports.pendingBookings(date)
                : reports.pendingBookings(UiSupport.selected(campsite, "Campsite").getId(), date);
        TreeItem<ReportItem> root = new TreeItem<>(new ReportItem("Pending bookings as of " + date, UiSupport.summary(report.getSummary()), null));
        root.setExpanded(true);
        ListCursor<CampsiteBookingGroup> sites = report.getCampsites().cursor();
        while (sites.hasNext()) {
            CampsiteBookingGroup site = sites.next();
            TreeItem<ReportItem> siteNode = node("Campsite #" + site.getCampsite().getId() + ": " + site.getCampsite().getName(), site.getSummary());
            root.getChildren().add(siteNode);
            ListCursor<AreaBookingGroup> areas = site.getAreas().cursor();
            while (areas.hasNext()) {
                AreaBookingGroup area = areas.next();
                TreeItem<ReportItem> areaNode = node("Area " + area.getArea().getId(), area.getSummary()); siteNode.getChildren().add(areaNode);
                ListCursor<PlotBookingGroup> plots = area.getPlots().cursor();
                while (plots.hasNext()) {
                    PlotBookingGroup plot = plots.next();
                    TreeItem<ReportItem> plotNode = node("Plot " + plot.getPlot().getId(), plot.getSummary()); areaNode.getChildren().add(plotNode);
                    ListCursor<BookingReportEntry> bookings = plot.getBookings().cursor();
                    while (bookings.hasNext()) { plotNode.getChildren().add(UiSupport.entryNode(bookings.next())); }
                }
            }
        }
        tree.setRoot(root); tree.getSelectionModel().select(root);
        summary.setText("Showing " + (all.isSelected() ? "all campsites" : "campsite #" + campsite.getValue().getId())
                + " — snapshot as of " + date + "\n" + UiSupport.summary(report.getSummary()));
        UiSupport.success(message, "Report refreshed. Cancellation uses today's date, even when viewing a historical snapshot.");
    }
    private TreeItem<ReportItem> node(String title, BookingSummary summary) {
        TreeItem<ReportItem> node = new TreeItem<>(new ReportItem(title + " — " + summary.getBookingCount() + " bookings", UiSupport.summary(summary), null));
        node.setExpanded(true); return node;
    }
    private void cancelBooking() {
        TreeItem<ReportItem> selected = tree.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getValue().getBookingId() == null) { throw new IllegalArgumentException("Select an unfinished booking first."); }
        long id = selected.getValue().getBookingId();
        UiSupport.readDate(asOf, "Report date");
        if (!all.isSelected()) { UiSupport.selected(campsite, "Campsite"); }
        system.cancelBooking(UiSupport.bookingById(system, id)); loadReport();
        UiSupport.success(message, "Booking #" + id + " cancelled. The history is retained.");
    }
}
