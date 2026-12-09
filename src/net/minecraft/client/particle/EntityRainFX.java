package net.minecraft.client.particle;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityRainFX extends EntityFX {
   public EntityRainFX(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX *= 0.013333333863152398 * 22.5;
      this.motionY = (double)((float)Math.random() * 2.125F * 0.09411765F + 1.0F * 0.1F);
      this.motionZ *= 0.6666667108182566 * 0.45F;
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.setParticleTextureIndex(19 + this.rand.nextInt(4));
      this.setSize(7.4F * 0.0013513513F, 1.7555555F * 0.0056962026F);
      this.particleGravity = 0.083333336F * 0.71999997F;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 1.4808511408274438 * 0.54022986F + 0.3882353050073541 * 0.5151515F));
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY = this.motionY - (double)this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.44F * 2.227272782690269;
      this.motionY *= 0.729787259352267 * 1.3428571F;
      this.motionZ *= 11.142858F * 0.08794871643450139;
      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }

      if (this.onGround) {
         if (Math.random() < 0.3593749933061191 * 1.3913044F) {
            this.setDead();
         }

         this.motionX *= 1.4636363228490534 * 0.47826087F;
         this.motionZ *= 0.2375F * 2.947368407843846;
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
