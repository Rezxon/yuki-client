package net.minecraft.network;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.client.network.NetHandlerHandshakeMemory;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.NetHandlerHandshakeTCP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MessageDeserializer;
import net.minecraft.util.MessageDeserializer2;
import net.minecraft.util.MessageSerializer;
import net.minecraft.util.MessageSerializer2;
import net.minecraft.util.ReportedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetworkSystem {
   private static final Logger logger = LogManager.getLogger();
   private static final NioEventLoopGroup eventLoops = new NioEventLoopGroup(
      0, new ThreadFactoryBuilder().setNameFormat("Netty IO #%d").setDaemon(true).build()
   );
   private final MinecraftServer mcServer;
   public volatile boolean isAlive;
   private final List endpoints = Collections.synchronizedList(new ArrayList());
   private final List networkManagers = Collections.synchronizedList(new ArrayList());

   public NetworkSystem(MinecraftServer par1) {
      this.mcServer = par1;
      this.isAlive = true;
   }

   public void addLanEndpoint(InetAddress address, int port) throws IOException {
      List var4 = this.endpoints;
      synchronized (this.endpoints) {
         this.endpoints
            .add(
               new ServerBootstrap()
                  .channel(NioServerSocketChannel.class)
                  .childHandler(
                     new ChannelInitializer() {
                        @Override
                        public void initChannel(Channel p_initChannel_1_) {
                           try {
                              p_initChannel_1_.config().setOption(ChannelOption.IP_TOS, 24);
                           } catch (ChannelException var4) {
                           }

                           try {
                              p_initChannel_1_.config().setOption(ChannelOption.TCP_NODELAY, false);
                           } catch (ChannelException var3) {
                           }

                           p_initChannel_1_.pipeline()
                              .addLast("timeout", new ReadTimeoutHandler(30))
                              .addLast("legacy_query", new PingResponseHandler(NetworkSystem.this))
                              .addLast("splitter", new MessageDeserializer2())
                              .addLast("decoder", new MessageDeserializer(NetworkManager.STATISTICS))
                              .addLast("prepender", new MessageSerializer2())
                              .addLast("encoder", new MessageSerializer(NetworkManager.STATISTICS));
                           NetworkManager var2 = new NetworkManager(false);
                           NetworkSystem.this.networkManagers.add(var2);
                           p_initChannel_1_.pipeline().addLast("packet_handler", var2);
                           var2.setNetHandler(new NetHandlerHandshakeTCP(NetworkSystem.this.mcServer, var2));
                        }
                     }
                  )
                  .group(eventLoops)
                  .localAddress(address, port)
                  .bind()
                  .syncUninterruptibly()
            );
      }
   }

   public SocketAddress addLocalEndpoint() {
      List var3 = this.endpoints;
      ChannelFuture var2;
      synchronized (this.endpoints) {
         var2 = new ServerBootstrap().channel(LocalServerChannel.class).childHandler(new ChannelInitializer() {
            @Override
            public void initChannel(Channel p_initChannel_1_) {
               NetworkManager var2 = new NetworkManager(false);
               var2.setNetHandler(new NetHandlerHandshakeMemory(NetworkSystem.this.mcServer, var2));
               NetworkSystem.this.networkManagers.add(var2);
               p_initChannel_1_.pipeline().addLast("packet_handler", var2);
            }
         }).group(eventLoops).localAddress(LocalAddress.ANY).bind().syncUninterruptibly();
         this.endpoints.add(var2);
      }

      return var2.channel().localAddress();
   }

   public void terminateEndpoints() {
      this.isAlive = false;

      for (ChannelFuture var2 : (Iterable<ChannelFuture>)(Iterable)this.endpoints) {
         var2.channel().close().syncUninterruptibly();
      }
   }

   public void networkTick() {
      List var2 = this.networkManagers;
      synchronized (this.networkManagers) {
         Iterator var3 = this.networkManagers.iterator();

         while (var3.hasNext()) {
            final NetworkManager var4 = (NetworkManager)var3.next();
            if (!var4.isChannelOpen()) {
               var3.remove();
               if (var4.getExitMessage() != null) {
                  var4.getNetHandler().onDisconnect(var4.getExitMessage());
               } else if (var4.getNetHandler() != null) {
                  var4.getNetHandler().onDisconnect(new ChatComponentText("Disconnected"));
               }
            } else {
               try {
                  var4.processReceivedPackets();
               } catch (Exception var9) {
                  if (var4.isLocalChannel()) {
                     CrashReport var11 = CrashReport.makeCrashReport(var9, "Ticking memory connection");
                     CrashReportCategory var7 = var11.makeCategory("Ticking connection");
                     var7.addCrashSectionCallable("Connection", new Callable() {
                        public String call() {
                           return var4.toString();
                        }
                     });
                     throw new ReportedException(var11);
                  }

                  logger.warn("Failed to handle packet for " + var4.getRemoteAddress(), var9);
                  final ChatComponentText var6 = new ChatComponentText("Internal server error");
                  var4.scheduleOutboundPacket(new S40PacketDisconnect(var6), new GenericFutureListener() {
                     @Override
                     public void operationComplete(Future p_operationComplete_1_) {
                        var4.closeChannel(var6);
                     }
                  });
                  var4.disableAutoRead();
               }
            }
         }
      }
   }

   public MinecraftServer getServer() {
      return this.mcServer;
   }
}
