package net.minecraft.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.network.Packet;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTracker {
   private static final Logger logger = LogManager.getLogger();
   private final WorldServer theWorld;
   private Set trackedEntities = new HashSet();
   private IntHashMap trackedEntityHashTable = new IntHashMap();
   private int maxTrackingDistanceThreshold;

   public EntityTracker(WorldServer par1) {
      this.theWorld = par1;
      this.maxTrackingDistanceThreshold = par1.func_73046_m().getConfigurationManager().getEntityViewDistance();
   }

   public void addEntityToTracker(Entity par1) {
      if (par1 instanceof EntityPlayerMP) {
         this.addEntityToTracker(par1, 512, 2);
         EntityPlayerMP var2 = (EntityPlayerMP)par1;

         for (EntityTrackerEntry var4 : (Iterable<EntityTrackerEntry>)(Iterable)this.trackedEntities) {
            if (var4.trackedEntity != var2) {
               var4.updatePlayerEntity(var2);
            }
         }
      } else if (par1 instanceof EntityFishHook) {
         this.addEntityToTracker(par1, 64, 5, true);
      } else if (par1 instanceof EntityArrow) {
         this.addEntityToTracker(par1, 64, 20, false);
      } else if (par1 instanceof EntitySmallFireball) {
         this.addEntityToTracker(par1, 64, 10, false);
      } else if (par1 instanceof EntityFireball) {
         this.addEntityToTracker(par1, 64, 10, false);
      } else if (par1 instanceof EntitySnowball) {
         this.addEntityToTracker(par1, 64, 10, true);
      } else if (par1 instanceof EntityEnderPearl) {
         this.addEntityToTracker(par1, 64, 10, true);
      } else if (par1 instanceof EntityEnderEye) {
         this.addEntityToTracker(par1, 64, 4, true);
      } else if (par1 instanceof EntityEgg) {
         this.addEntityToTracker(par1, 64, 10, true);
      } else if (par1 instanceof EntityPotion) {
         this.addEntityToTracker(par1, 64, 10, true);
      } else if (par1 instanceof EntityExpBottle) {
         this.addEntityToTracker(par1, 64, 10, true);
      } else if (par1 instanceof EntityFireworkRocket) {
         this.addEntityToTracker(par1, 64, 10, true);
      } else if (par1 instanceof EntityItem) {
         this.addEntityToTracker(par1, 64, 20, true);
      } else if (par1 instanceof EntityMinecart) {
         this.addEntityToTracker(par1, 80, 3, true);
      } else if (par1 instanceof EntityBoat) {
         this.addEntityToTracker(par1, 80, 3, true);
      } else if (par1 instanceof EntitySquid) {
         this.addEntityToTracker(par1, 64, 3, true);
      } else if (par1 instanceof EntityWither) {
         this.addEntityToTracker(par1, 80, 3, false);
      } else if (par1 instanceof EntityBat) {
         this.addEntityToTracker(par1, 80, 3, false);
      } else if (par1 instanceof IAnimals) {
         this.addEntityToTracker(par1, 80, 3, true);
      } else if (par1 instanceof EntityDragon) {
         this.addEntityToTracker(par1, 160, 3, true);
      } else if (par1 instanceof EntityTNTPrimed) {
         this.addEntityToTracker(par1, 160, 10, true);
      } else if (par1 instanceof EntityFallingBlock) {
         this.addEntityToTracker(par1, 160, 20, true);
      } else if (par1 instanceof EntityHanging) {
         this.addEntityToTracker(par1, 160, Integer.MAX_VALUE, false);
      } else if (par1 instanceof EntityXPOrb) {
         this.addEntityToTracker(par1, 160, 20, true);
      } else if (par1 instanceof EntityEnderCrystal) {
         this.addEntityToTracker(par1, 256, Integer.MAX_VALUE, false);
      }
   }

   public void addEntityToTracker(Entity par1, int par2, int par3) {
      this.addEntityToTracker(par1, par2, par3, false);
   }

   public void addEntityToTracker(Entity par1, int par2, final int par3, boolean par4) {
      if (par2 > this.maxTrackingDistanceThreshold) {
         par2 = this.maxTrackingDistanceThreshold;
      }

      try {
         if (this.trackedEntityHashTable.containsItem(par1.getEntityId())) {
            throw new IllegalStateException("Entity is already tracked!");
         }

         EntityTrackerEntry var5 = new EntityTrackerEntry(par1, par2, par3, par4);
         this.trackedEntities.add(var5);
         this.trackedEntityHashTable.addKey(par1.getEntityId(), var5);
         var5.updatePlayerEntities(this.theWorld.playerEntities);
      } catch (Throwable var11) {
         CrashReport var6 = CrashReport.makeCrashReport(var11, "Adding entity to track");
         CrashReportCategory var7 = var6.makeCategory("Entity To Track");
         var7.addCrashSection("Tracking range", par2 + " blocks");
         var7.addCrashSectionCallable("Update statusUpdateInterval", new Callable() {
            public String call() {
               String var1 = "Once per " + par3 + " ticks";
               if (par3 == Integer.MAX_VALUE) {
                  var1 = "Maximum (" + var1 + ")";
               }

               return var1;
            }
         });
         par1.addEntityCrashInfo(var7);
         CrashReportCategory var8 = var6.makeCategory("Entity That Is Already Tracked");
         ((EntityTrackerEntry)this.trackedEntityHashTable.lookup(par1.getEntityId())).trackedEntity.addEntityCrashInfo(var8);

         try {
            throw new ReportedException(var6);
         } catch (ReportedException var10) {
            logger.error("\"Silently\" catching entity tracking error.", var10);
         }
      }
   }

   public void untrackEntity(Entity var1) {
      if (var1 instanceof EntityPlayerMP) {
         EntityPlayerMP var2 = (EntityPlayerMP)var1;

         for (EntityTrackerEntry var4 : (Iterable<EntityTrackerEntry>)(Iterable)this.trackedEntities) {
            var4.removeFromTrackedPlayers(var2);
         }
      }

      EntityTrackerEntry var5 = (EntityTrackerEntry)this.trackedEntityHashTable.removeObject(var1.getEntityId());
      if (var5 != null) {
         this.trackedEntities.remove(var5);
         var5.sendDestroyEntityPacketToTrackedPlayers();
      }
   }

   public void updateTrackedEntities() {
      ArrayList var1 = new ArrayList();

      for (EntityTrackerEntry var3 : (Iterable<EntityTrackerEntry>)(Iterable)this.trackedEntities) {
         var3.updatePlayerList(this.theWorld.playerEntities);
         if (var3.playerEntitiesUpdated && var3.trackedEntity instanceof EntityPlayerMP) {
            var1.add((EntityPlayerMP)var3.trackedEntity);
         }
      }

      for (int var7 = 0; var7 < var1.size(); var7++) {
         EntityPlayerMP var4 = (EntityPlayerMP)var1.get(var7);

         for (EntityTrackerEntry var6 : (Iterable<EntityTrackerEntry>)(Iterable)this.trackedEntities) {
            if (var6.trackedEntity != var4) {
               var6.updatePlayerEntity(var4);
            }
         }
      }
   }

   public void sendToAllTrackingEntity(Entity var1, Packet var2) {
      EntityTrackerEntry var3 = (EntityTrackerEntry)this.trackedEntityHashTable.lookup(var1.getEntityId());
      if (var3 != null) {
         var3.func_151259_a(var2);
      }
   }

   public void func_151248_b(Entity par1, Packet par2) {
      EntityTrackerEntry var3 = (EntityTrackerEntry)this.trackedEntityHashTable.lookup(par1.getEntityId());
      if (var3 != null) {
         var3.func_151261_b(par2);
      }
   }

   public void removePlayerFromTrackers(EntityPlayerMP par1) {
      for (EntityTrackerEntry var3 : (Iterable<EntityTrackerEntry>)(Iterable)this.trackedEntities) {
         var3.removeTrackedPlayerSymmetric(par1);
      }
   }

   public void func_85172_a(EntityPlayerMP par1, Chunk par2) {
      for (EntityTrackerEntry var4 : (Iterable<EntityTrackerEntry>)(Iterable)this.trackedEntities) {
         if (var4.trackedEntity != par1 && var4.trackedEntity.chunkCoordX == par2.xPosition && var4.trackedEntity.chunkCoordZ == par2.zPosition) {
            var4.updatePlayerEntity(par1);
         }
      }
   }
}
