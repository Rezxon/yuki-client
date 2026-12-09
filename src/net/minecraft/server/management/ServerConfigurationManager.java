package net.minecraft.server.management;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.demo.DemoWorldManager;
import net.minecraft.world.storage.IPlayerFileData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ServerConfigurationManager {
   public static final File FILE_PLAYERBANS = new File("banned-players.json");
   public static final File FILE_IPBANS = new File("banned-ips.json");
   public static final File FILE_OPS = new File("ops.json");
   public static final File FILE_WHITELIST = new File("whitelist.json");
   private static final Logger logger = LogManager.getLogger();
   private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
   private final MinecraftServer mcServer;
   public final List playerEntityList = new ArrayList();
   private final UserListBans bannedPlayers = new UserListBans(FILE_PLAYERBANS);
   private final BanList bannedIPs = new BanList(FILE_IPBANS);
   private final UserListOps ops = new UserListOps(FILE_OPS);
   private final UserListWhitelist whiteListedPlayers = new UserListWhitelist(FILE_WHITELIST);
   private final Map playerStatFiles = Maps.newHashMap();
   private IPlayerFileData playerNBTManagerObj;
   private boolean whiteListEnforced;
   public int maxPlayers;
   private int viewDistance;
   private WorldSettings.GameType gameType;
   private boolean commandsAllowedForAll;
   private int playerPingIndex;

   public ServerConfigurationManager(MinecraftServer par1) {
      this.mcServer = par1;
      this.bannedPlayers.setLanServer(false);
      this.bannedIPs.setLanServer(false);
      this.maxPlayers = 8;
   }

   public void initializeConnectionToPlayer(NetworkManager netManager, EntityPlayerMP player) {
      GameProfile var3 = player.getGameProfile();
      PlayerProfileCache var4 = this.mcServer.getPlayerProfileCache();
      GameProfile var5 = var4.func_152652_a(var3.getId());
      String var6 = var5 == null ? var3.getName() : var5.getName();
      var4.func_152649_a(var3);
      NBTTagCompound var7 = this.readPlayerDataFromFile(player);
      player.setWorld(this.mcServer.worldServerForDimension(player.dimension));
      player.theItemInWorldManager.setWorld((WorldServer)player.worldObj);
      String var8 = "local";
      if (netManager.getRemoteAddress() != null) {
         var8 = netManager.getRemoteAddress().toString();
      }

      logger.info(
         player.getCommandSenderName()
            + "["
            + var8
            + "] logged in with entity id "
            + player.getEntityId()
            + " at ("
            + player.posX
            + ", "
            + player.posY
            + ", "
            + player.posZ
            + ")"
      );
      WorldServer var9 = this.mcServer.worldServerForDimension(player.dimension);
      ChunkCoordinates var10 = var9.getSpawnPoint();
      this.func_72381_a(player, (EntityPlayerMP)null, var9);
      NetHandlerPlayServer var11 = new NetHandlerPlayServer(this.mcServer, netManager, player);
      var11.sendPacket(
         new S01PacketJoinGame(
            player.getEntityId(),
            player.theItemInWorldManager.getGameType(),
            var9.getWorldInfo().isHardcoreModeEnabled(),
            var9.provider.dimensionId,
            var9.difficultySetting,
            this.getMaxPlayers(),
            var9.getWorldInfo().getTerrainType()
         )
      );
      var11.sendPacket(new S3FPacketCustomPayload("MC|Brand", this.getServerInstance().getServerModName().getBytes(Charsets.UTF_8)));
      var11.sendPacket(new S05PacketSpawnPosition(var10.posX, var10.posY, var10.posZ));
      var11.sendPacket(new S39PacketPlayerAbilities(player.capabilities));
      var11.sendPacket(new S09PacketHeldItemChange(player.inventory.currentItem));
      player.getStatFile().func_150877_d();
      player.getStatFile().func_150884_b(player);
      this.func_96456_a((ServerScoreboard)var9.getScoreboard(), player);
      this.mcServer.refreshStatusNextTick();
      ChatComponentTranslation var12;
      if (!player.getCommandSenderName().equalsIgnoreCase(var6)) {
         var12 = new ChatComponentTranslation("multiplayer.player.joined.renamed", player.getFormattedCommandSenderName(), var6);
      } else {
         var12 = new ChatComponentTranslation("multiplayer.player.joined", player.getFormattedCommandSenderName());
      }

      var12.getChatStyle().setColor(EnumChatFormatting.YELLOW);
      this.sendChatMsg(var12);
      this.playerLoggedIn(player);
      var11.setPlayerLocation(player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch);
      this.updateTimeAndWeatherForPlayer(player, var9);
      if (this.mcServer.getTexturePack().length() > 0) {
         player.requestTexturePackLoad(this.mcServer.getTexturePack());
      }

      for (PotionEffect var14 : player.getActivePotionEffects()) {
         var11.sendPacket(new S1DPacketEntityEffect(player.getEntityId(), var14));
      }

      player.addSelfToInternalCraftingInventory();
      if (var7 != null && var7.hasKey("Riding", 10)) {
         Entity var15 = EntityList.createEntityFromNBT(var7.getCompoundTag("Riding"), var9);
         if (var15 != null) {
            var15.forceSpawn = true;
            var9.spawnEntityInWorld(var15);
            player.mountEntity(var15);
            var15.forceSpawn = false;
         }
      }
   }

   public void func_96456_a(ServerScoreboard scoreboardIn, EntityPlayerMP player) {
      HashSet var3 = new HashSet();

      for (ScorePlayerTeam var5 : (Iterable<ScorePlayerTeam>)(Iterable)scoreboardIn.getTeams()) {
         player.playerNetServerHandler.sendPacket(new S3EPacketTeams(var5, 0));
      }

      for (int var10 = 0; var10 < 3; var10++) {
         ScoreObjective var6 = scoreboardIn.getObjectiveInDisplaySlot(var10);
         if (var6 != null && !var3.contains(var6)) {
            for (Packet var9 : (Iterable<Packet>)(Iterable)scoreboardIn.func_96550_d(var6)) {
               player.playerNetServerHandler.sendPacket(var9);
            }

            var3.add(var6);
         }
      }
   }

   public void setPlayerManager(WorldServer[] par1) {
      this.playerNBTManagerObj = par1[0].getSaveHandler().getPlayerNBTManager();
   }

   public void func_72375_a(EntityPlayerMP player, WorldServer worldIn) {
      WorldServer var3 = player.getServerForPlayer();
      if (worldIn != null) {
         worldIn.getPlayerManager().removePlayer(player);
      }

      var3.getPlayerManager().addPlayer(player);
      var3.theChunkProviderServer.loadChunk((int)player.posX >> 4, (int)player.posZ >> 4);
   }

   public int getEntityViewDistance() {
      return PlayerManager.getFurthestViewableBlock(this.getViewDistance());
   }

   public NBTTagCompound readPlayerDataFromFile(EntityPlayerMP player) {
      NBTTagCompound var2 = this.mcServer.worldServers[0].getWorldInfo().getPlayerNBTTagCompound();
      NBTTagCompound var3;
      if (player.getCommandSenderName().equals(this.mcServer.getServerOwner()) && var2 != null) {
         player.readFromNBT(var2);
         var3 = var2;
         logger.debug("loading single player");
      } else {
         var3 = this.playerNBTManagerObj.readPlayerData(player);
      }

      return var3;
   }

   public void writePlayerData(EntityPlayerMP player) {
      this.playerNBTManagerObj.writePlayerData(player);
      StatisticsFile var2 = (StatisticsFile)this.playerStatFiles.get(player.getUniqueID());
      if (var2 != null) {
         var2.func_150883_b();
      }
   }

   public void playerLoggedIn(EntityPlayerMP player) {
      this.sendPacketToAllPlayers(new S38PacketPlayerListItem(player.getCommandSenderName(), true, 1000));
      this.playerEntityList.add(player);
      WorldServer var2 = this.mcServer.worldServerForDimension(player.dimension);
      var2.spawnEntityInWorld(player);
      this.func_72375_a(player, (WorldServer)null);

      for (int var3 = 0; var3 < this.playerEntityList.size(); var3++) {
         EntityPlayerMP var4 = (EntityPlayerMP)this.playerEntityList.get(var3);
         player.playerNetServerHandler.sendPacket(new S38PacketPlayerListItem(var4.getCommandSenderName(), true, var4.ping));
      }
   }

   public void serverUpdateMountedMovingPlayer(EntityPlayerMP player) {
      player.getServerForPlayer().getPlayerManager().updateMountedMovingPlayer(player);
   }

   public void playerLoggedOut(EntityPlayerMP player) {
      player.triggerAchievement(StatList.leaveGameStat);
      this.writePlayerData(player);
      WorldServer var2 = player.getServerForPlayer();
      if (player.ridingEntity != null) {
         var2.removePlayerEntityDangerously(player.ridingEntity);
         logger.debug("removing player mount");
      }

      var2.removeEntity(player);
      var2.getPlayerManager().removePlayer(player);
      this.playerEntityList.remove(player);
      this.playerStatFiles.remove(player.getUniqueID());
      this.sendPacketToAllPlayers(new S38PacketPlayerListItem(player.getCommandSenderName(), false, 9999));
   }

   public String allowUserToConnect(SocketAddress address, GameProfile profile) {
      if (this.bannedPlayers.isBanned(profile)) {
         UserListBansEntry var6 = (UserListBansEntry)this.bannedPlayers.getEntry(profile);
         String var5 = "You are banned from this server!\nReason: " + var6.getBanReason();
         if (var6.getBanEndDate() != null) {
            var5 = var5 + "\nYour ban will be removed on " + dateFormat.format(var6.getBanEndDate());
         }

         return var5;
      } else if (!this.canJoin(profile)) {
         return "You are not white-listed on this server!";
      } else if (this.bannedIPs.isBanned(address)) {
         IPBanEntry var4 = this.bannedIPs.getBanEntry(address);
         String var3 = "Your IP address is banned from this server!\nReason: " + var4.getBanReason();
         if (var4.getBanEndDate() != null) {
            var3 = var3 + "\nYour ban will be removed on " + dateFormat.format(var4.getBanEndDate());
         }

         return var3;
      } else {
         return this.playerEntityList.size() >= this.maxPlayers ? "The server is full!" : null;
      }
   }

   public EntityPlayerMP createPlayerForUser(GameProfile profile) {
      UUID var2 = EntityPlayer.getUUID(profile);
      ArrayList var3 = Lists.newArrayList();

      for (int var5 = 0; var5 < this.playerEntityList.size(); var5++) {
         EntityPlayerMP var4 = (EntityPlayerMP)this.playerEntityList.get(var5);
         if (var4.getUniqueID().equals(var2)) {
            var3.add(var4);
         }
      }

      for (EntityPlayerMP var7 : (Iterable<EntityPlayerMP>)(Iterable)var3) {
         var7.playerNetServerHandler.kickPlayerFromServer("You logged in from another location");
      }

      Object var6;
      if (this.mcServer.isDemo()) {
         var6 = new DemoWorldManager(this.mcServer.worldServerForDimension(0));
      } else {
         var6 = new ItemInWorldManager(this.mcServer.worldServerForDimension(0));
      }

      return new EntityPlayerMP(this.mcServer, this.mcServer.worldServerForDimension(0), profile, (ItemInWorldManager)var6);
   }

   public EntityPlayerMP recreatePlayerEntity(EntityPlayerMP player, int dimension, boolean conqueredEnd) {
      player.getServerForPlayer().getEntityTracker().removePlayerFromTrackers(player);
      player.getServerForPlayer().getEntityTracker().untrackEntity(player);
      player.getServerForPlayer().getPlayerManager().removePlayer(player);
      this.playerEntityList.remove(player);
      this.mcServer.worldServerForDimension(player.dimension).removePlayerEntityDangerously(player);
      ChunkCoordinates var4 = player.getBedLocation();
      boolean var5 = player.isSpawnForced();
      player.dimension = dimension;
      Object var6;
      if (this.mcServer.isDemo()) {
         var6 = new DemoWorldManager(this.mcServer.worldServerForDimension(player.dimension));
      } else {
         var6 = new ItemInWorldManager(this.mcServer.worldServerForDimension(player.dimension));
      }

      EntityPlayerMP var7 = new EntityPlayerMP(
         this.mcServer, this.mcServer.worldServerForDimension(player.dimension), player.getGameProfile(), (ItemInWorldManager)var6
      );
      var7.playerNetServerHandler = player.playerNetServerHandler;
      var7.clonePlayer(player, conqueredEnd);
      var7.setEntityId(player.getEntityId());
      WorldServer var8 = this.mcServer.worldServerForDimension(player.dimension);
      this.func_72381_a(var7, player, var8);
      if (var4 != null) {
         ChunkCoordinates var9 = EntityPlayer.verifyRespawnCoordinates(this.mcServer.worldServerForDimension(player.dimension), var4, var5);
         if (var9 != null) {
            var7.setLocationAndAngles(
               (double)((float)var9.posX + 3.0F * 0.16666667F),
               (double)((float)var9.posY + 0.25F * 0.4F),
               (double)((float)var9.posZ + 0.125F * 4.0F),
               0.0F,
               0.0F
            );
            var7.setSpawnChunk(var4, var5);
         } else {
            var7.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(0, 0.0F));
         }
      }

      var8.theChunkProviderServer.loadChunk((int)var7.posX >> 4, (int)var7.posZ >> 4);

      while (!var8.getCollidingBoundingBoxes(var7, var7.boundingBox).isEmpty()) {
         var7.setPosition(var7.posX, var7.posY + 1.0, var7.posZ);
      }

      var7.playerNetServerHandler
         .sendPacket(
            new S07PacketRespawn(
               var7.dimension, var7.worldObj.difficultySetting, var7.worldObj.getWorldInfo().getTerrainType(), var7.theItemInWorldManager.getGameType()
            )
         );
      ChunkCoordinates var10 = var8.getSpawnPoint();
      var7.playerNetServerHandler.setPlayerLocation(var7.posX, var7.posY, var7.posZ, var7.rotationYaw, var7.rotationPitch);
      var7.playerNetServerHandler.sendPacket(new S05PacketSpawnPosition(var10.posX, var10.posY, var10.posZ));
      var7.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(var7.experience, var7.experienceTotal, var7.experienceLevel));
      this.updateTimeAndWeatherForPlayer(var7, var8);
      var8.getPlayerManager().addPlayer(var7);
      var8.spawnEntityInWorld(var7);
      this.playerEntityList.add(var7);
      var7.addSelfToInternalCraftingInventory();
      var7.setHealth(var7.getHealth());
      return var7;
   }

   public void transferPlayerToDimension(EntityPlayerMP player, int dimension) {
      int var3 = player.dimension;
      WorldServer var4 = this.mcServer.worldServerForDimension(player.dimension);
      player.dimension = dimension;
      WorldServer var5 = this.mcServer.worldServerForDimension(player.dimension);
      player.playerNetServerHandler
         .sendPacket(
            new S07PacketRespawn(
               player.dimension, player.worldObj.difficultySetting, player.worldObj.getWorldInfo().getTerrainType(), player.theItemInWorldManager.getGameType()
            )
         );
      var4.removePlayerEntityDangerously(player);
      player.isDead = false;
      this.transferEntityToWorld(player, var3, var4, var5);
      this.func_72375_a(player, var4);
      player.playerNetServerHandler.setPlayerLocation(player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch);
      player.theItemInWorldManager.setWorld(var5);
      this.updateTimeAndWeatherForPlayer(player, var5);
      this.syncPlayerInventory(player);

      for (PotionEffect var7 : player.getActivePotionEffects()) {
         player.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(player.getEntityId(), var7));
      }
   }

   public void transferEntityToWorld(Entity entityIn, int par2, WorldServer par3, WorldServer par4) {
      double var5 = entityIn.posX;
      double var7 = entityIn.posZ;
      double var9 = (double)8;
      double var11 = entityIn.posX;
      double var13 = entityIn.posY;
      double var15 = entityIn.posZ;
      float var17 = entityIn.rotationYaw;
      par3.theProfiler.startSection("moving");
      if (entityIn.dimension == -1) {
         var5 /= var9;
         var7 /= var9;
         entityIn.setLocationAndAngles(var5, entityIn.posY, var7, entityIn.rotationYaw, entityIn.rotationPitch);
         if (entityIn.isEntityAlive()) {
            par3.updateEntityWithOptionalForce(entityIn, false);
         }
      } else if (entityIn.dimension == 0) {
         var5 *= var9;
         var7 *= var9;
         entityIn.setLocationAndAngles(var5, entityIn.posY, var7, entityIn.rotationYaw, entityIn.rotationPitch);
         if (entityIn.isEntityAlive()) {
            par3.updateEntityWithOptionalForce(entityIn, false);
         }
      } else {
         ChunkCoordinates var18;
         if (par2 == 1) {
            var18 = par4.getSpawnPoint();
         } else {
            var18 = par4.getEntrancePortalLocation();
         }

         var5 = (double)var18.posX;
         entityIn.posY = (double)var18.posY;
         var7 = (double)var18.posZ;
         entityIn.setLocationAndAngles(var5, entityIn.posY, var7, (float)90, 0.0F);
         if (entityIn.isEntityAlive()) {
            par3.updateEntityWithOptionalForce(entityIn, false);
         }
      }

      par3.theProfiler.endSection();
      if (par2 != 1) {
         par3.theProfiler.startSection("placing");
         var5 = (double)MathHelper.clamp_int((int)var5, -29999872, 29999872);
         var7 = (double)MathHelper.clamp_int((int)var7, -29999872, 29999872);
         if (entityIn.isEntityAlive()) {
            entityIn.setLocationAndAngles(var5, entityIn.posY, var7, entityIn.rotationYaw, entityIn.rotationPitch);
            par4.getDefaultTeleporter().placeInPortal(entityIn, var11, var13, var15, var17);
            par4.spawnEntityInWorld(entityIn);
            par4.updateEntityWithOptionalForce(entityIn, false);
         }

         par3.theProfiler.endSection();
      }

      entityIn.setWorld(par4);
   }

   public void onTick() {
      if (++this.playerPingIndex > 600) {
         this.playerPingIndex = 0;
      }

      if (this.playerPingIndex < this.playerEntityList.size()) {
         EntityPlayerMP var1 = (EntityPlayerMP)this.playerEntityList.get(this.playerPingIndex);
         this.sendPacketToAllPlayers(new S38PacketPlayerListItem(var1.getCommandSenderName(), true, var1.ping));
      }
   }

   public void sendPacketToAllPlayers(Packet packetIn) {
      for (int var2 = 0; var2 < this.playerEntityList.size(); var2++) {
         ((EntityPlayerMP)this.playerEntityList.get(var2)).playerNetServerHandler.sendPacket(packetIn);
      }
   }

   public void sendPacketToAllPlayersInDimension(Packet packetIn, int dimension) {
      for (int var3 = 0; var3 < this.playerEntityList.size(); var3++) {
         EntityPlayerMP var4 = (EntityPlayerMP)this.playerEntityList.get(var3);
         if (var4.dimension == dimension) {
            var4.playerNetServerHandler.sendPacket(packetIn);
         }
      }
   }

   public String getPlayerNamesString(boolean includeUuid) {
      String var2 = "";
      ArrayList var3 = Lists.newArrayList(this.playerEntityList);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         if (var4 > 0) {
            var2 = var2 + ", ";
         }

         var2 = var2 + ((EntityPlayerMP)var3.get(var4)).getCommandSenderName();
         if (includeUuid) {
            var2 = var2 + " (" + ((EntityPlayerMP)var3.get(var4)).getUniqueID().toString() + ")";
         }
      }

      return var2;
   }

   public String[] getAllUsernames() {
      String[] var1 = new String[this.playerEntityList.size()];

      for (int var2 = 0; var2 < this.playerEntityList.size(); var2++) {
         var1[var2] = ((EntityPlayerMP)this.playerEntityList.get(var2)).getCommandSenderName();
      }

      return var1;
   }

   public GameProfile[] getAllProfiles() {
      GameProfile[] var1 = new GameProfile[this.playerEntityList.size()];

      for (int var2 = 0; var2 < this.playerEntityList.size(); var2++) {
         var1[var2] = ((EntityPlayerMP)this.playerEntityList.get(var2)).getGameProfile();
      }

      return var1;
   }

   public UserListBans getBannedPlayers() {
      return this.bannedPlayers;
   }

   public BanList getBannedIPs() {
      return this.bannedIPs;
   }

   public void addOp(GameProfile profile) {
      this.ops.addEntry(new UserListOpsEntry(profile, this.mcServer.getOpPermissionLevel()));
   }

   public void removeOp(GameProfile profile) {
      this.ops.removeEntry(profile);
   }

   public boolean canJoin(GameProfile profile) {
      return !this.whiteListEnforced || this.ops.hasEntry(profile) || this.whiteListedPlayers.hasEntry(profile);
   }

   public boolean canSendCommands(GameProfile profile) {
      return this.ops.hasEntry(profile)
         || this.mcServer.isSinglePlayer()
            && this.mcServer.worldServers[0].getWorldInfo().areCommandsAllowed()
            && this.mcServer.getServerOwner().equalsIgnoreCase(profile.getName())
         || this.commandsAllowedForAll;
   }

   public EntityPlayerMP getPlayerByUsername(String username) {
      for (EntityPlayerMP var3 : (Iterable<EntityPlayerMP>)(Iterable)this.playerEntityList) {
         if (var3.getCommandSenderName().equalsIgnoreCase(username)) {
            return var3;
         }
      }

      return null;
   }

   public List findPlayers(
      ChunkCoordinates coordinates,
      int minRadius,
      int maxRadius,
      int maxAmount,
      int gameMode,
      int minXp,
      int maxXp,
      Map scoreboardData,
      String username,
      String teamName,
      World worldIn
   ) {
      if (this.playerEntityList.isEmpty()) {
         return Collections.emptyList();
      } else {
         Object var12 = new ArrayList();
         boolean var13 = maxAmount < 0;
         boolean var14 = username != null && username.startsWith("!");
         boolean var15 = teamName != null && teamName.startsWith("!");
         int var16 = minRadius * minRadius;
         int var17 = maxRadius * maxRadius;
         maxAmount = MathHelper.abs_int(maxAmount);
         if (var14) {
            username = username.substring(1);
         }

         if (var15) {
            teamName = teamName.substring(1);
         }

         for (int var18 = 0; var18 < this.playerEntityList.size(); var18++) {
            EntityPlayerMP var19 = (EntityPlayerMP)this.playerEntityList.get(var18);
            if ((worldIn == null || var19.worldObj == worldIn) && (username == null || var14 != username.equalsIgnoreCase(var19.getCommandSenderName()))) {
               if (teamName != null) {
                  Team var20 = var19.getTeam();
                  String var21 = var20 == null ? "" : var20.getRegisteredName();
                  if (var15 == teamName.equalsIgnoreCase(var21)) {
                     continue;
                  }
               }

               if (coordinates != null && (minRadius > 0 || maxRadius > 0)) {
                  float var23 = coordinates.getDistanceSquaredToChunkCoordinates(var19.getCommandSenderPosition());
                  if (minRadius > 0 && var23 < (float)var16 || maxRadius > 0 && var23 > (float)var17) {
                     continue;
                  }
               }

               if (this.matchesScoreboardCriteria(var19, scoreboardData)
                  && (gameMode == WorldSettings.GameType.NOT_SET.getID() || gameMode == var19.theItemInWorldManager.getGameType().getID())
                  && (minXp <= 0 || var19.experienceLevel >= minXp)
                  && var19.experienceLevel <= maxXp) {
                  ((List)var12).add(var19);
               }
            }
         }

         if (coordinates != null) {
            Collections.sort((List)var12, new PlayerPositionComparator(coordinates));
         }

         if (var13) {
            Collections.reverse((List<?>)var12);
         }

         if (maxAmount > 0) {
            var12 = ((List)var12).subList(0, Math.min(maxAmount, ((List)var12).size()));
         }

         return (List)var12;
      }
   }

   private boolean matchesScoreboardCriteria(EntityPlayer player, Map scoreboardCriteria) {
      if (scoreboardCriteria != null && scoreboardCriteria.size() != 0) {
         for (Entry var4 : (Iterable<Entry>)(Iterable)scoreboardCriteria.entrySet()) {
            String var7 = (String)var4.getKey();
            boolean var5 = false;
            if (var7.endsWith("_min") && var7.length() > 4) {
               var5 = true;
               var7 = var7.substring(0, var7.length() - 4);
            }

            Scoreboard var8 = player.getWorldScoreboard();
            ScoreObjective var9 = var8.getObjective(var7);
            if (var9 == null) {
               return false;
            }

            Score var10 = player.getWorldScoreboard().getValueFromObjective(player.getCommandSenderName(), var9);
            int var6 = var10.getScorePoints();
            if (var6 < (Integer)var4.getValue() && var5) {
               return false;
            }

            if (var6 > (Integer)var4.getValue() && !var5) {
               return false;
            }
         }

         return true;
      } else {
         return true;
      }
   }

   public void sendToAllNear(double x, double y, double z, double radius, int dimension, Packet packetIn) {
      this.sendToAllNearExcept((EntityPlayer)null, x, y, z, radius, dimension, packetIn);
   }

   public void sendToAllNearExcept(EntityPlayer par1, double x, double y, double z, double radius, int dimension, Packet par7) {
      for (int var12 = 0; var12 < this.playerEntityList.size(); var12++) {
         EntityPlayerMP var13 = (EntityPlayerMP)this.playerEntityList.get(var12);
         if (var13 != par1 && var13.dimension == dimension) {
            double var14 = x - var13.posX;
            double var16 = y - var13.posY;
            double var18 = z - var13.posZ;
            if (var14 * var14 + var16 * var16 + var18 * var18 < radius * radius) {
               var13.playerNetServerHandler.sendPacket(par7);
            }
         }
      }
   }

   public void saveAllPlayerData() {
      for (int var1 = 0; var1 < this.playerEntityList.size(); var1++) {
         this.writePlayerData((EntityPlayerMP)this.playerEntityList.get(var1));
      }
   }

   public void addWhitelistedPlayer(GameProfile profile) {
      this.whiteListedPlayers.addEntry(new UserListWhitelistEntry(profile));
   }

   public void removePlayerFromWhitelist(GameProfile profile) {
      this.whiteListedPlayers.removeEntry(profile);
   }

   public UserListWhitelist getWhitelistedPlayers() {
      return this.whiteListedPlayers;
   }

   public String[] getWhitelistedPlayerNames() {
      return this.whiteListedPlayers.getKeys();
   }

   public UserListOps getOppedPlayers() {
      return this.ops;
   }

   public String[] getOppedPlayerNames() {
      return this.ops.getKeys();
   }

   public void loadWhiteList() {
   }

   public void updateTimeAndWeatherForPlayer(EntityPlayerMP player, WorldServer worldIn) {
      player.playerNetServerHandler
         .sendPacket(
            new S03PacketTimeUpdate(worldIn.getTotalWorldTime(), worldIn.getWorldTime(), worldIn.getGameRules().getGameRuleBooleanValue("doDaylightCycle"))
         );
      if (worldIn.isRaining()) {
         player.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(1, 0.0F));
         player.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(7, worldIn.getRainStrength(1.0F)));
         player.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(8, worldIn.getWeightedThunderStrength(1.0F)));
      }
   }

   public void syncPlayerInventory(EntityPlayerMP player) {
      player.sendContainerToPlayer(player.inventoryContainer);
      player.setPlayerHealthUpdated();
      player.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(player.inventory.currentItem));
   }

   public int getCurrentPlayerCount() {
      return this.playerEntityList.size();
   }

   public int getMaxPlayers() {
      return this.maxPlayers;
   }

   public String[] getAvailablePlayerDat() {
      return this.mcServer.worldServers[0].getSaveHandler().getPlayerNBTManager().getAvailablePlayerDat();
   }

   public void setWhiteListEnabled(boolean whitelistEnabled) {
      this.whiteListEnforced = whitelistEnabled;
   }

   public List getPlayersMatchingAddress(String address) {
      ArrayList var2 = new ArrayList();

      for (EntityPlayerMP var4 : (Iterable<EntityPlayerMP>)(Iterable)this.playerEntityList) {
         if (var4.getPlayerIP().equals(address)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public int getViewDistance() {
      return this.viewDistance;
   }

   public MinecraftServer getServerInstance() {
      return this.mcServer;
   }

   public NBTTagCompound getHostPlayerData() {
      return null;
   }

   public void func_152604_a(WorldSettings.GameType par1) {
      this.gameType = par1;
   }

   private void func_72381_a(EntityPlayerMP par1, EntityPlayerMP par2, World par3) {
      if (par2 != null) {
         par1.theItemInWorldManager.setGameType(par2.theItemInWorldManager.getGameType());
      } else if (this.gameType != null) {
         par1.theItemInWorldManager.setGameType(this.gameType);
      }

      par1.theItemInWorldManager.initializeGameType(par3.getWorldInfo().getGameType());
   }

   public void setCommandsAllowedForAll(boolean par1) {
      this.commandsAllowedForAll = par1;
   }

   public void removeAllPlayers() {
      for (int var1 = 0; var1 < this.playerEntityList.size(); var1++) {
         ((EntityPlayerMP)this.playerEntityList.get(var1)).playerNetServerHandler.kickPlayerFromServer("Server closed");
      }
   }

   public void sendChatMsgImpl(IChatComponent component, boolean isChat) {
      this.mcServer.addChatMessage(component);
      this.sendPacketToAllPlayers(new S02PacketChat(component, isChat));
   }

   public void sendChatMsg(IChatComponent component) {
      this.sendChatMsgImpl(component, true);
   }

   public StatisticsFile getPlayerStatsFile(EntityPlayer player) {
      UUID var2 = player.getUniqueID();
      StatisticsFile var3 = var2 == null ? null : (StatisticsFile)this.playerStatFiles.get(var2);
      if (var3 == null) {
         File var4 = new File(this.mcServer.worldServerForDimension(0).getSaveHandler().getWorldDirectory(), "stats");
         File var5 = new File(var4, var2.toString() + ".json");
         if (!var5.exists()) {
            File var6 = new File(var4, player.getCommandSenderName() + ".json");
            if (var6.exists() && var6.isFile()) {
               var6.renameTo(var5);
            }
         }

         var3 = new StatisticsFile(this.mcServer, var5);
         var3.func_150882_a();
         this.playerStatFiles.put(var2, var3);
      }

      return var3;
   }

   public void setViewDistance(int distance) {
      this.viewDistance = distance;
      if (this.mcServer.worldServers != null) {
         for (WorldServer var5 : this.mcServer.worldServers) {
            if (var5 != null) {
               var5.getPlayerManager().func_152622_a(distance);
            }
         }
      }
   }
}
