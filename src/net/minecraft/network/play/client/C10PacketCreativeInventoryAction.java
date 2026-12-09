package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C10PacketCreativeInventoryAction extends Packet {
   private int slotId;
   private ItemStack stack;

   public C10PacketCreativeInventoryAction() {
   }

   public C10PacketCreativeInventoryAction(int par1, ItemStack par2) {
      this.slotId = par1;
      this.stack = par2 != null ? par2.copy() : null;
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processCreativeInventoryAction(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.slotId = data.readShort();
      this.stack = data.readItemStackFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeShort(this.slotId);
      data.writeItemStackToBuffer(this.stack);
   }

   public int getSlotId() {
      return this.slotId;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
