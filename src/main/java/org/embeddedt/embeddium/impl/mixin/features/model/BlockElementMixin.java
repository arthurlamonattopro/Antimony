package org.embeddedt.antimony.impl.mixin.features.model;

import org.embeddedt.antimony.impl.Antimony;
import net.minecraft.client.renderer.block.model.BlockElement;
import org.embeddedt.antimony.impl.model.EpsilonizableBlockElement;
import org.embeddedt.antimony.impl.util.PlatformUtil;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockElement.class)
public class BlockElementMixin implements EpsilonizableBlockElement {
    @Shadow
    @Final
    public Vector3f from;
    @Shadow
    @Final
    public Vector3f to;

    private boolean antimony$hasEpsilonized;

    @Override
    public synchronized void antimony$epsilonize() {
        if(!antimony$hasEpsilonized) {
            antimony$hasEpsilonized = true;
            if (!PlatformUtil.isLoadValid() || !Antimony.options().performance.useCompactVertexFormat) {
                return;
            }
            antimony$epsilonize(from);
            antimony$epsilonize(to);
        }
    }

    private static void antimony$epsilonize(Vector3f v) {
        v.x = antimony$epsilonize(v.x);
        v.y = antimony$epsilonize(v.y);
        v.z = antimony$epsilonize(v.z);
    }

    private static final float ANTIMONY$MINIMUM_EPSILON = 0.008f;

    private static float antimony$epsilonize(float f) {
        int roundedCoord = Math.round(f);
        float difference = f - roundedCoord;
        // Ignore components that are integers or far enough away from a texel for epsilonizing to be unnecessary
        if(difference == 0 || Math.abs(difference) >= ANTIMONY$MINIMUM_EPSILON) {
            return f;
        } else {
            // "Push" the coordinate slightly further away from the texel so z-fighting is less likely
            // This maps e.g. 0.001 -> 0.01, which should be enough
            return roundedCoord + (difference * 10);
        }
    }
}
