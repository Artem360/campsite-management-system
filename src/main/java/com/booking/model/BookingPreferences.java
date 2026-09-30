package com.booking.model;

import java.math.BigDecimal;

/** Immutable requested criteria; budget currently means the total stay price. */
public class BookingPreferences {
    private final PlotType type;
    private final int guestCount;
    private final boolean electricityRequired;
    private final double minimumAreaSquareMetres;
    private final int minimumBedrooms;
    private final BigDecimal maximumTotalPrice;

    public BookingPreferences(
            PlotType type,
            int guestCount,
            boolean electricityRequired,
            double minimumAreaSquareMetres,
            int minimumBedrooms,
            BigDecimal maximumTotalPrice) {
        ModelValidation.required(type, "Requested type");
        ModelValidation.positive(guestCount, "Guest count");
        ModelValidation.nonNegative(minimumAreaSquareMetres, "Minimum area");
        ModelValidation.nonNegative(minimumBedrooms, "Minimum bedrooms");
        ModelValidation.money(maximumTotalPrice, "Maximum total price");
        this.type = type;
        this.guestCount = guestCount;
        this.electricityRequired = electricityRequired;
        this.minimumAreaSquareMetres = minimumAreaSquareMetres;
        this.minimumBedrooms = minimumBedrooms;
        this.maximumTotalPrice = maximumTotalPrice;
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

    public BigDecimal getMaximumTotalPrice() {
        return maximumTotalPrice;
    }
}
