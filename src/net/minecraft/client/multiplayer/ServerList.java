package net.minecraft.client.multiplayer;

import com.cheatbreaker.client.util.ClientRef;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerList {
   private static final Logger logger = LogManager.getLogger();
   private final Minecraft mc;
   private final List servers = new ArrayList();

   public ServerList(Minecraft par1) {
      this.mc = par1;
      this.loadServerList();
   }

   public void loadServerList() {
      try {
         this.servers.clear();
         NBTTagCompound var1 = CompressedStreamTools.read(new File(this.mc.mcDataDir, "servers.dat"));
         if (var1 == null) {
            return;
         }

         NBTTagList var2 = var1.getTagList("servers", 10);

         for (Object o : ClientRef.cb.getGlobalSettings().method_50()) {
            String[] var4 = (String[])o;
            this.servers.add(new ServerData(true, var4[0], var4[1]));
         }

         for (int var6x = 0; var6x < var2.tagCount(); var6x++) {
            this.servers.add(ServerData.getServerDataFromNBTCompound(var2.getCompoundTagAt(var6x)));
         }
      } catch (Exception var62) {
         logger.error("Couldn't load server list", var62);
      }
   }

   public void saveServerList() {
      try {
         NBTTagList var1 = new NBTTagList();

         for (ServerData var3 : (Iterable<ServerData>)(Iterable)this.servers) {
            if (!var3.lanServer) {
               var1.appendTag(var3.getNBTCompound());
            }
         }

         NBTTagCompound var5 = new NBTTagCompound();
         var5.setTag("servers", var1);
         CompressedStreamTools.safeWrite(var5, new File(this.mc.mcDataDir, "servers.dat"));
      } catch (Exception var41) {
         logger.error("Couldn't save server list", var41);
      }
   }

   public ServerData getServerData(int par1) {
      return (ServerData)this.servers.get(par1);
   }

   public void removeServerData(int par1) {
      try {
         this.servers.remove(par1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public void addServerData(ServerData par1) {
      this.servers.add(par1);
   }

   public int countServers() {
      return this.servers.size();
   }

   public void swapServers(int par1, int par2) {
      ServerData var3 = this.getServerData(par2);
      ServerData var4 = this.getServerData(par1);
      if (!var3.lanServer && !var4.lanServer) {
         this.servers.set(par1, var3);
         this.servers.set(par2, var4);
         this.saveServerList();
      }
   }

   public void func_147413_a(int par1, ServerData par2) {
      par1 -= ClientRef.cb.getGlobalSettings().method_50().size();
      this.servers.set(par1, par2);
   }

   public static void func_147414_b(ServerData par1) {
      ServerList var1 = new ServerList(Minecraft.getMinecraft());
      var1.loadServerList();

      for (int var2 = 0; var2 < var1.countServers(); var2++) {
         ServerData var3 = var1.getServerData(var2);
         if (var3.serverName.equals(par1.serverName) && var3.serverIP.equals(par1.serverIP)) {
            var1.func_147413_a(var2, par1);
            break;
         }
      }

      var1.saveServerList();
   }
}
