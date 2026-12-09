package net.minecraft.client.renderer;

import net.minecraft.util.IIcon;

public class IconFlipped implements IIcon {
   private final IIcon baseIcon;
   private final boolean flipU;
   private final boolean flipV;

   public IconFlipped(IIcon par1, boolean par2, boolean par3) {
      this.baseIcon = par1;
      this.flipU = par2;
      this.flipV = par3;
   }

   @Override
   public int getIconWidth() {
      return this.baseIcon.getIconWidth();
   }

   @Override
   public int getIconHeight() {
      return this.baseIcon.getIconHeight();
   }

   @Override
   public float method_313() {
      return this.flipU ? this.baseIcon.method_311() : this.baseIcon.method_313();
   }

   @Override
   public float method_311() {
      return this.flipU ? this.baseIcon.method_313() : this.baseIcon.method_311();
   }

   @Override
   public float getInterpolatedU(double var1) {
      float var3 = this.method_311() - this.method_313();
      return this.method_313() + var3 * ((float)var1 / (float)16);
   }

   @Override
   public float method_310() {
      return this.flipV ? this.baseIcon.method_310() : this.baseIcon.method_310();
   }

   @Override
   public float method_312() {
      return this.flipV ? this.baseIcon.method_310() : this.baseIcon.method_312();
   }

   @Override
   public float getInterpolatedV(double var1) {
      float var3 = this.method_312() - this.method_310();
      return this.method_310() + var3 * ((float)var1 / (float)16);
   }

   @Override
   public String getIconName() {
      return this.baseIcon.getIconName();
   }
}
