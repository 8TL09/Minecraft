package com.personal.creativehelper.module;

import net.minecraft.client.Minecraft;

/**
 * موديول AutoSprint: يفعل الركض تلقائياً عند التحرك للأمام.
 */
public class AutoSprintModule extends HelperModule {

    public AutoSprintModule() {
        super("AutoSprint", "autosprint", false);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.thePlayer == null || mc.currentScreen != null) {
            return;
        }
        if (mc.thePlayer.moveForward > 0.0f
                && !mc.thePlayer.isSneaking()
                && !mc.thePlayer.isCollidedHorizontally
                && (mc.thePlayer.getFoodStats().getFoodLevel() > 6 || mc.thePlayer.capabilities.allowFlying)) {
            mc.thePlayer.setSprinting(true);
        }
    }
}
