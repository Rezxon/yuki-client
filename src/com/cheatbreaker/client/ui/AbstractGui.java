package com.cheatbreaker.client.ui;

import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;

public abstract class AbstractGui extends GuiScreen {
   private float scaledHeight;
   private float scaledWidth;
   public List<AbstractElement> elements2;
   public List<AbstractElement> elements;
   private ScaledResolution resolution;
   public int elementListSize = 0;

   @Override
   public void setWorldAndResolution(Minecraft mc, int displayWidth, int displayHeight) {
      this.mc = mc;
      this.fontRendererObj = mc.fontRendererObj;
      this.width = displayWidth;
      this.height = displayHeight;
      this.buttonList.clear();
      this.resolution = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      float var4 = this.getScaleFactor();
      this.scaledHeight = (float)displayWidth / var4;
      this.scaledWidth = (float)displayHeight / var4;
      this.s_();
   }

   public void setElementsAndUpdateSize(AbstractElement... elements) {
      this.elements2 = new ArrayList<>();
      this.elements2.addAll(Arrays.asList(elements));
      this.elementListSize = this.elements2.size();
   }

   public void addElements(AbstractElement... elements) {
      this.elements2.addAll(Arrays.asList(elements));
      this.s_();
   }

   public void removeElements(AbstractElement... elements) {
      this.elements2.removeAll(Arrays.asList(elements));
      this.s_();
   }

   public void setElements(AbstractElement... elements) {
      this.elements = new ArrayList<>();
      this.elements.addAll(Arrays.asList(elements));
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      float var4 = this.getScaleFactor();
      GL11.glPushMatrix();
      GL11.glScalef(var4, var4, var4);
      this.drawMenu((float)mouseX / var4, (float)mouseY / var4);
      GL11.glPopMatrix();
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      float var4 = this.getScaleFactor();
      this.onMouseClicked((float)var1 / var4, (float)var2 / var4, var3);
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3) {
      float var4 = this.getScaleFactor();
      this.onMouseReleased((float)var1 / var4, (float)var2 / var4, var3);
   }

   public abstract void drawMenu(float mouseX, float mouseY);

   public abstract void onMouseClicked(float var1, float var2, int var3);

   public abstract void onMouseReleased(float var1, float var2, int var3);

   public float getScaleFactor() {
      float var1;
      switch (this.resolution.getScaleFactor()) {
         case 1:
            var1 = 0.5F;
            break;
         case 2:
            var1 = 1.0F;
            break;
         case 3:
            var1 = 1.5F;
            break;
         case 4:
            var1 = 2.0F;
            break;
         default:
            var1 = 1.0F;
      }

      return 1.0F / var1;
   }

   public float getScaledHeight() {
      return this.scaledHeight;
   }

   public float getScaledWidth() {
      return this.scaledWidth;
   }

   public void method_426() {
      this.elements2.forEach(AbstractElement::handleElementClose);
   }

   public void method_429() {
      this.elements2.forEach(AbstractElement::handleElementUpdate);
   }

   public void handleKeyTyped(char c, int n) {
      for (AbstractElement var4 : this.elements2) {
         var4.handleElementKeyTyped(c, n);
      }
   }

   public void method_427() {
      this.elements2.forEach(AbstractElement::handleElementMouse);
   }

   public void drawElements(float f, float f2, AbstractElement... elements) {
      List var4 = Arrays.asList(elements);

      for (AbstractElement var6 : this.elements2) {
         if (!var4.contains(var6)) {
            var6.drawElement(f, f2, this.isMouseHovered(var6, f, f2));
         }
      }
   }

   public void handleMouseReleased(float f, float f2, int n) {
      for (AbstractElement var5 : this.elements2) {
         if (var5.isMouseInside(f, f2) && var5.handleElementMouseRelease(f, f2, n, this.isMouseHovered(var5, f, f2))) {
            break;
         }
      }
   }

   public void onMouseClicked(float n, float n2, int n3, AbstractElement... array) {
      List var5 = Arrays.asList(array);
      AbstractElement var6 = null;
      boolean var7 = false;

      for (AbstractElement var9 : this.elements2) {
         if (!var5.contains(var9) && var9.isMouseInside(n, n2)) {
            if (!this.elements.contains(var9)) {
               var6 = var9;
            }

            if (var9.handleElementMouseClicked(n, n2, n3, this.isMouseHovered(var9, n, n2, array))) {
               var7 = true;
               break;
            }
         }
      }

      if (!var7) {
         if (var6 != null) {
            this.elements2.add(this.elements2.remove(this.elements2.indexOf(var6)));
         }

         for (AbstractElement var11 : this.elements2) {
            if (var11.handleMouseClickedInternal(n, n2, n3)) {
               break;
            }
         }
      }
   }

   public boolean isMouseHovered(AbstractElement element, float f, float f2, AbstractElement... elements) {
      List var5 = Arrays.asList(elements);
      boolean var6 = true;

      for (int var7 = this.elements2.size() - 1; var7 >= 0; var7--) {
         AbstractElement var8 = this.elements2.get(var7);
         if (var8 == element) {
            break;
         }

         if (!var5.contains(var8) && var8.isMouseInside(f, f2)) {
            var6 = false;
            break;
         }
      }

      return var6;
   }

   public List<AbstractElement> getElements() {
      return this.elements2;
   }

   public ScaledResolution getResolution() {
      return this.resolution;
   }

   public void setResolution(ScaledResolution var1) {
      this.resolution = var1;
   }
}
