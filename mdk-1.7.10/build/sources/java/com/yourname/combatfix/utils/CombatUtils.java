package com.yourname.combatfix.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class CombatUtils {

    /**
     * Obtém o ping do jogador
     */
    public static int getPlayerPing() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.thePlayer == null || !(mc.getNetHandler() instanceof NetHandlerPlayClient)) {
            return 0;
        }

        NetHandlerPlayClient netHandler = (NetHandlerPlayClient) mc.getNetHandler();

        try {
            // Tentar obter ping via reflection ou estimativa
            return Math.max(0, Math.min(1000, estimatePing()));
        } catch (Exception e) {
            return 50; // Default ping
        }
    }

    /**
     * Estima ping baseado em performance do cliente
     */
    private static int estimatePing() {
        Minecraft mc = Minecraft.getMinecraft();

        // Estimativa básica baseada no FPS e lag do cliente
        int fps = mc.debug.split(" ")[0].equals("") ? 60 :
                Integer.parseInt(mc.debug.split(" ")[0].split("/")[0]);

        if (fps < 30) return 100;
        if (fps < 60) return 75;
        return 50;
    }

    /**
     * Calcula distância 3D entre duas entidades
     */
    public static double getDistance3D(Entity e1, Entity e2) {
        double dx = e1.posX - e2.posX;
        double dy = e1.posY - e2.posY;
        double dz = e1.posZ - e2.posZ;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Verifica se entidade está no campo de visão
     */
    public static boolean isInFOV(EntityPlayer player, Entity target, float maxAngle) {
        Vec3 playerLook = player.getLookVec();
        Vec3 toTarget = Vec3.createVectorHelper(
                target.posX - player.posX,
                target.posY - player.posY,
                target.posZ - player.posZ
        ).normalize();

        double dot = playerLook.dotProduct(toTarget);
        double angle = Math.acos(dot) * (180.0 / Math.PI);

        return angle <= maxAngle;
    }

    /**
     * Calcula velocidade da entidade
     */
    public static Vec3 getEntityVelocity(Entity entity) {
        return Vec3.createVectorHelper(
                entity.motionX,
                entity.motionY,
                entity.motionZ
        );
    }

    /**
     * Prediz posição futura da entidade
     */
    public static Vec3 predictEntityPosition(Entity entity, int ticks) {
        Vec3 velocity = getEntityVelocity(entity);

        return Vec3.createVectorHelper(
                entity.posX + velocity.xCoord * ticks,
                entity.posY + velocity.yCoord * ticks,
                entity.posZ + velocity.zCoord * ticks
        );
    }

    /**
     * Verifica se duas hitboxes se interceptam
     */
    public static boolean doHitboxesIntersect(AxisAlignedBB bb1, AxisAlignedBB bb2) {
        return bb1.intersectsWith(bb2);
    }

    /**
     * Expande hitbox por um valor
     */
    public static AxisAlignedBB expandHitbox(AxisAlignedBB bb, double expansion) {
        return bb.expand(expansion, expansion, expansion);
    }

    /**
     * Calcula o centro de uma hitbox
     */
    public static Vec3 getHitboxCenter(AxisAlignedBB bb) {
        return Vec3.createVectorHelper(
                (bb.minX + bb.maxX) / 2.0,
                (bb.minY + bb.maxY) / 2.0,
                (bb.minZ + bb.maxZ) / 2.0
        );
    }

    /**
     * Verifica se jogador está sprintando
     */
    public static boolean isPlayerSprinting(EntityPlayer player) {
        return player.isSprinting();
    }

    /**
     * Calcula dano crítico
     */
    public static boolean isCriticalHit(EntityPlayer player) {
        return player.fallDistance > 0.0F &&
                !player.onGround &&
                !player.isOnLadder() &&
                !player.isInWater() &&
                !player.isPotionActive(net.minecraft.potion.Potion.blindness) &&
                player.ridingEntity == null;
    }

    /**
     * Normaliza ângulos
     */
    public static float wrapAngleTo180(float angle) {
        return MathHelper.wrapAngleTo180_float(angle);
    }
}