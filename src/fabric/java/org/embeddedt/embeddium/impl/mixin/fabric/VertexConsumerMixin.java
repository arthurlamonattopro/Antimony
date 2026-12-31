package org.embeddedt.antimony.impl.mixin.fabric;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.embeddedt.antimony.fabric.injectors.VertexConsumerInjector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(VertexConsumer.class)
public interface VertexConsumerMixin extends VertexConsumerInjector {
}
