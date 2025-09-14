package com.yourname.combatfix.client;

import com.yourname.combatfix.utils.ConfigHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class CombatRenderer {
    private Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        // REMOVIDO: Sem rendering debug para manter 100% silencioso
    }

    private void renderImprovedHitboxes(float partialTicks) {
        double playerX = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * partialTicks;
        double playerY = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * partialTicks;
        double playerZ = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * partialTicks;

        GL11.glPushMatrix();
        GL11.glTranslated(-playerX, -playerY, -playerZ);

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glLineWidth(2.0F);

        // Renderizar hitboxes melhoradas de entidades próximas
        List<Entity> entities = mc.theWorld.loadedEntityList;
        for (Object obj : entities) {
            Entity entity = (Entity) obj;

            if (entity == mc.thePlayer || !(entity instanceof EntityLivingBase)) {
                continue;
            }

            double distance = mc.thePlayer.getDistanceToEntity(entity);
            if (distance > 10) continue;

            // Hitbox original
            renderHitbox(entity.boundingBox, 1.0f, 0.0f, 0.0f, 0.3f);

            // Hitbox melhorada
            AxisAlignedBB improvedBB = entity.boundingBox.expand(
                    ConfigHandler.hitboxExpansion,
                    ConfigHandler.hitboxExpansion,
                    ConfigHandler.hitboxExpansion
            );
            renderHitbox(improvedBB, 0.0f, 1.0f, 0.0f, 0.2f);
        }

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    private void renderHitbox(AxisAlignedBB bb, float r, float g, float b, float a) {
        GL11.glColor4f(r, g, b, a);

        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawing(GL11.GL_LINE_LOOP);

        // Bottom face
        tessellator.addVertex(bb.minX, bb.minY, bb.minZ);
        tessellator.addVertex(bb.maxX, bb.minY, bb.minZ);
        tessellator.addVertex(bb.maxX, bb.minY, bb.maxZ);
        tessellator.addVertex(bb.minX, bb.minY, bb.maxZ);

        tessellator.draw();

        // Top face
        tessellator.startDrawing(GL11.GL_LINE_LOOP);
        tessellator.addVertex(bb.minX, bb.maxY, bb.minZ);
        tessellator.addVertex(bb.maxX, bb.maxY, bb.minZ);
        tessellator.addVertex(bb.maxX, bb.maxY, bb.maxZ);
        tessellator.addVertex(bb.minX, bb.maxY, bb.maxZ);
        tessellator.draw();

        // Vertical lines
        tessellator.startDrawing(GL11.GL_LINES);
        tessellator.addVertex(bb.minX, bb.minY, bb.minZ);
        tessellator.addVertex(bb.minX, bb.maxY, bb.minZ);

        tessellator.addVertex(bb.maxX, bb.minY, bb.minZ);
        tessellator.addVertex(bb.maxX, bb.maxY, bb.minZ);

        tessellator.addVertex(bb.maxX, bb.minY, bb.maxZ);
        tessellator.addVertex(bb.maxX, bb.maxY, bb.maxZ);

        tessellator.addVertex(bb.minX, bb.minY, bb.maxZ);
        tessellator.addVertex(bb.minX, bb.maxY, bb.maxZ);
        tessellator.draw();
    }
}