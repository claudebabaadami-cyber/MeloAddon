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

    private final ModelRenderer chest = new ModelRenderer(net.minecraft.client.model.ModelBase.class.cast(new net.minecraft.client.model.ModelBase() {}), 0, 0);
    private final ModelRenderer shoulderL = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer shoulderR = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer back = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer mask = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer belt = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer bootL = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer bootR = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer chestEmblem = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer visor = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer crest = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer cape = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer wingL = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer wingR = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer horns = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer tail = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer backpack = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer halo = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer shoulderSpikes = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);
    private final ModelRenderer energyShell = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);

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
    }

    @SubscribeEvent
    public void onPlayerRender(RenderPlayerEvent.Pre event) {
        RenderPlayer renderer = event.getRenderer();
        if (INSTALLED.add(renderer)) renderer.addLayer(this);
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        int hero = HeroClient.getSelectedHero();
        String name = HeroRoster.getName(hero);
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

        // Character-specific silhouette accents (still blocky, skin-overlay geometry).
        if (hero == 1 || hero == 5 || hero == 7 || hero == 9 || hero == 13 || hero == 17 || hero == 32 || hero == 35 || hero == 40) {
            visor.render(scale);
        }
        if (hero == 12 || hero == 16 || hero == 19 || hero == 31 || hero == 33 || hero == 38 || hero == 48 || hero == 51) {
            crest.render(scale);
        }
        if (hero == 8 || hero == 12 || hero == 16 || hero == 19 || hero == 31 || hero == 33 || hero == 38 || hero == 48) {
            cape.render(scale);
        }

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
        if ((visualMask & 64) != 0) {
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
