package org.embeddedt.antimony.mixin;

import net.minecraft.client.gui.GuiOverlayDebug;
import org.embeddedt.antimony.AntimonyConstants;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds Antimony's active renderer to the F3 debug overlay.
 */
@Mixin(GuiOverlayDebug.class)
public abstract class GuiOverlayDebugMixin {
    @Inject(method = "call", at = @At("RETURN"), cancellable = true)
    private void antimony$addEngineInfo(CallbackInfoReturnable<List<String>> cir) {
        List<String> lines = new ArrayList<String>(cir.getReturnValue());
        lines.add(I18n.format("antimony.debug.engine", AntimonyConstants.VERSION));
        cir.setReturnValue(lines);
    }
}
