package com.cheatbreaker.client.nethandler.obj;

public enum ServerRule {
   VOICE_ENABLED("voiceEnabled", Boolean.class),
   MINIMAP_STATUS("minimapStatus", String.class),
   SERVER_HANDLES_WAYPOINTS("serverHandlesWaypoints", Boolean.class),
   COMPETITIVE_GAMEMODE("competitiveGame", Boolean.class);

   public String ruleName;
   public Class value;

   private ServerRule(String rule, Class value) {
      this.ruleName = rule;
      this.value = value;
   }

   public static ServerRule getRuleName(String name) {
      ServerRule var1 = null;

      for (ServerRule var5 : values()) {
         if (var5.getRuleName().equals(name)) {
            var1 = var5;
         }
      }

      return var1;
   }

   public String getRuleName() {
      return this.ruleName;
   }

   public Class getValue() {
      return this.value;
   }
}
