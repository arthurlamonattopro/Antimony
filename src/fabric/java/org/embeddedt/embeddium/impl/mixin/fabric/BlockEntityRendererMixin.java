package org.embeddedt.antimony.impl.mixin.fabric;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import org.embeddedt.antimony.fabric.injectors.BlockEntityRendererInjector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockEntityRenderer.class)
public interface BlockEntityRendererMixin extends BlockEntityRendererInjector {
}
