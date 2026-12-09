package net.minecraft.client.renderer.tileentity;

import net.minecraft.block.Block;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelSign;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntitySignRenderer extends TileEntitySpecialRenderer {
   private static final ResourceLocation field_147513_b = new ResourceLocation("textures/entity/sign.png");
   private final ModelSign model = new ModelSign();

   public void renderTileEntityAt(TileEntitySign par1, double par2, double par3, double par4, float par5) {
      Block var9 = par1.getBlockType();
      GL11.glPushMatrix();
      float var10 = 0.59999996F * 1.1111112F;
      if (var9 == Blocks.standing_sign) {
         GL11.glTranslatef((float)par2 + 0.02020202F * 24.75F, (float)par3 + 1.9714285F * 0.38043478F * var10, (float)par4 + 0.039473683F * 12.666667F);
         float var12 = (float)(par1.getBlockMetadata() * 360) / (float)16;
         GL11.glRotatef(-var12, 0.0F, 1.0F, 0.0F);
         this.model.signStick.showModel = true;
      } else {
         int var17 = par1.getBlockMetadata();
         float var11 = 0.0F;
         if (var17 == 2) {
            var11 = (float)180;
         }

         if (var17 == 4) {
            var11 = (float)90;
         }

         if (var17 == 5) {
            var11 = (float)-90;
         }

         GL11.glTranslatef((float)par2 + 0.35211268F * 1.42F, (float)par3 + 3.7916667F * 0.1978022F * var10, (float)par4 + 1.1142857F * 0.44871795F);
         GL11.glRotatef(-var11, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.5882353F * 0.53125F, 0.31182796F * -1.4030173F);
         this.model.signStick.showModel = false;
      }

      this.bindTexture(field_147513_b);
      GL11.glPushMatrix();
      GL11.glScalef(var10, -var10, -var10);
      this.model.renderSign();
      GL11.glPopMatrix();
      FontRenderer var18 = this.func_147498_b();
      float var16 = 0.034397166F * 0.48453608F * var10;
      GL11.glTranslatef(0.0F, 0.14423077F * 3.4666667F * var10, 0.16F * 0.4375F * var10);
      GL11.glScalef(var16, -var16, var16);
      GL11.glNormal3f(0.0F, 0.0F, (float)-1 * var16);
      GL11.glDepthMask(false);
      byte var13 = 0;

      for (int var14 = 0; var14 < par1.signText.length; var14++) {
         String var15 = par1.signText[var14];
         if (var14 == par1.lineBeingEdited) {
            var15 = "> " + var15 + " <";
            var18.drawString(var15, -var18.getStringWidth(var15) / 2, var14 * 10 - par1.signText.length * 5, var13);
         } else {
            var18.drawString(var15, -var18.getStringWidth(var15) / 2, var14 * 10 - par1.signText.length * 5, var13);
         }
      }

      GL11.glDepthMask(true);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntitySign)par1, par2, par3, par4, par5);
   }
}
