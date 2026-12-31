package org.embeddedt.antimony.impl.render.chunk.compile.buffers;

import org.embeddedt.antimony.impl.model.quad.properties.ModelQuadFacing;
import org.embeddedt.antimony.impl.render.chunk.terrain.material.Material;
import org.embeddedt.antimony.impl.render.chunk.vertex.builder.ChunkMeshBufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface ChunkModelBuilder {
    ChunkMeshBufferBuilder getVertexBuffer(ModelQuadFacing facing);

    void addSprite(TextureAtlasSprite sprite);

    ChunkModelVertexConsumer asVertexConsumer(Material material);
}
