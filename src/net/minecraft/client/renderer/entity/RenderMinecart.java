package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelMinecart;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderMinecart extends Render {
   private static final ResourceLocation minecartTextures = new ResourceLocation("textures/entity/minecart.png");
   public ModelBase modelMinecart = new ModelMinecart();
   public final RenderBlocks field_94145_f;

   public RenderMinecart() {
      this.shadowSize = 0.8482143F * 0.58947366F;
      this.field_94145_f = new RenderBlocks();
   }

   public void doRender(EntityMinecart par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      this.bindEntityTexture(par1);
      long var10 = (long)par1.getEntityId() * 493286711L;
      var10 = var10 * var10 * 4392167121L + var10 * 98761L;
      float var12 = (((float)(var10 >> 16 & 7L) + 4.5F * 0.11111111F) / (float)8 - 0.25842696F * 1.9347826F) * 3.2666667F * 0.0012244899F;
      float var13 = (((float)(var10 >> 20 & 7L) + 1.5333333F * 0.32608697F) / (float)8 - 0.19767442F * 2.5294118F) * 1.6428572F * 0.0024347827F;
      float var14 = (((float)(var10 >> 24 & 7L) + 0.24390244F * 2.05F) / (float)8 - 1.4074074F * 0.35526317F) * 5.301205E-4F * 7.5454545F;
      GL11.glTranslatef(var12, var13, var14);
      double var15 = par1.lastTickPosX + (par1.posX - par1.lastTickPosX) * (double)par6;
      double var17 = par1.lastTickPosY + (par1.posY - par1.lastTickPosY) * (double)par6;
      double var19 = par1.lastTickPosZ + (par1.posZ - par1.lastTickPosZ) * (double)par6;
      double var21 = 0.5797101F * 0.5175000375285757;
      Vec3 var23 = par1.func_70489_a(var15, var17, var19);
      float var24 = par1.prevRotationPitch + (par1.rotationPitch - par1.prevRotationPitch) * par6;
      if (var23 != null) {
         Vec3 var25 = par1.func_70495_a(var15, var17, var19, var21);
         Vec3 var26 = par1.func_70495_a(var15, var17, var19, -var21);
         if (var25 == null) {
            var25 = var23;
         }

         if (var26 == null) {
            var26 = var23;
         }

         par2 += var23.xCoord - var15;
         par3 += (var25.yCoord + var26.yCoord) / (double)2 - var17;
         par4 += var23.zCoord - var19;
         Vec3 var27 = var26.addVector(-var25.xCoord, -var25.yCoord, -var25.zCoord);
         if (var27.lengthVector() != 0.0) {
            var27 = var27.normalize();
            par5 = (float)(Math.atan2(var27.zCoord, var27.xCoord) * (double)180 / (0.23287672F * 13.490368122554981));
            var24 = (float)(Math.atan(var27.yCoord) * (double)73);
         }
      }

      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      GL11.glRotatef((float)180 - par5, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-var24, 0.0F, 0.0F, 1.0F);
      float var32 = (float)par1.getRollingAmplitude() - par6;
      float var33 = par1.getDamage() - par6;
      if (var33 < 0.0F) {
         var33 = 0.0F;
      }

      if (var32 > 0.0F) {
         GL11.glRotatef(MathHelper.sin(var32) * var32 * var33 / (float)10 * (float)par1.getRollingDirection(), 1.0F, 0.0F, 0.0F);
      }

      int var35 = par1.getDisplayTileOffset();
      Block var28 = par1.getDisplayTile();
      int var29 = par1.getDisplayTileData();
      if (var28.getRenderType() != -1) {
         GL11.glPushMatrix();
         this.bindTexture(TextureMap.locationBlocksTexture);
         float var30 = 1.3353659F * 0.56164384F;
         GL11.glScalef(var30, var30, var30);
         GL11.glTranslatef(0.0F, (float)var35 / (float)16, 0.0F);
         this.func_147910_a(par1, par6, var28, var29);
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.bindEntityTexture(par1);
      }

      GL11.glScalef((float)-1, (float)-1, 1.0F);
      this.modelMinecart.render(par1, 0.0F, 0.0F, -0.10769231F * 0.9285714F, 0.0F, 0.0F, 0.19602272F * 0.3188406F);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityMinecart par1) {
      return minecartTextures;
   }

   public void func_147910_a(EntityMinecart par1, float par2, Block par3, int par4) {
      float var5 = par1.getBrightness(par2);
      GL11.glPushMatrix();
      this.field_94145_f.renderBlockAsItem(par3, par4, var5);
      GL11.glPopMatrix();
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityMinecart)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityMinecart)par1, par2, par3, par4, par5, par6);
   }
}
