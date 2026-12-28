package com.melo.superheroes;

import com.melo.superheroes.network.AbilityRequest;
import com.melo.superheroes.network.SuperheroNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = MeloSuperheroes.MODID, name = MeloSuperheroes.NAME, version = MeloSuperheroes.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public final class MeloSuperheroes {
    public static final String MODID = "melosuperheroes";
    public static final String NAME = "Melo Superheroes";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        SuperheroNetwork.init();
        MinecraftForge.EVENT_BUS.register(this);
        registerClient();
    }

    @net.minecraftforge.fml.common.Mod.EventHandler
    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        // Hero selection is client-local until the user activates an ability packet.
    }

    @net.minecraftforge.fml.common.SidedProxy(clientSide = "com.melo.superheroes.client.ClientProxy", serverSide = "com.melo.superheroes.CommonProxy")
    public static CommonProxy proxy;

    private void registerClient() {
        proxy.register();
    }
}
