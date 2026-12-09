package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public abstract class SimpleModule extends AbstractModule {
   public Setting background;
   public Setting staticBackgroundWidth;
   public Setting preventTextOverflow;
   public Setting padding;
   public Setting backgroundWidth;
   public Setting backgroundHeight;
   public Setting border;
   public Setting borderThickness;
   public Setting borderColor;
   public Setting showWhileTyping;
   public Setting alwaysCenter;
   public Setting textShadowBackground;
   public Setting textShadowNoBackground;
   public Setting boldText;
   public Setting italicText;
   public Setting underlineText;
   public Setting labelText;
   public Setting brackets;
   public Setting outerFormat;
   public Setting textColor;
   public Setting backgroundColor;
   private Setting icon = null;
   public ResourceLocation iconTexture;

   public SimpleModule(String modName) {
      this(modName, modName, 1.5F, false, true);
   }

   public SimpleModule(String modName, String previewString) {
      this(modName, previewString, 1.5F, true, false);
   }

   public SimpleModule(String modName, String previewString, float previewScale, boolean showBackground, boolean alwaysCenter) {
      super(modName);
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      this.setDefaultTranslations(0.0F, 0.0F);
      this.setState(false);
      new Setting(this, "label").setValue("Background Options");
      this.background = new Setting(this, "Show Background").setValue(showBackground);
      this.staticBackgroundWidth = new Setting(this, "Static Background Width").setValue(true).setParent(this.background);
      this.preventTextOverflow = new Setting(this, "Prevent Text Overflow").setValue(true).setParent(this.background);
      this.padding = new Setting(this, "Adaptive Width Padding").setValue(6.0F).method_467(0.0F, 10.0F).setParent(this.background);
      this.backgroundWidth = new Setting(this, "Background Width")
         .setValue(this.backgroundDimensionValues().getDefaultWidth())
         .method_467(this.backgroundDimensionValues().getMinWidth(), this.backgroundDimensionValues().getMaxWidth())
         .setParent(this.background);
      this.backgroundHeight = new Setting(this, "Background Height")
         .setValue(this.backgroundDimensionValues().getDefaultHeight())
         .method_467(this.backgroundDimensionValues().getMinHeight(), this.backgroundDimensionValues().getMaxHeight())
         .setParent(this.background);
      this.border = new Setting(this, "Show Border").setValue(false).setParent(this.background);
      this.borderThickness = new Setting(this, "Border Thickness").setValue(0.5F).method_467(0.5F, 3.0F).setParent(this.border);
      new Setting(this, "label").setValue("General Options");
      this.showWhileTyping = new Setting(this, "Show While Typing").setValue(true);
      this.alwaysCenter = new Setting(this, "Always Center").setValue(alwaysCenter);
      this.textShadowBackground = new Setting(this, "Text Shadow (Background)").setValue(false).setParent(this.background);
      this.textShadowNoBackground = new Setting(this, "Text Shadow (No background)").setValue(true);
      this.boldText = new Setting(this, "Bold Text").setValue(false);
      this.italicText = new Setting(this, "Italic Text").setValue(false);
      this.underlineText = new Setting(this, "Underlined Text").setValue(false);
      if (this.hasLabel()) {
         this.labelText = new Setting(this, "Show Label").setValue(true);
      }

      if (this.showBrackets()) {
         this.brackets = new Setting(this, "Show Brackets").setValue(true);
         this.outerFormat = new Setting(this, "Brackets").setValue("Brackets").method_468(new String[]{"Brackets", "Parenthesis", "Braces", "Arrows"});
      }

      if (this.icon()) {
         this.icon = new Setting(this, "Show icon").setValue(true);
      }

      this.moreSettings();
      new Setting(this, "label").setValue("Color Options");
      this.textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.moreColorSettings();
      this.backgroundColor = new Setting(this, "Background Color")
         .setValue(1862270976)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.background);
      this.borderColor = new Setting(this, "Border Color").setValue(-1627389952).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(this.border);
      this.setPreviewLabel(previewString, previewScale);
      this.addEvent(RenderPreviewEvent.class, this::onPreviewDraw);
      this.addEvent(GuiDrawEvent.class, this::onGuiDraw);
   }

   public void moreSettings() {
   }

   public void moreColorSettings() {
   }

   public abstract SimpleHudModSize backgroundDimensionValues();

   public abstract String valueString();

   public abstract String labelName();

   public boolean icon() {
      return false;
   }

   public boolean hasLabel() {
      return true;
   }

   public String previewString() {
      return "";
   }

   public String brackets(String option) {
      switch (option) {
         case "Brackets":
            return "[]";
         case "Parenthesis":
            return "()";
         case "Braces":
            return "{}";
         case "Arrows":
            return "<>";
         default:
            return "";
      }
   }

   public boolean showBrackets() {
      return true;
   }

   public void drawLine(String counter) {
   }

   public ResourceLocation getIconTexture() {
      return null;
   }

   public int getColor() {
      return this.textColor.getColorValue();
   }

   private void onPreviewDraw(Object event) {
      if (this.isRenderHud()) {
         if (this.valueString() == null) {
            GL11.glPushMatrix();
            this.scaleAndTranslate(((RenderPreviewEvent)event).method_531());
            this.render(this.previewString());
            GL11.glPopMatrix();
         }
      }
   }

   private void onGuiDraw(Object event) {
      String value = this.valueString();
      if (value != null && (!this.minecraft.ingameGUI.getChatGUI().getChatOpen() || (Boolean)this.showWhileTyping.getValue()) && this.isRenderHud()) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(((GuiDrawEvent)event).getResolution());
         if (value.isEmpty()) {
            value = "";
         }

         this.render(value);
         GL11.glPopMatrix();
      }
   }

   private void render(String string) {
      boolean showIcon = this.icon() && (Boolean)this.icon.getValue() && this.iconTexture != null;
      String label = this.labelName();
      if (this.hasLabel()) {
         if (label == null || label.isEmpty() || !(Boolean)this.labelText.getValue()) {
            label = "";
         }
      } else {
         label = "";
      }

      String formatting = "";
      if ((Boolean)this.boldText.getValue()) {
         formatting = formatting + EnumChatFormatting.BOLD;
      }

      if ((Boolean)this.italicText.getValue()) {
         formatting = formatting + EnumChatFormatting.ITALIC;
      }

      if ((Boolean)this.underlineText.getValue()) {
         formatting = formatting + EnumChatFormatting.UNDERLINE;
      }

      String counter = string + label;
      if (this.showBrackets() && (Boolean)this.brackets.getValue() && !showIcon && !(Boolean)this.background.getValue()) {
         counter = formatting
            + this.brackets((String)this.outerFormat.getValue()).charAt(0)
            + counter
            + this.brackets((String)this.outerFormat.getValue()).charAt(1);
      }

      counter = formatting + counter;
      this.iconTexture = this.getIconTexture();
      float width = (float)this.minecraft.fontRendererObj.getStringWidth(counter);
      float bHeight = (Float)this.backgroundHeight.getValue();
      float extraX = showIcon ? bHeight : 0.0F;
      float bWidth = !(Boolean)this.staticBackgroundWidth.getValue() ? width + (Float)this.padding.getValue() + extraX : (Float)this.backgroundWidth.getValue();
      if ((Boolean)this.preventTextOverflow.getValue() && (Boolean)this.staticBackgroundWidth.getValue()) {
         bWidth = Math.max((Float)this.backgroundWidth.getValue(), width + (Float)this.padding.getValue() + extraX);
      }

      if (!(Boolean)this.background.getValue() && !showIcon && !(Boolean)this.alwaysCenter.getValue()) {
         this.setDimensions(
            (float)this.minecraft.fontRendererObj.drawString(counter, 0.0F, 0.0F, this.getColor(), (Boolean)this.textShadowNoBackground.getValue()),
            (float)this.minecraft.fontRendererObj.FONT_HEIGHT
         );
      } else {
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

         if (showIcon) {
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            RenderUtil.method_492(this.iconTexture, bHeight / 2.0F, 0.0F, 0.0F);
         }

         this.minecraft
            .fontRendererObj
            .drawString(
               counter,
               this.width / 2.0F - (float)(this.minecraft.fontRendererObj.getStringWidth(counter) / 2) + extraX / 2.0F - 0.1F,
               bHeight / 2.0F - 3.49F,
               this.getColor(),
               (Boolean)this.background.getValue() ? (Boolean)this.textShadowBackground.getValue() : (Boolean)this.textShadowNoBackground.getValue()
            );
      }

      this.drawLine(counter);
   }
}
