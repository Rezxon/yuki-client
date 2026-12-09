package net.minecraft.entity.ai.attributes;

public class RangedAttribute extends BaseAttribute {
   private final double minimumValue;
   private final double maximumValue;
   private String description;

   public RangedAttribute(String par1, double par2, double par3, double par4) {
      super(par1, par2);
      this.minimumValue = par3;
      this.maximumValue = par4;
      if (par3 > par4) {
         throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
      } else if (par2 < par3) {
         throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
      } else if (par2 > par4) {
         throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
      }
   }

   public RangedAttribute setDescription(String par1) {
      this.description = par1;
      return this;
   }

   public String getDescription() {
      return this.description;
   }

   @Override
   public double clampValue(double par1) {
      if (par1 < this.minimumValue) {
         par1 = this.minimumValue;
      }

      if (par1 > this.maximumValue) {
         par1 = this.maximumValue;
      }

      return par1;
   }
}
