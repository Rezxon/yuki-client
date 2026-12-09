package net.minecraft.world.gen.structure;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureMineshaftPieces {
   private static final WeightedRandomChestContent[] mineshaftChestContents = new WeightedRandomChestContent[]{
      new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
      new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
      new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5),
      new WeightedRandomChestContent(Items.dye, 4, 4, 9, 5),
      new WeightedRandomChestContent(Items.diamond, 0, 1, 2, 3),
      new WeightedRandomChestContent(Items.coal, 0, 3, 8, 10),
      new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
      new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 1),
      new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.rail), 0, 4, 8, 1),
      new WeightedRandomChestContent(Items.item22, 0, 2, 4, 10),
      new WeightedRandomChestContent(Items.item21, 0, 2, 4, 10),
      new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
      new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1)
   };

   public static void registerStructurePieces() {
      MapGenStructureIO.registerStructureComponent(StructureMineshaftPieces.Corridor.class, "MSCorridor");
      MapGenStructureIO.registerStructureComponent(StructureMineshaftPieces.Cross.class, "MSCrossing");
      MapGenStructureIO.registerStructureComponent(StructureMineshaftPieces.Room.class, "MSRoom");
      MapGenStructureIO.registerStructureComponent(StructureMineshaftPieces.Stairs.class, "MSStairs");
   }

   private static StructureComponent getRandomComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
      int var7 = par2.nextInt(100);
      if (var7 >= 80) {
         StructureBoundingBox var8 = StructureMineshaftPieces.Cross.findValidPlacement(par1, par2, par3, par4, par5, par6);
         if (var8 != null) {
            return new StructureMineshaftPieces.Cross(par7, par2, var8, par6);
         }
      } else if (var7 >= 70) {
         StructureBoundingBox var9 = StructureMineshaftPieces.Stairs.findValidPlacement(par1, par2, par3, par4, par5, par6);
         if (var9 != null) {
            return new StructureMineshaftPieces.Stairs(par7, par2, var9, par6);
         }
      } else {
         StructureBoundingBox var10 = StructureMineshaftPieces.Corridor.findValidPlacement(par1, par2, par3, par4, par5, par6);
         if (var10 != null) {
            return new StructureMineshaftPieces.Corridor(par7, par2, var10, par6);
         }
      }

      return null;
   }

   private static StructureComponent getNextMineShaftComponent(
      StructureComponent par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      if (par8 > 8) {
         return null;
      } else if (Math.abs(par4 - par1.getBoundingBox().minX) <= 80 && Math.abs(par6 - par1.getBoundingBox().minZ) <= 80) {
         StructureComponent var8 = getRandomComponent(par2, par3, par4, par5, par6, par7, par8 + 1);
         if (var8 != null) {
            par2.add(var8);
            var8.buildComponent(par1, par2, par3);
         }

         return var8;
      } else {
         return null;
      }
   }

   public static class Corridor extends StructureComponent {
      private boolean hasRails;
      private boolean hasSpiders;
      private boolean spawnerPlaced;
      private int sectionCount;

      public Corridor() {
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         var1.setBoolean("hr", this.hasRails);
         var1.setBoolean("sc", this.hasSpiders);
         var1.setBoolean("hps", this.spawnerPlaced);
         var1.setInteger("Num", this.sectionCount);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         this.hasRails = var1.getBoolean("hr");
         this.hasSpiders = var1.getBoolean("sc");
         this.spawnerPlaced = var1.getBoolean("hps");
         this.sectionCount = var1.getInteger("Num");
      }

      public Corridor(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
         this.hasRails = par2.nextInt(3) == 0;
         this.hasSpiders = !this.hasRails && par2.nextInt(23) == 0;
         if (this.coordBaseMode != 2 && this.coordBaseMode != 0) {
            this.sectionCount = par3.getXSize() / 5;
         } else {
            this.sectionCount = par3.getZSize() / 5;
         }
      }

      public static StructureBoundingBox findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6) {
         StructureBoundingBox var6 = new StructureBoundingBox(par3, par4, par5, par3, par4 + 2, par5);

         int var7;
         for (var7 = par2.nextInt(3) + 2; var7 > 0; var7--) {
            int var8 = var7 * 5;
            switch (par6) {
               case 0:
                  var6.maxX = par3 + 2;
                  var6.maxZ = par5 + (var8 - 1);
                  break;
               case 1:
                  var6.minX = par3 - (var8 - 1);
                  var6.maxZ = par5 + 2;
                  break;
               case 2:
                  var6.maxX = par3 + 2;
                  var6.minZ = par5 - (var8 - 1);
                  break;
               case 3:
                  var6.maxX = par3 + (var8 - 1);
                  var6.maxZ = par5 + 2;
            }

            if (StructureComponent.findIntersecting(par1, var6) == null) {
               break;
            }
         }

         return var7 > 0 ? var6 : null;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         int var4 = this.getComponentType();
         int var5 = par3.nextInt(4);
         switch (this.coordBaseMode) {
            case 0:
               if (var5 <= 1) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.maxZ + 1, this.coordBaseMode, var4
                  );
               } else if (var5 == 2) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.maxZ - 3, 1, var4
                  );
               } else {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.maxZ - 3, 3, var4
                  );
               }
               break;
            case 1:
               if (var5 <= 1) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ, this.coordBaseMode, var4
                  );
               } else if (var5 == 2) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ - 1, 2, var4
                  );
               } else {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.maxZ + 1, 0, var4
                  );
               }
               break;
            case 2:
               if (var5 <= 1) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ - 1, this.coordBaseMode, var4
                  );
               } else if (var5 == 2) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ, 1, var4
                  );
               } else {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ, 3, var4
                  );
               }
               break;
            case 3:
               if (var5 <= 1) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ, this.coordBaseMode, var4
                  );
               } else if (var5 == 2) {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.maxX - 3, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.minZ - 1, 2, var4
                  );
               } else {
                  StructureMineshaftPieces.getNextMineShaftComponent(
                     par1, par2, par3, this.boundingBox.maxX - 3, this.boundingBox.minY - 1 + par3.nextInt(3), this.boundingBox.maxZ + 1, 0, var4
                  );
               }
         }

         if (var4 < 8) {
            if (this.coordBaseMode != 2 && this.coordBaseMode != 0) {
               for (int var8 = this.boundingBox.minX + 3; var8 + 3 <= this.boundingBox.maxX; var8 += 5) {
                  int var9 = par3.nextInt(5);
                  if (var9 == 0) {
                     StructureMineshaftPieces.getNextMineShaftComponent(par1, par2, par3, var8, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4 + 1);
                  } else if (var9 == 1) {
                     StructureMineshaftPieces.getNextMineShaftComponent(par1, par2, par3, var8, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4 + 1);
                  }
               }
            } else {
               for (int var6 = this.boundingBox.minZ + 3; var6 + 3 <= this.boundingBox.maxZ; var6 += 5) {
                  int var7 = par3.nextInt(5);
                  if (var7 == 0) {
                     StructureMineshaftPieces.getNextMineShaftComponent(par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY, var6, 1, var4 + 1);
                  } else if (var7 == 1) {
                     StructureMineshaftPieces.getNextMineShaftComponent(par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY, var6, 3, var4 + 1);
                  }
               }
            }
         }
      }

      @Override
      public boolean generateStructureChestContents(
         World par1, StructureBoundingBox par2, Random par3, int par4, int par5, int par6, WeightedRandomChestContent[] par7, int par8
      ) {
         int var9 = this.getXWithOffset(par4, par6);
         int var10 = this.getYWithOffset(par5);
         int var11 = this.getZWithOffset(par4, par6);
         if (par2.isVecInside(var9, var10, var11) && par1.a_(var9, var10, var11).getMaterial() == Material.air) {
            int var12 = par3.nextBoolean() ? 1 : 0;
            par1.setBlock(var9, var10, var11, Blocks.rail, this.getMetadataWithOffset(Blocks.rail, var12), 2);
            EntityMinecartChest var13 = new EntityMinecartChest(
               par1,
               (double)((float)var9 + 0.36309522F * 1.3770492F),
               (double)((float)var10 + 0.8021978F * 0.6232877F),
               (double)((float)var11 + 0.08450705F * 5.9166665F)
            );
            WeightedRandomChestContent.generateChestContents(par3, par7, var13, par8);
            par1.spawnEntityInWorld(var13);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            boolean var4 = false;
            boolean var5 = true;
            boolean var6 = false;
            boolean var7 = true;
            int var8 = this.sectionCount * 5 - 1;
            this.fillWithBlocks(par1, par3, 0, 0, 0, 2, 1, var8, Blocks.air, Blocks.air, false);
            this.randomlyFillWithBlocks(par1, par3, par2, 0.9489796F * 0.8430107F, 0, 2, 0, 2, 2, var8, Blocks.air, Blocks.air, false);
            if (this.hasSpiders) {
               this.randomlyFillWithBlocks(par1, par3, par2, 2.6969697F * 0.22247191F, 0, 0, 0, 2, 1, var8, Blocks.web, Blocks.air, false);
            }

            for (int var9 = 0; var9 < this.sectionCount; var9++) {
               int var10 = 2 + var9 * 5;
               this.fillWithBlocks(par1, par3, 0, 0, var10, 0, 1, var10, Blocks.fence, Blocks.air, false);
               this.fillWithBlocks(par1, par3, 2, 0, var10, 2, 1, var10, Blocks.fence, Blocks.air, false);
               if (par2.nextInt(4) == 0) {
                  this.fillWithBlocks(par1, par3, 0, 2, var10, 0, 2, var10, Blocks.planks, Blocks.air, false);
                  this.fillWithBlocks(par1, par3, 2, 2, var10, 2, 2, var10, Blocks.planks, Blocks.air, false);
               } else {
                  this.fillWithBlocks(par1, par3, 0, 2, var10, 2, 2, var10, Blocks.planks, Blocks.air, false);
               }

               this.func_151552_a(par1, par3, par2, 2.5263157F * 0.039583337F, 0, 2, var10 - 1, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 1.2857143F * 0.07777778F, 2, 2, var10 - 1, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 0.48214287F * 0.2074074F, 0, 2, var10 + 1, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 0.24324325F * 0.41111112F, 2, 2, var10 + 1, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 0.8877551F * 0.05632184F, 0, 2, var10 - 2, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 0.85F * 0.05882353F, 2, 2, var10 - 2, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 0.21304348F * 0.23469388F, 0, 2, var10 + 2, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 21.75F * 0.0022988506F, 2, 2, var10 + 2, Blocks.web, 0);
               this.func_151552_a(par1, par3, par2, 0.17884615F * 0.2795699F, 1, 2, var10 - 1, Blocks.torch, 0);
               this.func_151552_a(par1, par3, par2, 0.35714287F * 0.14F, 1, 2, var10 + 1, Blocks.torch, 0);
               if (par2.nextInt(100) == 0) {
                  this.generateStructureChestContents(
                     par1,
                     par3,
                     par2,
                     2,
                     0,
                     var10 - 1,
                     WeightedRandomChestContent.func_92080_a(StructureMineshaftPieces.mineshaftChestContents, Items.enchanted_book.func_92114_b(par2)),
                     3 + par2.nextInt(4)
                  );
               }

               if (par2.nextInt(100) == 0) {
                  this.generateStructureChestContents(
                     par1,
                     par3,
                     par2,
                     0,
                     0,
                     var10 + 1,
                     WeightedRandomChestContent.func_92080_a(StructureMineshaftPieces.mineshaftChestContents, Items.enchanted_book.func_92114_b(par2)),
                     3 + par2.nextInt(4)
                  );
               }

               if (this.hasSpiders && !this.spawnerPlaced) {
                  int var11 = this.getYWithOffset(0);
                  int var12 = var10 - 1 + par2.nextInt(3);
                  int var13 = this.getXWithOffset(1, var12);
                  var12 = this.getZWithOffset(1, var12);
                  if (par3.isVecInside(var13, var11, var12)) {
                     this.spawnerPlaced = true;
                     par1.setBlock(var13, var11, var12, Blocks.mob_spawner, 0, 2);
                     TileEntityMobSpawner var14 = (TileEntityMobSpawner)par1.getTileEntity(var13, var11, var12);
                     if (var14 != null) {
                        var14.func_145881_a().setEntityName("CaveSpider");
                     }
                  }
               }
            }

            for (int var15 = 0; var15 <= 2; var15++) {
               for (int var17 = 0; var17 <= var8; var17++) {
                  byte var18 = -1;
                  Block var21 = this.getBlockAtCurrentPosition(par1, var15, var18, var17, par3);
                  if (var21.getMaterial() == Material.air) {
                     byte var22 = -1;
                     this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, var15, var22, var17, par3);
                  }
               }
            }

            if (this.hasRails) {
               for (int var16 = 0; var16 <= var8; var16++) {
                  Block var19 = this.getBlockAtCurrentPosition(par1, 1, -1, var16, par3);
                  if (var19.getMaterial() != Material.air && var19.isFullBlock()) {
                     this.func_151552_a(par1, par3, par2, 1.7142857F * 0.40833333F, 1, 0, var16, Blocks.rail, this.getMetadataWithOffset(Blocks.rail, 0));
                  }
               }
            }

            return true;
         }
      }
   }

   public static class Cross extends StructureComponent {
      private int corridorDirection;
      private boolean isMultipleFloors;

      public Cross() {
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         var1.setBoolean("tf", this.isMultipleFloors);
         var1.setInteger("D", this.corridorDirection);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         this.isMultipleFloors = var1.getBoolean("tf");
         this.corridorDirection = var1.getInteger("D");
      }

      public Cross(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.corridorDirection = par4;
         this.boundingBox = par3;
         this.isMultipleFloors = par3.getYSize() > 3;
      }

      public static StructureBoundingBox findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6) {
         StructureBoundingBox var6 = new StructureBoundingBox(par3, par4, par5, par3, par4 + 2, par5);
         if (par2.nextInt(4) == 0) {
            var6.maxY += 4;
         }

         switch (par6) {
            case 0:
               var6.minX = par3 - 1;
               var6.maxX = par3 + 3;
               var6.maxZ = par5 + 4;
               break;
            case 1:
               var6.minX = par3 - 4;
               var6.minZ = par5 - 1;
               var6.maxZ = par5 + 3;
               break;
            case 2:
               var6.minX = par3 - 1;
               var6.maxX = par3 + 3;
               var6.minZ = par5 - 4;
               break;
            case 3:
               var6.maxX = par3 + 4;
               var6.minZ = par5 - 1;
               var6.maxZ = par5 + 3;
         }

         return StructureComponent.findIntersecting(par1, var6) != null ? null : var6;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         int var4 = this.getComponentType();
         switch (this.corridorDirection) {
            case 0:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 1, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 3, var4
               );
               break;
            case 1:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 1, var4
               );
               break;
            case 2:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 1, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 3, var4
               );
               break;
            case 3:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4
               );
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, 3, var4
               );
         }

         if (this.isMultipleFloors) {
            if (par3.nextBoolean()) {
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ - 1, 2, var4
               );
            }

            if (par3.nextBoolean()) {
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, 1, var4
               );
            }

            if (par3.nextBoolean()) {
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, 3, var4
               );
            }

            if (par3.nextBoolean()) {
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.maxZ + 1, 0, var4
               );
            }
         }
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            if (this.isMultipleFloors) {
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX + 1,
                  this.boundingBox.minY,
                  this.boundingBox.minZ,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.minY + 3 - 1,
                  this.boundingBox.maxZ,
                  Blocks.air,
                  Blocks.air,
                  false
               );
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX,
                  this.boundingBox.minY,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX,
                  this.boundingBox.minY + 3 - 1,
                  this.boundingBox.maxZ - 1,
                  Blocks.air,
                  Blocks.air,
                  false
               );
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX + 1,
                  this.boundingBox.maxY - 2,
                  this.boundingBox.minZ,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ,
                  Blocks.air,
                  Blocks.air,
                  false
               );
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX,
                  this.boundingBox.maxY - 2,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ - 1,
                  Blocks.air,
                  Blocks.air,
                  false
               );
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX + 1,
                  this.boundingBox.minY + 3,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.minY + 3,
                  this.boundingBox.maxZ - 1,
                  Blocks.air,
                  Blocks.air,
                  false
               );
            } else {
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX + 1,
                  this.boundingBox.minY,
                  this.boundingBox.minZ,
                  this.boundingBox.maxX - 1,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ,
                  Blocks.air,
                  Blocks.air,
                  false
               );
               this.fillWithBlocks(
                  par1,
                  par3,
                  this.boundingBox.minX,
                  this.boundingBox.minY,
                  this.boundingBox.minZ + 1,
                  this.boundingBox.maxX,
                  this.boundingBox.maxY,
                  this.boundingBox.maxZ - 1,
                  Blocks.air,
                  Blocks.air,
                  false
               );
            }

            this.fillWithBlocks(
               par1,
               par3,
               this.boundingBox.minX + 1,
               this.boundingBox.minY,
               this.boundingBox.minZ + 1,
               this.boundingBox.minX + 1,
               this.boundingBox.maxY,
               this.boundingBox.minZ + 1,
               Blocks.planks,
               Blocks.air,
               false
            );
            this.fillWithBlocks(
               par1,
               par3,
               this.boundingBox.minX + 1,
               this.boundingBox.minY,
               this.boundingBox.maxZ - 1,
               this.boundingBox.minX + 1,
               this.boundingBox.maxY,
               this.boundingBox.maxZ - 1,
               Blocks.planks,
               Blocks.air,
               false
            );
            this.fillWithBlocks(
               par1,
               par3,
               this.boundingBox.maxX - 1,
               this.boundingBox.minY,
               this.boundingBox.minZ + 1,
               this.boundingBox.maxX - 1,
               this.boundingBox.maxY,
               this.boundingBox.minZ + 1,
               Blocks.planks,
               Blocks.air,
               false
            );
            this.fillWithBlocks(
               par1,
               par3,
               this.boundingBox.maxX - 1,
               this.boundingBox.minY,
               this.boundingBox.maxZ - 1,
               this.boundingBox.maxX - 1,
               this.boundingBox.maxY,
               this.boundingBox.maxZ - 1,
               Blocks.planks,
               Blocks.air,
               false
            );

            for (int var4 = this.boundingBox.minX; var4 <= this.boundingBox.maxX; var4++) {
               for (int var5 = this.boundingBox.minZ; var5 <= this.boundingBox.maxZ; var5++) {
                  if (this.getBlockAtCurrentPosition(par1, var4, this.boundingBox.minY - 1, var5, par3).getMaterial() == Material.air) {
                     this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, var4, this.boundingBox.minY - 1, var5, par3);
                  }
               }
            }

            return true;
         }
      }
   }

   public static class Room extends StructureComponent {
      private List roomsLinkedToTheRoom = new LinkedList();

      public Room() {
      }

      public Room(int par1, Random par2, int par3, int par4) {
         super(par1);
         this.boundingBox = new StructureBoundingBox(par3, 50, par4, par3 + 7 + par2.nextInt(6), 54 + par2.nextInt(6), par4 + 7 + par2.nextInt(6));
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         int var4 = this.getComponentType();
         int var5 = this.boundingBox.getYSize() - 3 - 1;
         if (var5 <= 0) {
            var5 = 1;
         }

         int var6 = 0;

         while (var6 < this.boundingBox.getXSize()) {
            var6 += par3.nextInt(this.boundingBox.getXSize());
            if (var6 + 3 > this.boundingBox.getXSize()) {
               break;
            }

            StructureComponent var7 = StructureMineshaftPieces.getNextMineShaftComponent(
               par1, par2, par3, this.boundingBox.minX + var6, this.boundingBox.minY + par3.nextInt(var5) + 1, this.boundingBox.minZ - 1, 2, var4
            );
            if (var7 != null) {
               StructureBoundingBox var8 = var7.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(var8.minX, var8.minY, this.boundingBox.minZ, var8.maxX, var8.maxY, this.boundingBox.minZ + 1));
            }

            var6 += 4;
         }

         var6 = 0;

         while (var6 < this.boundingBox.getXSize()) {
            var6 += par3.nextInt(this.boundingBox.getXSize());
            if (var6 + 3 > this.boundingBox.getXSize()) {
               break;
            }

            StructureComponent var16 = StructureMineshaftPieces.getNextMineShaftComponent(
               par1, par2, par3, this.boundingBox.minX + var6, this.boundingBox.minY + par3.nextInt(var5) + 1, this.boundingBox.maxZ + 1, 0, var4
            );
            if (var16 != null) {
               StructureBoundingBox var19 = var16.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(var19.minX, var19.minY, this.boundingBox.maxZ - 1, var19.maxX, var19.maxY, this.boundingBox.maxZ));
            }

            var6 += 4;
         }

         var6 = 0;

         while (var6 < this.boundingBox.getZSize()) {
            var6 += par3.nextInt(this.boundingBox.getZSize());
            if (var6 + 3 > this.boundingBox.getZSize()) {
               break;
            }

            StructureComponent var17 = StructureMineshaftPieces.getNextMineShaftComponent(
               par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par3.nextInt(var5) + 1, this.boundingBox.minZ + var6, 1, var4
            );
            if (var17 != null) {
               StructureBoundingBox var20 = var17.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(this.boundingBox.minX, var20.minY, var20.minZ, this.boundingBox.minX + 1, var20.maxY, var20.maxZ));
            }

            var6 += 4;
         }

         var6 = 0;

         while (var6 < this.boundingBox.getZSize()) {
            var6 += par3.nextInt(this.boundingBox.getZSize());
            if (var6 + 3 > this.boundingBox.getZSize()) {
               break;
            }

            StructureComponent var18 = StructureMineshaftPieces.getNextMineShaftComponent(
               par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par3.nextInt(var5) + 1, this.boundingBox.minZ + var6, 3, var4
            );
            if (var18 != null) {
               StructureBoundingBox var21 = var18.getBoundingBox();
               this.roomsLinkedToTheRoom
                  .add(new StructureBoundingBox(this.boundingBox.maxX - 1, var21.minY, var21.minZ, this.boundingBox.maxX, var21.maxY, var21.maxZ));
            }

            var6 += 4;
         }
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithBlocks(
               par1,
               par3,
               this.boundingBox.minX,
               this.boundingBox.minY,
               this.boundingBox.minZ,
               this.boundingBox.maxX,
               this.boundingBox.minY,
               this.boundingBox.maxZ,
               Blocks.dirt,
               Blocks.air,
               true
            );
            this.fillWithBlocks(
               par1,
               par3,
               this.boundingBox.minX,
               this.boundingBox.minY + 1,
               this.boundingBox.minZ,
               this.boundingBox.maxX,
               Math.min(this.boundingBox.minY + 3, this.boundingBox.maxY),
               this.boundingBox.maxZ,
               Blocks.air,
               Blocks.air,
               false
            );

            for (StructureBoundingBox var5 : (Iterable<StructureBoundingBox>)(Iterable)this.roomsLinkedToTheRoom) {
               this.fillWithBlocks(par1, par3, var5.minX, var5.maxY - 2, var5.minZ, var5.maxX, var5.maxY, var5.maxZ, Blocks.air, Blocks.air, false);
            }

            this.func_151547_a(
               par1,
               par3,
               this.boundingBox.minX,
               this.boundingBox.minY + 4,
               this.boundingBox.minZ,
               this.boundingBox.maxX,
               this.boundingBox.maxY,
               this.boundingBox.maxZ,
               Blocks.air,
               false
            );
            return true;
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         NBTTagList var2 = new NBTTagList();

         for (StructureBoundingBox var4 : (Iterable<StructureBoundingBox>)(Iterable)this.roomsLinkedToTheRoom) {
            var2.appendTag(var4.func_151535_h());
         }

         var1.setTag("Entrances", var2);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         NBTTagList var2 = var1.getTagList("Entrances", 11);

         for (int var3 = 0; var3 < var2.tagCount(); var3++) {
            this.roomsLinkedToTheRoom.add(new StructureBoundingBox(var2.getIntArrayAt(var3)));
         }
      }
   }

   public static class Stairs extends StructureComponent {
      public Stairs() {
      }

      public Stairs(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
      }

      public static StructureBoundingBox findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6) {
         StructureBoundingBox var6 = new StructureBoundingBox(par3, par4 - 5, par5, par3, par4 + 2, par5);
         switch (par6) {
            case 0:
               var6.maxX = par3 + 2;
               var6.maxZ = par5 + 8;
               break;
            case 1:
               var6.minX = par3 - 8;
               var6.maxZ = par5 + 2;
               break;
            case 2:
               var6.maxX = par3 + 2;
               var6.minZ = par5 - 8;
               break;
            case 3:
               var6.maxX = par3 + 8;
               var6.maxZ = par5 + 2;
         }

         return StructureComponent.findIntersecting(par1, var6) != null ? null : var6;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         int var4 = this.getComponentType();
         switch (this.coordBaseMode) {
            case 0:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.maxZ + 1, 0, var4
               );
               break;
            case 1:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ, 1, var4
               );
               break;
            case 2:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ - 1, 2, var4
               );
               break;
            case 3:
               StructureMineshaftPieces.getNextMineShaftComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ, 3, var4
               );
         }
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithBlocks(par1, par3, 0, 5, 0, 2, 7, 1, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(par1, par3, 0, 0, 7, 2, 2, 8, Blocks.air, Blocks.air, false);

            for (int var4 = 0; var4 < 5; var4++) {
               this.fillWithBlocks(par1, par3, 0, 5 - var4 - (var4 < 4 ? 1 : 0), 2 + var4, 2, 7 - var4, 2 + var4, Blocks.air, Blocks.air, false);
            }

            return true;
         }
      }
   }
}
