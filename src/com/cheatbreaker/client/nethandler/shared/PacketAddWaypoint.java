package com.cheatbreaker.client.nethandler.shared;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.google.common.base.Preconditions;
import java.io.IOException;

public class PacketAddWaypoint extends Packet {
   private String name;
   private String world;
   private int color;
   private int x;
   private int y;
   private int z;
   private boolean forced;
   private boolean visible;

   public PacketAddWaypoint() {
   }

   public PacketAddWaypoint(String name, String world, int color, int x, int y, int z, boolean forced, boolean visible) {
      this.name = Preconditions.checkNotNull(name, "name");
      this.world = Preconditions.checkNotNull(world, "world");
      this.color = color;
      this.x = x;
      this.y = y;
      this.z = z;
      this.forced = forced;
      this.visible = visible;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.name);
      buf.writeString(this.world);
      buf.buf().writeInt(this.color);
      buf.buf().writeInt(this.x);
      buf.buf().writeInt(this.y);
      buf.buf().writeInt(this.z);
      buf.buf().writeBoolean(this.forced);
      buf.buf().writeBoolean(this.visible);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.name = buf.readString();
      this.world = buf.readString();
      this.color = buf.buf().readInt();
      this.x = buf.buf().readInt();
      this.y = buf.buf().readInt();
      this.z = buf.buf().readInt();
      this.forced = buf.buf().readBoolean();
      this.visible = buf.buf().readBoolean();
   }

   @Override
   public void process(ICBNetHandler handler) {
      handler.handleAddWaypoint(this);
   }

   public String getName() {
      return this.name;
   }

   public String getWorld() {
      return this.world;
   }

   public int getColor() {
      return this.color;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public boolean isForced() {
      return this.forced;
   }

   public boolean isVisible() {
      return this.visible;
   }
}
