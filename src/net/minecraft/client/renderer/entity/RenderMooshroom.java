package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMooshroom extends RenderLiving {
   private static final ResourceLocation mooshroomTextures = new ResourceLocation("textures/entity/cow/mooshroom.png");

   public RenderMooshroom(ModelBase par1, float par2) {
      super(par1, par2);
   }

   public void doRender(EntityMooshroom par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityMooshroom par1) {
      return mooshroomTextures;
   }

   public void renderEquippedItems(EntityMooshroom par1, float par2) {
      super.renderEquippedItems(par1, par2);
      if (!par1.l_()) {
         this.bindTexture(TextureMap.locationBlocksTexture);
         GL11.glEnable(2884);
         GL11.glPushMatrix();
         GL11.glScalef(1.0F, (float)-1, 1.0F);
         GL11.glTranslatef(1.3559322F * 0.1475F, 1.1794872F * 0.33913043F, 0.17741935F * 2.818182F);
         GL11.glRotatef((float)42, 0.0F, 1.0F, 0.0F);
         this.field_147909_c.renderBlockAsItem(Blocks.red_mushroom, 0, 1.0F);
         GL11.glTranslatef(1.6060606F * 0.062264152F, 0.0F, -0.425F * 1.4117647F);
         GL11.glRotatef((float)42, 0.0F, 1.0F, 0.0F);
         this.field_147909_c.renderBlockAsItem(Blocks.red_mushroom, 0, 1.0F);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         ((ModelQuadruped)this.mainModel).head.postRender(0.08630953F * 0.7241379F);
         GL11.glScalef(1.0F, (float)-1, 1.0F);
         GL11.glTranslatef(0.0F, 1.140625F * 0.65753424F, -0.4387097F * 0.45588234F);
         GL11.glRotatef((float)12, 0.0F, 1.0F, 0.0F);
         this.field_147909_c.renderBlockAsItem(Blocks.red_mushroom, 0, 1.0F);
         GL11.glPopMatrix();
         GL11.glDisable(2884);
      }
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityMooshroom)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityMooshroom)par1, par2);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityMooshroom)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityMooshroom)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityMooshroom)par1, par2, par3, par4, par5, par6);
   }
}
