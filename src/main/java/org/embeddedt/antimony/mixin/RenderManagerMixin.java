package org.embeddedt.antimony.mixin;

import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.embeddedt.antimony.render.AntimonyCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderManager.class)
public abstract class RenderManagerMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void antimony$cullEntity(Entity entityIn, ICamera camera, double camX, double camY, double camZ,
                                     CallbackInfoReturnable<Boolean> cir) {
        if (!AntimonyCulling.shouldRenderEntity(entityIn)) {
            cir.setReturnValue(false);
        }
    }
}
