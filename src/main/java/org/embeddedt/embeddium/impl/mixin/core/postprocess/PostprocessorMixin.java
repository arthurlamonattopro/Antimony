package org.embeddedt.antimony.impl.mixin.core.postprocess;

import org.embeddedt.antimony.impl.world.WorldSlice;
import org.embeddedt.antimony.impl.world.cloned.ClonedChunkSection;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = { WorldSlice.class, ClonedChunkSection.class }, remap = false)
public class PostprocessorMixin {
}
