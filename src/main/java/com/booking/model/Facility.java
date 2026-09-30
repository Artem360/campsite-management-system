package com.booking.model;

/** One named facility, such as a pool or Wi-Fi. */
public class Facility {
    private final String name;

    public Facility(String name) {
        this.name = ModelValidation.requiredText(name, "name");
    }

    public String getName() {
        return name;
    }
}
