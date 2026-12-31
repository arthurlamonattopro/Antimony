package org.embeddedt.antimony.mixin;

import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.util.math.MathHelper;
import org.embeddedt.antimony.config.AntimonyConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkRenderDispatcher.class)
public abstract class ChunkRenderDispatcherMixin {
    @Redirect(
            method = "<init>(I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/MathHelper;clamp(III)I",
                    ordinal = 0
            )
    )
    private int antimony$resolveChunkBuilderThreads(int value, int min, int max) {
        int vanilla = MathHelper.clamp(value, min, max);
        return AntimonyConfig.resolveChunkBuilderThreads(value, vanilla, max);
    }
}
