package org.embeddedt.antimony.fabric.init;

import net.fabricmc.api.ClientModInitializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AntimonyFabricInitializer implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("AntimonyFabricInitializer");

    @Override
    public void onInitializeClient() {
        try {
            Class.forName("org.embeddedt.antimony.impl.Antimony").getConstructor(IEventBus.class).newInstance(NeoForge.EVENT_BUS);
        } catch(ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
