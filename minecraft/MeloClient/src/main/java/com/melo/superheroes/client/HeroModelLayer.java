package com.melo.superheroes.client;

import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Blocky costume geometry rendered over the player's original skin.
 * Models deliberately follow Minecraft's cuboid style, not realistic anatomy.
 */
@SideOnly(Side.CLIENT)
public final class HeroModelLayer implements LayerRenderer<AbstractClientPlayer> {
    private static final Set<RenderPlayer> INSTALLED =
        Collections.newSetFromMap(new WeakHashMap<RenderPlayer, Boolean>());

    private final ModelRenderer chest = part(0, 8);
    private final ModelRenderer shoulderL = part(20, 8);
    private final ModelRenderer shoulderR = part(28, 8);
    private final ModelRenderer back = part(36, 8);
    private final ModelRenderer mask = part(0, 0);
    private final ModelRenderer belt = part(44, 20);
    private final ModelRenderer bootL = part(0, 20);
    private final ModelRenderer bootR = part(12, 20);
    private final ModelRenderer chestEmblem = part(20, 20);
    private final ModelRenderer visor = part(32, 20);
    private final ModelRenderer crest = part(40, 20);
    private final ModelRenderer cape = part(48, 0);
    private final ModelRenderer wingL = part(48, 12);
    private final ModelRenderer wingR = part(48, 12);
    private final ModelRenderer horns = part(40, 0);
    private final ModelRenderer tail = part(56, 20);
    private final ModelRenderer backpack = part(36, 20);
    private final ModelRenderer halo = part(56, 0);
    private final ModelRenderer shoulderSpikes = part(28, 20);
    private final ModelRenderer energyShell = part(16, 20);
    private final ModelRenderer webShooterL = part(0, 20);
    private final ModelRenderer webShooterR = part(0, 20);
    private final ModelRenderer arcCore = part(20, 20);
    private final ModelRenderer shield = part(36, 20);
    private final ModelRenderer clawL = part(40, 20);
    private final ModelRenderer clawR = part(40, 20);
    private final ModelRenderer armArmorL = part(0, 24);
    private final ModelRenderer armArmorR = part(16, 24);
    private final ModelRenderer legArmorL = part(32, 24);
    private final ModelRenderer legArmorR = part(48, 24);
    private final ModelRenderer helmet = part(0, 0);
    private final ModelRenderer energyBlade = part(24, 24);
    private final ModelRenderer jetPack = part(40, 24);
    private final ModelRenderer forceBands = part(56, 24);
    private final ModelRenderer[] individualSignatureModels = new ModelRenderer[HeroRoster.NAMES.size()];

    private static ModelRenderer part(int u, int v) {
        return new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, u, v);
    }

    public HeroModelLayer() {
        chest.addBox(-4.5F, 0F, -2.7F, 9, 12, 5);
        chest.setRotationPoint(0F, 0F, 0F);
        shoulderL.addBox(-3F, -2F, -3F, 5, 5, 6);
        shoulderL.setRotationPoint(5F, 1F, 0F);
        shoulderR.addBox(-2F, -2F, -3F, 5, 5, 6);
        shoulderR.setRotationPoint(-5F, 1F, 0F);
        back.addBox(-3.5F, 1F, 0F, 7, 9, 3);
        back.setRotationPoint(0F, 0F, 2F);
        mask.addBox(-4.2F, -7.8F, -4.2F, 8, 8, 8);
        mask.setRotationPoint(0F, 0F, 0F);
        belt.addBox(-4.5F, 9F, -3F, 9, 2, 6);
        belt.setRotationPoint(0F, 0F, 0F);
        bootL.addBox(-2.2F, 6F, -2.5F, 4, 6, 5);
        bootL.setRotationPoint(1.9F, 12F, 0F);
        bootR.addBox(-2.2F, 6F, -2.5F, 4, 6, 5);
        bootR.setRotationPoint(-1.9F, 12F, 0F);
        chestEmblem.addBox(-1.5F, 4F, -3.1F, 3, 3, 1);
        chestEmblem.setRotationPoint(0F, 0F, 0F);
        visor.addBox(-4F, -5F, -4.5F, 8, 2, 1);
        visor.setRotationPoint(0F, 0F, 0F);
        crest.addBox(-1F, -9F, -1F, 2, 3, 2);
        crest.setRotationPoint(0F, 0F, 0F);
        cape.addBox(-4F, 0F, 2.8F, 8, 12, 1);
        cape.setRotationPoint(0F, 0F, 0F);
        wingL.addBox(1F, -1F, 0F, 8, 10, 1);
        wingL.setRotationPoint(3.5F, 1F, 2F);
        wingR.addBox(-9F, -1F, 0F, 8, 10, 1);
        wingR.setRotationPoint(-3.5F, 1F, 2F);
        horns.addBox(-4F, -10F, -2F, 8, 3, 3);
        horns.setRotationPoint(0F, 0F, 0F);
        tail.addBox(-1F, 0F, 0F, 2, 10, 2);
        tail.setRotationPoint(0F, 9F, 3F);
        backpack.addBox(-3F, 1F, 3F, 6, 7, 3);
        backpack.setRotationPoint(0F, 0F, 0F);
        halo.addBox(-3F, -11F, -3F, 6, 1, 6);
        halo.setRotationPoint(0F, 0F, 0F);
        shoulderSpikes.addBox(-6F, -2F, -3F, 12, 3, 3);
        shoulderSpikes.setRotationPoint(0F, 1F, 0F);
        energyShell.addBox(-5F, -1F, -3F, 10, 13, 6);
        energyShell.setRotationPoint(0F, 0F, 0F);
        webShooterL.addBox(-1.5F, -1F, -3.2F, 3, 2, 4);
        webShooterL.setRotationPoint(5F, 3F, 0F);
        webShooterR.addBox(-1.5F, -1F, -3.2F, 3, 2, 4);
        webShooterR.setRotationPoint(-5F, 3F, 0F);
        arcCore.addBox(-2F, 3F, -3.35F, 4, 4, 1);
        arcCore.setRotationPoint(0F, 0F, 0F);
        shield.addBox(-4F, -2F, -1F, 8, 9, 1);
        shield.setRotationPoint(5F, 3F, -1F);
        clawL.addBox(-1F, -1F, -7F, 1, 1, 6);
        clawL.setRotationPoint(5F, 4F, 0F);
        clawR.addBox(0F, -1F, -7F, 1, 1, 6);
        clawR.setRotationPoint(-5F, 4F, 0F);
        armArmorL.addBox(-2.2F, -2F, -2.5F, 4, 8, 5);
        armArmorL.setRotationPoint(5F, 2F, 0F);
        armArmorR.addBox(-1.8F, -2F, -2.5F, 4, 8, 5);
        armArmorR.setRotationPoint(-5F, 2F, 0F);
        legArmorL.addBox(-2.1F, 0F, -2.6F, 4, 6, 5);
        legArmorL.setRotationPoint(1.9F, 12F, 0F);
        legArmorR.addBox(-2.1F, 0F, -2.6F, 4, 6, 5);
        legArmorR.setRotationPoint(-1.9F, 12F, 0F);
        helmet.addBox(-4.45F, -8.1F, -4.45F, 9, 8, 9);
        helmet.setRotationPoint(0F, 0F, 0F);
        energyBlade.addBox(-0.5F, -9F, -0.5F, 1, 9, 1);
        energyBlade.setRotationPoint(5F, 8F, 0F);
        jetPack.addBox(-3F, -1F, 1F, 6, 8, 4);
        jetPack.setRotationPoint(0F, 0F, 2F);
        forceBands.addBox(-5F, 4F, -3.2F, 10, 1, 1);
        forceBands.setRotationPoint(0F, 0F, 0F);
        for (int heroId = 0; heroId < individualSignatureModels.length; heroId++)
            individualSignatureModels[heroId] = createSignatureGeometry(heroId);
    }

    /**
     * Procedural individual emblem geometry for each roster identity.
     * Named archetypes receive signature silhouettes; the roster index varies
     * the exact dimensions and secondary marks so models do not share one badge.
     */
    private ModelRenderer createSignatureGeometry(int heroId) {
        String name = HeroRoster.getName(heroId).toLowerCase(java.util.Locale.ROOT);
        ModelRenderer model = part((heroId * 3) % 48, (heroId * 5) % 24);
        int width = 2 + heroId % 5;
        int height = 2 + (heroId / 3) % 5;
        int depth = 1;
        float centerX = -width / 2.0F;
        float y = 3.0F + (heroId % 3);
        float z = -3.15F;
        if (name.contains("spider") || name.contains("venom") || name.contains("carnage")
                || name.contains("silk")) {
            model.addBox(centerX, y, z, width, height, depth);
            model.addBox(-0.5F, y - 1.0F, z - 0.2F, 1, height + 2, 1);
            model.addBox(centerX - 1.0F, y + height / 2.0F, z - 0.2F, width + 2, 1, 1);
        } else if (name.contains("iron man") || name.contains("war machine") || name.contains("rescue")
                || name.contains("ultron") || name.contains("shuri") || name.contains("doctor doom")) {
            model.addBox(centerX, y, z, width, height, depth);
            model.addBox(centerX + 1.0F, y + 1.0F, z - 0.3F, Math.max(1, width - 2), Math.max(1, height - 2), 1);
            model.addBox(centerX - 1.0F, y + height, z, width + 2, 1, 1);
        } else if (name.contains("thor") || name.contains("storm") || name.contains("electro")
                || name.contains("black bolt") || name.contains("crystal")) {
            model.addBox(-0.5F, y - 1.0F, z, 1, height + 2, depth);
            model.addBox(centerX, y + height / 2.0F, z, width, 1, depth);
            model.addBox(centerX + 1.0F, y - 1.0F, z, 1, Math.max(1, height / 2), depth);
        } else if (name.contains("hulk") || name.contains("thing") || name.contains("colossus")
                || name.contains("drax") || name.contains("korg") || name.contains("juggernaut")) {
            model.addBox(centerX - 1.0F, y - 1.0F, z, width + 2, height + 2, depth + 1);
            model.addBox(centerX, y, z - 0.3F, width, height, 1);
        } else if (name.contains("strange") || name.contains("wanda") || name.contains("scarlet")
                || name.contains("wiccan") || name.contains("loki") || name.contains("hela")) {
            model.addBox(centerX, y, z, width, height, depth);
            model.addBox(-0.5F, y - 1.0F, z - 0.3F, 1, height + 2, 1);
            model.addBox(centerX - 1.0F, y + height / 2.0F, z - 0.3F, width + 2, 1, 1);
        } else if (name.contains("captain america") || name.contains("red guardian")
                || name.contains("taskmaster") || name.contains("patriot")) {
            model.addBox(centerX, y, z, width, height, depth);
            model.addBox(centerX + width / 2.0F - 0.5F, y - 1.0F, z - 0.3F, 1, height + 2, 1);
            model.addBox(centerX - 1.0F, y + height / 2.0F, z - 0.3F, width + 2, 1, 1);
        } else if (name.contains("galactus") || name.contains("thanos") || name.contains("sentry")
                || name.contains("void") || name.contains("silver surfer") || name.contains("nova")) {
            model.addBox(centerX, y, z, width, height, depth);
            model.addBox(centerX - 1.0F, y - 1.0F, z - 0.3F, width + 2, 1, 1);
            model.addBox(centerX - 1.0F, y + height, z - 0.3F, width + 2, 1, 1);
        } else {
            int shape = heroId % 4;
            if (shape == 0) {
                model.addBox(centerX, y, z, width, height, depth);
                model.addBox(-0.5F, y - 1.0F, z - 0.2F, 1, height + 2, 1);
            } else if (shape == 1) {
                model.addBox(centerX, y, z, width, 1, depth);
                model.addBox(centerX, y + height - 1, z, width, 1, depth);
                model.addBox(-0.5F, y, z, 1, height, depth);
            } else if (shape == 2) {
                model.addBox(centerX, y, z, 1, height, depth);
                model.addBox(centerX + width - 1, y, z, 1, height, depth);
                model.addBox(centerX, y + height / 2.0F, z, width, 1, depth);
            } else {
                model.addBox(centerX, y, z, width, height, depth);
                model.addBox(centerX + 1, y + 1, z - 0.2F, Math.max(1, width - 2), Math.max(1, height - 2), 1);
            }
        }
        model.setRotationPoint(0F, 0F, 0F);
        return model;
    }

    @SubscribeEvent
    public void onPlayerRender(RenderPlayerEvent.Pre event) {
        RenderPlayer renderer = event.getRenderer();
        if (INSTALLED.add(renderer)) renderer.addLayer(this);
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (player != Minecraft.getMinecraft().player) return;
        int hero = HeroClient.getSelectedHero();
        String name = HeroRoster.getName(hero).toLowerCase(java.util.Locale.ROOT);
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        Minecraft.getMinecraft().getTextureManager().bindTexture(HeroTextureCatalog.get(hero));
        GlStateManager.color(1F, 1F, 1F, 0.96F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);

        // Every roster index owns a stable palette, silhouette combination and animation phase.
        int rgb = HeroVisualCatalog.color(hero);
        float red = ((rgb >> 16) & 255) / 255.0F;
        float green = ((rgb >> 8) & 255) / 255.0F;
        float blue = (rgb & 255) / 255.0F;
        GlStateManager.color(1F, 1F, 1F, 0.96F);
        int visualMask = HeroVisualCatalog.accessoryMask(hero);
        float animSpeed = HeroVisualCatalog.animationSpeed(hero);
        float animPhase = HeroVisualCatalog.animationPhase(hero);
        float anim = ageInTicks * animSpeed + animPhase;

        // Attach costume cubes around the player's standard model.
        chest.render(scale);
        shoulderL.render(scale);
        shoulderR.render(scale);
        back.render(scale);
        belt.render(scale);
        bootL.render(scale);
        bootR.render(scale);
        chestEmblem.render(scale);
        ModelRenderer signatureModel = individualSignatureModels[hero];
        signatureModel.rotateAngleX = (float)Math.sin(anim * HeroVisualCatalog.animationFrequencyX(hero)) * HeroVisualCatalog.animationRollAmplitude(hero);
        signatureModel.rotateAngleY = (float)Math.cos(anim * HeroVisualCatalog.animationFrequencyY(hero)) * HeroVisualCatalog.animationRollAmplitude(hero) * 0.82F;
        signatureModel.rotateAngleZ = (float)Math.sin(anim * HeroVisualCatalog.animationFrequencyZ(hero)) * HeroVisualCatalog.animationRollAmplitude(hero) * 0.66F;
        signatureModel.render(scale);

        // Named signature geometry: web cartridges, arc reactor, shield and claws.
        if (name.contains("spider") || name.contains("venom") || name.contains("carnage")) {
            webShooterL.render(scale); webShooterR.render(scale);
        }
        if (name.contains("iron man") || name.contains("war machine") || name.contains("rescue")
                || name.contains("doctor doom") || name.contains("ultron")) arcCore.render(scale);
        if (name.contains("captain america") || name.contains("taskmaster") || name.contains("red skull"))
            shield.render(scale);
        if (name.contains("wolverine") || name.contains("sabretooth") || name.contains("deathstrike")) {
            clawL.render(scale); clawR.render(scale);
        }

        // Character-specific silhouette accents (still blocky, skin-overlay geometry).
        // Armor silhouettes, helmets, energy blades and elastic/force-field bands.
        if (name.contains("iron man") || name.contains("war machine") || name.contains("rescue")
                || name.contains("ultron") || name.contains("sentinel") || name.contains("doctor doom")
                || name.contains("yellowjacket") || name.contains("ant-man") || name.contains("high evolutionary")
                || name.contains("maker")) {
            armArmorL.render(scale); armArmorR.render(scale);
            legArmorL.render(scale); legArmorR.render(scale);
        }
        if (name.contains("magneto") || name.contains("juggernaut") || name.contains("thanos")
                || name.contains("doctor doom") || name.contains("red skull") || name.contains("taskmaster"))
            helmet.render(scale);
        if (name.contains("falcon") || name.contains("rocket") || name.contains("star-lord")
                || name.contains("vulture") || name.contains("rescue") || name.contains("war machine"))
            jetPack.render(scale);
        if (name.contains("black knight") || name.contains("gamora") || name.contains("corvus glaive")
                || name.contains("executioner") || name.contains("gorr") || name.contains("psylocke")) {
            energyBlade.rotateAngleX = (float)Math.sin(anim * 0.8F) * 0.08F;
            energyBlade.render(scale);
        }
        if (name.contains("sue storm") || name.contains("reed richards") || name.contains("ms. marvel"))
            forceBands.render(scale);
        if (name.contains("iron man") || name.contains("spider") || name.contains("venom")
                || name.contains("carnage") || name.contains("captain america") || name.contains("panther")
                || name.contains("cyclops") || name.contains("ultron") || name.contains("vision")) visor.render(scale);
        if (name.contains("thor") || name.contains("strange") || name.contains("loki")
                || name.contains("doom") || name.contains("hela") || name.contains("magneto")
                || name.contains("gorr") || name.contains("kang") || name.contains("namor")
                || name.contains("black bolt") || name.contains("ares") || name.contains("magik")
                || name.contains("ghost rider") || name.contains("blade")) crest.render(scale);
        if (name.contains("sentry") || name.contains("void") || name.contains("thor")
                || name.contains("strange") || name.contains("scarlet") || name.contains("storm")
                || name.contains("doom") || name.contains("hela") || name.contains("galactus")
                || name.contains("silver surfer") || name.contains("namor") || name.contains("wiccan")
                || name.contains("franklin richards") || name.contains("ghost rider") || name.contains("adam warlock")) cape.render(scale);

        // Per-character accessory combinations create different silhouettes.
        if ((visualMask & 1) != 0) {
            wingL.rotateAngleZ = (float)Math.sin(anim) * 0.55F;
            wingR.rotateAngleZ = -(float)Math.sin(anim) * 0.55F;
            wingL.render(scale); wingR.render(scale);
        }
        if ((visualMask & 2) != 0) horns.render(scale);
        if ((visualMask & 4) != 0) {
            tail.rotateAngleX = 0.35F + (float)Math.sin(anim * 0.7F) * 0.28F;
            tail.rotateAngleY = (float)Math.sin(anim * 0.45F) * 0.3F;
            tail.render(scale);
        }
        if ((visualMask & 8) != 0) backpack.render(scale);
        if ((visualMask & 16) != 0) halo.render(scale);
        if ((visualMask & 32) != 0) shoulderSpikes.render(scale);
        if ((visualMask & 64) != 0 || name.contains("iron fist") || name.contains("silver surfer")
                || name.contains("blue marvel") || name.contains("wiccan") || name.contains("franklin richards")) {
            GlStateManager.color(red, green, blue, 0.28F);
            energyShell.render(scale);
            GlStateManager.color(red, green, blue, 0.92F);
        }
        if ((visualMask & 128) != 0) {
            cape.rotateAngleX = 0.08F + (float)Math.sin(anim * 0.6F) * 0.16F;
            cape.rotateAngleZ = (float)Math.sin(anim * 0.4F) * 0.08F;
            cape.render(scale);
        }

        // Character-specific idle motion: each hero has its own phase and speed.
        GlStateManager.translate(0F, (float)Math.sin(anim) * HeroVisualCatalog.animationAmplitude(hero), 0F);
        if ((visualMask & 3) != 0 || hero % 3 != 0) mask.render(scale);
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() { return false; }
}
