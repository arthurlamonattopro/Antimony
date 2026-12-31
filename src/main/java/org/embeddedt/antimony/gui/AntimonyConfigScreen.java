package org.embeddedt.antimony.gui;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sodium-style video options screen for Antimony's 1.12.2 renderer.
 * <p>
 * The layout follows Sodium's option screen: a search bar above the frame, a tab sidebar on the left, rows of
 * controls on the right, tooltips with descriptions and performance impact, and Apply/Undo/Done buttons at the
 * bottom. Changes are staged locally and only written to the config when Apply is pressed.
 */
public class AntimonyConfigScreen extends GuiScreen {
    private static final ResourceLocation ICON = new ResourceLocation("antimony", "icon.png");
    private static final int ROW_HEIGHT = 18;
    private static final int TAB_HEADER_HEIGHT = 20;
    private static final int SEARCH_HEIGHT = 20;
    private static final long TOOLTIP_DELAY_MS = 500L;

    private final GuiScreen parentScreen;
    private final List<ConfigOption> options;
    private final List<Row> rows = new ArrayList<Row>();
    private final List<TabEntry> visibleTabs = new ArrayList<TabEntry>();

    private ConfigOption.Tab selectedTab = ConfigOption.Tab.GENERAL;
    private GuiTextField searchField;
    private boolean firstInit = true;
    private int scrollOffset;
    private int contentHeight;

    private ConfigOption draggingOption;
    private int dragSliderX;
    private int dragSliderWidth;

    private FlatButton undoButton;
    private FlatButton applyButton;
    private FlatButton closeButton;
    private FlatButton vanillaVideoButton;

    private ConfigOption hoveredOption;
    private long hoverStartTime;

    // Layout, recomputed in initGui and whenever the window changes size.
    private int tabFrameX;
    private int tabFrameY;
    private int tabFrameWidth;
    private int tabFrameHeight;
    private int sidebarWidth;
    private int contentX;
    private int contentY;
    private int contentWidth;
    private int contentHeightPx;

    public AntimonyConfigScreen(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
        this.options = ConfigOption.createDefaults();
    }

    @Override
    public void initGui() {
        this.layout();

        if (this.searchField == null) {
            this.searchField = new GuiTextField(0, this.fontRenderer, this.tabFrameX + 6, this.tabFrameY - 26,
                    this.tabFrameWidth - 12, SEARCH_HEIGHT);
            this.searchField.setMaxStringLength(64);
            this.searchField.setEnableBackgroundDrawing(false);
            this.searchField.setTextColor(0xFFFFFFFF);
            this.searchField.setCanLoseFocus(true);
            if (this.firstInit) {
                this.searchField.setFocused(true);
            }
        } else {
            this.searchField.x = this.tabFrameX + 6;
            this.searchField.y = this.tabFrameY - 26;
            this.searchField.width = this.tabFrameWidth - 12;
            this.searchField.height = SEARCH_HEIGHT;
        }

        int buttonY = this.tabFrameY + this.tabFrameHeight + 5;
        int right = this.tabFrameX + this.tabFrameWidth;
        this.undoButton = new FlatButton(right - 203, buttonY, 65, 20, "antimony.options.buttons.undo",
                new Runnable() {
                    @Override
                    public void run() {
                        AntimonyConfigScreen.this.undoChanges();
                    }
                });
        this.applyButton = new FlatButton(right - 134, buttonY, 65, 20, "antimony.options.buttons.apply",
                new Runnable() {
                    @Override
                    public void run() {
                        AntimonyConfigScreen.this.applyChanges();
                    }
                });
        this.closeButton = new FlatButton(right - 65, buttonY, 65, 20, "gui.done",
                new Runnable() {
                    @Override
                    public void run() {
                        AntimonyConfigScreen.this.closeScreen();
                    }
                });
        this.vanillaVideoButton = new FlatButton(this.tabFrameX, this.tabFrameY + TAB_HEADER_HEIGHT
                + ConfigOption.Tab.values().length * ROW_HEIGHT + 5, this.sidebarWidth - 4, 20,
                "antimony.options.button.vanilla_video", new Runnable() {
                    @Override
                    public void run() {
                        AntimonyConfigScreen.this.mc.displayGuiScreen(
                                new GuiVideoSettings(AntimonyConfigScreen.this,
                                        AntimonyConfigScreen.this.mc.gameSettings));
                    }
                });

        this.rebuildRows();
        this.updateButtons();
        this.firstInit = false;
    }

    private void layout() {
        int newWidth = this.width;
        if (newWidth > 550 && (float) this.width / (float) this.height > 1.25F) {
            newWidth = Math.max(550, (int) (this.height * 1.25F));
        }
        int frameX = (this.width - newWidth) / 2;

        this.tabFrameX = frameX + newWidth / 40;
        this.tabFrameY = this.height / 8;
        this.tabFrameWidth = newWidth - newWidth / 20;
        this.tabFrameHeight = this.height / 4 * 3;

        int maxLabelWidth = this.fontRenderer.getStringWidth("ANTIMONY");
        for (ConfigOption.Tab tab : ConfigOption.Tab.values()) {
            maxLabelWidth = Math.max(maxLabelWidth, this.fontRenderer.getStringWidth(I18n.format(tab.getTranslationKey())));
        }
        this.sidebarWidth = Math.max(96, maxLabelWidth + 26);
        this.sidebarWidth = Math.min(this.sidebarWidth, Math.max(72, this.tabFrameWidth * 2 / 5));

        this.contentX = this.tabFrameX + this.sidebarWidth;
        this.contentY = this.tabFrameY;
        this.contentWidth = this.tabFrameWidth - this.sidebarWidth;
        this.contentHeightPx = this.tabFrameHeight;
    }

    private String getQuery() {
        if (this.searchField == null) {
            return "";
        }
        return this.searchField.getText().trim().toLowerCase(Locale.ROOT);
    }

    private boolean matches(ConfigOption option, String query) {
        if (query.isEmpty()) {
            return true;
        }
        if (option.getId().toLowerCase(Locale.ROOT).contains(query)) {
            return true;
        }
        String name = I18n.format(option.getNameKey()).toLowerCase(Locale.ROOT);
        if (name.contains(query)) {
            return true;
        }
        String tooltip = I18n.format(option.getTooltipKey()).toLowerCase(Locale.ROOT);
        return tooltip.contains(query);
    }

    private List<ConfigOption> getFilteredOptions(ConfigOption.Tab tab, String query) {
        List<ConfigOption> result = new ArrayList<ConfigOption>();
        for (ConfigOption option : this.options) {
            if (option.getTab() == tab && this.matches(option, query)) {
                result.add(option);
            }
        }
        return result;
    }

    private void rebuildRows() {
        String query = this.getQuery();

        this.visibleTabs.clear();
        for (ConfigOption.Tab tab : ConfigOption.Tab.values()) {
            int y = this.tabFrameY + TAB_HEADER_HEIGHT + this.visibleTabs.size() * ROW_HEIGHT;
            if (!this.getFilteredOptions(tab, query).isEmpty()) {
                this.visibleTabs.add(new TabEntry(tab, this.tabFrameX, y, this.sidebarWidth - 4, ROW_HEIGHT));
            }
        }

        if (!this.visibleTabs.isEmpty()) {
            boolean selectedVisible = false;
            for (TabEntry entry : this.visibleTabs) {
                if (entry.tab == this.selectedTab) {
                    selectedVisible = true;
                    break;
                }
            }
            if (!selectedVisible) {
                this.selectedTab = this.visibleTabs.get(0).tab;
            }
        }

        List<ConfigOption> pageOptions = this.getFilteredOptions(this.selectedTab, query);
        this.contentHeight = pageOptions.size() * ROW_HEIGHT;
        int maxScroll = Math.max(0, this.contentHeight - this.contentHeightPx);
        if (this.scrollOffset < 0) {
            this.scrollOffset = 0;
        } else if (this.scrollOffset > maxScroll) {
            this.scrollOffset = maxScroll;
        }

        this.rows.clear();
        int y = this.contentY - this.scrollOffset;
        for (ConfigOption option : pageOptions) {
            this.rows.add(new Row(option, this.contentX, y, this.contentWidth, ROW_HEIGHT));
            y += ROW_HEIGHT;
        }
    }

    private boolean hasPendingChanges() {
        for (ConfigOption option : this.options) {
            if (option.isChanged()) {
                return true;
            }
        }
        return false;
    }

    private void updateButtons() {
        if (this.undoButton == null || this.applyButton == null || this.closeButton == null) {
            return;
        }
        boolean pending = this.hasPendingChanges();
        this.undoButton.visible = pending;
        this.undoButton.enabled = pending;
        this.applyButton.enabled = pending;
        this.closeButton.enabled = !pending;
    }

    private void applyChanges() {
        boolean reloadRenderer = false;
        for (ConfigOption option : this.options) {
            if (option.isChanged() && option.apply()) {
                reloadRenderer = true;
            }
        }
        this.draggingOption = null;
        this.updateButtons();
        if (reloadRenderer && this.mc.world != null) {
            this.mc.renderGlobal.loadRenderers();
        }
    }

    private void undoChanges() {
        for (ConfigOption option : this.options) {
            option.undo();
        }
        this.draggingOption = null;
        this.updateButtons();
    }

    private void closeScreen() {
        this.mc.displayGuiScreen(this.parentScreen);
    }

    private void playClickSound() {
        this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.searchField != null) {
            this.searchField.updateCursorCounter();
        }
        if (this.draggingOption != null && !Mouse.isButtonDown(0)) {
            this.draggingOption = null;
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
            if (this.isInside(mouseX, mouseY, this.contentX, this.contentY, this.contentWidth, this.contentHeightPx)) {
                this.scrollOffset -= Integer.signum(wheel) * ROW_HEIGHT;
                int maxScroll = Math.max(0, this.contentHeight - this.contentHeightPx);
                if (this.scrollOffset < 0) {
                    this.scrollOffset = 0;
                } else if (this.scrollOffset > maxScroll) {
                    this.scrollOffset = maxScroll;
                }
            }
        }
        super.handleMouseInput();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Dim the world/menu behind the screen, like Sodium's blurred backdrop.
        this.drawGradientRect(0, 0, this.width, this.height, 0xB008060D, 0xE008060D);

        this.rebuildRows();
        this.updateButtons();

        this.drawSidebar(mouseX, mouseY);
        this.drawSearchField(mouseX, mouseY);
        ConfigOption newlyHovered = this.drawContent(mouseX, mouseY);
        this.drawFooter();
        this.drawButtons(mouseX, mouseY);
        this.updateTooltip(newlyHovered);
    }

    private void drawSidebar(int mouseX, int mouseY) {
        this.fontRenderer.drawString("ANTIMONY", this.tabFrameX + 8, this.tabFrameY + 6, GuiTheme.ACCENT);

        for (TabEntry entry : this.visibleTabs) {
            boolean selected = entry.tab == this.selectedTab;
            boolean hovered = this.isInside(mouseX, mouseY, entry.x, entry.y, entry.width, entry.height);
            int background = selected ? GuiTheme.ELEMENT_BG_SELECTED
                    : (hovered ? GuiTheme.ELEMENT_BG_HOVER : GuiTheme.ELEMENT_BG);
            Gui.drawRect(entry.x, entry.y, entry.x + entry.width, entry.y + entry.height, background);
            if (selected) {
                Gui.drawRect(entry.x, entry.y, entry.x + 1, entry.y + entry.height, GuiTheme.ACCENT);
            }
            String label = I18n.format(entry.tab.getTranslationKey());
            label = this.fitText(label, entry.width - 20);
            this.fontRenderer.drawString(label, entry.x + 12, entry.y + 5,
                    selected ? GuiTheme.TEXT : GuiTheme.TEXT_DIM);
        }
        this.vanillaVideoButton.render(mouseX, mouseY);
    }

    private void drawSearchField(int mouseX, int mouseY) {
        int searchY = this.tabFrameY - 26;
        Gui.drawRect(this.tabFrameX, searchY, this.tabFrameX + this.tabFrameWidth, searchY + SEARCH_HEIGHT,
                GuiTheme.ELEMENT_BG_SEARCH);
        boolean hovered = this.isInside(mouseX, mouseY, this.tabFrameX, searchY, this.tabFrameWidth, SEARCH_HEIGHT);
        int borderColor = this.searchField.isFocused() ? GuiTheme.ACCENT
                : (hovered ? GuiTheme.OUTLINE_HOVER : GuiTheme.OUTLINE);
        GuiTheme.drawBorder(this.tabFrameX, searchY, this.tabFrameX + this.tabFrameWidth, searchY + SEARCH_HEIGHT,
                borderColor);

        if (this.searchField.getText().isEmpty()) {
            this.fontRenderer.drawString(I18n.format("antimony.options.search"), this.searchField.x,
                    this.searchField.y + 6, GuiTheme.TEXT_DISABLED);
        }
        this.searchField.drawTextBox();
    }

    private ConfigOption drawContent(int mouseX, int mouseY) {
        boolean scissor = this.contentWidth > 0 && this.contentHeightPx > 0;
        if (scissor) {
            this.enableScissor(this.contentX, this.contentY, this.contentWidth, this.contentHeightPx);
        }

        ConfigOption newlyHovered = null;
        for (Row row : this.rows) {
            boolean hovered = this.isInside(mouseX, mouseY, this.contentX, this.contentY, this.contentWidth,
                    this.contentHeightPx) && row.contains(mouseX, mouseY);
            this.drawOptionRow(row, hovered);
            if (hovered) {
                newlyHovered = row.option;
            }
        }

        if (this.rows.isEmpty()) {
            String message = this.fitText(I18n.format("antimony.options.no_results"),
                    Math.max(0, this.contentWidth - 12));
            this.fontRenderer.drawString(message,
                    this.contentX + Math.max(4, (this.contentWidth - this.fontRenderer.getStringWidth(message)) / 2),
                    this.contentY + 8, GuiTheme.TEXT_DISABLED);
        }

        if (scissor) {
            this.disableScissor();
        }

        if (this.contentHeight > this.contentHeightPx) {
            int trackX = this.contentX + this.contentWidth - 4;
            Gui.drawRect(trackX, this.contentY, trackX + 2, this.contentY + this.contentHeightPx, 0x40000000);
            int maxScroll = this.contentHeight - this.contentHeightPx;
            int thumbHeight = Math.max(20, this.contentHeightPx * this.contentHeightPx / this.contentHeight);
            int thumbY = this.contentY + (int) ((long) this.scrollOffset * (this.contentHeightPx - thumbHeight)
                    / Math.max(1, maxScroll));
            Gui.drawRect(trackX, thumbY, trackX + 2, thumbY + thumbHeight, GuiTheme.ACCENT_DIM);
        }

        return newlyHovered;
    }

    private void drawOptionRow(Row row, boolean hovered) {
        ConfigOption option = row.option;
        boolean changed = option.isChanged();
        Gui.drawRect(row.x, row.y, row.x + row.width, row.y + row.height,
                hovered ? GuiTheme.ELEMENT_BG_HOVER : GuiTheme.ELEMENT_BG);

        String label = I18n.format(option.getNameKey());
        if (changed) {
            label = label + " *";
        }
        int labelStart = row.x + 6;
        int maxLabelWidth;
        if (option.getType() == ConfigOption.Type.SLIDER) {
            int valueWidth = this.fontRenderer.getStringWidth(this.formatSliderValue(option));
            maxLabelWidth = row.sliderX - valueWidth - 8 - labelStart;
        } else {
            maxLabelWidth = row.toggleX - 8 - labelStart;
        }
        label = this.fitText(label, Math.max(0, maxLabelWidth));
        this.fontRenderer.drawString(label, row.x + 6, row.y + 5,
                changed ? GuiTheme.ACCENT : GuiTheme.TEXT);

        if (option.getType() == ConfigOption.Type.TOGGLE) {
            int x = row.toggleX;
            int y = row.toggleY;
            int color = option.getBooleanValue() ? GuiTheme.ACCENT : GuiTheme.TEXT;
            GuiTheme.drawBorder(x, y, x + 10, y + 10, color);
            if (option.getBooleanValue()) {
                Gui.drawRect(x + 2, y + 2, x + 8, y + 8, GuiTheme.ACCENT);
            }
        } else {
            boolean active = hovered || this.draggingOption == option;
            String value = this.formatSliderValue(option);
            if (active) {
                int trackY = row.sliderY + row.sliderHeight / 2;
                int thumbX = row.sliderX + (int) Math.round(option.getFraction() * row.sliderWidth);
                Gui.drawRect(row.sliderX, trackY, row.sliderX + row.sliderWidth, trackY + 1, GuiTheme.TEXT);
                Gui.drawRect(thumbX - 2, row.sliderY, thumbX + 2, row.sliderY + row.sliderHeight, GuiTheme.TEXT);
                int valueWidth = this.fontRenderer.getStringWidth(value);
                this.fontRenderer.drawString(value, row.sliderX - valueWidth - 6, row.y + 5, GuiTheme.TEXT);
            } else {
                int valueWidth = this.fontRenderer.getStringWidth(value);
                this.fontRenderer.drawString(value, row.x + row.width - 6 - valueWidth, row.y + 5, GuiTheme.TEXT);
            }
        }
    }

    private String formatSliderValue(ConfigOption option) {
        int value = option.getIntValue();
        if (value <= 0) {
            return I18n.format("antimony.options.auto");
        }
        return I18n.format("antimony.options.threads", value);
    }

    private String fitText(String text, int maxWidth) {
        if (maxWidth <= 0) {
            return "";
        }
        if (this.fontRenderer.getStringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int ellipsisWidth = this.fontRenderer.getStringWidth(ellipsis);
        if (maxWidth <= ellipsisWidth) {
            return this.fontRenderer.trimStringToWidth(ellipsis, maxWidth);
        }
        return this.fontRenderer.trimStringToWidth(text, maxWidth - ellipsisWidth) + ellipsis;
    }

    private void drawFooter() {
        int logoY = this.tabFrameY + this.tabFrameHeight + 5;
        this.mc.getTextureManager().bindTexture(ICON);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        Gui.drawModalRectWithCustomSizedTexture(this.tabFrameX, logoY, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
        String product = this.fitText("Antimony 1.12.2", Math.max(0, this.sidebarWidth - 30));
        this.fontRenderer.drawString(product, this.tabFrameX + 26, logoY + 6, GuiTheme.TEXT_DIM);
    }

    private void drawButtons(int mouseX, int mouseY) {
        this.undoButton.render(mouseX, mouseY);
        this.applyButton.render(mouseX, mouseY);
        this.closeButton.render(mouseX, mouseY);
    }

    private void updateTooltip(ConfigOption newlyHovered) {
        if (this.draggingOption != null) {
            this.hoveredOption = null;
            this.hoverStartTime = 0L;
            return;
        }
        if (newlyHovered != this.hoveredOption) {
            this.hoveredOption = newlyHovered;
            this.hoverStartTime = newlyHovered != null ? System.currentTimeMillis() : 0L;
            return;
        }
        if (this.hoveredOption == null || System.currentTimeMillis() - this.hoverStartTime < TOOLTIP_DELAY_MS) {
            return;
        }
        Row row = null;
        for (Row candidate : this.rows) {
            if (candidate.option == this.hoveredOption) {
                row = candidate;
                break;
            }
        }
        if (row != null) {
            this.drawTooltip(row);
        }
    }

    private void drawTooltip(Row row) {
        ConfigOption option = row.option;
        int padding = 4;
        int wrapWidth = Math.max(1, Math.min(this.contentWidth - 16, 260));
        List<String> descriptionLines = this.fontRenderer.listFormattedStringToWidth(
                I18n.format(option.getTooltipKey()), wrapWidth);
        List<String> impactLines = this.fontRenderer.listFormattedStringToWidth(
                I18n.format("antimony.options.performance_impact",
                        I18n.format(option.getImpact().getTranslationKey())), wrapWidth);

        int boxWidth = 0;
        for (String line : descriptionLines) {
            boxWidth = Math.max(boxWidth, this.fontRenderer.getStringWidth(line));
        }
        for (String line : impactLines) {
            boxWidth = Math.max(boxWidth, this.fontRenderer.getStringWidth(line));
        }
        boxWidth = Math.min(Math.max(80, boxWidth + padding * 2), Math.max(80, this.contentWidth - 8));

        int lineHeight = this.fontRenderer.FONT_HEIGHT + 1;
        int totalLines = descriptionLines.size() + impactLines.size();
        int boxHeight = padding * 2 + totalLines * lineHeight;

        int boxX = row.x + 4;
        if (boxX + boxWidth > this.contentX + this.contentWidth - 4) {
            boxX = this.contentX + this.contentWidth - 4 - boxWidth;
        }
        if (boxX < 4) {
            boxX = 4;
        }
        int boxY = row.y + row.height;
        int cutoffY = this.tabFrameY + this.tabFrameHeight;
        if (boxY + boxHeight > cutoffY) {
            boxY = row.y - boxHeight - 2;
        }
        if (boxY < this.tabFrameY) {
            boxY = this.tabFrameY;
        }

        Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + boxHeight, GuiTheme.TOOLTIP_BG);
        GuiTheme.drawBorder(boxX, boxY, boxX + boxWidth, boxY + boxHeight, GuiTheme.ACCENT);

        int textY = boxY + padding;
        for (String line : descriptionLines) {
            this.fontRenderer.drawString(line, boxX + padding, textY, GuiTheme.TEXT);
            textY += lineHeight;
        }
        for (String line : impactLines) {
            this.fontRenderer.drawString(line, boxX + padding, textY, GuiTheme.TEXT_DIM);
            textY += lineHeight;
        }
    }

    private void enableScissor(int x, int y, int width, int height) {
        ScaledResolution resolution = new ScaledResolution(this.mc);
        int scale = resolution.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, this.mc.displayHeight - (y + height) * scale, width * scale, height * scale);
    }

    private void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        this.rebuildRows();
        this.updateButtons();

        boolean handled = false;
        if (mouseButton == 0) {
            if (this.undoButton.click(mouseX, mouseY)) {
                handled = true;
            } else if (this.applyButton.click(mouseX, mouseY)) {
                handled = true;
            } else if (this.closeButton.click(mouseX, mouseY)) {
                handled = true;
            }
        }

        if (handled) {
            return;
        }

        if (this.isInside(mouseX, mouseY, this.tabFrameX, this.tabFrameY - 26, this.tabFrameWidth, SEARCH_HEIGHT)) {
            if (mouseButton == 0) {
                this.searchField.setFocused(true);
                this.searchField.mouseClicked(mouseX, mouseY, mouseButton);
            }
            return;
        }
        if (this.searchField.isFocused()) {
            this.searchField.setFocused(false);
        }

        if (mouseButton == 0) {
            for (TabEntry entry : this.visibleTabs) {
                if (this.isInside(mouseX, mouseY, entry.x, entry.y, entry.width, entry.height)) {
                    if (entry.tab != this.selectedTab) {
                        this.selectedTab = entry.tab;
                        this.scrollOffset = 0;
                        this.rebuildRows();
                        this.playClickSound();
                    }
                    return;
                }
            }
            if (this.vanillaVideoButton.click(mouseX, mouseY)) {
                return;
            }
        }

        if (mouseButton == 0 && this.isInside(mouseX, mouseY, this.contentX, this.contentY, this.contentWidth,
                this.contentHeightPx)) {
            for (Row row : this.rows) {
                if (!row.contains(mouseX, mouseY)) {
                    continue;
                }
                ConfigOption option = row.option;
                if (option.getType() == ConfigOption.Type.TOGGLE) {
                    option.setBooleanValue(!option.getBooleanValue());
                    this.playClickSound();
                } else if (option.getType() == ConfigOption.Type.SLIDER && row.sliderContains(mouseX, mouseY)) {
                    option.setIntFromFraction((mouseX - row.sliderX) / (double) row.sliderWidth);
                    this.draggingOption = option;
                    this.dragSliderX = row.sliderX;
                    this.dragSliderWidth = row.sliderWidth;
                    this.playClickSound();
                }
                return;
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (this.draggingOption != null && clickedMouseButton == 0) {
            this.draggingOption.setIntFromFraction((mouseX - this.dragSliderX) / (double) this.dragSliderWidth);
            return;
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (this.draggingOption != null) {
            this.draggingOption = null;
            return;
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            if (this.searchField != null && this.searchField.isFocused()) {
                this.searchField.setFocused(false);
                return;
            }
            if (this.hasPendingChanges()) {
                return;
            }
            this.closeScreen();
            return;
        }
        if (this.searchField != null && this.searchField.isFocused()) {
            if (keyCode == 28 || keyCode == 156) {
                this.searchField.setFocused(false);
                return;
            }
            if (this.searchField.textboxKeyTyped(typedChar, keyCode)) {
                this.scrollOffset = 0;
                return;
            }
        }
        super.keyTyped(typedChar, keyCode);
    }

    private final class FlatButton {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String translationKey;
        private final Runnable action;
        private boolean enabled = true;
        private boolean visible = true;

        private FlatButton(int x, int y, int width, int height, String translationKey, Runnable action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.translationKey = translationKey;
            this.action = action;
        }

        private String getLabel() {
            return I18n.format(this.translationKey);
        }

        private void render(int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            boolean hovered = this.enabled && AntimonyConfigScreen.this.isInside(mouseX, mouseY, this.x, this.y,
                    this.width, this.height);
            int background = !this.enabled ? GuiTheme.ELEMENT_BG_DISABLED
                    : (hovered ? GuiTheme.ELEMENT_BG_HOVER : GuiTheme.ELEMENT_BG);
            Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, background);
            String label = this.getLabel();
            label = AntimonyConfigScreen.this.fitText(label, Math.max(0, this.width - 8));
            int textX = this.x + (this.width - AntimonyConfigScreen.this.fontRenderer.getStringWidth(label)) / 2;
            int textY = this.y + (this.height - 8) / 2;
            AntimonyConfigScreen.this.fontRenderer.drawString(label, textX, textY,
                    this.enabled ? GuiTheme.TEXT : GuiTheme.TEXT_DISABLED);
            if (this.enabled && hovered) {
                Gui.drawRect(this.x, this.y + this.height - 1, this.x + this.width, this.y + this.height,
                        GuiTheme.ACCENT);
            }
        }

        private boolean click(int mouseX, int mouseY) {
            if (!this.visible || !this.enabled || !AntimonyConfigScreen.this.isInside(mouseX, mouseY, this.x, this.y,
                    this.width, this.height)) {
                return false;
            }
            this.action.run();
            AntimonyConfigScreen.this.playClickSound();
            return true;
        }
    }

    private static final class TabEntry {
        private final ConfigOption.Tab tab;
        private final int x;
        private final int y;
        private final int width;
        private final int height;

        private TabEntry(ConfigOption.Tab tab, int x, int y, int width, int height) {
            this.tab = tab;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private static final class Row {
        private final ConfigOption option;
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final int sliderX;
        private final int sliderY;
        private final int sliderWidth;
        private final int sliderHeight;
        private final int toggleX;
        private final int toggleY;

        private Row(ConfigOption option, int x, int y, int width, int height) {
            this.option = option;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.sliderWidth = Math.max(40, Math.min(90, width - 70));
            this.sliderHeight = 10;
            this.sliderX = x + width - 6 - this.sliderWidth;
            this.sliderY = y + (height - this.sliderHeight) / 2;
            this.toggleX = x + width - 16;
            this.toggleY = y + (height - 10) / 2;
        }

        private boolean contains(int mouseX, int mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y
                    && mouseY < this.y + this.height;
        }

        private boolean sliderContains(int mouseX, int mouseY) {
            return mouseX >= this.sliderX && mouseX < this.sliderX + this.sliderWidth && mouseY >= this.sliderY
                    && mouseY < this.sliderY + this.sliderHeight;
        }
    }
}
