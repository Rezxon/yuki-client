package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBlaze;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.util.ResourceLocation;

public class RenderBlaze extends RenderLiving {
   private static final ResourceLocation blazeTextures = new ResourceLocation("textures/entity/blaze.png");
   private int field_77068_a = ((ModelBlaze)this.mainModel).func_78104_a();

   public RenderBlaze() {
      super(new ModelBlaze(), 0.9054054F * 0.5522388F);
   }

   public void doRender(EntityBlaze par1, double par2, double par3, double par4, float par5, float par6) {
      int var10 = ((ModelBlaze)this.mainModel).func_78104_a();
      if (var10 != this.field_77068_a) {
         this.field_77068_a = var10;
         this.mainModel = new ModelBlaze();
      }

      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityBlaze par1) {
      return blazeTextures;
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBlaze)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBlaze)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityBlaze)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityBlaze)par1, par2, par3, par4, par5, par6);
   }
}
