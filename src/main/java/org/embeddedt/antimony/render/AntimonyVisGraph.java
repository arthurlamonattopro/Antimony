package org.embeddedt.antimony.render;

import net.minecraft.client.renderer.chunk.SetVisibility;
import net.minecraft.util.EnumFacing;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * Primitive-backed replacement for Minecraft's VisGraph.
 * <p>
 * The vanilla implementation stores its 4096 cell visibility flags in a {@link java.util.BitSet} and boxes every
 * flood-fill entry with {@code IntegerCache.getInteger}. This version uses a fixed {@code long[]} bitset and an
 * primitive int queue, which removes the allocations from the hottest part of a chunk rebuild.
 */
public final class AntimonyVisGraph {
    private static final int DX = 1;
    private static final int DZ = 16;
    private static final int DY = 256;
    private static final int[] INDEX_OF_EDGES = new int[1352];
    private static final ThreadLocal<AntimonyVisGraph> SCRATCH = ThreadLocal.withInitial(AntimonyVisGraph::new);

    private final long[] words = new long[64];
    private final int[] queue = new int[4096];
    private int opaqueCount;

    private AntimonyVisGraph() {
    }

    /**
     * Returns a cleared per-thread instance, avoiding a 16 KiB allocation on every chunk rebuild.
     */
    public static AntimonyVisGraph acquire() {
        AntimonyVisGraph graph = SCRATCH.get();
        Arrays.fill(graph.words, 0L);
        graph.opaqueCount = 0;
        return graph;
    }

    public static int index(int x, int y, int z) {
        return (x & 15) | ((y & 15) << 8) | ((z & 15) << 4);
    }

    public boolean isOpaque(int x, int y, int z) {
        return getBit(index(x, y, z));
    }

    public void setOpaqueCube(int x, int y, int z) {
        int index = index(x, y, z);
        if (!getBit(index)) {
            setBit(index);
            opaqueCount++;
        }
    }

    private boolean getBit(int index) {
        return (words[index >>> 6] & (1L << index)) != 0L;
    }

    private void setBit(int index) {
        words[index >>> 6] |= 1L << index;
    }

    public SetVisibility computeVisibility() {
        SetVisibility visibility = new SetVisibility();
        if (4096 - opaqueCount < 256) {
            visibility.setAllVisible(true);
        } else if (opaqueCount == 4096) {
            visibility.setAllVisible(false);
        } else {
            for (int edge : INDEX_OF_EDGES) {
                if (!getBit(edge)) {
                    visibility.setManyVisible(floodFill(edge));
                }
            }
        }
        return visibility;
    }

    private Set<EnumFacing> floodFill(int start) {
        Set<EnumFacing> facings = EnumSet.noneOf(EnumFacing.class);
        int head = 0;
        int tail = 0;
        queue[tail++] = start;
        setBit(start);

        while (head < tail) {
            int pos = queue[head++];
            addEdges(pos, facings);

            int x = pos & 15;
            int z = (pos >> 4) & 15;
            int y = (pos >> 8) & 15;

            if (x > 0) {
                int next = pos - DX;
                if (!getBit(next)) {
                    setBit(next);
                    queue[tail++] = next;
                }
            }
            if (x < 15) {
                int next = pos + DX;
                if (!getBit(next)) {
                    setBit(next);
                    queue[tail++] = next;
                }
            }
            if (z > 0) {
                int next = pos - DZ;
                if (!getBit(next)) {
                    setBit(next);
                    queue[tail++] = next;
                }
            }
            if (z < 15) {
                int next = pos + DZ;
                if (!getBit(next)) {
                    setBit(next);
                    queue[tail++] = next;
                }
            }
            if (y > 0) {
                int next = pos - DY;
                if (!getBit(next)) {
                    setBit(next);
                    queue[tail++] = next;
                }
            }
            if (y < 15) {
                int next = pos + DY;
                if (!getBit(next)) {
                    setBit(next);
                    queue[tail++] = next;
                }
            }
        }
        return facings;
    }

    private static void addEdges(int pos, Set<EnumFacing> facings) {
        int x = pos & 15;
        int z = (pos >> 4) & 15;
        int y = (pos >> 8) & 15;
        if (x == 0) {
            facings.add(EnumFacing.WEST);
        } else if (x == 15) {
            facings.add(EnumFacing.EAST);
        }
        if (y == 0) {
            facings.add(EnumFacing.DOWN);
        } else if (y == 15) {
            facings.add(EnumFacing.UP);
        }
        if (z == 0) {
            facings.add(EnumFacing.NORTH);
        } else if (z == 15) {
            facings.add(EnumFacing.SOUTH);
        }
    }

    static {
        int index = 0;
        for (int x = 0; x < 16; ++x) {
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    if (x == 0 || x == 15 || y == 0 || y == 15 || z == 0 || z == 15) {
                        INDEX_OF_EDGES[index++] = index(x, y, z);
                    }
                }
            }
        }
    }
}
