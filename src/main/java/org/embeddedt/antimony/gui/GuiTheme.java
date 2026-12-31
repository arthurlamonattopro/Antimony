package org.embeddedt.antimony.gui;

import net.minecraft.client.gui.Gui;

/**
 * Flat, translucent theme used by the Sodium-style Antimony options screen.
 */
public final class GuiTheme {
    public static final int ACCENT = 0xFFB14DFF;
    public static final int ACCENT_DIM = 0xFF7B36B8;

    public static final int ELEMENT_BG = 0x90000000;
    public static final int ELEMENT_BG_HOVER = 0xE01B1626;
    public static final int ELEMENT_BG_DISABLED = 0x60000000;
    public static final int ELEMENT_BG_SELECTED = 0xE02A1B3D;
    public static final int ELEMENT_BG_SEARCH = 0x90000000;

    public static final int OUTLINE = 0x50FFFFFF;
    public static final int OUTLINE_HOVER = 0xA0FFFFFF;

    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xB0FFFFFF;
    public static final int TEXT_DISABLED = 0x70FFFFFF;

    public static final int TOOLTIP_BG = 0xF00A0812;

    private GuiTheme() {
    }

    public static void drawBorder(int left, int top, int right, int bottom, int color) {
        Gui.drawRect(left, top, right, top + 1, color);
        Gui.drawRect(left, bottom - 1, right, bottom, color);
        Gui.drawRect(left, top, left + 1, bottom, color);
        Gui.drawRect(right - 1, top, right, bottom, color);
    }
}
