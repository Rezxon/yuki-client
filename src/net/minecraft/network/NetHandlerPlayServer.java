package net.minecraft.network;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import io.netty.buffer.Unpooled;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.material.Material;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemWritableBook;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerPlayServer implements INetHandlerPlayServer {
   private static final Logger logger = LogManager.getLogger();
   public final NetworkManager netManager;
   private final MinecraftServer serverController;
   public EntityPlayerMP playerEntity;
   private int networkTickCount;
   private int floatingTickCount;
   private boolean field_147366_g;
   private int field_147378_h;
   private long lastPingTime;
   private static Random field_147376_j = new Random();
   private long lastSentPingPacket;
   private int chatSpamThresholdCount;
   private int itemDropThreshold;
   private IntHashMap field_147372_n = new IntHashMap();
   private double lastPosX;
   private double lastPosY;
   private double lastPosZ;
   private boolean hasMoved = true;

   public NetHandlerPlayServer(MinecraftServer par1, NetworkManager par2, EntityPlayerMP par3) {
      this.serverController = par1;
      this.netManager = par2;
      par2.setNetHandler(this);
      this.playerEntity = par3;
      par3.playerNetServerHandler = this;
   }

   @Override
   public void onNetworkTick() {
      this.field_147366_g = false;
      this.networkTickCount++;
      this.serverController.theProfiler.startSection("keepAlive");
      if ((long)this.networkTickCount - this.lastSentPingPacket > 40L) {
         this.lastSentPingPacket = (long)this.networkTickCount;
         this.lastPingTime = this.currentTimeMillis();
         this.field_147378_h = (int)this.lastPingTime;
         this.sendPacket(new S00PacketKeepAlive(this.field_147378_h));
      }

      if (this.chatSpamThresholdCount > 0) {
         this.chatSpamThresholdCount--;
      }

      if (this.itemDropThreshold > 0) {
         this.itemDropThreshold--;
      }

      if (this.playerEntity.getLastActiveTime() > 0L
         && this.serverController.getMaxPlayerIdleMinutes() > 0
         && MinecraftServer.getCurrentTimeMillis() - this.playerEntity.getLastActiveTime()
            > (long)(this.serverController.getMaxPlayerIdleMinutes() * 1000 * 60)) {
         this.kickPlayerFromServer("You have been idle for too long!");
      }
   }

   public NetworkManager getNetworkManager() {
      return this.netManager;
   }

   public void kickPlayerFromServer(String reason) {
      final ChatComponentText var2 = new ChatComponentText(reason);
      this.netManager.scheduleOutboundPacket(new S40PacketDisconnect(var2), new GenericFutureListener() {
         @Override
         public void operationComplete(Future p_operationComplete_1_) {
            NetHandlerPlayServer.this.netManager.closeChannel(var2);
         }
      });
      this.netManager.disableAutoRead();
   }

   @Override
   public void processInput(C0CPacketInput packetIn) {
      this.playerEntity.setEntityActionState(packetIn.getStrafeSpeed(), packetIn.getForwardSpeed(), packetIn.isJumping(), packetIn.isSneaking());
   }

   @Override
   public void processPlayer(C03PacketPlayer packetIn) {
      WorldServer var2 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      this.field_147366_g = true;
      if (!this.playerEntity.playerConqueredTheEnd) {
         if (!this.hasMoved) {
            double var3 = packetIn.getPositionY() - this.lastPosY;
            if (packetIn.getPositionX() == this.lastPosX && var3 * var3 < 0.009176470382320844 * 1.0897436F && packetIn.getPositionZ() == this.lastPosZ) {
               this.hasMoved = true;
            }
         }

         if (this.hasMoved) {
            if (this.playerEntity.ridingEntity != null) {
               float var38 = this.playerEntity.rotationYaw;
               float var39 = this.playerEntity.rotationPitch;
               this.playerEntity.ridingEntity.updateRiderPosition();
               double var35 = this.playerEntity.posX;
               double var36 = this.playerEntity.posY;
               double var37 = this.playerEntity.posZ;
               if (packetIn.getRotating()) {
                  var38 = packetIn.getYaw();
                  var39 = packetIn.getPitch();
               }

               this.playerEntity.onGround = packetIn.func_149465_i();
               this.playerEntity.onUpdateEntity();
               this.playerEntity.yOffset2 = 0.0F;
               this.playerEntity.setPositionAndRotation(var35, var36, var37, var38, var39);
               if (this.playerEntity.ridingEntity != null) {
                  this.playerEntity.ridingEntity.updateRiderPosition();
               }

               this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
               if (this.hasMoved) {
                  this.lastPosX = this.playerEntity.posX;
                  this.lastPosY = this.playerEntity.posY;
                  this.lastPosZ = this.playerEntity.posZ;
               }

               var2.updateEntity(this.playerEntity);
               return;
            }

            if (this.playerEntity.isPlayerSleeping()) {
               this.playerEntity.onUpdateEntity();
               this.playerEntity
                  .setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
               var2.updateEntity(this.playerEntity);
               return;
            }

            double var34 = this.playerEntity.posY;
            this.lastPosX = this.playerEntity.posX;
            this.lastPosY = this.playerEntity.posY;
            this.lastPosZ = this.playerEntity.posZ;
            double var5 = this.playerEntity.posX;
            double var7 = this.playerEntity.posY;
            double var9 = this.playerEntity.posZ;
            float var11 = this.playerEntity.rotationYaw;
            float var12 = this.playerEntity.rotationPitch;
            if (packetIn.func_149466_j() && packetIn.getPositionY() == (double)-999 && packetIn.getStance() == (double)-999) {
               packetIn.func_149469_a(false);
            }

            if (packetIn.func_149466_j()) {
               var5 = packetIn.getPositionX();
               var7 = packetIn.getPositionY();
               var9 = packetIn.getPositionZ();
               double var13 = packetIn.getStance() - packetIn.getPositionY();
               if (!this.playerEntity.isPlayerSleeping() && (var13 > 3.9583333F * 0.41684211363224455 || var13 < 0.049180328637737976 * 2.0333333F)) {
                  this.kickPlayerFromServer("Illegal stance");
                  logger.warn(this.playerEntity.getCommandSenderName() + " had an illegal stance: " + var13);
                  return;
               }

               if (Math.abs(packetIn.getPositionX()) > (double)32000000 || Math.abs(packetIn.getPositionZ()) > (double)32000000) {
                  this.kickPlayerFromServer("Illegal position");
                  return;
               }
            }

            if (packetIn.getRotating()) {
               var11 = packetIn.getYaw();
               var12 = packetIn.getPitch();
            }

            this.playerEntity.onUpdateEntity();
            this.playerEntity.yOffset2 = 0.0F;
            this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, var11, var12);
            if (!this.hasMoved) {
               return;
            }

            double var40 = var5 - this.playerEntity.posX;
            double var15 = var7 - this.playerEntity.posY;
            double var17 = var9 - this.playerEntity.posZ;
            double var19 = Math.min(Math.abs(var40), Math.abs(this.playerEntity.motionX));
            double var21 = Math.min(Math.abs(var15), Math.abs(this.playerEntity.motionY));
            double var23 = Math.min(Math.abs(var17), Math.abs(this.playerEntity.motionZ));
            double var25 = var19 * var19 + var21 * var21 + var23 * var23;
            if (var25 > (double)100
               && (!this.serverController.isSinglePlayer() || !this.serverController.getServerOwner().equals(this.playerEntity.getCommandSenderName()))) {
               logger.warn(
                  this.playerEntity.getCommandSenderName()
                     + " moved too quickly! "
                     + var40
                     + ","
                     + var15
                     + ","
                     + var17
                     + " ("
                     + var19
                     + ", "
                     + var21
                     + ", "
                     + var23
                     + ")"
               );
               this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
               return;
            }

            float var27 = 0.26041666F * 0.24000001F;
            boolean var28 = var2.getCollidingBoundingBoxes(
                  this.playerEntity, this.playerEntity.boundingBox.copy().contract((double)var27, (double)var27, (double)var27)
               )
               .isEmpty();
            if (this.playerEntity.onGround && !packetIn.func_149465_i() && var15 > 0.0) {
               this.playerEntity.k_();
            }

            this.playerEntity.moveEntity(var40, var15, var17);
            this.playerEntity.onGround = packetIn.func_149465_i();
            this.playerEntity.addMovementStat(var40, var15, var17);
            var40 = var5 - this.playerEntity.posX;
            var15 = var7 - this.playerEntity.posY;
            if (var15 > 2.0714285F * -0.24137931431374574 || var15 < 5.687499856983781 * 0.08791209F) {
               var15 = 0.0;
            }

            var17 = var9 - this.playerEntity.posZ;
            var25 = var40 * var40 + var15 * var15 + var17 * var17;
            boolean var31 = false;
            if (var25 > 0.21562500706873858 * 0.28985506F && !this.playerEntity.isPlayerSleeping() && !this.playerEntity.theItemInWorldManager.isCreative()) {
               var31 = true;
               logger.warn(this.playerEntity.getCommandSenderName() + " moved wrongly!");
            }

            this.playerEntity.setPositionAndRotation(var5, var7, var9, var11, var12);
            boolean var32 = var2.getCollidingBoundingBoxes(
                  this.playerEntity, this.playerEntity.boundingBox.copy().contract((double)var27, (double)var27, (double)var27)
               )
               .isEmpty();
            if (var28 && (var31 || !var32) && !this.playerEntity.isPlayerSleeping()) {
               this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, var11, var12);
               return;
            }

            AxisAlignedBB var33 = this.playerEntity
               .boundingBox
               .copy()
               .expand((double)var27, (double)var27, (double)var27)
               .addCoord(0.0, -4.743749911640773 * 0.11594203F, 0.0);
            if (this.serverController.isFlightAllowed() || this.playerEntity.theItemInWorldManager.isCreative() || var2.checkBlockCollision(var33)) {
               this.floatingTickCount = 0;
            } else if (var15 >= -0.008522727088002138 * 3.6666667F) {
               this.floatingTickCount++;
               if (this.floatingTickCount > 80) {
                  logger.warn(this.playerEntity.getCommandSenderName() + " was kicked for floating too long!");
                  this.kickPlayerFromServer("Flying is not enabled on this server");
                  return;
               }
            }

            this.playerEntity.onGround = packetIn.func_149465_i();
            this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
            this.playerEntity.handleFalling(this.playerEntity.posY - var34, packetIn.func_149465_i());
         } else if (this.networkTickCount % 20 == 0) {
            this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
         }
      }
   }

   public void setPlayerLocation(double x, double y, double z, float yaw, float pitch) {
      this.hasMoved = false;
      this.lastPosX = x;
      this.lastPosY = y;
      this.lastPosZ = z;
      this.playerEntity.setPositionAndRotation(x, y, z, yaw, pitch);
      this.playerEntity.playerNetServerHandler.sendPacket(new S08PacketPlayerPosLook(x, y + 1.2478377892459043 * 1.2982457F, z, yaw, pitch, false));
   }

   @Override
   public void processPlayerDigging(C07PacketPlayerDigging packetIn) {
      WorldServer var2 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      this.playerEntity.markPlayerActive();
      if (packetIn.getDiggedBlockStatus() == 4) {
         this.playerEntity.dropOneItem(false);
      } else if (packetIn.getDiggedBlockStatus() == 3) {
         this.playerEntity.dropOneItem(true);
      } else if (packetIn.getDiggedBlockStatus() == 5) {
         this.playerEntity.stopUsingItem();
      } else {
         boolean var3 = false;
         if (packetIn.getDiggedBlockStatus() == 0) {
            var3 = true;
         }

         if (packetIn.getDiggedBlockStatus() == 1) {
            var3 = true;
         }

         if (packetIn.getDiggedBlockStatus() == 2) {
            var3 = true;
         }

         int var4 = packetIn.getDiggedBlockX();
         int var5 = packetIn.getDiggedBlockY();
         int var6 = packetIn.getDiggedBlockZ();
         if (var3) {
            double var7 = this.playerEntity.posX - ((double)var4 + 0.23015872667465925 * 2.1724138F);
            double var9 = this.playerEntity.posY - ((double)var5 + 0.40243902205002585 * 1.2424242F) + 4.5 * 0.3333333333333333;
            double var11 = this.playerEntity.posZ - ((double)var6 + 0.9749999447912009 * 0.51282054F);
            double var13 = var7 * var7 + var9 * var9 + var11 * var11;
            if (var13 > (double)36) {
               return;
            }

            if (var5 >= this.serverController.getBuildLimit()) {
               return;
            }
         }

         if (packetIn.getDiggedBlockStatus() == 0) {
            if (!this.serverController.isBlockProtected(var2, var4, var5, var6, this.playerEntity)) {
               this.playerEntity.theItemInWorldManager.onBlockClicked(var4, var5, var6, packetIn.getDiggingBlockFace());
            } else {
               this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var4, var5, var6, var2));
            }
         } else if (packetIn.getDiggedBlockStatus() == 2) {
            this.playerEntity.theItemInWorldManager.blockRemoving(var4, var5, var6);
            if (var2.a_(var4, var5, var6).getMaterial() != Material.air) {
               this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var4, var5, var6, var2));
            }
         } else if (packetIn.getDiggedBlockStatus() == 1) {
            this.playerEntity.theItemInWorldManager.cancelDestroyingBlock(var4, var5, var6);
            if (var2.a_(var4, var5, var6).getMaterial() != Material.air) {
               this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var4, var5, var6, var2));
            }
         }
      }
   }

   @Override
   public void processPlayerBlockPlacement(C08PacketPlayerBlockPlacement packetIn) {
      WorldServer var2 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      ItemStack var3 = this.playerEntity.inventory.getCurrentItem();
      boolean var4 = false;
      int var5 = packetIn.getPlacedBlockX();
      int var6 = packetIn.getPlacedBlockY();
      int var7 = packetIn.getPlacedBlockZ();
      int var8 = packetIn.getPlacedBlockDirection();
      this.playerEntity.markPlayerActive();
      if (packetIn.getPlacedBlockDirection() == 255) {
         if (var3 == null) {
            return;
         }

         this.playerEntity.theItemInWorldManager.tryUseItem(this.playerEntity, var2, var3);
      } else if (packetIn.getPlacedBlockY() < this.serverController.getBuildLimit() - 1
         || packetIn.getPlacedBlockDirection() != 1 && packetIn.getPlacedBlockY() < this.serverController.getBuildLimit()) {
         if (this.hasMoved
            && this.playerEntity
                  .getDistanceSq(
                     (double)var5 + 0.516129F * 0.9687500288710007, (double)var6 + 0.4368420959443599 * 1.1445783F, (double)var7 + 0.26315789803903855 * 1.9F
                  )
               < (double)64
            && !this.serverController.isBlockProtected(var2, var5, var6, var7, this.playerEntity)) {
            this.playerEntity
               .theItemInWorldManager
               .activateBlockOrUseItem(
                  this.playerEntity,
                  var2,
                  var3,
                  var5,
                  var6,
                  var7,
                  var8,
                  packetIn.getPlacedBlockOffsetX(),
                  packetIn.getPlacedBlockOffsetY(),
                  packetIn.getPlacedBlockOffsetZ()
               );
         }

         var4 = true;
      } else {
         ChatComponentTranslation var9 = new ChatComponentTranslation("build.tooHigh", this.serverController.getBuildLimit());
         var9.getChatStyle().setColor(EnumChatFormatting.RED);
         this.playerEntity.playerNetServerHandler.sendPacket(new S02PacketChat(var9));
         var4 = true;
      }

      if (var4) {
         this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var5, var6, var7, var2));
         if (var8 == 0) {
            var6--;
         }

         if (var8 == 1) {
            var6++;
         }

         if (var8 == 2) {
            var7--;
         }

         if (var8 == 3) {
            var7++;
         }

         if (var8 == 4) {
            var5--;
         }

         if (var8 == 5) {
            var5++;
         }

         this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(var5, var6, var7, var2));
      }

      var3 = this.playerEntity.inventory.getCurrentItem();
      if (var3 != null && var3.stackSize == 0) {
         this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = null;
         var3 = null;
      }

      if (var3 == null || var3.getMaxItemUseDuration() == 0) {
         this.playerEntity.isChangingQuantityOnly = true;
         this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = ItemStack.copyItemStack(
            this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem]
         );
         Slot var11 = this.playerEntity.openContainer.getSlotFromInventory(this.playerEntity.inventory, this.playerEntity.inventory.currentItem);
         this.playerEntity.openContainer.detectAndSendChanges();
         this.playerEntity.isChangingQuantityOnly = false;
         if (!ItemStack.areItemStacksEqual(this.playerEntity.inventory.getCurrentItem(), packetIn.getStack())) {
            this.sendPacket(new S2FPacketSetSlot(this.playerEntity.openContainer.windowId, var11.slotNumber, this.playerEntity.inventory.getCurrentItem()));
         }
      }
   }

   @Override
   public void onDisconnect(IChatComponent reason) {
      logger.info(this.playerEntity.getCommandSenderName() + " lost connection: " + reason);
      this.serverController.refreshStatusNextTick();
      ChatComponentTranslation var2 = new ChatComponentTranslation("multiplayer.player.left", this.playerEntity.getFormattedCommandSenderName());
      var2.getChatStyle().setColor(EnumChatFormatting.YELLOW);
      this.serverController.getConfigurationManager().sendChatMsg(var2);
      this.playerEntity.mountEntityAndWakeUp();
      this.serverController.getConfigurationManager().playerLoggedOut(this.playerEntity);
      if (this.serverController.isSinglePlayer() && this.playerEntity.getCommandSenderName().equals(this.serverController.getServerOwner())) {
         logger.info("Stopping singleplayer server as player logged out");
         this.serverController.initiateShutdown();
      }
   }

   public void sendPacket(final Packet packetIn) {
      if (packetIn instanceof S02PacketChat) {
         S02PacketChat var2 = (S02PacketChat)packetIn;
         EntityPlayer.EnumChatVisibility var3 = this.playerEntity.func_147096_v();
         if (var3 == EntityPlayer.EnumChatVisibility.HIDDEN) {
            return;
         }
      }

      try {
         this.netManager.scheduleOutboundPacket(packetIn);
      } catch (Throwable var5) {
         CrashReport var6 = CrashReport.makeCrashReport(var5, "Sending packet");
         CrashReportCategory var4 = var6.makeCategory("Packet being sent");
         var4.addCrashSectionCallable("Packet class", new Callable() {
            public String call() {
               return packetIn.getClass().getCanonicalName();
            }
         });
         throw new ReportedException(var6);
      }
   }

   @Override
   public void processHeldItemChange(C09PacketHeldItemChange packetIn) {
      if (packetIn.getSlotId() >= 0 && packetIn.getSlotId() < InventoryPlayer.getHotbarSize()) {
         this.playerEntity.inventory.currentItem = packetIn.getSlotId();
         this.playerEntity.markPlayerActive();
      } else {
         logger.warn(this.playerEntity.getCommandSenderName() + " tried to set an invalid carried item");
      }
   }

   @Override
   public void processChatMessage(C01PacketChatMessage packetIn) {
      if (this.playerEntity.func_147096_v() == EntityPlayer.EnumChatVisibility.HIDDEN) {
         ChatComponentTranslation var2 = new ChatComponentTranslation("chat.cannotSend");
         var2.getChatStyle().setColor(EnumChatFormatting.RED);
         this.sendPacket(new S02PacketChat(var2));
      } else {
         this.playerEntity.markPlayerActive();
         String var4 = packetIn.getMessage();
         var4 = StringUtils.normalizeSpace(var4);

         for (int var3 = 0; var3 < var4.length(); var3++) {
            if (!ChatAllowedCharacters.isAllowedCharacter(var4.charAt(var3))) {
               this.kickPlayerFromServer("Illegal characters in chat");
               return;
            }
         }

         if (var4.startsWith("/")) {
            this.handleSlashCommand(var4);
         } else {
            ChatComponentTranslation var6 = new ChatComponentTranslation("chat.type.text", this.playerEntity.getFormattedCommandSenderName(), var4);
            this.serverController.getConfigurationManager().sendChatMsgImpl(var6, false);
         }

         this.chatSpamThresholdCount += 20;
         if (this.chatSpamThresholdCount > 200 && !this.serverController.getConfigurationManager().canSendCommands(this.playerEntity.getGameProfile())) {
            this.kickPlayerFromServer("disconnect.spam");
         }
      }
   }

   private void handleSlashCommand(String command) {
      this.serverController.getCommandManager().executeCommand(this.playerEntity, command);
   }

   @Override
   public void processAnimation(C0APacketAnimation packetIn) {
      this.playerEntity.markPlayerActive();
      if (packetIn.getType() == 1) {
         this.playerEntity.swingItem();
      }
   }

   @Override
   public void processEntityAction(C0BPacketEntityAction packetIn) {
      this.playerEntity.markPlayerActive();
      if (packetIn.func_149513_d() == 1) {
         this.playerEntity.setSneaking(true);
      } else if (packetIn.func_149513_d() == 2) {
         this.playerEntity.setSneaking(false);
      } else if (packetIn.func_149513_d() == 4) {
         this.playerEntity.setSprinting(true);
      } else if (packetIn.func_149513_d() == 5) {
         this.playerEntity.setSprinting(false);
      } else if (packetIn.func_149513_d() == 3) {
         this.playerEntity.wakeUpPlayer(false, true, true);
         this.hasMoved = false;
      } else if (packetIn.func_149513_d() == 6) {
         if (this.playerEntity.ridingEntity != null && this.playerEntity.ridingEntity instanceof EntityHorse) {
            ((EntityHorse)this.playerEntity.ridingEntity).setJumpPower(packetIn.func_149512_e());
         }
      } else if (packetIn.func_149513_d() == 7 && this.playerEntity.ridingEntity != null && this.playerEntity.ridingEntity instanceof EntityHorse) {
         ((EntityHorse)this.playerEntity.ridingEntity).openGUI(this.playerEntity);
      }
   }

   @Override
   public void processUseEntity(C02PacketUseEntity packetIn) {
      WorldServer var2 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      Entity var3 = packetIn.getEntityFromWorld(var2);
      this.playerEntity.markPlayerActive();
      if (var3 != null) {
         boolean var4 = this.playerEntity.canEntityBeSeen(var3);
         double var5 = (double)36;
         if (!var4) {
            var5 = (double)9;
         }

         if (this.playerEntity.getDistanceSqToEntity(var3) < var5) {
            if (packetIn.getAction() == C02PacketUseEntity.Action.INTERACT) {
               this.playerEntity.interactWith(var3);
            } else if (packetIn.getAction() == C02PacketUseEntity.Action.ATTACK) {
               if (var3 instanceof EntityItem || var3 instanceof EntityXPOrb || var3 instanceof EntityArrow || var3 == this.playerEntity) {
                  this.kickPlayerFromServer("Attempting to attack an invalid entity");
                  this.serverController.logWarning("Player " + this.playerEntity.getCommandSenderName() + " tried to attack an invalid entity");
                  return;
               }

               this.playerEntity.attackTargetEntityWithCurrentItem(var3);
            }
         }
      }
   }

   @Override
   public void processClientStatus(C16PacketClientStatus packetIn) {
      this.playerEntity.markPlayerActive();
      C16PacketClientStatus.EnumState var2 = packetIn.getStatus();
      switch (NetHandlerPlayServer.SwitchEnumState.$SwitchMap$net$minecraft$network$play$client$C16PacketClientStatus$EnumState[var2.ordinal()]) {
         case 1:
            if (this.playerEntity.playerConqueredTheEnd) {
               this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, true);
            } else if (this.playerEntity.getServerForPlayer().getWorldInfo().isHardcoreModeEnabled()) {
               if (this.serverController.isSinglePlayer() && this.playerEntity.getCommandSenderName().equals(this.serverController.getServerOwner())) {
                  this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
                  this.serverController.deleteWorldAndStopServer();
               } else {
                  UserListBansEntry var3 = new UserListBansEntry(
                     this.playerEntity.getGameProfile(), (Date)null, "(You just lost the game)", (Date)null, "Death in Hardcore"
                  );
                  this.serverController.getConfigurationManager().getBannedPlayers().addEntry(var3);
                  this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
               }
            } else {
               if (this.playerEntity.getHealth() > 0.0F) {
                  return;
               }

               this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, false);
            }
            break;
         case 2:
            this.playerEntity.getStatFile().func_150876_a(this.playerEntity);
            break;
         case 3:
            this.playerEntity.triggerAchievement(AchievementList.openInventory);
      }
   }

   @Override
   public void processCloseWindow(C0DPacketCloseWindow packetIn) {
      this.playerEntity.closeContainer();
   }

   @Override
   public void processClickWindow(C0EPacketClickWindow packetIn) {
      this.playerEntity.markPlayerActive();
      if (this.playerEntity.openContainer.windowId == packetIn.getWindowId() && this.playerEntity.openContainer.getCanCraft(this.playerEntity)) {
         ItemStack var2 = this.playerEntity.openContainer.slotClick(packetIn.getSlotId(), packetIn.getUsedButton(), packetIn.getMode(), this.playerEntity);
         if (ItemStack.areItemStacksEqual(packetIn.getClickedItem(), var2)) {
            this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(packetIn.getWindowId(), packetIn.getActionNumber(), true));
            this.playerEntity.isChangingQuantityOnly = true;
            this.playerEntity.openContainer.detectAndSendChanges();
            this.playerEntity.updateHeldItem();
            this.playerEntity.isChangingQuantityOnly = false;
         } else {
            this.field_147372_n.addKey(this.playerEntity.openContainer.windowId, packetIn.getActionNumber());
            this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(packetIn.getWindowId(), packetIn.getActionNumber(), false));
            this.playerEntity.openContainer.setCanCraft(this.playerEntity, false);
            ArrayList var3 = new ArrayList();

            for (int var4 = 0; var4 < this.playerEntity.openContainer.inventorySlots.size(); var4++) {
               var3.add(((Slot)this.playerEntity.openContainer.inventorySlots.get(var4)).getStack());
            }

            this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, var3);
         }
      }
   }

   @Override
   public void processEnchantItem(C11PacketEnchantItem packetIn) {
      this.playerEntity.markPlayerActive();
      if (this.playerEntity.openContainer.windowId == packetIn.getId() && this.playerEntity.openContainer.getCanCraft(this.playerEntity)) {
         this.playerEntity.openContainer.enchantItem(this.playerEntity, packetIn.getButton());
         this.playerEntity.openContainer.detectAndSendChanges();
      }
   }

   @Override
   public void processCreativeInventoryAction(C10PacketCreativeInventoryAction packetIn) {
      if (this.playerEntity.theItemInWorldManager.isCreative()) {
         boolean var2 = packetIn.getSlotId() < 0;
         ItemStack var3 = packetIn.getStack();
         boolean var4 = packetIn.getSlotId() >= 1 && packetIn.getSlotId() < 36 + InventoryPlayer.getHotbarSize();
         boolean var5 = var3 == null || var3.getItem() != null;
         boolean var6 = var3 == null || var3.getMetadata() >= 0 && var3.stackSize <= 64 && var3.stackSize > 0;
         if (var4 && var5 && var6) {
            if (var3 == null) {
               this.playerEntity.inventoryContainer.putStackInSlot(packetIn.getSlotId(), (ItemStack)null);
            } else {
               this.playerEntity.inventoryContainer.putStackInSlot(packetIn.getSlotId(), var3);
            }

            this.playerEntity.inventoryContainer.setCanCraft(this.playerEntity, true);
         } else if (var2 && var5 && var6 && this.itemDropThreshold < 200) {
            this.itemDropThreshold += 20;
            EntityItem var7 = this.playerEntity.dropPlayerItemWithRandomChoice(var3, true);
            if (var7 != null) {
               var7.setAgeToCreativeDespawnTime();
            }
         }
      }
   }

   @Override
   public void processConfirmTransaction(C0FPacketConfirmTransaction packetIn) {
      Short var2 = (Short)this.field_147372_n.lookup(this.playerEntity.openContainer.windowId);
      if (var2 != null
         && packetIn.getUid() == var2
         && this.playerEntity.openContainer.windowId == packetIn.getId()
         && !this.playerEntity.openContainer.getCanCraft(this.playerEntity)) {
         this.playerEntity.openContainer.setCanCraft(this.playerEntity, true);
      }
   }

   @Override
   public void processUpdateSign(C12PacketUpdateSign packetIn) {
      this.playerEntity.markPlayerActive();
      WorldServer var2 = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      if (var2.blockExists(packetIn.getX(), packetIn.getY(), packetIn.getZ())) {
         TileEntity var3 = var2.getTileEntity(packetIn.getX(), packetIn.getY(), packetIn.getZ());
         if (var3 instanceof TileEntitySign) {
            TileEntitySign var4 = (TileEntitySign)var3;
            if (!var4.getIsEditable() || var4.func_145911_b() != this.playerEntity) {
               this.serverController.logWarning("Player " + this.playerEntity.getCommandSenderName() + " just tried to change non-editable sign");
               return;
            }
         }

         for (int var5 = 0; var5 < 4; var5++) {
            boolean var6 = true;
            if (packetIn.getLines()[var5].length() > 15) {
               var6 = false;
            } else {
               for (int var8 = 0; var8 < packetIn.getLines()[var5].length(); var8++) {
                  if (!ChatAllowedCharacters.isAllowedCharacter(packetIn.getLines()[var5].charAt(var8))) {
                     var6 = false;
                  }
               }
            }

            if (!var6) {
               packetIn.getLines()[var5] = "!?";
            }
         }

         if (var3 instanceof TileEntitySign) {
            int var10 = packetIn.getX();
            int var11 = packetIn.getY();
            int var9 = packetIn.getZ();
            TileEntitySign var7 = (TileEntitySign)var3;
            System.arraycopy(packetIn.getLines(), 0, var7.signText, 0, 4);
            var7.markDirty();
            var2.markBlockForUpdate(var10, var11, var9);
         }
      }
   }

   @Override
   public void processKeepAlive(C00PacketKeepAlive packetIn) {
      if (packetIn.getKey() == this.field_147378_h) {
         int var2 = (int)(this.currentTimeMillis() - this.lastPingTime);
         this.playerEntity.ping = (this.playerEntity.ping * 3 + var2) / 4;
      }
   }

   private long currentTimeMillis() {
      return System.nanoTime() / 1000000L;
   }

   @Override
   public void processPlayerAbilities(C13PacketPlayerAbilities packetIn) {
      this.playerEntity.capabilities.isFlying = packetIn.isFlying() && this.playerEntity.capabilities.allowFlying;
   }

   @Override
   public void processTabComplete(C14PacketTabComplete packetIn) {
      ArrayList var2 = Lists.newArrayList();

      for (String var4 : (Iterable<String>)(Iterable)this.serverController.getPossibleCompletions(this.playerEntity, packetIn.getMessage())) {
         var2.add(var4);
      }

      this.playerEntity.playerNetServerHandler.sendPacket(new S3APacketTabComplete((String[])var2.toArray(new String[var2.size()])));
   }

   @Override
   public void processClientSettings(C15PacketClientSettings packetIn) {
      this.playerEntity.func_147100_a(packetIn);
   }

   @Override
   public void processVanilla250Packet(C17PacketCustomPayload packetIn) {
      if ("MC|BEdit".equals(packetIn.getChannel())) {
         PacketBuffer var44 = new PacketBuffer(Unpooled.wrappedBuffer(packetIn.getData()));

         try {
            ItemStack var45 = var44.readItemStackFromBuffer();
            if (var45 == null) {
               return;
            }

            if (!ItemWritableBook.validBookPageTagContents(var45.getTagCompound())) {
               throw new IOException("Invalid book tag!");
            }

            ItemStack var46 = this.playerEntity.inventory.getCurrentItem();
            if (var46 == null) {
               return;
            }

            if (var45.getItem() == Items.writable_book && var45.getItem() == var46.getItem()) {
               var46.setTagInfo("pages", var45.getTagCompound().getTagList("pages", 8));
            }
         } catch (Exception var39) {
            logger.error("Couldn't handle book info", var39);
            return;
         } finally {
            var44.release();
         }
      } else if ("MC|BSign".equals(packetIn.getChannel())) {
         PacketBuffer var43 = new PacketBuffer(Unpooled.wrappedBuffer(packetIn.getData()));

         try {
            ItemStack var3 = var43.readItemStackFromBuffer();
            if (var3 == null) {
               return;
            }

            if (!ItemEditableBook.validBookTagContents(var3.getTagCompound())) {
               throw new IOException("Invalid book tag!");
            }

            ItemStack var4 = this.playerEntity.inventory.getCurrentItem();
            if (var4 == null) {
               return;
            }

            if (var3.getItem() == Items.written_book && var4.getItem() == Items.writable_book) {
               var4.setTagInfo("author", new NBTTagString(this.playerEntity.getCommandSenderName()));
               var4.setTagInfo("title", new NBTTagString(var3.getTagCompound().getString("title")));
               var4.setTagInfo("pages", var3.getTagCompound().getTagList("pages", 8));
               var4.setItem(Items.written_book);
            }
         } catch (Exception var41) {
            logger.error("Couldn't sign book", var41);
            return;
         } finally {
            var43.release();
         }
      } else {
         if ("MC|TrSel".equals(packetIn.getChannel())) {
            try {
               DataInputStream var5 = new DataInputStream(new ByteArrayInputStream(packetIn.getData()));
               int var6 = var5.readInt();
               Container var7 = this.playerEntity.openContainer;
               if (var7 instanceof ContainerMerchant) {
                  ((ContainerMerchant)var7).setCurrentRecipeIndex(var6);
               }
            } catch (Exception var38) {
               logger.error("Couldn't select trade", var38);
            }
         } else if ("MC|AdvCdm".equals(packetIn.getChannel())) {
            if (!this.serverController.isCommandBlockEnabled()) {
               this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notEnabled"));
            } else if (this.playerEntity.canCommandSenderUseCommand(2, "") && this.playerEntity.capabilities.isCreativeMode) {
               PacketBuffer var2 = new PacketBuffer(Unpooled.wrappedBuffer(packetIn.getData()));

               try {
                  byte var49 = var2.readByte();
                  CommandBlockLogic var8 = null;
                  if (var49 == 0) {
                     TileEntity var9 = this.playerEntity.worldObj.getTileEntity(var2.readInt(), var2.readInt(), var2.readInt());
                     if (var9 instanceof TileEntityCommandBlock) {
                        var8 = ((TileEntityCommandBlock)var9).func_145993_a();
                     }
                  } else if (var49 == 1) {
                     Entity var54 = this.playerEntity.worldObj.getEntityByID(var2.readInt());
                     if (var54 instanceof EntityMinecartCommandBlock) {
                        var8 = ((EntityMinecartCommandBlock)var54).func_145822_e();
                     }
                  }

                  String var55 = var2.readStringFromBuffer(var2.readableBytes());
                  if (var8 != null) {
                     var8.setCommand(var55);
                     var8.func_145756_e();
                     this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.setCommand.success", var55));
                  }
               } catch (Exception var36) {
                  logger.error("Couldn't set command block", var36);
               } finally {
                  var2.release();
               }
            } else {
               this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notAllowed"));
            }
         } else if ("MC|Beacon".equals(packetIn.getChannel())) {
            if (this.playerEntity.openContainer instanceof ContainerBeacon) {
               try {
                  DataInputStream var47 = new DataInputStream(new ByteArrayInputStream(packetIn.getData()));
                  int var48 = var47.readInt();
                  int var50 = var47.readInt();
                  ContainerBeacon var52 = (ContainerBeacon)this.playerEntity.openContainer;
                  Slot var56 = var52.getSlot(0);
                  if (var56.getHasStack()) {
                     var56.decrStackSize(1);
                     TileEntityBeacon var10 = var52.func_148327_e();
                     var10.setPrimaryEffect(var48);
                     var10.setSecondaryEffect(var50);
                     var10.markDirty();
                  }
               } catch (Exception var35) {
                  logger.error("Couldn't set beacon", var35);
               }
            }
         } else if ("MC|ItemName".equals(packetIn.getChannel()) && this.playerEntity.openContainer instanceof ContainerRepair) {
            ContainerRepair var51 = (ContainerRepair)this.playerEntity.openContainer;
            if (packetIn.getData() != null && packetIn.getData().length >= 1) {
               String var53 = ChatAllowedCharacters.filerAllowedCharacters(new String(packetIn.getData(), Charsets.UTF_8));
               if (var53.length() <= 30) {
                  var51.updateItemName(var53);
               }
            } else {
               var51.updateItemName("");
            }
         }
      }
   }

   @Override
   public void onConnectionStateTransition(EnumConnectionState oldState, EnumConnectionState newState) {
      if (newState != EnumConnectionState.PLAY) {
         throw new IllegalStateException("Unexpected change in protocol!");
      }
   }

   public static final class SwitchEnumState {
      public static final int[] $SwitchMap$net$minecraft$network$play$client$C16PacketClientStatus$EnumState = new int[C16PacketClientStatus.EnumState.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$network$play$client$C16PacketClientStatus$EnumState[C16PacketClientStatus.EnumState.PERFORM_RESPAWN.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            $SwitchMap$net$minecraft$network$play$client$C16PacketClientStatus$EnumState[C16PacketClientStatus.EnumState.REQUEST_STATS.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$network$play$client$C16PacketClientStatus$EnumState[C16PacketClientStatus.EnumState.OPEN_INVENTORY_ACHIEVEMENT.ordinal()] = 3;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
