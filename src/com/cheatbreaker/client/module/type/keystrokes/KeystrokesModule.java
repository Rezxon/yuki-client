package com.cheatbreaker.client.module.type.keystrokes;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.custom.DrawKey;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class KeystrokesModule extends AbstractModule {
   private Setting showClicks;
   private Setting showMovementKeys;
   private Setting showSpacebar;
   public Setting replaceNamesWithArrows;
   private Setting textColor;
   private Setting textColorPressed;
   private Setting backgroundColor;
   private Setting backgroundColorPressed;
   private Setting textShadow;
   private Setting fadingTime;
   public static Setting legacyPostition;
   public Setting boxSize;
   private DrawKey drawKey;
   private DrawKey drawKey2;
   private DrawKey drawKey3;
   private DrawKey drawKey4;
   private DrawKey drawKey5;
   private DrawKey drawKey6;
   private DrawKey drawKey7;

   public KeystrokesModule() {
      super("Key Strokes");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      this.setDefaultTranslations(-70.0F, 5.0F);
      this.setDefaultState(false);
      this.showClicks = new Setting(this, "Show clicks").setValue(true);
      this.showMovementKeys = new Setting(this, "Show movement keys").setValue(true);
      this.showSpacebar = new Setting(this, "Show spacebar").setValue(false);
      this.replaceNamesWithArrows = new Setting(this, "Replace names with arrows").setValue(false);
      this.textShadow = new Setting(this, "Text Shadow").setValue(false);
      this.boxSize = new Setting(this, "Box size").setValue(18.0F).method_467(10.0F, 32.0F);
      this.fadingTime = new Setting(this, "Background Fade Time").setValue(75).method_467(0, 150);
      legacyPostition = new Setting(this, "Legacy Position").setValue(false);
      this.textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.textColorPressed = new Setting(this, "Text Color (Pressed)").setValue(-16777216).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.backgroundColor = new Setting(this, "Background Color").setValue(1862270976).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.backgroundColorPressed = new Setting(this, "Background Color (Pressed)").setValue(1879048191).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.initialize();
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/wasd.png"), 55, 37);
      this.setDescription("Displays when your movement keys, mouse or spacebar is pressed.");
      this.setCreators(new String[]{"Fyu"});
      this.addEvent(GuiDrawEvent.class, this::method_532);
   }

   private void method_532(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(((GuiDrawEvent)event).getResolution());
         float var2 = 0.0F;
         float var3 = 0.0F;
         if ((Boolean)this.showMovementKeys.getValue()) {
            this.drawKey
               .render(
                  this.drawKey2.getWidth() + 1.0F,
                  0.0F,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            this.drawKey2
               .render(
                  0.0F,
                  this.drawKey.getHeight() + 1.0F,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            this.drawKey4
               .render(
                  this.drawKey2.getWidth() + 1.0F,
                  this.drawKey.getHeight() + 1.0F,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            this.drawKey3
               .render(
                  this.drawKey2.getWidth() + this.drawKey4.getWidth() + 2.0F,
                  this.drawKey.getHeight() + 1.0F,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            var2 = this.drawKey2.getWidth() + this.drawKey4.getWidth() + this.drawKey3.getWidth() + 2.0F;
            var3 += this.drawKey.getHeight() + 2.0F + this.drawKey4.getHeight();
         }

         if ((Boolean)this.showClicks.getValue()) {
            this.drawKey5
               .render(
                  0.0F,
                  var3,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            this.drawKey6
               .render(
                  this.drawKey5.getWidth() + 1.0F,
                  var3,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            var2 = this.drawKey5.getWidth() + this.drawKey6.getWidth() + 1.0F;
            var3 += this.drawKey6.getHeight() + 1.0F;
         }

         if ((Boolean)this.showSpacebar.getValue()) {
            this.drawKey7
               .render(
                  0.0F,
                  var3,
                  this.textColor.getColorValue(),
                  this.textColorPressed.getColorValue(),
                  this.backgroundColor.getColorValue(),
                  this.backgroundColorPressed.getColorValue(),
                  (Boolean)this.textShadow.getValue()
               );
            var3 += this.drawKey7.getHeight() + 1.0F;
         }

         this.setDimensions(var2, var3 < 18.0F ? 18.0F : var3 - 1.0F);
         GL11.glPopMatrix();
      }
   }

   public void initialize() {
      int var1 = this.minecraft.gameSettings.keyBinding.getKeyCode();
      int var2 = this.minecraft.gameSettings.keyBinding2.getKeyCode();
      int var3 = this.minecraft.gameSettings.keyBinding3.getKeyCode();
      int var4 = this.minecraft.gameSettings.keyBinding4.getKeyCode();
      float var5 = (Float)this.boxSize.getValue();
      float fadeTime = (float)((Integer)this.fadingTime.getValue()).intValue();
      String var6 = Keyboard.getKeyName(var1);
      String var7 = Keyboard.getKeyName(var2);
      String var8 = Keyboard.getKeyName(var3);
      String var9 = Keyboard.getKeyName(var4);
      float var10 = (float)this.minecraft.fontRendererObj.getStringWidth(var6) * (Float)this.scale.getValue();
      float var11 = (float)this.minecraft.fontRendererObj.getStringWidth(var7) * (Float)this.scale.getValue();
      float var12 = (float)this.minecraft.fontRendererObj.getStringWidth(var8) * (Float)this.scale.getValue();
      float var13 = (float)this.minecraft.fontRendererObj.getStringWidth(var9) * (Float)this.scale.getValue();
      int var14 = this.minecraft.gameSettings.keyBindJump.getKeyCode();
      int var15 = this.minecraft.gameSettings.keyBindAttack.getKeyCode();
      int var16 = this.minecraft.gameSettings.keyBindUseItem.getKeyCode();
      boolean var17 = (Boolean)this.replaceNamesWithArrows.getValue();
      this.drawKey = new DrawKey(var17 ? "▲" : (var10 > var5 ? var6.substring(0, 1) : var6), var1, var5, var5, fadeTime);
      this.drawKey2 = new DrawKey(var17 ? "◀" : (var11 > var5 ? var7.substring(0, 1) : var7), var2, var5, var5, fadeTime);
      this.drawKey4 = new DrawKey(var17 ? "▼" : (var12 > var5 ? var8.substring(0, 1) : var8), var3, var5, var5, fadeTime);
      this.drawKey3 = new DrawKey(var17 ? "▶" : (var13 > var5 ? var9.substring(0, 1) : var9), var4, var5, var5, fadeTime);
      float var18 = (this.drawKey2.getWidth() + this.drawKey4.getWidth() + this.drawKey3.getWidth() + 1.0F) / 2.0F;
      this.drawKey5 = new DrawKey(var5 < 14.0F ? "L" : "LMB", var16, var18, var5, fadeTime);
      this.drawKey6 = new DrawKey(var5 < 14.0F ? "R" : "RMB", var15, var18, var5, fadeTime);
      this.drawKey7 = new DrawKey(
         Keyboard.getKeyName(var14), var14, this.drawKey2.getWidth() + this.drawKey4.getWidth() + this.drawKey3.getWidth() + 2.0F, var5 * 0.5F, fadeTime
      );
   }
}
