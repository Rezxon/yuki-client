package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public class StructureStrongholdPieces {
   private static final StructureStrongholdPieces.PieceWeight[] pieceWeightArray = new StructureStrongholdPieces.PieceWeight[]{
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Straight.class, 40, 0),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Prison.class, 5, 5),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.LeftTurn.class, 20, 0),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.RightTurn.class, 20, 0),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.RoomCrossing.class, 10, 6),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.StairsStraight.class, 5, 5),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Stairs.class, 5, 5),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Crossing.class, 5, 4),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.ChestCorridor.class, 5, 4),
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.Library.class, 10, 2) {
         @Override
         public boolean canSpawnMoreStructuresOfType(int par1) {
            return super.canSpawnMoreStructuresOfType(par1) && par1 > 4;
         }
      },
      new StructureStrongholdPieces.PieceWeight(StructureStrongholdPieces.PortalRoom.class, 20, 1) {
         @Override
         public boolean canSpawnMoreStructuresOfType(int par1) {
            return super.canSpawnMoreStructuresOfType(par1) && par1 > 5;
         }
      }
   };
   private static List structurePieceList;
   private static Class strongComponentType;
   public static int totalWeight;
   private static final StructureStrongholdPieces.Stones strongholdStones = new StructureStrongholdPieces.Stones(null);

   public static void registerStrongholdPieces() {
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.ChestCorridor.class, "SHCC");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Corridor.class, "SHFC");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Crossing.class, "SH5C");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.LeftTurn.class, "SHLT");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Library.class, "SHLi");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.PortalRoom.class, "SHPR");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Prison.class, "SHPH");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.RightTurn.class, "SHRT");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.RoomCrossing.class, "SHRC");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Stairs.class, "SHSD");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Stairs2.class, "SHStart");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.Straight.class, "SHS");
      MapGenStructureIO.registerStructureComponent(StructureStrongholdPieces.StairsStraight.class, "SHSSD");
   }

   public static void prepareStructurePieces() {
      structurePieceList = new ArrayList();

      for (StructureStrongholdPieces.PieceWeight var3 : pieceWeightArray) {
         var3.instancesSpawned = 0;
         structurePieceList.add(var3);
      }

      strongComponentType = null;
   }

   private static boolean canAddStructurePieces() {
      boolean var0 = false;
      totalWeight = 0;

      for (StructureStrongholdPieces.PieceWeight var1 : (Iterable<StructureStrongholdPieces.PieceWeight>)(Iterable)structurePieceList) {
         if (var1.instancesLimit > 0 && var1.instancesSpawned < var1.instancesLimit) {
            var0 = true;
         }

         totalWeight = totalWeight + var1.pieceWeight;
      }

      return var0;
   }

   private static StructureStrongholdPieces.Stronghold getStrongholdComponentFromWeightedPiece(
      Class par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      Object var8 = null;
      if (par1 == StructureStrongholdPieces.Straight.class) {
         var8 = StructureStrongholdPieces.Straight.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.Prison.class) {
         var8 = StructureStrongholdPieces.Prison.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.LeftTurn.class) {
         var8 = StructureStrongholdPieces.LeftTurn.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.RightTurn.class) {
         var8 = StructureStrongholdPieces.RightTurn.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.RoomCrossing.class) {
         var8 = StructureStrongholdPieces.RoomCrossing.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.StairsStraight.class) {
         var8 = StructureStrongholdPieces.StairsStraight.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.Stairs.class) {
         var8 = StructureStrongholdPieces.Stairs.getStrongholdStairsComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.Crossing.class) {
         var8 = StructureStrongholdPieces.Crossing.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.ChestCorridor.class) {
         var8 = StructureStrongholdPieces.ChestCorridor.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.Library.class) {
         var8 = StructureStrongholdPieces.Library.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      } else if (par1 == StructureStrongholdPieces.PortalRoom.class) {
         var8 = StructureStrongholdPieces.PortalRoom.findValidPlacement(par2, par3, par4, par5, par6, par7, par8);
      }

      return (StructureStrongholdPieces.Stronghold)var8;
   }

   private static StructureStrongholdPieces.Stronghold getNextComponent(
      StructureStrongholdPieces.Stairs2 par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      if (!canAddStructurePieces()) {
         return null;
      } else {
         if (strongComponentType != null) {
            StructureStrongholdPieces.Stronghold var8 = getStrongholdComponentFromWeightedPiece(strongComponentType, par2, par3, par4, par5, par6, par7, par8);
            strongComponentType = null;
            if (var8 != null) {
               return var8;
            }
         }

         int var13 = 0;

         while (var13 < 5) {
            var13++;
            int var9 = par3.nextInt(totalWeight);

            for (StructureStrongholdPieces.PieceWeight var11 : (Iterable<StructureStrongholdPieces.PieceWeight>)(Iterable)structurePieceList) {
               var9 -= var11.pieceWeight;
               if (var9 < 0) {
                  if (!var11.canSpawnMoreStructuresOfType(par8) || var11 == par1.strongholdPieceWeight) {
                     break;
                  }

                  StructureStrongholdPieces.Stronghold var12 = getStrongholdComponentFromWeightedPiece(
                     var11.pieceClass, par2, par3, par4, par5, par6, par7, par8
                  );
                  if (var12 != null) {
                     var11.instancesSpawned++;
                     par1.strongholdPieceWeight = var11;
                     if (!var11.canSpawnMoreStructures()) {
                        structurePieceList.remove(var11);
                     }

                     return var12;
                  }
               }
            }
         }

         StructureBoundingBox var14 = StructureStrongholdPieces.Corridor.func_74992_a(par2, par3, par4, par5, par6, par7);
         return var14 != null && var14.minY > 1 ? new StructureStrongholdPieces.Corridor(par8, par3, var14, par7) : null;
      }
   }

   private static StructureComponent getNextValidComponent(
      StructureStrongholdPieces.Stairs2 par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      if (par8 > 50) {
         return null;
      } else if (Math.abs(par4 - par1.getBoundingBox().minX) <= 112 && Math.abs(par6 - par1.getBoundingBox().minZ) <= 112) {
         StructureStrongholdPieces.Stronghold var8 = getNextComponent(par1, par2, par3, par4, par5, par6, par7, par8 + 1);
         if (var8 != null) {
            par2.add(var8);
            par1.field_75026_c.add(var8);
         }

         return var8;
      } else {
         return null;
      }
   }

   public static class ChestCorridor extends StructureStrongholdPieces.Stronghold {
      private static final WeightedRandomChestContent[] strongholdChestContents = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.ender_pearl, 0, 1, 1, 10),
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5),
         new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor9, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor8, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor10, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor11, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item29, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item30, 0, 1, 1, 1)
      };
      private boolean hasMadeChest;

      public ChestCorridor() {
      }

      public ChestCorridor(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Chest", this.hasMadeChest);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.hasMadeChest = var1.getBoolean("Chest");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
      }

      public static StructureStrongholdPieces.ChestCorridor findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 5, 5, 7, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.ChestCorridor(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 4, 4, 6, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 1, 0);
            this.placeDoor(par1, par2, par3, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 6);
            this.fillWithBlocks(par1, par3, 3, 1, 2, 3, 1, 4, Blocks.stonebrick, Blocks.stonebrick, false);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 5, 3, 1, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 5, 3, 1, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 5, 3, 2, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 5, 3, 2, 4, par3);

            for (int var4 = 2; var4 <= 4; var4++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 5, 2, 1, var4, par3);
            }

            if (!this.hasMadeChest) {
               int var7 = this.getYWithOffset(2);
               int var5 = this.getXWithOffset(3, 3);
               int var6 = this.getZWithOffset(3, 3);
               if (par3.isVecInside(var5, var7, var6)) {
                  this.hasMadeChest = true;
                  this.generateStructureChestContents(
                     par1,
                     par3,
                     par2,
                     3,
                     2,
                     3,
                     WeightedRandomChestContent.func_92080_a(strongholdChestContents, Items.enchanted_book.func_92114_b(par2)),
                     2 + par2.nextInt(2)
                  );
               }
            }

            return true;
         }
      }
   }

   public static class Corridor extends StructureStrongholdPieces.Stronghold {
      private int field_74993_a;

      public Corridor() {
      }

      public Corridor(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
         this.field_74993_a = par4 != 2 && par4 != 0 ? par3.getXSize() : par3.getZSize();
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("Steps", this.field_74993_a);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_74993_a = var1.getInteger("Steps");
      }

      public static StructureBoundingBox func_74992_a(List par1, Random par2, int par3, int par4, int par5, int par6) {
         boolean var6 = true;
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 5, 5, 4, par6);
         StructureComponent var8 = StructureComponent.findIntersecting(par1, var7);
         if (var8 == null) {
            return null;
         } else {
            if (var8.getBoundingBox().minY == var7.minY) {
               for (int var9 = 3; var9 >= 1; var9--) {
                  var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 5, 5, var9 - 1, par6);
                  if (!var8.getBoundingBox().intersectsWith(var7)) {
                     return StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 5, 5, var9, par6);
                  }
               }
            }

            return null;
         }
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            for (int var4 = 0; var4 < this.field_74993_a; var4++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 0, 0, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 0, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 2, 0, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 0, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 4, 0, var4, par3);

               for (int var5 = 1; var5 <= 3; var5++) {
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 0, var5, var4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, var5, var4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, var5, var4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 3, var5, var4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 4, var5, var4, par3);
               }

               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 0, 4, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 4, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 2, 4, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 4, var4, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 4, 4, var4, par3);
            }

            return true;
         }
      }
   }

   public static class Crossing extends StructureStrongholdPieces.Stronghold {
      private boolean field_74996_b;
      private boolean field_74997_c;
      private boolean field_74995_d;
      private boolean field_74999_h;

      public Crossing() {
      }

      public Crossing(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
         this.field_74996_b = par2.nextBoolean();
         this.field_74997_c = par2.nextBoolean();
         this.field_74995_d = par2.nextBoolean();
         this.field_74999_h = par2.nextInt(3) > 0;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("leftLow", this.field_74996_b);
         var1.setBoolean("leftHigh", this.field_74997_c);
         var1.setBoolean("rightLow", this.field_74995_d);
         var1.setBoolean("rightHigh", this.field_74999_h);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_74996_b = var1.getBoolean("leftLow");
         this.field_74997_c = var1.getBoolean("leftHigh");
         this.field_74995_d = var1.getBoolean("rightLow");
         this.field_74999_h = var1.getBoolean("rightHigh");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         int var4 = 3;
         int var5 = 5;
         if (this.coordBaseMode == 1 || this.coordBaseMode == 2) {
            var4 = 8 - var4;
            var5 = 8 - var5;
         }

         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 5, 1);
         if (this.field_74996_b) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)par1, par2, par3, var4, 1);
         }

         if (this.field_74997_c) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)par1, par2, par3, var5, 7);
         }

         if (this.field_74995_d) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)par1, par2, par3, var4, 1);
         }

         if (this.field_74999_h) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)par1, par2, par3, var5, 7);
         }
      }

      public static StructureStrongholdPieces.Crossing findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -4, -3, 0, 10, 9, 11, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.Crossing(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 9, 8, 10, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 4, 3, 0);
            if (this.field_74996_b) {
               this.fillWithBlocks(par1, par3, 0, 3, 1, 0, 5, 3, Blocks.air, Blocks.air, false);
            }

            if (this.field_74995_d) {
               this.fillWithBlocks(par1, par3, 9, 3, 1, 9, 5, 3, Blocks.air, Blocks.air, false);
            }

            if (this.field_74997_c) {
               this.fillWithBlocks(par1, par3, 0, 5, 7, 0, 7, 9, Blocks.air, Blocks.air, false);
            }

            if (this.field_74999_h) {
               this.fillWithBlocks(par1, par3, 9, 5, 7, 9, 7, 9, Blocks.air, Blocks.air, false);
            }

            this.fillWithBlocks(par1, par3, 5, 1, 10, 7, 3, 10, Blocks.air, Blocks.air, false);
            this.fillWithRandomizedBlocks(par1, par3, 1, 2, 1, 8, 2, 6, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 5, 4, 4, 9, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 8, 1, 5, 8, 4, 9, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 1, 4, 7, 3, 4, 9, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 1, 3, 5, 3, 3, 6, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithBlocks(par1, par3, 1, 3, 4, 3, 3, 4, Blocks.stone_slab, Blocks.stone_slab, false);
            this.fillWithBlocks(par1, par3, 1, 4, 6, 3, 4, 6, Blocks.stone_slab, Blocks.stone_slab, false);
            this.fillWithRandomizedBlocks(par1, par3, 5, 1, 7, 7, 1, 8, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithBlocks(par1, par3, 5, 1, 9, 7, 1, 9, Blocks.stone_slab, Blocks.stone_slab, false);
            this.fillWithBlocks(par1, par3, 5, 2, 7, 7, 2, 7, Blocks.stone_slab, Blocks.stone_slab, false);
            this.fillWithBlocks(par1, par3, 4, 5, 7, 4, 5, 9, Blocks.stone_slab, Blocks.stone_slab, false);
            this.fillWithBlocks(par1, par3, 8, 5, 7, 8, 5, 9, Blocks.stone_slab, Blocks.stone_slab, false);
            this.fillWithBlocks(par1, par3, 5, 5, 7, 7, 5, 9, Blocks.double_stone_slab, Blocks.double_stone_slab, false);
            this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 6, 5, 6, par3);
            return true;
         }
      }
   }

   public static class LeftTurn extends StructureStrongholdPieces.Stronghold {
      public LeftTurn() {
      }

      public LeftTurn(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         if (this.coordBaseMode != 2 && this.coordBaseMode != 3) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
         } else {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
         }
      }

      public static StructureStrongholdPieces.LeftTurn findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 5, 5, 5, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.LeftTurn(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 4, 4, 4, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 1, 0);
            if (this.coordBaseMode != 2 && this.coordBaseMode != 3) {
               this.fillWithBlocks(par1, par3, 4, 1, 1, 4, 3, 3, Blocks.air, Blocks.air, false);
            } else {
               this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 3, 3, Blocks.air, Blocks.air, false);
            }

            return true;
         }
      }
   }

   public static class Library extends StructureStrongholdPieces.Stronghold {
      private static final WeightedRandomChestContent[] strongholdLibraryChestContents = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.book, 0, 1, 3, 20),
         new WeightedRandomChestContent(Items.paper, 0, 2, 7, 20),
         new WeightedRandomChestContent(Items.map, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.compass, 0, 1, 1, 1)
      };
      private boolean isLargeRoom;

      public Library() {
      }

      public Library(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
         this.isLargeRoom = par3.getYSize() > 6;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Tall", this.isLargeRoom);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.isLargeRoom = var1.getBoolean("Tall");
      }

      public static StructureStrongholdPieces.Library findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -4, -1, 0, 14, 11, 15, par6);
         if (!canStrongholdGoDeeper(var7) || StructureComponent.findIntersecting(par1, var7) != null) {
            var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -4, -1, 0, 14, 6, 15, par6);
            if (!canStrongholdGoDeeper(var7) || StructureComponent.findIntersecting(par1, var7) != null) {
               return null;
            }
         }

         return new StructureStrongholdPieces.Library(par7, par2, var7, par6);
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            int var4 = 11;
            if (!this.isLargeRoom) {
               var4 = 6;
            }

            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 13, var4 - 1, 14, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 4, 1, 0);
            this.randomlyFillWithBlocks(par1, par3, par2, 1.3333334F * 0.0525F, 2, 1, 1, 11, 4, 13, Blocks.web, Blocks.web, false);
            boolean var5 = true;
            boolean var6 = true;

            for (int var7 = 1; var7 <= 13; var7++) {
               if ((var7 - 1) % 4 == 0) {
                  this.fillWithBlocks(par1, par3, 1, 1, var7, 1, 4, var7, Blocks.planks, Blocks.planks, false);
                  this.fillWithBlocks(par1, par3, 12, 1, var7, 12, 4, var7, Blocks.planks, Blocks.planks, false);
                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 3, var7, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 11, 3, var7, par3);
                  if (this.isLargeRoom) {
                     this.fillWithBlocks(par1, par3, 1, 6, var7, 1, 9, var7, Blocks.planks, Blocks.planks, false);
                     this.fillWithBlocks(par1, par3, 12, 6, var7, 12, 9, var7, Blocks.planks, Blocks.planks, false);
                  }
               } else {
                  this.fillWithBlocks(par1, par3, 1, 1, var7, 1, 4, var7, Blocks.bookshelf, Blocks.bookshelf, false);
                  this.fillWithBlocks(par1, par3, 12, 1, var7, 12, 4, var7, Blocks.bookshelf, Blocks.bookshelf, false);
                  if (this.isLargeRoom) {
                     this.fillWithBlocks(par1, par3, 1, 6, var7, 1, 9, var7, Blocks.bookshelf, Blocks.bookshelf, false);
                     this.fillWithBlocks(par1, par3, 12, 6, var7, 12, 9, var7, Blocks.bookshelf, Blocks.bookshelf, false);
                  }
               }
            }

            for (int var10 = 3; var10 < 12; var10 += 2) {
               this.fillWithBlocks(par1, par3, 3, 1, var10, 4, 3, var10, Blocks.bookshelf, Blocks.bookshelf, false);
               this.fillWithBlocks(par1, par3, 6, 1, var10, 7, 3, var10, Blocks.bookshelf, Blocks.bookshelf, false);
               this.fillWithBlocks(par1, par3, 9, 1, var10, 10, 3, var10, Blocks.bookshelf, Blocks.bookshelf, false);
            }

            if (this.isLargeRoom) {
               this.fillWithBlocks(par1, par3, 1, 5, 1, 3, 5, 13, Blocks.planks, Blocks.planks, false);
               this.fillWithBlocks(par1, par3, 10, 5, 1, 12, 5, 13, Blocks.planks, Blocks.planks, false);
               this.fillWithBlocks(par1, par3, 4, 5, 1, 9, 5, 2, Blocks.planks, Blocks.planks, false);
               this.fillWithBlocks(par1, par3, 4, 5, 12, 9, 5, 13, Blocks.planks, Blocks.planks, false);
               this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 9, 5, 11, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 5, 11, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 9, 5, 10, par3);
               this.fillWithBlocks(par1, par3, 3, 6, 2, 3, 6, 12, Blocks.fence, Blocks.fence, false);
               this.fillWithBlocks(par1, par3, 10, 6, 2, 10, 6, 10, Blocks.fence, Blocks.fence, false);
               this.fillWithBlocks(par1, par3, 4, 6, 2, 9, 6, 2, Blocks.fence, Blocks.fence, false);
               this.fillWithBlocks(par1, par3, 4, 6, 12, 8, 6, 12, Blocks.fence, Blocks.fence, false);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 9, 6, 11, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 8, 6, 11, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 9, 6, 10, par3);
               int var11 = this.getMetadataWithOffset(Blocks.ladder, 3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 1, 13, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 2, 13, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 3, 13, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 4, 13, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 5, 13, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 6, 13, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var11, 10, 7, 13, par3);
               int var8 = 7;
               int var9 = 7;
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 - 1, 9, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8, 9, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 - 1, 8, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8, 8, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 - 1, 7, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8, 7, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 - 2, 7, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 + 1, 7, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 - 1, 7, var9 - 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8 - 1, 7, var9 + 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8, 7, var9 - 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, var8, 7, var9 + 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, var8 - 2, 8, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, var8 + 1, 8, var9, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, var8 - 1, 8, var9 - 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, var8 - 1, 8, var9 + 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, var8, 8, var9 - 1, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, var8, 8, var9 + 1, par3);
            }

            this.generateStructureChestContents(
               par1,
               par3,
               par2,
               3,
               3,
               5,
               WeightedRandomChestContent.func_92080_a(strongholdLibraryChestContents, Items.enchanted_book.func_92112_a(par2, 1, 5, 2)),
               1 + par2.nextInt(4)
            );
            if (this.isLargeRoom) {
               this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 12, 9, 1, par3);
               this.generateStructureChestContents(
                  par1,
                  par3,
                  par2,
                  12,
                  8,
                  1,
                  WeightedRandomChestContent.func_92080_a(strongholdLibraryChestContents, Items.enchanted_book.func_92112_a(par2, 1, 5, 2)),
                  1 + par2.nextInt(4)
               );
            }

            return true;
         }
      }
   }

   public static class PieceWeight {
      public Class pieceClass;
      public final int pieceWeight;
      public int instancesSpawned;
      public int instancesLimit;

      public PieceWeight(Class par1, int par2, int par3) {
         this.pieceClass = par1;
         this.pieceWeight = par2;
         this.instancesLimit = par3;
      }

      public boolean canSpawnMoreStructuresOfType(int par1) {
         return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
      }

      public boolean canSpawnMoreStructures() {
         return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
      }
   }

   public static class PortalRoom extends StructureStrongholdPieces.Stronghold {
      private boolean hasSpawner;

      public PortalRoom() {
      }

      public PortalRoom(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Mob", this.hasSpawner);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.hasSpawner = var1.getBoolean("Mob");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         if (par1 != null) {
            ((StructureStrongholdPieces.Stairs2)par1).strongholdPortalRoom = this;
         }
      }

      public static StructureStrongholdPieces.PortalRoom findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -4, -1, 0, 11, 8, 16, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.PortalRoom(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 10, 7, 15, false, par2, StructureStrongholdPieces.strongholdStones);
         this.placeDoor(par1, par2, par3, StructureStrongholdPieces.Stronghold.Door.GRATES, 4, 1, 0);
         int var4 = 6;
         this.fillWithRandomizedBlocks(par1, par3, 1, var4, 1, 1, var4, 14, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 9, var4, 1, 9, var4, 14, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 2, var4, 1, 8, var4, 2, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 2, var4, 14, 8, var4, 14, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 1, 1, 1, 2, 1, 4, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 8, 1, 1, 9, 1, 4, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithBlocks(par1, par3, 1, 1, 1, 1, 1, 3, Blocks.flowing_lava, Blocks.flowing_lava, false);
         this.fillWithBlocks(par1, par3, 9, 1, 1, 9, 1, 3, Blocks.flowing_lava, Blocks.flowing_lava, false);
         this.fillWithRandomizedBlocks(par1, par3, 3, 1, 8, 7, 1, 12, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithBlocks(par1, par3, 4, 1, 9, 6, 1, 11, Blocks.flowing_lava, Blocks.flowing_lava, false);

         for (int var5 = 3; var5 < 14; var5 += 2) {
            this.fillWithBlocks(par1, par3, 0, 3, var5, 0, 4, var5, Blocks.iron_bars, Blocks.iron_bars, false);
            this.fillWithBlocks(par1, par3, 10, 3, var5, 10, 4, var5, Blocks.iron_bars, Blocks.iron_bars, false);
         }

         for (int var14 = 2; var14 < 9; var14 += 2) {
            this.fillWithBlocks(par1, par3, var14, 3, 15, var14, 4, 15, Blocks.iron_bars, Blocks.iron_bars, false);
         }

         int var15 = this.getMetadataWithOffset(Blocks.stone_brick_stairs, 3);
         this.fillWithRandomizedBlocks(par1, par3, 4, 1, 5, 6, 1, 7, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 4, 2, 6, 6, 2, 7, false, par2, StructureStrongholdPieces.strongholdStones);
         this.fillWithRandomizedBlocks(par1, par3, 4, 3, 7, 6, 3, 7, false, par2, StructureStrongholdPieces.strongholdStones);

         for (int var6 = 4; var6 <= 6; var6++) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_brick_stairs, var15, var6, 1, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_brick_stairs, var15, var6, 2, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_brick_stairs, var15, var6, 3, 6, par3);
         }

         int var16 = 2;
         int var7 = 0;
         int var8 = 3;
         int var9 = 1;
         switch (this.coordBaseMode) {
            case 0:
               var16 = 0;
               var7 = 2;
               break;
            case 1:
               var16 = 1;
               var7 = 3;
               var8 = 0;
               var9 = 2;
            case 2:
            default:
               break;
            case 3:
               var16 = 3;
               var7 = 1;
               var8 = 0;
               var9 = 2;
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var16 + (par2.nextFloat() > 49.5F * 0.018181818F ? 4 : 0), 4, 3, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var16 + (par2.nextFloat() > 1.1866666F * 0.75842696F ? 4 : 0), 5, 3, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var16 + (par2.nextFloat() > 1.0109589F * 0.8902439F ? 4 : 0), 6, 3, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var7 + (par2.nextFloat() > 0.6593407F * 1.3649999F ? 4 : 0), 4, 3, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var7 + (par2.nextFloat() > 0.8619718F * 1.0441177F ? 4 : 0), 5, 3, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var7 + (par2.nextFloat() > 2.1818182F * 0.41249996F ? 4 : 0), 6, 3, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var8 + (par2.nextFloat() > 1.9317073F * 0.4659091F ? 4 : 0), 3, 3, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var8 + (par2.nextFloat() > 1.2681818F * 0.7096774F ? 4 : 0), 3, 3, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var8 + (par2.nextFloat() > 0.8557376F * 1.0517242F ? 4 : 0), 3, 3, 11, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var9 + (par2.nextFloat() > 1.2857143F * 0.7F ? 4 : 0), 7, 3, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var9 + (par2.nextFloat() > 3.3749998F * 0.26666668F ? 4 : 0), 7, 3, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.end_portal_frame, var9 + (par2.nextFloat() > 0.098437496F * 9.142858F ? 4 : 0), 7, 3, 11, par3);
         if (!this.hasSpawner) {
            int var10 = this.getYWithOffset(3);
            int var11 = this.getXWithOffset(5, 6);
            int var12 = this.getZWithOffset(5, 6);
            if (par3.isVecInside(var11, var10, var12)) {
               this.hasSpawner = true;
               par1.setBlock(var11, var10, var12, Blocks.mob_spawner, 0, 2);
               TileEntityMobSpawner var13 = (TileEntityMobSpawner)par1.getTileEntity(var11, var10, var12);
               if (var13 != null) {
                  var13.func_145881_a().setEntityName("Silverfish");
               }
            }
         }

         return true;
      }
   }

   public static class Prison extends StructureStrongholdPieces.Stronghold {
      public Prison() {
      }

      public Prison(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
      }

      public static StructureStrongholdPieces.Prison findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 9, 5, 11, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.Prison(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 8, 4, 10, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 1, 0);
            this.fillWithBlocks(par1, par3, 1, 1, 10, 3, 3, 10, Blocks.air, Blocks.air, false);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 1, 4, 3, 1, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 3, 4, 3, 3, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 7, 4, 3, 7, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 9, 4, 3, 9, false, par2, StructureStrongholdPieces.strongholdStones);
            this.fillWithBlocks(par1, par3, 4, 1, 4, 4, 3, 6, Blocks.iron_bars, Blocks.iron_bars, false);
            this.fillWithBlocks(par1, par3, 5, 1, 5, 7, 3, 5, Blocks.iron_bars, Blocks.iron_bars, false);
            this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, 4, 3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, 4, 3, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.iron_door, this.getMetadataWithOffset(Blocks.iron_door, 3), 4, 1, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.iron_door, this.getMetadataWithOffset(Blocks.iron_door, 3) + 8, 4, 2, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.iron_door, this.getMetadataWithOffset(Blocks.iron_door, 3), 4, 1, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.iron_door, this.getMetadataWithOffset(Blocks.iron_door, 3) + 8, 4, 2, 8, par3);
            return true;
         }
      }
   }

   public static class RightTurn extends StructureStrongholdPieces.LeftTurn {
      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         if (this.coordBaseMode != 2 && this.coordBaseMode != 3) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
         } else {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
         }
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 4, 4, 4, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 1, 0);
            if (this.coordBaseMode != 2 && this.coordBaseMode != 3) {
               this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 3, 3, Blocks.air, Blocks.air, false);
            } else {
               this.fillWithBlocks(par1, par3, 4, 1, 1, 4, 3, 3, Blocks.air, Blocks.air, false);
            }

            return true;
         }
      }
   }

   public static class RoomCrossing extends StructureStrongholdPieces.Stronghold {
      private static final WeightedRandomChestContent[] strongholdRoomCrossingChestContents = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5),
         new WeightedRandomChestContent(Items.coal, 0, 3, 8, 10),
         new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 1)
      };
      public int roomType;

      public RoomCrossing() {
      }

      public RoomCrossing(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
         this.roomType = par2.nextInt(5);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("Type", this.roomType);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.roomType = var1.getInteger("Type");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 4, 1);
         this.getNextComponentX((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 4);
         this.getNextComponentZ((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 4);
      }

      public static StructureStrongholdPieces.RoomCrossing findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -4, -1, 0, 11, 7, 11, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.RoomCrossing(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 10, 6, 10, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 4, 1, 0);
            this.fillWithBlocks(par1, par3, 4, 1, 10, 6, 3, 10, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(par1, par3, 0, 1, 4, 0, 3, 6, Blocks.air, Blocks.air, false);
            this.fillWithBlocks(par1, par3, 10, 1, 4, 10, 3, 6, Blocks.air, Blocks.air, false);
            switch (this.roomType) {
               case 0:
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 5, 1, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 5, 2, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 5, 3, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 4, 3, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 6, 3, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 5, 3, 4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 5, 3, 6, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 4, 1, 4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 4, 1, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 4, 1, 6, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 6, 1, 4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 6, 1, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 6, 1, 6, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 5, 1, 4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 5, 1, 6, par3);
                  break;
               case 1:
                  for (int var8 = 0; var8 < 5; var8++) {
                     this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 1, 3 + var8, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 7, 1, 3 + var8, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3 + var8, 1, 3, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3 + var8, 1, 7, par3);
                  }

                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 5, 1, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 5, 2, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 5, 3, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.flowing_water, 0, 5, 4, 5, par3);
                  break;
               case 2:
                  for (int var4 = 1; var4 <= 9; var4++) {
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 1, 3, var4, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 9, 3, var4, par3);
                  }

                  for (int var5 = 1; var5 <= 9; var5++) {
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, var5, 3, 1, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, var5, 3, 9, par3);
                  }

                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 5, 1, 4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 5, 1, 6, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 5, 3, 4, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 5, 3, 6, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 1, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 6, 1, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 3, 5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 6, 3, 5, par3);

                  for (int var6 = 1; var6 <= 3; var6++) {
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, var6, 4, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 6, var6, 4, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, var6, 6, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 6, var6, 6, par3);
                  }

                  this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 5, 3, 5, par3);

                  for (int var7 = 2; var7 <= 8; var7++) {
                     this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 2, 3, var7, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 3, 3, var7, par3);
                     if (var7 <= 3 || var7 >= 7) {
                        this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 4, 3, var7, par3);
                        this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 5, 3, var7, par3);
                        this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 6, 3, var7, par3);
                     }

                     this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 7, 3, var7, par3);
                     this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 3, var7, par3);
                  }

                  this.placeBlockAtCurrentPosition(par1, Blocks.ladder, this.getMetadataWithOffset(Blocks.ladder, 4), 9, 1, 3, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.ladder, this.getMetadataWithOffset(Blocks.ladder, 4), 9, 2, 3, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.ladder, this.getMetadataWithOffset(Blocks.ladder, 4), 9, 3, 3, par3);
                  this.generateStructureChestContents(
                     par1,
                     par3,
                     par2,
                     3,
                     4,
                     8,
                     WeightedRandomChestContent.func_92080_a(strongholdRoomCrossingChestContents, Items.enchanted_book.func_92114_b(par2)),
                     1 + par2.nextInt(4)
                  );
            }

            return true;
         }
      }
   }

   public static class Stairs extends StructureStrongholdPieces.Stronghold {
      private boolean field_75024_a;

      public Stairs() {
      }

      public Stairs(int par1, Random par2, int par3, int par4) {
         super(par1);
         this.field_75024_a = true;
         this.coordBaseMode = par2.nextInt(4);
         this.field_143013_d = StructureStrongholdPieces.Stronghold.Door.OPENING;
         switch (this.coordBaseMode) {
            case 0:
            case 2:
               this.boundingBox = new StructureBoundingBox(par3, 64, par4, par3 + 5 - 1, 74, par4 + 5 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(par3, 64, par4, par3 + 5 - 1, 74, par4 + 5 - 1);
         }
      }

      public Stairs(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.field_75024_a = false;
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Source", this.field_75024_a);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_75024_a = var1.getBoolean("Source");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         if (this.field_75024_a) {
            StructureStrongholdPieces.strongComponentType = StructureStrongholdPieces.Crossing.class;
         }

         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
      }

      public static StructureStrongholdPieces.Stairs getStrongholdStairsComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -7, 0, 5, 11, 5, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.Stairs(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 4, 10, 4, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 7, 0);
            this.placeDoor(par1, par2, par3, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 4);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 2, 6, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 5, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 1, 6, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 5, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 4, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 1, 5, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 2, 4, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 3, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 3, 4, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 2, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 3, 3, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 2, 2, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 1, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 1, 2, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 1, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 0, 1, 1, 3, par3);
            return true;
         }
      }
   }

   public static class Stairs2 extends StructureStrongholdPieces.Stairs {
      public StructureStrongholdPieces.PieceWeight strongholdPieceWeight;
      public StructureStrongholdPieces.PortalRoom strongholdPortalRoom;
      public List field_75026_c = new ArrayList();

      public Stairs2() {
      }

      public Stairs2(int par1, Random par2, int par3, int par4) {
         super(0, par2, par3, par4);
      }

      @Override
      public ChunkPosition func_151553_a() {
         return this.strongholdPortalRoom != null ? this.strongholdPortalRoom.func_151553_a() : super.func_151553_a();
      }
   }

   public static class StairsStraight extends StructureStrongholdPieces.Stronghold {
      public StairsStraight() {
      }

      public StairsStraight(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
      }

      public static StructureStrongholdPieces.StairsStraight findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -7, 0, 5, 11, 8, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.StairsStraight(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 4, 10, 7, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 7, 0);
            this.placeDoor(par1, par2, par3, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 7);
            int var4 = this.getMetadataWithOffset(Blocks.stone_stairs, 2);

            for (int var5 = 0; var5 < 6; var5++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 1, 6 - var5, 1 + var5, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 2, 6 - var5, 1 + var5, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 3, 6 - var5, 1 + var5, par3);
               if (var5 < 5) {
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 1, 5 - var5, 1 + var5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 2, 5 - var5, 1 + var5, par3);
                  this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, 3, 5 - var5, 1 + var5, par3);
               }
            }

            return true;
         }
      }
   }

   public static class Stones extends StructureComponent.BlockSelector {
      private Stones() {
      }

      @Override
      public void selectBlocks(Random par1, int par2, int par3, int par4, boolean par5) {
         if (par5) {
            this.field_151562_a = Blocks.stonebrick;
            float var6 = par1.nextFloat();
            if (var6 < 0.3207547F * 0.62352943F) {
               this.selectedBlockMetaData = 2;
            } else if (var6 < 0.5344828F * 0.9354839F) {
               this.selectedBlockMetaData = 1;
            } else if (var6 < 0.29508197F * 1.8638889F) {
               this.field_151562_a = Blocks.monster_egg;
               this.selectedBlockMetaData = 2;
            } else {
               this.selectedBlockMetaData = 0;
            }
         } else {
            this.field_151562_a = Blocks.air;
            this.selectedBlockMetaData = 0;
         }
      }

      public Stones(Object par1) {
         this();
      }
   }

   public static class Straight extends StructureStrongholdPieces.Stronghold {
      private boolean expandsX;
      private boolean expandsZ;

      public Straight() {
      }

      public Straight(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.field_143013_d = this.getRandomDoor(par2);
         this.boundingBox = par3;
         this.expandsX = par2.nextInt(2) == 0;
         this.expandsZ = par2.nextInt(2) == 0;
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Left", this.expandsX);
         var1.setBoolean("Right", this.expandsZ);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.expandsX = var1.getBoolean("Left");
         this.expandsZ = var1.getBoolean("Right");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 1);
         if (this.expandsX) {
            this.getNextComponentX((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 2);
         }

         if (this.expandsZ) {
            this.getNextComponentZ((StructureStrongholdPieces.Stairs2)par1, par2, par3, 1, 2);
         }
      }

      public static StructureStrongholdPieces.Straight findValidPlacement(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -1, 0, 5, 5, 7, par6);
         return canStrongholdGoDeeper(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureStrongholdPieces.Straight(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.isLiquidInStructureBoundingBox(par1, par3)) {
            return false;
         } else {
            this.fillWithRandomizedBlocks(par1, par3, 0, 0, 0, 4, 4, 6, true, par2, StructureStrongholdPieces.strongholdStones);
            this.placeDoor(par1, par2, par3, this.field_143013_d, 1, 1, 0);
            this.placeDoor(par1, par2, par3, StructureStrongholdPieces.Stronghold.Door.OPENING, 1, 1, 6);
            this.func_151552_a(par1, par3, par2, 0.14081633F * 0.71014494F, 1, 2, 1, Blocks.torch, 0);
            this.func_151552_a(par1, par3, par2, 1.7307693F * 0.057777777F, 3, 2, 1, Blocks.torch, 0);
            this.func_151552_a(par1, par3, par2, 0.4090909F * 0.24444444F, 1, 2, 5, Blocks.torch, 0);
            this.func_151552_a(par1, par3, par2, 99.0F * 0.001010101F, 3, 2, 5, Blocks.torch, 0);
            if (this.expandsX) {
               this.fillWithBlocks(par1, par3, 0, 1, 2, 0, 3, 4, Blocks.air, Blocks.air, false);
            }

            if (this.expandsZ) {
               this.fillWithBlocks(par1, par3, 4, 1, 2, 4, 3, 4, Blocks.air, Blocks.air, false);
            }

            return true;
         }
      }
   }

   public abstract static class Stronghold extends StructureComponent {
      public StructureStrongholdPieces.Stronghold.Door field_143013_d = StructureStrongholdPieces.Stronghold.Door.OPENING;

      public Stronghold() {
      }

      public Stronghold(int par1) {
         super(par1);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         var1.setString("EntryDoor", this.field_143013_d.name());
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         this.field_143013_d = StructureStrongholdPieces.Stronghold.Door.valueOf(var1.getString("EntryDoor"));
      }

      public void placeDoor(World par1, Random par2, StructureBoundingBox par3, StructureStrongholdPieces.Stronghold.Door par4, int par5, int par6, int par7) {
         switch (StructureStrongholdPieces.SwitchDoor.$SwitchMap$net$minecraft$world$gen$structure$StructureStrongholdPieces$Stronghold$Door[par4.ordinal()]) {
            case 1:
            default:
               this.fillWithBlocks(par1, par3, par5, par6, par7, par5 + 3 - 1, par6 + 3 - 1, par7, Blocks.air, Blocks.air, false);
               break;
            case 2:
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 1, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 2, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 2, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 2, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.wooden_door, 0, par5 + 1, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.wooden_door, 8, par5 + 1, par6 + 1, par7, par3);
               break;
            case 3:
               this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, par5 + 1, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, par5 + 1, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5 + 1, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5 + 2, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5 + 2, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, par5 + 2, par6, par7, par3);
               break;
            case 4:
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 1, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 2, par6 + 2, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 2, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 0, par5 + 2, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_door, 0, par5 + 1, par6, par7, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.iron_door, 8, par5 + 1, par6 + 1, par7, par3);
               this.placeBlockAtCurrentPosition(
                  par1, Blocks.stone_button, this.getMetadataWithOffset(Blocks.stone_button, 4), par5 + 2, par6 + 1, par7 + 1, par3
               );
               this.placeBlockAtCurrentPosition(
                  par1, Blocks.stone_button, this.getMetadataWithOffset(Blocks.stone_button, 3), par5 + 2, par6 + 1, par7 - 1, par3
               );
         }
      }

      public StructureStrongholdPieces.Stronghold.Door getRandomDoor(Random par1) {
         int var2 = par1.nextInt(5);
         switch (var2) {
            case 0:
            case 1:
            default:
               return StructureStrongholdPieces.Stronghold.Door.OPENING;
            case 2:
               return StructureStrongholdPieces.Stronghold.Door.WOOD_DOOR;
            case 3:
               return StructureStrongholdPieces.Stronghold.Door.GRATES;
            case 4:
               return StructureStrongholdPieces.Stronghold.Door.IRON_DOOR;
         }
      }

      public StructureComponent getNextComponentNormal(StructureStrongholdPieces.Stairs2 par1, List par2, Random par3, int par4, int par5) {
         switch (this.coordBaseMode) {
            case 0:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.minX + par4,
                  this.boundingBox.minY + par5,
                  this.boundingBox.maxZ + 1,
                  this.coordBaseMode,
                  this.getComponentType()
               );
            case 1:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + par5,
                  this.boundingBox.minZ + par4,
                  this.coordBaseMode,
                  this.getComponentType()
               );
            case 2:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.minX + par4,
                  this.boundingBox.minY + par5,
                  this.boundingBox.minZ - 1,
                  this.coordBaseMode,
                  this.getComponentType()
               );
            case 3:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + par5,
                  this.boundingBox.minZ + par4,
                  this.coordBaseMode,
                  this.getComponentType()
               );
            default:
               return null;
         }
      }

      public StructureComponent getNextComponentX(StructureStrongholdPieces.Stairs2 par1, List par2, Random par3, int par4, int par5) {
         switch (this.coordBaseMode) {
            case 0:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 1, this.getComponentType()
               );
            case 1:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.minZ - 1, 2, this.getComponentType()
               );
            case 2:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 1, this.getComponentType()
               );
            case 3:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.minZ - 1, 2, this.getComponentType()
               );
            default:
               return null;
         }
      }

      public StructureComponent getNextComponentZ(StructureStrongholdPieces.Stairs2 par1, List par2, Random par3, int par4, int par5) {
         switch (this.coordBaseMode) {
            case 0:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 3, this.getComponentType()
               );
            case 1:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.maxZ + 1, 0, this.getComponentType()
               );
            case 2:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 3, this.getComponentType()
               );
            case 3:
               return StructureStrongholdPieces.getNextValidComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.maxZ + 1, 0, this.getComponentType()
               );
            default:
               return null;
         }
      }

      public static boolean canStrongholdGoDeeper(StructureBoundingBox par1) {
         return par1 != null && par1.minY > 10;
      }

      public static enum Door {
         OPENING("OPENING", 0),
         WOOD_DOOR("WOOD_DOOR", 1),
         GRATES("GRATES", 2),
         IRON_DOOR("IRON_DOOR", 3);

         private static final StructureStrongholdPieces.Stronghold.Door[] $VALUES = new StructureStrongholdPieces.Stronghold.Door[]{
            OPENING, WOOD_DOOR, GRATES, IRON_DOOR
         };
         private static final StructureStrongholdPieces.Stronghold.Door[] $VALUES_2 = new StructureStrongholdPieces.Stronghold.Door[]{
            OPENING, WOOD_DOOR, GRATES, IRON_DOOR
         };

         private Door(String par3, int par4) {
         }
      }
   }

   public static final class SwitchDoor {
      public static final int[] $SwitchMap$net$minecraft$world$gen$structure$StructureStrongholdPieces$Stronghold$Door = new int[StructureStrongholdPieces.Stronghold.Door.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$world$gen$structure$StructureStrongholdPieces$Stronghold$Door[StructureStrongholdPieces.Stronghold.Door.OPENING.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            $SwitchMap$net$minecraft$world$gen$structure$StructureStrongholdPieces$Stronghold$Door[StructureStrongholdPieces.Stronghold.Door.WOOD_DOOR
               .ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            $SwitchMap$net$minecraft$world$gen$structure$StructureStrongholdPieces$Stronghold$Door[StructureStrongholdPieces.Stronghold.Door.GRATES.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$world$gen$structure$StructureStrongholdPieces$Stronghold$Door[StructureStrongholdPieces.Stronghold.Door.IRON_DOOR
               .ordinal()] = 4;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
