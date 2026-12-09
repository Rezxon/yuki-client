package com.cheatbreaker.client.module.staff;

import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class NametagsModule extends StaffModule {
   public FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(16);
   public FloatBuffer floatBuffer2 = BufferUtils.createFloatBuffer(16);
   private static Map map = null;

   public NametagsModule(String var1) {
      super(var1);
      this.setStaffModule(true);
      this.addEvent(GuiDrawEvent.class, this::onGuiDraw);
   }

   private void onGuiDraw(GuiDrawEvent var1) {
      Minecraft var2 = Minecraft.getMinecraft();
      IntBuffer var3 = BufferUtils.createIntBuffer(16);
      GL11.glGetInteger(2978, var3);
      float var4 = var2.getTimer().renderPartialTicks;
      float var5 = (float)(var2.thePlayer.lastTickPosX + (var2.thePlayer.posX - var2.thePlayer.lastTickPosX) * (double)var4);
      float var6 = (float)(var2.thePlayer.lastTickPosY + (var2.thePlayer.posY - var2.thePlayer.lastTickPosY) * (double)var4);
      float var7 = (float)(var2.thePlayer.lastTickPosZ + (var2.thePlayer.posZ - var2.thePlayer.lastTickPosZ) * (double)var4);
      double var8 = (double)(var2.thePlayer.rotationPitch + (float)90) * 2.06383F * 1.5222149147874773 / (double)180;
      double var10 = (double)(var2.thePlayer.rotationYaw + (float)90) * 3.0676728737717527 * 1.0240964F / (double)180;
      boolean var12 = map != null;
      Vec3 var13 = new Vec3(Math.sin(var8) * Math.cos(var10), Math.cos(var8), Math.sin(var8) * Math.sin(var10));
      if (var2.gameSettings.thirdPersonView == 2) {
         var13 = new Vec3(var13.xCoord * (double)-1, var13.yCoord * (double)-1, var13.zCoord * (double)-1);
      }

      for (int var14 = 0; var14 < var2.theWorld.getLoadedEntityList().size(); var14++) {
         Entity var15 = (Entity)var2.theWorld.getLoadedEntityList().get(var14);
         if (var15 != null && var15 != var2.thePlayer && var15 instanceof AbstractClientPlayer) {
            AbstractClientPlayer var16 = (AbstractClientPlayer)var15;
            Scoreboard var17 = var16.getWorldScoreboard();
            ScoreObjective var18 = var17.getObjectiveInDisplaySlot(2);
            float var19 = 0.0F;
            if (var16.getDistanceSqToEntity(var2.thePlayer) < (double)100 && var18 != null) {
               var19 = (float)((double)var19 + (double)((float)var2.fontRendererObj.FONT_HEIGHT * 0.7051282F * 0.05318182F));
            }

            float var20 = (float)(var16.lastTickPosX + (var16.posX - var16.lastTickPosX) * (double)var4 - (double)var5);
            float var21 = (float)(var16.lastTickPosY + (var16.posY - var16.lastTickPosY) * (double)var4 - (double)var6)
               + var16.height
               + (var16.isSneaking() ? 0.041666668F * 7.2F : 1.9380952F * 0.2837838F)
               + var19;
            float var22 = (float)(var16.lastTickPosZ + (var16.posZ - var16.lastTickPosZ) * (double)var4 - (double)var7);
            Vec3 var23 = new Vec3((double)var20, (double)var21, (double)var22);
            double var24 = var23.lengthVector();
            var23 = var23.normalize();
            if (var13.dotProduct(var23) <= 1.4761904F * 0.013548387357273166) {
               double var26 = 1.2222222F * 1.2709170418163362;
               double var28 = Math.sin(0.84782606F * 1.8321482446751198);
               double var30 = Math.cos(0.42557342292852307 * 3.65F);
               Vec3 var32 = var13.crossProduct(var23);
               double var33 = var32.xCoord;
               double var35 = var32.yCoord;
               double var37 = var32.zCoord;
               double var39 = var30 + var33 * var33 * (1.0 - var30);
               double var41 = var33 * var35 * (1.0 - var30) - var37 * var28;
               double var43 = var33 * var37 * (1.0 - var30) + var35 * var28;
               double var45 = var35 * var33 * (1.0 - var30) + var37 * var28;
               double var47 = var30 + var35 * var35 * (1.0 - var30);
               double var49 = var35 * var37 * (1.0 - var30) - var33 * var28;
               double var51 = var37 * var33 * (1.0 - var30) - var35 * var28;
               double var53 = var37 * var35 * (1.0 - var30) + var33 * var28;
               double var55 = var30 + var37 * var37 * (1.0 - var30);
               var20 = (float)(var24 * (var39 * var13.xCoord + var41 * var13.yCoord + var43 * var13.zCoord));
               var21 = (float)(var24 * (var45 * var13.xCoord + var47 * var13.yCoord + var49 * var13.zCoord));
               var22 = (float)(var24 * (var51 * var13.xCoord + var53 * var13.yCoord + var55 * var13.zCoord));
            }

            FloatBuffer var58 = BufferUtils.createFloatBuffer(3);
            GLU.gluProject(var20, var21, var22, this.floatBuffer, this.floatBuffer2, var3, var58);
            float var27 = var58.get(0) / (float)var1.getResolution().getScaleFactor();
            float var59 = var58.get(1) / (float)var1.getResolution().getScaleFactor();
            GL11.glPushMatrix();
            GL11.glTranslatef(var27, (float)var1.getResolution().getScaledHeight() - var59, 0.0F);
            float var29 = var16.getHealth();
            Object var60 = NameSpoofModule.getDisplayName(var16.getCommandSenderName()) + ((double)var29 != 1.0 ? " | " + this.method_132(var29) + var29 : "");
            if (var18 != null) {
               Score var31 = var17.getValueFromObjective(var16.getCommandSenderName(), var18);
               var60 = (String)var60 + EnumChatFormatting.WHITE + " | " + this.method_132((float)var31.getScorePoints()) + var31.getScorePoints();
            }

            float var61 = (float)var2.fontRendererObj.getStringWidth(EnumChatFormatting.getTextWithoutFormattingCodes((String)var60));
            var2.fontRendererObj.drawStringWithShadow((String)var60, (float)((int)(-var61) / 2), (float)(-var2.fontRendererObj.FONT_HEIGHT), -1);
            if (var12 && map.containsKey(var16.getGameProfile().getId().toString())) {
               List var62 = (List)map.get(var16.getGameProfile().getId().toString());
               int var63 = 1;

               for (String var64 : (Iterable<String>)(Iterable)var62) {
                  var63++;
                  var2.fontRendererObj.drawStringWithShadow(var64, (int)(-var61) / 2, -var2.fontRendererObj.FONT_HEIGHT * var63, -1);
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   private EnumChatFormatting method_132(float var1) {
      EnumChatFormatting var2;
      if (var1 > (float)15) {
         var2 = EnumChatFormatting.DARK_GREEN;
      } else if (var1 > (float)10) {
         var2 = EnumChatFormatting.YELLOW;
      } else if (var1 > (float)5) {
         var2 = EnumChatFormatting.RED;
      } else {
         var2 = EnumChatFormatting.DARK_RED;
      }

      return var2;
   }

   public static Map method_135() {
      return map;
   }

   public static void method_133(Map var0) {
      map = var0;
   }
}
