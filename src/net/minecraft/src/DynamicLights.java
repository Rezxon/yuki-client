package net.minecraft.src;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class DynamicLights {
   private static Map<Integer, DynamicLight> mapDynamicLights = new HashMap<>();
   private static long timeUpdateMs = 0L;
   private static final double MAX_DIST = 7.5;
   private static final double MAX_DIST_SQ = 56.25;
   private static final int LIGHT_LEVEL_MAX = 15;
   private static final int field_412 = 15;
   private static final int LIGHT_LEVEL_MAGMA_CUBE = 10;
   private static final int LIGHT_LEVEL_MAGMA_CUBE_CORE = 8;
   private static final int LIGHT_LEVEL_GLOWSTONE_DUST = 13;
   private static final int LIGHT_LEVEL_PRISMARINE_CRYSTALS = 8;
   private static final int field_413 = 8;

   public static void entityAdded(Entity entityIn, RenderGlobal renderGlobal) {
   }

   public static void entityRemoved(Entity entityIn, RenderGlobal renderGlobal) {
      Map var3 = mapDynamicLights;
      synchronized (mapDynamicLights) {
         DynamicLight var4 = mapDynamicLights.remove(IntegerCache.valueOf(entityIn.getEntityId()));
         if (var4 != null) {
            var4.updateLitChunks(renderGlobal);
         }
      }
   }

   public static void update(RenderGlobal renderGlobal) {
      long var1 = System.currentTimeMillis();
      if (var1 >= timeUpdateMs + 50L) {
         timeUpdateMs = var1;
         Map var4 = mapDynamicLights;
         synchronized (mapDynamicLights) {
            updateMapDynamicLights(renderGlobal);
            if (mapDynamicLights.size() > 0) {
               for (DynamicLight var7 : mapDynamicLights.values()) {
                  var7.update(renderGlobal);
               }
            }
         }
      }
   }

   private static void updateMapDynamicLights(RenderGlobal renderGlobal) {
      WorldClient var1 = renderGlobal.theWorld;
      if (var1 != null) {
         for (Entity var4 : (Iterable<Entity>)(Iterable)var1.getLoadedEntityList()) {
            int var5 = getLightLevel(var4);
            if (var5 > 0) {
               Integer var6 = IntegerCache.valueOf(var4.getEntityId());
               DynamicLight var7 = mapDynamicLights.get(var6);
               if (var7 == null) {
                  var7 = new DynamicLight(var4);
                  mapDynamicLights.put(var6, var7);
               }
            } else {
               Integer var8 = IntegerCache.valueOf(var4.getEntityId());
               DynamicLight var10 = mapDynamicLights.remove(var8);
               if (var10 != null) {
                  var10.updateLitChunks(renderGlobal);
               }
            }
         }
      }
   }

   public static int getCombinedLight(int x, int y, int z, int combinedLight) {
      double var4 = getLightLevel(x, y, z);
      return getCombinedLight(var4, combinedLight);
   }

   public static int getCombinedLight(Entity entity, int combinedLight) {
      double var2 = (double)getLightLevel(entity);
      return getCombinedLight(var2, combinedLight);
   }

   public static int getCombinedLight(double lightPlayer, int combinedLight) {
      if (lightPlayer > 0.0) {
         int var3 = (int)(lightPlayer * (double)16);
         int var4 = combinedLight & 0xFF;
         if (var3 > var4) {
            combinedLight &= -256;
            combinedLight |= var3;
         }
      }

      return combinedLight;
   }

   public static double getLightLevel(int x, int y, int z) {
      double var3 = 0.0;
      Map var6 = mapDynamicLights;
      synchronized (mapDynamicLights) {
         for (DynamicLight var9 : mapDynamicLights.values()) {
            int var10 = var9.getLastLightLevel();
            if (var10 > 0) {
               double var11 = var9.getLastPosX();
               double var13 = var9.getLastPosY();
               double var15 = var9.getLastPosZ();
               double var17 = (double)x - var11;
               double var19 = (double)y - var13;
               double var21 = (double)z - var15;
               double var23 = var17 * var17 + var19 * var19 + var21 * var21;
               if (var9.isUnderwater() && !Config.isClearWater()) {
                  var10 = Config.limit(var10 - 2, 0, 15);
                  var23 *= (double)2;
               }

               if (var23 <= 58.08423977016889 * 0.96842104F) {
                  double var25 = Math.sqrt(var23);
                  double var27 = 1.0 - var25 / (0.7875F * 9.523809235472626);
                  double var29 = var27 * (double)var10;
                  if (var29 > var3) {
                     var3 = var29;
                  }
               }
            }
         }
      }

      return Config.limit(var3, 0.0, (double)15);
   }

   public static int getLightLevel(ItemStack itemStack) {
      if (itemStack == null) {
         return 0;
      } else {
         Item var1 = itemStack.getItem();
         if (var1 instanceof ItemBlock) {
            ItemBlock var2 = (ItemBlock)var1;
            Block var3 = Block.getBlockFromItem(var2);
            if (var3 != null) {
               return var3.getLightValue();
            }
         }

         return var1 == Items.lava_bucket
            ? Blocks.lava.getLightValue()
            : (
               var1 == Items.blaze_rod || var1 == Items.blaze_powder
                  ? 10
                  : (var1 == Items.glowstone_dust ? 8 : (var1 == Items.magma_cream ? 8 : (var1 == Items.nether_star ? Blocks.beacon.getLightValue() / 2 : 0)))
            );
      }
   }

   public static int getLightLevel(Entity entity) {
      if (entity == Config.getMinecraft().renderViewEntity && !Config.isDynamicHandLight()) {
         return 0;
      } else if (entity.isBurning()) {
         return 15;
      } else if (entity instanceof EntityFireball) {
         return 15;
      } else if (entity instanceof EntityTNTPrimed) {
         return 15;
      } else if (entity instanceof EntityBlaze) {
         EntityBlaze var9 = (EntityBlaze)entity;
         return var9.func_70845_n() ? 15 : 10;
      } else if (entity instanceof EntityMagmaCube) {
         EntityMagmaCube var8 = (EntityMagmaCube)entity;
         return (double)var8.squishFactor > 1.675F * 0.358208965421334 ? 13 : 8;
      } else {
         if (entity instanceof EntityCreeper) {
            EntityCreeper var1 = (EntityCreeper)entity;
            if (var1.getCreeperState() > 0) {
               return 15;
            }
         }

         if (entity instanceof EntityLivingBase) {
            EntityLivingBase var10 = (EntityLivingBase)entity;
            ItemStack var7 = var10.getHeldItem();
            int var3 = getLightLevel(var7);
            ItemStack var4 = var10.getEquipmentInSlot(4);
            int var5 = getLightLevel(var4);
            return Math.max(var3, var5);
         } else if (entity instanceof EntityItem) {
            EntityItem var2 = (EntityItem)entity;
            ItemStack var6 = getItemStack(var2);
            return getLightLevel(var6);
         } else {
            return 0;
         }
      }
   }

   public static void removeLights(RenderGlobal renderGlobal) {
      Map var2 = mapDynamicLights;
      synchronized (mapDynamicLights) {
         Collection var3 = mapDynamicLights.values();
         Iterator var4 = var3.iterator();

         while (var4.hasNext()) {
            DynamicLight var5 = (DynamicLight)var4.next();
            var4.remove();
            var5.updateLitChunks(renderGlobal);
         }
      }
   }

   public static void clear() {
      Map var1 = mapDynamicLights;
      synchronized (mapDynamicLights) {
         mapDynamicLights.clear();
      }
   }

   public static int getCount() {
      Map var1 = mapDynamicLights;
      synchronized (mapDynamicLights) {
         return mapDynamicLights.size();
      }
   }

   public static ItemStack getItemStack(EntityItem entityItem) {
      return entityItem.getDataWatcher().getWatchableObjectItemStack(10);
   }
}
