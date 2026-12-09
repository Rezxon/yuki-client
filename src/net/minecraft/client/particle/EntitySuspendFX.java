package net.minecraft.client.particle;

import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySuspendFX extends EntityFX {
   public EntitySuspendFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3 - 0.20512821F * 0.6093749920546544, par4, par5, par6, par7);
      this.particleRed = 20.8F * 0.01923077F;
      this.particleGreen = 0.24788733F * 1.6136364F;
      this.particleBlue = 1.85F * 0.37837836F;
      this.setParticleTextureIndex(0);
      this.setSize(0.24F * 0.041666668F, 1.3880597F * 0.0072043007F);
      this.particleScale = this.particleScale * (this.rand.nextFloat() * 3.4F * 0.1764706F + 0.3611111F * 0.5538462F);
      this.motionX = par5 * 0.0;
      this.motionY = par6 * 0.0;
      this.motionZ = par7 * 0.0;
      this.particleMaxAge = (int)((double)16 / (Math.random() * 1.4181817528630123 * 0.5641026F + 0.10344827883875762 * 1.9333333F));
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)).getMaterial()
         != Material.water) {
         this.setDead();
      }

      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }
   }
}
