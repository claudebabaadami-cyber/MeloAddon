package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Compact keystrokes HUD with per-key KPS and separate click CPS counters. */
public final class KeystrokesHud {
    private final Minecraft mc = Minecraft.getMinecraft();
    private static final int KEY_COUNT = 5;
    private final int[] keyCodes = {Keyboard.KEY_W, Keyboard.KEY_A, Keyboard.KEY_S,
        Keyboard.KEY_D, Keyboard.KEY_SPACE};
    private final String[] labels = {"W", "A", "S", "D", "SPACE"};
    private final boolean[] previous = new boolean[KEY_COUNT];
    private final int[] keyPresses = new int[KEY_COUNT];
    private final int[] keyKps = new int[KEY_COUNT];
    private int leftClicks, rightClicks, tick;
    private int lmbCps, rmbCps;
    private boolean prevL, prevR;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.player == null || mc.world == null) {
            prevL = prevR = false;
            for (int i = 0; i < KEY_COUNT; i++) previous[i] = false;
            return;
        }
        boolean l = Mouse.isButtonDown(0), r = Mouse.isButtonDown(1);
        if (l && !prevL) leftClicks++;
        if (r && !prevR) rightClicks++;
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

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.world == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        int x = sr.getScaledWidth() / 2 - 46;
        int y = sr.getScaledHeight() - 92;
        drawKey(x + 22, y, 20, 0);
        drawKey(x, y + 22, 20, 1);
        drawKey(x + 22, y + 22, 20, 2);
        drawKey(x + 44, y + 22, 20, 3);
        drawKey(x, y + 44, 64, 4);
        int color = 0xFFFFFFFF;
        mc.fontRenderer.drawStringWithShadow("LMB " + lmbCps + " CPS", x - 34, y - 13, color);
        mc.fontRenderer.drawStringWithShadow("RMB " + rmbCps + " CPS", x + 35, y - 13, color);
    }

    private void drawKey(int x, int y, int w, int index) {
        boolean down = Keyboard.isKeyDown(keyCodes[index]);
        Gui.drawRect(x, y, x + w, y + 20, down ? 0xCC35B8FF : 0x99000000);
        Gui.drawRect(x, y, x + w, y + 1, 0xFF55CCFF);
        String label = labels[index];
        int tx = x + (w - mc.fontRenderer.getStringWidth(label)) / 2;
        mc.fontRenderer.drawStringWithShadow(label, tx, y + 6, 0xFFFFFFFF);
        String rate = keyKps[index] + " KPS";
        mc.fontRenderer.drawStringWithShadow(rate,
            x + (w - mc.fontRenderer.getStringWidth(rate)) / 2, y - 9, 0xFFFFFF88);
    }
}
