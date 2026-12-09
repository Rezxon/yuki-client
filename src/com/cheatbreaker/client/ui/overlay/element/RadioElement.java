package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.MinMaxFade;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.dash.DashUtil;
import com.cheatbreaker.client.util.dash.Station;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RadioElement extends DraggableElement {
   private final ResourceLocation dashIcon = new ResourceLocation("client/dash-logo-54.png");
   private final ResourceLocation playIcon = new ResourceLocation("client/icons/play-24.png");
   private final List<RadioStationElement> radioStationElements;
   private final MinMaxFade fade = new MinMaxFade(300L);
   private float newHeight;
   private boolean hovered;
   private final HorizontalSliderElement slider = new HorizontalSliderElement(CheatBreaker.getInstance().getGlobalSettings().radioVolume);
   private final ScrollableElement scrollableContainer = new ScrollableElement(this);
   private final InputFieldElement filter = new InputFieldElement(this.client.playRegular16px, "Filter", -11842741, -11842741);
   private final FlatButtonElement pin = new FlatButtonElement((Boolean)this.client.getGlobalSettings().pinRadio.getValue() ? "Unpin" : "Pin");

   public RadioElement() {
      this.radioStationElements = new ArrayList<>();

      for (Station var2 : CheatBreaker.getInstance().getRadioManager().getStations()) {
         this.radioStationElements.add(new RadioStationElement(this, var2));
      }
   }

   public void updateElementSize() {
      this.setElementSize(this.x, this.y, this.width, this.height);
   }

   private boolean isFilterMatch(RadioStationElement radioStationElement) {
      return this.filter.getText().equals("")
         || radioStationElement.getStation().getName().toLowerCase().startsWith(this.filter.getText().toLowerCase())
         || radioStationElement.getStation().getGenre().toLowerCase().startsWith(this.filter.getText().toLowerCase());
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      if (this.newHeight == 0.0F) {
         this.newHeight = height;
      }

      this.radioStationElements.sort(RadioElement::method_548);
      this.slider.setElementSize(x, y + this.newHeight, width, (float)8);
      this.filter.setElementSize(x, y + this.newHeight + (float)8, width - (float)30, (float)13);
      this.pin.setElementSize(x + width - (float)30, y + this.newHeight + (float)8, (float)30, (float)13);
      this.scrollableContainer.setElementSize(x + width - (float)5, y + this.newHeight + (float)21, (float)5, (float)99);
      int var5 = 0;
      int var6 = 20;

      for (RadioStationElement var8 : this.radioStationElements) {
         if (this.isFilterMatch(var8)) {
            float var9 = y + (float)21 + this.newHeight + (float)var5;
            var8.setElementSize(x, var9, width - (float)5, (float)20);
            var5 += 20;
         }
      }

      this.scrollableContainer.setScrollAmount((float)var5);
   }

   public boolean method_547(float f, float f2) {
      return f > this.x && f < this.x + this.width && f2 > this.y && f2 < this.y + this.newHeight;
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      this.drag(f, f2);
      Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.newHeight, -14540254);
      Gui.drawRect(this.x, this.y, this.x + this.newHeight, this.y + this.newHeight, -1);
      Station var4 = CheatBreaker.getInstance().getRadioManager().getCurrentStation();
      if (var4 != null) {
         if (var4.currentResource == null && !var4.getCoverURL().equals("")) {
            if (var4.previousResource != null) {
               this.mc.getTextureManager().deleteTexture(var4.previousResource);
               var4.previousResource = null;
            }

            var4.currentResource = new ResourceLocation("client/songs/" + var4.getTitle());
            ThreadDownloadImageData var6 = new ThreadDownloadImageData(null, var4.getCoverURL(), this.dashIcon, null);
            Minecraft.getMinecraft().renderEngine.loadTexture(var4.currentResource, var6);
         }

         ResourceLocation var5 = var4.currentResource == null ? this.dashIcon : var4.currentResource;
         RenderUtil.drawIcon(var5, this.newHeight / 2.0F, this.x, this.y);
         float var10 = this.x + (float)50;
         if (this.mc.currentScreen != OverlayGui.getInstance()) {
            var10 = this.x + (float)34;
         } else {
            boolean var7 = this.isMouseInside(f, f2) && f > this.x + (float)34 && f < this.x + (float)44 && f2 < this.y + this.newHeight;
            if (!DashUtil.isPlayerNotNull()) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, var7 ? 1.0F : 0.29885057F * 2.6769233F);
               RenderUtil.drawIcon(this.playIcon, (float)6, this.x + (float)34, this.y + 6.9339623F * 1.0816326F);
            } else {
               Gui.drawRect(this.x + (float)36, this.y + (float)9, this.x + (float)38, this.y + this.newHeight - (float)11, var7 ? -1 : -1342177281);
               Gui.drawRect(this.x + (float)40, this.y + (float)9, this.x + (float)42, this.y + this.newHeight - (float)11, var7 ? -1 : -1342177281);
            }
         }

         String var12 = var4.getTitle();
         if ((float)CheatBreaker.getInstance().playRegular14px.getStringWidth(var12) > this.width - (float)52) {
            float var10003 = this.y + (float)4;
            CheatBreaker.getInstance().playRegular12px.drawString(var12, var10, var10003, -1);
         } else {
            float var14 = this.y + (float)4;
            CheatBreaker.getInstance().playRegular14px.drawString(var12, var10, var14, -1);
         }

         CheatBreaker.getInstance().playRegular12px.drawString(var4.getArtist(), var10, this.y + (float)14, -1342177281);
      }

      float var9 = this.fade.inOutFade(this.isMouseInside(f, f2) && bl);
      if (this.fade.method_237()) {
         this.setElementSize(this.x, this.y, this.width, this.newHeight + (float)120 * var9);
         this.hovered = true;
      } else if (!this.fade.method_237() && !this.isMouseInside(f, f2)) {
         this.hovered = false;
      }

      if (this.hovered) {
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         OverlayGui var11 = OverlayGui.getInstance();
         RenderUtil.method_499(
            (int)this.x,
            (int)(this.y + this.newHeight),
            (int)(this.x + this.width),
            (int)(this.y + this.newHeight + (this.height - this.newHeight) * var9),
            (float)((int)((float)var11.getResolution().getScaleFactor() * var11.getScaleFactor())),
            (int)var11.getScaledWidth()
         );
         Gui.drawRect(this.x, this.y + this.newHeight, this.x + this.width, this.y + this.height, -14540254);
         this.scrollableContainer.method_626(f, f2, bl);

         for (RadioStationElement var8 : this.radioStationElements) {
            if (this.isFilterMatch(var8)) {
               var8.handleElementDraw(
                  f,
                  f2 - this.scrollableContainer.getTranslateY(),
                  bl && !this.scrollableContainer.isDragClick() && !this.scrollableContainer.isMouseInside(f, f2)
               );
            }
         }

         this.scrollableContainer.handleElementDraw(f, f2, bl);
         this.slider.drawElement(f, f2, bl);
         this.filter.handleElementDraw(f, f2, bl);
         this.pin.handleElementDraw(f, f2, bl);
         GL11.glDisable(3089);
         GL11.glPopMatrix();
      }
   }

   @Override
   public void handleElementMouse() {
      this.scrollableContainer.handleElementMouse();
   }

   @Override
   public void handleElementUpdate() {
      this.filter.handleElementUpdate();
      this.pin.handleElementUpdate();
   }

   @Override
   public void handleElementClose() {
      this.filter.handleElementClose();
      this.pin.handleElementClose();
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      this.filter.handleElementKeyTyped(c, n);
      this.pin.handleElementKeyTyped(c, n);
      this.scrollableContainer.handleElementKeyTyped(c, n);
      if (this.filter.method_118()) {
         this.updateElementSize();
      }
   }

   @Override
   public boolean handleMouseClickedInternal(float f, float f2, int n) {
      if (!this.filter.isMouseInside(f, f2) && this.filter.method_118()) {
         this.filter.method_108(false);
      }

      return false;
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      this.filter.handleElementMouseClicked(f, f2, n, bl);
      if (this.filter.method_118() && n == 1 && this.filter.getText().equals("")) {
         this.updateElementSize();
      }

      if (!bl) {
         return false;
      } else {
         boolean var5 = this.isMouseInside(f, f2) && f > this.x + (float)34 && f < this.x + (float)44 && f2 < this.y + this.newHeight;
         if (var5) {
            if (!DashUtil.isPlayerNotNull()) {
               CheatBreaker.getInstance().getRadioManager().getCurrentStation().endStream();
            } else {
               DashUtil.end();
            }
         }

         float var6 = this.fade.inOutFade(this.isMouseInside(f, f2) && bl);
         if (this.fade.method_243()) {
            this.slider.handleElementMouseClicked(f, f2, n, bl);
            this.scrollableContainer.handleElementMouseClicked(f, f2, n, bl);
            this.filter.handleElementMouseClicked(f, f2, n, bl);
            this.pin.handleElementMouseClicked(f, f2, n, bl);
            boolean var7 = f > (float)((int)this.x)
               && f < (float)((int)(this.x + this.width))
               && f2 > (float)((int)(this.y + this.newHeight + (float)21))
               && f2 < (float)((int)(this.y + this.newHeight + (float)21 + (this.height - this.newHeight - (float)21) * var6));
            if (var7) {
               for (RadioStationElement var9 : this.radioStationElements) {
                  if (this.isFilterMatch(var9) && var9.handleElementMouseClicked(f, f2 - this.scrollableContainer.getTranslateY(), n, bl)) {
                     break;
                  }
               }
            }

            if (this.pin.isMouseInside(f, f2)) {
               this.client.getGlobalSettings().pinRadio.setValue(!(Boolean)this.client.getGlobalSettings().pinRadio.getValue());
               this.pin.method_255((Boolean)this.client.getGlobalSettings().pinRadio.getValue() ? "Unpin" : "Pin");
            }
         }

         if (this.isMouseInside(f, f2)
            && f2 < this.y + this.newHeight
            && !var5
            && !this.slider.isMouseInside(f, f2)
            && !this.scrollableContainer.isMouseInside(f, f2)) {
            this.updateDraggingPosition(f, f2);
         }

         return super.handleElementMouseClicked(f, f2, n, bl);
      }
   }

   private static int method_548(RadioStationElement var0, RadioStationElement var1) {
      if (var0.getStation().isFavourite() && !var1.getStation().isFavourite()) {
         return -1;
      } else {
         return !var0.getStation().isFavourite() && var1.getStation().isFavourite() ? 1 : 0;
      }
   }
}
