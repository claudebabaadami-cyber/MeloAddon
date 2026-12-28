package com.melo.superheroes.client;

import com.melo.superheroes.network.AbilityRequest;
import com.melo.superheroes.network.SuperheroNetwork;
import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public final class HeroClient {
    public static final KeyBinding CYCLE_HERO = new KeyBinding("key.melosuperheroes.cycle", Keyboard.KEY_H, "key.categories.melosuperheroes");
    public static final KeyBinding ACTIVATE_ABILITY = new KeyBinding("key.melosuperheroes.ability", Keyboard.KEY_G, "key.categories.melosuperheroes");

    private final Minecraft mc = Minecraft.getMinecraft();
    private int selectedHero = 0;
    private int abilityCooldown = 0;

    public static int getSelectedHero() { return INSTANCE.selectedHero; }
    private static final HeroClient INSTANCE = new HeroClient(true);
    private HeroClient(boolean internal) {}

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (abilityCooldown > 0) abilityCooldown--;
        while (CYCLE_HERO.isPressed()) {
            selectedHero = HeroRoster.normalize(selectedHero + 1);
            if (mc.player != null) mc.player.sendMessage(new net.minecraft.util.text.TextComponentString("§bMelo Superheroes: §f" + HeroRoster.getName(selectedHero)));
        }
        while (ACTIVATE_ABILITY.isPressed()) {
            if (mc.player == null || mc.world == null || abilityCooldown > 0) continue;
            SuperheroNetwork.CHANNEL.sendToServer(new AbilityRequest(selectedHero, 1));
            abilityCooldown = 100;
            for (int i = 0; i < 18; i++) {
                double angle = i * Math.PI / 9.0;
                mc.world.spawnParticle(EnumParticleTypes.SPELL_MOB, mc.player.posX + Math.cos(angle) * 0.8,
                    mc.player.posY + 0.8, mc.player.posZ + Math.sin(angle) * 0.8,
                    0.2, 0.6, 1.0);
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null) return;
        int x = 8;
        int y = 8;
        String title = "Melo Superheroes";
        String hero = "Hero: " + HeroRoster.getName(selectedHero);
        String keys = "H: Next hero  |  G: Mobility/defense ability";
        Gui.drawRect(x - 3, y - 3, x + 176, y + 38, 0x99091422);
        mc.fontRenderer.drawStringWithShadow(title, x, y, 0xFF55D9FF);
        mc.fontRenderer.drawStringWithShadow(hero, x, y + 12, 0xFFFFFFFF);
        mc.fontRenderer.drawStringWithShadow(keys, x, y + 24, 0xFFCCCCCC);
    }
}
