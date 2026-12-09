package net.minecraft.client.gui.achievement;

import com.cheatbreaker.client.custom.HudCache;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiAchievements extends GuiScreen implements IProgressMeter {
   private static final int field_146572_y = AchievementList.minDisplayColumn * 24 - 112;
   private static final int field_146571_z = AchievementList.minDisplayRow * 24 - 112;
   private static final int field_146559_A = AchievementList.maxDisplayColumn * 24 - 77;
   private static final int field_146560_B = AchievementList.maxDisplayRow * 24 - 77;
   private static final ResourceLocation field_146561_C = new ResourceLocation("textures/gui/achievement/achievement_background.png");
   public GuiScreen parentScreen;
   public int field_146555_f = 256;
   public int field_146557_g = 202;
   public int field_146563_h;
   public int field_146564_i;
   public float field_146570_r = 1.0F;
   public double field_146569_s;
   public double field_146568_t;
   public double field_146567_u;
   public double field_146566_v;
   public double field_146565_w;
   public double field_146573_x;
   private int field_146554_D;
   private StatFileWriter statFileWriter;
   private boolean loadingAchievements = true;

   public GuiAchievements(GuiScreen par1, StatFileWriter par2) {
      this.parentScreen = par1;
      this.statFileWriter = par2;
      short var3 = 141;
      short var4 = 141;
      this.field_146569_s = this.field_146567_u = this.field_146565_w = (double)(AchievementList.openInventory.displayColumn * 24 - var3 / 2 - 12);
      this.field_146568_t = this.field_146566_v = this.field_146573_x = (double)(AchievementList.openInventory.displayRow * 24 - var4 / 2);
   }

   @Override
   public void s_() {
      this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
      this.buttonList.clear();
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.format("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (!this.loadingAchievements && button.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      if (keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      } else {
         super.keyTyped(typedChar, keyCode);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.loadingAchievements) {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
         this.drawCenteredString(
            this.fontRendererObj,
            lanSearchStates[(int)(Minecraft.getSystemTime() / 150L % (long)lanSearchStates.length)],
            this.width / 2,
            this.height / 2 + this.fontRendererObj.FONT_HEIGHT * 2,
            16777215
         );
      } else {
         if (Mouse.isButtonDown(0)) {
            int var4 = (this.width - this.field_146555_f) / 2;
            int var5 = (this.height - this.field_146557_g) / 2;
            int var6 = var4 + 8;
            int var7 = var5 + 17;
            if ((this.field_146554_D == 0 || this.field_146554_D == 1) && mouseX >= var6 && mouseX < var6 + 224 && mouseY >= var7 && mouseY < var7 + 155) {
               if (this.field_146554_D == 0) {
                  this.field_146554_D = 1;
               } else {
                  this.field_146567_u = this.field_146567_u - (double)((float)(mouseX - this.field_146563_h) * this.field_146570_r);
                  this.field_146566_v = this.field_146566_v - (double)((float)(mouseY - this.field_146564_i) * this.field_146570_r);
                  this.field_146565_w = this.field_146569_s = this.field_146567_u;
                  this.field_146573_x = this.field_146568_t = this.field_146566_v;
               }

               this.field_146563_h = mouseX;
               this.field_146564_i = mouseY;
            }
         } else {
            this.field_146554_D = 0;
         }

         int var11 = Mouse.getDWheel();
         float var12 = this.field_146570_r;
         if (var11 < 0) {
            this.field_146570_r += 0.02173913F * 11.5F;
         } else if (var11 > 0) {
            this.field_146570_r -= 0.20238096F * 1.2352941F;
         }

         this.field_146570_r = MathHelper.clamp_float(this.field_146570_r, 1.0F, 2.0F);
         if (this.field_146570_r != var12) {
            float var13 = var12 - this.field_146570_r;
            float var14 = var12 * (float)this.field_146555_f;
            float var8 = var12 * (float)this.field_146557_g;
            float var9 = this.field_146570_r * (float)this.field_146555_f;
            float var10 = this.field_146570_r * (float)this.field_146557_g;
            this.field_146567_u -= (double)((var9 - var14) * 1.5172414F * 0.32954547F);
            this.field_146566_v -= (double)((var10 - var8) * 0.52380955F * 0.9545454F);
            this.field_146565_w = this.field_146569_s = this.field_146567_u;
            this.field_146573_x = this.field_146568_t = this.field_146566_v;
         }

         if (this.field_146565_w < (double)field_146572_y) {
            this.field_146565_w = (double)field_146572_y;
         }

         if (this.field_146573_x < (double)field_146571_z) {
            this.field_146573_x = (double)field_146571_z;
         }

         if (this.field_146565_w >= (double)field_146559_A) {
            this.field_146565_w = (double)(field_146559_A - 1);
         }

         if (this.field_146573_x >= (double)field_146560_B) {
            this.field_146573_x = (double)(field_146560_B - 1);
         }

         this.drawDefaultBackground();
         this.drawAchievementScreen(mouseX, mouseY, partialTicks);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         this.drawTitle();
         GL11.glEnable(2896);
         GL11.glEnable(2929);
      }
   }

   @Override
   public void doneLoading() {
      if (this.loadingAchievements) {
         this.loadingAchievements = false;
      }
   }

   @Override
   public void updateScreen() {
      if (!this.loadingAchievements) {
         this.field_146569_s = this.field_146567_u;
         this.field_146568_t = this.field_146566_v;
         double var1 = this.field_146565_w - this.field_146567_u;
         double var3 = this.field_146573_x - this.field_146566_v;
         if (var1 * var1 + var3 * var3 < (double)4) {
            this.field_146567_u += var1;
            this.field_146566_v += var3;
         } else {
            this.field_146567_u += var1 * 0.683695666348326 * 1.2432432F;
            this.field_146566_v += var3 * 17.566667190194146 * 0.048387095F;
         }
      }
   }

   public void drawTitle() {
      int var1 = (this.width - this.field_146555_f) / 2;
      int var2 = (this.height - this.field_146557_g) / 2;
      this.fontRendererObj.drawString(I18n.format("gui.achievements"), var1 + 15, var2 + 5, 4210752);
   }

   public void drawAchievementScreen(int var1, int var2, float var3) {
      int var4 = MathHelper.floor_double(this.field_146569_s + (this.field_146567_u - this.field_146569_s) * (double)var3);
      int var5 = MathHelper.floor_double(this.field_146568_t + (this.field_146566_v - this.field_146568_t) * (double)var3);
      if (var4 < field_146572_y) {
         var4 = field_146572_y;
      }

      if (var5 < field_146571_z) {
         var5 = field_146571_z;
      }

      if (var4 >= field_146559_A) {
         var4 = field_146559_A - 1;
      }

      if (var5 >= field_146560_B) {
         var5 = field_146560_B - 1;
      }

      int var6 = (this.width - this.field_146555_f) / 2;
      int var7 = (this.height - this.field_146557_g) / 2;
      int var8 = var6 + 16;
      int var9 = var7 + 17;
      zLevel = 0.0F;
      GL11.glDepthFunc(518);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)var8, (float)var9, (float)-200);
      GL11.glScalef(1.0F / this.field_146570_r, 1.0F / this.field_146570_r, 0.0F);
      GL11.glEnable(3553);
      GL11.glDisable(2896);
      GL11.glEnable(32826);
      GL11.glEnable(2903);
      int var10 = var4 + 288 >> 4;
      int var11 = var5 + 288 >> 4;
      int var12 = (var4 + 288) % 16;
      int var13 = (var5 + 288) % 16;
      boolean var14 = true;
      boolean var15 = true;
      boolean var16 = true;
      boolean var17 = true;
      boolean var18 = true;
      Random var19 = new Random();
      float var20 = (float)16 / this.field_146570_r;
      float var21 = (float)16 / this.field_146570_r;

      for (int var22 = 0; (float)var22 * var20 - (float)var13 < (float)155; var22++) {
         float var25 = 0.2125F * 2.8235295F - (float)(var11 + var22) / (float)25 * 0.8125F * 0.36923078F;
         GL11.glColor4f(var25, var25, var25, 1.0F);

         for (int var23 = 0; (float)var23 * var21 - (float)var12 < (float)224; var23++) {
            var19.setSeed((long)(this.mc.getSession().getPlayerID().hashCode() + var10 + var23 + (var11 + var22) * 16));
            int var24 = var19.nextInt(1 + var11 + var22) + (var11 + var22) / 2;
            IIcon var26 = Blocks.sand.getIcon(0, 0);
            if (var24 > 37 || var11 + var22 == 35) {
               var26 = Blocks.bedrock.getIcon(0, 0);
            } else if (var24 == 22) {
               if (var19.nextInt(2) == 0) {
                  var26 = Blocks.diamond_ore.getIcon(0, 0);
               } else {
                  var26 = Blocks.redstone_ore.getIcon(0, 0);
               }
            } else if (var24 == 10) {
               var26 = Blocks.iron_ore.getIcon(0, 0);
            } else if (var24 == 8) {
               var26 = Blocks.coal_ore.getIcon(0, 0);
            } else if (var24 > 4) {
               var26 = Blocks.stone.getIcon(0, 0);
            } else if (var24 > 0) {
               var26 = Blocks.dirt.getIcon(0, 0);
            }

            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.drawTexturedModelRectFromIcon(var23 * 16 - var12, var22 * 16 - var13, var26, 16, 16);
         }
      }

      GL11.glEnable(2929);
      GL11.glDepthFunc(515);
      this.mc.getTextureManager().bindTexture(field_146561_C);

      for (int var38 = 0; var38 < AchievementList.achievementList.size(); var38++) {
         Achievement var28 = (Achievement)AchievementList.achievementList.get(var38);
         if (var28.parentAchievement != null) {
            int var39 = var28.displayColumn * 24 - var4 + 11;
            int var40 = var28.displayRow * 24 - var5 + 11;
            int var27 = var28.parentAchievement.displayColumn * 24 - var4 + 11;
            int var29 = var28.parentAchievement.displayRow * 24 - var5 + 11;
            boolean var30 = this.statFileWriter.hasAchievementUnlocked(var28);
            boolean var31 = this.statFileWriter.canUnlockAchievement(var28);
            int var41 = this.statFileWriter.func_150874_c(var28);
            if (var41 <= 4) {
               int var44 = -16777216;
               if (var30) {
                  var44 = -6250336;
               } else if (var31) {
                  var44 = -16711936;
               }

               this.drawHorizontalLine(var39, var27, var40, var44);
               this.drawVerticalLine(var27, var40, var29, var44);
               if (var39 > var27) {
                  method_209(var39 - 11 - 7, var40 - 5, 114, 234, 7, 11);
               } else if (var39 < var27) {
                  method_209(var39 + 11, var40 - 5, 107, 234, 7, 11);
               } else if (var40 > var29) {
                  method_209(var39 - 5, var40 - 11 - 7, 96, 234, 11, 7);
               } else if (var40 < var29) {
                  method_209(var39 - 5, var40 + 11, 96, 241, 11, 7);
               }
            }
         }
      }

      Achievement var49 = null;
      RenderItem var50 = new RenderItem();
      float var51 = (float)(var1 - var8) * this.field_146570_r;
      float var52 = (float)(var2 - var9) * this.field_146570_r;
      RenderHelper.enableGUIStandardItemLighting();
      GL11.glDisable(2896);
      GL11.glEnable(32826);
      GL11.glEnable(2903);

      for (int var48 = 0; var48 < AchievementList.achievementList.size(); var48++) {
         Achievement var34 = (Achievement)AchievementList.achievementList.get(var48);
         int var32 = var34.displayColumn * 24 - var4;
         int var33 = var34.displayRow * 24 - var5;
         if (var32 >= -24 && var33 >= -24 && (float)var32 <= (float)224 * this.field_146570_r && (float)var33 <= (float)155 * this.field_146570_r) {
            int var42 = this.statFileWriter.func_150874_c(var34);
            if (this.statFileWriter.hasAchievementUnlocked(var34)) {
               float var35 = 0.6118421F * 1.2258065F;
               GL11.glColor4f(var35, var35, var35, 1.0F);
            } else if (this.statFileWriter.canUnlockAchievement(var34)) {
               float var56 = 1.0F;
               GL11.glColor4f(var56, var56, var56, 1.0F);
            } else if (var42 < 3) {
               float var57 = 2.1764705F * 0.13783784F;
               GL11.glColor4f(var57, var57, var57, 1.0F);
            } else if (var42 == 3) {
               float var58 = 1.0769231F * 0.18571427F;
               GL11.glColor4f(var58, var58, var58, 1.0F);
            } else {
               if (var42 != 4) {
                  continue;
               }

               float var59 = 2.3636363F * 0.042307694F;
               GL11.glColor4f(var59, var59, var59, 1.0F);
            }

            this.mc.getTextureManager().bindTexture(field_146561_C);
            if (var34.getSpecial()) {
               method_209(var32 - 2, var33 - 2, 26, 202, 26, 26);
            } else {
               method_209(var32 - 2, var33 - 2, 0, 202, 26, 26);
            }

            if (!this.statFileWriter.canUnlockAchievement(var34)) {
               float var60 = 3.6818182F * 0.027160494F;
               GL11.glColor4f(var60, var60, var60, 1.0F);
               var50.renderWithColor = false;
            }

            GL11.glEnable(2896);
            GL11.glEnable(2884);
            var50.renderItemAndEffectIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), var34.theItemStack, var32 + 3, var33 + 3);
            HudCache.glBlendFunc(770, 771);
            GL11.glDisable(2896);
            if (!this.statFileWriter.canUnlockAchievement(var34)) {
               var50.renderWithColor = true;
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var51 >= (float)var32 && var51 <= (float)(var32 + 22) && var52 >= (float)var33 && var52 <= (float)(var33 + 22)) {
               var49 = var34;
            }
         }
      }

      GL11.glDisable(2929);
      GL11.glEnable(3042);
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_146561_C);
      method_209(var6, var7, 0, 0, this.field_146555_f, this.field_146557_g);
      zLevel = 0.0F;
      GL11.glDepthFunc(515);
      GL11.glDisable(2929);
      GL11.glEnable(3553);
      super.drawScreen(var1, var2, var3);
      if (var49 != null) {
         String var55 = var49.getStatName().getUnformattedText();
         String var61 = var49.getDescription();
         int var53 = var1 + 12;
         int var54 = var2 - 4;
         int var43 = this.statFileWriter.func_150874_c(var49);
         if (!this.statFileWriter.canUnlockAchievement(var49)) {
            if (var43 == 3) {
               var55 = I18n.format("achievement.unknown");
               int var45 = Math.max(this.fontRendererObj.getStringWidth(var55), 120);
               String var36 = new ChatComponentTranslation("achievement.requires", var49.parentAchievement.getStatName()).getUnformattedText();
               int var37 = this.fontRendererObj.splitStringWidth(var36, var45);
               drawGradientRect((float)(var53 - 3), (float)(var54 - 3), (float)(var53 + var45 + 3), (float)(var54 + var37 + 12 + 3), -1073741824, -1073741824);
               this.fontRendererObj.drawSplitString(var36, var53, var54 + 12, var45, -9416624);
            } else if (var43 < 3) {
               int var46 = Math.max(this.fontRendererObj.getStringWidth(var55), 120);
               String var62 = new ChatComponentTranslation("achievement.requires", var49.parentAchievement.getStatName()).getUnformattedText();
               int var64 = this.fontRendererObj.splitStringWidth(var62, var46);
               drawGradientRect((float)(var53 - 3), (float)(var54 - 3), (float)(var53 + var46 + 3), (float)(var54 + var64 + 12 + 3), -1073741824, -1073741824);
               this.fontRendererObj.drawSplitString(var62, var53, var54 + 12, var46, -9416624);
            } else {
               var55 = null;
            }
         } else {
            int var47 = Math.max(this.fontRendererObj.getStringWidth(var55), 120);
            int var63 = this.fontRendererObj.splitStringWidth(var61, var47);
            if (this.statFileWriter.hasAchievementUnlocked(var49)) {
               var63 += 12;
            }

            drawGradientRect((float)(var53 - 3), (float)(var54 - 3), (float)(var53 + var47 + 3), (float)(var54 + var63 + 3 + 12), -1073741824, -1073741824);
            this.fontRendererObj.drawSplitString(var61, var53, var54 + 12, var47, -6250336);
            if (this.statFileWriter.hasAchievementUnlocked(var49)) {
               this.fontRendererObj.drawStringWithShadow(I18n.format("achievement.taken"), (float)var53, (float)(var54 + var63 + 4), -7302913);
            }
         }

         if (var55 != null) {
            this.fontRendererObj
               .drawStringWithShadow(
                  var55,
                  (float)var53,
                  (float)var54,
                  this.statFileWriter.canUnlockAchievement(var49) ? (var49.getSpecial() ? -128 : -1) : (var49.getSpecial() ? -8355776 : -8355712)
               );
         }
      }

      GL11.glEnable(2929);
      GL11.glEnable(2896);
      RenderHelper.disableStandardItemLighting();
   }

   @Override
   public boolean doesGuiPauseGame() {
      return !this.loadingAchievements;
   }
}
