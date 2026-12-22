package com.personal.creativehelper.gui;

import com.personal.creativehelper.CreativeHelperForgeMod;
import com.personal.creativehelper.module.AimAssistModule;
import com.personal.creativehelper.module.AutoClickerModule;
import com.personal.creativehelper.module.BlockHit17Module;
import com.personal.creativehelper.module.HelperModule;
import com.personal.creativehelper.module.ReachModule;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * واجهة تحكم متكاملة (Right Shift):
 * - اليسار: قائمة الموديولات (كلك يسار للتشغيل/الإيقاف، كلك يمين لفتح الإعدادات)
 * - اليمين: جميع إعدادات الموديول المحدد (سلايدرات وأزرار تبديل)
 */
public class ClickGuiScreen extends GuiScreen {

    private static final int LEFT_WIDTH = 170;
    private static final int RIGHT_WIDTH = 225;
    private static final int GAP = 8;
    private static final int TOTAL_WIDTH = LEFT_WIDTH + GAP + RIGHT_WIDTH;
    private static final int PANEL_HEIGHT = 292;
    private static final int HEADER_HEIGHT = 24;
    private static final int ROW_HEIGHT = 24;
    private static final int SETTING_HEIGHT = 22;

    private HelperModule selectedModule;
    private SliderControl activeSlider = null;
    private int activeSliderX = 0;
    private int activeSliderW = 0;
    private boolean bindingKey = false;

    public boolean isBindingKey() {
        return bindingKey;
    }

    private interface FloatGetter { float get(); }
    private interface FloatSetter { void set(float v); }
    private interface BoolGetter { boolean get(); }
    private interface BoolSetter { void set(boolean v); }

    private static class SliderControl {
        final String label;
        final float min;
        final float max;
        final boolean integerDisplay;
        final FloatGetter getter;
        final FloatSetter setter;

        SliderControl(String label, float min, float max, boolean integerDisplay, FloatGetter getter, FloatSetter setter) {
            this.label = label;
            this.min = min;
            this.max = max;
            this.integerDisplay = integerDisplay;
            this.getter = getter;
            this.setter = setter;
        }
    }

    private static class ToggleControl {
        final String label;
        final BoolGetter getter;
        final BoolSetter setter;

        ToggleControl(String label, BoolGetter getter, BoolSetter setter) {
            this.label = label;
            this.getter = getter;
            this.setter = setter;
        }
    }

    private static class KeybindControl {
        final HelperModule module;

        KeybindControl(HelperModule module) {
            this.module = module;
        }
    }

    @Override
    public void initGui() {
        List<HelperModule> modules = CreativeHelperForgeMod.getModuleManager().getModules();
        if (selectedModule == null && !modules.isEmpty()) {
            selectedModule = modules.get(0);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        int startX = (this.width - TOTAL_WIDTH) / 2;
        int startY = (this.height - PANEL_HEIGHT) / 2;
        int rightX = startX + LEFT_WIDTH + GAP;

        // اللوحة اليسرى: الموديولات
        Gui.drawRect(startX, startY, startX + LEFT_WIDTH, startY + PANEL_HEIGHT, 0xCC16181D);
        Gui.drawRect(startX, startY, startX + LEFT_WIDTH, startY + HEADER_HEIGHT, 0xFF232732);
        drawCentered(this.fontRendererObj, "Modules (1.8.9)", startX + LEFT_WIDTH / 2f, startY + 8, 0xFFFFFF);

        List<HelperModule> modules = CreativeHelperForgeMod.getModuleManager().getModules();
        int rowY = startY + HEADER_HEIGHT + 6;
        for (HelperModule module : modules) {
            boolean hovered = mouseX >= startX + 6 && mouseX <= startX + LEFT_WIDTH - 6
                    && mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT - 4;
            boolean isSelected = (module == selectedModule);

            int bgColor;
            if (module.isEnabled()) {
                bgColor = hovered ? 0xFF2E6F40 : 0xFF245732;
            } else {
                bgColor = hovered ? 0xFF343A46 : 0xFF282C34;
            }
            if (isSelected) {
                Gui.drawRect(startX + 5, rowY - 1, startX + LEFT_WIDTH - 5, rowY + ROW_HEIGHT - 3, 0xFF4FA3D1);
            }
            Gui.drawRect(startX + 6, rowY, startX + LEFT_WIDTH - 6, rowY + ROW_HEIGHT - 4, bgColor);

            String label = module.getName();
            String state = module.isEnabled() ? "ON" : "OFF";
            int stateColor = module.isEnabled() ? 0x55FF55 : 0xFF6B6B;

            this.fontRendererObj.drawStringWithShadow(label, startX + 11, rowY + 6, 0xEAEAEA);
            this.fontRendererObj.drawStringWithShadow(
                    state,
                    startX + LEFT_WIDTH - 11 - this.fontRendererObj.getStringWidth(state),
                    rowY + 6,
                    stateColor
            );
            rowY += ROW_HEIGHT;
        }

        this.fontRendererObj.drawStringWithShadow("L-Click: Toggle", startX + 8, startY + PANEL_HEIGHT - 22, 0x999999);
        this.fontRendererObj.drawStringWithShadow("R-Click: Settings", startX + 8, startY + PANEL_HEIGHT - 12, 0x999999);

        // اللوحة اليمنى: إعدادات الموديول المحدد
        Gui.drawRect(rightX, startY, rightX + RIGHT_WIDTH, startY + PANEL_HEIGHT, 0xCC16181D);
        Gui.drawRect(rightX, startY, rightX + RIGHT_WIDTH, startY + HEADER_HEIGHT, 0xFF232732);
        String rightTitle = selectedModule != null ? (selectedModule.getName() + " Settings") : "Settings";
        drawCentered(this.fontRendererObj, rightTitle, rightX + RIGHT_WIDTH / 2f, startY + 8, 0xFFFFFF);

        if (activeSlider != null) {
            updateSliderFromMouse(mouseX);
        }

        List<Object> controls = buildControlsFor(selectedModule);
        int ctrlY = startY + HEADER_HEIGHT + 6;
        int ctrlX = rightX + 8;
        int ctrlW = RIGHT_WIDTH - 16;

        if (controls.isEmpty()) {
            drawCentered(this.fontRendererObj, "No extra settings for this module", rightX + RIGHT_WIDTH / 2f, ctrlY + 20, 0x888888);
        } else {
            for (Object obj : controls) {
                if (obj instanceof SliderControl) {
                    SliderControl s = (SliderControl) obj;
                    Gui.drawRect(ctrlX, ctrlY, ctrlX + ctrlW, ctrlY + SETTING_HEIGHT - 4, 0xFF1F232B);
                    float val = s.getter.get();
                    float ratio = (val - s.min) / (s.max - s.min);
                    ratio = Math.max(0f, Math.min(1f, ratio));
                    Gui.drawRect(ctrlX, ctrlY, ctrlX + Math.round(ctrlW * ratio), ctrlY + SETTING_HEIGHT - 4, 0xFF2D7D9A);

                    String valStr = s.integerDisplay ? String.format("%.0f", val) : String.format("%.1f", val);
                    String text = s.label + ": " + valStr;
                    drawCentered(this.fontRendererObj, text, ctrlX + ctrlW / 2f, ctrlY + 5, 0xFFFFFF);
                } else if (obj instanceof ToggleControl) {
                    ToggleControl t = (ToggleControl) obj;
                    boolean on = t.getter.get();
                    boolean hovered = mouseX >= ctrlX && mouseX <= ctrlX + ctrlW
                            && mouseY >= ctrlY && mouseY <= ctrlY + SETTING_HEIGHT - 4;
                    int bg = on ? (hovered ? 0xFF2E6F40 : 0xFF245732) : (hovered ? 0xFF343A46 : 0xFF262A33);
                    Gui.drawRect(ctrlX, ctrlY, ctrlX + ctrlW, ctrlY + SETTING_HEIGHT - 4, bg);
                    this.fontRendererObj.drawStringWithShadow(t.label, ctrlX + 6, ctrlY + 5, 0xEAEAEA);
                    String state = on ? "ON" : "OFF";
                    this.fontRendererObj.drawStringWithShadow(
                            state,
                            ctrlX + ctrlW - 6 - this.fontRendererObj.getStringWidth(state),
                            ctrlY + 5,
                            on ? 0x55FF55 : 0xFF6B6B
                    );
                } else if (obj instanceof KeybindControl) {
                    KeybindControl kb = (KeybindControl) obj;
                    boolean hovered = mouseX >= ctrlX && mouseX <= ctrlX + ctrlW
                            && mouseY >= ctrlY && mouseY <= ctrlY + SETTING_HEIGHT - 4;
                    int bg = bindingKey ? 0xFF6B4C1E : (hovered ? 0xFF343A46 : 0xFF262A33);
                    Gui.drawRect(ctrlX, ctrlY, ctrlX + ctrlW, ctrlY + SETTING_HEIGHT - 4, bg);
                    String keyText = bindingKey ? "Press any key (ESC/DEL = Clear)" : ("Hotkey: [" + kb.module.getKeyLabel() + "]");
                    drawCentered(this.fontRendererObj, keyText, ctrlX + ctrlW / 2f, ctrlY + 5, bindingKey ? 0xFFFF88 : 0xEAEAEA);
                }
                ctrlY += SETTING_HEIGHT;
            }
        }

        drawCentered(this.fontRendererObj, "Right Shift / ESC to close", this.width / 2f, startY + PANEL_HEIGHT + 6, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private List<Object> buildControlsFor(HelperModule module) {
        List<Object> list = new ArrayList<Object>();
        if (module != null) {
            list.add(new KeybindControl(module));
        }
        if (module instanceof AutoClickerModule) {
            final AutoClickerModule ac = (AutoClickerModule) module;
            list.add(new SliderControl("Min CPS", 1.0f, 20.0f, false, new FloatGetter() {
                public float get() { return ac.getMinCps(); }
            }, new FloatSetter() {
                public void set(float v) { ac.setMinCps(v); }
            }));
            list.add(new SliderControl("Max CPS", 1.0f, 20.0f, false, new FloatGetter() {
                public float get() { return ac.getMaxCps(); }
            }, new FloatSetter() {
                public void set(float v) { ac.setMaxCps(v); }
            }));
            list.add(new SliderControl("Pause %", 0.0f, 20.0f, false, new FloatGetter() {
                public float get() { return ac.getPauseChancePercent(); }
            }, new FloatSetter() {
                public void set(float v) { ac.setPauseChancePercent(v); }
            }));
            list.add(new ToggleControl("Weapon Only", new BoolGetter() {
                public boolean get() { return ac.isWeaponOnly(); }
            }, new BoolSetter() {
                public void set(boolean v) { ac.setWeaponOnly(v); }
            }));
            list.add(new ToggleControl("Break Blocks", new BoolGetter() {
                public boolean get() { return ac.isBreakBlocks(); }
            }, new BoolSetter() {
                public void set(boolean v) { ac.setBreakBlocks(v); }
            }));
            list.add(new ToggleControl("Auto BlockHit (1.7)", new BoolGetter() {
                public boolean get() { return ac.isAutoBlockHit(); }
            }, new BoolSetter() {
                public void set(boolean v) { ac.setAutoBlockHit(v); }
            }));
            list.add(new SliderControl("BlockHit MS", 20.0f, 150.0f, true, new FloatGetter() {
                public float get() { return ac.getBlockHitMs(); }
            }, new FloatSetter() {
                public void set(float v) { ac.setBlockHitMs(v); }
            }));
        } else if (module instanceof AimAssistModule) {
            final AimAssistModule aim = (AimAssistModule) module;
            list.add(new SliderControl("Speed", 0.5f, 10.0f, false, new FloatGetter() {
                public float get() { return aim.getSpeed(); }
            }, new FloatSetter() {
                public void set(float v) { aim.setSpeed(v); }
            }));
            list.add(new SliderControl("FOV", 15.0f, 180.0f, true, new FloatGetter() {
                public float get() { return aim.getFov(); }
            }, new FloatSetter() {
                public void set(float v) { aim.setFov(v); }
            }));
            list.add(new SliderControl("Range", 3.0f, 10.0f, false, new FloatGetter() {
                public float get() { return aim.getRange(); }
            }, new FloatSetter() {
                public void set(float v) { aim.setRange(v); }
            }));
            list.add(new ToggleControl("Vertical Aim", new BoolGetter() {
                public boolean get() { return aim.isVerticalAim(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setVerticalAim(v); }
            }));
            list.add(new ToggleControl("Require Click", new BoolGetter() {
                public boolean get() { return aim.isRequireClick(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setRequireClick(v); }
            }));
            list.add(new ToggleControl("Weapon Only", new BoolGetter() {
                public boolean get() { return aim.isWeaponOnly(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setWeaponOnly(v); }
            }));
            list.add(new ToggleControl("Target Mobs", new BoolGetter() {
                public boolean get() { return aim.isTargetMobs(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setTargetMobs(v); }
            }));
            list.add(new ToggleControl("Target Players", new BoolGetter() {
                public boolean get() { return aim.isTargetPlayers(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setTargetPlayers(v); }
            }));
            list.add(new ToggleControl("Ignore Invisibles", new BoolGetter() {
                public boolean get() { return aim.isIgnoreInvisibles(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setIgnoreInvisibles(v); }
            }));
            list.add(new ToggleControl("Line of Sight", new BoolGetter() {
                public boolean get() { return aim.isCheckLineOfSight(); }
            }, new BoolSetter() {
                public void set(boolean v) { aim.setCheckLineOfSight(v); }
            }));
        } else if (module instanceof ReachModule) {
            final ReachModule reach = (ReachModule) module;
            list.add(new SliderControl("Reach Distance", ReachModule.MIN_REACH_DISTANCE, ReachModule.MAX_REACH_DISTANCE, false, new FloatGetter() {
                public float get() { return reach.getReachDistance(); }
            }, new FloatSetter() {
                public void set(float v) { reach.setReachDistance(v); }
            }));
        } else if (module instanceof BlockHit17Module) {
            final BlockHit17Module bh = (BlockHit17Module) module;
            list.add(new ToggleControl("1.7 Swing Visual", new BoolGetter() {
                public boolean get() { return bh.isVisual17(); }
            }, new BoolSetter() {
                public void set(boolean v) { bh.setVisual17(v); }
            }));
        }
        return list;
    }

    private void updateSliderFromMouse(int mouseX) {
        if (activeSlider == null || activeSliderW <= 0) return;
        float ratio = (float) (mouseX - activeSliderX) / (float) activeSliderW;
        ratio = Math.max(0f, Math.min(1f, ratio));
        float newValue = activeSlider.min + ratio * (activeSlider.max - activeSlider.min);
        activeSlider.setter.set(newValue);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        int startX = (this.width - TOTAL_WIDTH) / 2;
        int startY = (this.height - PANEL_HEIGHT) / 2;
        int rightX = startX + LEFT_WIDTH + GAP;

        // النقر على قائمة الموديولات
        List<HelperModule> modules = CreativeHelperForgeMod.getModuleManager().getModules();
        int rowY = startY + HEADER_HEIGHT + 6;
        for (HelperModule module : modules) {
            if (mouseX >= startX + 6 && mouseX <= startX + LEFT_WIDTH - 6
                    && mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT - 4) {
                bindingKey = false;
                if (mouseButton == 0) {
                    module.toggle(this.mc);
                    selectedModule = module;
                    CreativeHelperForgeMod.saveConfigQuietly();
                } else if (mouseButton == 1) {
                    selectedModule = module;
                }
                return;
            }
            rowY += ROW_HEIGHT;
        }

        // النقر على إعدادات الموديول المحدد
        if (mouseButton == 0) {
            List<Object> controls = buildControlsFor(selectedModule);
            int ctrlY = startY + HEADER_HEIGHT + 6;
            int ctrlX = rightX + 8;
            int ctrlW = RIGHT_WIDTH - 16;
            for (Object obj : controls) {
                if (mouseX >= ctrlX && mouseX <= ctrlX + ctrlW
                        && mouseY >= ctrlY && mouseY <= ctrlY + SETTING_HEIGHT - 4) {
                    if (obj instanceof SliderControl) {
                        activeSlider = (SliderControl) obj;
                        activeSliderX = ctrlX;
                        activeSliderW = ctrlW;
                        updateSliderFromMouse(mouseX);
                        CreativeHelperForgeMod.saveConfigQuietly();
                        return;
                    } else if (obj instanceof ToggleControl) {
                        bindingKey = false;
                        ToggleControl t = (ToggleControl) obj;
                        t.setter.set(!t.getter.get());
                        CreativeHelperForgeMod.saveConfigQuietly();
                        return;
                    } else if (obj instanceof KeybindControl) {
                        bindingKey = !bindingKey;
                        return;
                    }
                }
                ctrlY += SETTING_HEIGHT;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (activeSlider != null) {
            activeSlider = null;
            CreativeHelperForgeMod.saveConfigQuietly();
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (bindingKey && selectedModule != null) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_DELETE || keyCode == Keyboard.KEY_BACK) {
                selectedModule.setKeyCode(Keyboard.KEY_NONE);
            } else if (keyCode != Keyboard.KEY_RSHIFT) {
                selectedModule.setKeyCode(keyCode);
            }
            bindingKey = false;
            CreativeHelperForgeMod.saveConfigQuietly();
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RSHIFT) {
            this.mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void drawCentered(net.minecraft.client.gui.FontRenderer fr, String text, float cx, float y, int color) {
        fr.drawStringWithShadow(text, cx - fr.getStringWidth(text) / 2f, y, color);
    }
}
