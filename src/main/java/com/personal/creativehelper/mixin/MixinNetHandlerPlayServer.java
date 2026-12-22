package com.personal.creativehelper.mixin;

import com.personal.creativehelper.CreativeHelperForgeMod;
import com.personal.creativehelper.module.ReachModule;
import net.minecraft.client.Minecraft;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * يسمح بمدى ضرب الكيانات المخصص داخل Singleplayer IntegratedServer فقط.
 * للاستخدام في Singleplayer / Creative فقط
 */
@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

    @ModifyConstant(method = "processUseEntity", constant = @Constant(doubleValue = 36.0D))
    private double modifySingleplayerEntityReachSq(double original) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !mc.isSingleplayer()) {
            return original;
        }
        ReachModule reachModule = CreativeHelperForgeMod.getModuleManager().getModule(ReachModule.class);
        if (reachModule != null && reachModule.isEnabled()) {
            double r = reachModule.getReachDistance() + 1.0;
            return Math.max(original, r * r);
        }
        return original;
    }
}
