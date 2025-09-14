package com.yourname.combatfix.events;

import com.yourname.combatfix.CombatFixMod;
import com.yourname.combatfix.network.NetworkHandler;
import com.yourname.combatfix.network.packets.PacketHitOptimizer;
import com.yourname.combatfix.utils.CombatUtils;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

public class CombatEvents {
    private Minecraft mc = Minecraft.getMinecraft();
    private int tickCounter = 0;
    private long lastAttackTime = 0;

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttackEntity(AttackEntityEvent event) {
        if (event.target == null || event.entityPlayer == null) {
            return;
        }

        // Verificar se pode atacar (anti-spam)
        if (!CombatFixMod.combatHandler.canAttackEntity(event.target)) {
            event.setCanceled(true);
            return;
        }

        // Otimizar timing do ataque
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastAttackTime < 50) { // Max 20 CPS
            return;
        }
        lastAttackTime = currentTime;

        // Melhorar precisão do hit
        if (event.entityPlayer == mc.thePlayer) {
            optimizeAttack(event.target);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.theWorld == null) {
            return;
        }

        tickCounter++;

        // Limpeza de dados a cada 5 segundos
        if (tickCounter % 100 == 0) {
            CombatFixMod.combatHandler.cleanupOldData();
        }

        // Atualizar mouse over com melhor detecção
        if (tickCounter % 2 == 0) { // A cada 2 ticks para performance
            updateMouseOver();
        }
    }

    private void optimizePacketTiming(Entity target) {
        if (mc.thePlayer == null) return;

        // SÓ otimizar timing de envio do packet (como 1.8.9)
        // Sem modificar reach, hitbox ou CPS

        if (mc.theWorld.isRemote && ConfigHandler.enablePacketOptimization) {
            PacketHitOptimizer packet = new PacketHitOptimizer(
                    target.getEntityId(),
                    mc.thePlayer.posX,
                    mc.thePlayer.posY,
                    mc.thePlayer.posZ,
                    0.0f // Sem lag compensation artificial
            );
            NetworkHandler.INSTANCE.sendToServer(packet);
        }
    }

    private void updateHitDetection() {
        if (mc.thePlayer == null || mc.currentScreen != null) {
            return;
        }

        // Usar APENAS detecção melhorada (sem modificar hitbox)
        MovingObjectPosition improved = CombatFixMod.combatHandler.getImprovedHitDetection(mc.timer.renderPartialTicks);

        if (improved != null && improved.entityHit != null) {
            // Atualizar apenas se for mais preciso
            if (mc.objectMouseOver == null ||
                    mc.objectMouseOver.entityHit != improved.entityHit) {
                mc.objectMouseOver = improved;
            }
        }
    }
}