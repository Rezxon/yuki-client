package net.minecraft.client.renderer;

import com.cheatbreaker.client.custom.EnchantGlintModule;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.PerspectiveHandler;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemCloth;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class ItemRenderer {
   private static final ResourceLocation RES_ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   private static final ResourceLocation RES_MAP_BACKGROUND = new ResourceLocation("textures/map/map_background.png");
   private static final ResourceLocation RES_UNDERWATER_OVERLAY = new ResourceLocation("textures/misc/underwater.png");
   private Minecraft mc;
   private ItemStack itemToRender;
   private float equippedProgress;
   private float prevEquippedProgress;
   private RenderBlocks renderBlocksIr = new RenderBlocks();
   private int equippedItemSlot = -1;

   public ItemRenderer(Minecraft par1) {
      this.mc = par1;
   }

   public void renderItem(EntityLivingBase par1, ItemStack par2, int par3) {
      GL11.glPushMatrix();
      TextureManager var4 = this.mc.getTextureManager();
      Item var5 = par2.getItem();
      Block var6 = Block.getBlockFromItem(var5);
      if (par2 != null && var6 != null && var6.getRenderBlockPass() != 0) {
         GL11.glEnable(3042);
         GL11.glEnable(2884);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      }

      if (par2.getItemSpriteNumber() == 0 && var5 instanceof ItemBlock && RenderBlocks.renderItemIn3d(var6.getRenderType())) {
         var4.bindTexture(var4.getResourceLocation(0));
         if (par2 != null && var6 != null && var6.getRenderBlockPass() != 0) {
            GL11.glDepthMask(false);
            this.renderBlocksIr.renderBlockAsItem(var6, par2.getMetadata(), 1.0F);
            GL11.glDepthMask(true);
         } else {
            this.renderBlocksIr.renderBlockAsItem(var6, par2.getMetadata(), 1.0F);
         }
      } else {
         IIcon var7 = par1.getItemIcon(par2, par3);
         if (var7 == null) {
            GL11.glPopMatrix();
            return;
         }

         var4.bindTexture(var4.getResourceLocation(par2.getItemSpriteNumber()));
         TextureUtil.func_152777_a(false, false, 1.0F);
         Tessellator var8 = Tessellator.instance;
         float var9 = var7.method_313();
         float var10 = var7.method_311();
         float var11 = var7.method_310();
         float var12 = var7.method_312();
         float var13 = 0.0F;
         float var14 = 0.3F;
         GL11.glEnable(32826);
         GL11.glTranslatef(-0.0F, -0.3F, 0.0F);
         float var15 = 1.5F;
         GL11.glScalef(1.5F, 1.5F, 1.5F);
         GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
         renderItemIn2D(var8, var10, var11, var9, var12, var7.getIconWidth(), var7.getIconHeight(), 0.0625F);
         EnchantGlintModule var16 = ClientRef.cb.getModuleManager().enchantGlintModule;
         if (par2.hasEffect() && par3 == 0 && var16.isIsEditable() && (Boolean)var16.heldItemGlint.getValue()) {
            GL11.glDepthFunc(514);
            GL11.glDisable(2896);
            var4.bindTexture(RES_ITEM_GLINT);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(768, 1, 1, 0);
            int var17 = var16.heldItemGlintColor.getColorValue();
            float var18 = (float)(var17 >> 24 & 0xFF) / 255.0F;
            float var19 = (float)(var17 >> 16 & 0xFF) / 255.0F;
            float var20 = (float)(var17 >> 8 & 0xFF) / 255.0F;
            float var21 = (float)(var17 & 0xFF) / 255.0F;
            float var22 = var18 * 0.76F;
            GL11.glColor4f(var19 * var22, var20 * var22, var21 * var22, 1.0F);
            GL11.glMatrixMode(5890);
            GL11.glPushMatrix();
            float var23 = 0.125F;
            GL11.glScalef(0.125F, 0.125F, 0.125F);
            GL11.glTranslatef((float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F, 0.0F, 0.0F);
            GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
            renderItemIn2D(var8, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(0.125F, 0.125F, 0.125F);
            GL11.glTranslatef(-((float)(Minecraft.getSystemTime() % 4873L) / 4873.0F * 8.0F), 0.0F, 0.0F);
            GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
            renderItemIn2D(var8, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glDepthFunc(515);
         }

         GL11.glDisable(32826);
         var4.bindTexture(var4.getResourceLocation(par2.getItemSpriteNumber()));
         TextureUtil.func_147945_b();
      }

      if (par2 != null && var6 != null && var6.getRenderBlockPass() != 0) {
         GL11.glDisable(3042);
      }

      GL11.glPopMatrix();
   }

   public static void renderItemIn2D(Tessellator par1, float par2, float par3, float par4, float par5, int par6, int par7, float par8) {
      par1.startDrawingQuads();
      par1.setNormal(0.0F, 0.0F, 1.0F);
      par1.addVertexWithUV(0.0, 0.0, 0.0, (double)par2, (double)par5);
      par1.addVertexWithUV(1.0, 0.0, 0.0, (double)par4, (double)par5);
      par1.addVertexWithUV(1.0, 1.0, 0.0, (double)par4, (double)par3);
      par1.addVertexWithUV(0.0, 1.0, 0.0, (double)par2, (double)par3);
      par1.draw();
      par1.startDrawingQuads();
      par1.setNormal(0.0F, 0.0F, -1.0F);
      par1.addVertexWithUV(0.0, 1.0, (double)(0.0F - par8), (double)par2, (double)par3);
      par1.addVertexWithUV(1.0, 1.0, (double)(0.0F - par8), (double)par4, (double)par3);
      par1.addVertexWithUV(1.0, 0.0, (double)(0.0F - par8), (double)par4, (double)par5);
      par1.addVertexWithUV(0.0, 0.0, (double)(0.0F - par8), (double)par2, (double)par5);
      par1.draw();
      float var8 = 0.5F * (par2 - par4) / (float)par6;
      float var9 = 0.5F * (par5 - par3) / (float)par7;
      par1.startDrawingQuads();
      par1.setNormal(-1.0F, 0.0F, 0.0F);

      for (int var10 = 0; var10 < par6; var10++) {
         float var11 = (float)var10 / (float)par6;
         float var12 = par2 + (par4 - par2) * var11 - var8;
         par1.addVertexWithUV((double)var11, 0.0, (double)(0.0F - par8), (double)var12, (double)par5);
         par1.addVertexWithUV((double)var11, 0.0, 0.0, (double)var12, (double)par5);
         par1.addVertexWithUV((double)var11, 1.0, 0.0, (double)var12, (double)par3);
         par1.addVertexWithUV((double)var11, 1.0, (double)(0.0F - par8), (double)var12, (double)par3);
      }

      par1.draw();
      par1.startDrawingQuads();
      par1.setNormal(1.0F, 0.0F, 0.0F);

      for (int var14 = 0; var14 < par6; var14++) {
         float var17 = (float)var14 / (float)par6;
         float var20 = par2 + (par4 - par2) * var17 - var8;
         float var13 = var17 + 1.0F / (float)par6;
         par1.addVertexWithUV((double)var13, 1.0, (double)(0.0F - par8), (double)var20, (double)par3);
         par1.addVertexWithUV((double)var13, 1.0, 0.0, (double)var20, (double)par3);
         par1.addVertexWithUV((double)var13, 0.0, 0.0, (double)var20, (double)par5);
         par1.addVertexWithUV((double)var13, 0.0, (double)(0.0F - par8), (double)var20, (double)par5);
      }

      par1.draw();
      par1.startDrawingQuads();
      par1.setNormal(0.0F, 1.0F, 0.0F);

      for (int var15 = 0; var15 < par7; var15++) {
         float var18 = (float)var15 / (float)par7;
         float var21 = par5 + (par3 - par5) * var18 - var9;
         float var23 = var18 + 1.0F / (float)par7;
         par1.addVertexWithUV(0.0, (double)var23, 0.0, (double)par2, (double)var21);
         par1.addVertexWithUV(1.0, (double)var23, 0.0, (double)par4, (double)var21);
         par1.addVertexWithUV(1.0, (double)var23, (double)(0.0F - par8), (double)par4, (double)var21);
         par1.addVertexWithUV(0.0, (double)var23, (double)(0.0F - par8), (double)par2, (double)var21);
      }

      par1.draw();
      par1.startDrawingQuads();
      par1.setNormal(0.0F, -1.0F, 0.0F);

      for (int var16 = 0; var16 < par7; var16++) {
         float var19 = (float)var16 / (float)par7;
         float var22 = par5 + (par3 - par5) * var19 - var9;
         par1.addVertexWithUV(1.0, (double)var19, 0.0, (double)par4, (double)var22);
         par1.addVertexWithUV(0.0, (double)var19, 0.0, (double)par2, (double)var22);
         par1.addVertexWithUV(0.0, (double)var19, (double)(0.0F - par8), (double)par2, (double)var22);
         par1.addVertexWithUV(1.0, (double)var19, (double)(0.0F - par8), (double)par4, (double)var22);
      }

      par1.draw();
   }

   public void renderItemInFirstPerson(float par1) {
      PerspectiveHandler var2 = ClientRef.cb.getModuleManager().perspectiveHandler;
      float var3 = var2.field_912 ? this.mc.thePlayer.rotationYaw - var2.field_913 : 0.0F;
      float var4 = this.prevEquippedProgress + (this.equippedProgress - this.prevEquippedProgress) * par1;
      EntityClientPlayerMP var5 = this.mc.thePlayer;
      float var6 = var5.prevRotationPitch + (var5.rotationPitch - var5.prevRotationPitch) * par1;
      GL11.glPushMatrix();
      GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(var5.prevRotationYaw + (var5.rotationYaw - var5.prevRotationYaw) * par1, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();
      float var8 = var5.prevRenderArmPitch + (var5.renderArmPitch - var5.prevRenderArmPitch) * par1;
      float var9 = var5.prevRenderArmYaw + (var5.renderArmYaw - var5.prevRenderArmYaw) * par1 + var3 * 10.0F;
      GL11.glRotatef((var5.rotationPitch - var8) * 0.1F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((var5.rotationYaw - var9) * 0.1F, 0.0F, 1.0F, 0.0F);
      ItemStack var10 = this.itemToRender;
      if (var10 != null && var10.getItem() instanceof ItemCloth) {
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      }

      int var11 = this.mc
         .theWorld
         .getLightBrightnessForSkyBlocks(MathHelper.floor_double(var5.posX), MathHelper.floor_double(var5.posY), MathHelper.floor_double(var5.posZ), 0);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)(var11 % 65536) / 1.0F, (float)(var11 / 65536) / 1.0F);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (var10 != null) {
         int var12 = var10.getItem().getColorFromItemStack(var10, 0);
         GL11.glColor4f((float)(var12 >> 16 & 0xFF) / 255.0F, (float)(var12 >> 8 & 0xFF) / 255.0F, (float)(var12 & 0xFF) / 255.0F, 1.0F);
      } else {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (var10 != null && var10.getItem() == Items.filled_map) {
         GL11.glPushMatrix();
         float var26 = 0.8F;
         float var30 = var5.getSwingProgress(par1);
         GL11.glTranslatef(
            -MathHelper.sin(MathHelper.sqrt_float(var30) * (float) Math.PI) * 0.4F,
            MathHelper.sin(MathHelper.sqrt_float(var30) * (float) Math.PI * 2.0F) * 0.2F,
            -MathHelper.sin(var30 * (float) Math.PI) * 0.2F
         );
         float var33 = 1.0F - var6 / 45.0F + 0.1F;
         if (var33 < 0.0F) {
            var33 = 0.0F;
         }

         if (var33 > 1.0F) {
            var33 = 1.0F;
         }

         float var36 = -MathHelper.cos(var33 * (float) Math.PI) * 0.5F + 0.5F;
         GL11.glTranslatef(0.0F, 0.0F - (1.0F - var4) * 1.2F - var36 * 0.5F + 0.04F, -0.71999997F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(var36 * -85.0F, 0.0F, 0.0F, 1.0F);
         GL11.glEnable(32826);
         this.mc.getTextureManager().bindTexture(var5.getLocationSkin());

         for (int var39 = 0; var39 < 2; var39++) {
            int var44 = var39 * 2 - 1;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -0.6F, 1.1F * (float)var44);
            GL11.glRotatef((float)(-45 * var44), 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(59.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef((float)(-65 * var44), 0.0F, 1.0F, 0.0F);
            RenderPlayer var47 = (RenderPlayer)RenderManager.instance.getEntityRenderObject(this.mc.thePlayer);
            float var50 = 1.0F;
            GL11.glScalef(1.0F, 1.0F, 1.0F);
            var47.renderFirstPersonArm(this.mc.thePlayer);
            GL11.glPopMatrix();
         }

         float var40 = var5.getSwingProgress(par1);
         float var45 = MathHelper.sin(var40 * var40 * (float) Math.PI);
         float var48 = MathHelper.sin(MathHelper.sqrt_float(var40) * (float) Math.PI);
         GL11.glRotatef(-var45 * 20.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-var48 * 20.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-var48 * 80.0F, 1.0F, 0.0F, 0.0F);
         float var51 = 0.38F;
         GL11.glScalef(0.38F, 0.38F, 0.38F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-1.0F, -1.0F, 0.0F);
         float var52 = 0.015625F;
         GL11.glScalef(0.015625F, 0.015625F, 0.015625F);
         this.mc.getTextureManager().bindTexture(RES_MAP_BACKGROUND);
         Tessellator var21 = Tessellator.instance;
         GL11.glNormal3f(0.0F, 0.0F, -1.0F);
         var21.startDrawingQuads();
         byte var22 = 7;
         var21.addVertexWithUV(-7.0, 135.0, 0.0, 0.0, 1.0);
         var21.addVertexWithUV(135.0, 135.0, 0.0, 1.0, 1.0);
         var21.addVertexWithUV(135.0, -7.0, 0.0, 1.0, 0.0);
         var21.addVertexWithUV(-7.0, -7.0, 0.0, 0.0, 0.0);
         var21.draw();
         MapData var23 = Items.filled_map.getMapData(var10, this.mc.theWorld);
         if (var23 != null) {
            this.mc.entityRenderer.getMapItemRenderer().func_148250_a(var23, false);
         }

         GL11.glPopMatrix();
      } else if (var10 != null) {
         GL11.glPushMatrix();
         float var24 = 0.8F;
         if (var5.getItemInUseCount() > 0) {
            EnumAction var27 = var10.getItemUseAction();
            if (var27 == EnumAction.eat || var27 == EnumAction.drink) {
               float var14 = (float)var5.getItemInUseCount() - par1 + 1.0F;
               float var15 = 1.0F - var14 / (float)var10.getMaxItemUseDuration();
               float var16 = 1.0F - var15;
               float var17 = var16 * var16 * var16;
               float var18 = var17 * var17 * var17;
               float var19 = 1.0F - var18 * var18 * var18;
               GL11.glTranslatef(0.0F, MathHelper.abs(MathHelper.cos(var14 / 4.0F * (float) Math.PI) * 0.1F) * (float)((double)var15 > 0.2 ? 1 : 0), 0.0F);
               GL11.glTranslatef(var19 * 0.6F, -var19 * 0.5F, 0.0F);
               GL11.glRotatef(var19 * 90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(var19 * 10.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(var19 * 30.0F, 0.0F, 0.0F, 1.0F);
            }
         } else {
            float var13 = var5.getSwingProgress(par1);
            GL11.glTranslatef(
               -MathHelper.sin(MathHelper.sqrt_float(var13) * (float) Math.PI) * 0.4F,
               MathHelper.sin(MathHelper.sqrt_float(var13) * (float) Math.PI * 2.0F) * 0.2F,
               -MathHelper.sin(var13 * (float) Math.PI) * 0.2F
            );
         }

         GL11.glTranslatef(0.56F, -0.52F - (1.0F - var4) * 0.6F, -0.71999997F);
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glEnable(32826);
         float var28 = var5.getSwingProgress(par1);
         float var31 = MathHelper.sin(var28 * var28 * (float) Math.PI);
         float var34 = MathHelper.sin(MathHelper.sqrt_float(var28) * (float) Math.PI);
         GL11.glRotatef(-var31 * 20.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-var34 * 20.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-var34 * 80.0F, 1.0F, 0.0F, 0.0F);
         float var37 = 0.4F;
         GL11.glScalef(0.4F, 0.4F, 0.4F);
         if (var5.getItemInUseCount() > 0) {
            EnumAction var41 = var10.getItemUseAction();
            if (var41 == EnumAction.block) {
               GL11.glTranslatef(-0.5F, 0.2F, 0.0F);
               GL11.glRotatef(30.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-80.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
            } else if (var41 == EnumAction.bow) {
               GL11.glRotatef(-18.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(-12.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-8.0F, 1.0F, 0.0F, 0.0F);
               GL11.glTranslatef(-0.9F, 0.2F, 0.0F);
               float var46 = (float)var10.getMaxItemUseDuration() - ((float)var5.getItemInUseCount() - par1 + 1.0F);
               float var49 = var46 / 20.0F;
               float var20 = (var49 * var49 + var49 * 2.0F) / 3.0F;
               if (var20 > 1.0F) {
                  var20 = 1.0F;
               }

               if (var20 > 0.1F) {
                  GL11.glTranslatef(0.0F, MathHelper.sin((var46 - 0.1F) * 1.3F) * 0.01F * (var20 - 0.1F), 0.0F);
               }

               GL11.glTranslatef(0.0F, 0.0F, var20 * 0.1F);
               GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
               GL11.glTranslatef(0.0F, 0.5F, 0.0F);
               GL11.glScalef(1.0F, 1.0F, 1.0F + var20 * 0.2F);
               GL11.glTranslatef(0.0F, -0.5F, 0.0F);
               GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
            }
         }

         if (var10.getItem().shouldRotateAroundWhenRendering()) {
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         }

         if (var10.getItem().requiresMultipleRenderPasses()) {
            this.renderItem(var5, var10, 0);
            int var42 = var10.getItem().getColorFromItemStack(var10, 1);
            GL11.glColor4f(
               1.0F * ((float)(var42 >> 16 & 0xFF) / 255.0F), 1.0F * ((float)(var42 >> 8 & 0xFF) / 255.0F), 1.0F * ((float)(var42 & 0xFF) / 255.0F), 1.0F
            );
            this.renderItem(var5, var10, 1);
         } else {
            this.renderItem(var5, var10, 0);
         }

         GL11.glPopMatrix();
      } else if (!var5.isInvisible()) {
         GL11.glPushMatrix();
         float var25 = 0.8F;
         float var29 = var5.getSwingProgress(par1);
         GL11.glTranslatef(
            -MathHelper.sin(MathHelper.sqrt_float(var29) * (float) Math.PI) * 0.3F,
            MathHelper.sin(MathHelper.sqrt_float(var29) * (float) Math.PI * 2.0F) * 0.4F,
            -MathHelper.sin(var29 * (float) Math.PI) * 0.4F
         );
         GL11.glTranslatef(0.64000005F, -0.6F - (1.0F - var4) * 0.6F, -0.71999997F);
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glEnable(32826);
         float var32 = var5.getSwingProgress(par1);
         float var35 = MathHelper.sin(var32 * var32 * (float) Math.PI);
         GL11.glRotatef(MathHelper.sin(MathHelper.sqrt_float(var32) * (float) Math.PI) * 70.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-var35 * 20.0F, 0.0F, 0.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(var5.getLocationSkin());
         GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
         GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glTranslatef(5.6F, 0.0F, 0.0F);
         RenderPlayer var38 = (RenderPlayer)RenderManager.instance.getEntityRenderObject(this.mc.thePlayer);
         float var43 = 1.0F;
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         var38.renderFirstPersonArm(this.mc.thePlayer);
         GL11.glPopMatrix();
      }

      if (var10 != null && var10.getItem() instanceof ItemCloth) {
         GL11.glDisable(3042);
      }

      GL11.glDisable(32826);
      RenderHelper.disableStandardItemLighting();
   }

   public void renderOverlays(float par1) {
      GL11.glDisable(3008);
      if (this.mc.thePlayer.isBurning() && (Boolean)ClientRef.cb.getGlobalSettings().fireInFirstPerson.getValue()) {
         this.renderFireInFirstPerson(par1);
      }

      if (this.mc.thePlayer.isEntityInsideOpaqueBlock() && !ClientRef.cb.getModuleManager().noClipModule.isIsEditable()) {
         int var2 = MathHelper.floor_double(this.mc.thePlayer.posX);
         int var3 = MathHelper.floor_double(this.mc.thePlayer.posY);
         int var4 = MathHelper.floor_double(this.mc.thePlayer.posZ);
         Block var5 = this.mc.theWorld.a_(var2, var3, var4);
         if (this.mc.theWorld.a_(var2, var3, var4).isNormalCube()) {
            this.renderInsideOfBlock(par1, var5.getBlockTextureFromSide(2));
         } else {
            for (int var6 = 0; var6 < 8; var6++) {
               float var7 = ((float)((var6 >> 0) % 2) - 0.5F) * this.mc.thePlayer.width * 0.9F;
               float var8 = ((float)((var6 >> 1) % 2) - 0.5F) * this.mc.thePlayer.height * 0.2F;
               float var9 = ((float)((var6 >> 2) % 2) - 0.5F) * this.mc.thePlayer.width * 0.9F;
               int var10 = MathHelper.floor_float((float)var2 + var7);
               int var11 = MathHelper.floor_float((float)var3 + var8);
               int var12 = MathHelper.floor_float((float)var4 + var9);
               if (this.mc.theWorld.a_(var10, var11, var12).isNormalCube()) {
                  var5 = this.mc.theWorld.a_(var10, var11, var12);
               }
            }
         }

         if (var5.getMaterial() != Material.air) {
            this.renderInsideOfBlock(par1, var5.getBlockTextureFromSide(2));
         }
      }

      if (this.mc.thePlayer.isInsideOfMaterial(Material.water)) {
         this.renderWaterOverlayTexture(par1);
      }

      GL11.glEnable(3008);
   }

   private void renderInsideOfBlock(float par1, IIcon par2) {
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      Tessellator var3 = Tessellator.instance;
      float var4 = 0.1F;
      GL11.glColor4f(0.1F, 0.1F, 0.1F, 0.5F);
      GL11.glPushMatrix();
      float var5 = -1.0F;
      float var6 = 1.0F;
      float var7 = -1.0F;
      float var8 = 1.0F;
      float var9 = -0.5F;
      float var10 = par2.method_313();
      float var11 = par2.method_311();
      float var12 = par2.method_310();
      float var13 = par2.method_312();
      var3.startDrawingQuads();
      var3.addVertexWithUV(-1.0, -1.0, -0.5, (double)var11, (double)var13);
      var3.addVertexWithUV(1.0, -1.0, -0.5, (double)var10, (double)var13);
      var3.addVertexWithUV(1.0, 1.0, -0.5, (double)var10, (double)var12);
      var3.addVertexWithUV(-1.0, 1.0, -0.5, (double)var11, (double)var12);
      var3.draw();
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderWaterOverlayTexture(float n) {
      this.mc.getTextureManager().bindTexture(RES_UNDERWATER_OVERLAY);
      Tessellator iiiIllIIllIIIIllIllIIIlIl = Tessellator.instance;
      float liiiiiiiiIlIllIIllIlIIlIl = this.mc.thePlayer.getBrightness(n);
      GL11.glColor4f(liiiiiiiiIlIllIIllIlIIlIl, liiiiiiiiIlIllIIllIlIIlIl, liiiiiiiiIlIllIIllIlIIlIl, 0.5F);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glPushMatrix();
      float n2 = 4.0F;
      float n3 = -1.0F;
      float n4 = 1.0F;
      float n5 = -1.0F;
      float n6 = 1.0F;
      float n7 = -0.5F;
      float n8 = -this.mc.thePlayer.rotationYaw / 64.0F;
      float n9 = this.mc.thePlayer.rotationPitch / 64.0F;
      iiiIllIIllIIIIllIllIIIlIl.startDrawingQuads();
      iiiIllIIllIIIIllIllIIIlIl.addVertexWithUV(-1.0, -1.0, -0.5, (double)(4.0F + n8), (double)(4.0F + n9));
      iiiIllIIllIIIIllIllIIIlIl.addVertexWithUV(1.0, -1.0, -0.5, (double)(0.0F + n8), (double)(4.0F + n9));
      iiiIllIIllIIIIllIllIIIlIl.addVertexWithUV(1.0, 1.0, -0.5, (double)(0.0F + n8), (double)(0.0F + n9));
      iiiIllIIllIIIIllIllIIIlIl.addVertexWithUV(-1.0, 1.0, -0.5, (double)(4.0F + n8), (double)(0.0F + n9));
      iiiIllIIllIIIIllIllIIIlIl.draw();
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
   }

   private void renderFireInFirstPerson(float par1) {
      Tessellator var2 = Tessellator.instance;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, (Float)ClientRef.cb.getGlobalSettings().fireOpacity.getValue());
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      float var3 = 1.0F;

      for (int var4 = 0; var4 < 2; var4++) {
         GL11.glPushMatrix();
         IIcon var5 = Blocks.fire.getFireIcon(1);
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         float var6 = var5.method_313();
         float var7 = var5.method_311();
         float var8 = var5.method_310();
         float var9 = var5.method_312();
         float var10 = (0.0F - var3) / 2.0F;
         float var11 = var10 + var3;
         float var12 = 0.0F - var3 / 2.0F;
         float var13 = var12 + var3;
         float var14 = -0.5F;
         GL11.glTranslatef((float)(-(var4 * 2 - 1)) * 0.24F, (Float)ClientRef.cb.getGlobalSettings().fireYPosition.getValue(), 0.0F);
         GL11.glRotatef((float)(var4 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
         var2.startDrawingQuads();
         var2.addVertexWithUV((double)var10, (double)var12, -0.5, (double)var7, (double)var9);
         var2.addVertexWithUV((double)var11, (double)var12, -0.5, (double)var6, (double)var9);
         var2.addVertexWithUV((double)var11, (double)var13, -0.5, (double)var6, (double)var8);
         var2.addVertexWithUV((double)var10, (double)var13, -0.5, (double)var7, (double)var8);
         var2.draw();
         GL11.glPopMatrix();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
   }

   public void updateEquippedItem() {
      this.prevEquippedProgress = this.equippedProgress;
      EntityClientPlayerMP ilIlllIIIIllIllllIllIIlIl = this.mc.thePlayer;
      ItemStack liiiIlIIllIIlIIlIIIlIIllI = ilIlllIIIIllIllllIllIIlIl.inventory.getCurrentItem();
      boolean b = this.equippedItemSlot == ilIlllIIIIllIllllIllIIlIl.inventory.currentItem && liiiIlIIllIIlIIlIIIlIIllI == this.itemToRender;
      if (this.itemToRender == null && liiiIlIIllIIlIIlIIIlIIllI == null) {
         b = true;
      }

      if (liiiIlIIllIIlIIlIIIlIIllI != null
         && this.itemToRender != null
         && liiiIlIIllIIlIIlIIIlIIllI != this.itemToRender
         && liiiIlIIllIIlIIlIIIlIIllI.getItem() == this.itemToRender.getItem()
         && liiiIlIIllIIlIIlIIIlIIllI.getMetadata() == this.itemToRender.getMetadata()) {
         this.itemToRender = liiiIlIIllIIlIIlIIIlIIllI;
         b = true;
      }

      float n = 0.4F;
      float n2 = (b ? 1.0F : 0.0F) - this.equippedProgress;
      if (n2 < -0.4F) {
         n2 = -0.4F;
      }

      if (n2 > 0.4F) {
         n2 = 0.4F;
      }

      this.equippedProgress += n2;
      if (this.equippedProgress < 0.1F) {
         this.itemToRender = liiiIlIIllIIlIIlIIIlIIllI;
         this.equippedItemSlot = ilIlllIIIIllIllllIllIIlIl.inventory.currentItem;
      }
   }

   public void resetEquippedProgress() {
      this.equippedProgress = 0.0F;
   }

   public void resetEquippedProgress2() {
      this.equippedProgress = 0.0F;
   }
}
