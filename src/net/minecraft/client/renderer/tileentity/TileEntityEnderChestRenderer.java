package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelChest;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityEnderChestRenderer extends TileEntitySpecialRenderer {
   private static final ResourceLocation field_147520_b = new ResourceLocation("textures/entity/chest/ender.png");
   private ModelChest field_147521_c = new ModelChest();

   public void renderTileEntityAt(TileEntityEnderChest par1, double par2, double par3, double par4, float par5) {
      int var9 = 0;
      if (par1.hasWorldObj()) {
         var9 = par1.getBlockMetadata();
      }

      this.bindTexture(field_147520_b);
      GL11.glPushMatrix();
      GL11.glEnable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glTranslatef((float)par2, (float)par3 + 1.0F, (float)par4 + 1.0F);
      GL11.glScalef(1.0F, (float)-1, (float)-1);
      GL11.glTranslatef(0.032258064F * 15.5F, 1.34375F * 0.37209302F, 0.8055556F * 0.62068963F);
      short var10 = 0;
      if (var9 == 2) {
         var10 = 180;
      }

      if (var9 == 3) {
         var10 = 0;
      }

      if (var9 == 4) {
         var10 = 90;
      }

      if (var9 == 5) {
         var10 = -90;
      }

      GL11.glRotatef((float)var10, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-1.15625F * 0.43243244F, -0.6481481F * 0.7714286F, -0.27941176F * 1.7894737F);
      float var11 = par1.prevLidAngle + (par1.field_145972_a - par1.prevLidAngle) * par5;
      var11 = 1.0F - var11;
      var11 = 1.0F - var11 * var11 * var11;
      this.field_147521_c.chestLid.rotateAngleX = -(var11 * 0.22727273F * 13.823008F / 2.0F);
      this.field_147521_c.renderAll();
      GL11.glDisable(32826);
      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityEnderChest)par1, par2, par3, par4, par5);
   }
}
