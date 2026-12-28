package com.melo.superheroes.registry;

import com.melo.superheroes.MeloSuperheroes;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Six distinct Infinity Stone powers and a combined Gauntlet ability. */
@Mod.EventBusSubscriber(modid = MeloSuperheroes.MODID)
public final class InfinityArtifacts {
    public static final Item[] ITEMS = new Item[7];

    private InfinityArtifacts() {}

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Item> event) {
        if (!MeloSuperheroes.ENABLED) return;
        for (int i = 0; i < ITEMS.length; i++) {
            ITEMS[i] = new InfinityArtifactItem(i)
                .setRegistryName(MeloSuperheroes.MODID, "infinity_" + i)
                .setUnlocalizedName(MeloSuperheroes.MODID + ".infinity_" + i)
                .setCreativeTab(CreativeTabs.MISC);
            event.getRegistry().register(ITEMS[i]);
        }
    }

    public static final class InfinityArtifactItem extends Item {
        private final int kind;

        InfinityArtifactItem(int kind) {
            this.kind = kind;
            setMaxStackSize(1);
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote) activate(world, player);
            return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
        }

        private void activate(World world, EntityPlayer player) {
            switch (kind) {
                case 0: // Space: blink toward the looked-at point.
                    blink(world, player);
                    break;
                case 1: // Mind: briefly disrupt nearby living targets.
                    affectNearby(world, player, MobEffects.SLOWNESS, 120, 1);
                    affectNearby(world, player, MobEffects.WEAKNESS, 120, 0);
                    player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 240, 0));
                    break;
                case 2: // Reality: concealment and enhanced perception.
                    player.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 180, 0));
                    player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 240, 0));
                    player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 180, 1));
                    break;
                case 3: // Power: short high-output combat state.
                    player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 240, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 200, 1));
                    player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 240, 1));
                    break;
                case 4: // Time: accelerate the holder and slow nearby targets.
                    player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 180, 2));
                    affectNearby(world, player, MobEffects.SLOWNESS, 100, 2);
                    break;
                case 5: // Soul: recovery and a temporary soul shield.
                    player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 240, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 240, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 180, 1));
                    break;
                case 6: // Gauntlet: combine all six stone signatures.
                    player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 260, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 260, 0));
                    player.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 140, 0));
                    player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 260, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 260, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 260, 2));
                    player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 260, 3));
                    affectNearby(world, player, MobEffects.SLOWNESS, 100, 1);
                    break;
                default:
                    break;
            }
        }

        private static void blink(World world, EntityPlayer player) {
            Vec3d start = player.getPositionEyes(1.0F);
            Vec3d look = player.getLook(1.0F);
            Vec3d end = start.addVector(look.x * 16.0D, look.y * 16.0D, look.z * 16.0D);
            RayTraceResult hit = world.rayTraceBlocks(start, end, false, true, false);
            Vec3d destination = hit != null && hit.hitVec != null
                ? hit.hitVec.subtract(look.scale(1.25D))
                : player.getPositionVector().addVector(look.x * 8.0D, look.y * 8.0D, look.z * 8.0D);
            double x = destination.x;
            double y = destination.y;
            double z = destination.z;
            AxisAlignedBB targetBox = player.getEntityBoundingBox().offset(
                x - player.posX, y - player.posY, z - player.posZ);
            if (!world.getCollisionBoxes(player, targetBox).isEmpty()) return;
            player.setPositionAndUpdate(x, y, z);
            player.motionX = 0.0D;
            player.motionY = 0.0D;
            player.motionZ = 0.0D;
            player.fallDistance = 0.0F;
        }

        private static void affectNearby(World world, EntityPlayer player,
                net.minecraft.potion.Potion potion, int duration, int amplifier) {
            AxisAlignedBB area = player.getEntityBoundingBox().grow(8.0D);
            List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, area);
            for (EntityLivingBase target : targets) {
                if (target != player && target.isEntityAlive()) {
                    target.addPotionEffect(new PotionEffect(potion, duration, amplifier));
                }
            }
        }
    }
}
