package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class GuiButtonLanguage extends GuiButton {
   public GuiButtonLanguage(int par1, int par2, int par3) {
      super(par1, par2, par3, 20, 20, "");
   }

   @Override
   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
         mc.getTextureManager().bindTexture(GuiButton.buttonTextures);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         boolean var4 = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
         int var5 = 106;
         if (var4) {
            var5 += this.height;
         }

         method_209(this.xPosition, this.yPosition, 0, var5, this.width, this.height);
      }
   }
}
