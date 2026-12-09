package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.type.DisconnectEvent;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.util.teammates.OffscreenDirection;
import com.cheatbreaker.client.util.teammates.Teammate;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class TeammatesModule {
   public FloatBuffer modelViewMatrixBuffer = BufferUtils.createFloatBuffer(16);
   public FloatBuffer projectionMatrixBuffer = BufferUtils.createFloatBuffer(16);
   private List<Teammate> teammates;
   private int[] intArray = new int[]{-15007996, -43234, -3603713, -16580641, -8912129, -16601345, -2786, -64828, -15629042, -10744187};
   private boolean field_619 = false;
   private Minecraft minecraft = Minecraft.getMinecraft();

   public TeammatesModule() {
      this.teammates = new ArrayList<>();
   }

   public double getDistance(double d, double d2, double d3) {
      double var7 = d - this.minecraft.thePlayer.posX;
      double var9 = d2 - this.minecraft.thePlayer.posY;
      double var11 = d3 - this.minecraft.thePlayer.posZ;
      return Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
   }

   private void onDraw(GuiDrawEvent guiDrawEvent) {
      if (!this.teammates.isEmpty()) {
         IntBuffer var2 = BufferUtils.createIntBuffer(16);
         GL11.glGetInteger(2978, var2);
         float var3 = this.minecraft.getTimer().renderPartialTicks;
         float var4 = (float)(this.minecraft.thePlayer.lastTickPosX + (this.minecraft.thePlayer.posX - this.minecraft.thePlayer.lastTickPosX) * (double)var3);
         float var5 = (float)(this.minecraft.thePlayer.lastTickPosY + (this.minecraft.thePlayer.posY - this.minecraft.thePlayer.lastTickPosY) * (double)var3);
         float var6 = (float)(this.minecraft.thePlayer.lastTickPosZ + (this.minecraft.thePlayer.posZ - this.minecraft.thePlayer.lastTickPosZ) * (double)var3);
         double var7 = (double)(this.minecraft.thePlayer.rotationPitch + (float)90) * 0.3249923327873289 * 9.666667F / (double)180;
         double var9 = (double)(this.minecraft.thePlayer.rotationYaw + (float)90) * 7.479982742083262 * 0.42F / (double)180;
         Vec3 var11 = new Vec3(Math.sin(var7) * Math.cos(var9), Math.cos(var7), Math.sin(var7) * Math.sin(var9));
         if (this.minecraft.gameSettings.thirdPersonView == 2) {
            var11 = new Vec3(var11.xCoord * (double)-1, var11.yCoord * (double)-1, var11.zCoord * (double)-1);
         }

         for (Teammate var13 : this.teammates) {
            EntityPlayer var14 = this.minecraft.theWorld.method_38(var13.method_276());
            if (var14 == null) {
               if (System.currentTimeMillis() - var13.method_277() <= var13.method_274()) {
                  double var15 = var13.method_278().getX() - (double)var4;
                  double var17 = var13.method_278().getY() - (double)var5;
                  double var19 = var13.method_278().getZ() - (double)var6;
                  double var21 = this.getDistance(var13.method_278().getX(), var13.method_278().getY(), var13.method_278().getZ());
                  double var23 = (double)(this.minecraft.gameSettings.getOptionFloatValue(GameSettings.Options.RENDER_DISTANCE) * (float)16);
                  if (var21 > var23) {
                     var15 = var15 / var21 * var23;
                     var17 = var17 / var21 * var23;
                     var19 = var19 / var21 * var23;
                  }

                  this.method_300(guiDrawEvent.getResolution(), var13, (float)var15, (float)var17, (float)var19, var2, var11, (int)var21);
               }
            } else if (var14 != this.minecraft.thePlayer) {
               float var25 = (float)(var14.lastTickPosX + (var14.posX - var14.lastTickPosX) * (double)var3 - (double)var4);
               float var16 = (float)(var14.lastTickPosY + (var14.posY - var14.lastTickPosY) * (double)var3 - (double)var5) + var14.height + 1.0F;
               float var26 = (float)(var14.lastTickPosZ + (var14.posZ - var14.lastTickPosZ) * (double)var3 - (double)var6);
               double var18 = this.getDistance(var14.posX, var14.posY, var14.posZ);
               this.method_300(guiDrawEvent.getResolution(), var13, var25, var16, var26, var2, var11, (int)var18);
            }
         }
      }
   }

   private void method_300(
      ScaledResolution scaledResolution, Teammate par2, float f, float f2, float f3, IntBuffer intBuffer, Vec3 lIllIIIIlllllIIlIllIIIIII2, int n
   ) {
      Vec3 var9 = new Vec3((double)f, (double)f2, (double)f3);
      double var10 = var9.lengthVector();
      var9 = var9.normalize();
      if (lIllIIIIlllllIIlIllIIIIII2.dotProduct(var9) <= 2.0714285F * 0.009655172572549829) {
         double var12 = 10.2F * 0.15228853561977318;
         double var14 = Math.sin(3.883357527820847 * 0.4F);
         double var16 = Math.cos(0.7150309097153498 * 2.1724138F);
         Vec3 var18 = lIllIIIIlllllIIlIllIIIIII2.crossProduct(var9);
         double var19 = var18.xCoord;
         double var21 = var18.yCoord;
         double var23 = var18.zCoord;
         double var25 = var16 + var19 * var19 * (1.0 - var16);
         double var27 = var19 * var21 * (1.0 - var16) - var23 * var14;
         double var29 = var19 * var23 * (1.0 - var16) + var21 * var14;
         double var31 = var21 * var19 * (1.0 - var16) + var23 * var14;
         double var33 = var16 + var21 * var21 * (1.0 - var16);
         double var35 = var21 * var23 * (1.0 - var16) - var19 * var14;
         double var37 = var23 * var19 * (1.0 - var16) - var21 * var14;
         double var39 = var23 * var21 * (1.0 - var16) + var19 * var14;
         double var41 = var16 + var23 * var23 * (1.0 - var16);
         f = (float)(
            var10 * (var25 * lIllIIIIlllllIIlIllIIIIII2.xCoord + var27 * lIllIIIIlllllIIlIllIIIIII2.yCoord + var29 * lIllIIIIlllllIIlIllIIIIII2.zCoord)
         );
         f2 = (float)(
            var10 * (var31 * lIllIIIIlllllIIlIllIIIIII2.xCoord + var33 * lIllIIIIlllllIIlIllIIIIII2.yCoord + var35 * lIllIIIIlllllIIlIllIIIIII2.zCoord)
         );
         f3 = (float)(
            var10 * (var37 * lIllIIIIlllllIIlIllIIIIII2.xCoord + var39 * lIllIIIIlllllIIlIllIIIIII2.yCoord + var41 * lIllIIIIlllllIIlIllIIIIII2.zCoord)
         );
      }

      FloatBuffer var44 = BufferUtils.createFloatBuffer(3);
      GLU.gluProject(f, f2, f3, this.modelViewMatrixBuffer, this.projectionMatrixBuffer, intBuffer, var44);
      float var13 = var44.get(0) / (float)scaledResolution.getScaleFactor();
      float var45 = var44.get(1) / (float)scaledResolution.getScaleFactor();
      OffscreenDirection var15 = null;
      byte var46 = 8;
      byte var17 = 10;
      int var47 = -4 - var17;
      float var48 = (float)scaledResolution.getScaledHeight() - var45;
      if (var48 < 0.0F) {
         var15 = OffscreenDirection.TOP;
         var45 = (float)(scaledResolution.getScaledHeight() - 6);
      } else if (var48 > (float)(scaledResolution.getScaledHeight() - var17)) {
         var15 = OffscreenDirection.BOTTOM;
         var45 = (float)6;
      }

      if (var13 - (float)var46 < 0.0F) {
         var15 = OffscreenDirection.LEFT;
         var13 = (float)6;
      } else if (var13 > (float)(scaledResolution.getScaledWidth() - var46)) {
         var15 = OffscreenDirection.RIGHT;
         var13 = (float)(scaledResolution.getScaledWidth() - 6);
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(var13, (float)scaledResolution.getScaledHeight() - var45, 0.0F);
      if (var15 != null) {
         if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().showOffScreenMarker.getValue()) {
            this.drawOffscreenMarker(par2, var15, 0.0F, 0.0F);
         }
      } else {
         this.drawMarker(par2, (float)var46, (float)var47, (float)var17);
         if (n > 40 && (Boolean)CheatBreaker.getInstance().getGlobalSettings().showDistance.getValue()) {
            this.minecraft.fontRendererObj.drawStringWithShadow("(" + n + "m)", 0, 10, -1);
         }
      }

      GL11.glPopMatrix();
   }

   private void drawOffscreenMarker(Teammate par1, OffscreenDirection par2, float f, float f2) {
      Tessellator var5 = Tessellator.instance;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      if (par1.method_273()) {
         GL11.glColor4f(0.0F, 0.0F, 1.0F, 3.137931F * 0.21032967F);
      } else {
         Color var6 = par1.method_275();
         GL11.glColor4f((float)var6.getRed() / (float)255, (float)var6.getGreen() / (float)255, (float)var6.getBlue() / (float)255, 0.61285716F * 1.0769231F);
      }

      float var8 = (float)8;
      float var7 = (float)10;
      GL11.glPushMatrix();
      GL11.glTranslatef(f, f2, 0.0F);
      switch (par2) {
         case LEFT:
            var5.startDrawingQuads();
            var5.addVertex((double)(var8 / 2.0F), (double)(var7 / 2.0F), 0.0);
            var5.addVertex((double)(-var8 / 2.0F), 0.0, 0.0);
            var5.addVertex((double)(var8 / 2.0F), (double)(-var7 / 2.0F), 0.0);
            var5.addVertex((double)(-var8 / 2.0F), 0.0, 0.0);
            var5.draw();
            break;
         case RIGHT:
            var5.startDrawingQuads();
            var5.addVertex((double)(-var8 / 2.0F), (double)(var7 / 2.0F), 0.0);
            var5.addVertex((double)(var8 / 2.0F), 0.0, 0.0);
            var5.addVertex((double)(-var8 / 2.0F), (double)(-var7 / 2.0F), 0.0);
            var5.addVertex((double)(var8 / 2.0F), 0.0, 0.0);
            var5.draw();
            break;
         case BOTTOM:
            var5.startDrawingQuads();
            var5.addVertex((double)(-var8 / 2.0F), (double)(-var7 / 2.0F), 0.0);
            var5.addVertex(0.0, (double)(var7 / 2.0F), 0.0);
            var5.addVertex((double)(var8 / 2.0F), (double)(-var7 / 2.0F), 0.0);
            var5.addVertex(0.0, (double)(var7 / 2.0F), 0.0);
            var5.draw();
            break;
         case TOP:
            var5.startDrawingQuads();
            var5.addVertex((double)(-var8 / 2.0F), (double)(var7 / 2.0F), 0.0);
            var5.addVertex(0.0, (double)(-var7 / 2.0F), 0.0);
            var5.addVertex((double)(var8 / 2.0F), (double)(var7 / 2.0F), 0.0);
            var5.addVertex(0.0, (double)(-var7 / 2.0F), 0.0);
            var5.draw();
      }

      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }

   private void drawMarker(Teammate teammate, float f, float f2, float f3) {
      Tessellator var5 = Tessellator.instance;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      if (teammate.method_273()) {
         GL11.glColor4f(0.0F, 0.0F, 1.0F, 0.83837837F * 0.78723407F);
      } else {
         Color var6 = teammate.method_275();
         GL11.glColor4f((float)var6.getRed() / (float)255, (float)var6.getGreen() / (float)255, (float)var6.getBlue() / (float)255, 1.755102F * 0.37604654F);
      }

      GL11.glPushMatrix();
      GL11.glScalef(0.9692308F * 0.61904764F, 1.1333333F * 0.5294118F, 1.2666667F * 0.47368422F);
      GL11.glRotatef((float)45, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(f * 2.0F, 0.0F, 0.0F);
      GL11.glRotatef((float)90, 0.0F, 0.0F, (float)-1);
      var5.startDrawingQuads();
      var5.addVertex((double)(-f), (double)f2, 0.0);
      var5.addVertex((double)(-f), (double)(f2 + f3 / 2.0F), 0.0);
      var5.addVertex((double)f, (double)(f2 + f3 / 2.0F), 0.0);
      var5.addVertex((double)f, (double)f2, 0.0);
      var5.draw();
      GL11.glRotatef((float)90, 0.0F, 0.0F, (float)-1);
      GL11.glTranslatef(f * 2.0F + 1.0F, f3 / 2.0F + 1.0F, 0.0F);
      var5.startDrawingQuads();
      var5.addVertex((double)(-f / 2.0F + 1.0F), (double)f2, 0.0);
      var5.addVertex((double)(-f / 2.0F + 1.0F), (double)(f2 + f3 / 2.0F), 0.0);
      var5.addVertex((double)f, (double)(f2 + f3 / 2.0F), 0.0);
      var5.addVertex((double)f, (double)f2, 0.0);
      var5.draw();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }

   public List<Teammate> getTeammates() {
      return this.teammates;
   }

   private void onDisconnect(DisconnectEvent cBDisconnectEvent) {
      this.teammates.clear();
   }

   public Teammate method_298(String string) {
      for (Teammate var3 : this.teammates) {
         if (var3.method_276().equals(string)) {
            return var3;
         }
      }

      return null;
   }

   public int[] method_296() {
      return this.intArray;
   }

   public boolean method_295() {
      return this.field_619;
   }

   public void method_301(boolean bl) {
      if (bl && !this.field_619) {
         this.field_619 = true;
         CheatBreaker.getInstance().getEventBus().addEvent(GuiDrawEvent.class, this::onDraw);
         CheatBreaker.getInstance().getEventBus().addEvent(DisconnectEvent.class, this::onDisconnect);
      } else if (!bl && this.field_619) {
         this.field_619 = false;
         CheatBreaker.getInstance().getEventBus().removeEvent(GuiDrawEvent.class, this::onDraw);
         CheatBreaker.getInstance().getEventBus().removeEvent(DisconnectEvent.class, this::onDisconnect);
      }
   }
}
