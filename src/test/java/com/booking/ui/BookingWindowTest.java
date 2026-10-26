package com.booking.ui;

import com.booking.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/** Real JavaFX controls under Xvfb in CI; model assertions verify form outcomes. */
class BookingWindowTest {
    @TempDir Path temporaryFolder;
    private CampsiteSystem system;
    private BookingWindow window;
    private Stage stage;

    @BeforeAll static void startToolkit() throws Exception {
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(() -> { Platform.setImplicitExit(false); ready.countDown(); });
        assertTrue(ready.await(15, TimeUnit.SECONDS), "JavaFX startup timed out");
    }
    @AfterAll static void stopToolkit() { Platform.exit(); }
    @BeforeEach void openWindow() throws Exception {
        fx(() -> {
            system = new CampsiteSystem();
            window = new BookingWindow(system);
            stage = new Stage();
            stage.setScene(new Scene(window, 1000, 800));
            stage.show();
            window.applyCss(); window.layout();
        });
    }
    @AfterEach void closeWindow() throws Exception { fx(() -> stage.close()); }
    private static void fx(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(20, TimeUnit.SECONDS);
    }
    private void screen(int index) {
        ((TabPane) window.lookup("#mainTabs")).getSelectionModel().select(index);
        window.applyCss(); window.layout();
    }
    private void fill(String id, String value) { ((TextField) window.lookup("#" + id)).setText(value); }
    private void date(String id, LocalDate date) {
        DatePicker picker = (DatePicker) window.lookup("#" + id);
        picker.setValue(date); picker.getEditor().setText(date.toString());
    }
    private void click(String id) { ((Button) window.lookup("#" + id)).fire(); }
    private String text(String id) { return ((Label) window.lookup("#" + id)).getText(); }
    private void setupRecords() {
        Campsite campsite = system.createCampsite("Sample Lake", "Sample address", 3, "Sample contact");
        CampingArea area = new CampingArea("A", "Quiet zone");
        system.registerArea(campsite, area);
        system.registerPlot(campsite, area, new Plot("P1", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("12.35"), null));
        system.createGuest("Sample Guest", LocalDate.of(2000, 1, 1), "Sample contact", "");
    }

    @Test void emptyApplicationGivesGuidanceAndBlocksBookingWithoutRecords() throws Exception {
        fx(() -> {
            screen(2); click("createBooking");
            assertTrue(text("bookingMessage").contains("Guest"));
            assertTrue(system.getBookings().isEmpty());
        });
    }
    @Test void campsiteAndZoneFormsRegisterRecordsAndRejectDuplicates() throws Exception {
        fx(() -> {
            fill("campsiteName", "Sample Lake"); fill("campsiteAddress", "Sample address");
            fill("campsiteContact", "Sample contact"); click("createCampsite");
            assertEquals(1, system.getCampsites().size());
            fill("areaId", "A"); fill("areaDescription", "Quiet zone"); click("createArea");
            assertEquals(1, system.getCampsites().get(0).getAreas().size());
            fill("areaId", "a"); click("createArea");
            assertTrue(text("campsiteMessage").contains("Duplicate"));
            assertEquals("a", ((TextField) window.lookup("#areaId")).getText());
            assertEquals(1, system.getCampsites().get(0).getAreas().size());
        });
    }
    @Test void plotCreationAndSharedMembershipUseTheSamePhysicalRecord() throws Exception {
        fx(() -> {
            setupRecords(); screen(1); screen(0);
            fill("areaId", "B"); click("createArea");
            click("linkPlot");
            Campsite site = system.getCampsites().get(0);
            assertSame(site.getAreas().get(0).getPlots().get(0), site.getAreas().get(1).getPlots().get(0));
            fill("plotId", "P2"); fill("plotPrice", "15.50"); click("createPlot");
            assertEquals(2, site.getAreas().get(1).getPlots().size());
        });
    }
    @Test void facilityButtonsAttachFacilitiesToSelectedRecords() throws Exception {
        fx(() -> {
            setupRecords(); screen(1); screen(0);
            fill("facilityName", "Pool"); click("addCampsiteFacility");
            fill("facilityName", "Water point"); click("addPlotFacility");
            assertEquals("Pool", system.getCampsites().get(0).getFacilities().get(0).getName());
            assertEquals("Water point", system.getCampsites().get(0).getAreas().get(0).getPlots().get(0).getFacilities().get(0).getName());
        });
    }
    @Test void guestFormRejectsBadDraftThenCreatesAGuestWithAnId() throws Exception {
        fx(() -> {
            screen(1); fill("guestName", "Sample Guest"); fill("guestContact", "Sample contact");
            ((DatePicker) window.lookup("#guestBirthDate")).getEditor().setText("2000-02-30");
            click("createGuest"); assertTrue(system.getGuests().isEmpty());
            date("guestBirthDate", LocalDate.of(2000, 1, 1)); click("createGuest");
            assertEquals(1, system.getGuests().size());
            assertTrue(text("guestMessage").contains("1"));
            fill("guestLookupId", "99"); click("loadGuestHistory");
            assertTrue(text("guestMessage").contains("not found"));
        });
    }
    @Test void bookingFormShowsAllocationAndRejectsOverlapWithoutPartialWrites() throws Exception {
        fx(() -> {
            setupRecords(); screen(2);
            date("arrivalDate", LocalDate.now().plusDays(1));
            date("departureDate", LocalDate.now().plusDays(4));
            fill("bookingBudget", "12.35"); click("createBooking");
            assertEquals(1, system.getBookings().size());
            assertTrue(text("bookingMessage").contains("P1"));
            assertTrue(text("bookingMessage").contains("37.05"));
            click("createBooking");
            assertTrue(text("bookingMessage").contains("No available plot"));
            assertEquals(1, system.getGuests().get(0).getBookingHistory().size());
        });
    }
    @Test void invalidTypedDepartureDoesNotUseThePreviousValidDate() throws Exception {
        fx(() -> {
            setupRecords(); screen(2);
            ((DatePicker) window.lookup("#departureDate")).getEditor().setText("not-a-date");
            click("createBooking");
            assertTrue(text("bookingMessage").contains("Departure"));
            assertTrue(system.getBookings().isEmpty());
        });
    }
    @Test void reportDrillDownAndCancellationRefreshModelAndGuestHistory() throws Exception {
        fx(() -> {
            setupRecords(); screen(2); click("createBooking");
            screen(3);
            @SuppressWarnings("unchecked") TreeView<ReportItem> tree = (TreeView<ReportItem>) window.lookup("#pendingTree");
            TreeItem<ReportItem> booking = tree.getRoot().getChildren().get(0).getChildren().get(0).getChildren().get(0).getChildren().get(0);
            tree.getSelectionModel().select(booking);
            assertTrue(text("reportDetails").contains("Sample Guest"));
            click("cancelReportedBooking");
            assertEquals(BookingStatus.CANCELLED, system.getBookings().get(0).getStatus());
            assertTrue(text("reportSummary").contains("Bookings: 0"));
            screen(1); fill("guestLookupId", "1"); click("loadGuestHistory");
            @SuppressWarnings("unchecked") TreeView<ReportItem> history = (TreeView<ReportItem>) window.lookup("#guestHistoryTree");
            assertEquals(1, history.getRoot().getChildren().get(2).getChildren().size());
        });
    }
    @Test void invalidReportDraftCannotCancelABookingBeforeValidation() throws Exception {
        fx(() -> {
            setupRecords(); screen(2); click("createBooking"); screen(3);
            @SuppressWarnings("unchecked") TreeView<ReportItem> tree = (TreeView<ReportItem>) window.lookup("#pendingTree");
            tree.getSelectionModel().select(tree.getRoot().getChildren().get(0).getChildren().get(0).getChildren().get(0).getChildren().get(0));
            ((DatePicker) window.lookup("#reportDate")).getEditor().setText("invalid");
            click("cancelReportedBooking");
            assertEquals(BookingStatus.PENDING, system.getBookings().get(0).getStatus());
            assertTrue(text("reportMessage").contains("Report date"));
        });
    }
    @Test void reportsRenderAtSmallSizeAndProduceAReviewImage() throws Exception {
        fx(() -> {
            setupRecords(); screen(2); click("createBooking"); screen(3);
            stage.setWidth(650); stage.setHeight(500);
            window.applyCss(); window.layout();
            assertNotNull(window.lookup("#pendingTree"));
            assertTrue(text("reportSummary").contains("Bookings: 1"));
            stage.setWidth(1000); stage.setHeight(800); window.applyCss(); window.layout();
            var image = window.snapshot(null, null);
            BufferedImage output = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < output.getHeight(); y++) {
                for (int x = 0; x < output.getWidth(); x++) { output.setRGB(x, y, image.getPixelReader().getArgb(x, y)); }
            }
            try {
                Files.createDirectories(Path.of("target"));
                ImageIO.write(output, "png", Path.of("target/ui-smoke.png").toFile());
            } catch (Exception exception) { throw new IllegalStateException(exception); }
        });
    }
    @Test void smartSearchPreviewsWithoutWritesThenBooksReviewedPlot() throws Exception {
        fx(() -> {
            setupRecords(); screen(4); fill("searchBudget", "12.35");
            date("searchDepartureDate", LocalDate.now().plusDays(4)); click("findBestPlot");
            assertTrue(system.getBookings().isEmpty()); assertTrue(text("searchResult").contains("37.05"));
            assertTrue(text("searchResult").contains("does not reserve"));
            click("bookSearchResult"); assertEquals(1, system.getBookings().size());
            assertNotNull(system.getBookings().get(0).getSearchRequest());
            assertTrue(((Button) window.lookup("#bookSearchResult")).isDisabled());
        });
    }
    @Test void smartSearchFiltersAndInvalidatesEditedCriteria() throws Exception {
        fx(() -> {
            setupRecords(); system.getCampsites().get(0).addFacility(new Facility("Pool"));
            screen(4); fill("requiredCampsiteFacilities", "pool; POOL"); click("findBestPlot");
            assertFalse(((Button) window.lookup("#bookSearchResult")).isDisabled());
            fill("searchStars", "5"); assertTrue(((Button) window.lookup("#bookSearchResult")).isDisabled());
            click("findBestPlot"); assertTrue(text("searchMessage").contains("No available plot"));
            assertTrue(system.getBookings().isEmpty());
            fill("searchStars", "3");
            ((DatePicker) window.lookup("#searchDepartureDate")).getEditor().setText("bad-date");
            click("findBestPlot"); assertTrue(text("searchMessage").contains("Departure"));
        });
    }
    @Test void smartSearchStalePreviewIsRejectedAndProducesReviewImage() throws Exception {
        fx(() -> {
            setupRecords(); screen(4); fill("preferredPlotFacilities", "Water"); click("findBestPlot");
            window.applyCss(); window.layout();
            var image = window.snapshot(null, null);
            BufferedImage output = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < output.getHeight(); y++) {
                for (int x = 0; x < output.getWidth(); x++) { output.setRGB(x, y, image.getPixelReader().getArgb(x, y)); }
            }
            try { ImageIO.write(output, "png", Path.of("target/smart-search-smoke.png").toFile()); }
            catch (Exception exception) { throw new IllegalStateException(exception); }
            Campsite site = system.getCampsites().get(0);
            system.createBooking(system.getGuests().get(0), site.getAreas().get(0), LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(2), new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, new BigDecimal("20")));
            click("bookSearchResult"); assertEquals(1, system.getBookings().size());
            assertTrue(text("searchMessage").contains("overlapping"));
            assertTrue(((Button) window.lookup("#bookSearchResult")).isDisabled());
        });
    }

    private void saveReviewImage(String filename) {
        window.applyCss(); window.layout();
        var image = window.snapshot(null, null);
        BufferedImage output = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < output.getHeight(); y++) {
            for (int x = 0; x < output.getWidth(); x++) { output.setRGB(x, y, image.getPixelReader().getArgb(x, y)); }
        }
        try { ImageIO.write(output, "png", Path.of("target", filename).toFile()); }
        catch (Exception exception) { throw new IllegalStateException(exception); }
    }

    private Plot addReplacement() {
        Campsite site = system.getCampsites().get(0);
        Plot replacement = new Plot("P2", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal("15"), null);
        system.registerPlot(site, site.getAreas().get(0), replacement); return replacement;
    }
    @Test void removalUiReviewsThenMovesBookingAndRefreshesReports() throws Exception {
        fx(() -> {
            setupRecords(); Plot replacement = addReplacement(); screen(2); click("createBooking"); screen(0);
            Plot original = system.getBookings().get(0).getPlot(); click("reviewPlotRemoval");
            assertFalse(original.isRetired()); assertTrue(text("plotRemovalDetails").contains("P1 → P2")); saveReviewImage("plot-removal-smoke.png");
            click("confirmPlotRemoval"); assertTrue(original.isRetired()); assertSame(replacement, system.getBookings().get(0).getPlot());
            assertEquals(new BigDecimal("12.35"), system.getBookings().get(0).getAgreedNightlyPrice());
            screen(3); assertTrue(text("reportSummary").contains("Bookings: 1"));
            screen(1);
            @SuppressWarnings("unchecked") TreeView<ReportItem> history = (TreeView<ReportItem>) window.lookup("#guestHistoryTree");
            assertTrue(history.getRoot().getChildren().get(0).getChildren().get(0).getValue().getDetails().contains("P2"));
        });
    }
    @Test void removalUiBlocksImpossiblePlanAndSelectionChangesInvalidateReview() throws Exception {
        fx(() -> {
            setupRecords(); screen(2); click("createBooking"); screen(0); click("reviewPlotRemoval");
            assertTrue(text("campsiteMessage").contains("Cannot remove plot"));
            assertTrue(((Button) window.lookup("#confirmPlotRemoval")).isDisabled());
            assertFalse(system.getBookings().get(0).getPlot().isRetired());
            Plot replacement = addReplacement(); screen(1); screen(0); click("reviewPlotRemoval");
            @SuppressWarnings("unchecked") ComboBox<Plot> choice = (ComboBox<Plot>) window.lookup("#selectedPlot");
            choice.setValue(replacement); assertTrue(((Button) window.lookup("#confirmPlotRemoval")).isDisabled());
            assertTrue(system.getRetiredPlots().isEmpty());
        });
    }
    @Test void removalUiRejectsStaleReviewWithoutPartialMutation() throws Exception {
        fx(() -> {
            setupRecords(); Plot replacement = addReplacement(); screen(2); click("createBooking"); screen(0); click("reviewPlotRemoval");
            Plot source = system.getBookings().get(0).getPlot();
            system.registerBooking(new Booking(2, system.getGuests().get(0), replacement, LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(2), new BookingPreferences(PlotType.PITCH, 2, false, 0, 0, new BigDecimal("20")), new BigDecimal("15")));
            click("confirmPlotRemoval"); assertFalse(source.isRetired()); assertSame(source, system.getBookings().get(0).getPlot());
            assertTrue(text("campsiteMessage").contains("no longer valid"));
            assertTrue(((Button) window.lookup("#confirmPlotRemoval")).isDisabled());
        });
    }

    @Test void dataUiSavesResetsLoadsAndRebindsFormsToRestoredModel() throws Exception {
        fx(() -> {
            setupRecords(); screen(2); click("createBooking"); screen(5);
            Path file = temporaryFolder.resolve("ui.cbs"); fill("snapshotPath", file.toString()); click("saveSnapshot");
            assertTrue(Files.exists(file)); assertTrue(text("dataMessage").contains("Saved"));
            click("resetSession"); assertSame(system, window.getSystem()); assertTrue(text("dataMessage").contains("Confirm"));
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("resetSession");
            window.applyCss(); window.layout(); assertTrue(window.getSystem().getCampsites().isEmpty());
            assertTrue(Files.exists(file));
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("loadSnapshot");
            window.applyCss(); window.layout(); assertEquals(1, window.getSystem().getBookings().size());
            assertNotSame(system, window.getSystem()); assertTrue(text("dataMessage").contains("Loaded"));
            screen(3); assertTrue(text("reportSummary").contains("Bookings: 1"));
            screen(0); fill("campsiteName", "After load"); fill("campsiteAddress", "Address"); fill("campsiteContact", "Contact"); click("createCampsite");
            assertEquals(2, window.getSystem().getCampsites().size()); assertEquals(1, system.getCampsites().size());
        });
    }
    @Test void dataUiRequiresLoadConfirmationAndKeepsSessionOnInvalidFile() throws Exception {
        fx(() -> {
            setupRecords(); screen(5); Path bad = temporaryFolder.resolve("bad.cbs");
            try { Files.writeString(bad, "invalid file"); } catch (Exception exception) { throw new IllegalStateException(exception); }
            fill("snapshotPath", bad.toString()); click("loadSnapshot");
            assertTrue(text("dataMessage").contains("Confirm")); assertSame(system, window.getSystem());
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("loadSnapshot");
            assertTrue(text("dataMessage").contains("Current session data was kept")); assertSame(system, window.getSystem());
            assertFalse(((CheckBox) window.lookup("#confirmSessionReplace")).isSelected());
        });
    }
    @Test void dataUiRequiresOverwriteAndRetainsFileOnRejectedSave() throws Exception {
        fx(() -> {
            setupRecords(); screen(5); Path file = temporaryFolder.resolve("existing.cbs");
            try { Files.writeString(file, "original"); } catch (Exception exception) { throw new IllegalStateException(exception); }
            fill("snapshotPath", file.toString()); click("saveSnapshot"); assertTrue(text("dataMessage").contains("Confirm overwrite"));
            try { assertEquals("original", Files.readString(file)); } catch (Exception exception) { throw new IllegalStateException(exception); }
            ((CheckBox) window.lookup("#allowSnapshotOverwrite")).setSelected(true); click("saveSnapshot");
            assertTrue(text("dataMessage").contains("Saved")); assertFalse(((CheckBox) window.lookup("#allowSnapshotOverwrite")).isSelected());
        });
    }
    @Test void resetClearsSearchPreviewsAndProducesDataTabReviewImage() throws Exception {
        fx(() -> {
            setupRecords(); screen(4); click("findBestPlot"); assertFalse(((Button) window.lookup("#bookSearchResult")).isDisabled());
            screen(5); ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("resetSession");
            window.applyCss(); window.layout();
            var image = window.snapshot(null, null);
            BufferedImage output = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < output.getHeight(); y++) {
                for (int x = 0; x < output.getWidth(); x++) { output.setRGB(x, y, image.getPixelReader().getArgb(x, y)); }
            }
            try { ImageIO.write(output, "png", Path.of("target/data-smoke.png").toFile()); }
            catch (Exception exception) { throw new IllegalStateException(exception); }
            screen(4); assertTrue(((Button) window.lookup("#bookSearchResult")).isDisabled());
            assertTrue(window.getSystem().getGuests().isEmpty());
        });
    }

    @Test void completeDesktopJourneySurvivesReassignmentResetAndReload() throws Exception {
        fx(() -> {
            fill("campsiteName", "Sample Lake"); fill("campsiteAddress", "Example address");
            fill("campsiteStars", "3"); fill("campsiteContact", "Example contact"); click("createCampsite");
            fill("areaId", "A"); click("createArea");
            fill("plotId", "P1"); fill("plotArea", "30"); fill("plotCapacity", "4"); fill("plotPrice", "12.35"); click("createPlot");
            fill("facilityName", "Pool"); click("addCampsiteFacility");
            fill("facilityName", "Water"); click("addPlotFacility");
            fill("areaId", "B"); click("createArea"); click("linkPlot");
            fill("plotId", "P2"); fill("plotPrice", "15.00"); click("createPlot");
            click("addPlotFacility");
            assertSame(system.getCampsites().get(0).getAreas().get(0).getPlots().get(0),
                    system.getCampsites().get(0).getAreas().get(1).getPlots().get(0));
            screen(1); fill("guestName", "Sample Guest"); date("guestBirthDate", LocalDate.of(2000, 1, 1));
            fill("guestContact", "Example contact"); click("createGuest");
            screen(4); date("searchArrivalDate", LocalDate.now().plusDays(7)); date("searchDepartureDate", LocalDate.now().plusDays(10));
            fill("searchStars", "3"); fill("requiredCampsiteFacilities", "pool");
            fill("requiredPlotFacilities", "\u00a0; Water ;\u202f"); fill("preferredPlotFacilities", "Water"); click("findBestPlot");
            assertTrue(text("searchResult").contains("37.05")); click("bookSearchResult");
            assertEquals(1, system.getBookings().size()); assertEquals("P1", system.getBookings().get(0).getPlot().getId());
            screen(3); assertTrue(text("reportSummary").contains("Bookings: 1")); assertTrue(text("reportSummary").contains("37.05"));
            screen(0);
            @SuppressWarnings("unchecked") ComboBox<Plot> choice = (ComboBox<Plot>) window.lookup("#selectedPlot");
            choice.setValue(system.getBookings().get(0).getPlot()); click("reviewPlotRemoval");
            assertTrue(text("plotRemovalDetails").contains("P1 → P2")); click("confirmPlotRemoval");
            screen(5); Path file = temporaryFolder.resolve("full journey.cbs"); fill("snapshotPath", file.toString()); click("saveSnapshot");
            assertTrue(text("dataMessage").contains("Saved"));
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("resetSession");
            window.applyCss(); window.layout(); assertTrue(window.getSystem().getBookings().isEmpty());
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("loadSnapshot");
            window.applyCss(); window.layout(); CampsiteSystem restored = window.getSystem();
            assertEquals("P2", restored.getBookings().get(0).getPlot().getId());
            assertEquals(new BigDecimal("37.05"), restored.getBookings().get(0).getTotalPrice());
            assertEquals(1, restored.getRetiredPlots().size());
            screen(3);
            @SuppressWarnings("unchecked") TreeView<ReportItem> tree = (TreeView<ReportItem>) window.lookup("#pendingTree");
            tree.getSelectionModel().select(tree.getRoot().getChildren().get(0).getChildren().get(1).getChildren().get(0).getChildren().get(0));
            assertTrue(text("reportDetails").contains("P2")); saveReviewImage("lifecycle-smoke.png"); click("cancelReportedBooking");
            assertTrue(text("reportSummary").contains("Bookings: 0")); screen(1);
            @SuppressWarnings("unchecked") TreeView<ReportItem> history = (TreeView<ReportItem>) window.lookup("#guestHistoryTree");
            assertEquals(1, history.getRoot().getChildren().get(2).getChildren().size());
            assertEquals(BookingStatus.CANCELLED, restored.getBookings().get(0).getStatus());
        });
    }

    private void loadDemoThroughControls() {
        screen(5); ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("loadDemoData");
        window.applyCss(); window.layout();
    }
    @Test void demoLoadingRequiresConfirmationThenRefreshesRecordsReportsAndArchiveHistory() throws Exception {
        fx(() -> {
            setupRecords(); screen(5); fill("snapshotPath", temporaryFolder.resolve("keep path.cbs").toString());
            click("loadDemoData"); assertSame(system, window.getSystem()); assertEquals(1, system.getGuests().size());
            assertTrue(text("dataMessage").contains("Confirm")); loadDemoThroughControls();
            CampsiteSystem demo = window.getSystem(); assertNotSame(system, demo);
            assertEquals(3, demo.getCampsites().size()); assertEquals(6, demo.getGuests().size()); assertEquals(6, demo.getBookings().size());
            assertTrue(text("dataMessage").contains("Demo data loaded"));
            assertEquals(temporaryFolder.resolve("keep path.cbs").toString(), ((TextField) window.lookup("#snapshotPath")).getText());
            assertFalse(((CheckBox) window.lookup("#confirmSessionReplace")).isSelected());
            screen(3); assertTrue(text("reportSummary").contains("Bookings: 3")); assertTrue(text("reportSummary").contains("365.05"));
            screen(1); fill("guestLookupId", "6"); click("loadGuestHistory");
            @SuppressWarnings("unchecked") TreeView<ReportItem> history = (TreeView<ReportItem>) window.lookup("#guestHistoryTree");
            TreeItem<ReportItem> completed = history.getRoot().getChildren().get(1).getChildren().get(0);
            history.getSelectionModel().select(completed); assertTrue(text("guestBookingDetails").contains("P0"));
        });
    }
    @Test void demoReloadReplacesRatherThanAppendsAndSavedDemoCanBeRestored() throws Exception {
        fx(() -> {
            loadDemoThroughControls(); CampsiteSystem first = window.getSystem();
            loadDemoThroughControls(); assertNotSame(first, window.getSystem()); assertEquals(6, window.getSystem().getGuests().size());
            Path file = temporaryFolder.resolve("demo.cbs"); fill("snapshotPath", file.toString()); click("saveSnapshot");
            assertTrue(text("dataMessage").contains("Saved"));
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("resetSession");
            window.applyCss(); window.layout(); assertTrue(window.getSystem().getGuests().isEmpty());
            ((CheckBox) window.lookup("#confirmSessionReplace")).setSelected(true); click("loadSnapshot");
            window.applyCss(); window.layout(); assertEquals(6, window.getSystem().getBookings().size());
            screen(3); assertTrue(text("reportSummary").contains("365.05"));
        });
    }
    @Test void demoOptionsSupportSearchNewBookingAndAReviewImage() throws Exception {
        fx(() -> {
            loadDemoThroughControls(); screen(4);
            date("searchArrivalDate", LocalDate.now().plusDays(1)); date("searchDepartureDate", LocalDate.now().plusDays(4));
            fill("searchStars", "4"); fill("searchBudget", "25"); fill("requiredCampsiteFacilities", "Pool");
            fill("requiredPlotFacilities", "Water"); ((CheckBox) window.lookup("#searchElectricity")).setSelected(true); click("findBestPlot");
            assertTrue(text("searchResult").contains("P2")); assertTrue(text("searchResult").contains("54.00"));
            click("bookSearchResult"); assertEquals(7, window.getSystem().getBookings().size());
            assertEquals("P2", window.getSystem().getBookings().get(6).getPlot().getId());
            screen(3); assertTrue(text("reportSummary").contains("Bookings: 4")); assertTrue(text("reportSummary").contains("419.05"));
            saveReviewImage("demo-data-smoke.png");
        });
    }

}
