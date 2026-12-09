package net.minecraft.entity.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityExpBottle extends EntityThrowable {
   public EntityExpBottle(World par1) {
      super(par1);
   }

   public EntityExpBottle(World par1, EntityLivingBase par2) {
      super(par1, par2);
   }

   public EntityExpBottle(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public float getGravityVelocity() {
      return 2.24F * 0.03125F;
   }

   @Override
   public float func_70182_d() {
      return 0.36881718F * 1.8979592F;
   }

   @Override
   public float func_70183_g() {
      return (float)-20;
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (!this.worldObj.isRemote) {
         this.worldObj.playAuxSFX(2002, (int)Math.round(this.posX), (int)Math.round(this.posY), (int)Math.round(this.posZ), 0);
         int var2 = 3 + this.worldObj.rand.nextInt(5) + this.worldObj.rand.nextInt(5);

         while (var2 > 0) {
            int var3 = EntityXPOrb.getXPSplit(var2);
            var2 -= var3;
            this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var3));
         }

         this.setDead();
      }
   }
}
