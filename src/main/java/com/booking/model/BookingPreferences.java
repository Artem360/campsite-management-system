package com.booking.model;

import java.math.BigDecimal;

/** Immutable requested criteria; budget is the maximum agreed price per night in EUR. */
public class BookingPreferences {
    private final PlotType type;
    private final int guestCount;
    private final boolean electricityRequired;
    private final double minimumAreaSquareMetres;
    private final int minimumBedrooms;
    private final BigDecimal maximumNightlyPrice;

    public BookingPreferences(
            PlotType type,
            int guestCount,
            boolean electricityRequired,
            double minimumAreaSquareMetres,
            int minimumBedrooms,
            BigDecimal maximumNightlyPrice) {
        ModelValidation.required(type, "Requested type");
        ModelValidation.positive(guestCount, "Guest count");
        ModelValidation.nonNegative(minimumAreaSquareMetres, "Minimum area");
        ModelValidation.nonNegative(minimumBedrooms, "Minimum bedrooms");
        this.type = type;
        this.guestCount = guestCount;
        this.electricityRequired = electricityRequired;
        this.minimumAreaSquareMetres = minimumAreaSquareMetres;
        this.minimumBedrooms = minimumBedrooms;
        this.maximumNightlyPrice = ModelValidation.money(maximumNightlyPrice, "Maximum nightly price");
    }

    public PlotType getType() {
        return type;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public boolean isElectricityRequired() {
        return electricityRequired;
    }

    public double getMinimumAreaSquareMetres() {
        return minimumAreaSquareMetres;
    }

    public int getMinimumBedrooms() {
        return minimumBedrooms;
    }

    public BigDecimal getMaximumNightlyPrice() {
        return maximumNightlyPrice;
    }
}
