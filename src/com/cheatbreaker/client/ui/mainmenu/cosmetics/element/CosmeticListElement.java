package com.cheatbreaker.client.ui.mainmenu.cosmetics.element;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CosmeticListElement extends AbstractModulesGuiElement {
   private final Cosmetic cosmetic;
   private ResourceLocation checkmarkIcon = new ResourceLocation("client/icons/checkmark-32.png");

   public CosmeticListElement(Cosmetic cosmetic, float f) {
      super(f);
      this.height = 30;
      this.cosmetic = cosmetic;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float scaleFactor) {
      boolean var4 = mouseX > this.x && mouseX < this.x + this.y && mouseY > this.width && mouseY < this.width + this.height;
      if (var4) {
         Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), 788529152);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (this.cosmetic.getName_2().equals("cape")) {
         Minecraft.getMinecraft().renderEngine.bindTexture(this.cosmetic.getLocation());
         GL11.glPushMatrix();
         GL11.glTranslatef((float)(this.x + 20), (float)(this.width + 7), 0.0F);
         GL11.glScalef(0.25F, 0.13F, 0.25F);
         RenderUtil.method_496(0.0F, 0.0F, 2.0F, 7.0F, 44, 120);
         GL11.glPopMatrix();
      } else {
         RenderUtil.drawIcon(this.cosmetic.getPreviewLocation(), 8.0F, (float)(this.x + 20), (float)(this.width + 7));
      }

      ClientRef.cb
         .playRegular14px
         .drawString(this.cosmetic.getName().replace("_", " ").toUpperCase(), (float)(this.x + 42), (float)(this.width + this.height / 2 - 5), -1342177281);
      if (this.cosmetic.isEquipped()) {
         GL11.glColor4f(0.0F, 0.8F, 0.0F, 0.45F);
      } else {
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.25F);
      }

      RenderUtil.method_493((double)(this.x + 8), (double)(this.width + this.height / 2), 3.0);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      boolean var4 = mouseX > this.x && mouseX < this.x + this.y && mouseY > this.width && mouseY < this.width + this.height;
      if (var4) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         if (this.cosmetic.isEquipped()) {
            this.cosmetic.setEquipped(false);
         } else if (this.cosmetic.getName_2().equals("cape")) {
            this.cosmetic.setEquipped(true);

            for (Cosmetic var8 : (Iterable<Cosmetic>)(Iterable)ClientRef.cb.method_332()) {
               if (var8 != this.cosmetic && var8.getName_2().equals("cape")) {
                  var8.setEquipped(false);
               }
            }

            this.cosmetic.setEquipped(true);
         } else {
            this.cosmetic.setEquipped(true);

            for (Cosmetic var6 : (Iterable<Cosmetic>)(Iterable)ClientRef.cb.method_332()) {
               if (var6 != this.cosmetic && !var6.getName_2().equals("cape")) {
                  var6.setEquipped(false);
               }
            }

            this.cosmetic.setEquipped(true);
         }

         ClientRef.cb.getWebsocket().sendClientCosmetics();
      }
   }
}
