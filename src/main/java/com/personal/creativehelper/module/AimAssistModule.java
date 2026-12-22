package com.personal.creativehelper.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;

import java.util.List;

/**
 * موديول Aim Assist (مساعدة توجيه مرئية وسلسة على العميل فقط).
 * لا يستخدم silent rotations ولا يعدّل حزم الشبكة.
 */
public class AimAssistModule extends HelperModule {

    private float speed = 3.5f;         // 0.5 - 10.0
    private float fov = 90.0f;          // 15.0 - 180.0
    private float range = 4.5f;         // 3.0 - 10.0
    private boolean verticalAim = true;
    private boolean requireClick = true;
    private boolean weaponOnly = false;
    private boolean targetMobs = true;
    private boolean targetPlayers = false;
    private boolean ignoreInvisibles = true;
    private boolean checkLineOfSight = true;

    private long lastFrameNanos = 0L;

    public AimAssistModule() {
        super("AimAssist", "aimassist", false);
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = clamp(round1(speed), 0.5f, 10.0f); }

    public float getFov() { return fov; }
    public void setFov(float fov) { this.fov = clamp(Math.round(fov), 15.0f, 180.0f); }

    public float getRange() { return range; }
    public void setRange(float range) { this.range = clamp(round1(range), 3.0f, 10.0f); }

    public boolean isVerticalAim() { return verticalAim; }
    public void setVerticalAim(boolean verticalAim) { this.verticalAim = verticalAim; }

    public boolean isRequireClick() { return requireClick; }
    public void setRequireClick(boolean requireClick) { this.requireClick = requireClick; }

    public boolean isWeaponOnly() { return weaponOnly; }
    public void setWeaponOnly(boolean weaponOnly) { this.weaponOnly = weaponOnly; }

    public boolean isTargetMobs() { return targetMobs; }
    public void setTargetMobs(boolean targetMobs) { this.targetMobs = targetMobs; }

    public boolean isTargetPlayers() { return targetPlayers; }
    public void setTargetPlayers(boolean targetPlayers) { this.targetPlayers = targetPlayers; }

    public boolean isIgnoreInvisibles() { return ignoreInvisibles; }
    public void setIgnoreInvisibles(boolean ignoreInvisibles) { this.ignoreInvisibles = ignoreInvisibles; }

    public boolean isCheckLineOfSight() { return checkLineOfSight; }
    public void setCheckLineOfSight(boolean checkLineOfSight) { this.checkLineOfSight = checkLineOfSight; }

    @Override
    protected void onEnable(Minecraft mc) {
        lastFrameNanos = System.nanoTime();
    }

    @Override
    public void onRenderTick(Minecraft mc, float partialTicks) {
        long now = System.nanoTime();
        float dt = (lastFrameNanos == 0L) ? 0.016f : (now - lastFrameNanos) / 1_000_000_000.0f;
        lastFrameNanos = now;
        dt = Math.min(dt, 0.05f);

        if (!isEnabled() || mc.currentScreen != null || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        if (requireClick && !mc.gameSettings.keyBindAttack.isKeyDown()) {
            return;
        }
        if (weaponOnly && !isHoldingWeapon(mc)) {
            return;
        }

        EntityLivingBase target = findBestTarget(mc);
        if (target == null) {
            return;
        }

        float[] rotations = getRotationsToEntity(mc, target);
        float yawDiff = MathHelper.wrapAngleTo180_float(rotations[0] - mc.thePlayer.rotationYaw);
        float pitchDiff = rotations[1] - mc.thePlayer.rotationPitch;

        // تنعيم الحركة اعتماداً على السرعة وفرق التوقيت بين الإطارات
        float factor = Math.min(1.0f, speed * dt * 2.8f);
        mc.thePlayer.rotationYaw += yawDiff * factor;

        if (verticalAim) {
            float nextPitch = mc.thePlayer.rotationPitch + (pitchDiff * factor);
            mc.thePlayer.rotationPitch = MathHelper.clamp_float(nextPitch, -90.0f, 90.0f);
        }
    }

    private EntityLivingBase findBestTarget(Minecraft mc) {
        List<Entity> entities = mc.theWorld.loadedEntityList;
        EntityLivingBase best = null;
        double bestAngle = fov / 2.0;

        for (Entity entity : entities) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (!isValidTarget(mc, living)) {
                continue;
            }

            double dist = mc.thePlayer.getDistanceToEntity(living);
            if (dist > range) {
                continue;
            }

            float[] rot = getRotationsToEntity(mc, living);
            float yawDiff = Math.abs(MathHelper.wrapAngleTo180_float(rot[0] - mc.thePlayer.rotationYaw));
            float pitchDiff = Math.abs(rot[1] - mc.thePlayer.rotationPitch);
            double totalAngle = Math.hypot(yawDiff, pitchDiff);

            if (totalAngle <= bestAngle) {
                bestAngle = totalAngle;
                best = living;
            }
        }
        return best;
    }

    private boolean isValidTarget(Minecraft mc, EntityLivingBase entity) {
        if (entity == mc.thePlayer || entity.isDead || entity.getHealth() <= 0.0f) {
            return false;
        }
        if (ignoreInvisibles && entity.isInvisible()) {
            return false;
        }
        if (checkLineOfSight && !mc.thePlayer.canEntityBeSeen(entity)) {
            return false;
        }
        if (entity instanceof EntityPlayer) {
            return targetPlayers;
        }
        if (entity instanceof EntityMob || entity instanceof EntitySlime
                || entity instanceof EntityAnimal || entity instanceof EntitySquid
                || entity instanceof EntityVillager) {
            return targetMobs;
        }
        return targetMobs;
    }

    private float[] getRotationsToEntity(Minecraft mc, EntityLivingBase target) {
        double dx = target.posX - mc.thePlayer.posX;
        double dz = target.posZ - mc.thePlayer.posZ;
        double eyeY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
        double targetY = target.posY + (target.getEyeHeight() * 0.75);
        double dy = targetY - eyeY;

        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) -(Math.atan2(dy, distXZ) * 180.0 / Math.PI);
        return new float[]{yaw, pitch};
    }

    private boolean isHoldingWeapon(Minecraft mc) {
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || held.getItem() == null) {
            return false;
        }
        return held.getItem() instanceof ItemSword || held.getItem() instanceof ItemAxe;
    }

    private static float round1(float v) {
        return Math.round(v * 10.0f) / 10.0f;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
