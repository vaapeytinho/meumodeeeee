package com.yourname.combatfix.network.packets;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketHitOptimizer implements IMessage {
    private int targetEntityId;
    private double playerX, playerY, playerZ;
    private float lagCompensation;

    public PacketHitOptimizer() {}

    public PacketHitOptimizer(int targetEntityId, double playerX, double playerY, double playerZ, float lagCompensation) {
        this.targetEntityId = targetEntityId;
        this.playerX = playerX;
        this.playerY = playerY;
        this.playerZ = playerZ;
        this.lagCompensation = lagCompensation;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        targetEntityId = buf.readInt();
        playerX = buf.readDouble();
        playerY = buf.readDouble();
        playerZ = buf.readDouble();
        lagCompensation = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(targetEntityId);
        buf.writeDouble(playerX);
        buf.writeDouble(playerY);
        buf.writeDouble(playerZ);
        buf.writeFloat(lagCompensation);
    }

    public static class Handler implements IMessageHandler<PacketHitOptimizer, IMessage> {
        @Override
        public IMessage onMessage(PacketHitOptimizer message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;

            if (player == null || player.worldObj == null) {
                return null;
            }

            // Validar distância para evitar hacks
            double distance = player.getDistance(message.playerX, message.playerY, message.playerZ);
            if (distance > 0.5) { // Se jogador se moveu muito, ignorar
                return null;
            }

            // Encontrar entidade alvo
            Entity target = null;
            for (Object obj : player.worldObj.loadedEntityList) {
                Entity entity = (Entity) obj;
                if (entity.getEntityId() == message.targetEntityId) {
                    target = entity;
                    break;
                }
            }

            if (target == null || target == player) {
                return null;
            }

            // Validar alcance VANILLA (3.0 blocos)
            double reachDistance = player.getDistanceToEntity(target);
            if (reachDistance > 3.0) { // Reach vanilla correto
                return null;
            }

            // Aplicar hit otimizado (server-side processing)
            processOptimizedHit(player, target, message.lagCompensation);

            return null;
        }

        private void processOptimizedHit(EntityPlayerMP player, Entity target, float lagCompensation) {
            // Aqui você pode implementar lógica server-side adicional
            // Por exemplo, melhorar o timing do hit baseado na compensação de lag

            // Nota: A maior parte da melhoria acontece client-side
            // Esta é apenas uma validação/otimização adicional
        }
    }
}