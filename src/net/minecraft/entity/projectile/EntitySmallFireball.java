package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySmallFireball extends EntityFireball {
   public EntitySmallFireball(World par1) {
      super(par1);
      this.setSize(1.7619047F * 0.17736487F, 1.8055555F * 0.17307693F);
   }

   public EntitySmallFireball(World par1, EntityLivingBase par2, double par3, double par4, double par5) {
      super(par1, par2, par3, par4, par5);
      this.setSize(0.7777778F * 0.4017857F, 0.17078488F * 1.8297873F);
   }

   public EntitySmallFireball(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.setSize(0.2736842F * 1.141827F, 0.47697368F * 0.6551724F);
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (!this.worldObj.isRemote) {
         if (par1.entityHit != null) {
            if (!par1.entityHit.isImmuneToFire() && par1.entityHit.attackEntityFrom(DamageSource.causeFireballDamage(this, this.shootingEntity), (float)5)) {
               par1.entityHit.setFire(5);
            }
         } else {
            int var2 = par1.blockX;
            int var3 = par1.blockY;
            int var4 = par1.blockZ;
            switch (par1.sideHit) {
               case 0:
                  var3--;
                  break;
               case 1:
                  var3++;
                  break;
               case 2:
                  var4--;
                  break;
               case 3:
                  var4++;
                  break;
               case 4:
                  var2--;
                  break;
               case 5:
                  var2++;
            }

            if (this.worldObj.isAirBlock(var2, var3, var4)) {
               this.worldObj.setBlock(var2, var3, var4, Blocks.fire);
            }
         }

         this.setDead();
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return false;
   }
}
