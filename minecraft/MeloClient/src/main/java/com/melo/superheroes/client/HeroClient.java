package com.melo.superheroes.client;

import com.melo.superheroes.network.AbilityRequest;
import com.melo.superheroes.network.SuperheroNetwork;
import com.melo.superheroes.roster.HeroRoster;
import com.melo.superheroes.roster.HeroPowerCatalog;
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
    private static int selectedHero = 0;
    private int abilityCooldown = 0;
    private static boolean sentryVoidMode = false;

    public static int getSelectedHero() { return selectedHero; }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (abilityCooldown > 0) abilityCooldown--;
        while (CYCLE_HERO.isPressed()) {
            selectedHero = HeroRoster.normalize(selectedHero + 1);
            if (mc.player != null) mc.player.sendMessage(new net.minecraft.util.text.TextComponentString(
                "§bMelo Superheroes: §f" + HeroRoster.getName(selectedHero)));
        }
        while (ACTIVATE_ABILITY.isPressed()) {
            if (mc.player == null || mc.world == null || abilityCooldown > 0) continue;
            int abilityId;
            if (selectedHero == 5) abilityId = (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) ? 3 : 2;
            else if (selectedHero == 8) { sentryVoidMode = !sentryVoidMode; abilityId = sentryVoidMode ? 2 : 3;
                mc.player.sendMessage(new net.minecraft.util.text.TextComponentString(sentryVoidMode ? "§5Sentry -> Void" : "§eVoid -> Sentry")); }
            else abilityId = 1;
            SuperheroNetwork.CHANNEL.sendToServer(new AbilityRequest(selectedHero, abilityId));
            abilityCooldown = 100;
            if (selectedHero == 5 && abilityId == 2) {
                // Client-side white particle strand makes the server-authoritative web pull visible.
                net.minecraft.util.math.Vec3d look = mc.player.getLook(1.0F);
                for (int i = 1; i <= 18; i++) {
                    double distance = i * 0.55D;
                    mc.world.spawnParticle(EnumParticleTypes.SNOWBALL,
                        mc.player.posX + look.x * distance,
                        mc.player.posY + mc.player.getEyeHeight() + look.y * distance,
                        mc.player.posZ + look.z * distance, 0.0D, 0.0D, 0.0D);
                }
            } else {
                for (int i = 0; i < 18; i++) {
                    double angle = i * Math.PI / 9.0;
                    mc.world.spawnParticle(EnumParticleTypes.SPELL_MOB, mc.player.posX + Math.cos(angle) * 0.8,
                        mc.player.posY + 0.8, mc.player.posZ + Math.sin(angle) * 0.8,
                        0.2, 0.6, 1.0);
                }
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null) return;
        int x = 8;
        int y = 8;
        Gui.drawRect(x - 3, y - 3, x + 205, y + 64, 0x99091422);
        mc.fontRenderer.drawStringWithShadow("Melo Superheroes", x, y, 0xFF55D9FF);
        mc.fontRenderer.drawStringWithShadow("Hero: " + HeroRoster.getName(selectedHero), x, y + 12, 0xFFFFFFFF);
        if (selectedHero == 5) mc.fontRenderer.drawStringWithShadow("G: Web Pull | Shift+G: Wall Cling", x, y + 48, 0xFFBDEBFF);
        if (selectedHero == 8) mc.fontRenderer.drawStringWithShadow("G: Transform Sentry / Void", x, y + 48, 0xFFBDA8FF);
        mc.fontRenderer.drawStringWithShadow("Item: " + HeroPowerCatalog.itemFor(selectedHero), x, y + 24, 0xFFFFD36A);
        mc.fontRenderer.drawStringWithShadow("Power: " + HeroPowerCatalog.powerFor(selectedHero), x, y + 36, 0xFFCCCCCC);
    }
}
