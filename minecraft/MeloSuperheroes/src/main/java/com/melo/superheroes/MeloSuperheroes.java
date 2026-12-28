package com.melo.superheroes;

import com.melo.superheroes.network.SuperheroNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = MeloSuperheroes.MODID, name = MeloSuperheroes.NAME, version = MeloSuperheroes.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public final class MeloSuperheroes {
    public static final String MODID = "melosuperheroes";
    public static final String NAME = "Melo Superheroes";
    public static final String VERSION = "0.1.0";

    @SidedProxy(clientSide = "com.melo.superheroes.client.ClientProxy", serverSide = "com.melo.superheroes.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        SuperheroNetwork.init();
        MinecraftForge.EVENT_BUS.register(this);
        proxy.register();
    }
}
