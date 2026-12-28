package com.melo.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import java.io.IOException;

/** In-game Keystrokes configuration: rebind keys and tune HUD visibility and style. */
public final class KeystrokesSettingsScreen extends GuiScreen {
    private final KeystrokesHud hud;
    public KeystrokesSettingsScreen(KeystrokesHud hud) { this.hud = hud; }

    @Override public void initGui() {
        buttonList.clear();
        int left = width / 2 - 150;
        String[] names = {"W", "A", "S", "D", "SPACE"};
        for (int i = 0; i < 5; i++) {
            buttonList.add(new GuiButton(i, left, 48 + i * 27, 180, 20, "Rebind " + names[i] + ": " + hud.getKeyName(i)));
            buttonList.add(new GuiButton(10 + i, left + 186, 48 + i * 27, 90, 20, "Visible: " + (hud.isVisible(i) ? "ON" : "OFF")));
        }
        buttonList.add(new GuiButton(20, left, 190, 135, 20, "HUD scale"));
        buttonList.add(new GuiButton(21, left + 140, 190, 135, 20, "Color theme"));
        buttonList.add(new GuiButton(22, left, 216, 135, 20, "Toggle KPS"));
        buttonList.add(new GuiButton(23, left + 140, 216, 135, 20, "Toggle CPS"));
        buttonList.add(new GuiButton(24, left, 248, 275, 20, "Done"));
    }

    @Override protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id >= 0 && button.id < 5) { hud.beginRebind(button.id); button.displayString = "Press a key..."; }
        else if (button.id >= 10 && button.id < 15) { hud.toggleVisible(button.id - 10); button.displayString = "Visible: " + (hud.isVisible(button.id - 10) ? "ON" : "OFF"); }
        else if (button.id == 20) hud.cycleScale();
        else if (button.id == 21) hud.cyclePalette();
        else if (button.id == 22) hud.toggleKps();
        else if (button.id == 23) hud.toggleCps();
        else if (button.id == 24) mc.displayGuiScreen(null);
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        for (int i = 0; i < 5; i++) if (hud.isWaitingForKey(i)) { hud.setReboundKey(keyCode); initGui(); return; }
        if (keyCode == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(null); else super.keyTyped(typedChar, keyCode);
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "MeloClient - Keystrokes Settings", width / 2, 20, 0xFFFFFF);
        drawCenteredString(fontRenderer, "F7 opens this screen | F6 toggles HUD editor", width / 2, 34, 0xA0DFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}