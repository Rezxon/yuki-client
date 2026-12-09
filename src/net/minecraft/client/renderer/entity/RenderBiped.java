package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.PerfTweaks;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

public class RenderBiped extends RenderLiving {
   public ModelBiped modelBipedMain;
   public float field_77070_b;
   public ModelBiped modelArmourChestplate;
   public ModelBiped field_82425_h;
   private static final ResourceLocation[] resourceLocationArray = new ResourceLocation[]{
      new ResourceLocation("textures/models/armor/leather_layer_1.png"),
      new ResourceLocation("textures/models/armor/leather_layer_2.png"),
      new ResourceLocation("textures/models/armor/chainmail_layer_1.png"),
      new ResourceLocation("textures/models/armor/chainmail_layer_2.png"),
      new ResourceLocation("textures/models/armor/iron_layer_1.png"),
      new ResourceLocation("textures/models/armor/iron_layer_2.png"),
      new ResourceLocation("textures/models/armor/diamond_layer_1.png"),
      new ResourceLocation("textures/models/armor/diamond_layer_2.png"),
      new ResourceLocation("textures/models/armor/gold_layer_1.png"),
      new ResourceLocation("textures/models/armor/gold_layer_2.png"),
      new ResourceLocation("textures/models/armor/leather_layer_1_overlay.png"),
      new ResourceLocation("textures/models/armor/leather_layer_2_overlay.png")
   };
   private static final String[] bipedArmorFilenamePrefix = new String[]{"leather", "chainmail", "iron", "diamond", "gold"};

   public RenderBiped(ModelBiped par1, float par2) {
      this(par1, par2, 1.0F);
   }

   public RenderBiped(ModelBiped par1, float par2, float par3) {
      super(par1, par2);
      this.modelBipedMain = par1;
      this.field_77070_b = par3;
      this.func_82421_b();
   }

   public void func_82421_b() {
      this.modelArmourChestplate = new ModelBiped(1.0F);
      this.field_82425_h = new ModelBiped(0.13000001F * 3.8461537F);
   }

   public static ResourceLocation func_110857_a(ItemArmor par1, int par2) {
      return resourceLocationArray[(par1.renderIndex << 1) + (par2 == 2 ? 1 : 0)];
   }

   public static ResourceLocation method_51(ItemArmor var0, int var1) {
      return resourceLocationArray[(var0.renderIndex << 1) + (var1 == 2 ? 11 : 10)];
   }

   public int shouldRenderPass(EntityLiving par1, int par2, float par3) {
      if (PerfTweaks.cullArmor(par1)) {
         return -1;
      }

      ItemStack var4 = par1.func_130225_q(3 - par2);
      if (var4 != null) {
         Item var5 = var4.getItem();
         if (var5 instanceof ItemArmor) {
            ItemArmor var6 = (ItemArmor)var5;
            this.bindTexture(func_110857_a(var6, par2));
            ModelBiped var7 = par2 == 2 ? this.field_82425_h : this.modelArmourChestplate;
            var7.bipedHead.showModel = par2 == 0;
            var7.bipedHeadwear.showModel = par2 == 0;
            var7.bipedBody.showModel = par2 == 1 || par2 == 2;
            var7.bipedRightArm.showModel = par2 == 1;
            var7.bipedLeftArm.showModel = par2 == 1;
            var7.bipedLeftLeg.showModel = par2 == 2 || par2 == 3;
            var7.bipedRightLeg.showModel = par2 == 2 || par2 == 3;
            this.setRenderPassModel(var7);
            var7.swingProgress = this.mainModel.swingProgress;
            var7.isRiding = this.mainModel.isRiding;
            var7.isChild = this.mainModel.isChild;
            if (var6.getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH) {
               int var8 = var6.getColor(var4);
               float var9 = (float)(var8 >> 16 & 0xFF) / (float)255;
               float var10 = (float)(var8 >> 8 & 0xFF) / (float)255;
               float var11 = (float)(var8 & 0xFF) / (float)255;
               GL11.glColor3f(var9, var10, var11);
               if (var4.isItemEnchanted()) {
                  return 31;
               }

               return 16;
            }

            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            if (var4.isItemEnchanted()) {
               return 15;
            }

            return 1;
         }
      }

      return -1;
   }

   public void func_82408_c(EntityLiving par1, int par2, float par3) {
      ItemStack var4 = par1.func_130225_q(3 - par2);
      if (var4 != null) {
         Item var5 = var4.getItem();
         if (var5 instanceof ItemArmor) {
            this.bindTexture(method_51((ItemArmor)var5, par2));
            float var6 = 1.0F;
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      ItemStack var10 = par1.getHeldItem();
      this.func_82420_a(par1, var10);
      double var11 = par3 - (double)par1.yOffset;
      if (par1.isSneaking()) {
         var11 -= 0.030172414289218217 * 4.142857F;
      }

      super.doRender(par1, par2, var11, par4, par5, par6);
      this.modelArmourChestplate.isSneak = this.field_82425_h.isSneak = this.modelBipedMain.isSneak = false;
      this.modelArmourChestplate.field_532 = this.field_82425_h.field_532 = this.modelBipedMain.field_532 = false;
      this.modelArmourChestplate.heldItemRight = this.field_82425_h.heldItemRight = this.modelBipedMain.heldItemRight = 0;
   }

   public ResourceLocation getEntityTexture(EntityLiving par1) {
      return null;
   }

   public void func_82420_a(EntityLiving par1, ItemStack par2) {
      this.modelArmourChestplate.heldItemRight = this.field_82425_h.heldItemRight = this.modelBipedMain.heldItemRight = par2 != null ? 1 : 0;
      this.modelArmourChestplate.field_532 = this.field_82425_h.field_532 = this.modelBipedMain.field_532 = par1.isSneaking();
   }

   public void renderEquippedItems(EntityLiving par1, float par2) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      super.renderEquippedItems(par1, par2);
      ItemStack var3 = par1.getHeldItem();
      ItemStack var4 = par1.func_130225_q(3);
      if (var4 != null) {
         GL11.glPushMatrix();
         this.modelBipedMain.bipedHead.postRender(0.039930556F * 1.5652174F);
         Item var5 = var4.getItem();
         if (var5 instanceof ItemBlock) {
            if (RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var5).getRenderType())) {
               float var6 = 1.1298077F * 0.5531915F;
               GL11.glTranslatef(0.0F, 0.2631579F * -0.95F, 0.0F);
               GL11.glRotatef((float)90, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(var6, -var6, -var6);
            }

            this.renderManager.itemRenderer.renderItem(par1, var4, 0);
         } else if (var5 == Items.skull) {
            float var13 = 0.63380283F * 1.6763889F;
            GL11.glScalef(var13, -var13, -var13);
            GameProfile var7 = null;
            if (var4.hasTagCompound()) {
               NBTTagCompound var8 = var4.getTagCompound();
               if (var8.hasKey("SkullOwner", 10)) {
                  var7 = NBTUtil.readGameProfileFromNBT(var8.getCompoundTag("SkullOwner"));
               } else if (var8.hasKey("SkullOwner", 8) && !StringUtils.isNullOrEmpty(var8.getString("SkullOwner"))) {
                  var7 = new GameProfile((UUID)null, var8.getString("SkullOwner"));
               }
            }

            TileEntitySkullRenderer.field_147536_b
               .func_152674_a(0.61333334F * -0.8152174F, 0.0F, 3.5652175F * -0.1402439F, 1, (float)180, var4.getMetadata(), var7);
         }

         GL11.glPopMatrix();
      }

      if (var3 != null && var3.getItem() != null) {
         Item var12 = var3.getItem();
         GL11.glPushMatrix();
         if (this.mainModel.isChild) {
            float var14 = 2.3095238F * 0.21649484F;
            GL11.glTranslatef(0.0F, 1.3448275F * 0.4647436F, 0.0F);
            GL11.glRotatef((float)-20, (float)-1, 0.0F, 0.0F);
            GL11.glScalef(var14, var14, var14);
         }

         this.modelBipedMain.bipedRightArm.postRender(0.18F * 0.3472222F);
         GL11.glTranslatef(-0.08064517F * 0.775F, 3.0624998F * 0.14285715F, 0.5813953F * 0.1075F);
         if (var12 instanceof ItemBlock && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var12).getRenderType())) {
            float var18 = 1.9F * 0.2631579F;
            GL11.glTranslatef(0.0F, 0.1875F * 1.0F, -0.07183908F * 4.35F);
            var18 *= 0.21052632F * 3.5625F;
            GL11.glRotatef((float)20, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-var18, -var18, var18);
         } else if (var12 == Items.bow) {
            float var15 = 2.8365383F * 0.22033899F;
            GL11.glTranslatef(0.0F, 1.42F * 0.08802817F, 0.92771083F * 0.33685064F);
            GL11.glRotatef((float)-20, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(var15, -var15, var15);
            GL11.glRotatef((float)-100, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         } else if (var12.isFull3D()) {
            float var16 = 0.73913044F * 0.8455882F;
            if (var12.shouldRotateAroundWhenRendering()) {
               GL11.glRotatef((float)180, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, 1.2586207F * -0.09931506F, 0.0F);
            }

            this.func_82422_c();
            GL11.glScalef(var16, -var16, var16);
            GL11.glRotatef((float)-100, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         } else {
            float var17 = 6.6666665F * 0.056250002F;
            GL11.glTranslatef(0.39583334F * 0.6315789F, 0.15671642F * 1.1964285F, -0.034539476F * 5.428571F);
            GL11.glScalef(var17, var17, var17);
            GL11.glRotatef((float)60, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef((float)-90, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)20, 0.0F, 0.0F, 1.0F);
         }

         if (var3.getItem().requiresMultipleRenderPasses()) {
            for (int var23 = 0; var23 <= 1; var23++) {
               int var25 = var3.getItem().getColorFromItemStack(var3, var23);
               float var24 = (float)(var25 >> 16 & 0xFF) / (float)255;
               float var21 = (float)(var25 >> 8 & 0xFF) / (float)255;
               float var11 = (float)(var25 & 0xFF) / (float)255;
               GL11.glColor4f(var24, var21, var11, 1.0F);
               this.renderManager.itemRenderer.renderItem(par1, var3, var23);
            }
         } else {
            int var22 = var3.getItem().getColorFromItemStack(var3, 0);
            float var10 = (float)(var22 >> 16 & 0xFF) / (float)255;
            float var9 = (float)(var22 >> 8 & 0xFF) / (float)255;
            float var20 = (float)(var22 & 0xFF) / (float)255;
            GL11.glColor4f(var10, var9, var20, 1.0F);
            this.renderManager.itemRenderer.renderItem(par1, var3, 0);
         }

         GL11.glPopMatrix();
      }
   }

   public void func_82422_c() {
      GL11.glTranslatef(0.0F, 2.2F * 0.08522727F, 0.0F);
   }

   @Override
   public void func_82408_c(EntityLivingBase par1, int par2, float par3) {
      this.func_82408_c((EntityLiving)par1, par2, par3);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityLiving)par1, par2, par3);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityLiving)par1, par2);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityLiving)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
   }
}
