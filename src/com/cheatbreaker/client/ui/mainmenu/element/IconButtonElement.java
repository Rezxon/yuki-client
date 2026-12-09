package com.cheatbreaker.client.ui.mainmenu.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class IconButtonElement extends AbstractElement {
   private ResourceLocation resourceLocation;
   private String string;
   private boolean field_751;
   private final ColorFade colorFade;
   private final ColorFade colorFade2;
   private final ColorFade colorFade3;
   private float field_755 = (float)4;

   public IconButtonElement(ResourceLocation resourceLocation) {
      this.resourceLocation = resourceLocation;
      this.field_755 = (float)4;
      this.colorFade = new ColorFade(1342177279, -1353670564);
      this.colorFade2 = new ColorFade(444958085, 1063565678);
      this.colorFade3 = new ColorFade(444958085, 1062577506);
   }

   public IconButtonElement(float f, ResourceLocation resourceLocation) {
      this.resourceLocation = resourceLocation;
      this.field_755 = f;
      this.colorFade = new ColorFade(1342177279, -1353670564);
      this.colorFade2 = new ColorFade(444958085, 1063565678);
      this.colorFade3 = new ColorFade(444958085, 1062577506);
   }

   public IconButtonElement(String string) {
      this.string = string;
      this.field_751 = true;
      this.colorFade = new ColorFade(1342177279, -1353670564);
      this.colorFade2 = new ColorFade(444958085, 1063565678);
      this.colorFade3 = new ColorFade(444958085, 1062577506);
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      boolean var4 = bl && this.isMouseInside(f, f2);
      RenderUtil.method_497(
         this.x,
         this.y,
         this.x + this.width,
         this.y + this.height,
         this.colorFade.get(var4).getRGB(),
         this.colorFade2.get(var4).getRGB(),
         this.colorFade3.get(var4).getRGB()
      );
      if (this.field_751) {
         float var10002 = this.x + this.width / 2.0F;
         float var10003 = this.y + 2.0F;
         CheatBreaker.getInstance().robotoRegular13px.drawCenteredString(this.string, var10002, var10003, -1);
      } else {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.4444444F * 0.5538462F);
         RenderUtil.drawIcon(this.resourceLocation, this.field_755, this.x + this.width / 2.0F - this.field_755, this.y + this.height / 2.0F - this.field_755);
      }
   }

   public float method_441() {
      return (float)(22 + CheatBreaker.getInstance().robotoRegular13px.getStringWidth(this.string) + 6);
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      return !bl ? false : false;
   }

   public void method_442(ResourceLocation resourceLocation) {
      this.resourceLocation = resourceLocation;
   }

   public void method_443(String string) {
      this.string = string;
   }
}
