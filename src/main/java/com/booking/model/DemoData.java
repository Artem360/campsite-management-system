package com.booking.model;

import com.booking.structures.CustomLinkedList;
import com.booking.structures.ListView;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Builds a fresh fictional dataset through the usual registration and booking rules. */
public final class DemoData {
    private DemoData() { }

    public static CampsiteSystem create() { return create(LocalDate.now()); }

    public static CampsiteSystem create(LocalDate reference) {
        ModelValidation.required(reference, "Demo reference date");
        CampsiteSystem system = new CampsiteSystem();
        Campsite lake = system.createCampsite("Demo Lake View", "Demo Road, Example Town", 4, "lake@example.invalid");
        lake.addFacility(new Facility("Pool")); lake.addFacility(new Facility("Wi-Fi")); lake.addFacility(new Facility("Playground"));
        CampingArea riverside = area(system, lake, "A", "Riverside pitches");
        CampingArea family = area(system, lake, "B", "Family accommodation and shared P1");
        Plot shared = pitch(system, lake, riverside, "P1", false, 30, 4, "12.35"); shared.addFacility(new Facility("Water"));
        system.registerPlot(lake, family, shared);
        Plot powered = pitch(system, lake, riverside, "P2", true, 40, 6, "18.00"); powered.addFacility(new Facility("Water"));
        Plot couple = dwelling(system, lake, family, "S1", 1, 2, 25, "45.00"); couple.addFacility(new Facility("Kitchenette"));
        Plot chalet = dwelling(system, lake, family, "S2", 2, 4, 50, "70.00");
        chalet.addFacility(new Facility("Kitchen")); chalet.addFacility(new Facility("Private bathroom"));

        Campsite forest = system.createCampsite("Demo Forest Retreat", "Demo Trail, Example Woods", 3, "forest@example.invalid");
        forest.addFacility(new Facility("Wi-Fi")); forest.addFacility(new Facility("Hiking trails"));
        CampingArea wooded = area(system, forest, "C", "Wooded pitches");
        CampingArea cabins = area(system, forest, "D", "Quiet cabins");
        Plot forestPitch = pitch(system, forest, wooded, "P3", true, 50, 6, "16.00"); forestPitch.addFacility(new Facility("Shade"));
        Plot cabin = dwelling(system, forest, cabins, "S3", 1, 2, 35, "40.00"); cabin.addFacility(new Facility("Kitchenette"));

        Campsite budget = system.createCampsite("Demo Budget Meadow", "Demo Lane, Example Meadow", 2, "meadow@example.invalid");
        budget.addFacility(new Facility("Parking"));
        CampingArea grass = area(system, budget, "E", "Small grass pitches");
        CampingArea field = area(system, budget, "F", "Open field pitches");
        Plot small = pitch(system, budget, grass, "P4", false, 20, 2, "8.00"); small.addFacility(new Facility("Water"));
        Plot open = pitch(system, budget, field, "P5", false, 35, 4, "10.00"); open.addFacility(new Facility("Pet friendly"));

        Guest alex = guest(system, "Alex Morgan", "1998-05-12", "alex.morgan@example.invalid");
        Guest jamie = guest(system, "Jamie Taylor", "1995-11-03", "jamie.taylor@example.invalid");
        Guest sam = guest(system, "Sam Rivera", "2001-02-18", "sam.rivera@example.invalid");
        Guest casey = guest(system, "Casey Blake", "1992-08-24", "casey.blake@example.invalid");
        Guest riley = guest(system, "Riley Jordan", "2000-07-09", "riley.jordan@example.invalid");
        Guest taylor = guest(system, "Taylor Reed", "1989-03-27", "taylor.reed@example.invalid");

        SmartSearchRequest search = new SmartSearchRequest(reference.plusDays(7), reference.plusDays(10),
                preferences(PlotType.PITCH, 2, false, 20, 0, "25.00"), 4,
                oneName("Pool"), oneName("Water"), emptyNames(), oneName("Water"));
        system.createBooking(alex, system.findBestPlot(search, reference), reference);
        book(system, jamie, family, reference, 7, 11, preferences(PlotType.STATIC_DWELLING, 4, true, 45, 2, "85.00"));
        book(system, sam, wooded, reference, -1, 2, preferences(PlotType.PITCH, 2, true, 30, 0, "25.00"));
        Booking cancelled = book(system, casey, grass, reference, 5, 7, preferences(PlotType.PITCH, 2, false, 20, 0, "10.00"));
        system.cancelBooking(cancelled, reference);
        book(system, riley, family, reference, -10, -7, preferences(PlotType.STATIC_DWELLING, 2, true, 20, 1, "50.00"));
        Plot archived = pitch(system, lake, riverside, "P0", false, 25, 2, "9.50");
        archived.addFacility(new Facility("Water"));
        book(system, taylor, riverside, reference, -20, -18, preferences(PlotType.PITCH, 2, false, 20, 0, "10.00"));
        system.removePlot(archived, reference);
        return system;
    }

    private static CampingArea area(CampsiteSystem system, Campsite site, String id, String description) {
        CampingArea area = new CampingArea(id, description); system.registerArea(site, area); return area;
    }
    private static Plot pitch(CampsiteSystem system, Campsite site, CampingArea area, String id,
            boolean power, double size, int capacity, String price) {
        Plot plot = new Plot(id, PlotType.PITCH, power, 0, 0, size, capacity, new BigDecimal(price), null);
        system.registerPlot(site, area, plot); return plot;
    }
    private static Plot dwelling(CampsiteSystem system, Campsite site, CampingArea area, String id,
            int bedrooms, int sleepingPlaces, double size, String price) {
        Plot plot = new Plot(id, PlotType.STATIC_DWELLING, true, bedrooms, sleepingPlaces, size,
                sleepingPlaces, new BigDecimal(price), null);
        system.registerPlot(site, area, plot); return plot;
    }
    private static Guest guest(CampsiteSystem system, String name, String birth, String contact) {
        return system.createGuest(name, LocalDate.parse(birth), contact, "Fictional demo guest. No real personal data.");
    }
    private static BookingPreferences preferences(PlotType type, int guests, boolean power, double size, int bedrooms, String budget) {
        return new BookingPreferences(type, guests, power, size, bedrooms, new BigDecimal(budget));
    }
    private static Booking book(CampsiteSystem system, Guest guest, CampingArea area, LocalDate reference,
            int firstDay, int lastDay, BookingPreferences preferences) {
        LocalDate arrival = reference.plusDays(firstDay);
        LocalDate registeredAt = arrival.isBefore(reference) ? arrival : reference;
        return system.createBooking(guest, area, arrival, reference.plusDays(lastDay), preferences, registeredAt);
    }
    private static ListView<String> oneName(String value) {
        CustomLinkedList<String> names = new CustomLinkedList<>(); names.add(value); return new ListView<>(names);
    }
    private static ListView<String> emptyNames() { return new ListView<>(new CustomLinkedList<>()); }
}
