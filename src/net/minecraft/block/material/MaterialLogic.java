package net.minecraft.block.material;

public class MaterialLogic extends Material {
   public MaterialLogic(MapColor par1) {
      super(par1);
      this.setAdventureModeExempt();
   }

   @Override
   public boolean isSolid() {
      return false;
   }

   @Override
   public boolean blocksLight() {
      return false;
   }

   @Override
   public boolean blocksMovement() {
      return false;
   }
}
