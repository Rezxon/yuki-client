package net.minecraft.client.renderer.tileentity;

import com.cheatbreaker.client.custom.HudCache;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEndPortal extends TileEntitySpecialRenderer {
   private static final ResourceLocation field_147529_c = new ResourceLocation("textures/environment/end_sky.png");
   private static final ResourceLocation field_147526_d = new ResourceLocation("textures/entity/end_portal.png");
   private static final Random field_147527_e = new Random(31100L);
   public FloatBuffer field_147528_b = GLAllocation.createDirectFloatBuffer(16);

   public void renderTileEntityAt(TileEntityEndPortal par1, double par2, double par3, double par4, float par5) {
      float var9 = (float)this.field_147501_a.field_147560_j;
      float var10 = (float)this.field_147501_a.field_147561_k;
      float var11 = (float)this.field_147501_a.field_147558_l;
      GL11.glDisable(2896);
      field_147527_e.setSeed(31100L);
      float var12 = 8.8F * 0.08522727F;

      for (int var13 = 0; var13 < 16; var13++) {
         GL11.glPushMatrix();
         float var14 = (float)(16 - var13);
         float var15 = 0.06161972F * 1.0142857F;
         float var16 = 1.0F / (var14 + 1.0F);
         if (var13 == 0) {
            this.bindTexture(field_147529_c);
            var16 = 0.108333334F * 0.9230769F;
            var14 = (float)65;
            var15 = 1.1230769F * 0.11130137F;
            GL11.glEnable(3042);
            HudCache.glBlendFunc(770, 771);
         }

         if (var13 == 1) {
            this.bindTexture(field_147526_d);
            GL11.glEnable(3042);
            HudCache.glBlendFunc(1, 1);
            var15 = 0.43617022F * 1.1463414F;
         }

         float var17 = (float)(-(par3 + (double)var12));
         float var18 = var17 + ActiveRenderInfo.objectY;
         float var19 = var17 + var14 + ActiveRenderInfo.objectY;
         float var20 = var18 / var19;
         var20 += (float)(par3 + (double)var12);
         GL11.glTranslatef(var9, var20, var11);
         GL11.glTexGeni(8192, 9472, 9217);
         GL11.glTexGeni(8193, 9472, 9217);
         GL11.glTexGeni(8194, 9472, 9217);
         GL11.glTexGeni(8195, 9472, 9216);
         GL11.glTexGen(8192, 9473, this.func_147525_a(1.0F, 0.0F, 0.0F, 0.0F));
         GL11.glTexGen(8193, 9473, this.func_147525_a(0.0F, 0.0F, 1.0F, 0.0F));
         GL11.glTexGen(8194, 9473, this.func_147525_a(0.0F, 0.0F, 0.0F, 1.0F));
         GL11.glTexGen(8195, 9474, this.func_147525_a(0.0F, 1.0F, 0.0F, 0.0F));
         GL11.glEnable(3168);
         GL11.glEnable(3169);
         GL11.glEnable(3170);
         GL11.glEnable(3171);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, (float)(Minecraft.getSystemTime() % 700000L) / (float)700000, 0.0F);
         GL11.glScalef(var15, var15, var15);
         GL11.glTranslatef(0.6836735F * 0.73134327F, 0.31034482F * 1.6111112F, 0.0F);
         GL11.glRotatef((float)(var13 * var13 * 4321 + var13 * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.33333334F * 1.5F, -0.3655914F * 1.367647F, 0.0F);
         GL11.glTranslatef(-var9, -var11, -var10);
         var18 = var17 + ActiveRenderInfo.objectY;
         GL11.glTranslatef(ActiveRenderInfo.objectX * var14 / var18, ActiveRenderInfo.objectZ * var14 / var18, -var10);
         Tessellator var21 = Tessellator.instance;
         var21.startDrawingQuads();
         var20 = field_147527_e.nextFloat() * 0.8979592F * 0.5568182F + 0.0076923077F * 13.0F;
         float var22 = field_147527_e.nextFloat() * 0.43939397F * 1.137931F + 0.10344828F * 3.8666666F;
         float var23 = field_147527_e.nextFloat() * 1.1206896F * 0.44615385F + 0.60389614F * 0.827957F;
         if (var13 == 0) {
            var23 = 1.0F;
            var22 = 1.0F;
            var20 = 1.0F;
         }

         var21.setColorRGBA_F(var20 * var16, var22 * var16, var23 * var16, 1.0F);
         var21.addVertex(par2, par3 + (double)var12, par4);
         var21.addVertex(par2, par3 + (double)var12, par4 + 1.0);
         var21.addVertex(par2 + 1.0, par3 + (double)var12, par4 + 1.0);
         var21.addVertex(par2 + 1.0, par3 + (double)var12, par4);
         var21.draw();
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
      }

      GL11.glDisable(3042);
      GL11.glDisable(3168);
      GL11.glDisable(3169);
      GL11.glDisable(3170);
      GL11.glDisable(3171);
      GL11.glEnable(2896);
   }

   private FloatBuffer func_147525_a(float par1, float par2, float par3, float par4) {
      ((Buffer)this.field_147528_b).clear();
      this.field_147528_b.put(par1).put(par2).put(par3).put(par4);
      ((Buffer)this.field_147528_b).flip();
      return this.field_147528_b;
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityEndPortal)par1, par2, par3, par4, par5);
   }
}
