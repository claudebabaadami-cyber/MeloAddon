package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Configurable Keystrokes HUD with independent key binds, colors, chroma and opacity. */
public final class KeystrokesHud {
    private final Minecraft mc = Minecraft.getMinecraft();
    private static final int KEY_COUNT = 5;
    private static final int COLOR_COUNT = 5; // background, pressed, text, border, glow
    private final int[] keyCodes = {Keyboard.KEY_W, Keyboard.KEY_A, Keyboard.KEY_S, Keyboard.KEY_D, Keyboard.KEY_SPACE};
    private final String[] labels = {"W", "A", "S", "D", "SPACE"};
    private final boolean[] previous = new boolean[KEY_COUNT];
    private final boolean[] visible = {true, true, true, true, true};
    private final int[] keyPresses = new int[KEY_COUNT];
    private final int[] keyKps = new int[KEY_COUNT];
    private final int[] colors = {0x99000000, 0xCC35B8FF, 0xFFFFFFFF, 0xFF55CCFF, 0x6655CCFF};
    private final boolean[] chroma = new boolean[COLOR_COUNT];
    private final int[] keyOffsetX = new int[KEY_COUNT];
    private final int[] keyOffsetY = new int[KEY_COUNT];
    private final int[] keyWidths = {20, 20, 20, 20, 64};
    private final int[] keyHeights = {20, 20, 20, 20, 20};
    private int leftClicks, rightClicks, tick, lmbCps, rmbCps;
    private boolean prevL, prevR, prevEditKey, prevSettingsKey, prevMiddle, prevEditorLeft;
    private boolean editMode, dragging, showCps = true, showKps = true;
    private boolean showText = true, showBorder = true, showGlow = true, showBackground = true;
    private int scale = 1, preset = 2, waitingForKey = -1, selected = -1, dragOffsetX, dragOffsetY;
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
        boolean settingsKey = Keyboard.isKeyDown(Keyboard.KEY_F7);
        if (settingsKey && !prevSettingsKey && mc.currentScreen == null)
            mc.displayGuiScreen(new KeystrokesSettingsScreen(this));
        prevSettingsKey = settingsKey;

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
            for (int i = 0; i < KEY_COUNT; i++) { keyKps[i] = keyPresses[i]; keyPresses[i] = 0; }
            tick = 0;
        }
    }

    private void handleEditorMouse() {
        ScaledResolution sr = new ScaledResolution(mc);
        int mx = Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
        int my = sr.getScaledHeight() - Mouse.getY() * sr.getScaledHeight() / mc.displayHeight - 1;
        boolean left = Mouse.isButtonDown(0), middle = Mouse.isButtonDown(2);
        if (middle && !prevMiddle) {
            int hit = hitKey(mx, my);
            if (hit >= 0) { visible[hit] = !visible[hit]; saveSettings(); }
        }
        prevMiddle = middle;
        if (left && !prevEditorLeft) {
            selected = hitKey(mx, my);
            if (selected >= 0) {
                int[] baseX = {22, 0, 22, 44, 0}, baseY = {0, 22, 22, 22, 44};
                dragging = true;
                dragOffsetX = mx - (hudX + baseX[selected] * scale + keyOffsetX[selected]);
                dragOffsetY = my - (hudY + baseY[selected] * scale + keyOffsetY[selected]);
            }
        }
        if (left && dragging && selected >= 0) {
            int[] baseX = {22, 0, 22, 44, 0}, baseY = {0, 22, 22, 22, 44};
            keyOffsetX[selected] = mx - dragOffsetX - hudX - baseX[selected] * scale;
            keyOffsetY[selected] = my - dragOffsetY - hudY - baseY[selected] * scale;
        }
        if (!left && dragging) { dragging = false; saveSettings(); }
        prevEditorLeft = left;
    }

    private int hitKey(int mx, int my) {
        int[] baseX = {22, 0, 22, 44, 0}, baseY = {0, 22, 22, 22, 44};
        for (int i = 0; i < KEY_COUNT; i++) {
            int x = hudX + baseX[i] * scale + keyOffsetX[i];
            int y = hudY + baseY[i] * scale + keyOffsetY[i];
            int w = keyWidths[i] * scale, h = keyHeights[i] * scale;
            if (visible[i] && mx >= x && mx <= x + w && my >= y && my <= y + h) return i;
        }
        return -1;
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.world == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        if (hudX < 0) hudX = sr.getScaledWidth() / 2 - 46;
        if (hudY < 0) hudY = sr.getScaledHeight() - 92;
        int x = hudX, y = hudY;
        int[] baseX = {22, 0, 22, 44, 0}, baseY = {0, 22, 22, 22, 44};
        for (int i = 0; i < KEY_COUNT; i++)
            drawKey(x + baseX[i] * scale + keyOffsetX[i], y + baseY[i] * scale + keyOffsetY[i],
                keyWidths[i], keyHeights[i], i);
        if (showCps) {
            int c = renderColor(2);
            mc.fontRenderer.drawStringWithShadow("LMB " + lmbCps + " CPS", x - 34 * scale, y - 13 * scale, c);
            mc.fontRenderer.drawStringWithShadow("RMB " + rmbCps + " CPS", x + 35 * scale, y - 13 * scale, c);
        }
        if (editMode) mc.fontRenderer.drawStringWithShadow("HUD EDIT: drag / middle-click hide / F6 exit",
            x - 35, y + 68 * scale, 0xFF55FFFF);
    }

    private void drawKey(int x, int y, int w, int h, int index) {
        if (!visible[index]) return;
        boolean down = Keyboard.isKeyDown(keyCodes[index]);
        int actualW = w * scale, actualH = h * scale;
        int bg = down ? renderColor(1) : renderColor(0);
        if (showGlow) Gui.drawRect(x - 2, y - 2, x + actualW + 2, y + actualH + 2, renderColor(4));
        if (showBackground) Gui.drawRect(x, y, x + actualW, y + actualH, bg);
        if (showBorder) {
            int border = renderColor(3);
            Gui.drawRect(x, y, x + actualW, y + scale, border);
            Gui.drawRect(x, y + actualH - scale, x + actualW, y + actualH, border);
            Gui.drawRect(x, y, x + scale, y + actualH, border);
            Gui.drawRect(x + actualW - scale, y, x + actualW, y + actualH, border);
        }
        if (showText) mc.fontRenderer.drawStringWithShadow(labels[index],
            x + (actualW - mc.fontRenderer.getStringWidth(labels[index])) / 2,
            y + (actualH - mc.fontRenderer.FONT_HEIGHT) / 2, renderColor(2));
        if (showKps) {
            String rate = keyKps[index] + " KPS";
            mc.fontRenderer.drawStringWithShadow(rate,
                x + (actualW - mc.fontRenderer.getStringWidth(rate)) / 2, y - 9 * scale, renderColor(2));
        }
    }

    private int renderColor(int index) {
        int color = colors[index];
        if (chroma[index]) {
            int alpha = color & 0xFF000000;
            int rgb = Color.HSBtoRGB((System.currentTimeMillis() % 5000L) / 5000.0F + index * 0.16F, 0.85F, 1.0F);
            return alpha | (rgb & 0x00FFFFFF);
        }
        return color;
    }

    public String getKeyName(int index) { return labels[index]; }
    public boolean isVisible(int index) { return visible[index]; }
    public int getKeyWidth(int index) { return keyWidths[index]; }
    public int getKeyHeight(int index) { return keyHeights[index]; }
    public void adjustKeyWidth(int index, int delta) { keyWidths[index] = Math.max(12, Math.min(100, keyWidths[index] + delta)); saveSettings(); }
    public void adjustKeyHeight(int index, int delta) { keyHeights[index] = Math.max(12, Math.min(48, keyHeights[index] + delta)); saveSettings(); }
    public void toggleVisible(int index) { visible[index] = !visible[index]; saveSettings(); }
    public void beginRebind(int index) { waitingForKey = index; }
    public boolean isWaitingForKey(int index) { return waitingForKey == index; }
    public void setReboundKey(int key) {
        if (waitingForKey < 0) return;
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_NONE || key == Keyboard.KEY_F6 || key == Keyboard.KEY_F7) {
            waitingForKey = -1; return;
        }
        for (int i = 0; i < KEY_COUNT; i++) if (i != waitingForKey && keyCodes[i] == key) {
            int old = keyCodes[waitingForKey]; keyCodes[waitingForKey] = key; keyCodes[i] = old;
            labels[waitingForKey] = Keyboard.getKeyName(key).toUpperCase();
            labels[i] = Keyboard.getKeyName(old).toUpperCase();
            waitingForKey = -1; saveSettings(); return;
        }
        keyCodes[waitingForKey] = key;
        labels[waitingForKey] = Keyboard.getKeyName(key).toUpperCase();
        waitingForKey = -1; saveSettings();
    }
    public void toggleCps() { showCps = !showCps; saveSettings(); }
    public void toggleKps() { showKps = !showKps; saveSettings(); }
    public void toggleText() { showText = !showText; saveSettings(); }
    public void toggleBorder() { showBorder = !showBorder; saveSettings(); }
    public void toggleGlow() { showGlow = !showGlow; saveSettings(); }
    public void toggleBackground() { showBackground = !showBackground; saveSettings(); }
    public boolean isTextVisible() { return showText; }
    public boolean isBorderVisible() { return showBorder; }
    public boolean isGlowVisible() { return showGlow; }
    public boolean isBackgroundVisible() { return showBackground; }
    public boolean isKpsVisible() { return showKps; }
    public boolean isCpsVisible() { return showCps; }
    public void cycleScale() { scale = scale == 1 ? 2 : 1; saveSettings(); }
    public String getPresetName() {
        return preset == 0 ? "Kompakt" : (preset == 1 ? "Büyük" : "Klasik PvP");
    }
    public void cyclePreset() {
        preset = (preset + 1) % 3;
        scale = 1;
        for (int i = 0; i < KEY_COUNT; i++) { keyOffsetX[i] = 0; keyOffsetY[i] = 0; }
        if (preset == 0) {
            int[] w = {16, 16, 16, 16, 48};
            for (int i = 0; i < KEY_COUNT; i++) { keyWidths[i] = w[i]; keyHeights[i] = 16; }
        } else if (preset == 1) {
            int[] w = {26, 26, 26, 26, 82};
            for (int i = 0; i < KEY_COUNT; i++) { keyWidths[i] = w[i]; keyHeights[i] = 26; }
        } else {
            int[] w = {20, 20, 20, 20, 64};
            for (int i = 0; i < KEY_COUNT; i++) { keyWidths[i] = w[i]; keyHeights[i] = 20; }
        }
        saveSettings();
    }
    public void setColorHex(int index, String hex) {
        if (index < 0 || index >= COLOR_COUNT || hex == null) return;
        String value = hex.trim().replace("#", "");
        try {
            long parsed = Long.parseLong(value, 16);
            if (value.length() == 6) parsed |= 0xFF000000L;
            if (value.length() != 6 && value.length() != 8) return;
            colors[index] = (int) parsed; saveSettings();
        } catch (NumberFormatException ignored) { }
    }
    public String getColorHex(int index) { return String.format("%08X", colors[index]); }
    public boolean isChroma(int index) { return chroma[index]; }
    public void toggleChroma(int index) { if (index >= 0 && index < COLOR_COUNT) { chroma[index] = !chroma[index]; saveSettings(); } }

    private File settingsFile() { return new File(mc.mcDataDir, "config/meloclient-keystrokes.properties"); }
    private void loadSettings() {
        try {
            Properties p = new Properties(); File f = settingsFile();
            if (!f.isFile()) return;
            try (FileInputStream in = new FileInputStream(f)) { p.load(in); }
            hudX = Integer.parseInt(p.getProperty("x", "-1"));
            hudY = Integer.parseInt(p.getProperty("y", "-1"));
            for (int i = 0; i < KEY_COUNT; i++) {
                visible[i] = Boolean.parseBoolean(p.getProperty("visible" + i, "true"));
                keyCodes[i] = Integer.parseInt(p.getProperty("key" + i, String.valueOf(keyCodes[i])));
                labels[i] = Keyboard.getKeyName(keyCodes[i]).toUpperCase();
                keyOffsetX[i] = Integer.parseInt(p.getProperty("offsetX" + i, "0"));
                keyOffsetY[i] = Integer.parseInt(p.getProperty("offsetY" + i, "0"));
                keyWidths[i] = Math.max(12, Math.min(100, Integer.parseInt(p.getProperty("width" + i, String.valueOf(keyWidths[i])))));
                keyHeights[i] = Math.max(12, Math.min(48, Integer.parseInt(p.getProperty("height" + i, String.valueOf(keyHeights[i])))));
            }
            showCps = Boolean.parseBoolean(p.getProperty("showCps", "true"));
            showKps = Boolean.parseBoolean(p.getProperty("showKps", "true"));
            showText = Boolean.parseBoolean(p.getProperty("showText", "true"));
            showBorder = Boolean.parseBoolean(p.getProperty("showBorder", "true"));
            showGlow = Boolean.parseBoolean(p.getProperty("showGlow", "true"));
            showBackground = Boolean.parseBoolean(p.getProperty("showBackground", "true"));
            scale = Math.max(1, Math.min(2, Integer.parseInt(p.getProperty("scale", "1"))));
            preset = Math.max(0, Math.min(2, Integer.parseInt(p.getProperty("preset", "2"))));
            for (int i = 0; i < COLOR_COUNT; i++) {
                colors[i] = (int) Long.parseLong(p.getProperty("color" + i, String.format("%08X", colors[i])), 16);
                chroma[i] = Boolean.parseBoolean(p.getProperty("chroma" + i, "false"));
            }
        } catch (Exception ignored) { hudX = hudY = -1; }
    }
    private void saveSettings() {
        try {
            File f = settingsFile(); File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            Properties p = new Properties();
            p.setProperty("x", String.valueOf(hudX)); p.setProperty("y", String.valueOf(hudY));
            for (int i = 0; i < KEY_COUNT; i++) {
                p.setProperty("visible" + i, String.valueOf(visible[i]));
                p.setProperty("key" + i, String.valueOf(keyCodes[i]));
                p.setProperty("offsetX" + i, String.valueOf(keyOffsetX[i]));
                p.setProperty("offsetY" + i, String.valueOf(keyOffsetY[i]));
                p.setProperty("width" + i, String.valueOf(keyWidths[i]));
                p.setProperty("height" + i, String.valueOf(keyHeights[i]));
            }
            p.setProperty("showCps", String.valueOf(showCps)); p.setProperty("showKps", String.valueOf(showKps));
            p.setProperty("showText", String.valueOf(showText)); p.setProperty("showBorder", String.valueOf(showBorder));
            p.setProperty("showGlow", String.valueOf(showGlow)); p.setProperty("showBackground", String.valueOf(showBackground));
            p.setProperty("scale", String.valueOf(scale));
            p.setProperty("preset", String.valueOf(preset));
            for (int i = 0; i < COLOR_COUNT; i++) {
                p.setProperty("color" + i, String.format("%08X", colors[i]));
                p.setProperty("chroma" + i, String.valueOf(chroma[i]));
            }
            try (FileOutputStream out = new FileOutputStream(f)) { p.store(out, "MeloClient Keystrokes HUD"); }
        } catch (Exception ignored) { }
    }
}
