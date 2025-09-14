package com.yourname.combatfix.network.packets;

import com.yourname.combatfix.CombatFixMod;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

public class PacketSyncCombat implements IMessage {
    private int entityId;
    private double posX, posY, posZ;
    private long timestamp;

    public PacketSyncCombat() {}

    public PacketSyncCombat(int entityId, double posX, double posY, double posZ) {
        this.entityId = entityId;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        posX = buf.readDouble();
        posY = buf.readDouble();
        posZ = buf.readDouble();
        timestamp = buf.readLong();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeDouble(posX);
        buf.writeDouble(posY);
        buf.writeDouble(posZ);
        buf.writeLong(timestamp);
    }

    public static class Handler implements IMessageHandler<PacketSyncCombat, IMessage> {
        @Override
        public IMessage onMessage(PacketSyncCombat message, MessageContext ctx) {
            Minecraft mc = Minecraft.getMinecraft();

            if (mc.theWorld == null) {
                return null;
            }

            // Sincronizar dados de combate no cliente
            // Isso pode ser usado para melhorar a precisão do hit registration

            return null;
        }
    }
}