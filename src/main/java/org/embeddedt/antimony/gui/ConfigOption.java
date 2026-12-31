package org.embeddedt.antimony.gui;

import org.embeddedt.antimony.config.AntimonyConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * One configurable option shown in the options screen. Values edited in the screen are staged in this object until
 * the user presses Apply, mirroring Sodium's apply/undo behaviour.
 */
public final class ConfigOption {
    public enum Tab {
        GENERAL("antimony.options.tab.general"),
        QUALITY("antimony.options.tab.quality"),
        PERFORMANCE("antimony.options.tab.performance"),
        ADVANCED("antimony.options.tab.advanced");

        private final String translationKey;

        Tab(String translationKey) {
            this.translationKey = translationKey;
        }

        public String getTranslationKey() {
            return this.translationKey;
        }
    }

    public enum Impact {
        HIGH("antimony.options.impact.high"),
        MEDIUM("antimony.options.impact.medium"),
        LOW("antimony.options.impact.low"),
        VARIES("antimony.options.impact.varies");

        private final String translationKey;

        Impact(String translationKey) {
            this.translationKey = translationKey;
        }

        public String getTranslationKey() {
            return this.translationKey;
        }
    }

    public enum Type {
        TOGGLE,
        SLIDER
    }

    private final String id;
    private final Tab tab;
    private final String nameKey;
    private final String tooltipKey;
    private final Type type;
    private final Impact impact;
    private final int min;
    private final int max;
    private final int step;
    private final boolean reloadRenderer;

    private boolean appliedBoolean;
    private boolean pendingBoolean;
    private int appliedInt;
    private int pendingInt;

    private ConfigOption(String id, Tab tab, String nameKey, String tooltipKey, Type type, Impact impact,
                         boolean reloadRenderer, boolean booleanValue, int intValue, int min, int max, int step) {
        this.id = id;
        this.tab = tab;
        this.nameKey = nameKey;
        this.tooltipKey = tooltipKey;
        this.type = type;
        this.impact = impact;
        this.reloadRenderer = reloadRenderer;
        this.appliedBoolean = booleanValue;
        this.pendingBoolean = booleanValue;
        this.appliedInt = intValue;
        this.pendingInt = intValue;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    private static ConfigOption toggle(String id, Tab tab, String nameKey, String tooltipKey, Impact impact,
                                       boolean value, boolean reloadRenderer) {
        return new ConfigOption(id, tab, nameKey, tooltipKey, Type.TOGGLE, impact, reloadRenderer, value, 0, 0, 0,
                1);
    }

    private static ConfigOption slider(String id, Tab tab, String nameKey, String tooltipKey, Impact impact,
                                       int value, int min, int max, int step, boolean reloadRenderer) {
        return new ConfigOption(id, tab, nameKey, tooltipKey, Type.SLIDER, impact, reloadRenderer, false, value, min,
                max, step);
    }

    /**
     * Builds the option list backed by the current Antimony config values.
     */
    public static List<ConfigOption> createDefaults() {
        List<ConfigOption> options = new ArrayList<ConfigOption>();
        options.add(toggle("fastChunkCache", Tab.GENERAL,
                "antimony.config.fastChunkCache", "antimony.options.fastChunkCache.tooltip",
                Impact.MEDIUM, AntimonyConfig.fastChunkCache, false));
        options.add(toggle("fastChunkMeshing", Tab.GENERAL,
                "antimony.config.fastChunkMeshing", "antimony.options.fastChunkMeshing.tooltip",
                Impact.HIGH, AntimonyConfig.fastChunkMeshing, false));
        options.add(toggle("leavesCulling", Tab.QUALITY,
                "antimony.config.leavesCulling", "antimony.options.leavesCulling.tooltip",
                Impact.MEDIUM, AntimonyConfig.leavesCulling, true));
        options.add(toggle("entityCulling", Tab.PERFORMANCE,
                "antimony.config.entityCulling", "antimony.options.entityCulling.tooltip",
                Impact.MEDIUM, AntimonyConfig.entityCulling, false));
        options.add(toggle("particleCulling", Tab.PERFORMANCE,
                "antimony.config.particleCulling", "antimony.options.particleCulling.tooltip",
                Impact.LOW, AntimonyConfig.particleCulling, false));
        options.add(slider("chunkBuilderThreads", Tab.ADVANCED,
                "antimony.config.chunkBuilderThreads", "antimony.options.chunkBuilderThreads.tooltip",
                Impact.HIGH, AntimonyConfig.chunkBuilderThreads, 0, 32, 1, false));
        return options;
    }

    public String getId() {
        return this.id;
    }

    public Tab getTab() {
        return this.tab;
    }

    public String getNameKey() {
        return this.nameKey;
    }

    public String getTooltipKey() {
        return this.tooltipKey;
    }

    public Type getType() {
        return this.type;
    }

    public Impact getImpact() {
        return this.impact;
    }

    public boolean isChanged() {
        if (this.type == Type.TOGGLE) {
            return this.pendingBoolean != this.appliedBoolean;
        }
        return this.pendingInt != this.appliedInt;
    }

    public boolean getBooleanValue() {
        return this.pendingBoolean;
    }

    public void setBooleanValue(boolean value) {
        this.pendingBoolean = value;
    }

    public int getIntValue() {
        return this.pendingInt;
    }

    public void setIntFromFraction(double fraction) {
        double clamped = Math.max(0.0D, Math.min(1.0D, fraction));
        int value = this.min + (int) Math.round(clamped * (this.max - this.min));
        if (this.step > 1) {
            value = this.min + Math.round((value - this.min) / (float) this.step) * this.step;
        }
        this.pendingInt = Math.max(this.min, Math.min(this.max, value));
    }

    public double getFraction() {
        if (this.max <= this.min) {
            return 0.0D;
        }
        return (this.pendingInt - this.min) / (double) (this.max - this.min);
    }

    public void undo() {
        this.pendingBoolean = this.appliedBoolean;
        this.pendingInt = this.appliedInt;
    }

    /**
     * Writes the staged value to the config if it changed.
     *
     * @return true if applying this option requires the terrain renderer to reload
     */
    public boolean apply() {
        if (!this.isChanged()) {
            return false;
        }
        boolean applied;
        if (this.type == Type.TOGGLE) {
            applied = AntimonyConfig.setBoolean(this.id, this.pendingBoolean);
            if (applied) {
                this.appliedBoolean = this.pendingBoolean;
            }
        } else {
            applied = AntimonyConfig.setInt(this.id, this.pendingInt);
            if (applied) {
                this.appliedInt = this.pendingInt;
            }
        }
        return applied && this.reloadRenderer;
    }
}
