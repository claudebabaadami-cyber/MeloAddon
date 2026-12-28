package com.melo.superheroes.client;

import com.melo.superheroes.MeloSuperheroes;
import com.melo.superheroes.registry.HeroItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Client-only item model registration. */
@Mod.EventBusSubscriber(modid = MeloSuperheroes.MODID, value = Side.CLIENT)
public final class HeroItemModels {
    private HeroItemModels() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        if (!MeloSuperheroes.ENABLED) return;
        ModelResourceLocation model = new ModelResourceLocation(MeloSuperheroes.MODID + ":hero_item", "inventory");
        for (int i = 0; i < HeroItems.ITEMS.length; i++) {
            if (HeroItems.ITEMS[i] != null) {
                ModelLoader.setCustomModelResourceLocation(HeroItems.ITEMS[i], 0, model);
            }
        }
    }
}
