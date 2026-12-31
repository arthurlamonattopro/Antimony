package org.embeddedt.antimony.impl.tags;

import org.embeddedt.antimony.impl.Antimony;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class AntimonyTags {
    public static final TagKey<Fluid> RENDERS_WITH_VANILLA = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(Antimony.MODID, "is_vanilla_rendered_fluid"));
}
