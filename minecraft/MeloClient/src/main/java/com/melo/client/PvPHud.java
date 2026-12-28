package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class PvPHud {
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.world == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        FontRenderer font = mc.fontRenderer;
        int x = 7, y = 7;
        drawLine(font, x, y, "MeloClient | PvP", 0xFF55FFFF); y += 11;
        drawLine(font, x, y, "FPS: " + Minecraft.getDebugFPS(), 0xFFFFFFFF); y += 11;
        int ping = -1;
        NetworkPlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUniqueID());
        if (info != null) ping = info.getResponseTime();
        drawLine(font, x, y, "Ping: " + (ping < 0 ? "--" : ping + " ms"), 0xFFFFFFFF); y += 11;
        drawLine(font, x, y, String.format("Can: %.1f/%.1f  Zırh: %d", mc.player.getHealth(), mc.player.getMaxHealth(), mc.player.getTotalArmorValue()), 0xFFFF7777);

        // Compact armor durability strip above the hotbar.
        int center = sr.getScaledWidth() / 2;
        int armorY = sr.getScaledHeight() - 58;
        int slotX = center - 40;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = mc.player.inventory.armorInventory.get(i);
            int drawX = slotX + i * 20;
            if (!stack.isEmpty()) {
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, drawX, armorY);
                if (stack.isItemStack damageable) {
                    int remaining = stack.getMaxDamage() - stack.getItemDamage();
                    String text = String.valueOf(Math.max(0, remaining));
                    font.drawStringWithShadow(text, drawX + 2, armorY + 16, 0xFFFFFF55);
                }
            }
        }
    }

    private void drawLine(FontRenderer font, int x, int y, String text, int color) {
        Gui.drawRect(x - 2, y - 1, x + font.getStringWidth(text) + 3, y + 10, 0x66000000);
        font.drawStringWithShadow(text, x, y, color);
    }
}
