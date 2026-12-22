package com.personal.creativehelper.module;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

public abstract class HelperModule {

    private final String name;
    private final String configKey;
    private int keyCode = Keyboard.KEY_NONE;
    private boolean enabled;

    protected HelperModule(String name, String configKey, boolean defaultEnabled) {
        this.name = name;
        this.configKey = configKey;
        this.enabled = defaultEnabled;
    }

    public String getName() {
        return name;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public String getKeyLabel() {
        if (keyCode == Keyboard.KEY_NONE) {
            return "NONE";
        }
        String keyName = Keyboard.getKeyName(keyCode);
        return keyName != null ? keyName : "KEY_" + keyCode;
    }

    public String getConfigKey() {
        return configKey;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabledSilent(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle(Minecraft mc) {
        setEnabled(!this.enabled, mc);
    }

    public void setEnabled(boolean newState, Minecraft mc) {
        if (this.enabled == newState) {
            return;
        }
        this.enabled = newState;
        if (newState) {
            onEnable(mc);
        } else {
            onDisable(mc);
        }
    }

    protected void onEnable(Minecraft mc) {
    }

    protected void onDisable(Minecraft mc) {
    }

    public void onTick(Minecraft mc) {
    }

    public void onRenderTick(Minecraft mc, float partialTicks) {
    }
}
