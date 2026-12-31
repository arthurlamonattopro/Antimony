package org.embeddedt.antimony.render;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.embeddedt.antimony.config.AntimonyConfig;
import org.embeddedt.antimony.mixin.ContainerLocalRenderInformationAccessor;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Tracks the chunk sections that survived terrain occlusion culling for the current frame and uses that set to
 * reject entities and particles which cannot possibly be seen.
 */
public final class AntimonyCulling {
    private static final LongOpenHashSet VISIBLE_SECTIONS = new LongOpenHashSet();
    private static WeakReference<List<?>> lastRenderInfos = new WeakReference<List<?>>(null);
    private static volatile boolean ready;

    private AntimonyCulling() {
    }

    public static void updateVisibleSections(List<?> renderInfos) {
        // setupTerrain only rebuilds renderInfos when the camera moved or chunks changed. Avoid rebuilding the set on
        // every stationary frame while still clearing stale state when a new list is installed.
        if (renderInfos != null && renderInfos == lastRenderInfos.get()) {
            return;
        }
        lastRenderInfos = new WeakReference<List<?>>(renderInfos);
        VISIBLE_SECTIONS.clear();
        if (renderInfos == null || renderInfos.isEmpty()) {
            ready = false;
            return;
        }
        for (Object info : renderInfos) {
            try {
                RenderChunk chunk = ((ContainerLocalRenderInformationAccessor) info).antimony$getRenderChunk();
                if (chunk != null) {
                    BlockPos pos = chunk.getPosition();
                    VISIBLE_SECTIONS.add(pack(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4));
                }
            } catch (Throwable ignored) {
                // Never let a compatibility issue break terrain setup.
            }
        }
        ready = !VISIBLE_SECTIONS.isEmpty();
    }

    private static long pack(int x, int y, int z) {
        return (x & 0x1FFFFFL) | ((z & 0x1FFFFFL) << 21) | ((y & 0xFFFL) << 42);
    }

    private static boolean isSectionVisible(int sectionX, int sectionY, int sectionZ) {
        return VISIBLE_SECTIONS.contains(pack(sectionX, sectionY, sectionZ));
    }

    public static boolean shouldRenderEntity(Entity entity) {
        if (!AntimonyConfig.entityCulling || !ready) {
            return true;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || player.isSpectator()) {
            return true;
        }
        if (entity == null || entity == player || entity == mc.getRenderViewEntity()) {
            return true;
        }
        if (entity instanceof EntityPlayer) {
            // Keep players visible for name tags and PvP compatibility.
            return true;
        }
        if (entity.ignoreFrustumCheck || entity.isGlowing() || entity.isRidingOrBeingRiddenBy(player)
                || entity.isDead) {
            return true;
        }
        AxisAlignedBB box = entity.getRenderBoundingBox();
        if (box == null) {
            box = entity.getEntityBoundingBox();
        }
        if (box == null) {
            return true;
        }
        return isBoxVisible(box.grow(0.5D));
    }

    public static boolean shouldRenderParticle(Particle particle) {
        if (!AntimonyConfig.particleCulling || !ready) {
            return true;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || player.isSpectator()) {
            return true;
        }
        if (particle == null) {
            return true;
        }
        AxisAlignedBB box = particle.getBoundingBox();
        if (box == null) {
            return true;
        }
        return isBoxVisible(box);
    }

    private static boolean isBoxVisible(AxisAlignedBB box) {
        int minX = MathHelper.floor(box.minX) >> 4;
        int maxX = MathHelper.floor(box.maxX) >> 4;
        int minY = MathHelper.floor(box.minY) >> 4;
        int maxY = MathHelper.floor(box.maxY) >> 4;
        int minZ = MathHelper.floor(box.minZ) >> 4;
        int maxZ = MathHelper.floor(box.maxZ) >> 4;
        if (maxY < 0 || minY > 15) {
            return false;
        }
        if ((long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1) > 64L) {
            return true;
        }
        for (int y = minY; y <= maxY; ++y) {
            for (int z = minZ; z <= maxZ; ++z) {
                for (int x = minX; x <= maxX; ++x) {
                    if (isSectionVisible(x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
