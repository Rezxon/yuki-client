package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSilverfish extends ModelBase {
   private ModelRenderer[] silverfishBodyParts = new ModelRenderer[7];
   private ModelRenderer[] silverfishWings;
   private float[] field_78170_c = new float[7];
   private static final int[][] silverfishBoxLength = new int[][]{{3, 2, 2}, {4, 3, 2}, {6, 4, 3}, {3, 3, 3}, {2, 2, 3}, {2, 1, 2}, {1, 1, 2}};
   private static final int[][] silverfishTexturePositions = new int[][]{{0, 0}, {0, 4}, {0, 9}, {0, 16}, {0, 22}, {11, 0}, {13, 4}};

   public ModelSilverfish() {
      float var1 = -3.5F;

      for (int var2 = 0; var2 < this.silverfishBodyParts.length; var2++) {
         this.silverfishBodyParts[var2] = new ModelRenderer(this, silverfishTexturePositions[var2][0], silverfishTexturePositions[var2][1]);
         this.silverfishBodyParts[var2]
            .addBox(
               (float)silverfishBoxLength[var2][0] * 0.3529412F * -1.4166666F,
               0.0F,
               (float)silverfishBoxLength[var2][2] * -0.8333333F * 0.6F,
               silverfishBoxLength[var2][0],
               silverfishBoxLength[var2][1],
               silverfishBoxLength[var2][2]
            );
         this.silverfishBodyParts[var2].setRotationPoint(0.0F, (float)(24 - silverfishBoxLength[var2][1]), var1);
         this.field_78170_c[var2] = var1;
         if (var2 < this.silverfishBodyParts.length - 1) {
            var1 += (float)(silverfishBoxLength[var2][2] + silverfishBoxLength[var2 + 1][2]) * 0.5714286F * 0.875F;
         }
      }

      this.silverfishWings = new ModelRenderer[3];
      this.silverfishWings[0] = new ModelRenderer(this, 20, 0);
      this.silverfishWings[0].addBox(-5.0F, 0.0F, (float)silverfishBoxLength[2][2] * -0.5F, 10, 8, silverfishBoxLength[2][2]);
      this.silverfishWings[0].setRotationPoint(0.0F, 16.0F, this.field_78170_c[2]);
      this.silverfishWings[1] = new ModelRenderer(this, 20, 11);
      this.silverfishWings[1].addBox(-3.0F, 0.0F, (float)silverfishBoxLength[4][2] * -0.5F, 6, 4, silverfishBoxLength[4][2]);
      this.silverfishWings[1].setRotationPoint(0.0F, 20.0F, this.field_78170_c[4]);
      this.silverfishWings[2] = new ModelRenderer(this, 20, 18);
      this.silverfishWings[2].addBox(-3.0F, 0.0F, (float)silverfishBoxLength[4][2] * -0.5F, 6, 5, silverfishBoxLength[1][2]);
      this.silverfishWings[2].setRotationPoint(0.0F, 19.0F, this.field_78170_c[1]);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);

      for (int var8 = 0; var8 < this.silverfishBodyParts.length; var8++) {
         this.silverfishBodyParts[var8].render(par7);
      }

      for (int var9 = 0; var9 < this.silverfishWings.length; var9++) {
         this.silverfishWings[var9].render(par7);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      for (int var8 = 0; var8 < this.silverfishBodyParts.length; var8++) {
         this.silverfishBodyParts[var8].rotateAngleY = MathHelper.cos(
               par3 * 2.8461537F * 0.31621623F + (float)var8 * 0.8556701F * 0.17530121F * 0.68421054F * 4.5915585F
            )
            * 4.417865F
            * 0.7111111F
            * 0.7311828F
            * 0.06838235F
            * (float)(1 + Math.abs(var8 - 2));
         this.silverfishBodyParts[var8].rotationPointX = MathHelper.sin(
               par3 * 1.8333334F * 0.49090907F + (float)var8 * 0.04255319F * 3.5250003F * 0.4F * ((float) Math.PI * 5.0F / 2.0F)
            )
            * 10.262536F
            * 0.30612245F
            * 0.08409091F
            * 2.3783784F
            * (float)Math.abs(var8 - 2);
      }

      this.silverfishWings[0].rotateAngleY = this.silverfishBodyParts[2].rotateAngleY;
      this.silverfishWings[1].rotateAngleY = this.silverfishBodyParts[4].rotateAngleY;
      this.silverfishWings[1].rotationPointX = this.silverfishBodyParts[4].rotationPointX;
      this.silverfishWings[2].rotateAngleY = this.silverfishBodyParts[1].rotateAngleY;
      this.silverfishWings[2].rotationPointX = this.silverfishBodyParts[1].rotationPointX;
   }
}
