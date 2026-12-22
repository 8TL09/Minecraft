package com.personal.creativehelper.config;

import com.personal.creativehelper.module.AimAssistModule;
import com.personal.creativehelper.module.AutoClickerModule;
import com.personal.creativehelper.module.BlockHit17Module;
import com.personal.creativehelper.module.HelperModule;
import com.personal.creativehelper.module.ModuleManager;
import com.personal.creativehelper.module.ReachModule;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * مدير إعدادات محمول (Portable) يحفظ جميع إعدادات الموديولات في config/creativehelper.properties.
 */
public class PortableConfig {

    private final File configFile;

    public PortableConfig(File gameDir) {
        File configDir = new File(gameDir, "config");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        this.configFile = new File(configDir, "creativehelper.properties");
    }

    public void load(ModuleManager manager) {
        if (!configFile.exists()) {
            return;
        }
        Properties props = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream(configFile);
            props.load(in);
            for (HelperModule module : manager.getModules()) {
                String value = props.getProperty(module.getConfigKey());
                if (value != null) {
                    module.setEnabledSilent(Boolean.parseBoolean(value));
                }
                String keyVal = props.getProperty(module.getConfigKey() + "_key");
                if (keyVal != null) {
                    try {
                        module.setKeyCode(Integer.parseInt(keyVal));
                    } catch (NumberFormatException ignored) {
                    }
                } else {
                    module.setKeyCode(Keyboard.KEY_NONE);
                }
            }

            ReachModule reach = manager.getModule(ReachModule.class);
            if (reach != null) {
                reach.setReachDistance(parseFloat(props, "reach_distance", reach.getReachDistance()));
            }

            AutoClickerModule ac = manager.getModule(AutoClickerModule.class);
            if (ac != null) {
                ac.setMinCps(parseFloat(props, "ac_min_cps", ac.getMinCps()));
                ac.setMaxCps(parseFloat(props, "ac_max_cps", ac.getMaxCps()));
                ac.setPauseChancePercent(parseFloat(props, "ac_pause_pct", ac.getPauseChancePercent()));
                ac.setWeaponOnly(parseBool(props, "ac_weapon_only", ac.isWeaponOnly()));
                ac.setBreakBlocks(parseBool(props, "ac_break_blocks", ac.isBreakBlocks()));
                ac.setAutoBlockHit(parseBool(props, "ac_blockhit", ac.isAutoBlockHit()));
                ac.setBlockHitMs(parseFloat(props, "ac_blockhit_ms", ac.getBlockHitMs()));
            }

            AimAssistModule aim = manager.getModule(AimAssistModule.class);
            if (aim != null) {
                aim.setSpeed(parseFloat(props, "aim_speed", aim.getSpeed()));
                aim.setFov(parseFloat(props, "aim_fov", aim.getFov()));
                aim.setRange(parseFloat(props, "aim_range", aim.getRange()));
                aim.setVerticalAim(parseBool(props, "aim_vertical", aim.isVerticalAim()));
                aim.setRequireClick(parseBool(props, "aim_require_click", aim.isRequireClick()));
                aim.setWeaponOnly(parseBool(props, "aim_weapon_only", aim.isWeaponOnly()));
                aim.setTargetMobs(parseBool(props, "aim_target_mobs", aim.isTargetMobs()));
                aim.setTargetPlayers(parseBool(props, "aim_target_players", aim.isTargetPlayers()));
                aim.setIgnoreInvisibles(parseBool(props, "aim_ignore_invis", aim.isIgnoreInvisibles()));
                aim.setCheckLineOfSight(parseBool(props, "aim_los", aim.isCheckLineOfSight()));
            }

            BlockHit17Module bh = manager.getModule(BlockHit17Module.class);
            if (bh != null) {
                bh.setVisual17(parseBool(props, "blockhit17_visual", bh.isVisual17()));
            }
        } catch (IOException ignored) {
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public void save(ModuleManager manager) {
        Properties props = new Properties();
        for (HelperModule module : manager.getModules()) {
            props.setProperty(module.getConfigKey(), Boolean.toString(module.isEnabled()));
            props.setProperty(module.getConfigKey() + "_key", Integer.toString(module.getKeyCode()));
        }

        ReachModule reach = manager.getModule(ReachModule.class);
        if (reach != null) {
            props.setProperty("reach_distance", Float.toString(reach.getReachDistance()));
        }

        AutoClickerModule ac = manager.getModule(AutoClickerModule.class);
        if (ac != null) {
            props.setProperty("ac_min_cps", Float.toString(ac.getMinCps()));
            props.setProperty("ac_max_cps", Float.toString(ac.getMaxCps()));
            props.setProperty("ac_pause_pct", Float.toString(ac.getPauseChancePercent()));
            props.setProperty("ac_weapon_only", Boolean.toString(ac.isWeaponOnly()));
            props.setProperty("ac_break_blocks", Boolean.toString(ac.isBreakBlocks()));
            props.setProperty("ac_blockhit", Boolean.toString(ac.isAutoBlockHit()));
            props.setProperty("ac_blockhit_ms", Float.toString(ac.getBlockHitMs()));
        }

        AimAssistModule aim = manager.getModule(AimAssistModule.class);
        if (aim != null) {
            props.setProperty("aim_speed", Float.toString(aim.getSpeed()));
            props.setProperty("aim_fov", Float.toString(aim.getFov()));
            props.setProperty("aim_range", Float.toString(aim.getRange()));
            props.setProperty("aim_vertical", Boolean.toString(aim.isVerticalAim()));
            props.setProperty("aim_require_click", Boolean.toString(aim.isRequireClick()));
            props.setProperty("aim_weapon_only", Boolean.toString(aim.isWeaponOnly()));
            props.setProperty("aim_target_mobs", Boolean.toString(aim.isTargetMobs()));
            props.setProperty("aim_target_players", Boolean.toString(aim.isTargetPlayers()));
            props.setProperty("aim_ignore_invis", Boolean.toString(aim.isIgnoreInvisibles()));
            props.setProperty("aim_los", Boolean.toString(aim.isCheckLineOfSight()));
        }

        BlockHit17Module bh = manager.getModule(BlockHit17Module.class);
        if (bh != null) {
            props.setProperty("blockhit17_visual", Boolean.toString(bh.isVisual17()));
        }

        FileOutputStream out = null;
        try {
            out = new FileOutputStream(configFile);
            props.store(out, "Creative Helper 1.8.9 Forge Portable Config");
        } catch (IOException ignored) {
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static float parseFloat(Properties p, String key, float def) {
        String val = p.getProperty(key);
        if (val == null) return def;
        try {
            return Float.parseFloat(val);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static boolean parseBool(Properties p, String key, boolean def) {
        String val = p.getProperty(key);
        return val == null ? def : Boolean.parseBoolean(val);
    }
}
