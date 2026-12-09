package net.minecraft.client.multiplayer;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiConnecting extends GuiScreen {
   private static final AtomicInteger CONNECTION_ID = new AtomicInteger(0);
   private static final Logger logger = LogManager.getLogger();
   private NetworkManager networkManager;
   private boolean cancel;
   private final GuiScreen previousGuiScreen;
   private static OldServerPinger oldServerPinger = new OldServerPinger();

   public GuiConnecting(GuiScreen par1, Minecraft par2, ServerData par3) {
      this.mc = par2;
      this.previousGuiScreen = par1;
      ServerAddress var4 = ServerAddress.func_78860_a(par3.serverIP);
      par2.loadWorld((WorldClient)null);
      par2.setServerData(par3);
      this.connect(var4.getIP(), var4.getPort());
   }

   public GuiConnecting(GuiScreen par1, Minecraft par2, String par3, int par4) {
      this.mc = par2;
      this.previousGuiScreen = par1;
      par2.loadWorld((WorldClient)null);
      this.connect(par3, par4);
   }

   private void connect(final String ip, final int port) {
      logger.info("Connecting to " + ip + ", " + port);
      (new Thread("Server Connector #" + CONNECTION_ID.incrementAndGet()) {
            @Override
            public void run() {
               InetAddress var1 = null;

               try {
                  if (GuiConnecting.this.cancel) {
                     return;
                  }

                  var1 = InetAddress.getByName(ip);
                  ServerData serverData = Minecraft.getMinecraft().currentServerData;
                  if (serverData != null) {
                     serverData.populationInfo_2 = var1.getHostAddress();
                     serverData.field_882 = port;
                     serverData.lanServer_2 = false;
                     try {
                        GuiConnecting.method_45().ping(serverData);
                     } catch (Throwable pingFailure) {
                        logger.warn("Server status ping failed; continuing with login", pingFailure);
                     }

                     // Status packets are cosmetic. Never block the real login
                     // forever because a server does not answer a MOTD ping.
                     long pingDeadline = System.currentTimeMillis() + 2000L;
                     while (!serverData.lanServer_2 && System.currentTimeMillis() < pingDeadline) {
                        if (GuiConnecting.this.cancel) {
                           return;
                        }

                        try {
                           Thread.sleep(50L);
                        } catch (InterruptedException interrupted) {
                           Thread.currentThread().interrupt();
                           break;
                        }
                     }

                     if (!serverData.lanServer_2) {
                        logger.info("Server status unavailable for " + ip + ":" + port + "; continuing with login");
                     }
                  } else {
                     logger.info("No ServerData for server ping; continuing with login");
                  }

                  if (GuiConnecting.this.cancel) {
                     return;
                  }

                  int protocol = serverData != null && serverData.version == -1332 ? -1332 : 5;
                  GuiConnecting.this.networkManager = NetworkManager.provideLanClient(var1, port);
                  GuiConnecting.this.networkManager
                     .setNetHandler(
                        new NetHandlerLoginClient(
                           GuiConnecting.this.networkManager, GuiConnecting.method_47(GuiConnecting.this), GuiConnecting.this.previousGuiScreen
                        )
                     );
                  GuiConnecting.this.networkManager
                     .scheduleOutboundPacket(
                        new C00Handshake(protocol, ip, port, EnumConnectionState.LOGIN)
                     );
                  GuiConnecting.this.networkManager
                     .scheduleOutboundPacket(new C00PacketLoginStart(GuiConnecting.method_43(GuiConnecting.this).getSession().getProfile()));
               } catch (UnknownHostException var6) {
                  if (GuiConnecting.this.cancel) {
                     return;
                  }

                  GuiConnecting.logger.error("Couldn't connect to server", var6);
                  GuiConnecting.method_46(GuiConnecting.this)
                     .displayGuiScreen(
                        new GuiDisconnected(
                           GuiConnecting.this.previousGuiScreen, "connect.failed", new ChatComponentTranslation("disconnect.genericReason", "Unknown host")
                        )
                     );
               } catch (Exception var7) {
                  if (GuiConnecting.this.cancel) {
                     return;
                  }

                  GuiConnecting.logger.error("Couldn't connect to server", var7);
                  String var3 = var7.toString();
                  if (var1 != null) {
                     String var4 = var1.toString() + ":" + port;
                     var3 = var3.replaceAll(var4, "");
                  }

                  GuiConnecting.method_44(GuiConnecting.this)
                     .displayGuiScreen(
                        new GuiDisconnected(
                           GuiConnecting.this.previousGuiScreen, "connect.failed", new ChatComponentTranslation("disconnect.genericReason", var3)
                        )
                     );
               }
            }
         })
         .start();
   }

   @Override
   public void updateScreen() {
      if (this.networkManager != null) {
         if (this.networkManager.isChannelOpen()) {
            this.networkManager.processReceivedPackets();
         } else if (this.networkManager.getExitMessage() != null) {
            this.networkManager.getNetHandler().onDisconnect(this.networkManager.getExitMessage());
         }
      }
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
   }

   @Override
   public void s_() {
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2 + 50, I18n.format("gui.cancel")));
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         this.cancel = true;
         if (this.networkManager != null) {
            this.networkManager.closeChannel(new ChatComponentText("Aborted"));
         }

         this.mc.displayGuiScreen(this.previousGuiScreen);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      if (this.networkManager == null) {
         this.drawCenteredString(this.fontRendererObj, I18n.format("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215);
      } else {
         this.drawCenteredString(this.fontRendererObj, I18n.format("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public static OldServerPinger method_45() {
      return oldServerPinger;
   }

   public static Minecraft method_47(GuiConnecting var0) {
      return var0.mc;
   }

   public static Minecraft method_43(GuiConnecting var0) {
      return var0.mc;
   }

   public static Minecraft method_46(GuiConnecting var0) {
      return var0.mc;
   }

   public static Minecraft method_44(GuiConnecting var0) {
      return var0.mc;
   }
}
