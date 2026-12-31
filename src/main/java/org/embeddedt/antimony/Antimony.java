package org.embeddedt.antimony;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.embeddedt.antimony.command.CommandAntimony;
import org.embeddedt.antimony.config.AntimonyConfig;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.Collections;
import java.util.List;

@Mod(
        modid = AntimonyConstants.MOD_ID,
        name = AntimonyConstants.MOD_NAME,
        version = AntimonyConstants.VERSION,
        acceptableRemoteVersions = "*",
        clientSideOnly = true,
        guiFactory = "org.embeddedt.antimony.gui.AntimonyGuiFactory",
        dependencies = "required-after:mixinbooter"
)
public class Antimony implements ILateMixinLoader {
    private static final Logger LOGGER = LogManager.getLogger("Antimony");

    public static Logger logger() {
        return LOGGER;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        AntimonyConfig.load(event.getModConfigurationDirectory());
        LOGGER.info("Antimony 1.12.2 renderer initialized");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide().isClient()) {
            CommandAntimony.register();
        }
    }

    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList("antimony.mixins.json");
    }
}
