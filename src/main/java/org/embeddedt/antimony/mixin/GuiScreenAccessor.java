package org.embeddedt.antimony.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(GuiScreen.class)
public interface GuiScreenAccessor {
    @Accessor("buttonList")
    List<GuiButton> antimony$getButtonList();

    @Accessor("width")
    int antimony$getWidth();

    @Accessor("height")
    int antimony$getHeight();

    @Accessor("mc")
    Minecraft antimony$getMinecraft();
}
