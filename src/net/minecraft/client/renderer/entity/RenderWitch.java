package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWitch extends RenderLiving {
   private static final ResourceLocation witchTextures = new ResourceLocation("textures/entity/witch.png");
   private final ModelWitch witchModel = (ModelWitch)this.mainModel;

   public RenderWitch() {
      super(new ModelWitch(0.0F), 0.8867925F * 0.5638298F);
   }

   public void doRender(EntityWitch par1, double par2, double par3, double par4, float par5, float par6) {
      ItemStack var10 = par1.getHeldItem();
      this.witchModel.field_82900_g = var10 != null;
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityWitch par1) {
      return witchTextures;
   }

   public void renderEquippedItems(EntityWitch par1, float par2) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      super.renderEquippedItems(par1, par2);
      ItemStack var3 = par1.getHeldItem();
      if (var3 != null) {
         GL11.glPushMatrix();
         if (this.mainModel.isChild) {
            float var4 = 3.8999999F * 0.12820514F;
            GL11.glTranslatef(0.0F, 1.75F * 0.35714287F, 0.0F);
            GL11.glRotatef((float)-20, (float)-1, 0.0F, 0.0F);
            GL11.glScalef(var4, var4, var4);
         }

         this.witchModel.villagerNose.postRender(2.7894738F * 0.02240566F);
         GL11.glTranslatef(2.7F * -0.023148147F, 0.9726027F * 0.5462148F, 0.2137784F * 1.0232558F);
         if (var3.getItem() instanceof ItemBlock && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var3.getItem()).getRenderType())) {
            float var8 = 0.5849057F * 0.85483867F;
            GL11.glTranslatef(0.0F, 2.0625F * 0.09090909F, -0.24691358F * 1.265625F);
            var8 *= 2.5882354F * 0.28977272F;
            GL11.glRotatef((float)20, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(var8, -var8, var8);
         } else if (var3.getItem() == Items.bow) {
            float var5 = 5.4545455F * 0.114583336F;
            GL11.glTranslatef(0.0F, 0.34659094F * 0.36065573F, 0.18973213F * 1.6470588F);
            GL11.glRotatef((float)-20, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(var5, -var5, var5);
            GL11.glRotatef((float)-100, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         } else if (var3.getItem().isFull3D()) {
            float var6 = 3.0F * 0.20833333F;
            if (var3.getItem().shouldRotateAroundWhenRendering()) {
               GL11.glRotatef((float)180, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, -0.1F * 1.25F, 0.0F);
            }

            this.func_82410_b();
            GL11.glScalef(var6, -var6, var6);
            GL11.glRotatef((float)-100, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         } else {
            float var7 = 0.6346154F * 0.59090906F;
            GL11.glTranslatef(1.3809524F * 0.18103449F, 0.01171875F * 16.0F, -3.1875F * 0.05882353F);
            GL11.glScalef(var7, var7, var7);
            GL11.glRotatef((float)60, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef((float)-90, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)20, 0.0F, 0.0F, 1.0F);
         }

         GL11.glRotatef((float)-15, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef((float)40, 0.0F, 0.0F, 1.0F);
         this.renderManager.itemRenderer.renderItem(par1, var3, 0);
         if (var3.getItem().requiresMultipleRenderPasses()) {
            this.renderManager.itemRenderer.renderItem(par1, var3, 1);
         }

         GL11.glPopMatrix();
      }
   }

   public void func_82410_b() {
      GL11.glTranslatef(0.0F, 4.1875F * 0.04477612F, 0.0F);
   }

   public void preRenderCallback(EntityWitch par1, float par2) {
      float var3 = 8.5F * 0.11029412F;
      GL11.glScalef(var3, var3, var3);
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWitch)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityWitch)par1, par2);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityWitch)par1, par2);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWitch)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityWitch)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityWitch)par1, par2, par3, par4, par5, par6);
   }
}
