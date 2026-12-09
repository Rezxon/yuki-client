package net.minecraft.world.gen.structure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;

public abstract class MapGenStructure extends MapGenBase {
   private MapGenStructureData field_143029_e;
   public Map structureMap = new HashMap();

   public abstract String getStructureName();

   @Override
   public final void func_151538_a(World worldIn, final int par2, final int par3, int par4, int par5, Block[] par6) {
      this.func_143027_a(worldIn);
      if (!this.structureMap.containsKey(ChunkCoordIntPair.chunkXZ2Int(par2, par3))) {
         this.rand.nextInt();

         try {
            if (this.canSpawnStructureAtCoords(par2, par3)) {
               StructureStart var7 = this.getStructureStart(par2, par3);
               this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(par2, par3), var7);
               this.func_143026_a(par2, par3, var7);
            }
         } catch (Throwable var10) {
            CrashReport var8 = CrashReport.makeCrashReport(var10, "Exception preparing structure feature");
            CrashReportCategory var9 = var8.makeCategory("Feature being prepared");
            var9.addCrashSectionCallable("Is feature chunk", new Callable() {
               public String call() {
                  return MapGenStructure.this.canSpawnStructureAtCoords(par2, par3) ? "True" : "False";
               }
            });
            var9.addCrashSection("Chunk location", String.format("%d,%d", par2, par3));
            var9.addCrashSectionCallable("Chunk pos hash", new Callable() {
               public String call() {
                  return String.valueOf(ChunkCoordIntPair.chunkXZ2Int(par2, par3));
               }
            });
            var9.addCrashSectionCallable("Structure type", new Callable() {
               public String call() {
                  return MapGenStructure.this.getClass().getCanonicalName();
               }
            });
            throw new ReportedException(var8);
         }
      }
   }

   public boolean generateStructuresInChunk(World par1, Random par2, int par3, int par4) {
      this.func_143027_a(par1);
      int var5 = (par3 << 4) + 8;
      int var6 = (par4 << 4) + 8;
      boolean var7 = false;

      for (StructureStart var9 : (Iterable<StructureStart>)(Iterable)this.structureMap.values()) {
         if (var9.isSizeableStructure() && var9.getBoundingBox().intersectsWith(var5, var6, var5 + 15, var6 + 15)) {
            var9.generateStructure(par1, par2, new StructureBoundingBox(var5, var6, var5 + 15, var6 + 15));
            var7 = true;
            this.func_143026_a(var9.func_143019_e(), var9.func_143018_f(), var9);
         }
      }

      return var7;
   }

   public boolean hasStructureAt(int par1, int par2, int par3) {
      this.func_143027_a(this.worldObj);
      return this.func_143028_c(par1, par2, par3) != null;
   }

   public StructureStart func_143028_c(int par1, int par2, int par3) {
      for (StructureStart var5 : (Iterable<StructureStart>)(Iterable)this.structureMap.values()) {
         if (var5.isSizeableStructure() && var5.getBoundingBox().intersectsWith(par1, par3, par1, par3)) {
            for (StructureComponent var7 : (Iterable<StructureComponent>)(Iterable)var5.getComponents()) {
               if (var7.getBoundingBox().isVecInside(par1, par2, par3)) {
                  return var5;
               }
            }
         }
      }

      return null;
   }

   public boolean func_142038_b(int par1, int par2, int par3) {
      this.func_143027_a(this.worldObj);

      for (StructureStart var5 : (Iterable<StructureStart>)(Iterable)this.structureMap.values()) {
         if (var5.isSizeableStructure()) {
            return var5.getBoundingBox().intersectsWith(par1, par3, par1, par3);
         }
      }

      return false;
   }

   public ChunkPosition getNearestInstance(World var1, int var2, int var3, int var4) {
      this.worldObj = var1;
      this.func_143027_a(var1);
      this.rand.setSeed(var1.getSeed());
      long var5 = this.rand.nextLong();
      long var7 = this.rand.nextLong();
      long var9 = (long)(var2 >> 4) * var5;
      long var11 = (long)(var4 >> 4) * var7;
      this.rand.setSeed(var9 ^ var11 ^ var1.getSeed());
      this.func_151538_a(var1, var2 >> 4, var4 >> 4, 0, 0, (Block[])null);
      double var13 = 2.2222223F * 8.089618721137341E307;
      ChunkPosition var15 = null;

      for (StructureStart var23 : (Iterable<StructureStart>)(Iterable)this.structureMap.values()) {
         if (var23.isSizeableStructure()) {
            StructureComponent var24 = (StructureComponent)var23.getComponents().get(0);
            ChunkPosition var17 = var24.func_151553_a();
            int var18 = var17.chunkPosX - var2;
            int var19 = var17.chunkPosY - var3;
            int var20 = var17.chunkPosZ - var4;
            double var21 = (double)(var18 * var18 + var19 * var19 + var20 * var20);
            if (var21 < var13) {
               var13 = var21;
               var15 = var17;
            }
         }
      }

      if (var15 != null) {
         return var15;
      } else {
         List var31 = this.getCoordList();
         if (var31 != null) {
            ChunkPosition var32 = null;

            for (ChunkPosition var26 : (Iterable<ChunkPosition>)(Iterable)var31) {
               int var27 = var26.chunkPosX - var2;
               int var28 = var26.chunkPosY - var3;
               int var29 = var26.chunkPosZ - var4;
               double var30 = (double)(var27 * var27 + var28 * var28 + var29 * var29);
               if (var30 < var13) {
                  var13 = var30;
                  var32 = var26;
               }
            }

            return var32;
         } else {
            return null;
         }
      }
   }

   public List getCoordList() {
      return null;
   }

   private void func_143027_a(World par1) {
      if (this.field_143029_e == null) {
         this.field_143029_e = (MapGenStructureData)par1.loadItemData(MapGenStructureData.class, this.getStructureName());
         if (this.field_143029_e == null) {
            this.field_143029_e = new MapGenStructureData(this.getStructureName());
            par1.setItemData(this.getStructureName(), this.field_143029_e);
         } else {
            NBTTagCompound var2 = this.field_143029_e.func_143041_a();

            for (String var4 : (Iterable<String>)(Iterable)var2.getKeySet()) {
               NBTBase var5 = var2.getTag(var4);
               if (var5.getId() == 10) {
                  NBTTagCompound var6 = (NBTTagCompound)var5;
                  if (var6.hasKey("ChunkX") && var6.hasKey("ChunkZ")) {
                     int var7 = var6.getInteger("ChunkX");
                     int var8 = var6.getInteger("ChunkZ");
                     StructureStart var9 = MapGenStructureIO.func_143035_a(var6, par1);
                     if (var9 != null) {
                        this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(var7, var8), var9);
                     }
                  }
               }
            }
         }
      }
   }

   private void func_143026_a(int par1, int par2, StructureStart par3) {
      this.field_143029_e.func_143043_a(par3.func_143021_a(par1, par2), par1, par2);
      this.field_143029_e.markDirty();
   }

   public abstract boolean canSpawnStructureAtCoords(int p_75047_1_, int p_75047_2_);

   public abstract StructureStart getStructureStart(int p_75049_1_, int p_75049_2_);
}
