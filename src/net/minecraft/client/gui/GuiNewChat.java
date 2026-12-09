package net.minecraft.client.gui;

import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiNewChat extends Gui {
   private static final Logger logger = LogManager.getLogger();
   private final Minecraft mc;
   private final List sentMessages = new ArrayList();
   private final List chatLines = new ArrayList();
   public final List field_146253_i = new ArrayList();
   public int scrollPos;
   private boolean isScrolled;

   public GuiNewChat(Minecraft par1) {
      this.mc = par1;
   }

   public void drawChat(int var1) {
      if (this.mc.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN) {
         Minecraft var2 = Minecraft.getMinecraft();
         ScaledResolution var3 = new ScaledResolution(var2, var2.field_739, var2.field_740);
         int var4 = var3.getScaledWidth();
         int var5 = var3.getScaledHeight();
         GuiScreen var6 = Minecraft.getMinecraft().currentScreen;
         if (var6 instanceof CBModulesGui
               && ((CBModulesGui)var6).showGuidesButton.isMouseInside(Mouse.getX() * var4 / var2.field_739, var5 - Mouse.getY() * var5 / var2.field_740 - 1)
            || Minecraft.getMinecraft().togglechat) {
            return;
         }

         int var7 = this.getLineCount();
         boolean var8 = false;
         int var9 = 0;
         int var10 = this.field_146253_i.size();
         float var11 = this.mc.gameSettings.chatOpacity * 0.8105263F * 1.1103896F + 0.1F;
         if (var10 > 0) {
            if (this.getChatOpen()) {
               var8 = true;
            }

            float var12 = this.getChatScale();
            int var13 = MathHelper.ceiling_float_int((float)this.getChatWidth() / var12);
            GL11.glPushMatrix();
            if ((Boolean)ClientRef.cb.getGlobalSettings().chatHeightFix.getValue()) {
               GL11.glTranslatef(2.0F, 8.0F, 0.0F);
            } else {
               GL11.glTranslatef(2.0F, 20.0F, 0.0F);
            }

            GL11.glScalef(var12, var12, 1.0F);

            for (int var14 = 0; var14 + this.scrollPos < this.field_146253_i.size() && var14 < var7; var14++) {
               ChatLine var17 = (ChatLine)this.field_146253_i.get(var14 + this.scrollPos);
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
                     if (var16 > 3) {
                        byte var20 = 0;
                        int var21 = -var14 * 9;
                        if (Minecraft.getMinecraft().currentScreen instanceof GuiChat
                              && ClientRef.cb.getGlobalSettings().showChatBackground.getValue().equals("While Typing")
                           || ClientRef.cb.getGlobalSettings().showChatBackground.getValue().equals("ON")) {
                           Gui.drawRect((float)var20, (float)(var21 - 9), (float)(var20 + var13 + 4), (float)var21, var16 / 2 << 24);
                        }

                        String var22 = var17.getChatComponent().getFormattedText();
                        this.mc.fontRendererObj.drawStringWithShadow(var22, (float)var20, (float)(var21 - 8), 16777215 + (var16 << 24));
                        GL11.glDisable(3008);
                     }
                  }
               }
            }

            if (var8) {
               int var231 = this.mc.fontRendererObj.FONT_HEIGHT;
               GL11.glTranslatef(-3.0F, 0.0F, 0.0F);
               int var23x = var10 * var231 + var10;
               int var15 = var9 * var231 + var9;
               int var25 = this.scrollPos * var15 / var10;
               int var19 = var15 * var15 / var23x;
               if (var23x != var15) {
                  int var16x = var25 > 0 ? 170 : 96;
                  int var24 = this.isScrolled ? 13382451 : 3355562;
                  Gui.drawRect(0.0F, (float)(-var25), 2.0F, (float)(-var25 - var19), var24 + (var16x << 24));
                  Gui.drawRect(2.0F, (float)(-var25), 1.0F, (float)(-var25 - var19), 13421772 + (var16x << 24));
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   public void clearChatMessages() {
      this.field_146253_i.clear();
      this.chatLines.clear();
      this.sentMessages.clear();
   }

   public void printChatMessage(IChatComponent var1) {
      this.printChatMessageWithOptionalDeletion(var1, 0);
   }

   public void printChatMessageWithOptionalDeletion(IChatComponent var1, int var2) {
      this.setChatLine(var1, var2, this.mc.ingameGUI.getUpdateCounter(), false);
      System.out.println("[CHAT] " + var1.getUnformattedText());
   }

   private String formatColors(String var1) {
      return Minecraft.getMinecraft().gameSettings.chatColours ? var1 : EnumChatFormatting.getTextWithoutFormattingCodes(var1);
   }

   private void setChatLine(IChatComponent var1, int var2, int var3, boolean var4) {
      if (var2 != 0) {
         this.deleteChatLine(var2);
      }

      int var5 = MathHelper.floor_float((float)this.getChatWidth() / this.getChatScale());
      int var6 = 0;
      ChatComponentText var7 = new ChatComponentText("");
      ArrayList var8 = Lists.newArrayList();
      ArrayList var9 = Lists.newArrayList(var1);

      for (int var10 = 0; var10 < var9.size(); var10++) {
         IChatComponent var11 = (IChatComponent)var9.get(var10);
         String var12 = this.formatColors(var11.getChatStyle().getFormattingCode() + var11.getUnformattedTextForChat());
         int var13 = this.mc.fontRendererObj.getStringWidth(var12);
         ChatComponentText var14 = new ChatComponentText(var12);
         var14.setChatStyle(var11.getChatStyle().createShallowCopy());
         boolean var15 = false;
         boolean var16 = false;
         if (var6 + var13 > var5) {
            String var17 = this.mc.fontRendererObj.trimStringToWidth(var12, var5 - var6, false);
            String var18 = var17.length() < var12.length() ? var12.substring(var17.length()) : null;
            var16 = EnumChatFormatting.getTextWithoutFormattingCodes(var17).matches("^[-]+$")
               && EnumChatFormatting.getTextWithoutFormattingCodes(var18).matches("^[-]+$");
            if (!var16 && var18 != null && var18.length() > 0) {
               int var19 = var17.lastIndexOf(" ");
               if (var19 >= 0 && this.mc.fontRendererObj.getStringWidth(var12.substring(0, var19)) > 0) {
                  var17 = var12.substring(0, var19);
                  var18 = var12.substring(var19);
               }

               ChatComponentText var20 = new ChatComponentText(var18);
               var20.setChatStyle(var11.getChatStyle().createShallowCopy());
               var9.add(var10 + 1, var20);
            }

            var13 = this.mc.fontRendererObj.getStringWidth(var17);
            var14 = new ChatComponentText(var17);
            var14.setChatStyle(var11.getChatStyle().createShallowCopy());
            var15 = !var16;
         }

         if (var6 + var13 <= var5) {
            var6 += var13;
            var7.appendSibling(var14);
         } else {
            var15 = true;
         }

         if (var15) {
            var8.add(var7);
            var6 = 0;
            var7 = new ChatComponentText("");
         }
      }

      var8.add(var7);
      boolean var21 = this.getChatOpen();

      for (IChatComponent var11x : (Iterable<IChatComponent>)(Iterable)var8) {
         if (var21 && this.scrollPos > 0) {
            this.isScrolled = true;
            this.scroll(1);
         }

         this.field_146253_i.add(0, new ChatLine(var3, var11x, var2));
      }

      while (this.field_146253_i.size() > 100 && !(Boolean)ClientRef.cb.getGlobalSettings().unlimitedChat.getValue()) {
         this.field_146253_i.remove(this.field_146253_i.size() - 1);
      }

      if (!var4) {
         this.chatLines.add(0, new ChatLine(var3, var1, var2));

         while (this.chatLines.size() > 100 && !(Boolean)ClientRef.cb.getGlobalSettings().unlimitedChat.getValue()) {
            this.chatLines.remove(this.chatLines.size() - 1);
         }
      }
   }

   public void refreshChat() {
      this.field_146253_i.clear();
      this.resetScroll();

      for (int var1 = this.chatLines.size() - 1; var1 >= 0; var1--) {
         ChatLine var2 = (ChatLine)this.chatLines.get(var1);
         this.setChatLine(var2.getChatComponent(), var2.getChatLineID(), var2.getUpdatedCounter(), true);
      }
   }

   public List getSentMessages() {
      return this.sentMessages;
   }

   public void addToSentMessages(String var1) {
      if (this.sentMessages.isEmpty() || !((String)this.sentMessages.get(this.sentMessages.size() - 1)).equals(var1)) {
         this.sentMessages.add(var1);
      }
   }

   public void resetScroll() {
      this.scrollPos = 0;
      this.isScrolled = false;
   }

   public void scroll(int var1) {
      this.scrollPos += var1;
      int var2 = this.field_146253_i.size();
      if (this.scrollPos > var2 - this.getLineCount()) {
         this.scrollPos = var2 - this.getLineCount();
      }

      if (this.scrollPos <= 0) {
         this.scrollPos = 0;
         this.isScrolled = false;
      }
   }

   public IChatComponent getChatComponent(int var1, int var2) {
      if (!this.getChatOpen()) {
         return null;
      } else {
         ScaledResolution var3 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
         int var4 = var3.getScaleFactor();
         float var5 = this.getChatScale();
         int var6 = var1 / var4 - ((Boolean)ClientRef.cb.getGlobalSettings().chatHeightFix.getValue() ? 2 : 3);
         int var7 = var2 / var4 - ((Boolean)ClientRef.cb.getGlobalSettings().chatHeightFix.getValue() ? 40 : 27);
         var6 = MathHelper.floor_float((float)var6 / var5);
         var7 = MathHelper.floor_float((float)var7 / var5);
         if (var6 >= 0 && var7 >= 0) {
            int var8 = Math.min(this.getLineCount(), this.field_146253_i.size());
            if (var6 <= MathHelper.floor_float((float)this.getChatWidth() / this.getChatScale()) && var7 < this.mc.fontRendererObj.FONT_HEIGHT * var8 + var8) {
               int var9 = var7 / this.mc.fontRendererObj.FONT_HEIGHT + this.scrollPos;
               if (var9 >= 0 && var9 < this.field_146253_i.size()) {
                  ChatLine var10 = (ChatLine)this.field_146253_i.get(var9);
                  int var11 = 0;

                  for (IChatComponent var13 : (Iterable<IChatComponent>)(Iterable)var10.getChatComponent()) {
                     if (var13 instanceof ChatComponentText) {
                        var11 += this.mc.fontRendererObj.getStringWidth(this.formatColors(((ChatComponentText)var13).getChatComponentText_TextValue()));
                        if (var11 > var6) {
                           return var13;
                        }
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public boolean getChatOpen() {
      return this.mc.currentScreen instanceof GuiChat;
   }

   public void deleteChatLine(int var1) {
      Iterator var2 = this.field_146253_i.iterator();

      while (var2.hasNext()) {
         ChatLine var3 = (ChatLine)var2.next();
         if (var3.getChatLineID() == var1) {
            var2.remove();
         }
      }

      var2 = this.chatLines.iterator();

      while (var2.hasNext()) {
         ChatLine var3 = (ChatLine)var2.next();
         if (var3.getChatLineID() == var1) {
            var2.remove();
            break;
         }
      }
   }

   public int getChatWidth() {
      return calculateChatboxWidth(this.mc.gameSettings.chatWidth);
   }

   public int getChatHeight() {
      return calculateChatboxHeight(this.getChatOpen() ? this.mc.gameSettings.field_260 : this.mc.gameSettings.field_259);
   }

   public float getChatScale() {
      return this.mc.gameSettings.chatScale;
   }

   public static int calculateChatboxWidth(float var0) {
      short var1 = 320;
      byte var2 = 40;
      return MathHelper.floor_float(var0 * (float)(var1 - var2) + (float)var2);
   }

   public static int calculateChatboxHeight(float var0) {
      short var1 = 180;
      byte var2 = 20;
      return MathHelper.floor_float(var0 * (float)(var1 - var2) + (float)var2);
   }

   public int getLineCount() {
      return this.getChatHeight() / 9;
   }
}
