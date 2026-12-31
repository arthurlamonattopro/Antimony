package org.embeddedt.antimony.mixin;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.resources.I18n;
import org.embeddedt.antimony.gui.AntimonyConfigScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Adds an "Antimony..." button to the vanilla video settings screen, alongside the Done button.
 */
@Mixin(GuiVideoSettings.class)
public abstract class GuiVideoSettingsMixin {
    private static final int ANTIMONY$BUTTON_ID = 0x414E54;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void antimony$addButton(CallbackInfo ci) {
        GuiScreenAccessor screen = (GuiScreenAccessor) this;
        int width = screen.antimony$getWidth();
        int height = screen.antimony$getHeight();
        List<GuiButton> buttons = screen.antimony$getButtonList();

        int buttonWidth = Math.min(200, Math.max(60, (width - 20) / 2));
        int startX = (width - (buttonWidth * 2 + 4)) / 2;
        for (GuiButton button : buttons) {
            if (button.id == 200) {
                button.x = startX;
                button.width = buttonWidth;
                break;
            }
        }
        buttons.add(new GuiButton(ANTIMONY$BUTTON_ID, startX + buttonWidth + 4, height - 27, buttonWidth, 20,
                I18n.format("antimony.options.button.open")));
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void antimony$handleAction(GuiButton button, CallbackInfo ci) {
        if (button.id == ANTIMONY$BUTTON_ID) {
            GuiScreenAccessor screen = (GuiScreenAccessor) this;
            screen.antimony$getMinecraft().displayGuiScreen(new AntimonyConfigScreen((GuiScreen) (Object) this));
            ci.cancel();
        }
    }
}
