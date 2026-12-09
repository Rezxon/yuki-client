package net.minecraft.entity.ai.attributes;

public abstract class BaseAttribute implements IAttribute {
   private final String unlocalizedName;
   private final double defaultValue;
   private boolean shouldWatch;

   public BaseAttribute(String par1, double par2) {
      this.unlocalizedName = par1;
      this.defaultValue = par2;
      if (par1 == null) {
         throw new IllegalArgumentException("Name cannot be null!");
      }
   }

   @Override
   public String getAttributeUnlocalizedName() {
      return this.unlocalizedName;
   }

   @Override
   public double getDefaultValue() {
      return this.defaultValue;
   }

   @Override
   public boolean getShouldWatch() {
      return this.shouldWatch;
   }

   public BaseAttribute setShouldWatch(boolean par1) {
      this.shouldWatch = par1;
      return this;
   }

   @Override
   public int hashCode() {
      return this.unlocalizedName.hashCode();
   }
}
