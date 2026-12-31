package org.embeddedt.antimony.impl.render.frapi;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.RandomSource;
import org.embeddedt.antimony.api.render.chunk.BlockRenderContext;
import org.embeddedt.antimony.impl.render.chunk.compile.ChunkBuildBuffers;

public interface FRAPIRenderHandler {
    boolean INDIGO_PRESENT = isIndigoPresent();

    private static boolean isIndigoPresent() {
        boolean indigoPresent = false;
        try {
            Class.forName("net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderContext");
            indigoPresent = true;
        } catch(Throwable ignored) {}
        return indigoPresent;
    }

    void reset();

    void renderAntimony(BlockRenderContext ctx, ChunkBuildBuffers buffers, PoseStack mStack, RandomSource random);
}
