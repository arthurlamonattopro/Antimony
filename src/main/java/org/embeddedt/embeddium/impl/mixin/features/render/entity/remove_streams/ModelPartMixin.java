package org.embeddedt.antimony.impl.mixin.features.render.entity.remove_streams;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.model.geom.ModelPart;
import org.embeddedt.antimony.render.entity.ModelPartExtended;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@Mixin(ModelPart.class)
public class ModelPartMixin implements ModelPartExtended {
    @Shadow
    @Final
    private Map<String, ModelPart> children;
    private List<ModelPart> antimony$allParts;

    private Optional<ModelPart> antimony$optional;
    private Map<String, ModelPart> antimony$descendantsByName;

    @Override
    public Optional<ModelPart> antimony$asOptional() {
        if(antimony$optional == null) {
            antimony$optional = Optional.of((ModelPart)(Object)this);
        }
        return antimony$optional;
    }

    public Map<String, ModelPart> antimony$getDescendantsByName() {
        if(antimony$descendantsByName == null) {
            Object2ObjectOpenHashMap<String, ModelPart> map = new Object2ObjectOpenHashMap<>();
            for(ModelPart part : antimony$getPartsList()) {
                for(var entry : ((ModelPartMixin)(Object)part).children.entrySet()) {
                    map.putIfAbsent(entry.getKey(), entry.getValue());
                }
            }
            antimony$descendantsByName = Map.copyOf(map);
        }
        return antimony$descendantsByName;
    }

    @Override
    public List<ModelPart> antimony$getPartsList() {
        if(antimony$allParts == null) {
            ImmutableList.Builder<ModelPart> listBuilder = ImmutableList.builder();
            listBuilder.add((ModelPart)(Object)this);
            for(ModelPart part : this.children.values()) {
                listBuilder.addAll(part.getAllParts().toList());
            }
            antimony$allParts = listBuilder.build();
        }
        return antimony$allParts;
    }

    /**
     * @author embeddedt
     * @reason heavily reduce stream allocations
     */
    @Overwrite
    public Stream<ModelPart> getAllParts() {
        return antimony$getPartsList().stream();
    }
}
