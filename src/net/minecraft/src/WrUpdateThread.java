package net.minecraft.src;

import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import org.lwjgl.opengl.Pbuffer;

public class WrUpdateThread extends Thread {
   private Pbuffer pbuffer = null;
   private Object lock = new Object();
   private List updateList = new LinkedList();
   private List updatedList = new LinkedList();
   private int updateCount = 0;
   private Tessellator mainTessellator = Tessellator.instance;
   private Tessellator threadTessellator = new Tessellator(2097152);
   private boolean working = false;
   private WorldRendererThreaded currentRenderer = null;
   private boolean canWork = false;
   private boolean canWorkToEndOfUpdate = false;
   private boolean terminated = false;
   private static final int MAX_UPDATE_CAPACITY = 10;

   public WrUpdateThread(Pbuffer pbuffer) {
      super("WrUpdateThread");
      this.pbuffer = pbuffer;
   }

   @Override
   public void run() {
      try {
         this.pbuffer.makeCurrent();
      } catch (Exception var8) {
         var8.printStackTrace();
      }

      WrUpdateThread.ThreadUpdateListener var1 = new WrUpdateThread.ThreadUpdateListener((WrUpdateThread.NamelessClass956528669)null);

      while (!Thread.interrupted() && !this.terminated) {
         try {
            WorldRendererThreaded var2 = this.getRendererToUpdate();
            if (var2 == null) {
               return;
            }

            this.checkCanWork((IWrUpdateControl)null);

            try {
               this.currentRenderer = var2;
               Tessellator.instance = this.threadTessellator;
               var2.updateRenderer(var1);
            } finally {
               Tessellator.instance = this.mainTessellator;
            }

            this.rendererUpdated(var2);
         } catch (Exception var9) {
            var9.printStackTrace();
            if (this.currentRenderer != null) {
               this.currentRenderer.isUpdating = false;
               this.currentRenderer.needsUpdate = true;
            }

            this.currentRenderer = null;
            this.working = false;
         }
      }
   }

   public void addRendererToUpdate(WorldRenderer wr, boolean first) {
      Object var4 = this.lock;
      synchronized (this.lock) {
         if (wr.isUpdating) {
            throw new IllegalArgumentException("Renderer already updating");
         } else {
            if (first) {
               this.updateList.add(0, wr);
            } else {
               this.updateList.add(wr);
            }

            wr.isUpdating = true;
            this.lock.notifyAll();
         }
      }
   }

   private WorldRendererThreaded getRendererToUpdate() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         while (this.updateList.size() <= 0) {
            try {
               this.lock.wait(2000L);
               if (this.terminated) {
                  Object var3 = null;
                  return (WorldRendererThreaded)var3;
               }
            } catch (InterruptedException var5) {
            }
         }

         WorldRendererThreaded var7 = (WorldRendererThreaded)this.updateList.remove(0);
         this.lock.notifyAll();
         return var7;
      }
   }

   public boolean hasWorkToDo() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         return this.updateList.size() > 0 ? true : (this.currentRenderer != null ? true : this.working);
      }
   }

   public int getUpdateCapacity() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         return this.updateList.size() > 10 ? 0 : 10 - this.updateList.size();
      }
   }

   private void rendererUpdated(WorldRenderer wr) {
      Object var3 = this.lock;
      synchronized (this.lock) {
         this.updatedList.add(wr);
         this.updateCount++;
         this.currentRenderer = null;
         this.working = false;
         this.lock.notifyAll();
      }
   }

   private void finishUpdatedRenderers() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         for (int var3 = 0; var3 < this.updatedList.size(); var3++) {
            WorldRendererThreaded var4 = (WorldRendererThreaded)this.updatedList.get(var3);
            var4.finishUpdate();
            var4.isUpdating = false;
         }

         this.updatedList.clear();
      }
   }

   public void pause() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         this.canWork = false;
         this.canWorkToEndOfUpdate = false;
         this.lock.notifyAll();

         while (this.working) {
            try {
               this.lock.wait();
            } catch (InterruptedException var5) {
            }
         }

         this.finishUpdatedRenderers();
      }
   }

   public void unpause() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         if (this.working) {
            Config.warn("UpdateThread still working in unpause()!!!");
         }

         this.canWork = true;
         this.canWorkToEndOfUpdate = false;
         this.lock.notifyAll();
      }
   }

   public void unpauseToEndOfUpdate() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         if (this.working) {
            Config.warn("UpdateThread still working in unpause()!!!");
         }

         if (this.currentRenderer != null) {
            while (this.currentRenderer != null) {
               this.canWork = false;
               this.canWorkToEndOfUpdate = true;
               this.lock.notifyAll();

               try {
                  this.lock.wait();
               } catch (InterruptedException var5) {
               }
            }

            this.pause();
         }
      }
   }

   private void checkCanWork(IWrUpdateControl uc) {
      Thread.yield();
      Object var3 = this.lock;
      synchronized (this.lock) {
         while (!this.canWork && (!this.canWorkToEndOfUpdate || this.currentRenderer == null)) {
            if (uc != null) {
               uc.pause();
            }

            this.working = false;
            this.lock.notifyAll();

            try {
               this.lock.wait();
            } catch (InterruptedException var6) {
            }
         }

         this.working = true;
         if (uc != null) {
            uc.resume();
         }

         this.lock.notifyAll();
      }
   }

   public void clearAllUpdates() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         this.unpauseToEndOfUpdate();

         for (int var3 = 0; var3 < this.updateList.size(); var3++) {
            WorldRenderer var4 = (WorldRenderer)this.updateList.get(var3);
            var4.needsUpdate = true;
            var4.isUpdating = false;
         }

         this.updateList.clear();
         this.lock.notifyAll();
      }
   }

   public int getPendingUpdatesCount() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         int var3 = this.updateList.size();
         if (this.currentRenderer != null) {
            var3++;
         }

         return var3;
      }
   }

   public int resetUpdateCount() {
      Object var2 = this.lock;
      synchronized (this.lock) {
         int var3 = this.updateCount;
         this.updateCount = 0;
         return var3;
      }
   }

   public void terminate() {
      this.terminated = true;
   }

   public static class NamelessClass956528669 {
   }

   public class ThreadUpdateControl implements IWrUpdateControl {
      private IWrUpdateControl updateControl = null;
      private boolean paused = false;

      private ThreadUpdateControl() {
      }

      @Override
      public void pause() {
         if (!this.paused) {
            this.paused = true;
            this.updateControl.pause();
            Tessellator.instance = WrUpdateThread.this.mainTessellator;
         }
      }

      @Override
      public void resume() {
         if (this.paused) {
            this.paused = false;
            Tessellator.instance = WrUpdateThread.this.threadTessellator;
            this.updateControl.resume();
         }
      }

      public void setUpdateControl(IWrUpdateControl updateControl) {
         this.updateControl = updateControl;
      }

      public ThreadUpdateControl(WrUpdateThread.NamelessClass956528669 x1) {
         this();
      }
   }

   public class ThreadUpdateListener implements IWrUpdateListener {
      private WrUpdateThread.ThreadUpdateControl tuc = WrUpdateThread.this.new ThreadUpdateControl((WrUpdateThread.NamelessClass956528669)null);

      private ThreadUpdateListener() {
      }

      @Override
      public void updating(IWrUpdateControl uc) {
         this.tuc.setUpdateControl(uc);
         WrUpdateThread.this.checkCanWork(this.tuc);
      }

      public ThreadUpdateListener(WrUpdateThread.NamelessClass956528669 x1) {
         this();
      }
   }
}
