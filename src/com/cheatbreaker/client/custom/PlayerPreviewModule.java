package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiInventory;
import org.lwjgl.opengl.GL11;

public class PlayerPreviewModule extends AbstractModule {
   private Setting background;
   private Setting border;
   private Setting borderThickness;
   private Setting borderColor;
   private Setting showWhileTyping;
   private Setting textColor;
   private Setting backgroundColor;

   public PlayerPreviewModule() {
      super("Player Preview");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      this.setDefaultTranslations(0.0F, 0.0F);
      this.setState(false);
      new Setting(this, "label").setValue("Background Options");
      this.background = new Setting(this, "Show Background").setValue(false);
      this.border = new Setting(this, "Show Border").setValue(false);
      this.borderThickness = new Setting(this, "Border Thickness").setValue(0.5F).method_467(0.5F, 3.0F);
      new Setting(this, "label").setValue("General Options");
      this.showWhileTyping = new Setting(this, "Show While Typing").setValue(true);
      new Setting(this, "label").setValue("Color Options");
      this.backgroundColor = new Setting(this, "Background Color").setValue(1862270976).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.borderColor = new Setting(this, "Border Color").setValue(-1627389952).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewLabel("Player Preview", 1.0F);
      this.addEvent(GuiDrawEvent.class, this::onGuiDraw);
   }

   private void onGuiDraw(Object event) {
      if (this.isRenderHud() && (!this.minecraft.ingameGUI.getChatGUI().getChatOpen() || (Boolean)this.showWhileTyping.getValue())) {
         GL11.glPushMatrix();
         GuiDrawEvent renderEvent = (GuiDrawEvent)event;
         this.scaleAndTranslate(renderEvent.getResolution());
         this.render();
         GL11.glPopMatrix();
      }
   }

   private void render() {
      float bHeight = 116.0F;
      float bWidth = 100.0F;
      this.setDimensions(bWidth, bHeight);
      if ((Boolean)this.background.getValue()) {
         Gui.drawRect(0.0F, 0.0F, bWidth, bHeight, this.backgroundColor.getColorValue());
         if ((Boolean)this.border.getValue()) {
            float borderThickness = (Float)this.borderThickness.getValue();
            Gui.drawOutline(
               0.0F - borderThickness,
               0.0F - borderThickness,
               bWidth + borderThickness,
               bHeight + borderThickness,
               borderThickness,
               this.borderColor.getColorValue()
            );
         }
      }

      GuiInventory.drawEntityOnScreen((int)(bWidth / 2.0F), (int)bHeight - 10, 50, -882.0F, -25.0F, this.minecraft.thePlayer);
   }
}
