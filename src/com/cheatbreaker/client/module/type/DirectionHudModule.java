package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.util.HudUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class DirectionHudModule extends AbstractModule {
   private Setting markerColor;
   private Setting directionColor;
   private Setting highlightColor;
   private Setting backgroundColor;
   private Setting showWhileTyping;
   private Setting background;
   private Setting highlightNorth;
   private ResourceLocation texture = new ResourceLocation("textures/gui/compass.png");

   public DirectionHudModule() {
      super("Direction HUD");
      this.setDefaultAnchor(CBGuiAnchor.MIDDLE_MIDDLE);
      this.setState(false);
      this.setDefaultTranslations(1000.0F, 0.0F);
      this.showWhileTyping = new Setting(this, "Show While Typing").setValue(true);
      this.background = new Setting(this, "Show Background").setValue(true);
      this.highlightNorth = new Setting(this, "Highlight North").setValue(false);
      this.markerColor = new Setting(this, "Marker Color").setValue(-43691).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.directionColor = new Setting(this, "Direction Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.highlightColor = new Setting(this, "Highlight Color")
         .setValue(-43691)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.highlightNorth);
      this.backgroundColor = new Setting(this, "Background Color")
         .setValue(-14606047)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.background);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/dirhud.png"), 65, 12);
      this.setDescription("Displays your cardinal direction.");
      this.setCreators(new String[]{"bspkrs", "jadedcat"});
      this.addEvent(GuiDrawEvent.class, this::method_585);
   }

   private void method_585(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         GuiDrawEvent var1x = (GuiDrawEvent)event;
         this.scaleAndTranslate(var1x.getResolution());
         this.setDimensions(65.0F, 12.0F);
         if (!this.minecraft.ingameGUI.getChatGUI().getChatOpen() || (Boolean)this.showWhileTyping.getValue()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.render(var1x.getResolution());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }

         GL11.glPopMatrix();
      }
   }

   private void render(ScaledResolution scaledResolution) {
      int var2 = MathHelper.floor_double((double)(this.minecraft.thePlayer.rotationYaw * 256.0F / 360.0F) + 0.5) & 0xFF;
      byte var3 = 0;
      byte var4 = 0;
      if ((Integer)this.directionColor.getValue() != 4095) {
         int var5 = this.directionColor.getColorValue();
         int var6 = this.backgroundColor.getColorValue();
         int var7 = this.highlightColor.getColorValue();
         this.minecraft.getTextureManager().bindTexture(this.texture);
         if ((Boolean)this.background.getValue()) {
            GL11.glColor4f(
               (float)(var6 >> 16 & 0xFF) / 255.0F, (float)(var6 >> 8 & 0xFF) / 255.0F, (float)(var6 & 0xFF) / 255.0F, (float)(var6 >> 24 & 0xFF) / 255.0F
            );
            if (var2 < 128) {
               HudUtil.drawTexturedModalRect(var4, var3, var2, 0, 65, 12, -100.0F);
            } else {
               HudUtil.drawTexturedModalRect(var4, var3, var2 - 128, 12, 65, 12, -100.0F);
            }
         }

         GL11.glColor4f(
            (float)(var5 >> 16 & 0xFF) / 255.0F, (float)(var5 >> 8 & 0xFF) / 255.0F, (float)(var5 & 0xFF) / 255.0F, (float)(var5 >> 24 & 0xFF) / 255.0F
         );
         if (var2 < 128) {
            HudUtil.drawTexturedModalRect(var4, var3, var2, 24, 65, 12, -100.0F);
         } else {
            HudUtil.drawTexturedModalRect(var4, var3, var2 - 128, 36, 65, 12, -100.0F);
         }

         if ((Boolean)this.highlightNorth.getValue()) {
            GL11.glColor4f(
               (float)(var7 >> 16 & 0xFF) / 255.0F, (float)(var7 >> 8 & 0xFF) / 255.0F, (float)(var7 & 0xFF) / 255.0F, (float)(var7 >> 24 & 0xFF) / 255.0F
            );
            if (var2 < 128) {
               HudUtil.drawTexturedModalRect(var4, var3, var2, 72, 65, 12, -100.0F);
            } else {
               HudUtil.drawTexturedModalRect(var4, var3, var2 - 128, 84, 65, 12, -100.0F);
            }
         }
      } else {
         this.minecraft.getTextureManager().bindTexture(this.texture);
         if (var2 < 128) {
            HudUtil.drawTexturedModalRect(var4, var3, var2, 0, 65, 12, -100.0F);
         } else {
            HudUtil.drawTexturedModalRect(var4, var3, var2 - 128, 12, 65, 12, -100.0F);
         }
      }

      this.minecraft.fontRendererObj.drawCenteredStringWithShadow("|", (float)var4 + 32.1F, (float)(var3 + 1), this.markerColor.getColorValue());
      this.minecraft.fontRendererObj.drawCenteredStringWithShadow("|§r", (float)var4 + 32.1F, (float)(var3 + 5), this.markerColor.getColorValue());
   }
}
