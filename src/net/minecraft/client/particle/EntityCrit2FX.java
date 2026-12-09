package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class EntityCrit2FX extends EntityFX {
   private Entity theEntity;
   private int currentLife;
   private int maximumLife;
   private String particleName;

   public EntityCrit2FX(World par1, Entity par2) {
      this(par1, par2, "crit");
   }

   public EntityCrit2FX(World par1, Entity par2, String par3) {
      super(par1, par2.posX, par2.boundingBox.minY + (double)(par2.height / 2.0F), par2.posZ, par2.motionX, par2.motionY, par2.motionZ);
      this.theEntity = par2;
      this.maximumLife = 3;
      this.particleName = par3;
      this.x_();
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
   }

   @Override
   public void x_() {
      for (int var1 = 0; var1 < 16; var1++) {
         double var2 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
         double var4 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
         double var6 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
         if (var2 * var2 + var4 * var4 + var6 * var6 <= 1.0) {
            double var8 = this.theEntity.posX + var2 * (double)this.theEntity.width / (double)4;
            double var10 = this.theEntity.boundingBox.minY + (double)(this.theEntity.height / 2.0F) + var4 * (double)this.theEntity.height / (double)4;
            double var12 = this.theEntity.posZ + var6 * (double)this.theEntity.width / (double)4;
            this.worldObj.spawnParticle(this.particleName, var8, var10, var12, var2, var4 + 2.4666667F * 0.08108108003614942, var6);
         }
      }

      this.currentLife++;
      if (this.currentLife >= this.maximumLife) {
         this.setDead();
      }
   }

   @Override
   public int getFXLayer() {
      return 3;
   }
}
