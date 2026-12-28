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
    public AbilityRequest(int heroId, int abilityId) { this.heroId=HeroRoster.normalize(heroId); this.abilityId=abilityId; }
    @Override public void fromBytes(ByteBuf buf) { heroId=buf.readInt(); abilityId=buf.readByte(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(heroId); buf.writeByte(abilityId); }

    public static final class Handler implements IMessageHandler<AbilityRequest,IMessage> {
        @Override public IMessage onMessage(final AbilityRequest message, final MessageContext context) {
            final EntityPlayerMP player=context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override public void run() {
                    if(message.heroId<0 || message.heroId>=HeroRoster.NAMES.size() || message.abilityId!=1) return;
                    // Character-themed, non-offensive skills: movement, protection, and recovery.
                    int kit=kitFor(message.heroId);
                    switch(kit) {
                        case 0: // Powered suit / enhanced agility
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED,180,1,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,120,0,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST,100,1,false,true)); break;
                        case 1: // Heavy durability
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,240,1,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,80,0,false,true)); break;
                        case 2: // Acrobatics (1.12.2 has no Slow Falling potion)
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED,240,2,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST,220,3,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,100,0,false,true)); break;
                        case 3: // Mystic/energy movement
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED,160,1,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST,160,2,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,160,0,false,true)); break;
                        case 4: // Recovery kit
                            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION,160,1,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,120,0,false,true)); break;
                        default:
                            player.addPotionEffect(new PotionEffect(MobEffects.SPEED,160,1,false,true));
                            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,160,0,false,true));
                    }
                }
            });
            return null;
        }
        private static int kitFor(int id) {
            // Roster ids are stable: distinguish archetypes instead of cycling a four-kit modulo.
            switch(id) {
                case 1: case 8: case 18: case 20: case 21: case 22: case 23: case 25: case 27: case 35: case 36: case 50: return 0;
                case 2: case 12: case 13: case 17: case 28: case 33: case 39: case 53: return 1;
                case 5: case 4: case 19: case 24: case 29: case 30: case 31: case 32: case 40: case 47: return 2;
                case 6: case 10: case 11: case 16: case 26: case 34: case 37: case 38: case 42: case 44: case 48: case 51: return 3;
                case 3: case 7: case 9: case 14: case 15: case 41: case 43: case 45: case 46: case 49: case 52: return 4;
                default: return 5;
            }
        }
    }
}
