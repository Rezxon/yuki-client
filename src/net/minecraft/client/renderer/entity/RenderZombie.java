package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.model.ModelZombieVillager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;

public class RenderZombie extends RenderBiped {
   private static final ResourceLocation zombiePigmanTextures = new ResourceLocation("textures/entity/zombie_pigman.png");
   private static final ResourceLocation zombieTextures = new ResourceLocation("textures/entity/zombie/zombie.png");
   private static final ResourceLocation zombieVillagerTextures = new ResourceLocation("textures/entity/zombie/zombie_villager.png");
   private ModelBiped field_82434_o;
   private ModelZombieVillager zombieVillagerModel;
   public ModelBiped field_82437_k;
   public ModelBiped field_82435_l;
   public ModelBiped field_82436_m;
   public ModelBiped field_82433_n;
   private int field_82431_q = 1;

   public RenderZombie() {
      super(new ModelZombie(), 2.6F * 0.1923077F, 1.0F);
      this.field_82434_o = this.modelBipedMain;
      this.zombieVillagerModel = new ModelZombieVillager();
   }

   @Override
   public void func_82421_b() {
      this.modelArmourChestplate = new ModelZombie(1.0F, true);
      this.field_82425_h = new ModelZombie(0.5967742F * 0.8378378F, true);
      this.field_82437_k = this.modelArmourChestplate;
      this.field_82435_l = this.field_82425_h;
      this.field_82436_m = new ModelZombieVillager(1.0F, 0.0F, true);
      this.field_82433_n = new ModelZombieVillager(0.3653846F * 1.3684211F, 0.0F, true);
   }

   public int shouldRenderPass(EntityZombie par1, int par2, float par3) {
      this.func_82427_a(par1);
      return super.shouldRenderPass((EntityLiving)par1, par2, par3);
   }

   public void doRender(EntityZombie par1, double par2, double par3, double par4, float par5, float par6) {
      this.func_82427_a(par1);
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   public ResourceLocation getEntityTexture(EntityZombie par1) {
      return par1 instanceof EntityPigZombie ? zombiePigmanTextures : (par1.isVillager() ? zombieVillagerTextures : zombieTextures);
   }

   public void renderEquippedItems(EntityZombie par1, float par2) {
      this.func_82427_a(par1);
      super.renderEquippedItems((EntityLiving)par1, par2);
   }

   private void func_82427_a(EntityZombie par1) {
      if (par1.isVillager()) {
         if (this.field_82431_q != this.zombieVillagerModel.func_82897_a()) {
            this.zombieVillagerModel = new ModelZombieVillager();
            this.field_82431_q = this.zombieVillagerModel.func_82897_a();
            this.field_82436_m = new ModelZombieVillager(1.0F, 0.0F, true);
            this.field_82433_n = new ModelZombieVillager(1.5F * 0.33333334F, 0.0F, true);
         }

         this.mainModel = this.zombieVillagerModel;
         this.modelArmourChestplate = this.field_82436_m;
         this.field_82425_h = this.field_82433_n;
      } else {
         this.mainModel = this.field_82434_o;
         this.modelArmourChestplate = this.field_82437_k;
         this.field_82425_h = this.field_82435_l;
      }

      this.modelBipedMain = (ModelBiped)this.mainModel;
   }

   public void rotateCorpse(EntityZombie par1, float par2, float par3, float par4) {
      if (par1.isConverting()) {
         par3 += (float)(Math.cos((double)par1.ticksExisted * 0.9677419F * 3.358333433419469) * 0.7479982848236056 * 4.2F * 0.15410959256435797 * 1.6222222F);
      }

      super.rotateCorpse(par1, par2, par3, par4);
   }

   @Override
   public void renderEquippedItems(EntityLiving par1, float par2) {
      this.renderEquippedItems((EntityZombie)par1, par2);
   }

   @Override
   public ResourceLocation getEntityTexture(EntityLiving par1) {
      return this.getEntityTexture((EntityZombie)par1);
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityZombie)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public int shouldRenderPass(EntityLiving par1, int par2, float par3) {
      return this.shouldRenderPass((EntityZombie)par1, par2, par3);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityZombie)par1, par2, par3);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityZombie)par1, par2);
   }

   @Override
   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      this.rotateCorpse((EntityZombie)par1, par2, par3, par4);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityZombie)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityZombie)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityZombie)par1, par2, par3, par4, par5, par6);
   }
}
