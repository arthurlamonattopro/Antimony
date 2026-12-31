package org.embeddedt.antimony.impl;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;
import org.embeddedt.antimony.impl.compatibility.checks.EarlyDriverScanner;
import org.embeddedt.antimony.impl.compatibility.environment.probe.GraphicsAdapterProbe;
import org.embeddedt.antimony.impl.compatibility.workarounds.Workarounds;

public class AntimonyPreLaunch {
    public static void onPreLaunch() {
        if(FMLLoader.getDist() == Dist.CLIENT) {
            GraphicsAdapterProbe.findAdapters();
            EarlyDriverScanner.scanDrivers();
            Workarounds.init();
        }
    }
}