package org.embeddedt.antimony.mixin;

import net.minecraft.block.BlockLeaves;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.embeddedt.antimony.config.AntimonyConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockLeaves.class)
public abstract class BlockLeavesMixin {
    @Shadow
    protected boolean leavesFancy;

    @Inject(method = "shouldSideBeRendered", at = @At("HEAD"), cancellable = true)
    private void antimony$cullLeafFaces(IBlockState blockState, IBlockAccess blockAccess, BlockPos pos,
                                        EnumFacing side, CallbackInfoReturnable<Boolean> cir) {
        if (!AntimonyConfig.leavesCulling || !this.leavesFancy) {
            return;
        }
        if (blockAccess.getBlockState(pos.offset(side)).getBlock() instanceof BlockLeaves) {
            cir.setReturnValue(false);
        }
    }
}
