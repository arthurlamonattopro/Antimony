package org.embeddedt.antimony.render.entity;

import net.minecraft.client.model.geom.ModelPart;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ModelPartExtended {
    List<ModelPart> antimony$getPartsList();
    Optional<ModelPart> antimony$asOptional();
    Map<String, ModelPart> antimony$getDescendantsByName();

    static ModelPartExtended of(ModelPart part) {
        return (ModelPartExtended)(Object)part;
    }
}
