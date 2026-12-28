package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

public final class ClientKeyHandler {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding goldenApple = new KeyBinding("key.meloclient.gapple", Keyboard.KEY_G, "key.categories.meloclient");
    private final KeyBinding enderPearl = new KeyBinding("key.meloclient.pearl", Keyboard.KEY_V, "key.categories.meloclient");
    private final KeyBinding sword = new KeyBinding("key.meloclient.sword", Keyboard.KEY_B, "key.categories.meloclient");

    public ClientKeyHandler() {
        ClientRegistry.registerKeyBinding(goldenApple);
        ClientRegistry.registerKeyBinding(enderPearl);
        ClientRegistry.registerKeyBinding(sword);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (goldenApple.isPressed()) selectItem(Items.GOLDEN_APPLE, "Altın elma");
        if (enderPearl.isPressed()) selectItem(Items.ENDER_PEARL, "Ender incisi");
        if (sword.isPressed()) selectAnySword();
    }

    private void selectItem(net.minecraft.item.Item item, String label) {
        int slot = find(item);
        if (slot < 0) {
            mc.player.sendMessage(new TextComponentString("[MeloClient] " + label + " envanterde yok."));
            return;
        }
        selectSlot(slot);
    }

    private int find(net.minecraft.item.Item item) {
        for (int i = 0; i < mc.player.inventory.mainInventory.size(); i++) {
            ItemStack stack = mc.player.inventory.mainInventory.get(i);
            if (!stack.isEmpty() && stack.getItem() == item) return i;
        }
        return -1;
    }

    private void selectAnySword() {
        for (int i = 0; i < mc.player.inventory.mainInventory.size(); i++) {
            ItemStack stack = mc.player.inventory.mainInventory.get(i);
            if (!stack.isEmpty() && stack.getItem() instanceof net.minecraft.item.ItemSword) {
                selectSlot(i);
                return;
            }
        }
        mc.player.sendMessage(new TextComponentString("[MeloClient] Kılıç envanterde yok."));
    }

    private void selectSlot(int inventorySlot) {
        if (inventorySlot < 9) {
            mc.player.inventory.currentItem = inventorySlot;
        } else {
            // Move the found stack to hotbar slot 8 via the normal inventory swap action.
            mc.playerController.windowClick(0, inventorySlot, 8, net.minecraft.inventory.ClickType.SWAP, mc.player);
            mc.player.inventory.currentItem = 8;
        }
        mc.playerController.updateController();
    }
}
