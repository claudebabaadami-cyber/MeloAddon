package com.melo.superheroes.network;

import com.melo.superheroes.roster.HeroRoster;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import java.util.List;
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
                    } else if (!applyWorldAbility(player, message.heroId, message.abilityId)) {
                        applyHeroAbility(player, message.heroId, message.abilityId);
                    }
                }
            });
            return null;
        }
    }

    /**
     * Server-side signature abilities with direct world/entity interactions.
     * Returns true when the selected hero/slot was handled here.
     */
    private static boolean applyWorldAbility(EntityPlayer p, int id, int slot) {
        if (id == 1) { // Iron Man: repulsor jet burst
            Vec3d look = p.getLook(1.0F);
            double lift = slot == 3 ? 1.05D : 0.72D;
            p.motionX = look.x * 0.55D;
            p.motionY = Math.max(p.motionY, lift);
            p.motionZ = look.z * 0.55D;
            p.fallDistance = 0.0F;
            p.velocityChanged = true;
            effect(p, MobEffects.FIRE_RESISTANCE, 100, 0);
            return true;
        }
        if (id == 2) { // Hulk: ground-impact shockwave
            double radius = slot == 3 ? 6.0D : 4.0D;
            List<EntityLivingBase> targets = p.world.getEntitiesWithinAABB(EntityLivingBase.class,
                p.getEntityBoundingBox().grow(radius));
            for (EntityLivingBase target : targets) {
                if (target == p || target instanceof EntityPlayer) continue;
                target.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(p), slot == 3 ? 10.0F : 6.0F);
                double dx = target.posX - p.posX, dz = target.posZ - p.posZ;
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 0.001D) {
                    target.motionX += dx / length * 1.15D;
                    target.motionZ += dz / length * 1.15D;
                    target.motionY = Math.max(target.motionY, 0.45D);
                    target.velocityChanged = true;
                }
            }
            p.world.playSound(null, p.getPosition(), net.minecraft.init.SoundEvents.ENTITY_GENERIC_EXPLODE,
                net.minecraft.util.SoundCategory.PLAYERS, 0.65F, 0.75F);
            return true;
        }
        if (id == 12 || id == 31) { // Thor / Storm: targeted lightning
            Vec3d eye = p.getPositionEyes(1.0F);
            Vec3d end = eye.addVector(p.getLook(1.0F).x * 28.0D,
                p.getLook(1.0F).y * 28.0D, p.getLook(1.0F).z * 28.0D);
            net.minecraft.util.math.RayTraceResult hit = p.world.rayTraceBlocks(eye, end, false, true, false);
            Vec3d strike = hit != null && hit.hitVec != null ? hit.hitVec : end;
            p.world.addWeatherEffect(new EntityLightningBolt(p.world, strike.x, strike.y, strike.z, false));
            if (id == 31) effect(p, MobEffects.JUMP_BOOST, 100, 2);
            return true;
        }
        if (id == 13) { // Captain America: shield pulse
            effect(p, MobEffects.RESISTANCE, slot == 3 ? 240 : 160, 2);
            List<EntityLivingBase> targets = p.world.getEntitiesWithinAABB(EntityLivingBase.class,
                p.getEntityBoundingBox().grow(3.5D));
            for (EntityLivingBase target : targets) {
                if (target == p || target instanceof EntityPlayer) continue;
                double dx = target.posX - p.posX, dz = target.posZ - p.posZ;
                double length = Math.sqrt(dx * dx + dz * dz);
                if (length > 0.001D) {
                    target.motionX += dx / length * 0.8D;
                    target.motionZ += dz / length * 0.8D;
                    target.velocityChanged = true;
                }
            }
            return true;
        }
        if (id == 16) { // Doctor Strange: short mystic displacement
            blinkForward(p, slot == 3 ? 9.0D : 5.0D);
            effect(p, MobEffects.ABSORPTION, 180, 2);
            return true;
        }
        if (id == 18) { // Captain Marvel: photon flight dash
            Vec3d look = p.getLook(1.0F);
            p.motionX = look.x * 1.35D;
            p.motionY = look.y * 1.35D + 0.35D;
            p.motionZ = look.z * 1.35D;
            p.fallDistance = 0.0F;
            p.velocityChanged = true;
            effect(p, MobEffects.FIRE_RESISTANCE, 140, 0);
            return true;
        }
        if (id == 19) { // Scarlet Witch: local telekinetic lift
            List<EntityLivingBase> targets = p.world.getEntitiesWithinAABB(EntityLivingBase.class,
                p.getEntityBoundingBox().grow(slot == 3 ? 8.0D : 5.0D));
            for (EntityLivingBase target : targets) {
                if (target == p || target instanceof EntityPlayer) continue;
                target.motionY = Math.max(target.motionY, slot == 3 ? 0.85D : 0.55D);
                target.velocityChanged = true;
            }
            effect(p, MobEffects.ABSORPTION, 120, 1);
            return true;
        }
        if (id == 39) { // Magneto: magnetic pull toward the caster
            List<EntityLivingBase> targets = p.world.getEntitiesWithinAABB(EntityLivingBase.class,
                p.getEntityBoundingBox().grow(slot == 3 ? 12.0D : 8.0D));
            for (EntityLivingBase target : targets) {
                if (target == p || target instanceof EntityPlayer) continue;
                double dx = p.posX - target.posX, dy = p.posY + 0.6D - target.posY, dz = p.posZ - target.posZ;
                double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (length > 0.001D) {
                    double strength = slot == 3 ? 1.1D : 0.7D;
                    target.motionX += dx / length * strength;
                    target.motionY += dy / length * strength;
                    target.motionZ += dz / length * strength;
                    target.velocityChanged = true;
                }
            }
            return true;
        }
        return false;
    }

    /** Dispatches one of three character-specific ability slots. */
    public static void applyHeroAbility(EntityPlayer p, int id) {
        applyHeroAbility(p, id, 1);
    }

    public static void applyHeroAbility(EntityPlayer p, int id, int slot) {
        if (slot < 1 || slot > 3) return;
        if (HeroAbilityEngine.activate(p, id, slot)) return;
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
        // Signature powers for the expanded Fantastic Four and X-Men roster.
        // Each character has a deliberate secondary/ultimate identity rather
        // than receiving an arbitrary potion combination.
        switch (id) {
            case 1: // Iron Man: repulsor-assisted armor
                effect(p, MobEffects.JUMP_BOOST, 220, 3); effect(p, MobEffects.RESISTANCE, 240, 1);
                effect(p, MobEffects.HASTE, 180, 1); break;
            case 2: // Hulk: gamma smash stance
                effect(p, MobEffects.STRENGTH, 260, slot == 3 ? 3 : 2);
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 3: // Deadpool: regenerative agility
                effect(p, MobEffects.REGENERATION, 280, 2); effect(p, MobEffects.SPEED, 220, 2); break;
            case 4: // Wolverine: healing factor and claws
                effect(p, MobEffects.REGENERATION, 300, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 7: // Carnage: symbiote surge
                effect(p, MobEffects.STRENGTH, 240, 2); effect(p, MobEffects.REGENERATION, 240, 1);
                effect(p, MobEffects.SPEED, 200, 2); break;
            case 10: // Fantastic Four team power
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.JUMP_BOOST, 220, 2);
                effect(p, MobEffects.FIRE_RESISTANCE, 220, 0); break;
            case 11: // Galactus: cosmic presence
                effect(p, MobEffects.ABSORPTION, 320, 3); effect(p, MobEffects.RESISTANCE, 260, 2);
                effect(p, MobEffects.LEVITATION, 50, 0); break;
            case 12: // Thor: storm strength
                effect(p, MobEffects.STRENGTH, 240, 2); effect(p, MobEffects.JUMP_BOOST, 260, 3);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 13: // Captain America: shield defense
                effect(p, MobEffects.RESISTANCE, 280, 2); effect(p, MobEffects.ABSORPTION, 220, 2);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 14: // Black Widow: stealth
                effect(p, MobEffects.INVISIBILITY, 140, 0); effect(p, MobEffects.SPEED, 240, 2);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 15: // Hawkeye: precision focus
                effect(p, MobEffects.NIGHT_VISION, 300, 0); effect(p, MobEffects.HASTE, 240, 2);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 16: // Doctor Strange: mystic shield
                effect(p, MobEffects.ABSORPTION, 280, 3); effect(p, MobEffects.LEVITATION, 60, 0);
                effect(p, MobEffects.NIGHT_VISION, 240, 0); break;
            case 17: // Black Panther: kinetic suit
                effect(p, MobEffects.SPEED, 260, 3); effect(p, MobEffects.RESISTANCE, 220, 2); break;
            case 18: // Captain Marvel: photon flight
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.FIRE_RESISTANCE, 260, 0);
                effect(p, MobEffects.STRENGTH, 220, 1); break;
            case 19: // Scarlet Witch: chaos energy
                effect(p, MobEffects.LEVITATION, 70, 1); effect(p, MobEffects.ABSORPTION, 280, 3);
                effect(p, MobEffects.REGENERATION, 180, 1); break;
            case 20: // Vision: phase shift
                effect(p, MobEffects.INVISIBILITY, 120, 0); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.LEVITATION, 50, 0); break;
            case 21: // Ant-Man: Pym mobility
                effect(p, MobEffects.SPEED, 280, 3); effect(p, MobEffects.JUMP_BOOST, 260, 3); break;
            case 22: // Wasp: wing burst
                effect(p, MobEffects.JUMP_BOOST, 280, 4); effect(p, MobEffects.SPEED, 240, 2);
                effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 23: // Falcon: aerial maneuver
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.SPEED, 220, 2); break;
            case 24: // Winter Soldier: tactical armor
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 25: // Star-Lord: jet boots
                effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.FIRE_RESISTANCE, 220, 0);
                effect(p, MobEffects.SPEED, 220, 1); break;
            case 26: // Gamora: agile warrior
                effect(p, MobEffects.SPEED, 260, 3); effect(p, MobEffects.STRENGTH, 220, 1); break;
            case 27: // Rocket: gadget mode
                effect(p, MobEffects.HASTE, 260, 2); effect(p, MobEffects.NIGHT_VISION, 260, 0);
                effect(p, MobEffects.SPEED, 200, 1); break;
            case 28: // Groot: living tree recovery
                effect(p, MobEffects.REGENERATION, 280, 2); effect(p, MobEffects.RESISTANCE, 260, 2);
                effect(p, MobEffects.WATER_BREATHING, 220, 0); break;
            case 29: // Daredevil: heightened senses
                effect(p, MobEffects.NIGHT_VISION, 300, 0); effect(p, MobEffects.SPEED, 240, 2);
                effect(p, MobEffects.HASTE, 180, 1); break;
            case 30: // Professor X: psychic barrier
                effect(p, MobEffects.ABSORPTION, 300, 3); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.LEVITATION, 40, 0); break;
            case 31: // Storm: weather flight
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.SPEED, 200, 1); break;
            case 32: // Cyclops: optic focus
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.HASTE, 260, 2);
                effect(p, MobEffects.NIGHT_VISION, 240, 0); break;
            case 33: // Thanos: titan power
                effect(p, MobEffects.STRENGTH, 280, 3); effect(p, MobEffects.RESISTANCE, 280, 3);
                effect(p, MobEffects.ABSORPTION, 260, 3); break;
            case 34: // Loki: illusion step
                blinkForward(p, slot == 3 ? 10.0D : 5.0D);
                effect(p, MobEffects.INVISIBILITY, 120, 0); effect(p, MobEffects.SPEED, 180, 2); break;
            case 35: // Ultron: machine core
                effect(p, MobEffects.RESISTANCE, 280, 2); effect(p, MobEffects.HASTE, 260, 2);
                effect(p, MobEffects.NIGHT_VISION, 280, 0); break;
            case 36: // Red Skull: tactical command
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.RESISTANCE, 240, 1);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 37: // Green Goblin: glider burst
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.SPEED, 240, 2);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 38: // Doctor Doom: arcane armor
                effect(p, MobEffects.RESISTANCE, 300, 3); effect(p, MobEffects.ABSORPTION, 260, 3);
                effect(p, MobEffects.LEVITATION, 50, 0); break;
            case 39: // Magneto: magnetic lift
                effect(p, MobEffects.LEVITATION, 80, 1); effect(p, MobEffects.ABSORPTION, 260, 2);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 40: // Venom: symbiote adaptation
                effect(p, MobEffects.STRENGTH, 240, 2); effect(p, MobEffects.REGENERATION, 260, 2);
                effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 41: // Kingpin: heavy defense
                effect(p, MobEffects.STRENGTH, 240, 2); effect(p, MobEffects.RESISTANCE, 280, 2); break;
            case 42: // Ebony Maw: telekinetic float
                effect(p, MobEffects.LEVITATION, 90, 1); effect(p, MobEffects.ABSORPTION, 260, 2);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 43: // Corvus Glaive: agile defense
                effect(p, MobEffects.SPEED, 260, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.RESISTANCE, 180, 1); break;
            case 44: // Ronan: cosmic armor
                effect(p, MobEffects.RESISTANCE, 280, 2); effect(p, MobEffects.FIRE_RESISTANCE, 260, 0);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 45: // Killmonger: panther agility
                effect(p, MobEffects.SPEED, 260, 3); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 46: // Mysterio: illusion cloak
                effect(p, MobEffects.INVISIBILITY, 180, 0); effect(p, MobEffects.NIGHT_VISION, 280, 0);
                effect(p, MobEffects.ABSORPTION, 220, 2); break;
            case 47: // Vulture: winged leap
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.SPEED, 220, 2); break;
            case 48: // Hela: Asgardian vitality
                effect(p, MobEffects.REGENERATION, 260, 2); effect(p, MobEffects.STRENGTH, 220, 2);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 49: // Baron Zemo: tactical focus
                effect(p, MobEffects.SPEED, 220, 1); effect(p, MobEffects.HASTE, 240, 2);
                effect(p, MobEffects.NIGHT_VISION, 240, 0); break;
            case 50: // Kang: temporal displacement
                blinkForward(p, slot == 3 ? 12.0D : 6.0D);
                effect(p, MobEffects.SPEED, 240, 3); effect(p, MobEffects.ABSORPTION, 180, 2); break;
            case 51: // Apocalypse: adaptive armor
                effect(p, MobEffects.RESISTANCE, 300, 3); effect(p, MobEffects.REGENERATION, 240, 2);
                effect(p, MobEffects.STRENGTH, 220, 2); break;
            case 52: // Mystique: disguise
                effect(p, MobEffects.INVISIBILITY, 180, 0); effect(p, MobEffects.SPEED, 240, 2);
                effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 53: // Abomination: gamma durability
                effect(p, MobEffects.STRENGTH, 260, 2); effect(p, MobEffects.RESISTANCE, 280, 2);
                effect(p, MobEffects.REGENERATION, 220, 1); break;
            case 54: // Reed Richards: elastic mobility / extended reach
                effect(p, MobEffects.SPEED, slot == 3 ? 360 : 220, slot == 3 ? 2 : 1);
                effect(p, MobEffects.JUMP_BOOST, 180, 1); break;
            case 55: // Sue Storm: force-field / protective dome
                effect(p, MobEffects.RESISTANCE, slot == 3 ? 360 : 240, slot == 3 ? 3 : 1);
                effect(p, MobEffects.ABSORPTION, slot == 3 ? 300 : 180, 2); break;
            case 56: // Johnny Storm: flame flight
                effect(p, MobEffects.FIRE_RESISTANCE, 360, 0);
                effect(p, MobEffects.JUMP_BOOST, slot == 3 ? 300 : 200, slot == 3 ? 4 : 2);
                effect(p, MobEffects.SPEED, 220, 1); break;
            case 57: // Ben Grimm: rocky durability
                effect(p, MobEffects.RESISTANCE, slot == 3 ? 360 : 240, slot == 3 ? 3 : 1);
                effect(p, MobEffects.STRENGTH, 220, 1); break;
            case 58: // Jean Grey: telekinetic lift / Phoenix focus
                effect(p, MobEffects.LEVITATION, slot == 3 ? 90 : 45, slot == 3 ? 1 : 0);
                effect(p, MobEffects.ABSORPTION, 240, slot == 3 ? 3 : 1);
                effect(p, MobEffects.REGENERATION, 180, 1); break;
            case 59: // Beast: acrobatic movement
                effect(p, MobEffects.SPEED, 260, 2); effect(p, MobEffects.JUMP_BOOST, 260, 3); break;
            case 60: // Iceman: frost field
                effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.SLOWNESS, 100, 0);
                effect(p, MobEffects.WATER_BREATHING, 240, 0); break;
            case 61: // Angel: aerial burst
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.JUMP_BOOST, 240, 0);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 62: // Nightcrawler: bamf-style blink and evasive movement
                blinkForward(p, slot == 3 ? 12.0D : 6.0D);
                effect(p, MobEffects.INVISIBILITY, 50, 0); effect(p, MobEffects.SPEED, 100, 2); break;
            case 63: // Colossus: organic steel
                effect(p, MobEffects.RESISTANCE, slot == 3 ? 400 : 260, slot == 3 ? 3 : 2);
                effect(p, MobEffects.STRENGTH, 240, 1); break;
            case 64: // Kitty Pryde: phasing
                effect(p, MobEffects.INVISIBILITY, slot == 3 ? 180 : 100, 0);
                effect(p, MobEffects.SPEED, 220, 2); effect(p, MobEffects.RESISTANCE, 100, 1); break;
            case 65: // Rogue: temporary power surge
                effect(p, MobEffects.ABSORPTION, 300, 3); effect(p, MobEffects.STRENGTH, 240, 2); break;
            case 66: // Gambit: kinetic charge
                effect(p, MobEffects.HASTE, 300, 2); effect(p, MobEffects.SPEED, 220, 2); break;
            case 67: // Jubilee: energy flare
                effect(p, MobEffects.HASTE, 240, 2); effect(p, MobEffects.FIRE_RESISTANCE, 220, 0);
                effect(p, MobEffects.NIGHT_VISION, 180, 0); break;
            case 68: // Bishop: energy absorption
                effect(p, MobEffects.ABSORPTION, 320, 3); effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 69: // Cable: future-tech combat focus
                effect(p, MobEffects.STRENGTH, 240, 1); effect(p, MobEffects.NIGHT_VISION, 300, 0);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 70: // Psylocke: psychic stealth
                effect(p, MobEffects.INVISIBILITY, 100, 0); effect(p, MobEffects.STRENGTH, 180, 1);
                effect(p, MobEffects.SPEED, 220, 2); break;
            case 71: // Emma Frost: diamond form
                effect(p, MobEffects.RESISTANCE, slot == 3 ? 400 : 260, slot == 3 ? 3 : 2);
                effect(p, MobEffects.ABSORPTION, 260, 2); break;
            case 72: // Banshee: sonic flight
                effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.JUMP_BOOST, 220, 0);
                effect(p, MobEffects.SPEED, 200, 1); break;
            case 73: // Sunfire: solar flare
                effect(p, MobEffects.FIRE_RESISTANCE, 320, 0); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 74: // Forge: tactical invention
                effect(p, MobEffects.HASTE, 300, 2); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 260, 0); break;
            case 75: // Polaris: magnetic field
                effect(p, MobEffects.LEVITATION, 60, 0); effect(p, MobEffects.RESISTANCE, 240, 1);
                effect(p, MobEffects.ABSORPTION, 220, 2); break;
            case 76: // Quicksilver: super speed
                effect(p, MobEffects.SPEED, slot == 3 ? 400 : 260, slot == 3 ? 4 : 2);
                effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 77: // Black Knight: enchanted defense
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.STRENGTH, 220, 1); break;
            case 78: // She-Hulk: gamma strength
                effect(p, MobEffects.STRENGTH, slot == 3 ? 360 : 240, 2);
                effect(p, MobEffects.REGENERATION, 220, 1); break;
            case 79: // War Machine: armored combat mode
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 80: // White Vision: phase core
                effect(p, MobEffects.INVISIBILITY, 100, 0); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 260, 0); break;
            case 81: // Shang-Chi: martial focus
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.SPEED, 260, 2);
                effect(p, MobEffects.HASTE, 220, 1); break;
            case 82: // Moon Knight: lunar recovery
                effect(p, MobEffects.REGENERATION, 240, 2); effect(p, MobEffects.NIGHT_VISION, 300, 0);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 83: // Ms. Marvel: embiggen
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 84: // Spectrum: light form
                effect(p, MobEffects.SPEED, 260, 2); effect(p, MobEffects.INVISIBILITY, 70, 0);
                effect(p, MobEffects.FIRE_RESISTANCE, 220, 0); break;
            case 85: // Wonder Man: ionic energy
                effect(p, MobEffects.STRENGTH, 260, 2); effect(p, MobEffects.RESISTANCE, 240, 2); break;
            case 86: // Hercules: Olympian strength
                effect(p, MobEffects.STRENGTH, 300, 2); effect(p, MobEffects.RESISTANCE, 260, 1);
                effect(p, MobEffects.JUMP_BOOST, 180, 2); break;
            case 87: // Sersi: transmutation-like resilience
                effect(p, MobEffects.RESISTANCE, 240, 1); effect(p, MobEffects.REGENERATION, 220, 1);
                effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 88: // Makkari: Eternal speed
                effect(p, MobEffects.SPEED, 320, 3); effect(p, MobEffects.JUMP_BOOST, 220, 2); break;
            case 89: // Druig: mental focus
                effect(p, MobEffects.ABSORPTION, 260, 2); effect(p, MobEffects.NIGHT_VISION, 260, 0); break;
            case 90: // Phastos: engineering mode
                effect(p, MobEffects.HASTE, 320, 2); effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 91: // Gilgamesh: heavy strength
                effect(p, MobEffects.STRENGTH, 280, 2); effect(p, MobEffects.RESISTANCE, 260, 2); break;
            case 92: // Echo: heightened perception
                effect(p, MobEffects.NIGHT_VISION, 300, 0); effect(p, MobEffects.SPEED, 220, 2);
                effect(p, MobEffects.HASTE, 180, 1); break;
            case 93: // America Chavez: star-step
                blinkForward(p, slot == 3 ? 14.0D : 7.0D);
                effect(p, MobEffects.STRENGTH, 180, 1); effect(p, MobEffects.RESISTANCE, 180, 1); break;
            case 94: // Rescue: powered armor
                effect(p, MobEffects.JUMP_BOOST, 260, 3); effect(p, MobEffects.RESISTANCE, 240, 1);
                effect(p, MobEffects.JUMP_BOOST, 220, 0); break;
            case 95: // Doctor Octopus: mechanical harness
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.HASTE, 280, 2);
                effect(p, MobEffects.RESISTANCE, 180, 1); break;
            case 96: // Sandman: shifting sand body
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.JUMP_BOOST, 220, 2);
                effect(p, MobEffects.SLOWNESS, 80, 0); break;
            case 97: // Electro: charged movement
                effect(p, MobEffects.SPEED, 260, 3); effect(p, MobEffects.HASTE, 220, 2);
                effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 98: // Lizard: regenerative mutation
                effect(p, MobEffects.REGENERATION, 300, 2); effect(p, MobEffects.JUMP_BOOST, 220, 2);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 99: // Kraven: hunter senses
                effect(p, MobEffects.SPEED, 240, 2); effect(p, MobEffects.NIGHT_VISION, 300, 0);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 100: // Rhino: armored charge
                effect(p, MobEffects.RESISTANCE, 300, 3); effect(p, MobEffects.STRENGTH, 220, 2);
                effect(p, MobEffects.SPEED, 120, 1); break;
            case 101: // Classic Mysterio: illusion cloak
                effect(p, MobEffects.INVISIBILITY, 180, 0); effect(p, MobEffects.NIGHT_VISION, 260, 0);
                effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 102: // Classic Kingpin: overwhelming presence
                effect(p, MobEffects.STRENGTH, 240, 2); effect(p, MobEffects.RESISTANCE, 260, 2); break;
            case 103: // Bullseye: precision focus
                effect(p, MobEffects.HASTE, 240, 2); effect(p, MobEffects.NIGHT_VISION, 280, 0);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 104: // Purple Man: disorienting aura
                effect(p, MobEffects.INVISIBILITY, 100, 0); effect(p, MobEffects.ABSORPTION, 240, 2);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 105: // Dormammu: dark dimension
                effect(p, MobEffects.LEVITATION, 80, 1); effect(p, MobEffects.FIRE_RESISTANCE, 300, 0);
                effect(p, MobEffects.ABSORPTION, 240, 3); break;
            case 106: // Baron Mordo: mystic barrier
                effect(p, MobEffects.ABSORPTION, 260, 3); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 107: // Mephisto: infernal renewal
                effect(p, MobEffects.FIRE_RESISTANCE, 300, 0); effect(p, MobEffects.REGENERATION, 240, 2);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 108: // Annihilus: cosmic flight burst
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.SPEED, 180, 1); break;
            case 109: // Molecule Man: molecular field
                effect(p, MobEffects.LEVITATION, 60, 0); effect(p, MobEffects.ABSORPTION, 300, 3);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 110: // Klaw: sonic energy
                effect(p, MobEffects.HASTE, 280, 2); effect(p, MobEffects.SPEED, 220, 2);
                effect(p, MobEffects.STRENGTH, 160, 0); break;
            case 111: // Crossbones: combat armor
                effect(p, MobEffects.RESISTANCE, 260, 2); effect(p, MobEffects.STRENGTH, 220, 1); break;
            case 112: // Taskmaster: copied combat reflexes
                effect(p, MobEffects.HASTE, 260, 2); effect(p, MobEffects.SPEED, 220, 2);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 113: // Ghost: phasing cloak
                effect(p, MobEffects.INVISIBILITY, 180, 0); effect(p, MobEffects.SPEED, 220, 2);
                effect(p, MobEffects.RESISTANCE, 160, 1); break;
            case 114: // Yellowjacket: miniature mobility
                effect(p, MobEffects.SPEED, 300, 3); effect(p, MobEffects.JUMP_BOOST, 260, 3);
                effect(p, MobEffects.INVISIBILITY, 60, 0); break;
            case 115: // Classic Abomination: gamma force
                effect(p, MobEffects.STRENGTH, 260, 2); effect(p, MobEffects.RESISTANCE, 280, 2);
                effect(p, MobEffects.REGENERATION, 180, 1); break;
            case 116: // Leader: enhanced intellect
                effect(p, MobEffects.NIGHT_VISION, 300, 0); effect(p, MobEffects.HASTE, 260, 2);
                effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 117: // MODOK: hover chair
                effect(p, MobEffects.LEVITATION, 70, 0); effect(p, MobEffects.RESISTANCE, 240, 1);
                effect(p, MobEffects.ABSORPTION, 220, 2); break;
            case 118: // Mandarin: ten-ring energy
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.FIRE_RESISTANCE, 260, 0);
                effect(p, MobEffects.ABSORPTION, 220, 2); break;
            case 119: // Whiplash: energized cables
                effect(p, MobEffects.HASTE, 280, 2); effect(p, MobEffects.SPEED, 220, 1);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 120: // Justin Hammer: tech support suit
                effect(p, MobEffects.RESISTANCE, 220, 1); effect(p, MobEffects.HASTE, 240, 1);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 121: // Enchantress: enchantment cloak
                effect(p, MobEffects.INVISIBILITY, 160, 0); effect(p, MobEffects.ABSORPTION, 260, 2);
                effect(p, MobEffects.REGENERATION, 180, 1); break;
            case 122: // Executioner: enchanted strength
                effect(p, MobEffects.STRENGTH, 260, 2); effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 123: // Surtur: eternal flame
                effect(p, MobEffects.FIRE_RESISTANCE, 360, 0); effect(p, MobEffects.STRENGTH, 260, 2);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 124: // Malekith: dark elf veil
                effect(p, MobEffects.INVISIBILITY, 140, 0); effect(p, MobEffects.NIGHT_VISION, 280, 0);
                effect(p, MobEffects.SPEED, 200, 1); break;
            case 125: // Gorr: shadow necrosword
                effect(p, MobEffects.STRENGTH, 260, 2); effect(p, MobEffects.REGENERATION, 220, 1);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 126: // Super-Skrull: combined powers
                effect(p, MobEffects.STRENGTH, 220, 1); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.FIRE_RESISTANCE, 220, 0); effect(p, MobEffects.JUMP_BOOST, 220, 2); break;
            case 127: // Mole Man: subterranean movement
                effect(p, MobEffects.NIGHT_VISION, 300, 0); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.SPEED, 220, 1); break;
            case 128: // Puppet Master: control focus
                effect(p, MobEffects.ABSORPTION, 260, 2); effect(p, MobEffects.NIGHT_VISION, 240, 0);
                effect(p, MobEffects.INVISIBILITY, 80, 0); break;
            case 129: // Sentinel: machine protocol
                effect(p, MobEffects.RESISTANCE, 300, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 280, 0); break;
            case 130: // Juggernaut: unstoppable momentum
                effect(p, MobEffects.STRENGTH, 300, 3); effect(p, MobEffects.RESISTANCE, 300, 3);
                effect(p, MobEffects.SPEED, 140, 1); break;
            case 131: // Sabretooth: feral recovery
                effect(p, MobEffects.REGENERATION, 280, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.SPEED, 220, 2); break;
            case 132: // Toad: leaping agility
                effect(p, MobEffects.JUMP_BOOST, 300, 4); effect(p, MobEffects.SPEED, 220, 2); break;
            case 133: // Pyro: flame control
                effect(p, MobEffects.FIRE_RESISTANCE, 320, 0); effect(p, MobEffects.STRENGTH, 180, 1);
                effect(p, MobEffects.HASTE, 220, 1); break;
            case 134: // Blob: immovable mass
                effect(p, MobEffects.RESISTANCE, 320, 3); effect(p, MobEffects.ABSORPTION, 240, 2); break;
            case 135: // Lady Deathstrike: adamantium reflexes
                effect(p, MobEffects.SPEED, 240, 2); effect(p, MobEffects.STRENGTH, 220, 1);
                effect(p, MobEffects.RESISTANCE, 180, 1); break;
            case 136: // Omega Red: energy coils
                effect(p, MobEffects.STRENGTH, 220, 2); effect(p, MobEffects.REGENERATION, 220, 1);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 137: // Onslaught: psionic barrier
                effect(p, MobEffects.ABSORPTION, 320, 3); effect(p, MobEffects.RESISTANCE, 260, 2);
                effect(p, MobEffects.LEVITATION, 50, 0); break;
            case 138: // Mister Sinister: genetic adaptation
                effect(p, MobEffects.REGENERATION, 260, 2); effect(p, MobEffects.ABSORPTION, 220, 2);
                effect(p, MobEffects.NIGHT_VISION, 220, 0); break;
            case 139: // Shadow King: astral veil
                effect(p, MobEffects.INVISIBILITY, 180, 0); effect(p, MobEffects.LEVITATION, 50, 0);
                effect(p, MobEffects.ABSORPTION, 220, 2); break;
            case 140: // Hellfire Club: refined power
                effect(p, MobEffects.FIRE_RESISTANCE, 260, 0); effect(p, MobEffects.ABSORPTION, 220, 2);
                effect(p, MobEffects.STRENGTH, 180, 1); break;
            case 141: // A.I.M. Scientist: experimental tech
                effect(p, MobEffects.HASTE, 280, 2); effect(p, MobEffects.NIGHT_VISION, 280, 0);
                effect(p, MobEffects.RESISTANCE, 220, 1); break;
            case 142: // Dormammu dark dimension: empowered form
                effect(p, MobEffects.LEVITATION, 80, 1); effect(p, MobEffects.FIRE_RESISTANCE, 360, 0);
                effect(p, MobEffects.ABSORPTION, 300, 3); break;
            case 143: // High Evolutionary: adaptive evolution
                effect(p, MobEffects.REGENERATION, 260, 2); effect(p, MobEffects.RESISTANCE, 260, 2);
                effect(p, MobEffects.HASTE, 220, 1); break;
            case 144: // The Maker: advanced tech
                effect(p, MobEffects.HASTE, 300, 2); effect(p, MobEffects.SPEED, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 260, 0); break;
            case 145: // Red Hulk: gamma overdrive
                effect(p, MobEffects.STRENGTH, 300, 3); effect(p, MobEffects.FIRE_RESISTANCE, 260, 0);
                effect(p, MobEffects.RESISTANCE, 220, 2); break;
            case 146: // Maestro: gamma mastery
                effect(p, MobEffects.STRENGTH, 300, 3); effect(p, MobEffects.REGENERATION, 240, 2);
                effect(p, MobEffects.RESISTANCE, 260, 2); break;
            case 147: // Collector: cosmic artifact shield
                effect(p, MobEffects.ABSORPTION, 320, 3); effect(p, MobEffects.RESISTANCE, 220, 1);
                effect(p, MobEffects.NIGHT_VISION, 260, 0); break;
            case 148: // Grandmaster: temporal agility
                effect(p, MobEffects.SPEED, 280, 3); effect(p, MobEffects.HASTE, 220, 2);
                effect(p, MobEffects.ABSORPTION, 180, 1); break;
            case 149: // Blackheart: dark regeneration
                effect(p, MobEffects.REGENERATION, 280, 2); effect(p, MobEffects.STRENGTH, 220, 2);
                effect(p, MobEffects.INVISIBILITY, 100, 0); break;
            default:
                applyStableFallback(p, id, slot);
                break;
        }
    }

    private static void applyStableFallback(EntityPlayer p, int id, int slot) {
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

    /** Short server-side blink that only lands on a clear, solid destination. */
    private static void blinkForward(EntityPlayer player, double distance) {
        net.minecraft.util.math.Vec3d eye = player.getPositionEyes(1.0F);
        net.minecraft.util.math.Vec3d look = player.getLook(1.0F);
        net.minecraft.util.math.Vec3d target = player.getPositionVector().addVector(
                look.x * distance, look.y * distance, look.z * distance);
        net.minecraft.util.math.BlockPos feet = new net.minecraft.util.math.BlockPos(target.x, target.y, target.z);
        net.minecraft.util.math.BlockPos head = feet.up();
        if (player.world.isAirBlock(feet) && player.world.isAirBlock(head)
                && !player.world.isAirBlock(feet.down())) {
            player.setPositionAndUpdate(target.x, target.y, target.z);
            player.fallDistance = 0.0F;
        } else {
            // If the destination is obstructed, do not teleport into blocks.
            player.motionX = look.x * 0.65D;
            player.motionY = Math.max(0.15D, look.y * 0.35D);
            player.motionZ = look.z * 0.65D;
            player.velocityChanged = true;
        }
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
