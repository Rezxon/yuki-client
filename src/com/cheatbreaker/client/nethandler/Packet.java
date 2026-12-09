package com.cheatbreaker.client.nethandler;

import com.cheatbreaker.client.nethandler.client.PacketClientVoice;
import com.cheatbreaker.client.nethandler.client.PacketVoiceChannelSwitch;
import com.cheatbreaker.client.nethandler.client.PacketVoiceMute;
import com.cheatbreaker.client.nethandler.server.PacketAddHologram;
import com.cheatbreaker.client.nethandler.server.PacketCooldown;
import com.cheatbreaker.client.nethandler.server.PacketDeleteVoiceChannel;
import com.cheatbreaker.client.nethandler.server.PacketNotification;
import com.cheatbreaker.client.nethandler.server.PacketOverrideNametags;
import com.cheatbreaker.client.nethandler.server.PacketRemoveHologram;
import com.cheatbreaker.client.nethandler.server.PacketServerRule;
import com.cheatbreaker.client.nethandler.server.PacketServerUpdate;
import com.cheatbreaker.client.nethandler.server.PacketStaffModState;
import com.cheatbreaker.client.nethandler.server.PacketTeammates;
import com.cheatbreaker.client.nethandler.server.PacketTitle;
import com.cheatbreaker.client.nethandler.server.PacketUpdateHologram;
import com.cheatbreaker.client.nethandler.server.PacketUpdateNametags;
import com.cheatbreaker.client.nethandler.server.PacketUpdateWorld;
import com.cheatbreaker.client.nethandler.server.PacketVoice;
import com.cheatbreaker.client.nethandler.server.PacketVoiceChannel;
import com.cheatbreaker.client.nethandler.server.PacketVoiceChannelUpdate;
import com.cheatbreaker.client.nethandler.server.PacketWorldBorder;
import com.cheatbreaker.client.nethandler.server.PacketWorldBorderRemove;
import com.cheatbreaker.client.nethandler.server.PacketWorldBorderUpdate;
import com.cheatbreaker.client.nethandler.shared.PacketAddWaypoint;
import com.cheatbreaker.client.nethandler.shared.PacketRemoveWaypoint;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import io.netty.buffer.Unpooled;
import java.io.IOException;

public abstract class Packet {
   private static final BiMap<Class<? extends Packet>, Integer> REGISTRY = HashBiMap.create();
   private Object attachment;

   public abstract void write(ByteBufWrapper var1) throws IOException;

   public abstract void read(ByteBufWrapper var1) throws IOException;

   public abstract void process(ICBNetHandler handler);

   public static Packet handle(ICBNetHandler netHandler, byte[] data) {
      return handle(netHandler, data, null);
   }

   public static Packet handle(ICBNetHandler netHandler, byte[] data, Object attachment) {
      ByteBufWrapper var3 = new ByteBufWrapper(Unpooled.wrappedBuffer(data));
      int var4 = var3.readVarInt();
      Class var5 = REGISTRY.inverse().get(Integer.valueOf(var4));
      if (var5 != null) {
         try {
            Packet var6 = (Packet)var5.newInstance();
            if (attachment != null) {
               var6.attach(attachment);
            }

            var6.read(var3);
            return var6;
         } catch (InstantiationException | IllegalAccessException | IOException var7) {
            var7.printStackTrace();
         }
      }

      return null;
   }

   public static byte[] getPacketData(Packet packet) {
      ByteBufWrapper var1 = new ByteBufWrapper(Unpooled.buffer());
      var1.writeVarInt(REGISTRY.get(packet.getClass()));

      try {
         packet.write(var1);
      } catch (IOException var3) {
         var3.printStackTrace();
      }

      return var1.buf().array();
   }

   private static void addPacket(int id, Class<? extends Packet> clazz) {
      if (REGISTRY.containsKey(clazz)) {
         throw new IllegalArgumentException("Duplicate packet class (" + clazz.getSimpleName() + "), already used by " + REGISTRY.get(clazz));
      } else if (REGISTRY.containsValue(Integer.valueOf(id))) {
         throw new IllegalArgumentException("Duplicate packet ID (" + id + "), already used by" + REGISTRY.inverse().get(Integer.valueOf(id)).getSimpleName());
      } else {
         REGISTRY.put(clazz, id);
      }
   }

   public void writeBlob(ByteBufWrapper b, byte[] bytes) {
      b.buf().writeShort(bytes.length);
      b.buf().writeBytes(bytes);
   }

   public byte[] readBlob(ByteBufWrapper b) {
      short var2 = b.buf().readShort();
      if (var2 < 0) {
         System.out.println("Key was smaller than nothing!  Weird key!");
         return null;
      } else {
         byte[] var3 = new byte[var2];
         b.buf().readBytes(var3);
         return var3;
      }
   }

   public void attach(Object obj) {
      this.attachment = obj;
   }

   public Object getAttachment() {
      return this.attachment;
   }

   static {
      addPacket(0, PacketAddWaypoint.class);
      addPacket(2, PacketRemoveWaypoint.class);
      addPacket(3, PacketCooldown.class);
      addPacket(4, PacketNotification.class);
      addPacket(5, PacketStaffModState.class);
      addPacket(6, PacketUpdateNametags.class);
      addPacket(7, PacketTeammates.class);
      addPacket(8, PacketOverrideNametags.class);
      addPacket(9, PacketAddHologram.class);
      addPacket(10, PacketUpdateHologram.class);
      addPacket(11, PacketRemoveHologram.class);
      addPacket(12, PacketTitle.class);
      addPacket(14, PacketServerRule.class);
      addPacket(15, PacketClientVoice.class);
      addPacket(16, PacketVoice.class);
      addPacket(17, PacketVoiceChannel.class);
      addPacket(18, PacketVoiceChannelUpdate.class);
      addPacket(19, PacketVoiceChannelSwitch.class);
      addPacket(20, PacketVoiceMute.class);
      addPacket(21, PacketDeleteVoiceChannel.class);
      addPacket(23, PacketUpdateWorld.class);
      addPacket(24, PacketServerUpdate.class);
      addPacket(25, PacketWorldBorder.class);
      addPacket(26, PacketWorldBorderUpdate.class);
      addPacket(27, PacketWorldBorderRemove.class);
   }
}
