package com.melo.superheroes.client;

import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.client.model.ModelRenderer;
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
    private final ModelRenderer bootR = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);\n    private final ModelRenderer chestEmblem = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);\n    private final ModelRenderer visor = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);\n    private final ModelRenderer crest = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);\n    private final ModelRenderer cape = new ModelRenderer(new net.minecraft.client.model.ModelBase() {}, 0, 0);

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
        bootR.setRotationPoint(-1.9F, 12F, 0F);\n        chestEmblem.addBox(-1.5F, 4F, -3.1F, 3, 3, 1);\n        chestEmblem.setRotationPoint(0F, 0F, 0F);\n        visor.addBox(-4F, -5F, -4.5F, 8, 2, 1);\n        visor.setRotationPoint(0F, 0F, 0F);\n        crest.addBox(-1F, -9F, -1F, 2, 3, 2);\n        crest.setRotationPoint(0F, 0F, 0F);\n        cape.addBox(-4F, 0F, 2.8F, 8, 12, 1);\n        cape.setRotationPoint(0F, 0F, 0F);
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
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);

        // Palette and silhouette variation by hero archetype.
        int palette = Math.floorMod(name.hashCode(), 6);
        float red = palette == 0 ? 0.22F : palette == 1 ? 0.80F : palette == 2 ? 0.18F : 0.62F;
        float green = palette == 0 ? 0.28F : palette == 1 ? 0.16F : palette == 2 ? 0.72F : 0.12F;
        float blue = palette == 0 ? 0.82F : palette == 1 ? 0.12F : palette == 2 ? 0.20F : 0.72F;
        GlStateManager.color(red, green, blue, 0.92F);

        // Attach costume cubes around the player's standard model.
        chest.render(scale);
        shoulderL.render(scale);
        shoulderR.render(scale);
        back.render(scale);
        belt.render(scale);
        bootL.render(scale);
        bootR.render(scale);\n        chestEmblem.render(scale);\n\n        // Character-specific silhouette accents (still blocky, skin-overlay geometry).\n        if (hero == 1 || hero == 5 || hero == 7 || hero == 9 || hero == 13 || hero == 17 || hero == 32 || hero == 35 || hero == 40) {\n            visor.render(scale);\n        }\n        if (hero == 12 || hero == 16 || hero == 19 || hero == 31 || hero == 33 || hero == 38 || hero == 48 || hero == 51) {\n            crest.render(scale);\n        }\n        if (hero == 8 || hero == 12 || hero == 16 || hero == 19 || hero == 31 || hero == 33 || hero == 38 || hero == 48) {\n            cape.render(scale);\n        }

        // Animated model accents: a gentle bob, no combat action.
        GlStateManager.translate(0F, (float)Math.sin(ageInTicks * 0.08F) * 0.015F, 0F);
        if (hero % 3 != 0) mask.render(scale);
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() { return false; }
}
