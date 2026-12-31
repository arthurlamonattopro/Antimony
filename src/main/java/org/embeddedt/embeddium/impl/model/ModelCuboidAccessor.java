package org.embeddedt.antimony.impl.model;

import org.embeddedt.antimony.impl.render.immediate.model.ModelCuboid;
import org.jetbrains.annotations.Nullable;

public interface ModelCuboidAccessor {
    ModelCuboid sodium$copy();

    @Nullable
    ModelCuboid antimony$getSimpleCuboid();
}
