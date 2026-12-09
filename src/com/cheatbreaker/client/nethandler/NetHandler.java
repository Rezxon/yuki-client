package com.cheatbreaker.client.nethandler;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.type.CollisionEvent;
import com.cheatbreaker.client.event.type.DisconnectEvent;
import com.cheatbreaker.client.event.type.PluginMessageEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.ModuleRule;
import com.cheatbreaker.client.module.staff.NametagsModule;
import com.cheatbreaker.client.module.staff.StaffModule;
import com.cheatbreaker.client.module.type.MiniMapModule;
import com.cheatbreaker.client.module.type.ScoreboardModule;
import com.cheatbreaker.client.module.type.cooldowns.CooldownsModule;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import com.cheatbreaker.client.nethandler.client.PacketVoiceMute;
import com.cheatbreaker.client.nethandler.server.PacketAddHologram;
import com.cheatbreaker.client.nethandler.server.PacketCooldown;
import com.cheatbreaker.client.nethandler.server.PacketDeleteVoiceChannel;
import com.cheatbreaker.client.nethandler.server.PacketNotification;
import com.cheatbreaker.client.nethandler.server.PacketOverrideNametags;
import com.cheatbreaker.client.nethandler.server.PacketRemoveHologram;
import com.cheatbreaker.client.nethandler.server.PacketServerRule;
import com.cheatbreaker.client.nethandler.server.PacketServerUpdate;
import com.cheatbreaker.client.nethandler.server.PacketStaffModState;
import com.cheatbreaker.client.nethandler.server.PacketTeammates;
import com.cheatbreaker.client.nethandler.server.PacketTitle;
import com.cheatbreaker.client.nethandler.server.PacketUpdateHologram;
import com.cheatbreaker.client.nethandler.server.PacketUpdateNametags;
import com.cheatbreaker.client.nethandler.server.PacketUpdateWorld;
import com.cheatbreaker.client.nethandler.server.PacketVoice;
import com.cheatbreaker.client.nethandler.server.PacketVoiceChannel;
import com.cheatbreaker.client.nethandler.server.PacketVoiceChannelUpdate;
import com.cheatbreaker.client.nethandler.server.PacketWorldBorder;
import com.cheatbreaker.client.nethandler.server.PacketWorldBorderRemove;
import com.cheatbreaker.client.nethandler.server.PacketWorldBorderUpdate;
import com.cheatbreaker.client.nethandler.shared.PacketAddWaypoint;
import com.cheatbreaker.client.nethandler.shared.PacketRemoveWaypoint;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.hologram.Hologram;
import com.cheatbreaker.client.util.teammates.Teammate;
import com.cheatbreaker.client.util.title.Title;
import com.cheatbreaker.client.util.voicechat.VoiceChannel;
import com.cheatbreaker.client.util.voicechat.VoiceUser;
import com.google.common.base.Charsets;
import com.google.common.collect.ImmutableList;
import com.google.gson.Gson;
import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.VoxelMap;
import com.thevoxelbox.voxelmap.WaypointManager;
import com.thevoxelbox.voxelmap.util.Waypoint;
import io.netty.buffer.Unpooled;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.event.HoverEvent;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

public class NetHandler implements ICBNetHandlerClient {
   public final CheatBreaker cheatBreaker = ClientRef.cb;
   private boolean field_344;
   private boolean field_345;
   private boolean voiceChatEnabled;
   private boolean competitiveGamemode;
   private List<VoiceChannel> anotherUuidList;
   private VoiceChannel voiceChannel;
   private boolean serverHandlesWaypoints;
   private List<UUID> uuidList;
   private List<UUID> voiceChannels;
   private String world;
   private Map<UUID, List<String>> nametagsMap;
   private boolean onALunarServer = false;
   private boolean isLegacyLunar = false;

   public NetHandler() {
      this.field_344 = false;
      this.field_345 = false;
      this.competitiveGamemode = false;
      this.uuidList = new ArrayList<>();
      this.voiceChannels = new ArrayList<>();
      this.world = "";
      this.nametagsMap = new HashMap<>();
   }

   public void onCollision(CollisionEvent packetRemoveWaypoint) {
   }

   public void onPluginMessage(PluginMessageEvent pluginMessageEvent) {
      try {
         if (pluginMessageEvent.getChannel().equals("REGISTER")) {
            System.out.println("Register was sent.");
            String var2 = new String(pluginMessageEvent.getPayload(), Charsets.UTF_8);
            this.field_344 = var2.contains(this.cheatBreaker.getPluginMessageChannel());
            if (!this.field_344) {
               this.onALunarServer = var2.contains(this.cheatBreaker.getLatestLunarChannel());
               if (!this.onALunarServer) {
                  boolean var3 = var2.contains(this.cheatBreaker.getLunarChannel());
                  this.onALunarServer = var3;
                  if (var3) {
                     this.isLegacyLunar = true;
                  }
               }
            }

            this.field_345 = var2.contains(this.cheatBreaker.getPluginBinaryChannel());
            PacketBuffer var7 = new PacketBuffer(Unpooled.buffer());
            var7.writeBytes(this.cheatBreaker.getPluginMessageChannel().getBytes(Charsets.UTF_8));
            if (Minecraft.getMinecraft().getNetHandler() != null && this.field_344) {
               Minecraft.getMinecraft().getNetHandler().addToSendQueue(new C17PacketCustomPayload("REGISTER", var7));
            }

            PacketBuffer var4 = new PacketBuffer(Unpooled.buffer());
            var4.writeBytes(
               this.isLegacyLunar
                  ? this.cheatBreaker.getLunarChannel().getBytes(Charsets.UTF_8)
                  : this.cheatBreaker.getLatestLunarChannel().getBytes(Charsets.UTF_8)
            );
            if (Minecraft.getMinecraft().getNetHandler() != null && this.onALunarServer && !this.field_344) {
               System.out.println("sent lc based channel");
               Minecraft.getMinecraft().getNetHandler().addToSendQueue(new C17PacketCustomPayload("REGISTER", var4));
            }

            this.initialize();
         } else if (pluginMessageEvent.getChannel().equals(this.cheatBreaker.getPluginMessageChannel())) {
            Packet var6 = Packet.handle(this, pluginMessageEvent.getPayload());
            if (var6 != null) {
               var6.process(this);
            }

            if (this.cheatBreaker.getGlobalSettings().isDebug) {
               ChatComponentText var8 = new ChatComponentText(
                  EnumChatFormatting.RED + "[C" + EnumChatFormatting.WHITE + "B" + EnumChatFormatting.RED + "] " + EnumChatFormatting.RESET
               );
               ChatComponentText var9 = new ChatComponentText(
                  EnumChatFormatting.GRAY + "Received: " + EnumChatFormatting.WHITE + var6.getClass().getSimpleName()
               );
               var9.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(new Gson().toJson(var6))));
               var8.appendSibling(var9);
               Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var8);
            }
         }
      } catch (AssertionError | Exception var5) {
         var5.printStackTrace();
      }
   }

   private void initialize() {
      VoxelMap guardMap = this.cheatBreaker.getModuleManager().minmap.getVoxelMap();
      if (guardMap != null && guardMap.getWaypointManager() != null) {
         guardMap.getWaypointManager().getWaypoints().removeIf(var0 -> var0.field_778);
      }
      this.competitiveGamemode = false;
      this.voiceChatEnabled = false;
      this.anotherUuidList = null;
      this.voiceChannel = null;
      this.serverHandlesWaypoints = false;
      this.world = "";
      this.voiceChannels.clear();
      this.nametagsMap = new HashMap<>();

      for (AbstractModule var2 : this.cheatBreaker.getModuleManager().staffModules) {
         ((StaffModule)var2).disableStaffModule();
      }

      this.cheatBreaker.getBorderManager().method_196();
      this.method_155();
      MiniMapModule.state = ModuleRule.MINIMAP_NOT_ALLOWED;
      ScoreboardModule.rule = ModuleRule.MINIMAP_ALLOWED;
      this.cheatBreaker.getModuleManager().teammatesModule.getTeammates().clear();
      Hologram.method_83().clear();
      VoxelMap var3 = this.cheatBreaker.getModuleManager().minmap.getVoxelMap();
      if (Minecraft.getMinecraft().thePlayer != null && var3 != null && var3.getWaypointManager() != null) {
         var3.getWaypointManager().getWaypoints().removeIf(var0 -> var0.isAutomated);
         ((WaypointManager)var3.getWaypointManager()).getOld2dWayPts().removeIf(var0 -> ((Waypoint)var0).isAutomated);
         if (((WaypointManager)var3.getWaypointManager()).getEntityWaypointContainer() != null) {
            ((WaypointManager)var3.getWaypointManager()).getEntityWaypointContainer().wayPts.removeIf(var0 -> var0.isAutomated);
            MapSettingsManager.instance.saveAll();
            var3.getWaypointManager().check2dWaypoints();
         }
      }
   }

   public void method_155() {
      this.cheatBreaker.getTitleManager().method_39().clear();
      NametagsModule.method_133((Map)null);
   }

   public void sendPacketToQueue(Packet packet) {
      if (packet != null && this.cheatBreaker.getGlobalSettings().isDebug) {
         ChatComponentText var2 = new ChatComponentText(
            EnumChatFormatting.RED + "[C" + EnumChatFormatting.WHITE + "B" + EnumChatFormatting.RED + "] " + EnumChatFormatting.RESET
         );
         ChatComponentText var3 = new ChatComponentText(EnumChatFormatting.GRAY + "Sent: " + EnumChatFormatting.WHITE + packet.getClass().getSimpleName());
         var3.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(new Gson().toJson(packet))));
         var2.appendSibling(var3);
         Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var2);
      }

      C17PacketCustomPayload var4 = new C17PacketCustomPayload(this.cheatBreaker.getPluginMessageChannel(), Packet.getPacketData(packet));
      Minecraft.getMinecraft().thePlayer.sendQueue.addToSendQueue(var4);
   }

   public void onDisconnect(DisconnectEvent var1) {
      this.field_344 = false;
      this.field_345 = false;
   }

   @Override
   public void handleAddWaypoint(PacketAddWaypoint var1) {
      int var2 = var1.getX();
      int var3 = var1.getY();
      int var4 = var1.getZ();
      VoxelMap var5 = this.cheatBreaker.getModuleManager().minmap.getVoxelMap();
      if (var5 == null || var5.getWaypointManager() == null) {
         return;
      }
      if (!var5.getWaypointManager().getWaypoints().stream().anyMatch(var1xx -> var1xx.name.equals(var1.getName()) && var1xx.string.equals(var1.getWorld()))) {
         Color var6 = new Color(var1.getColor());
         float var7 = (float)var6.getRed() / 255.0F;
         float var8 = (float)var6.getGreen() / 255.0F;
         float var9 = (float)var6.getBlue() / 255.0F;
         TreeSet var10 = new TreeSet();
         var10.add(-1);
         var10.add(0);
         var10.add(1);
         System.out.println("Received waypoint (" + var1.getName() + ")[x" + var2 + ",y" + var3 + ",z" + var4 + "][r" + var7 + ",g" + var8 + ",b" + var9 + "]");
         Waypoint var11 = new Waypoint(
            var1.getName(), var2, var4, var3, true, var7, var8, var9, "", var5.getWaypointManager().getCurrentSubworldDescriptor(), var10, true, true
         );
         var11.inWorld = var1.isForced();
         var11.string = var1.getWorld();
         var11.isAutomated = true;
         var5.getWaypointManager().addWaypoint(var11);
      }
   }

   @Override
   public void handleRemoveWaypoint(PacketRemoveWaypoint var1) {
      try {
         String var2 = var1.getName();
         VoxelMap var3 = this.cheatBreaker.getModuleManager().minmap.getVoxelMap();
         if (var3 == null || var3.getWaypointManager() == null) {
            return;
         }
         var3.getWaypointManager()
            .getWaypoints()
            .removeIf(var2xx -> var2xx.string.equals(var1.getWorld()) && var2xx.field_778 && var2xx.name.equalsIgnoreCase(var2));
         ((WaypointManager)var3.getWaypointManager())
            .getOld2dWayPts()
            .removeIf(
               var2xx -> ((Waypoint)var2xx).string.equals(var1.getWorld()) && ((Waypoint)var2xx).field_778 && ((Waypoint)var2xx).name.equalsIgnoreCase(var2)
            );
         ((WaypointManager)var3.getWaypointManager())
            .getEntityWaypointContainer()
            .wayPts
            .removeIf(var2xx -> var2xx.string.equals(var1.getWorld()) && var2xx.field_778 && var2xx.name.equalsIgnoreCase(var2));
         MapSettingsManager.instance.saveAll();
         var3.getWaypointManager().check2dWaypoints();
      } catch (Exception var41) {
         var41.printStackTrace();
      }
   }

   @Override
   public void handleCooldown(PacketCooldown packet) {
      CooldownsModule.method_356(packet.getMessage(), packet.getDurationMs(), packet.getIconId());
   }

   @Override
   public void handleNotification(PacketNotification cBPacketNotification) {
      this.cheatBreaker
         .getModuleManager()
         .notifications
         .queueNotification(cBPacketNotification.getLevel(), cBPacketNotification.getMessage(), cBPacketNotification.getDurationMs());
   }

   @Override
   public void handleStaffModState(PacketStaffModState packet) {
      for (AbstractModule var3 : this.cheatBreaker.getModuleManager().staffModules) {
         if (var3.getName().equals(packet.getMod().replaceAll("_", "").toLowerCase())) {
            var3.setStaffModuleEnabled(packet.isState());
         }
      }
   }

   @Override
   public void handleNametagsUpdate(PacketUpdateNametags packet) {
      if (packet.getPlayersMap() != null) {
         NametagsModule.method_133(new HashMap());

         for (Entry var3 : packet.getPlayersMap().entrySet()) {
            NametagsModule.method_135().put(((UUID)var3.getKey()).toString(), var3.getValue());
         }
      } else {
         NametagsModule.method_133((Map)null);
      }
   }

   @Override
   public void handleTeammates(PacketTeammates packet) {
      Map var2 = packet.getPlayers();
      UUID var3 = packet.getLeader();
      long var4 = packet.getLastMs();
      if ((Boolean)this.cheatBreaker.getGlobalSettings().enableTeamView.getValue()
         && var2 != null
         && !var2.isEmpty()
         && (var2.size() != 1 || !var2.containsKey(Minecraft.getMinecraft().thePlayer.getUniqueID()))) {
         int var6 = 0;

         for (Entry var8 : (Iterable<Entry>)(Iterable)var2.entrySet()) {
            Teammate var9 = this.cheatBreaker.getModuleManager().teammatesModule.method_298(((UUID)var8.getKey()).toString());
            if (var9 == null) {
               this.cheatBreaker
                  .getModuleManager()
                  .teammatesModule
                  .getTeammates()
                  .add(var9 = new Teammate(((UUID)var8.getKey()).toString(), var3 != null && var3.equals(var8.getKey())));
               Random var10 = new Random();
               if (var6 < this.cheatBreaker.getModuleManager().teammatesModule.method_296().length) {
                  var9.method_280(new Color(this.cheatBreaker.getModuleManager().teammatesModule.method_296()[var6]));
               } else {
                  float var11 = var10.nextFloat();
                  float var12 = var10.nextFloat();
                  float var13 = var10.nextFloat() / 2.0F;
                  var9.method_280(new Color(var11, var12, var13));
               }
            }

            try {
               double var17 = (Double)((Map)var8.getValue()).get("x");
               double var18 = (Double)((Map)var8.getValue()).get("y") + 2.0;
               double var14 = (Double)((Map)var8.getValue()).get("z");
               var9.method_279(var17, var18, var14, var4);
            } catch (Exception var16) {
               var16.printStackTrace();
            }

            var6++;
         }

         this.cheatBreaker.getModuleManager().teammatesModule.getTeammates().removeIf(var1x -> !var2.containsKey(UUID.fromString(var1x.method_276())));
      } else {
         this.cheatBreaker.getModuleManager().teammatesModule.getTeammates().clear();
      }
   }

   @Override
   public void handleOverrideNametags(PacketOverrideNametags packet) {
      if (packet.getTags() == null) {
         this.nametagsMap.remove(packet.getPlayer());
      } else {
         Collections.reverse(packet.getTags());
         this.nametagsMap.put(packet.getPlayer(), packet.getTags());
      }
   }

   @Override
   public void handleAddHologram(PacketAddHologram var1) {
      Hologram var2;
      Hologram.method_83().add(var2 = new Hologram(var1.getUuid(), var1.getX(), var1.getY(), var1.getZ()));
      var2.method_88(var1.getLines().toArray(new String[0]));
   }

   @Override
   public void handleUpdateHologram(PacketUpdateHologram var1) {
      Hologram.method_83()
         .stream()
         .filter(var1xx -> var1xx.method_86().equals(var1.getUuid()))
         .forEach(var1xx -> var1xx.method_88(var1.getLines().toArray(new String[0])));
   }

   @Override
   public void handleRemoveHologram(PacketRemoveHologram var1) {
      Hologram.method_83().removeIf(var1xx -> var1xx.method_86().equals(var1.getUuid()));
   }

   @Override
   public void handleTitle(PacketTitle packet) {
      Title.TitleType var2 = Title.TitleType.TITLE;
      if (packet.getType().toLowerCase().equals("subtitle")) {
         var2 = Title.TitleType.SUBTITLE;
      }

      this.cheatBreaker
         .getTitleManager()
         .method_39()
         .add(new Title(packet.getMessage(), var2, packet.getScale(), packet.getFadeOutTimeMs(), packet.getDisplayTimeMs(), packet.getFadeInTimeMs()));
   }

   @Override
   public void handleServerRule(PacketServerRule packetServerRule) {
      switch (packetServerRule.getRule()) {
         case VOICE_ENABLED:
            this.method_156("Voice is: " + (packetServerRule.isEnabled() ? "enabled" : "disabled"));
            this.competitiveGamemode = packetServerRule.isEnabled();
            break;
         case MINIMAP_STATUS:
            String var2 = packetServerRule.getStringValue();
            switch (var2) {
               case "NEUTRAL":
                  MiniMapModule.state = ModuleRule.MINIMAP_ALLOWED;
                  return;
               case "FORCED_OFF":
                  MiniMapModule.state = ModuleRule.MINIMAP_NOT_ALLOWED;
                  return;
               default:
                  return;
            }
         case SERVER_HANDLES_WAYPOINTS:
            this.voiceChatEnabled = packetServerRule.isEnabled();
            break;
         case COMPETITIVE_GAMEMODE:
            this.serverHandlesWaypoints = packetServerRule.isEnabled();
      }
   }

   @Override
   public void handleVoice(PacketVoice packet) {
      this.cheatBreaker.getModuleManager().voiceChat.addUserToSpoken(packet.getUuid());
   }

   @Override
   public void handleVoiceChannels(PacketVoiceChannel packet) {
      this.method_156("Voice Channel Received: " + packet.getName());
      this.method_156("Channel has " + packet.getPlayers().size() + " members");
      if (!this.doesVoiceChannelExist(packet.getUuid())) {
         if (this.anotherUuidList == null) {
            this.anotherUuidList = new ArrayList<>();
         }

         VoiceChannel var2;
         this.anotherUuidList.add(var2 = new VoiceChannel(packet.getUuid(), packet.getName()));
         ArrayList var3 = new ArrayList();

         for (Entry var5 : packet.getPlayers().entrySet()) {
            this.method_156("Added member [" + var5.getValue() + "]");
            VoiceUser var6 = var2.getOrCreateVoiceUser((UUID)var5.getKey(), (String)var5.getValue());
            if (var6 != null) {
               var3.add(var6);
            }
         }

         this.addUsers(var3);

         for (Entry var8 : packet.getListening().entrySet()) {
            this.method_156("Added listener [" + var8.getValue() + "]");
            var2.addToListening((UUID)var8.getKey(), (String)var8.getValue());
         }
      }
   }

   @Override
   public void handleVoiceChannelUpdate(PacketVoiceChannelUpdate packet) {
      this.method_156("Channel Update: " + packet.getName() + " (" + packet.getStatus() + ")");
      if (this.anotherUuidList != null) {
         VoiceChannel var2 = this.getVoiceChannel(packet.getChannelUuid());
         if (var2 == null) {
            this.method_156(packet.getChannelUuid().toString());
         } else {
            switch (packet.getStatus()) {
               case 0:
                  VoiceUser var4 = var2.getOrCreateVoiceUser(packet.getUuid(), packet.getName());
                  if (var4 != null) {
                     this.addUsers(ImmutableList.of(var4));
                  }
                  break;
               case 1:
                  var2.method_558(packet.getUuid());
                  break;
               case 2:
                  if (!packet.getUuid().toString().equals(Minecraft.getMinecraft().getSession().getPlayerID())) {
                     if (this.voiceChannel == var2) {
                        ChatComponentText var8 = new ChatComponentText(
                           EnumChatFormatting.AQUA
                              + packet.getName()
                              + EnumChatFormatting.AQUA
                              + " joined "
                              + var2.getString()
                              + " channel. Press '"
                              + Keyboard.getKeyName(this.cheatBreaker.getGlobalSettings().keyBinding2.getKeyCode())
                              + "'!"
                              + EnumChatFormatting.RESET
                        );
                        Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var8);
                     }
                  } else {
                     this.voiceChannel = var2;

                     for (VoiceChannel var6 : this.anotherUuidList) {
                        var6.removeListener(packet.getUuid());
                     }

                     ChatComponentText var7 = new ChatComponentText(
                        EnumChatFormatting.AQUA
                           + "Joined "
                           + var2.getString()
                           + " channel. Press '"
                           + Keyboard.getKeyName(this.cheatBreaker.getGlobalSettings().keyBinding3.getKeyCode())
                           + "' to talk!"
                           + EnumChatFormatting.RESET
                     );
                     Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var7);
                  }

                  var2.addToListening(packet.getUuid(), packet.getName());
                  break;
               case 3:
                  if (this.voiceChannel == var2 && !packet.getUuid().toString().equals(Minecraft.getMinecraft().getSession().getPlayerID())) {
                     ChatComponentText var3 = new ChatComponentText(
                        EnumChatFormatting.AQUA
                           + packet.getName()
                           + EnumChatFormatting.AQUA
                           + " left "
                           + var2.getString()
                           + " channel. Press '"
                           + Keyboard.getKeyName(this.cheatBreaker.getGlobalSettings().keyBinding2.getKeyCode())
                           + "'!"
                           + EnumChatFormatting.RESET
                     );
                     Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var3);
                  }

                  var2.removeListener(packet.getUuid());
            }
         }
      }
   }

   private void addUsers(List<VoiceUser> userList) {
      for (VoiceUser var3 : userList) {
         if (var3 != null && this.uuidList.contains(var3.getUUID()) && !this.voiceChannels.contains(var3.getUUID())) {
            this.voiceChannels.add(var3.getUUID());
            this.sendPacketToQueue(new PacketVoiceMute(var3.getUUID()));
         }
      }
   }

   @Override
   public void handleDeleteVoiceChannel(PacketDeleteVoiceChannel cbPacketDeleteVoiceChannel) {
      this.method_156("Deleted channel: " + cbPacketDeleteVoiceChannel.getUuid().toString());
      if (this.anotherUuidList != null) {
         this.anotherUuidList.removeIf(var1xx -> var1xx.getUUID().equals(cbPacketDeleteVoiceChannel.getUuid()));
      }

      if (this.voiceChannel != null && this.voiceChannel.getUUID().equals(cbPacketDeleteVoiceChannel.getUuid())) {
         this.voiceChannel = null;
      }
   }

   @Override
   public void handleUpdateWorld(PacketUpdateWorld var1) {
      this.method_156("World Update: " + var1.getWorld());
      this.world = var1.getWorld();
   }

   @Override
   public void handleServerUpdate(PacketServerUpdate packet) {
      this.method_156("Retrieved " + packet.getServer());
      this.cheatBreaker.method_343(packet.getServer());
   }

   @Override
   public void handleWorldBorder(PacketWorldBorder packet) {
      this.cheatBreaker
         .getBorderManager()
         .method_200(
            packet.getId(),
            packet.getWorld(),
            packet.getColor(),
            packet.getMinX(),
            packet.getMinZ(),
            packet.getMaxX(),
            packet.getMaxZ(),
            packet.isCanShrinkExpand(),
            packet.isCancelsExit()
         );
   }

   @Override
   public void handleWorldBorderUpdate(PacketWorldBorderUpdate packet) {
      this.cheatBreaker
         .getBorderManager()
         .method_199(packet.getId(), packet.getMinX(), packet.getMinZ(), packet.getMaxX(), packet.getMaxZ(), packet.getDurationTicks());
   }

   @Override
   public void handleWorldBorderRemove(PacketWorldBorderRemove packet) {
      this.cheatBreaker.getBorderManager().method_198(packet.getId());
   }

   private boolean doesVoiceChannelExist(UUID uUID) {
      return this.getVoiceChannel(uUID) != null;
   }

   private VoiceChannel getVoiceChannel(UUID uuid) {
      if (this.anotherUuidList == null) {
         return null;
      } else {
         for (VoiceChannel var3 : this.anotherUuidList) {
            if (var3.getUUID().equals(uuid)) {
               return var3;
            }
         }

         return null;
      }
   }

   public VoiceUser getVoiceUser(UUID uuid) {
      if (this.anotherUuidList != null && this.voiceChannel != null) {
         for (VoiceUser var3 : this.voiceChannel.getUsers()) {
            if (var3.getUUID().equals(uuid)) {
               return var3;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private void method_156(String var1) {
      System.out.println("\u001b[31m[Yuki]\u001b[0m " + var1);
   }

   public boolean method_154() {
      return this.field_345;
   }

   public boolean isVoiceChatEnabled() {
      return this.voiceChatEnabled;
   }

   public boolean isCompetitiveGamemode() {
      return this.competitiveGamemode;
   }

   public List<VoiceChannel> getAnotherUuidList() {
      return this.anotherUuidList;
   }

   public VoiceChannel getVoiceChannel() {
      return this.voiceChannel;
   }

   public boolean isServerHandlesWaypoints() {
      return this.serverHandlesWaypoints;
   }

   public List<UUID> getUuidList() {
      return this.uuidList;
   }

   public String getWorld() {
      return this.world;
   }

   public Map<UUID, List<String>> getNametagsMap() {
      return this.nametagsMap;
   }
}
