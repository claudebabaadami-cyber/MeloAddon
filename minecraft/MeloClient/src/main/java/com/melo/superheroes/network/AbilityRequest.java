package com.melo.superheroes.network;

import com.melo.superheroes.roster.HeroRoster;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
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

    @Override public void fromBytes(ByteBuf buf) { heroId = buf.readInt(); abilityId = buf.readByte(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(heroId); buf.writeByte(abilityId); }

    public static final class Handler implements IMessageHandler<AbilityRequest, IMessage> {
        @Override
        public IMessage onMessage(final AbilityRequest message, final MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override public void run() {
                    if (message.heroId < 0 || message.heroId >= HeroRoster.NAMES.size()
                            || message.abilityId < 1 || message.abilityId > 3) return;
                    if (message.heroId == 5 && message.abilityId == 2) {
                        SpiderWebMechanics.webPull(player);
                    } else if (message.heroId == 5 && message.abilityId == 3) {
                        SpiderWebMechanics.attachToWall(player);
                    } else if (message.abilityId == 1) {
                        applyHeroAbility(player, message.heroId);
                    }
                }
            });
            return null;
        }
    }

    /** Character-themed, non-offensive gameplay: traversal, visibility, protection and recovery. */
    public static void applyHeroAbility(EntityPlayer p, int id) {
        switch (id) {
            // Powered armor / technology users
            case 1: case 8: case 18: case 20: case 21: case 22: case 23:
            case 25: case 27: case 35: case 36: case 50:
                effect(p, MobEffects.SPEED, 180, 1);
                effect(p, MobEffects.RESISTANCE, 140, 0);
                effect(p, MobEffects.JUMP_BOOST, 100, 1);
                effect(p, MobEffects.NIGHT_VISION, 240, 0);
                break;

            // Heavy / durable heroes
            case 2: case 12: case 13: case 17: case 28: case 33: case 39: case 53:
                effect(p, MobEffects.RESISTANCE, 240, 1);
                effect(p, MobEffects.REGENERATION, 120, 0);
                effect(p, MobEffects.FIRE_RESISTANCE, 180, 0);
                break;

            // Agile and acrobatic heroes
            case 3: case 4: case 5: case 14: case 15: case 24: case 26:
            case 29: case 32: case 40: case 45: case 47: case 49: case 52:
                effect(p, MobEffects.SPEED, 240, 2);
                effect(p, MobEffects.JUMP_BOOST, 220, 2);
                effect(p, MobEffects.RESISTANCE, 100, 0);
                break;

            // Mystic / cosmic mobility
            case 6: case 10: case 11: case 16: case 19: case 31: case 34:
            case 37: case 38: case 42: case 44: case 48: case 51:
                effect(p, MobEffects.SPEED, 160, 1);
                effect(p, MobEffects.JUMP_BOOST, 180, 2);
                effect(p, MobEffects.ABSORPTION, 160, 1);
                effect(p, MobEffects.NIGHT_VISION, 160, 0);
                break;

            // Recovery / adaptive characters
            case 7: case 9: case 30: case 41: case 43: case 46:
                effect(p, MobEffects.REGENERATION, 180, 1);
                effect(p, MobEffects.RESISTANCE, 140, 0);
                effect(p, MobEffects.WATER_BREATHING, 180, 0);
                break;

            default:
                effect(p, MobEffects.SPEED, 160, 1);
                effect(p, MobEffects.RESISTANCE, 160, 0);
                effect(p, MobEffects.REGENERATION, 100, 0);
        }
    }

    private static void effect(EntityPlayer player, net.minecraft.potion.Potion potion,
            int duration, int amplifier) {
        player.addPotionEffect(new PotionEffect(potion, duration, amplifier, false, true));
    }
}
