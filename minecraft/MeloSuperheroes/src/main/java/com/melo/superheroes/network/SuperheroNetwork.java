package com.melo.superheroes.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class SuperheroNetwork {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("melosuperheroes");
    private static int discriminator = 0;

    private SuperheroNetwork() {}

    public static void init() {
        CHANNEL.registerMessage(AbilityRequest.Handler.class, AbilityRequest.class, discriminator++, Side.SERVER);
    }
}
