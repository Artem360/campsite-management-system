package com.booking.ui;

import com.booking.model.BookingSession;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/** Explicit saves and confirmed live-session replacement; business records stay in the model. */
final class DataPane extends VBox {
    private final BookingSession session;
    private final BiConsumer<String, String> replaceView;
    private final Label message = UiSupport.label("Choose a local snapshot path. Save explicitly before closing the application.");
    private final TextField file;
    private final CheckBox overwrite = new CheckBox("Allow replacing an existing save file for this save");
    private final CheckBox replace = new CheckBox("I confirm replacing all current session data (save first if needed)");

    DataPane(BookingSession session, BiConsumer<String, String> replaceView, String path, String status) {
        this.session = session; this.replaceView = replaceView;
        file = UiSupport.field("snapshotPath", path); message.setId("dataMessage");
        overwrite.setId("allowSnapshotOverwrite"); replace.setId("confirmSessionReplace");
        getChildren().addAll(UiSupport.heading("Save, load, reset and demo data"), message,
                UiSupport.label("Snapshots include campsites, areas, shared plots, facilities, guests, bookings, search criteria and archived plots. Guest/contact data is stored in a local, unencrypted file; choose where to keep it."),
                UiSupport.row("Snapshot file path (.cbs)", file),
                UiSupport.button("chooseSnapshotSave", "Choose save path…", message, () -> choose(true)),
                UiSupport.button("chooseSnapshotLoad", "Choose existing snapshot…", message, () -> choose(false)), overwrite,
                UiSupport.button("saveSnapshot", "Save current data", message, this::save), UiSupport.result(message),
                new Separator(), UiSupport.label("Load replaces the whole current session only after the file is fully validated. It does not merge records. Reset starts a new empty session and does not delete saved files."), replace,
                UiSupport.heading("Demonstration records"),
                UiSupport.label("Load 6 fictional guests, 3 campsites, 8 active pitches/cabins, an archived plot and example booking histories. Dates are based on today. Tick the confirmation above first; this replaces the current session."),
                UiSupport.button("loadDemoData", "Load demo data", message, this::loadDemo), UiSupport.result(message),
                UiSupport.button("loadSnapshot", "Load and replace session", message, this::load),
                UiSupport.button("resetSession", "Reset to empty session", message, this::reset), UiSupport.result(message),
                UiSupport.label("There is no automatic save or load. A restored booking's completed status is derived from today's date; cancellation remains stored. Load, demo loading and reset clear form drafts, selected records and old search/removal previews."));
        if (status != null) { UiSupport.success(message, status); }
    }
    private Path path() {
        if (file.getText() == null || file.getText().isBlank()) { throw new IllegalArgumentException("Snapshot path is required."); }
        return Path.of(file.getText());
    }
    private void choose(boolean saving) {
        FileChooser chooser = new FileChooser(); chooser.setTitle(saving ? "Save campsite snapshot" : "Load campsite snapshot");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Campsite snapshot (*.cbs)", "*.cbs"));
        java.io.File chosen = saving ? chooser.showSaveDialog(getScene().getWindow()) : chooser.showOpenDialog(getScene().getWindow());
        if (chosen != null) { file.setText(chosen.getAbsolutePath()); }
    }
    private void save() {
        try {
            Path path = path(); session.save(path, overwrite.isSelected());
            UiSupport.success(message, "Saved " + session.getSystem().getBookings().size() + " booking(s) to " + path.toAbsolutePath() + ".");
        } catch (IOException exception) { throw failure("Save", exception); }
        finally { overwrite.setSelected(false); }
    }
    private void requireConfirmation() {
        if (!replace.isSelected()) { throw new IllegalArgumentException("Confirm replacing the current session before loading a snapshot, loading demo data or resetting. Save first if needed."); }
    }
    private void load() {
        requireConfirmation();
        try {
            Path selected = path(); session.load(selected);
            replaceView.accept("Loaded and validated " + session.getSystem().getCampsites().size() + " campsite(s), "
                    + session.getSystem().getBookings().size() + " booking(s). Previous form drafts and previews were cleared.", file.getText());
        } catch (IOException exception) { throw failure("Load", exception); }
        finally { replace.setSelected(false); }
    }
    private void loadDemo() {
        requireConfirmation(); session.loadDemo(true);
        replaceView.accept("Demo data loaded: 6 fictional guests, 3 campsites, 8 active plots/cabins, 1 archived plot and 6 bookings. Dates were refreshed for today. Save a snapshot to keep this session.", file.getText());
    }
    private void reset() {
        requireConfirmation(); session.reset(true);
        replaceView.accept("Session reset to empty. Saved files were not deleted. Numeric ID sequences start again in this new session.", file.getText());
    }
    private IllegalArgumentException failure(String action, IOException exception) {
        return new IllegalArgumentException(action + " failed: " + exception.getMessage()
                + (action.equals("Load") ? " Current session data was kept." : " An existing save file was not replaced."), exception);
    }
}
