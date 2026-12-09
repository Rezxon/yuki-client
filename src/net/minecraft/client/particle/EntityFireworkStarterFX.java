package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFireworkStarterFX extends EntityFX {
   private int fireworkAge;
   private final EffectRenderer theEffectRenderer;
   private NBTTagList fireworkExplosions;
   public boolean twinkle;

   public EntityFireworkStarterFX(
      World par1, double par2, double par3, double par4, double par5, double par6, double par7, EffectRenderer par8, NBTTagCompound par9
   ) {
      super(par1, par2, par3, par4, 0.0, 0.0, 0.0);
      this.motionX = par5;
      this.motionY = par6;
      this.motionZ = par7;
      this.theEffectRenderer = par8;
      this.particleMaxAge = 8;
      if (par9 != null) {
         this.fireworkExplosions = par9.getTagList("Explosions", 10);
         if (this.fireworkExplosions.tagCount() == 0) {
            this.fireworkExplosions = null;
         } else {
            this.particleMaxAge = this.fireworkExplosions.tagCount() * 2 - 1;

            for (int var16 = 0; var16 < this.fireworkExplosions.tagCount(); var16++) {
               NBTTagCompound var17 = this.fireworkExplosions.getCompoundTagAt(var16);
               if (var17.getBoolean("Flicker")) {
                  this.twinkle = true;
                  this.particleMaxAge += 15;
                  break;
               }
            }
         }
      }
   }

   @Override
   public void renderParticle(Tessellator par1, float par2, float par3, float par4, float par5, float par6, float par7) {
   }

   @Override
   public void x_() {
      if (this.fireworkAge == 0 && this.fireworkExplosions != null) {
         boolean var1 = this.func_92037_i();
         boolean var2 = false;
         if (this.fireworkExplosions.tagCount() >= 3) {
            var2 = true;
         } else {
            for (int var3 = 0; var3 < this.fireworkExplosions.tagCount(); var3++) {
               NBTTagCompound var4 = this.fireworkExplosions.getCompoundTagAt(var3);
               if (var4.getByte("Type") == 1) {
                  var2 = true;
                  break;
               }
            }
         }

         String var17 = "fireworks." + (var2 ? "largeBlast" : "blast") + (var1 ? "_far" : "");
         this.worldObj
            .playSound(this.posX, this.posY, this.posZ, var17, (float)20, 0.70963854F * 1.3387097F + this.rand.nextFloat() * 0.95652175F * 0.10454545F, true);
      }

      if (this.fireworkAge % 2 == 0 && this.fireworkExplosions != null && this.fireworkAge / 2 < this.fireworkExplosions.tagCount()) {
         int var15 = this.fireworkAge / 2;
         NBTTagCompound var18 = this.fireworkExplosions.getCompoundTagAt(var15);
         byte var19 = var18.getByte("Type");
         boolean var5 = var18.getBoolean("Trail");
         boolean var6 = var18.getBoolean("Flicker");
         int[] var7 = var18.getIntArray("Colors");
         int[] var8 = var18.getIntArray("FadeColors");
         if (var19 == 1) {
            this.createBall(3.3333332008785725 * 0.15F, 4, var7, var8, var5, var6);
         } else if (var19 == 2) {
            this.createShaped(
               0.1509433962264151 * 3.3125,
               new double[][]{
                  {0.0, 1.0},
                  {0.9361702F * 0.369056815182159, 3.4285715F * 0.09012499910468857},
                  {2.4117646F * 0.3943585503447422, 0.3539454514768301 * 0.8730159F},
                  {1.0 * 0.3795918367346939, -0.04455303382708293 * 2.84F},
                  {0.5 * 1.2244897959183674, 0.11627907F * -6.9151018450345365},
                  {0.0, -0.004128547970912503 * 87.0}
               },
               var7,
               var8,
               var5,
               var6,
               false
            );
         } else if (var19 == 3) {
            this.createShaped(
               0.16304348164109525 * 3.0666666F,
               new double[][]{
                  {0.0, 1.0227273F * 0.1955555596999181},
                  {0.4 * 0.5, 0.7837838F * 0.25517241064631846},
                  {0.08888888888888889 * 2.25, 0.8727273F * 0.6874999982925752},
                  {0.5481481465347073 * 1.0945946F, 0.5200000041325887 * 1.1538461F},
                  {0.71428573F * 0.8399999799728398, 1.0666667F * 0.1874999902211135},
                  {0.822222208608816 * 0.24324325F, 1.7368422F * 0.11515151182372609},
                  {0.05454545336321369 * 3.6666667F, 0.0},
                  {0.5081967F * 0.7870967893272983, 0.0},
                  {0.8878048722407849 * 0.45054945F, -0.8181818004482052 * 0.73333335F},
                  {1.037037F * 0.19285714696256492, -0.44210527980096515 * 1.3571428F},
                  {0.11290322493812173 * 1.7714286F, 0.87234044F * -0.458536577366563},
                  {0.0, -1.5666666705575256 * 0.25531915F}
               },
               var7,
               var8,
               var5,
               var6,
               true
            );
         } else if (var19 == 4) {
            this.createBurst(var7, var8, var5, var6);
         } else {
            this.createBall(10.714286F * 0.023333333036634662, 2, var7, var8, var5, var6);
         }

         int var9 = var7[0];
         float var10 = (float)((var9 & 0xFF0000) >> 16) / (float)255;
         float var11 = (float)((var9 & 0xFF00) >> 8) / (float)255;
         float var12 = (float)((var9 & 0xFF) >> 0) / (float)255;
         EntityFireworkOverlayFX var13 = new EntityFireworkOverlayFX(this.worldObj, this.posX, this.posY, this.posZ);
         var13.setRBGColorF(var10, var11, var12);
         this.theEffectRenderer.addEffect(var13);
      }

      this.fireworkAge++;
      if (this.fireworkAge > this.particleMaxAge) {
         if (this.twinkle) {
            boolean var14 = this.func_92037_i();
            String var16 = "fireworks." + (var14 ? "twinkle_far" : "twinkle");
            this.worldObj
               .playSound(this.posX, this.posY, this.posZ, var16, (float)20, 0.51666665F * 1.7419355F + this.rand.nextFloat() * 1.8888888F * 0.07941177F, true);
         }

         this.setDead();
      }
   }

   private boolean func_92037_i() {
      Minecraft var1 = Minecraft.getMinecraft();
      return var1 == null || var1.renderViewEntity == null || var1.renderViewEntity.getDistanceSq(this.posX, this.posY, this.posZ) >= (double)256;
   }

   private void createParticle(
      double par1, double par2, double par3, double par4, double par5, double par6, int[] par7, int[] par8, boolean par9, boolean par10
   ) {
      EntityFireworkSparkFX var17 = new EntityFireworkSparkFX(this.worldObj, par1, par2, par3, par4, par5, par6, this.theEffectRenderer);
      var17.setTrail(par9);
      var17.setTwinkle(par10);
      int var18 = this.rand.nextInt(par7.length);
      var17.setColour(par7[var18]);
      if (par8 != null && par8.length > 0) {
         var17.setFadeColour(par8[this.rand.nextInt(par8.length)]);
      }

      this.theEffectRenderer.addEffect(var17);
   }

   private void createBall(double par1, int par2, int[] par3, int[] par4, boolean par5, boolean par6) {
      double var8 = this.posX;
      double var10 = this.posY;
      double var12 = this.posZ;

      for (int var14 = -par2; var14 <= par2; var14++) {
         for (int var15 = -par2; var15 <= par2; var15++) {
            for (int var16 = -par2; var16 <= par2; var16++) {
               double var17 = (double)var15 + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.8142857F * 0.6140351018453609;
               double var19 = (double)var14 + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.8658537025929655 * 0.57746476F;
               double var21 = (double)var16 + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.13043478F * 3.833333371414079;
               double var23 = (double)MathHelper.sqrt_double(var17 * var17 + var19 * var19 + var21 * var21) / par1
                  + this.rand.nextGaussian() * 0.038414632917727023 * 1.3015873F;
               this.createParticle(var8, var10, var12, var17 / var23, var19 / var23, var21 / var23, par3, par4, par5, par6);
               if (var14 != -par2 && var14 != par2 && var15 != -par2 && var15 != par2) {
                  var16 += par2 * 2 - 1;
               }
            }
         }
      }
   }

   private void createShaped(double par1, double[][] par2, int[] par3, int[] par4, boolean par5, boolean par6, boolean par7) {
      double var9 = par2[0][0];
      double var11 = par2[0][1];
      this.createParticle(this.posX, this.posY, this.posZ, var9 * par1, var11 * par1, 0.0, par3, par4, par5, par6);
      float var13 = this.rand.nextFloat() * 7.7331514F * 0.40625F;
      double var14 = par7 ? 1.016129F * 0.0334603179668293 : 1.377894743325968 * 0.24675325F;

      for (int var16 = 0; var16 < 3; var16++) {
         double var17 = (double)var13 + (double)((float)var16 * 0.93696624F * 3.3529413F) * var14;
         double var19 = var9;
         double var21 = var11;

         for (int var23 = 1; var23 < par2.length; var23++) {
            double var24 = par2[var23][0];
            double var26 = par2[var23][1];

            for (double var28 = 0.7619048F * 0.3281249938881957; var28 <= 1.0; var28 += 0.11904762445393628 * 2.1F) {
               double var30 = (var19 + (var24 - var19) * var28) * par1;
               double var32 = (var21 + (var26 - var21) * var28) * par1;
               double var34 = var30 * Math.sin(var17);
               var30 *= Math.cos(var17);

               for (double var36 = (double)-1; var36 <= 1.0; var36 += (double)2) {
                  this.createParticle(this.posX, this.posY, this.posZ, var30 * var36, var32, var34 * var36, par3, par4, par5, par6);
               }
            }

            var19 = var24;
            var21 = var26;
         }
      }
   }

   private void createBurst(int[] par1, int[] par2, boolean par3, boolean par4) {
      double var5 = this.rand.nextGaussian() * 0.7124999946914614 * 0.07017544F;
      double var7 = this.rand.nextGaussian() * 0.025 * 2.0;

      for (int var9 = 0; var9 < 70; var9++) {
         double var10 = this.motionX * 2.6285715F * 0.19021738538895322 + this.rand.nextGaussian() * 0.18333333454750203 * 0.8181818F + var5;
         double var12 = this.motionZ * 3.136363504654618 * 0.1594203F + this.rand.nextGaussian() * 0.09999999999999999 * 1.5 + var7;
         double var14 = this.motionY * 0.083333336F * 5.999999821186071 + this.rand.nextDouble() * 0.18867923849288515 * 2.65F;
         this.createParticle(this.posX, this.posY, this.posZ, var10, var14, var12, par1, par2, par3, par4);
      }
   }

   @Override
   public int getFXLayer() {
      return 0;
   }
}
