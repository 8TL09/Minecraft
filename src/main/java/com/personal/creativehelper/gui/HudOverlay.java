package com.personal.creativehelper.gui;

import com.personal.creativehelper.CreativeHelperForgeMod;
import com.personal.creativehelper.module.CoordinatesHudModule;
import com.personal.creativehelper.module.HelperModule;
import com.personal.creativehelper.module.ModuleManager;
import com.personal.creativehelper.module.ReachModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import java.util.Locale;

/**
 * يرسم الإحداثيات + FPS أعلى اليسار، والموديولات المفعّلة أعلى اليمين، وتحذير Reach.
 */
public final class HudOverlay {

    private HudOverlay() {
    }

    public static void render(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.gameSettings.showDebugInfo) {
            return;
        }

        ModuleManager manager = CreativeHelperForgeMod.getModuleManager();
        FontRenderer fr = mc.fontRendererObj;
        ScaledResolution sr = new ScaledResolution(mc);
        int screenWidth = sr.getScaledWidth();

        CoordinatesHudModule coordsModule = manager.getModule(CoordinatesHudModule.class);
        if (coordsModule != null && coordsModule.isEnabled()) {
            String coordsText = String.format(
                    Locale.ROOT,
                    "XYZ: %.1f / %.1f / %.1f",
                    mc.thePlayer.posX,
                    mc.thePlayer.posY,
                    mc.thePlayer.posZ
            );
            String fpsText = "FPS: " + Minecraft.getDebugFPS();

            Gui.drawRect(4, 4, Math.max(fr.getStringWidth(coordsText), fr.getStringWidth(fpsText)) + 12, 27, 0x70000000);
            fr.drawStringWithShadow(coordsText, 8, 7, 0xFFFFFF);
            fr.drawStringWithShadow(fpsText, 8, 17, 0xA8FF9E);
        }

        int yOffset = 6;
        for (HelperModule module : manager.getModules()) {
            if (!module.isEnabled()) {
                continue;
            }
            String label = module.getName();
            int textWidth = fr.getStringWidth(label);
            int x = screenWidth - textWidth - 8;
            Gui.drawRect(x - 3, yOffset - 2, screenWidth - 4, yOffset + 9, 0x70000000);
            fr.drawStringWithShadow(label, x, yOffset, 0x55FF55);
            yOffset += 12;
        }

        ReachModule reachModule = manager.getModule(ReachModule.class);
        if (reachModule != null && reachModule.shouldShowSurvivalMultiplayerWarning(mc)) {
            String warning = "WARNING: Reach is active in Survival Multiplayer (Creative only!)";
            int warnWidth = fr.getStringWidth(warning);
            int wx = (screenWidth - warnWidth) / 2;
            int wy = 10;
            Gui.drawRect(wx - 5, wy - 3, wx + warnWidth + 5, wy + 11, 0xA0550000);
            fr.drawStringWithShadow(warning, wx, wy, 0xFF5555);
        }
    }
}
