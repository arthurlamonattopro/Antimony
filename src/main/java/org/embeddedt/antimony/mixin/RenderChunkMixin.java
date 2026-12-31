package org.embeddedt.antimony.mixin;

import com.google.common.collect.Sets;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.ForgeHooksClient;
import org.embeddedt.antimony.config.AntimonyConfig;
import org.embeddedt.antimony.render.AntimonyChunkCache;
import org.embeddedt.antimony.render.AntimonyVisGraph;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

@Mixin(RenderChunk.class)
public abstract class RenderChunkMixin {
    private static final BlockRenderLayer[] ANTIMONY$LAYERS = BlockRenderLayer.values();

    @Shadow
    @Final
    private RenderGlobal renderGlobal;
    @Shadow
    @Final
    private Set<TileEntity> setTileEntities;
    @Shadow
    @Final
    private ReentrantLock lockCompileTask;
    @Shadow
    private ChunkCache worldView;
    @Shadow
    @Final
    private BlockPos.MutableBlockPos position;

    @Shadow
    private void preRenderBlocks(BufferBuilder bufferBuilderIn, BlockPos pos) {
        throw new AssertionError();
    }

    @Shadow
    private void postRenderBlocks(BlockRenderLayer layer, float x, float y, float z, BufferBuilder bufferBuilderIn, CompiledChunk compiledChunkIn) {
        throw new AssertionError();
    }

    // Forge-added methods have no SRG mapping in 1.12.2 and keep their literal name at runtime.
    @Inject(method = "createRegionRenderCache", at = @At("HEAD"), cancellable = true, remap = false)
    private void antimony$createRegionRenderCache(World worldIn, BlockPos from, BlockPos to, int subtract,
                                                 CallbackInfoReturnable<ChunkCache> cir) {
        if (AntimonyConfig.fastChunkCache) {
            cir.setReturnValue(new AntimonyChunkCache(worldIn, from, to, subtract));
        }
    }

    @Inject(method = "rebuildChunk", at = @At("HEAD"), cancellable = true)
    private void antimony$rebuildChunk(float x, float y, float z, ChunkCompileTaskGenerator generator, CallbackInfo ci) {
        if (!AntimonyConfig.fastChunkMeshing) {
            return;
        }
        try {
            this.antimony$rebuildChunkFast(x, y, z, generator);
        } finally {
            this.antimony$releaseWorldView();
        }
        ci.cancel();
    }

    @Inject(method = "rebuildChunk", at = @At("RETURN"))
    private void antimony$releaseAfterVanillaRebuild(float x, float y, float z, ChunkCompileTaskGenerator generator,
                                                     CallbackInfo ci) {
        this.antimony$releaseWorldView();
    }

    private void antimony$releaseWorldView() {
        ChunkCache view = this.worldView;
        if (view instanceof AntimonyChunkCache) {
            ((AntimonyChunkCache) view).release();
        }
    }

    private void antimony$rebuildChunkFast(float x, float y, float z, ChunkCompileTaskGenerator generator) {
        CompiledChunk compiledChunk = new CompiledChunk();
        BlockPos origin = this.position;
        generator.getLock().lock();
        try {
            if (generator.getStatus() != ChunkCompileTaskGenerator.Status.COMPILING) {
                return;
            }
            generator.setCompiledChunk(compiledChunk);
        } finally {
            generator.getLock().unlock();
        }

        AntimonyVisGraph visGraph = AntimonyVisGraph.acquire();
        Set<TileEntity> globalTileEntities = Sets.newHashSet();
        ChunkCache view = this.worldView;

        if (view != null && !view.isEmpty()) {
            RenderChunk.renderChunksUpdated++;
            boolean[] layerUsed = new boolean[ANTIMONY$LAYERS.length];
            BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
            BlockPos.PooledMutableBlockPos cursor = BlockPos.PooledMutableBlockPos.retain();
            try {
                int originX = origin.getX();
                int originY = origin.getY();
                int originZ = origin.getZ();
                for (int zOffset = 0; zOffset < 16; ++zOffset) {
                    for (int yOffset = 0; yOffset < 16; ++yOffset) {
                        for (int xOffset = 0; xOffset < 16; ++xOffset) {
                            cursor.setPos(originX + xOffset, originY + yOffset, originZ + zOffset);
                            IBlockState state = view.getBlockState(cursor);
                            Block block = state.getBlock();

                            if (block == Blocks.AIR) {
                                continue;
                            }

                            if (state.isOpaqueCube()) {
                                visGraph.setOpaqueCube(xOffset, yOffset, zOffset);
                            }

                            if (block.hasTileEntity(state)) {
                                TileEntity tileEntity = view.getTileEntity(cursor, Chunk.EnumCreateEntityType.CHECK);
                                if (tileEntity != null) {
                                    TileEntitySpecialRenderer<TileEntity> renderer =
                                            TileEntityRendererDispatcher.instance.getRenderer(tileEntity);
                                    if (renderer != null) {
                                        if (renderer.isGlobalRenderer(tileEntity)) {
                                            globalTileEntities.add(tileEntity);
                                        } else {
                                            compiledChunk.addTileEntity(tileEntity);
                                        }
                                    }
                                }
                            }

                            EnumBlockRenderType renderType = block.getDefaultState().getRenderType();
                            for (BlockRenderLayer layer : ANTIMONY$LAYERS) {
                                if (!block.canRenderInLayer(state, layer)) {
                                    continue;
                                }
                                ForgeHooksClient.setRenderLayer(layer);
                                int layerId = layer.ordinal();
                                if (renderType != EnumBlockRenderType.INVISIBLE) {
                                    BufferBuilder builder = generator.getRegionRenderCacheBuilder().getWorldRendererByLayerId(layerId);
                                    if (!compiledChunk.isLayerStarted(layer)) {
                                        compiledChunk.setLayerStarted(layer);
                                        this.preRenderBlocks(builder, origin);
                                    }
                                    layerUsed[layerId] |= dispatcher.renderBlock(state, cursor, view, builder);
                                }
                            }
                            ForgeHooksClient.setRenderLayer(null);
                        }
                    }
                }
            } finally {
                cursor.release();
            }

            for (BlockRenderLayer layer : ANTIMONY$LAYERS) {
                if (layerUsed[layer.ordinal()]) {
                    ((CompiledChunkAccessor) (Object) compiledChunk).antimony$setLayerUsed(layer);
                }
                if (compiledChunk.isLayerStarted(layer)) {
                    this.postRenderBlocks(layer, x, y, z,
                            generator.getRegionRenderCacheBuilder().getWorldRendererByLayer(layer), compiledChunk);
                }
            }
        }

        compiledChunk.setVisibility(visGraph.computeVisibility());
        this.lockCompileTask.lock();
        try {
            Set<TileEntity> added = Sets.newHashSet(globalTileEntities);
            Set<TileEntity> removed = Sets.newHashSet(this.setTileEntities);
            added.removeAll(this.setTileEntities);
            removed.removeAll(globalTileEntities);
            this.setTileEntities.clear();
            this.setTileEntities.addAll(globalTileEntities);
            this.renderGlobal.updateTileEntities(removed, added);
        } finally {
            this.lockCompileTask.unlock();
        }
    }
}
