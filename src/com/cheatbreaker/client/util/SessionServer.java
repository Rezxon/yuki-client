package com.cheatbreaker.client.util;

public class SessionServer {
   private String type;
   private String url;
   private SessionServer.Status status = SessionServer.Status.UNKNOWN;

   public SessionServer(String type, String url) {
      this.type = type;
      this.url = url;
   }

   public SessionServer.Status getStatus() {
      return this.status;
   }

   public void setStatus(SessionServer.Status status) {
      this.status = status;
   }

   public String getType() {
      return this.type;
   }

   public String getUrl() {
      return this.url;
   }

   public static enum Status {
      UP("green"),
      DOWN("red"),
      BUSY("yellow"),
      UNKNOWN("unknown");

      private String color;

      public String getIdentifier() {
         return this.color;
      }

      private Status(String var3) {
         this.color = var3;
      }

      public static SessionServer.Status getStatusByName(String s) {
         for (SessionServer.Status var4 : values()) {
            if (var4.getIdentifier().toLowerCase().equals(s.toLowerCase())) {
               return var4;
            }
         }

         return null;
      }
   }
}
