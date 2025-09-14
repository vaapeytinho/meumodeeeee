package com.yourname.combatfix.core;

import com.yourname.combatfix.utils.CombatUtils;
import com.yourname.combatfix.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import java.util.HashMap;
import java.util.Map;

public class CombatHandler {
    private static final double REACH_DISTANCE = 4.0D;
    private static final int LAG_COMPENSATION_TICKS = 3;

    private Map<Entity, Vec3> entityPositionHistory;
    private Map<Entity, Long> lastHitTime;
    private Minecraft mc;

    public CombatHandler() {
        this.mc = Minecraft.getMinecraft();
        this.entityPositionHistory = new HashMap<Entity, Vec3>();
        this.lastHitTime = new HashMap<Entity, Long>();
    }

    /**
     * Melhora a detecção de hits com compensação de lag
     */
    public MovingObjectPosition getImprovedMouseOver(float partialTicks) {
        if (mc.theWorld == null || mc.thePlayer == null) {
            return null;
        }

        Entity entity = mc.getRenderViewEntity();
        if (entity == null) return null;

        double reachDistance = REACH_DISTANCE;
        MovingObjectPosition objectMouseOver = entity.rayTrace(reachDistance, partialTicks);

        Vec3 eyePos = entity.getPosition(partialTicks);
        Vec3 lookVec = entity.getLook(partialTicks);
        Vec3 reachVec = eyePos.addVector(
                lookVec.xCoord * reachDistance,
                lookVec.yCoord * reachDistance,
                lookVec.zCoord * reachDistance
        );

        double closestDistance = reachDistance;
        if (objectMouseOver != null) {
            closestDistance = objectMouseOver.hitVec.distanceTo(eyePos);
        }

        Entity pointedEntity = null;

        // Melhor detecção de entidades com compensação de lag
        for (Object obj : mc.theWorld.loadedEntityList) {
            Entity testEntity = (Entity) obj;

            if (testEntity == entity || !testEntity.canBeCollidedWith()) {
                continue;
            }

            // Aplicar compensação de lag
            Vec3 compensatedPos = getCompensatedPosition(testEntity, partialTicks);
            AxisAlignedBB expandedBB = getImprovedHitbox(testEntity, compensatedPos);

            MovingObjectPosition intercept = expandedBB.calculateIntercept(eyePos, reachVec);

            if (intercept != null) {
                double distance = eyePos.distanceTo(intercept.hitVec);

                if (distance < closestDistance || distance < reachDistance) {
                    pointedEntity = testEntity;
                    closestDistance = distance;

                    if (objectMouseOver == null) {
                        objectMouseOver = new MovingObjectPosition(testEntity, intercept.hitVec);
                    }
                }
            }
        }

        if (pointedEntity != null && (objectMouseOver == null ||
                eyePos.distanceTo(objectMouseOver.hitVec) > eyePos.distanceTo(pointedEntity.getPosition(partialTicks)))) {
            objectMouseOver = new MovingObjectPosition(pointedEntity);
        }

        return objectMouseOver;
    }

    /**
     * Calcula posição compensada por lag
     */
    private Vec3 getCompensatedPosition(Entity entity, float partialTicks) {
        Vec3 currentPos = entity.getPosition(partialTicks);

        if (!entityPositionHistory.containsKey(entity)) {
            entityPositionHistory.put(entity, currentPos);
            return currentPos;
        }

        Vec3 lastPos = entityPositionHistory.get(entity);
        entityPositionHistory.put(entity, currentPos);

        // Compensação baseada no ping do jogador
        int ping = CombatUtils.getPlayerPing();
        double compensation = Math.min(ping / 50.0, LAG_COMPENSATION_TICKS) * partialTicks;

        Vec3 velocity = currentPos.subtract(lastPos);
        return currentPos.addVector(
                velocity.xCoord * compensation,
                velocity.yCoord * compensation,
                velocity.zCoord * compensation
        );
    }

    /**
     * Melhora as hitboxes das entidades
     */
    private AxisAlignedBB getImprovedHitbox(Entity entity, Vec3 position) {
        double expand = 0.1D; // Pequena expansão para melhorar hit registration

        AxisAlignedBB bb = AxisAlignedBB.getBoundingBox(
                position.xCoord - entity.width / 2 - expand,
                position.yCoord - expand,
                position.zCoord - entity.width / 2 - expand,
                position.xCoord + entity.width / 2 + expand,
                position.yCoord + entity.height + expand,
                position.zCoord + entity.width / 2 + expand
        );

        return bb;
    }

    /**
     * REMOVIDO: Sem anti-spam artificial - deixar vanilla
     */
    public boolean canAttackEntity(Entity entity) {
        return true; // Vanilla behavior
    }

    /**
     * Limpa dados antigos para evitar memory leak
     */
    public void cleanupOldData() {
        long currentTime = System.currentTimeMillis();

        lastHitTime.entrySet().removeIf(entry ->
                currentTime - entry.getValue() > 10000); // Remove dados > 10s

        entityPositionHistory.entrySet().removeIf(entry ->
                entry.getKey().isDead ||
                        mc.thePlayer.getDistanceToEntity(entry.getKey()) > 100);
    }
}