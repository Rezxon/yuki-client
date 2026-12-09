package net.minecraft.client.gui.achievement;

import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.Achievement;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiAchievement extends Gui {
   private static final ResourceLocation achievementBg = new ResourceLocation("textures/gui/achievement/achievement_background.png");
   private Minecraft mc;
   private int width;
   private int height;
   private String achievementTitle;
   private String achievementDescription;
   private Achievement theAchievement;
   private long notificationTime;
   private RenderItem renderItem;
   private boolean permanentNotification;

   public GuiAchievement(Minecraft par1) {
      this.mc = par1;
      this.renderItem = new RenderItem();
   }

   public void displayAchievement(Achievement var1) {
      this.achievementTitle = I18n.format("achievement.get");
      this.achievementDescription = var1.getStatName().getUnformattedText();
      this.notificationTime = Minecraft.getSystemTime();
      this.theAchievement = var1;
      this.permanentNotification = false;
   }

   public void displayUnformattedAchievement(Achievement var1) {
      this.achievementTitle = var1.getStatName().getUnformattedText();
      this.achievementDescription = var1.getDescription();
      this.notificationTime = Minecraft.getSystemTime() + 2500L;
      this.theAchievement = var1;
      this.permanentNotification = true;
   }

   private void updateAchievementWindowScale() {
      GL11.glViewport(0, 0, this.mc.field_739, this.mc.field_740);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      this.width = this.mc.field_739;
      this.height = this.mc.field_740;
      ScaledResolution var1 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      this.width = var1.getScaledWidth();
      this.height = var1.getScaledHeight();
      GL11.glClear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, (double)this.width, (double)this.height, 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
   }

   public void updateAchievementWindow() {
      if (this.theAchievement != null
         && this.notificationTime != 0L
         && Minecraft.getMinecraft().thePlayer != null
         && (Boolean)ClientRef.cb.getGlobalSettings().showAchievements.getValue()) {
         double var1 = (double)(Minecraft.getSystemTime() - this.notificationTime) / 3000.0;
         if (!this.permanentNotification) {
            if (var1 < 0.0 || var1 > 1.0) {
               this.notificationTime = 0L;
               return;
            }
         } else if (var1 > 0.5) {
            var1 = 0.5;
         }

         this.updateAchievementWindowScale();
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         double var3 = var1 * 2.0;
         if (var3 > 1.0) {
            var3 = 2.0 - var3;
         }

         var3 *= 4.0;
         var3 = 1.0 - var3;
         if (var3 < 0.0) {
            var3 = 0.0;
         }

         var3 *= var3;
         var3 *= var3;
         int var5 = this.width - 160;
         int var6 = 0 - (int)(var3 * 36.0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
         this.mc.getTextureManager().bindTexture(achievementBg);
         GL11.glDisable(2896);
         method_209(var5, var6, 96, 202, 160, 32);
         if (this.permanentNotification) {
            this.mc.fontRendererObj.drawSplitString(this.achievementDescription, var5 + 30, var6 + 7, 120, -1);
         } else {
            this.mc.fontRendererObj.drawString(this.achievementTitle, var5 + 30, var6 + 7, -256);
            this.mc.fontRendererObj.drawString(this.achievementDescription, var5 + 30, var6 + 18, -1);
         }

         RenderHelper.enableGUIStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glEnable(32826);
         GL11.glEnable(2903);
         GL11.glEnable(2896);
         this.renderItem.renderItemAndEffectIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), this.theAchievement.theItemStack, var5 + 8, var6 + 8);
         GL11.glDisable(2896);
         GL11.glDepthMask(true);
         GL11.glEnable(2929);
      }
   }

   public void clearAchievements() {
      this.theAchievement = null;
      this.notificationTime = 0L;
   }
}
