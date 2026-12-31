package org.embeddedt.antimony.impl.render.chunk;

import org.embeddedt.antimony.api.util.ColorABGR;
import org.embeddedt.antimony.api.util.ColorMixer;
import org.embeddedt.antimony.impl.render.ShaderModBridge;

public interface ChunkColorWriter {
    int writeColor(int colorWithAlpha, float aoValue);

    ChunkColorWriter LEGACY = ColorABGR::withAlpha;
    ChunkColorWriter ANTIMONY = (color, ao) -> ColorMixer.mulSingleWithoutAlpha(color, (int)(ao * 255));

    static ChunkColorWriter get() {
        return ShaderModBridge.emulateLegacyColorBrightnessFormat() ? LEGACY : ANTIMONY;
    }
}
