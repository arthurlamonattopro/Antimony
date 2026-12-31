package org.embeddedt.antimony.impl.util.collections;

import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

public interface WeightedRandomListExtended<E> {
    @Nullable
    E antimony$getRandomItem(RandomSource random);
}
