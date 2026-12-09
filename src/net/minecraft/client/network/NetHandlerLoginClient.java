package net.minecraft.client.network;

import com.cheatbreaker.client.CheatBreaker;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.math.BigInteger;
import java.security.PublicKey;
import java.util.UUID;
import javax.crypto.SecretKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.login.INetHandlerLoginClient;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.network.login.server.S01PacketEncryptionRequest;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerLoginClient implements INetHandlerLoginClient {
   private static final Logger logger = LogManager.getLogger();
   private final Minecraft field_147394_b;
   private final GuiScreen field_147395_c;
   private final NetworkManager field_147393_d;

   public NetHandlerLoginClient(NetworkManager par1, Minecraft par2, GuiScreen par3) {
      this.field_147393_d = par1;
      this.field_147394_b = par2;
      this.field_147395_c = par3;
   }

   @Override
   public void handleEncryptionRequest(S01PacketEncryptionRequest packetIn) {
      final SecretKey var2 = CryptManager.createNewSharedKey();
      String var3 = packetIn.func_149609_c();
      PublicKey var4 = packetIn.func_149608_d();
      String var5 = new BigInteger(CryptManager.getServerIdHash(var3, var4, var2)).toString(16);
      boolean var6 = this.field_147394_b.getCurrentServerData() == null || !this.field_147394_b.getCurrentServerData().isLanServer();

      try {
         this.func_147391_c().joinServer(this.field_147394_b.getSession().getProfile(), this.field_147394_b.getSession().getToken(), var5);
      } catch (AuthenticationUnavailableException var8) {
         logger.warn("Session service unavailable while joining server: " + var8.getMessage());
         if (var6) {
            this.field_147393_d
               .closeChannel(
                  new ChatComponentTranslation("disconnect.loginFailedInfo", new ChatComponentTranslation("disconnect.loginFailedInfo.serversUnavailable"))
               );
            return;
         }
      } catch (InvalidCredentialsException var9) {
         logger.warn("Session rejected while joining server: " + var9.getMessage());
         if (var6) {
            this.field_147393_d
               .closeChannel(
                  new ChatComponentTranslation("disconnect.loginFailedInfo", new ChatComponentTranslation("disconnect.loginFailedInfo.invalidSession"))
               );
            return;
         }
      } catch (AuthenticationException var10) {
         logger.warn("Session validation failed while joining server: " + var10.getMessage());
         if (var6) {
            this.field_147393_d.closeChannel(new ChatComponentTranslation("disconnect.loginFailedInfo", var10.getMessage()));
            return;
         }
      }

      this.field_147393_d.scheduleOutboundPacket(new C01PacketEncryptionResponse(var2, var4, packetIn.func_149607_e()), new GenericFutureListener() {
         @Override
         public void operationComplete(Future p_operationComplete_1_) {
            NetHandlerLoginClient.this.field_147393_d.enableEncryption(var2);
         }
      });
   }

   private MinecraftSessionService func_147391_c() {
      return new YggdrasilAuthenticationService(this.field_147394_b.getProxy(), UUID.randomUUID().toString()).createMinecraftSessionService();
   }

   @Override
   public void handleLoginSuccess(S02PacketLoginSuccess packetIn) {
      this.field_147393_d.setConnectionState(EnumConnectionState.PLAY);
   }

   @Override
   public void onDisconnect(IChatComponent reason) {
      if (reason.getUnformattedText().equals("Failed to Login : Invalid session (Try restarting your game)")
         && CheatBreaker.getInstance().sessions.contains(Minecraft.getMinecraft().getSession())) {
         CheatBreaker.getInstance().sessions.remove(Minecraft.getMinecraft().getSession());
      }

      this.field_147394_b.displayGuiScreen(new GuiDisconnected(this.field_147395_c, "connect.failed", reason));
   }

   @Override
   public void onConnectionStateTransition(EnumConnectionState oldState, EnumConnectionState newState) {
      logger.debug("Switching protocol from " + oldState + " to " + newState);
      if (newState == EnumConnectionState.PLAY) {
         this.field_147393_d.setNetHandler(new NetHandlerPlayClient(this.field_147394_b, this.field_147395_c, this.field_147393_d));
      }
   }

   @Override
   public void onNetworkTick() {
   }

   @Override
   public void handleDisconnect(S00PacketDisconnect packetIn) {
      this.field_147393_d.closeChannel(packetIn.func_149603_c());
   }
}
