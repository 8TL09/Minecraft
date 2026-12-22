package com.personal.creativehelper.mixin;

import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLivingBase.class)
public interface MixinEntityLivingBaseAccessor {

    @Accessor("jumpTicks")
    void setJumpTicks(int jumpTicks);
}
