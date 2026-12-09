package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMinecartMobSpawner extends EntityMinecart {
   private final MobSpawnerBaseLogic mobSpawnerLogic = new MobSpawnerBaseLogic() {
      @Override
      public void func_98267_a(int par1) {
         EntityMinecartMobSpawner.this.worldObj.setEntityState(EntityMinecartMobSpawner.this, (byte)par1);
      }

      @Override
      public World getSpawnerWorld() {
         return EntityMinecartMobSpawner.this.worldObj;
      }

      @Override
      public int getSpawnerX() {
         return MathHelper.floor_double(EntityMinecartMobSpawner.this.posX);
      }

      @Override
      public int getSpawnerY() {
         return MathHelper.floor_double(EntityMinecartMobSpawner.this.posY);
      }

      @Override
      public int getSpawnerZ() {
         return MathHelper.floor_double(EntityMinecartMobSpawner.this.posZ);
      }
   };

   public EntityMinecartMobSpawner(World par1) {
      super(par1);
   }

   public EntityMinecartMobSpawner(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public int getMinecartType() {
      return 4;
   }

   @Override
   public Block getDefaultDisplayTile() {
      return Blocks.mob_spawner;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.mobSpawnerLogic.readFromNBT(tagCompund);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      this.mobSpawnerLogic.writeToNBT(tagCompound);
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      this.mobSpawnerLogic.setDelayToMin(par1);
   }

   @Override
   public void x_() {
      super.x_();
      this.mobSpawnerLogic.updateSpawner();
   }

   public MobSpawnerBaseLogic func_98039_d() {
      return this.mobSpawnerLogic;
   }
}
