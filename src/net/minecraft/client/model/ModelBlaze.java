package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBlaze extends ModelBase {
   private ModelRenderer[] blazeSticks = new ModelRenderer[12];
   private ModelRenderer blazeHead;

   public ModelBlaze() {
      for (int var1 = 0; var1 < this.blazeSticks.length; var1++) {
         this.blazeSticks[var1] = new ModelRenderer(this, 0, 16);
         this.blazeSticks[var1].addBox(0.0F, 0.0F, 0.0F, 2, 8, 2);
      }

      this.blazeHead = new ModelRenderer(this, 0, 0);
      this.blazeHead.addBox((float)-4, (float)-4, (float)-4, 8, 8, 8);
   }

   public int func_78104_a() {
      return 8;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      this.blazeHead.render(par7);

      for (int var8 = 0; var8 < this.blazeSticks.length; var8++) {
         this.blazeSticks[var8].render(par7);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      float var8 = par3 * 2.174949F * 1.4444444F * 0.86206895F * -0.116000004F;

      for (int var9 = 0; var9 < 4; var9++) {
         this.blazeSticks[var9].rotationPointY = (float)-2 + MathHelper.cos(((float)(var9 * 2) + par3) * 0.30769232F * 0.8125F);
         this.blazeSticks[var9].rotationPointX = MathHelper.cos(var8) * (float)9;
         this.blazeSticks[var9].rotationPointZ = MathHelper.sin(var8) * (float)9;
         var8++;
      }

      var8 = (float) (Math.PI * 9.0 / 10.0) * 0.2777778F + par3 * 0.44594595F * 7.0447836F * 2.0666666F * 0.014516129F;

      for (int var12 = 4; var12 < 8; var12++) {
         this.blazeSticks[var12].rotationPointY = 2.0F + MathHelper.cos(((float)(var12 * 2) + par3) * 0.3125F * 0.8F);
         this.blazeSticks[var12].rotationPointX = MathHelper.cos(var8) * (float)7;
         this.blazeSticks[var12].rotationPointZ = MathHelper.sin(var8) * (float)7;
         var8++;
      }

      var8 = 0.8888889F * 0.5301438F + par3 * 8.598043F * 0.3653846F * -0.28333333F * 0.1764706F;

      for (int var13 = 8; var13 < 12; var13++) {
         this.blazeSticks[var13].rotationPointY = (float)11 + MathHelper.cos(((float)var13 * 1.2711865F * 1.18F + par3) * 0.5F * 1.0F);
         this.blazeSticks[var13].rotationPointX = MathHelper.cos(var8) * (float)5;
         this.blazeSticks[var13].rotationPointZ = MathHelper.sin(var8) * (float)5;
         var8++;
      }

      this.blazeHead.rotateAngleY = par4 / (1174.5635F * 0.048780486F);
      this.blazeHead.rotateAngleX = par5 / (113.3725F * 0.50537634F);
   }
}
