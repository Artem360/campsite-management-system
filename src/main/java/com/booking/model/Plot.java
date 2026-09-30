package com.booking.model;

import java.math.BigDecimal;
import com.booking.structures.CustomLinkedList;

/** An empty pitch or static dwelling with its own booking references. */
public class Plot {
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
        ModelValidation.money(nightlyPrice, "Nightly price");
        this.id = ModelValidation.requiredText(id, "id");
        this.type = type;
        this.electricity = electricity;
        this.bedrooms = bedrooms;
        this.beds = beds;
        this.areaSquareMetres = areaSquareMetres;
        this.maximumGuests = maximumGuests;
        this.nightlyPrice = nightlyPrice;
        this.photoUrl = ModelValidation.optionalText(photoUrl);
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

    public CustomLinkedList<Facility> getFacilities() {
        return facilities;
    }

    public CustomLinkedList<Booking> getBookings() {
        return bookings;
    }
}
