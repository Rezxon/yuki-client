package com.cheatbreaker.client.websocket;

import com.cheatbreaker.client.config.Profile;
import com.cheatbreaker.client.network.messages.Message;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.overlay.Alert;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.overlay.element.MessagesElement;
import com.cheatbreaker.client.ui.overlay.friend.FriendRequest;
import com.cheatbreaker.client.ui.overlay.friend.FriendRequestElement;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import com.cheatbreaker.client.util.friend.Friend;
import com.cheatbreaker.client.util.friend.Status;
import com.cheatbreaker.client.util.thread.WSReconnectThread;
import com.cheatbreaker.client.websocket.client.WSPacketClientCosmetics;
import com.cheatbreaker.client.websocket.client.WSPacketClientFriendRemove;
import com.cheatbreaker.client.websocket.client.WSPacketClientJoinServerResponse;
import com.cheatbreaker.client.websocket.client.WSPacketClientKeyResponse;
import com.cheatbreaker.client.websocket.client.WSPacketClientPlayerJoin;
import com.cheatbreaker.client.websocket.client.WSPacketClientProfilesExist;
import com.cheatbreaker.client.websocket.server.WSPacketBulkFriends;
import com.cheatbreaker.client.websocket.server.WSPacketCosmetics;
import com.cheatbreaker.client.websocket.server.WSPacketForceCrash;
import com.cheatbreaker.client.websocket.server.WSPacketFormattedConsoleOutput;
import com.cheatbreaker.client.websocket.server.WSPacketFriendStatusUpdate;
import com.cheatbreaker.client.websocket.server.WSPacketFriendsUpdate;
import com.cheatbreaker.client.websocket.server.WSPacketJoinServer;
import com.cheatbreaker.client.websocket.server.WSPacketKeyRequest;
import com.cheatbreaker.client.websocket.shared.WSPacketClientFriendRequestUpdate;
import com.cheatbreaker.client.websocket.shared.WSPacketConsole;
import com.cheatbreaker.client.websocket.shared.WSPacketFriendRequest;
import com.cheatbreaker.client.websocket.shared.WSPacketFriendUpdate;
import com.cheatbreaker.client.websocket.shared.WSPacketMessage;
import com.cheatbreaker.client.websocket.shared.WSPacketServerUpdate;
import com.cheatbreaker.shaded.org.java_websocket.client.WebSocketClient;
import com.cheatbreaker.shaded.org.java_websocket.drafts.Draft_6455;
import com.cheatbreaker.shaded.org.java_websocket.handshake.ServerHandshake;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import io.netty.buffer.Unpooled;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.math.BigInteger;
import java.net.URI;
import java.nio.ByteBuffer;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.CryptManager;
import net.minecraft.util.EnumChatFormatting;

public class AssetsWebSocket extends WebSocketClient {
   private final Minecraft minecraft = Minecraft.getMinecraft();
   private final List<String> playersCache = new ArrayList<>();

   public AssetsWebSocket(URI uRI, Map map) {
      super(uRI, new Draft_6455(), map, 0);
   }

   public void sentToServer(WSPacket packet) {
      if (this.isOpen()) {
         PacketBuffer var2 = new PacketBuffer(Unpooled.buffer());
         var2.writeVarIntToBuffer(WSPacket.REGISTRY.get(packet.getClass()));

         try {
            packet.write(var2);
            this.send(var2.array());
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }
   }

   public void method_476(PacketBuffer var1) {
      int var2 = var1.readVarIntFromBuffer();
      Class var3 = WSPacket.REGISTRY.inverse().get(Integer.valueOf(var2));

      try {
         WSPacket var4 = var3 == null ? null : (WSPacket)var3.newInstance();
         if (var4 == null) {
            return;
         }

         var4.read(var1);
         var4.handle(this);
      } catch (Exception var51) {
         System.out.println("Error from: " + var3);
         var51.printStackTrace();
      }
   }

   @Override
   public void onOpen(ServerHandshake handshake) {
      System.out.println("[CB] Connection established");
      if (Objects.equals(Minecraft.getMinecraft().getSession().getUsername(), Minecraft.getMinecraft().getSession().getPlayerID())) {
         this.close();
      }
   }

   @Override
   public void onMessage(ByteBuffer byteBuffer) {
      this.method_476(new PacketBuffer(Unpooled.wrappedBuffer(byteBuffer.array())));
   }

   @Override
   public void onMessage(String message) {
   }

   public void handleConsoleOutput(WSPacketConsole packetRawConsoleOutput) {
      ClientRef.cb.getConsoleLines().add(packetRawConsoleOutput.getOutput());
   }

   public void handleFriendRemove(WSPacketClientFriendRemove packetFriendRemove) {
      String var2 = packetFriendRemove.getPlayerId();
      Friend var3 = ClientRef.cb.getFriendsManager().getFriend(var2);
      if (var3 != null) {
         ClientRef.cb.getFriendsManager().getFriends().remove(var2);
         OverlayGui.getInstance().handleFriend(var3, false);
      }
   }

   public void handleMessage(WSPacketMessage packetMessage) {
      String var2 = packetMessage.getPlayerId();
      String var3 = packetMessage.getMessage();
      Friend var4 = ClientRef.cb.getFriendsManager().getFriends().get(var2);
      if (var4 != null) {
         ClientRef.cb.getFriendsManager().addUnreadMessage(var4.getPlayerId(), var3);
         if (ClientRef.cb.getStatusEnum() != Status.BUSY) {
            ClientRef.cb.sendSound("message");
            Alert.displayMessage(EnumChatFormatting.GREEN + var4.getName() + EnumChatFormatting.RESET + " says:", var3);
         }

         for (Object var6 : OverlayGui.getInstance().getElements()) {
            AbstractElement var7 = (AbstractElement)var6;
            if (var7 instanceof MessagesElement && ((MessagesElement)var7).getFriend() == var4) {
               ClientRef.cb.getFriendsManager().readMessages(var4.getPlayerId());
            }
         }
      }
   }

   private void method_477(WSPacket p) {
      this.sentToServer(p);
   }

   public void sendUpdateServer(String string) {
      this.method_477(new WSPacketServerUpdate("", string));
   }

   public void handleServerUpdate(WSPacketServerUpdate packetServerUpdate) {
      String var2 = packetServerUpdate.getPlayerId();
      String var3 = packetServerUpdate.getServer();
      Friend var4 = ClientRef.cb.getFriendsManager().getFriends().get(var2);
      if (var4 != null) {
         var4.setServer(var3);
      }
   }

   public void handleBulkFriends(WSPacketBulkFriends packetBulkFriends) {
      ClientRef.cb.getFriendsManager().getFriendRequests().clear();

      for (JsonElement var4 : packetBulkFriends.getBulkArray()) {
         JsonObject var5 = var4.getAsJsonObject();
         String var6 = var5.get("uuid").getAsString();
         String var7 = var5.get("name").getAsString();
         FriendRequest var8 = new FriendRequest(var7, var6);
         ClientRef.cb.getFriendsManager().getFriendRequests().put(var6, var8);
         OverlayGui.getInstance().handleFriendRequest(var8, true);
      }
   }

   public void handleFriendRequest(WSPacket packet, boolean outgoing) {
      if (outgoing) {
         WSPacketFriendStatusUpdate var3 = (WSPacketFriendStatusUpdate)packet;
         FriendRequest var4 = new FriendRequest(var3.getName(), var3.getPlayerId());
         ClientRef.cb.getFriendsManager().getFriendRequests().put(var3.getPlayerId(), var4);
         OverlayGui.getInstance().handleFriendRequest(var4, true);
         var4.setFriend(var3.isFriend());
         Alert.displayMessage("Friend Request", "Request has been sent.");
      } else {
         WSPacketFriendRequest var7 = (WSPacketFriendRequest)packet;
         String var8 = var7.getPlayerId();
         String var5 = var7.getName();
         FriendRequest var6 = new FriendRequest(var5, var8);
         ClientRef.cb.getFriendsManager().getFriendRequests().put(var8, var6);
         OverlayGui.getInstance().handleFriendRequest(var6, true);
         if (ClientRef.cb.getStatusEnum() != Status.BUSY) {
            ClientRef.cb.sendSound("message");
            Alert.displayMessage("Friend Request", var6.getUsername() + " wants to be your friend.");
         }
      }
   }

   private void method_475(JsonObject var1) {
      String var2 = var1.get("result").getAsString();
      if (var2.equals("SUCCESS")) {
         Alert.displayMessage(EnumChatFormatting.GREEN + "Connected", "Welcome, " + this.minecraft.getSession().getUsername() + ".");
      }
   }

   public void handleFriendUpdate(WSPacketFriendUpdate packetFriendUpdate) {
      String var2 = packetFriendUpdate.getPlayerId();
      String var3 = packetFriendUpdate.getName();
      boolean var4 = packetFriendUpdate.isOnline();
      Friend var5 = ClientRef.cb.getFriendsManager().getFriends().get(var2);
      if (var5 == null) {
         var5 = Friend.builder().online(var4).name(var3).playerId(var2).online(var4).onlineStatus(Status.ONLINE).build();
         ClientRef.cb.getFriendsManager().getFriends().put(var2, var5);
         OverlayGui.getInstance().handleFriend(var5, true);
      }

      if (packetFriendUpdate.getOfflineSince() < 10L) {
         int var6 = (int)packetFriendUpdate.getOfflineSince();
         Status var7 = Status.ONLINE;

         for (Status var11 : Status.values()) {
            if (var11.ordinal() == var6) {
               var7 = var11;
            }
         }

         var5.setOnlineStatus(var7);
      }

      var5.setOnline(var4);
      var5.setName(var3);
      OverlayGui.getInstance().getFriendsListElement().updateSize();
      if (!var4) {
         var5.setOfflineSince(packetFriendUpdate.getOfflineSince());
      }
   }

   public void handleFriendsUpdate(WSPacketFriendsUpdate packetFriendsUpdate) {
      ClientRef.cb.getFriendsManager().getFriends().clear();
      Map var2 = packetFriendsUpdate.getOnlineMap();
      Map var3 = packetFriendsUpdate.getOfflineMap();
      ClientRef.cb.setConsoleAllowed(packetFriendsUpdate.isConsoleAllowed());
      ClientRef.cb.setAcceptingFriendRequests(packetFriendsUpdate.isAcceptingFriendRequests());

      for (Entry var5 : (Iterable<Entry>)(Iterable)var2.entrySet()) {
         String var6 = (String)var5.getKey();
         String var7 = (String)((List)var5.getValue()).get(0);
         int var8 = (Integer)((List)var5.getValue()).get(1);
         String var9 = (String)((List)var5.getValue()).get(2);
         Status var10 = Status.ONLINE;
         Status[] var11 = Status.values();

         for (Status var15 : var11) {
            if (var15.ordinal() == var8) {
               var10 = var15;
            }
         }

         Friend var21 = Friend.builder().name(var7).playerId(var6).server(var9).onlineStatus(var10).online(true).status("Online").build();
         ClientRef.cb.getFriendsManager().getFriends().put(var6, var21);
         OverlayGui.getInstance().handleFriend(var21, true);
      }

      for (Entry var17 : (Iterable<Entry>)(Iterable)var3.entrySet()) {
         String var18 = (String)var17.getKey();
         String var19 = (String)((List)var17.getValue()).get(0);
         Friend var20 = Friend.builder()
            .name(var19)
            .playerId(var18)
            .server("")
            .onlineStatus(Status.ONLINE)
            .online(false)
            .status("Online")
            .offlineSince((Long)((List)var17.getValue()).get(1))
            .build();
         ClientRef.cb.getFriendsManager().getFriends().put(var18, var20);
         OverlayGui.getInstance().handleFriend(var20, true);
      }
   }

   public void handleCosmetics(WSPacketCosmetics packetCosmetics) {
      System.out.println("This is being processed");
      String var2 = packetCosmetics.getPlayerId();
      ClientRef.cb.method_341().removeIf(var1x -> var1x.getPlayerId().equals(var2));
      ClientRef.cb.method_352().removeIf(var1x -> var1x.getPlayerId().equals(var2));
      ClientRef.cb.removeCosmeticsFromPlayer(var2);

      for (Cosmetic var4 : packetCosmetics.getCosmetics()) {
         try {
            if (var4.getName_2().equals("cape")) {
               ClientRef.cb.method_341().add(var4);
               System.out.println("Cosmetic: " + ClientRef.cb.method_341());
            } else {
               ClientRef.cb.method_352().add(var4);
            }

            EntityPlayer var5 = this.minecraft.theWorld == null ? null : this.minecraft.theWorld.method_38(var2);
            if (var4.isEquipped() && var5 instanceof AbstractClientPlayer) {
               if (var4.getName_2().equals("cape")) {
                  ((AbstractClientPlayer)var5).setLocationOfCape(var4.getLocation());
                  var5.method_523(var4);
               } else {
                  var5.method_522(var4);
               }
            }
         } catch (Exception var6) {
            var6.printStackTrace();
         }
      }
   }

   @Override
   public void onClose(int n, String string, boolean bl) {
      System.out.println("Close: " + string + " (" + n + ") - " + bl);
      new WSReconnectThread().start();
      OverlayGui.getInstance().getFriendRequestsElement().getElements().clear();
      OverlayGui.getInstance().getFriendsListElement().getElements().clear();
      ClientRef.cb.getFriendsManager().getFriends().clear();
      ClientRef.cb.getFriendsManager().getFriendRequests().clear();
   }

   @Override
   public void onError(Exception exception) {
      System.out.println("Error: " + exception.getMessage());
      exception.printStackTrace();
   }

   public void handleFormattedConsoleOutput(WSPacketFormattedConsoleOutput packetFormattedConsoleOutput) {
      String var2 = packetFormattedConsoleOutput.getPrefix();
      String var3 = packetFormattedConsoleOutput.getContent();
      ClientRef.cb
         .getConsoleLines()
         .add(
            EnumChatFormatting.DARK_GRAY
               + "["
               + EnumChatFormatting.RESET
               + packetFormattedConsoleOutput.getPrefix()
               + EnumChatFormatting.DARK_GRAY
               + "] "
               + EnumChatFormatting.RESET
               + packetFormattedConsoleOutput.getContent()
         );
      Alert.displayMessage(var2, var3);
   }

   public void handleJoinServer(WSPacketJoinServer packetJoinServer) {
      SecretKey var2 = CryptManager.createNewSharedKey();
      PublicKey var3 = packetJoinServer.getPublicKey();
      String var4 = new BigInteger(CryptManager.getServerIdHash("", var3, var2)).toString(16);

      try {
         this.createSessionService().joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getToken(), var4);
      } catch (AuthenticationUnavailableException var9) {
         Alert.displayMessage("Authentication Unavailable", var9.getMessage());
         return;
      } catch (InvalidCredentialsException var10) {
         Alert.displayMessage("Invalid Credentials", var10.getMessage());
         return;
      } catch (AuthenticationException var11) {
         Alert.displayMessage("Authentication Error", var11.getMessage());
         return;
      } catch (NullPointerException var12) {
         this.close();
      }

      try {
         PacketBuffer var5 = new PacketBuffer(Unpooled.buffer());
         WSPacketClientJoinServerResponse var6 = new WSPacketClientJoinServerResponse(var2, var3, packetJoinServer.method_586());
         var6.write(var5);
         this.sentToServer(var6);
         File var7 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client" + File.separator + "profiles.txt");
         if (var7.exists()) {
            this.sentToServer(new WSPacketClientProfilesExist());
         }
      } catch (Exception var8) {
         var8.printStackTrace();
      }
   }

   private MinecraftSessionService createSessionService() {
      return new YggdrasilAuthenticationService(this.minecraft.getProxy(), UUID.randomUUID().toString()).createMinecraftSessionService();
   }

   @Override
   public void send(String string) {
      if (this.isOpen()) {
         super.send(string);
      }
   }

   public void method_474(AbstractClientPlayer abstractClientPlayer) {
      if (abstractClientPlayer.getGameProfile() != null && this.minecraft.thePlayer != null) {
         String var2 = abstractClientPlayer.getUniqueID().toString();
         if (!this.playersCache.contains(var2) && !var2.equals(this.minecraft.thePlayer.getUniqueID().toString())) {
            this.playersCache.add(var2);
            this.sentToServer(new WSPacketClientPlayerJoin(var2));
         }
      }
   }

   public void sendClientCosmetics() {
      List<Cosmetic> cosmetics = ClientRef.cb.method_332();
      if (!cosmetics.isEmpty()) {
         this.sentToServer(new WSPacketClientCosmetics(cosmetics));
      }
   }

   public void updateClientStatus() {
      this.sentToServer(new WSPacketFriendUpdate("", "", (long)ClientRef.cb.getStatusEnum().ordinal(), true));
   }

   public void handleFriendRequestUpdate(WSPacketClientFriendRequestUpdate packetFriendRequestUpdate) {
      if (!packetFriendRequestUpdate.isAdd()) {
         ClientRef.cb.getFriendsManager().getFriendRequests().remove(packetFriendRequestUpdate.getPlayerId());
         FriendRequestElement var2 = null;

         for (FriendRequestElement var4 : OverlayGui.getInstance().getFriendRequestsElement().getElements()) {
            if (var4.getFriendRequest().getPlayerId().equals(packetFriendRequestUpdate.getPlayerId())) {
               var2 = var4;
            }
         }

         if (var2 != null) {
            OverlayGui.getInstance().getFriendRequestsElement().getFrientRequestElementList().add(var2);
            OverlayGui.getInstance().handleFriendRequest(var2.getFriendRequest(), false);
         }
      }
   }

   public void handleKeyRequest(WSPacketKeyRequest packetKeyRequest) {
      try {
         byte[] var2 = getKeyResponse(packetKeyRequest.getPublicKey(), Message.i());
         this.sentToServer(new WSPacketClientKeyResponse(var2));
      } catch (Exception | UnsatisfiedLinkError var3) {
      }
   }

   public static byte[] getKeyResponse(byte[] publicKey, byte[] privateKey) throws Exception {
      PublicKey var2 = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(publicKey));
      Cipher var3 = Cipher.getInstance("RSA");
      var3.init(1, var2);
      return var3.doFinal(privateKey);
   }

   public void handleForceCrash(WSPacketForceCrash packetForceCrash) {
      Minecraft.getMinecraft().forceCrash = true;
   }

   public void method_473(WSPacketClientProfilesExist par1) {
      try {
         File var2 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client" + File.separator + "profiles.txt");
         if (!var2.exists()) {
            var2.createNewFile();
         }

         try {
            BufferedWriter var3 = new BufferedWriter(new FileWriter(var2));
            var3.write("################################");
            var3.newLine();
            var3.write("# MC_Client: PROFILES");
            var3.newLine();
            var3.write("################################");
            var3.newLine();

            for (Profile var5 : ClientRef.cb.profiles) {
               var3.write(var5.getName() + ":" + var5.index);
               var3.newLine();
            }

            var3.close();
         } catch (Exception var6) {
         }
      } catch (Exception var7) {
      }
   }
}
