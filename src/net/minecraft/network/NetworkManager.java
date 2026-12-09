package net.minecraft.network;

import com.cheatbreaker.client.nethandler.CBOutboundChannel;
import com.cheatbreaker.client.network.CBInboundChannel;
import com.cheatbreaker.client.network.CheatBreakerPingHandler;
import com.cheatbreaker.client.network.messages.Message;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.GenericFutureListener;
import io.netty.util.concurrent.ScheduledFuture;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.crypto.SecretKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.CryptManager;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MessageDeserializer;
import net.minecraft.util.MessageDeserializer2;
import net.minecraft.util.MessageSerializer;
import net.minecraft.util.MessageSerializer2;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class NetworkManager extends SimpleChannelInboundHandler {
   private static final Logger logger = LogManager.getLogger();
   public static final Marker logMarkerPackets = MarkerManager.getMarker("NETWORK");
   public static final Marker logMarkerPackets_2 = MarkerManager.getMarker("NETWORK_PACKETS", logMarkerPackets);
   public static final Marker logMarkerNetwork = MarkerManager.getMarker("NETWORK_STAT", logMarkerPackets);
   public static final AttributeKey attrKeyReceivable = new AttributeKey("protocol");
   public static final AttributeKey attrKeySendable = new AttributeKey("receivable_packets");
   public static final AttributeKey attrKeyConnectionState = new AttributeKey("sendable_packets");
   public static final NioEventLoopGroup eventLoops = new NioEventLoopGroup(
      0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build()
   );
   public static final NetworkStatistics STATISTICS = new NetworkStatistics();
   private final boolean isClientSide;
   private final Queue receivedPacketsQueue = Queues.newConcurrentLinkedQueue();
   private final Queue outboundPacketsQueue = Queues.newConcurrentLinkedQueue();
   private Channel channel;
   private SocketAddress socketAddress;
   private INetHandler packetListener;
   private EnumConnectionState connectionState;
   private IChatComponent terminationReason;
   private boolean isEncrypted;
   private CBOutboundChannel CBOutboundChannel;
   private ScheduledFuture scheduledFuture;
   public Set set = ImmutableSet.of(
      "7471b8e8-27c2-4354-a7d2-bd6a82dc00a0",
      "f11c7e0b-85e6-4b4b-afbf-e6cda9f531e5",
      "6c430f5f-2742-4b73-8850-b19bc561902a",
      "1d8fdd3d-4099-4eda-a06c-66ebca67970a",
      "401202a3-0102-4ed8-979a-e5d4832c8a9b",
      "ef1d2c32-a234-4fd8-b116-299221c1ec92"
   );

   public NetworkManager(boolean par1) {
      this.isClientSide = par1;
   }

   @Override
   public void channelActive(ChannelHandlerContext p_channelActive_1_) throws Exception {
      super.channelActive(p_channelActive_1_);
      this.channel = p_channelActive_1_.channel();
      this.socketAddress = this.channel.remoteAddress();
      this.setConnectionState(EnumConnectionState.HANDSHAKING);
   }

   public void setConnectionState(EnumConnectionState newState) {
      this.connectionState = (EnumConnectionState)this.channel.<EnumConnectionState>attr(attrKeyReceivable).getAndSet(newState);
      this.channel.<BiMap>attr(attrKeySendable).set(newState.func_150757_a(this.isClientSide));
      this.channel.<BiMap>attr(attrKeyConnectionState).set(newState.func_150754_b(this.isClientSide));
      this.channel.config().setAutoRead(true);
      logger.debug("Enabled auto read");
   }

   @Override
   public void channelInactive(ChannelHandlerContext p_channelInactive_1_) {
      this.closeChannel(new ChatComponentTranslation("disconnect.endOfStream"));
   }

   @Override
   public void exceptionCaught(ChannelHandlerContext p_exceptionCaught_1_, Throwable p_exceptionCaught_2_) {
      ChatComponentTranslation var3;
      if (p_exceptionCaught_2_ instanceof TimeoutException) {
         var3 = new ChatComponentTranslation("disconnect.timeout");
      } else {
         var3 = new ChatComponentTranslation("disconnect.genericReason", "Internal Exception: " + p_exceptionCaught_2_);
      }

      this.closeChannel(var3);
   }

   public void channelRead0(ChannelHandlerContext p_channelRead0_1_, Packet p_channelRead0_2_) {
      if (this.channel.isOpen()) {
         try {
            if (p_channelRead0_2_ instanceof S01PacketJoinGame
               && !Minecraft.getMinecraft().isJava64bit()
               && Minecraft.getMinecraft().currentServerData.isCheatBreaker()) {
               try {
                  byte[] var3 = Message.b;
                  if (var3 != null && var3.length > 0) {
                     this.channel.writeAndFlush(new C17PacketCustomPayload(ClientRef.cb.getPluginBinaryChannel(), var3));
                  }
               } catch (UnsatisfiedLinkError var4) {
               }
            }
         } catch (Exception var5) {
            var5.printStackTrace();
         }

         if (p_channelRead0_2_.hasPriority()) {
            p_channelRead0_2_.processPacket(this.packetListener);
         } else {
            this.receivedPacketsQueue.add(p_channelRead0_2_);
         }
      }
   }

   public void setNetHandler(INetHandler handler) {
      Validate.notNull(handler, "packetListener");
      logger.debug("Set listener of {} to {}", this, handler);
      this.packetListener = handler;
   }

   public void scheduleOutboundPacket(Packet inPacket, GenericFutureListener... futureListeners) {
      if (this.channel != null && this.channel.isOpen()) {
         this.flushOutboundQueue();
         this.dispatchPacket(inPacket, futureListeners);
      } else {
         this.outboundPacketsQueue.add(new NetworkManager.InboundHandlerTuplePacketListener_2(inPacket, futureListeners));
      }
   }

   private void dispatchPacket(final Packet inPacket, final GenericFutureListener[] futureListeners) {
      final EnumConnectionState var3 = EnumConnectionState.getFromPacket(inPacket);
      final EnumConnectionState var4 = (EnumConnectionState)this.channel.<EnumConnectionState>attr(attrKeyReceivable).get();
      if (var4 != var3) {
         logger.debug("Disabled auto read");
         this.channel.config().setAutoRead(false);
      }

      if (this.channel.eventLoop().inEventLoop()) {
         if (var3 != var4) {
            this.setConnectionState(var3);
         }

         this.channel.writeAndFlush(inPacket).addListeners(futureListeners).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
      } else {
         this.channel.eventLoop().execute(new Runnable() {
            @Override
            public void run() {
               if (var3 != var4) {
                  NetworkManager.this.setConnectionState(var3);
               }

               NetworkManager.this.channel.writeAndFlush(inPacket).addListeners(futureListeners).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
            }
         });
      }
   }

   private void flushOutboundQueue() {
      if (this.channel != null && this.channel.isOpen()) {
         while (!this.outboundPacketsQueue.isEmpty()) {
            NetworkManager.InboundHandlerTuplePacketListener_2 var1 = (NetworkManager.InboundHandlerTuplePacketListener_2)this.outboundPacketsQueue.poll();
            this.dispatchPacket(var1.packet, var1.genericFutureListenerArray);
         }
      }
   }

   public void processReceivedPackets() {
      this.flushOutboundQueue();
      EnumConnectionState var1 = (EnumConnectionState)this.channel.<EnumConnectionState>attr(attrKeyReceivable).get();
      if (this.connectionState != var1) {
         if (this.connectionState != null) {
            this.packetListener.onConnectionStateTransition(this.connectionState, var1);
         }

         this.connectionState = var1;
      }

      if (this.packetListener != null) {
         for (int var2 = 1000; !this.receivedPacketsQueue.isEmpty() && var2 >= 0; var2--) {
            Packet var3 = (Packet)this.receivedPacketsQueue.poll();
            var3.processPacket(this.packetListener);
         }

         this.packetListener.onNetworkTick();
      }

      this.channel.flush();
   }

   public SocketAddress getRemoteAddress() {
      return this.socketAddress;
   }

   public void closeChannel(IChatComponent message) {
      if (this.channel.isOpen()) {
         if (this.scheduledFuture != null) {
            this.scheduledFuture.cancel(false);
         }

         this.channel.close();
         this.terminationReason = message;
      }
   }

   public boolean isLocalChannel() {
      return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
   }

   public static NetworkManager provideLanClient(InetAddress par1, int par2) {
      final NetworkManager var2 = new NetworkManager(true);
      new Bootstrap()
         .group(eventLoops)
         .handler(
            new ChannelInitializer() {
               @Override
               public void initChannel(Channel p_initChannel_1_) {
                  try {
                     p_initChannel_1_.config().setOption(ChannelOption.IP_TOS, 24);
                  } catch (ChannelException var4) {
                  }

                  try {
                     p_initChannel_1_.config().setOption(ChannelOption.TCP_NODELAY, true);
                  } catch (ChannelException var3) {
                  }

                  p_initChannel_1_.pipeline()
                     .addLast("timeout", new ReadTimeoutHandler(20))
                     .addLast("splitter", new MessageDeserializer2())
                     .addLast("decoder", new MessageDeserializer(NetworkManager.STATISTICS))
                     .addLast("prepender", new MessageSerializer2())
                     .addLast("encoder", new MessageSerializer(NetworkManager.STATISTICS))
                     .addLast("packet_handler", var2);
               }
            }
         )
         .channel(NioSocketChannel.class)
         .connect(par1, par2)
         .syncUninterruptibly();
      return var2;
   }

   public static NetworkManager provideLocalClient(SocketAddress par1) {
      final NetworkManager var1 = new NetworkManager(true);
      new Bootstrap().group(eventLoops).handler(new ChannelInitializer() {
         @Override
         public void initChannel(Channel p_initChannel_1_) {
            p_initChannel_1_.pipeline().addLast("packet_handler", var1);
         }
      }).channel(LocalChannel.class).connect(par1).syncUninterruptibly();
      return var1;
   }

   public void enableEncryption(SecretKey key) {
      this.channel.pipeline().addBefore("splitter", "decrypt", new NettyEncryptingDecoder(CryptManager.func_151229_a(2, key)));
      this.channel.pipeline().addBefore("prepender", "encrypt", new NettyEncryptingEncoder(CryptManager.func_151229_a(1, key)));
      if (Minecraft.getMinecraft().currentServerData.isCheatBreaker()) {
         String var2 = Minecraft.getMinecraft().getSession().getPlayerID();
         if (!this.set.contains(var2)) {
            try {
               MessageDigest var3 = MessageDigest.getInstance("SHA-512");
               var3.update(key.getEncoded());
               var3.update(EntityRenderer.class.getName().getBytes());
               var3.update(S12PacketEntityVelocity.class.getName().getBytes());
               var3.update(var2.getBytes());
               var3.update(Minecraft.getMinecraft().currentServerData.serverIP.getBytes());
               this.channel.writeAndFlush(new C17PacketCustomPayload("CB|INIT", var3.digest()));
               System.out.println("Sent CB|INIT");
            } catch (NoSuchAlgorithmException var4) {
            }
         }

         this.CBOutboundChannel = new CBOutboundChannel(key);
         this.channel.pipeline().addBefore("encoder", "cb-checksum-out", this.CBOutboundChannel);
         CBInboundChannel var5 = new CBInboundChannel(key);
         this.channel.pipeline().addAfter("splitter", "cb-checksum-in", var5);
         this.channel.pipeline().addAfter("decoder", "cb-checksum-verify", new CheatBreakerPingHandler(var5));
         this.scheduledFuture = this.channel.eventLoop().scheduleAtFixedRate(() -> {
            ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
            DataOutputStream outputStream = new DataOutputStream(arrayOutputStream);

            try {
               outputStream.writeInt((int)this.CBOutboundChannel.getLong3());
            } catch (IOException var4x) {
            }

            this.channel.writeAndFlush(new C17PacketCustomPayload("CB|PING", arrayOutputStream.toByteArray()));
         }, 1L, 5L, TimeUnit.SECONDS);
      }

      this.isEncrypted = true;
   }

   public boolean isChannelOpen() {
      return this.channel != null && this.channel.isOpen();
   }

   public INetHandler getNetHandler() {
      return this.packetListener;
   }

   public IChatComponent getExitMessage() {
      return this.terminationReason;
   }

   public void disableAutoRead() {
      this.channel.config().setAutoRead(false);
   }

   @Override
   public void channelRead0(ChannelHandlerContext p_channelRead0_1_, Object p_channelRead0_2_) {
      this.channelRead0(p_channelRead0_1_, (Packet)p_channelRead0_2_);
   }

   public Channel getChannel() {
      return this.channel;
   }

   public static class InboundHandlerTuplePacketListener {
      private final Packet packet;
      private final GenericFutureListener[] futureListeners;

      public InboundHandlerTuplePacketListener(Packet par1, GenericFutureListener... par2) {
         this.packet = par1;
         this.futureListeners = par2;
      }
   }

   static class InboundHandlerTuplePacketListener_2 {
      private final Packet packet;
      private final GenericFutureListener[] genericFutureListenerArray;

      public InboundHandlerTuplePacketListener_2(Packet var1, GenericFutureListener... var2) {
         this.packet = var1;
         this.genericFutureListenerArray = var2;
      }
   }
}
