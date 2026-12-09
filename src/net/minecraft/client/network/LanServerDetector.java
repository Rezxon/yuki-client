package net.minecraft.client.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LanServerDetector {
   private static final AtomicInteger field_148551_a = new AtomicInteger(0);
   private static final Logger logger = LogManager.getLogger();

   public static class LanServer {
      private String lanServerMotd;
      private String lanServerIpPort;
      private long timeLastSeen;

      public LanServer(String par1, String par2) {
         this.lanServerMotd = par1;
         this.lanServerIpPort = par2;
         this.timeLastSeen = Minecraft.getSystemTime();
      }

      public String getServerMotd() {
         return this.lanServerMotd;
      }

      public String getServerIpPort() {
         return this.lanServerIpPort;
      }

      public void updateLastSeen() {
         this.timeLastSeen = Minecraft.getSystemTime();
      }
   }

   public static class LanServerList {
      private ArrayList listOfLanServers = new ArrayList();
      public boolean wasUpdated;

      public synchronized boolean getWasUpdated() {
         return this.wasUpdated;
      }

      public synchronized void setWasNotUpdated() {
         this.wasUpdated = false;
      }

      public synchronized List getLanServers() {
         return Collections.unmodifiableList(this.listOfLanServers);
      }

      public synchronized void func_77551_a(String par1, InetAddress par2) {
         String var3 = ThreadLanServerPing.getMotdFromPingResponse(par1);
         String var4 = ThreadLanServerPing.getAdFromPingResponse(par1);
         if (var4 != null) {
            var4 = par2.getHostAddress() + ":" + var4;
            boolean var5 = false;

            for (LanServerDetector.LanServer var7 : (Iterable<LanServerDetector.LanServer>)(Iterable)this.listOfLanServers) {
               if (var7.getServerIpPort().equals(var4)) {
                  var7.updateLastSeen();
                  var5 = true;
                  break;
               }
            }

            if (!var5) {
               this.listOfLanServers.add(new LanServerDetector.LanServer(var3, var4));
               this.wasUpdated = true;
            }
         }
      }
   }

   public static class ThreadLanServerFind extends Thread {
      private final LanServerDetector.LanServerList localServerList;
      private final InetAddress broadcastAddress;
      private final MulticastSocket socket;

      public ThreadLanServerFind(LanServerDetector.LanServerList par1) throws IOException {
         super("LanServerDetector #" + LanServerDetector.field_148551_a.incrementAndGet());
         this.localServerList = par1;
         this.setDaemon(true);
         this.socket = new MulticastSocket(4445);
         this.broadcastAddress = InetAddress.getByName("224.0.2.60");
         this.socket.setSoTimeout(5000);
         this.socket.joinGroup(this.broadcastAddress);
      }

      @Override
      public void run() {
         byte[] var1 = new byte[1024];

         while (!this.isInterrupted()) {
            DatagramPacket var2 = new DatagramPacket(var1, var1.length);

            try {
               this.socket.receive(var2);
            } catch (SocketTimeoutException var5) {
               continue;
            } catch (IOException var6) {
               LanServerDetector.logger.error("Couldn't ping server", var6);
               break;
            }

            String var3 = new String(var2.getData(), var2.getOffset(), var2.getLength());
            LanServerDetector.logger.debug(var2.getAddress() + ": " + var3);
            this.localServerList.func_77551_a(var3, var2.getAddress());
         }

         try {
            this.socket.leaveGroup(this.broadcastAddress);
         } catch (IOException var4) {
         }

         this.socket.close();
      }
   }
}
