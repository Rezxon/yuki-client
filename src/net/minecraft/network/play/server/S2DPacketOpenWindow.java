package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2DPacketOpenWindow extends Packet {
   private int windowId;
   private int inventoryType;
   private String windowTitle;
   private int slotCount;
   private boolean useProvidedTitle;
   private int entityId;

   public S2DPacketOpenWindow() {
   }

   public S2DPacketOpenWindow(int par1, int par2, String par3, int par4, boolean par5) {
      this.windowId = par1;
      this.inventoryType = par2;
      this.windowTitle = par3;
      this.slotCount = par4;
      this.useProvidedTitle = par5;
   }

   public S2DPacketOpenWindow(int par1, int par2, String par3, int par4, boolean par5, int par6) {
      this(par1, par2, par3, par4, par5);
      this.entityId = par6;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleOpenWindow(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.windowId = data.readUnsignedByte();
      this.inventoryType = data.readUnsignedByte();
      this.windowTitle = data.readStringFromBuffer(32);
      this.slotCount = data.readUnsignedByte();
      this.useProvidedTitle = data.readBoolean();
      if (this.inventoryType == 11) {
         this.entityId = data.readInt();
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.windowId);
      data.writeByte(this.inventoryType);
      data.writeStringToBuffer(this.windowTitle);
      data.writeByte(this.slotCount);
      data.writeBoolean(this.useProvidedTitle);
      if (this.inventoryType == 11) {
         data.writeInt(this.entityId);
      }
   }

   public int func_148901_c() {
      return this.windowId;
   }

   public int func_148899_d() {
      return this.inventoryType;
   }

   public String func_148902_e() {
      return this.windowTitle;
   }

   public int func_148898_f() {
      return this.slotCount;
   }

   public boolean func_148900_g() {
      return this.useProvidedTitle;
   }

   public int func_148897_h() {
      return this.entityId;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
