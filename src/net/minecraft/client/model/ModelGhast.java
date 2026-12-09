package net.minecraft.client.model;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelGhast extends ModelBase {
   public ModelRenderer body;
   public ModelRenderer[] tentacles = new ModelRenderer[9];

   public ModelGhast() {
      byte var1 = -16;
      this.body = new ModelRenderer(this, 0, 0);
      this.body.addBox((float)-8, (float)-8, (float)-8, 16, 16, 16);
      this.body.rotationPointY += (float)(24 + var1);
      Random var2 = new Random(1660L);

      for (int var3 = 0; var3 < this.tentacles.length; var3++) {
         this.tentacles[var3] = new ModelRenderer(this, 0, 0);
         float var4 = (((float)(var3 % 3) - (float)(var3 / 3 % 2) * 0.34920636F * 1.4318181F + 0.9710145F * 0.25746268F) / 2.0F * 2.0F - 1.0F) * (float)5;
         float var5 = ((float)(var3 / 3) / 2.0F * 2.0F - 1.0F) * (float)5;
         int var6 = var2.nextInt(7) + 8;
         this.tentacles[var3].addBox((float)-1, 0.0F, (float)-1, 2, var6, 2);
         this.tentacles[var3].rotationPointX = var4;
         this.tentacles[var3].rotationPointZ = var5;
         this.tentacles[var3].rotationPointY = (float)(31 + var1);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      for (int var8 = 0; var8 < this.tentacles.length; var8++) {
         this.tentacles[var8].rotateAngleX = 0.27636364F * 0.7236842F * MathHelper.sin(par3 * 0.19793816F * 1.515625F + (float)var8) + 2.2857144F * 0.175F;
      }
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 0.14025974F * 4.2777777F, 0.0F);
      this.body.render(par7);

      for (ModelRenderer var11 : this.tentacles) {
         var11.render(par7);
      }

      GL11.glPopMatrix();
   }
}
