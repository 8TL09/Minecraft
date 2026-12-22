package com.personal.creativehelper.module;

import com.personal.creativehelper.mixin.MixinMinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;

import java.util.Random;

/**
 * موديول AutoClicker محسّن يعمل على توقيت الإطارات (Render Tick)
 * مع دعم Auto BlockHit (أسلوب 1.7: ضربة ثم بلوك بالسيف تلقائياً).
 */
public class AutoClickerModule extends HelperModule {

    private float minCps = 8.0f;
    private float maxCps = 12.0f;
    private float pauseChancePercent = 5.0f;
    private boolean weaponOnly = false;
    private boolean breakBlocks = true;
    private boolean autoBlockHit = false;
    private float blockHitMs = 50.0f;

    private final Random random = new Random();
    private long nextClickTimeMs = 0L;
    private long blockReleaseTimeMs = 0L;
    private boolean isBlocking = false;

    public AutoClickerModule() {
        super("AutoClicker", "autoclicker", false);
    }

    public float getMinCps() { return minCps; }
    public void setMinCps(float minCps) {
        this.minCps = clamp(round1(minCps), 1.0f, 20.0f);
        if (this.minCps > this.maxCps) this.maxCps = this.minCps;
    }

    public float getMaxCps() { return maxCps; }
    public void setMaxCps(float maxCps) {
        this.maxCps = clamp(round1(maxCps), 1.0f, 20.0f);
        if (this.maxCps < this.minCps) this.minCps = this.maxCps;
    }

    public float getPauseChancePercent() { return pauseChancePercent; }
    public void setPauseChancePercent(float pauseChancePercent) {
        this.pauseChancePercent = clamp(round1(pauseChancePercent), 0.0f, 20.0f);
    }

    public boolean isWeaponOnly() { return weaponOnly; }
    public void setWeaponOnly(boolean weaponOnly) { this.weaponOnly = weaponOnly; }

    public boolean isBreakBlocks() { return breakBlocks; }
    public void setBreakBlocks(boolean breakBlocks) { this.breakBlocks = breakBlocks; }

    public boolean isAutoBlockHit() { return autoBlockHit; }
    public void setAutoBlockHit(boolean autoBlockHit) {
        this.autoBlockHit = autoBlockHit;
        if (!autoBlockHit) {
            releaseBlock(Minecraft.getMinecraft());
        }
    }

    public float getBlockHitMs() { return blockHitMs; }
    public void setBlockHitMs(float blockHitMs) {
        this.blockHitMs = clamp(Math.round(blockHitMs), 20.0f, 150.0f);
    }

    @Override
    protected void onEnable(Minecraft mc) {
        nextClickTimeMs = System.currentTimeMillis();
        isBlocking = false;
    }

    @Override
    protected void onDisable(Minecraft mc) {
        releaseBlock(mc);
    }

    @Override
    public void onRenderTick(Minecraft mc, float partialTicks) {
        if (!isEnabled() || mc.currentScreen != null || mc.thePlayer == null || mc.theWorld == null) {
            releaseBlock(mc);
            return;
        }

        long now = System.currentTimeMillis();

        // تحرير البلوك بعد انتهاء مدته المحددة
        if (isBlocking && now >= blockReleaseTimeMs) {
            releaseBlock(mc);
        }

        if (!mc.gameSettings.keyBindAttack.isKeyDown()) {
            releaseBlock(mc);
            return;
        }
        if (weaponOnly && !isHoldingWeapon(mc)) {
            return;
        }
        if (breakBlocks && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            releaseBlock(mc);
            return;
        }

        if (now < nextClickTimeMs) {
            return;
        }

        // التأكد من فك البلوك قبل تنفيذ الضربة التالية
        if (isBlocking) {
            releaseBlock(mc);
        }

        MixinMinecraftAccessor accessor = (MixinMinecraftAccessor) mc;
        accessor.setLeftClickCounter(0);
        accessor.invokeClickMouse();

        double min = Math.min(minCps, maxCps);
        double max = Math.max(minCps, maxCps);
        double mean = (min + max) / 2.0;
        double stdDev = Math.max(0.25, (max - min) / 4.0);

        double gaussianCps = mean + random.nextGaussian() * stdDev;
        double clampedCps = Math.max(min, Math.min(max, gaussianCps));
        long delayMs = Math.max(20L, Math.round(1000.0 / clampedCps));

        if (pauseChancePercent > 0.0f && random.nextDouble() < (pauseChancePercent / 100.0)) {
            delayMs += 100L + random.nextInt(150);
        }

        // تنفيذ البلوك بالسيف بعد الضربة (أسلوب 1.7 BlockHit)
        if (autoBlockHit && isHoldingSword(mc)) {
            long effectiveBlockMs = Math.min((long) blockHitMs, Math.max(15L, delayMs - 15L));
            int useKey = mc.gameSettings.keyBindUseItem.getKeyCode();
            KeyBinding.setKeyBindState(useKey, true);
            KeyBinding.onTick(useKey);
            isBlocking = true;
            blockReleaseTimeMs = now + effectiveBlockMs;
        }

        nextClickTimeMs = now + delayMs;
    }

    private void releaseBlock(Minecraft mc) {
        if (isBlocking && mc != null && mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
        }
        isBlocking = false;
    }

    private boolean isHoldingWeapon(Minecraft mc) {
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || held.getItem() == null) return false;
        return held.getItem() instanceof ItemSword || held.getItem() instanceof ItemAxe;
    }

    private boolean isHoldingSword(Minecraft mc) {
        ItemStack held = mc.thePlayer.getHeldItem();
        return held != null && held.getItem() instanceof ItemSword;
    }

    private static float round1(float v) {
        return Math.round(v * 10.0f) / 10.0f;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
