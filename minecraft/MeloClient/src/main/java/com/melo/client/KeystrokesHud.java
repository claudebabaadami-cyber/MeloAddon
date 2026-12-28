package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Compact, low-allocation keystrokes and click-rate HUD. */
public final class KeystrokesHud {
    private final Minecraft mc = Minecraft.getMinecraft();
    private int leftClicks, rightClicks, tick;
    private int lmbCps, rmbCps;
    private boolean prevL, prevR;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.player == null || mc.world == null) { prevL = prevR = false; return; }
        boolean l = Mouse.isButtonDown(0), r = Mouse.isButtonDown(1);
        if (l && !prevL) leftClicks++;
        if (r && !prevR) rightClicks++;
        prevL = l; prevR = r;
        if (++tick >= 20) { lmbCps = leftClicks; rmbCps = rightClicks; leftClicks = rightClicks = tick = 0; }
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.world == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        int x = sr.getScaledWidth() / 2 - 46;
        int y = sr.getScaledHeight() - 92;
        drawKey(x + 22, y, 20, "W", Keyboard.KEY_W);
        drawKey(x, y + 22, 20, "A", Keyboard.KEY_A);
        drawKey(x + 22, y + 22, 20, "S", Keyboard.KEY_S);
        drawKey(x + 44, y + 22, 20, "D", Keyboard.KEY_D);
        drawKey(x, y + 44, 64, "SPACE", Keyboard.KEY_SPACE);
        int color = 0xFFFFFFFF;
        mc.fontRenderer.drawStringWithShadow("LMB " + lmbCps + " CPS", x - 34, y - 13, color);
        mc.fontRenderer.drawStringWithShadow("RMB " + rmbCps + " CPS", x + 35, y - 13, color);
    }

    private void drawKey(int x, int y, int w, String label, int key) {
        boolean down = Keyboard.isKeyDown(key);
        Gui.drawRect(x, y, x + w, y + 20, down ? 0xCC35B8FF : 0x99000000);
        Gui.drawRect(x, y, x + w, y + 1, 0xFF55CCFF);
        int tx = x + (w - mc.fontRenderer.getStringWidth(label)) / 2;
        mc.fontRenderer.drawStringWithShadow(label, tx, y + 6, 0xFFFFFFFF);
    }
}
