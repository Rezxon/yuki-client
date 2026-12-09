package net.minecraft.entity.ai;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityAITasks {
   private static final Logger logger = LogManager.getLogger();
   private List taskEntries = new ArrayList();
   private List executingTaskEntries = new ArrayList();
   private final Profiler theProfiler;
   private int tickCount;
   private int tickRate = 3;

   public EntityAITasks(Profiler par1) {
      this.theProfiler = par1;
   }

   public void addTask(int par1, EntityAIBase par2) {
      this.taskEntries.add(new EntityAITasks.EntityAITaskEntry(par1, par2));
   }

   public void removeTask(EntityAIBase par1) {
      Iterator var2 = this.taskEntries.iterator();

      while (var2.hasNext()) {
         EntityAITasks.EntityAITaskEntry var3 = (EntityAITasks.EntityAITaskEntry)var2.next();
         EntityAIBase var4 = var3.action;
         if (var4 == par1) {
            if (this.executingTaskEntries.contains(var3)) {
               var4.resetTask();
               this.executingTaskEntries.remove(var3);
            }

            var2.remove();
         }
      }
   }

   public void onUpdateTasks() {
      ArrayList var1 = new ArrayList();
      if (this.tickCount++ % this.tickRate == 0) {
         for (EntityAITasks.EntityAITaskEntry var3 : (Iterable<EntityAITasks.EntityAITaskEntry>)(Iterable)this.taskEntries) {
            boolean var4 = this.executingTaskEntries.contains(var3);
            if (var4) {
               if (this.canUse(var3) && this.canContinue(var3)) {
                  continue;
               }

               var3.action.resetTask();
               this.executingTaskEntries.remove(var3);
            }

            if (this.canUse(var3) && var3.action.shouldExecute()) {
               var1.add(var3);
               this.executingTaskEntries.add(var3);
            }
         }
      } else {
         Iterator var5 = this.executingTaskEntries.iterator();

         while (var5.hasNext()) {
            EntityAITasks.EntityAITaskEntry var8 = (EntityAITasks.EntityAITaskEntry)var5.next();
            if (!var8.action.continueExecuting()) {
               var8.action.resetTask();
               var5.remove();
            }
         }
      }

      this.theProfiler.startSection("goalStart");

      for (EntityAITasks.EntityAITaskEntry var9 : (Iterable<EntityAITasks.EntityAITaskEntry>)(Iterable)var1) {
         this.theProfiler.startSection(var9.action.getClass().getSimpleName());
         var9.action.startExecuting();
         this.theProfiler.endSection();
      }

      this.theProfiler.endSection();
      this.theProfiler.startSection("goalTick");

      for (EntityAITasks.EntityAITaskEntry var10 : (Iterable<EntityAITasks.EntityAITaskEntry>)(Iterable)this.executingTaskEntries) {
         var10.action.updateTask();
      }

      this.theProfiler.endSection();
   }

   private boolean canContinue(EntityAITasks.EntityAITaskEntry par1) {
      this.theProfiler.startSection("canContinue");
      boolean var2 = par1.action.continueExecuting();
      this.theProfiler.endSection();
      return var2;
   }

   private boolean canUse(EntityAITasks.EntityAITaskEntry par1) {
      this.theProfiler.startSection("canUse");

      for (EntityAITasks.EntityAITaskEntry var3 : (Iterable<EntityAITasks.EntityAITaskEntry>)(Iterable)this.taskEntries) {
         if (var3 != par1) {
            if (par1.priority >= var3.priority) {
               if (this.executingTaskEntries.contains(var3) && !this.areTasksCompatible(par1, var3)) {
                  this.theProfiler.endSection();
                  return false;
               }
            } else if (this.executingTaskEntries.contains(var3) && !var3.action.isInterruptible()) {
               this.theProfiler.endSection();
               return false;
            }
         }
      }

      this.theProfiler.endSection();
      return true;
   }

   private boolean areTasksCompatible(EntityAITasks.EntityAITaskEntry par1, EntityAITasks.EntityAITaskEntry par2) {
      return (par1.action.getMutexBits() & par2.action.getMutexBits()) == 0;
   }

   public class EntityAITaskEntry {
      public EntityAIBase action;
      public int priority;

      public EntityAITaskEntry(int par2, EntityAIBase par3) {
         this.priority = par2;
         this.action = par3;
      }
   }
}
