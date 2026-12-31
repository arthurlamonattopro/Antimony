package org.embeddedt.antimony.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import org.embeddedt.antimony.render.AntimonyCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Redirect(
            method = "renderParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;renderParticle(Lnet/minecraft/client/renderer/BufferBuilder;Lnet/minecraft/entity/Entity;FFFFFF)V"
            )
    )
    private void antimony$renderCulledParticle(Particle particle, BufferBuilder buffer, Entity entity,
                                               float partialTicks, float rotationX, float rotationZ,
                                               float rotationYZ, float rotationXY, float rotationXZ) {
        if (AntimonyCulling.shouldRenderParticle(particle)) {
            particle.renderParticle(buffer, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
        }
    }

    @Redirect(
            method = "renderLitParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;renderParticle(Lnet/minecraft/client/renderer/BufferBuilder;Lnet/minecraft/entity/Entity;FFFFFF)V"
            )
    )
    private void antimony$renderCulledLitParticle(Particle particle, BufferBuilder buffer, Entity entity,
                                                  float partialTicks, float rotationX, float rotationZ,
                                                  float rotationYZ, float rotationXY, float rotationXZ) {
        if (AntimonyCulling.shouldRenderParticle(particle)) {
            particle.renderParticle(buffer, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
        }
    }
}
