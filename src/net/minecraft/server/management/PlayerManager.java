package net.minecraft.server.management;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.src.CompactArrayList;
import net.minecraft.src.Config;
import net.minecraft.src.WorldServerOF;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerManager {
   private static final Logger field_152627_a = LogManager.getLogger();
   private final WorldServer theWorldServer;
   private final List players = new ArrayList();
   private final LongHashMap playerInstances = new LongHashMap();
   private final List chunkWatcherWithPlayers = new ArrayList();
   private final List playerInstanceList = new ArrayList();
   public CompactArrayList chunkCoordsNotLoaded = new CompactArrayList(100, 7.7777777F * 0.10285714F);
   private int playerViewRadius;
   private long previousTotalWorldTime;
   private final int[][] xzDirectionsConst = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

   public PlayerManager(WorldServer par1Minecraft) {
      this.theWorldServer = par1Minecraft;
      this.func_152622_a(par1Minecraft.func_73046_m().getConfigurationManager().getViewDistance());
   }

   public WorldServer getMinecraftServer() {
      return this.theWorldServer;
   }

   public void updatePlayerInstances() {
      long var1 = this.theWorldServer.getTotalWorldTime();
      if (var1 - this.previousTotalWorldTime > 8000L) {
         this.previousTotalWorldTime = var1;

         for (int var3 = 0; var3 < this.playerInstanceList.size(); var3++) {
            PlayerManager.PlayerInstance var4 = (PlayerManager.PlayerInstance)this.playerInstanceList.get(var3);
            var4.onUpdate();
            var4.processChunk();
         }
      } else {
         for (int var22 = 0; var22 < this.chunkWatcherWithPlayers.size(); var22++) {
            PlayerManager.PlayerInstance var23 = (PlayerManager.PlayerInstance)this.chunkWatcherWithPlayers.get(var22);
            var23.onUpdate();
         }
      }

      this.chunkWatcherWithPlayers.clear();
      if (this.players.isEmpty()) {
         WorldProvider var5 = this.theWorldServer.provider;
         if (!var5.canRespawnHere()) {
            this.theWorldServer.theChunkProviderServer.unloadAllChunks();
         }
      }

      if (this.chunkCoordsNotLoaded.size() > 0) {
         for (int var24 = 0; var24 < this.players.size(); var24++) {
            EntityPlayerMP var6 = (EntityPlayerMP)this.players.get(var24);
            int var7 = var6.chunkCoordX;
            int var8 = var6.chunkCoordZ;
            int var9 = this.playerViewRadius + 1;
            int var10 = var9 / 2;
            int var11 = var9 * var9 + var10 * var10;
            int var12 = var11;
            int var13 = -1;
            PlayerManager.PlayerInstance var14 = null;
            ChunkCoordIntPair var15 = null;

            for (int var16 = 0; var16 < this.chunkCoordsNotLoaded.size(); var16++) {
               ChunkCoordIntPair var17 = (ChunkCoordIntPair)this.chunkCoordsNotLoaded.get(var16);
               if (var17 != null) {
                  PlayerManager.PlayerInstance var18 = this.getPlayerInstance(var17.chunkXPos, var17.chunkZPos, false);
                  if (var18 != null && !var18.chunkLoaded) {
                     int var19 = var7 - var17.chunkXPos;
                     int var20 = var8 - var17.chunkZPos;
                     int var21 = var19 * var19 + var20 * var20;
                     if (var21 < var12) {
                        var12 = var21;
                        var13 = var16;
                        var14 = var18;
                        var15 = var17;
                     }
                  } else {
                     this.chunkCoordsNotLoaded.set(var16, null);
                  }
               }
            }

            if (var13 >= 0) {
               this.chunkCoordsNotLoaded.set(var13, null);
            }

            if (var14 != null) {
               var14.chunkLoaded = true;
               this.getMinecraftServer().theChunkProviderServer.loadChunk(var15.chunkXPos, var15.chunkZPos);
               var14.sendThisChunkToAllPlayers();
               break;
            }
         }

         this.chunkCoordsNotLoaded.compact();
      }
   }

   public boolean func_152621_a(int par1, int par2) {
      long var3 = (long)par1 + 2147483647L | (long)par2 + 2147483647L << 32;
      return this.playerInstances.getValueByKey(var3) != null;
   }

   public PlayerManager.PlayerInstance getPlayerInstance(int var1, int var2, boolean var3) {
      return this.getOrCreateChunkWatcher(var1, var2, var3, false);
   }

   public PlayerManager.PlayerInstance getOrCreateChunkWatcher(int par1, int par2, boolean par3, boolean lazy) {
      long var5 = (long)par1 + 2147483647L | (long)par2 + 2147483647L << 32;
      PlayerManager.PlayerInstance var7 = (PlayerManager.PlayerInstance)this.playerInstances.getValueByKey(var5);
      if (var7 == null && par3) {
         var7 = new PlayerManager.PlayerInstance(par1, par2, lazy);
         this.playerInstances.add(var5, var7);
         this.playerInstanceList.add(var7);
      }

      return var7;
   }

   public void markBlockForUpdate(int var1, int var2, int var3) {
      int var4 = var1 >> 4;
      int var5 = var3 >> 4;
      PlayerManager.PlayerInstance var6 = this.getPlayerInstance(var4, var5, false);
      if (var6 != null) {
         var6.flagChunkForUpdate(var1 & 15, var2, var3 & 15);
      }
   }

   public void addPlayer(EntityPlayerMP par1EntityPlayerMP) {
      int var2 = (int)par1EntityPlayerMP.posX >> 4;
      int var3 = (int)par1EntityPlayerMP.posZ >> 4;
      par1EntityPlayerMP.managedPosX = par1EntityPlayerMP.posX;
      par1EntityPlayerMP.managedPosZ = par1EntityPlayerMP.posZ;
      ArrayList var4 = new ArrayList(1);

      for (int var5 = var2 - this.playerViewRadius; var5 <= var2 + this.playerViewRadius; var5++) {
         for (int var6 = var3 - this.playerViewRadius; var6 <= var3 + this.playerViewRadius; var6++) {
            this.getPlayerInstance(var5, var6, true).addPlayer(par1EntityPlayerMP);
            if (var5 >= var2 - 1 && var5 <= var2 + 1 && var6 >= var3 - 1 && var6 <= var3 + 1) {
               Chunk var7 = this.getMinecraftServer().theChunkProviderServer.loadChunk(var5, var6);
               var4.add(var7);
            }
         }
      }

      par1EntityPlayerMP.playerNetServerHandler.sendPacket(new S26PacketMapChunkBulk(var4));
      this.players.add(par1EntityPlayerMP);
      this.filterChunkLoadQueue(par1EntityPlayerMP);
   }

   public void filterChunkLoadQueue(EntityPlayerMP par1EntityPlayerMP) {
      ArrayList var2 = new ArrayList(par1EntityPlayerMP.loadedChunks);
      int var3 = 0;
      int var4 = this.playerViewRadius;
      int var5 = (int)par1EntityPlayerMP.posX >> 4;
      int var6 = (int)par1EntityPlayerMP.posZ >> 4;
      int var7 = 0;
      int var8 = 0;
      ChunkCoordIntPair var9 = this.getPlayerInstance(var5, var6, true).currentChunk;
      par1EntityPlayerMP.loadedChunks.clear();
      if (var2.contains(var9)) {
         par1EntityPlayerMP.loadedChunks.add(var9);
      }

      for (int var10 = 1; var10 <= var4 * 2; var10++) {
         for (int var11 = 0; var11 < 2; var11++) {
            int[] var12 = this.xzDirectionsConst[var3++ % 4];

            for (int var13 = 0; var13 < var10; var13++) {
               var7 += var12[0];
               var8 += var12[1];
               var9 = this.getPlayerInstance(var5 + var7, var6 + var8, true).currentChunk;
               if (var2.contains(var9)) {
                  par1EntityPlayerMP.loadedChunks.add(var9);
               }
            }
         }
      }

      var3 %= 4;

      for (int var17 = 0; var17 < var4 * 2; var17++) {
         var7 += this.xzDirectionsConst[var3][0];
         var8 += this.xzDirectionsConst[var3][1];
         var9 = this.getPlayerInstance(var5 + var7, var6 + var8, true).currentChunk;
         if (var2.contains(var9)) {
            par1EntityPlayerMP.loadedChunks.add(var9);
         }
      }
   }

   public void removePlayer(EntityPlayerMP par1EntityPlayerMP) {
      int var2 = (int)par1EntityPlayerMP.managedPosX >> 4;
      int var3 = (int)par1EntityPlayerMP.managedPosZ >> 4;

      for (int var4 = var2 - this.playerViewRadius; var4 <= var2 + this.playerViewRadius; var4++) {
         for (int var5 = var3 - this.playerViewRadius; var5 <= var3 + this.playerViewRadius; var5++) {
            PlayerManager.PlayerInstance var6 = this.getPlayerInstance(var4, var5, false);
            if (var6 != null) {
               var6.removePlayer(par1EntityPlayerMP, false);
            }
         }
      }

      this.players.remove(par1EntityPlayerMP);
   }

   private boolean overlaps(int par1, int par2, int par3, int par4, int par5) {
      int var6 = par1 - par3;
      int var7 = par2 - par4;
      return var6 >= -par5 && var6 <= par5 ? var7 >= -par5 && var7 <= par5 : false;
   }

   public void updateMountedMovingPlayer(EntityPlayerMP par1EntityPlayerMP) {
      int var2 = (int)par1EntityPlayerMP.posX >> 4;
      int var3 = (int)par1EntityPlayerMP.posZ >> 4;
      double var4 = par1EntityPlayerMP.managedPosX - par1EntityPlayerMP.posX;
      double var6 = par1EntityPlayerMP.managedPosZ - par1EntityPlayerMP.posZ;
      double var8 = var4 * var4 + var6 * var6;
      if (var8 >= (double)64) {
         int var10 = (int)par1EntityPlayerMP.managedPosX >> 4;
         int var11 = (int)par1EntityPlayerMP.managedPosZ >> 4;
         int var12 = this.playerViewRadius;
         int var13 = var2 - var10;
         int var14 = var3 - var11;
         if (var13 != 0 || var14 != 0) {
            WorldServerOF var15 = null;
            if (this.theWorldServer instanceof WorldServerOF) {
               var15 = (WorldServerOF)this.theWorldServer;
            }

            for (int var16 = var2 - var12; var16 <= var2 + var12; var16++) {
               for (int var17 = var3 - var12; var17 <= var3 + var12; var17++) {
                  if (!this.overlaps(var16, var17, var10, var11, var12)) {
                     this.getOrCreateChunkWatcher(var16, var17, true, true).addPlayer(par1EntityPlayerMP);
                     if (var15 != null) {
                        var15.addChunkToTickOnce(var16, var17);
                     }
                  }

                  if (!this.overlaps(var16 - var13, var17 - var14, var2, var3, var12)) {
                     PlayerManager.PlayerInstance var18 = this.getPlayerInstance(var16 - var13, var17 - var14, false);
                     if (var18 != null) {
                        var18.removePlayer(par1EntityPlayerMP);
                     }
                  }
               }
            }

            this.filterChunkLoadQueue(par1EntityPlayerMP);
            par1EntityPlayerMP.managedPosX = par1EntityPlayerMP.posX;
            par1EntityPlayerMP.managedPosZ = par1EntityPlayerMP.posZ;
         }
      }
   }

   public boolean isPlayerWatchingChunk(EntityPlayerMP par1EntityPlayerMP, int par2, int par3) {
      PlayerManager.PlayerInstance var4 = this.getPlayerInstance(par2, par3, false);
      return var4 != null && var4.playersWatchingChunk.contains(par1EntityPlayerMP) && !par1EntityPlayerMP.loadedChunks.contains(var4.currentChunk);
   }

   public void func_152622_a(int par1) {
      par1 = MathHelper.clamp_int(par1, 3, 32);
      if (par1 != this.playerViewRadius) {
         int var2 = par1 - this.playerViewRadius;

         for (EntityPlayerMP var4 : (Iterable<EntityPlayerMP>)(Iterable)this.players) {
            int var5 = (int)var4.posX >> 4;
            int var6 = (int)var4.posZ >> 4;
            if (var2 > 0) {
               for (int var11 = var5 - par1; var11 <= var5 + par1; var11++) {
                  for (int var12 = var6 - par1; var12 <= var6 + par1; var12++) {
                     PlayerManager.PlayerInstance var9 = this.getOrCreateChunkWatcher(var11, var12, true, true);
                     if (!var9.playersWatchingChunk.contains(var4)) {
                        var9.addPlayer(var4);
                     }
                  }
               }
            } else {
               for (int var7 = var5 - this.playerViewRadius; var7 <= var5 + this.playerViewRadius; var7++) {
                  for (int var8 = var6 - this.playerViewRadius; var8 <= var6 + this.playerViewRadius; var8++) {
                     if (!this.overlaps(var7, var8, var5, var6, par1)) {
                        this.getPlayerInstance(var7, var8, true).removePlayer(var4);
                     }
                  }
               }
            }
         }

         this.playerViewRadius = par1;
      }
   }

   public static int getFurthestViewableBlock(int par0) {
      return par0 * 16 - 16;
   }

   public class PlayerInstance {
      private final List playersWatchingChunk = new ArrayList();
      private final ChunkCoordIntPair currentChunk;
      private short[] locationOfBlockChange = new short[64];
      private int numBlocksToUpdate;
      private int flagsYAreasToUpdate;
      private long previousWorldTime;
      public boolean chunkLoaded = false;

      public PlayerInstance(int par2, int par3) {
         this(par2, par3, false);
      }

      public PlayerInstance(int par2, int par3, boolean lazy) {
         this.currentChunk = new ChunkCoordIntPair(par2, par3);
         boolean var5 = lazy && Config.method_386();
         if (var5 && !PlayerManager.this.getMinecraftServer().theChunkProviderServer.chunkExists(par2, par3)) {
            PlayerManager.this.chunkCoordsNotLoaded.add(this.currentChunk);
            this.chunkLoaded = false;
         } else {
            PlayerManager.this.getMinecraftServer().theChunkProviderServer.loadChunk(par2, par3);
            this.chunkLoaded = true;
         }
      }

      public void addPlayer(EntityPlayerMP par1EntityPlayerMP) {
         if (this.playersWatchingChunk.contains(par1EntityPlayerMP)) {
            PlayerManager.field_152627_a
               .debug("Failed to add player. {} already is in chunk {}, {}", par1EntityPlayerMP, this.currentChunk.chunkXPos, this.currentChunk.chunkZPos);
         } else {
            if (this.playersWatchingChunk.isEmpty()) {
               this.previousWorldTime = PlayerManager.this.theWorldServer.getTotalWorldTime();
            }

            this.playersWatchingChunk.add(par1EntityPlayerMP);
            par1EntityPlayerMP.loadedChunks.add(this.currentChunk);
         }
      }

      public void removePlayer(EntityPlayerMP par1EntityPlayerMP) {
         this.removePlayer(par1EntityPlayerMP, true);
      }

      public void removePlayer(EntityPlayerMP par1EntityPlayerMP, boolean sendData) {
         if (this.playersWatchingChunk.contains(par1EntityPlayerMP)) {
            Chunk var3 = PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.currentChunk.chunkXPos, this.currentChunk.chunkZPos);
            if (sendData && var3.func_150802_k()) {
               par1EntityPlayerMP.playerNetServerHandler.sendPacket(new S21PacketChunkData(var3, true, 0));
            }

            this.playersWatchingChunk.remove(par1EntityPlayerMP);
            par1EntityPlayerMP.loadedChunks.remove(this.currentChunk);
            if (this.playersWatchingChunk.isEmpty()) {
               long var4 = (long)this.currentChunk.chunkXPos + 2147483647L | (long)this.currentChunk.chunkZPos + 2147483647L << 32;
               this.increaseInhabitedTime(var3);
               PlayerManager.this.playerInstances.remove(var4);
               PlayerManager.this.playerInstanceList.remove(this);
               if (this.numBlocksToUpdate > 0) {
                  PlayerManager.this.chunkWatcherWithPlayers.remove(this);
               }

               if (this.chunkLoaded) {
                  PlayerManager.this.getMinecraftServer().theChunkProviderServer.dropChunk(this.currentChunk.chunkXPos, this.currentChunk.chunkZPos);
               }
            }
         }
      }

      public void processChunk() {
         this.increaseInhabitedTime(PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.currentChunk.chunkXPos, this.currentChunk.chunkZPos));
      }

      private void increaseInhabitedTime(Chunk par1Chunk) {
         par1Chunk.inhabitedTime = par1Chunk.inhabitedTime + (PlayerManager.this.theWorldServer.getTotalWorldTime() - this.previousWorldTime);
         this.previousWorldTime = PlayerManager.this.theWorldServer.getTotalWorldTime();
      }

      public void flagChunkForUpdate(int var1, int var2, int var3) {
         if (this.numBlocksToUpdate == 0) {
            PlayerManager.this.chunkWatcherWithPlayers.add(this);
         }

         this.flagsYAreasToUpdate |= 1 << (var2 >> 4);
         if (this.numBlocksToUpdate < 64) {
            short var4 = (short)(var1 << 12 | var3 << 8 | var2);

            for (int var5 = 0; var5 < this.numBlocksToUpdate; var5++) {
               if (this.locationOfBlockChange[var5] == var4) {
                  return;
               }
            }

            this.locationOfBlockChange[this.numBlocksToUpdate++] = var4;
         }
      }

      public void sendToAllPlayersWatchingChunk(Packet var1) {
         for (int var2 = 0; var2 < this.playersWatchingChunk.size(); var2++) {
            EntityPlayerMP var3 = (EntityPlayerMP)this.playersWatchingChunk.get(var2);
            if (!var3.loadedChunks.contains(this.currentChunk)) {
               var3.playerNetServerHandler.sendPacket(var1);
            }
         }
      }

      public void onUpdate() {
         if (this.numBlocksToUpdate != 0) {
            if (this.numBlocksToUpdate == 1) {
               int var8 = this.currentChunk.chunkXPos * 16 + (this.locationOfBlockChange[0] >> 12 & 15);
               int var10 = this.locationOfBlockChange[0] & 255;
               int var12 = this.currentChunk.chunkZPos * 16 + (this.locationOfBlockChange[0] >> 8 & 15);
               this.sendToAllPlayersWatchingChunk(new S23PacketBlockChange(var8, var10, var12, PlayerManager.this.theWorldServer));
               if (PlayerManager.this.theWorldServer.a_(var8, var10, var12).hasTileEntity()) {
                  this.sendTileToAllPlayersWatchingChunk(PlayerManager.this.theWorldServer.getTileEntity(var8, var10, var12));
               }
            } else if (this.numBlocksToUpdate != 64) {
               this.sendToAllPlayersWatchingChunk(
                  new S22PacketMultiBlockChange(
                     this.numBlocksToUpdate,
                     this.locationOfBlockChange,
                     PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.currentChunk.chunkXPos, this.currentChunk.chunkZPos)
                  )
               );

               for (int var7 = 0; var7 < this.numBlocksToUpdate; var7++) {
                  int var9 = this.currentChunk.chunkXPos * 16 + (this.locationOfBlockChange[var7] >> 12 & 15);
                  int var11 = this.locationOfBlockChange[var7] & 255;
                  int var13 = this.currentChunk.chunkZPos * 16 + (this.locationOfBlockChange[var7] >> 8 & 15);
                  if (PlayerManager.this.theWorldServer.a_(var9, var11, var13).hasTileEntity()) {
                     this.sendTileToAllPlayersWatchingChunk(PlayerManager.this.theWorldServer.getTileEntity(var9, var11, var13));
                  }
               }
            } else {
               int var1 = this.currentChunk.chunkXPos * 16;
               int var2 = this.currentChunk.chunkZPos * 16;
               this.sendToAllPlayersWatchingChunk(
                  new S21PacketChunkData(
                     PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.currentChunk.chunkXPos, this.currentChunk.chunkZPos),
                     false,
                     this.flagsYAreasToUpdate
                  )
               );

               for (int var3 = 0; var3 < 16; var3++) {
                  if ((this.flagsYAreasToUpdate & 1 << var3) != 0) {
                     int var4 = var3 << 4;
                     List var5 = PlayerManager.this.theWorldServer.func_147486_a(var1, var4, var2, var1 + 16, var4 + 16, var2 + 16);

                     for (int var6 = 0; var6 < var5.size(); var6++) {
                        this.sendTileToAllPlayersWatchingChunk((TileEntity)var5.get(var6));
                     }
                  }
               }
            }

            this.numBlocksToUpdate = 0;
            this.flagsYAreasToUpdate = 0;
         }
      }

      private void sendTileToAllPlayersWatchingChunk(TileEntity var1) {
         if (var1 != null) {
            Packet var2 = var1.getDescriptionPacket();
            if (var2 != null) {
               this.sendToAllPlayersWatchingChunk(var2);
            }
         }
      }

      public void sendThisChunkToAllPlayers() {
         for (int var1 = 0; var1 < this.playersWatchingChunk.size(); var1++) {
            EntityPlayerMP var2 = (EntityPlayerMP)this.playersWatchingChunk.get(var1);
            Chunk var3 = PlayerManager.this.getMinecraftServer().getChunkFromChunkCoords(this.currentChunk.chunkXPos, this.currentChunk.chunkZPos);
            ArrayList var4 = new ArrayList(1);
            var4.add(var3);
            var2.playerNetServerHandler.sendPacket(new S26PacketMapChunkBulk(var4));
         }
      }
   }
}
