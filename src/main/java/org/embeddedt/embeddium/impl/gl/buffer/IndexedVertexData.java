package org.embeddedt.antimony.impl.gl.buffer;

import org.embeddedt.antimony.impl.gl.attribute.GlVertexFormat;
import org.embeddedt.antimony.impl.util.NativeBuffer;

/**
 * Helper type for tagging the vertex format alongside the raw buffer data.
 */
public record IndexedVertexData(GlVertexFormat<?> vertexFormat,
                                NativeBuffer vertexBuffer,
                                NativeBuffer indexBuffer) {
    public void delete() {
        this.vertexBuffer.free();
        this.indexBuffer.free();
    }
}
