package net.minecraft.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntityHugeExplodeFX extends EntityFX {
   private int timeSinceStart;
   private int maximumTime = 8;

   public EntityHugeExplodeFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
   }

   @Override
   public void x_() {
      for (int var1 = 0; var1 < 6; var1++) {
         double var2 = this.posX + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)4;
         double var4 = this.posY + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)4;
         double var6 = this.posZ + (this.rand.nextDouble() - this.rand.nextDouble()) * (double)4;
         this.worldObj.spawnParticle("largeexplode", var2, var4, var6, (double)((float)this.timeSinceStart / (float)this.maximumTime), 0.0, 0.0);
      }

      this.timeSinceStart++;
      if (this.timeSinceStart == this.maximumTime) {
         this.setDead();
      }
   }

   @Override
   public int getFXLayer() {
      return 1;
   }
}
