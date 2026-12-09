package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C03PacketPlayer extends Packet {
   public double x;
   public double y;
   public double z;
   public double stance;
   public float yaw;
   public float pitch;
   public boolean field_149474_g;
   public boolean field_149480_h;
   public boolean rotating;

   public C03PacketPlayer() {
   }

   public C03PacketPlayer(boolean par1) {
      this.field_149474_g = par1;
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processPlayer(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149474_g = data.readUnsignedByte() != 0;
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_149474_g ? 1 : 0);
   }

   public double getPositionX() {
      return this.x;
   }

   public double getPositionY() {
      return this.y;
   }

   public double getPositionZ() {
      return this.z;
   }

   public double getStance() {
      return this.stance;
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public boolean func_149465_i() {
      return this.field_149474_g;
   }

   public boolean func_149466_j() {
      return this.field_149480_h;
   }

   public boolean getRotating() {
      return this.rotating;
   }

   public void func_149469_a(boolean par1) {
      this.field_149480_h = par1;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }

   public static class C04PacketPlayerPosition extends C03PacketPlayer {
      public C04PacketPlayerPosition() {
         this.field_149480_h = true;
      }

      public C04PacketPlayerPosition(double par1, double par2, double par3, double par4, boolean par5) {
         this.x = par1;
         this.y = par2;
         this.stance = par3;
         this.z = par4;
         this.field_149474_g = par5;
         this.field_149480_h = true;
      }

      @Override
      public void readPacketData(PacketBuffer data) throws IOException {
         this.x = data.readDouble();
         this.y = data.readDouble();
         this.stance = data.readDouble();
         this.z = data.readDouble();
         super.readPacketData(data);
      }

      @Override
      public void writePacketData(PacketBuffer data) throws IOException {
         data.writeDouble(this.x);
         data.writeDouble(this.y);
         data.writeDouble(this.stance);
         data.writeDouble(this.z);
         super.writePacketData(data);
      }

      @Override
      public void processPacket(INetHandler handler) {
         super.processPacket((INetHandlerPlayServer)handler);
      }
   }

   public static class C05PacketPlayerLook extends C03PacketPlayer {
      public C05PacketPlayerLook() {
         this.rotating = true;
      }

      public C05PacketPlayerLook(float par1, float par2, boolean par3) {
         this.yaw = par1;
         this.pitch = par2;
         this.field_149474_g = par3;
         this.rotating = true;
      }

      @Override
      public void readPacketData(PacketBuffer data) throws IOException {
         this.yaw = data.readFloat();
         this.pitch = data.readFloat();
         super.readPacketData(data);
      }

      @Override
      public void writePacketData(PacketBuffer data) throws IOException {
         data.writeFloat(this.yaw);
         data.writeFloat(this.pitch);
         super.writePacketData(data);
      }

      @Override
      public void processPacket(INetHandler handler) {
         super.processPacket((INetHandlerPlayServer)handler);
      }
   }

   public static class C06PacketPlayerPosLook extends C03PacketPlayer {
      public C06PacketPlayerPosLook() {
         this.field_149480_h = true;
         this.rotating = true;
      }

      public C06PacketPlayerPosLook(double par1, double par2, double par3, double par4, float par5, float par6, boolean par7) {
         this.x = par1;
         this.y = par2;
         this.stance = par3;
         this.z = par4;
         this.yaw = par5;
         this.pitch = par6;
         this.field_149474_g = par7;
         this.rotating = true;
         this.field_149480_h = true;
      }

      @Override
      public void readPacketData(PacketBuffer data) throws IOException {
         this.x = data.readDouble();
         this.y = data.readDouble();
         this.stance = data.readDouble();
         this.z = data.readDouble();
         this.yaw = data.readFloat();
         this.pitch = data.readFloat();
         super.readPacketData(data);
      }

      @Override
      public void writePacketData(PacketBuffer data) throws IOException {
         data.writeDouble(this.x);
         data.writeDouble(this.y);
         data.writeDouble(this.stance);
         data.writeDouble(this.z);
         data.writeFloat(this.yaw);
         data.writeFloat(this.pitch);
         super.writePacketData(data);
      }

      @Override
      public void processPacket(INetHandler handler) {
         super.processPacket((INetHandlerPlayServer)handler);
      }
   }
}
