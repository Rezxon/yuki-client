package net.minecraft.tileentity;

import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.World;

public class TileEntityMobSpawner extends TileEntity {
   private final MobSpawnerBaseLogic field_145882_a = new MobSpawnerBaseLogic() {
      @Override
      public void func_98267_a(int par1) {
         TileEntityMobSpawner.this.worldObj
            .addBlockEvent(TileEntityMobSpawner.this.xCoord, TileEntityMobSpawner.this.yCoord, TileEntityMobSpawner.this.zCoord, Blocks.mob_spawner, par1, 0);
      }

      @Override
      public World getSpawnerWorld() {
         return TileEntityMobSpawner.this.worldObj;
      }

      @Override
      public int getSpawnerX() {
         return TileEntityMobSpawner.this.xCoord;
      }

      @Override
      public int getSpawnerY() {
         return TileEntityMobSpawner.this.yCoord;
      }

      @Override
      public int getSpawnerZ() {
         return TileEntityMobSpawner.this.zCoord;
      }

      @Override
      public void setRandomEntity(MobSpawnerBaseLogic.WeightedRandomMinecart var1) {
         super.setRandomEntity(var1);
         if (this.getSpawnerWorld() != null) {
            this.getSpawnerWorld().markBlockForUpdate(TileEntityMobSpawner.this.xCoord, TileEntityMobSpawner.this.yCoord, TileEntityMobSpawner.this.zCoord);
         }
      }
   };

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.field_145882_a.readFromNBT(compound);
   }

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      this.field_145882_a.writeToNBT(compound);
   }

   @Override
   public void updateEntity() {
      this.field_145882_a.updateSpawner();
      super.updateEntity();
   }

   @Override
   public Packet getDescriptionPacket() {
      NBTTagCompound var1 = new NBTTagCompound();
      this.writeToNBT(var1);
      var1.removeTag("SpawnPotentials");
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, var1);
   }

   @Override
   public boolean receiveClientEvent(int id, int type) {
      return this.field_145882_a.setDelayToMin(id) ? true : super.receiveClientEvent(id, type);
   }

   public MobSpawnerBaseLogic func_145881_a() {
      return this.field_145882_a;
   }
}
