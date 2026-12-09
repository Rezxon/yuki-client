package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ColorPickerElement extends AbstractModulesGuiElement {
   private Setting setting;
   private List<ColorPickerColorElement> colors;
   private boolean field_516 = false;
   private boolean field_517 = false;
   private boolean field_518 = false;
   private boolean field_519 = false;
   private ColorPickerColorElement colorPickerColorElement;
   private float field_520 = 1.0F;
   private float field_521 = 1.0F;
   private float field_522;
   private float field_523;
   private float field_524;
   private float field_525;
   private float pickerHeight;
   private float pickerWidth;
   private int field_526;
   private int field_527;
   private int field_528;
   private int field_529;
   public final CheatBreaker cb;

   public ColorPickerElement(Setting setting, float f) {
      super(f);
      this.cb = ClientRef.cb;
      this.setting = setting;
      this.colorPickerColorElement = new ColorPickerColorElement(f, (Integer)setting.getValue(), 1.0F);
      this.colors = new ArrayList<>();

      for (int var3 = 0; var3 < 16; var3++) {
         int var4 = Minecraft.getMinecraft().fontRendererObj.colorCode[var3];
         this.colors.add(new ColorPickerColorElement(f, var4, 1.0F));
      }
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      this.height = this.field_516 ? 130 : 18;
      this.field_522 = (float)(this.x + 56);
      this.field_524 = (float)(this.x + 176);
      this.field_523 = (float)(this.width + 25);
      this.field_525 = (float)(this.width + 119);
      this.pickerHeight = this.field_524 - this.field_522;
      this.pickerWidth = this.field_525 - this.field_523;
      this.cb.ubuntuMedium16px.drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 10), (float)(this.width + 4), -1895825408);
      this.colorPickerColorElement.color = this.setting.getColorValue();
      this.colorPickerColorElement.setDimensions(this.x + 160, this.width + 3, 14, 14);
      this.colorPickerColorElement.yOffset = this.yOffset;
      this.colorPickerColorElement.handleDrawElement(mouseX, mouseY, partialTicks);
      Gui.drawRect((float)(this.x + 186), (float)(this.width + 16), (float)(this.x + this.y - 16), (float)(this.width + 17), 2130706432);
      float var4 = (float)(this.x + 188);
      float var5 = (float)(this.width + 4);
      this.cb.playBold18px.drawString("#", var4, var5, -1358954496);
      this.cb.playBold18px.drawString(Integer.toHexString(this.setting.getColorValue()), (float)(this.x + 194), (float)(this.width + 4), -1358954496);
      boolean var6 = (float)mouseX > (float)(this.x + this.y - 40) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 12) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 18 + this.yOffset) * this.scale;
      String var7 = var6 ? "(Favorite)" : "(+)";
      if (this.cb.getGlobalSettings().isFavouriteColor((Integer)this.setting.getValue())) {
         var7 = var6 ? "(Un-favorite)" : "(-)";
      }

      this.cb
         .playBold18px
         .drawString(var7, (float)(this.x + this.y - 16 - this.cb.playBold18px.getStringWidth(var7)), (float)(this.width + 4), var6 ? -822083584 : -1358954496);
      if (this.field_516) {
         if (this.field_517 && !Mouse.isButtonDown(0)) {
            this.field_517 = false;
            this.method_187();
         }

         if (this.field_518 && !Mouse.isButtonDown(0)) {
            this.field_518 = false;
            this.method_187();
         }

         if (this.field_519 && !Mouse.isButtonDown(0)) {
            this.field_519 = false;
            this.method_187();
         }

         Gui.drawRect((float)(this.x + 55), (float)(this.width + 24), (float)(this.x + 177), (float)(this.width + 120), -822083584);
         Tessellator var8 = Tessellator.instance;
         GL11.glDisable(3553);
         var8.startDrawingQuads();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         var8.addVertex((double)this.field_522, (double)this.field_525, 0.0);
         var8.addVertex((double)this.field_524, (double)this.field_525, 0.0);
         var8.addVertex((double)this.field_524, (double)this.field_523, 0.0);
         var8.addVertex((double)this.field_522, (double)this.field_523, 0.0);
         var8.draw();
         int[] var9 = null;

         for (int var10 = 0; (float)var10 < this.pickerHeight; var10++) {
            for (int var11 = 0; (float)var11 < this.pickerWidth; var11++) {
               float var12 = (float)var10 / this.pickerHeight;
               float var13 = 1.0F - (float)var11 / this.pickerWidth;
               int var14 = (int)this.field_521 << 24 | Color.HSBtoRGB(this.field_520, var12, var13);
               boolean var15 = (float)mouseX >= (this.field_522 + (float)var10) * this.scale
                  && (float)mouseX <= (this.field_522 + (float)var10 + 1.0F) * this.scale;
               boolean var16 = (float)mouseY <= (this.field_523 + (float)var11 + 1.0F + (float)this.yOffset) * this.scale
                  && (float)mouseY > (this.field_523 + (float)var11 + (float)this.yOffset) * this.scale;
               boolean var17 = var15 && var16;
               boolean var18 = var10 == 0 && (float)mouseX < this.field_522 * this.scale && var16;
               boolean var19 = var11 == 0 && (float)mouseY < (this.field_523 + (float)this.yOffset) * this.scale && var15;
               boolean var20 = (float)var10 == this.pickerHeight - 1.0F && (float)mouseX > (this.field_522 + this.pickerHeight) * this.scale && var16;
               boolean var21 = (float)var11 == this.pickerWidth - 1.0F
                  && (float)mouseY > (this.field_523 + this.pickerWidth + (float)this.yOffset) * this.scale
                  && var15;
               if (this.field_517 && (var17 || var18 || var19 || var20 || var21)) {
                  this.setting.setValue(var14);
                  this.setting.colorArray = new int[]{var10, var11};
               }

               if (this.setting.colorArray != null) {
                  var9 = this.setting.colorArray;
               } else if (var14 == (Integer)this.setting.getValue()) {
                  var9 = new int[]{var10, var11};
               }

               var8.startDrawingQuads();
               GL11.glColor4f((float)(var14 >> 16 & 0xFF) / 255.0F, (float)(var14 >> 8 & 0xFF) / 255.0F, (float)(var14 & 0xFF) / 255.0F, 1.0F);
               var8.addVertex((double)(this.field_522 + (float)var10), (double)(this.field_523 + (float)var11 + 1.0F), 0.0);
               var8.addVertex((double)(this.field_522 + (float)var10 + 1.0F), (double)(this.field_523 + (float)var11 + 1.0F), 0.0);
               var8.addVertex((double)(this.field_522 + (float)var10 + 1.0F), (double)(this.field_523 + (float)var11), 0.0);
               var8.addVertex((double)(this.field_522 + (float)var10), (double)(this.field_523 + (float)var11), 0.0);
               var8.draw();
            }
         }

         if (var9 != null) {
            GL11.glPushMatrix();
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.75F);
            RenderUtil.method_493((double)(this.field_522 + (float)var9[0] + 1.115F), (double)(this.field_523 + (float)var9[1] + 1.115F), 4.0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderUtil.method_493((double)(this.field_522 + (float)var9[0] + 1.115F), (double)(this.field_523 + (float)var9[1] + 1.115F), 2.7F);
            GL11.glPopMatrix();
         }

         Gui.drawRect(this.field_522 - 51.0F, this.field_523 + 1.0F, this.field_522 - 43.0F, this.field_523 + 9.0F, -16777216);
         Gui.drawRect(this.field_522 - 50.0F, this.field_523 + 2.0F, this.field_522 - 44.0F, this.field_523 + 8.0F, this.setting.rainbow ? -13369549 : -1);
         var4 = this.field_522 - 40.0F;
         this.cb.playRegular14px.drawString("CHROMA", var4, this.field_523, -1358954496);
         this.method_186(mouseX, mouseY);
         this.method_188(mouseX, mouseY);
         this.drawColorList(
            this.cb.getGlobalSettings().list3,
            this.field_526 = (int)(this.field_522 + this.pickerHeight + 64.0F),
            this.field_527 = (int)this.field_523,
            mouseX,
            mouseY,
            (int)partialTicks
         );
         this.drawColorList(
            this.cb.getGlobalSettings().favouriteColors,
            this.field_528 = (int)(this.field_522 + this.pickerHeight + 94.0F),
            this.field_529 = (int)this.field_523,
            mouseX,
            mouseY,
            (int)partialTicks
         );
         this.drawColorList(this.colors, (int)(this.field_522 + this.pickerHeight + 34.0F), (int)this.field_523, mouseX, mouseY, (int)partialTicks);
      }
   }

   private void method_187() {
      if (this.cb.getGlobalSettings().list3.size() >= 16) {
         this.cb.getGlobalSettings().list3.remove(0);
      }

      this.cb.getGlobalSettings().list3.add(new ColorPickerColorElement(this.scale, (Integer)this.setting.getValue(), 1.0F));
      Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
   }

   private void method_188(int var1, int var2) {
      Gui.drawRect(
         this.field_522 + this.pickerHeight + 18.0F,
         this.field_523 - 1.0F,
         this.field_522 + this.pickerHeight + 28.0F,
         this.field_523 + 1.0F + this.pickerWidth,
         -822083584
      );
      this.method_185();

      for (int var3 = 0; (float)var3 < this.pickerWidth; var3++) {
         int var4 = (Integer)this.setting.getValue();
         int var5 = new Color(var4 >> 16 & 0xFF, var4 >> 8 & 0xFF, var4 & 0xFF, Math.round(255.0F - (float)var3 / this.pickerWidth * 255.0F)).getRGB();
         if (this.field_519
            && (float)var2 >= ((float)this.yOffset + this.field_523 + (float)var3) * this.scale
            && (float)var2 <= ((float)this.yOffset + this.field_523 + (float)var3 + 1.0F) * this.scale) {
            this.field_521 = (float)var3 / this.pickerWidth;
            this.setting.setValue(var5);
         }

         Gui.drawRect(
            this.field_522 + this.pickerHeight + 19.0F,
            this.field_523 + (float)var3,
            this.field_522 + this.pickerHeight + 27.0F,
            this.field_523 + (float)var3 + 1.0F,
            var5
         );
      }

      float var6 = -1.0F + this.pickerWidth * this.field_521;
      Gui.drawRect(
         this.field_522 + this.pickerHeight + 18.0F,
         this.field_523 + var6,
         this.field_522 + this.pickerHeight + 28.0F,
         this.field_523 + var6 + 3.0F,
         -822083584
      );
      Gui.drawRect(
         this.field_522 + this.pickerHeight + 18.0F,
         this.field_523 + var6 + 1.0F,
         this.field_522 + this.pickerHeight + 28.0F,
         this.field_523 + var6 + 2.0F,
         -805306369
      );
   }

   private void method_186(int n, int n2) {
      Gui.drawRect(
         this.field_522 + this.pickerHeight + 4.0F,
         this.field_523 - 1.0F,
         this.field_522 + this.pickerHeight + 14.0F,
         this.field_523 + 1.0F + this.pickerWidth,
         -822083584
      );

      for (int var3 = 0; (float)var3 < this.pickerWidth; var3++) {
         if (this.field_518
            && (float)n2 >= ((float)this.yOffset + this.field_523 + (float)var3) * this.scale
            && (float)n2 <= ((float)this.yOffset + this.field_523 + (float)var3 + 1.0F) * this.scale) {
            int var4 = (Integer)this.setting.getValue();
            float[] var5 = Color.RGBtoHSB(var4 >> 16 & 0xFF, var4 >> 8 & 0xFF, var4 & 0xFF, (float[])null);
            this.setting.setValue(Color.HSBtoRGB(this.field_520, var5[1], var5[2]));
            this.field_520 = (float)var3 / this.pickerWidth;
         }

         int var7 = Color.HSBtoRGB((float)var3 / this.pickerWidth, 1.0F, 1.0F);
         Gui.drawRect(
            this.field_522 + this.pickerHeight + 5.0F,
            this.field_523 + (float)var3,
            this.field_522 + this.pickerHeight + 13.0F,
            this.field_523 + (float)var3 + 1.0F,
            var7
         );
      }

      float var6 = -1.0F + this.pickerWidth * this.field_520;
      Gui.drawRect(
         this.field_522 + this.pickerHeight + 4.0F, this.field_523 + var6, this.field_522 + this.pickerHeight + 14.0F, this.field_523 + var6 + 3.0F, -822083584
      );
      Gui.drawRect(
         this.field_522 + this.pickerHeight + 4.0F,
         this.field_523 + var6 + 1.0F,
         this.field_522 + this.pickerHeight + 14.0F,
         this.field_523 + var6 + 2.0F,
         -805306369
      );
   }

   private void method_185() {
      boolean var1 = true;

      for (int var2 = 2; (float)var2 < this.pickerWidth - 4.0F; var2 += 4) {
         if (!var1) {
            Gui.drawRect(
               this.field_522 + this.pickerHeight + 19.0F,
               this.field_523 + (float)var2,
               this.field_522 + this.pickerHeight + 23.0F,
               this.field_523 + (float)var2 + 4.0F,
               -1
            );
            Gui.drawRect(
               this.field_522 + this.pickerHeight + 23.0F,
               this.field_523 + (float)var2 + 4.0F,
               this.field_522 + this.pickerHeight + 27.0F,
               this.field_523 + (float)var2 + 8.0F,
               -1
            );
            Gui.drawRect(
               this.field_522 + this.pickerHeight + 23.0F,
               this.field_523 + (float)var2,
               this.field_522 + this.pickerHeight + 27.0F,
               this.field_523 + (float)var2 + 4.0F,
               -7303024
            );
            Gui.drawRect(
               this.field_522 + this.pickerHeight + 19.0F,
               this.field_523 + (float)var2 + 4.0F,
               this.field_522 + this.pickerHeight + 23.0F,
               this.field_523 + (float)var2 + 8.0F,
               -7303024
            );
         }

         var1 = !var1;
      }
   }

   private void drawColorList(List<ColorPickerColorElement> list, int n, int n2, int n3, int n4, int n5) {
      int var7 = 0;
      int var8 = 0;
      byte var9 = 8;

      for (ColorPickerColorElement var11 : list) {
         var11.scale = this.scale;
         if (var7 == var9) {
            var8++;
            var7 = 0;
         }

         if (list == this.colors) {
            int var14 = var9 * 2 / 8 * 12;
            int var12 = n + var14 - var8 * 12 - 12;
            int var13 = n2 + var7 * var14 - var7 * 12;
            var11.yOffset = this.yOffset;
            var11.setDimensions(var12, var13, 10, 10);
            String var15 = "0123456789abcdefklmnor";
            int var16 = var7 + var8 * var9;
            String var17 = var15.substring(var16, var16 + 1);
            if (var11.isMouseInside(n3, n4)) {
               Gui.drawRect((float)(var12 + 12), (float)(var13 - 1), (float)(var12 + 26), (float)(var13 + 11), -1087492562);
               this.cb.ubuntuMedium16px.drawStringWithShadow("&" + var17, (double)(var12 + 14), (double)var13, -1);
            }
         } else {
            int var18 = n + var8 * 12;
            int var19 = n2 + var7 * 12;
            var11.yOffset = this.yOffset;
            var11.setDimensions(var18, var19, 10, 10);
         }

         var11.handleDrawElement(n3, n4, (float)n5);
         var7++;
      }
   }

   private void method_189(List<ColorPickerColorElement> list, int n, int n2, int n3, int n4) {
      int var6 = 0;
      int var7 = 0;
      byte var8 = 8;

      for (ColorPickerColorElement var10 : list) {
         if (list != this.colors) {
            if (var6 == var8) {
               var7++;
               var6 = 0;
            }

            int var12 = n + var7 * 12;
            int var11 = n2 + var6 * 12;
            var10.yOffset = this.yOffset;
            var10.yOffset = this.yOffset;
            var10.setDimensions(var12, var11, 10, 10);
         }

         if (var10.isMouseInside(n3, n4)) {
            if (list == this.colors) {
               this.setting.setValue(new Color(var10.color).getRGB());
            } else {
               this.setting.setValue(new Color(var10.color, true).getRGB());
            }

            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            float[] var15 = Color.RGBtoHSB(var10.color >> 16 & 0xFF, var10.color >> 8 & 0xFF, var10.color & 0xFF, (float[])null);
            this.field_520 = var15[0];
            int var14 = (int)(var15[1] * this.pickerHeight);
            int var13 = (int)(this.pickerWidth - var15[2] * this.pickerWidth);
            this.setting.colorArray = new int[]{var14, var13};
         }

         var6++;
      }
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      boolean var4 = (float)mouseX > (float)(this.x + this.y - 40) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 12) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 18 + this.yOffset) * this.scale;
      boolean var5 = (float)mouseX > (float)this.x * this.scale
         && (float)mouseX < (float)(this.x + this.y - 40) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 18 + this.yOffset) * this.scale;
      if (var5) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         float[] var6 = Color.RGBtoHSB(
            (Integer)this.setting.getValue() >> 16 & 0xFF, (Integer)this.setting.getValue() >> 8 & 0xFF, (Integer)this.setting.getValue() & 0xFF, (float[])null
         );
         this.field_520 = var6[0];
         int var7 = (int)(var6[1] * this.pickerHeight);
         int var8 = (int)(this.pickerWidth - var6[2] * this.pickerWidth);
         this.setting.colorArray = new int[]{var7, var8};
         this.field_516 = !this.field_516;
      } else if (var4) {
         if (this.cb.getGlobalSettings().isFavouriteColor((Integer)this.setting.getValue())) {
            this.cb.getGlobalSettings().removeFavouriteColor((Integer)this.setting.getValue());
         } else {
            if (this.cb.getGlobalSettings().favouriteColors.size() >= 16) {
               this.cb.getGlobalSettings().favouriteColors.remove(0);
            }

            this.cb.getGlobalSettings().favouriteColors.add(new ColorPickerColorElement(this.scale, (Integer)this.setting.getValue(), 1.0F));
         }

         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
      } else if (this.field_516) {
         this.method_189(this.colors, 0, 0, mouseX, mouseY);
         this.method_189(this.cb.getGlobalSettings().list3, this.field_526, this.field_527, mouseX, mouseY);
         this.method_189(this.cb.getGlobalSettings().favouriteColors, this.field_528, this.field_529, mouseX, mouseY);
         boolean var9 = (float)mouseX > (this.field_522 - 51.0F) * this.scale
            && (float)mouseY > (this.field_523 + 1.0F + (float)this.yOffset) * this.scale
            && (float)mouseX < (this.field_522 - 43.0F) * this.scale
            && (float)mouseY < (this.field_523 + 9.0F + (float)this.yOffset) * this.scale;
         if ((float)mouseX > this.field_522 * this.scale
            && (float)mouseX < (this.field_522 + this.pickerHeight) * this.scale
            && (float)mouseY > (this.field_523 + (float)this.yOffset) * this.scale
            && (float)mouseY < (this.field_523 + this.pickerWidth + (float)this.yOffset) * this.scale) {
            this.field_517 = true;
         }

         if ((float)mouseX > (this.field_522 + this.pickerHeight + 4.0F) * this.scale
            && (float)mouseX < (this.field_522 + this.pickerHeight + 14.0F) * this.scale
            && (float)mouseY > (this.field_523 - 1.0F + (float)this.yOffset) * this.scale
            && (float)mouseY < (this.field_523 + 1.0F + this.pickerWidth + (float)this.yOffset) * this.scale) {
            this.field_518 = true;
         }

         if ((float)mouseX > (this.field_522 + this.pickerHeight + 18.0F) * this.scale
            && (float)mouseX < (this.field_522 + this.pickerHeight + 28.0F) * this.scale
            && (float)mouseY > (this.field_523 - 1.0F + (float)this.yOffset) * this.scale
            && (float)mouseY < (this.field_523 + 1.0F + this.pickerWidth + (float)this.yOffset) * this.scale) {
            this.field_519 = true;
         }

         if (var9) {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            this.setting.rainbow = !this.setting.rainbow;
         }
      }
   }

   public Setting getModSetting() {
      return this.setting;
   }
}
