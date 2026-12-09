package net.minecraft.tileentity;

import io.netty.buffer.ByteBuf;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

public class TileEntityCommandBlock extends TileEntity {
   private final CommandBlockLogic field_145994_a = new CommandBlockLogic() {
      @Override
      public ChunkCoordinates getCommandSenderPosition() {
         return new ChunkCoordinates(TileEntityCommandBlock.this.xCoord, TileEntityCommandBlock.this.yCoord, TileEntityCommandBlock.this.zCoord);
      }

      @Override
      public World getEntityWorld() {
         return TileEntityCommandBlock.this.getWorld();
      }

      @Override
      public void setCommand(String var1) {
         super.setCommand(var1);
         TileEntityCommandBlock.this.markDirty();
      }

      @Override
      public void func_145756_e() {
         TileEntityCommandBlock.this.getWorld()
            .markBlockForUpdate(TileEntityCommandBlock.this.xCoord, TileEntityCommandBlock.this.yCoord, TileEntityCommandBlock.this.zCoord);
      }

      @Override
      public int func_145751_f() {
         return 0;
      }

      @Override
      public void func_145757_a(ByteBuf par1) {
         par1.writeInt(TileEntityCommandBlock.this.xCoord);
         par1.writeInt(TileEntityCommandBlock.this.yCoord);
         par1.writeInt(TileEntityCommandBlock.this.zCoord);
      }
   };

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      this.field_145994_a.writeDataToNBT(compound);
   }

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.field_145994_a.readDataFromNBT(compound);
   }

   @Override
   public Packet getDescriptionPacket() {
      NBTTagCompound var1 = new NBTTagCompound();
      this.writeToNBT(var1);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 2, var1);
   }

   public CommandBlockLogic func_145993_a() {
      return this.field_145994_a;
   }
}
