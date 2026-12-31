package org.embeddedt.antimony.fabric.injectors;

public interface BakedQuadInjector {
    default boolean hasAmbientOcclusion() {
        return true;
    }
}
