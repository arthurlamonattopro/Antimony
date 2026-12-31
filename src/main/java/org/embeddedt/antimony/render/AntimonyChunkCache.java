package org.embeddedt.antimony.render;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * ChunkCache specialization that snapshots the 18x18x18 block and light data used while meshing a chunk into flat
 * arrays on first use.
 * <p>
 * Chunk meshing queries the same block states and light values repeatedly (once for the block itself, once per
 * face in the model renderer, once for AO/smooth lighting, ...). Avoiding the coordinate decoding and chunk section
 * indirection on those repeated lookups is the largest CPU saving available without replacing the Forge model
 * pipeline itself.
 * <p>
 * The snapshot is allocated lazily on the builder thread and released as soon as the chunk has been compiled. Keeping
 * it alive would retain a 5,832 element array for every rendered chunk (tens of thousands of chunks on large render
 * distances); after release this class behaves like a regular {@link ChunkCache}.
 */
public final class AntimonyChunkCache extends ChunkCache {
    private static final int MAX_LOCAL_VOLUME = 32 * 32 * 32;
    private static final EnumFacing[] FACINGS = EnumFacing.values();

    private final int minX;
    private final int minY;
    private final int minZ;
    private final int sizeX;
    private final int sizeY;
    private final int sizeZ;
    private final int layerSize;
    private final int volume;
    private final boolean useLocal;
    private final boolean hasSkyLight;

    private IBlockState[] states;
    private byte[] skyLight;
    private byte[] blockLight;
    private volatile boolean initialized;
    private volatile boolean released;

    public AntimonyChunkCache(World world, BlockPos from, BlockPos to, int subtract) {
        super(world, from, to, subtract);
        this.minX = from.getX();
        this.minY = from.getY();
        this.minZ = from.getZ();
        this.sizeX = to.getX() - from.getX() + 1;
        this.sizeY = to.getY() - from.getY() + 1;
        this.sizeZ = to.getZ() - from.getZ() + 1;
        this.layerSize = this.sizeX * this.sizeZ;
        this.volume = this.layerSize * this.sizeY;
        this.useLocal = this.sizeX > 0 && this.sizeY > 0 && this.sizeZ > 0 && this.volume <= MAX_LOCAL_VOLUME;
        this.hasSkyLight = world.provider.hasSkyLight();
    }

    private void ensureInitialized() {
        if (initialized || released || !useLocal) {
            return;
        }
        synchronized (this) {
            if (initialized || released || !useLocal) {
                return;
            }
            IBlockState[] newStates = new IBlockState[volume];
            byte[] newSkyLight = new byte[volume];
            byte[] newBlockLight = new byte[volume];
            IBlockState air = Blocks.AIR.getDefaultState();
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int y = 0; y < sizeY; ++y) {
                int worldY = minY + y;
                for (int z = 0; z < sizeZ; ++z) {
                    int worldZ = minZ + z;
                    int chunkZIndex = (worldZ >> 4) - this.chunkZ;
                    for (int x = 0; x < sizeX; ++x) {
                        int worldX = minX + x;
                        int index = (y * layerSize) + (z * sizeX) + x;
                        if (worldY < 0 || worldY >= 256) {
                            newStates[index] = air;
                            newSkyLight[index] = 15;
                            newBlockLight[index] = 0;
                            continue;
                        }
                        int chunkXIndex = (worldX >> 4) - this.chunkX;
                        Chunk chunk = chunkXIndex >= 0 && chunkXIndex < chunkArray.length
                                && chunkZIndex >= 0 && chunkZIndex < chunkArray[chunkXIndex].length
                                ? chunkArray[chunkXIndex][chunkZIndex] : null;
                        if (chunk == null) {
                            // Matches ChunkCache's fallback of EnumSkyBlock.defaultLightValue for missing chunks.
                            newStates[index] = air;
                            newSkyLight[index] = 15;
                            newBlockLight[index] = 0;
                            continue;
                        }
                        newStates[index] = chunk.getBlockState(worldX, worldY, worldZ);
                        pos.setPos(worldX, worldY, worldZ);
                        newSkyLight[index] = (byte) (hasSkyLight ? chunk.getLightFor(EnumSkyBlock.SKY, pos) : 0);
                        newBlockLight[index] = (byte) chunk.getLightFor(EnumSkyBlock.BLOCK, pos);
                    }
                }
            }
            this.states = newStates;
            this.skyLight = newSkyLight;
            this.blockLight = newBlockLight;
            this.initialized = true;
        }
    }

    /**
     * Drops the snapshot arrays after a chunk rebuild. Subsequent lookups transparently use the inherited chunk cache.
     */
    public void release() {
        synchronized (this) {
            if (released) {
                return;
            }
            this.states = null;
            this.skyLight = null;
            this.blockLight = null;
            this.initialized = true;
            this.released = true;
        }
    }

    private int localIndex(int x, int y, int z) {
        int dx = x - minX;
        int dy = y - minY;
        int dz = z - minZ;
        if (dx < 0 || dx >= sizeX || dy < 0 || dy >= sizeY || dz < 0 || dz >= sizeZ) {
            return -1;
        }
        return (dy * layerSize) + (dz * sizeX) + dx;
    }

    @Override
    public IBlockState getBlockState(BlockPos pos) {
        if (useLocal && !initialized && !released) {
            ensureInitialized();
        }
        IBlockState[] snapshot = this.states;
        if (snapshot != null) {
            int index = localIndex(pos.getX(), pos.getY(), pos.getZ());
            if (index >= 0) {
                return snapshot[index];
            }
        }
        return super.getBlockState(pos);
    }

    @Override
    public int getLightFor(EnumSkyBlock type, BlockPos pos) {
        if (useLocal && !initialized && !released) {
            ensureInitialized();
        }
        IBlockState[] snapshot = this.states;
        if (snapshot != null) {
            int index = localIndex(pos.getX(), pos.getY(), pos.getZ());
            if (index >= 0) {
                if (pos.getY() < 0 || pos.getY() >= 256) {
                    return type.defaultLightValue;
                }
                if (type == EnumSkyBlock.SKY) {
                    return skyLight[index] & 255;
                }
                if (type == EnumSkyBlock.BLOCK) {
                    return blockLight[index] & 255;
                }
                return type.defaultLightValue;
            }
        }
        return super.getLightFor(type, pos);
    }

    @Override
    public int getCombinedLight(BlockPos pos, int lightValue) {
        int sky = getLightForExtCached(EnumSkyBlock.SKY, pos);
        int block = getLightForExtCached(EnumSkyBlock.BLOCK, pos);
        if (block < lightValue) {
            block = lightValue;
        }
        return sky << 20 | block << 4;
    }

    private int getLightForExtCached(EnumSkyBlock type, BlockPos pos) {
        if (type == EnumSkyBlock.SKY && !hasSkyLight) {
            return 0;
        }
        if (pos.getY() < 0 || pos.getY() >= 256) {
            return type.defaultLightValue;
        }
        IBlockState state = getBlockState(pos);
        if (state.useNeighborBrightness()) {
            int max = 0;
            for (EnumFacing facing : FACINGS) {
                int value = getLightFor(type, pos.offset(facing));
                if (value > max) {
                    max = value;
                    if (max >= 15) {
                        return max;
                    }
                }
            }
            return max;
        }
        return getLightFor(type, pos);
    }

    @Override
    public boolean isAirBlock(BlockPos pos) {
        IBlockState state = getBlockState(pos);
        return state.getBlock().isAir(state, this, pos);
    }
}
