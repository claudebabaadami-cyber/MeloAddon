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
    public static final KeyBinding ACTIVATE_ABILITY = new KeyBinding("key.melosuperheroes.ability.primary", Keyboard.KEY_G, "key.categories.melosuperheroes");
    public static final KeyBinding SECONDARY_ABILITY = new KeyBinding("key.melosuperheroes.ability.secondary", Keyboard.KEY_R, "key.categories.melosuperheroes");
    public static final KeyBinding ULTIMATE_ABILITY = new KeyBinding("key.melosuperheroes.ability.ultimate", Keyboard.KEY_V, "key.categories.melosuperheroes");

    private final Minecraft mc = Minecraft.getMinecraft();
    private static int selectedHero = 0;
    private int abilityCooldown = 0;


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
        while (ACTIVATE_ABILITY.isPressed()) activateAbility(1);
        while (SECONDARY_ABILITY.isPressed()) activateAbility(2);
        while (ULTIMATE_ABILITY.isPressed()) activateAbility(3);
    }


    private void activateAbility(int abilityId) {
        if (mc.player == null || mc.world == null || abilityCooldown > 0) return;
        SuperheroNetwork.CHANNEL.sendToServer(new AbilityRequest(selectedHero, abilityId));
        abilityCooldown = 20;
        if (selectedHero == 5 && abilityId == 2) {
            net.minecraft.util.math.Vec3d look = mc.player.getLook(1.0F);
            for (int i = 1; i <= 18; i++) {
                double distance = i * 0.55D;
                mc.world.spawnParticle(EnumParticleTypes.SNOWBALL,
                    mc.player.posX + look.x * distance,
                    mc.player.posY + mc.player.getEyeHeight() + look.y * distance,
                    mc.player.posZ + look.z * distance, 0.0D, 0.0D, 0.0D);
            }
        } else {
            int rgb = HeroVisualCatalog.color(selectedHero);
            double particleRed = ((rgb >> 16) & 255) / 255.0D;
            double particleGreen = ((rgb >> 8) & 255) / 255.0D;
            double particleBlue = (rgb & 255) / 255.0D;
            for (int i = 0; i < 22; i++) {
                double angle = i * Math.PI / 11.0;
                mc.world.spawnParticle(EnumParticleTypes.SPELL_MOB,
                    mc.player.posX + Math.cos(angle) * 0.85,
                    mc.player.posY + 0.8, mc.player.posZ + Math.sin(angle) * 0.85,
                    particleRed, particleGreen, particleBlue);
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null) return;
        int x = 8;
        int y = 8;
        Gui.drawRect(x - 3, y - 3, x + 220, y + 76, 0x99091422);
        mc.fontRenderer.drawStringWithShadow("Melo Superheroes", x, y, 0xFF55D9FF);
        mc.fontRenderer.drawStringWithShadow("Hero: " + HeroRoster.getName(selectedHero), x, y + 12, 0xFFFFFFFF);
        mc.fontRenderer.drawStringWithShadow("G: Ability 1 | R: Ability 2 | V: Ultimate", x, y + 48, 0xFFBDEBFF);
        if (selectedHero == 8) mc.fontRenderer.drawStringWithShadow("R: Void Form | V: Sentry Form", x, y + 58, 0xFFBDA8FF);
        mc.fontRenderer.drawStringWithShadow("Item: " + HeroPowerCatalog.itemFor(selectedHero), x, y + 24, 0xFFFFD36A);
        mc.fontRenderer.drawStringWithShadow("Power: " + HeroPowerCatalog.powerFor(selectedHero), x, y + 36, 0xFFCCCCCC);
    }
}
