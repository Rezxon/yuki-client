package net.minecraft.src;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;

public class ClearWater {
   public static void updateWaterOpacity(GameSettings settings, World world) {
      if (settings != null) {
         byte var2 = 3;
         if (settings.ofClearWater) {
            var2 = 1;
         }

         BlockUtils.setLightOpacity(Blocks.water, var2);
         BlockUtils.setLightOpacity(Blocks.flowing_water, var2);
      }

      if (world != null) {
         IChunkProvider var23 = world.getChunkProvider();
         if (var23 != null) {
            EntityLivingBase var3 = Config.getMinecraft().renderViewEntity;
            if (var3 != null) {
               int var4 = (int)var3.posX / 16;
               int var5 = (int)var3.posZ / 16;
               int var6 = var4 - 512;
               int var7 = var4 + 512;
               int var8 = var5 - 512;
               int var9 = var5 + 512;
               int var10 = 0;

               for (int var11 = var6; var11 < var7; var11++) {
                  for (int var12 = var8; var12 < var9; var12++) {
                     if (var23.chunkExists(var11, var12)) {
                        Chunk var13 = var23.provideChunk(var11, var12);
                        if (var13 != null && !(var13 instanceof EmptyChunk)) {
                           int var14 = var11 << 4;
                           int var15 = var12 << 4;
                           int var16 = var14 + 16;
                           int var17 = var15 + 16;

                           for (int var18 = var14; var18 < var16; var18++) {
                              for (int var19 = var15; var19 < var17; var19++) {
                                 int var20 = world.getPrecipitationHeight(var18, var19);

                                 for (int var21 = 0; var21 < var20; var21++) {
                                    Block var22 = world.a_(var18, var21, var19);
                                    if (var22.getMaterial() == Material.water) {
                                       world.markBlocksDirtyVertical(var18, var19, var21, var20);
                                       var10++;
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var10 > 0) {
                  String var24 = "server";
                  if (Config.isMinecraftThread()) {
                     var24 = "client";
                  }

                  Config.dbg("ClearWater (" + var24 + ") relighted " + var10 + " chunks");
               }
            }
         }
      }
   }
}
