package net.minecraft.src;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.ISaveHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldServerOF extends WorldServer {
   private NextTickHashSet pendingTickListEntriesHashSet;
   private TreeSet pendingTickListEntriesTreeSet_2;
   private List pendingTickListEntriesThisTick_2 = new ArrayList();
   private int lastViewDistance = 0;
   private boolean allChunksTicked = false;
   public Set setChunkCoordsToTickOnce = new HashSet();
   private Set limitedChunkSet = new HashSet();
   private static final Logger logger_2 = LogManager.getLogger();

   public WorldServerOF(
      MinecraftServer par1MinecraftServer, ISaveHandler par2iSaveHandler, String par3Str, int par4, WorldSettings par5WorldSettings, Profiler par6Profiler
   ) {
      super(par1MinecraftServer, par2iSaveHandler, par3Str, par4, par5WorldSettings, par6Profiler);
      this.fixSetNextTicks();
   }

   @Override
   public void initialize(WorldSettings par1WorldSettings) {
      super.initialize(par1WorldSettings);
      this.fixSetNextTicks();
   }

   private void fixSetNextTicks() {
      try {
         Field[] var1 = WorldServer.class.getDeclaredFields();
         int var2 = this.findField(var1, Set.class, 0);
         int var3 = this.findField(var1, TreeSet.class, var2);
         int var4 = this.findField(var1, List.class, var3);
         if (var2 >= 0 && var3 >= 0 && var4 >= 0) {
            Field var5 = var1[var2];
            Field var6 = var1[var3];
            Field var7 = var1[var4];
            var5.setAccessible(true);
            var6.setAccessible(true);
            var7.setAccessible(true);
            this.pendingTickListEntriesTreeSet_2 = (TreeSet)var6.get(this);
            this.pendingTickListEntriesThisTick_2 = (List)var7.get(this);
            Set var8 = (Set)var5.get(this);
            if (var8 instanceof NextTickHashSet) {
               return;
            }

            this.pendingTickListEntriesHashSet = new NextTickHashSet(var8);
            var5.set(this, this.pendingTickListEntriesHashSet);
            Config.dbg("WorldServer.nextTickSet updated");
            return;
         }

         Config.warn("Error updating WorldServer.nextTickSet");
      } catch (Exception var9) {
         Config.warn("Error setting WorldServer.nextTickSet: " + var9.getMessage());
      }
   }

   private int findField(Field[] fields, Class cls, int startPos) {
      if (startPos < 0) {
         return -1;
      } else {
         for (int var4 = startPos; var4 < fields.length; var4++) {
            Field var5 = fields[var4];
            if (var5.getType() == cls) {
               return var4;
            }
         }

         return -1;
      }
   }

   @Override
   public List getPendingBlockUpdates(Chunk par1Chunk, boolean par2) {
      if (this.pendingTickListEntriesHashSet != null && this.pendingTickListEntriesTreeSet_2 != null && this.pendingTickListEntriesThisTick_2 != null) {
         ArrayList var3 = null;
         ChunkCoordIntPair var4 = par1Chunk.getChunkCoordIntPair();
         int var5 = (var4.chunkXPos << 4) - 2;
         int var6 = var5 + 16 + 2;
         int var7 = (var4.chunkZPos << 4) - 2;
         int var8 = var7 + 16 + 2;

         for (int var9 = 0; var9 < 2; var9++) {
            Iterator var10;
            if (var9 != 0) {
               var10 = this.pendingTickListEntriesThisTick_2.iterator();
               if (!this.pendingTickListEntriesThisTick_2.isEmpty()) {
                  logger_2.debug("toBeTicked = " + this.pendingTickListEntriesThisTick_2.size());
               }
            } else {
               TreeSet var11 = new TreeSet();

               for (int var12 = -1; var12 <= 1; var12++) {
                  for (int var13 = -1; var13 <= 1; var13++) {
                     HashSet var14 = this.pendingTickListEntriesHashSet.getNextTickEntriesSet(var4.chunkXPos + var12, var4.chunkZPos + var13);
                     var11.addAll(var14);
                  }
               }

               var10 = var11.iterator();
            }

            while (var10.hasNext()) {
               NextTickListEntry var15 = (NextTickListEntry)var10.next();
               if (var15.xCoord >= var5 && var15.xCoord < var6 && var15.zCoord >= var7 && var15.zCoord < var8) {
                  if (par2) {
                     this.pendingTickListEntriesHashSet.remove(var15);
                     this.pendingTickListEntriesTreeSet_2.remove(var15);
                     var10.remove();
                  }

                  if (var3 == null) {
                     var3 = new ArrayList();
                  }

                  var3.add(var15);
               }
            }
         }

         return var3;
      } else {
         return super.getPendingBlockUpdates(par1Chunk, par2);
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!Config.isTimeDefault()) {
         this.fixWorldTime();
      }

      if (Config.waterOpacityChanged) {
         Config.waterOpacityChanged = false;
         ClearWater.updateWaterOpacity(Config.getGameSettings(), this);
      }
   }

   @Override
   public void updateWeather() {
      if (!Config.method_369()) {
         this.fixWorldWeather();
      }

      super.updateWeather();
   }

   private void fixWorldWeather() {
      if (this.worldInfo.isRaining() || this.worldInfo.isThundering()) {
         this.worldInfo.setRainTime(0);
         this.worldInfo.setRaining(false);
         this.setRainStrength(0.0F);
         this.worldInfo.setThunderTime(0);
         this.worldInfo.setThundering(false);
         this.setThunderStrength(0.0F);
         this.func_73046_m().getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(2, 0.0F));
         this.func_73046_m().getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(7, 0.0F));
         this.func_73046_m().getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(8, 0.0F));
      }
   }

   private void fixWorldTime() {
      if (this.worldInfo.getGameType().getID() == 1) {
         long var1 = this.getWorldTime();
         long var3 = var1 % 24000L;
         if (Config.isTimeDayOnly()) {
            if (var3 <= 1000L) {
               this.setWorldTime(var1 - var3 + 1001L);
            }

            if (var3 >= 11000L) {
               this.setWorldTime(var1 - var3 + 24001L);
            }
         }

         if (Config.isTimeNightOnly()) {
            if (var3 <= 14000L) {
               this.setWorldTime(var1 - var3 + 14001L);
            }

            if (var3 >= 22000L) {
               this.setWorldTime(var1 - var3 + 24000L + 14001L);
            }
         }
      }
   }

   @Override
   public void updateEntity(Entity par1Entity) {
      if (this.canSkipEntityUpdate(par1Entity) && par1Entity instanceof EntityLivingBase) {
         EntityLivingBase var2 = (EntityLivingBase)par1Entity;
         int var3 = EntityUtils.getEntityAge(var2);
         var3++;
         if (var2 instanceof EntityMob) {
            float var4 = var2.getBrightness(1.0F);
            if (var4 > 0.4744898F * 1.0537634F) {
               var3 += 2;
            }
         }

         EntityUtils.setEntityAge(var2, var3);
         if (var2 instanceof EntityLiving) {
            EntityLiving var6 = (EntityLiving)var2;
            EntityUtils.despawnEntity(var6);
         }
      } else {
         super.updateEntity(par1Entity);
         if (Config.method_370()) {
            Thread.currentThread();
            Thread.yield();
         }
      }
   }

   private boolean canSkipEntityUpdate(Entity entity) {
      if (!(entity instanceof EntityLivingBase)) {
         return false;
      } else {
         EntityLivingBase var2 = (EntityLivingBase)entity;
         if (var2.l_()) {
            return false;
         } else if (var2.hurtTime > 0) {
            return false;
         } else if (entity.ticksExisted < 20) {
            return false;
         } else if (this.playerEntities.size() != 1) {
            return false;
         } else {
            Entity var3 = this.playerEntities.get(0);
            double var4 = Math.max(Math.abs(entity.posX - var3.posX) - (double)16, 0.0);
            double var6 = Math.max(Math.abs(entity.posZ - var3.posZ) - (double)16, 0.0);
            double var8 = var4 * var4 + var6 * var6;
            return !entity.isInRangeToRenderDist(var8);
         }
      }
   }

   @Override
   public void w_() {
      super.w_();
      this.limitedChunkSet.clear();
      int var1 = this.getRenderDistanceChunks();
      if (var1 > 10) {
         if (var1 != this.lastViewDistance) {
            this.lastViewDistance = var1;
            this.allChunksTicked = false;
         } else if (!this.allChunksTicked) {
            this.allChunksTicked = true;
         } else {
            for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
               EntityPlayer var3 = this.playerEntities.get(var2);
               int var4 = MathHelper.floor_double(var3.posX / (double)16);
               int var5 = MathHelper.floor_double(var3.posZ / (double)16);
               byte var6 = 10;

               for (int var7 = -var6; var7 <= var6; var7++) {
                  for (int var8 = -var6; var8 <= var6; var8++) {
                     this.limitedChunkSet.add(new ChunkCoordIntPair(var7 + var4, var8 + var5));
                  }
               }
            }

            if (this.setChunkCoordsToTickOnce.size() > 0) {
               this.limitedChunkSet.addAll(this.setChunkCoordsToTickOnce);
               this.setChunkCoordsToTickOnce.clear();
            }
         }
      }
   }

   public void addChunkToTickOnce(int cx, int cz) {
      int var3 = this.getRenderDistanceChunks();
      if (var3 > 10) {
         this.setChunkCoordsToTickOnce.add(new ChunkCoordIntPair(cx, cz));
      }
   }

   @Override
   public void u_() {
      Set var1 = this.activeChunkSet;
      if (this.limitedChunkSet.size() > 0) {
         this.activeChunkSet = this.limitedChunkSet;
      }

      super.u_();
      this.activeChunkSet = var1;
   }
}
