package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class ModelEnderCrystal extends ModelBase {
   private ModelRenderer cube;
   private ModelRenderer glass = new ModelRenderer(this, "glass");
   private ModelRenderer base;

   public ModelEnderCrystal(float par1, boolean par2) {
      this.glass.setTextureOffset(0, 0).addBox((float)-4, (float)-4, (float)-4, 8, 8, 8);
      this.cube = new ModelRenderer(this, "cube");
      this.cube.setTextureOffset(32, 0).addBox((float)-4, (float)-4, (float)-4, 8, 8, 8);
      if (par2) {
         this.base = new ModelRenderer(this, "base");
         this.base.setTextureOffset(0, 16).addBox((float)-6, 0.0F, (float)-6, 12, 4, 12);
      }
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      GL11.glPushMatrix();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      GL11.glTranslatef(0.0F, 1.6428572F * -0.3043478F, 0.0F);
      if (this.base != null) {
         this.base.render(par7);
      }

      GL11.glRotatef(par3, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 1.04F * 0.7692308F + par4, 0.0F);
      GL11.glRotatef((float)60, 0.80138F * 0.88235295F, 0.0F, 7.5F * 0.09428F);
      this.glass.render(par7);
      float var8 = 0.79310346F * 1.1032609F;
      GL11.glScalef(var8, var8, var8);
      GL11.glRotatef((float)60, 0.82931477F * 0.85263157F, 0.0F, 1.3F * 0.5439231F);
      GL11.glRotatef(par3, 0.0F, 1.0F, 0.0F);
      this.glass.render(par7);
      GL11.glScalef(var8, var8, var8);
      GL11.glRotatef((float)60, 5.7210817F * 0.123595506F, 0.0F, 1.6002789F * 0.44186047F);
      GL11.glRotatef(par3, 0.0F, 1.0F, 0.0F);
      this.cube.render(par7);
      GL11.glPopMatrix();
   }
}
