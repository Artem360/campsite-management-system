package com.booking.ui;

import com.booking.model.CampsiteSystem;
import com.booking.model.BookingSession;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Desktop workflows rebuilt together when a validated load or reset replaces the model. */
public final class BookingWindow extends VBox {
    private final BookingSession session;
    public BookingWindow(CampsiteSystem system) {
        session = new BookingSession(system);
        rebuild(null, "data/campsite.cbs");
    }
    public CampsiteSystem getSystem() { return session.getSystem(); }

    private void rebuild(String status, String path) {
        CampsiteSystem system = session.getSystem();
        getChildren().clear();
        setSpacing(12); setPadding(new Insets(16));
        Label title = UiSupport.heading("Campsite Management System");
        Label note = UiSupport.label("Use Data to load demo records or save/load a local snapshot. Changes are not saved automatically. Prices are in EUR.");
        CampsitePane campsites = new CampsitePane(system);
        GuestPane guests = new GuestPane(system);
        BookingPane bookings = new BookingPane(system);
        ReportsPane reports = new ReportsPane(system);
        SmartSearchPane search = new SmartSearchPane(system);
        DataPane data = new DataPane(session, this::rebuild, path, status);
        TabPane tabs = new TabPane(); tabs.setId("mainTabs");
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(tab("Campsites", campsites));
        tabs.getTabs().add(tab("Guests", guests));
        tabs.getTabs().add(tab("New booking", bookings));
        tabs.getTabs().add(tab("Reports", reports));
        tabs.getTabs().add(tab("Smart search", search));
        tabs.getTabs().add(tab("Data", data));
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
        if (status != null) { tabs.getSelectionModel().select(5); }
    }

    private Tab tab(String title, VBox content) {
        content.setSpacing(10); content.setPadding(new Insets(16)); content.setMinWidth(0);
        ScrollPane scroll = new ScrollPane(content); scroll.setFitToWidth(true);
        return new Tab(title, scroll);
    }
}
