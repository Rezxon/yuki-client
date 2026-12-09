package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelVillager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderVillager extends RenderLiving {
   private static final ResourceLocation villagerTextures = new ResourceLocation("textures/entity/villager/villager.png");
   private static final ResourceLocation farmerVillagerTextures = new ResourceLocation("textures/entity/villager/farmer.png");
   private static final ResourceLocation librarianVillagerTextures = new ResourceLocation("textures/entity/villager/librarian.png");
   private static final ResourceLocation priestVillagerTextures = new ResourceLocation("textures/entity/villager/priest.png");
   private static final ResourceLocation smithVillagerTextures = new ResourceLocation("textures/entity/villager/smith.png");
   private static final ResourceLocation butcherVillagerTextures = new ResourceLocation("textures/entity/villager/butcher.png");
   public ModelVillager villagerModel = (ModelVillager)this.mainModel;

   public RenderVillager() {
      super(new ModelVillager(0.0F), 1.9722223F * 0.2535211F);
   }

   public int shouldRenderPass(EntityVillager par1, int par2, float par3) {
      return -1;
   }

   public void doRender(EntityVillager par1, double par2, double par3, double par4, float par5, float par6) {
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityVillager par1) {
      switch (par1.getProfession()) {
         case 0:
            return farmerVillagerTextures;
         case 1:
            return librarianVillagerTextures;
         case 2:
            return priestVillagerTextures;
         case 3:
            return smithVillagerTextures;
         case 4:
            return butcherVillagerTextures;
         default:
            return villagerTextures;
      }
   }

   public void renderEquippedItems(EntityVillager par1, float par2) {
      super.renderEquippedItems(par1, par2);
   }

   public void preRenderCallback(EntityVillager par1, float par2) {
      float var3 = 0.38896278F * 2.4102564F;
      if (par1.z_() < 0) {
         var3 = (float)((double)var3 * 0.7340425355043714 * 0.68115944F);
         this.shadowSize = 0.44375F * 0.5633803F;
      } else {
         this.shadowSize = 3.375F * 0.14814815F;
      }

      GL11.glScalef(var3, var3, var3);
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityVillager)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityVillager)par1, par2);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityVillager)par1, par2, par3);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityVillager)par1, par2);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityVillager)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityVillager)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityVillager)par1, par2, par3, par4, par5, par6);
   }
}
