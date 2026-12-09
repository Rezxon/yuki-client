package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;

public class BlockFire extends Block {
   private int[] field_149849_a = new int[256];
   private int[] field_149848_b = new int[256];
   private IIcon[] field_149850_M;

   public BlockFire() {
      super(Material.fire);
      this.setTickRandomly(true);
   }

   public static void func_149843_e() {
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.planks), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.double_wooden_slab), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.wooden_slab), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.fence), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.oak_stairs), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.block5), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.spruce_stairs), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.block6), 5, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.log), 5, 5);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.log2), 5, 5);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.leaves), 30, 60);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.leaves2), 30, 60);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.bookshelf), 30, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.tnt), 15, 100);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.tallgrass), 60, 100);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.double_plant), 60, 100);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.yellow_flower), 60, 100);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.red_flower), 60, 100);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.wool), 30, 60);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.vine), 15, 100);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.coal_block), 5, 5);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.hay_block), 60, 20);
      Blocks.fire.func_149842_a(getIdFromBlock(Blocks.carpet), 60, 20);
   }

   public void func_149842_a(int par1, int par2, int par3) {
      this.field_149849_a[par1] = par2;
      this.field_149848_b[par1] = par3;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 3;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public int tickRate(World worldIn) {
      return 30;
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (worldIn.getGameRules().getGameRuleBooleanValue("doFireTick")) {
         boolean var6 = worldIn.a_(x, y - 1, z) == Blocks.netherrack;
         if (worldIn.provider instanceof WorldProviderEnd && worldIn.a_(x, y - 1, z) == Blocks.bedrock) {
            var6 = true;
         }

         if (!this.canPlaceBlockAt(worldIn, x, y, z)) {
            worldIn.setBlockToAir(x, y, z);
         }

         if (var6
            || !worldIn.isRaining()
            || !worldIn.isRainingAt(x, y, z)
               && !worldIn.isRainingAt(x - 1, y, z)
               && !worldIn.isRainingAt(x + 1, y, z)
               && !worldIn.isRainingAt(x, y, z - 1)
               && !worldIn.isRainingAt(x, y, z + 1)) {
            int var7 = worldIn.getBlockMetadata(x, y, z);
            if (var7 < 15) {
               worldIn.setBlockMetadataWithNotify(x, y, z, var7 + random.nextInt(3) / 2, 4);
            }

            worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn) + random.nextInt(10));
            if (!var6 && !this.canNeighborBurn(worldIn, x, y, z)) {
               if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) || var7 > 3) {
                  worldIn.setBlockToAir(x, y, z);
               }
            } else if (!var6 && !this.canBlockCatchFire(worldIn, x, y - 1, z) && var7 == 15 && random.nextInt(4) == 0) {
               worldIn.setBlockToAir(x, y, z);
            } else {
               boolean var8 = worldIn.isBlockHighHumidity(x, y, z);
               byte var9 = 0;
               if (var8) {
                  var9 = -50;
               }

               this.tryCatchFire(worldIn, x + 1, y, z, 300 + var9, random, var7);
               this.tryCatchFire(worldIn, x - 1, y, z, 300 + var9, random, var7);
               this.tryCatchFire(worldIn, x, y - 1, z, 250 + var9, random, var7);
               this.tryCatchFire(worldIn, x, y + 1, z, 250 + var9, random, var7);
               this.tryCatchFire(worldIn, x, y, z - 1, 300 + var9, random, var7);
               this.tryCatchFire(worldIn, x, y, z + 1, 300 + var9, random, var7);

               for (int var10 = x - 1; var10 <= x + 1; var10++) {
                  for (int var11 = z - 1; var11 <= z + 1; var11++) {
                     for (int var12 = y - 1; var12 <= y + 4; var12++) {
                        if (var10 != x || var12 != y || var11 != z) {
                           int var13 = 100;
                           if (var12 > y + 1) {
                              var13 += (var12 - (y + 1)) * 100;
                           }

                           int var14 = this.getChanceOfNeighborsEncouragingFire(worldIn, var10, var12, var11);
                           if (var14 > 0) {
                              int var15 = (var14 + 40 + worldIn.difficultySetting.getDifficultyId() * 7) / (var7 + 30);
                              if (var8) {
                                 var15 /= 2;
                              }

                              if (var15 > 0
                                 && random.nextInt(var13) <= var15
                                 && (!worldIn.isRaining() || !worldIn.isRainingAt(var10, var12, var11))
                                 && !worldIn.isRainingAt(var10 - 1, var12, z)
                                 && !worldIn.isRainingAt(var10 + 1, var12, var11)
                                 && !worldIn.isRainingAt(var10, var12, var11 - 1)
                                 && !worldIn.isRainingAt(var10, var12, var11 + 1)) {
                                 int var16 = var7 + random.nextInt(5) / 4;
                                 if (var16 > 15) {
                                    var16 = 15;
                                 }

                                 worldIn.setBlock(var10, var12, var11, this, var16, 3);
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            worldIn.setBlockToAir(x, y, z);
         }
      }
   }

   @Override
   public boolean requiresUpdates() {
      return false;
   }

   private void tryCatchFire(World var1, int var2, int var3, int var4, int var5, Random var6, int var7) {
      int var8 = this.field_149848_b[Block.getIdFromBlock(var1.a_(var2, var3, var4))];
      if (var6.nextInt(var5) < var8) {
         boolean var9 = var1.a_(var2, var3, var4) == Blocks.tnt;
         if (var6.nextInt(var7 + 10) < 5 && !var1.isRainingAt(var2, var3, var4)) {
            int var10 = var7 + var6.nextInt(5) / 4;
            if (var10 > 15) {
               var10 = 15;
            }

            var1.setBlock(var2, var3, var4, this, var10, 3);
         } else {
            var1.setBlockToAir(var2, var3, var4);
         }

         if (var9) {
            Blocks.tnt.onBlockDestroyedByPlayer(var1, var2, var3, var4, 1);
         }
      }
   }

   private boolean canNeighborBurn(World var1, int var2, int var3, int var4) {
      return this.canBlockCatchFire(var1, var2 + 1, var3, var4)
         ? true
         : (
            this.canBlockCatchFire(var1, var2 - 1, var3, var4)
               ? true
               : (
                  this.canBlockCatchFire(var1, var2, var3 - 1, var4)
                     ? true
                     : (
                        this.canBlockCatchFire(var1, var2, var3 + 1, var4)
                           ? true
                           : (this.canBlockCatchFire(var1, var2, var3, var4 - 1) ? true : this.canBlockCatchFire(var1, var2, var3, var4 + 1))
                     )
               )
         );
   }

   private int getChanceOfNeighborsEncouragingFire(World var1, int var2, int var3, int var4) {
      byte var5 = 0;
      if (!var1.isAirBlock(var2, var3, var4)) {
         return 0;
      } else {
         int var6 = this.func_149846_a(var1, var2 + 1, var3, var4, var5);
         var6 = this.func_149846_a(var1, var2 - 1, var3, var4, var6);
         var6 = this.func_149846_a(var1, var2, var3 - 1, var4, var6);
         var6 = this.func_149846_a(var1, var2, var3 + 1, var4, var6);
         var6 = this.func_149846_a(var1, var2, var3, var4 - 1, var6);
         return this.func_149846_a(var1, var2, var3, var4 + 1, var6);
      }
   }

   @Override
   public boolean isCollidable() {
      return false;
   }

   public boolean canBlockCatchFire(IBlockAccess var1, int var2, int var3, int var4) {
      return this.field_149849_a[Block.getIdFromBlock(var1.a_(var2, var3, var4))] > 0;
   }

   public int func_149846_a(World par1, int par2, int par3, int par4, int par5) {
      int var6 = this.field_149849_a[Block.getIdFromBlock(par1.a_(par2, par3, par4))];
      return var6 > par5 ? var6 : par5;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) || this.canNeighborBurn(worldIn, x, y, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && !this.canNeighborBurn(worldIn, x, y, z)) {
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      if (worldIn.provider.dimensionId > 0 || !Blocks.portal.tryToCreatePortal(worldIn, x, y, z)) {
         if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && !this.canNeighborBurn(worldIn, x, y, z)) {
            worldIn.setBlockToAir(x, y, z);
         } else {
            worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn) + worldIn.rand.nextInt(10));
         }
      }
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (random.nextInt(24) == 0) {
         worldIn.playSound(
            (double)((float)x + 1.3333334F * 0.375F),
            (double)((float)y + 1.44F * 0.3472222F),
            (double)((float)z + 0.472973F * 1.0571429F),
            "fire.fire",
            1.0F + random.nextFloat(),
            random.nextFloat() * 0.81578946F * 0.85806453F + 1.735849F * 0.1728261F,
            false
         );
      }

      if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && !Blocks.fire.canBlockCatchFire(worldIn, x, y - 1, z)) {
         if (Blocks.fire.canBlockCatchFire(worldIn, x - 1, y, z)) {
            for (int var10 = 0; var10 < 2; var10++) {
               float var15 = (float)x + random.nextFloat() * 79.0F * 0.0012658228F;
               float var20 = (float)y + random.nextFloat();
               float var25 = (float)z + random.nextFloat();
               worldIn.spawnParticle("largesmoke", (double)var15, (double)var20, (double)var25, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canBlockCatchFire(worldIn, x + 1, y, z)) {
            for (int var11 = 0; var11 < 2; var11++) {
               float var16 = (float)(x + 1) - random.nextFloat() * 0.08596491F * 1.1632653F;
               float var21 = (float)y + random.nextFloat();
               float var26 = (float)z + random.nextFloat();
               worldIn.spawnParticle("largesmoke", (double)var16, (double)var21, (double)var26, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canBlockCatchFire(worldIn, x, y, z - 1)) {
            for (int var12 = 0; var12 < 2; var12++) {
               float var17 = (float)x + random.nextFloat();
               float var22 = (float)y + random.nextFloat();
               float var27 = (float)z + random.nextFloat() * 12.2F * 0.008196722F;
               worldIn.spawnParticle("largesmoke", (double)var17, (double)var22, (double)var27, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canBlockCatchFire(worldIn, x, y, z + 1)) {
            for (int var13 = 0; var13 < 2; var13++) {
               float var18 = (float)x + random.nextFloat();
               float var23 = (float)y + random.nextFloat();
               float var28 = (float)(z + 1) - random.nextFloat() * 0.0125F * 8.0F;
               worldIn.spawnParticle("largesmoke", (double)var18, (double)var23, (double)var28, 0.0, 0.0, 0.0);
            }
         }

         if (Blocks.fire.canBlockCatchFire(worldIn, x, y + 1, z)) {
            for (int var14 = 0; var14 < 2; var14++) {
               float var19 = (float)x + random.nextFloat();
               float var24 = (float)(y + 1) - random.nextFloat() * 0.7012987F * 0.1425926F;
               float var29 = (float)z + random.nextFloat();
               worldIn.spawnParticle("largesmoke", (double)var19, (double)var24, (double)var29, 0.0, 0.0, 0.0);
            }
         }
      } else {
         for (int var6 = 0; var6 < 3; var6++) {
            float var7 = (float)x + random.nextFloat();
            float var8 = (float)y + random.nextFloat() * 0.4923077F * 1.015625F + 0.032786883F * 15.250001F;
            float var9 = (float)z + random.nextFloat();
            worldIn.spawnParticle("largesmoke", (double)var7, (double)var8, (double)var9, 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149850_M = new IIcon[]{reg.registerIcon(this.getTextureName() + "_layer_0"), reg.registerIcon(this.getTextureName() + "_layer_1")};
   }

   public IIcon getFireIcon(int var1) {
      return this.field_149850_M[var1];
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return this.field_149850_M[0];
   }

   @Override
   public MapColor getMapColor(int meta) {
      return MapColor.tntColor;
   }
}
