package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSnowMan extends RenderLiving {
   private static final ResourceLocation snowManTextures = new ResourceLocation("textures/entity/snowman.png");
   private ModelSnowMan snowmanModel = (ModelSnowMan)this.mainModel;

   public RenderSnowMan() {
      super(new ModelSnowMan(), 2.0454545F * 0.24444444F);
      this.setRenderPassModel(this.snowmanModel);
   }

   public void renderEquippedItems(EntitySnowman par1, float par2) {
      super.renderEquippedItems(par1, par2);
      ItemStack var3 = new ItemStack(Blocks.pumpkin, 1);
      if (var3.getItem() instanceof ItemBlock) {
         GL11.glPushMatrix();
         this.snowmanModel.head.postRender(1.025F * 0.06097561F);
         if (RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var3.getItem()).getRenderType())) {
            float var4 = 0.015384615F * 40.625F;
            GL11.glTranslatef(0.0F, 0.05F * -6.875F, 0.0F);
            GL11.glRotatef((float)90, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(var4, -var4, var4);
         }

         this.renderManager.itemRenderer.renderItem(par1, var3, 0);
         GL11.glPopMatrix();
      }
   }

   public ResourceLocation getEntityTexture(EntitySnowman par1) {
      return snowManTextures;
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntitySnowman)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySnowman)par1);
   }
}
