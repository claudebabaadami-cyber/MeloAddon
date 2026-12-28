package com.melo.superheroes.network;

import com.melo.superheroes.roster.HeroRoster;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Server-authoritative active ability layer for the complete roster.
 * Abilities interact with targets, movement and the world instead of relying
 * solely on potion-effect bundles. Character names select their power family.
 */
public final class HeroAbilityEngine {
    private HeroAbilityEngine() {}

    public static boolean activate(EntityPlayer player, int heroId, int slot) {
        if (player == null || player.world.isRemote || slot < 1 || slot > 3) return false;
        String name = HeroRoster.getName(heroId).toLowerCase(Locale.ROOT);
        float damage = slot == 3 ? 12.0F : (slot == 2 ? 7.0F : 4.5F);
        double radius = slot == 3 ? 7.0D : (slot == 2 ? 5.0D : 3.5D);

        // Additional X-Men profiles with characteristic movement/control powers.
        if (name.equals("magik") || name.equals("blink")) {
            EntityLivingBase target = lookTarget(player, 20.0D);
            if (target != null && slot > 1) { blinkBehind(player, target); hit(player, target, damage); }
            else blinkSafeForward(player, slot == 3 ? 14.0D : 7.0D);
            add(player, MobEffects.INVISIBILITY, slot == 3 ? 120 : 60, 0);
            add(player, MobEffects.RESISTANCE, 100, 1);
            return true;
        }
        if (name.equals("havok") || name.equals("dazzler") || name.equals("sunspot")
                || name.equals("magma") || name.equals("rachel summers")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 30.0D : 22.0D);
            if (target != null) {
                hit(player, target, damage + 3.0F);
                if (name.equals("magma") || name.equals("sunspot")) target.setFire(slot == 3 ? 8 : 4);
                else add(target, MobEffects.SLOWNESS, 90, 1);
            } else shockwave(player, radius, damage, 0.8D);
            add(player, MobEffects.RESISTANCE, 120, 1);
            return true;
        }
        if (name.equals("domino") || name.equals("longshot")) {
            add(player, MobEffects.SPEED, 200, 2);
            add(player, MobEffects.RESISTANCE, 120, 1);
            EntityLivingBase target = lookTarget(player, 20.0D);
            if (target != null && slot == 3) { hit(player, target, damage + 2.0F); add(target, MobEffects.BLINDNESS, 60, 0); }
            return true;
        }
        if (name.equals("x-23") || name.equals("warpath") || name.equals("wolfsbane")
                || name.equals("shatterstar") || name.equals("fantomex")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (target != null) { lunge(player, target, slot == 3 ? 1.45D : 0.9D); hit(player, target, damage + 3.0F); }
            else dash(player, 0.75D);
            add(player, MobEffects.REGENERATION, 160, 1);
            add(player, MobEffects.SPEED, 140, 2);
            return true;
        }
        if (name.equals("cannonball") || name.equals("northstar") || name.equals("aurora")) {
            dash(player, slot == 3 ? 1.75D : 1.1D);
            add(player, MobEffects.JUMP_BOOST, 180, 3);
            add(player, MobEffects.RESISTANCE, 100, 1);
            EntityLivingBase target = lookTarget(player, 6.0D);
            if (target != null) hit(player, target, damage + 2.0F);
            return true;
        }
        if (name.equals("siryn")) {
            shockwave(player, radius + 2.0D, damage + 2.0F, 1.0D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 2.0D))
                if (target != player) add(target, MobEffects.WEAKNESS, 120, 1);
            return true;
        }
        if (name.equals("strong guy") || name.equals("ares")) {
            add(player, MobEffects.STRENGTH, 200, 2);
            add(player, MobEffects.RESISTANCE, 200, 2);
            shockwave(player, radius + 1.0D, damage + 3.0F, 1.35D);
            return true;
        }
        if (name.equals("multiple man")) {
            add(player, MobEffects.SPEED, 180, 2);
            add(player, MobEffects.RESISTANCE, 120, 1);
            shockwave(player, radius, damage, 0.85D);
            return true;
        }
        if (name.equals("quake") || name.equals("graviton")) {
            shockwave(player, radius + 2.0D, damage + 2.0F, 1.25D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 2.0D))
                if (target != player) add(target, MobEffects.LEVITATION, slot == 3 ? 60 : 30, 0);
            return true;
        }

        // Named antagonist signatures with direct combat, movement and control interactions.
        if (name.equals("kang the conqueror")) {
            add(player, MobEffects.SPEED, slot == 3 ? 260 : 180, slot == 3 ? 3 : 2);
            add(player, MobEffects.RESISTANCE, 140, 1);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 2.0D))
                if (target != player) add(target, MobEffects.SLOWNESS, slot == 3 ? 180 : 100, 3);
            return true;
        }
        if (name.equals("ultron") || name.equals("sentinel")) {
            add(player, MobEffects.RESISTANCE, slot == 3 ? 300 : 180, 2);
            add(player, MobEffects.STRENGTH, 180, 1);
            shockwave(player, radius + 1.0D, damage + 2.0F, 1.1D);
            return true;
        }
        if (name.equals("mysterio") || name.equals("mysterio (classic)")) {
            add(player, MobEffects.INVISIBILITY, slot == 3 ? 180 : 100, 0);
            EntityLivingBase target = lookTarget(player, 18.0D);
            if (target != null) {
                add(target, MobEffects.BLINDNESS, slot == 3 ? 120 : 70, 0);
                add(target, MobEffects.SLOWNESS, 100, 1);
                if (slot == 3) hit(player, target, damage);
            }
            return true;
        }
        if (name.equals("enchantress") || name.equals("purple man") || name.equals("druig")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 26.0D : 18.0D);
            if (target != null) {
                add(target, MobEffects.SLOWNESS, slot == 3 ? 220 : 140, 4);
                add(target, MobEffects.WEAKNESS, 160, 2);
            }
            add(player, MobEffects.ABSORPTION, 160, 2);
            return true;
        }
        if (name.equals("apocalypse") || name.equals("onslaught")) {
            telekinesis(player, radius + 3.0D, slot == 3 ? 1.5D : 0.9D, true);
            add(player, MobEffects.STRENGTH, 220, 2);
            add(player, MobEffects.RESISTANCE, 220, 2);
            return true;
        }
        if (name.equals("molecule man")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 28.0D : 20.0D);
            if (target != null) {
                target.motionY = Math.max(target.motionY, slot == 3 ? 1.15D : 0.7D);
                target.velocityChanged = true;
                hit(player, target, damage + 2.0F);
            } else telekinesis(player, radius + 2.0D, 0.8D, true);
            add(player, MobEffects.RESISTANCE, 160, 2);
            return true;
        }
        if (name.equals("annihilus")) {
            shockwave(player, radius + 2.0D, damage + 3.0F, 1.2D);
            add(player, MobEffects.STRENGTH, 180, 2);
            add(player, MobEffects.RESISTANCE, 180, 1);
            return true;
        }
        if (name.equals("dormammu") || name.equals("dormammu (dark dimension)") || name.equals("mephisto")
                || name.equals("mephisto (classic)") || name.equals("blackheart")) {
            telekinesis(player, radius + 2.0D, slot == 3 ? 1.3D : 0.8D, true);
            add(player, MobEffects.FIRE_RESISTANCE, 220, 0);
            add(player, MobEffects.ABSORPTION, 180, 2);
            EntityLivingBase target = lookTarget(player, 22.0D);
            if (target != null) { hit(player, target, damage + 2.0F); target.setFire(slot == 3 ? 8 : 4); }
            return true;
        }
        if (name.equals("modok") || name.equals("leader")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 26.0D : 18.0D);
            if (target != null) { add(target, MobEffects.SLOWNESS, 160, 3); add(target, MobEffects.WEAKNESS, 140, 2); }
            add(player, MobEffects.NIGHT_VISION, 220, 0);
            add(player, MobEffects.RESISTANCE, 160, 1);
            return true;
        }
        if (name.equals("taskmaster")) {
            EntityLivingBase target = lookTarget(player, 6.0D);
            if (target != null) { lunge(player, target, slot == 3 ? 1.25D : 0.8D); hit(player, target, damage + 2.0F); }
            add(player, MobEffects.RESISTANCE, 160, 1);
            add(player, MobEffects.SPEED, 160, 1);
            return true;
        }

        // Added roster identities receive named mechanics rather than only generic buffs.
        if (name.equals("black bolt")) {
            shockwave(player, radius + 3.0D, damage + 4.0F, slot == 3 ? 1.8D : 1.1D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 3.0D))
                if (target != player) add(target, MobEffects.WEAKNESS, 120, 2);
            return true;
        }
        if (name.equals("namor")) {
            add(player, MobEffects.WATER_BREATHING, 260, 0);
            add(player, MobEffects.STRENGTH, 200, 2);
            add(player, MobEffects.RESISTANCE, 180, 1);
            shockwave(player, radius, damage, 1.0D);
            return true;
        }
        if (name.equals("medusa")) {
            telekinesis(player, radius + 2.0D, slot == 3 ? 1.25D : 0.75D, true);
            EntityLivingBase target = lookTarget(player, 16.0D);
            if (target != null) { hit(player, target, damage); add(target, MobEffects.SLOWNESS, 120, 2); }
            return true;
        }
        if (name.equals("crystal")) {
            if (slot == 1) add(player, MobEffects.FIRE_RESISTANCE, 200, 0);
            else if (slot == 2) { add(player, MobEffects.JUMP_BOOST, 180, 3); add(player, MobEffects.RESISTANCE, 120, 1); }
            else { shockwave(player, radius + 1.0D, damage + 2.0F, 1.2D); add(player, MobEffects.WATER_BREATHING, 220, 0); }
            return true;
        }
        if (name.equals("lockjaw") || name.equals("america chavez")) {
            EntityLivingBase target = lookTarget(player, 20.0D);
            if (target != null && slot > 1) blinkBehind(player, target);
            else blinkSafeForward(player, slot == 3 ? 14.0D : 7.0D);
            add(player, MobEffects.RESISTANCE, 120, 1);
            return true;
        }
        if (name.equals("silver surfer") || name.equals("nova") || name.equals("blue marvel") || name.equals("hyperion")) {
            dash(player, slot == 3 ? 1.85D : 1.25D);
            add(player, MobEffects.RESISTANCE, 160, slot == 3 ? 2 : 1);
            add(player, MobEffects.FIRE_RESISTANCE, 180, 0);
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (target != null) hit(player, target, damage + 2.0F);
            return true;
        }
        if (name.equals("adam warlock")) {
            telekinesis(player, radius + 2.0D, slot == 3 ? 1.25D : 0.7D, false);
            add(player, MobEffects.REGENERATION, 220, 2);
            add(player, MobEffects.ABSORPTION, 220, 3);
            return true;
        }
        if (name.equals("drax") || name.equals("korg") || name.equals("red guardian")) {
            shockwave(player, radius + 1.0D, damage + 2.0F, slot == 3 ? 1.45D : 0.95D);
            add(player, MobEffects.RESISTANCE, 180, 2);
            return true;
        }
        if (name.equals("mantis")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 24.0D : 16.0D);
            if (target != null) {
                add(target, MobEffects.SLOWNESS, slot == 3 ? 220 : 140, 4);
                add(target, MobEffects.WEAKNESS, 180, 1);
            }
            add(player, MobEffects.REGENERATION, 140, 1);
            return true;
        }
        if (name.equals("yondu")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 32.0D : 24.0D);
            if (target != null) { hit(player, target, damage + 3.0F); add(target, MobEffects.SLOWNESS, 80, 1); }
            add(player, MobEffects.NIGHT_VISION, 160, 0);
            return true;
        }
        if (name.equals("shuri") || name.equals("valeria richards")) {
            add(player, MobEffects.HASTE, 240, 2);
            add(player, MobEffects.RESISTANCE, 160, 1);
            add(player, MobEffects.NIGHT_VISION, 220, 0);
            return true;
        }
        if (name.equals("iron fist") || name.equals("patriot")) {
            EntityLivingBase target = lookTarget(player, 5.0D);
            if (target != null) { lunge(player, target, slot == 3 ? 1.25D : 0.8D); hit(player, target, damage + 3.0F); }
            add(player, MobEffects.STRENGTH, 160, 2);
            add(player, MobEffects.SPEED, 140, 1);
            return true;
        }
        if (name.equals("luke cage") || name.equals("tombstone")) {
            add(player, MobEffects.RESISTANCE, slot == 3 ? 300 : 200, 3);
            add(player, MobEffects.STRENGTH, 180, 2);
            shockwave(player, radius, damage, 1.0D);
            return true;
        }
        if (name.equals("jessica jones") || name.equals("punisher")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 24.0D : 16.0D);
            if (target != null) { hit(player, target, damage + 2.0F); lunge(player, target, 0.7D); }
            add(player, MobEffects.RESISTANCE, 120, 1);
            add(player, MobEffects.NIGHT_VISION, 160, 0);
            return true;
        }
        if (name.equals("ghost rider")) {
            shockwave(player, radius + 2.0D, damage + 3.0F, 1.1D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 2.0D))
                if (target != player) target.setFire(slot == 3 ? 9 : 5);
            add(player, MobEffects.FIRE_RESISTANCE, 220, 0);
            return true;
        }
        if (name.equals("blade") || name.equals("morbius")) {
            EntityLivingBase target = lookTarget(player, 6.0D);
            if (target != null) { lunge(player, target, slot == 3 ? 1.35D : 0.9D); hit(player, target, damage + 2.0F); }
            add(player, MobEffects.REGENERATION, 160, 1);
            add(player, MobEffects.NIGHT_VISION, 220, 0);
            return true;
        }
        if (name.equals("squirrel girl")) {
            shockwave(player, radius + 1.0D, damage, 0.85D);
            add(player, MobEffects.SPEED, 180, 2);
            add(player, MobEffects.JUMP_BOOST, 180, 2);
            return true;
        }
        if (name.equals("wiccan") || name.equals("franklin richards")) {
            telekinesis(player, radius + 3.0D, slot == 3 ? 1.5D : 0.85D, true);
            add(player, MobEffects.ABSORPTION, 200, 3);
            add(player, MobEffects.REGENERATION, 160, 2);
            return true;
        }
        if (name.equals("hulkling")) {
            add(player, MobEffects.RESISTANCE, 200, 2);
            add(player, MobEffects.STRENGTH, 180, 2);
            add(player, MobEffects.REGENERATION, 180, 1);
            return true;
        }
        if (name.equals("black cat")) {
            blinkSafeForward(player, slot == 3 ? 12.0D : 6.0D);
            add(player, MobEffects.INVISIBILITY, 100, 0);
            add(player, MobEffects.SPEED, 160, 2);
            return true;
        }
        if (name.equals("silk")) {
            if (slot == 3) SpiderWebMechanics.attachToWall(player);
            else if (slot == 2) SpiderWebMechanics.webPull(player);
            else { EntityLivingBase target = lookTarget(player, 16.0D); if (target != null) { hit(player, target, damage); pullToward(player, target, 0.8D); } else SpiderWebMechanics.webPull(player); }
            return true;
        }
        if (name.equals("prowler") || name.equals("chameleon") || name.equals("madame masque")) {
            add(player, MobEffects.INVISIBILITY, slot == 3 ? 180 : 100, 0);
            add(player, MobEffects.SPEED, 160, 2);
            EntityLivingBase target = lookTarget(player, 5.0D);
            if (target != null && slot == 3) { blinkBehind(player, target); hit(player, target, damage); }
            return true;
        }
        if (name.equals("kraven (classic)") || name.equals("kraven the hunter")) {
            EntityLivingBase target = lookTarget(player, 20.0D);
            if (target != null) { hit(player, target, damage + 3.0F); add(target, MobEffects.WEAKNESS, 100, 1); lunge(player, target, 0.9D); }
            add(player, MobEffects.SPEED, 180, 2);
            add(player, MobEffects.NIGHT_VISION, 180, 0);
            return true;
        }
        if (name.equals("scorpion")) {
            EntityLivingBase target = lookTarget(player, 16.0D);
            if (target != null) { hit(player, target, damage); add(target, MobEffects.POISON, slot == 3 ? 160 : 100, 1); }
            add(player, MobEffects.RESISTANCE, 140, 1);
            return true;
        }
        if (name.equals("hobgoblin")) {
            dash(player, slot == 3 ? 1.45D : 0.9D);
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (target != null) { hit(player, target, damage + 2.0F); target.setFire(slot == 3 ? 7 : 4); }
            add(player, MobEffects.JUMP_BOOST, 180, 2);
            return true;
        }

        // Explicit mutant signature kits: each branch performs a different world interaction.
        if (name.equals("professor x") || name.equals("emma frost") || name.equals("shadow king")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 30.0D : 22.0D);
            if (target != null) {
                add(target, MobEffects.SLOWNESS, slot == 3 ? 180 : 100, slot == 3 ? 5 : 3);
                add(target, MobEffects.WEAKNESS, 120, 2);
                add(player, MobEffects.ABSORPTION, 180, 2);
            } else add(player, MobEffects.NIGHT_VISION, 180, 0);
            return true;
        }
        if (name.equals("jean grey") || name.equals("psylocke") || name.equals("onslaught")) {
            telekinesis(player, radius + 2.0D, slot == 3 ? 1.35D : 0.8D, true);
            EntityLivingBase target = lookTarget(player, 20.0D);
            if (target != null) {
                hit(player, target, damage);
                add(target, MobEffects.LEVITATION, slot == 3 ? 70 : 35, 0);
            }
            add(player, MobEffects.ABSORPTION, 140, slot == 3 ? 3 : 1);
            return true;
        }
        if (name.equals("kitty pryde") || name.equals("ghost")) {
            blinkSafeForward(player, slot == 3 ? 12.0D : 6.0D);
            add(player, MobEffects.INVISIBILITY, slot == 3 ? 140 : 80, 0);
            add(player, MobEffects.RESISTANCE, 80, 1);
            return true;
        }
        if (name.equals("nightcrawler")) {
            EntityLivingBase target = lookTarget(player, 22.0D);
            if (target != null) {
                blinkBehind(player, target);
                hit(player, target, damage + 2.0F);
                lunge(player, target, slot == 3 ? 1.5D : 0.95D);
            } else blinkSafeForward(player, slot == 3 ? 14.0D : 7.0D);
            add(player, MobEffects.INVISIBILITY, 35, 0);
            return true;
        }
        if (name.equals("colossus") || name.equals("ben grimm") || name.equals("red hulk")) {
            add(player, MobEffects.RESISTANCE, slot == 3 ? 300 : 180, slot == 3 ? 3 : 2);
            add(player, MobEffects.STRENGTH, slot == 3 ? 240 : 160, 2);
            shockwave(player, radius + 1.0D, damage + 3.0F, slot == 3 ? 1.6D : 1.0D);
            return true;
        }
        if (name.equals("beast")) {
            dash(player, slot == 3 ? 1.45D : 0.9D);
            EntityLivingBase target = lookTarget(player, 5.5D);
            if (target != null) { hit(player, target, damage); lunge(player, target, 0.85D); }
            add(player, MobEffects.JUMP_BOOST, 180, 2);
            return true;
        }
        if (name.equals("angel") || name.equals("falcon") || name.equals("wasp")) {
            dash(player, slot == 3 ? 1.5D : 0.95D);
            add(player, MobEffects.RESISTANCE, 80, 0);
            add(player, MobEffects.JUMP_BOOST, 180, 3);
            EntityLivingBase target = lookTarget(player, 6.0D);
            if (target != null) hit(player, target, damage);
            return true;
        }
        if (name.equals("gambit")) {
            EntityLivingBase target = lookTarget(player, 24.0D);
            if (target != null) { hit(player, target, damage + 3.0F); add(target, MobEffects.WEAKNESS, 100, 1); }
            add(player, MobEffects.SPEED, 140, 2);
            return true;
        }
        if (name.equals("jubilee")) {
            shockwave(player, radius + 1.0D, damage, 0.75D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 1.0D))
                if (target != player) add(target, MobEffects.BLINDNESS, 60, 0);
            return true;
        }
        if (name.equals("bishop") || name.equals("cable")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 30.0D : 22.0D);
            if (target != null) { hit(player, target, damage + 2.0F); add(target, MobEffects.SLOWNESS, 100, 2); }
            add(player, MobEffects.RESISTANCE, 120, 1);
            return true;
        }
        if (name.equals("polaris")) {
            telekinesis(player, radius + 3.0D, slot == 3 ? 1.4D : 0.8D, true);
            add(player, MobEffects.RESISTANCE, 160, 1);
            return true;
        }
        if (name.equals("forge")) {
            add(player, MobEffects.HASTE, 240, 2);
            add(player, MobEffects.RESISTANCE, 180, 1);
            add(player, MobEffects.NIGHT_VISION, 240, 0);
            return true;
        }
        if (name.equals("shang-chi") || name.equals("echo")) {
            EntityLivingBase target = lookTarget(player, 5.0D);
            if (target != null) {
                lunge(player, target, slot == 3 ? 1.3D : 0.8D);
                hit(player, target, damage + 1.5F);
                add(target, MobEffects.WEAKNESS, 90, 1);
            } else dash(player, 0.7D);
            add(player, MobEffects.SPEED, 120, 2);
            return true;
        }
        if (name.equals("moon knight")) {
            EntityLivingBase target = lookTarget(player, 16.0D);
            if (target != null) { hit(player, target, damage); add(target, MobEffects.WEAKNESS, 120, 1); }
            add(player, MobEffects.NIGHT_VISION, 220, 0);
            add(player, MobEffects.RESISTANCE, 120, 1);
            return true;
        }
        if (name.equals("america chavez")) {
            blinkSafeForward(player, slot == 3 ? 16.0D : 8.0D);
            shockwave(player, radius, damage, 1.15D);
            return true;
        }
        if (name.equals("groot")) {
            add(player, MobEffects.REGENERATION, slot == 3 ? 280 : 180, 2);
            add(player, MobEffects.RESISTANCE, 200, 1);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius))
                if (target != player) add(target, MobEffects.SLOWNESS, 120, 2);
            return true;
        }

        // Signature mechanics for named Fantastic Four / X-Men / street-level kits.
        if (name.equals("reed richards") || name.equals("ms. marvel")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 26.0D : 18.0D);
            if (target != null) {
                hit(player, target, damage);
                if (slot == 3) pullToward(player, target, 1.0D);
                else {
                    Vec3d away = target.getPositionVector().subtract(player.getPositionVector()).normalize();
                    target.motionX += away.x * 0.9D; target.motionY += 0.25D; target.motionZ += away.z * 0.9D;
                    target.velocityChanged = true;
                }
            } else dash(player, 0.65D);
            return true;
        }
        if (name.equals("sue storm")) {
            add(player, MobEffects.RESISTANCE, slot == 3 ? 260 : 180, slot == 3 ? 2 : 1);
            add(player, MobEffects.ABSORPTION, slot == 3 ? 220 : 140, 2);
            repulse(player, radius + 1.0D, slot == 3 ? 1.25D : 0.8D);
            return true;
        }
        if (name.equals("johnny storm")) {
            dash(player, slot == 3 ? 1.4D : 0.9D);
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (target != null) { hit(player, target, damage + 2.0F); target.setFire(slot == 3 ? 8 : 5); }
            add(player, MobEffects.FIRE_RESISTANCE, 180, 0);
            return true;
        }
        if (name.equals("rogue")) {
            EntityLivingBase target = lookTarget(player, 12.0D);
            if (target != null) { hit(player, target, damage); add(player, MobEffects.STRENGTH, 160, 2); }
            add(player, MobEffects.ABSORPTION, 180, 2);
            return true;
        }
        if (name.equals("quicksilver")) {
            dash(player, slot == 3 ? 1.8D : 1.25D);
            EntityLivingBase target = lookTarget(player, 4.0D);
            if (target != null) hit(player, target, damage);
            return true;
        }
        if (contains(name, "bishop", "cyclops", "cable", "gambit", "jubilee", "klaw")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 28.0D : 20.0D);
            if (target != null) {
                hit(player, target, damage + 2.0F);
                target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 70, 1));
            } else add(player, MobEffects.NIGHT_VISION, 100, 0);
            return true;
        }
        if (name.equals("iceman")) {
            EntityLivingBase target = lookTarget(player, 22.0D);
            if (target != null) { hit(player, target, damage); add(target, MobEffects.SLOWNESS, 180, 3); }
            add(player, MobEffects.RESISTANCE, 120, 1);
            return true;
        }
        if (name.equals("banshee")) {
            shockwave(player, radius + 2.0D, damage, 0.9D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 2.0D))
                if (target != player) add(target, MobEffects.WEAKNESS, 100, 1);
            return true;
        }
        if (name.equals("doctor octopus")) {
            telekinesis(player, radius + 2.0D, slot == 3 ? 1.0D : 0.6D, true);
            EntityLivingBase target = lookTarget(player, 18.0D);
            if (target != null) hit(player, target, damage);
            return true;
        }
        if (name.equals("sandman")) {
            shockwave(player, radius + 1.5D, damage, 0.65D);
            for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius + 1.5D))
                if (target != player) add(target, MobEffects.SLOWNESS, 100, 1);
            return true;
        }

        if (contains(name, "spider", "venom", "carnage")) {
            if (slot == 3) SpiderWebMechanics.attachToWall(player);
            else if (slot == 2) SpiderWebMechanics.webPull(player);
            else {
                EntityLivingBase target = lookTarget(player, 18.0D);
                if (target != null) { hit(player, target, damage); pullToward(player, target, 0.8D); }
                else SpiderWebMechanics.webPull(player);
            }
            return true;
        }
        if (contains(name, "iron man", "war machine", "rescue", "falcon", "wasp", "angel",
                "vulture", "star-lord", "rocket", "yellowjacket", "phastos", "justin hammer", "whiplash", "aim scientist", "maker", "high evolutionary", "spectrum", "makkari",
                "america chavez", "wonder man")) {
            Vec3d look = player.getLook(1.0F);
            double boost = slot == 3 ? 1.55D : (slot == 2 ? 1.15D : 0.82D);
            player.motionX = look.x * boost;
            player.motionY = Math.max(player.motionY, Math.max(0.35D, look.y * boost + 0.38D));
            player.motionZ = look.z * boost;
            player.fallDistance = 0.0F;
            player.velocityChanged = true;
            EntityLivingBase target = lookTarget(player, 5.0D);
            if (target != null) hit(player, target, damage);
            if (contains(name, "iron man", "war machine", "rescue", "star-lord")) add(player, MobEffects.FIRE_RESISTANCE, 100, 0);
            return true;
        }
        if (contains(name, "hulk", "abomination", "maestro", "thing", "juggernaut",
                "rhino", "lizard", "blob", "colossus", "kingpin", "gilgamesh", "hercules")) {
            shockwave(player, radius, damage, slot == 3 ? 1.35D : 0.85D);
            return true;
        }
        if (contains(name, "strange", "scarlet", "wanda", "mordo", "maw", "magneto",
                "professor x", "psylocke", "shadow king", "dormammu", "mephisto", "doctor doom", "mandarin", "purple man", "leader", "modok", "druig", "sersi", "emma frost",
                "blackheart", "molecule man", "polaris", "jean grey", "onslaught",
                "puppet master", "druig")) {
            telekinesis(player, radius, slot == 3 ? 1.15D : 0.65D,
                contains(name, "magneto", "polaris") || slot == 2);
            add(player, MobEffects.ABSORPTION, 100, slot == 3 ? 2 : 1);
            return true;
        }
        if (contains(name, "thor", "storm", "electro", "pyro", "sunfire", "surtur",
                "hela", "flame", "fire", "iceman", "frost", "malekith")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 28.0D : 20.0D);
            if (target != null) {
                hit(player, target, damage + 2.0F);
                if (contains(name, "thor", "storm", "electro")) {
                    add(target, MobEffects.SLOWNESS, 80, 1);
                    add(target, MobEffects.WEAKNESS, 80, 0);
                } else if (contains(name, "iceman", "frost")) add(target, MobEffects.SLOWNESS, 120, 2);
                else target.setFire(slot == 3 ? 7 : 4);
            } else {
                Vec3d eye = player.getPositionEyes(1.0F);
                Vec3d look = player.getLook(1.0F);
                net.minecraft.util.math.RayTraceResult block = player.world.rayTraceBlocks(
                    eye, eye.addVector(look.x * 24.0D, look.y * 24.0D, look.z * 24.0D), false, true, false);
                if (block != null && block.getBlockPos() != null && contains(name, "thor", "storm", "electro")) {
                    BlockPos pos = block.getBlockPos().up();
                    for (EntityLivingBase e : nearby(player, pos.getX(), pos.getY(), pos.getZ(), 2.5D))
                        if (e != player) hit(player, e, damage);
                }
            }
            add(player, MobEffects.FIRE_RESISTANCE, 80, 0);
            return true;
        }
        if (contains(name, "loki", "mysterio", "mystique", "ghost", "nightcrawler",
                "kitty pryde", "kang", "vision", "moon knight", "black widow",
                "daredevil", "echo")) {
            EntityLivingBase target = lookTarget(player, 16.0D);
            if (target != null && slot > 1) blinkBehind(player, target);
            else blinkSafeForward(player, slot == 3 ? 8.0D : 4.0D);
            add(player, MobEffects.INVISIBILITY, slot == 3 ? 100 : 50, 0);
            if (target != null) hit(player, target, damage);
            return true;
        }
        if (contains(name, "galactus", "thanos", "sentry", "void", "ronan",
                "annihilus", "eternal", "collector", "grandmaster", "black knight",
                "gorr", "super-skrull", "apocalypse", "high evolutionary")) {
            shockwave(player, radius + 1.5D, damage + 2.0F, 1.05D);
            add(player, MobEffects.RESISTANCE, 120, slot == 3 ? 2 : 1);
            add(player, MobEffects.ABSORPTION, 160, 2);
            return true;
        }

        // Explicit signature kits for marquee identities. These are deliberately
        // separate handlers: each character gets a distinct world interaction.
        if (name.equals("iron man")) {
            if (slot == 1) { dash(player, 1.15D); add(player, MobEffects.HASTE, 180, 2); }
            else if (slot == 2) { repulse(player, 5.0D, 1.35D); add(player, MobEffects.RESISTANCE, 140, 1); }
            else { add(player, MobEffects.LEVITATION, 90, 1); add(player, MobEffects.FIRE_RESISTANCE, 220, 0); shockwave(player, 6.0D, damage + 2.0F, 1.0D); }
            return true;
        }
        if (name.equals("hulk")) {
            if (slot == 1) add(player, MobEffects.STRENGTH, 240, 3);
            else if (slot == 2) shockwave(player, 6.5D, damage + 5.0F, 1.65D);
            else { shockwave(player, 9.0D, damage + 7.0F, 2.15D); add(player, MobEffects.RESISTANCE, 260, 2); add(player, MobEffects.JUMP_BOOST, 100, 3); }
            return true;
        }
        if (name.equals("spider-man")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 28.0D : 20.0D);
            if (slot == 1 && target != null) { add(target, MobEffects.SLOWNESS, 140, 4); pullToward(player, target, 0.75D); }
            else if (slot == 2 && target != null) { hit(player, target, damage); pullToward(player, target, 1.15D); }
            else if (slot == 3) SpiderWebMechanics.attachToWall(player);
            else SpiderWebMechanics.webPull(player);
            add(player, MobEffects.JUMP_BOOST, 100, 2);
            return true;
        }
        if (name.equals("thor")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 180, 2); add(player, MobEffects.JUMP_BOOST, 140, 2); }
            else if (slot == 2) { shockwave(player, 7.0D, damage + 3.0F, 1.45D); add(player, MobEffects.RESISTANCE, 140, 1); }
            else { shockwave(player, 10.0D, damage + 6.0F, 1.9D); add(player, MobEffects.STRENGTH, 260, 3); add(player, MobEffects.RESISTANCE, 220, 2); }
            return true;
        }
        if (name.equals("doctor strange")) {
            if (slot == 1) blinkSafeForward(player, 8.0D);
            else if (slot == 2) { telekinesis(player, 7.0D, 1.0D, true); add(player, MobEffects.ABSORPTION, 160, 2); }
            else { blinkSafeForward(player, 14.0D); telekinesis(player, 9.0D, 1.45D, true); add(player, MobEffects.ABSORPTION, 240, 3); }
            return true;
        }
        if (name.equals("scarlet witch")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 30.0D : 22.0D);
            if (target != null) { add(target, MobEffects.LEVITATION, slot == 3 ? 100 : 55, 1); add(target, MobEffects.SLOWNESS, 160, 3); if (slot == 3) hit(player, target, damage + 4.0F); }
            else telekinesis(player, radius + 2.0D, slot == 3 ? 1.6D : 0.9D, true);
            add(player, MobEffects.ABSORPTION, 180, 2);
            return true;
        }
        if (name.equals("magneto")) {
            telekinesis(player, slot == 3 ? 10.0D : 7.0D, slot == 3 ? 1.7D : 1.0D, true);
            if (slot > 1) repulse(player, slot == 3 ? 8.0D : 5.0D, slot == 3 ? 1.5D : 0.8D);
            add(player, MobEffects.RESISTANCE, 180, 2);
            return true;
        }
        if (name.equals("thanos")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.RESISTANCE, 220, 2); }
            else if (slot == 2) { telekinesis(player, 8.0D, 1.35D, true); add(player, MobEffects.LEVITATION, 60, 1); }
            else { shockwave(player, 10.0D, damage + 6.0F, 1.8D); add(player, MobEffects.ABSORPTION, 300, 3); add(player, MobEffects.RESISTANCE, 260, 3); }
            return true;
        }
        if (name.equals("doctor doom")) {
            if (slot == 1) { add(player, MobEffects.RESISTANCE, 240, 2); add(player, MobEffects.HASTE, 200, 2); }
            else if (slot == 2) { telekinesis(player, 7.0D, 1.2D, false); add(player, MobEffects.ABSORPTION, 180, 2); }
            else { telekinesis(player, 10.0D, 1.6D, true); shockwave(player, 7.0D, damage + 4.0F, 1.25D); add(player, MobEffects.RESISTANCE, 280, 3); }
            return true;
        }
        if (name.equals("sentry")) {
            if (slot == 1) { add(player, MobEffects.REGENERATION, 240, 2); add(player, MobEffects.STRENGTH, 220, 2); }
            else if (slot == 2) { dash(player, 1.6D); shockwave(player, 6.0D, damage + 3.0F, 1.3D); }
            else { add(player, MobEffects.LEVITATION, 120, 2); add(player, MobEffects.REGENERATION, 300, 3); shockwave(player, 9.0D, damage + 5.0F, 1.7D); }
            return true;
        }
        if (name.equals("void")) {
            if (slot == 1) { add(player, MobEffects.INVISIBILITY, 160, 0); add(player, MobEffects.STRENGTH, 200, 2); }
            else if (slot == 2) { telekinesis(player, 8.0D, 1.35D, true); add(player, MobEffects.WITHER, 80, 1); }
            else { add(player, MobEffects.INVISIBILITY, 220, 0); add(player, MobEffects.WITHER, 120, 1); shockwave(player, 8.0D, damage + 5.0F, 1.4D); }
            return true;
        }
        if (name.equals("captain marvel")) {
            if (slot == 1) dash(player, 1.35D);
            else if (slot == 2) { repulse(player, 6.0D, 1.4D); add(player, MobEffects.FIRE_RESISTANCE, 200, 0); }
            else { add(player, MobEffects.LEVITATION, 120, 2); add(player, MobEffects.STRENGTH, 260, 3); shockwave(player, 8.0D, damage + 4.0F, 1.6D); }
            return true;
        }
        if (name.equals("black panther")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (slot == 1) { add(player, MobEffects.SPEED, 200, 3); add(player, MobEffects.NIGHT_VISION, 240, 0); }
            else if (slot == 2 && target != null) { blinkBehind(player, target); hit(player, target, damage + 2.0F); }
            else { add(player, MobEffects.RESISTANCE, 220, 2); add(player, MobEffects.SPEED, 220, 2); shockwave(player, 5.0D, damage, 0.85D); }
            return true;
        }
        if (name.equals("captain america")) {
            EntityLivingBase target = lookTarget(player, 9.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 220, 2);
            else if (target != null) { hit(player, target, damage + 2.0F); target.motionY = Math.max(target.motionY, 0.65D); target.velocityChanged = true; }
            else repulse(player, slot == 3 ? 7.0D : 4.0D, slot == 3 ? 1.2D : 0.65D);
            add(player, MobEffects.SPEED, 120, 1);
            return true;
        }
        if (name.equals("loki")) {
            EntityLivingBase target = lookTarget(player, 18.0D);
            if (slot == 1) add(player, MobEffects.INVISIBILITY, 180, 0);
            else if (slot == 2 && target != null) { add(target, MobEffects.BLINDNESS, 100, 0); add(target, MobEffects.SLOWNESS, 140, 2); }
            else { blinkSafeForward(player, 10.0D); add(player, MobEffects.INVISIBILITY, 120, 0); if (target != null) add(target, MobEffects.WEAKNESS, 160, 1); }
            add(player, MobEffects.ABSORPTION, 140, 1);
            return true;
        }
        if (name.equals("storm")) {
            if (slot == 1) { add(player, MobEffects.LEVITATION, 90, 1); add(player, MobEffects.FIRE_RESISTANCE, 200, 0); }
            else if (slot == 2) { repulse(player, 6.0D, 1.15D); add(player, MobEffects.LEVITATION, 60, 1); }
            else { shockwave(player, 9.0D, damage + 4.0F, 1.45D); add(player, MobEffects.LEVITATION, 120, 2); add(player, MobEffects.RESISTANCE, 180, 1); }
            return true;
        }
        if (name.equals("cyclops")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 32.0D : 24.0D);
            if (target != null) { hit(player, target, damage + (slot == 3 ? 5.0F : 2.0F)); target.motionX += player.getLook(1.0F).x * (slot == 3 ? 1.4D : 0.8D); target.motionY = Math.max(target.motionY, 0.35D); target.motionZ += player.getLook(1.0F).z * (slot == 3 ? 1.4D : 0.8D); target.velocityChanged = true; }
            else shockwave(player, slot == 3 ? 8.0D : 5.0D, damage, 1.0D);
            add(player, MobEffects.RESISTANCE, 100, 1);
            return true;
        }
        if (name.equals("deadpool")) {
            EntityLivingBase target = lookTarget(player, 6.0D);
            if (slot == 1) add(player, MobEffects.REGENERATION, 260, 2);
            else if (target != null) { lunge(player, target, slot == 3 ? 1.6D : 1.0D); hit(player, target, damage + 2.0F); }
            else { dash(player, 1.0D); add(player, MobEffects.REGENERATION, 180, 1); }
            return true;
        }
        if (name.equals("wolverine")) {
            EntityLivingBase target = lookTarget(player, 6.0D);
            if (slot == 1) add(player, MobEffects.REGENERATION, 300, 3);
            else if (target != null) { hit(player, target, damage + 3.0F); lunge(player, target, 1.25D); }
            else { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.RESISTANCE, 180, 1); }
            return true;
        }
        if (name.equals("galactus")) {
            if (slot == 1) add(player, MobEffects.ABSORPTION, 320, 4);
            else if (slot == 2) telekinesis(player, 12.0D, 1.8D, true);
            else { shockwave(player, 12.0D, damage + 8.0F, 2.2D); add(player, MobEffects.STRENGTH, 300, 3); add(player, MobEffects.RESISTANCE, 300, 3); }
            return true;
        }
        if (name.equals("reed richards")) {
            EntityLivingBase target = lookTarget(player, 8.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 200, 2);
            else if (target != null) { add(target, MobEffects.SLOWNESS, 160, 3); hit(player, target, damage); }
            else { add(player, MobEffects.JUMP_BOOST, 160, 2); dash(player, 0.75D); }
            return true;
        }
        if (name.equals("sue storm")) {
            if (slot == 1) add(player, MobEffects.ABSORPTION, 220, 3);
            else if (slot == 2) repulse(player, 6.0D, 1.35D);
            else { add(player, MobEffects.INVISIBILITY, 160, 0); repulse(player, 9.0D, 1.7D); add(player, MobEffects.RESISTANCE, 220, 2); }
            return true;
        }
        if (name.equals("johnny storm")) {
            if (slot == 1) add(player, MobEffects.FIRE_RESISTANCE, 260, 0);
            else if (slot == 2) { shockwave(player, 6.0D, damage + 2.0F, 1.1D); add(player, MobEffects.FIRE_RESISTANCE, 180, 0); }
            else { add(player, MobEffects.LEVITATION, 100, 2); shockwave(player, 9.0D, damage + 5.0F, 1.6D); add(player, MobEffects.FIRE_RESISTANCE, 300, 0); }
            return true;
        }
        if (name.equals("ben grimm")) {
            add(player, MobEffects.RESISTANCE, slot == 3 ? 300 : 200, 3);
            if (slot == 1) add(player, MobEffects.STRENGTH, 200, 2);
            else shockwave(player, slot == 3 ? 8.0D : 5.0D, damage + 3.0F, slot == 3 ? 1.65D : 1.0D);
            return true;
        }
        if (name.equals("black widow")) {
            EntityLivingBase target = lookTarget(player, 16.0D);
            if (slot == 1) { add(player, MobEffects.INVISIBILITY, 120, 0); add(player, MobEffects.SPEED, 180, 2); }
            else if (target != null) { hit(player, target, damage); add(target, MobEffects.WEAKNESS, slot == 3 ? 180 : 100, 2); add(target, MobEffects.SLOWNESS, 100, 1); }
            else { dash(player, 0.85D); add(player, MobEffects.HASTE, 180, 1); }
            return true;
        }
        if (name.equals("hawkeye")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 36.0D : 28.0D);
            if (target != null) { hit(player, target, damage + (slot == 3 ? 4.0F : 1.0F)); if (slot == 3) add(target, MobEffects.SLOWNESS, 100, 2); }
            else add(player, MobEffects.NIGHT_VISION, 220, 0);
            add(player, MobEffects.HASTE, 120, 1);
            return true;
        }
        if (name.equals("vision")) {
            if (slot == 1) { add(player, MobEffects.INVISIBILITY, 140, 0); add(player, MobEffects.RESISTANCE, 160, 1); }
            else if (slot == 2) { add(player, MobEffects.LEVITATION, 100, 1); add(player, MobEffects.NIGHT_VISION, 200, 0); }
            else { add(player, MobEffects.INVISIBILITY, 180, 0); add(player, MobEffects.LEVITATION, 120, 2); shockwave(player, 7.0D, damage + 3.0F, 1.1D); }
            return true;
        }
        if (name.equals("ant-man")) {
            if (slot == 1) { add(player, MobEffects.INVISIBILITY, 100, 0); add(player, MobEffects.SPEED, 220, 3); }
            else if (slot == 2) { EntityLivingBase target = lookTarget(player, 5.0D); if (target != null) { hit(player, target, damage + 1.0F); add(target, MobEffects.SLOWNESS, 100, 2); } add(player, MobEffects.JUMP_BOOST, 160, 3); }
            else { add(player, MobEffects.SPEED, 280, 3); add(player, MobEffects.STRENGTH, 180, 2); shockwave(player, 5.0D, damage + 3.0F, 1.0D); }
            return true;
        }
        if (name.equals("winter soldier")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 220, 2);
            else if (target != null) { lunge(player, target, slot == 3 ? 1.45D : 0.95D); hit(player, target, damage + 3.0F); }
            else { dash(player, 0.95D); add(player, MobEffects.STRENGTH, 160, 1); }
            return true;
        }
        if (name.equals("star-lord")) {
            if (slot == 1) { add(player, MobEffects.NIGHT_VISION, 240, 0); add(player, MobEffects.SPEED, 160, 1); }
            else if (slot == 2) { dash(player, 1.15D); add(player, MobEffects.JUMP_BOOST, 100, 2); }
            else { EntityLivingBase target = lookTarget(player, 24.0D); if (target != null) hit(player, target, damage + 4.0F); repulse(player, 5.0D, 1.15D); }
            return true;
        }
        if (name.equals("gamora")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.SPEED, 220, 2);
            else if (target != null) { lunge(player, target, slot == 3 ? 1.6D : 1.0D); hit(player, target, damage + 4.0F); add(target, MobEffects.WEAKNESS, 100, 1); }
            else add(player, MobEffects.STRENGTH, 180, 2);
            return true;
        }
        if (name.equals("rocket raccoon")) {
            if (slot == 1) { add(player, MobEffects.HASTE, 220, 2); add(player, MobEffects.NIGHT_VISION, 220, 0); }
            else if (slot == 2) shockwave(player, 5.5D, damage + 2.0F, 1.25D);
            else { shockwave(player, 8.0D, damage + 5.0F, 1.8D); add(player, MobEffects.RESISTANCE, 160, 1); }
            return true;
        }
        if (name.equals("groot")) {
            if (slot == 1) add(player, MobEffects.REGENERATION, 260, 2);
            else if (slot == 2) { for (EntityLivingBase t : nearby(player, player.posX, player.posY, player.posZ, 6.0D)) if (t != player && !t.isOnSameTeam(player)) add(t, MobEffects.SLOWNESS, 160, 3); }
            else { shockwave(player, 7.0D, damage + 3.0F, 0.75D); add(player, MobEffects.REGENERATION, 300, 3); add(player, MobEffects.RESISTANCE, 220, 2); }
            return true;
        }
        if (name.equals("daredevil")) {
            EntityLivingBase target = lookTarget(player, 8.0D);
            if (slot == 1) { add(player, MobEffects.NIGHT_VISION, 260, 0); add(player, MobEffects.SPEED, 180, 2); }
            else if (target != null) { hit(player, target, damage + 2.0F); add(target, MobEffects.WEAKNESS, 120, 1); if (slot == 3) lunge(player, target, 1.35D); }
            else { repulse(player, 4.0D, 0.8D); add(player, MobEffects.NIGHT_VISION, 180, 0); }
            return true;
        }
        if (name.equals("carnage")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (slot == 1) { add(player, MobEffects.REGENERATION, 200, 2); add(player, MobEffects.STRENGTH, 160, 1); }
            else if (target != null) { hit(player, target, damage + 3.0F); add(target, MobEffects.WITHER, slot == 3 ? 100 : 50, 0); lunge(player, target, 1.0D); }
            else shockwave(player, 5.0D, damage + 2.0F, 0.9D);
            return true;
        }
        if (name.equals("venom")) {
            EntityLivingBase target = lookTarget(player, 9.0D);
            if (slot == 1) { add(player, MobEffects.REGENERATION, 220, 2); add(player, MobEffects.JUMP_BOOST, 180, 2); }
            else if (target != null) { hit(player, target, damage + 2.0F); pullToward(player, target, 0.8D); add(target, MobEffects.SLOWNESS, 100, 2); }
            else { add(player, MobEffects.STRENGTH, 220, 2); shockwave(player, 5.0D, damage, 0.8D); }
            return true;
        }
        if (name.equals("green goblin")) {
            if (slot == 1) { dash(player, 1.2D); add(player, MobEffects.JUMP_BOOST, 180, 3); }
            else if (slot == 2) { EntityLivingBase target = lookTarget(player, 20.0D); if (target != null) { hit(player, target, damage + 3.0F); add(target, MobEffects.POISON, 100, 1); } }
            else { dash(player, 1.6D); shockwave(player, 6.0D, damage + 3.0F, 1.25D); }
            return true;
        }
        if (name.equals("mystique")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.INVISIBILITY, 220, 0);
            else if (target != null) { blinkBehind(player, target); hit(player, target, damage + 2.0F); add(target, MobEffects.WEAKNESS, 120, 1); }
            else { blinkSafeForward(player, 8.0D); add(player, MobEffects.INVISIBILITY, 100, 0); }
            return true;
        }
        if (name.equals("hela")) {
            if (slot == 1) add(player, MobEffects.STRENGTH, 220, 2);
            else if (slot == 2) { EntityLivingBase target = lookTarget(player, 22.0D); if (target != null) { hit(player, target, damage + 3.0F); add(target, MobEffects.WITHER, 100, 1); } }
            else { shockwave(player, 8.0D, damage + 5.0F, 1.55D); add(player, MobEffects.REGENERATION, 220, 2); }
            return true;
        }
        if (name.equals("ebony maw")) {
            EntityLivingBase target = lookTarget(player, slot == 3 ? 28.0D : 20.0D);
            if (target != null) { target.motionY = Math.max(target.motionY, slot == 3 ? 1.3D : 0.8D); target.motionX += player.getLook(1.0F).x * 0.65D; target.motionZ += player.getLook(1.0F).z * 0.65D; target.velocityChanged = true; add(target, MobEffects.SLOWNESS, 120, 2); }
            else telekinesis(player, 7.0D, 1.1D, true);
            add(player, MobEffects.ABSORPTION, 160, 2);
            return true;
        }
        if (name.equals("corvus glaive")) {
            EntityLivingBase target = lookTarget(player, 8.0D);
            if (slot == 1) add(player, MobEffects.STRENGTH, 180, 2);
            else if (target != null) { hit(player, target, damage + 4.0F); lunge(player, target, 1.15D); }
            else dash(player, 0.9D);
            return true;
        }
        if (name.equals("ronan the accuser")) {
            if (slot == 1) add(player, MobEffects.RESISTANCE, 220, 2);
            else if (slot == 2) shockwave(player, 6.0D, damage + 3.0F, 1.25D);
            else { shockwave(player, 9.0D, damage + 5.0F, 1.75D); add(player, MobEffects.STRENGTH, 220, 2); }
            return true;
        }
        if (name.equals("killmonger")) {
            EntityLivingBase target = lookTarget(player, 7.0D);
            if (slot == 1) { add(player, MobEffects.SPEED, 180, 2); add(player, MobEffects.RESISTANCE, 160, 1); }
            else if (target != null) { hit(player, target, damage + 3.0F); lunge(player, target, 1.2D); }
            else add(player, MobEffects.STRENGTH, 200, 2);
            return true;
        }
        if (name.equals("electro")) {
            if (slot == 1) { add(player, MobEffects.SPEED, 220, 3); add(player, MobEffects.HASTE, 180, 2); }
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 24.0D); if (t != null) { hit(player, t, damage + 2.0F); add(t, MobEffects.SLOWNESS, 120, 2); } }
            else { shockwave(player, 8.0D, damage + 4.0F, 1.55D); add(player, MobEffects.FIRE_RESISTANCE, 180, 0); }
            return true;
        }
        if (name.equals("sandman")) {
            if (slot == 1) add(player, MobEffects.RESISTANCE, 240, 2);
            else if (slot == 2) telekinesis(player, 7.0D, 0.9D, true);
            else { add(player, MobEffects.RESISTANCE, 300, 3); shockwave(player, 7.0D, damage + 3.0F, 0.9D); add(player, MobEffects.SLOWNESS, 100, 0); }
            return true;
        }
        if (name.equals("lizard")) {
            EntityLivingBase t = lookTarget(player, 6.0D);
            if (slot == 1) { add(player, MobEffects.REGENERATION, 260, 2); add(player, MobEffects.JUMP_BOOST, 180, 2); }
            else if (t != null) { lunge(player, t, 1.25D); hit(player, t, damage + 3.0F); }
            else { dash(player, 0.85D); add(player, MobEffects.STRENGTH, 180, 2); }
            return true;
        }
        if (name.equals("rhino")) {
            if (slot == 1) add(player, MobEffects.RESISTANCE, 260, 3);
            else { dash(player, slot == 3 ? 1.85D : 1.2D); shockwave(player, slot == 3 ? 7.0D : 4.0D, damage + 4.0F, 1.8D); add(player, MobEffects.STRENGTH, 180, 2); }
            return true;
        }
        if (name.equals("bullseye")) {
            EntityLivingBase t = lookTarget(player, slot == 3 ? 36.0D : 26.0D);
            if (t != null) { hit(player, t, damage + (slot == 3 ? 5.0F : 2.0F)); if (slot == 3) add(t, MobEffects.WEAKNESS, 100, 1); }
            else add(player, MobEffects.HASTE, 220, 2);
            add(player, MobEffects.NIGHT_VISION, 180, 0);
            return true;
        }
        if (name.equals("baron mordo")) {
            if (slot == 1) add(player, MobEffects.ABSORPTION, 220, 2);
            else if (slot == 2) { telekinesis(player, 7.0D, 1.1D, false); add(player, MobEffects.SLOWNESS, 100, 0); }
            else { telekinesis(player, 9.0D, 1.5D, true); add(player, MobEffects.ABSORPTION, 260, 3); add(player, MobEffects.RESISTANCE, 180, 1); }
            return true;
        }
        if (name.equals("klaw")) {
            if (slot == 1) add(player, MobEffects.HASTE, 220, 2);
            else if (slot == 2) shockwave(player, 6.0D, damage + 2.0F, 1.2D);
            else { shockwave(player, 9.0D, damage + 5.0F, 1.8D); add(player, MobEffects.STRENGTH, 180, 2); }
            return true;
        }
        if (name.equals("crossbones")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 220, 2);
            else if (t != null) { lunge(player, t, 1.0D); hit(player, t, damage + 3.0F); add(t, MobEffects.WEAKNESS, 100, 1); }
            else shockwave(player, 4.5D, damage + 1.0F, 0.85D);
            return true;
        }
        if (name.equals("mandarin")) {
            EntityLivingBase t = lookTarget(player, slot == 3 ? 26.0D : 18.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 200, 2);
            else if (slot == 2) { if (t != null) { hit(player, t, damage + 2.0F); add(t, MobEffects.SLOWNESS, 100, 2); } else repulse(player, 5.0D, 1.0D); }
            else { telekinesis(player, 8.0D, 1.35D, true); shockwave(player, 7.0D, damage + 4.0F, 1.4D); add(player, MobEffects.ABSORPTION, 220, 2); }
            return true;
        }
        if (name.equals("surtur")) {
            add(player, MobEffects.FIRE_RESISTANCE, 300, 0);
            if (slot == 1) add(player, MobEffects.STRENGTH, 220, 2);
            else shockwave(player, slot == 3 ? 10.0D : 6.0D, damage + (slot == 3 ? 6.0F : 3.0F), slot == 3 ? 2.0D : 1.3D);
            return true;
        }
        if (name.equals("gorr the god butcher")) {
            EntityLivingBase t = lookTarget(player, 8.0D);
            if (slot == 1) add(player, MobEffects.REGENERATION, 220, 2);
            else if (t != null) { hit(player, t, damage + 4.0F); add(t, MobEffects.WITHER, 100, 1); lunge(player, t, 1.1D); }
            else { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.INVISIBILITY, 100, 0); }
            return true;
        }
        if (name.equals("juggernaut")) {
            if (slot == 1) { add(player, MobEffects.RESISTANCE, 300, 3); add(player, MobEffects.STRENGTH, 220, 2); }
            else { dash(player, slot == 3 ? 2.0D : 1.25D); shockwave(player, slot == 3 ? 9.0D : 6.0D, damage + 5.0F, slot == 3 ? 2.0D : 1.3D); }
            return true;
        }
        if (name.equals("sabretooth")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.REGENERATION, 240, 2);
            else if (t != null) { lunge(player, t, 1.3D); hit(player, t, damage + 3.0F); }
            else { add(player, MobEffects.SPEED, 200, 2); add(player, MobEffects.STRENGTH, 180, 1); }
            return true;
        }
        if (name.equals("pyro")) {
            if (slot == 1) add(player, MobEffects.FIRE_RESISTANCE, 260, 0);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 22.0D); if (t != null) { hit(player, t, damage + 2.0F); t.setFire(5); } else shockwave(player, 5.0D, damage, 0.9D); }
            else { shockwave(player, 8.0D, damage + 4.0F, 1.45D); add(player, MobEffects.FIRE_RESISTANCE, 300, 0); }
            return true;
        }
        if (name.equals("blob")) {
            if (slot == 1) add(player, MobEffects.RESISTANCE, 300, 3);
            else if (slot == 2) repulse(player, 5.0D, 0.75D);
            else { shockwave(player, 7.0D, damage + 4.0F, 1.25D); add(player, MobEffects.RESISTANCE, 280, 3); }
            return true;
        }
        if (name.equals("omega red")) {
            if (slot == 1) add(player, MobEffects.REGENERATION, 220, 2);
            else if (slot == 2) telekinesis(player, 7.0D, 1.0D, true);
            else { telekinesis(player, 9.0D, 1.5D, true); add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.RESISTANCE, 220, 2); }
            return true;
        }
        if (name.equals("mr. sinister")) {
            if (slot == 1) add(player, MobEffects.REGENERATION, 240, 2);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 20.0D); if (t != null) { hit(player, t, damage); add(t, MobEffects.WEAKNESS, 140, 2); } }
            else { add(player, MobEffects.REGENERATION, 300, 3); add(player, MobEffects.ABSORPTION, 240, 3); telekinesis(player, 8.0D, 1.15D, false); }
            return true;
        }
        if (name.equals("high evolutionary")) {
            if (slot == 1) { add(player, MobEffects.HASTE, 220, 2); add(player, MobEffects.NIGHT_VISION, 220, 0); }
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 20.0D); if (t != null) { add(t, MobEffects.SLOWNESS, 140, 3); add(t, MobEffects.WEAKNESS, 120, 2); } }
            else { add(player, MobEffects.RESISTANCE, 260, 2); add(player, MobEffects.REGENERATION, 240, 2); shockwave(player, 6.0D, damage + 2.0F, 1.1D); }
            return true;
        }
        if (name.equals("spectrum")) {
            if (slot == 1) { add(player, MobEffects.SPEED, 220, 3); add(player, MobEffects.FIRE_RESISTANCE, 220, 0); }
            else if (slot == 2) { add(player, MobEffects.INVISIBILITY, 100, 0); EntityLivingBase t = lookTarget(player, 24.0D); if (t != null) hit(player, t, damage + 2.0F); }
            else { dash(player, 1.7D); shockwave(player, 7.0D, damage + 4.0F, 1.35D); }
            return true;
        }
        if (name.equals("wonder man")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 240, 2); add(player, MobEffects.RESISTANCE, 220, 2); }
            else if (slot == 2) dash(player, 1.25D);
            else { shockwave(player, 8.0D, damage + 5.0F, 1.7D); add(player, MobEffects.RESISTANCE, 260, 2); }
            return true;
        }
        if (name.equals("hercules")) {
            if (slot == 1) add(player, MobEffects.STRENGTH, 300, 3);
            else if (slot == 2) { dash(player, 1.0D); shockwave(player, 5.0D, damage + 3.0F, 1.45D); }
            else { shockwave(player, 10.0D, damage + 6.0F, 2.0D); add(player, MobEffects.STRENGTH, 300, 3); add(player, MobEffects.RESISTANCE, 240, 2); }
            return true;
        }
        if (name.equals("sersi")) {
            if (slot == 1) add(player, MobEffects.REGENERATION, 220, 2);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 20.0D); if (t != null) add(t, MobEffects.SLOWNESS, 160, 3); else add(player, MobEffects.ABSORPTION, 160, 2); }
            else { add(player, MobEffects.ABSORPTION, 280, 3); add(player, MobEffects.RESISTANCE, 240, 2); telekinesis(player, 8.0D, 1.2D, false); }
            return true;
        }
        if (name.equals("makkari")) {
            if (slot == 1) add(player, MobEffects.SPEED, 300, 3);
            else if (slot == 2) { dash(player, 1.9D); add(player, MobEffects.HASTE, 160, 2); }
            else { dash(player, 2.35D); shockwave(player, 5.0D, damage + 3.0F, 1.5D); add(player, MobEffects.SPEED, 300, 3); }
            return true;
        }
        if (name.equals("phastos")) {
            if (slot == 1) add(player, MobEffects.HASTE, 300, 2);
            else if (slot == 2) { add(player, MobEffects.RESISTANCE, 180, 1); repulse(player, 5.0D, 0.9D); }
            else { add(player, MobEffects.HASTE, 300, 3); add(player, MobEffects.RESISTANCE, 240, 2); shockwave(player, 6.0D, damage + 2.0F, 1.15D); }
            return true;
        }
        if (name.equals("gilgamesh")) {
            if (slot == 1) add(player, MobEffects.STRENGTH, 260, 2);
            else if (slot == 2) shockwave(player, 6.0D, damage + 4.0F, 1.5D);
            else { shockwave(player, 9.0D, damage + 6.0F, 1.9D); add(player, MobEffects.RESISTANCE, 280, 3); }
            return true;
        }
        if (name.equals("rescue")) {
            if (slot == 1) { add(player, MobEffects.LEVITATION, 100, 1); add(player, MobEffects.RESISTANCE, 180, 1); }
            else if (slot == 2) { dash(player, 1.15D); add(player, MobEffects.FIRE_RESISTANCE, 160, 0); }
            else { add(player, MobEffects.LEVITATION, 140, 2); add(player, MobEffects.RESISTANCE, 260, 2); shockwave(player, 6.0D, damage + 3.0F, 1.15D); }
            return true;
        }
        if (name.equals("yellowjacket")) {
            if (slot == 1) { add(player, MobEffects.INVISIBILITY, 100, 0); add(player, MobEffects.SPEED, 220, 3); }
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 5.0D); if (t != null) { hit(player, t, damage + 1.0F); add(t, MobEffects.SLOWNESS, 100, 3); } }
            else { add(player, MobEffects.SPEED, 300, 3); add(player, MobEffects.INVISIBILITY, 140, 0); dash(player, 1.6D); }
            return true;
        }
        if (name.equals("whiplash")) {
            EntityLivingBase t = lookTarget(player, 10.0D);
            if (slot == 1) add(player, MobEffects.HASTE, 220, 2);
            else if (t != null) { hit(player, t, damage + 2.0F); pullToward(player, t, 0.65D); add(t, MobEffects.SLOWNESS, 100, 1); }
            else shockwave(player, slot == 3 ? 7.0D : 4.0D, damage + 2.0F, 1.0D);
            return true;
        }
        if (name.equals("justin hammer")) {
            if (slot == 1) add(player, MobEffects.HASTE, 220, 1);
            else if (slot == 2) { add(player, MobEffects.RESISTANCE, 180, 1); add(player, MobEffects.NIGHT_VISION, 200, 0); }
            else { add(player, MobEffects.RESISTANCE, 240, 2); shockwave(player, 6.0D, damage + 3.0F, 1.2D); add(player, MobEffects.HASTE, 220, 2); }
            return true;
        }
        if (name.equals("executioner")) {
            if (slot == 1) add(player, MobEffects.STRENGTH, 220, 2);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 7.0D); if (t != null) { lunge(player, t, 1.0D); hit(player, t, damage + 4.0F); } }
            else { shockwave(player, 8.0D, damage + 5.0F, 1.6D); add(player, MobEffects.RESISTANCE, 220, 2); }
            return true;
        }
        if (name.equals("malekith")) {
            if (slot == 1) add(player, MobEffects.INVISIBILITY, 180, 0);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 22.0D); if (t != null) { hit(player, t, damage + 2.0F); add(t, MobEffects.WITHER, 80, 0); } }
            else { add(player, MobEffects.INVISIBILITY, 200, 0); add(player, MobEffects.STRENGTH, 220, 2); shockwave(player, 7.0D, damage + 4.0F, 1.3D); }
            return true;
        }
        if (name.equals("super-skrull")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.FIRE_RESISTANCE, 220, 0); }
            else if (slot == 2) { add(player, MobEffects.RESISTANCE, 220, 2); add(player, MobEffects.JUMP_BOOST, 180, 2); }
            else { shockwave(player, 8.0D, damage + 4.0F, 1.5D); add(player, MobEffects.STRENGTH, 260, 3); add(player, MobEffects.FIRE_RESISTANCE, 300, 0); }
            return true;
        }
        if (name.equals("mole man")) {
            if (slot == 1) add(player, MobEffects.NIGHT_VISION, 260, 0);
            else if (slot == 2) { add(player, MobEffects.SPEED, 180, 2); add(player, MobEffects.RESISTANCE, 180, 1); }
            else { add(player, MobEffects.NIGHT_VISION, 300, 0); add(player, MobEffects.RESISTANCE, 240, 2); shockwave(player, 6.0D, damage + 3.0F, 1.2D); }
            return true;
        }
        if (name.equals("puppet master")) {
            EntityLivingBase t = lookTarget(player, slot == 3 ? 28.0D : 20.0D);
            if (t != null) { add(t, MobEffects.SLOWNESS, slot == 3 ? 200 : 120, 4); add(t, MobEffects.WEAKNESS, 160, 2); }
            else telekinesis(player, 6.0D, 0.85D, true);
            add(player, MobEffects.ABSORPTION, 180, 2);
            return true;
        }
        if (name.equals("toad")) {
            if (slot == 1) { add(player, MobEffects.JUMP_BOOST, 280, 4); add(player, MobEffects.SPEED, 180, 2); }
            else if (slot == 2) { dash(player, 0.95D); EntityLivingBase t = lookTarget(player, 6.0D); if (t != null) hit(player, t, damage + 2.0F); }
            else { add(player, MobEffects.JUMP_BOOST, 300, 5); dash(player, 1.25D); shockwave(player, 5.0D, damage + 2.0F, 0.95D); }
            return true;
        }
        if (name.equals("lady deathstrike")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.SPEED, 220, 2);
            else if (t != null) { lunge(player, t, 1.25D); hit(player, t, damage + 4.0F); add(t, MobEffects.WEAKNESS, 100, 1); }
            else { add(player, MobEffects.STRENGTH, 180, 2); add(player, MobEffects.RESISTANCE, 160, 1); }
            return true;
        }
        if (name.equals("maestro")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 300, 3); add(player, MobEffects.REGENERATION, 220, 2); }
            else if (slot == 2) shockwave(player, 7.0D, damage + 4.0F, 1.6D);
            else { shockwave(player, 10.0D, damage + 7.0F, 2.0D); add(player, MobEffects.STRENGTH, 300, 3); add(player, MobEffects.RESISTANCE, 300, 3); }
            return true;
        }
        if (name.equals("the collector")) {
            if (slot == 1) add(player, MobEffects.ABSORPTION, 240, 3);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 22.0D); if (t != null) add(t, MobEffects.SLOWNESS, 140, 3); else add(player, MobEffects.NIGHT_VISION, 180, 0); }
            else { telekinesis(player, 8.0D, 1.15D, true); add(player, MobEffects.ABSORPTION, 300, 4); }
            return true;
        }
        if (name.equals("grandmaster")) {
            if (slot == 1) add(player, MobEffects.SPEED, 220, 2);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 24.0D); if (t != null) add(t, MobEffects.SLOWNESS, 160, 4); }
            else { add(player, MobEffects.SPEED, 280, 3); add(player, MobEffects.HASTE, 240, 2); repulse(player, 6.0D, 1.2D); }
            return true;
        }
        if (name.equals("dormammu prime")) {
            if (slot == 1) add(player, MobEffects.FIRE_RESISTANCE, 300, 0);
            else if (slot == 2) telekinesis(player, 8.0D, 1.25D, true);
            else { telekinesis(player, 10.0D, 1.65D, true); add(player, MobEffects.ABSORPTION, 280, 3); add(player, MobEffects.FIRE_RESISTANCE, 360, 0); shockwave(player, 8.0D, damage + 5.0F, 1.5D); }
            return true;
        }
        if (name.equals("mockingbird")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.SPEED, 180, 2);
            else if (t != null) { lunge(player, t, 1.0D); hit(player, t, damage + 2.0F); add(t, MobEffects.WEAKNESS, 80, 0); }
            else { add(player, MobEffects.HASTE, 180, 1); repulse(player, 4.0D, 0.7D); }
            return true;
        }
        if (name.equals("tigra")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) { add(player, MobEffects.SPEED, 220, 2); add(player, MobEffects.JUMP_BOOST, 180, 2); }
            else if (t != null) { lunge(player, t, 1.3D); hit(player, t, damage + 3.0F); }
            else { dash(player, 0.9D); add(player, MobEffects.NIGHT_VISION, 180, 0); }
            return true;
        }
        if (name.equals("kree captain")) {
            if (slot == 1) add(player, MobEffects.RESISTANCE, 220, 2);
            else if (slot == 2) { dash(player, 1.1D); add(player, MobEffects.STRENGTH, 180, 1); }
            else { shockwave(player, 7.0D, damage + 4.0F, 1.4D); add(player, MobEffects.RESISTANCE, 260, 2); }
            return true;
        }
        if (name.equals("super-adaptoid")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 180, 2); add(player, MobEffects.SPEED, 180, 2); }
            else if (slot == 2) { add(player, MobEffects.RESISTANCE, 220, 2); add(player, MobEffects.JUMP_BOOST, 180, 2); }
            else { add(player, MobEffects.STRENGTH, 260, 3); add(player, MobEffects.RESISTANCE, 260, 3); add(player, MobEffects.REGENERATION, 200, 2); shockwave(player, 7.0D, damage + 4.0F, 1.5D); }
            return true;
        }
        if (name.equals("black swan")) {
            if (slot == 1) add(player, MobEffects.INVISIBILITY, 160, 0);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 22.0D); if (t != null) { hit(player, t, damage + 2.0F); add(t, MobEffects.SLOWNESS, 120, 2); } }
            else { telekinesis(player, 8.0D, 1.2D, true); add(player, MobEffects.ABSORPTION, 220, 2); shockwave(player, 6.0D, damage + 3.0F, 1.2D); }
            return true;
        }
        if (name.equals("madame hydra")) {
            EntityLivingBase t = lookTarget(player, 20.0D);
            if (slot == 1) add(player, MobEffects.INVISIBILITY, 120, 0);
            else if (t != null) { hit(player, t, damage + 2.0F); add(t, MobEffects.WEAKNESS, 140, 2); add(t, MobEffects.SLOWNESS, 100, 1); }
            else { add(player, MobEffects.RESISTANCE, 180, 1); add(player, MobEffects.HASTE, 180, 1); }
            return true;
        }
        if (name.equals("doom slayer")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.RESISTANCE, 220, 2); }
            else if (slot == 2) { dash(player, 1.4D); EntityLivingBase t = lookTarget(player, 7.0D); if (t != null) hit(player, t, damage + 4.0F); }
            else { shockwave(player, 8.0D, damage + 5.0F, 1.7D); add(player, MobEffects.REGENERATION, 220, 2); }
            return true;
        }
        if (name.equals("you")) {
            if (slot == 1) { add(player, MobEffects.RESISTANCE, 180, 1); add(player, MobEffects.SPEED, 180, 1); }
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 18.0D); if (t != null) hit(player, t, damage); else dash(player, 0.8D); }
            else { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.REGENERATION, 180, 1); shockwave(player, 6.0D, damage + 2.0F, 1.1D); }
            return true;
        }
        if (name.equals("fantastic four")) {
            if (slot == 1) { add(player, MobEffects.RESISTANCE, 220, 2); add(player, MobEffects.FIRE_RESISTANCE, 220, 0); }
            else if (slot == 2) { telekinesis(player, 7.0D, 1.0D, true); repulse(player, 5.0D, 0.9D); }
            else { shockwave(player, 8.0D, damage + 4.0F, 1.45D); add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.RESISTANCE, 240, 2); }
            return true;
        }
        if (name.equals("red skull")) {
            EntityLivingBase t = lookTarget(player, 20.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 180, 1);
            else if (t != null) { add(t, MobEffects.WEAKNESS, 140, 2); add(t, MobEffects.SLOWNESS, 100, 1); if (slot == 3) hit(player, t, damage + 3.0F); }
            else add(player, MobEffects.STRENGTH, 180, 1);
            return true;
        }
        if (name.equals("kingpin") || name.equals("kingpin (classic)")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 220, 2); add(player, MobEffects.RESISTANCE, 220, 2); }
            else if (slot == 2) shockwave(player, 5.0D, damage + 3.0F, 1.1D);
            else { shockwave(player, 7.0D, damage + 5.0F, 1.5D); add(player, MobEffects.RESISTANCE, 260, 3); }
            return true;
        }
        if (name.equals("vulture")) {
            if (slot == 1) { add(player, MobEffects.LEVITATION, 90, 1); add(player, MobEffects.JUMP_BOOST, 180, 2); }
            else if (slot == 2) dash(player, 1.4D);
            else { add(player, MobEffects.LEVITATION, 140, 2); dash(player, 1.2D); shockwave(player, 5.0D, damage + 3.0F, 1.2D); }
            return true;
        }
        if (name.equals("baron zemo")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.HASTE, 180, 1);
            else if (t != null) { hit(player, t, damage + 2.0F); add(t, MobEffects.WEAKNESS, 100, 1); }
            else { add(player, MobEffects.SPEED, 180, 2); repulse(player, 4.0D, 0.8D); }
            return true;
        }
        if (name.equals("abomination") || name.equals("abomination (classic)")) {
            if (slot == 1) { add(player, MobEffects.STRENGTH, 260, 2); add(player, MobEffects.REGENERATION, 180, 1); }
            else if (slot == 2) shockwave(player, 7.0D, damage + 4.0F, 1.55D);
            else { shockwave(player, 10.0D, damage + 6.0F, 1.9D); add(player, MobEffects.STRENGTH, 300, 3); add(player, MobEffects.RESISTANCE, 280, 3); }
            return true;
        }
        if (name.equals("sunfire")) {
            if (slot == 1) add(player, MobEffects.FIRE_RESISTANCE, 260, 0);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 22.0D); if (t != null) { hit(player, t, damage + 2.0F); t.setFire(5); } else dash(player, 0.9D); }
            else { shockwave(player, 8.0D, damage + 4.0F, 1.45D); add(player, MobEffects.FIRE_RESISTANCE, 300, 0); add(player, MobEffects.LEVITATION, 90, 1); }
            return true;
        }
        if (name.equals("black knight")) {
            EntityLivingBase t = lookTarget(player, 7.0D);
            if (slot == 1) add(player, MobEffects.RESISTANCE, 200, 1);
            else if (t != null) { lunge(player, t, 1.1D); hit(player, t, damage + 3.0F); }
            else { add(player, MobEffects.STRENGTH, 180, 2); dash(player, 0.8D); }
            return true;
        }
        if (name.equals("she-hulk")) {
            if (slot == 1) add(player, MobEffects.STRENGTH, 240, 2);
            else if (slot == 2) shockwave(player, 6.0D, damage + 4.0F, 1.45D);
            else { shockwave(player, 9.0D, damage + 6.0F, 1.8D); add(player, MobEffects.RESISTANCE, 260, 2); add(player, MobEffects.REGENERATION, 220, 2); }
            return true;
        }
        if (name.equals("war machine")) {
            if (slot == 1) { add(player, MobEffects.RESISTANCE, 220, 2); add(player, MobEffects.HASTE, 180, 1); }
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 26.0D); if (t != null) hit(player, t, damage + 3.0F); else shockwave(player, 5.0D, damage + 2.0F, 1.1D); }
            else { add(player, MobEffects.LEVITATION, 100, 1); shockwave(player, 8.0D, damage + 5.0F, 1.5D); add(player, MobEffects.RESISTANCE, 260, 2); }
            return true;
        }
        if (name.equals("vision (white)")) {
            if (slot == 1) add(player, MobEffects.INVISIBILITY, 180, 0);
            else if (slot == 2) { add(player, MobEffects.RESISTANCE, 220, 2); add(player, MobEffects.NIGHT_VISION, 220, 0); }
            else { add(player, MobEffects.INVISIBILITY, 200, 0); add(player, MobEffects.RESISTANCE, 280, 2); add(player, MobEffects.LEVITATION, 100, 1); }
            return true;
        }
        if (name.equals("hellfire club")) {
            if (slot == 1) add(player, MobEffects.FIRE_RESISTANCE, 220, 0);
            else if (slot == 2) { EntityLivingBase t = lookTarget(player, 20.0D); if (t != null) { add(t, MobEffects.SLOWNESS, 120, 2); hit(player, t, damage); } }
            else { add(player, MobEffects.ABSORPTION, 240, 3); add(player, MobEffects.FIRE_RESISTANCE, 300, 0); shockwave(player, 6.0D, damage + 3.0F, 1.15D); }
            return true;
        }
        if (name.equals("a.i.m. scientist") || name.equals("a.i.m. leader")) {
            if (slot == 1) add(player, MobEffects.HASTE, 240, 2);
            else if (slot == 2) { add(player, MobEffects.NIGHT_VISION, 220, 0); add(player, MobEffects.RESISTANCE, 160, 1); }
            else { add(player, MobEffects.HASTE, 280, 3); add(player, MobEffects.RESISTANCE, 220, 2); shockwave(player, 6.0D, damage + 3.0F, 1.1D); }
            return true;
        }
        if (name.equals("the maker")) {
            if (slot == 1) add(player, MobEffects.HASTE, 260, 2);
            else if (slot == 2) { telekinesis(player, 6.0D, 0.9D, false); add(player, MobEffects.NIGHT_VISION, 180, 0); }
            else { add(player, MobEffects.HASTE, 300, 3); add(player, MobEffects.ABSORPTION, 220, 2); telekinesis(player, 8.0D, 1.25D, true); }
            return true;
        }
        // Tactical / martial / tech archetypes: focused strike, then a short
        // signature control effect. This covers every remaining roster name.
        EntityLivingBase target = lookTarget(player, slot == 3 ? 24.0D : 16.0D);
        if (target != null) {
            hit(player, target, damage);
            if (contains(name, "wolverine", "deadpool", "beast", "shang-chi", "echo", "kraven", "crossbones", "toad", "gamora", "black panther",
                    "bullseye", "taskmaster", "glaive", "sabretooth", "deathstrike")) {
                lunge(player, target, slot == 3 ? 1.2D : 0.75D);
                target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 80, 0));
            } else {
                target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 80, 1));
                target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 60, 0));
            }
        } else {
            if (Math.floorMod(heroId, 3) == 0) shockwave(player, radius, damage, 0.7D);
            else if (Math.floorMod(heroId, 3) == 1) dash(player, slot == 3 ? 1.25D : 0.7D);
            else add(player, MobEffects.STRENGTH, 100, slot == 3 ? 2 : 1);
        }
        return true;
    }

    private static boolean contains(String name, String... parts) {
        for (String part : parts) if (name.contains(part)) return true;
        return false;
    }

    private static EntityLivingBase lookTarget(EntityPlayer player, double range) {
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F).normalize();
        AxisAlignedBB box = player.getEntityBoundingBox().grow(range);
        List<EntityLivingBase> list = player.world.getEntitiesWithinAABB(EntityLivingBase.class, box);
        EntityLivingBase best = null;
        double bestDistance = range * range;
        for (EntityLivingBase target : list) {
            if (target == player || !target.isEntityAlive() || target.isOnSameTeam(player)) continue;
            Vec3d center = target.getPositionVector().addVector(0.0D, target.height * 0.5D, 0.0D);
            Vec3d delta = center.subtract(eye);
            double distance = delta.lengthVector();
            if (distance < 0.01D || distance > range) continue;
            double dot = look.dotProduct(delta.scale(1.0D / distance));
            if (dot < 0.91D) continue;
            if (distance < bestDistance) { bestDistance = distance; best = target; }
        }
        return best;
    }

    private static void hit(EntityPlayer player, EntityLivingBase target, float damage) {
        target.attackEntityFrom(DamageSource.causePlayerDamage(player), damage);
        target.hurtResistantTime = Math.min(target.hurtResistantTime, 5);
    }

    private static void shockwave(EntityPlayer player, double radius, float damage, double force) {
        for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius)) {
            if (target == player || target.isOnSameTeam(player)) continue;
            hit(player, target, damage);
            double dx = target.posX - player.posX, dz = target.posZ - player.posZ;
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length > 0.001D) {
                target.motionX += dx / length * force;
                target.motionZ += dz / length * force;
                target.motionY = Math.max(target.motionY, force * 0.45D);
                target.velocityChanged = true;
            }
        }
    }

    private static void repulse(EntityPlayer player, double radius, double force) {
        for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius)) {
            if (target == player || target.isOnSameTeam(player)) continue;
            double dx = target.posX - player.posX, dz = target.posZ - player.posZ;
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length > 0.001D) {
                target.motionX += dx / length * force;
                target.motionZ += dz / length * force;
                target.motionY = Math.max(target.motionY, 0.3D);
                target.velocityChanged = true;
            }
        }
    }

    private static void telekinesis(EntityPlayer player, double radius, double force, boolean pull) {
        for (EntityLivingBase target : nearby(player, player.posX, player.posY, player.posZ, radius)) {
            if (target == player || target.isOnSameTeam(player)) continue;
            double dx = player.posX - target.posX, dz = player.posZ - target.posZ;
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 0.001D) continue;
            if (pull) {
                target.motionX += dx / length * force;
                target.motionZ += dz / length * force;
            } else target.motionY = Math.max(target.motionY, force);
            target.velocityChanged = true;
        }
    }

    private static List<EntityLivingBase> nearby(EntityPlayer player, double x, double y, double z, double radius) {
        AxisAlignedBB area = new AxisAlignedBB(x - radius, y - radius, z - radius,
            x + radius, y + radius, z + radius);
        return player.world.getEntitiesWithinAABB(EntityLivingBase.class, area);
    }

    private static void blinkBehind(EntityPlayer player, EntityLivingBase target) {
        Vec3d look = target.getLook(1.0F);
        double x = target.posX - look.x * 1.5D;
        double y = target.posY;
        double z = target.posZ - look.z * 1.5D;
        AxisAlignedBB destination = player.getEntityBoundingBox().offset(x - player.posX, y - player.posY, z - player.posZ);
        if (player.world.getCollisionBoxes(player, destination).isEmpty()) {
            player.setPositionAndUpdate(x, y, z);
            player.fallDistance = 0.0F;
        }
    }

    private static void blinkSafeForward(EntityPlayer player, double distance) {
        Vec3d look = player.getLook(1.0F);
        for (double d = distance; d >= 1.0D; d -= 0.5D) {
            double x = player.posX + look.x * d, y = player.posY + look.y * d, z = player.posZ + look.z * d;
            AxisAlignedBB box = player.getEntityBoundingBox().offset(x - player.posX, y - player.posY, z - player.posZ);
            if (player.world.getCollisionBoxes(player, box).isEmpty()) {
                player.setPositionAndUpdate(x, y, z); player.fallDistance = 0.0F; return;
            }
        }
        dash(player, 0.65D);
    }

    private static void lunge(EntityPlayer player, EntityLivingBase target, double speed) {
        Vec3d delta = target.getPositionVector().subtract(player.getPositionVector()).normalize();
        player.motionX = delta.x * speed;
        player.motionY = Math.max(player.motionY, 0.18D);
        player.motionZ = delta.z * speed;
        player.velocityChanged = true;
    }

    private static void dash(EntityPlayer player, double speed) {
        Vec3d look = player.getLook(1.0F);
        player.motionX = look.x * speed;
        player.motionY = Math.max(player.motionY, look.y * speed + 0.18D);
        player.motionZ = look.z * speed;
        player.fallDistance = 0.0F;
        player.velocityChanged = true;
    }

    private static void pullToward(EntityPlayer player, EntityLivingBase target, double force) {
        Vec3d delta = target.getPositionVector().subtract(player.getPositionVector()).normalize();
        player.motionX = delta.x * force;
        player.motionY = delta.y * force + 0.12D;
        player.motionZ = delta.z * force;
        player.velocityChanged = true;
    }

    private static void add(EntityLivingBase entity, net.minecraft.potion.Potion potion, int duration, int amplifier) {
        entity.addPotionEffect(new PotionEffect(potion, duration, amplifier, false, true));
    }
}
