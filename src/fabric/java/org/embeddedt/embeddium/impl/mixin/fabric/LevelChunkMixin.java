package org.embeddedt.antimony.impl.mixin.fabric;

import net.minecraft.world.level.chunk.LevelChunk;
import org.embeddedt.antimony.fabric.injectors.LevelChunkInjector;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelChunk.class)
public class LevelChunkMixin implements LevelChunkInjector {
}
