package net.minecraft.src;

import java.util.List;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class WrUpdaterSmooth implements IWrUpdater {
   private long lastUpdateStartTimeNs = 0L;
   private long updateStartTimeNs = 0L;
   private long updateTimeNs = 10000000L;
   private WorldRendererSmooth currentUpdateRenderer = null;
   private int renderersUpdated = 0;
   private int renderersFound = 0;

   @Override
   public void initialize() {
   }

   @Override
   public void terminate() {
   }

   @Override
   public WorldRenderer makeWorldRenderer(World worldObj, List tileEntities, int x, int y, int z, int glRenderListBase) {
      return new WorldRendererSmooth(worldObj, tileEntities, x, y, z, glRenderListBase);
   }

   @Override
   public boolean updateRenderers(RenderGlobal rg, EntityLivingBase entityliving, boolean flag) {
      this.lastUpdateStartTimeNs = this.updateStartTimeNs;
      this.updateStartTimeNs = System.nanoTime();
      long var4 = this.updateStartTimeNs + this.updateTimeNs;
      int var6 = Config.getUpdatesPerFrame();
      if (Config.method_409() && !rg.isMoving(entityliving)) {
         var6 *= 3;
      }

      this.renderersUpdated = 0;

      do {
         this.renderersFound = 0;
         this.updateRenderersImpl(rg, entityliving, flag);
      } while (this.renderersFound > 0 && System.nanoTime() - var4 < 0L);

      if (this.renderersFound > 0) {
         var6 = Math.min(var6, this.renderersFound);
         long var7 = 400000L;
         if (this.renderersUpdated > var6) {
            this.updateTimeNs -= 2L * var7;
         }

         if (this.renderersUpdated < var6) {
            this.updateTimeNs += var7;
         }
      } else {
         this.updateTimeNs = 0L;
         this.updateTimeNs -= 200000L;
      }

      if (this.updateTimeNs < 0L) {
         this.updateTimeNs = 0L;
      }

      return this.renderersUpdated > 0;
   }

   private void updateRenderersImpl(RenderGlobal rg, EntityLivingBase entityliving, boolean flag) {
      this.renderersFound = 0;
      boolean var4 = true;
      if (this.currentUpdateRenderer != null) {
         this.renderersFound++;
         var4 = this.updateRenderer(this.currentUpdateRenderer);
         if (var4) {
            this.renderersUpdated++;
         }
      }

      if (rg.worldRenderersToUpdate.size() > 0) {
         byte var5 = 4;
         WorldRendererSmooth var6 = null;
         float var7 = 2.049012E38F * 1.6607143F;
         int var8 = -1;

         for (int var9 = 0; var9 < rg.worldRenderersToUpdate.size(); var9++) {
            WorldRendererSmooth var10 = (WorldRendererSmooth)rg.worldRenderersToUpdate.get(var9);
            if (var10 != null) {
               this.renderersFound++;
               if (!var10.needsUpdate) {
                  rg.worldRenderersToUpdate.set(var9, null);
               } else {
                  float var11 = var10.distanceToEntitySquared(entityliving);
                  if (var11 <= (float)256 && rg.isActingNow()) {
                     var10.updateRenderer();
                     var10.needsUpdate = false;
                     rg.worldRenderersToUpdate.set(var9, null);
                     this.renderersUpdated++;
                  } else {
                     if (!var10.isInFrustum) {
                        var11 *= (float)var5;
                     }

                     if (var6 == null) {
                        var6 = var10;
                        var7 = var11;
                        var8 = var9;
                     } else if (var11 < var7) {
                        var6 = var10;
                        var7 = var11;
                        var8 = var9;
                     }
                  }
               }
            }
         }

         if (this.currentUpdateRenderer == null || var4) {
            if (var6 != null) {
               rg.worldRenderersToUpdate.set(var8, null);
               if (!this.updateRenderer(var6)) {
                  return;
               }

               this.renderersUpdated++;
               if (System.nanoTime() > this.updateStartTimeNs + this.updateTimeNs) {
                  return;
               }

               float var19 = var7 / (float)5;

               for (int var16 = 0; var16 < rg.worldRenderersToUpdate.size(); var16++) {
                  WorldRendererSmooth var12 = (WorldRendererSmooth)rg.worldRenderersToUpdate.get(var16);
                  if (var12 != null) {
                     float var13 = var12.distanceToEntitySquared(entityliving);
                     if (!var12.isInFrustum) {
                        var13 *= (float)var5;
                     }

                     float var14 = Math.abs(var13 - var7);
                     if (var14 < var19) {
                        rg.worldRenderersToUpdate.set(var16, null);
                        if (!this.updateRenderer(var12)) {
                           return;
                        }

                        this.renderersUpdated++;
                        if (System.nanoTime() > this.updateStartTimeNs + this.updateTimeNs) {
                           break;
                        }
                     }
                  }
               }
            }

            if (this.renderersFound == 0) {
               rg.worldRenderersToUpdate.clear();
            }

            if (rg.worldRenderersToUpdate.size() > 100 && this.renderersFound < rg.worldRenderersToUpdate.size() * 4 / 5) {
               int var15 = 0;

               for (int var17 = 0; var17 < rg.worldRenderersToUpdate.size(); var17++) {
                  Object var20 = rg.worldRenderersToUpdate.get(var17);
                  if (var20 != null) {
                     if (var17 != var15) {
                        rg.worldRenderersToUpdate.set(var15, var20);
                     }

                     var15++;
                  }
               }

               for (int var18 = rg.worldRenderersToUpdate.size() - 1; var18 >= var15; var18--) {
                  rg.worldRenderersToUpdate.remove(var18);
               }
            }
         }
      }
   }

   private boolean updateRenderer(WorldRendererSmooth wr) {
      long var2 = this.updateStartTimeNs + this.updateTimeNs;
      wr.needsUpdate = false;
      boolean var4 = wr.updateRenderer(var2);
      if (!var4) {
         this.currentUpdateRenderer = wr;
         return false;
      } else {
         wr.finishUpdate();
         this.currentUpdateRenderer = null;
         return true;
      }
   }

   @Override
   public void finishCurrentUpdate() {
      if (this.currentUpdateRenderer != null) {
         this.currentUpdateRenderer.updateRenderer();
         this.currentUpdateRenderer = null;
      }
   }

   @Override
   public void resumeBackgroundUpdates() {
   }

   @Override
   public void pauseBackgroundUpdates() {
   }

   @Override
   public void preRender(RenderGlobal rg, EntityLivingBase player) {
   }

   @Override
   public void postRender() {
   }

   @Override
   public void clearAllUpdates() {
      this.finishCurrentUpdate();
   }
}
