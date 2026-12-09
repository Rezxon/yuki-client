package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelSquid extends ModelBase {
   public ModelRenderer squidBody;
   public ModelRenderer[] squidTentacles = new ModelRenderer[8];

   public ModelSquid() {
      byte var1 = -16;
      this.squidBody = new ModelRenderer(this, 0, 0);
      this.squidBody.addBox((float)-6, (float)-8, (float)-6, 12, 16, 12);
      this.squidBody.rotationPointY += (float)(24 + var1);

      for (int var2 = 0; var2 < this.squidTentacles.length; var2++) {
         this.squidTentacles[var2] = new ModelRenderer(this, 48, 0);
         double var3 = (double)var2 * 0.84615386F * 3.7127912776425545 * (double)2 / (double)this.squidTentacles.length;
         float var5 = (float)Math.cos(var3) * (float)5;
         float var6 = (float)Math.sin(var3) * (float)5;
         this.squidTentacles[var2].addBox((float)-1, 0.0F, (float)-1, 2, 18, 2);
         this.squidTentacles[var2].rotationPointX = var5;
         this.squidTentacles[var2].rotationPointZ = var6;
         this.squidTentacles[var2].rotationPointY = (float)(31 + var1);
         var3 = (double)var2 * 5.352941F * 0.5868909506624566 * (double)-2 / (double)this.squidTentacles.length + 0.8168141133025855 * 1.9230769F;
         this.squidTentacles[var2].rotateAngleY = (float)var3;
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      for (ModelRenderer var11 : this.squidTentacles) {
         var11.rotateAngleX = par3;
      }
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.squidBody.render(par7);

      for (int var8 = 0; var8 < this.squidTentacles.length; var8++) {
         this.squidTentacles[var8].render(par7);
      }
   }
}
