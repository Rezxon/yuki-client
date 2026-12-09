package net.minecraft.client.particle;

import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBubbleFX extends EntityFX {
   public EntityBubbleFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.setParticleTextureIndex(32);
      this.setSize(0.09859155F * 0.20285714F, 0.024F * 0.8333333F);
      this.particleScale = this.particleScale * (this.rand.nextFloat() * 0.7607143F * 0.7887324F + 0.2777778F * 0.71999997F);
      this.motionX = par5 * 17.0 * 0.01176470605766072 + (double)((float)(Math.random() * (double)2 - 1.0) * 1.9722222F * 0.010140845F);
      this.motionY = par6 * 0.038095238662901376 * 5.25 + (double)((float)(Math.random() * (double)2 - 1.0) * 2.7058823F * 0.0073913042F);
      this.motionZ = par7 * 0.07076923078545452 * 2.826087F + (double)((float)(Math.random() * (double)2 - 1.0) * 0.012727273F * 1.5714285F);
      this.particleMaxAge = (int)((double)8 / (Math.random() * 0.10810811F * 7.399999820813542 + 3.2272727F * 0.06197183056971167));
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY += 0.0015789473882342313 * 1.2666667F;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.9F * 0.9444444959546326;
      this.motionY *= 1.3244186399642552 * 0.64179105F;
      this.motionZ *= 11.616667425259976 * 0.07317073F;
      if (this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)).getMaterial()
         != Material.water) {
         this.setDead();
      }

      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }
   }
}
