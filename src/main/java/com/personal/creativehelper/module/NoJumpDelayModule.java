package com.personal.creativehelper.module;

import com.personal.creativehelper.mixin.MixinEntityLivingBaseAccessor;
import net.minecraft.client.Minecraft;

/**
 * موديول NoJumpDelay: يزيل تأخير القفز عند التعليق على Space (مفيد جداً تحت السقف المنخفض).
 */
public class NoJumpDelayModule extends HelperModule {

    public NoJumpDelayModule() {
        super("NoJumpDelay", "nojumpdelay", false);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.thePlayer != null) {
            ((MixinEntityLivingBaseAccessor) mc.thePlayer).setJumpTicks(0);
        }
    }
}
