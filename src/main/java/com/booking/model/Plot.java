package com.booking.model;

import java.math.BigDecimal;
import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;

/** An empty pitch or static dwelling with its own booking references. */
public class Plot {
    Campsite owner;
    private boolean retired;
    private final String id;
    private final PlotType type;
    private final boolean electricity;
    private final int bedrooms;
    private final int beds;
    private final double areaSquareMetres;
    private final int maximumGuests;
    private final BigDecimal nightlyPrice;
    private final String photoUrl;
    private final CustomLinkedList<Facility> facilities = new CustomLinkedList<>();
    private final CustomLinkedList<Booking> bookings = new CustomLinkedList<>();

    public Plot(
            String id,
            PlotType type,
            boolean electricity,
            int bedrooms,
            int beds,
            double areaSquareMetres,
            int maximumGuests,
            BigDecimal nightlyPrice,
            String photoUrl) {
        ModelValidation.required(type, "Plot type");
        if (type == PlotType.STATIC_DWELLING && !electricity) {
            throw new IllegalArgumentException("Static dwellings require electricity.");
        }
        ModelValidation.nonNegative(bedrooms, "Bedrooms");
        ModelValidation.nonNegative(beds, "Beds");
        ModelValidation.nonNegative(areaSquareMetres, "Area");
        if (areaSquareMetres == 0) {
            throw new IllegalArgumentException("Area must be positive.");
        }
        ModelValidation.positive(maximumGuests, "Maximum guests");
        if (type == PlotType.PITCH && (bedrooms != 0 || beds != 0)) {
            throw new IllegalArgumentException("Pitches have no bedrooms or supplied sleeping places.");
        }
        if (type == PlotType.STATIC_DWELLING && (bedrooms < 1 || beds < 1 || maximumGuests > beds)) {
            throw new IllegalArgumentException("Dwellings need bedrooms and enough sleeping places for their capacity.");
        }
        this.id = ModelValidation.requiredText(id, "id");
        this.type = type;
        this.electricity = electricity;
        this.bedrooms = bedrooms;
        this.beds = beds;
        this.areaSquareMetres = areaSquareMetres;
        this.maximumGuests = maximumGuests;
        this.nightlyPrice = ModelValidation.money(nightlyPrice, "Nightly price");
        this.photoUrl = ModelValidation.optionalText(photoUrl);
    }

    public Campsite getCampsite() { return owner; }
    public boolean isRetired() { return retired; }
    void retire() { retired = true; }
    void removeBooking(Booking booking) { bookings.remove(booking); }
    void restoreBookingOrder(ListView<Booking> order) {
        bookings.clear();
        com.booking.structures.ListCursor<Booking> cursor = order.cursor();
        while (cursor.hasNext()) { bookings.add(cursor.next()); }
    }

    public String getId() {
        return id;
    }

    public PlotType getType() {
        return type;
    }

    public boolean hasElectricity() {
        return electricity;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public int getBeds() {
        return beds;
    }

    public double getAreaSquareMetres() {
        return areaSquareMetres;
    }

    public int getMaximumGuests() {
        return maximumGuests;
    }

    public BigDecimal getNightlyPrice() {
        return nightlyPrice;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public ListView<Facility> getFacilities() {
        return new ListView<>(facilities);
    }

    public ListView<Booking> getBookings() {
        return new ListView<>(bookings);
    }
    void addBooking(Booking value) {
        bookings.add(value);
    }
    public void addFacility(Facility facility) {
        ModelValidation.required(facility, "Facility");
        facilities.add(facility);
    }
}
