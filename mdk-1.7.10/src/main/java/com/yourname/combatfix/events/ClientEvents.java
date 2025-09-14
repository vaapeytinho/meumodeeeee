package com.yourname.combatfix.events;

import com.yourname.combatfix.CombatFixMod;
import com.yourname.combatfix.utils.ConfigHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.input.Mouse;

public class ClientEvents {
    private Minecraft mc = Minecraft.getMinecraft();
    private long lastClickTime = 0;

    @SubscribeEvent
    public void onMouseClick(MouseEvent event) {
        if (mc.currentScreen != null || !ConfigHandler.enableHitOptimization) {
            return;
        }

        // Botão esquerdo (ataque)
        if (event.button == 0 && event.buttonstate) {
            handleAttackClick();
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        // Teclas de debug ou configuração
        if (ConfigHandler.debugMode && mc.currentScreen == null) {
            // Por exemplo, F6 para toggle debug info
            if (org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_F6)) {
                toggleDebugInfo();
            }
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !ConfigHandler.debugMode) {
            return;
        }

        renderDebugInfo();
    }

    private void handleAttackClick() {
        long currentTime = System.currentTimeMillis();

        // Anti-spam protection
        if (currentTime - lastClickTime < ConfigHandler.minTimeBetweenHits) {
            return;
        }
        lastClickTime = currentTime;

        // Usar nossa detecção melhorada
        MovingObjectPosition mouseOver = CombatFixMod.combatHandler.getImprovedMouseOver(mc.timer.renderPartialTicks);

        if (mouseOver != null && mouseOver.entityHit != null) {
            Entity target = mouseOver.entityHit;

            // Debug info
            if (ConfigHandler.debugMode) {
                double distance = mc.thePlayer.getDistanceToEntity(target);
                mc.thePlayer.addChatMessage(new ChatComponentText(
                        "§aHit detected: " + target.getClass().getSimpleName() +
                                " at distance " + String.format("%.2f", distance)
                ));
            }
        }
    }

    // REMOVIDOS: Métodos de debug para manter 100% silencioso
}