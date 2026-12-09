package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockLever;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Direction;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class ComponentScatteredFeaturePieces {
   public static void registerScatteredFeaturePieces() {
      MapGenStructureIO.registerStructureComponent(ComponentScatteredFeaturePieces.DesertPyramid.class, "TeDP");
      MapGenStructureIO.registerStructureComponent(ComponentScatteredFeaturePieces.JunglePyramid.class, "TeJP");
      MapGenStructureIO.registerStructureComponent(ComponentScatteredFeaturePieces.SwampHut.class, "TeSH");
   }

   public static class DesertPyramid extends ComponentScatteredFeaturePieces.Feature {
      private boolean[] field_74940_h = new boolean[4];
      private static final WeightedRandomChestContent[] itemsToGenerateInTemple = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 2, 7, 15),
         new WeightedRandomChestContent(Items.emerald, 0, 1, 3, 2),
         new WeightedRandomChestContent(Items.bone, 0, 4, 6, 20),
         new WeightedRandomChestContent(Items.rotten_flesh, 0, 3, 7, 16),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item29, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item30, 0, 1, 1, 1)
      };

      public DesertPyramid() {
      }

      public DesertPyramid(Random par1, int par2, int par3) {
         super(par1, par2, 64, par3, 21, 15, 21);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("hasPlacedChest0", this.field_74940_h[0]);
         var1.setBoolean("hasPlacedChest1", this.field_74940_h[1]);
         var1.setBoolean("hasPlacedChest2", this.field_74940_h[2]);
         var1.setBoolean("hasPlacedChest3", this.field_74940_h[3]);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_74940_h[0] = var1.getBoolean("hasPlacedChest0");
         this.field_74940_h[1] = var1.getBoolean("hasPlacedChest1");
         this.field_74940_h[2] = var1.getBoolean("hasPlacedChest2");
         this.field_74940_h[3] = var1.getBoolean("hasPlacedChest3");
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         this.fillWithBlocks(par1, par3, 0, -4, 0, this.scatteredFeatureSizeX - 1, 0, this.scatteredFeatureSizeZ - 1, Blocks.sandstone, Blocks.sandstone, false);

         for (int var4 = 1; var4 <= 9; var4++) {
            this.fillWithBlocks(
               par1,
               par3,
               var4,
               var4,
               var4,
               this.scatteredFeatureSizeX - 1 - var4,
               var4,
               this.scatteredFeatureSizeZ - 1 - var4,
               Blocks.sandstone,
               Blocks.sandstone,
               false
            );
            this.fillWithBlocks(
               par1,
               par3,
               var4 + 1,
               var4,
               var4 + 1,
               this.scatteredFeatureSizeX - 2 - var4,
               var4,
               this.scatteredFeatureSizeZ - 2 - var4,
               Blocks.air,
               Blocks.air,
               false
            );
         }

         for (int var13 = 0; var13 < this.scatteredFeatureSizeX; var13++) {
            for (int var5 = 0; var5 < this.scatteredFeatureSizeZ; var5++) {
               int var6 = -5;
               this.func_151554_b(par1, Blocks.sandstone, 0, var13, var6, var5, par3);
            }
         }

         int var14 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 3);
         int var15 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 2);
         int var16 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 0);
         int var7 = this.getMetadataWithOffset(Blocks.sandstone_stairs, 1);
         int var8 = 1;
         int var9 = 11;
         this.fillWithBlocks(par1, par3, 0, 0, 0, 4, 9, 4, Blocks.sandstone, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 1, 10, 1, 3, 10, 3, Blocks.sandstone, Blocks.sandstone, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var14, 2, 10, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var15, 2, 10, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var16, 0, 10, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var7, 4, 10, 2, par3);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 5, 0, 0, this.scatteredFeatureSizeX - 1, 9, 4, Blocks.sandstone, Blocks.air, false);
         this.fillWithBlocks(
            par1, par3, this.scatteredFeatureSizeX - 4, 10, 1, this.scatteredFeatureSizeX - 2, 10, 3, Blocks.sandstone, Blocks.sandstone, false
         );
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var14, this.scatteredFeatureSizeX - 3, 10, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var15, this.scatteredFeatureSizeX - 3, 10, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var16, this.scatteredFeatureSizeX - 5, 10, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var7, this.scatteredFeatureSizeX - 1, 10, 2, par3);
         this.fillWithBlocks(par1, par3, 8, 0, 0, 12, 4, 4, Blocks.sandstone, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 9, 1, 0, 11, 3, 4, Blocks.air, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 9, 1, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 9, 2, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 9, 3, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 10, 3, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 11, 3, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 11, 2, 1, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 11, 1, 1, par3);
         this.fillWithBlocks(par1, par3, 4, 1, 1, 8, 3, 3, Blocks.sandstone, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 4, 1, 2, 8, 2, 2, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 12, 1, 1, 16, 3, 3, Blocks.sandstone, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 12, 1, 2, 16, 2, 2, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, 5, 4, 5, this.scatteredFeatureSizeX - 6, 4, this.scatteredFeatureSizeZ - 6, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, 9, 4, 9, 11, 4, 11, Blocks.air, Blocks.air, false);
         this.fillWithMetadataBlocks(par1, par3, 8, 1, 8, 8, 3, 8, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithMetadataBlocks(par1, par3, 12, 1, 8, 12, 3, 8, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithMetadataBlocks(par1, par3, 8, 1, 12, 8, 3, 12, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithMetadataBlocks(par1, par3, 12, 1, 12, 12, 3, 12, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithBlocks(par1, par3, 1, 1, 5, 4, 4, 11, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 5, 1, 5, this.scatteredFeatureSizeX - 2, 4, 11, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, 6, 7, 9, 6, 7, 11, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 7, 7, 9, this.scatteredFeatureSizeX - 7, 7, 11, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithMetadataBlocks(par1, par3, 5, 5, 9, 5, 7, 11, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithMetadataBlocks(
            par1, par3, this.scatteredFeatureSizeX - 6, 5, 9, this.scatteredFeatureSizeX - 6, 7, 11, Blocks.sandstone, 2, Blocks.sandstone, 2, false
         );
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 5, 5, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 5, 6, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 6, 6, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, this.scatteredFeatureSizeX - 6, 5, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, this.scatteredFeatureSizeX - 6, 6, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, this.scatteredFeatureSizeX - 7, 6, 10, par3);
         this.fillWithBlocks(par1, par3, 2, 4, 4, 2, 6, 4, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 3, 4, 4, this.scatteredFeatureSizeX - 3, 6, 4, Blocks.air, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var14, 2, 4, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var14, 2, 3, 4, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var14, this.scatteredFeatureSizeX - 3, 4, 5, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var14, this.scatteredFeatureSizeX - 3, 3, 4, par3);
         this.fillWithBlocks(par1, par3, 1, 1, 3, 2, 2, 3, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 3, 1, 3, this.scatteredFeatureSizeX - 2, 2, 3, Blocks.sandstone, Blocks.sandstone, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, 0, 1, 1, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, 0, this.scatteredFeatureSizeX - 2, 1, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 1, 1, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_slab, 1, this.scatteredFeatureSizeX - 2, 2, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var7, 2, 1, 2, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone_stairs, var16, this.scatteredFeatureSizeX - 3, 1, 2, par3);
         this.fillWithBlocks(par1, par3, 4, 3, 5, 4, 3, 18, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 5, 3, 5, this.scatteredFeatureSizeX - 5, 3, 17, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, 3, 1, 5, 4, 2, 16, Blocks.air, Blocks.air, false);
         this.fillWithBlocks(par1, par3, this.scatteredFeatureSizeX - 6, 1, 5, this.scatteredFeatureSizeX - 5, 2, 16, Blocks.air, Blocks.air, false);

         for (int var10 = 5; var10 <= 17; var10 += 2) {
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 4, 1, var10, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, 4, 2, var10, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, this.scatteredFeatureSizeX - 5, 1, var10, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, this.scatteredFeatureSizeX - 5, 2, var10, par3);
         }

         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 10, 0, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 10, 0, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 9, 0, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 11, 0, 9, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 8, 0, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 12, 0, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 7, 0, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 13, 0, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 9, 0, 11, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 11, 0, 11, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 10, 0, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 10, 0, 13, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var9, 10, 0, 10, par3);

         for (int var17 = 0; var17 <= this.scatteredFeatureSizeX - 1; var17 += this.scatteredFeatureSizeX - 1) {
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 2, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 2, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 2, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 3, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 3, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 4, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, var17, 4, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 4, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 5, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 5, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 5, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 6, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, var17, 6, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 6, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 7, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 7, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var17, 7, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 8, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 8, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var17, 8, 3, par3);
         }

         for (int var18 = 2; var18 <= this.scatteredFeatureSizeX - 3; var18 += this.scatteredFeatureSizeX - 3 - 2) {
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 - 1, 2, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18, 2, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 + 1, 2, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 - 1, 3, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18, 3, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 + 1, 3, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18 - 1, 4, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, var18, 4, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18 + 1, 4, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 - 1, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 + 1, 5, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18 - 1, 6, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, var18, 6, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18 + 1, 6, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18 - 1, 7, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18, 7, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, var18 + 1, 7, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 - 1, 8, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18, 8, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, var18 + 1, 8, 0, par3);
         }

         this.fillWithMetadataBlocks(par1, par3, 8, 4, 0, 12, 6, 0, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 8, 6, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 12, 6, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 9, 5, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, 10, 5, 0, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.wool, var8, 11, 5, 0, par3);
         this.fillWithMetadataBlocks(par1, par3, 8, -14, 8, 12, -11, 12, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithMetadataBlocks(par1, par3, 8, -10, 8, 12, -10, 12, Blocks.sandstone, 1, Blocks.sandstone, 1, false);
         this.fillWithMetadataBlocks(par1, par3, 8, -9, 8, 12, -9, 12, Blocks.sandstone, 2, Blocks.sandstone, 2, false);
         this.fillWithBlocks(par1, par3, 8, -8, 8, 12, -1, 12, Blocks.sandstone, Blocks.sandstone, false);
         this.fillWithBlocks(par1, par3, 9, -11, 9, 11, -1, 11, Blocks.air, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.stone_pressure_plate, 0, 10, -11, 10, par3);
         this.fillWithBlocks(par1, par3, 9, -13, 9, 11, -13, 11, Blocks.tnt, Blocks.air, false);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 8, -11, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 8, -10, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, 7, -10, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 7, -11, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 12, -11, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 12, -10, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, 13, -10, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 13, -11, 10, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 10, -11, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 10, -10, 8, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, 10, -10, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 10, -11, 7, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 10, -11, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 10, -10, 12, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 1, 10, -10, 13, par3);
         this.placeBlockAtCurrentPosition(par1, Blocks.sandstone, 2, 10, -11, 13, par3);

         for (int var19 = 0; var19 < 4; var19++) {
            if (!this.field_74940_h[var19]) {
               int var11 = Direction.offsetX[var19] * 2;
               int var12 = Direction.offsetZ[var19] * 2;
               this.field_74940_h[var19] = this.generateStructureChestContents(
                  par1,
                  par3,
                  par2,
                  10 + var11,
                  -11,
                  10 + var12,
                  WeightedRandomChestContent.func_92080_a(itemsToGenerateInTemple, Items.enchanted_book.func_92114_b(par2)),
                  2 + par2.nextInt(5)
               );
            }
         }

         return true;
      }
   }

   public abstract static class Feature extends StructureComponent {
      public int scatteredFeatureSizeX;
      public int scatteredFeatureSizeY;
      public int scatteredFeatureSizeZ;
      public int field_74936_d = -1;

      public Feature() {
      }

      public Feature(Random par1, int par2, int par3, int par4, int par5, int par6, int par7) {
         super(0);
         this.scatteredFeatureSizeX = par5;
         this.scatteredFeatureSizeY = par6;
         this.scatteredFeatureSizeZ = par7;
         this.coordBaseMode = par1.nextInt(4);
         switch (this.coordBaseMode) {
            case 0:
            case 2:
               this.boundingBox = new StructureBoundingBox(par2, par3, par4, par2 + par5 - 1, par3 + par6 - 1, par4 + par7 - 1);
               break;
            default:
               this.boundingBox = new StructureBoundingBox(par2, par3, par4, par2 + par7 - 1, par3 + par6 - 1, par4 + par5 - 1);
         }
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         var1.setInteger("Width", this.scatteredFeatureSizeX);
         var1.setInteger("Height", this.scatteredFeatureSizeY);
         var1.setInteger("Depth", this.scatteredFeatureSizeZ);
         var1.setInteger("HPos", this.field_74936_d);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         this.scatteredFeatureSizeX = var1.getInteger("Width");
         this.scatteredFeatureSizeY = var1.getInteger("Height");
         this.scatteredFeatureSizeZ = var1.getInteger("Depth");
         this.field_74936_d = var1.getInteger("HPos");
      }

      public boolean func_74935_a(World par1, StructureBoundingBox par2, int par3) {
         if (this.field_74936_d >= 0) {
            return true;
         } else {
            int var4 = 0;
            int var5 = 0;

            for (int var6 = this.boundingBox.minZ; var6 <= this.boundingBox.maxZ; var6++) {
               for (int var7 = this.boundingBox.minX; var7 <= this.boundingBox.maxX; var7++) {
                  if (par2.isVecInside(var7, 64, var6)) {
                     var4 += Math.max(par1.getTopSolidOrLiquidBlock(var7, var6), par1.provider.getAverageGroundLevel());
                     var5++;
                  }
               }
            }

            if (var5 == 0) {
               return false;
            } else {
               this.field_74936_d = var4 / var5;
               this.boundingBox.offset(0, this.field_74936_d - this.boundingBox.minY + par3, 0);
               return true;
            }
         }
      }
   }

   public static class JunglePyramid extends ComponentScatteredFeaturePieces.Feature {
      private boolean field_74947_h;
      private boolean field_74948_i;
      private boolean field_74945_j;
      private boolean field_74946_k;
      private static final WeightedRandomChestContent[] junglePyramidsChestContents = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3),
         new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10),
         new WeightedRandomChestContent(Items.gold_ingot, 0, 2, 7, 15),
         new WeightedRandomChestContent(Items.emerald, 0, 1, 3, 2),
         new WeightedRandomChestContent(Items.bone, 0, 4, 6, 20),
         new WeightedRandomChestContent(Items.rotten_flesh, 0, 3, 7, 16),
         new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3),
         new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item29, 0, 1, 1, 1),
         new WeightedRandomChestContent(Items.item30, 0, 1, 1, 1)
      };
      private static final WeightedRandomChestContent[] junglePyramidsDispenserContents = new WeightedRandomChestContent[]{
         new WeightedRandomChestContent(Items.arrow, 0, 2, 7, 30)
      };
      private static ComponentScatteredFeaturePieces.JunglePyramid.Stones junglePyramidsRandomScatteredStones = new ComponentScatteredFeaturePieces.JunglePyramid.Stones(
         null
      );

      public JunglePyramid() {
      }

      public JunglePyramid(Random par1, int par2, int par3) {
         super(par1, par2, 64, par3, 12, 10, 15);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("placedMainChest", this.field_74947_h);
         var1.setBoolean("placedHiddenChest", this.field_74948_i);
         var1.setBoolean("placedTrap1", this.field_74945_j);
         var1.setBoolean("placedTrap2", this.field_74946_k);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.field_74947_h = var1.getBoolean("placedMainChest");
         this.field_74948_i = var1.getBoolean("placedHiddenChest");
         this.field_74945_j = var1.getBoolean("placedTrap1");
         this.field_74946_k = var1.getBoolean("placedTrap2");
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (!this.func_74935_a(par1, par3, 0)) {
            return false;
         } else {
            int var4 = this.getMetadataWithOffset(Blocks.stone_stairs, 3);
            int var5 = this.getMetadataWithOffset(Blocks.stone_stairs, 2);
            int var6 = this.getMetadataWithOffset(Blocks.stone_stairs, 0);
            int var7 = this.getMetadataWithOffset(Blocks.stone_stairs, 1);
            this.fillWithRandomizedBlocks(
               par1, par3, 0, -4, 0, this.scatteredFeatureSizeX - 1, 0, this.scatteredFeatureSizeZ - 1, false, par2, junglePyramidsRandomScatteredStones
            );
            this.fillWithRandomizedBlocks(par1, par3, 2, 1, 2, 9, 2, 2, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 2, 1, 12, 9, 2, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 2, 1, 3, 2, 2, 11, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 9, 1, 3, 9, 2, 11, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 1, 3, 1, 10, 6, 1, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 1, 3, 13, 10, 6, 13, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 1, 3, 2, 1, 6, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 10, 3, 2, 10, 6, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 2, 3, 2, 9, 3, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 2, 6, 2, 9, 6, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 3, 7, 3, 8, 7, 11, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 8, 4, 7, 8, 10, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithAir(par1, par3, 3, 1, 3, 8, 2, 11);
            this.fillWithAir(par1, par3, 4, 3, 6, 7, 3, 9);
            this.fillWithAir(par1, par3, 2, 4, 2, 9, 5, 12);
            this.fillWithAir(par1, par3, 4, 6, 5, 7, 6, 9);
            this.fillWithAir(par1, par3, 5, 7, 6, 6, 7, 8);
            this.fillWithAir(par1, par3, 5, 1, 2, 6, 2, 2);
            this.fillWithAir(par1, par3, 5, 2, 12, 6, 2, 12);
            this.fillWithAir(par1, par3, 5, 5, 1, 6, 5, 1);
            this.fillWithAir(par1, par3, 5, 5, 13, 6, 5, 13);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 5, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 10, 5, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 5, 9, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 10, 5, 9, par3);

            for (int var8 = 0; var8 <= 14; var8 += 14) {
               this.fillWithRandomizedBlocks(par1, par3, 2, 4, var8, 2, 5, var8, false, par2, junglePyramidsRandomScatteredStones);
               this.fillWithRandomizedBlocks(par1, par3, 4, 4, var8, 4, 5, var8, false, par2, junglePyramidsRandomScatteredStones);
               this.fillWithRandomizedBlocks(par1, par3, 7, 4, var8, 7, 5, var8, false, par2, junglePyramidsRandomScatteredStones);
               this.fillWithRandomizedBlocks(par1, par3, 9, 4, var8, 9, 5, var8, false, par2, junglePyramidsRandomScatteredStones);
            }

            this.fillWithRandomizedBlocks(par1, par3, 5, 6, 0, 6, 6, 0, false, par2, junglePyramidsRandomScatteredStones);

            for (int var10 = 0; var10 <= 11; var10 += 11) {
               for (int var9 = 2; var9 <= 12; var9 += 2) {
                  this.fillWithRandomizedBlocks(par1, par3, var10, 4, var9, var10, 5, var9, false, par2, junglePyramidsRandomScatteredStones);
               }

               this.fillWithRandomizedBlocks(par1, par3, var10, 6, 5, var10, 6, 5, false, par2, junglePyramidsRandomScatteredStones);
               this.fillWithRandomizedBlocks(par1, par3, var10, 6, 9, var10, 6, 9, false, par2, junglePyramidsRandomScatteredStones);
            }

            this.fillWithRandomizedBlocks(par1, par3, 2, 7, 2, 2, 9, 2, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 9, 7, 2, 9, 9, 2, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 2, 7, 12, 2, 9, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 9, 7, 12, 9, 9, 12, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 9, 4, 4, 9, 4, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 7, 9, 4, 7, 9, 4, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 9, 10, 4, 9, 10, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 7, 9, 10, 7, 9, 10, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 5, 9, 7, 6, 9, 7, false, par2, junglePyramidsRandomScatteredStones);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 5, 9, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 6, 9, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var5, 5, 9, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var5, 6, 9, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 4, 0, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 5, 0, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 6, 0, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 7, 0, 0, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 4, 1, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 4, 2, 9, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 4, 3, 10, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 7, 1, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 7, 2, 9, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var4, 7, 3, 10, par3);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 9, 4, 1, 9, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 7, 1, 9, 7, 1, 9, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 4, 1, 10, 7, 2, 10, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 5, 4, 5, 6, 4, 5, false, par2, junglePyramidsRandomScatteredStones);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var6, 4, 4, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var7, 7, 4, 5, par3);

            for (int var11 = 0; var11 < 4; var11++) {
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var5, 5, 0 - var11, 6 + var11, par3);
               this.placeBlockAtCurrentPosition(par1, Blocks.stone_stairs, var5, 6, 0 - var11, 6 + var11, par3);
               this.fillWithAir(par1, par3, 5, 0 - var11, 7 + var11, 6, 0 - var11, 9 + var11);
            }

            this.fillWithAir(par1, par3, 1, -3, 12, 10, -1, 13);
            this.fillWithAir(par1, par3, 1, -3, 1, 3, -1, 13);
            this.fillWithAir(par1, par3, 1, -3, 1, 9, -1, 5);

            for (int var12 = 1; var12 <= 13; var12 += 2) {
               this.fillWithRandomizedBlocks(par1, par3, 1, -3, var12, 1, -2, var12, false, par2, junglePyramidsRandomScatteredStones);
            }

            for (int var13 = 2; var13 <= 12; var13 += 2) {
               this.fillWithRandomizedBlocks(par1, par3, 1, -1, var13, 3, -1, var13, false, par2, junglePyramidsRandomScatteredStones);
            }

            this.fillWithRandomizedBlocks(par1, par3, 2, -2, 1, 5, -2, 1, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 7, -2, 1, 9, -2, 1, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 6, -3, 1, 6, -3, 1, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 6, -1, 1, 6, -1, 1, false, par2, junglePyramidsRandomScatteredStones);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire_hook, this.getMetadataWithOffset(Blocks.tripwire_hook, 3) | 4, 1, -3, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire_hook, this.getMetadataWithOffset(Blocks.tripwire_hook, 1) | 4, 4, -3, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire, 4, 2, -3, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire, 4, 3, -3, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 7, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 5, -3, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 4, -3, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 3, -3, 1, par3);
            if (!this.field_74945_j) {
               this.field_74945_j = this.generateStructureDispenserContents(par1, par3, par2, 3, -2, 1, 2, junglePyramidsDispenserContents, 2);
            }

            this.placeBlockAtCurrentPosition(par1, Blocks.vine, 15, 3, -2, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire_hook, this.getMetadataWithOffset(Blocks.tripwire_hook, 2) | 4, 7, -3, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire_hook, this.getMetadataWithOffset(Blocks.tripwire_hook, 0) | 4, 7, -3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire, 4, 7, -3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire, 4, 7, -3, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.tripwire, 4, 7, -3, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 8, -3, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 9, -3, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 9, -3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 9, -3, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 9, -2, 4, par3);
            if (!this.field_74946_k) {
               this.field_74946_k = this.generateStructureDispenserContents(par1, par3, par2, 9, -2, 3, 4, junglePyramidsDispenserContents, 2);
            }

            this.placeBlockAtCurrentPosition(par1, Blocks.vine, 15, 8, -1, 3, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.vine, 15, 8, -2, 3, par3);
            if (!this.field_74947_h) {
               this.field_74947_h = this.generateStructureChestContents(
                  par1,
                  par3,
                  par2,
                  8,
                  -3,
                  3,
                  WeightedRandomChestContent.func_92080_a(junglePyramidsChestContents, Items.enchanted_book.func_92114_b(par2)),
                  2 + par2.nextInt(5)
               );
            }

            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 9, -3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 8, -3, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 4, -3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 5, -2, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 5, -1, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 6, -3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 7, -2, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 7, -1, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 8, -3, 5, par3);
            this.fillWithRandomizedBlocks(par1, par3, 9, -1, 1, 9, -1, 5, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithAir(par1, par3, 8, -3, 8, 10, -1, 10);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 3, 8, -2, 11, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 3, 9, -2, 11, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.stonebrick, 3, 10, -2, 11, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.lever, BlockLever.invertMetadata(this.getMetadataWithOffset(Blocks.lever, 2)), 8, -2, 12, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.lever, BlockLever.invertMetadata(this.getMetadataWithOffset(Blocks.lever, 2)), 9, -2, 12, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.lever, BlockLever.invertMetadata(this.getMetadataWithOffset(Blocks.lever, 2)), 10, -2, 12, par3);
            this.fillWithRandomizedBlocks(par1, par3, 8, -3, 8, 8, -3, 10, false, par2, junglePyramidsRandomScatteredStones);
            this.fillWithRandomizedBlocks(par1, par3, 10, -3, 8, 10, -3, 10, false, par2, junglePyramidsRandomScatteredStones);
            this.placeBlockAtCurrentPosition(par1, Blocks.mossy_cobblestone, 0, 10, -2, 9, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 8, -2, 9, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 8, -2, 10, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.redstone_wire, 0, 10, -1, 9, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sticky_piston, 1, 9, -2, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sticky_piston, this.getMetadataWithOffset(Blocks.sticky_piston, 4), 10, -2, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.sticky_piston, this.getMetadataWithOffset(Blocks.sticky_piston, 4), 10, -1, 8, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.unpowered_repeater, this.getMetadataWithOffset(Blocks.unpowered_repeater, 2), 10, -2, 10, par3);
            if (!this.field_74948_i) {
               this.field_74948_i = this.generateStructureChestContents(
                  par1,
                  par3,
                  par2,
                  9,
                  -3,
                  10,
                  WeightedRandomChestContent.func_92080_a(junglePyramidsChestContents, Items.enchanted_book.func_92114_b(par2)),
                  2 + par2.nextInt(5)
               );
            }

            return true;
         }
      }

      public static class Stones extends StructureComponent.BlockSelector {
         private Stones() {
         }

         @Override
         public void selectBlocks(Random par1, int par2, int par3, int par4, boolean par5) {
            if (par1.nextFloat() < 1.4912281F * 0.2682353F) {
               this.field_151562_a = Blocks.cobblestone;
            } else {
               this.field_151562_a = Blocks.mossy_cobblestone;
            }
         }

         public Stones(Object par1) {
            this();
         }
      }
   }

   public static class SwampHut extends ComponentScatteredFeaturePieces.Feature {
      private boolean hasWitch;

      public SwampHut() {
      }

      public SwampHut(Random par1, int par2, int par3) {
         super(par1, par2, 64, par3, 7, 5, 9);
      }

      @Override
      public void writeStructureToNBT(NBTTagCompound var1) {
         super.writeStructureToNBT(var1);
         var1.setBoolean("Witch", this.hasWitch);
      }

      @Override
      public void readStructureFromNBT(NBTTagCompound var1) {
         super.readStructureFromNBT(var1);
         this.hasWitch = var1.getBoolean("Witch");
      }

      @Override
      public boolean addComponentParts(World par1, Random par2, StructureBoundingBox par3) {
         if (!this.func_74935_a(par1, par3, 0)) {
            return false;
         } else {
            this.fillWithMetadataBlocks(par1, par3, 1, 1, 1, 5, 1, 7, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithMetadataBlocks(par1, par3, 1, 4, 2, 5, 4, 7, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithMetadataBlocks(par1, par3, 2, 1, 0, 4, 1, 0, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithMetadataBlocks(par1, par3, 2, 2, 2, 3, 3, 2, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithMetadataBlocks(par1, par3, 1, 2, 3, 1, 3, 6, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithMetadataBlocks(par1, par3, 5, 2, 3, 5, 3, 6, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithMetadataBlocks(par1, par3, 2, 2, 7, 4, 3, 7, Blocks.planks, 1, Blocks.planks, 1, false);
            this.fillWithBlocks(par1, par3, 1, 0, 2, 1, 3, 2, Blocks.log, Blocks.log, false);
            this.fillWithBlocks(par1, par3, 5, 0, 2, 5, 3, 2, Blocks.log, Blocks.log, false);
            this.fillWithBlocks(par1, par3, 1, 0, 7, 1, 3, 7, Blocks.log, Blocks.log, false);
            this.fillWithBlocks(par1, par3, 5, 0, 7, 5, 3, 7, Blocks.log, Blocks.log, false);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 2, 3, 2, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 3, 3, 7, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 1, 3, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 5, 3, 4, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.air, 0, 5, 3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.flower_pot, 7, 1, 3, 5, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.crafting_table, 0, 3, 2, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.cauldron, 0, 4, 2, 6, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 1, 2, 1, par3);
            this.placeBlockAtCurrentPosition(par1, Blocks.fence, 0, 5, 2, 1, par3);
            int var4 = this.getMetadataWithOffset(Blocks.oak_stairs, 3);
            int var5 = this.getMetadataWithOffset(Blocks.oak_stairs, 1);
            int var6 = this.getMetadataWithOffset(Blocks.oak_stairs, 0);
            int var7 = this.getMetadataWithOffset(Blocks.oak_stairs, 2);
            this.fillWithMetadataBlocks(par1, par3, 0, 4, 1, 6, 4, 1, Blocks.spruce_stairs, var4, Blocks.spruce_stairs, var4, false);
            this.fillWithMetadataBlocks(par1, par3, 0, 4, 2, 0, 4, 7, Blocks.spruce_stairs, var6, Blocks.spruce_stairs, var6, false);
            this.fillWithMetadataBlocks(par1, par3, 6, 4, 2, 6, 4, 7, Blocks.spruce_stairs, var5, Blocks.spruce_stairs, var5, false);
            this.fillWithMetadataBlocks(par1, par3, 0, 4, 8, 6, 4, 8, Blocks.spruce_stairs, var7, Blocks.spruce_stairs, var7, false);

            for (int var8 = 2; var8 <= 7; var8 += 5) {
               for (int var9 = 1; var9 <= 5; var9 += 4) {
                  this.func_151554_b(par1, Blocks.log, 0, var9, -1, var8, par3);
               }
            }

            if (!this.hasWitch) {
               int var12 = this.getXWithOffset(2, 5);
               int var13 = this.getYWithOffset(2);
               int var10 = this.getZWithOffset(2, 5);
               if (par3.isVecInside(var12, var13, var10)) {
                  this.hasWitch = true;
                  EntityWitch var11 = new EntityWitch(par1);
                  var11.setLocationAndAngles(
                     (double)var12 + 0.34285715F * 1.4583332934934243, (double)var13, (double)var10 + 0.48666665970484424 * 1.0273973F, 0.0F, 0.0F
                  );
                  var11.onSpawnWithEgg((IEntityLivingData)null);
                  par1.spawnEntityInWorld(var11);
               }
            }

            return true;
         }
      }
   }
}
