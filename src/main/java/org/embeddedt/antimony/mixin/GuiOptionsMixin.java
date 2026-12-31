package org.embeddedt.antimony.mixin;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import org.embeddedt.antimony.gui.AntimonyConfigScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

/**
 * Makes Antimony the default destination of Options > Video Settings.
 */
@Mixin(GuiOptions.class)
public abstract class GuiOptionsMixin {
    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void antimony$openConfigScreen(GuiButton button, CallbackInfo ci) throws IOException {
        if (button.id == 101 && button.enabled) {
            GuiScreen screen = (GuiScreen) (Object) this;
            GuiScreenAccessor accessor = (GuiScreenAccessor) screen;
            accessor.antimony$getMinecraft().displayGuiScreen(new AntimonyConfigScreen(screen));
            ci.cancel();
        }
    }
}
