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
        String name = HeroRoster.getName(selectedHero).toLowerCase(java.util.Locale.ROOT);
        if (name.contains("spider") && abilityId == 2) {
            net.minecraft.util.math.Vec3d look = mc.player.getLook(1.0F);
            for (int i = 1; i <= 24; i++) {
                double distance = i * 0.48D;
                mc.world.spawnParticle(EnumParticleTypes.SNOWBALL,
                    mc.player.posX + look.x * distance,
                    mc.player.posY + mc.player.getEyeHeight() + look.y * distance,
                    mc.player.posZ + look.z * distance, 0.0D, 0.0D, 0.0D);
            }
            return;
        }

        EnumParticleTypes particle = EnumParticleTypes.SPELL_MOB;
        if (name.contains("iron man") || name.contains("war machine") || name.contains("rescue")
                || name.contains("star-lord") || name.contains("rocket")) particle = EnumParticleTypes.FLAME;
        else if (name.contains("hulk") || name.contains("juggernaut") || name.contains("thing")
                || name.contains("rhino") || name.contains("colossus")) particle = EnumParticleTypes.EXPLOSION_NORMAL;
        else if (name.contains("thor") || name.contains("storm") || name.contains("electro")
                || name.contains("pyro") || name.contains("sunfire")) particle = EnumParticleTypes.FIREWORKS_SPARK;
        else if (name.contains("strange") || name.contains("scarlet") || name.contains("wanda")
                || name.contains("doom") || name.contains("loki") || name.contains("hela")
                || name.contains("mordo") || name.contains("dormammu")) particle = EnumParticleTypes.SPELL_WITCH;
        else if (name.contains("galactus") || name.contains("thanos") || name.contains("sentry")
                || name.contains("void") || name.contains("captain marvel") || name.contains("spectrum"))
            particle = EnumParticleTypes.PORTAL;
        else if (name.contains("wolverine") || name.contains("deadpool") || name.contains("sabretooth")
                || name.contains("deathstrike") || name.contains("gamora")) particle = EnumParticleTypes.CRIT;
        else if (name.contains("loki") || name.contains("mysterio") || name.contains("mystique")
                || name.contains("ghost") || name.contains("nightcrawler")) particle = EnumParticleTypes.SMOKE_NORMAL;
        else if (name.contains("falcon") || name.contains("wasp") || name.contains("angel")
                || name.contains("vulture") || name.contains("makkari")) particle = EnumParticleTypes.CLOUD;

        int rgb = HeroVisualCatalog.color(selectedHero);
        double red = ((rgb >> 16) & 255) / 255.0D;
        double green = ((rgb >> 8) & 255) / 255.0D;
        double blue = (rgb & 255) / 255.0D;
        for (int i = 0; i < 28; i++) {
            double angle = i * Math.PI / 14.0D;
            double x = mc.player.posX + Math.cos(angle) * (0.65D + (i % 3) * 0.12D);
            double y = mc.player.posY + 0.65D + Math.sin(angle * 2.0D) * 0.22D;
            double z = mc.player.posZ + Math.sin(angle) * (0.65D + (i % 3) * 0.12D);
            mc.world.spawnParticle(particle, x, y, z, red, green, blue);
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
