package com.personal.creativehelper;

import com.personal.creativehelper.config.PortableConfig;
import com.personal.creativehelper.gui.ClickGuiScreen;
import com.personal.creativehelper.gui.HudOverlay;
import com.personal.creativehelper.module.AimAssistModule;
import com.personal.creativehelper.module.AutoClickerModule;
import com.personal.creativehelper.module.AutoSprintModule;
import com.personal.creativehelper.module.BlockHit17Module;
import com.personal.creativehelper.module.CoordinatesHudModule;
import com.personal.creativehelper.module.FullbrightModule;
import com.personal.creativehelper.module.HelperModule;
import com.personal.creativehelper.module.ModuleManager;
import com.personal.creativehelper.module.NoHitDelayModule;
import com.personal.creativehelper.module.NoJumpDelayModule;
import com.personal.creativehelper.module.ReachModule;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;

/**
 * نقطة الدخول الرئيسية لمود Forge 1.8.9 (متوافق مع Lunar Client Forge).
 * Client-side فقط — بدون تعديل حزم الشبكة أو silent rotations.
 */
@Mod(modid = CreativeHelperForgeMod.MOD_ID, name = "Creative Helper", version = "1.0.0", clientSideOnly = true)
public class CreativeHelperForgeMod {

    public static final String MOD_ID = "creativehelper";

    private static final ModuleManager MODULE_MANAGER = new ModuleManager();
    private static PortableConfig config;

    private final Map<HelperModule, Boolean> keyStates = new HashMap<HelperModule, Boolean>();
    private boolean rShiftWasDown = false;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MODULE_MANAGER.register(new AutoClickerModule());
        MODULE_MANAGER.register(new AimAssistModule());
        MODULE_MANAGER.register(new ReachModule());
        MODULE_MANAGER.register(new FullbrightModule());
        MODULE_MANAGER.register(new AutoSprintModule());
        MODULE_MANAGER.register(new NoHitDelayModule());
        MODULE_MANAGER.register(new NoJumpDelayModule());
        MODULE_MANAGER.register(new BlockHit17Module());
        MODULE_MANAGER.register(new CoordinatesHudModule());

        Minecraft mc = Minecraft.getMinecraft();
        config = new PortableConfig(mc.mcDataDir);
        config.load(MODULE_MANAGER);

        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                if (config != null) {
                    config.save(MODULE_MANAGER);
                }
            }
        }));

        MinecraftForge.EVENT_BUS.register(this);
    }

    public static ModuleManager getModuleManager() {
        return MODULE_MANAGER;
    }

    public static void saveConfigQuietly() {
        if (config != null) {
            config.save(MODULE_MANAGER);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }

        handleHotkeys(mc);

        if (mc.thePlayer != null && mc.theWorld != null) {
            MODULE_MANAGER.onTick(mc);
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null && mc.theWorld != null) {
            MODULE_MANAGER.onRenderTick(mc, event.renderTickTime);
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        HudOverlay.render(Minecraft.getMinecraft());
    }

    private void handleHotkeys(Minecraft mc) {
        boolean rShiftDown = Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        if (rShiftDown && !rShiftWasDown) {
            if (mc.currentScreen instanceof ClickGuiScreen) {
                if (!((ClickGuiScreen) mc.currentScreen).isBindingKey()) {
                    mc.displayGuiScreen(null);
                }
            } else if (mc.currentScreen == null && mc.thePlayer != null) {
                mc.displayGuiScreen(new ClickGuiScreen());
            }
        }
        rShiftWasDown = rShiftDown;

        boolean inGame = (mc.currentScreen == null && mc.thePlayer != null);
        for (HelperModule module : MODULE_MANAGER.getModules()) {
            int keyCode = module.getKeyCode();
            if (keyCode == Keyboard.KEY_NONE) {
                keyStates.put(module, Boolean.FALSE);
                continue;
            }
            boolean isDown = Keyboard.isKeyDown(keyCode);
            Boolean prevObj = keyStates.get(module);
            boolean wasDown = (prevObj != null && prevObj.booleanValue());

            if (inGame && isDown && !wasDown) {
                module.toggle(mc);
                saveConfigQuietly();
            }
            keyStates.put(module, Boolean.valueOf(isDown));
        }
    }
}
