package net.minecraft.client.gui;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiButton extends Gui {
   public static final ResourceLocation buttonTextures = new ResourceLocation("textures/gui/widgets.png");
   public int width = 200;
   public int height = 20;
   public int xPosition;
   public int yPosition;
   public String displayString;
   public int id;
   public boolean enabled = true;
   public boolean visible = true;
   public boolean hovered;

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public GuiButton(int par1, int par2, int par3, String par4) {
      this(par1, par2, par3, 200, 20, par4);
   }

   public GuiButton(int par1, int par2, int par3, int par4, int par5, String par6) {
      this.id = par1;
      this.xPosition = par2;
      this.yPosition = par3;
      this.width = par4;
      this.height = par5;
      this.displayString = par6;
   }

   public int getHoverState(boolean mouseOver) {
      byte var2 = 1;
      if (!this.enabled) {
         var2 = 0;
      } else if (mouseOver) {
         var2 = 2;
      }

      return var2;
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
         FontRenderer var4 = mc.fontRendererObj;
         mc.getTextureManager().bindTexture(buttonTextures);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
         int var5 = this.getHoverState(this.hovered);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         HudCache.glBlendFunc(770, 771);
         method_209(this.xPosition, this.yPosition, 0, 46 + var5 * 20, this.width / 2, this.height);
         method_209(this.xPosition + this.width / 2, this.yPosition, 200 - this.width / 2, 46 + var5 * 20, this.width / 2, this.height);
         this.mouseDragged(mc, mouseX, mouseY);
         int var6 = 14737632;
         if (!this.enabled) {
            var6 = 10526880;
         } else if (this.hovered) {
            var6 = 16777120;
         }

         this.drawCenteredString(var4, this.displayString, this.xPosition + this.width / 2, this.yPosition + (this.height - 8) / 2, var6);
      }
   }

   public void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
   }

   public void mouseReleased(int mouseX, int mouseY) {
   }

   public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
      return this.enabled
         && this.visible
         && mouseX >= this.xPosition
         && mouseY >= this.yPosition
         && mouseX < this.xPosition + this.width
         && mouseY < this.yPosition + this.height;
   }

   public boolean isMouseOver() {
      return this.hovered;
   }

   public void drawButtonForegroundLayer(int mouseX, int mouseY) {
   }

   public void playPressSound(SoundHandler soundHandlerIn) {
      soundHandlerIn.playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
   }

   public int getButtonWidth() {
      return this.width;
   }

   public int getHeight2() {
      return this.height;
   }
}
