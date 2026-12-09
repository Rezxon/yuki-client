package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFX extends Entity {
   public int particleTextureIndexX;
   public int particleTextureIndexY;
   public float particleTextureJitterX;
   public float particleTextureJitterY;
   public int particleAge;
   public int particleMaxAge;
   public float particleScale;
   public float particleGravity;
   public float particleRed;
   public float particleGreen;
   public float particleBlue;
   public float particleAlpha = 1.0F;
   public IIcon particleIcon;
   public static double interpPosX;
   public static double interpPosY;
   public static double interpPosZ;

   public EntityFX(World par1, double par2, double par3, double par4) {
      super(par1);
      this.setSize(2.8888888F * 0.06923077F, 0.16470589F * 1.2142857F);
      this.yOffset = this.height / 2.0F;
      this.setPosition(par2, par3, par4);
      this.lastTickPosX = par2;
      this.lastTickPosY = par3;
      this.lastTickPosZ = par4;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleTextureJitterX = this.rand.nextFloat() * (float)3;
      this.particleTextureJitterY = this.rand.nextFloat() * (float)3;
      this.particleScale = (this.rand.nextFloat() * 0.21428572F * 2.3333333F + 2.7692308F * 0.18055555F) * 2.0F;
      this.particleMaxAge = (int)((float)4 / (this.rand.nextFloat() * 9.3F * 0.09677419F + 0.01368421F * 7.3076925F));
      this.particleAge = 0;
   }

   public EntityFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      this(par1, par2, par3, par4);
      this.motionX = par5 + (double)((float)(Math.random() * (double)2 - 1.0) * 0.71F * 0.5633803F);
      this.motionY = par6 + (double)((float)(Math.random() * (double)2 - 1.0) * 0.54444444F * 0.7346939F);
      this.motionZ = par7 + (double)((float)(Math.random() * (double)2 - 1.0) * 0.6367347F * 0.6282051F);
      float var14 = (float)(Math.random() + Math.random() + 1.0) * 0.78125F * 0.192F;
      float var15 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
      this.motionX = this.motionX / (double)var15 * (double)var14 * 1.125 * 0.3555555608537462;
      this.motionY = this.motionY / (double)var15 * (double)var14 * 1.9387755F * 0.2063157894413227 + 1.6363636F * 0.061111112426460536;
      this.motionZ = this.motionZ / (double)var15 * (double)var14 * 31.666666F * 0.012631579389202306;
   }

   public EntityFX multiplyVelocity(float par1) {
      this.motionX *= (double)par1;
      this.motionY = (this.motionY - 0.06813186771907664 * 1.467742F) * (double)par1 + 0.08780488344191963 * 1.1388888F;
      this.motionZ *= (double)par1;
      return this;
   }

   public EntityFX multipleParticleScaleBy(float par1) {
      this.setSize(0.039130434F * 5.111111F * par1, 0.2F * 1.0F * par1);
      this.particleScale *= par1;
      return this;
   }

   public void setRBGColorF(float par1, float par2, float par3) {
      this.particleRed = par1;
      this.particleGreen = par2;
      this.particleBlue = par3;
   }

   public void setAlphaF(float par1) {
      this.particleAlpha = par1;
   }

   public float getRedColorF() {
      return this.particleRed;
   }

   public float getGreenColorF() {
      return this.particleGreen;
   }

   public float getBlueColorF() {
      return this.particleBlue;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void entityInit() {
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.motionY = this.motionY - 0.042409638797861346 * 0.9431818F * (double)this.particleGravity;
      this.posX = this.posX + this.motionX;
      this.posY = this.posY + this.motionY;
      this.posZ = this.posZ + this.motionZ;
      this.motionX *= 0.7990769752666114 * 1.226415F;
      this.motionY *= 1.2503448365020977 * 0.7837838F;
      this.motionZ *= 0.1849056573217983 * 5.3F;
      if (this.onGround) {
         this.motionX *= 1.766666676695385 * 0.3962264F;
         this.motionZ *= 0.24166667215407864 * 2.8965516F;
      }
   }

   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      float var8 = (float)this.particleTextureIndexX / (float)16;
      float var9 = var8 + 2.375F * 0.026289474F;
      float var10 = (float)this.particleTextureIndexY / (float)16;
      float var11 = var10 + 5.1666665F * 0.012084678F;
      float var12 = 0.9263158F * 0.10795455F * this.particleScale;
      if (this.particleIcon != null) {
         var8 = this.particleIcon.method_313();
         var9 = this.particleIcon.method_311();
         var10 = this.particleIcon.method_310();
         var11 = this.particleIcon.method_312();
      }

      float var13 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)par2 - interpPosX);
      float var14 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)par2 - interpPosY);
      float var15 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)par2 - interpPosZ);
      par1.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      par1.addVertexWithUV(
         (double)(var13 - par3 * var12 - par6 * var12),
         (double)(var14 - par4 * var12),
         (double)(var15 - par5 * var12 - par7 * var12),
         (double)var9,
         (double)var11
      );
      par1.addVertexWithUV(
         (double)(var13 - par3 * var12 + par6 * var12),
         (double)(var14 + par4 * var12),
         (double)(var15 - par5 * var12 + par7 * var12),
         (double)var9,
         (double)var10
      );
      par1.addVertexWithUV(
         (double)(var13 + par3 * var12 + par6 * var12),
         (double)(var14 + par4 * var12),
         (double)(var15 + par5 * var12 + par7 * var12),
         (double)var8,
         (double)var10
      );
      par1.addVertexWithUV(
         (double)(var13 + par3 * var12 - par6 * var12),
         (double)(var14 - par4 * var12),
         (double)(var15 + par5 * var12 - par7 * var12),
         (double)var8,
         (double)var11
      );
   }

   public int getFXLayer() {
      return 0;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
   }

   public void setParticleIcon(IIcon par1) {
      if (this.getFXLayer() == 1) {
         this.particleIcon = par1;
      } else {
         if (this.getFXLayer() != 2) {
            throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
         }

         this.particleIcon = par1;
      }
   }

   public void setParticleTextureIndex(int par1) {
      if (this.getFXLayer() != 0) {
         throw new RuntimeException("Invalid call to Particle.setMiscTex");
      } else {
         this.particleTextureIndexX = par1 % 16;
         this.particleTextureIndexY = par1 / 16;
      }
   }

   public void nextTextureIndexX() {
      this.particleTextureIndexX++;
   }

   @Override
   public boolean r_() {
      return false;
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName()
         + ", Pos ("
         + this.posX
         + ","
         + this.posY
         + ","
         + this.posZ
         + "), RGBA ("
         + this.particleRed
         + ","
         + this.particleGreen
         + ","
         + this.particleBlue
         + ","
         + this.particleAlpha
         + "), Age "
         + this.particleAge;
   }
}
