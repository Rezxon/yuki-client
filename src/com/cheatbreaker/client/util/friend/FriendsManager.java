package com.cheatbreaker.client.util.friend;

import com.cheatbreaker.client.ui.overlay.friend.FriendRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;

public class FriendsManager {
   private final Map<String, Friend> friendsMap = new HashMap<>();
   private final Map<String, FriendRequest> friendRequestsMap = new HashMap<>();
   private final Map<String, List<String>> messages = new HashMap<>();
   private final Map<String, List<String>> map = new HashMap<>();
   private final Map<String, List<String>> unreadMessages = new HashMap<>();
   private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

   public void addUnreadMessage(String playerId, String message) {
      Friend var3 = this.getFriend(playerId);
      if (var3 != null) {
         if (!this.map.containsKey(playerId)) {
            this.map.put(playerId, new ArrayList<>());
         }

         String var4 = EnumChatFormatting.GRAY + LocalDateTime.now().format(this.timeFormatter);
         String var5 = EnumChatFormatting.GREEN + var3.getName() + EnumChatFormatting.RESET;
         String var6 = var4 + " " + var5 + ": " + message;
         this.map.get(playerId).add(var6);
      }
   }

   public void addMessage(String playerId, String message) {
      Friend var3 = this.getFriend(playerId);
      if (var3 != null) {
         if (!this.messages.containsKey(playerId)) {
            this.messages.put(playerId, new ArrayList<>());
         }

         this.messages.get(playerId).add(message);
      }
   }

   public void addOutgoingMessage(String playerId, String message) {
      Friend var3 = this.getFriend(playerId);
      if (var3 != null) {
         if (!this.unreadMessages.containsKey(playerId)) {
            this.unreadMessages.put(playerId, new ArrayList<>());
         }

         this.unreadMessages.get(playerId).add(var3.getName() + ": " + message);
         String var4 = EnumChatFormatting.GRAY + LocalDateTime.now().format(this.timeFormatter);
         String var5 = EnumChatFormatting.AQUA + Minecraft.getMinecraft().getSession().getUsername() + EnumChatFormatting.RESET;
         String var6 = var4 + " " + var5 + ": " + message;
         this.addMessage(playerId, var6);
      }
   }

   public void readMessages(String playerId) {
      if (this.map.containsKey(playerId)) {
         List var2 = this.map.get(playerId);
         if (!this.messages.containsKey(playerId)) {
            this.messages.put(playerId, new ArrayList<>());
         }

         this.messages.get(playerId).addAll(var2);
         this.map.remove(playerId);
      }
   }

   public Friend getFriend(String playerId) {
      Iterator var2 = this.friendsMap.values().iterator();
      if (!var2.hasNext()) {
         return null;
      } else {
         Friend var3;
         for (var3 = (Friend)var2.next(); !var3.getPlayerId().equals(playerId); var3 = (Friend)var2.next()) {
            if (!var2.hasNext()) {
               return null;
            }
         }

         return var3;
      }
   }

   public Map<String, Friend> getFriends() {
      return this.friendsMap;
   }

   public Map<String, FriendRequest> getFriendRequests() {
      return this.friendRequestsMap;
   }

   public Map<String, List<String>> getMessages() {
      return this.messages;
   }

   public Map<String, List<String>> method_287() {
      return this.map;
   }

   public Map<String, List<String>> getUnreadMessages() {
      return this.unreadMessages;
   }
}
