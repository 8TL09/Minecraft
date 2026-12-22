package com.personal.creativehelper.module;

import net.minecraft.client.Minecraft;

/**
 * موديول Fullbright: تعديل gamma للسطوع.
 */
public class FullbrightModule extends HelperModule {

    private static final float FULLBRIGHT_GAMMA = 100.0f;
    private Float savedGamma = null;

    public FullbrightModule() {
        super("Fullbright", "fullbright", false);
    }

    @Override
    protected void onEnable(Minecraft mc) {
        if (mc != null && mc.gameSettings != null) {
            if (savedGamma == null) {
                savedGamma = mc.gameSettings.gammaSetting;
            }
            mc.gameSettings.gammaSetting = FULLBRIGHT_GAMMA;
        }
    }

    @Override
    protected void onDisable(Minecraft mc) {
        if (mc != null && mc.gameSettings != null) {
            mc.gameSettings.gammaSetting = (savedGamma != null) ? savedGamma : 1.0f;
            savedGamma = null;
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc != null && mc.gameSettings != null) {
            if (savedGamma == null) {
                savedGamma = mc.gameSettings.gammaSetting;
            }
            if (mc.gameSettings.gammaSetting < FULLBRIGHT_GAMMA) {
                mc.gameSettings.gammaSetting = FULLBRIGHT_GAMMA;
            }
        }
    }
}
