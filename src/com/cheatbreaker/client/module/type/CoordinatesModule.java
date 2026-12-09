package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.ClickEvent;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.MinecraftMovementInputHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class CoordinatesModule extends AbstractModule {
   private Setting mode;
   private Setting showWhileTyping;
   private Setting mode2;
   private Setting showCoordinates;
   private Setting hideYCoordinate;
   private Setting direction;
   public Setting customLine2;
   private Setting coordinatesColor;
   private Setting coordinatesColor2;
   private Setting customLine;
   private final List<Long> list = new ArrayList<>();

   public CoordinatesModule() {
      super("Coordinates");
      this.setDefaultAnchor(CBGuiAnchor.LEFT_TOP);
      this.setDefaultTranslations(-1.0F, 0.0F);
      this.setDefaultState(false);
      this.mode = new Setting(this, "label").setValue("General Options");
      this.showWhileTyping = new Setting(this, "Show While Typing").setValue(true);
      this.mode2 = new Setting(this, "Mode").setValue("Horizontal").method_468(new String[]{"Horizontal", "Vertical"});
      this.showCoordinates = new Setting(this, "Coordinates").setValue(true);
      this.hideYCoordinate = new Setting(this, "Hide Y Coordinate").setValue(false).setParent(this.showCoordinates);
      this.direction = new Setting(this, "Direction").setValue(true);
      this.customLine2 = new Setting(this, "Custom Line").setValue("");
      this.coordinatesColor = new Setting(this, "label").setValue("Color Settings");
      this.coordinatesColor2 = new Setting(this, "Coordinates Color")
         .setValue(-1)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.showCoordinates);
      this.customLine = new Setting(this, "Direction Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(this.direction);
      this.setPreviewLabel("(16, 65, 120) NW", 1.0F);
      this.setDescription("Shows your X, Y, and Z coordinates as well as your direction.");
      this.addEvent(GuiDrawEvent.class, this::method_258);
      this.addEvent(TickEvent.class, this::removeClicks);
      this.addEvent(ClickEvent.class, this::registerClicks);
   }

   private void method_258(Object e) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(((GuiDrawEvent)e).getResolution());
         int var2 = MathHelper.floor_double(this.minecraft.thePlayer.posX);
         int var3 = (int)this.minecraft.thePlayer.boundingBox.minY;
         int var4 = MathHelper.floor_double(this.minecraft.thePlayer.posZ);
         if (!this.minecraft.ingameGUI.getChatGUI().getChatOpen() || (Boolean)this.showWhileTyping.getValue()) {
            if (this.customLine2.getValue().equals("")) {
               float var6 = 4.0F;
               int var5;
               if (this.mode2.getValue().equals("Horizontal")) {
                  String var7;
                  if ((Boolean)this.hideYCoordinate.getValue()) {
                     var7 = (Boolean)this.showCoordinates.getValue() ? String.format("(%1$d, %2$d) ", var2, var4) : "";
                  } else {
                     var7 = (Boolean)this.showCoordinates.getValue() ? String.format("(%1$d, %2$d, %3$d) ", var2, var3, var4) : "";
                  }

                  var5 = this.minecraft.fontRendererObj.drawStringWithShadow(var7, 0.0F, 0.0F, this.coordinatesColor2.getColorValue());
               } else if ((Boolean)this.showCoordinates.getValue()) {
                  var5 = 50;
                  var6 = (Boolean)this.hideYCoordinate.getValue() ? 9.5F : 16.0F;
                  this.minecraft.fontRendererObj.drawStringWithShadow("X: " + var2, 0.0F, 0.0F, this.coordinatesColor2.getColorValue());
                  if (!(Boolean)this.hideYCoordinate.getValue()) {
                     this.minecraft.fontRendererObj.drawStringWithShadow("Y: " + var3, 0.0F, 12.0F, this.coordinatesColor2.getColorValue());
                  }

                  this.minecraft
                     .fontRendererObj
                     .drawStringWithShadow("Z: " + var4, 0.0F, (Boolean)this.hideYCoordinate.getValue() ? 12.0F : 24.0F, this.coordinatesColor2.getColorValue());
               } else {
                  var5 = this.minecraft.fontRendererObj.drawStringWithShadow("", 0.0F, 0.0F, this.coordinatesColor2.getColorValue());
               }

               if ((Boolean)this.direction.getValue()) {
                  String[] var15 = new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
                  double var8 = (double)MathHelper.wrapAngleTo180_float(this.minecraft.thePlayer.rotationYaw) + 180.0;
                  var8 += 22.5;
                  var8 %= 360.0;
                  var8 /= 45.0;
                  String var10 = var15[MathHelper.floor_double(var8)];
                  this.minecraft.fontRendererObj.drawStringWithShadow(var10, (float)var5, var6 - 4.0F, this.customLine.getColorValue());
                  var5 += this.minecraft.fontRendererObj.getStringWidth(var10);
               }

               this.setDimensions(
                  (float)var5,
                  Math.max(
                     var6 + (!this.mode2.getValue().equals("Horizontal") && (Boolean)this.showCoordinates.getValue() ? 18.0F : 0.0F),
                     (float)this.minecraft.fontRendererObj.FONT_HEIGHT
                  )
               );
            } else {
               String[] var14 = ((String)this.customLine2.getValue()).split("%NL%");
               float var6x = -1.0F;
               float var16 = (float)(var14.length * this.minecraft.fontRendererObj.FONT_HEIGHT);
               int var17 = 0;

               for (String s : var14) {
                  String var12 = this.method_259(s);
                  float var13x = (float)this.minecraft
                     .fontRendererObj
                     .drawStringWithShadow(
                        var12, 0.0F, (float)((this.minecraft.fontRendererObj.FONT_HEIGHT + 1) * var17), this.coordinatesColor2.getColorValue()
                     );
                  if (var13x > var6x) {
                     var6x = var13x;
                  }

                  this.setDimensions((float)((int)var6x), Math.max(var16, (float)this.minecraft.fontRendererObj.FONT_HEIGHT));
                  var17++;
               }
            }
         }

         GL11.glPopMatrix();
      }
   }

   private String method_259(String var1) {
      String[] var2 = new String[]{"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
      double var3 = (double)MathHelper.wrapAngleTo180_float(this.minecraft.thePlayer.rotationYaw) + 180.0;
      var3 += 22.5;
      var3 %= 360.0;
      var3 /= 45.0;
      String var5 = var2[MathHelper.floor_double(var3)];
      int var6 = MathHelper.floor_double(this.minecraft.thePlayer.posX);
      int var7 = (int)this.minecraft.thePlayer.boundingBox.minY;
      int var8 = MathHelper.floor_double(this.minecraft.thePlayer.posZ);
      if (!this.minecraft.isJava64bit() && this.minecraft.theWorld != null) {
         var1 = var1.replaceAll("%IP%", this.minecraft.currentServerData.serverIP);
      } else {
         var1 = var1.replaceAll("%IP%", "?");
      }

      return var1.replaceAll("%FPS%", Minecraft.debugFPS + "")
         .replaceAll("%DIR%", var5)
         .replaceAll("%CPS%", this.list.size() + "")
         .replaceAll("%COORDS%", String.format("%1$d, %2$d, %3$d", var6, var7, var8))
         .replaceAll("%X%", var6 + "")
         .replaceAll("%Y%", var7 + "")
         .replaceAll("%Z%", var8 + "")
         .replaceAll("%TOGGLESPRINT%", MinecraftMovementInputHelper.toggleSprintString);
   }

   private void removeClicks(Object event) {
      TickEvent var1x = (TickEvent)event;
      if (((String)this.customLine2.getValue()).contains("%CPS%")) {
         this.list.removeIf(var0 -> var0 < System.currentTimeMillis() - 1000L);
      }
   }

   private void registerClicks(Object event) {
      ClickEvent var1x = (ClickEvent)event;
      if (var1x.getMouseButton() == 0 && ((String)this.customLine2.getValue()).contains("%CPS%")) {
         this.list.add(System.currentTimeMillis());
      }
   }
}
