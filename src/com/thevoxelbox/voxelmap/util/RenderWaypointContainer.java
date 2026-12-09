package com.thevoxelbox.voxelmap.util;

import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.util.ClientRef;
import com.thevoxelbox.voxelmap.MapSettingsManager;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWaypointContainer extends Render {
   public MapSettingsManager options = null;

   public RenderWaypointContainer(MapSettingsManager options) {
      this.options = options;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1Entity) {
      return new ResourceLocation("", "");
   }

   public void doRenderWaypoints(EntityWaypointContainer par1EntityWaypointContainer, double baseX, double baseY, double baseZ, float par8, float par9) {
      if (ClientRef.cb.getModuleManager().minmap.isIsEditable()) {
         for (Waypoint var11 : par1EntityWaypointContainer.wayPts) {
            if (var11.isActive()) {
               int var12 = var11.getZ();
               int var13 = var11.getX();
               int var14 = var11.getY();
               double var15 = Math.sqrt(var11.getDistanceSqToEntity(this.renderManager.livingPlayer));
               if (this.options.slopemap && par1EntityWaypointContainer.worldObj.getChunkFromBlockCoords(var12, var13).isChunkLoaded) {
                  double var17 = 0.0 - RenderManager.renderPosY;
                  this.renderBeam(var11, (double)var12 - RenderManager.renderPosX, var17, (double)var13 - RenderManager.renderPosZ, 64.0F, var15);
               }

               if (this.options.dlSafe && !this.options.game.gameSettings.hideGUI) {
                  String var19 = var11.name;
                  this.renderLabel(var11, var19, baseX + (double)var12, baseY + (double)var14 + 1.0, baseZ + (double)var13, 64, var15);
               }
            }
         }
      }
   }

   public void renderBeam(Waypoint par1EntityWaypoint, double baseX, double baseY, double baseZ, float par8, double distance) {
      Tessellator var11 = Tessellator.instance;
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.1F);
      HudCache.glBlendFunc(770, 1);
      short var12 = 256;
      float var13 = 0.02F;
      double var14 = 1.05;
      double var16 = 1.05;
      float var18 = par1EntityWaypoint.red;
      float var19 = par1EntityWaypoint.blue;
      float var20 = par1EntityWaypoint.green;
      float var21 = distance < 30.0 ? (float)distance / 30.0F : 1.0F;
      if (var21 < 0.2F) {
         var21 = 0.2F;
      }

      for (int var22 = 0; var22 < 4; var22++) {
         var11.startDrawing(5);
         var11.setColorRGBA_F(var18 * var13, var20 * var13, var19 * var13, 0.8F * var21);
         double var23 = 0.1 + (double)var22 * 1.0116279F * 0.19770114834170974;
         var23 *= var14;
         double var25 = 0.1 + (double)var22 * 0.010989011F * 18.1999995423481;
         var25 *= var16;

         for (int var27 = 0; var27 < 5; var27++) {
            double var28 = baseX + 0.5 - var23;
            double var30 = baseZ + 0.5 - var23;
            if (var27 == 1 || var27 == 2) {
               var28 += var23 * 2.0;
            }

            if (var27 == 2 || var27 == 3) {
               var30 += var23 * 2.0;
            }

            double var32 = baseX + 0.5 - var25;
            double var34 = baseZ + 0.5 - var25;
            if (var27 == 1 || var27 == 2) {
               var32 += var25 * 2.0;
            }

            if (var27 == 2 || var27 == 3) {
               var34 += var25 * 2.0;
            }

            var11.addVertex(var32, baseY + 0.0, var34);
            var11.addVertex(var28, baseY + (double)var12, var30);
         }

         var11.draw();
      }

      GL11.glDisable(3042);
      GL11.glEnable(2912);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glDepthMask(true);
   }

   public void renderLabel(Waypoint par1EntityWaypoint, String par2Str, double par3, double par5, double par7, int par9, double distance) {
      GL11.glAlphaFunc(516, 0.1F);
      if (distance <= (double)this.options.maxWaypointDisplayDistance || this.options.maxWaypointDisplayDistance < 0) {
         par2Str = par2Str + " (" + (int)distance + "m)";
         double var12 = (double)(this.options.game.gameSettings.getOptionFloatValue(GameSettings.Options.RENDER_DISTANCE) * 16.0F)
            * 0.05660377358490566
            * 13.25;
         double var14 = distance;
         if (distance > var12) {
            par3 = par3 / distance * var12;
            par5 = par5 / distance * var12;
            par7 = par7 / distance * var12;
            var14 = var12;
         }

         FontRenderer var16 = this.getFontRendererFromRenderManager();
         float var17 = ((float)var14 * 1.0588236F * 0.09444444F + 1.0F) * 0.005148387F * 5.1666665F;
         GL11.glPushMatrix();
         GL11.glTranslatef((float)par3 + 0.5F, (float)par5 + 1.3F, (float)par7 + 0.5F);
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(-var17, -var17, var17);
         GL11.glDisable(2896);
         GL11.glDisable(2912);
         GL11.glDepthMask(false);
         GL11.glDisable(2929);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 771);
         Tessellator var18 = Tessellator.instance;
         byte var19 = 0;
         GL11.glDisable(3553);
         int var20 = var16.getStringWidth(par2Str) / 2;
         GL11.glEnable(2929);
         if (distance < var12) {
            GL11.glDepthMask(true);
         }

         float var21 = distance < 30.0 ? (float)distance / 30.0F : 1.0F;
         if (var21 < 0.2F) {
            var21 = 0.2F;
         }

         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, 3.0F);
         var18.startDrawingQuads();
         var18.setColorRGBA_F(par1EntityWaypoint.red, par1EntityWaypoint.green, par1EntityWaypoint.blue, 0.6F * var21);
         var18.addVertex((double)(-var20 - 2), (double)(-2 + var19), 0.0);
         var18.addVertex((double)(-var20 - 2), (double)(9 + var19), 0.0);
         var18.addVertex((double)(var20 + 2), (double)(9 + var19), 0.0);
         var18.addVertex((double)(var20 + 2), (double)(-2 + var19), 0.0);
         var18.draw();
         GL11.glPolygonOffset(1.0F, 1.0F);
         var18.startDrawingQuads();
         var18.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.15F);
         var18.addVertex((double)(-var20 - 1), (double)(-1 + var19), 0.0);
         var18.addVertex((double)(-var20 - 1), (double)(8 + var19), 0.0);
         var18.addVertex((double)(var20 + 1), (double)(8 + var19), 0.0);
         var18.addVertex((double)(var20 + 1), (double)(-1 + var19), 0.0);
         var18.draw();
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         GL11.glPolygonOffset(1.0F, 7.0F);
         var18.startDrawingQuads();
         var18.setColorRGBA_F(par1EntityWaypoint.red, par1EntityWaypoint.green, par1EntityWaypoint.blue, 0.15F * var21);
         var18.addVertex((double)(-var20 - 2), (double)(-2 + var19), 0.0);
         var18.addVertex((double)(-var20 - 2), (double)(9 + var19), 0.0);
         var18.addVertex((double)(var20 + 2), (double)(9 + var19), 0.0);
         var18.addVertex((double)(var20 + 2), (double)(-2 + var19), 0.0);
         var18.draw();
         GL11.glPolygonOffset(1.0F, 5.0F);
         var18.startDrawingQuads();
         var18.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.15F * var21);
         var18.addVertex((double)(-var20 - 1), (double)(-1 + var19), 0.0);
         var18.addVertex((double)(-var20 - 1), (double)(8 + var19), 0.0);
         var18.addVertex((double)(var20 + 1), (double)(8 + var19), 0.0);
         var18.addVertex((double)(var20 + 1), (double)(-1 + var19), 0.0);
         var18.draw();
         GL11.glDisable(32823);
         GL11.glEnable(3553);
         int var22 = 13421772;
         int var23 = 16777215;
         var16.drawString(par2Str, -var16.getStringWidth(par2Str) / 2, var19, var22 | (int)(255.0F * var21) << 24);
         GL11.glEnable(2929);
         var16.drawString(par2Str, -var16.getStringWidth(par2Str) / 2, var19, var23 | (int)(255.0F * var21) << 24);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         GL11.glEnable(2912);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void doRender(Entity par1Entity, double par2, double par4, double par6, float par8, float par9) {
      this.doRenderWaypoints((EntityWaypointContainer)par1Entity, par2, par4, par6, par8, par9);
   }
}
