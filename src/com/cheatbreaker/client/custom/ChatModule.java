package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ChatModule extends AbstractModule {
   public Setting background;
   public Setting affectedBrightness;
   public Setting backgroundColor;
   public Setting backgroundWidth;
   public Setting focusedbackgroundHeight;
   public Setting unfocusedbackgroundHeight;
   private static final Logger logger = LogManager.getLogger();
   private final List list = new ArrayList();
   private final List list2 = new ArrayList();
   private final List list3 = new ArrayList();
   private int field_11;
   private boolean field_12;
   private int yPos = 0;
   private int color = 0;
   private int chatHudHeight;

   public ChatModule() {
      super("Chat");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      this.setDefaultTranslations(0.0F, 0.0F);
      this.setState(false);
      this.enabled = false;
      new Setting(this, "label").setValue("General Options");
      this.background = new Setting(this, "Show Background").setValue(true);
      this.backgroundWidth = new Setting(this, "Width").setValue(224).method_467(40, 320);
      this.focusedbackgroundHeight = new Setting(this, "Focused Height").setValue(180).method_467(20, 180);
      this.unfocusedbackgroundHeight = new Setting(this, "Unfocused Height").setValue(90).method_467(20, 320);
      new Setting(this, "label").setValue("Color Options");
      this.backgroundColor = new Setting(this, "Background Color").setValue(1862270976).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewLabel("Chat", 1.0F);
      this.addEvent(GuiDrawEvent.class, this::render);
   }

   private void render(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(((GuiDrawEvent)event).getResolution());
         GL11.glTranslatef(0.0F, this.field_4, 0.0F);
         GuiNewChat chat = this.minecraft.ingameGUI.getChatGUI();
         this.minecraft.mcProfiler.startSection("chat");
         this.method_1(chat, this.minecraft.ingameGUI.getUpdateCounter(), this.minecraft.currentScreen instanceof GuiChat);
         this.minecraft.mcProfiler.endSection();
         this.setDimensions((float)((Integer)this.backgroundWidth.getValue()).intValue() + 4.0F, (float)Math.max(this.yPos, 18));
         GL11.glPopMatrix();
      }
   }

   public void method_1(GuiNewChat chat, int var1, boolean opened) {
      if (this.minecraft.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN) {
         Minecraft var2x = Minecraft.getMinecraft();
         ScaledResolution var3x = new ScaledResolution(var2x, var2x.field_739, var2x.field_740);
         int var4 = var3x.getScaledWidth();
         int var5 = var3x.getScaledHeight();
         GuiScreen var6 = Minecraft.getMinecraft().currentScreen;
         if (var6 instanceof CBModulesGui
            && ((CBModulesGui)var6).showGuidesButton.isMouseInside(Mouse.getX() * var4 / var2x.field_739, var5 - Mouse.getY() * var5 / var2x.field_740 - 1)) {
            return;
         }

         int var7 = this.test5();
         boolean var8 = false;
         int var9 = 0;
         int var10 = chat.field_146253_i.size();
         float var11 = this.minecraft.gameSettings.chatOpacity * 0.8105263F * 1.1103896F + 0.1F;
         if (var10 > 0) {
            if (opened) {
               var8 = true;
            }

            float var12 = this.getChatScale();
            int var13 = MathHelper.ceiling_float_int((float)((Integer)this.backgroundWidth.getValue()).intValue() / var12);
            GL11.glPushMatrix();
            GL11.glScalef(var12, var12, 1.0F);

            for (int var14 = 0; var14 + chat.scrollPos < chat.field_146253_i.size() && var14 < var7; var14++) {
               ChatLine var17 = (ChatLine)chat.field_146253_i.get(var14 + chat.scrollPos);
               if (var17 != null) {
                  int var15 = var1 - var17.getUpdatedCounter();
                  if (var15 < 200 || var8) {
                     double var18 = (double)var15 / 200.0;
                     var18 = 1.0 - var18;
                     var18 *= 10.0;
                     if (var18 < 0.0) {
                        var18 = 0.0;
                     }

                     if (var18 > 1.0) {
                        var18 = 1.0;
                     }

                     var18 *= var18;
                     int var16 = (int)(255.0 * var18);
                     if (var8) {
                        var16 = 255;
                     }

                     var16 = (int)((float)var16 * var11);
                     var9++;
                     if (var16 > 3 && !Minecraft.getMinecraft().togglechat) {
                        byte var20 = 0;
                        int var21 = -var14 * 9;
                        if (Minecraft.getMinecraft().currentScreen instanceof GuiChat || (Boolean)this.background.getValue()) {
                           int bga = (int)((float)(this.backgroundColor.getColorValue() >> 24 & 0xFF) * ((float)var16 / 255.0F));
                           int bgr = this.backgroundColor.getColorValue() >> 16 & 0xFF;
                           int bgg = this.backgroundColor.getColorValue() >> 8 & 0xFF;
                           int bgb = this.backgroundColor.getColorValue() & 0xFF;
                           Gui.drawRect((float)var20, (float)(var21 - 9), (float)(var20 + var13 + 4), (float)var21, new Color(bgr, bgg, bgb, bga).getRGB());
                        }

                        String var22 = var17.getChatComponent().getFormattedText();
                        if (var16 < 255) {
                           GL11.glEnable(3042);
                        }

                        this.minecraft.fontRendererObj.drawStringWithShadow(var22, (float)var20, (float)(var21 - 8), 16777215 + (var16 << 24));
                        GL11.glDisable(3008);
                     }
                  }
               }
            }

            if (var8) {
               int var28 = this.minecraft.fontRendererObj.FONT_HEIGHT;
               GL11.glTranslatef(-3.0F, 0.0F, 0.0F);
               int var23 = var10 * var28 + var10;
               int var15 = var9 * var28 + var9;
               int var25 = chat.scrollPos * var15 / var10;
               int var19 = var15 * var15 / var23;
               if (var23 != var15) {
                  int var16x = var25 > 0 ? 170 : 96;
                  int var24 = this.field_12 ? 13382451 : 3355562;
                  Gui.drawRect(0.0F, (float)(-var25), 2.0F, (float)(-var25 - var19), var24 + (var16x << 24));
                  Gui.drawRect(2.0F, (float)(-var25), 1.0F, (float)(-var25 - var19), 13421772 + (var16x << 24));
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   public boolean importantBoolean() {
      return this.minecraft.currentScreen instanceof GuiChat;
   }

   public int test1() {
      return test3(this.minecraft.gameSettings.chatWidth);
   }

   public int test2() {
      return test4(this.importantBoolean() ? this.minecraft.gameSettings.field_260 : this.minecraft.gameSettings.field_259);
   }

   public float getChatScale() {
      return this.minecraft.gameSettings.chatScale;
   }

   public static int test3(float var0) {
      short var1 = 320;
      byte var2 = 40;
      return MathHelper.floor_float(var0 * (float)(var1 - var2) + (float)var2);
   }

   public static int test4(float var0) {
      short var1 = 180;
      byte var2 = 20;
      return MathHelper.floor_float(var0 * (float)(var1 - var2) + (float)var2);
   }

   public int test5() {
      return this.test2() / 9;
   }
}
