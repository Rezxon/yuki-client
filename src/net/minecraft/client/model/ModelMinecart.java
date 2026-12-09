package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelMinecart extends ModelBase {
   public ModelRenderer[] sideModels = new ModelRenderer[7];

   public ModelMinecart() {
      this.sideModels[0] = new ModelRenderer(this, 0, 10);
      this.sideModels[1] = new ModelRenderer(this, 0, 0);
      this.sideModels[2] = new ModelRenderer(this, 0, 0);
      this.sideModels[3] = new ModelRenderer(this, 0, 0);
      this.sideModels[4] = new ModelRenderer(this, 0, 0);
      this.sideModels[5] = new ModelRenderer(this, 44, 10);
      byte var1 = 20;
      byte var2 = 8;
      byte var3 = 16;
      byte var4 = 4;
      this.sideModels[0].addBox((float)(-var1 / 2), (float)(-var3 / 2), (float)-1, var1, var3, 2, 0.0F);
      this.sideModels[0].setRotationPoint(0.0F, (float)var4, 0.0F);
      this.sideModels[5].addBox((float)(-var1 / 2 + 1), (float)(-var3 / 2 + 1), (float)-1, var1 - 2, var3 - 2, 1, 0.0F);
      this.sideModels[5].setRotationPoint(0.0F, (float)var4, 0.0F);
      this.sideModels[1].addBox((float)(-var1 / 2 + 2), (float)(-var2 - 1), (float)-1, var1 - 4, var2, 2, 0.0F);
      this.sideModels[1].setRotationPoint((float)(-var1 / 2 + 1), (float)var4, 0.0F);
      this.sideModels[2].addBox((float)(-var1 / 2 + 2), (float)(-var2 - 1), (float)-1, var1 - 4, var2, 2, 0.0F);
      this.sideModels[2].setRotationPoint((float)(var1 / 2 - 1), (float)var4, 0.0F);
      this.sideModels[3].addBox((float)(-var1 / 2 + 2), (float)(-var2 - 1), (float)-1, var1 - 4, var2, 2, 0.0F);
      this.sideModels[3].setRotationPoint(0.0F, (float)var4, (float)(-var3 / 2 + 1));
      this.sideModels[4].addBox((float)(-var1 / 2 + 2), (float)(-var2 - 1), (float)-1, var1 - 4, var2, 2, 0.0F);
      this.sideModels[4].setRotationPoint(0.0F, (float)var4, (float)(var3 / 2 - 1));
      this.sideModels[0].rotateAngleX = 0.68421054F * 2.2957792F;
      this.sideModels[1].rotateAngleY = 1.6190476F * 2.9105933F;
      this.sideModels[2].rotateAngleY = 0.84810126F * 1.852133F;
      this.sideModels[3].rotateAngleY = 2.7131937F * 1.1578947F;
      this.sideModels[5].rotateAngleX = (float) (-Math.PI / 8) * 4.0F;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.sideModels[5].rotationPointY = (float)4 - par4;

      for (int var8 = 0; var8 < 6; var8++) {
         this.sideModels[var8].render(par7);
      }
   }
}
