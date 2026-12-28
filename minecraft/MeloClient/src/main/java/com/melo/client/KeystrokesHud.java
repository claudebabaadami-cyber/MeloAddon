package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Keystrokes HUD: per-key KPS, LMB/RMB CPS, draggable layout and visibility settings. */
public final class KeystrokesHud {
    private final Minecraft mc = Minecraft.getMinecraft();
    private static final int KEY_COUNT = 5;
    private final int[] keyCodes = {Keyboard.KEY_W, Keyboard.KEY_A, Keyboard.KEY_S,
        Keyboard.KEY_D, Keyboard.KEY_SPACE};
    private final String[] labels = {"W", "A", "S", "D", "SPACE"};
    private final boolean[] previous = new boolean[KEY_COUNT];
    private final boolean[] visible = {true, true, true, true, true};
    private final int[] keyPresses = new int[KEY_COUNT];
    private final int[] keyKps = new int[KEY_COUNT];
    private int leftClicks, rightClicks, tick, lmbCps, rmbCps;
    private boolean prevL, prevR, prevEditKey, prevMiddle;
    private boolean editMode, dragging;
    private int selected = -1, dragOffsetX, dragOffsetY;
    private int hudX = -1, hudY = -1;

    public KeystrokesHud() { loadSettings(); }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.player == null || mc.world == null) {
            prevL = prevR = false;
            for (int i = 0; i < KEY_COUNT; i++) previous[i] = false;
            return;
        }
        boolean editKey = Keyboard.isKeyDown(Keyboard.KEY_F6);
        if (editKey && !prevEditKey) {
            editMode = !editMode;
            if (!editMode) { dragging = false; saveSettings(); }
        }
        prevEditKey = editKey;

        if (editMode) handleEditorMouse();

        boolean l = Mouse.isButtonDown(0), r = Mouse.isButtonDown(1);
        if (!editMode) {
            if (l && !prevL) leftClicks++;
            if (r && !prevR) rightClicks++;
        }
        prevL = l; prevR = r;
        for (int i = 0; i < KEY_COUNT; i++) {
            boolean down = Keyboard.isKeyDown(keyCodes[i]);
            if (down && !previous[i]) keyPresses[i]++;
            previous[i] = down;
        }
        if (++tick >= 20) {
            lmbCps = leftClicks; rmbCps = rightClicks;
            leftClicks = rightClicks = 0;
            for (int i = 0; i < KEY_COUNT; i++) {
                keyKps[i] = keyPresses[i];
                keyPresses[i] = 0;
            }
            tick = 0;
        }
    }

    private void handleEditorMouse() {
        ScaledResolution sr = new ScaledResolution(mc);
        int mx = Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
        int my = sr.getScaledHeight() - Mouse.getY() * sr.getScaledHeight() / mc.displayHeight - 1;
        boolean left = Mouse.isButtonDown(0);
        boolean middle = Mouse.isButtonDown(2);
        if (middle && !prevMiddle) {
            int hit = hitKey(mx, my);
            if (hit >= 0) { visible[hit] = !visible[hit]; saveSettings(); }
        }
        prevMiddle = middle;
        if (left && !prevL) {
            selected = hitKey(mx, my);
            if (selected >= 0) {
                dragging = true;
                dragOffsetX = mx - hudX;
                dragOffsetY = my - hudY;
            }
        }
        if (left && dragging) {
            hudX = mx - dragOffsetX;
            hudY = my - dragOffsetY;
        }
        if (!left && dragging) { dragging = false; saveSettings(); }
    }

    private int hitKey(int mx, int my) {
        int[] xs = {hudX + 22, hudX, hudX + 22, hudX + 44, hudX};
        int[] ys = {hudY, hudY + 22, hudY + 22, hudY + 22, hudY + 44};
        int[] widths = {20, 20, 20, 20, 64};
        for (int i = 0; i < KEY_COUNT; i++)
            if (visible[i] && mx >= xs[i] && mx <= xs[i] + widths[i]
                    && my >= ys[i] && my <= ys[i] + 20) return i;
        return -1;
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.world == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        if (hudX < 0) hudX = sr.getScaledWidth() / 2 - 46;
        if (hudY < 0) hudY = sr.getScaledHeight() - 92;
        int x = hudX, y = hudY;
        drawKey(x + 22, y, 20, 0);
        drawKey(x, y + 22, 20, 1);
        drawKey(x + 22, y + 22, 20, 2);
        drawKey(x + 44, y + 22, 20, 3);
        drawKey(x, y + 44, 64, 4);
        mc.fontRenderer.drawStringWithShadow("LMB " + lmbCps + " CPS", x - 34, y - 13, 0xFFFFFFFF);
        mc.fontRenderer.drawStringWithShadow("RMB " + rmbCps + " CPS", x + 35, y - 13, 0xFFFFFFFF);
        if (editMode) mc.fontRenderer.drawStringWithShadow("HUD EDIT: drag=move, middle-click=show/hide, F6=save/exit",
                x - 35, y + 68, 0xFF55FFFF);
    }

    private void drawKey(int x, int y, int w, int index) {
        if (!visible[index]) return;
        boolean down = Keyboard.isKeyDown(keyCodes[index]);
        Gui.drawRect(x, y, x + w, y + 20, down ? 0xCC35B8FF : 0x99000000);
        Gui.drawRect(x, y, x + w, y + 1, 0xFF55CCFF);
        if (editMode && selected == index) Gui.drawRect(x, y + 19, x + w, y + 20, 0xFFFFFF55);
        String label = labels[index];
        mc.fontRenderer.drawStringWithShadow(label,
            x + (w - mc.fontRenderer.getStringWidth(label)) / 2, y + 6, 0xFFFFFFFF);
        String rate = keyKps[index] + " KPS";
        mc.fontRenderer.drawStringWithShadow(rate,
            x + (w - mc.fontRenderer.getStringWidth(rate)) / 2, y - 9, 0xFFFFFF88);
    }

    private File settingsFile() { return new File(mc.mcDataDir, "config/meloclient-keystrokes.properties"); }
    private void loadSettings() {
        try {
            Properties p = new Properties(); File f = settingsFile();
            if (!f.isFile()) return;
            FileInputStream in = new FileInputStream(f); p.load(in); in.close();
            hudX = Integer.parseInt(p.getProperty("x", "-1"));
            hudY = Integer.parseInt(p.getProperty("y", "-1"));
            for (int i = 0; i < KEY_COUNT; i++) visible[i] = Boolean.parseBoolean(p.getProperty("visible" + i, "true"));
        } catch (Exception ignored) { hudX = hudY = -1; }
    }
    private void saveSettings() {
        try {
            File f = settingsFile(); File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            Properties p = new Properties(); p.setProperty("x", String.valueOf(hudX)); p.setProperty("y", String.valueOf(hudY));
            for (int i = 0; i < KEY_COUNT; i++) p.setProperty("visible" + i, String.valueOf(visible[i]));
            FileOutputStream out = new FileOutputStream(f); p.store(out, "MeloClient Keystrokes HUD"); out.close();
        } catch (Exception ignored) { }
    }
}
