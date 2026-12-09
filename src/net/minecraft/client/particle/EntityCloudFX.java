package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class EntityCloudFX extends EntityFX {
   public float field_70569_a;

   public EntityCloudFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      float var14 = 26.388887F * 0.094736844F;
      this.motionX *= 1.2131147F * 0.08243243472311863;
      this.motionY *= 0.12096774571504484 * 0.82666665F;
      this.motionZ *= 0.0329787242302613 * 3.032258F;
      this.motionX += par5;
      this.motionY += par6;
      this.motionZ += par7;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F - (float)(Math.random() * 3.0 * 0.10000000397364299);
      this.particleScale *= 0.21428572F * 3.5F;
      this.particleScale *= var14;
      this.field_70569_a = this.particleScale;
      this.particleMaxAge = (int)((double)8 / (Math.random() * 0.11627907F * 6.879999805212027 + 0.7615384388428474 * 0.3939394F));
      this.particleMaxAge = (int)((float)this.particleMaxAge * var14);
      this.noClip = false;
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = ((float)this.particleAge + par2) / (float)this.particleMaxAge * (float)32;
      if (var8 < 0.0F) {
         var8 = 0.0F;
      }

      if (var8 > 1.0F) {
         var8 = 1.0F;
      }

      this.particleScale = this.field_70569_a * var8;
      super.renderParticle(par1, par2, par3, par4, par5, par6, par7);
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 1.0324527746004004 * 0.9298246F;
      this.motionY *= 0.5945946F * 1.614545409708969;
      this.motionZ *= 0.32703295286864076 * 2.935484F;
      EntityPlayer var1 = this.worldObj.getClosestPlayerToEntity(this, (double)2);
      if (var1 != null && this.posY > var1.boundingBox.minY) {
         this.posY = this.posY + (var1.boundingBox.minY - this.posY) * 0.4651163F * 0.42999998782575166;
         this.motionY = this.motionY + (var1.motionY - this.motionY) * 0.04482758768106618 * 4.4615383F;
         this.setPosition(this.posX, this.posY, this.posZ);
      }

      if (this.onGround) {
         this.motionX *= 2.235294F * 0.3131578913686018;
         this.motionZ *= 0.12173912836157758 * 5.75;
      }
   }
}
