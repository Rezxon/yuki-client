package net.minecraft.client.network;

import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.INetHandlerHandshakeServer;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.NetHandlerLoginServer;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.Validate;

public class NetHandlerHandshakeMemory implements INetHandlerHandshakeServer {
   private final MinecraftServer field_147385_a;
   private final NetworkManager field_147384_b;

   public NetHandlerHandshakeMemory(MinecraftServer par1, NetworkManager par2) {
      this.field_147385_a = par1;
      this.field_147384_b = par2;
   }

   @Override
   public void processHandshake(C00Handshake packetIn) {
      this.field_147384_b.setConnectionState(packetIn.getRequestedState());
   }

   @Override
   public void onDisconnect(IChatComponent reason) {
   }

   @Override
   public void onConnectionStateTransition(EnumConnectionState oldState, EnumConnectionState newState) {
      Validate.validState(newState == EnumConnectionState.LOGIN || newState == EnumConnectionState.STATUS, "Unexpected protocol " + newState);
      switch (NetHandlerHandshakeMemory.SwitchEnumConnectionState.$SwitchMap$net$minecraft$network$EnumConnectionState[newState.ordinal()]) {
         case 1:
            this.field_147384_b.setNetHandler(new NetHandlerLoginServer(this.field_147385_a, this.field_147384_b));
         default:
            return;
         case 2:
            throw new UnsupportedOperationException("NYI");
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
