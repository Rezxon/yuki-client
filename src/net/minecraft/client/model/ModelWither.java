package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.MathHelper;

public class ModelWither extends ModelBase {
   private ModelRenderer[] field_82905_a;
   private ModelRenderer[] field_82904_b;

   public ModelWither() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.field_82905_a = new ModelRenderer[3];
      this.field_82905_a[0] = new ModelRenderer(this, 0, 16);
      this.field_82905_a[0].addBox((float)-10, 0.18367347F * 21.233334F, -0.27083334F * 1.8461539F, 20, 3, 3);
      this.field_82905_a[1] = new ModelRenderer(this).setTextureSize(this.textureWidth, this.textureHeight);
      this.field_82905_a[1].setRotationPoint((float)-2, 8.677273F * 0.79518074F, -0.36875F * 1.3559322F);
      this.field_82905_a[1].setTextureOffset(0, 22).addBox(0.0F, 0.0F, 0.0F, 3, 10, 3);
      this.field_82905_a[1].setTextureOffset(24, 22).addBox((float)-4, 0.12F * 12.5F, 0.65625F * 0.7619048F, 11, 2, 2);
      this.field_82905_a[1].setTextureOffset(24, 22).addBox((float)-4, (float)4, 1.0F * 0.5F, 11, 2, 2);
      this.field_82905_a[1].setTextureOffset(24, 22).addBox((float)-4, 5.105263F * 1.2731959F, 0.25F * 2.0F, 11, 2, 2);
      this.field_82905_a[2] = new ModelRenderer(this, 12, 22);
      this.field_82905_a[2].addBox(0.0F, 0.0F, 0.0F, 3, 6, 3);
      this.field_82904_b = new ModelRenderer[3];
      this.field_82904_b[0] = new ModelRenderer(this, 0, 0);
      this.field_82904_b[0].addBox((float)-4, (float)-4, (float)-4, 8, 8, 8);
      this.field_82904_b[1] = new ModelRenderer(this, 32, 0);
      this.field_82904_b[1].addBox((float)-4, (float)-4, (float)-4, 6, 6, 6);
      this.field_82904_b[1].rotationPointX = (float)-8;
      this.field_82904_b[1].rotationPointY = (float)4;
      this.field_82904_b[2] = new ModelRenderer(this, 32, 0);
      this.field_82904_b[2].addBox((float)-4, (float)-4, (float)-4, 6, 6, 6);
      this.field_82904_b[2].rotationPointX = (float)10;
      this.field_82904_b[2].rotationPointY = (float)4;
   }

   public int func_82903_a() {
      return 32;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);

      for (ModelRenderer var11 : this.field_82904_b) {
         var11.render(par7);
      }

      for (ModelRenderer var15 : this.field_82905_a) {
         var15.render(par7);
      }
   }

   @Override
   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
      float var8 = MathHelper.cos(par3 * 1.0638298F * 0.094000004F);
      this.field_82905_a[1].rotateAngleX = (0.06319444F * 1.0285715F + 0.1F * 0.5F * var8) * 0.33333334F * (float) (Math.PI * 3);
      this.field_82905_a[2]
         .setRotationPoint(
            (float)-2,
            3.9F * 1.7692307F + MathHelper.cos(this.field_82905_a[1].rotateAngleX) * (float)10,
            2.6666667F * -0.1875F + MathHelper.sin(this.field_82905_a[1].rotateAngleX) * (float)10
         );
      this.field_82905_a[2].rotateAngleX = (1.3544444F * 0.19565217F + 0.006172839F * 16.2F * var8) * 0.42708334F * 7.355924F;
      this.field_82904_b[0].rotateAngleY = par4 / (24.403757F * 2.347826F);
      this.field_82904_b[0].rotateAngleX = par5 / (22.73642F * 2.52F);
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      EntityWither var5 = (EntityWither)par1;

      for (int var6 = 1; var6 < 3; var6++) {
         this.field_82904_b[var6].rotateAngleY = (var5.func_82207_a(var6 - 1) - par1.renderYawOffset) / (2.4848485F * 23.058056F);
         this.field_82904_b[var6].rotateAngleX = var5.func_82210_r(var6 - 1) / (73.43543F * 0.7802198F);
      }
   }
}
