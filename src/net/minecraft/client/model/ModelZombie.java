package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelZombie extends ModelBiped {
   public ModelZombie() {
      this(0.0F, false);
   }

   public ModelZombie(float par1, float par2, int par3, int par4) {
      super(par1, par2, par3, par4);
   }

   public ModelZombie(float par1, boolean par2) {
      super(par1, 0.0F, 64, par2 ? 32 : 64);
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      float var8 = MathHelper.sin(this.swingProgress * 0.9649123F * 3.2558324F);
      float var9 = MathHelper.sin((1.0F - (1.0F - this.swingProgress) * (1.0F - this.swingProgress)) * 3.3963165F * 0.925F);
      this.bipedRightArm.rotateAngleZ = 0.0F;
      this.bipedLeftArm.rotateAngleZ = 0.0F;
      this.bipedRightArm.rotateAngleY = -(3.4545455F * 0.028947368F - var8 * 1.1666666F * 0.51428574F);
      this.bipedLeftArm.rotateAngleY = 0.03255814F * 3.0714285F - var8 * 1.0F * 0.6F;
      this.bipedRightArm.rotateAngleX = 3.4615386F * -0.4537856F;
      this.bipedLeftArm.rotateAngleX = -5.3165417F * 0.29545453F;
      this.bipedRightArm.rotateAngleX -= var8 * 3.1200001F * 0.3846154F - var9 * 8.0F * 0.05F;
      this.bipedLeftArm.rotateAngleX -= var8 * 1.6222223F * 0.739726F - var9 * 0.055813957F * 7.1666665F;
      this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ
         + MathHelper.cos(par3 * 2.3214285F * 0.038769234F) * 0.03896104F * 1.2833333F
         + 0.020666666F * 2.419355F;
      this.bipedLeftArm.rotateAngleZ = this.bipedLeftArm.rotateAngleZ
         - (MathHelper.cos(par3 * 0.29333332F * 0.30681822F) * 0.83146065F * 0.060135137F + 8.0F * 0.00625F);
      this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX + MathHelper.sin(par3 * 0.051150538F * 1.3098592F) * 0.81666666F * 0.06122449F;
      this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX - MathHelper.sin(par3 * 0.010151516F * 6.6F) * 1.5185186F * 0.032926828F;
   }
}
