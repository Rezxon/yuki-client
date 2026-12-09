package net.minecraft.client.renderer.entity;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

public class RenderPlayer extends RendererLivingEntity {
   private static final ResourceLocation steveTextures = new ResourceLocation("textures/entity/steve.png");
   // All players use the classic ModelBiped geometry; slim models were removed.
   private ModelBiped modelBipedMain;
   private ModelBiped modelArmorChestplate;
   private ModelBiped modelArmor;

   public RenderPlayer() {
      super(new ModelBiped(0.0F), 0.35714287F * 1.4F);
      this.modelBipedMain = (ModelBiped)this.mainModel;
      this.modelArmorChestplate = new ModelBiped(1.0F);
      this.modelArmor = new ModelBiped(8.1F * 0.061728396F);
   }

   public int shouldRenderPass(AbstractClientPlayer par1, int par2, float par3) {
      ItemStack var4 = par1.inventory.armorItemInSlot(3 - par2);
      if (var4 != null) {
         Item var5 = var4.getItem();
         if (var5 instanceof ItemArmor) {
            ItemArmor var6 = (ItemArmor)var5;
            this.bindTexture(RenderBiped.func_110857_a(var6, par2));
            ModelBiped var7 = par2 == 2 ? this.modelArmor : this.modelArmorChestplate;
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

   public void func_82408_c(AbstractClientPlayer par1, int par2, float par3) {
      ItemStack var4 = par1.inventory.armorItemInSlot(3 - par2);
      if (var4 != null) {
         Item var5 = var4.getItem();
         if (var5 instanceof ItemArmor) {
            this.bindTexture(RenderBiped.method_51((ItemArmor)var5, par2));
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
         }
      }
   }

   public void doRender(AbstractClientPlayer par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      ItemStack var10 = par1.inventory.getCurrentItem();
      this.modelArmorChestplate.heldItemRight = this.modelArmor.heldItemRight = this.modelBipedMain.heldItemRight = var10 != null ? 1 : 0;
      if (var10 != null && par1.getItemInUseCount() > 0) {
         EnumAction var11 = var10.getItemUseAction();
         if (var11 == EnumAction.block) {
            this.modelArmorChestplate.heldItemRight = this.modelArmor.heldItemRight = this.modelBipedMain.heldItemRight = 3;
         } else if (var11 == EnumAction.bow) {
            this.modelArmorChestplate.isSneak = this.modelArmor.isSneak = this.modelBipedMain.isSneak = true;
         }
      }

      this.modelArmorChestplate.field_532 = this.modelArmor.field_532 = this.modelBipedMain.field_532 = par1.isSneaking();
      double var13 = par3 - (double)par1.yOffset;
      if (par1.isSneaking() && !(par1 instanceof EntityPlayerSP)) {
         var13 -= 0.75 * 0.16666666666666666;
      }

      super.doRender((EntityLivingBase)par1, par2, var13, par4, par5, par6);
      this.modelArmorChestplate.isSneak = this.modelArmor.isSneak = this.modelBipedMain.isSneak = false;
      this.modelArmorChestplate.field_532 = this.modelArmor.field_532 = this.modelBipedMain.field_532 = false;
      this.modelArmorChestplate.heldItemRight = this.modelArmor.heldItemRight = this.modelBipedMain.heldItemRight = 0;
      this.modelArmorChestplate.isRiding = this.modelArmor.isRiding = this.modelBipedMain.isRiding = false;
   }

   public ResourceLocation getEntityTexture(AbstractClientPlayer par1) {
      return par1.getLocationSkin();
   }

   public void renderEquippedItems(AbstractClientPlayer par1, float par2) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      super.renderEquippedItems(par1, par2);
      super.renderArrowsStuckInEntity(par1, par2);
      ItemStack var3 = par1.inventory.armorItemInSlot(3);
      if (var3 != null) {
         GL11.glPushMatrix();
         this.modelBipedMain.bipedHead.postRender(0.703125F * 0.08888889F);
         if (var3.getItem() instanceof ItemBlock) {
            if (RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var3.getItem()).getRenderType())) {
               float var4 = 0.85784316F * 0.7285714F;
               GL11.glTranslatef(0.0F, 0.7297297F * -0.3425926F, 0.0F);
               GL11.glRotatef((float)90, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(var4, -var4, -var4);
            }

            this.renderManager.itemRenderer.renderItem(par1, var3, 0);
         } else if (var3.getItem() == Items.skull) {
            float var21 = 0.6984127F * 1.5213068F;
            GL11.glScalef(var21, -var21, -var21);
            GameProfile var5 = null;
            if (var3.hasTagCompound()) {
               NBTTagCompound var6 = var3.getTagCompound();
               if (var6.hasKey("SkullOwner", 10)) {
                  var5 = NBTUtil.readGameProfileFromNBT(var6.getCompoundTag("SkullOwner"));
               } else if (var6.hasKey("SkullOwner", 8) && !StringUtils.isNullOrEmpty(var6.getString("SkullOwner"))) {
                  var5 = new GameProfile((UUID)null, var6.getString("SkullOwner"));
               }
            }

            TileEntitySkullRenderer.field_147536_b
               .func_152674_a(1.7368422F * -0.28787878F, 0.0F, -1.1346154F * 0.44067797F, 1, (float)180, var3.getMetadata(), var5);
         }

         GL11.glPopMatrix();
      }

      boolean var27 = par1.hasSkin();
      if (var27 && !par1.isInvisible() && !par1.getHideCape()) {
         this.bindTexture(par1.getLocationCape());
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, 2.0625F * 0.060606062F);
         double var7 = par1.field_71096_bN
            + (par1.field_71095_bQ - par1.field_71096_bN) * (double)par2
            - (par1.prevPosX + (par1.posX - par1.prevPosX) * (double)par2);
         double var9 = par1.field_71097_bO
            + (par1.field_71085_bR - par1.field_71097_bO) * (double)par2
            - (par1.prevPosY + (par1.posY - par1.prevPosY) * (double)par2);
         double var11 = par1.field_71094_bP
            + (par1.field_71091_bM - par1.field_71094_bP) * (double)par2
            - (par1.prevPosZ + (par1.posZ - par1.prevPosZ) * (double)par2);
         float var28 = par1.prevRenderYawOffset + (par1.renderYawOffset - par1.prevRenderYawOffset) * par2;
         double var13 = (double)MathHelper.sin(var28 * 2.78125F * 1.1295614F / (float)180);
         double var15 = (double)(-MathHelper.cos(var28 * 2.936706F * 1.0697675F / (float)180));
         float var17 = (float)var9 * (float)10;
         if (var17 < (float)-6) {
            var17 = (float)-6;
         }

         if (var17 > (float)32) {
            var17 = (float)32;
         }

         float var18 = (float)(var7 * var13 + var11 * var15) * (float)100;
         float var19 = (float)(var7 * var15 - var11 * var13) * (float)100;
         if (var18 < 0.0F) {
            var18 = 0.0F;
         }

         float var20 = par1.cameraYaw + (par1.prevCameraYaw - par1.cameraYaw) * par2;
         var17 += MathHelper.sin((par1.prevDistanceWalkedModified + (par1.distanceWalkedModified - par1.prevDistanceWalkedModified) * par2) * (float)6)
            * (float)32
            * var20;
         if (par1.isSneaking()) {
            var17 += (float)25;
         }

         GL11.glRotatef((float)6 + var18 / 2.0F + var17, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(var19 / 2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-var19 / 2.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef((float)180, 0.0F, 1.0F, 0.0F);
         this.modelBipedMain.renderCloak(0.11875F * 0.5263158F);
         GL11.glPopMatrix();
      }

      ItemStack var30 = par1.inventory.getCurrentItem();
      if (var30 != null) {
         GL11.glPushMatrix();
         this.modelBipedMain.bipedRightArm.postRender(0.44444445F * 0.140625F);
         GL11.glTranslatef(0.5714286F * -0.10937499F, 1.1851852F * 0.36914062F, 1.1641791F * 0.0536859F);
         if (par1.fishEntity != null) {
            var30 = new ItemStack(Items.stick);
         }

         EnumAction var8 = null;
         if (par1.getItemInUseCount() > 0) {
            var8 = var30.getItemUseAction();
         }

         if (var30.getItem() instanceof ItemBlock && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var30.getItem()).getRenderType())) {
            float var25 = 0.9117647F * 0.5483871F;
            GL11.glTranslatef(0.0F, 1.060606F * 0.17678572F, 0.2413793F * -1.2946429F);
            var25 *= 1.548387F * 0.484375F;
            GL11.glRotatef((float)20, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-var25, -var25, var25);
         } else if (var30.getItem() == Items.bow) {
            float var22 = 0.6574675F * 0.9506173F;
            GL11.glTranslatef(0.0F, 1.1166667F * 0.111940295F, 0.5F * 0.625F);
            GL11.glRotatef((float)-20, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(var22, -var22, var22);
            GL11.glRotatef((float)-100, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         } else if (var30.getItem().isFull3D()) {
            float var23 = 0.5405405F * 1.15625F;
            if (var30.getItem().shouldRotateAroundWhenRendering()) {
               GL11.glRotatef((float)180, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, 0.5882353F * -0.21249999F, 0.0F);
            }

            if (par1.getItemInUseCount() > 0 && var8 == EnumAction.block) {
               GL11.glTranslatef(0.011764706F * 4.25F, 0.0F, -0.03888889F * 2.5714285F);
               GL11.glRotatef((float)-50, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef((float)-10, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef((float)-60, 0.0F, 0.0F, 1.0F);
            }

            GL11.glTranslatef(0.0F, 0.21610169F * 0.86764705F, 0.0F);
            GL11.glScalef(var23, -var23, var23);
            GL11.glRotatef((float)-100, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)45, 0.0F, 1.0F, 0.0F);
         } else {
            float var24 = 0.33749998F * 1.1111112F;
            GL11.glTranslatef(0.12962963F * 1.9285715F, 0.006147541F * 30.5F, -0.1575F * 1.1904762F);
            GL11.glScalef(var24, var24, var24);
            GL11.glRotatef((float)60, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef((float)-90, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((float)20, 0.0F, 0.0F, 1.0F);
         }

         if (var30.getItem().requiresMultipleRenderPasses()) {
            for (int var33 = 0; var33 <= 1; var33++) {
               int var36 = var30.getItem().getColorFromItemStack(var30, var33);
               float var35 = (float)(var36 >> 16 & 0xFF) / (float)255;
               float var32 = (float)(var36 >> 8 & 0xFF) / (float)255;
               float var29 = (float)(var36 & 0xFF) / (float)255;
               GL11.glColor4f(var35, var32, var29, 1.0F);
               this.renderManager.itemRenderer.renderItem(par1, var30, var33);
            }
         } else {
            int var10 = var30.getItem().getColorFromItemStack(var30, 0);
            float var12 = (float)(var10 >> 16 & 0xFF) / (float)255;
            float var34 = (float)(var10 >> 8 & 0xFF) / (float)255;
            float var31 = (float)(var10 & 0xFF) / (float)255;
            GL11.glColor4f(var12, var34, var31, 1.0F);
            this.renderManager.itemRenderer.renderItem(par1, var30, 0);
         }

         GL11.glPopMatrix();
      }
   }

   public void preRenderCallback(AbstractClientPlayer par1, float par2) {
      float var3 = 0.06382979F * 14.6875F;
      GL11.glScalef(var3, var3, var3);
   }

   public void renderOffsetLivingLabel(AbstractClientPlayer var1, double var2, double var4, double var6, String var8, float var9, double var10) {
      if (var10 < (double)100) {
         Scoreboard var12 = var1.getWorldScoreboard();
         ScoreObjective var13 = var12.getObjectiveInDisplaySlot(2);
         if (var13 != null) {
            Score var14 = var12.getValueFromObjective(var1.getCommandSenderName(), var13);
            if (var1.isPlayerSleeping()) {
               this.renderLivingLabel(var1, var14.getScorePoints() + " " + var13.getDisplayName(), var2, var4 - 0.017857142857142856 * 84.0, var6, 64);
            } else {
               this.renderLivingLabel(var1, var14.getScorePoints() + " " + var13.getDisplayName(), var2, var4, var6, 64);
            }

            var4 += (double)((float)this.getFontRendererFromRenderManager().FONT_HEIGHT * 0.2726804F * 4.2173915F * var9);
         }
      }

      super.renderOffsetLivingLabel(var1, var2, var4, var6, var8, var9, var10);
   }

   public void renderFirstPersonArm(EntityPlayer par1) {
      float var2 = 1.0F;
      GL11.glColor3f(var2, var2, var2);
      this.modelBipedMain.swingProgress = 0.0F;
      this.modelBipedMain.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.16145834F * 0.38709676F, par1);
      this.modelBipedMain.bipedRightArm.render(2.5F * 0.025F);
   }

   public void renderLivingAt(AbstractClientPlayer par1, double par2, double par3, double par4) {
      if (par1.isEntityAlive() && par1.isPlayerSleeping()) {
         super.renderLivingAt(par1, par2 + (double)par1.field_71082_cx, par3 + (double)par1.field_71089_bV, par4 + (double)par1.field_71079_bU);
      } else {
         super.renderLivingAt(par1, par2, par3, par4);
      }
   }

   public void rotateCorpse(AbstractClientPlayer par1, float par2, float par3, float par4) {
      if (par1.isEntityAlive() && par1.isPlayerSleeping()) {
         GL11.glRotatef(par1.getBedOrientationInDegrees(), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(this.getDeathMaxRotation(par1), 0.0F, 0.0F, 1.0F);
         GL11.glRotatef((float)270, 0.0F, 1.0F, 0.0F);
      } else {
         super.rotateCorpse(par1, par2, par3, par4);
      }
   }

   @Override
   public void renderOffsetLivingLabel(EntityLivingBase var1, double var2, double var4, double var6, String var8, float var9, double var10) {
      this.renderOffsetLivingLabel((AbstractClientPlayer)var1, var2, var4, var6, var8, var9, var10);
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((AbstractClientPlayer)par1, par2);
   }

   @Override
   public void func_82408_c(EntityLivingBase par1, int par2, float par3) {
      this.func_82408_c((AbstractClientPlayer)par1, par2, par3);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((AbstractClientPlayer)par1, par2, par3);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((AbstractClientPlayer)par1, par2);
   }

   @Override
   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      this.rotateCorpse((AbstractClientPlayer)par1, par2, par3, par4);
   }

   @Override
   public void renderLivingAt(EntityLivingBase par1, double par2, double par3, double par4) {
      this.renderLivingAt((AbstractClientPlayer)par1, par2, par3, par4);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((AbstractClientPlayer)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((AbstractClientPlayer)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((AbstractClientPlayer)par1, par2, par3, par4, par5, par6);
   }
}
