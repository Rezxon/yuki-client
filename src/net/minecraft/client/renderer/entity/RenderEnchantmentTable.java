package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEnchantmentTable extends TileEntitySpecialRenderer {
   private static final ResourceLocation field_147540_b = new ResourceLocation("textures/entity/enchanting_table_book.png");
   private ModelBook field_147541_c = new ModelBook();

   public void renderTileEntityAt(TileEntityEnchantmentTable par1, double par2, double par3, double par4, float par5) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2 + 0.2535211F * 1.9722223F, (float)par3 + 0.04477612F * 16.75F, (float)par4 + 1.4166666F * 0.3529412F);
      float var9 = (float)par1.tickCount + par5;
      GL11.glTranslatef(0.0F, 7.125F * 0.014035088F + MathHelper.sin(var9 * 3.5714285F * 0.028F) * 1.6071428F * 0.0062222225F, 0.0F);
      float var10 = par1.bookRotation - par1.bookRotationPrev;

      while (var10 >= 95.0F * 0.0330694F) {
         var10 -= 3.84F * 1.6362462F;
      }

      while (var10 < 22.5F * -0.13962634F) {
         var10 += 0.8888889F * (float) (Math.PI * 9.0 / 4.0);
      }

      float var11 = par1.bookRotationPrev + var10 * par5;
      GL11.glRotatef(-var11 * (float)180 / (4.787189F * 0.65625F), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)80, 0.0F, 0.0F, 1.0F);
      this.bindTexture(field_147540_b);
      float var12 = par1.pageFlipPrev + (par1.pageFlip - par1.pageFlipPrev) * par5 + 1.4166666F * 0.1764706F;
      float var13 = par1.pageFlipPrev + (par1.pageFlip - par1.pageFlipPrev) * par5 + 0.12631579F * 5.9375F;
      var12 = (var12 - (float)MathHelper.truncateDoubleToInt((double)var12)) * 1.9692308F * 0.8125F - 1.5555556F * 0.19285715F;
      var13 = (var13 - (float)MathHelper.truncateDoubleToInt((double)var13)) * 0.9411765F * 1.7F - 0.9777778F * 0.3068182F;
      if (var12 < 0.0F) {
         var12 = 0.0F;
      }

      if (var13 < 0.0F) {
         var13 = 0.0F;
      }

      if (var12 > 1.0F) {
         var12 = 1.0F;
      }

      if (var13 > 1.0F) {
         var13 = 1.0F;
      }

      float var14 = par1.bookSpreadPrev + (par1.bookSpread - par1.bookSpreadPrev) * par5;
      GL11.glEnable(2884);
      this.field_147541_c.render((Entity)null, var9, var12, var13, var14, 0.0F, 1.5F * 0.041666668F);
      GL11.glPopMatrix();
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityEnchantmentTable)par1, par2, par3, par4, par5);
   }
}
