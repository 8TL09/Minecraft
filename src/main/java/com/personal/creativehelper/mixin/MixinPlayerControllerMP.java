package com.personal.creativehelper.mixin;

import com.personal.creativehelper.CreativeHelperForgeMod;
import com.personal.creativehelper.module.ReachModule;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin لتعديل مسافة الوصول محلياً على العميل فقط.
 * للاستخدام في Creative فقط
 */
@Mixin(PlayerControllerMP.class)
public class MixinPlayerControllerMP {

    @Inject(method = "getBlockReachDistance", at = @At("HEAD"), cancellable = true)
    private void onGetBlockReachDistance(CallbackInfoReturnable<Float> cir) {
        ReachModule reachModule = CreativeHelperForgeMod.getModuleManager().getModule(ReachModule.class);
        if (reachModule != null && reachModule.isEnabled()) {
            // للاستخدام في Creative فقط
            cir.setReturnValue(reachModule.getReachDistance());
        }
    }
}
