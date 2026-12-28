package com.melo.superheroes.network;

import com.melo.superheroes.roster.HeroRoster;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class AbilityRequest implements IMessage {
    private int heroId;
    private int abilityId;

    public AbilityRequest() {}

    public AbilityRequest(int heroId, int abilityId) {
        this.heroId = HeroRoster.normalize(heroId);
        this.abilityId = abilityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        heroId = buf.readInt();
        abilityId = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(heroId);
        buf.writeByte(abilityId);
    }

    public static final class Handler implements IMessageHandler<AbilityRequest, IMessage> {
        @Override
        public IMessage onMessage(final AbilityRequest message, final MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    if (message.heroId < 0 || message.heroId >= HeroRoster.NAMES.size()) return;
                    if (message.abilityId != 1) return;

                    // Non-offensive, character-kit variation: mobility, resilience, or recovery.
                    // Effects are applied server-side so they work in multiplayer consistently.
                    switch (message.heroId % 4) {
                        case 0: // Agile kit
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 200, 2, false, true));
                            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 200, 1, false, true));
                            break;
                        case 1: // Resilient kit
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 180, 1, false, true));
                            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 100, 1, false, true));
                            break;
                        case 2: // Balanced movement kit
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 240, 1, false, true));
                            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 120, 2, false, true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 100, 0, false, true));
                            break;
                        default: // Recovery kit
                            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 160, 1, false, true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 160, 0, false, true));
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 120, 0, false, true));
                            break;
                    }
                }
            });
            return null;
        }
    }
}
