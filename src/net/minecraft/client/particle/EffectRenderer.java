package net.minecraft.client.particle;

import com.cheatbreaker.client.custom.BetterFastRender;
import com.cheatbreaker.client.custom.GlStateCache;
import com.cheatbreaker.client.custom.HudCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class EffectRenderer {
   private static final ResourceLocation particleTextures = new ResourceLocation("textures/particle/particles.png");
   public World worldObj;
   private List[] fxLayers = new List[4];
   private TextureManager renderer;
   private Random rand = new Random();

   public EffectRenderer(World par1, TextureManager par2) {
      if (par1 != null) {
         this.worldObj = par1;
      }

      this.renderer = par2;

      for (int var3 = 0; var3 < 4; var3++) {
         this.fxLayers[var3] = new ArrayList();
      }
   }

   public void addEffect(EntityFX par1) {
      try {
         if (par1 != null && !com.cheatbreaker.client.custom.opt.OptHooks.shouldSpawnParticle("particle", par1.posX, par1.posY, par1.posZ)) return;
         int limitPct = com.cheatbreaker.client.custom.opt.OptRegistry.integer("p.particle_limit", 100);
         if (limitPct <= 0) return;
         if (limitPct < 100 && (this.rand.nextInt(100) >= limitPct)) return;
      } catch (Throwable ignored) {}
      int var2 = par1.getFXLayer();
      if (this.fxLayers[var2].size() >= 4000) {
         this.fxLayers[var2].remove(0);
      }

      this.fxLayers[var2].add(par1);
   }

   public void updateEffects() {
      for (int var1 = 0; var1 < 4; var1++) {
         final int var2 = var1;

         for (int var3 = 0; var3 < this.fxLayers[var2].size(); var3++) {
            final EntityFX var4 = (EntityFX)this.fxLayers[var2].get(var3);

            try {
               var4.x_();
            } catch (Throwable var8) {
               CrashReport var6 = CrashReport.makeCrashReport(var8, "Ticking Particle");
               CrashReportCategory var7 = var6.makeCategory("Particle being ticked");
               var7.addCrashSectionCallable("Particle", new Callable() {
                  public String call() {
                     return var4.toString();
                  }
               });
               var7.addCrashSectionCallable(
                  "Particle Type",
                  new Callable() {
                     public String call() {
                        return var2 == 0
                           ? "MISC_TEXTURE"
                           : (var2 == 1 ? "TERRAIN_TEXTURE" : (var2 == 2 ? "ITEM_TEXTURE" : (var2 == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + var2)));
                     }
                  }
               );
               throw new ReportedException(var6);
            }

            if (var4.isDead) {
               this.fxLayers[var2].remove(var3--);
            }
         }
      }
   }

   public void renderParticles(Entity par1, float par2) {
      float var3 = ActiveRenderInfo.rotationX;
      float var4 = ActiveRenderInfo.rotationZ;
      float var5 = ActiveRenderInfo.rotationYZ;
      float var6 = ActiveRenderInfo.rotationXY;
      float var7 = ActiveRenderInfo.rotationXZ;
      EntityFX.interpPosX = par1.lastTickPosX + (par1.posX - par1.lastTickPosX) * (double)par2;
      EntityFX.interpPosY = par1.lastTickPosY + (par1.posY - par1.lastTickPosY) * (double)par2;
      EntityFX.interpPosZ = par1.lastTickPosZ + (par1.posZ - par1.lastTickPosZ) * (double)par2;
      GlStateCache.invalidate();

      for (int var8 = 0; var8 < 3; var8++) {
         final int var9 = var8;
         if (!this.fxLayers[var8].isEmpty()) {
            switch (var8) {
               case 0:
               default:
                  this.renderer.bindTexture(particleTextures);
                  break;
               case 1:
                  this.renderer.bindTexture(TextureMap.locationBlocksTexture);
                  break;
               case 2:
                  this.renderer.bindTexture(TextureMap.locationItemsTexture);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateCache.depthMask(false);
            GlStateCache.enable(3042);
            GlStateCache.blendFunc(770, 771);
            GlStateCache.alphaFunc(516, 0.0057315235F * 0.68421054F);
            Tessellator var10 = Tessellator.instance;
            var10.startDrawingQuads();

            for (int var11 = 0; var11 < this.fxLayers[var9].size(); var11++) {
               final EntityFX var12 = (EntityFX)this.fxLayers[var9].get(var11);
               if (BetterFastRender.cullParticle(var12, EntityFX.interpPosX, EntityFX.interpPosY, EntityFX.interpPosZ)) {
                  continue;
               }

               var10.setBrightness(var12.getBrightnessForRender(par2));

               try {
                  var12.renderParticle(var10, par2, var3, var7, var4, var5, var6);
               } catch (Throwable var16) {
                  CrashReport var14 = CrashReport.makeCrashReport(var16, "Rendering Particle");
                  CrashReportCategory var15 = var14.makeCategory("Particle being rendered");
                  var15.addCrashSectionCallable("Particle", new Callable() {
                     public String call() {
                        return var12.toString();
                     }
                  });
                  var15.addCrashSectionCallable(
                     "Particle Type",
                     new Callable() {
                        public String call() {
                           return var9 == 0
                              ? "MISC_TEXTURE"
                              : (var9 == 1 ? "TERRAIN_TEXTURE" : (var9 == 2 ? "ITEM_TEXTURE" : (var9 == 3 ? "ENTITY_PARTICLE_TEXTURE" : "Unknown - " + var9)));
                        }
                     }
                  );
                  throw new ReportedException(var14);
               }
            }

            var10.draw();
            GlStateCache.disable(3042);
            GlStateCache.depthMask(true);
            GlStateCache.alphaFunc(516, 13.5F * 0.0074074077F);
         }
      }

      GlStateCache.invalidate();
   }

   public void renderLitParticles(Entity par1, float par2) {
      float var3 = 0.005370244F * 3.25F;
      float var4 = MathHelper.cos(par1.rotationYaw * 0.33333334F * 0.052359875F);
      float var5 = MathHelper.sin(par1.rotationYaw * 0.0042453953F * 4.111111F);
      float var6 = -var5 * MathHelper.sin(par1.rotationPitch * 0.023613278F * 0.73913044F);
      float var7 = var4 * MathHelper.sin(par1.rotationPitch * 0.2173913F * 0.08028515F);
      float var8 = MathHelper.cos(par1.rotationPitch * (float) (Math.PI / 180.0) * 1.0F);
      byte var9 = 3;
      List var10 = this.fxLayers[var9];
      if (!var10.isEmpty()) {
         Tessellator var11 = Tessellator.instance;

         for (int var12 = 0; var12 < var10.size(); var12++) {
            EntityFX var13 = (EntityFX)var10.get(var12);
            if (BetterFastRender.cullParticle(var13, EntityFX.interpPosX, EntityFX.interpPosY, EntityFX.interpPosZ)) {
               continue;
            }

            var11.setBrightness(var13.getBrightnessForRender(par2));
            var13.renderParticle(var11, par2, var4, var8, var5, var6, var7);
         }
      }
   }

   public void clearEffects(World par1) {
      this.worldObj = par1;

      for (int var2 = 0; var2 < 4; var2++) {
         this.fxLayers[var2].clear();
      }
   }

   public void addBlockDestroyEffects(int var1, int var2, int var3, Block var4, int var5) {
      if (var4.getMaterial() != Material.air) {
         byte var6 = 4;

         for (int var7 = 0; var7 < var6; var7++) {
            for (int var8 = 0; var8 < var6; var8++) {
               for (int var9 = 0; var9 < var6; var9++) {
                  double var10 = (double)var1 + ((double)var7 + 0.33333334F * 1.4999999552965178) / (double)var6;
                  double var12 = (double)var2 + ((double)var8 + 4.285714F * 0.11666667037540024) / (double)var6;
                  double var14 = (double)var3 + ((double)var9 + 0.7282609F * 0.6865671592928249) / (double)var6;
                  this.addEffect(
                     new EntityDiggingFX(
                           this.worldObj,
                           var10,
                           var12,
                           var14,
                           var10 - (double)var1 - 1.6388888F * 0.30508475562547444,
                           var12 - (double)var2 - 1.7333333F * 0.28846153581636197,
                           var14 - (double)var3 - 0.25609756842175835 * 1.9523809F,
                           var4,
                           var5
                        )
                        .applyColourMultiplier(var1, var2, var3)
                  );
               }
            }
         }
      }
   }

   public void addBlockHitEffects(int par1, int par2, int par3, int par4) {
      Block var5 = this.worldObj.a_(par1, par2, par3);
      if (var5.getMaterial() != Material.air) {
         float var6 = 0.060416665F * 1.6551725F;
         double var7 = (double)par1
            + this.rand.nextDouble() * (var5.getBlockBoundsMinZ() - var5.getBlockBoundsMinX() - (double)(var6 * 2.0F))
            + (double)var6
            + var5.getBlockBoundsMinX();
         double var9 = (double)par2
            + this.rand.nextDouble() * (var5.getBlockBoundsMaxX() - var5.getBlockBoundsMaxZ() - (double)(var6 * 2.0F))
            + (double)var6
            + var5.getBlockBoundsMaxZ();
         double var11 = (double)par3
            + this.rand.nextDouble() * (var5.getBlockBoundsMaxY() - var5.getBlockBoundsMinY() - (double)(var6 * 2.0F))
            + (double)var6
            + var5.getBlockBoundsMinY();
         if (par4 == 0) {
            var9 = (double)par2 + var5.getBlockBoundsMaxZ() - (double)var6;
         }

         if (par4 == 1) {
            var9 = (double)par2 + var5.getBlockBoundsMaxX() + (double)var6;
         }

         if (par4 == 2) {
            var11 = (double)par3 + var5.getBlockBoundsMinY() - (double)var6;
         }

         if (par4 == 3) {
            var11 = (double)par3 + var5.getBlockBoundsMaxY() + (double)var6;
         }

         if (par4 == 4) {
            var7 = (double)par1 + var5.getBlockBoundsMinX() - (double)var6;
         }

         if (par4 == 5) {
            var7 = (double)par1 + var5.getBlockBoundsMinZ() + (double)var6;
         }

         this.addEffect(
            new EntityDiggingFX(this.worldObj, var7, var9, var11, 0.0, 0.0, 0.0, var5, this.worldObj.getBlockMetadata(par1, par2, par3))
               .applyColourMultiplier(par1, par2, par3)
               .multiplyVelocity(0.21428572F * 0.93333334F)
               .multipleParticleScaleBy(3.173913F * 0.18904111F)
         );
      }
   }

   public String getStatistics() {
      return "" + (this.fxLayers[0].size() + this.fxLayers[1].size() + this.fxLayers[2].size());
   }
}
