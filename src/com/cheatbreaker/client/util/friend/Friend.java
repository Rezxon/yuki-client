package com.cheatbreaker.client.util.friend;

import java.beans.ConstructorProperties;
import java.util.Objects;
import net.minecraft.util.EnumChatFormatting;

public class Friend {
   private final String playerId;
   private String name;
   private String status;
   private String server;
   private boolean online;
   private long offlineSince;
   private Status onlineStatus = Status.ONLINE;

   public static int getStatusColor(Status cBStatusEnum) {
      if (cBStatusEnum == null) {
         return -13158601;
      } else {
         int var1;
         switch (cBStatusEnum) {
            case AWAY:
               var1 = -1722581;
               break;
            case BUSY:
               var1 = -1758421;
               break;
            case OFFLINE:
               var1 = -13158601;
               break;
            case ONLINE:
            default:
               var1 = -13369549;
         }

         return var1;
      }
   }

   public String getStatusString() {
      String var1;
      if (this.online) {
         if (this.server != null && !Objects.equals(this.server, "")) {
            var1 = "Playing" + EnumChatFormatting.BOLD + " " + this.server;
         } else {
            switch (this.onlineStatus) {
               case AWAY:
                  var1 = "Away";
                  break;
               case BUSY:
                  var1 = "Busy";
                  break;
               case OFFLINE:
               case ONLINE:
               default:
                  var1 = "Online";
            }
         }
      } else {
         long var2 = System.currentTimeMillis() - this.offlineSince;
         long var4 = 1000L;
         long var6 = var4 * 60L;
         long var8 = var6 * 60L;
         long var10 = var8 * 24L;
         long var12 = var2 / var10;
         var2 %= var10;
         long var14 = var2 / var8;
         var2 %= var8;
         long var16 = var2 / var6;
         if (var12 > 0L) {
            var1 = "Offline for " + var12 + (var12 == 1L ? " day" : " days");
         } else if (var14 > 0L) {
            var1 = "Offline for " + var14 + (var14 == 1L ? " hour" : " hours");
         } else {
            var1 = "Offline for " + var16 + (var16 == 1L ? " minute" : " minutes");
         }
      }

      return var1;
   }

   @ConstructorProperties({"playerId", "name", "status", "server", "online", "offlineSince", "onlineStatus"})
   public Friend(String string, String string2, String string3, String string4, boolean bl, long l, Status cBStatusEnum) {
      this.playerId = string;
      this.name = string2;
      this.status = string3;
      this.server = string4;
      this.online = bl;
      this.offlineSince = l;
      this.onlineStatus = cBStatusEnum;
   }

   public static Friend.Builder builder() {
      return new Friend.Builder();
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public String getName() {
      return this.name;
   }

   public String getStatus() {
      return this.status;
   }

   public String getServer() {
      return this.server;
   }

   public boolean isOnline() {
      return this.online;
   }

   public long getOfflineSince() {
      return this.offlineSince;
   }

   public Status getOnlineStatus() {
      return this.onlineStatus;
   }

   public void setName(String string) {
      this.name = string;
   }

   public void setStatus(String string) {
      this.status = string;
   }

   public void setServer(String string) {
      this.server = string;
   }

   public void setOnline(boolean bl) {
      this.online = bl;
   }

   public void setOfflineSince(long l) {
      this.offlineSince = l;
   }

   public void setOnlineStatus(Status cBStatusEnum) {
      this.onlineStatus = cBStatusEnum;
   }

   public static class Builder {
      private String playerId;
      private String name;
      private String status;
      private String server;
      private boolean online;
      private long offlineSince;
      private Status onlineStatus;

      public Friend.Builder playerId(String string) {
         this.playerId = string;
         return this;
      }

      public Friend.Builder name(String string) {
         this.name = string;
         return this;
      }

      public Friend.Builder status(String string) {
         this.status = string;
         return this;
      }

      public Friend.Builder server(String string) {
         this.server = string;
         return this;
      }

      public Friend.Builder online(boolean bl) {
         this.online = bl;
         return this;
      }

      public Friend.Builder offlineSince(long l) {
         this.offlineSince = l;
         return this;
      }

      public Friend.Builder onlineStatus(Status cBStatusEnum) {
         this.onlineStatus = cBStatusEnum;
         return this;
      }

      public Friend build() {
         return new Friend(this.playerId, this.name, this.status, this.server, this.online, this.offlineSince, this.onlineStatus);
      }

      @Override
      public String toString() {
         return "Friend.FriendBuilder(playerId="
            + this.playerId
            + ", name="
            + this.name
            + ", status="
            + this.status
            + ", server="
            + this.server
            + ", online="
            + this.online
            + ", offlineSince="
            + this.offlineSince
            + ", onlineStatus="
            + this.onlineStatus
            + ")";
      }
   }
}
