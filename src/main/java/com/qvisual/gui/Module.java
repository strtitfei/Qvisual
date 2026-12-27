package com.qvisual.gui;

import com.qvisual.config.QVisualConfig;

/**
 * One row in the ClickGUI: a name, a short description, and an on/off
 * toggle backed by the config. The actual visual effects these represent
 * (hit particles, crosshair, target HUD, etc.) aren't wired up yet in this
 * first pass — this screen only covers the menu itself, as requested.
 */
public final class Module {

    public final String category;
    public final String name;
    public final String description;
    private final String configKey;
    private boolean enabled;

    public Module(String category, String name, String description, boolean defaultOn) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.configKey = category + "." + name + ".enabled";
        this.enabled = QVisualConfig.getBool(configKey, defaultOn);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        enabled = !enabled;
        QVisualConfig.setBool(configKey, enabled);
    }
}
