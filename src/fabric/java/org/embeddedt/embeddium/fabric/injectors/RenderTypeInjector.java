package org.embeddedt.antimony.fabric.injectors;

public interface RenderTypeInjector {
    default int getChunkLayerId() {
        throw new AssertionError();
    }
}
