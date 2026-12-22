package com.personal.creativehelper.module;

import com.personal.creativehelper.mixin.MixinMinecraftAccessor;
import net.minecraft.client.Minecraft;

/**
 * موديول 1.7 BlockHit:
 * 1) يسمح بالضرب بالـ Left Click حتى أثناء التعليق على Right Click (الصد بالسيف).
 * 2) يتضمن خيار 1.7 Visual (مفعل تلقائياً ويمكن إيقافه) لإظهار حركة الضرب أثناء الصد.
 */
public class BlockHit17Module extends HelperModule {

    private boolean visual17 = true;

    public BlockHit17Module() {
        super("1.7 BlockHit", "blockhit17", false);
    }

    public boolean isVisual17() {
        return visual17;
    }

    public void setVisual17(boolean visual17) {
        this.visual17 = visual17;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.thePlayer == null || mc.currentScreen != null) {
            return;
        }
        if (mc.thePlayer.isUsingItem()) {
            while (mc.gameSettings.keyBindAttack.isPressed()) {
                ((MixinMinecraftAccessor) mc).setLeftClickCounter(0);
                ((MixinMinecraftAccessor) mc).invokeClickMouse();
            }
        }
    }
}
