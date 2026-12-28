package com.melo.superheroes.client;

import com.melo.superheroes.CommonProxy;
import com.melo.client.KeystrokesCommand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void register() {
        KeystrokesCommand.register();
        ClientRegistry.registerKeyBinding(HeroClient.CYCLE_HERO);
        ClientRegistry.registerKeyBinding(HeroClient.ACTIVATE_ABILITY);
        ClientRegistry.registerKeyBinding(HeroClient.SECONDARY_ABILITY);
        ClientRegistry.registerKeyBinding(HeroClient.ULTIMATE_ABILITY);
        MinecraftForge.EVENT_BUS.register(new HeroClient());
        MinecraftForge.EVENT_BUS.register(new HeroModelLayer());
    }
}
