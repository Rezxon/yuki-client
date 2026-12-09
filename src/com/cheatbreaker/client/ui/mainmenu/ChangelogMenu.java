package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.element.ArrowButtonElement;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ChangelogMenu extends MainMenuBase {
   private ResourceLocation resourceLocation = new ResourceLocation("client/icons/left.png");
   private ResourceLocation resourceLocation2 = new ResourceLocation("client/icons/right.png");
   private final GradientTextButton bACK;
   private int field_725 = 0;
   private final ScrollableElement scrollableElement;
   private final List list = ImmutableList.of(
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement(),
      new ArrowButtonElement()
   );

   public ChangelogMenu() {
      this.bACK = new GradientTextButton("BACK");
      this.scrollableElement = new ScrollableElement(null);
   }

   @Override
   public void s_() {
      super.s_();
      float var1 = Math.min((float)240, this.getScaledHeight() - (float)10);
      float var2 = this.getScaledHeight() / 2.0F - var1 / 2.0F;
      float var3 = this.getScaledHeight() / 2.0F + var1 / 2.0F;
      float var4 = (float)40;
      float var5 = this.getScaledWidth() - (float)40;
      this.scrollableElement.setElementSize(var3 - (float)8, var4 + (float)18, (float)4, var5 - var4 - (float)28);
      int var6 = 0;
      float var7 = (float)22;

      for (ArrowButtonElement var9 : (Iterable<ArrowButtonElement>)(Iterable)this.list) {
         var9.setElementSize(var2 + (float)8, var4 + (float)20 + (float)var6 * (var7 + 1.0F), var1 - (float)16, var7);
         var6++;
      }

      this.scrollableElement.setScrollAmount((float)this.list.size() * (var7 + 1.0F) + 2.0F);
   }

   @Override
   public void a_() {
      super.a_();
      this.scrollableElement.handleElementMouse();
   }

   @Override
   public void drawMenu(float var1, float var2) {
      super.drawMenu(var1, var2);
      float var3 = Math.min((float)240, this.getScaledHeight() - (float)10);
      float var4 = this.getScaledHeight() / 2.0F - var3 / 2.0F;
      float var5 = this.getScaledHeight() / 2.0F + var3 / 2.0F;
      float var6 = (float)40;
      float var7 = this.getScaledWidth() - (float)40;
      Gui.drawRect(var4, var6, var5, var7, 788529152);
      Gui.drawRect(var4 + (float)8, var6 + (float)16, var5 - (float)8, var6 + 0.15789473F * 104.50001F, 452984831);
      CheatBreaker.getInstance().playRegular14px.drawString("CHANGELOG", var4 + (float)8, var6 + (float)5, -1);
      this.bACK.setElementSize(this.getScaledHeight() / 2.0F - (float)30, this.getScaledWidth() - (float)35, (float)60, (float)12);
      this.bACK.drawElement(var1, var2, true);
      this.scrollableElement.method_626(var1, var2, true);
      GL11.glPushMatrix();
      GL11.glEnable(3089);
      OverlayGui var8 = OverlayGui.getInstance();
      RenderUtil.method_499(
         (int)var4,
         (int)var6 + 18,
         (int)var5,
         (int)var7 - 8,
         (float)((int)((float)var8.getResolution().getScaleFactor() * var8.getScaleFactor())),
         (int)var8.getScaledWidth()
      );

      for (ArrowButtonElement var10 : (Iterable<ArrowButtonElement>)(Iterable)this.list) {
         var10.drawElement(var1, var2 - this.scrollableElement.getTranslateY(), !this.scrollableElement.isDragClick());
      }

      GL11.glDisable(3089);
      GL11.glPopMatrix();
      this.scrollableElement.drawElement(var1, var2, true);
   }

   @Override
   public void onMouseClicked(float var1, float var2, int var3) {
      super.onMouseClicked(var1, var2, var3);
      if (this.bACK.isMouseInside(var1, var2)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new MainMenu());
      } else if (this.scrollableElement.isMouseInside(var1, var2)) {
         this.scrollableElement.handleElementMouseClicked(var1, var2, var3, true);
      } else {
         float var4 = Math.min((float)240, this.getScaledHeight() - (float)10);
         float var5 = this.getScaledHeight() / 2.0F - var4 / 2.0F;
         float var6 = this.getScaledHeight() / 2.0F + var4 / 2.0F;
         float var7 = (float)40;
         float var8 = this.getScaledWidth() - (float)40;
         if (var1 > var5 && var1 < var6 && var2 > var7 && var2 < var8) {
            for (ArrowButtonElement var10 : (Iterable<ArrowButtonElement>)(Iterable)this.list) {
               var10.handleElementMouseClicked(
                  var1,
                  var2 - this.scrollableElement.getTranslateY(),
                  var3,
                  var10.isMouseInside(var1, var2 - this.scrollableElement.getTranslateY()) && !this.scrollableElement.isDragClick()
               );
            }
         }
      }
   }
}
