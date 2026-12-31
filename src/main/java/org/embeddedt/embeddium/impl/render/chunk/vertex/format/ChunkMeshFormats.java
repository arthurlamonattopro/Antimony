package org.embeddedt.antimony.impl.render.chunk.vertex.format;

import org.embeddedt.antimony.impl.render.chunk.vertex.format.impl.CompactChunkVertex;
import org.embeddedt.antimony.impl.render.chunk.vertex.format.impl.VanillaLikeChunkVertex;

public class ChunkMeshFormats {
    public static final ChunkVertexType COMPACT = new CompactChunkVertex();
    public static final ChunkVertexType VANILLA_LIKE = new VanillaLikeChunkVertex();
}
