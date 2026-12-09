package net.minecraft.world.storage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class MapData extends WorldSavedData {
   public int xCenter;
   public int zCenter;
   public byte dimension;
   public byte scale;
   public byte[] colors = new byte[16384];
   public List playersArrayList = new ArrayList();
   private Map playersHashMap = new HashMap();
   public Map playersVisibleOnMap = new LinkedHashMap();

   public MapData(String par1) {
      super(par1);
   }

   @Override
   public void readFromNBT(NBTTagCompound par1) {
      this.dimension = par1.getByte("dimension");
      this.xCenter = par1.getInteger("xCenter");
      this.zCenter = par1.getInteger("zCenter");
      this.scale = par1.getByte("scale");
      if (this.scale < 0) {
         this.scale = 0;
      }

      if (this.scale > 4) {
         this.scale = 4;
      }

      short var2 = par1.getShort("width");
      short var3 = par1.getShort("height");
      if (var2 == 128 && var3 == 128) {
         this.colors = par1.getByteArray("colors");
      } else {
         byte[] var4 = par1.getByteArray("colors");
         this.colors = new byte[16384];
         int var5 = (128 - var2) / 2;
         int var6 = (128 - var3) / 2;

         for (int var7 = 0; var7 < var3; var7++) {
            int var8 = var7 + var6;
            if (var8 >= 0 || var8 < 128) {
               for (int var9 = 0; var9 < var2; var9++) {
                  int var10 = var9 + var5;
                  if (var10 >= 0 || var10 < 128) {
                     this.colors[var10 + var8 * 128] = var4[var9 + var7 * var2];
                  }
               }
            }
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound par1) {
      par1.setByte("dimension", this.dimension);
      par1.setInteger("xCenter", this.xCenter);
      par1.setInteger("zCenter", this.zCenter);
      par1.setByte("scale", this.scale);
      par1.setShort("width", (short)128);
      par1.setShort("height", (short)128);
      par1.setByteArray("colors", this.colors);
   }

   public void updateVisiblePlayers(EntityPlayer par1, ItemStack par2) {
      if (!this.playersHashMap.containsKey(par1)) {
         MapData.MapInfo var3 = new MapData.MapInfo(par1);
         this.playersHashMap.put(par1, var3);
         this.playersArrayList.add(var3);
      }

      if (!par1.inventory.hasItemStack(par2)) {
         this.playersVisibleOnMap.remove(par1.getCommandSenderName());
      }

      for (int var5 = 0; var5 < this.playersArrayList.size(); var5++) {
         MapData.MapInfo var4 = (MapData.MapInfo)this.playersArrayList.get(var5);
         if (!var4.entityplayerObj.isDead && (var4.entityplayerObj.inventory.hasItemStack(par2) || par2.isOnItemFrame())) {
            if (!par2.isOnItemFrame() && var4.entityplayerObj.dimension == this.dimension) {
               this.func_82567_a(
                  0,
                  var4.entityplayerObj.worldObj,
                  var4.entityplayerObj.getCommandSenderName(),
                  var4.entityplayerObj.posX,
                  var4.entityplayerObj.posZ,
                  (double)var4.entityplayerObj.rotationYaw
               );
            }
         } else {
            this.playersHashMap.remove(var4.entityplayerObj);
            this.playersArrayList.remove(var4);
         }
      }

      if (par2.isOnItemFrame()) {
         this.func_82567_a(
            1,
            par1.worldObj,
            "frame-" + par2.getItemFrame().getEntityId(),
            (double)par2.getItemFrame().field_146063_b,
            (double)par2.getItemFrame().field_146062_d,
            (double)(par2.getItemFrame().hangingDirection * 90)
         );
      }
   }

   private void func_82567_a(int par1, World par2, String par3, double par4, double par5, double par6) {
      int var10 = 1 << this.scale;
      float var11 = (float)(par4 - (double)this.xCenter) / (float)var10;
      float var12 = (float)(par5 - (double)this.zCenter) / (float)var10;
      byte var13 = (byte)((int)((double)(var11 * 2.0F) + 0.97849464F * 0.5109890002787454));
      byte var14 = (byte)((int)((double)(var12 * 2.0F) + 1.969697F * 0.25384615012174533));
      byte var15 = 63;
      byte var16;
      if (var11 >= (float)(-var15) && var12 >= (float)(-var15) && var11 <= (float)var15 && var12 <= (float)var15) {
         par6 += par6 < 0.0 ? (double)-8 : (double)8;
         var16 = (byte)((int)(par6 * (double)16 / (double)360));
         if (this.dimension < 0) {
            int var17 = (int)(par2.getWorldInfo().getWorldTime() / 10L);
            var16 = (byte)(var17 * var17 * 34187121 + var17 * 121 >> 15 & 15);
         }
      } else {
         if (Math.abs(var11) >= (float)320 || Math.abs(var12) >= (float)320) {
            this.playersVisibleOnMap.remove(par3);
            return;
         }

         par1 = 6;
         var16 = 0;
         if (var11 <= (float)(-var15)) {
            var13 = (byte)((int)((double)(var15 * 2) + 14.999999552965177 * 0.16666667F));
         }

         if (var12 <= (float)(-var15)) {
            var14 = (byte)((int)((double)(var15 * 2) + 2.863636338809305 * 0.8730159F));
         }

         if (var11 >= (float)var15) {
            var13 = (byte)(var15 * 2 + 1);
         }

         if (var12 >= (float)var15) {
            var14 = (byte)(var15 * 2 + 1);
         }
      }

      this.playersVisibleOnMap.put(par3, new MapData.MapCoord((byte)par1, var13, var14, var16));
   }

   public byte[] getUpdatePacketData(ItemStack par1, World par2, EntityPlayer par3) {
      MapData.MapInfo var4 = (MapData.MapInfo)this.playersHashMap.get(par3);
      return var4 == null ? null : var4.getPlayersOnMap(par1);
   }

   public void setColumnDirty(int par1, int par2, int par3) {
      super.markDirty();

      for (int var4 = 0; var4 < this.playersArrayList.size(); var4++) {
         MapData.MapInfo var5 = (MapData.MapInfo)this.playersArrayList.get(var4);
         if (var5.field_76209_b[par1] < 0 || var5.field_76209_b[par1] > par2) {
            var5.field_76209_b[par1] = par2;
         }

         if (var5.field_76210_c[par1] < 0 || var5.field_76210_c[par1] < par3) {
            var5.field_76210_c[par1] = par3;
         }
      }
   }

   public void updateMPMapData(byte[] par1) {
      if (par1[0] == 0) {
         int var2 = par1[1] & 255;
         int var3 = par1[2] & 255;

         for (int var4 = 0; var4 < par1.length - 3; var4++) {
            this.colors[(var4 + var3) * 128 + var2] = par1[var4 + 3];
         }

         this.markDirty();
      } else if (par1[0] == 1) {
         this.playersVisibleOnMap.clear();

         for (int var7 = 0; var7 < (par1.length - 1) / 3; var7++) {
            byte var8 = (byte)(par1[var7 * 3 + 1] >> 4);
            byte var9 = par1[var7 * 3 + 2];
            byte var5 = par1[var7 * 3 + 3];
            byte var6 = (byte)(par1[var7 * 3 + 1] & 15);
            this.playersVisibleOnMap.put("icon-" + var7, new MapData.MapCoord(var8, var9, var5, var6));
         }
      } else if (par1[0] == 2) {
         this.scale = par1[1];
      }
   }

   public MapData.MapInfo func_82568_a(EntityPlayer par1) {
      MapData.MapInfo var2 = (MapData.MapInfo)this.playersHashMap.get(par1);
      if (var2 == null) {
         var2 = new MapData.MapInfo(par1);
         this.playersHashMap.put(par1, var2);
         this.playersArrayList.add(var2);
      }

      return var2;
   }

   public class MapCoord {
      public byte iconSize;
      public byte centerX;
      public byte centerZ;
      public byte iconRotation;

      public MapCoord(byte par2, byte par3, byte par4, byte par5) {
         this.iconSize = par2;
         this.centerX = par3;
         this.centerZ = par4;
         this.iconRotation = par5;
      }
   }

   public class MapInfo {
      public final EntityPlayer entityplayerObj;
      public int[] field_76209_b = new int[128];
      public int[] field_76210_c = new int[128];
      private int currentRandomNumber;
      private int ticksUntilPlayerLocationMapUpdate;
      private byte[] lastPlayerLocationOnMap;
      public int field_82569_d;
      private boolean field_82570_i;

      public MapInfo(EntityPlayer par2) {
         this.entityplayerObj = par2;

         for (int var3 = 0; var3 < this.field_76209_b.length; var3++) {
            this.field_76209_b[var3] = 0;
            this.field_76210_c[var3] = 127;
         }
      }

      public byte[] getPlayersOnMap(ItemStack par1) {
         if (!this.field_82570_i) {
            byte[] var9 = new byte[]{2, MapData.this.scale};
            this.field_82570_i = true;
            return var9;
         } else {
            if (--this.ticksUntilPlayerLocationMapUpdate < 0) {
               this.ticksUntilPlayerLocationMapUpdate = 4;
               byte[] var2 = new byte[MapData.this.playersVisibleOnMap.size() * 3 + 1];
               var2[0] = 1;
               int var3 = 0;

               for (MapData.MapCoord var6 : (Iterable<MapData.MapCoord>)(Iterable)MapData.this.playersVisibleOnMap.values()) {
                  var2[var3 * 3 + 1] = (byte)(var6.iconSize << 4 | var6.iconRotation & 15);
                  var2[var3 * 3 + 2] = var6.centerX;
                  var2[var3 * 3 + 3] = var6.centerZ;
                  var3++;
               }

               boolean var12 = !par1.isOnItemFrame();
               if (this.lastPlayerLocationOnMap != null && this.lastPlayerLocationOnMap.length == var2.length) {
                  for (int var4 = 0; var4 < var2.length; var4++) {
                     if (var2[var4] != this.lastPlayerLocationOnMap[var4]) {
                        var12 = false;
                        break;
                     }
                  }
               } else {
                  var12 = false;
               }

               if (!var12) {
                  this.lastPlayerLocationOnMap = var2;
                  return var2;
               }
            }

            for (int var13 = 0; var13 < 1; var13++) {
               int var10 = this.currentRandomNumber++ * 11 % 128;
               if (this.field_76209_b[var10] >= 0) {
                  int var14 = this.field_76210_c[var10] - this.field_76209_b[var10] + 1;
                  int var11 = this.field_76209_b[var10];
                  byte[] var7 = new byte[var14 + 3];
                  var7[0] = 0;
                  var7[1] = (byte)var10;
                  var7[2] = (byte)var11;

                  for (int var8 = 0; var8 < var7.length - 3; var8++) {
                     var7[var8 + 3] = MapData.this.colors[(var8 + var11) * 128 + var10];
                  }

                  this.field_76210_c[var10] = -1;
                  this.field_76209_b[var10] = -1;
                  return var7;
               }
            }

            return null;
         }
      }
   }
}
