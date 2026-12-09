package net.minecraft.client.particle;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityDropParticleFX extends EntityFX {
   private Material materialType;
   private int bobTimer;

   public EntityDropParticleFX(World par1, double par2, double par3, double par4, Material par5) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX = this.motionY = this.motionZ = 0.0;
      if (par5 == Material.water) {
         this.particleRed = 0.0F;
         this.particleGreen = 0.0F;
         this.particleBlue = 1.0F;
      } else {
         this.particleRed = 1.0F;
         this.particleGreen = 0.0F;
         this.particleBlue = 0.0F;
      }

      this.setParticleTextureIndex(113);
      this.setSize(0.5072464F * 0.019714285F, 8.571428E-4F * 11.666667F);
      this.particleGravity = 0.05010989F * 1.1973684F;
      this.materialType = par5;
      this.bobTimer = 40;
      this.particleMaxAge = (int)((double)64 / (Math.random() * 0.3868131989745213 * 2.0681818F + 0.7446808F * 0.2685714390910406));
      this.motionX = this.motionY = this.motionZ = 0.0;
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return this.materialType == Material.water ? super.getBrightnessForRender(par1) : 257;
   }

   @Override
   public float getBrightness(float par1) {
      return this.materialType == Material.water ? super.getBrightness(par1) : 1.0F;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.materialType == Material.water) {
         this.particleRed = 6.7000003F * 0.029850746F;
         this.particleGreen = 0.25454545F * 1.1785715F;
         this.particleBlue = 1.0F;
      } else {
         this.particleRed = 1.0F;
         this.particleGreen = (float)16 / (float)(40 - this.bobTimer + 16);
         this.particleBlue = (float)4 / (float)(40 - this.bobTimer + 8);
      }

      this.motionY = this.motionY - (double)this.particleGravity;
      if (this.bobTimer-- > 0) {
         this.motionX *= 0.006249999906867744 * 3.2F;
         this.motionY *= 0.004130434675568221 * 4.8421054F;
         this.motionZ *= 0.05652173773890861 * 0.35384616F;
         this.setParticleTextureIndex(113);
      } else {
         this.setParticleTextureIndex(112);
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.1633333365122477 * 6.0;
      this.motionY *= 0.8315151436685752 * 1.1785715F;
      this.motionZ *= 2.4318519501831655 * 0.40298507F;
      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }

      if (this.onGround) {
         if (this.materialType == Material.water) {
            this.setDead();
            this.worldObj.spawnParticle("splash", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
         } else {
            this.setParticleTextureIndex(114);
         }

         this.motionX *= 0.561842120370707 * 1.2459016F;
         this.motionZ *= 0.5686275F * 1.2310344061301557;
      }

      Material var1 = this.worldObj
         .a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
         .getMaterial();
      if (var1.isLiquid() || var1.isSolid()) {
         double var2 = (double)(
            (float)(MathHelper.floor_double(this.posY) + 1)
               - BlockLiquid.getLiquidHeightPercent(
                  this.worldObj.getBlockMetadata(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
               )
         );
         if (this.posY < var2) {
            this.setDead();
         }
      }
   }
}
