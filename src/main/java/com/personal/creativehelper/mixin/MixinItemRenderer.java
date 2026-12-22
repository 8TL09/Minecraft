package com.personal.creativehelper.mixin;

import com.personal.creativehelper.CreativeHelperForgeMod;
import com.personal.creativehelper.module.BlockHit17Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin لإظهار حركة التلويح بالسيف أثناء الصد (1.7 BlockHit Visual).
 */
@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

    @Unique
    private float creativehelper$lastPartialTicks = 0.0f;

    @Inject(method = "renderItemInFirstPerson", at = @At("HEAD"))
    private void onRenderItemInFirstPersonHead(float partialTicks, CallbackInfo ci) {
        this.creativehelper$lastPartialTicks = partialTicks;
    }

    @ModifyArg(
            method = "renderItemInFirstPerson",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"
            ),
            index = 1
    )
    private float modifySwingProgressWhileBlocking(float swingProgress) {
        BlockHit17Module blockHit = CreativeHelperForgeMod.getModuleManager().getModule(BlockHit17Module.class);
        if (blockHit != null && blockHit.isVisual17()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer != null && mc.thePlayer.getItemInUseCount() > 0) {
                return mc.thePlayer.getSwingProgress(this.creativehelper$lastPartialTicks);
            }
        }
        return swingProgress;
    }
}
