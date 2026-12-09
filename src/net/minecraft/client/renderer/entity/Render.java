package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.custom.NametagModule;
import com.cheatbreaker.client.custom.PerfTweaks;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Color;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public abstract class Render {
   private static final ResourceLocation shadowImage = new ResourceLocation("textures/misc/shadow.png");
   public RenderManager renderManager;
   public RenderBlocks field_147909_c = new RenderBlocks();
   public float shadowSize;
   public float shadowOpaque = 1.0F;
   private boolean staticEntity = false;
   private Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)§[0-689A-E]");

   public abstract void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_);

   public abstract ResourceLocation getEntityTexture(Entity p_110775_1_);

   public boolean isStaticEntity() {
      return this.staticEntity;
   }

   public void bindEntityTexture(Entity par1) {
      this.bindTexture(this.getEntityTexture(par1));
   }

   public void bindTexture(ResourceLocation par1) {
      this.renderManager.renderEngine.bindTexture(par1);
   }

   private void renderEntityOnFire(Entity par1, double par2, double par3, double par4, float par5) {
      GL11.glDisable(2896);
      IIcon var9 = Blocks.fire.getFireIcon(0);
      IIcon var10 = Blocks.fire.getFireIcon(1);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      float var11 = par1.width * 1.4F;
      GL11.glScalef(var11, var11, var11);
      Tessellator var12 = Tessellator.instance;
      float var13 = 0.5F;
      float var14 = 0.0F;
      float var15 = par1.height / var11;
      float var16 = (float)(par1.posY - par1.boundingBox.minY);
      GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, -0.3F + (float)((int)var15) * 0.02F);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var17 = 0.0F;
      int var18 = 0;
      var12.startDrawingQuads();

      while (var15 > 0.0F) {
         IIcon var19 = var18 % 2 == 0 ? var9 : var10;
         this.bindTexture(TextureMap.locationBlocksTexture);
         float var20 = var19.method_313();
         float var21 = var19.method_310();
         float var22 = var19.method_311();
         float var23 = var19.method_312();
         if (var18 / 2 % 2 == 0) {
            float var24 = var22;
            var22 = var20;
            var20 = var24;
         }

         var12.addVertexWithUV((double)(var13 - var14), (double)(0.0F - var16), (double)var17, (double)var22, (double)var23);
         var12.addVertexWithUV((double)(-var13 - var14), (double)(0.0F - var16), (double)var17, (double)var20, (double)var23);
         var12.addVertexWithUV((double)(-var13 - var14), (double)(1.4F - var16), (double)var17, (double)var20, (double)var21);
         var12.addVertexWithUV((double)(var13 - var14), (double)(1.4F - var16), (double)var17, (double)var22, (double)var21);
         var15 -= 0.45F;
         var16 -= 0.45F;
         var13 *= 0.9F;
         var17 += 0.03F;
         var18++;
      }

      var12.draw();
      GL11.glPopMatrix();
      GL11.glEnable(2896);
   }

   private void renderShadow(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      if (com.cheatbreaker.client.custom.opt.OptHooks.hideEntityShadows() || com.cheatbreaker.client.custom.PerfTweaks.isHideEntityShadows()) return;
      GL11.glEnable(3042);
      HudCache.glBlendFunc(770, 771);
      this.renderManager.renderEngine.bindTexture(shadowImage);
      World var10 = this.getWorldFromRenderManager();
      GL11.glDepthMask(false);
      float var11 = this.shadowSize;
      if (par1 instanceof EntityLiving) {
         EntityLiving var12 = (EntityLiving)par1;
         var11 *= var12.getRenderSizeModifier();
         if (var12.l_()) {
            var11 *= 0.5F;
         }
      }

      double var35 = par1.lastTickPosX + (par1.posX - par1.lastTickPosX) * (double)par6;
      double var14 = par1.lastTickPosY + (par1.posY - par1.lastTickPosY) * (double)par6 + (double)par1.getShadowSize();
      double var16 = par1.lastTickPosZ + (par1.posZ - par1.lastTickPosZ) * (double)par6;
      int var18 = MathHelper.floor_double(var35 - (double)var11);
      int var19 = MathHelper.floor_double(var35 + (double)var11);
      int var20 = MathHelper.floor_double(var14 - (double)var11);
      int var21 = MathHelper.floor_double(var14);
      int var22 = MathHelper.floor_double(var16 - (double)var11);
      int var23 = MathHelper.floor_double(var16 + (double)var11);
      double var24 = par2 - var35;
      double var26 = par3 - var14;
      double var28 = par4 - var16;
      Tessellator var30 = Tessellator.instance;
      var30.startDrawingQuads();

      for (int var31 = var18; var31 <= var19; var31++) {
         for (int var32 = var20; var32 <= var21; var32++) {
            for (int var33 = var22; var33 <= var23; var33++) {
               Block var34 = var10.a_(var31, var32 - 1, var33);
               if (var34.getMaterial() != Material.air && var10.getBlockLightValue(var31, var32, var33) > 3) {
                  this.func_147907_a(
                     var34,
                     par2,
                     par3 + (double)par1.getShadowSize(),
                     par4,
                     var31,
                     var32,
                     var33,
                     par5,
                     var11,
                     var24,
                     var26 + (double)par1.getShadowSize(),
                     var28
                  );
               }
            }
         }
      }

      var30.draw();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
   }

   private World getWorldFromRenderManager() {
      return this.renderManager.worldObj;
   }

   private void func_147907_a(
      Block par1, double par2, double par3, double par4, int par5, int par6, int par7, float par8, float par9, double par10, double par11, double par12
   ) {
      Tessellator var19 = Tessellator.instance;
      if (par1.renderAsNormalBlock()) {
         double var20 = ((double)par8 - (par3 - ((double)par6 + par11)) / 2.0)
            * 0.2247191F
            * 2.224999940320851
            * (double)this.getWorldFromRenderManager().getLightBrightness(par5, par6, par7);
         if (var20 >= 0.0) {
            if (var20 > 1.0) {
               var20 = 1.0;
            }

            var19.setColorRGBA_F(1.0F, 1.0F, 1.0F, (float)var20);
            double var22 = (double)par5 + par1.getBlockBoundsMinX() + par10;
            double var24 = (double)par5 + par1.getBlockBoundsMinZ() + par10;
            double var26 = (double)par6 + par1.getBlockBoundsMaxZ() + par11 + 0.015625;
            double var28 = (double)par7 + par1.getBlockBoundsMinY() + par12;
            double var30 = (double)par7 + par1.getBlockBoundsMaxY() + par12;
            float var32 = (float)((par2 - var22) / 2.0 / (double)par9 + 0.5);
            float var33 = (float)((par2 - var24) / 2.0 / (double)par9 + 0.5);
            float var34 = (float)((par4 - var28) / 2.0 / (double)par9 + 0.5);
            float var35 = (float)((par4 - var30) / 2.0 / (double)par9 + 0.5);
            var19.addVertexWithUV(var22, var26, var28, (double)var32, (double)var34);
            var19.addVertexWithUV(var22, var26, var30, (double)var32, (double)var35);
            var19.addVertexWithUV(var24, var26, var30, (double)var33, (double)var35);
            var19.addVertexWithUV(var24, var26, var28, (double)var33, (double)var34);
         }
      }
   }

   public static void renderOffsetAABB(AxisAlignedBB par1, double par2, double par3, double par4) {
      GL11.glDisable(3553);
      Tessellator var7 = Tessellator.instance;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      var7.startDrawingQuads();
      var7.setTranslation(par2, par3, par4);
      var7.setNormal(0.0F, 0.0F, -1.0F);
      var7.addVertex(par1.minX, par1.maxY, par1.minZ);
      var7.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var7.addVertex(par1.maxX, par1.minY, par1.minZ);
      var7.addVertex(par1.minX, par1.minY, par1.minZ);
      var7.setNormal(0.0F, 0.0F, 1.0F);
      var7.addVertex(par1.minX, par1.minY, par1.maxZ);
      var7.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var7.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var7.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var7.setNormal(0.0F, -1.0F, 0.0F);
      var7.addVertex(par1.minX, par1.minY, par1.minZ);
      var7.addVertex(par1.maxX, par1.minY, par1.minZ);
      var7.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var7.addVertex(par1.minX, par1.minY, par1.maxZ);
      var7.setNormal(0.0F, 1.0F, 0.0F);
      var7.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var7.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var7.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var7.addVertex(par1.minX, par1.maxY, par1.minZ);
      var7.setNormal(-1.0F, 0.0F, 0.0F);
      var7.addVertex(par1.minX, par1.minY, par1.maxZ);
      var7.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var7.addVertex(par1.minX, par1.maxY, par1.minZ);
      var7.addVertex(par1.minX, par1.minY, par1.minZ);
      var7.setNormal(1.0F, 0.0F, 0.0F);
      var7.addVertex(par1.maxX, par1.minY, par1.minZ);
      var7.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var7.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var7.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var7.setTranslation(0.0, 0.0, 0.0);
      var7.draw();
      GL11.glEnable(3553);
   }

   public static void renderAABB(AxisAlignedBB par1) {
      Tessellator var1 = Tessellator.instance;
      var1.startDrawingQuads();
      var1.addVertex(par1.minX, par1.maxY, par1.minZ);
      var1.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var1.addVertex(par1.maxX, par1.minY, par1.minZ);
      var1.addVertex(par1.minX, par1.minY, par1.minZ);
      var1.addVertex(par1.minX, par1.minY, par1.maxZ);
      var1.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var1.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var1.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var1.addVertex(par1.minX, par1.minY, par1.minZ);
      var1.addVertex(par1.maxX, par1.minY, par1.minZ);
      var1.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var1.addVertex(par1.minX, par1.minY, par1.maxZ);
      var1.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var1.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var1.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var1.addVertex(par1.minX, par1.maxY, par1.minZ);
      var1.addVertex(par1.minX, par1.minY, par1.maxZ);
      var1.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var1.addVertex(par1.minX, par1.maxY, par1.minZ);
      var1.addVertex(par1.minX, par1.minY, par1.minZ);
      var1.addVertex(par1.maxX, par1.minY, par1.minZ);
      var1.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var1.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var1.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var1.draw();
   }

   public void setRenderManager(RenderManager par1) {
      this.renderManager = par1;
   }

   public void doRenderShadowAndFire(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      if (this.shadowSize > 0.0F && !par1.isInvisible() && (Boolean)ClientRef.cb.getGlobalSettings().entityShadows.getValue() && !com.cheatbreaker.client.custom.PerfTweaks.isHideEntityShadows()) {
         double var10 = this.renderManager.getDistanceToCamera(par1.posX, par1.posY, par1.posZ);
         float var12 = (float)((1.0 - var10 / 256.0) * (double)this.shadowOpaque);
         if (var12 > 0.0F) {
            this.renderShadow(par1, par2, par3, par4, var12, par6);
         }
      }

      if (par1.canRenderOnFire() && (Boolean)ClientRef.cb.getGlobalSettings().fireOnEntities.getValue() && !com.cheatbreaker.client.custom.PerfTweaks.isHideEntityFire() && !com.cheatbreaker.client.custom.opt.OptHooks.hideEntityFire()) {
         this.renderEntityOnFire(par1, par2, par3, par4, par6);
      }
   }

   public FontRenderer getFontRendererFromRenderManager() {
      return this.renderManager.getFontRenderer();
   }

   public void updateIcons(IIconRegister par1) {
   }

   public void renderLivingLabel(Entity var1, String var2, double var3, double var5, double var7, int var9) {
      double var10 = var1.getDistanceSqToEntity(this.renderManager.livingPlayer);
      if (var10 <= (double)(var9 * var9) && !PerfTweaks.cullNametag(var10)) {
         if (ClientRef.cb.getNetHandler().getNametagsMap().containsKey(var1.getUniqueID())) {
            List var12 = ClientRef.cb.getNetHandler().getNametagsMap().get(var1.getUniqueID());
            int var13 = 0;

            for (String var15 : (Iterable<String>)(Iterable)var12) {
               this.boogaloo((double)(-var13), var1, var15, var3, var5, var7, var9);
               var13++;
            }
         } else {
            this.boogaloo(0.0, var1, var2, var3, var5, var7, var9);
         }
      }
   }

   private void boogaloo(double d, Entity par2, String par3, double par4, double par5, double par6, int par7) {
      FontRenderer var12 = this.getFontRendererFromRenderManager();
      float var13 = 1.6F;
      float var14 = 0.016666668F * var13;
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par4 + 0.0F, (float)(par5 + (double)par2.height + 0.5 - d / 3.0), (float)par6);
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(-var14, -var14, var14);
      GL11.glDisable(2896);
      GL11.glDepthMask(false);
      GL11.glDisable(2929);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      Tessellator var15 = Tessellator.instance;
      byte var16 = 0;
      GL11.glDisable(3553);
      float var17 = (float)(NametagModule.backgroundColor.getColorValue() >> 24 & 0xFF) / 255.0F;
      float var18 = (float)(NametagModule.backgroundColor.getColorValue() >> 16 & 0xFF) / 255.0F;
      float var19 = (float)(NametagModule.backgroundColor.getColorValue() >> 8 & 0xFF) / 255.0F;
      float var20 = (float)(NametagModule.backgroundColor.getColorValue() & 0xFF) / 255.0F;
      int var21 = NametagModule.textColor.getColorValue() >> 24 & 0xFF;
      int var22 = NametagModule.textColor.getColorValue() >> 16 & 0xFF;
      int var23 = NametagModule.textColor.getColorValue() >> 8 & 0xFF;
      int var24 = NametagModule.textColor.getColorValue() & 0xFF;
      NametagModule var25 = ClientRef.cb.getModuleManager().nametagModule;
      boolean var26 = var25.isIsEditable();
      int var27 = var12.getStringWidth(par3) / 2;
      if ((Boolean)NametagModule.background.getValue() || !var26) {
         var15.startDrawingQuads();
         if (var26) {
            var15.setColorRGBA_F(var18, var19, var20, var17);
         } else {
            var15.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
         }

         var15.addVertex((double)(-var27 - 1), (double)(-1 + var16), 0.0);
         var15.addVertex((double)(-var27 - 1), (double)(8 + var16), 0.0);
         var15.addVertex((double)(var27 + 1), (double)(8 + var16), 0.0);
         var15.addVertex((double)(var27 + 1), (double)(-1 + var16), 0.0);
         var15.draw();
      }

      GL11.glEnable(3553);
      var12.drawString(
         (Boolean)NametagModule.customTextColor.getValue() && var26 ? this.stripColor(par3) : par3,
         (float)(-var12.getStringWidth(par3) / 2),
         (float)var16,
         (Boolean)NametagModule.customTextColor.getValue() && var26 ? new Color(var22, var23, var24, 32).getRGB() : 553648127,
         (Boolean)NametagModule.textShadow.getValue() && var26
      );
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      var12.drawString(
         (Boolean)NametagModule.customTextColor.getValue() && var26 ? this.stripColor(par3) : par3,
         (float)(-var12.getStringWidth(par3) / 2),
         (float)var16,
         (Boolean)NametagModule.customTextColor.getValue() && var26 ? NametagModule.textColor.getColorValue() : -1,
         (Boolean)NametagModule.textShadow.getValue() && var26
      );
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   private String stripColor(String input) {
      return input == null ? null : this.STRIP_COLOR_PATTERN.matcher(input).replaceAll("§r");
   }
}
