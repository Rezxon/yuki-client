package net.minecraft.server.network;

import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.INetHandlerHandshakeServer;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class NetHandlerHandshakeTCP implements INetHandlerHandshakeServer {
   private final MinecraftServer server;
   private final NetworkManager networkManager;

   public NetHandlerHandshakeTCP(MinecraftServer par1, NetworkManager par2) {
      this.server = par1;
      this.networkManager = par2;
   }

   @Override
   public void processHandshake(C00Handshake packetIn) {
      switch (NetHandlerHandshakeTCP.SwitchEnumConnectionState.$SwitchMap$net$minecraft$network$EnumConnectionState[packetIn.getRequestedState().ordinal()]) {
         case 1:
            this.networkManager.setConnectionState(EnumConnectionState.LOGIN);
            if (packetIn.getProtocolVersion() > 5) {
               ChatComponentText var2 = new ChatComponentText("Outdated server! I'm still on 1.7.10");
               this.networkManager.scheduleOutboundPacket(new S00PacketDisconnect(var2));
               this.networkManager.closeChannel(var2);
            } else if (packetIn.getProtocolVersion() < 5) {
               ChatComponentText var3 = new ChatComponentText("Outdated client! Please use 1.7.10");
               this.networkManager.scheduleOutboundPacket(new S00PacketDisconnect(var3));
               this.networkManager.closeChannel(var3);
            } else {
               this.networkManager.setNetHandler(new NetHandlerLoginServer(this.server, this.networkManager));
            }
            break;
         case 2:
            this.networkManager.setConnectionState(EnumConnectionState.STATUS);
            this.networkManager.setNetHandler(new NetHandlerStatusServer(this.server, this.networkManager));
            break;
         default:
            throw new UnsupportedOperationException("Invalid intention " + packetIn.getRequestedState());
      }
   }

   @Override
   public void onDisconnect(IChatComponent reason) {
   }

   @Override
   public void onConnectionStateTransition(EnumConnectionState oldState, EnumConnectionState newState) {
      if (newState != EnumConnectionState.LOGIN && newState != EnumConnectionState.STATUS) {
         throw new UnsupportedOperationException("Invalid state " + newState);
      }
   }

   @Override
   public void onNetworkTick() {
   }

   public static final class SwitchEnumConnectionState {
      public static final int[] $SwitchMap$net$minecraft$network$EnumConnectionState = new int[EnumConnectionState.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$network$EnumConnectionState[EnumConnectionState.LOGIN.ordinal()] = 1;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$network$EnumConnectionState[EnumConnectionState.STATUS.ordinal()] = 2;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
