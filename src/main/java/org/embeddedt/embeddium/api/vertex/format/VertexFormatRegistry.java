package org.embeddedt.antimony.api.vertex.format;

import com.mojang.blaze3d.vertex.VertexFormat;
import org.embeddedt.antimony.api.internal.DependencyInjection;

public interface VertexFormatRegistry {
    VertexFormatRegistry INSTANCE = DependencyInjection.load(VertexFormatRegistry.class,
            "org.embeddedt.antimony.impl.render.vertex.VertexFormatRegistryImpl");

    static VertexFormatRegistry instance() {
        return INSTANCE;
    }

    VertexFormatDescription get(VertexFormat format);
}