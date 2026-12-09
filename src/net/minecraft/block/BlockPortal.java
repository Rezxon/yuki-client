package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Direction;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPortal extends BlockBreakable {
   public static final int[][] field_150001_a = new int[][]{new int[0], {3, 1}, {2, 0}};

   public BlockPortal() {
      super("portal", Material.portal, false);
      this.setTickRandomly(true);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      super.updateTick(worldIn, x, y, z, random);
      if (worldIn.provider.isSurfaceWorld()
         && worldIn.getGameRules().getGameRuleBooleanValue("doMobSpawning")
         && random.nextInt(2000) < worldIn.difficultySetting.getDifficultyId()) {
         int var6 = y;

         while (!World.doesBlockHaveSolidTopSurface(worldIn, x, var6, z) && var6 > 0) {
            var6--;
         }

         if (var6 > 0 && !worldIn.a_(x, var6 + 1, z).isNormalCube()) {
            Entity var7 = ItemMonsterPlacer.spawnCreature(
               worldIn,
               57,
               (double)x + 0.21428572F * 2.3333333101537495,
               (double)var6 + 1.8857143F * 0.5833333312260984,
               (double)z + 1.3030302889090926 * 0.38372093F
            );
            if (var7 != null) {
               var7.timeUntilPortal = var7.getPortalCooldown();
            }
         }
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = func_149999_b(worldIn.getBlockMetadata(x, y, z));
      if (var5 == 0) {
         if (worldIn.a_(x - 1, y, z) != this && worldIn.a_(x + 1, y, z) != this) {
            var5 = 2;
         } else {
            var5 = 1;
         }

         if (worldIn instanceof World && !((World)worldIn).isRemote) {
            ((World)worldIn).setBlockMetadataWithNotify(x, y, z, var5, 2);
         }
      }

      float var6 = 1.7884616F * 0.06989247F;
      float var7 = 0.14945653F * 0.8363636F;
      if (var5 == 1) {
         var6 = 0.20967741F * 2.3846154F;
      }

      if (var5 == 2) {
         var7 = 0.48924732F * 1.021978F;
      }

      this.setBlockBounds(
         0.097222224F * 5.142857F - var6, 0.0F, 3.4999998F * 0.14285715F - var7, 1.8333334F * 0.27272728F + var6, 1.0F, 9.4F * 0.05319149F + var7
      );
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   public boolean tryToCreatePortal(World var1, int var2, int var3, int var4) {
      BlockPortal.Size var5 = new BlockPortal.Size(var1, var2, var3, var4, 1);
      BlockPortal.Size var6 = new BlockPortal.Size(var1, var2, var3, var4, 2);
      if (var5.func_150860_b() && var5.field_150864_e == 0) {
         var5.func_150859_c();
         return true;
      } else if (var6.func_150860_b() && var6.field_150864_e == 0) {
         var6.func_150859_c();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      int var6 = func_149999_b(worldIn.getBlockMetadata(x, y, z));
      BlockPortal.Size var7 = new BlockPortal.Size(worldIn, x, y, z, 1);
      BlockPortal.Size var8 = new BlockPortal.Size(worldIn, x, y, z, 2);
      if (var6 != 1 || var7.func_150860_b() && var7.field_150864_e >= var7.field_150868_h * var7.field_150862_g) {
         if (var6 != 2 || var8.func_150860_b() && var8.field_150864_e >= var8.field_150868_h * var8.field_150862_g) {
            if (var6 == 0 && !var7.func_150860_b() && !var8.func_150860_b()) {
               worldIn.setBlock(x, y, z, Blocks.air);
            }
         } else {
            worldIn.setBlock(x, y, z, Blocks.air);
         }
      } else {
         worldIn.setBlock(x, y, z, Blocks.air);
      }
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      int var6 = 0;
      if (worldIn.a_(x, y, z) == this) {
         var6 = func_149999_b(worldIn.getBlockMetadata(x, y, z));
         if (var6 == 0) {
            return false;
         }

         if (var6 == 2 && side != 5 && side != 4) {
            return false;
         }

         if (var6 == 1 && side != 3 && side != 2) {
            return false;
         }
      }

      boolean var7 = worldIn.a_(x - 1, y, z) == this && worldIn.a_(x - 2, y, z) != this;
      boolean var8 = worldIn.a_(x + 1, y, z) == this && worldIn.a_(x + 2, y, z) != this;
      boolean var9 = worldIn.a_(x, y, z - 1) == this && worldIn.a_(x, y, z - 2) != this;
      boolean var10 = worldIn.a_(x, y, z + 1) == this && worldIn.a_(x, y, z + 2) != this;
      boolean var11 = var7 || var8 || var6 == 1;
      boolean var12 = var9 || var10 || var6 == 2;
      return var11 && side == 4 ? true : (var11 && side == 5 ? true : (var12 && side == 2 ? true : var12 && side == 3));
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public int getRenderBlockPass() {
      return 1;
   }

   @Override
   public void onEntityCollidedWithBlock(World worldIn, int x, int y, int z, Entity entityIn) {
      if (entityIn.ridingEntity == null && entityIn.riddenByEntity == null) {
         entityIn.setInPortal();
      }
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (random.nextInt(100) == 0) {
         worldIn.playSound(
            (double)x + 1.0206186F * 0.48989898930908576,
            (double)y + 2.6F * 0.1923076993614967,
            (double)z + 0.3593749933061191 * 1.3913044F,
            "portal.portal",
            0.7758621F * 0.6444444F,
            random.nextFloat() * 0.095238104F * 4.2F + 0.864F * 0.9259259F,
            false
         );
      }

      for (int var6 = 0; var6 < 4; var6++) {
         double var7 = (double)((float)x + random.nextFloat());
         double var9 = (double)((float)y + random.nextFloat());
         double var11 = (double)((float)z + random.nextFloat());
         double var13 = 0.0;
         double var15 = 0.0;
         double var17 = 0.0;
         int var19 = random.nextInt(2) * 2 - 1;
         var13 = ((double)random.nextFloat() - 0.39583334F * 1.2631578630357576) * 0.765625015686965 * 0.6530612F;
         var15 = ((double)random.nextFloat() - 1.1F * 0.4545454446934474) * 0.6701031F * 0.7461538680488548;
         var17 = ((double)random.nextFloat() - 8.4F * 0.05952381222696814) * 0.30379745F * 1.6458334130390275;
         if (worldIn.a_(x - 1, y, z) != this && worldIn.a_(x + 1, y, z) != this) {
            var7 = (double)x + 0.7209302385540638 * 0.6935484F + 1.2125F * 0.20618557106461616 * (double)var19;
            var13 = (double)(random.nextFloat() * 2.0F * (float)var19);
         } else {
            var11 = (double)z + 0.1764706F * 2.8333332629667405 + 0.07291666594230467 * 3.4285715F * (double)var19;
            var17 = (double)(random.nextFloat() * 2.0F * (float)var19);
         }

         worldIn.spawnParticle("portal", var7, var9, var11, var13, var15, var17);
      }
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Item.getItemById(0);
   }

   public static int func_149999_b(int par1) {
      return par1 & 3;
   }

   public static class Size {
      private final World field_150867_a;
      private final int field_150865_b;
      private final int field_150866_c;
      private final int field_150863_d;
      private int field_150864_e = 0;
      private ChunkCoordinates field_150861_f;
      private int field_150862_g;
      private int field_150868_h;

      public Size(World par1, int par2, int par3, int par4, int par5) {
         this.field_150867_a = par1;
         this.field_150865_b = par5;
         this.field_150863_d = BlockPortal.field_150001_a[par5][0];
         this.field_150866_c = BlockPortal.field_150001_a[par5][1];
         int var6 = par3;

         while (par3 > var6 - 21 && par3 > 0 && this.func_150857_a(par1.a_(par2, par3 - 1, par4))) {
            par3--;
         }

         var6 = this.func_150853_a(par2, par3, par4, this.field_150863_d) - 1;
         if (var6 >= 0) {
            this.field_150861_f = new ChunkCoordinates(
               par2 + var6 * Direction.offsetX[this.field_150863_d], par3, par4 + var6 * Direction.offsetZ[this.field_150863_d]
            );
            this.field_150868_h = this.func_150853_a(this.field_150861_f.posX, this.field_150861_f.posY, this.field_150861_f.posZ, this.field_150866_c);
            if (this.field_150868_h < 2 || this.field_150868_h > 21) {
               this.field_150861_f = null;
               this.field_150868_h = 0;
            }
         }

         if (this.field_150861_f != null) {
            this.field_150862_g = this.func_150858_a();
         }
      }

      public int func_150853_a(int par1, int par2, int par3, int par4) {
         int var5 = Direction.offsetX[par4];
         int var6 = Direction.offsetZ[par4];

         int var7;
         for (var7 = 0; var7 < 22; var7++) {
            Block var8 = this.field_150867_a.a_(par1 + var5 * var7, par2, par3 + var6 * var7);
            if (!this.func_150857_a(var8)) {
               break;
            }

            Block var9 = this.field_150867_a.a_(par1 + var5 * var7, par2 - 1, par3 + var6 * var7);
            if (var9 != Blocks.obsidian) {
               break;
            }
         }

         Block var10 = this.field_150867_a.a_(par1 + var5 * var7, par2, par3 + var6 * var7);
         return var10 == Blocks.obsidian ? var7 : 0;
      }

      public int func_150858_a() {
         label56:
         for (this.field_150862_g = 0; this.field_150862_g < 21; this.field_150862_g++) {
            int var1 = this.field_150861_f.posY + this.field_150862_g;

            for (int var2 = 0; var2 < this.field_150868_h; var2++) {
               int var3 = this.field_150861_f.posX + var2 * Direction.offsetX[BlockPortal.field_150001_a[this.field_150865_b][1]];
               int var4 = this.field_150861_f.posZ + var2 * Direction.offsetZ[BlockPortal.field_150001_a[this.field_150865_b][1]];
               Block var5 = this.field_150867_a.a_(var3, var1, var4);
               if (!this.func_150857_a(var5)) {
                  break label56;
               }

               if (var5 == Blocks.portal) {
                  this.field_150864_e++;
               }

               if (var2 == 0) {
                  var5 = this.field_150867_a
                     .a_(
                        var3 + Direction.offsetX[BlockPortal.field_150001_a[this.field_150865_b][0]],
                        var1,
                        var4 + Direction.offsetZ[BlockPortal.field_150001_a[this.field_150865_b][0]]
                     );
                  if (var5 != Blocks.obsidian) {
                     break label56;
                  }
               } else if (var2 == this.field_150868_h - 1) {
                  var5 = this.field_150867_a
                     .a_(
                        var3 + Direction.offsetX[BlockPortal.field_150001_a[this.field_150865_b][1]],
                        var1,
                        var4 + Direction.offsetZ[BlockPortal.field_150001_a[this.field_150865_b][1]]
                     );
                  if (var5 != Blocks.obsidian) {
                     break label56;
                  }
               }
            }
         }

         for (int var6 = 0; var6 < this.field_150868_h; var6++) {
            int var7 = this.field_150861_f.posX + var6 * Direction.offsetX[BlockPortal.field_150001_a[this.field_150865_b][1]];
            int var8 = this.field_150861_f.posY + this.field_150862_g;
            int var9 = this.field_150861_f.posZ + var6 * Direction.offsetZ[BlockPortal.field_150001_a[this.field_150865_b][1]];
            if (this.field_150867_a.a_(var7, var8, var9) != Blocks.obsidian) {
               this.field_150862_g = 0;
               break;
            }
         }

         if (this.field_150862_g <= 21 && this.field_150862_g >= 3) {
            return this.field_150862_g;
         } else {
            this.field_150861_f = null;
            this.field_150868_h = 0;
            this.field_150862_g = 0;
            return 0;
         }
      }

      public boolean func_150857_a(Block par1) {
         return par1.blockMaterial == Material.air || par1 == Blocks.fire || par1 == Blocks.portal;
      }

      public boolean func_150860_b() {
         return this.field_150861_f != null && this.field_150868_h >= 2 && this.field_150868_h <= 21 && this.field_150862_g >= 3 && this.field_150862_g <= 21;
      }

      public void func_150859_c() {
         for (int var1 = 0; var1 < this.field_150868_h; var1++) {
            int var2 = this.field_150861_f.posX + Direction.offsetX[this.field_150866_c] * var1;
            int var3 = this.field_150861_f.posZ + Direction.offsetZ[this.field_150866_c] * var1;

            for (int var4 = 0; var4 < this.field_150862_g; var4++) {
               int var5 = this.field_150861_f.posY + var4;
               this.field_150867_a.setBlock(var2, var5, var3, Blocks.portal, this.field_150865_b, 2);
            }
         }
      }
   }
}
