package org.embeddedt.antimony.impl.render.chunk.sprite;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public interface SpriteTransparencyLevelHolder {
    SpriteTransparencyLevel antimony$getTransparencyLevel();

    static SpriteTransparencyLevel getTransparencyLevel(TextureAtlasSprite sprite) {
        return getTransparencyLevel(sprite.contents());
    }

    static SpriteTransparencyLevel getTransparencyLevel(SpriteContents contents) {
        return ((SpriteTransparencyLevelHolder)contents).antimony$getTransparencyLevel();
    }
}
