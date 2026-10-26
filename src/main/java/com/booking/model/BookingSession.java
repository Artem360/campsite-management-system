package com.booking.model;

import java.io.IOException;
import java.nio.file.Path;

/** Owns the live model; invalid loads never replace it. Reset does not delete saves. */
public final class BookingSession {
    private CampsiteSystem system;
    public BookingSession(CampsiteSystem system) {
        ModelValidation.required(system, "System"); this.system = system;
    }
    public CampsiteSystem getSystem() { return system; }
    public void save(Path file, boolean allowOverwrite) throws IOException { SystemSnapshot.save(system, file, allowOverwrite); }
    public void load(Path file) throws IOException {
        CampsiteSystem validated = SystemSnapshot.load(file);
        system = validated;
    }
    public void loadDemo(boolean confirmed) {
        if (confirmed) {
            CampsiteSystem prepared = DemoData.create();
            system = prepared;
        }
    }
    public void reset(boolean confirmed) { if (confirmed) { system = new CampsiteSystem(); } }
}
