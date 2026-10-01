package com.booking.ui;

import com.booking.model.CampsiteSystem;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Five desktop workflows sharing one in-memory model. */
public final class BookingWindow extends VBox {
    public BookingWindow(CampsiteSystem system) {
        if (system == null) { throw new IllegalArgumentException("System is required."); }
        setSpacing(12); setPadding(new Insets(16));
        Label title = UiSupport.heading("Campsite Management System");
        Label note = UiSupport.label("Data is held in memory for this session. Saving and loading are not available yet. Prices are in EUR.");
        CampsitePane campsites = new CampsitePane(system);
        GuestPane guests = new GuestPane(system);
        BookingPane bookings = new BookingPane(system);
        ReportsPane reports = new ReportsPane(system);
        SmartSearchPane search = new SmartSearchPane(system);
        TabPane tabs = new TabPane(); tabs.setId("mainTabs");
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(tab("Campsites", campsites));
        tabs.getTabs().add(tab("Guests", guests));
        tabs.getTabs().add(tab("New booking", bookings));
        tabs.getTabs().add(tab("Reports", reports));
        tabs.getTabs().add(tab("Smart search", search));
        tabs.getSelectionModel().selectedIndexProperty().addListener((observable, previous, current) -> {
            switch (current.intValue()) {
                case 0 -> campsites.refresh();
                case 1 -> guests.refresh();
                case 2 -> bookings.refresh();
                case 3 -> reports.refresh();
                case 4 -> search.refresh();
                default -> { }
            }
        });
        getChildren().addAll(title, note, tabs);
        VBox.setVgrow(tabs, javafx.scene.layout.Priority.ALWAYS);
        campsites.refresh();
    }

    private Tab tab(String title, VBox content) {
        content.setSpacing(10); content.setPadding(new Insets(16)); content.setMinWidth(0);
        ScrollPane scroll = new ScrollPane(content); scroll.setFitToWidth(true);
        return new Tab(title, scroll);
    }
}
