package com.booking.model;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

/** A preview does not reserve a plot. Booking must recheck its current availability. */
public final class SmartSearchResult {
    final CampsiteSystem owner;
    private final SmartSearchRequest request;
    private final Campsite campsite;
    private final CampingArea area;
    private final Plot plot;
    private final int preferenceScore;
    private final BigDecimal nightlyPrice;
    private final String explanation;

    SmartSearchResult(CampsiteSystem owner, SmartSearchRequest request, Campsite campsite,
            CampingArea area, Plot plot, int preferenceScore, String matched) {
        this.owner = owner; this.request = request; this.campsite = campsite; this.area = area;
        this.plot = plot; this.preferenceScore = preferenceScore; this.nightlyPrice = plot.getNightlyPrice();
        this.explanation = "All mandatory requirements met. Preferred facilities matched: " + preferenceScore
                + " (" + matched + "). Rank: more preferred facilities, then lower stay price, then first encountered."
                + " This preview does not reserve the plot; availability is checked again when booking.";
    }
    public SmartSearchRequest getRequest() { return request; }
    public Campsite getCampsite() { return campsite; }
    public CampingArea getArea() { return area; }
    public Plot getPlot() { return plot; }
    public int getPreferenceScore() { return preferenceScore; }
    public BigDecimal getNightlyPrice() { return nightlyPrice; }
    public long getNumberOfNights() { return ChronoUnit.DAYS.between(request.getArrival(), request.getDeparture()); }
    public BigDecimal getTotalPrice() { return nightlyPrice.multiply(BigDecimal.valueOf(getNumberOfNights())); }
    public String getExplanation() { return explanation; }
}
