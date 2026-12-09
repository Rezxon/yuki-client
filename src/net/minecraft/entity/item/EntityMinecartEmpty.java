package net.minecraft.entity.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class EntityMinecartEmpty extends EntityMinecart {
   public EntityMinecartEmpty(World par1) {
      super(par1);
   }

   public EntityMinecartEmpty(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityPlayer && this.riddenByEntity != var1) {
         return true;
      } else if (this.riddenByEntity != null && this.riddenByEntity != var1) {
         return false;
      } else {
         if (!this.worldObj.isRemote) {
            var1.mountEntity(this);
         }

         return true;
      }
   }

   @Override
   public int getMinecartType() {
      return 0;
   }
}
