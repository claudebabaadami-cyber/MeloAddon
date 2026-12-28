package com.melo.superheroes.client;

import com.melo.superheroes.MeloSuperheroes;
import com.melo.superheroes.registry.HeroItems;
import com.melo.superheroes.registry.InfinityArtifacts;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Gives each hero collectible its own existing vanilla 1.12.2 item icon/model. */
@Mod.EventBusSubscriber(modid = MeloSuperheroes.MODID, value = Side.CLIENT)
public final class HeroItemModels {
    private static final String[] MODELS = {
        "diamond_sword", "iron_chestplate", "slime_ball", "golden_apple", "iron_sword",
        "string", "nether_star", "magma_cream", "ghast_tear", "ender_pearl",
        "prismarine_shard", "nether_star", "iron_axe", "shield", "shears",
        "bow", "ender_eye", "diamond_chestplate", "fire_charge", "redstone",
        "sea_lantern", "rabbit_foot", "feather", "elytra", "iron_boots",
        "fireworks", "golden_sword", "minecart_tnt", "sapling", "stick",
        "book", "water_bucket", "spectral_arrow", "gold_block", "blaze_rod",
        "redstone_block", "skull", "pumpkin", "diamond_chestplate", "iron_ingot",
        "fermented_spider_eye", "anvil", "chorus_fruit", "iron_hoe", "prismarine_crystals",
        "leather_chestplate", "glass_bottle", "elytra", "golden_helmet", "paper",
        "clock", "obsidian", "leather", "magma_cream"
    };

    private HeroItemModels() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        if (!MeloSuperheroes.ENABLED) return;
        for (int i = 0; i < HeroItems.ITEMS.length; i++) {
            if (HeroItems.ITEMS[i] != null) {
                String modelName = MODELS[i % MODELS.length];
                ModelResourceLocation model = new ModelResourceLocation("minecraft:" + modelName, "inventory");
                ModelLoader.setCustomModelResourceLocation(HeroItems.ITEMS[i], 0, model);
            }
        }
        String[] artifactModels = {"ender_pearl", "ender_eye", "redstone", "diamond", "clock", "ghast_tear", "nether_star"};
        for (int i = 0; i < InfinityArtifacts.ITEMS.length; i++) if (InfinityArtifacts.ITEMS[i] != null) {
            ModelResourceLocation artifactModel = new ModelResourceLocation("minecraft:" + artifactModels[i], "inventory");
            ModelLoader.setCustomModelResourceLocation(InfinityArtifacts.ITEMS[i], 0, artifactModel);
        }
    }
}
