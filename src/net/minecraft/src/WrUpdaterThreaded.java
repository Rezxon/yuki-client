package net.minecraft.src;

import java.util.List;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.Drawable;
import org.lwjgl.opengl.Pbuffer;
import org.lwjgl.opengl.PixelFormat;

public class WrUpdaterThreaded implements IWrUpdater {
   private WrUpdateThread updateThread = null;
   private float timePerUpdateMs = (float)10;
   private long updateStartTimeNs = 0L;
   private boolean firstUpdate = true;
   private int updateTargetNum = 0;

   @Override
   public void terminate() {
      if (this.updateThread != null) {
         this.updateThread.terminate();
         this.updateThread.unpauseToEndOfUpdate();
      }
   }

   @Override
   public void initialize() {
   }

   private void delayedInit() {
      if (this.updateThread == null) {
         this.createUpdateThread(Display.getDrawable());
      }
   }

   @Override
   public WorldRenderer makeWorldRenderer(World worldObj, List tileEntities, int x, int y, int z, int glRenderListBase) {
      return new WorldRendererThreaded(worldObj, tileEntities, x, y, z, glRenderListBase);
   }

   public WrUpdateThread createUpdateThread(Drawable displayDrawable) {
      if (this.updateThread != null) {
         throw new IllegalStateException("UpdateThread is already existing");
      } else {
         try {
            Pbuffer var2 = new Pbuffer(1, 1, new PixelFormat(), displayDrawable);
            this.updateThread = new WrUpdateThread(var2);
            this.updateThread.setPriority(1);
            this.updateThread.start();
            this.updateThread.pause();
            return this.updateThread;
         } catch (Exception var3) {
            throw new RuntimeException(var3);
         }
      }
   }

   public boolean isUpdateThread() {
      return Thread.currentThread() == this.updateThread;
   }

   public static boolean isBackgroundChunkLoading() {
      return true;
   }

   @Override
   public void preRender(RenderGlobal rg, EntityLivingBase player) {
      this.updateTargetNum = 0;
      if (this.updateThread != null) {
         if (this.updateStartTimeNs == 0L) {
            this.updateStartTimeNs = System.nanoTime();
         }

         if (this.updateThread.hasWorkToDo()) {
            this.updateTargetNum = Config.getUpdatesPerFrame();
            if (Config.method_409() && !rg.isMoving(player)) {
               this.updateTargetNum *= 3;
            }

            this.updateTargetNum = Math.min(this.updateTargetNum, this.updateThread.getPendingUpdatesCount());
            if (this.updateTargetNum > 0) {
               this.updateThread.unpause();
            }
         }
      }
   }

   @Override
   public void postRender() {
      if (this.updateThread != null) {
         float var1 = 0.0F;
         if (this.updateTargetNum > 0) {
            long var2 = System.nanoTime() - this.updateStartTimeNs;
            float var4 = this.timePerUpdateMs * (1.0F + (float)(this.updateTargetNum - 1) / 2.0F);
            if (var4 > 0.0F) {
               int var5 = (int)var4;
               Config.sleep((long)var5);
            }

            this.updateThread.pause();
         }

         float var6 = 0.10566038F * 1.8928572F;
         if (this.updateTargetNum > 0) {
            int var3 = this.updateThread.resetUpdateCount();
            if (var3 < this.updateTargetNum) {
               this.timePerUpdateMs += var6;
            }

            if (var3 > this.updateTargetNum) {
               this.timePerUpdateMs -= var6;
            }

            if (var3 == this.updateTargetNum) {
               this.timePerUpdateMs -= var6;
            }
         } else {
            this.timePerUpdateMs -= var6 / (float)5;
         }

         if (this.timePerUpdateMs < 0.0F) {
            this.timePerUpdateMs = 0.0F;
         }

         this.updateStartTimeNs = System.nanoTime();
      }
   }

   @Override
   public boolean updateRenderers(RenderGlobal rg, EntityLivingBase entityliving, boolean flag) {
      this.delayedInit();
      if (rg.worldRenderersToUpdate.size() <= 0) {
         return true;
      } else {
         int var4 = 0;
         byte var5 = 4;
         int var6 = 0;
         WorldRenderer var7 = null;
         float var8 = 1.6666666F * 2.041694E38F;
         int var9 = -1;

         for (int var10 = 0; var10 < rg.worldRenderersToUpdate.size(); var10++) {
            WorldRenderer var12 = (WorldRenderer)rg.worldRenderersToUpdate.get(var10);
            if (var12 != null) {
               var6++;
               if (!var12.isUpdating) {
                  if (!var12.needsUpdate) {
                     rg.worldRenderersToUpdate.set(var10, null);
                  } else {
                     float var11 = var12.distanceToEntitySquared(entityliving);
                     if (var11 < (float)512) {
                        if (var11 < (float)256 && rg.isActingNow() && var12.isInFrustum || this.firstUpdate) {
                           if (this.updateThread != null) {
                              this.updateThread.unpauseToEndOfUpdate();
                           }

                           var12.updateRenderer(entityliving);
                           var12.needsUpdate = false;
                           rg.worldRenderersToUpdate.set(var10, null);
                           var4++;
                           continue;
                        }

                        if (this.updateThread != null) {
                           this.updateThread.addRendererToUpdate(var12, true);
                           var12.needsUpdate = false;
                           rg.worldRenderersToUpdate.set(var10, null);
                           var4++;
                           continue;
                        }
                     }

                     if (!var12.isInFrustum) {
                        var11 *= (float)var5;
                     }

                     if (var7 == null) {
                        var7 = var12;
                        var8 = var11;
                        var9 = var10;
                     } else if (var11 < var8) {
                        var7 = var12;
                        var8 = var11;
                        var9 = var10;
                     }
                  }
               }
            }
         }

         int var18 = Config.getUpdatesPerFrame();
         boolean var20 = false;
         if (Config.method_409() && !rg.isMoving(entityliving)) {
            var18 *= 3;
            var20 = true;
         }

         if (this.updateThread != null) {
            var18 = this.updateThread.getUpdateCapacity();
            if (var18 <= 0) {
               return true;
            }
         }

         if (var7 != null) {
            this.updateRenderer(var7, entityliving);
            rg.worldRenderersToUpdate.set(var9, null);
            var4++;
            float var19 = var8 / (float)5;

            for (int var13 = 0; var13 < rg.worldRenderersToUpdate.size() && var4 < var18; var13++) {
               WorldRenderer var14 = (WorldRenderer)rg.worldRenderersToUpdate.get(var13);
               if (var14 != null && !var14.isUpdating) {
                  float var15 = var14.distanceToEntitySquared(entityliving);
                  if (!var14.isInFrustum) {
                     var15 *= (float)var5;
                  }

                  float var16 = Math.abs(var15 - var8);
                  if (var16 < var19) {
                     this.updateRenderer(var14, entityliving);
                     rg.worldRenderersToUpdate.set(var13, null);
                     var4++;
                  }
               }
            }
         }

         if (var6 == 0) {
            rg.worldRenderersToUpdate.clear();
         }

         if (rg.worldRenderersToUpdate.size() > 100 && var6 < rg.worldRenderersToUpdate.size() * 4 / 5) {
            int var24 = 0;

            for (int var22 = 0; var22 < rg.worldRenderersToUpdate.size(); var22++) {
               Object var25 = rg.worldRenderersToUpdate.get(var22);
               if (var25 != null) {
                  if (var22 != var24) {
                     rg.worldRenderersToUpdate.set(var24, var25);
                  }

                  var24++;
               }
            }

            for (int var23 = rg.worldRenderersToUpdate.size() - 1; var23 >= var24; var23--) {
               rg.worldRenderersToUpdate.remove(var23);
            }
         }

         this.firstUpdate = false;
         return true;
      }
   }

   private void updateRenderer(WorldRenderer wr, EntityLivingBase entityLiving) {
      WrUpdateThread var3 = this.updateThread;
      if (var3 != null) {
         var3.addRendererToUpdate(wr, false);
         wr.needsUpdate = false;
      } else {
         wr.updateRenderer(entityLiving);
         wr.needsUpdate = false;
         wr.isUpdating = false;
      }
   }

   @Override
   public void finishCurrentUpdate() {
      if (this.updateThread != null) {
         this.updateThread.unpauseToEndOfUpdate();
      }
   }

   @Override
   public void resumeBackgroundUpdates() {
      if (this.updateThread != null) {
         this.updateThread.unpause();
      }
   }

   @Override
   public void pauseBackgroundUpdates() {
      if (this.updateThread != null) {
         this.updateThread.pause();
      }
   }

   @Override
   public void clearAllUpdates() {
      if (this.updateThread != null) {
         this.updateThread.clearAllUpdates();
      }

      this.firstUpdate = true;
   }
}
