package net.minecraft.client.gui;

import com.cheatbreaker.client.custom.HudCache;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class GuiWinGame extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation field_146576_f = new ResourceLocation("textures/gui/title/minecraft.png");
   private static final ResourceLocation field_146577_g = new ResourceLocation("textures/misc/vignette.png");
   private int field_146581_h;
   private List field_146582_i;
   private int field_146579_r;
   private float field_146578_s = 0.22023809F * 2.2702703F;

   @Override
   public void updateScreen() {
      this.field_146581_h++;
      float var1 = (float)(this.field_146579_r + this.height + this.height + 24) / this.field_146578_s;
      if ((float)this.field_146581_h > var1) {
         this.sendRespawnPacket();
      }
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      if (keyCode == 1) {
         this.sendRespawnPacket();
      }
   }

   private void sendRespawnPacket() {
      this.mc.thePlayer.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
      this.mc.displayGuiScreen((GuiScreen)null);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return true;
   }

   @Override
   public void s_() {
      if (this.field_146582_i == null) {
         this.field_146582_i = new ArrayList();

         try {
            String var1 = "";
            String var2 = "" + EnumChatFormatting.WHITE + EnumChatFormatting.OBFUSCATED + EnumChatFormatting.GREEN + EnumChatFormatting.AQUA;
            short var3 = 274;
            BufferedReader var4 = new BufferedReader(
               new InputStreamReader(this.mc.getResourceManager().getResource(new ResourceLocation("texts/end.txt")).getInputStream(), Charsets.UTF_8)
            );
            Random var5 = new Random(8124371L);

            while ((var1 = var4.readLine()) != null) {
               var1 = var1.replaceAll("PLAYERNAME", this.mc.getSession().getUsername());

               while (var1.contains(var2)) {
                  int var6 = var1.indexOf(var2);
                  Object var7 = var1.substring(0, var6);
                  String var8 = var1.substring(var6 + var2.length());
                  var1 = (String)var7 + EnumChatFormatting.WHITE + EnumChatFormatting.OBFUSCATED + "XXXXXXXX".substring(0, var5.nextInt(4) + 3) + var8;
               }

               this.field_146582_i.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(var1, var3));
               this.field_146582_i.add("");
            }

            for (int var16 = 0; var16 < 8; var16++) {
               this.field_146582_i.add("");
            }

            var4 = new BufferedReader(
               new InputStreamReader(this.mc.getResourceManager().getResource(new ResourceLocation("texts/credits.txt")).getInputStream(), Charsets.UTF_8)
            );

            while ((var1 = var4.readLine()) != null) {
               var1 = var1.replaceAll("PLAYERNAME", this.mc.getSession().getUsername());
               var1 = var1.replaceAll("\t", "    ");
               this.field_146582_i.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(var1, var3));
               this.field_146582_i.add("");
            }

            this.field_146579_r = this.field_146582_i.size() * 12;
         } catch (Exception var9) {
            logger.error("Couldn't load credits", var9);
         }
      }
   }

   private void drawWinGameScreen(int var1, int var2, float var3) {
      Tessellator var4 = Tessellator.instance;
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      var4.startDrawingQuads();
      var4.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
      int var5 = this.width;
      float var6 = 0.0F - ((float)this.field_146581_h + var3) * 0.21794872F * 2.2941177F * this.field_146578_s;
      float var7 = (float)this.height - ((float)this.field_146581_h + var3) * 0.36153847F * 1.3829787F * this.field_146578_s;
      float var8 = 3.0F * 0.0052083335F;
      float var9 = ((float)this.field_146581_h + var3 - 0.0F) * 0.012F * 1.6666666F;
      float var10 = (float)(this.field_146579_r + this.height + this.height + 24) / this.field_146578_s;
      float var11 = (var10 - (float)20 - ((float)this.field_146581_h + var3)) * 2.5789473F * 0.0019387755F;
      if (var11 < var9) {
         var9 = var11;
      }

      if (var9 > 1.0F) {
         var9 = 1.0F;
      }

      var9 *= var9;
      var9 = var9 * (float)96 / (float)255;
      var4.setColorOpaque_F(var9, var9, var9);
      var4.addVertexWithUV(0.0, (double)this.height, (double)zLevel, 0.0, (double)(var6 * var8));
      var4.addVertexWithUV((double)var5, (double)this.height, (double)zLevel, (double)((float)var5 * var8), (double)(var6 * var8));
      var4.addVertexWithUV((double)var5, 0.0, (double)zLevel, (double)((float)var5 * var8), (double)(var7 * var8));
      var4.addVertexWithUV(0.0, 0.0, (double)zLevel, 0.0, (double)(var7 * var8));
      var4.draw();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawWinGameScreen(mouseX, mouseY, partialTicks);
      Tessellator var4 = Tessellator.instance;
      short var5 = 274;
      int var6 = this.width / 2 - var5 / 2;
      int var7 = this.height + 50;
      float var8 = -((float)this.field_146581_h + partialTicks) * this.field_146578_s;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, var8, 0.0F);
      this.mc.getTextureManager().bindTexture(field_146576_f);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      method_209(var6, var7, 0, 0, 155, 44);
      method_209(var6 + 155, var7, 0, 45, 155, 44);
      var4.setColorOpaque_I(16777215);
      int var9 = var7 + 200;

      for (int var10 = 0; var10 < this.field_146582_i.size(); var10++) {
         if (var10 == this.field_146582_i.size() - 1) {
            float var11 = (float)var9 + var8 - (float)(this.height / 2 - 6);
            if (var11 < 0.0F) {
               GL11.glTranslatef(0.0F, -var11, 0.0F);
            }
         }

         if ((float)var9 + var8 + (float)12 + (float)8 > 0.0F && (float)var9 + var8 < (float)this.height) {
            String var13 = (String)this.field_146582_i.get(var10);
            if (var13.startsWith("[C]")) {
               this.fontRendererObj
                  .drawStringWithShadow(
                     var13.substring(3), (float)(var6 + (var5 - this.fontRendererObj.getStringWidth(var13.substring(3))) / 2), (float)var9, 16777215
                  );
            } else {
               this.fontRendererObj.fontRandom.setSeed((long)var10 * 4238972211L + (long)(this.field_146581_h / 4));
               this.fontRendererObj.drawStringWithShadow(var13, (float)var6, (float)var9, 16777215);
            }
         }

         var9 += 12;
      }

      GL11.glPopMatrix();
      this.mc.getTextureManager().bindTexture(field_146577_g);
      GL11.glEnable(3042);
      HudCache.glBlendFunc(0, 769);
      var4.startDrawingQuads();
      var4.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
      int var12 = this.width;
      int var14 = this.height;
      var4.addVertexWithUV(0.0, (double)var14, (double)zLevel, 0.0, 1.0);
      var4.addVertexWithUV((double)var12, (double)var14, (double)zLevel, 1.0, 1.0);
      var4.addVertexWithUV((double)var12, 0.0, (double)zLevel, 1.0, 0.0);
      var4.addVertexWithUV(0.0, 0.0, (double)zLevel, 0.0, 0.0);
      var4.draw();
      GL11.glDisable(3042);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}
