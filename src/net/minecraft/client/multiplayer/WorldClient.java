package net.minecraft.client.multiplayer;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.type.DisconnectEvent;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EntityFireworkStarterFX;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.src.Config;
import net.minecraft.src.DynamicLights;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.SaveHandlerMP;

public class WorldClient extends World {
   private NetHandlerPlayClient sendQueue;
   private ChunkProviderClient clientChunkProvider;
   private IntHashMap entityHashSet = new IntHashMap();
   private Set entityList = new HashSet();
   private Set entitySpawnQueue = new HashSet();
   private final Minecraft mc = Minecraft.getMinecraft();
   private final Set previousActiveChunkSet = new HashSet();
   public boolean renderItemInFirstPerson = false;

   public WorldClient(NetHandlerPlayClient par1, WorldSettings par2, int par3, EnumDifficulty par4, Profiler par5) {
      super(new SaveHandlerMP(), "MpServer", WorldProvider.getProviderForDimension(par3), par2, par5);
      this.sendQueue = par1;
      this.difficultySetting = par4;
      this.mapStorage = par1.mapStorageOrigin;
      this.setSpawnLocation(8, 64, 8);
   }

   @Override
   public void tick() {
      super.tick();
      this.func_82738_a(this.getTotalWorldTime() + 1L);
      if (this.getGameRules().getGameRuleBooleanValue("doDaylightCycle")) {
         this.setWorldTime(this.getWorldTime() + 1L);
      }

      this.theProfiler.startSection("reEntryProcessing");

      for (int var1 = 0; var1 < 10 && !this.entitySpawnQueue.isEmpty(); var1++) {
         Entity var2 = (Entity)this.entitySpawnQueue.iterator().next();
         this.entitySpawnQueue.remove(var2);
         if (!this.loadedEntityList.contains(var2)) {
            this.spawnEntityInWorld(var2);
         }
      }

      this.theProfiler.endStartSection("connection");
      this.sendQueue.onNetworkTick();
      this.theProfiler.endStartSection("chunkCache");
      this.clientChunkProvider.unloadQueuedChunks();
      this.theProfiler.endStartSection("blocks");
      this.u_();
      this.theProfiler.endSection();
   }

   public void invalidateBlockReceiveRegion(int par1, int par2, int par3, int par4, int par5, int par6) {
   }

   @Override
   public IChunkProvider createChunkProvider() {
      this.clientChunkProvider = new ChunkProviderClient(this);
      return this.clientChunkProvider;
   }

   @Override
   public void u_() {
      super.u_();
      this.previousActiveChunkSet.retainAll(this.activeChunkSet);
      if (this.previousActiveChunkSet.size() == this.activeChunkSet.size()) {
         this.previousActiveChunkSet.clear();
      }

      int var1 = 0;

      for (ChunkCoordIntPair var3 : (Iterable<ChunkCoordIntPair>)(Iterable)this.activeChunkSet) {
         if (!this.previousActiveChunkSet.contains(var3)) {
            int var4 = var3.chunkXPos * 16;
            int var5 = var3.chunkZPos * 16;
            this.theProfiler.startSection("getChunk");
            Chunk var6 = this.getChunkFromChunkCoords(var3.chunkXPos, var3.chunkZPos);
            this.func_147467_a(var4, var5, var6);
            this.theProfiler.endSection();
            this.previousActiveChunkSet.add(var3);
            if (++var1 >= 10) {
               return;
            }
         }
      }
   }

   public void doPreChunk(int par1, int par2, boolean par3) {
      if (par3) {
         this.clientChunkProvider.loadChunk(par1, par2);
      } else {
         this.clientChunkProvider.unloadChunk(par1, par2);
      }

      if (!par3) {
         this.markBlockRangeForRenderUpdate(par1 * 16, 0, par2 * 16, par1 * 16 + 15, 256, par2 * 16 + 15);
      }
   }

   @Override
   public boolean spawnEntityInWorld(Entity par1Entity) {
      boolean var2 = super.spawnEntityInWorld(par1Entity);
      this.entityList.add(par1Entity);
      if (!var2) {
         this.entitySpawnQueue.add(par1Entity);
      } else if (par1Entity instanceof EntityMinecart) {
         this.mc.getSoundHandler().playSound(new MovingSoundMinecart((EntityMinecart)par1Entity));
      }

      return var2;
   }

   @Override
   public void removeEntity(Entity par1Entity) {
      super.removeEntity(par1Entity);
      this.entityList.remove(par1Entity);
   }

   @Override
   public void onEntityAdded(Entity par1Entity) {
      super.onEntityAdded(par1Entity);
      if (this.entitySpawnQueue.contains(par1Entity)) {
         this.entitySpawnQueue.remove(par1Entity);
      }
   }

   @Override
   public void onEntityRemoved(Entity par1Entity) {
      super.onEntityRemoved(par1Entity);
      boolean var2 = false;
      if (this.entityList.contains(par1Entity)) {
         if (par1Entity.isEntityAlive()) {
            this.entitySpawnQueue.add(par1Entity);
            var2 = true;
         } else {
            this.entityList.remove(par1Entity);
         }
      }

      if (RenderManager.instance.getEntityRenderObject(par1Entity).isStaticEntity() && !var2) {
         this.mc.renderGlobal.onStaticEntitiesChanged();
      }
   }

   public void addEntityToWorld(int par1, Entity par2Entity) {
      Entity var3 = this.getEntityByID(par1);
      if (var3 != null) {
         this.removeEntity(var3);
      }

      this.entityList.add(par2Entity);
      par2Entity.setEntityId(par1);
      if (!this.spawnEntityInWorld(par2Entity)) {
         this.entitySpawnQueue.add(par2Entity);
      }

      this.entityHashSet.addKey(par1, par2Entity);
      if (RenderManager.instance.getEntityRenderObject(par2Entity).isStaticEntity()) {
         this.mc.renderGlobal.onStaticEntitiesChanged();
      }
   }

   @Override
   public Entity getEntityByID(int par1) {
      return (Entity)(par1 == this.mc.thePlayer.getEntityId() ? this.mc.thePlayer : (Entity)this.entityHashSet.lookup(par1));
   }

   public Entity removeEntityFromWorld(int par1) {
      Entity var2 = (Entity)this.entityHashSet.removeObject(par1);
      if (var2 != null) {
         this.entityList.remove(var2);
         this.removeEntity(var2);
      }

      return var2;
   }

   public boolean func_147492_c(int par1, int par2, int par3, Block par4, int par5) {
      this.invalidateBlockReceiveRegion(par1, par2, par3, par1, par2, par3);
      return super.setBlock(par1, par2, par3, par4, par5, 3);
   }

   @Override
   public void v_() {
      CheatBreaker.getInstance().getEventBus().callEvent(new DisconnectEvent());
      this.sendQueue.getNetworkManager().closeChannel(new ChatComponentText("Quitting"));
   }

   @Override
   public void updateWeather() {
      super.updateWeather();
   }

   public void updateWeather_2() {
      if (!this.provider.hasNoSky) {
      }
   }

   @Override
   public int getRenderDistanceChunks() {
      return this.mc.gameSettings.renderDistanceChunks;
   }

   public void doVoidFogParticles(int par1, int par2, int par3) {
      byte var4 = 16;
      Random var5 = new Random();

      for (int var6 = 0; var6 < 1000; var6++) {
         int var7 = par1 + this.rand.nextInt(var4) - this.rand.nextInt(var4);
         int var8 = par2 + this.rand.nextInt(var4) - this.rand.nextInt(var4);
         int var9 = par3 + this.rand.nextInt(var4) - this.rand.nextInt(var4);
         Block var10 = this.a_(var7, var8, var9);
         if (var10.getMaterial() == Material.air) {
            if (this.rand.nextInt(8) > var8 && this.provider.getWorldHasVoidParticles()) {
               if (com.cheatbreaker.client.custom.opt.OptHooks.shouldSpawnParticle("depthsuspend",(double)((float)var7+0.5F),(double)((float)var8+0.5F),(double)((float)var9+0.5F))) { this.spawnParticle(
                  "depthsuspend",
                  (double)((float)var7 + this.rand.nextFloat()),
                  (double)((float)var8 + this.rand.nextFloat()),
                  (double)((float)var9 + this.rand.nextFloat()),
                  0.0,
                  0.0,
                  0.0
               ); } }
         } else {
            var10.randomDisplayTick(this, var7, var8, var9, var5);
         }
      }
   }

   public void removeAllEntities() {
      this.loadedEntityList.removeAll(this.unloadedEntityList);

      for (int var1 = 0; var1 < this.unloadedEntityList.size(); var1++) {
         Entity var2 = (Entity)this.unloadedEntityList.get(var1);
         int var3 = var2.chunkCoordX;
         int var4 = var2.chunkCoordZ;
         if (var2.addedToChunk && this.chunkExists(var3, var4)) {
            this.getChunkFromChunkCoords(var3, var4).removeEntity(var2);
         }
      }

      for (int var5 = 0; var5 < this.unloadedEntityList.size(); var5++) {
         this.onEntityRemoved((Entity)this.unloadedEntityList.get(var5));
      }

      this.unloadedEntityList.clear();

      for (int var6 = 0; var6 < this.loadedEntityList.size(); var6++) {
         Entity var7 = (Entity)this.loadedEntityList.get(var6);
         if (var7.ridingEntity != null) {
            if (!var7.ridingEntity.isDead && var7.ridingEntity.riddenByEntity == var7) {
               continue;
            }

            var7.ridingEntity.riddenByEntity = null;
            var7.ridingEntity = null;
         }

         if (var7.isDead) {
            int var8 = var7.chunkCoordX;
            int var9 = var7.chunkCoordZ;
            if (var7.addedToChunk && this.chunkExists(var8, var9)) {
               this.getChunkFromChunkCoords(var8, var9).removeEntity(var7);
            }

            this.loadedEntityList.remove(var6--);
            this.onEntityRemoved(var7);
         }
      }
   }

   @Override
   public CrashReportCategory addWorldInfoToCrashReport(CrashReport report) {
      return super.addWorldInfoToCrashReport(report);
   }

   @Override
   public void playSound(double x, double y, double z, String soundName, float volume, float pitch, boolean distanceDelay) {
      double var11 = this.mc.renderViewEntity.getDistanceSq(x, y, z);
      PositionedSoundRecord var13 = new PositionedSoundRecord(new ResourceLocation(soundName), volume, pitch, (float)x, (float)y, (float)z);
      if (distanceDelay && var11 > (double)100) {
         double var14 = Math.sqrt(var11) / (double)40;
         this.mc.getSoundHandler().playDelayedSound(var13, (int)(var14 * (double)20));
      } else {
         this.mc.getSoundHandler().playSound(var13);
      }
   }

   @Override
   public void makeFireworks(double x, double y, double z, double motionX, double motionY, double motionZ, NBTTagCompound compund) {
      this.mc.effectRenderer.addEffect(new EntityFireworkStarterFX(this, x, y, z, motionX, motionY, motionZ, this.mc.effectRenderer, compund));
   }

   public void setWorldScoreboard(Scoreboard par1Scoreboard) {
      this.worldScoreboard = par1Scoreboard;
   }

   @Override
   public void setWorldTime(long time) {
      if (time < 0L) {
         time = -time;
         this.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
      } else {
         this.getGameRules().setOrCreateGameRule("doDaylightCycle", "true");
      }

      super.setWorldTime(time);
   }

   @Override
   public int getLightBrightnessForSkyBlocks(int x, int y, int z, int lightValue) {
      int var5 = super.getLightBrightnessForSkyBlocks(x, y, z, lightValue);
      if (Config.method_379()) {
         if (this.renderItemInFirstPerson) {
            var5 = DynamicLights.getCombinedLight(this.mc.renderViewEntity, var5);
         }

         if (!this.a_(x, y, z).isOpaqueCube()) {
            var5 = DynamicLights.getCombinedLight(x, y, z, var5);
         }
      }

      return var5;
   }
}
