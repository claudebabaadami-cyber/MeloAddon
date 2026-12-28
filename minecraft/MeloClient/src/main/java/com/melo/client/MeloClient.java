package com.melo.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = MeloClient.MODID, name = MeloClient.NAME, version = MeloClient.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public final class MeloClient {
    public static final String MODID = "meloclient";
    public static final String NAME = "MeloClient PvP";
    public static final String VERSION = "0.1.0";
    private static KeystrokesHud keystrokesHud;
    public static KeystrokesHud getKeystrokesHud() {
        if (keystrokesHud == null) keystrokesHud = new KeystrokesHud();
        return keystrokesHud;
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new PvPHud());
        MinecraftForge.EVENT_BUS.register(getKeystrokesHud());
    }
}
