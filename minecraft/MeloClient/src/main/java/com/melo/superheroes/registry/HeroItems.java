package com.melo.superheroes.registry;

import com.melo.superheroes.MeloSuperheroes;
import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;

/** Registers one collectible signature item for every roster entry. */
@Mod.EventBusSubscriber(modid = MeloSuperheroes.MODID)
public final class HeroItems {
    public static final Item[] ITEMS = new Item[HeroRoster.NAMES.size()];

    private HeroItems() {}

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (int i = 0; i < ITEMS.length; i++) {
            Item item = new Item()
                .setRegistryName(MeloSuperheroes.MODID, "hero_item_" + i)
                .setUnlocalizedName(MeloSuperheroes.MODID + ".hero_item_" + i)
                .setCreativeTab(CreativeTabs.MISC)
                .setMaxStackSize(1);
            ITEMS[i] = item;
            event.getRegistry().register(item);
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelResourceLocation model = new ModelResourceLocation(MeloSuperheroes.MODID + ":hero_item", "inventory");
        for (Item item : ITEMS) {
            if (item != null) ModelLoader.setCustomModelResourceLocation(item, 0, model);
        }
    }
}
