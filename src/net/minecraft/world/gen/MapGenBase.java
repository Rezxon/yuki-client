package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

public class MapGenBase {
   public int range = 8;
   public Random rand = new Random();
   public World worldObj;

   public void generate(IChunkProvider var1, World var2, int var3, int var4, Block[] var5) {
      int var6 = this.range;
      this.worldObj = var2;
      this.rand.setSeed(var2.getSeed());
      long var7 = this.rand.nextLong();
      long var9 = this.rand.nextLong();

      for (int var11 = var3 - var6; var11 <= var3 + var6; var11++) {
         for (int var12 = var4 - var6; var12 <= var4 + var6; var12++) {
            long var13 = (long)var11 * var7;
            long var15 = (long)var12 * var9;
            this.rand.setSeed(var13 ^ var15 ^ var2.getSeed());
            this.func_151538_a(var2, var11, var12, var3, var4, var5);
         }
      }
   }

   public void func_151538_a(World worldIn, int par2, int par3, int par4, int par5, Block[] par6) {
   }
}
