package org.embeddedt.antimony.impl.gui.options.storage;

import org.embeddedt.antimony.impl.Antimony;
import org.embeddedt.antimony.api.options.structure.OptionStorage;
import org.embeddedt.antimony.impl.gui.AntimonyOptions;

import java.io.IOException;

public class AntimonyOptionsStorage implements OptionStorage<AntimonyOptions> {
    private final AntimonyOptions options;

    public AntimonyOptionsStorage() {
        this.options = Antimony.options();
    }

    @Override
    public AntimonyOptions getData() {
        return this.options;
    }

    @Override
    public void save() {
        try {
            AntimonyOptions.writeToDisk(this.options);
        } catch (IOException e) {
            throw new RuntimeException("Couldn't save configuration changes", e);
        }

        Antimony.logger().info("Flushed changes to Antimony configuration");
    }
}
