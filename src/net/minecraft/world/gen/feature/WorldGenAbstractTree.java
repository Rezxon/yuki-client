package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public abstract class WorldGenAbstractTree extends WorldGenerator {
   public WorldGenAbstractTree(boolean par1) {
      super(par1);
   }

   public boolean func_150523_a(Block par1) {
      return par1.getMaterial() == Material.air
         || par1.getMaterial() == Material.leaves
         || par1 == Blocks.grass
         || par1 == Blocks.dirt
         || par1 == Blocks.log
         || par1 == Blocks.log2
         || par1 == Blocks.sapling
         || par1 == Blocks.vine;
   }

   public void func_150524_b(World par1, Random par2, int par3, int par4, int par5) {
   }
}
