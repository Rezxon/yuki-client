package net.minecraft.util;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.codec.binary.Hex;

public class Session {
   private final String username;
   private final String playerID;
   private final String token;
   private final Session.Type sessionType;

   public Session(String par1, String par2, String par3, String par4) {
      this.username = par1;
      if (!par2.contains("-")) {
         try {
            byte[] var5 = Hex.decodeHex(par2.toCharArray());
            par2 = new UUID(ByteBuffer.wrap(var5, 0, 8).getLong(), ByteBuffer.wrap(var5, 8, 8).getLong()).toString();
         } catch (Exception var6) {
         }
      }

      this.playerID = par2;
      this.token = par3;
      this.sessionType = Session.Type.setSessionType(par4);
   }

   public String getSessionID() {
      return "token:" + this.token + ":" + this.playerID;
   }

   public String getPlayerID() {
      return this.playerID;
   }

   public String getUsername() {
      return this.username;
   }

   public String getToken() {
      return this.token;
   }

   public GameProfile getProfile() {
      try {
         UUID var1 = UUIDTypeAdapter.fromString(this.getPlayerID());
         return new GameProfile(var1, this.getUsername());
      } catch (IllegalArgumentException var2) {
         return new GameProfile((UUID)null, this.getUsername());
      }
   }

   public Session.Type getSessionType() {
      return this.sessionType;
   }

   public static enum Type {
      LEGACY("LEGACY", 0, "legacy"),
      MOJANG("MOJANG", 1, "mojang");

      private static final Map field_152425_c = Maps.newHashMap();
      private final String sessionType;
      private static final Session.Type[] $VALUES = new Session.Type[]{LEGACY, MOJANG};
      private static final Session.Type[] $VALUES_2 = new Session.Type[]{LEGACY, MOJANG};

      private Type(String par3, int par4, String par5) {
         this.sessionType = par5;
      }

      public static Session.Type setSessionType(String var0) {
         return (Session.Type)field_152425_c.get(var0.toLowerCase());
      }

      static {
         for (Session.Type var3 : values()) {
            field_152425_c.put(var3.sessionType, var3);
         }
      }
   }
}
