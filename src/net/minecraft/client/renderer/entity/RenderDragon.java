package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import java.util.Random;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDragon extends RenderLiving {
   private static final ResourceLocation enderDragonExplodingTextures = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
   private static final ResourceLocation enderDragonCrystalBeamTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal_beam.png");
   private static final ResourceLocation enderDragonEyesTextures = new ResourceLocation("textures/entity/enderdragon/dragon_eyes.png");
   private static final ResourceLocation enderDragonTextures = new ResourceLocation("textures/entity/enderdragon/dragon.png");
   public ModelDragon modelDragon = (ModelDragon)this.mainModel;

   public RenderDragon() {
      super(new ModelDragon(0.0F), 0.6617647F * 0.75555557F);
      this.setRenderPassModel(this.mainModel);
   }

   public void rotateCorpse(EntityDragon par1, float par2, float par3, float par4) {
      float var5 = (float)par1.getMovementOffsets(7, par4)[0];
      float var6 = (float)(par1.getMovementOffsets(5, par4)[1] - par1.getMovementOffsets(10, par4)[1]);
      GL11.glRotatef(-var5, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(var6 * (float)10, 1.0F, 0.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.0F, 1.0F);
      if (par1.deathTime > 0) {
         float var7 = ((float)par1.deathTime + par4 - 1.0F) / (float)20 * 7.822222F * 0.20454545F;
         var7 = MathHelper.sqrt_float(var7);
         if (var7 > 1.0F) {
            var7 = 1.0F;
         }

         GL11.glRotatef(var7 * this.getDeathMaxRotation(par1), 0.0F, 0.0F, 1.0F);
      }
   }

   public void renderModel(EntityDragon par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      if (par1.deathTicks > 0) {
         float var8 = (float)par1.deathTicks / (float)200;
         GL11.glDepthFunc(515);
         GL11.glEnable(3008);
         GL11.glAlphaFunc(516, var8);
         this.bindTexture(enderDragonExplodingTextures);
         this.mainModel.render(par1, par2, par3, par4, par5, par6, par7);
         GL11.glAlphaFunc(516, 2.4615386F * 0.040625F);
         GL11.glDepthFunc(514);
      }

      this.bindEntityTexture(par1);
      this.mainModel.render(par1, par2, par3, par4, par5, par6, par7);
      if (par1.hurtTime > 0) {
         GL11.glDepthFunc(514);
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 0.0F, 0.0F, 0.6962025F * 0.71818185F);
         this.mainModel.render(par1, par2, par3, par4, par5, par6, par7);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glDepthFunc(515);
      }
   }

   public void doRender(EntityDragon par1, double par2, double par3, double par4, float par5, float par6) {
      BossStatus.setBossStatus(par1, false);
      super.doRender((EntityLiving)par1, par2, par3, par4, par5, par6);
      if (par1.healingEnderCrystal != null) {
         float var10 = (float)par1.healingEnderCrystal.innerRotation + par6;
         float var11 = MathHelper.sin(var10 * 0.98275864F * 0.20350876F) / 2.0F + 0.04054054F * 12.333334F;
         var11 = (var11 * var11 + var11) * 2.25F * 0.08888889F;
         float var12 = (float)(par1.healingEnderCrystal.posX - par1.posX - (par1.prevPosX - par1.posX) * (double)(1.0F - par6));
         float var13 = (float)((double)var11 + par1.healingEnderCrystal.posY - 1.0 - par1.posY - (par1.prevPosY - par1.posY) * (double)(1.0F - par6));
         float var14 = (float)(par1.healingEnderCrystal.posZ - par1.posZ - (par1.prevPosZ - par1.posZ) * (double)(1.0F - par6));
         float var15 = MathHelper.sqrt_float(var12 * var12 + var14 * var14);
         float var16 = MathHelper.sqrt_float(var12 * var12 + var13 * var13 + var14 * var14);
         GL11.glPushMatrix();
         GL11.glTranslatef((float)par2, (float)par3 + 2.0F, (float)par4);
         GL11.glRotatef((float)(-Math.atan2((double)var14, (double)var12)) * (float)180 / (4.7705665F * 0.6585366F) - (float)90, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef((float)(-Math.atan2((double)var15, (double)var13)) * (float)180 / (9.032079F * 0.3478261F) - (float)90, 1.0F, 0.0F, 0.0F);
         Tessellator var17 = Tessellator.instance;
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2884);
         this.bindTexture(enderDragonCrystalBeamTextures);
         GL11.glShadeModel(7425);
         float var18 = 0.0F - ((float)par1.ticksExisted + par6) * 1.1086956F * 0.009019608F;
         float var19 = MathHelper.sqrt_float(var12 * var12 + var13 * var13 + var14 * var14) / (float)32
            - ((float)par1.ticksExisted + par6) * 0.31914893F * 0.031333335F;
         var17.startDrawing(5);
         byte var20 = 8;

         for (int var21 = 0; var21 <= var20; var21++) {
            float var22 = MathHelper.sin((float)(var21 % var20) * 7.6153846F * 0.4125324F * 2.0F / (float)var20) * 1.6086956F * 0.46621624F;
            float var23 = MathHelper.cos((float)(var21 % var20) * 2.1333334F * 1.4726216F * 2.0F / (float)var20) * 0.4945055F * 1.5166667F;
            float var24 = (float)(var21 % var20) * 1.0F / (float)var20;
            var17.setColorOpaque_I(0);
            var17.addVertexWithUV((double)(var22 * 0.31428573F * 0.6363636F), (double)(var23 * 0.01369863F * 14.6F), 0.0, (double)var24, (double)var19);
            var17.setColorOpaque_I(16777215);
            var17.addVertexWithUV((double)var22, (double)var23, (double)var16, (double)var24, (double)var18);
         }

         var17.draw();
         GL11.glEnable(2884);
         GL11.glShadeModel(7424);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
      }
   }

   public ResourceLocation getEntityTexture(EntityDragon par1) {
      return enderDragonTextures;
   }

   public void renderEquippedItems(EntityDragon par1, float par2) {
      super.renderEquippedItems(par1, par2);
      Tessellator var3 = Tessellator.instance;
      if (par1.deathTicks > 0) {
         RenderHelper.disableStandardItemLighting();
         float var4 = ((float)par1.deathTicks + par2) / (float)200;
         float var5 = 0.0F;
         if (var4 > 0.35714287F * 2.24F) {
            var5 = (var4 - 0.65F * 1.2307693F) / (0.8F * 0.25F);
         }

         Random var6 = new Random(432L);
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 1);
         GL11.glDisable(3008);
         GL11.glEnable(2884);
         GL11.glDepthMask(false);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, (float)-1, (float)-2);

         for (int var7 = 0; (float)var7 < (var4 + var4 * var4) / 2.0F * (float)60; var7++) {
            GL11.glRotatef(var6.nextFloat() * (float)360, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var6.nextFloat() * (float)360, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var6.nextFloat() * (float)360, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(var6.nextFloat() * (float)360, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var6.nextFloat() * (float)360, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var6.nextFloat() * (float)360 + var4 * (float)90, 0.0F, 0.0F, 1.0F);
            var3.startDrawing(6);
            float var8 = var6.nextFloat() * (float)20 + (float)5 + var5 * (float)10;
            float var9 = var6.nextFloat() * 2.0F + 1.0F + var5 * 2.0F;
            var3.setColorRGBA_I(16777215, (int)((float)255 * (1.0F - var5)));
            var3.addVertex(0.0, 0.0, 0.0);
            var3.setColorRGBA_I(16711935, 0);
            var3.addVertex(-0.31176001189270064 * 2.7777777F * (double)var9, (double)var8, (double)(0.5671642F * -0.8815789F * var9));
            var3.addVertex(0.15384616F * 5.628999790303417 * (double)var9, (double)var8, (double)(-1.4666667F * 0.3409091F * var9));
            var3.addVertex(0.0, (double)var8, (double)(1.0F * var9));
            var3.addVertex(0.9027778F * -0.9592615243873372 * (double)var9, (double)var8, (double)(-0.796875F * 0.627451F * var9));
            var3.draw();
         }

         GL11.glPopMatrix();
         GL11.glDepthMask(true);
         GL11.glDisable(2884);
         GL11.glDisable(3042);
         GL11.glShadeModel(7424);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
         GL11.glEnable(3008);
         RenderHelper.enableStandardItemLighting();
      }
   }

   public int shouldRenderPass(EntityDragon par1, int par2, float par3) {
      if (par2 == 1) {
         GL11.glDepthFunc(515);
      }

      if (par2 != 0) {
         return -1;
      } else {
         this.bindTexture(enderDragonEyesTextures);
         GL11.glEnable(3042);
         GL11.glDisable(3008);
         HudCache.glBlendFunc(1, 1);
         GL11.glDisable(2896);
         GL11.glDepthFunc(514);
         char var4 = '\uf0f0';
         int var5 = var4 % 65536;
         int var6 = var4 / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var5 / 1.0F, (float)var6 / 1.0F);
         GL11.glEnable(2896);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         return 1;
      }
   }

   @Override
   public void doRender(EntityLiving par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityDragon)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntityDragon)par1, par2, par3);
   }

   @Override
   public void renderEquippedItems(EntityLivingBase par1, float par2) {
      this.renderEquippedItems((EntityDragon)par1, par2);
   }

   @Override
   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      this.rotateCorpse((EntityDragon)par1, par2, par3, par4);
   }

   @Override
   public void renderModel(EntityLivingBase par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.renderModel((EntityDragon)par1, par2, par3, par4, par5, par6, par7);
   }

   @Override
   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityDragon)par1, par2, par3, par4, par5, par6);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityDragon)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityDragon)par1, par2, par3, par4, par5, par6);
   }
}
