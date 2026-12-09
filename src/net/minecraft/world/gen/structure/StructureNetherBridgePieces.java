package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class StructureNetherBridgePieces {
   private static final StructureNetherBridgePieces.PieceWeight[] primaryComponents = new StructureNetherBridgePieces.PieceWeight[]{
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Straight.class, 30, 0, true),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Crossing3.class, 10, 4),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Crossing.class, 10, 4),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Stairs.class, 10, 3),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Throne.class, 5, 2),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Entrance.class, 5, 1)
   };
   private static final StructureNetherBridgePieces.PieceWeight[] secondaryComponents = new StructureNetherBridgePieces.PieceWeight[]{
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Corridor5.class, 25, 0, true),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Crossing2.class, 15, 5),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Corridor2.class, 5, 10),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Corridor.class, 5, 10),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Corridor3.class, 10, 3, true),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.Corridor4.class, 7, 2),
      new StructureNetherBridgePieces.PieceWeight(StructureNetherBridgePieces.NetherStalkRoom.class, 5, 2)
   };

   public static void registerNetherFortressPieces() {
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Crossing3.class, "NeBCr");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.End.class, "NeBEF");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Straight.class, "NeBS");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Corridor3.class, "NeCCS");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Corridor4.class, "NeCTB");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Entrance.class, "NeCE");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Crossing2.class, "NeSCSC");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Corridor.class, "NeSCLT");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Corridor5.class, "NeSC");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Corridor2.class, "NeSCRT");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.NetherStalkRoom.class, "NeCSR");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Throne.class, "NeMT");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Crossing.class, "NeRC");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Stairs.class, "NeSR");
      MapGenStructureIO.registerStructureComponent(StructureNetherBridgePieces.Start.class, "NeStart");
   }

   private static StructureNetherBridgePieces.Piece createNextComponentRandom(
      StructureNetherBridgePieces.PieceWeight par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      Class var8 = par1.weightClass;
      Object var9 = null;
      if (var8 == StructureNetherBridgePieces.Straight.class) {
         var9 = StructureNetherBridgePieces.Straight.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Crossing3.class) {
         var9 = StructureNetherBridgePieces.Crossing3.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Crossing.class) {
         var9 = StructureNetherBridgePieces.Crossing.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Stairs.class) {
         var9 = StructureNetherBridgePieces.Stairs.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Throne.class) {
         var9 = StructureNetherBridgePieces.Throne.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Entrance.class) {
         var9 = StructureNetherBridgePieces.Entrance.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Corridor5.class) {
         var9 = StructureNetherBridgePieces.Corridor5.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Corridor2.class) {
         var9 = StructureNetherBridgePieces.Corridor2.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Corridor.class) {
         var9 = StructureNetherBridgePieces.Corridor.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Corridor3.class) {
         var9 = StructureNetherBridgePieces.Corridor3.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Corridor4.class) {
         var9 = StructureNetherBridgePieces.Corridor4.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.Crossing2.class) {
         var9 = StructureNetherBridgePieces.Crossing2.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      } else if (var8 == StructureNetherBridgePieces.NetherStalkRoom.class) {
         var9 = StructureNetherBridgePieces.NetherStalkRoom.createValidComponent(par2, par3, par4, par5, par6, par7, par8);
      }

      return (StructureNetherBridgePieces.Piece)var9;
   }

   public static class Corridor extends StructureNetherBridgePieces.Piece {
      private boolean field_111021_b;

      public Corridor() {
      }

      public Corridor(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
         this.field_111021_b = par2.nextInt(3) == 0;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_111021_b = var1.getBoolean("Chest");
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Chest", this.field_111021_b);
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentX((StructureNetherBridgePieces.Start)par1, par2, par3, 0, 1, true);
      }

      public static StructureNetherBridgePieces.Corridor createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, 0, 0, 5, 7, 5, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Corridor(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 1, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 4, 5, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 4, 2, 0, 4, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 3, 1, 4, 4, 1, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 3, 3, 4, 4, 3, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 0, 5, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 4, 3, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 3, 4, 1, 4, 4, Blocks.nether_brick_fence, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 3, 3, 4, 3, 4, 4, Blocks.nether_brick_fence, Blocks.nether_brick, false);
         if (this.field_111021_b) {
            int var4 = this.getYWithOffset(2);
            int var5 = this.getXWithOffset(3, 3);
            int var6 = this.getZWithOffset(3, 3);
            if (par3.isVecInside(var5, var4, var6)) {
               this.field_111021_b = false;
               this.generateStructureChestContents(par1, par3, par2, 3, 2, 3, field_111019_a, 2 + par2.nextInt(4));
            }
         }

         this.fillWithBlocks(par1, par3, 0, 6, 0, 4, 6, 4, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var7 = 0; var7 <= 4; var7++) {
            for (int var8 = 0; var8 <= 4; var8++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var7, -1, var8, par3);
            }
         }

         return true;
      }
   }

   public static class Corridor2 extends StructureNetherBridgePieces.Piece {
      private boolean field_111020_b;

      public Corridor2() {
      }

      public Corridor2(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
         this.field_111020_b = par2.nextInt(3) == 0;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_111020_b = var1.getBoolean("Chest");
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Chest", this.field_111020_b);
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentZ((StructureNetherBridgePieces.Start)par1, par2, par3, 0, 1, true);
      }

      public static StructureNetherBridgePieces.Corridor2 createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, 0, 0, 5, 7, 5, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Corridor2(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 1, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 4, 5, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 0, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 3, 1, 0, 4, 1, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 3, 3, 0, 4, 3, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 2, 0, 4, 5, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 2, 4, 4, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 3, 4, 1, 4, 4, Blocks.nether_brick_fence, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 3, 3, 4, 3, 4, 4, Blocks.nether_brick_fence, Blocks.nether_brick, false);
         if (this.field_111020_b) {
            int var4 = this.getYWithOffset(2);
            int var5 = this.getXWithOffset(1, 3);
            int var6 = this.getZWithOffset(1, 3);
            if (par3.isVecInside(var5, var4, var6)) {
               this.field_111020_b = false;
               this.generateStructureChestContents(par1, par3, par2, 1, 2, 3, field_111019_a, 2 + par2.nextInt(4));
            }
         }

         this.fillWithBlocks(par1, par3, 0, 6, 0, 4, 6, 4, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var7 = 0; var7 <= 4; var7++) {
            for (int var8 = 0; var8 <= 4; var8++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var7, -1, var8, par3);
            }
         }

         return true;
      }
   }

   public static class Corridor3 extends StructureNetherBridgePieces.Piece {
      public Corridor3() {
      }

      public Corridor3(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 1, 0, true);
      }

      public static StructureNetherBridgePieces.Corridor3 createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -7, 0, 5, 14, 10, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Corridor3(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         int var4 = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 2);

         for (int var5 = 0; var5 <= 9; var5++) {
            int var6 = Math.max(1, 7 - var5);
            int var7 = Math.min(Math.max(var6 + 5, 14 - var5), 13);
            int var8 = var5;
            this.fillWithBlocks(par1, par3, 0, 0, var5, 4, var6, var5, Blocks.nether_brick, Blocks.nether_brick, false);
            this.fillWithBlocks(par1, par3, 1, var6 + 1, var5, 3, var7 - 1, var5, Blocks.air, Blocks.air, false);
            if (var5 <= 6) {
               this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var4, 1, var6 + 1, var5, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var4, 2, var6 + 1, var5, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var4, 3, var6 + 1, var5, par3);
            }

            this.fillWithBlocks(par1, par3, 0, var7, var5, 4, var7, var5, Blocks.nether_brick, Blocks.nether_brick, false);
            this.fillWithBlocks(par1, par3, 0, var6 + 1, var5, 0, var7 - 1, var5, Blocks.nether_brick, Blocks.nether_brick, false);
            this.fillWithBlocks(par1, par3, 4, var6 + 1, var5, 4, var7 - 1, var5, Blocks.nether_brick, Blocks.nether_brick, false);
            if ((var5 & 1) == 0) {
               this.fillWithBlocks(par1, par3, 0, var6 + 2, var5, 0, var6 + 3, var5, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
               this.fillWithBlocks(par1, par3, 4, var6 + 2, var5, 4, var6 + 3, var5, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            }

            for (int var9 = 0; var9 <= 4; var9++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var9, -1, var8, par3);
            }
         }

         return true;
      }
   }

   public static class Corridor4 extends StructureNetherBridgePieces.Piece {
      public Corridor4() {
      }

      public Corridor4(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         byte var4 = 1;
         if (this.coordBaseMode == 1 || this.coordBaseMode == 2) {
            var4 = 5;
         }

         this.getNextComponentX((StructureNetherBridgePieces.Start)par1, par2, par3, 0, var4, par3.nextInt(8) > 0);
         this.getNextComponentZ((StructureNetherBridgePieces.Start)par1, par2, par3, 0, var4, par3.nextInt(8) > 0);
      }

      public static StructureNetherBridgePieces.Corridor4 createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -3, 0, 0, 9, 7, 9, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Corridor4(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 8, 1, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 8, 5, 8, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 6, 0, 8, 6, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 2, 5, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 2, 0, 8, 5, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 3, 0, 1, 4, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 7, 3, 0, 7, 4, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 2, 4, 8, 2, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 1, 4, 2, 2, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 6, 1, 4, 7, 2, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 3, 8, 8, 3, 8, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 3, 6, 0, 3, 7, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 8, 3, 6, 8, 3, 7, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 3, 4, 0, 5, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 8, 3, 4, 8, 5, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 3, 5, 2, 5, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 3, 5, 7, 5, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 4, 5, 1, 5, 5, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 7, 4, 5, 7, 5, 5, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);

         for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 8; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var5, -1, var4, par3);
            }
         }

         return true;
      }
   }

   public static class Corridor5 extends StructureNetherBridgePieces.Piece {
      public Corridor5() {
      }

      public Corridor5(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 1, 0, true);
      }

      public static StructureNetherBridgePieces.Corridor5 createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, 0, 0, 5, 7, 5, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Corridor5(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 1, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 4, 5, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 0, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 2, 0, 4, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 3, 1, 0, 4, 1, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 3, 3, 0, 4, 3, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 3, 1, 4, 4, 1, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 3, 3, 4, 4, 3, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 6, 0, 4, 6, 4, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, var5, par3);
            }
         }

         return true;
      }
   }

   public static class Crossing extends StructureNetherBridgePieces.Piece {
      public Crossing() {
      }

      public Crossing(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 2, 0, false);
         this.getNextComponentX((StructureNetherBridgePieces.Start)par1, par2, par3, 0, 2, false);
         this.getNextComponentZ((StructureNetherBridgePieces.Start)par1, par2, par3, 0, 2, false);
      }

      public static StructureNetherBridgePieces.Crossing createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -2, 0, 0, 7, 9, 7, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Crossing(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 6, 1, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 6, 7, 6, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 1, 6, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 6, 1, 6, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 2, 0, 6, 6, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 2, 6, 6, 6, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 0, 6, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 5, 0, 6, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 2, 0, 6, 6, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 2, 5, 6, 6, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 6, 0, 4, 6, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 0, 4, 5, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 2, 6, 6, 4, 6, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 6, 4, 5, 6, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 6, 2, 0, 6, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 5, 2, 0, 5, 4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 6, 6, 2, 6, 6, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 5, 2, 6, 5, 4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);

         for (int var4 = 0; var4 <= 6; var4++) {
            for (int var5 = 0; var5 <= 6; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, var5, par3);
            }
         }

         return true;
      }
   }

   public static class Crossing2 extends StructureNetherBridgePieces.Piece {
      public Crossing2() {
      }

      public Crossing2(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 1, 0, true);
         this.getNextComponentX((StructureNetherBridgePieces.Start)par1, par2, par3, 0, 1, true);
         this.getNextComponentZ((StructureNetherBridgePieces.Start)par1, par2, par3, 0, 1, true);
      }

      public static StructureNetherBridgePieces.Crossing2 createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, 0, 0, 5, 7, 5, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Crossing2(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 1, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 4, 5, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 0, 5, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 2, 0, 4, 5, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 4, 0, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 2, 4, 4, 5, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 6, 0, 4, 6, 4, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, var5, par3);
            }
         }

         return true;
      }
   }

   public static class Crossing3 extends StructureNetherBridgePieces.Piece {
      public Crossing3() {
      }

      public Crossing3(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      public Crossing3(Random par1, int par2, int par3) {
         super(0);
         this.coordBaseMode = par1.nextInt(4);
         switch (this.coordBaseMode) {
            case 0:
            case 2:
               this.boundingBox = new StructureBoundingBox(par2, 64, par3, par2 + 19 - 1, 73, par3 + 19 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(par2, 64, par3, par2 + 19 - 1, 73, par3 + 19 - 1);
         }
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 8, 3, false);
         this.getNextComponentX((StructureNetherBridgePieces.Start)par1, par2, par3, 3, 8, false);
         this.getNextComponentZ((StructureNetherBridgePieces.Start)par1, par2, par3, 3, 8, false);
      }

      public static StructureNetherBridgePieces.Crossing3 createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -8, -3, 0, 19, 10, 19, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Crossing3(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 7, 3, 0, 11, 4, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 3, 7, 18, 4, 11, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 8, 5, 0, 10, 7, 18, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 5, 8, 18, 7, 10, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 7, 5, 0, 7, 5, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 7, 5, 11, 7, 5, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 11, 5, 0, 11, 5, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 11, 5, 11, 11, 5, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 5, 7, 7, 5, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 11, 5, 7, 18, 5, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 5, 11, 7, 5, 11, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 11, 5, 11, 18, 5, 11, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 7, 2, 0, 11, 2, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 7, 2, 13, 11, 2, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 7, 0, 0, 11, 1, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 7, 0, 15, 11, 1, 18, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var4 = 7; var4 <= 11; var4++) {
            for (int var5 = 0; var5 <= 2; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, var5, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, 18 - var5, par3);
            }
         }

         this.fillWithBlocks(par1, par3, 0, 2, 7, 5, 2, 11, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 13, 2, 7, 18, 2, 11, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 0, 7, 3, 1, 11, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 15, 0, 7, 18, 1, 11, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var6 = 0; var6 <= 2; var6++) {
            for (int var7 = 7; var7 <= 11; var7++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var6, -1, var7, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, 18 - var6, -1, var7, par3);
            }
         }

         return true;
      }
   }

   public static class End extends StructureNetherBridgePieces.Piece {
      private int fillSeed;

      public End() {
      }

      public End(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
         this.fillSeed = par2.nextInt();
      }

      public static StructureNetherBridgePieces.End func_74971_a(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -3, 0, 5, 10, 8, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.End(par7, par2, var7, par6)
            : null;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.fillSeed = var1.getInteger("Seed");
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("Seed", this.fillSeed);
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         Random var4 = new Random((long)this.fillSeed);

         for (int var5 = 0; var5 <= 4; var5++) {
            for (int var6 = 3; var6 <= 4; var6++) {
               int var7 = var4.nextInt(8);
               this.fillWithBlocks(par1, par3, var5, var6, 0, var5, var6, var7, Blocks.nether_brick, Blocks.nether_brick, false);
            }
         }

         int var8 = var4.nextInt(8);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 0, 5, var8, Blocks.nether_brick, Blocks.nether_brick, false);
         var8 = var4.nextInt(8);
         this.fillWithBlocks(par1, par3, 4, 5, 0, 4, 5, var8, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var10 = 0; var10 <= 4; var10++) {
            int var12 = var4.nextInt(5);
            this.fillWithBlocks(par1, par3, var10, 2, 0, var10, 2, var12, Blocks.nether_brick, Blocks.nether_brick, false);
         }

         for (int var11 = 0; var11 <= 4; var11++) {
            for (int var13 = 0; var13 <= 1; var13++) {
               int var14 = var4.nextInt(3);
               this.fillWithBlocks(par1, par3, var11, var13, 0, var11, var13, var14, Blocks.nether_brick, Blocks.nether_brick, false);
            }
         }

         return true;
      }
   }

   public static class Entrance extends StructureNetherBridgePieces.Piece {
      public Entrance() {
      }

      public Entrance(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 5, 3, true);
      }

      public static StructureNetherBridgePieces.Entrance createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -5, -3, 0, 13, 14, 13, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Entrance(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 3, 0, 12, 4, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 12, 13, 12, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 1, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 11, 5, 0, 12, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 11, 4, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 8, 5, 11, 10, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 9, 11, 7, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 0, 4, 12, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 8, 5, 0, 10, 12, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 9, 0, 7, 12, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 11, 2, 10, 12, 10, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 8, 0, 7, 8, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);

         for (int var4 = 1; var4 <= 11; var4 += 2) {
            this.fillWithBlocks(par1, par3, var4, 10, 0, var4, 11, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, var4, 10, 12, var4, 11, 12, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, 0, 10, var4, 0, 11, var4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, 12, 10, var4, 12, 11, var4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, var4, 13, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, var4, 13, 12, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, 0, 13, var4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, 12, 13, var4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, var4 + 1, 13, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, var4 + 1, 13, 12, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, var4 + 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 12, 13, var4 + 1, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 12, 13, 0, par3);

         for (int var7 = 3; var7 <= 9; var7 += 2) {
            this.fillWithBlocks(par1, par3, 1, 7, var7, 1, 8, var7, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, 11, 7, var7, 11, 8, var7, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         }

         this.fillWithBlocks(par1, par3, 4, 2, 0, 8, 2, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 4, 12, 2, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 0, 0, 8, 1, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 0, 9, 8, 1, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 0, 4, 3, 1, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 9, 0, 4, 12, 1, 8, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var8 = 4; var8 <= 8; var8++) {
            for (int var5 = 0; var5 <= 2; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var8, -1, var5, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, var8, -1, 12 - var5, par3);
            }
         }

         for (int var9 = 0; var9 <= 2; var9++) {
            for (int var11 = 4; var11 <= 8; var11++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var9, -1, var11, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, 12 - var9, -1, var11, par3);
            }
         }

         this.fillWithBlocks(par1, par3, 5, 5, 5, 7, 5, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 1, 6, 6, 4, 6, Blocks.air, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, 6, 0, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.flowing_lava, 0, 6, 5, 6, par3);
         int var10 = this.getXWithOffset(6, 6);
         int var12 = this.getYWithOffset(5);
         int var6 = this.getZWithOffset(6, 6);
         if (par3.isVecInside(var10, var12, var6)) {
            par1.scheduledUpdatesAreImmediate = true;
            Blocks.flowing_lava.updateTick(par1, var10, var12, var6, par2);
            par1.scheduledUpdatesAreImmediate = false;
         }

         return true;
      }
   }

   public static class NetherStalkRoom extends StructureNetherBridgePieces.Piece {
      public NetherStalkRoom() {
      }

      public NetherStalkRoom(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 5, 3, true);
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 5, 11, true);
      }

      public static StructureNetherBridgePieces.NetherStalkRoom createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -5, -3, 0, 13, 14, 13, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.NetherStalkRoom(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 3, 0, 12, 4, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 12, 13, 12, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 1, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 11, 5, 0, 12, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 11, 4, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 8, 5, 11, 10, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 9, 11, 7, 12, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 0, 4, 12, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 8, 5, 0, 10, 12, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 9, 0, 7, 12, 1, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 11, 2, 10, 12, 10, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var4 = 1; var4 <= 11; var4 += 2) {
            this.fillWithBlocks(par1, par3, var4, 10, 0, var4, 11, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, var4, 10, 12, var4, 11, 12, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, 0, 10, var4, 0, 11, var4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, 12, 10, var4, 12, 11, var4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, var4, 13, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, var4, 13, 12, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, 0, 13, var4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, 12, 13, var4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, var4 + 1, 13, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, var4 + 1, 13, 12, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, var4 + 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 12, 13, var4 + 1, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 0, 13, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 12, 13, 0, par3);

         for (int var9 = 3; var9 <= 9; var9 += 2) {
            this.fillWithBlocks(par1, par3, 1, 7, var9, 1, 8, var9, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
            this.fillWithBlocks(par1, par3, 11, 7, var9, 11, 8, var9, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         }

         int var10 = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 3);

         for (int var5 = 0; var5 <= 6; var5++) {
            int var6 = var5 + 4;

            for (int var7 = 5; var7 <= 7; var7++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var10, var7, 5 + var5, var6, par3);
            }

            if (var6 >= 5 && var6 <= 8) {
               this.fillWithBlocks(par1, par3, 5, 5, var6, 7, var5 + 4, var6, Blocks.nether_brick, Blocks.nether_brick, false);
            } else if (var6 >= 9 && var6 <= 10) {
               this.fillWithBlocks(par1, par3, 5, 8, var6, 7, var5 + 4, var6, Blocks.nether_brick, Blocks.nether_brick, false);
            }

            if (var5 >= 1) {
               this.fillWithBlocks(par1, par3, 5, 6 + var5, var6, 7, 9 + var5, var6, Blocks.air, Blocks.air, false);
            }
         }

         for (int var11 = 5; var11 <= 7; var11++) {
            this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var10, var11, 12, 11, par3);
         }

         this.fillWithBlocks(par1, par3, 5, 6, 7, 5, 7, 7, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 7, 6, 7, 7, 7, 7, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 5, 13, 12, 7, 13, 12, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 2, 5, 2, 3, 5, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 9, 3, 5, 10, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 4, 2, 5, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 9, 5, 2, 10, 5, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 9, 5, 9, 10, 5, 10, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 10, 5, 4, 10, 5, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         int var12 = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 0);
         int var13 = this.getMetadataWithOffset(Blocks.nether_brick_stairs, 1);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var13, 4, 5, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var13, 4, 5, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var13, 4, 5, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var13, 4, 5, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var12, 8, 5, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var12, 8, 5, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var12, 8, 5, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_stairs, var12, 8, 5, 10, par3);
         this.fillWithBlocks(par1, par3, 3, 4, 4, 4, 4, 8, Blocks.soul_sand, Blocks.soul_sand, false);
         this.fillWithBlocks(par1, par3, 8, 4, 4, 9, 4, 8, Blocks.soul_sand, Blocks.soul_sand, false);
         this.fillWithBlocks(par1, par3, 3, 5, 4, 4, 5, 8, Blocks.nether_wart, Blocks.nether_wart, false);
         this.fillWithBlocks(par1, par3, 8, 5, 4, 9, 5, 8, Blocks.nether_wart, Blocks.nether_wart, false);
         this.fillWithBlocks(par1, par3, 4, 2, 0, 8, 2, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 4, 12, 2, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 0, 0, 8, 1, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 0, 9, 8, 1, 12, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 0, 4, 3, 1, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 9, 0, 4, 12, 1, 8, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var14 = 4; var14 <= 8; var14++) {
            for (int var8 = 0; var8 <= 2; var8++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var14, -1, var8, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, var14, -1, 12 - var8, par3);
            }
         }

         for (int var15 = 0; var15 <= 2; var15++) {
            for (int var16 = 4; var16 <= 8; var16++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var15, -1, var16, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, 12 - var15, -1, var16, par3);
            }
         }

         return true;
      }
   }

   public abstract static class Piece extends StructureComponent {
      public static final WeightedRandomChestContent[] field_111019_a = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 5),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.golden_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.golden_chestplate, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.flint_and_steel, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.nether_wart, 0, 3, 7, 5),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10),
         new WeightedRandomChestContent(Items.item29, 0, 1, 1, 8),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.item30, 0, 1, 1, 3)
      };

      public Piece() {
      }

      public Piece(int par1) {
         super(par1);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
      }

      private int getTotalWeight(List par1) {
         boolean var2 = false;
         int var3 = 0;

         for (StructureNetherBridgePieces.PieceWeight var4 : (Iterable<StructureNetherBridgePieces.PieceWeight>)(Iterable)par1) {
            if (var4.field_78824_d > 0 && var4.field_78827_c < var4.field_78824_d) {
               var2 = true;
            }

            var3 += var4.field_78826_b;
         }

         return var2 ? var3 : -1;
      }

      private StructureNetherBridgePieces.Piece getNextComponent(
         StructureNetherBridgePieces.Start par1, List par2, List par3, Random par4, int par5, int par6, int par7, int par8, int par9
      ) {
         int var10 = this.getTotalWeight(par2);
         boolean var11 = var10 > 0 && par9 <= 30;
         int var12 = 0;

         while (var12 < 5 && var11) {
            var12++;
            int var13 = par4.nextInt(var10);

            for (StructureNetherBridgePieces.PieceWeight var15 : (Iterable<StructureNetherBridgePieces.PieceWeight>)(Iterable)par2) {
               var13 -= var15.field_78826_b;
               if (var13 < 0) {
                  if (!var15.func_78822_a(par9) || var15 == par1.theNetherBridgePieceWeight && !var15.field_78825_e) {
                     break;
                  }

                  StructureNetherBridgePieces.Piece var16 = StructureNetherBridgePieces.createNextComponentRandom(
                     var15, par3, par4, par5, par6, par7, par8, par9
                  );
                  if (var16 != null) {
                     var15.field_78827_c++;
                     par1.theNetherBridgePieceWeight = var15;
                     if (!var15.func_78823_a()) {
                        par2.remove(var15);
                     }

                     return var16;
                  }
               }
            }
         }

         return StructureNetherBridgePieces.End.func_74971_a(par3, par4, par5, par6, par7, par8, par9);
      }

      private StructureComponent getNextComponent(
         StructureNetherBridgePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8, boolean par9
      ) {
         if (Math.abs(par4 - par1.getBoundingBox().minX) <= 112 && Math.abs(par6 - par1.getBoundingBox().minZ) <= 112) {
            List var10 = par1.primaryWeights;
            if (par9) {
               var10 = par1.secondaryWeights;
            }

            StructureNetherBridgePieces.Piece var11 = this.getNextComponent(par1, var10, par2, par3, par4, par5, par6, par7, par8 + 1);
            if (var11 != null) {
               par2.add(var11);
               par1.field_74967_d.add(var11);
            }

            return var11;
         } else {
            return StructureNetherBridgePieces.End.func_74971_a(par2, par3, par4, par5, par6, par7, par8);
         }
      }

      public StructureComponent getNextComponentNormal(StructureNetherBridgePieces.Start par1, List par2, Random par3, int par4, int par5, boolean par6) {
         switch (this.coordBaseMode) {
            case 0:
               return this.getNextComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.minX + par4,
                  this.boundingBox.minY + par5,
                  this.boundingBox.maxZ + 1,
                  this.coordBaseMode,
                  this.getComponentType(),
                  par6
               );
            case 1:
               return this.getNextComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.minX - 1,
                  this.boundingBox.minY + par5,
                  this.boundingBox.minZ + par4,
                  this.coordBaseMode,
                  this.getComponentType(),
                  par6
               );
            case 2:
               return this.getNextComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.minX + par4,
                  this.boundingBox.minY + par5,
                  this.boundingBox.minZ - 1,
                  this.coordBaseMode,
                  this.getComponentType(),
                  par6
               );
            case 3:
               return this.getNextComponent(
                  par1,
                  par2,
                  par3,
                  this.boundingBox.maxX + 1,
                  this.boundingBox.minY + par5,
                  this.boundingBox.minZ + par4,
                  this.coordBaseMode,
                  this.getComponentType(),
                  par6
               );
            default:
               return null;
         }
      }

      public StructureComponent getNextComponentX(StructureNetherBridgePieces.Start par1, List par2, Random par3, int par4, int par5, boolean par6) {
         switch (this.coordBaseMode) {
            case 0:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 1, this.getComponentType(), par6
               );
            case 1:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.minZ - 1, 2, this.getComponentType(), par6
               );
            case 2:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 1, this.getComponentType(), par6
               );
            case 3:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.minZ - 1, 2, this.getComponentType(), par6
               );
            default:
               return null;
         }
      }

      public StructureComponent getNextComponentZ(StructureNetherBridgePieces.Start par1, List par2, Random par3, int par4, int par5, boolean par6) {
         switch (this.coordBaseMode) {
            case 0:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 3, this.getComponentType(), par6
               );
            case 1:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.maxZ + 1, 0, this.getComponentType(), par6
               );
            case 2:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 3, this.getComponentType(), par6
               );
            case 3:
               return this.getNextComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.maxZ + 1, 0, this.getComponentType(), par6
               );
            default:
               return null;
         }
      }

      public static boolean isAboveGround(StructureBoundingBox par1) {
         return par1 != null && par1.minY > 10;
      }
   }

   public static class PieceWeight {
      public Class weightClass;
      public final int field_78826_b;
      public int field_78827_c;
      public int field_78824_d;
      public boolean field_78825_e;

      public PieceWeight(Class par1, int par2, int par3, boolean par4) {
         this.weightClass = par1;
         this.field_78826_b = par2;
         this.field_78824_d = par3;
         this.field_78825_e = par4;
      }

      public PieceWeight(Class par1, int par2, int par3) {
         this(par1, par2, par3, false);
      }

      public boolean func_78822_a(int par1) {
         return this.field_78824_d == 0 || this.field_78827_c < this.field_78824_d;
      }

      public boolean func_78823_a() {
         return this.field_78824_d == 0 || this.field_78827_c < this.field_78824_d;
      }
   }

   public static class Stairs extends StructureNetherBridgePieces.Piece {
      public Stairs() {
      }

      public Stairs(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentZ((StructureNetherBridgePieces.Start)par1, par2, par3, 6, 2, false);
      }

      public static StructureNetherBridgePieces.Stairs createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -2, 0, 0, 7, 11, 7, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Stairs(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 0, 0, 6, 1, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 6, 10, 6, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 1, 8, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 2, 0, 6, 8, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 1, 0, 8, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 2, 1, 6, 8, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 2, 6, 5, 8, 6, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 3, 2, 0, 5, 4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 6, 3, 2, 6, 5, 2, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 6, 3, 4, 6, 5, 4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick, 0, 5, 2, 5, par3);
         this.fillWithBlocks(par1, par3, 4, 2, 5, 4, 3, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 3, 2, 5, 3, 4, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 2, 5, 2, 5, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 2, 5, 1, 6, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 7, 1, 5, 7, 4, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 8, 2, 6, 8, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 2, 6, 0, 4, 8, 0, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 2, 5, 0, 4, 5, 0, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);

         for (int var4 = 0; var4 <= 6; var4++) {
            for (int var5 = 0; var5 <= 6; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, var5, par3);
            }
         }

         return true;
      }
   }

   public static class Start extends StructureNetherBridgePieces.Crossing3 {
      public StructureNetherBridgePieces.PieceWeight theNetherBridgePieceWeight;
      public List primaryWeights;
      public List secondaryWeights;
      public ArrayList field_74967_d = new ArrayList();

      public Start() {
      }

      public Start(Random par1, int par2, int par3) {
         super(par1, par2, par3);
         this.primaryWeights = new ArrayList();

         for (StructureNetherBridgePieces.PieceWeight var7 : StructureNetherBridgePieces.primaryComponents) {
            var7.field_78827_c = 0;
            this.primaryWeights.add(var7);
         }

         this.secondaryWeights = new ArrayList();

         for (StructureNetherBridgePieces.PieceWeight var11 : StructureNetherBridgePieces.secondaryComponents) {
            var11.field_78827_c = 0;
            this.secondaryWeights.add(var11);
         }
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
      }
   }

   public static class Straight extends StructureNetherBridgePieces.Piece {
      public Straight() {
      }

      public Straight(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         this.getNextComponentNormal((StructureNetherBridgePieces.Start)par1, par2, par3, 1, 3, false);
      }

      public static StructureNetherBridgePieces.Straight createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -1, -3, 0, 5, 10, 19, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Straight(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 3, 0, 4, 4, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 5, 0, 3, 7, 18, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 0, 5, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 4, 5, 0, 4, 5, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 4, 2, 5, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 2, 13, 4, 2, 18, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 1, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 0, 15, 4, 1, 18, Blocks.nether_brick, Blocks.nether_brick, false);

         for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 2; var5++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, var5, par3);
               this.func_151554_b(par1, Blocks.nether_brick, 0, var4, -1, 18 - var5, par3);
            }
         }

         this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 4, 1, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 3, 4, 0, 4, 4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 3, 14, 0, 4, 14, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 0, 1, 17, 0, 4, 17, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 1, 1, 4, 4, 1, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 3, 4, 4, 4, 4, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 3, 14, 4, 4, 14, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 4, 1, 17, 4, 4, 17, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         return true;
      }
   }

   public static class Throne extends StructureNetherBridgePieces.Piece {
      private boolean hasSpawner;

      public Throne() {
      }

      public Throne(int par1, Random par2, StructureBoundingBox par3, int par4) {
         super(par1);
         this.coordBaseMode = par4;
         this.boundingBox = par3;
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.hasSpawner = var1.getBoolean("Mob");
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Mob", this.hasSpawner);
      }

      public static StructureNetherBridgePieces.Throne createValidComponent(List par1, Random par2, int par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par3, par4, par5, -2, 0, 0, 7, 8, 9, par6);
         return isAboveGround(var7) && StructureComponent.findIntersecting(par1, var7) == null
            ? new StructureNetherBridgePieces.Throne(par7, par2, var7, par6)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, 2, 0, 6, 7, 7, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 0, 0, 5, 1, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 2, 1, 5, 2, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 3, 2, 5, 3, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 4, 3, 5, 4, 7, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 2, 0, 1, 4, 2, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 2, 0, 5, 4, 2, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 5, 2, 1, 5, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 5, 5, 2, 5, 5, 3, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 0, 5, 3, 0, 5, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 6, 5, 3, 6, 5, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.fillWithBlocks(par1, par3, 1, 5, 8, 5, 5, 8, Blocks.nether_brick, Blocks.nether_brick, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 1, 6, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.nether_brick_fence, 0, 5, 6, 3, par3);
         this.fillWithBlocks(par1, par3, 0, 6, 3, 0, 6, 8, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 6, 6, 3, 6, 6, 8, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 1, 6, 8, 5, 7, 8, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         this.fillWithBlocks(par1, par3, 2, 8, 8, 4, 8, 8, Blocks.nether_brick_fence, Blocks.nether_brick_fence, false);
         if (!this.hasSpawner) {
            int var4 = this.getYWithOffset(5);
            int var5 = this.getXWithOffset(3, 5);
            int var6 = this.getZWithOffset(3, 5);
            if (par3.isVecInside(var5, var4, var6)) {
               this.hasSpawner = true;
               par1.setBlock(var5, var4, var6, Blocks.mob_spawner, 0, 2);
               TileEntityMobSpawner var7 = (TileEntityMobSpawner)par1.getTileEntity(var5, var4, var6);
               if (var7 != null) {
                  var7.func_145881_a().setEntityName("Blaze");
               }
            }
         }

         for (int var8 = 0; var8 <= 6; var8++) {
            for (int var9 = 0; var9 <= 6; var9++) {
               this.func_151554_b(par1, Blocks.nether_brick, 0, var8, -1, var9, par3);
            }
         }

         return true;
      }
   }
}
