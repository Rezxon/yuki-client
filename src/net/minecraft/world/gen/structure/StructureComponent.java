package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemDoor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.Direction;
import net.minecraft.util.Facing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public abstract class StructureComponent {
   public StructureBoundingBox boundingBox;
   public int coordBaseMode;
   public int componentType;

   public StructureComponent() {
   }

   public StructureComponent(int par1) {
      this.componentType = par1;
      this.coordBaseMode = -1;
   }

   public NBTTagCompound func_143010_b() {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setString("id", MapGenStructureIO.func_143036_a(this));
      var1.setTag("BB", this.boundingBox.func_151535_h());
      var1.setInteger("O", this.coordBaseMode);
      var1.setInteger("GD", this.componentType);
      this.writeStructureToNBT(var1);
      return var1;
   }

   public abstract void writeStructureToNBT(NBTTagCompound var1);

   public void func_143009_a(World par1, NBTTagCompound par2) {
      if (par2.hasKey("BB")) {
         this.boundingBox = new StructureBoundingBox(par2.getIntArray("BB"));
      }

      this.coordBaseMode = par2.getInteger("O");
      this.componentType = par2.getInteger("GD");
      this.readStructureFromNBT(par2);
   }

   public abstract void readStructureFromNBT(NBTTagCompound var1);

   public void buildComponent(StructureComponent par1, List par2, Random par3) {
   }

   public abstract boolean addComponentParts(World p_74875_1_, Random p_74875_2_, StructureBoundingBox p_74875_3_);

   public StructureBoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   public int getComponentType() {
      return this.componentType;
   }

   public static StructureComponent findIntersecting(List par1, StructureBoundingBox par2) {
      for (StructureComponent var3 : (Iterable<StructureComponent>)(Iterable)par1) {
         if (var3.getBoundingBox() != null && var3.getBoundingBox().intersectsWith(par2)) {
            return var3;
         }
      }

      return null;
   }

   public ChunkPosition func_151553_a() {
      return new ChunkPosition(this.boundingBox.getCenterX(), this.boundingBox.getCenterY(), this.boundingBox.getCenterZ());
   }

   public boolean isLiquidInStructureBoundingBox(World par1, StructureBoundingBox par2) {
      int var3 = Math.max(this.boundingBox.minX - 1, par2.minX);
      int var4 = Math.max(this.boundingBox.minY - 1, par2.minY);
      int var5 = Math.max(this.boundingBox.minZ - 1, par2.minZ);
      int var6 = Math.min(this.boundingBox.maxX + 1, par2.maxX);
      int var7 = Math.min(this.boundingBox.maxY + 1, par2.maxY);
      int var8 = Math.min(this.boundingBox.maxZ + 1, par2.maxZ);

      for (int var9 = var3; var9 <= var6; var9++) {
         for (int var10 = var5; var10 <= var8; var10++) {
            if (par1.a_(var9, var4, var10).getMaterial().isLiquid()) {
               return true;
            }

            if (par1.a_(var9, var7, var10).getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      for (int var11 = var3; var11 <= var6; var11++) {
         for (int var13 = var4; var13 <= var7; var13++) {
            if (par1.a_(var11, var13, var5).getMaterial().isLiquid()) {
               return true;
            }

            if (par1.a_(var11, var13, var8).getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      for (int var12 = var5; var12 <= var8; var12++) {
         for (int var14 = var4; var14 <= var7; var14++) {
            if (par1.a_(var3, var14, var12).getMaterial().isLiquid()) {
               return true;
            }

            if (par1.a_(var6, var14, var12).getMaterial().isLiquid()) {
               return true;
            }
         }
      }

      return false;
   }

   public int getXWithOffset(int par1, int par2) {
      switch (this.coordBaseMode) {
         case 0:
         case 2:
            return this.boundingBox.minX + par1;
         case 1:
            return this.boundingBox.maxX - par2;
         case 3:
            return this.boundingBox.minX + par2;
         default:
            return par1;
      }
   }

   public int getYWithOffset(int par1) {
      return this.coordBaseMode == -1 ? par1 : par1 + this.boundingBox.minY;
   }

   public int getZWithOffset(int par1, int par2) {
      switch (this.coordBaseMode) {
         case 0:
            return this.boundingBox.minZ + par2;
         case 1:
         case 3:
            return this.boundingBox.minZ + par1;
         case 2:
            return this.boundingBox.maxZ - par2;
         default:
            return par2;
      }
   }

   public int getMetadataWithOffset(Block var1, int var2) {
      if (var1 == Blocks.rail) {
         if (this.coordBaseMode == 1 || this.coordBaseMode == 3) {
            if (var2 == 1) {
               return 0;
            }

            return 1;
         }
      } else if (var1 != Blocks.wooden_door && var1 != Blocks.iron_door) {
         if (var1 != Blocks.stone_stairs
            && var1 != Blocks.oak_stairs
            && var1 != Blocks.nether_brick_stairs
            && var1 != Blocks.stone_brick_stairs
            && var1 != Blocks.sandstone_stairs) {
            if (var1 == Blocks.ladder) {
               if (this.coordBaseMode == 0) {
                  if (var2 == 2) {
                     return 3;
                  }

                  if (var2 == 3) {
                     return 2;
                  }
               } else if (this.coordBaseMode == 1) {
                  if (var2 == 2) {
                     return 4;
                  }

                  if (var2 == 3) {
                     return 5;
                  }

                  if (var2 == 4) {
                     return 2;
                  }

                  if (var2 == 5) {
                     return 3;
                  }
               } else if (this.coordBaseMode == 3) {
                  if (var2 == 2) {
                     return 5;
                  }

                  if (var2 == 3) {
                     return 4;
                  }

                  if (var2 == 4) {
                     return 2;
                  }

                  if (var2 == 5) {
                     return 3;
                  }
               }
            } else if (var1 == Blocks.stone_button) {
               if (this.coordBaseMode == 0) {
                  if (var2 == 3) {
                     return 4;
                  }

                  if (var2 == 4) {
                     return 3;
                  }
               } else if (this.coordBaseMode == 1) {
                  if (var2 == 3) {
                     return 1;
                  }

                  if (var2 == 4) {
                     return 2;
                  }

                  if (var2 == 2) {
                     return 3;
                  }

                  if (var2 == 1) {
                     return 4;
                  }
               } else if (this.coordBaseMode == 3) {
                  if (var2 == 3) {
                     return 2;
                  }

                  if (var2 == 4) {
                     return 1;
                  }

                  if (var2 == 2) {
                     return 3;
                  }

                  if (var2 == 1) {
                     return 4;
                  }
               }
            } else if (var1 != Blocks.tripwire_hook && !(var1 instanceof BlockDirectional)) {
               if (var1 == Blocks.piston || var1 == Blocks.sticky_piston || var1 == Blocks.lever || var1 == Blocks.dispenser) {
                  if (this.coordBaseMode == 0) {
                     if (var2 == 2 || var2 == 3) {
                        return Facing.oppositeSide[var2];
                     }
                  } else if (this.coordBaseMode == 1) {
                     if (var2 == 2) {
                        return 4;
                     }

                     if (var2 == 3) {
                        return 5;
                     }

                     if (var2 == 4) {
                        return 2;
                     }

                     if (var2 == 5) {
                        return 3;
                     }
                  } else if (this.coordBaseMode == 3) {
                     if (var2 == 2) {
                        return 5;
                     }

                     if (var2 == 3) {
                        return 4;
                     }

                     if (var2 == 4) {
                        return 2;
                     }

                     if (var2 == 5) {
                        return 3;
                     }
                  }
               }
            } else if (this.coordBaseMode == 0) {
               if (var2 == 0 || var2 == 2) {
                  return Direction.rotateOpposite[var2];
               }
            } else if (this.coordBaseMode == 1) {
               if (var2 == 2) {
                  return 1;
               }

               if (var2 == 0) {
                  return 3;
               }

               if (var2 == 1) {
                  return 2;
               }

               if (var2 == 3) {
                  return 0;
               }
            } else if (this.coordBaseMode == 3) {
               if (var2 == 2) {
                  return 3;
               }

               if (var2 == 0) {
                  return 1;
               }

               if (var2 == 1) {
                  return 2;
               }

               if (var2 == 3) {
                  return 0;
               }
            }
         } else if (this.coordBaseMode == 0) {
            if (var2 == 2) {
               return 3;
            }

            if (var2 == 3) {
               return 2;
            }
         } else if (this.coordBaseMode == 1) {
            if (var2 == 0) {
               return 2;
            }

            if (var2 == 1) {
               return 3;
            }

            if (var2 == 2) {
               return 0;
            }

            if (var2 == 3) {
               return 1;
            }
         } else if (this.coordBaseMode == 3) {
            if (var2 == 0) {
               return 2;
            }

            if (var2 == 1) {
               return 3;
            }

            if (var2 == 2) {
               return 1;
            }

            if (var2 == 3) {
               return 0;
            }
         }
      } else if (this.coordBaseMode == 0) {
         if (var2 == 0) {
            return 2;
         }

         if (var2 == 2) {
            return 0;
         }
      } else {
         if (this.coordBaseMode == 1) {
            return var2 + 1 & 3;
         }

         if (this.coordBaseMode == 3) {
            return var2 + 3 & 3;
         }
      }

      return var2;
   }

   public void placeBlockAtCurrentPosition(World var1, Block var2, int var3, int var4, int var5, int var6, StructureBoundingBox var7) {
      int var8 = this.getXWithOffset(var4, var6);
      int var9 = this.getYWithOffset(var5);
      int var10 = this.getZWithOffset(var4, var6);
      if (var7.isVecInside(var8, var9, var10)) {
         var1.setBlock(var8, var9, var10, var2, var3, 2);
      }
   }

   public Block getBlockAtCurrentPosition(World var1, int var2, int var3, int var4, StructureBoundingBox var5) {
      int var6 = this.getXWithOffset(var2, var4);
      int var7 = this.getYWithOffset(var3);
      int var8 = this.getZWithOffset(var2, var4);
      return !var5.isVecInside(var6, var7, var8) ? Blocks.air : var1.a_(var6, var7, var8);
   }

   public void fillWithAir(World par1, StructureBoundingBox par2, int par3, int par4, int par5, int par6, int par7, int par8) {
      for (int var9 = par4; var9 <= par7; var9++) {
         for (int var10 = par3; var10 <= par6; var10++) {
            for (int var11 = par5; var11 <= par8; var11++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, var10, var9, var11, par2);
            }
         }
      }
   }

   public void fillWithBlocks(
      World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, Block var10, boolean var11
   ) {
      for (int var12 = var4; var12 <= var7; var12++) {
         for (int var13 = var3; var13 <= var6; var13++) {
            for (int var14 = var5; var14 <= var8; var14++) {
               if (!var11 || this.getBlockAtCurrentPosition(var1, var13, var12, var14, var2).getMaterial() != Material.air) {
                  if (var12 != var4 && var12 != var7 && var13 != var3 && var13 != var6 && var14 != var5 && var14 != var8) {
                     this.placeBlockAtCurrentPosition(var1, var10, 0, var13, var12, var14, var2);
                  } else {
                     this.placeBlockAtCurrentPosition(var1, var9, 0, var13, var12, var14, var2);
                  }
               }
            }
         }
      }
   }

   public void fillWithMetadataBlocks(
      World var1,
      StructureBoundingBox var2,
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      Block var9,
      int var10,
      Block var11,
      int var12,
      boolean var13
   ) {
      for (int var14 = var4; var14 <= var7; var14++) {
         for (int var15 = var3; var15 <= var6; var15++) {
            for (int var16 = var5; var16 <= var8; var16++) {
               if (!var13 || this.getBlockAtCurrentPosition(var1, var15, var14, var16, var2).getMaterial() != Material.air) {
                  if (var14 != var4 && var14 != var7 && var15 != var3 && var15 != var6 && var16 != var5 && var16 != var8) {
                     this.placeBlockAtCurrentPosition(var1, var11, var12, var15, var14, var16, var2);
                  } else {
                     this.placeBlockAtCurrentPosition(var1, var9, var10, var15, var14, var16, var2);
                  }
               }
            }
         }
      }
   }

   public void fillWithRandomizedBlocks(
      World par1,
      StructureBoundingBox par2,
      int par3,
      int par4,
      int par5,
      int par6,
      int par7,
      int par8,
      boolean par9,
      Random par10,
      StructureComponent.BlockSelector par11
   ) {
      for (int var12 = par4; var12 <= par7; var12++) {
         for (int var13 = par3; var13 <= par6; var13++) {
            for (int var14 = par5; var14 <= par8; var14++) {
               if (!par9 || this.getBlockAtCurrentPosition(par1, var13, var12, var14, par2).getMaterial() != Material.air) {
                  par11.selectBlocks(
                     par10, var13, var12, var14, var12 == par4 || var12 == par7 || var13 == par3 || var13 == par6 || var14 == par5 || var14 == par8
                  );
                  this.placeBlockAtCurrentPosition(par1, par11.func_151561_a(), par11.getSelectedBlockMetaData(), var13, var12, var14, par2);
               }
            }
         }
      }
   }

   public void randomlyFillWithBlocks(
      World var1,
      StructureBoundingBox var2,
      Random var3,
      float var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      Block var11,
      Block var12,
      boolean var13
   ) {
      for (int var14 = var6; var14 <= var9; var14++) {
         for (int var15 = var5; var15 <= var8; var15++) {
            for (int var16 = var7; var16 <= var10; var16++) {
               if (var3.nextFloat() <= var4 && (!var13 || this.getBlockAtCurrentPosition(var1, var15, var14, var16, var2).getMaterial() != Material.air)) {
                  if (var14 != var6 && var14 != var9 && var15 != var5 && var15 != var8 && var16 != var7 && var16 != var10) {
                     this.placeBlockAtCurrentPosition(var1, var12, 0, var15, var14, var16, var2);
                  } else {
                     this.placeBlockAtCurrentPosition(var1, var11, 0, var15, var14, var16, var2);
                  }
               }
            }
         }
      }
   }

   public void func_151552_a(World par1, StructureBoundingBox par2, Random par3, float par4, int par5, int par6, int par7, Block par8, int par9) {
      if (par3.nextFloat() < par4) {
         this.placeBlockAtCurrentPosition(par1, par8, par9, par5, par6, par7, par2);
      }
   }

   public void func_151547_a(World par1, StructureBoundingBox par2, int par3, int par4, int par5, int par6, int par7, int par8, Block par9, boolean par10) {
      float var11 = (float)(par6 - par3 + 1);
      float var12 = (float)(par7 - par4 + 1);
      float var13 = (float)(par8 - par5 + 1);
      float var14 = (float)par3 + var11 / 2.0F;
      float var15 = (float)par5 + var13 / 2.0F;

      for (int var16 = par4; var16 <= par7; var16++) {
         float var17 = (float)(var16 - par4) / var12;

         for (int var18 = par3; var18 <= par6; var18++) {
            float var19 = ((float)var18 - var14) / (var11 * 0.18181819F * 2.75F);

            for (int var20 = par5; var20 <= par8; var20++) {
               float var21 = ((float)var20 - var15) / (var13 * 0.44444445F * 1.125F);
               if (!par10 || this.getBlockAtCurrentPosition(par1, var18, var16, var20, par2).getMaterial() != Material.air) {
                  float var22 = var19 * var19 + var17 * var17 + var21 * var21;
                  if (var22 <= 0.6517241F * 1.6111112F) {
                     this.placeBlockAtCurrentPosition(par1, par9, 0, var18, var16, var20, par2);
                  }
               }
            }
         }
      }
   }

   public void clearCurrentPositionBlocksUpwards(World par1, int par2, int par3, int par4, StructureBoundingBox par5) {
      int var6 = this.getXWithOffset(par2, par4);
      int var7 = this.getYWithOffset(par3);
      int var8 = this.getZWithOffset(par2, par4);
      if (par5.isVecInside(var6, var7, var8)) {
         while (!par1.isAirBlock(var6, var7, var8) && var7 < 255) {
            par1.setBlock(var6, var7, var8, Blocks.air, 0, 2);
            var7++;
         }
      }
   }

   public void func_151554_b(World par1, Block par2, int par3, int par4, int par5, int par6, StructureBoundingBox par7) {
      int var8 = this.getXWithOffset(par4, par6);
      int var9 = this.getYWithOffset(par5);
      int var10 = this.getZWithOffset(par4, par6);
      if (par7.isVecInside(var8, var9, var10)) {
         while ((par1.isAirBlock(var8, var9, var10) || par1.a_(var8, var9, var10).getMaterial().isLiquid()) && var9 > 1) {
            par1.setBlock(var8, var9, var10, par2, par3, 2);
            var9--;
         }
      }
   }

   public boolean generateStructureChestContents(
      World par1, StructureBoundingBox par2, Random par3, int par4, int par5, int par6, WeightedRandomChestContent[] par7, int par8
   ) {
      int var9 = this.getXWithOffset(par4, par6);
      int var10 = this.getYWithOffset(par5);
      int var11 = this.getZWithOffset(par4, par6);
      if (par2.isVecInside(var9, var10, var11) && par1.a_(var9, var10, var11) != Blocks.chest) {
         par1.setBlock(var9, var10, var11, Blocks.chest, 0, 2);
         TileEntityChest var12 = (TileEntityChest)par1.getTileEntity(var9, var10, var11);
         if (var12 != null) {
            WeightedRandomChestContent.generateChestContents(par3, par7, var12, par8);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean generateStructureDispenserContents(
      World par1, StructureBoundingBox par2, Random par3, int par4, int par5, int par6, int par7, WeightedRandomChestContent[] par8, int par9
   ) {
      int var10 = this.getXWithOffset(par4, par6);
      int var11 = this.getYWithOffset(par5);
      int var12 = this.getZWithOffset(par4, par6);
      if (par2.isVecInside(var10, var11, var12) && par1.a_(var10, var11, var12) != Blocks.dispenser) {
         par1.setBlock(var10, var11, var12, Blocks.dispenser, this.getMetadataWithOffset(Blocks.dispenser, par7), 2);
         TileEntityDispenser var13 = (TileEntityDispenser)par1.getTileEntity(var10, var11, var12);
         if (var13 != null) {
            WeightedRandomChestContent.generateDispenserContents(par3, par8, var13, par9);
         }

         return true;
      } else {
         return false;
      }
   }

   public void placeDoorAtCurrentPosition(World par1, StructureBoundingBox par2, Random par3, int par4, int par5, int par6, int par7) {
      int var8 = this.getXWithOffset(par4, par6);
      int var9 = this.getYWithOffset(par5);
      int var10 = this.getZWithOffset(par4, par6);
      if (par2.isVecInside(var8, var9, var10)) {
         ItemDoor.placeDoorBlock(par1, var8, var9, var10, par7, Blocks.wooden_door);
      }
   }

   public abstract static class BlockSelector {
      public Block field_151562_a = Blocks.air;
      public int selectedBlockMetaData;

      public abstract void selectBlocks(Random p_75062_1_, int p_75062_2_, int p_75062_3_, int p_75062_4_, boolean p_75062_5_);

      public Block func_151561_a() {
         return this.field_151562_a;
      }

      public int getSelectedBlockMetaData() {
         return this.selectedBlockMetaData;
      }
   }
}
