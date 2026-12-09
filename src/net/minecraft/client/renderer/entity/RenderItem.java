package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.EnchantGlintModule;
import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.util.ClientRef;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemCloth;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderItem extends Render {
   private static final ResourceLocation RES_ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   private RenderBlocks renderBlocksRi = new RenderBlocks();
   private Random random = new Random();
   public boolean renderWithColor = true;
   public float zLevel;
   public static boolean renderInFrame;

   public RenderItem() {
      this.shadowSize = 0.15F;
      this.shadowOpaque = 0.75F;
   }

   public void doRender(EntityItem par1, double par2, double par3, double par4, float par5, float par6) {
      ItemStack var10 = par1.getEntityItem();
      if (var10.getItem() != null) {
         this.bindEntityTexture(par1);
         TextureUtil.func_152777_a(false, false, 1.0F);
         this.random.setSeed(187L);
         GL11.glPushMatrix();
         float var11 = MathHelper.sin(((float)par1.age + par6) / 10.0F + par1.hoverStart) * 0.25333333F * 0.39473686F + 0.1F;
         float var12 = (((float)par1.age + par6) / 20.0F + par1.hoverStart) * (180.0F / (float)Math.PI) * 1.0F;
         byte var13 = 1;
         if (par1.getEntityItem().stackSize > 1) {
            var13 = 2;
         }

         if (par1.getEntityItem().stackSize > 5) {
            var13 = 3;
         }

         if (par1.getEntityItem().stackSize > 20) {
            var13 = 4;
         }

         if (par1.getEntityItem().stackSize > 40) {
            var13 = 5;
         }

         GL11.glTranslatef((float)par2, (float)par3 + var11, (float)par4);
         GL11.glEnable(32826);
         if (var10.getItemSpriteNumber() == 0
            && var10.getItem() instanceof ItemBlock
            && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(var10.getItem()).getRenderType())) {
            Block var22 = Block.getBlockFromItem(var10.getItem());
            GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
            if (renderInFrame) {
               GL11.glScalef(1.25F, 1.25F, 1.25F);
               GL11.glTranslatef(0.0F, 0.05F, 0.0F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            float var24 = 0.25F;
            int var26 = var22.getRenderType();
            if (var26 == 1 || var26 == 19 || var26 == 12 || var26 == 2) {
               var24 = 0.5F;
            }

            if (var22.getRenderBlockPass() > 0) {
               GL11.glAlphaFunc(516, 0.1F);
               GL11.glEnable(3042);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            }

            GL11.glScalef(var24, var24, var24);

            for (int var28 = 0; var28 < var13; var28++) {
               GL11.glPushMatrix();
               if (var28 > 0) {
                  float var30 = (this.random.nextFloat() * 2.0F - 1.0F) * 1.1111112F * 0.17999999F / var24;
                  float var31 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.82954544F * 0.2410959F / var24;
                  float var20 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.5964912F * 0.33529413F / var24;
                  GL11.glTranslatef(var30, var31, var20);
               }

               this.renderBlocksRi.renderBlockAsItem(var22, var10.getMetadata(), 1.0F);
               GL11.glPopMatrix();
            }

            if (var22.getRenderBlockPass() > 0) {
               GL11.glDisable(3042);
            }
         } else if (var10.getItemSpriteNumber() == 1 && var10.getItem().requiresMultipleRenderPasses()) {
            if (renderInFrame) {
               GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
               GL11.glTranslatef(0.0F, -0.05F, 0.0F);
            } else {
               GL11.glScalef(0.5F, 0.5F, 0.5F);
            }

            for (int var21 = 0; var21 <= 1; var21++) {
               this.random.setSeed(187L);
               IIcon var23 = var10.getItem().getIconFromDamageForRenderPass(var10.getMetadata(), var21);
               if (this.renderWithColor) {
                  int var25 = var10.getItem().getColorFromItemStack(var10, var21);
                  float var27 = (float)(var25 >> 16 & 0xFF) / 255.0F;
                  float var29 = (float)(var25 >> 8 & 0xFF) / 255.0F;
                  float var19 = (float)(var25 & 0xFF) / 255.0F;
                  GL11.glColor4f(var27, var29, var19, 1.0F);
                  this.renderDroppedItem(par1, var23, var13, par6, var27, var29, var19);
               } else {
                  this.renderDroppedItem(par1, var23, var13, par6, 1.0F, 1.0F, 1.0F);
               }
            }
         } else {
            if (var10 != null && var10.getItem() instanceof ItemCloth) {
               GL11.glAlphaFunc(516, 0.1F);
               GL11.glEnable(3042);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            }

            if (renderInFrame) {
               GL11.glScalef(0.5128205F, 0.5128205F, 0.5128205F);
               GL11.glTranslatef(0.0F, -0.05F, 0.0F);
            } else {
               GL11.glScalef(0.5F, 0.5F, 0.5F);
            }

            IIcon var14 = var10.getIconIndex();
            if (this.renderWithColor) {
               int var15 = var10.getItem().getColorFromItemStack(var10, 0);
               float var16 = (float)(var15 >> 16 & 0xFF) / 255.0F;
               float var17 = (float)(var15 >> 8 & 0xFF) / 255.0F;
               float var18 = (float)(var15 & 0xFF) / 255.0F;
               this.renderDroppedItem(par1, var14, var13, par6, var16, var17, var18);
            } else {
               this.renderDroppedItem(par1, var14, var13, par6, 1.0F, 1.0F, 1.0F);
            }

            if (var10 != null && var10.getItem() instanceof ItemCloth) {
               GL11.glDisable(3042);
            }
         }

         GL11.glDisable(32826);
         GL11.glPopMatrix();
         this.bindEntityTexture(par1);
         TextureUtil.func_147945_b();
      }
   }

   public ResourceLocation getEntityTexture(EntityItem par1) {
      return this.renderManager.renderEngine.getResourceLocation(par1.getEntityItem().getItemSpriteNumber());
   }

   private void renderDroppedItem(EntityItem par1, IIcon par2, int par3, float par4, float par5, float par6, float par7) {
      Tessellator var8 = Tessellator.instance;
      if (par2 == null) {
         TextureManager var9 = Minecraft.getMinecraft().getTextureManager();
         ResourceLocation var10 = var9.getResourceLocation(par1.getEntityItem().getItemSpriteNumber());
         par2 = ((TextureMap)var9.getTexture(var10)).getAtlasSprite("missingno");
      }

      float var31 = par2.method_313();
      float var32 = par2.method_311();
      float var11 = par2.method_310();
      float var12 = par2.method_312();
      float var13 = 1.0F;
      float var14 = 0.5F;
      float var15 = 0.25F;
      if (this.renderManager.options.fancyGraphics) {
         GL11.glPushMatrix();
         if (renderInFrame) {
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         } else if ((Boolean)ClientRef.cb.getGlobalSettings().rotate3DItemsTowardsPlayer.getValue()) {
            GL11.glRotatef(360.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
            if ((Boolean)ClientRef.cb.getGlobalSettings().fixYRotation.getValue()) {
               GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
            }
         } else {
            GL11.glRotatef((((float)par1.age + par4) / 20.0F + par1.hoverStart) * 35.80986F * 1.6F, 0.0F, 1.0F, 0.0F);
         }

         float var16 = 0.0625F;
         float var17 = 0.021875F;
         ItemStack var18 = par1.getEntityItem();
         int var19 = var18.stackSize;
         int var20 = var19 < 2 ? 1 : (var19 < 16 ? 2 : (var19 < 32 ? 3 : 4));
         GL11.glTranslatef(-var14, -var15, -((var16 + var17) * (float)var20 / 2.0F));

         for (int var21 = 0; var21 < var20; var21++) {
            GL11.glTranslatef(0.0F, 0.0F, var16 + var17);
            if (var18.getItemSpriteNumber() == 0) {
               this.bindTexture(TextureMap.locationBlocksTexture);
            } else {
               this.bindTexture(TextureMap.locationItemsTexture);
            }

            GL11.glColor4f(par5, par6, par7, 1.0F);
            ItemRenderer.renderItemIn2D(var8, var32, var11, var31, var12, par2.getIconWidth(), par2.getIconHeight(), var16);
            EnchantGlintModule var22 = ClientRef.cb.getModuleManager().enchantGlintModule;
            if (var18.hasEffect() && var22.isIsEditable() && (Boolean)var22.droppedItemGlint.getValue()) {
               GL11.glDepthFunc(514);
               GL11.glDisable(2896);
               this.renderManager.renderEngine.bindTexture(RES_ITEM_GLINT);
               GL11.glEnable(3042);
               HudCache.glBlendFunc(768, 1);
               int var23 = var22.droppedItemGlintColor.getColorValue();
               float var24 = (float)(var23 >> 24 & 0xFF) / 255.0F;
               float var25 = (float)(var23 >> 16 & 0xFF) / 255.0F;
               float var26 = (float)(var23 >> 8 & 0xFF) / 255.0F;
               float var27 = (float)(var23 & 0xFF) / 255.0F;
               float var28 = var24 * 0.76F;
               GL11.glColor4f(var25 * var28, var26 * var28, var27 * var28, 1.0F);
               GL11.glMatrixMode(5890);
               GL11.glPushMatrix();
               float var29 = 0.125F;
               GL11.glScalef(var29, var29, var29);
               float var30 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F;
               GL11.glTranslatef(var30, 0.0F, 0.0F);
               GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
               ItemRenderer.renderItemIn2D(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glScalef(var29, var29, var29);
               var30 = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0F * 8.0F;
               GL11.glTranslatef(-var30, 0.0F, 0.0F);
               GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
               ItemRenderer.renderItemIn2D(var8, 0.0F, 0.0F, 1.0F, 1.0F, 255, 255, var16);
               GL11.glPopMatrix();
               GL11.glMatrixMode(5888);
               GL11.glDisable(3042);
               GL11.glEnable(2896);
               GL11.glDepthFunc(515);
            }
         }

         GL11.glPopMatrix();
      } else {
         for (int var33 = 0; var33 < par3; var33++) {
            GL11.glPushMatrix();
            if (var33 > 0) {
               float var34 = (this.random.nextFloat() * 2.0F - 1.0F) * 1.0F * 0.3F;
               float var35 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.11868133F * 2.5277777F;
               float var36 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.083333336F * 3.6000001F;
               GL11.glTranslatef(var34, var35, var36);
            }

            if (!renderInFrame) {
               GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
               if ((Boolean)ClientRef.cb.getGlobalSettings().fixYRotation.getValue()) {
                  GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
               }
            }

            GL11.glColor4f(par5, par6, par7, 1.0F);
            var8.startDrawingQuads();
            var8.setNormal(0.0F, 1.0F, 0.0F);
            var8.addVertexWithUV((double)(0.0F - var14), (double)(0.0F - var15), 0.0, (double)var31, (double)var12);
            var8.addVertexWithUV((double)(var13 - var14), (double)(0.0F - var15), 0.0, (double)var32, (double)var12);
            var8.addVertexWithUV((double)(var13 - var14), (double)(1.0F - var15), 0.0, (double)var32, (double)var11);
            var8.addVertexWithUV((double)(0.0F - var14), (double)(1.0F - var15), 0.0, (double)var31, (double)var11);
            var8.draw();
            GL11.glPopMatrix();
         }
      }
   }

   public void renderItemIntoGUI(FontRenderer par1, TextureManager par2, ItemStack par3, int par4, int par5) {
      int var6 = par3.getMetadata();
      Object var7 = par3.getIconIndex();
      if (par3.getItemSpriteNumber() == 0 && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(par3.getItem()).getRenderType())) {
         par2.bindTexture(TextureMap.locationBlocksTexture);
         Block var16 = Block.getBlockFromItem(par3.getItem());
         GL11.glEnable(3008);
         if (var16.getRenderBlockPass() != 0) {
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         } else {
            GL11.glAlphaFunc(516, 0.5F);
            GL11.glDisable(3042);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)(par4 - 2), (float)(par5 + 3), -3.0F + this.zLevel);
         GL11.glScalef(10.0F, 10.0F, 10.0F);
         GL11.glTranslatef(1.0F, 0.5F, 1.0F);
         GL11.glScalef(1.0F, 1.0F, -1.0F);
         GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         int var18 = par3.getItem().getColorFromItemStack(par3, 0);
         float var20 = (float)(var18 >> 16 & 0xFF) / 255.0F;
         float var22 = (float)(var18 >> 8 & 0xFF) / 255.0F;
         float var24 = (float)(var18 & 0xFF) / 255.0F;
         if (this.renderWithColor) {
            GL11.glColor4f(var20, var22, var24, 1.0F);
         }

         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         this.renderBlocksRi.useInventoryTint = this.renderWithColor;
         this.renderBlocksRi.renderBlockAsItem(var16, var6, 1.0F);
         this.renderBlocksRi.useInventoryTint = true;
         if (var16.getRenderBlockPass() == 0) {
            GL11.glAlphaFunc(516, 0.1F);
         }

         GL11.glPopMatrix();
      } else if (par3.getItem().requiresMultipleRenderPasses()) {
         GL11.glDisable(2896);
         GL11.glEnable(3008);
         par2.bindTexture(TextureMap.locationItemsTexture);
         GL11.glDisable(3008);
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(0, 0, 0, 0);
         GL11.glColorMask(false, false, false, true);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         Tessellator var8 = Tessellator.instance;
         var8.startDrawingQuads();
         var8.setColorOpaque_I(-1);
         var8.addVertex((double)(par4 - 2), (double)(par5 + 18), (double)this.zLevel);
         var8.addVertex((double)(par4 + 18), (double)(par5 + 18), (double)this.zLevel);
         var8.addVertex((double)(par4 + 18), (double)(par5 - 2), (double)this.zLevel);
         var8.addVertex((double)(par4 - 2), (double)(par5 - 2), (double)this.zLevel);
         var8.draw();
         GL11.glColorMask(true, true, true, true);
         GL11.glEnable(3553);
         GL11.glEnable(3008);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);

         for (int var9 = 0; var9 <= 1; var9++) {
            IIcon var10 = par3.getItem().getIconFromDamageForRenderPass(var6, var9);
            int var11 = par3.getItem().getColorFromItemStack(par3, var9);
            float var12 = (float)(var11 >> 16 & 0xFF) / 255.0F;
            float var13 = (float)(var11 >> 8 & 0xFF) / 255.0F;
            float var14 = (float)(var11 & 0xFF) / 255.0F;
            if (this.renderWithColor) {
               GL11.glColor4f(var12, var13, var14, 1.0F);
            }

            this.renderIcon(par4, par5, var10, 16, 16);
         }

         GL11.glEnable(2896);
      } else {
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         ResourceLocation var15 = par2.getResourceLocation(par3.getItemSpriteNumber());
         par2.bindTexture(var15);
         if (var7 == null) {
            var7 = ((TextureMap)Minecraft.getMinecraft().getTextureManager().getTexture(var15)).getAtlasSprite("missingno");
         }

         int var17 = par3.getItem().getColorFromItemStack(par3, 0);
         float var19 = (float)(var17 >> 16 & 0xFF) / 255.0F;
         float var21 = (float)(var17 >> 8 & 0xFF) / 255.0F;
         float var23 = (float)(var17 & 0xFF) / 255.0F;
         if (this.renderWithColor) {
            GL11.glColor4f(var19, var21, var23, 1.0F);
         }

         this.renderIcon(par4, par5, (IIcon)var7, 16, 16);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }

      GL11.glEnable(2884);
   }

   public void renderItemAndEffectIntoGUI(FontRenderer par1, TextureManager par2, final ItemStack par3, int par4, int par5) {
      if (par3 != null) {
         this.zLevel += 50.0F;

         try {
            this.renderItemIntoGUI(par1, par2, par3, par4, par5);
         } catch (Throwable var16) {
            CrashReport var7 = CrashReport.makeCrashReport(var16, "Rendering item");
            CrashReportCategory var8 = var7.makeCategory("Item being rendered");
            var8.addCrashSectionCallable("Item Type", new Callable() {
               public String call() {
                  return String.valueOf(par3.getItem());
               }
            });
            var8.addCrashSectionCallable("Item Aux", new Callable() {
               public String call() {
                  return String.valueOf(par3.getMetadata());
               }
            });
            var8.addCrashSectionCallable("Item NBT", new Callable() {
               public String call() {
                  return String.valueOf(par3.getTagCompound());
               }
            });
            var8.addCrashSectionCallable("Item Foil", new Callable() {
               public String call() {
                  return String.valueOf(par3.hasEffect());
               }
            });
            throw new ReportedException(var7);
         }

         EnchantGlintModule var6 = ClientRef.cb.getModuleManager().enchantGlintModule;
         if (par3.hasEffect() && var6.isIsEditable() && (Boolean)var6.inventoryGlint.getValue()) {
            GL11.glDepthFunc(514);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            par2.bindTexture(RES_ITEM_GLINT);
            GL11.glEnable(3008);
            GL11.glEnable(3042);
            int var17 = par3.getItem().getColorFromItemStack(par3, 0);
            float var18 = (float)(var17 >> 16 & 0xFF) / 255.0F;
            float var9 = (float)(var17 >> 8 & 0xFF) / 255.0F;
            float var10 = (float)(var17 & 0xFF) / 255.0F;
            int var11 = var6.inventoryGlintColor.getColorValue();
            float var12 = (float)(var11 >> 24 & 0xFF) / 255.0F;
            float var13 = (float)(var11 >> 16 & 0xFF) / 255.0F;
            float var14 = (float)(var11 >> 8 & 0xFF) / 255.0F;
            float var15 = (float)(var11 & 0xFF) / 255.0F;
            if (var17 != 16777215 && (Boolean)var6.showPotionColor.getValue()) {
               GL11.glColor4f(var18 * var12, var9 * var12, var10 * var12, 1.0F);
            } else {
               GL11.glColor4f(var13 * var12, var14 * var12, var15 * var12, 1.0F);
            }

            if (var17 != 16777215 && !(Boolean)var6.excludePotionGlint.getValue() || var17 == 16777215 && !(Boolean)var6.onlyRenderPotionGlint.getValue()) {
               if (var6.boxBoundary.getValue().equals("Entire Slot")) {
                  this.renderGlint(par4 * 431278612 + par5 * 32178161, par4 - 2, par5 - 2, 20, 20);
               } else {
                  this.renderGlint(par4 * 431278612 + par5 * 32178161, par4, par5, 16, 16);
               }
            }

            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glDepthMask(true);
            GL11.glEnable(2896);
            GL11.glDepthFunc(515);
         }

         this.zLevel -= 50.0F;
      }
   }

   private void renderGlint(int par1, int par2, int par3, int par4, int par5) {
      for (int var6 = 0; var6 < 2; var6++) {
         OpenGlHelper.glBlendFunc(
            (Boolean)ClientRef.cb.getModuleManager().enchantGlintModule.shinyPots.getValue()
               ? 773 + (Integer)ClientRef.cb.getModuleManager().enchantGlintModule.type.getValue()
               : 772,
            1,
            0,
            0
         );
         float var7 = 0.00390625F;
         float var8 = 0.00390625F;
         float var9 = (float)(Minecraft.getSystemTime() % (long)(3000 + var6 * 1873)) / (3000.0F + (float)(var6 * 1873)) * 256.0F;
         float var10 = 0.0F;
         Tessellator var11 = Tessellator.instance;
         float var12 = 4.0F;
         if (var6 == 1) {
            var12 = -1.0F;
         }

         var11.startDrawingQuads();
         var11.addVertexWithUV(
            (double)par2, (double)(par3 + par5), (double)this.zLevel, (double)((var9 + (float)par5 * var12) * var7), (double)((var10 + (float)par5) * var8)
         );
         var11.addVertexWithUV(
            (double)(par2 + par4),
            (double)(par3 + par5),
            (double)this.zLevel,
            (double)((var9 + (float)par4 + (float)par5 * var12) * var7),
            (double)((var10 + (float)par5) * var8)
         );
         var11.addVertexWithUV((double)(par2 + par4), (double)par3, (double)this.zLevel, (double)((var9 + (float)par4) * var7), (double)((var10 + 0.0F) * var8));
         var11.addVertexWithUV((double)par2, (double)par3, (double)this.zLevel, (double)((var9 + 0.0F) * var7), (double)((var10 + 0.0F) * var8));
         var11.draw();
      }
   }

   public void renderItemOverlayIntoGUI(FontRenderer par1, TextureManager par2, ItemStack par3, int par4, int par5) {
      this.renderItemOverlayIntoGUI(par1, par2, par3, par4, par5, null);
   }

   public void renderItemOverlayIntoGUI(FontRenderer par1, TextureManager par2, ItemStack par3, int par4, int par5, String par6) {
      if (par3 != null) {
         if (par3.stackSize > 1 || par6 != null) {
            String var7 = par6 == null ? String.valueOf(par3.stackSize) : par6;
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glDisable(3042);
            par1.drawStringWithShadow(var7, (float)(par4 + 19 - 2 - par1.getStringWidth(var7)), (float)(par5 + 6 + 3), 16777215);
            GL11.glEnable(2896);
            GL11.glEnable(2929);
         }

         if (par3.isItemDamaged()) {
            int var12 = (int)Math.round(13.0 - (double)par3.getCurrentDurability() * 13.0 / (double)par3.getMaxDurability());
            int var8 = (int)Math.round(255.0 - (double)par3.getCurrentDurability() * 255.0 / (double)par3.getMaxDurability());
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glDisable(3553);
            GL11.glDisable(3008);
            GL11.glDisable(3042);
            Tessellator var9 = Tessellator.instance;
            int var10 = 255 - var8 << 16 | var8 << 8;
            int var11 = (255 - var8) / 4 << 16 | 16128;
            this.renderQuad(var9, par4 + 2, par5 + 13, 13, 2, 0);
            this.renderQuad(var9, par4 + 2, par5 + 13, 12, 1, var11);
            this.renderQuad(var9, par4 + 2, par5 + 13, var12, 1, var10);
            GL11.glEnable(3042);
            GL11.glEnable(3008);
            GL11.glEnable(3553);
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private void renderQuad(Tessellator par1, int par2, int par3, int par4, int par5, int par6) {
      par1.startDrawingQuads();
      par1.setColorOpaque_I(par6);
      par1.addVertex((double)(par2 + 0), (double)(par3 + 0), 0.0);
      par1.addVertex((double)(par2 + 0), (double)(par3 + par5), 0.0);
      par1.addVertex((double)(par2 + par4), (double)(par3 + par5), 0.0);
      par1.addVertex((double)(par2 + par4), (double)(par3 + 0), 0.0);
      par1.draw();
   }

   public void renderIcon(int par1, int par2, IIcon par3, int par4, int par5) {
      Tessellator var6 = Tessellator.instance;
      var6.startDrawingQuads();
      var6.addVertexWithUV((double)(par1 + 0), (double)(par2 + par5), (double)this.zLevel, (double)par3.method_313(), (double)par3.method_312());
      var6.addVertexWithUV((double)(par1 + par4), (double)(par2 + par5), (double)this.zLevel, (double)par3.method_311(), (double)par3.method_312());
      var6.addVertexWithUV((double)(par1 + par4), (double)(par2 + 0), (double)this.zLevel, (double)par3.method_311(), (double)par3.method_310());
      var6.addVertexWithUV((double)(par1 + 0), (double)(par2 + 0), (double)this.zLevel, (double)par3.method_313(), (double)par3.method_310());
      var6.draw();
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityItem)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityItem)par1, par2, par3, par4, par5, par6);
   }
}
