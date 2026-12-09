package net.minecraft.realms;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.status.INetHandlerStatusClient;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RealmsServerStatusPinger {
   private static final Logger LOGGER = LogManager.getLogger();
   private final List connections = Collections.synchronizedList(new ArrayList());

   public void pingServer(final String p_pingServer_1_, final ServerPing p_pingServer_2_) throws IOException {
      if (p_pingServer_1_ != null && !p_pingServer_1_.startsWith("0.0.0.0") && !p_pingServer_1_.isEmpty()) {
         RealmsServerAddress var3 = RealmsServerAddress.parseString(p_pingServer_1_);
         final NetworkManager var4 = NetworkManager.provideLanClient(InetAddress.getByName(var3.getHost()), var3.getPort());
         this.connections.add(var4);
         var4.setNetHandler(new INetHandlerStatusClient() {
            private boolean field_154345_e = false;

            @Override
            public void handleServerInfo(S00PacketServerInfo packetIn) {
               ServerStatusResponse var2 = packetIn.func_149294_c();
               if (var2.getPlayerCountData() != null) {
                  p_pingServer_2_.nrOfPlayers = String.valueOf(var2.getPlayerCountData().getOnlinePlayerCount());
               }

               var4.scheduleOutboundPacket(new C01PacketPing(Realms.currentTimeMillis()));
               this.field_154345_e = true;
            }

            @Override
            public void handlePong(S01PacketPong packetIn) {
               var4.closeChannel(new ChatComponentText("Finished"));
            }

            @Override
            public void onDisconnect(IChatComponent reason) {
               if (!this.field_154345_e) {
                  RealmsServerStatusPinger.LOGGER.error("Can't ping " + p_pingServer_1_ + ": " + reason.getUnformattedText());
               }
            }

            @Override
            public void onConnectionStateTransition(EnumConnectionState oldState, EnumConnectionState newState) {
               if (newState != EnumConnectionState.STATUS) {
                  throw new UnsupportedOperationException("Unexpected change in protocol to " + newState);
               }
            }

            @Override
            public void onNetworkTick() {
            }
         });

         try {
            var4.scheduleOutboundPacket(
               new C00Handshake(RealmsSharedConstants.NETWORK_PROTOCOL_VERSION, var3.getHost(), var3.getPort(), EnumConnectionState.STATUS)
            );
            var4.scheduleOutboundPacket(new C00PacketServerQuery());
         } catch (Throwable var6) {
            LOGGER.error(var6);
         }
      }
   }

   public void tick() {
      List var2 = this.connections;
      synchronized (this.connections) {
         Iterator var3 = this.connections.iterator();

         while (var3.hasNext()) {
            NetworkManager var4 = (NetworkManager)var3.next();
            if (var4.isChannelOpen()) {
               var4.processReceivedPackets();
            } else {
               var3.remove();
               if (var4.getExitMessage() != null) {
                  var4.getNetHandler().onDisconnect(var4.getExitMessage());
               }
            }
         }
      }
   }

   public void removeAll() {
      List var2 = this.connections;
      synchronized (this.connections) {
         Iterator var3 = this.connections.iterator();

         while (var3.hasNext()) {
            NetworkManager var4 = (NetworkManager)var3.next();
            if (var4.isChannelOpen()) {
               var3.remove();
               var4.closeChannel(new ChatComponentText("Cancelled"));
            }
         }
      }
   }
}
