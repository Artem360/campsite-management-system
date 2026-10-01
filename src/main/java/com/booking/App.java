package com.booking;

import com.booking.model.CampsiteSystem;
import com.booking.ui.BookingWindow;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Desktop entry point; business records live in the model, not the controls. */
public class App extends Application {
    @Override public void start(Stage stage) {
        stage.setTitle("Campsite Management System");
        stage.setScene(new Scene(new BookingWindow(new CampsiteSystem()), 1000, 800));
        stage.setMinWidth(480); stage.setMinHeight(360);
        stage.show();
    }

    // Standard launcher arguments are not an application data store.
    public static void main(String[] args) { launch(); }
}
