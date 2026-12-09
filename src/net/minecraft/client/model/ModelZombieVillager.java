package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelZombieVillager extends ModelBiped {
   public ModelZombieVillager() {
      this(0.0F, 0.0F, false);
   }

   public ModelZombieVillager(float par1, float par2, boolean par3) {
      super(par1, 0.0F, 64, par3 ? 32 : 64);
      if (par3) {
         this.bipedHead = new ModelRenderer(this, 0, 0);
         this.bipedHead.addBox((float)-4, (float)-10, (float)-4, 8, 6, 8, par1);
         this.bipedHead.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
      } else {
         this.bipedHead = new ModelRenderer(this);
         this.bipedHead.setRotationPoint(0.0F, 0.0F + par2, 0.0F);
         this.bipedHead.setTextureOffset(0, 32).addBox((float)-4, (float)-10, (float)-4, 8, 10, 8, par1);
         this.bipedHead.setTextureOffset(24, 32).addBox((float)-1, (float)-3, (float)-6, 2, 4, 2, par1);
      }
   }

   public int func_82897_a() {
      return 10;
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      super.setRotationAngles(par1, par2, par3, par4, par5, par6, par7);
      float var8 = MathHelper.sin(this.swingProgress * 0.9574468F * 3.281219F);
      float var9 = MathHelper.sin((1.0F - (1.0F - this.swingProgress) * (1.0F - this.swingProgress)) * 2.984513F * 1.0526316F);
      this.bipedRightArm.rotateAngleZ = 0.0F;
      this.bipedLeftArm.rotateAngleZ = 0.0F;
      this.bipedRightArm.rotateAngleY = -(0.120000005F * 0.8333333F - var8 * 0.032258064F * 18.6F);
      this.bipedLeftArm.rotateAngleY = 0.7386364F * 0.13538462F - var8 * 0.8958333F * 0.6697675F;
      this.bipedRightArm.rotateAngleX = -1.4246758F * 1.1025641F;
      this.bipedLeftArm.rotateAngleX = 1.7333333F * -0.90622866F;
      this.bipedRightArm.rotateAngleX -= var8 * 46.800003F * 0.025641026F - var9 * 0.445F * 0.8988764F;
      this.bipedLeftArm.rotateAngleX -= var8 * 1.5076923F * 0.7959184F - var9 * 2.9333334F * 0.13636364F;
      this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ
         + MathHelper.cos(par3 * 0.27083334F * 0.3323077F) * 0.7173913F * 0.06969697F
         + 0.030172413F * 1.6571429F;
      this.bipedLeftArm.rotateAngleZ = this.bipedLeftArm.rotateAngleZ
         - (MathHelper.cos(par3 * 0.61445785F * 0.14647059F) * 0.018656716F * 2.68F + 0.042682927F * 1.1714286F);
      this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX + MathHelper.sin(par3 * 9.0540544E-4F * 74.0F) * 0.095238104F * 0.525F;
      this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX - MathHelper.sin(par3 * 0.4489796F * 0.14922728F) * 2.8F * 0.017857144F;
   }
}
