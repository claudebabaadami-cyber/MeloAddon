package com.melo.superheroes.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Server-authoritative Spider-Man traversal: web pull and a short wall-cling. */
public final class SpiderWebMechanics {
    private static final Map<UUID, Integer> CLING_TICKS = new HashMap<UUID, Integer>();

    private SpiderWebMechanics() {}

    public static void webPull(EntityPlayer player) {
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d end = eye.addVector(look.x * 24.0D, look.y * 24.0D, look.z * 24.0D);
        RayTraceResult hit = player.world.rayTraceBlocks(eye, end, false, true, false);
        Vec3d target = hit != null && hit.hitVec != null ? hit.hitVec : end;
        Vec3d delta = target.subtract(eye);
        double length = Math.sqrt(delta.x * delta.x + delta.y * delta.y + delta.z * delta.z);
        if (length < 0.001D) return;
        double speed = hit == null ? 1.15D : 1.35D;
        player.motionX = delta.x / length * speed;
        player.motionY = delta.y / length * speed + 0.12D;
        player.motionZ = delta.z / length * speed;
        player.fallDistance = 0.0F;
        player.velocityChanged = true;
    }

    public static void attachToWall(EntityPlayer player) {
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d end = eye.addVector(look.x * 4.5D, look.y * 4.5D, look.z * 4.5D);
        RayTraceResult hit = player.world.rayTraceBlocks(eye, end, false, true, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) return;
        CLING_TICKS.put(player.getUniqueID(), Integer.valueOf(50));
        Vec3d delta = hit.hitVec.subtract(eye);
        double length = Math.sqrt(delta.x * delta.x + delta.y * delta.y + delta.z * delta.z);
        if (length > 0.001D) {
            player.motionX = delta.x / length * 0.35D;
            player.motionZ = delta.z / length * 0.35D;
        }
        player.motionY = 0.0D;
        player.fallDistance = 0.0F;
        player.velocityChanged = true;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer player = event.player;
        UUID id = player.getUniqueID();
        Integer remaining = CLING_TICKS.get(id);
        if (remaining == null) return;

        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d end = eye.addVector(look.x * 1.8D, look.y * 1.8D, look.z * 1.8D);
        RayTraceResult hit = player.world.rayTraceBlocks(eye, end, false, true, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK || remaining.intValue() <= 1) {
            CLING_TICKS.remove(id);
            return;
        }
        CLING_TICKS.put(id, Integer.valueOf(remaining.intValue() - 1));
        player.motionY = 0.0D;
        player.motionX *= 0.15D;
        player.motionZ *= 0.15D;
        player.fallDistance = 0.0F;
        player.velocityChanged = true;
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CLING_TICKS.remove(event.player.getUniqueID());
    }
}
