package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0EPacketClickWindow extends Packet {
   private int windowId;
   private int slotId;
   private int usedButton;
   private short actionNumber;
   private ItemStack clickedItem;
   private int mode;

   public C0EPacketClickWindow() {
   }

   public C0EPacketClickWindow(int par1, int par2, int par3, int par4, ItemStack par5, short par6) {
      this.windowId = par1;
      this.slotId = par2;
      this.usedButton = par3;
      this.clickedItem = par5 != null ? par5.copy() : null;
      this.actionNumber = par6;
      this.mode = par4;
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processClickWindow(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.windowId = data.readByte();
      this.slotId = data.readShort();
      this.usedButton = data.readByte();
      this.actionNumber = data.readShort();
      this.mode = data.readByte();
      this.clickedItem = data.readItemStackFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.windowId);
      data.writeShort(this.slotId);
      data.writeByte(this.usedButton);
      data.writeShort(this.actionNumber);
      data.writeByte(this.mode);
      data.writeItemStackToBuffer(this.clickedItem);
   }

   @Override
   public String serialize() {
      return this.clickedItem != null
         ? String.format(
            "id=%d, slot=%d, button=%d, type=%d, itemid=%d, itemcount=%d, itemaux=%d",
            this.windowId,
            this.slotId,
            this.usedButton,
            this.mode,
            Item.getIdFromItem(this.clickedItem.getItem()),
            this.clickedItem.stackSize,
            this.clickedItem.getMetadata()
         )
         : String.format("id=%d, slot=%d, button=%d, type=%d, itemid=-1", this.windowId, this.slotId, this.usedButton, this.mode);
   }

   public int getWindowId() {
      return this.windowId;
   }

   public int getSlotId() {
      return this.slotId;
   }

   public int getUsedButton() {
      return this.usedButton;
   }

   public short getActionNumber() {
      return this.actionNumber;
   }

   public ItemStack getClickedItem() {
      return this.clickedItem;
   }

   public int getMode() {
      return this.mode;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
