package com.melo.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import java.io.IOException;

/** Full Keystrokes setup: key mapping, per-key visibility, HUD layers and ARGB/chroma colors. */
public final class KeystrokesSettingsScreen extends GuiScreen {
    private final KeystrokesHud hud;
    private int page;
    private GuiTextField[] colorFields;

    public KeystrokesSettingsScreen(KeystrokesHud hud) { this.hud = hud; }

    @Override public void initGui() {
        buttonList.clear();
        colorFields = null;
        int left = width / 2 - 145;
        buttonList.add(new GuiButton(90, left, 12, 92, 20, "Tuşlar"));
        buttonList.add(new GuiButton(91, left + 96, 12, 92, 20, "Renkler"));
        buttonList.add(new GuiButton(92, left + 192, 12, 93, 20, "Boyut/Konum"));
        if (page == 0) {
            String[] names = {"W", "A", "S", "D", "SPACE"};
            for (int i = 0; i < 5; i++) {
                buttonList.add(new GuiButton(i, left, 42 + i * 25, 180, 20,
                    "Ata " + names[i] + ": " + hud.getKeyName(i)));
                buttonList.add(new GuiButton(10 + i, left + 185, 42 + i * 25, 100, 20,
                    "Görünür: " + (hud.isVisible(i) ? "AÇIK" : "KAPALI")));
            }
            buttonList.add(new GuiButton(20, left, 173, 140, 20, "Metin: " + on(hud.isTextVisible())));
            buttonList.add(new GuiButton(21, left + 145, 173, 140, 20, "Kenarlık: " + on(hud.isBorderVisible())));
            buttonList.add(new GuiButton(22, left, 197, 140, 20, "Parıltı: " + on(hud.isGlowVisible())));
            buttonList.add(new GuiButton(23, left + 145, 197, 140, 20, "Arka plan: " + on(hud.isBackgroundVisible())));
            buttonList.add(new GuiButton(24, left, 221, 140, 20, "KPS: " + on(hud.isKpsVisible())));
            buttonList.add(new GuiButton(25, left + 145, 221, 140, 20, "CPS: " + on(hud.isCpsVisible())));
            buttonList.add(new GuiButton(26, left, 245, 140, 20, "Düzen: " + hud.getPresetName()));
            buttonList.add(new GuiButton(27, left + 145, 245, 140, 20, "HUD düzenle (F6)"));
            buttonList.add(new GuiButton(99, left, 273, 285, 20, "Tamam"));
        } else if (page == 1) {
            String[] names = {"Arka plan", "Basılı", "Metin", "Kenarlık", "Parıltı"};
            colorFields = new GuiTextField[5];
            for (int i = 0; i < 5; i++) {
                int y = 48 + i * 31;
                colorFields[i] = new GuiTextField(100 + i, fontRenderer, left + 105, y, 105, 20);
                colorFields[i].setMaxStringLength(8);
                colorFields[i].setText(hud.getColorHex(i));
                colorFields[i].setFocused(false);
                buttonList.add(new GuiButton(30 + i, left + 215, y, 70, 20,
                    hud.isChroma(i) ? "Chroma AÇIK" : "Chroma KAPALI"));
            }
            buttonList.add(new GuiButton(40, left, 215, 140, 20, "Renkleri uygula"));
            buttonList.add(new GuiButton(41, left + 145, 215, 140, 20, "Geri"));
            buttonList.add(new GuiButton(99, left, 243, 285, 20, "Tamam"));
        } else if (page == 2) {
            String[] names = {"W", "A", "S", "D", "SPACE"};
            for (int i = 0; i < 5; i++) {
                int y = 48 + i * 34;
                drawKeySizeControls(left, y, i, names[i]);
            }
            buttonList.add(new GuiButton(99, left, 235, 285, 20, "Tamam"));
        }
    }

    private void drawKeySizeControls(int left, int y, int index, String name) {
        buttonList.add(new GuiButton(60 + index * 4, left, y, 68, 20, name));
        buttonList.add(new GuiButton(61 + index * 4, left + 72, y, 45, 20, "Genişlik -"));
        buttonList.add(new GuiButton(62 + index * 4, left + 121, y, 45, 20, "Genişlik +"));
        buttonList.add(new GuiButton(63 + index * 4, left + 170, y, 45, 20, "Yükseklik +"));
        buttonList.add(new GuiButton(80 + index, left + 219, y, 66, 20, "Yükseklik -"));
    }

    private void drawColorRowButton(int left, int y, int index, String name) {
        buttonList.add(new GuiButton(50 + index, left, y, 100, 20, name));
    }
    private String on(boolean value) { return value ? "AÇIK" : "KAPALI"; }

    @Override protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 90) { page = 0; initGui(); return; }
        if (button.id == 91) { page = 1; initGui(); return; }
        if (button.id == 92) { page = 2; initGui(); return; }
        if (button.id == 99) { applyColors(); mc.displayGuiScreen(null); return; }
        if (page == 0) {
            if (button.id >= 0 && button.id < 5) {
                hud.beginRebind(button.id); button.displayString = "Yeni tuşa bas...";
            } else if (button.id >= 10 && button.id < 15) {
                int i = button.id - 10; hud.toggleVisible(i);
                button.displayString = "Görünür: " + on(hud.isVisible(i));
            } else if (button.id == 20) { hud.toggleText(); button.displayString = "Metin: " + on(hud.isTextVisible()); }
            else if (button.id == 21) { hud.toggleBorder(); button.displayString = "Kenarlık: " + on(hud.isBorderVisible()); }
            else if (button.id == 22) { hud.toggleGlow(); button.displayString = "Parıltı: " + on(hud.isGlowVisible()); }
            else if (button.id == 23) { hud.toggleBackground(); button.displayString = "Arka plan: " + on(hud.isBackgroundVisible()); }
            else if (button.id == 24) { hud.toggleKps(); button.displayString = "KPS: " + on(hud.isKpsVisible()); }
            else if (button.id == 25) { hud.toggleCps(); button.displayString = "CPS: " + on(hud.isCpsVisible()); }
            else if (button.id == 26) { hud.cyclePreset(); button.displayString = "Düzen: " + hud.getPresetName(); }
            else if (button.id == 27) { mc.displayGuiScreen(null); }
        } else if (page == 1) {
            if (button.id >= 30 && button.id < 35) {
                int i = button.id - 30; hud.toggleChroma(i);
                button.displayString = hud.isChroma(i) ? "Chroma AÇIK" : "Chroma KAPALI";
            } else if (button.id == 40) applyColors();
            else if (button.id == 41) { applyColors(); page = 0; initGui(); }
        } else if (page == 2) {
            for (int i = 0; i < 5; i++) {
                int base = 60 + i * 4;
                if (button.id == base + 1) hud.adjustKeyWidth(i, -2);
                else if (button.id == base + 2) hud.adjustKeyWidth(i, 2);
                else if (button.id == base + 3) hud.adjustKeyHeight(i, 2);
                else if (button.id == 80 + i) hud.adjustKeyHeight(i, -2);
            }
        }
    }

    private void applyColors() {
        if (colorFields == null) return;
        for (int i = 0; i < colorFields.length; i++) hud.setColorHex(i, colorFields[i].getText());
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        for (int i = 0; i < 5; i++) {
            if (hud.isWaitingForKey(i)) {
                hud.setReboundKey(keyCode);
                initGui();
                return;
            }
        }
        if (page == 1 && colorFields != null) {
            for (GuiTextField field : colorFields) field.textboxKeyTyped(typedChar, keyCode);
            if (keyCode == Keyboard.KEY_RETURN) applyColors();
            if (keyCode == Keyboard.KEY_ESCAPE) { mc.displayGuiScreen(null); return; }
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(null);
        else super.keyTyped(typedChar, keyCode);
    }

    @Override protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (page == 1 && colorFields != null)
            for (GuiTextField field : colorFields) field.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "MeloClient - Tuş Göstergesi Ayarları", width / 2, 0, 0xFFFFFF);
        if (page == 1) {
            drawCenteredString(fontRenderer, "ARGB renk kodu: AARRGGBB (örnek: CC35B8FF)", width / 2, 31, 0xA0DFFF);
            if (colorFields != null) {
                String[] names = {"Arka plan", "Basılı", "Metin", "Kenarlık", "Parıltı"};
                for (int i = 0; i < colorFields.length; i++) {
                    drawString(fontRenderer, names[i], width / 2 - 145, 54 + i * 31, 0xFFFFFF);
                    colorFields[i].drawTextBox();
                }
            }
            drawCenteredString(fontRenderer, "Her renk için Chroma ayrı açılabilir.", width / 2, 205, 0xA0DFFF);
        } else if (page == 2) {
            drawCenteredString(fontRenderer, "F6 ile düzenleme moduna gir, her tuş kutusunu ayrı sürükle.", width / 2, 31, 0xA0DFFF);
            String[] names = {"W", "A", "S", "D", "SPACE"};
            for (int i = 0; i < 5; i++) {
                int y = 48 + i * 34;
                drawString(fontRenderer, names[i] + ": " + hud.getKeyWidth(i) + " x " + hud.getKeyHeight(i),
                    width / 2 - 145, y + 23, 0xFFFFFF);
            }
        } else {
            drawCenteredString(fontRenderer, "F7: ayarlar | F6: HUD taşıma | Orta tık: tuşu gizle/göster", width / 2, 29, 0xA0DFFF);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
