package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

public class StructureVillagePieces {
   public static void registerVillagePieces() {
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.House1.class, "ViBH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Field1.class, "ViDF");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Field2.class, "ViF");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Torch.class, "ViL");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Hall.class, "ViPH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.House4Garden.class, "ViSH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.WoodHut.class, "ViSmH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Church.class, "ViST");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.House2.class, "ViS");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Start.class, "ViStart");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Path.class, "ViSR");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.House3.class, "ViTRH");
      MapGenStructureIO.registerStructureComponent(StructureVillagePieces.Well.class, "ViW");
   }

   public static List getStructureVillageWeightedPieceList(Random par1, int par2) {
      ArrayList var2 = new ArrayList();
      var2.add(
         new StructureVillagePieces.PieceWeight(StructureVillagePieces.House4Garden.class, 4, MathHelper.getRandomIntegerInRange(par1, 2 + par2, 4 + par2 * 2))
      );
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.Church.class, 20, MathHelper.getRandomIntegerInRange(par1, 0 + par2, 1 + par2)));
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.House1.class, 20, MathHelper.getRandomIntegerInRange(par1, 0 + par2, 2 + par2)));
      var2.add(
         new StructureVillagePieces.PieceWeight(StructureVillagePieces.WoodHut.class, 3, MathHelper.getRandomIntegerInRange(par1, 2 + par2, 5 + par2 * 3))
      );
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.Hall.class, 15, MathHelper.getRandomIntegerInRange(par1, 0 + par2, 2 + par2)));
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.Field1.class, 3, MathHelper.getRandomIntegerInRange(par1, 1 + par2, 4 + par2)));
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.Field2.class, 3, MathHelper.getRandomIntegerInRange(par1, 2 + par2, 4 + par2 * 2)));
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.House2.class, 15, MathHelper.getRandomIntegerInRange(par1, 0, 1 + par2)));
      var2.add(new StructureVillagePieces.PieceWeight(StructureVillagePieces.House3.class, 8, MathHelper.getRandomIntegerInRange(par1, 0 + par2, 3 + par2 * 2)));
      Iterator var3 = var2.iterator();

      while (var3.hasNext()) {
         if (((StructureVillagePieces.PieceWeight)var3.next()).villagePiecesLimit == 0) {
            var3.remove();
         }
      }

      return var2;
   }

   private static int func_75079_a(List par1) {
      boolean var1 = false;
      int var2 = 0;

      for (StructureVillagePieces.PieceWeight var3 : (Iterable<StructureVillagePieces.PieceWeight>)(Iterable)par1) {
         if (var3.villagePiecesLimit > 0 && var3.villagePiecesSpawned < var3.villagePiecesLimit) {
            var1 = true;
         }

         var2 += var3.villagePieceWeight;
      }

      return var1 ? var2 : -1;
   }

   private static StructureVillagePieces.Village func_75083_a(
      StructureVillagePieces.Start par1, StructureVillagePieces.PieceWeight par2, List par3, Random par4, int par5, int par6, int par7, int par8, int par9
   ) {
      Class var9 = par2.villagePieceClass;
      Object var10 = null;
      if (var9 == StructureVillagePieces.House4Garden.class) {
         var10 = StructureVillagePieces.House4Garden.func_74912_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.Church.class) {
         var10 = StructureVillagePieces.Church.func_74919_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.House1.class) {
         var10 = StructureVillagePieces.House1.func_74898_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.WoodHut.class) {
         var10 = StructureVillagePieces.WoodHut.func_74908_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.Hall.class) {
         var10 = StructureVillagePieces.Hall.func_74906_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.Field1.class) {
         var10 = StructureVillagePieces.Field1.func_74900_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.Field2.class) {
         var10 = StructureVillagePieces.Field2.func_74902_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.House2.class) {
         var10 = StructureVillagePieces.House2.func_74915_a(par1, par3, par4, par5, par6, par7, par8, par9);
      } else if (var9 == StructureVillagePieces.House3.class) {
         var10 = StructureVillagePieces.House3.func_74921_a(par1, par3, par4, par5, par6, par7, par8, par9);
      }

      return (StructureVillagePieces.Village)var10;
   }

   private static StructureVillagePieces.Village getNextVillageComponent(
      StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      int var8 = func_75079_a(par1.structureVillageWeightedPieceList);
      if (var8 <= 0) {
         return null;
      } else {
         int var9 = 0;

         while (var9 < 5) {
            var9++;
            int var10 = par3.nextInt(var8);

            for (StructureVillagePieces.PieceWeight var12 : (Iterable<StructureVillagePieces.PieceWeight>)(Iterable)par1.structureVillageWeightedPieceList) {
               var10 -= var12.villagePieceWeight;
               if (var10 < 0) {
                  if (!var12.canSpawnMoreVillagePiecesOfType(par8)
                     || var12 == par1.structVillagePieceWeight && par1.structureVillageWeightedPieceList.size() > 1) {
                     break;
                  }

                  StructureVillagePieces.Village var13 = func_75083_a(par1, var12, par2, par3, par4, par5, par6, par7, par8);
                  if (var13 != null) {
                     var12.villagePiecesSpawned++;
                     par1.structVillagePieceWeight = var12;
                     if (!var12.canSpawnMoreVillagePieces()) {
                        par1.structureVillageWeightedPieceList.remove(var12);
                     }

                     return var13;
                  }
               }
            }
         }

         StructureBoundingBox var14 = StructureVillagePieces.Torch.func_74904_a(par1, par2, par3, par4, par5, par6, par7);
         return var14 != null ? new StructureVillagePieces.Torch(par1, par8, par3, var14, par7) : null;
      }
   }

   private static StructureComponent getNextVillageStructureComponent(
      StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      if (par8 > 50) {
         return null;
      } else if (Math.abs(par4 - par1.getBoundingBox().minX) <= 112 && Math.abs(par6 - par1.getBoundingBox().minZ) <= 112) {
         StructureVillagePieces.Village var8 = getNextVillageComponent(par1, par2, par3, par4, par5, par6, par7, par8 + 1);
         if (var8 != null) {
            int var9 = (var8.boundingBox.minX + var8.boundingBox.maxX) / 2;
            int var10 = (var8.boundingBox.minZ + var8.boundingBox.maxZ) / 2;
            int var11 = var8.boundingBox.maxX - var8.boundingBox.minX;
            int var12 = var8.boundingBox.maxZ - var8.boundingBox.minZ;
            int var13 = var11 > var12 ? var11 : var12;
            if (par1.getWorldChunkManager().areBiomesViable(var9, var10, var13 / 2 + 4, MapGenVillage.villageSpawnBiomes)) {
               par2.add(var8);
               par1.field_74932_i.add(var8);
               return var8;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static StructureComponent getNextComponentVillagePath(
      StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
   ) {
      if (par8 > 3 + par1.terrainType) {
         return null;
      } else if (Math.abs(par4 - par1.getBoundingBox().minX) <= 112 && Math.abs(par6 - par1.getBoundingBox().minZ) <= 112) {
         StructureBoundingBox var8 = StructureVillagePieces.Path.func_74933_a(par1, par2, par3, par4, par5, par6, par7);
         if (var8 != null && var8.minY > 10) {
            StructureVillagePieces.Path var9 = new StructureVillagePieces.Path(par1, par8, par3, var8, par7);
            int var10 = (var9.boundingBox.minX + var9.boundingBox.maxX) / 2;
            int var11 = (var9.boundingBox.minZ + var9.boundingBox.maxZ) / 2;
            int var12 = var9.boundingBox.maxX - var9.boundingBox.minX;
            int var13 = var9.boundingBox.maxZ - var9.boundingBox.minZ;
            int var14 = var12 > var13 ? var12 : var13;
            if (par1.getWorldChunkManager().areBiomesViable(var10, var11, var14 / 2 + 4, MapGenVillage.villageSpawnBiomes)) {
               par2.add(var9);
               par1.field_74930_j.add(var9);
               return var9;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static class Church extends StructureVillagePieces.Village {
      public Church() {
      }

      public Church(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
      }

      public static StructureVillagePieces.Church func_74919_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 5, 12, 9, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.Church(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 12 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 1, 1, 1, 3, 3, 7, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 5, 1, 3, 9, 3, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 0, 0, 3, 0, 8, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 1, 0, 3, 10, 0, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 10, 3, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 4, 1, 1, 4, 10, 3, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 0, 4, 0, 4, 7, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 4, 0, 4, 4, 4, 7, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 1, 8, 3, 4, 8, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 5, 4, 3, 10, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 5, 5, 3, 5, 7, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 9, 0, 4, 9, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 4, 0, 4, 4, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 11, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 11, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 2, 11, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 2, 11, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 1, 1, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 1, 1, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 2, 1, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 3, 1, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 3, 1, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 1, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 2, 1, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 3, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 1), 1, 2, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 0), 3, 2, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 3, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 3, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 6, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 7, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 6, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 7, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 6, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 7, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 6, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 7, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 3, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 3, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 3, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 4, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 1, 4, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 3, 4, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 4, 5, par3);
         int var4 = this.getMetadataWithOffset(Blocks.ladder, 4);

         for (int var5 = 1; var5 <= 9; var5++) {
            this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var4, 3, var5, 3, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 2, 0, par3);
         this.placeDoorAtCurrentPosition(par1, par3, par2, 2, 1, 0, this.getMetadataWithOffset(Blocks.wooden_door, 1));
         if (this.getBlockAtCurrentPosition(par1, 2, 0, -1, par3).getMaterial() == Material.air
            && this.getBlockAtCurrentPosition(par1, 2, -1, -1, par3).getMaterial() != Material.air) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 2, 0, -1, par3);
         }

         for (int var7 = 0; var7 < 9; var7++) {
            for (int var6 = 0; var6 < 5; var6++) {
               this.clearCurrentPositionBlocksUpwards(par1, var6, 12, var7, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var6, -1, var7, par3);
            }
         }

         this.spawnVillagers(par1, par3, 2, 1, 2, 1);
         return true;
      }

      @Override
      public int getVillagerType(int par1) {
         return 2;
      }
   }

   public static class Field1 extends StructureVillagePieces.Village {
      private Block cropTypeA;
      private Block cropTypeB;
      private Block cropTypeC;
      private Block cropTypeD;

      public Field1() {
      }

      public Field1(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
         this.cropTypeA = this.func_151559_a(par3);
         this.cropTypeB = this.func_151559_a(par3);
         this.cropTypeC = this.func_151559_a(par3);
         this.cropTypeD = this.func_151559_a(par3);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("CA", Block.blockRegistry.getIDForObject(this.cropTypeA));
         var1.setInteger("CB", Block.blockRegistry.getIDForObject(this.cropTypeB));
         var1.setInteger("CC", Block.blockRegistry.getIDForObject(this.cropTypeC));
         var1.setInteger("CD", Block.blockRegistry.getIDForObject(this.cropTypeD));
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.cropTypeA = Block.getBlockById(var1.getInteger("CA"));
         this.cropTypeB = Block.getBlockById(var1.getInteger("CB"));
         this.cropTypeC = Block.getBlockById(var1.getInteger("CC"));
         this.cropTypeD = Block.getBlockById(var1.getInteger("CD"));
      }

      private Block func_151559_a(Random par1) {
         switch (par1.nextInt(5)) {
            case 0:
               return Blocks.block7;
            case 1:
               return Blocks.block8;
            default:
               return Blocks.wheat;
         }
      }

      public static StructureVillagePieces.Field1 func_74900_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 13, 4, 9, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.Field1(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 4 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 0, 1, 0, 12, 4, 8, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 0, 1, 2, 0, 7, Blocks.farmland, Blocks.farmland, false);
         this.fillWithBlocks(par1, par3, 4, 0, 1, 5, 0, 7, Blocks.farmland, Blocks.farmland, false);
         this.fillWithBlocks(par1, par3, 7, 0, 1, 8, 0, 7, Blocks.farmland, Blocks.farmland, false);
         this.fillWithBlocks(par1, par3, 10, 0, 1, 11, 0, 7, Blocks.farmland, Blocks.farmland, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 0, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 6, 0, 0, 6, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 12, 0, 0, 12, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 1, 0, 0, 11, 0, 0, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 1, 0, 8, 11, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 3, 0, 1, 3, 0, 7, Blocks.water, Blocks.water, false);
         this.fillWithBlocks(par1, par3, 9, 0, 1, 9, 0, 7, Blocks.water, Blocks.water, false);

         for (int var4 = 1; var4 <= 7; var4++) {
            this.placeBlockAtCurrentPosition(par1, this.cropTypeA, MathHelper.getRandomIntegerInRange(par2, 2, 7), 1, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeA, MathHelper.getRandomIntegerInRange(par2, 2, 7), 2, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeB, MathHelper.getRandomIntegerInRange(par2, 2, 7), 4, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeB, MathHelper.getRandomIntegerInRange(par2, 2, 7), 5, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeC, MathHelper.getRandomIntegerInRange(par2, 2, 7), 7, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeC, MathHelper.getRandomIntegerInRange(par2, 2, 7), 8, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeD, MathHelper.getRandomIntegerInRange(par2, 2, 7), 10, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeD, MathHelper.getRandomIntegerInRange(par2, 2, 7), 11, 1, var4, par3);
         }

         for (int var6 = 0; var6 < 9; var6++) {
            for (int var5 = 0; var5 < 13; var5++) {
               this.clearCurrentPositionBlocksUpwards(par1, var5, 4, var6, par3);
               this.func_151554_b(par1, Blocks.dirt, 0, var5, -1, var6, par3);
            }
         }

         return true;
      }
   }

   public static class Field2 extends StructureVillagePieces.Village {
      private Block cropTypeA;
      private Block cropTypeB;

      public Field2() {
      }

      public Field2(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
         this.cropTypeA = this.func_151560_a(par3);
         this.cropTypeB = this.func_151560_a(par3);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("CA", Block.blockRegistry.getIDForObject(this.cropTypeA));
         var1.setInteger("CB", Block.blockRegistry.getIDForObject(this.cropTypeB));
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.cropTypeA = Block.getBlockById(var1.getInteger("CA"));
         this.cropTypeB = Block.getBlockById(var1.getInteger("CB"));
      }

      private Block func_151560_a(Random par1) {
         switch (par1.nextInt(5)) {
            case 0:
               return Blocks.block7;
            case 1:
               return Blocks.block8;
            default:
               return Blocks.wheat;
         }
      }

      public static StructureVillagePieces.Field2 func_74902_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 7, 4, 9, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.Field2(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 4 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 0, 1, 0, 6, 4, 8, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 0, 1, 2, 0, 7, Blocks.farmland, Blocks.farmland, false);
         this.fillWithBlocks(par1, par3, 4, 0, 1, 5, 0, 7, Blocks.farmland, Blocks.farmland, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 0, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 6, 0, 0, 6, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 1, 0, 0, 5, 0, 0, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 1, 0, 8, 5, 0, 8, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 3, 0, 1, 3, 0, 7, Blocks.water, Blocks.water, false);

         for (int var4 = 1; var4 <= 7; var4++) {
            this.placeBlockAtCurrentPosition(par1, this.cropTypeA, MathHelper.getRandomIntegerInRange(par2, 2, 7), 1, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeA, MathHelper.getRandomIntegerInRange(par2, 2, 7), 2, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeB, MathHelper.getRandomIntegerInRange(par2, 2, 7), 4, 1, var4, par3);
            this.placeBlockAtCurrentPosition(par1, this.cropTypeB, MathHelper.getRandomIntegerInRange(par2, 2, 7), 5, 1, var4, par3);
         }

         for (int var6 = 0; var6 < 9; var6++) {
            for (int var5 = 0; var5 < 7; var5++) {
               this.clearCurrentPositionBlocksUpwards(par1, var5, 4, var6, par3);
               this.func_151554_b(par1, Blocks.dirt, 0, var5, -1, var6, par3);
            }
         }

         return true;
      }
   }

   public static class Hall extends StructureVillagePieces.Village {
      public Hall() {
      }

      public Hall(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
      }

      public static StructureVillagePieces.Hall func_74906_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 9, 7, 11, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.Hall(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 7 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 1, 1, 1, 7, 4, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 2, 1, 6, 8, 4, 10, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 2, 0, 6, 8, 0, 10, Blocks.dirt, Blocks.dirt, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 6, 0, 6, par3);
         this.fillWithBlocks(par1, par3, 2, 1, 6, 2, 1, 10, Blocks.fence, Blocks.fence, false);
         this.fillWithBlocks(par1, par3, 8, 1, 6, 8, 1, 10, Blocks.fence, Blocks.fence, false);
         this.fillWithBlocks(par1, par3, 3, 1, 10, 7, 1, 10, Blocks.fence, Blocks.fence, false);
         this.fillWithBlocks(par1, par3, 1, 0, 1, 7, 0, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 0, 3, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 8, 0, 0, 8, 3, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 0, 0, 7, 1, 0, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 0, 5, 7, 1, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 2, 0, 7, 3, 0, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 2, 5, 7, 3, 5, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 4, 1, 8, 4, 1, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 4, 4, 8, 4, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 5, 2, 8, 5, 3, Blocks.planks, Blocks.planks, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 0, 4, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 0, 4, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 4, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 4, 3, par3);
         int var4 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         int var5 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);

         for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var4, var7, 4 + var6, var6, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var5, var7, 4 + var6, 5 - var6, par3);
            }
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 2, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 8, 2, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 8, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 3, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 5, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 6, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 2, 1, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wooden_pressure_plate, 0, 2, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 1, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 3), 2, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 1), 1, 1, 3, par3);
         this.fillWithBlocks(par1, par3, 5, 0, 1, 7, 0, 3, Blocks.double_stone_slab, Blocks.double_stone_slab, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.double_stone_slab, 0, 6, 1, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.double_stone_slab, 0, 6, 1, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 3, 1, par3);
         this.placeDoorAtCurrentPosition(par1, par3, par2, 2, 1, 0, this.getMetadataWithOffset(Blocks.wooden_door, 1));
         if (this.getBlockAtCurrentPosition(par1, 2, 0, -1, par3).getMaterial() == Material.air
            && this.getBlockAtCurrentPosition(par1, 2, -1, -1, par3).getMaterial() != Material.air) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 2, 0, -1, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 6, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 6, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 6, 3, 4, par3);
         this.placeDoorAtCurrentPosition(par1, par3, par2, 6, 1, 5, this.getMetadataWithOffset(Blocks.wooden_door, 1));

         for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 9; var9++) {
               this.clearCurrentPositionBlocksUpwards(par1, var9, 7, var8, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var9, -1, var8, par3);
            }
         }

         this.spawnVillagers(par1, par3, 4, 1, 2, 2);
         return true;
      }

      @Override
      public int getVillagerType(int par1) {
         return par1 == 0 ? 4 : 0;
      }
   }

   public static class House1 extends StructureVillagePieces.Village {
      public House1() {
      }

      public House1(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
      }

      public static StructureVillagePieces.House1 func_74898_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 9, 9, 6, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.House1(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 9 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 1, 1, 1, 7, 5, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 8, 0, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 8, 5, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 6, 1, 8, 6, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 7, 2, 8, 7, 3, Blocks.cobblestone, Blocks.cobblestone, false);
         int var4 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         int var5 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);

         for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var4, var7, 6 + var6, var6, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var5, var7, 6 + var6, 5 - var6, par3);
            }
         }

         this.fillWithBlocks(par1, par3, 0, 1, 0, 0, 1, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 1, 5, 8, 1, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 8, 1, 0, 8, 1, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 2, 1, 0, 7, 1, 0, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 2, 0, 0, 4, 0, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 2, 5, 0, 4, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 8, 2, 5, 8, 4, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 8, 2, 0, 8, 4, 0, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 2, 1, 0, 4, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 2, 5, 7, 4, 5, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 8, 2, 1, 8, 4, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 2, 0, 7, 4, 0, Blocks.planks, Blocks.planks, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 5, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 6, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 5, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 6, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 3, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 3, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 3, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 3, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 3, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 5, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 6, 2, 5, par3);
         this.fillWithBlocks(par1, par3, 1, 4, 1, 7, 4, 1, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 4, 4, 7, 4, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 3, 4, 7, 3, 4, Blocks.bookshelf, Blocks.bookshelf, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 7, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 0), 7, 1, 3, par3);
         int var9 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var9, 6, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var9, 5, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var9, 4, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var9, 3, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 6, 1, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wooden_pressure_plate, 0, 6, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 1, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wooden_pressure_plate, 0, 4, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.crafting_table, 0, 7, 1, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 2, 0, par3);
         this.placeDoorAtCurrentPosition(par1, par3, par2, 1, 1, 0, this.getMetadataWithOffset(Blocks.wooden_door, 1));
         if (this.getBlockAtCurrentPosition(par1, 1, 0, -1, par3).getMaterial() == Material.air
            && this.getBlockAtCurrentPosition(par1, 1, -1, -1, par3).getMaterial() != Material.air) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 1, 0, -1, par3);
         }

         for (int var10 = 0; var10 < 6; var10++) {
            for (int var8 = 0; var8 < 9; var8++) {
               this.clearCurrentPositionBlocksUpwards(par1, var8, 9, var10, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var8, -1, var10, par3);
            }
         }

         this.spawnVillagers(par1, par3, 2, 1, 2, 1);
         return true;
      }

      @Override
      public int getVillagerType(int par1) {
         return 1;
      }
   }

   public static class House2 extends StructureVillagePieces.Village {
      private static final WeightedRandomChestContent[] villageBlacksmithChestContents = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5),
         new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15),
         new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.iron_sword, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor9, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor8, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor10, 0, 1, 1, 5),
         new WeightedRandomChestContent(Items.itemArmor11, 0, 1, 1, 5),
         new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.obsidian), 0, 3, 7, 5),
         new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.sapling), 0, 3, 7, 5),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item29, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item30, 0, 1, 1, 1)
      };
      private boolean hasMadeChest;

      public House2() {
      }

      public House2(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
      }

      public static StructureVillagePieces.House2 func_74915_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 10, 6, 7, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.House2(par1, par8, par3, var8, par7)
            : null;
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
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 6 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 0, 1, 0, 9, 4, 6, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 9, 0, 6, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 4, 0, 9, 4, 6, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 5, 0, 9, 5, 6, Blocks.stone_slab, Blocks.stone_slab, false);
         this.fillWithBlocks(par1, par3, 1, 5, 1, 8, 5, 5, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 1, 0, 2, 3, 0, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 1, 0, 0, 4, 0, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 3, 1, 0, 3, 4, 0, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 0, 1, 6, 0, 4, 6, Blocks.log, Blocks.log, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 3, 3, 1, par3);
         this.fillWithBlocks(par1, par3, 3, 1, 2, 3, 3, 2, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 4, 1, 3, 5, 3, 3, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 3, 5, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 1, 6, 5, 3, 6, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 5, 1, 0, 5, 3, 0, Blocks.fence, Blocks.fence, false);
         this.fillWithBlocks(par1, par3, 9, 1, 0, 9, 3, 0, Blocks.fence, Blocks.fence, false);
         this.fillWithBlocks(par1, par3, 6, 1, 4, 9, 4, 6, Blocks.cobblestone, Blocks.cobblestone, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.flowing_lava, 0, 7, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.flowing_lava, 0, 8, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, 9, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.iron_bars, 0, 9, 2, 4, par3);
         this.fillWithBlocks(par1, par3, 7, 2, 4, 8, 2, 5, Blocks.air, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 6, 1, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.furnace, 0, 6, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.furnace, 0, 6, 3, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.double_stone_slab, 0, 8, 1, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 2, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 2, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 2, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wooden_pressure_plate, 0, 2, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 1, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 3), 2, 1, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, this.getMetadataWithOffset(Blocks.oak_stairs, 1), 1, 1, 4, par3);
         if (!this.hasMadeChest) {
            int var4 = this.getYWithOffset(1);
            int var5 = this.getXWithOffset(5, 5);
            int var6 = this.getZWithOffset(5, 5);
            if (par3.isVecInside(var5, var4, var6)) {
               this.hasMadeChest = true;
               this.generateStructureChestContents(par1, par3, par2, 5, 1, 5, villageBlacksmithChestContents, 3 + par2.nextInt(6));
            }
         }

         for (int var7 = 6; var7 <= 8; var7++) {
            if (this.getBlockAtCurrentPosition(par1, var7, 0, -1, par3).getMaterial() == Material.air
               && this.getBlockAtCurrentPosition(par1, var7, -1, -1, par3).getMaterial() != Material.air) {
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), var7, 0, -1, par3);
            }
         }

         for (int var8 = 0; var8 < 7; var8++) {
            for (int var9 = 0; var9 < 10; var9++) {
               this.clearCurrentPositionBlocksUpwards(par1, var9, 6, var8, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var9, -1, var8, par3);
            }
         }

         this.spawnVillagers(par1, par3, 7, 1, 1, 1);
         return true;
      }

      @Override
      public int getVillagerType(int par1) {
         return 3;
      }
   }

   public static class House3 extends StructureVillagePieces.Village {
      public House3() {
      }

      public House3(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
      }

      public static StructureVillagePieces.House3 func_74921_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 9, 7, 12, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.House3(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 7 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 1, 1, 1, 7, 4, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 2, 1, 6, 8, 4, 10, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 2, 0, 5, 8, 0, 10, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 0, 1, 7, 0, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 0, 3, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 8, 0, 0, 8, 3, 10, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 0, 0, 7, 2, 0, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 0, 5, 2, 1, 5, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 2, 0, 6, 2, 3, 10, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 3, 0, 10, 7, 3, 10, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 2, 0, 7, 3, 0, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 2, 5, 2, 3, 5, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 4, 1, 8, 4, 1, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 4, 4, 3, 4, 4, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 0, 5, 2, 8, 5, 3, Blocks.planks, Blocks.planks, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 0, 4, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 0, 4, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 4, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 4, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 4, 4, par3);
         int var4 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
         int var5 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);

         for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var4, var7, 4 + var6, var6, par3);
               if ((var6 > -1 || var7 <= 1) && (var6 > 0 || var7 <= 3) && (var6 > 1 || var7 <= 4 || var7 >= 6)) {
                  this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var5, var7, 4 + var6, 5 - var6, par3);
               }
            }
         }

         this.fillWithBlocks(par1, par3, 3, 4, 5, 3, 4, 10, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 7, 4, 2, 7, 4, 10, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 4, 5, 4, 4, 5, 10, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 6, 5, 4, 6, 5, 10, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 5, 6, 3, 5, 6, 10, Blocks.planks, Blocks.planks, false);
         int var10 = this.getMetadataWithOffset(Blocks.oak_stairs, 0);

         for (int var11 = 4; var11 >= 1; var11--) {
            this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, var11, 2 + var11, 7 - var11, par3);

            for (int var8 = 8 - var11; var8 <= 10; var8++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var10, var11, 2 + var11, var8, par3);
            }
         }

         int var12 = this.getMetadataWithOffset(Blocks.oak_stairs, 1);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 6, 6, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 7, 5, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var12, 6, 6, 4, par3);

         for (int var13 = 6; var13 <= 8; var13++) {
            for (int var9 = 5; var9 <= 10; var9++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.oak_stairs, var12, var13, 12 - var13, var9, par3);
            }
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 2, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 4, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 5, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 6, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 8, 2, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 8, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 8, 2, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 8, 2, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 8, 2, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 8, 2, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 2, 2, 6, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 2, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 2, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 2, 2, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 4, 4, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 5, 4, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 6, 4, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 5, 5, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 3, 1, par3);
         this.placeDoorAtCurrentPosition(par1, par3, par2, 2, 1, 0, this.getMetadataWithOffset(Blocks.wooden_door, 1));
         this.fillWithBlocks(par1, par3, 1, 0, -1, 3, 2, -1, Blocks.air, Blocks.air, false);
         if (this.getBlockAtCurrentPosition(par1, 2, 0, -1, par3).getMaterial() == Material.air
            && this.getBlockAtCurrentPosition(par1, 2, -1, -1, par3).getMaterial() != Material.air) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 2, 0, -1, par3);
         }

         for (int var14 = 0; var14 < 5; var14++) {
            for (int var16 = 0; var16 < 9; var16++) {
               this.clearCurrentPositionBlocksUpwards(par1, var16, 7, var14, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var16, -1, var14, par3);
            }
         }

         for (int var15 = 5; var15 < 11; var15++) {
            for (int var17 = 2; var17 < 9; var17++) {
               this.clearCurrentPositionBlocksUpwards(par1, var17, 7, var15, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var17, -1, var15, par3);
            }
         }

         this.spawnVillagers(par1, par3, 4, 1, 2, 2);
         return true;
      }
   }

   public static class House4Garden extends StructureVillagePieces.Village {
      private boolean isRoofAccessible;

      public House4Garden() {
      }

      public House4Garden(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
         this.isRoofAccessible = par3.nextBoolean();
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Terrace", this.isRoofAccessible);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.isRoofAccessible = var1.getBoolean("Terrace");
      }

      public static StructureVillagePieces.House4Garden func_74912_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 5, 6, 5, par7);
         return StructureComponent.findIntersecting(par2, var8) != null ? null : new StructureVillagePieces.House4Garden(par1, par8, par3, var8, par7);
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 6 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 0, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 0, 4, 0, 4, 4, 4, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 1, 4, 1, 3, 4, 3, Blocks.planks, Blocks.planks, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 0, 3, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 1, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.cobblestone, 0, 4, 3, 4, par3);
         this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 3, 3, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 4, 1, 1, 4, 3, 3, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 1, 4, 3, 3, 4, Blocks.planks, Blocks.planks, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 2, 2, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 4, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 1, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 1, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 1, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 2, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 3, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 3, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.planks, 0, 3, 1, 0, par3);
         if (this.getBlockAtCurrentPosition(par1, 2, 0, -1, par3).getMaterial() == Material.air
            && this.getBlockAtCurrentPosition(par1, 2, -1, -1, par3).getMaterial() != Material.air) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 2, 0, -1, par3);
         }

         this.fillWithBlocks(par1, par3, 1, 1, 1, 3, 3, 3, Blocks.air, Blocks.air, false);
         if (this.isRoofAccessible) {
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 0, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 2, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 3, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 0, 5, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 5, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 2, 5, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 3, 5, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 5, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 5, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 5, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 5, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 0, 5, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 0, 5, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 0, 5, 3, par3);
         }

         if (this.isRoofAccessible) {
            int var4 = this.getMetadataWithOffset(Blocks.ladder, 3);
            this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var4, 3, 1, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var4, 3, 2, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var4, 3, 3, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.ladder, var4, 3, 4, 3, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 3, 1, par3);

         for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
               this.clearCurrentPositionBlocksUpwards(par1, var5, 6, var6, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var5, -1, var6, par3);
            }
         }

         this.spawnVillagers(par1, par3, 1, 1, 2, 1);
         return true;
      }
   }

   public static class Path extends StructureVillagePieces.Road {
      private int averageGroundLevel;

      public Path() {
      }

      public Path(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
         this.averageGroundLevel = Math.max(par4.getXSize(), par4.getZSize());
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("Length", this.averageGroundLevel);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.averageGroundLevel = var1.getInteger("Length");
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         boolean var4 = false;

         for (int var5 = par3.nextInt(5); var5 < this.averageGroundLevel - 8; var5 += 2 + par3.nextInt(5)) {
            StructureComponent var6 = this.getNextComponentNN((StructureVillagePieces.Start)par1, par2, par3, 0, var5);
            if (var6 != null) {
               var5 += Math.max(var6.boundingBox.getXSize(), var6.boundingBox.getZSize());
               var4 = true;
            }
         }

         for (int var7 = par3.nextInt(5); var7 < this.averageGroundLevel - 8; var7 += 2 + par3.nextInt(5)) {
            StructureComponent var8 = this.getNextComponentPP((StructureVillagePieces.Start)par1, par2, par3, 0, var7);
            if (var8 != null) {
               var7 += Math.max(var8.boundingBox.getXSize(), var8.boundingBox.getZSize());
               var4 = true;
            }
         }

         if (var4 && par3.nextInt(3) > 0) {
            switch (this.coordBaseMode) {
               case 0:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ - 2,
                     1,
                     this.getComponentType()
                  );
                  break;
               case 1:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.minX,
                     this.boundingBox.minY,
                     this.boundingBox.minZ - 1,
                     2,
                     this.getComponentType()
                  );
                  break;
               case 2:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.minX - 1,
                     this.boundingBox.minY,
                     this.boundingBox.minZ,
                     1,
                     this.getComponentType()
                  );
                  break;
               case 3:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.maxX - 2,
                     this.boundingBox.minY,
                     this.boundingBox.minZ - 1,
                     2,
                     this.getComponentType()
                  );
            }
         }

         if (var4 && par3.nextInt(3) > 0) {
            switch (this.coordBaseMode) {
               case 0:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ - 2,
                     3,
                     this.getComponentType()
                  );
                  break;
               case 1:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.minX,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ + 1,
                     0,
                     this.getComponentType()
                  );
                  break;
               case 2:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.maxX + 1,
                     this.boundingBox.minY,
                     this.boundingBox.minZ,
                     3,
                     this.getComponentType()
                  );
                  break;
               case 3:
                  StructureVillagePieces.getNextComponentVillagePath(
                     (StructureVillagePieces.Start)par1,
                     par2,
                     par3,
                     this.boundingBox.maxX - 2,
                     this.boundingBox.minY,
                     this.boundingBox.maxZ + 1,
                     0,
                     this.getComponentType()
                  );
            }
         }
      }

      public static StructureBoundingBox func_74933_a(StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7) {
         for (int var7 = 7 * MathHelper.getRandomIntegerInRange(par3, 3, 5); var7 >= 7; var7 -= 7) {
            StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 3, 3, var7, par7);
            if (StructureComponent.findIntersecting(par2, var8) == null) {
               return var8;
            }
         }

         return null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         Block var4 = this.func_151558_b(Blocks.gravel, 0);

         for (int var5 = this.boundingBox.minX; var5 <= this.boundingBox.maxX; var5++) {
            for (int var6 = this.boundingBox.minZ; var6 <= this.boundingBox.maxZ; var6++) {
               if (par3.isVecInside(var5, 64, var6)) {
                  int var7 = par1.getTopSolidOrLiquidBlock(var5, var6) - 1;
                  par1.setBlock(var5, var7, var6, var4, 0, 2);
               }
            }
         }

         return true;
      }
   }

   public static class PieceWeight {
      public Class villagePieceClass;
      public final int villagePieceWeight;
      public int villagePiecesSpawned;
      public int villagePiecesLimit;

      public PieceWeight(Class par1, int par2, int par3) {
         this.villagePieceClass = par1;
         this.villagePieceWeight = par2;
         this.villagePiecesLimit = par3;
      }

      public boolean canSpawnMoreVillagePiecesOfType(int par1) {
         return this.villagePiecesLimit == 0 || this.villagePiecesSpawned < this.villagePiecesLimit;
      }

      public boolean canSpawnMoreVillagePieces() {
         return this.villagePiecesLimit == 0 || this.villagePiecesSpawned < this.villagePiecesLimit;
      }
   }

   public abstract static class Road extends StructureVillagePieces.Village {
      public Road() {
      }

      public Road(StructureVillagePieces.Start par1, int par2) {
         super(par1, par2);
      }
   }

   public static class Start extends StructureVillagePieces.Well {
      public WorldChunkManager worldChunkMngr;
      public boolean inDesert;
      public int terrainType;
      public StructureVillagePieces.PieceWeight structVillagePieceWeight;
      public List structureVillageWeightedPieceList;
      public List field_74932_i = new ArrayList();
      public List field_74930_j = new ArrayList();

      public Start() {
      }

      public Start(WorldChunkManager par1, int par2, Random par3, int par4, int par5, List par6, int par7) {
         super((StructureVillagePieces.Start)null, 0, par3, par4, par5);
         this.worldChunkMngr = par1;
         this.structureVillageWeightedPieceList = par6;
         this.terrainType = par7;
         BiomeGenBase var8 = par1.getBiomeGenAt(par4, par5);
         this.inDesert = var8 == BiomeGenBase.desert || var8 == BiomeGenBase.desertHills;
      }

      public WorldChunkManager getWorldChunkManager() {
         return this.worldChunkMngr;
      }
   }

   public static class Torch extends StructureVillagePieces.Village {
      public Torch() {
      }

      public Torch(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
      }

      public static StructureBoundingBox func_74904_a(StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7) {
         StructureBoundingBox var7 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 3, 4, 2, par7);
         return StructureComponent.findIntersecting(par2, var7) != null ? null : var7;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 4 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 0, 0, 0, 2, 3, 1, Blocks.air, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 0, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 2, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, 15, 1, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 0, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 1, 3, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 2, 3, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.torch, 0, 1, 3, -1, par3);
         return true;
      }
   }

   public abstract static class Village extends StructureComponent {
      public int field_143015_k = -1;
      private int villagersSpawned;
      private boolean field_143014_b;

      public Village() {
      }

      public Village(StructureVillagePieces.Start par1, int par2) {
         super(par2);
         if (par1 != null) {
            this.field_143014_b = par1.inDesert;
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         var1.setInteger("HPos", this.field_143015_k);
         var1.setInteger("VCount", this.villagersSpawned);
         var1.setBoolean("Desert", this.field_143014_b);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         this.field_143015_k = var1.getInteger("HPos");
         this.villagersSpawned = var1.getInteger("VCount");
         this.field_143014_b = var1.getBoolean("Desert");
      }

      public StructureComponent getNextComponentNN(StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5) {
         switch (this.coordBaseMode) {
            case 0:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 1, this.getComponentType()
               );
            case 1:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.minZ - 1, 2, this.getComponentType()
               );
            case 2:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.minX - 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 1, this.getComponentType()
               );
            case 3:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.minZ - 1, 2, this.getComponentType()
               );
            default:
               return null;
         }
      }

      public StructureComponent getNextComponentPP(StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5) {
         switch (this.coordBaseMode) {
            case 0:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 3, this.getComponentType()
               );
            case 1:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.maxZ + 1, 0, this.getComponentType()
               );
            case 2:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.maxX + 1, this.boundingBox.minY + par4, this.boundingBox.minZ + par5, 3, this.getComponentType()
               );
            case 3:
               return StructureVillagePieces.getNextVillageStructureComponent(
                  par1, par2, par3, this.boundingBox.minX + par5, this.boundingBox.minY + par4, this.boundingBox.maxZ + 1, 0, this.getComponentType()
               );
            default:
               return null;
         }
      }

      public int getAverageGroundLevel(World par1, StructureBoundingBox par2) {
         int var3 = 0;
         int var4 = 0;

         for (int var5 = this.boundingBox.minZ; var5 <= this.boundingBox.maxZ; var5++) {
            for (int var6 = this.boundingBox.minX; var6 <= this.boundingBox.maxX; var6++) {
               if (par2.isVecInside(var6, 64, var5)) {
                  var3 += Math.max(par1.getTopSolidOrLiquidBlock(var6, var5), par1.provider.getAverageGroundLevel());
                  var4++;
               }
            }
         }

         return var4 == 0 ? -1 : var3 / var4;
      }

      public static boolean canVillageGoDeeper(StructureBoundingBox par1) {
         return par1 != null && par1.minY > 10;
      }

      public void spawnVillagers(World par1, StructureBoundingBox par2, int par3, int par4, int par5, int par6) {
         if (this.villagersSpawned < par6) {
            for (int var7 = this.villagersSpawned; var7 < par6; var7++) {
               int var8 = this.getXWithOffset(par3 + var7, par5);
               int var9 = this.getYWithOffset(par4);
               int var10 = this.getZWithOffset(par3 + var7, par5);
               if (!par2.isVecInside(var8, var9, var10)) {
                  break;
               }

               this.villagersSpawned++;
               EntityVillager var11 = new EntityVillager(par1, this.getVillagerType(var7));
               var11.setLocationAndAngles((double)var8 + 0.0581395323048289 * 8.6F, (double)var9, (double)var10 + 0.8499999645352379 * 0.5882353F, 0.0F, 0.0F);
               par1.spawnEntityInWorld(var11);
            }
         }
      }

      public int getVillagerType(int par1) {
         return 0;
      }

      public Block func_151558_b(Block par1, int par2) {
         if (this.field_143014_b) {
            if (par1 == Blocks.log || par1 == Blocks.log2) {
               return Blocks.sandstone;
            }

            if (par1 == Blocks.cobblestone) {
               return Blocks.sandstone;
            }

            if (par1 == Blocks.planks) {
               return Blocks.sandstone;
            }

            if (par1 == Blocks.oak_stairs) {
               return Blocks.sandstone_stairs;
            }

            if (par1 == Blocks.stone_stairs) {
               return Blocks.sandstone_stairs;
            }

            if (par1 == Blocks.gravel) {
               return Blocks.sandstone;
            }
         }

         return par1;
      }

      public int func_151557_c(Block par1, int par2) {
         if (this.field_143014_b) {
            if (par1 == Blocks.log || par1 == Blocks.log2) {
               return 0;
            }

            if (par1 == Blocks.cobblestone) {
               return 0;
            }

            if (par1 == Blocks.planks) {
               return 2;
            }
         }

         return par2;
      }

      @Override
      public void placeBlockAtCurrentPosition(World var1, Block var2, int var3, int var4, int var5, int var6, StructureBoundingBox var7) {
         Block var8 = this.func_151558_b(var2, var3);
         int var9 = this.func_151557_c(var2, var3);
         super.placeBlockAtCurrentPosition(var1, var8, var9, var4, var5, var6, var7);
      }

      @Override
      public void fillWithBlocks(
         World var1, StructureBoundingBox var2, int var3, int var4, int var5, int var6, int var7, int var8, Block var9, Block var10, boolean var11
      ) {
         Block var12 = this.func_151558_b(var9, 0);
         int var13 = this.func_151557_c(var9, 0);
         Block var14 = this.func_151558_b(var10, 0);
         int var15 = this.func_151557_c(var10, 0);
         super.fillWithMetadataBlocks(var1, var2, var3, var4, var5, var6, var7, var8, var12, var13, var14, var15, var11);
      }

      @Override
      public void func_151554_b(World par1, Block par2, int par3, int par4, int par5, int par6, StructureBoundingBox par7) {
         Block var8 = this.func_151558_b(par2, par3);
         int var9 = this.func_151557_c(par2, par3);
         super.func_151554_b(par1, var8, var9, par4, par5, par6, par7);
      }
   }

   public static class Well extends StructureVillagePieces.Village {
      public Well() {
      }

      public Well(StructureVillagePieces.Start par1, int par2, Random par3, int par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par3.nextInt(4);
         switch (this.coordBaseMode) {
            case 0:
            case 2:
               this.boundingBox = new StructureBoundingBox(par4, 64, par5, par4 + 6 - 1, 78, par5 + 6 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(par4, 64, par5, par4 + 6 - 1, 78, par5 + 6 - 1);
         }
      }

      @Override
      public void buildComponent(StructureComponent par1, List par2, Random par3) {
         StructureVillagePieces.getNextComponentVillagePath(
            (StructureVillagePieces.Start)par1,
            par2,
            par3,
            this.boundingBox.minX - 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.minZ + 1,
            1,
            this.getComponentType()
         );
         StructureVillagePieces.getNextComponentVillagePath(
            (StructureVillagePieces.Start)par1,
            par2,
            par3,
            this.boundingBox.maxX + 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.minZ + 1,
            3,
            this.getComponentType()
         );
         StructureVillagePieces.getNextComponentVillagePath(
            (StructureVillagePieces.Start)par1,
            par2,
            par3,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.minZ - 1,
            2,
            this.getComponentType()
         );
         StructureVillagePieces.getNextComponentVillagePath(
            (StructureVillagePieces.Start)par1,
            par2,
            par3,
            this.boundingBox.minX + 1,
            this.boundingBox.maxY - 4,
            this.boundingBox.maxZ + 1,
            0,
            this.getComponentType()
         );
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 3, 0);
         }

         this.fillWithBlocks(par1, par3, 1, 0, 1, 4, 12, 4, Blocks.cobblestone, Blocks.flowing_water, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 12, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 3, 12, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 2, 12, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 3, 12, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 13, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 14, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 13, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 14, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 13, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 14, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 13, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 4, 14, 4, par3);
         this.fillWithBlocks(par1, par3, 1, 15, 1, 4, 15, 4, Blocks.cobblestone, Blocks.cobblestone, false);

         for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 5; var5++) {
               if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5) {
                  this.placeBlockAtCurrentPosition(par1, Blocks.gravel, 0, var5, 11, var4, par3);
                  this.clearCurrentPositionBlocksUpwards(par1, var5, 12, var4, par3);
               }
            }
         }

         return true;
      }
   }

   public static class WoodHut extends StructureVillagePieces.Village {
      private boolean isTallHouse;
      private int tablePosition;

      public WoodHut() {
      }

      public WoodHut(StructureVillagePieces.Start par1, int par2, Random par3, StructureBoundingBox par4, int par5) {
         super(par1, par2);
         this.coordBaseMode = par5;
         this.boundingBox = par4;
         this.isTallHouse = par3.nextBoolean();
         this.tablePosition = par3.nextInt(3);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setInteger("T", this.tablePosition);
         var1.setBoolean("C", this.isTallHouse);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.tablePosition = var1.getInteger("T");
         this.isTallHouse = var1.getBoolean("C");
      }

      public static StructureVillagePieces.WoodHut func_74908_a(
         StructureVillagePieces.Start par1, List par2, Random par3, int par4, int par5, int par6, int par7, int par8
      ) {
         StructureBoundingBox var8 = StructureBoundingBox.getComponentToAddBoundingBox(par4, par5, par6, 0, 0, 0, 4, 6, 5, par7);
         return canVillageGoDeeper(var8) && StructureComponent.findIntersecting(par2, var8) == null
            ? new StructureVillagePieces.WoodHut(par1, par8, par3, var8, par7)
            : null;
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (this.field_143015_k < 0) {
            this.field_143015_k = this.getAverageGroundLevel(par1, par3);
            if (this.field_143015_k < 0) {
               return true;
            }

            this.boundingBox.offset(0, this.field_143015_k - this.boundingBox.maxY + 6 - 1, 0);
         }

         this.fillWithBlocks(par1, par3, 1, 1, 1, 3, 5, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 0, 0, 0, 3, 0, 4, Blocks.cobblestone, Blocks.cobblestone, false);
         this.fillWithBlocks(par1, par3, 1, 0, 1, 2, 0, 3, Blocks.dirt, Blocks.dirt, false);
         if (this.isTallHouse) {
            this.fillWithBlocks(par1, par3, 1, 4, 1, 2, 4, 3, Blocks.log, Blocks.log, false);
         } else {
            this.fillWithBlocks(par1, par3, 1, 5, 1, 2, 5, 3, Blocks.log, Blocks.log, false);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 1, 4, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 2, 4, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 1, 4, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 2, 4, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 4, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 4, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 0, 4, 3, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 3, 4, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 3, 4, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.log, 0, 3, 4, 3, par3);
         this.fillWithBlocks(par1, par3, 0, 1, 0, 0, 3, 0, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 3, 1, 0, 3, 3, 0, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 0, 1, 4, 0, 3, 4, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 3, 1, 4, 3, 3, 4, Blocks.log, Blocks.log, false);
         this.fillWithBlocks(par1, par3, 0, 1, 1, 0, 3, 3, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 3, 1, 1, 3, 3, 3, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 1, 0, 2, 3, 0, Blocks.planks, Blocks.planks, false);
         this.fillWithBlocks(par1, par3, 1, 1, 4, 2, 3, 4, Blocks.planks, Blocks.planks, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 0, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.glass_pane, 0, 3, 2, 2, par3);
         if (this.tablePosition > 0) {
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, this.tablePosition, 1, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wooden_pressure_plate, 0, this.tablePosition, 2, 3, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 1, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 2, 0, par3);
         this.placeDoorAtCurrentPosition(par1, par3, par2, 1, 1, 0, this.getMetadataWithOffset(Blocks.wooden_door, 1));
         if (this.getBlockAtCurrentPosition(par1, 1, 0, -1, par3).getMaterial() == Material.air
            && this.getBlockAtCurrentPosition(par1, 1, -1, -1, par3).getMaterial() != Material.air) {
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, this.getMetadataWithOffset(Blocks.stone_stairs, 3), 1, 0, -1, par3);
         }

         for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 4; var5++) {
               this.clearCurrentPositionBlocksUpwards(par1, var5, 6, var4, par3);
               this.func_151554_b(par1, Blocks.cobblestone, 0, var5, -1, var4, par3);
            }
         }

         this.spawnVillagers(par1, par3, 1, 1, 2, 1);
         return true;
      }
   }
}
