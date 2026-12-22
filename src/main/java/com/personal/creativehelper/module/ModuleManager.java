package com.personal.creativehelper.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {

    private final List<HelperModule> modules = new ArrayList<HelperModule>();

    public void register(HelperModule module) {
        modules.add(module);
    }

    public List<HelperModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    @SuppressWarnings("unchecked")
    public <T extends HelperModule> T getModule(Class<T> clazz) {
        for (HelperModule module : modules) {
            if (clazz.isInstance(module)) {
                return (T) module;
            }
        }
        return null;
    }

    public <T extends HelperModule> void toggle(Class<T> clazz, Minecraft mc) {
        T module = getModule(clazz);
        if (module != null) {
            module.toggle(mc);
        }
    }

    public void onTick(Minecraft mc) {
        for (HelperModule module : modules) {
            if (module.isEnabled()) {
                module.onTick(mc);
            }
        }
    }

    public void onRenderTick(Minecraft mc, float partialTicks) {
        for (HelperModule module : modules) {
            if (module.isEnabled()) {
                module.onRenderTick(mc, partialTicks);
            }
        }
    }
}
