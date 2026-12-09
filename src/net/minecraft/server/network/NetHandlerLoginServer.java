package net.minecraft.server.network;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.login.INetHandlerLoginServer;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.network.login.server.S01PacketEncryptionRequest;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerLoginServer implements INetHandlerLoginServer {
   private static final AtomicInteger AUTHENTICATOR_THREAD_ID = new AtomicInteger(0);
   private static final Logger logger = LogManager.getLogger();
   private static final Random RANDOM = new Random();
   private final byte[] field_147330_e = new byte[4];
   private final MinecraftServer server;
   public final NetworkManager networkManager;
   private NetHandlerLoginServer.LoginState currentLoginState = NetHandlerLoginServer.LoginState.HELLO;
   private int connectionTimer;
   public GameProfile loginGameProfile;
   private String serverId = "";
   private SecretKey secretKey;

   public NetHandlerLoginServer(MinecraftServer par1, NetworkManager par2) {
      this.server = par1;
      this.networkManager = par2;
      RANDOM.nextBytes(this.field_147330_e);
   }

   @Override
   public void onNetworkTick() {
      if (this.currentLoginState == NetHandlerLoginServer.LoginState.READY_TO_ACCEPT) {
         this.func_147326_c();
      }

      if (this.connectionTimer++ == 600) {
         this.closeConnection("Took too long to log in");
      }
   }

   public void closeConnection(String reason) {
      try {
         logger.info("Disconnecting " + this.func_147317_d() + ": " + reason);
         ChatComponentText var2 = new ChatComponentText(reason);
         this.networkManager.scheduleOutboundPacket(new S00PacketDisconnect(var2));
         this.networkManager.closeChannel(var2);
      } catch (Exception var3) {
         logger.error("Error whilst disconnecting player", var3);
      }
   }

   public void func_147326_c() {
      if (!this.loginGameProfile.isComplete()) {
         this.loginGameProfile = this.getOfflineProfile(this.loginGameProfile);
      }

      String var1 = this.server.getConfigurationManager().allowUserToConnect(this.networkManager.getRemoteAddress(), this.loginGameProfile);
      if (var1 != null) {
         this.closeConnection(var1);
      } else {
         this.currentLoginState = NetHandlerLoginServer.LoginState.ACCEPTED;
         this.networkManager.scheduleOutboundPacket(new S02PacketLoginSuccess(this.loginGameProfile));
         this.server
            .getConfigurationManager()
            .initializeConnectionToPlayer(this.networkManager, this.server.getConfigurationManager().createPlayerForUser(this.loginGameProfile));
      }
   }

   @Override
   public void onDisconnect(IChatComponent reason) {
      logger.info(this.func_147317_d() + " lost connection: " + reason.getUnformattedText());
   }

   public String func_147317_d() {
      return this.loginGameProfile != null
         ? this.loginGameProfile.toString() + " (" + this.networkManager.getRemoteAddress().toString() + ")"
         : String.valueOf(this.networkManager.getRemoteAddress());
   }

   @Override
   public void onConnectionStateTransition(EnumConnectionState oldState, EnumConnectionState newState) {
      Validate.validState(
         this.currentLoginState == NetHandlerLoginServer.LoginState.ACCEPTED || this.currentLoginState == NetHandlerLoginServer.LoginState.HELLO,
         "Unexpected change in protocol"
      );
      Validate.validState(newState == EnumConnectionState.PLAY || newState == EnumConnectionState.LOGIN, "Unexpected protocol " + newState);
   }

   @Override
   public void processLoginStart(C00PacketLoginStart packetIn) {
      Validate.validState(this.currentLoginState == NetHandlerLoginServer.LoginState.HELLO, "Unexpected hello packet");
      this.loginGameProfile = packetIn.getProfile();
      if (this.server.isServerInOnlineMode() && !this.networkManager.isLocalChannel()) {
         this.currentLoginState = NetHandlerLoginServer.LoginState.KEY;
         this.networkManager.scheduleOutboundPacket(new S01PacketEncryptionRequest(this.serverId, this.server.getKeyPair().getPublic(), this.field_147330_e));
      } else {
         this.currentLoginState = NetHandlerLoginServer.LoginState.READY_TO_ACCEPT;
      }
   }

   @Override
   public void processEncryptionResponse(C01PacketEncryptionResponse packetIn) {
      Validate.validState(this.currentLoginState == NetHandlerLoginServer.LoginState.KEY, "Unexpected key packet");
      PrivateKey var2 = this.server.getKeyPair().getPrivate();
      if (!Arrays.equals(this.field_147330_e, packetIn.func_149299_b(var2))) {
         throw new IllegalStateException("Invalid nonce!");
      } else {
         this.secretKey = packetIn.func_149300_a(var2);
         this.currentLoginState = NetHandlerLoginServer.LoginState.AUTHENTICATING;
         this.networkManager.enableEncryption(this.secretKey);
         (new Thread("User Authenticator #" + AUTHENTICATOR_THREAD_ID.incrementAndGet()) {
               @Override
               public void run() {
                  GameProfile var1 = NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this);

                  try {
                     String var2 = new BigInteger(
                           CryptManager.getServerIdHash(
                              NetHandlerLoginServer.lIIIIIIIIIlIllIIllIlIIlIl(NetHandlerLoginServer.this),
                              NetHandlerLoginServer.IlllIIIlIlllIllIlIIlllIlI(NetHandlerLoginServer.this).getKeyPair().getPublic(),
                              NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl(NetHandlerLoginServer.this)
                           )
                        )
                        .toString(16);
                     NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(
                        NetHandlerLoginServer.this,
                        NetHandlerLoginServer.IlllIIIlIlllIllIlIIlllIlI(NetHandlerLoginServer.this)
                           .getMinecraftSessionService()
                           .hasJoinedServer(new GameProfile((UUID)null, var1.getName()), var2)
                     );
                     if (NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this) != null) {
                        NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl()
                           .info(
                              "UUID of player "
                                 + NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this).getName()
                                 + " is "
                                 + NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this).getId()
                           );
                        NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this, NetHandlerLoginServer.LoginState.READY_TO_ACCEPT);
                     } else if (NetHandlerLoginServer.IlllIIIlIlllIllIlIIlllIlI(NetHandlerLoginServer.this).isSinglePlayer()) {
                        NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl().warn("Failed to verify username but will let them in anyway!");
                        NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this, NetHandlerLoginServer.this.getOfflineProfile(var1));
                        NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this, NetHandlerLoginServer.LoginState.READY_TO_ACCEPT);
                     } else {
                        NetHandlerLoginServer.this.closeConnection("Failed to verify username!");
                        NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl()
                           .error(
                              "Username '"
                                 + NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this).getName()
                                 + "' tried to join with an invalid session"
                           );
                     }
                  } catch (AuthenticationUnavailableException var3) {
                     if (NetHandlerLoginServer.IlllIIIlIlllIllIlIIlllIlI(NetHandlerLoginServer.this).isSinglePlayer()) {
                        NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl().warn("Authentication servers are down but will let them in anyway!");
                        NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this, NetHandlerLoginServer.this.getOfflineProfile(var1));
                        NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer.this, NetHandlerLoginServer.LoginState.READY_TO_ACCEPT);
                     } else {
                        NetHandlerLoginServer.this.closeConnection("Authentication servers are down. Please try again later, sorry!");
                        NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl().error("Couldn't verify username because servers are unavailable");
                     }
                  }
               }
            })
            .start();
      }
   }

   public GameProfile getOfflineProfile(GameProfile original) {
      UUID var2 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + original.getName()).getBytes(Charsets.UTF_8));
      return new GameProfile(var2, original.getName());
   }

   public static Logger IIIIllIlIIIllIlllIlllllIl() {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl()Lorg/apache/logging/log4j/Logger;"
      );
   }

   public static SecretKey IIIIllIlIIIllIlllIlllllIl(NetHandlerLoginServer var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.IIIIllIlIIIllIlllIlllllIl(Lnet/minecraft/server/network/NetHandlerLoginServer;)Ljavax/crypto/SecretKey;"
      );
   }

   public static MinecraftServer IlllIIIlIlllIllIlIIlllIlI(NetHandlerLoginServer var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.IlllIIIlIlllIllIlIIlllIlI(Lnet/minecraft/server/network/NetHandlerLoginServer;)Lnet/minecraft/server/MinecraftServer;"
      );
   }

   public static String lIIIIIIIIIlIllIIllIlIIlIl(NetHandlerLoginServer var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.lIIIIIIIIIlIllIIllIlIIlIl(Lnet/minecraft/server/network/NetHandlerLoginServer;)Ljava/lang/String;"
      );
   }

   public static GameProfile lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(Lnet/minecraft/server/network/NetHandlerLoginServer;)Lcom/mojang/authlib/GameProfile;"
      );
   }

   public static GameProfile lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer var0, GameProfile var1) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(Lnet/minecraft/server/network/NetHandlerLoginServer;Lcom/mojang/authlib/GameProfile;)Lcom/mojang/authlib/GameProfile;"
      );
   }

   public static NetHandlerLoginServer.LoginState lIIIIlIIllIIlIIlIIIlIIllI(NetHandlerLoginServer var0, NetHandlerLoginServer.LoginState var1) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.server.network.NetHandlerLoginServer.lIIIIlIIllIIlIIlIIIlIIllI(Lnet/minecraft/server/network/NetHandlerLoginServer;Lnet/minecraft/server/network/NetHandlerLoginServer$LoginState;)Lnet/minecraft/server/network/NetHandlerLoginServer$LoginState;"
      );
   }

   public static enum LoginState {
      HELLO("HELLO", 0),
      KEY("KEY", 1),
      AUTHENTICATING("AUTHENTICATING", 2),
      READY_TO_ACCEPT("READY_TO_ACCEPT", 3),
      ACCEPTED("ACCEPTED", 4);

      private static final NetHandlerLoginServer.LoginState[] $VALUES = new NetHandlerLoginServer.LoginState[]{
         HELLO, KEY, AUTHENTICATING, READY_TO_ACCEPT, ACCEPTED
      };
      private static final NetHandlerLoginServer.LoginState[] $VALUES_2 = new NetHandlerLoginServer.LoginState[]{
         HELLO, KEY, AUTHENTICATING, READY_TO_ACCEPT, ACCEPTED
      };

      private LoginState(String par3, int par4) {
      }
   }
}
