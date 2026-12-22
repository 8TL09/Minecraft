package com.personal.creativehelper.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MixinMinecraftAccessor {

    @Accessor("leftClickCounter")
    void setLeftClickCounter(int leftClickCounter);

    @Invoker("clickMouse")
    void invokeClickMouse();
}
