package org.embeddedt.antimony.impl.model.quad;

import org.embeddedt.antimony.impl.model.quad.properties.ModelQuadFacing;
import org.embeddedt.antimony.impl.render.chunk.sprite.SpriteTransparencyLevel;
import org.jetbrains.annotations.Nullable;

public interface BakedQuadView extends ModelQuadView {
    ModelQuadFacing getNormalFace();
    
    boolean hasShade();

    void addFlags(int flags);

    @Nullable SpriteTransparencyLevel getTransparencyLevel();
}
