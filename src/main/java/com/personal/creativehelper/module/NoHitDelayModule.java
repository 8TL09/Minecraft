package com.personal.creativehelper.module;

import com.personal.creativehelper.mixin.MixinMinecraftAccessor;
import net.minecraft.client.Minecraft;

/**
 * موديول 1.7 HitDelay: يزيل تأخير الـ 10 ticks عند الخطأ في الضربة (مثل 1.7).
 */
public class NoHitDelayModule extends HelperModule {

    public NoHitDelayModule() {
        super("1.7 HitDelay", "nohitdelay", false);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.thePlayer != null && mc.currentScreen == null) {
            ((MixinMinecraftAccessor) mc).setLeftClickCounter(0);
        }
    }

    @Override
    public void onRenderTick(Minecraft mc, float partialTicks) {
        if (mc.thePlayer != null && mc.currentScreen == null) {
            ((MixinMinecraftAccessor) mc).setLeftClickCounter(0);
        }
    }
}
