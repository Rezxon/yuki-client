package net.minecraft.block;

import net.minecraft.block.material.Material;

public abstract class BlockDirectional extends Block {
   public BlockDirectional(Material par1) {
      super(par1);
   }

   public static int getDirection(int var0) {
      return var0 & 3;
   }
}
