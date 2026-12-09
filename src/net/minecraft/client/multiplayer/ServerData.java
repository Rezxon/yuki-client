package net.minecraft.client.multiplayer;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class ServerData {
   public String serverName;
   public String serverIP;
   public String populationInfo;
   public String populationInfo_2;
   public int field_882;
   public String serverMOTD;
   public long pingToServer;
   public int version;
   public String gameVersion;
   public boolean field_78841_f;
   public String playerList;
   private ServerData.ServerResourceMode resourceMode;
   private String serverIcon;
   private boolean lanServer2;
   public boolean lanServer = false;
   public boolean lanServer_2 = false;

   public ServerData(boolean continueOnSave, String name, String address) {
      this(name, address);
      this.lanServer = continueOnSave;
   }

   public boolean isCheatBreaker() {
      return this.version == -1332;
   }

   public ServerData(String par1, String par2) {
      this.version = 5;
      this.gameVersion = "1.7.10";
      this.resourceMode = ServerData.ServerResourceMode.PROMPT;
      this.serverName = par1;
      this.serverIP = par2;
   }

   public ServerData(String par1, String par2, boolean par3) {
      this(par1, par2);
      this.lanServer2 = par3;
   }

   public NBTTagCompound getNBTCompound() {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setString("name", this.serverName);
      var1.setString("ip", this.serverIP);
      if (this.serverIcon != null) {
         var1.setString("icon", this.serverIcon);
      }

      if (this.resourceMode == ServerData.ServerResourceMode.ENABLED) {
         var1.setBoolean("acceptTextures", true);
      } else if (this.resourceMode == ServerData.ServerResourceMode.DISABLED) {
         var1.setBoolean("acceptTextures", false);
      }

      return var1;
   }

   public ServerData.ServerResourceMode getResourceMode() {
      return this.resourceMode;
   }

   public void setResourceMode(ServerData.ServerResourceMode mode) {
      this.resourceMode = mode;
   }

   public static ServerData getServerDataFromNBTCompound(NBTTagCompound nbtCompound) {
      ServerData var1 = new ServerData(nbtCompound.getString("name"), nbtCompound.getString("ip"));
      if (nbtCompound.hasKey("icon", 8)) {
         var1.setBase64EncodedIconData(nbtCompound.getString("icon"));
      }

      if (nbtCompound.hasKey("acceptTextures", 1)) {
         if (nbtCompound.getBoolean("acceptTextures")) {
            var1.setResourceMode(ServerData.ServerResourceMode.ENABLED);
         } else {
            var1.setResourceMode(ServerData.ServerResourceMode.DISABLED);
         }
      } else {
         var1.setResourceMode(ServerData.ServerResourceMode.PROMPT);
      }

      return var1;
   }

   public String getBase64EncodedIconData() {
      return this.serverIcon;
   }

   public void setBase64EncodedIconData(String icon) {
      this.serverIcon = icon;
   }

   public void copyFrom(ServerData serverDataIn) {
      this.serverIP = serverDataIn.serverIP;
      this.serverName = serverDataIn.serverName;
      this.setResourceMode(serverDataIn.getResourceMode());
      this.serverIcon = serverDataIn.serverIcon;
   }

   public boolean isLanServer() {
      return this.lanServer2;
   }

   public static enum ServerResourceMode {
      ENABLED("ENABLED", 0, "enabled"),
      DISABLED("DISABLED", 1, "disabled"),
      PROMPT("PROMPT", 2, "prompt");

      private final IChatComponent motd;
      private static final ServerData.ServerResourceMode[] $VALUES = new ServerData.ServerResourceMode[]{ENABLED, DISABLED, PROMPT};
      private static final ServerData.ServerResourceMode[] $VALUES_2 = new ServerData.ServerResourceMode[]{ENABLED, DISABLED, PROMPT};

      private ServerResourceMode(String par3, int par4, String par5) {
         this.motd = new ChatComponentTranslation("addServer.resourcePack." + par5);
      }

      public IChatComponent getMotd() {
         return this.motd;
      }
   }
}
