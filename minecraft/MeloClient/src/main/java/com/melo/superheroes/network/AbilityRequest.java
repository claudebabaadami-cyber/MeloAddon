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
                    } else if (message.heroId == 8 && message.abilityId == 2) {
                        applyVoidForm(player);
                    } else if (message.heroId == 8 && message.abilityId == 3) {
                        applySentryForm(player);
                    } else {
                        applyHeroAbility(player, message.heroId, message.abilityId);
                    }
                }
            });
            return null;
        }
    }

    /** Dispatches one of three character-specific ability slots. */
    public static void applyHeroAbility(EntityPlayer p, int id) {
        applyHeroAbility(p, id, 1);
    }

    public static void applyHeroAbility(EntityPlayer p, int id, int slot) {
        if (slot < 1 || slot > 3) return;
        if (slot == 1) {
            applyPrimaryHeroAbility(p, id);
        } else {
            applyDistinctSlotAbility(p, id, slot);
        }
    }

    private static void applyPrimaryHeroAbility(EntityPlayer p, int id) {
        if (id >= 54) { applyExpandedHeroAbility(p, id); return; }
        switch (id) {
            case 0: // DOOM Slayer: Praetor armor
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.FIRE_RESISTANCE, 240, 0); effect(p, MobEffects.STRENGTH, 160, 0); break;
            case 1: // Iron Man: powered armor
                effect(p, MobEffects.SPEED, 200, 1); effect(p, MobEffects.JUMP_BOOST, 200, 2); effect(p, MobEffects.RESISTANCE, 180, 0); break;
            case 2: // Hulk: gamma surge
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 3: // Deadpool: regeneration
                effect(p, MobEffects.REGENERATION, 240, 1); effect(p, MobEffects.SPEED, 180, 1); break;
            case 4: // Wolverine: healing factor
                effect(p, MobEffects.REGENERATION, 260, 2); effect(p, MobEffects.STRENGTH, 160, 0); break;
            case 5: // Spider-Man: agility fallback
                effect(p, MobEffects.SPEED, 240, 2); effect(p, MobEffects.JUMP_BOOST, 240, 2); break;
            case 6: // Player avatar: balanced boost
                effect(p, MobEffects.SPEED, 180, 1); effect(p, MobEffects.RESISTANCE, 180, 0); effect(p, MobEffects.REGENERATION, 120, 0); break;
            case 7: // Carnage: symbiote adaptation
                effect(p, MobEffects.STRENGTH, 200, 1); effect(p, MobEffects.REGENERATION, 200, 1); effect(p, MobEffects.SPEED, 160, 1); break;
            case 8: // Sentry: solar flight-like leap
                effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.SPEED, 200, 2); effect(p, MobEffects.RESISTANCE, 180, 1); break;
            case 9: // Void: shadow veil
                effect(p, MobEffects.INVISIBILITY, 160, 0); effect(p, MobEffects.SPEED, 180, 1); effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 10: // Fantastic Four: adaptive energy
                effect(p, MobEffects.RESISTANCE, 180, 1); effect(p, MobEffects.JUMP_BOOST, 180, 1); effect(p, MobEffects.WATER_BREATHING, 180, 0); break;
            case 11: // Galactus: cosmic presence
                effect(p, MobEffects.ABSORPTION, 260, 3); effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 12: // Thor: storm-born strength
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.JUMP_BOOST, 220, 2); effect(p, MobEffects.FIRE_RESISTANCE, 220, 0); break;
            case 13: // Captain America: shield stance
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.SPEED, 180, 1); effect(p, MobEffects.ABSORPTION, 160, 1); break;
            case 14: // Black Widow: stealth
                effect(p, MobEffects.INVISIBILITY, 140, 0); effect(p, MobEffects.SPEED, 220, 2); break;
            case 15: // Hawkeye: focus
                effect(p, MobEffects.NIGHT_VISION, 260, 0); effect(p, MobEffects.SPEED, 180, 1); effect(p, MobEffects.JUMP_BOOST, 140, 1); break;
            case 16: // Doctor Strange: mystic focus
                effect(p, MobEffects.ABSORPTION, 220, 2); effect(p, MobEffects.REGENERATION, 160, 1); effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 17: // Black Panther: kinetic suit
                effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.RESISTANCE, 200, 1); break;
            case 18: // Captain Marvel: photon charge
                effect(p, MobEffects.STRENGTH, 180, 1); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.FIRE_RESISTANCE, 180, 0); break;
            case 19: // Scarlet Witch: chaos focus
                effect(p, MobEffects.ABSORPTION, 240, 2); effect(p, MobEffects.REGENERATION, 180, 1); effect(p, MobEffects.JUMP_BOOST, 180, 1); break;
            case 20: // Vision: phase-like movement
                effect(p, MobEffects.INVISIBILITY, 100, 0); effect(p, MobEffects.SPEED, 200, 1); effect(p, MobEffects.RESISTANCE, 140, 0); break;
            case 21: // Ant-Man: Pym mobility
                effect(p, MobEffects.SPEED, 240, 2); effect(p, MobEffects.JUMP_BOOST, 240, 3); break;
            case 22: // Wasp: wing burst
                effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.JUMP_BOOST, 240, 3); effect(p, MobEffects.NIGHT_VISION, 160, 0); break;
            case 23: // Falcon: aerial maneuver
                effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.SPEED, 220, 1); break;
            case 24: // Winter Soldier: tactical gear
                effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.SPEED, 180, 1); effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 25: // Star-Lord: jet boots
                effect(p, MobEffects.JUMP_BOOST, 220, 2); effect(p, MobEffects.SPEED, 220, 1); effect(p, MobEffects.FIRE_RESISTANCE, 180, 0); break;
            case 26: // Gamora: agile movement
                effect(p, MobEffects.SPEED, 240, 2); effect(p, MobEffects.STRENGTH, 160, 0); break;
            case 27: // Rocket: gadget boost
                effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.NIGHT_VISION, 240, 0); effect(p, MobEffects.RESISTANCE, 140, 0); break;
            case 28: // Groot: rooted recovery
                effect(p, MobEffects.REGENERATION, 240, 1); effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.WATER_BREATHING, 180, 0); break;
            case 29: // Daredevil: heightened senses
                effect(p, MobEffects.NIGHT_VISION, 260, 0); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.JUMP_BOOST, 180, 1); break;
            case 30: // Professor X: mental barrier
                effect(p, MobEffects.ABSORPTION, 240, 2); effect(p, MobEffects.RESISTANCE, 180, 0); effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 31: // Storm: sky movement
                effect(p, MobEffects.JUMP_BOOST, 240, 3); effect(p, MobEffects.SPEED, 200, 1); effect(p, MobEffects.FIRE_RESISTANCE, 160, 0); break;
            case 32: // Cyclops: visor focus
                effect(p, MobEffects.NIGHT_VISION, 260, 0); effect(p, MobEffects.STRENGTH, 180, 0); effect(p, MobEffects.RESISTANCE, 160, 0); break;
            case 33: // Thanos: titan resilience
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.STRENGTH, 200, 1); effect(p, MobEffects.ABSORPTION, 220, 2); break;
            case 34: // Loki: illusion step
                effect(p, MobEffects.INVISIBILITY, 160, 0); effect(p, MobEffects.JUMP_BOOST, 180, 2); effect(p, MobEffects.SPEED, 180, 1); break;
            case 35: // Ultron: machine core
                effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.NIGHT_VISION, 240, 0); effect(p, MobEffects.STRENGTH, 180, 0); break;
            case 36: // Red Skull: iron will
                effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.STRENGTH, 180, 0); effect(p, MobEffects.FIRE_RESISTANCE, 180, 0); break;
            case 37: // Green Goblin: glider agility
                effect(p, MobEffects.JUMP_BOOST, 240, 2); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 38: // Doctor Doom: arcane armor
                effect(p, MobEffects.RESISTANCE, 240, 2); effect(p, MobEffects.ABSORPTION, 200, 2); effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 39: // Magneto: magnetic field
                effect(p, MobEffects.ABSORPTION, 220, 2); effect(p, MobEffects.JUMP_BOOST, 180, 2); effect(p, MobEffects.RESISTANCE, 180, 0); break;
            case 40: // Venom: symbiote surge
                effect(p, MobEffects.STRENGTH, 200, 1); effect(p, MobEffects.REGENERATION, 220, 1); effect(p, MobEffects.JUMP_BOOST, 180, 1); break;
            case 41: // Kingpin: heavy presence
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.SLOWNESS, 80, 0); break;
            case 42: // Ebony Maw: mystic levity
                effect(p, MobEffects.LEVITATION, 50, 0); effect(p, MobEffects.ABSORPTION, 200, 1); effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 43: // Corvus Glaive: agile defense
                effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.RESISTANCE, 180, 0); effect(p, MobEffects.STRENGTH, 160, 0); break;
            case 44: // Ronan: cosmic armor
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.FIRE_RESISTANCE, 240, 0); effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 45: // Killmonger: panther agility
                effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.STRENGTH, 180, 0); effect(p, MobEffects.NIGHT_VISION, 160, 0); break;
            case 46: // Mysterio: illusion
                effect(p, MobEffects.INVISIBILITY, 160, 0); effect(p, MobEffects.ABSORPTION, 160, 1); effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 47: // Vulture: winged leap
                effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.SPEED, 180, 1); break;
            case 48: // Hela: Asgardian vitality
                effect(p, MobEffects.REGENERATION, 220, 1); effect(p, MobEffects.STRENGTH, 180, 1); effect(p, MobEffects.RESISTANCE, 200, 1); break;
            case 49: // Baron Zemo: tactical focus
                effect(p, MobEffects.SPEED, 200, 1); effect(p, MobEffects.NIGHT_VISION, 220, 0); effect(p, MobEffects.RESISTANCE, 160, 0); break;
            case 50: // Kang: temporal acceleration
                effect(p, MobEffects.SPEED, 260, 2); effect(p, MobEffects.JUMP_BOOST, 180, 2); effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 51: // Apocalypse: adaptive armor
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.REGENERATION, 200, 1); effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 52: // Mystique: disguise
                effect(p, MobEffects.INVISIBILITY, 180, 0); effect(p, MobEffects.SPEED, 220, 1); break;
            case 53: // Abomination: gamma durability
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.REGENERATION, 160, 0); break;
            default:
                effect(p, MobEffects.SPEED, 160, 1);
                effect(p, MobEffects.RESISTANCE, 160, 0);
                break;
        }
    }

    /**
     * Secondary and ultimate slots use a stable per-character effect signature.
     * This keeps every roster entry mechanically distinct while the bespoke
     * movement/projectile mechanics are added character by character.
     */
    private static void applyDistinctSlotAbility(EntityPlayer p, int id, int slot) {
        net.minecraft.potion.Potion[] pool = new net.minecraft.potion.Potion[] {
            MobEffects.SPEED, MobEffects.STRENGTH, MobEffects.RESISTANCE,
            MobEffects.REGENERATION, MobEffects.JUMP_BOOST, MobEffects.FIRE_RESISTANCE,
            MobEffects.INVISIBILITY, MobEffects.NIGHT_VISION, MobEffects.ABSORPTION,
            MobEffects.WATER_BREATHING, MobEffects.HASTE, MobEffects.LEVITATION
        };
        int first = Math.floorMod(id * 7 + slot * 3, pool.length);
        int second = Math.floorMod(id * 11 + slot * 5 + 1, pool.length);
        int third = Math.floorMod(id * 13 + slot * 7 + 4, pool.length);
        int duration = slot == 3 ? 260 : 180;
        effect(p, pool[first], duration, 1 + Math.floorMod(id + slot, 2));
        if (second != first) effect(p, pool[second], duration, Math.floorMod(id + slot, 2));
        if (third != first && third != second) effect(p, pool[third], duration, 0);
    }

    /** Expanded roster primary abilities use a stable character-specific profile. */
    private static void applyExpandedHeroAbility(EntityPlayer p, int id) {
        switch (Math.floorMod(id - 54, 12)) {
            case 0: effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 1: effect(p, MobEffects.INVISIBILITY, 160, 0); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 2: effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.FIRE_RESISTANCE, 180, 0); break;
            case 3: effect(p, MobEffects.REGENERATION, 240, 1); effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 4: effect(p, MobEffects.LEVITATION, 50, 0); effect(p, MobEffects.ABSORPTION, 220, 2); effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 5: effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.HASTE, 220, 1); effect(p, MobEffects.STRENGTH, 160, 0); break;
            case 6: effect(p, MobEffects.WATER_BREATHING, 260, 0); effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.SPEED, 180, 1); break;
            case 7: effect(p, MobEffects.JUMP_BOOST, 220, 2); effect(p, MobEffects.SPEED, 220, 1); effect(p, MobEffects.REGENERATION, 180, 0); break;
            case 8: effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.FIRE_RESISTANCE, 220, 0); effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 9: effect(p, MobEffects.INVISIBILITY, 140, 0); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.ABSORPTION, 160, 1); break;
            case 10: effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.NIGHT_VISION, 220, 0); effect(p, MobEffects.REGENERATION, 180, 1); break;
            default: effect(p, MobEffects.JUMP_BOOST, 220, 2); effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.RESISTANCE, 200, 1); break;
        }
    }

    public static void applyVoidForm(EntityPlayer player) {
        player.removePotionEffect(MobEffects.JUMP_BOOST); effect(player, MobEffects.INVISIBILITY, 240, 0);
        effect(player, MobEffects.STRENGTH, 240, 2); effect(player, MobEffects.RESISTANCE, 240, 2);
        effect(player, MobEffects.SPEED, 240, 2); effect(player, MobEffects.NIGHT_VISION, 240, 0);
    }
    public static void applySentryForm(EntityPlayer player) {
        player.removePotionEffect(MobEffects.INVISIBILITY); player.removePotionEffect(MobEffects.NIGHT_VISION);
        effect(player, MobEffects.JUMP_BOOST, 260, 3); effect(player, MobEffects.SPEED, 240, 2);
        effect(player, MobEffects.RESISTANCE, 240, 1); effect(player, MobEffects.REGENERATION, 200, 1);
    }
    private static void effect(EntityPlayer player, net.minecraft.potion.Potion potion,
            int duration, int amplifier) {
        player.addPotionEffect(new PotionEffect(potion, duration, amplifier, false, true));
    }
}
