package com.booking.model;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SmartSearchTest {
    private final CampsiteSystem system = new CampsiteSystem();
    private final LocalDate today = LocalDate.of(2030, 1, 1);
    private ListView<String> names(String... values) {
        CustomLinkedList<String> list = new CustomLinkedList<>();
        for (String value : values) { list.add(value); }
        return new ListView<>(list);
    }
    private SmartSearchRequest request(int stars, ListView<String> requiredSite,
            ListView<String> requiredPlot, ListView<String> preferredSite, ListView<String> preferredPlot) {
        return new SmartSearchRequest(today.plusDays(1), today.plusDays(4),
                new BookingPreferences(PlotType.PITCH, 2, false, 20, 0, new BigDecimal("30")),
                stars, requiredSite, requiredPlot, preferredSite, preferredPlot);
    }
    private SmartSearchRequest plain() { return request(0, names(), names(), names(), names()); }
    private Plot plot(String name, int stars, String price) {
        Campsite site = system.createCampsite(name, "Address", stars, "Contact");
        CampingArea area = new CampingArea("A", ""); system.registerArea(site, area);
        Plot plot = new Plot("P", PlotType.PITCH, false, 0, 0, 30, 4, new BigDecimal(price), null);
        system.registerPlot(site, area, plot); return plot;
    }
    private Guest guest() { return system.createGuest("Example", LocalDate.of(2000, 1, 1), "Contact", ""); }

    @Test void prefersMoreFacilitiesBeforeLowerPriceAcrossCampsites() {
        plot("Cheap", 3, "10"); Plot better = plot("Preferred", 3, "20");
        better.addFacility(new Facility("Water"));
        SmartSearchResult result = system.findBestPlot(request(0, names(), names(), names(), names("water")), today);
        assertSame(better, result.getPlot()); assertEquals(1, result.getPreferenceScore());
        assertEquals(new BigDecimal("60.00"), result.getTotalPrice());
        assertTrue(result.getExplanation().contains("water")); assertTrue(system.getBookings().isEmpty());
    }
    @Test void breaksScoreTiesByPriceThenInsertionOrder() {
        plot("First", 3, "20"); Plot cheap = plot("Second", 3, "10"); plot("Third", 3, "10");
        assertSame(cheap, system.findBestPlot(plain(), today).getPlot());
    }
    @Test void enforcesStarsAndFacilityLevelsWithoutMixingThem() {
        Plot low = plot("Low", 1, "5"); low.addFacility(new Facility("Pool"));
        Plot wrongLevel = plot("Wrong", 4, "6"); wrongLevel.addFacility(new Facility("Pool"));
        Plot correct = plot("Correct", 4, "15"); correct.owner.addFacility(new Facility("Pool"));
        correct.addFacility(new Facility("Water"));
        assertSame(correct, system.findBestPlot(request(3, names("POOL"), names("water"), names(), names()), today).getPlot());
    }
    @Test void duplicateNamesAndDuplicateFacilitiesNeverInflateScore() {
        Plot plot = plot("Site", 3, "10"); plot.addFacility(new Facility("Water")); plot.addFacility(new Facility("WATER"));
        SmartSearchRequest request = request(0, names(), names(), names(), names(" water ", "WATER"));
        assertEquals(1, request.getPreferredPlotFacilities().size());
        assertEquals(1, system.findBestPlot(request, today).getPreferenceScore());
    }
    @Test void copiesCriteriaAndNormalizesUnicodeEdges() {
        CustomLinkedList<String> source = new CustomLinkedList<>(); source.add("\u00a0Pool\u00a0");
        SmartSearchRequest request = request(0, new ListView<>(source), names(), names(), names());
        source.add("Other"); assertEquals(1, request.getRequiredCampsiteFacilities().size());
        assertEquals("Pool", request.getRequiredCampsiteFacilities().get(0));
    }
    @Test void sharedPlotIsConsideredOnceAndUsesFirstArea() {
        Plot plot = plot("Site", 3, "10"); CampingArea second = new CampingArea("B", "");
        system.registerArea(plot.owner, second); system.registerPlot(plot.owner, second, plot);
        SmartSearchResult result = system.findBestPlot(plain(), today);
        assertEquals("A", result.getArea().getId()); assertSame(plot, result.getPlot());
    }
    @Test void excludesOccupiedPlotsAndAllowsAdjacentDates() {
        Plot first = plot("First", 3, "10"); Plot second = plot("Second", 3, "20"); Guest guest = guest();
        system.createBooking(guest, first.owner.getAreas().get(0), today.plusDays(1), today.plusDays(4), plain().getPreferences(), today);
        assertSame(second, system.findBestPlot(plain(), today).getPlot());
        SmartSearchRequest adjacent = new SmartSearchRequest(today.plusDays(4), today.plusDays(5), plain().getPreferences(), 0, names(), names(), names(), names());
        assertSame(first, system.findBestPlot(adjacent, today).getPlot());
    }
    @Test void cancellationRestoresSearchAvailability() {
        Plot plot = plot("Site", 3, "10"); Guest guest = guest();
        Booking booking = system.createBooking(guest, system.findBestPlot(plain(), today), today);
        system.cancelBooking(booking, today); assertSame(plot, system.findBestPlot(plain(), today).getPlot());
    }
    @Test void noMatchHasNoWritesAndConsumesNoBookingId() {
        Plot plot = plot("Site", 3, "10"); Guest guest = guest();
        assertThrows(IllegalArgumentException.class, () -> system.findBestPlot(request(5, names(), names(), names(), names()), today));
        assertEquals(1, system.createBooking(guest, system.findBestPlot(plain(), today), today).getId());
        assertEquals(1, plot.getBookings().size());
    }
    @Test void bookingPreservesImmutableSearchCriteriaAndQuote() {
        plot("Site", 3, "12.35"); SmartSearchRequest request = plain();
        SmartSearchResult result = system.findBestPlot(request, today);
        Booking booking = system.createBooking(guest(), result, today);
        assertSame(request, booking.getSearchRequest()); assertSame(request.getPreferences(), booking.getPreferences());
        assertEquals(new BigDecimal("37.05"), booking.getTotalPrice());
    }
    @Test void stalePreviewCannotDoubleBookOrSilentlySwitchPlots() {
        plot("First", 3, "10"); plot("Second", 3, "20"); Guest guest = guest();
        SmartSearchResult result = system.findBestPlot(plain(), today); system.createBooking(guest, result, today);
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, result, today));
        assertEquals(1, system.getBookings().size()); assertEquals(1, guest.getBookingHistory().size());
    }
    @Test void rejectsForeignResultForeignGuestAndEndedPreview() {
        plot("Site", 3, "10"); SmartSearchResult result = system.findBestPlot(plain(), today);
        CampsiteSystem other = new CampsiteSystem(); Guest foreign = other.createGuest("Other", LocalDate.of(2000, 1, 1), "Contact", "");
        assertThrows(IllegalArgumentException.class, () -> other.createBooking(foreign, result, today));
        assertThrows(IllegalArgumentException.class, () -> system.createBooking(foreign, result, today));
        Guest guest = guest(); assertThrows(IllegalArgumentException.class, () -> system.createBooking(guest, result, today.plusDays(4)));
        assertTrue(system.getBookings().isEmpty());
    }
    @Test void validatesRequestDatesStarsNullsAndBlankNames() {
        assertThrows(IllegalArgumentException.class, () -> request(6, names(), names(), names(), names()));
        assertThrows(IllegalArgumentException.class, () -> request(0, names(" "), names(), names(), names()));
        assertThrows(IllegalArgumentException.class, () -> request(0, null, names(), names(), names()));
        assertThrows(IllegalArgumentException.class, () -> new SmartSearchRequest(today, today, plain().getPreferences(), 0, names(), names(), names(), names()));
        assertThrows(IllegalArgumentException.class, () -> system.findBestPlot(plain(), today.plusDays(4)));
    }
    @Test void enforcesBaseCapacityPowerSizeTypeAndNightlyBudget() {
        plot("Site", 3, "10");
        BookingPreferences demanding = new BookingPreferences(PlotType.PITCH, 5, true, 40, 0, new BigDecimal("9"));
        SmartSearchRequest request = new SmartSearchRequest(today.plusDays(1), today.plusDays(4), demanding, 0, names(), names(), names(), names());
        assertThrows(IllegalArgumentException.class, () -> system.findBestPlot(request, today));
    }
}
