package com.cheatbreaker.client.ui;

import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ServerRiskWarningGui extends GuiScreen {
   private final ServerData serverData;
   private GuiScreen guiScreen;
   private long field_541;

   public ServerRiskWarningGui(GuiScreen var1, ServerData var2) {
      this.guiScreen = var1;
      this.serverData = var2;
      this.field_541 = System.currentTimeMillis();
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      this.drawDefaultBackground();
      float scale = 0.52F;
      int var5 = this.field_541 == 0L ? 10 : (int)((10999L - (System.currentTimeMillis() - this.field_541)) / 1000L);
      String var6 = "Get me out of here!";
      String var7 = "I understand the risk, continue anyways " + (var5 > 0 ? "(" + var5 + ")" : "");
      float var8 = (float)this.mc.fontRendererObj.getStringWidth(var6);
      boolean var9 = var1 > this.width / 2 + 20 && var1 < this.width / 2 + 140 && var2 > this.height / 2 + 40 && var2 < this.height / 2 + 50;
      boolean var10 = var1 > this.width / 2 - 130
         && (float)var1 < (float)(this.width / 2 - 130) + var8 / scale
         && var2 > this.height / 2 + 30
         && var2 < this.height / 2 + 42;
      RenderUtil.method_494(
         (double)(this.width / 2 - 140), (double)(this.height / 2 - 100), (double)(this.width / 2 + 140), (double)(this.height / 2 + 50), 8.0, 1342111744
      );
      GL11.glPushMatrix();
      GL11.glScalef(scale, scale, scale);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(
            var7,
            (float)((int)((float)(this.width / 2 + 20) / scale)),
            (float)((int)((float)(this.height / 2 + 40) / scale)),
            var9 ? -1 : (var5 <= 0 ? -1907998 : -5066062)
         );
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      scale = 1.0F;
      GL11.glScalef(scale, scale, scale);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2 - 70) / scale)), -1);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2 - 50) / scale)), -1);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2 - 40) / scale)), -1);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2 - 30) / scale)), -1);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2 - 20) / scale)), -1);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2 - 10) / scale)), -1);
      this.mc
         .fontRendererObj
         .drawStringWithShadow(" ", (float)((int)((float)(this.width / 2 - 130) / scale)), (float)((int)((float)(this.height / 2) / scale)), -1);
      GL11.glPopMatrix();
      this.mc.fontRendererObj.drawStringWithShadow("WARNING!", this.width / 2, this.height / 2 - 90, -1);
      this.mc.fontRendererObj.drawStringWithShadow(var6, (float)(this.width / 2 - 130), (float)(this.height / 2 + 30), var10 ? -1 : -1907998);
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      float var4 = 0.5F;
      String var5 = "Get me out of here!";
      float var6 = (float)this.mc.fontRendererObj.getStringWidth(var5);
      boolean var7 = var1 > this.width / 2 + 20 && var1 < this.width / 2 + 140 && var2 > this.height / 2 + 40 && var2 < this.height / 2 + 50;
      boolean var8 = var1 > this.width / 2 - 130
         && (float)var1 < (float)(this.width / 2 - 130) + var6 / var4
         && var2 > this.height / 2 + 30
         && var2 < this.height / 2 + 42;
      if (var8) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(this.guiScreen);
      }

      if (var7) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         int var9 = this.field_541 == 0L ? 10 : (int)((10999L - (System.currentTimeMillis() - this.field_541)) / 1000L);
         if (var9 <= 0) {
            this.mc.displayGuiScreen(new GuiConnecting(this.guiScreen, this.mc, this.serverData));
         }
      }
   }
}
