package com.booking;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** The first-step window. Real campsite and booking screens come later. */
public class App extends Application {
    private final CustomLinkedList<String> demoItems = new CustomLinkedList<>();
    private int nextDemoNumber = 1;

    @Override
    public void start(Stage stage) {
        Label title = new Label("Campsite Management System");
        title.setWrapText(true);
        title.setMinWidth(0);
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label status = new Label("Custom linked-list demonstration");
        Label explanation = new Label(
                "This window demonstrates linked storage. Booking rules are implemented in the model; booking forms are planned.");
        explanation.setWrapText(true);
        explanation.setMinWidth(0);
        Label itemCount = new Label();
        Label itemDetails = new Label();
        itemDetails.setWrapText(true);
        itemDetails.setMinWidth(0);

        Button addButton = new Button("Add demo item");
        addButton.setOnAction(event -> {
            demoItems.add("Demo item " + nextDemoNumber);
            nextDemoNumber++;
            updateDemo(itemCount, itemDetails);
        });

        Button clearButton = new Button("Clear demo items");
        clearButton.setOnAction(event -> {
            demoItems.clear();
            nextDemoNumber = 1;
            updateDemo(itemCount, itemDetails);
        });

        VBox root = new VBox(12);
        root.setMinWidth(0);
        root.setPadding(new Insets(24));
        root.getChildren().add(title);
        root.getChildren().add(status);
        root.getChildren().add(explanation);
        root.getChildren().add(addButton);
        root.getChildren().add(clearButton);
        root.getChildren().add(itemCount);
        root.getChildren().add(itemDetails);

        updateDemo(itemCount, itemDetails);
        stage.setTitle("Campsite Management System");
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        stage.setScene(new Scene(scrollPane, 680, 480));
        stage.show();
    }

    private void updateDemo(Label itemCount, Label itemDetails) {
        itemCount.setText("Demo items: " + demoItems.size());
        StringBuilder text = new StringBuilder();
        ListCursor<String> cursor = demoItems.cursor();
        while (cursor.hasNext()) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(cursor.next());
        }
        itemDetails.setText(demoItems.isEmpty() ? "No demo items." : text.toString());
    }

    // Java requires this array-shaped entry point; it is not a data store.
    public static void main(String[] args) {
        launch();
    }
}
