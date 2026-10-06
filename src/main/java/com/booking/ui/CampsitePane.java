package com.booking.ui;

import com.booking.model.*;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListCursor;
import com.booking.structures.ListView;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/** Campsite hierarchy, physical plot sharing and facilities. */
final class CampsitePane extends VBox {
    private final CampsiteSystem system;
    private boolean refreshing;
    private PlotRemovalPlan removalPlan;
    private final Label removalDetails = UiSupport.label("Review a plan before removing the selected physical plot from all its areas.");
    private final Button removeButton;
    private final Label message = UiSupport.label("Create a campsite, then an area and physical plots. Select records below to view their details.");
    private final Label details = UiSupport.label("");
    private final ComboBox<Campsite> campsite = UiSupport.choice("selectedCampsite", value -> "#" + value.getId() + " — " + value.getName());
    private final ComboBox<CampingArea> area = UiSupport.choice("selectedArea", CampingArea::getId);
    private final ComboBox<Plot> plot = UiSupport.choice("selectedPlot", Plot::getId);
    private final ComboBox<Plot> existingPlot = UiSupport.choice("existingPlot", Plot::getId);
    private final TextField name = UiSupport.field("campsiteName", "");
    private final TextField address = UiSupport.field("campsiteAddress", "");
    private final TextField stars = UiSupport.field("campsiteStars", "0");
    private final TextField contact = UiSupport.field("campsiteContact", "");
    private final TextField areaId = UiSupport.field("areaId", "");
    private final TextField description = UiSupport.field("areaDescription", "");
    private final TextField plotId = UiSupport.field("plotId", "");
    private final ComboBox<PlotType> type = UiSupport.types("plotType");
    private final CheckBox electricity = new CheckBox("Electricity supplied");
    private final TextField bedrooms = UiSupport.field("plotBedrooms", "0");
    private final TextField beds = UiSupport.field("plotBeds", "0");
    private final TextField size = UiSupport.field("plotArea", "20");
    private final TextField capacity = UiSupport.field("plotCapacity", "2");
    private final TextField price = UiSupport.field("plotPrice", "20.00");
    private final TextField photo = UiSupport.field("plotPhoto", "");
    private final TextField facility = UiSupport.field("facilityName", "");

    CampsitePane(CampsiteSystem system) {
        this.system = system;
        removalDetails.setId("plotRemovalDetails");
        removeButton = UiSupport.button("confirmPlotRemoval", "Confirm removal and move bookings", message, this::confirmRemoval);
        removeButton.setDisable(true);
        message.setId("campsiteMessage"); electricity.setId("plotElectricity");
        getChildren().addAll(message, UiSupport.row("Selected campsite", campsite),
                UiSupport.row("Selected area", area), UiSupport.row("Selected physical plot", plot), details,
                UiSupport.heading("Remove physical plot from all areas"),
                UiSupport.label("Unfinished bookings must move within this campsite. Completed/cancelled history and agreed prices are preserved. If any move fails, nothing is removed."),
                UiSupport.button("reviewPlotRemoval", "Review removal plan", message, this::reviewRemoval),
                removalDetails, removeButton, UiSupport.result(message), new Separator(),
                UiSupport.heading("Create campsite"), UiSupport.row("Name", name), UiSupport.row("Address", address),
                UiSupport.row("Stars (0–5)", stars), UiSupport.row("Contact details", contact),
                UiSupport.button("createCampsite", "Create campsite", message, this::createCampsite), UiSupport.result(message),
                new Separator(), UiSupport.heading("Create area in selected campsite"), UiSupport.row("Area ID", areaId),
                UiSupport.row("Description (optional)", description), UiSupport.button("createArea", "Create area", message, this::createArea), UiSupport.result(message),
                new Separator(), UiSupport.heading("Create physical plot in selected area"), UiSupport.row("Plot ID (unique in this campsite)", plotId),
                UiSupport.row("Accommodation type", type), electricity, UiSupport.row("Bedrooms", bedrooms),
                UiSupport.row("Sleeping places (a double bed counts as two)", beds), UiSupport.row("Area in square metres", size),
                UiSupport.row("Maximum guests", capacity), UiSupport.row("Nightly price in EUR", price),
                UiSupport.row("Photo URL (optional, stored as text)", photo),
                UiSupport.button("createPlot", "Create plot", message, this::createPlot), UiSupport.result(message),
                new Separator(), UiSupport.heading("Share an existing physical plot with selected area"),
                UiSupport.label("Select the original plot from this campsite. Sharing adds a zone membership, not extra availability."),
                UiSupport.row("Existing physical plot", existingPlot),
                UiSupport.button("linkPlot", "Link plot to selected area", message, this::linkPlot), UiSupport.result(message),
                new Separator(), UiSupport.heading("Add a facility"), UiSupport.row("Facility name", facility),
                UiSupport.button("addCampsiteFacility", "Add campsite facility", message, this::addCampsiteFacility),
                UiSupport.button("addPlotFacility", "Add selected plot facility", message, this::addPlotFacility), UiSupport.result(message));
        campsite.valueProperty().addListener((observable, old, selected) -> { if (!refreshing) { refresh(); } });
        area.valueProperty().addListener((observable, old, selected) -> { if (!refreshing) { refresh(); } });
        plot.valueProperty().addListener((observable, old, selected) -> { if (!refreshing) { invalidateRemoval(); showDetails(); } });
        type.valueProperty().addListener((observable, old, selected) -> {
            boolean dwelling = selected == PlotType.STATIC_DWELLING;
            electricity.setDisable(dwelling);
            if (dwelling) {
                electricity.setSelected(true);
                if (bedrooms.getText().equals("0")) { bedrooms.setText("1"); }
                if (beds.getText().equals("0")) { beds.setText("2"); }
            } else { bedrooms.setText("0"); beds.setText("0"); }
        });
    }

    void refresh() {
        invalidateRemoval();
        refreshing = true;
        try {
            UiSupport.populate(campsite, system.getCampsites());
            Campsite selected = campsite.getValue();
            UiSupport.populate(area, selected == null ? null : selected.getAreas());
            UiSupport.populate(plot, area.getValue() == null ? null : area.getValue().getPlots());
            CustomLinkedList<Plot> unique = new CustomLinkedList<>();
            if (selected != null) {
                ListCursor<CampingArea> areas = selected.getAreas().cursor();
                while (areas.hasNext()) {
                    ListCursor<Plot> plots = areas.next().getPlots().cursor();
                    while (plots.hasNext()) {
                        Plot value = plots.next();
                        if (!unique.contains(value)) { unique.add(value); }
                    }
                }
            }
            UiSupport.populate(existingPlot, new ListView<>(unique));
        } finally { refreshing = false; }
        showDetails();
    }

    private void invalidateRemoval() {
        removalPlan = null; removeButton.setDisable(true);
        removalDetails.setText("Review a plan before removing the selected physical plot from all its areas.");
    }
    private void reviewRemoval() {
        invalidateRemoval();
        Plot selected = UiSupport.selected(plot, "Plot");
        removalPlan = system.planPlotRemoval(selected);
        StringBuilder text = new StringBuilder("Remove plot " + selected.getId() + " from ALL areas of "
                + selected.getCampsite().getName() + ". Move " + removalPlan.getAssignments().size() + " unfinished booking(s).\n");
        ListCursor<PlotReassignment> moves = removalPlan.getAssignments().cursor();
        while (moves.hasNext()) {
            PlotReassignment move = moves.next(); Booking booking = move.getBooking();
            text.append("Booking #").append(booking.getId()).append(": ").append(selected.getId()).append(" → ")
                    .append(move.getReplacement().getId()).append("; ").append(booking.getArrival()).append(" to ")
                    .append(booking.getDeparture()).append("; agreed EUR ").append(booking.getAgreedNightlyPrice()).append(" per night.\n");
        }
        text.append("Completed/cancelled bookings stay in archived history. This plot and its ID cannot be reused. Confirm to apply this plan.");
        removalDetails.setText(text.toString()); removeButton.setDisable(false);
        UiSupport.success(message, "Removal plan ready. No data changed. Review the moves before confirming.");
    }
    private void confirmRemoval() {
        if (removalPlan == null || removalPlan.getPlot() != plot.getValue()) {
            throw new IllegalArgumentException("Review a new removal plan first.");
        }
        Plot source = removalPlan.getPlot(); int count = removalPlan.getAssignments().size();
        try {
            system.removePlot(removalPlan); refresh();
            removalDetails.setText("Plot " + source.getId() + " removed from all areas. " + count
                    + " booking(s) moved; historical records retained. View Reports or Guests for updated assignments.");
            UiSupport.success(message, "Plot removed successfully. Booking IDs, dates, requirements and agreed prices were preserved.");
        } catch (IllegalArgumentException exception) { invalidateRemoval(); throw exception; }
    }

    private void showDetails() {
        Campsite site = campsite.getValue(); CampingArea zone = area.getValue(); Plot physical = plot.getValue();
        String text = site == null ? "No campsites yet." : site.getName() + " | " + site.getStars() + " stars\n"
                + site.getAddress() + " | " + site.getContactDetails() + "\nCampsite facilities: " + facilities(site.getFacilities());
        if (zone != null) { text += "\nArea " + zone.getId() + ": " + zone.getDescription(); }
        if (physical != null) {
            text += "\nPlot " + physical.getId() + " | " + physical.getType() + " | Electricity: " + physical.hasElectricity()
                    + " | Bedrooms: " + physical.getBedrooms() + " | Sleeping places: " + physical.getBeds()
                    + "\nArea: " + physical.getAreaSquareMetres() + " m² | Maximum guests: " + physical.getMaximumGuests()
                    + " | EUR " + physical.getNightlyPrice() + " per night\nPlot facilities: " + facilities(physical.getFacilities())
                    + "\nPhoto URL: " + physical.getPhotoUrl();
        }
        details.setText(text);
    }

    private String facilities(ListView<Facility> values) {
        StringBuilder text = new StringBuilder(); ListCursor<Facility> cursor = values.cursor();
        while (cursor.hasNext()) { if (text.length() > 0) { text.append(", "); } text.append(cursor.next().getName()); }
        return text.length() == 0 ? "None" : text.toString();
    }
    private void createCampsite() {
        Campsite value = system.createCampsite(name.getText(), address.getText(), FormInput.integer(stars.getText(), "Stars"), contact.getText());
        refresh(); campsite.setValue(value);
        UiSupport.success(message, "Campsite #" + value.getId() + " created: " + value.getName());
    }
    private void createArea() {
        Campsite site = UiSupport.selected(campsite, "Campsite");
        CampingArea value = new CampingArea(areaId.getText(), description.getText());
        system.registerArea(site, value); refresh(); area.setValue(value);
        UiSupport.success(message, "Area " + value.getId() + " created in " + site.getName());
    }
    private void createPlot() {
        Campsite site = UiSupport.selected(campsite, "Campsite"); CampingArea zone = UiSupport.selected(area, "Area");
        Plot value = new Plot(plotId.getText(), UiSupport.selected(type, "Type"), electricity.isSelected(),
                FormInput.integer(bedrooms.getText(), "Bedrooms"), FormInput.integer(beds.getText(), "Sleeping places"),
                FormInput.number(size.getText(), "Area"), FormInput.integer(capacity.getText(), "Maximum guests"),
                FormInput.money(price.getText(), "Nightly price"), photo.getText());
        system.registerPlot(site, zone, value); refresh(); plot.setValue(value);
        UiSupport.success(message, "Plot " + value.getId() + " created in area " + zone.getId());
    }
    private void linkPlot() {
        Plot value = UiSupport.selected(existingPlot, "Existing plot");
        system.registerPlot(UiSupport.selected(campsite, "Campsite"), UiSupport.selected(area, "Area"), value);
        refresh(); plot.setValue(value); UiSupport.success(message, "Plot " + value.getId() + " linked. Booking availability is shared.");
    }
    private void addCampsiteFacility() {
        UiSupport.selected(campsite, "Campsite").addFacility(new Facility(facility.getText()));
        showDetails(); UiSupport.success(message, "Campsite facility added.");
    }
    private void addPlotFacility() {
        UiSupport.selected(plot, "Plot").addFacility(new Facility(facility.getText()));
        showDetails(); UiSupport.success(message, "Plot facility added.");
    }
}
