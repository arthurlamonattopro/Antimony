package org.embeddedt.antimony.api.options.storage;

import org.embeddedt.antimony.impl.Antimony;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.embeddedt.antimony.api.options.structure.OptionStorage;

public class MinecraftOptionsStorage implements OptionStorage<Options> {
    public static final MinecraftOptionsStorage INSTANCE = new MinecraftOptionsStorage();

    private final Minecraft client;

    private MinecraftOptionsStorage() {
        this.client = Minecraft.getInstance();
    }

    @Override
    public Options getData() {
        return this.client.options;
    }

    @Override
    public void save() {
        this.getData().save();

        Antimony.logger().info("Flushed changes to Minecraft configuration");
    }
}
