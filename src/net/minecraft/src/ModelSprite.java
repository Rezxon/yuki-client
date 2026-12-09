package net.minecraft.src;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelSprite {
   private ModelRenderer modelRenderer = null;
   private int textureOffsetX = 0;
   private int textureOffsetY = 0;
   private float posX = 0.0F;
   private float posY = 0.0F;
   private float posZ = 0.0F;
   private int sizeX = 0;
   private int sizeY = 0;
   private int sizeZ = 0;
   private float sizeAdd = 0.0F;
   private float minU = 0.0F;
   private float minV = 0.0F;
   private float maxU = 0.0F;
   private float maxV = 0.0F;

   public ModelSprite(
      ModelRenderer modelRenderer, int textureOffsetX, int textureOffsetY, float posX, float posY, float posZ, int sizeX, int sizeY, int sizeZ, float sizeAdd
   ) {
      this.modelRenderer = modelRenderer;
      this.textureOffsetX = textureOffsetX;
      this.textureOffsetY = textureOffsetY;
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
      this.sizeX = sizeX;
      this.sizeY = sizeY;
      this.sizeZ = sizeZ;
      this.sizeAdd = sizeAdd;
      this.minU = (float)textureOffsetX / modelRenderer.textureWidth;
      this.minV = (float)textureOffsetY / modelRenderer.textureHeight;
      this.maxU = (float)(textureOffsetX + sizeX) / modelRenderer.textureWidth;
      this.maxV = (float)(textureOffsetY + sizeY) / modelRenderer.textureHeight;
   }

   public void render(Tessellator tessellator, float scale) {
      GL11.glTranslatef(this.posX * scale, this.posY * scale, this.posZ * scale);
      float var3 = this.minU;
      float var4 = this.maxU;
      float var5 = this.minV;
      float var6 = this.maxV;
      if (this.modelRenderer.mirror) {
         var3 = this.maxU;
         var4 = this.minU;
      }

      if (this.modelRenderer.mirrorV) {
         var5 = this.maxV;
         var6 = this.minV;
      }

      renderItemIn2D(
         tessellator,
         var3,
         var5,
         var4,
         var6,
         this.sizeX,
         this.sizeY,
         scale * (float)this.sizeZ,
         this.modelRenderer.textureWidth,
         this.modelRenderer.textureHeight
      );
      GL11.glTranslatef(-this.posX * scale, -this.posY * scale, -this.posZ * scale);
   }

   public static void renderItemIn2D(
      Tessellator tessellator, float minU, float minV, float maxU, float maxV, int sizeX, int sizeY, float width, float texWidth, float texHeight
   ) {
      if (width < 0.0103124995F * 0.060606062F) {
         width = 8.6436165E-4F * 0.72307694F;
      }

      float var10 = maxU - minU;
      float var11 = maxV - minV;
      double var12 = (double)(MathHelper.abs(var10) * (texWidth / (float)16));
      double var14 = (double)(MathHelper.abs(var11) * (texHeight / (float)16));
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 0.0F, (float)-1);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, (double)minU, (double)minV);
      tessellator.addVertexWithUV(var12, 0.0, 0.0, (double)maxU, (double)minV);
      tessellator.addVertexWithUV(var12, var14, 0.0, (double)maxU, (double)maxV);
      tessellator.addVertexWithUV(0.0, var14, 0.0, (double)minU, (double)maxV);
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      tessellator.addVertexWithUV(0.0, var14, (double)width, (double)minU, (double)maxV);
      tessellator.addVertexWithUV(var12, var14, (double)width, (double)maxU, (double)maxV);
      tessellator.addVertexWithUV(var12, 0.0, (double)width, (double)maxU, (double)minV);
      tessellator.addVertexWithUV(0.0, 0.0, (double)width, (double)minU, (double)minV);
      tessellator.draw();
      float var16 = 0.6111111F * 0.8181818F * var10 / (float)sizeX;
      float var17 = 50.0F * 0.01F * var11 / (float)sizeY;
      tessellator.startDrawingQuads();
      tessellator.setNormal((float)-1, 0.0F, 0.0F);

      for (int var18 = 0; var18 < sizeX; var18++) {
         float var19 = (float)var18 / (float)sizeX;
         float var20 = minU + var10 * var19 + var16;
         tessellator.addVertexWithUV((double)var19 * var12, 0.0, (double)width, (double)var20, (double)minV);
         tessellator.addVertexWithUV((double)var19 * var12, 0.0, 0.0, (double)var20, (double)minV);
         tessellator.addVertexWithUV((double)var19 * var12, var14, 0.0, (double)var20, (double)maxV);
         tessellator.addVertexWithUV((double)var19 * var12, var14, (double)width, (double)var20, (double)maxV);
      }

      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(1.0F, 0.0F, 0.0F);

      for (int var22 = 0; var22 < sizeX; var22++) {
         float var25 = (float)var22 / (float)sizeX;
         float var28 = minU + var10 * var25 + var16;
         float var21 = var25 + 1.0F / (float)sizeX;
         tessellator.addVertexWithUV((double)var21 * var12, var14, (double)width, (double)var28, (double)maxV);
         tessellator.addVertexWithUV((double)var21 * var12, var14, 0.0, (double)var28, (double)maxV);
         tessellator.addVertexWithUV((double)var21 * var12, 0.0, 0.0, (double)var28, (double)minV);
         tessellator.addVertexWithUV((double)var21 * var12, 0.0, (double)width, (double)var28, (double)minV);
      }

      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 1.0F, 0.0F);

      for (int var23 = 0; var23 < sizeY; var23++) {
         float var26 = (float)var23 / (float)sizeY;
         float var29 = minV + var11 * var26 + var17;
         float var31 = var26 + 1.0F / (float)sizeY;
         tessellator.addVertexWithUV(0.0, (double)var31 * var14, 0.0, (double)minU, (double)var29);
         tessellator.addVertexWithUV(var12, (double)var31 * var14, 0.0, (double)maxU, (double)var29);
         tessellator.addVertexWithUV(var12, (double)var31 * var14, (double)width, (double)maxU, (double)var29);
         tessellator.addVertexWithUV(0.0, (double)var31 * var14, (double)width, (double)minU, (double)var29);
      }

      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, (float)-1, 0.0F);

      for (int var24 = 0; var24 < sizeY; var24++) {
         float var27 = (float)var24 / (float)sizeY;
         float var30 = minV + var11 * var27 + var17;
         tessellator.addVertexWithUV(var12, (double)var27 * var14, 0.0, (double)maxU, (double)var30);
         tessellator.addVertexWithUV(0.0, (double)var27 * var14, 0.0, (double)minU, (double)var30);
         tessellator.addVertexWithUV(0.0, (double)var27 * var14, (double)width, (double)minU, (double)var30);
         tessellator.addVertexWithUV(var12, (double)var27 * var14, (double)width, (double)maxU, (double)var30);
      }

      tessellator.draw();
   }
}
