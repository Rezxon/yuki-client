package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.fading.MinMaxFade;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class AccountList extends AbstractElement {
   private ResourceLocation resourceLocation;
   private String string;
   private final ColorFade colorFade;
   private final ColorFade colorFade2;
   private final ColorFade colorFade3;
   private final MinMaxFade minMaxFade;
   private float field_932;
   private boolean field_933;
   private final MainMenuBase mainMenuBase;
   private final ScrollableElement scrollableElement;
   private float field_936;

   public AccountList(MainMenuBase lIIIlIlIIllIIlllIIIlIIllI2, String string, ResourceLocation resourceLocation) {
      this.mainMenuBase = lIIIlIlIIllIIlllIIIlIIllI2;
      this.resourceLocation = resourceLocation;
      this.string = string;
      this.scrollableElement = new ScrollableElement(this);
      this.colorFade = new ColorFade(1342177279, -1353670564);
      this.colorFade2 = new ColorFade(444958085, 1063565678);
      this.colorFade3 = new ColorFade(444958085, 1062577506);
      this.minMaxFade = new MinMaxFade(300L);
   }

   public void method_655() {
      this.setElementSize(this.x, this.y, this.width, this.height);
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      if (this.field_932 == 0.0F) {
         this.field_932 = height;
      }

      this.field_936 = (float)Math.min(this.mainMenuBase.getAccounts().size() * 16 + 12, 120);
      this.scrollableElement.setElementSize(x + width - (float)5, y + this.field_932 + (float)6, (float)4, this.field_936 - (float)7);
      this.scrollableElement.setScrollAmount((float)(this.mainMenuBase.getAccounts().size() * 16 + 4));
   }

   @Override
   public void handleElementMouse() {
      this.scrollableElement.handleElementMouse();
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      boolean var4 = bl && this.isMouseInside(f, f2);
      RenderUtil.method_497(
         this.x,
         this.y,
         this.x + this.width,
         this.y + this.field_932,
         this.colorFade.get(var4).getRGB(),
         this.colorFade2.get(var4).getRGB(),
         this.colorFade3.get(var4).getRGB()
      );
      float var5 = (float)6;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.drawIcon(this.resourceLocation, var5, this.x + (float)4, this.y + this.field_932 / 2.0F - var5);
      float var10002 = this.x + (float)22;
      float var10003 = this.y + 1.56F * 2.8846154F;
      CheatBreaker.getInstance().robotoRegular13px.drawString(this.string, var10002, var10003, -1342177281);
      float var6 = this.minMaxFade.inOutFade(this.isMouseInside(f, f2) && bl);
      if (this.minMaxFade.method_237()) {
         this.setElementSize(this.x, this.y, this.width, this.field_932 + this.field_936 * var6);
         this.field_933 = true;
      } else if (!this.minMaxFade.method_237() && !this.isMouseInside(f, f2)) {
         this.field_933 = false;
      }

      if (this.field_933) {
         float var7 = 0.6122449F * 0.81666666F;
         float var8 = this.y + (float)5 + this.field_932;
         float var9 = this.y + this.height + var7;
         if (var9 > var8) {
            Gui.drawBoxWithOutLine(this.x + 1.0F, var8, this.x + this.width - 1.0F, var9, var7, 1342177279, 444958085);
         }

         GL11.glPushMatrix();
         GL11.glEnable(3089);
         RenderUtil.method_499(
            (int)this.x,
            (int)(this.y + this.field_932),
            (int)(this.x + this.width),
            (int)(this.y + this.field_932 + (float)7 + (this.height - this.field_932 - (float)6) * var6),
            (float)((int)((float)this.mainMenuBase.getResolution().getScaleFactor() * this.mainMenuBase.getScaleFactor())),
            (int)this.mainMenuBase.getScaledWidth()
         );
         this.scrollableElement.method_626(f, f2, bl);
         int var10 = 1;

         for (Account var12 : this.mainMenuBase.getAccounts()) {
            float var13 = this.x;
            float var14 = this.x + this.width;
            float var15 = this.y + this.field_932 + (float)(var10 * 16) - (float)8;
            float var16 = var15 + (float)16;
            boolean var17 = f > var13
               && f < var14
               && f2 - this.scrollableElement.getTranslateY() > var15
               && f2 - this.scrollableElement.getTranslateY() < var16
               && bl
               && !this.scrollableElement.isMouseInside(f, f2)
               && !this.scrollableElement.isDragClick();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var17 ? 1.0F : 0.8148148F * 0.8590909F);
            RenderUtil.drawIcon(var12.getHeadLocation(), var5, this.x + (float)4, var15 + (float)8 - var5);
            CheatBreaker.getInstance().robotoRegular13px.drawString(var12.getDisplayName(), this.x + (float)22, var15 + (float)4, var17 ? -1 : -1342177281);
            var10++;
         }

         this.scrollableElement.handleElementDraw(f, f2, bl);
         GL11.glDisable(3089);
         GL11.glPopMatrix();
      }
   }

   public float method_654(float f) {
      return (float)22 + f + (float)10;
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         if (this.minMaxFade.method_243()) {
            this.scrollableElement.handleElementMouseClicked(f, f2, n, bl);
            int var5 = 1;

            for (Account var7 : this.mainMenuBase.getAccounts()) {
               float var8 = this.x;
               float var9 = this.x + this.width;
               float var10 = this.y + this.field_932 + (float)(var5 * 16) - (float)8;
               float var11 = var10 + (float)16;
               boolean var12 = f > var8
                  && f < var9
                  && f2 - this.scrollableElement.getTranslateY() > var10
                  && f2 - this.scrollableElement.getTranslateY() < var11
                  && bl
                  && !this.scrollableElement.isMouseInside(f, f2)
                  && !this.scrollableElement.isDragClick();
               if (var12) {
                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  this.mainMenuBase.login(var7.getDisplayName());
               }

               var5++;
            }
         }

         return false;
      }
   }

   public void method_656(ResourceLocation resourceLocation) {
      this.resourceLocation = resourceLocation;
   }

   public void method_657(String string) {
      this.string = string;
   }
}
