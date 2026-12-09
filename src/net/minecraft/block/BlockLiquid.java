package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockLiquid extends Block {
   private IIcon[] field_149806_a;

   public BlockLiquid(Material par1) {
      super(par1);
      float var2 = 0.0F;
      float var3 = 0.0F;
      this.setBlockBounds(0.0F + var3, 0.0F + var2, 0.0F + var3, 1.0F + var3, 1.0F + var2, 1.0F + var3);
      this.setTickRandomly(true);
   }

   @Override
   public boolean isPassable(IBlockAccess worldIn, int x, int y, int z) {
      return this.blockMaterial != Material.lava;
   }

   @Override
   public int getBlockColor() {
      return 16777215;
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      if (this.blockMaterial != Material.water) {
         return 16777215;
      } else {
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;

         for (int var8 = -1; var8 <= 1; var8++) {
            for (int var9 = -1; var9 <= 1; var9++) {
               int var10 = worldIn.a_(x + var9, z + var8).waterColorMultiplier;
               var5 += (var10 & 0xFF0000) >> 16;
               var6 += (var10 & 0xFF00) >> 8;
               var7 += var10 & 0xFF;
            }
         }

         return (var5 / 9 & 0xFF) << 16 | (var6 / 9 & 0xFF) << 8 | var7 / 9 & 0xFF;
      }
   }

   public static float getLiquidHeightPercent(int var0) {
      if (var0 >= 8) {
         var0 = 0;
      }

      return (float)(var0 + 1) / (float)9;
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side != 0 && side != 1 ? this.field_149806_a[1] : this.field_149806_a[0];
   }

   public int func_149804_e(World par1, int par2, int par3, int par4) {
      return par1.a_(par2, par3, par4).getMaterial() == this.blockMaterial ? par1.getBlockMetadata(par2, par3, par4) : -1;
   }

   public int getEffectiveFlowDecay(IBlockAccess var1, int var2, int var3, int var4) {
      if (var1.a_(var2, var3, var4).getMaterial() != this.blockMaterial) {
         return -1;
      } else {
         int var5 = var1.getBlockMetadata(var2, var3, var4);
         if (var5 >= 8) {
            var5 = 0;
         }

         return var5;
      }
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean canStopRayTrace(int meta, boolean includeLiquid) {
      return includeLiquid && meta == 0;
   }

   @Override
   public boolean isBlockSolid(IBlockAccess worldIn, int x, int y, int z, int side) {
      Material var6 = worldIn.a_(x, y, z).getMaterial();
      return var6 == this.blockMaterial ? false : (side == 1 ? true : (var6 == Material.ice ? false : super.isBlockSolid(worldIn, x, y, z, side)));
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      Material var6 = worldIn.a_(x, y, z).getMaterial();
      return var6 == this.blockMaterial ? false : (side == 1 ? true : super.shouldSideBeRendered(worldIn, x, y, z, side));
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public int getRenderType() {
      return 4;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   private Vec3 getFlowVector(IBlockAccess var1, int var2, int var3, int var4) {
      Vec3 var5 = Vec3.createVectorHelper(0.0, 0.0, 0.0);
      int var6 = this.getEffectiveFlowDecay(var1, var2, var3, var4);

      for (int var7 = 0; var7 < 4; var7++) {
         int var8 = var2;
         int var9 = var4;
         if (var7 == 0) {
            var8 = var2 - 1;
         }

         if (var7 == 1) {
            var9 = var4 - 1;
         }

         if (var7 == 2) {
            var8++;
         }

         if (var7 == 3) {
            var9++;
         }

         int var10 = this.getEffectiveFlowDecay(var1, var8, var3, var9);
         if (var10 < 0) {
            if (!var1.a_(var8, var3, var9).getMaterial().blocksMovement()) {
               var10 = this.getEffectiveFlowDecay(var1, var8, var3 - 1, var9);
               if (var10 >= 0) {
                  int var11 = var10 - (var6 - 8);
                  var5 = var5.addVector((double)((var8 - var2) * var11), (double)((var3 - var3) * var11), (double)((var9 - var4) * var11));
               }
            }
         } else if (var10 >= 0) {
            int var14 = var10 - var6;
            var5 = var5.addVector((double)((var8 - var2) * var14), (double)((var3 - var3) * var14), (double)((var9 - var4) * var14));
         }
      }

      if (var1.getBlockMetadata(var2, var3, var4) >= 8) {
         boolean var12 = false;
         if (var12 || this.isBlockSolid(var1, var2, var3, var4 - 1, 2)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2, var3, var4 + 1, 3)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2 - 1, var3, var4, 4)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2 + 1, var3, var4, 5)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2, var3 + 1, var4 - 1, 2)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2, var3 + 1, var4 + 1, 3)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2 - 1, var3 + 1, var4, 4)) {
            var12 = true;
         }

         if (var12 || this.isBlockSolid(var1, var2 + 1, var3 + 1, var4, 5)) {
            var12 = true;
         }

         if (var12) {
            var5 = var5.normalize().addVector(0.0, (double)-6, 0.0);
         }
      }

      return var5.normalize();
   }

   @Override
   public void modifyEntityVelocity(World worldIn, int x, int y, int z, Entity entityIn, Vec3 velocity) {
      Vec3 var7 = this.getFlowVector(worldIn, x, y, z);
      velocity.xCoord = velocity.xCoord + var7.xCoord;
      velocity.yCoord = velocity.yCoord + var7.yCoord;
      velocity.zCoord = velocity.zCoord + var7.zCoord;
   }

   @Override
   public int tickRate(World worldIn) {
      return this.blockMaterial == Material.water ? 5 : (this.blockMaterial == Material.lava ? (worldIn.provider.hasNoSky ? 10 : 30) : 0);
   }

   @Override
   public int getMixedBrightnessForBlock(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getLightBrightnessForSkyBlocks(x, y, z, 0);
      int var6 = worldIn.getLightBrightnessForSkyBlocks(x, y + 1, z, 0);
      int var7 = var5 & 0xFF;
      int var8 = var6 & 0xFF;
      int var9 = var5 >> 16 & 0xFF;
      int var10 = var6 >> 16 & 0xFF;
      return (var7 > var8 ? var7 : var8) | (var9 > var10 ? var9 : var10) << 16;
   }

   @Override
   public int getRenderBlockPass() {
      return this.blockMaterial == Material.water ? 1 : 0;
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (this.blockMaterial == Material.water) {
         if (random.nextInt(10) == 0) {
            int var6 = worldIn.getBlockMetadata(x, y, z);
            if (var6 <= 0 || var6 >= 8) {
               worldIn.spawnParticle(
                  "suspended",
                  (double)((float)x + random.nextFloat()),
                  (double)((float)y + random.nextFloat()),
                  (double)((float)z + random.nextFloat()),
                  0.0,
                  0.0,
                  0.0
               );
            }
         }

         for (int var21 = 0; var21 < 0; var21++) {
            int var7 = random.nextInt(4);
            int var8 = x;
            int var9 = z;
            if (var7 == 0) {
               var8 = x - 1;
            }

            if (var7 == 1) {
               var8++;
            }

            if (var7 == 2) {
               var9 = z - 1;
            }

            if (var7 == 3) {
               var9++;
            }

            if (worldIn.a_(var8, y, var9).getMaterial() == Material.air
               && (worldIn.a_(var8, y - 1, var9).getMaterial().blocksMovement() || worldIn.a_(var8, y - 1, var9).getMaterial().isLiquid())) {
               float var10 = 0.69736844F * 0.08962264F;
               double var11 = (double)((float)x + random.nextFloat());
               double var13 = (double)((float)y + random.nextFloat());
               double var15 = (double)((float)z + random.nextFloat());
               if (var7 == 0) {
                  var11 = (double)((float)x - var10);
               }

               if (var7 == 1) {
                  var11 = (double)((float)(x + 1) + var10);
               }

               if (var7 == 2) {
                  var15 = (double)((float)z - var10);
               }

               if (var7 == 3) {
                  var15 = (double)((float)(z + 1) + var10);
               }

               double var17 = 0.0;
               double var19 = 0.0;
               if (var7 == 0) {
                  var17 = (double)(-var10);
               }

               if (var7 == 1) {
                  var17 = (double)var10;
               }

               if (var7 == 2) {
                  var19 = (double)(-var10);
               }

               if (var7 == 3) {
                  var19 = (double)var10;
               }

               worldIn.spawnParticle("splash", var11, var13, var15, var17, 0.0, var19);
            }
         }
      }

      if (this.blockMaterial == Material.water && random.nextInt(64) == 0) {
         int var22 = worldIn.getBlockMetadata(x, y, z);
         if (var22 > 0 && var22 < 8) {
            worldIn.playSound(
               (double)((float)x + 0.1590909F * 3.1428573F),
               (double)((float)y + 10.5F * 0.04761905F),
               (double)((float)z + 3.5F * 0.14285715F),
               "liquid.water",
               random.nextFloat() * 0.09848485F * 2.5384614F + 0.4375F * 1.7142857F,
               random.nextFloat() * 1.0F + 5.3F * 0.09433962F,
               false
            );
         }
      }

      if (this.blockMaterial == Material.lava && worldIn.a_(x, y + 1, z).getMaterial() == Material.air && !worldIn.a_(x, y + 1, z).isOpaqueCube()) {
         if (random.nextInt(100) == 0) {
            double var23 = (double)((float)x + random.nextFloat());
            double var25 = (double)y + this.maxX;
            double var27 = (double)((float)z + random.nextFloat());
            worldIn.spawnParticle("lava", var23, var25, var27, 0.0, 0.0, 0.0);
            worldIn.playSound(
               var23,
               var25,
               var27,
               "liquid.lavapop",
               0.752809F * 0.26567164F + random.nextFloat() * 3.8636363F * 0.051764708F,
               0.890625F * 1.0105263F + random.nextFloat() * 0.10147059F * 1.4782609F,
               false
            );
         }

         if (random.nextInt(200) == 0) {
            worldIn.playSound(
               (double)x,
               (double)y,
               (double)z,
               "liquid.lava",
               1.42F * 0.14084508F + random.nextFloat() * 1.1612903F * 0.17222223F,
               0.39056605F * 2.3043478F + random.nextFloat() * 0.6315789F * 0.23750001F,
               false
            );
         }
      }

      if (random.nextInt(10) == 0 && World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && !worldIn.a_(x, y - 2, z).getMaterial().blocksMovement()) {
         double var24 = (double)((float)x + random.nextFloat());
         double var26 = (double)y - 2.7485294238106706 * 0.38202247F;
         double var28 = (double)((float)z + random.nextFloat());
         if (this.blockMaterial == Material.water) {
            worldIn.spawnParticle("dripWater", var24, var26, var28, 0.0, 0.0, 0.0);
         } else {
            worldIn.spawnParticle("dripLava", var24, var26, var28, 0.0, 0.0, 0.0);
         }
      }
   }

   public static double getFlowDirection(IBlockAccess var0, int var1, int var2, int var3, Material var4) {
      Vec3 var5 = null;
      if (var4 == Material.water) {
         var5 = Blocks.flowing_water.getFlowVector(var0, var1, var2, var3);
      }

      if (var4 == Material.lava) {
         var5 = Blocks.flowing_lava.getFlowVector(var0, var1, var2, var3);
      }

      return var5.xCoord == 0.0 && var5.zCoord == 0.0 ? (double)-1000 : Math.atan2(var5.zCoord, var5.xCoord) - 0.6585366F * 2.385283211010576;
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      this.func_149805_n(worldIn, x, y, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      this.func_149805_n(worldIn, x, y, z);
   }

   private void func_149805_n(World par1, int par2, int par3, int par4) {
      if (par1.a_(par2, par3, par4) == this && this.blockMaterial == Material.lava) {
         boolean var5 = false;
         if (var5 || par1.a_(par2, par3, par4 - 1).getMaterial() == Material.water) {
            var5 = true;
         }

         if (var5 || par1.a_(par2, par3, par4 + 1).getMaterial() == Material.water) {
            var5 = true;
         }

         if (var5 || par1.a_(par2 - 1, par3, par4).getMaterial() == Material.water) {
            var5 = true;
         }

         if (var5 || par1.a_(par2 + 1, par3, par4).getMaterial() == Material.water) {
            var5 = true;
         }

         if (var5 || par1.a_(par2, par3 + 1, par4).getMaterial() == Material.water) {
            var5 = true;
         }

         if (var5) {
            int var6 = par1.getBlockMetadata(par2, par3, par4);
            if (var6 == 0) {
               par1.setBlock(par2, par3, par4, Blocks.obsidian);
            } else if (var6 <= 4) {
               par1.setBlock(par2, par3, par4, Blocks.cobblestone);
            }

            this.func_149799_m(par1, par2, par3, par4);
         }
      }
   }

   public void func_149799_m(World par1, int par2, int par3, int par4) {
      par1.playSoundEffect(
         (double)((float)par2 + 0.39772725F * 1.2571429F),
         (double)((float)par3 + 0.42253524F * 1.1833333F),
         (double)((float)par4 + 1.2028985F * 0.41566268F),
         "random.fizz",
         0.2647059F * 1.8888888F,
         7.2F * 0.3611111F + (par1.rand.nextFloat() - par1.rand.nextFloat()) * 17.6F * 0.045454547F
      );

      for (int var5 = 0; var5 < 8; var5++) {
         par1.spawnParticle(
            "largesmoke", (double)par2 + Math.random(), (double)par3 + 0.05479452F * 21.900000163167714, (double)par4 + Math.random(), 0.0, 0.0, 0.0
         );
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      if (this.blockMaterial == Material.lava) {
         this.field_149806_a = new IIcon[]{reg.registerIcon("lava_still"), reg.registerIcon("lava_flow")};
      } else {
         this.field_149806_a = new IIcon[]{reg.registerIcon("water_still"), reg.registerIcon("water_flow")};
      }
   }

   public static IIcon getLiquidIcon(String var0) {
      return var0 == "water_still"
         ? Blocks.flowing_water.field_149806_a[0]
         : (
            var0 == "water_flow"
               ? Blocks.flowing_water.field_149806_a[1]
               : (var0 == "lava_still" ? Blocks.flowing_lava.field_149806_a[0] : (var0 == "lava_flow" ? Blocks.flowing_lava.field_149806_a[1] : null))
         );
   }
}
