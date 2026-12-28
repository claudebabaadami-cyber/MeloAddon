package com.melo.superheroes.registry;

import com.melo.superheroes.MeloSuperheroes;
import com.melo.superheroes.roster.HeroRoster;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Registers one collectible signature item for every roster entry. */
@Mod.EventBusSubscriber(modid = MeloSuperheroes.MODID)
public final class HeroItems {
    public static final Item[] ITEMS = new Item[HeroRoster.NAMES.size()];

    private HeroItems() {}

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        if (!MeloSuperheroes.ENABLED) return;
        for (int i = 0; i < ITEMS.length; i++) {
            Item item = new HeroSignatureItem(i)
                .setRegistryName(MeloSuperheroes.MODID, "hero_item_" + i)
                .setUnlocalizedName(MeloSuperheroes.MODID + ".hero_item_" + i)
                .setCreativeTab(CreativeTabs.MISC)
                ;
            ITEMS[i] = item;
            event.getRegistry().register(item);
        }
    }
}
