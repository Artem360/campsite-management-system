package com.booking.model;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AutomaticIdentifiersTest {
    private final LocalDate birthDate = LocalDate.of(2000, 1, 1);

    @Test void generatedCampsitesAreRegisteredAndSequential() {
        CampsiteSystem system = new CampsiteSystem();
        Campsite first = system.createCampsite("Lake", "Address", 3, "Contact");
        Campsite second = system.createCampsite("Forest", "Address", 0, "Contact");
        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertSame(first, system.getCampsites().get(0));
        system.registerArea(second, new CampingArea("A", ""));
        assertEquals(1, second.getAreas().size());
    }

    @Test void generatedGuestsAreRegisteredAndSequential() {
        CampsiteSystem system = new CampsiteSystem();
        Guest first = system.createGuest("Sample", birthDate, "Contact", null);
        Guest second = system.createGuest("Other", birthDate, "Contact", "Notes");
        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertSame(second, system.getGuests().get(1));
        assertEquals("", first.getNotes());
    }

    @Test void generatedIdsFollowHighestManualIdRatherThanInsertionOrder() {
        CampsiteSystem system = new CampsiteSystem();
        system.registerCampsite(new Campsite(40, "Lake", "Address", 0, "Contact"));
        system.registerCampsite(new Campsite(5, "Other", "Address", 0, "Contact"));
        system.registerGuest(new Guest(70, "Sample", birthDate, "Contact", ""));
        system.registerGuest(new Guest(3, "Other", birthDate, "Contact", ""));
        assertEquals(41, system.createCampsite("New", "Address", 0, "Contact").getId());
        assertEquals(71, system.createGuest("New", birthDate, "Contact", "").getId());
    }

    @Test void failedCreationDoesNotWriteOrConsumeIds() {
        CampsiteSystem system = new CampsiteSystem();
        assertThrows(IllegalArgumentException.class, () -> system.createCampsite(" ", "Address", 0, "Contact"));
        assertThrows(IllegalArgumentException.class, () -> system.createCampsite("Lake", "Address", 6, "Contact"));
        assertThrows(IllegalArgumentException.class, () -> system.createGuest("Sample", null, "Contact", ""));
        assertThrows(IllegalArgumentException.class, () -> system.createGuest("Sample", LocalDate.now().plusDays(1), "Contact", ""));
        assertTrue(system.getCampsites().isEmpty());
        assertTrue(system.getGuests().isEmpty());
        assertEquals(1, system.createCampsite("Lake", "Address", 0, "Contact").getId());
        assertEquals(1, system.createGuest("Sample", birthDate, "Contact", "").getId());
    }

    @Test void campsiteAndGuestExhaustionDoesNotOverflowOrWrite() {
        CampsiteSystem system = new CampsiteSystem();
        system.registerCampsite(new Campsite(Long.MAX_VALUE, "Lake", "Address", 0, "Contact"));
        system.registerGuest(new Guest(Long.MAX_VALUE, "Sample", birthDate, "Contact", ""));
        assertThrows(IllegalArgumentException.class, () -> system.createCampsite("New", "Address", 0, "Contact"));
        assertThrows(IllegalArgumentException.class, () -> system.createGuest("New", birthDate, "Contact", ""));
        assertEquals(1, system.getCampsites().size());
        assertEquals(1, system.getGuests().size());
    }

    @Test void idSequencesAreIndependentForEachEntityAndSystem() {
        CampsiteSystem first = new CampsiteSystem();
        CampsiteSystem second = new CampsiteSystem();
        first.createCampsite("Lake", "Address", 0, "Contact");
        assertEquals(2, first.createCampsite("Other", "Address", 0, "Contact").getId());
        assertEquals(1, first.createGuest("Sample", birthDate, "Contact", "").getId());
        assertEquals(1, second.createCampsite("Lake", "Address", 0, "Contact").getId());
        assertEquals(1, second.createGuest("Sample", birthDate, "Contact", "").getId());
    }

    @Test void manualRegistrationCannotReuseAnAutomaticallyGeneratedId() {
        CampsiteSystem system = new CampsiteSystem();
        system.createCampsite("Lake", "Address", 0, "Contact");
        system.createGuest("Sample", birthDate, "Contact", "");
        assertThrows(IllegalArgumentException.class, () -> system.registerCampsite(new Campsite(1, "Other", "Address", 0, "Contact")));
        assertThrows(IllegalArgumentException.class, () -> system.registerGuest(new Guest(1, "Other", birthDate, "Contact", "")));
        assertEquals(1, system.getCampsites().size());
        assertEquals(1, system.getGuests().size());
    }
}
