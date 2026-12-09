package net.minecraft.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public final class SpawnerAnimals {
   private HashMap eligibleChunksForSpawning = new HashMap();
   private Map mapSampleEntitiesByClass = new HashMap();
   private int lastPlayerChunkX = Integer.MAX_VALUE;
   private int lastPlayerChunkZ = Integer.MAX_VALUE;

   public static ChunkPosition func_151350_a(World par1, int par2, int par3) {
      Chunk var3 = par1.getChunkFromChunkCoords(par2, par3);
      int var4 = par2 * 16 + par1.rand.nextInt(16);
      int var5 = par3 * 16 + par1.rand.nextInt(16);
      int var6 = par1.rand.nextInt(var3 == null ? par1.getActualHeight() : var3.getTopFilledSegment() + 16 - 1);
      return new ChunkPosition(var4, var6, var5);
   }

   public int findChunksForSpawning(WorldServer par1WorldServer, boolean par2, boolean par3, boolean par4) {
      if (!par2 && !par3) {
         return 0;
      } else {
         EntityPlayer var5 = null;
         if (par1WorldServer.playerEntities.size() == 1) {
            var5 = par1WorldServer.playerEntities.get(0);
         }

         if (var5 == null
            || var5.chunkCoordX != this.lastPlayerChunkX
            || var5.chunkCoordZ != this.lastPlayerChunkZ
            || this.eligibleChunksForSpawning.size() <= 0) {
            this.eligibleChunksForSpawning.clear();

            for (int var6 = 0; var6 < par1WorldServer.playerEntities.size(); var6++) {
               EntityPlayer var10 = par1WorldServer.playerEntities.get(var6);
               int var11 = MathHelper.floor_double(var10.posX / (double)16);
               int var7 = MathHelper.floor_double(var10.posZ / (double)16);
               byte var12 = 8;

               for (int var13 = -var12; var13 <= var12; var13++) {
                  for (int var8 = -var12; var8 <= var12; var8++) {
                     boolean var14 = var13 == -var12 || var13 == var12 || var8 == -var12 || var8 == var12;
                     ChunkCoordIntPair var9 = new ChunkCoordIntPair(var13 + var11, var8 + var7);
                     if (!var14) {
                        this.eligibleChunksForSpawning.put(var9, false);
                     } else if (!this.eligibleChunksForSpawning.containsKey(var9)) {
                        this.eligibleChunksForSpawning.put(var9, true);
                     }
                  }
               }
            }

            if (var5 != null) {
               this.lastPlayerChunkX = var5.chunkCoordX;
               this.lastPlayerChunkZ = var5.chunkCoordZ;
            }
         }

         int var39 = 0;
         ChunkCoordinates var43 = par1WorldServer.getSpawnPoint();

         for (EnumCreatureType var46 : EnumCreatureType.values()) {
            boolean var47 = false;
            int var41 = par1WorldServer.countEntities(var46.getCreatureClass());
            if ((!var46.getPeacefulCreature() || par3)
               && (var46.getPeacefulCreature() || par2)
               && (!var46.getAnimal() || par4)
               && var41 <= var46.getMaxNumberOfCreature() * this.eligibleChunksForSpawning.size() / 256) {
               label137:
               for (ChunkCoordIntPair var42 : (Iterable<ChunkCoordIntPair>)(Iterable)this.eligibleChunksForSpawning.keySet()) {
                  if (!(Boolean)this.eligibleChunksForSpawning.get(var42)) {
                     Chunk var16 = par1WorldServer.getChunkFromChunkCoords(var42.chunkXPos, var42.chunkZPos);
                     int var17 = var42.chunkXPos * 16 + par1WorldServer.rand.nextInt(16);
                     int var18 = var42.chunkZPos * 16 + par1WorldServer.rand.nextInt(16);
                     int var19 = par1WorldServer.rand.nextInt(var16 == null ? par1WorldServer.getActualHeight() : var16.getTopFilledSegment() + 16 - 1);
                     if (!par1WorldServer.a_(var17, var19, var18).isNormalCube()
                        && par1WorldServer.a_(var17, var19, var18).getMaterial() == var46.getCreatureMaterial()) {
                        int var20 = 0;

                        for (int var21 = 0; var21 < 3; var21++) {
                           int var22 = var17;
                           int var23 = var19;
                           int var24 = var18;
                           byte var25 = 6;
                           BiomeGenBase.SpawnListEntry var26 = null;
                           IEntityLivingData var27 = null;

                           for (int var28 = 0; var28 < 4; var28++) {
                              var22 += par1WorldServer.rand.nextInt(var25) - par1WorldServer.rand.nextInt(var25);
                              var23 += par1WorldServer.rand.nextInt(1) - par1WorldServer.rand.nextInt(1);
                              var24 += par1WorldServer.rand.nextInt(var25) - par1WorldServer.rand.nextInt(var25);
                              if (canCreatureTypeSpawnAtLocation(var46, par1WorldServer, var22, var23, var24)) {
                                 float var29 = (float)var22 + 0.5625F * 0.8888889F;
                                 float var30 = (float)var23;
                                 float var31 = (float)var24 + 0.44021738F * 1.1358025F;
                                 if (par1WorldServer.getClosestPlayer((double)var29, (double)var30, (double)var31, (double)24) == null) {
                                    float var32 = var29 - (float)var43.posX;
                                    float var33 = var30 - (float)var43.posY;
                                    float var34 = var31 - (float)var43.posZ;
                                    float var35 = var32 * var32 + var33 * var33 + var34 * var34;
                                    if (var35 >= (float)576) {
                                       if (var26 == null) {
                                          var26 = par1WorldServer.spawnRandomCreature(var46, var22, var23, var24);
                                          if (var26 == null) {
                                             break;
                                          }
                                       }

                                       EntityLiving var36;
                                       try {
                                          var36 = (EntityLiving)this.mapSampleEntitiesByClass.get(var26.entityClass);
                                          if (var36 == null) {
                                             var36 = (EntityLiving)var26.entityClass.getConstructor(World.class).newInstance(par1WorldServer);
                                             this.mapSampleEntitiesByClass.put(var26.entityClass, var36);
                                          }
                                       } catch (Exception var38) {
                                          var38.printStackTrace();
                                          return var39;
                                       }

                                       var36.setLocationAndAngles(
                                          (double)var29, (double)var30, (double)var31, par1WorldServer.rand.nextFloat() * (float)360, 0.0F
                                       );
                                       boolean var37 = false;
                                       var37 = var36.getCanSpawnHere();
                                       if (var37) {
                                          this.mapSampleEntitiesByClass.put(var26.entityClass, null);
                                          var20++;
                                          par1WorldServer.spawnEntityInWorld(var36);
                                          var27 = var36.onSpawnWithEgg(var27);
                                          if (var20 >= var36.getMaxSpawnedInChunk()) {
                                             continue label137;
                                          }
                                       }

                                       var39 += var20;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var39;
      }
   }

   public static boolean canCreatureTypeSpawnAtLocation(EnumCreatureType par0EnumCreatureType, World par1World, int par2, int par3, int par4) {
      if (par0EnumCreatureType.getCreatureMaterial() == Material.water) {
         return par1World.a_(par2, par3, par4).getMaterial().isLiquid()
            && par1World.a_(par2, par3 - 1, par4).getMaterial().isLiquid()
            && !par1World.a_(par2, par3 + 1, par4).isNormalCube();
      } else if (!World.doesBlockHaveSolidTopSurface(par1World, par2, par3 - 1, par4)) {
         return false;
      } else {
         Block var5 = par1World.a_(par2, par3 - 1, par4);
         return var5 != Blocks.bedrock
            && !par1World.a_(par2, par3, par4).isNormalCube()
            && !par1World.a_(par2, par3, par4).getMaterial().isLiquid()
            && !par1World.a_(par2, par3 + 1, par4).isNormalCube();
      }
   }

   public static void performWorldGenSpawning(World par0World, BiomeGenBase par1BiomeGenBase, int par2, int par3, int par4, int par5, Random par6Random) {
      List var7 = par1BiomeGenBase.getSpawnableList(EnumCreatureType.creature);
      if (!var7.isEmpty()) {
         while (par6Random.nextFloat() < par1BiomeGenBase.getSpawningChance()) {
            BiomeGenBase.SpawnListEntry var8 = (BiomeGenBase.SpawnListEntry)WeightedRandom.getRandomItem(par0World.rand, var7);
            IEntityLivingData var9 = null;
            int var10 = var8.minGroupCount + par6Random.nextInt(1 + var8.maxGroupCount - var8.minGroupCount);
            int var11 = par2 + par6Random.nextInt(par4);
            int var12 = par3 + par6Random.nextInt(par5);
            int var13 = var11;
            int var14 = var12;

            for (int var15 = 0; var15 < var10; var15++) {
               boolean var16 = false;

               for (int var17 = 0; !var16 && var17 < 4; var17++) {
                  int var18 = par0World.getTopSolidOrLiquidBlock(var11, var12);
                  if (canCreatureTypeSpawnAtLocation(EnumCreatureType.creature, par0World, var11, var18, var12)) {
                     float var19 = (float)var11 + 1.3636364F * 0.36666667F;
                     float var20 = (float)var18;
                     float var21 = (float)var12 + 1.6315789F * 0.30645162F;

                     EntityLiving var22;
                     try {
                        var22 = (EntityLiving)var8.entityClass.getConstructor(World.class).newInstance(par0World);
                     } catch (Exception var24) {
                        var24.printStackTrace();
                        continue;
                     }

                     var22.setLocationAndAngles((double)var19, (double)var20, (double)var21, par6Random.nextFloat() * (float)360, 0.0F);
                     par0World.spawnEntityInWorld(var22);
                     var9 = var22.onSpawnWithEgg(var9);
                     var16 = true;
                  }

                  var11 += par6Random.nextInt(5) - par6Random.nextInt(5);

                  for (var12 += par6Random.nextInt(5) - par6Random.nextInt(5);
                     var11 < par2 || var11 >= par2 + par4 || var12 < par3 || var12 >= par3 + par4;
                     var12 = var14 + par6Random.nextInt(5) - par6Random.nextInt(5)
                  ) {
                     var11 = var13 + par6Random.nextInt(5) - par6Random.nextInt(5);
                  }
               }
            }
         }
      }
   }
}
