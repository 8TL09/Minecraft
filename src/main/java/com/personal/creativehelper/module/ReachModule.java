package com.personal.creativehelper.module;

import net.minecraft.client.Minecraft;

/**
 * موديول Reach (للبناء في Creative فقط).
 * للاستخدام في Creative فقط
 */
public class ReachModule extends HelperModule {

    // للاستخدام في Creative فقط - القيمة الافتراضية 4.5 بلوك
    public static final float DEFAULT_REACH_DISTANCE = 4.5f;
    public static final float MIN_REACH_DISTANCE = 3.0f;
    public static final float MAX_REACH_DISTANCE = 12.0f;

    private float reachDistance = DEFAULT_REACH_DISTANCE;

    public ReachModule() {
        super("Reach", "reach", false);
    }

    @Override
    public String getName() {
        return String.format("Reach (%.1f)", reachDistance);
    }

    public float getReachDistance() {
        // للاستخدام في Creative فقط
        return reachDistance;
    }

    public void setReachDistance(float reachDistance) {
        this.reachDistance = Math.max(MIN_REACH_DISTANCE, Math.min(MAX_REACH_DISTANCE, Math.round(reachDistance * 10f) / 10f));
    }

    public void adjustReach(float delta) {
        setReachDistance(this.reachDistance + delta);
    }

    public boolean shouldShowSurvivalMultiplayerWarning(Minecraft mc) {
        if (!isEnabled() || mc == null || mc.thePlayer == null) {
            return false;
        }
        boolean isMultiplayer = !mc.isSingleplayer();
        boolean isCreative = mc.thePlayer.capabilities.isCreativeMode;
        return isMultiplayer && !isCreative;
    }
}
