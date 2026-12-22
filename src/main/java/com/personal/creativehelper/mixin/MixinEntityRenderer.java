package com.personal.creativehelper.mixin;

import com.personal.creativehelper.CreativeHelperForgeMod;
import com.personal.creativehelper.module.ReachModule;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Mixin لتطبيق مسافة Reach المخصصة في raycast البلوكات والكيانات داخل EntityRenderer.getMouseOver.
 * للاستخدام في Creative فقط
 */
@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

    @ModifyConstant(method = "getMouseOver", constant = @Constant(doubleValue = 3.0D))
    private double modifySurvivalEntityReach(double original) {
        ReachModule reachModule = CreativeHelperForgeMod.getModuleManager().getModule(ReachModule.class);
        if (reachModule != null && reachModule.isEnabled()) {
            // للاستخدام في Creative فقط
            return reachModule.getReachDistance();
        }
        return original;
    }

    @ModifyConstant(method = "getMouseOver", constant = @Constant(doubleValue = 6.0D))
    private double modifyCreativeEntityReach(double original) {
        ReachModule reachModule = CreativeHelperForgeMod.getModuleManager().getModule(ReachModule.class);
        if (reachModule != null && reachModule.isEnabled()) {
            // للاستخدام في Creative فقط
            return reachModule.getReachDistance();
        }
        return original;
    }
}
