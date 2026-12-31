package org.embeddedt.antimony.mixin;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import org.embeddedt.antimony.render.AntimonyCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {
    @Shadow
    private List<?> renderInfos;

    @Inject(method = "setupTerrain", at = @At("TAIL"))
    private void antimony$captureVisibleSections(Entity viewEntity, double partialTicks, ICamera camera,
                                                 int frameCount, boolean playerSpectator, CallbackInfo ci) {
        AntimonyCulling.updateVisibleSections(this.renderInfos);
    }
}
