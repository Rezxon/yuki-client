package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;

public class ItemMap extends ItemMapBase {
   public ItemMap() {
      this.setHasSubtypes(true);
   }

   public static MapData loadMapData(int var0, World var1) {
      String var2 = "map_" + var0;
      MapData var3 = (MapData)var1.loadItemData(MapData.class, var2);
      if (var3 == null) {
         var3 = new MapData(var2);
         var1.setItemData(var2, var3);
      }

      return var3;
   }

   public MapData getMapData(ItemStack par1, World par2) {
      String var3 = "map_" + par1.getMetadata();
      MapData var4 = (MapData)par2.loadItemData(MapData.class, var3);
      if (var4 == null && !par2.isRemote) {
         par1.setMetadata(par2.getUniqueDataId("map"));
         var3 = "map_" + par1.getMetadata();
         var4 = new MapData(var3);
         var4.scale = 3;
         int var5 = 128 * (1 << var4.scale);
         var4.xCenter = Math.round((float)par2.getWorldInfo().getSpawnX() / (float)var5) * var5;
         var4.zCenter = Math.round((float)(par2.getWorldInfo().getSpawnZ() / var5)) * var5;
         var4.dimension = (byte)par2.provider.dimensionId;
         var4.markDirty();
         par2.setItemData(var3, var4);
      }

      return var4;
   }

   public void updateMapData(World par1, Entity par2, MapData par3) {
      if (par1.provider.dimensionId == par3.dimension && par2 instanceof EntityPlayer) {
         int var4 = 1 << par3.scale;
         int var5 = par3.xCenter;
         int var6 = par3.zCenter;
         int var7 = MathHelper.floor_double(par2.posX - (double)var5) / var4 + 64;
         int var8 = MathHelper.floor_double(par2.posZ - (double)var6) / var4 + 64;
         int var9 = 128 / var4;
         if (par1.provider.hasNoSky) {
            var9 /= 2;
         }

         MapData.MapInfo var10 = par3.func_82568_a((EntityPlayer)par2);
         var10.field_82569_d++;

         for (int var11 = var7 - var9 + 1; var11 < var7 + var9; var11++) {
            if ((var11 & 15) == (var10.field_82569_d & 15)) {
               int var12 = 255;
               int var13 = 0;
               double var14 = 0.0;

               for (int var16 = var8 - var9 - 1; var16 < var8 + var9; var16++) {
                  if (var11 >= 0 && var16 >= -1 && var11 < 128 && var16 < 128) {
                     int var17 = var11 - var7;
                     int var18 = var16 - var8;
                     boolean var19 = var17 * var17 + var18 * var18 > (var9 - 2) * (var9 - 2);
                     int var20 = (var5 / var4 + var11 - 64) * var4;
                     int var21 = (var6 / var4 + var16 - 64) * var4;
                     HashMultiset var22 = HashMultiset.create();
                     Chunk var23 = par1.getChunkFromBlockCoords(var20, var21);
                     if (!var23.isEmpty()) {
                        int var24 = var20 & 15;
                        int var25 = var21 & 15;
                        int var26 = 0;
                        double var27 = 0.0;
                        if (par1.provider.hasNoSky) {
                           int var29 = var20 + var21 * 231871;
                           var29 = var29 * var29 * 31287121 + var29 * 11;
                           if ((var29 >> 20 & 1) == 0) {
                              var22.add(Blocks.dirt.getMapColor(0), 10);
                           } else {
                              var22.add(Blocks.stone.getMapColor(0), 100);
                           }

                           var27 = (double)100;
                        } else {
                           for (int var38 = 0; var38 < var4; var38++) {
                              for (int var30 = 0; var30 < var4; var30++) {
                                 int var31 = var23.getHeightValue(var38 + var24, var30 + var25) + 1;
                                 Block var32 = Blocks.air;
                                 int var33 = 0;
                                 if (var31 > 1) {
                                    do {
                                       var32 = var23.getBlock(var38 + var24, --var31, var30 + var25);
                                       var33 = var23.getBlockMetadata(var38 + var24, var31, var30 + var25);
                                    } while (var32.getMapColor(var33) == MapColor.airColor && var31 > 0);

                                    if (var31 > 0 && var32.getMaterial().isLiquid()) {
                                       int var34 = var31 - 1;

                                       Block var35;
                                       do {
                                          var35 = var23.getBlock(var38 + var24, var34--, var30 + var25);
                                          var26++;
                                       } while (var34 > 0 && var35.getMaterial().isLiquid());
                                    }
                                 }

                                 var27 += (double)var31 / (double)(var4 * var4);
                                 var22.add(var32.getMapColor(var33));
                              }
                           }
                        }

                        var26 /= var4 * var4;
                        double var39 = (var27 - var14) * (double)4 / (double)(var4 + 4)
                           + ((double)(var11 + var16 & 1) - 0.11764705882352941 * 4.25) * 0.5285714105683936 * 0.7567568F;
                        byte var41 = 1;
                        if (var39 > 1.0461538269674993 * 0.5735294F) {
                           var41 = 2;
                        }

                        if (var39 < -1.2714285533849887 * 0.47191012F) {
                           var41 = 0;
                        }

                        MapColor var42 = Iterables.getFirst(Multisets.copyHighestCountFirst(var22), MapColor.airColor);
                        if (var42 == MapColor.waterColor) {
                           var39 = (double)var26 * 0.27272728F * 0.3666666557391488 + (double)(var11 + var16 & 1) * 0.3220339F * 0.6210526052769543;
                           var41 = 1;
                           if (var39 < 1.1111112F * 0.4499999785423289) {
                              var41 = 2;
                           }

                           if (var39 > 0.9479167F * 0.9494505295501849) {
                              var41 = 0;
                           }
                        }

                        var14 = var27;
                        if (var16 >= 0 && var17 * var17 + var18 * var18 < var9 * var9 && (!var19 || (var11 + var16 & 1) != 0)) {
                           byte var43 = par3.colors[var11 + var16 * 128];
                           byte var44 = (byte)(var42.colorIndex * 4 + var41);
                           if (var43 != var44) {
                              if (var12 > var16) {
                                 var12 = var16;
                              }

                              if (var13 < var16) {
                                 var13 = var16;
                              }

                              par3.colors[var11 + var16 * 128] = var44;
                           }
                        }
                     }
                  }
               }

               if (var12 <= var13) {
                  par3.setColumnDirty(var11, var12, var13);
               }
            }
         }
      }
   }

   @Override
   public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int par4, boolean par5) {
      if (!worldIn.isRemote) {
         MapData var6 = this.getMapData(stack, worldIn);
         if (entityIn instanceof EntityPlayer) {
            EntityPlayer var7 = (EntityPlayer)entityIn;
            var6.updateVisiblePlayers(var7, stack);
         }

         if (par5) {
            this.updateMapData(worldIn, entityIn, var6);
         }
      }
   }

   @Override
   public Packet createMapDataPacket(ItemStack var1, World var2, EntityPlayer var3) {
      byte[] var4 = this.getMapData(var1, var2).getUpdatePacketData(var1, var2, var3);
      return var4 == null ? null : new S34PacketMaps(var1.getMetadata(), var4);
   }

   @Override
   public void onCreated(ItemStack par1, World par2, EntityPlayer par3) {
      if (par1.hasTagCompound() && par1.getTagCompound().getBoolean("map_is_scaling")) {
         MapData var4 = Items.filled_map.getMapData(par1, par2);
         par1.setMetadata(par2.getUniqueDataId("map"));
         MapData var5 = new MapData("map_" + par1.getMetadata());
         var5.scale = (byte)(var4.scale + 1);
         if (var5.scale > 4) {
            var5.scale = 4;
         }

         var5.xCenter = var4.xCenter;
         var5.zCenter = var4.zCenter;
         var5.dimension = var4.dimension;
         var5.markDirty();
         par2.setItemData("map_" + par1.getMetadata(), var5);
      }
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      MapData var5 = this.getMapData(par1, par2.worldObj);
      if (par4) {
         if (var5 == null) {
            par3.add("Unknown map");
         } else {
            par3.add("Scaling at 1:" + (1 << var5.scale));
            par3.add("(Level " + var5.scale + "/" + 4 + ")");
         }
      }
   }
}
