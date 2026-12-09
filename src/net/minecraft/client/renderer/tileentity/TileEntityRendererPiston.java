package net.minecraft.client.renderer.tileentity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class TileEntityRendererPiston extends TileEntitySpecialRenderer {
   private RenderBlocks field_147516_b;

   public void renderTileEntityAt(TileEntityPiston par1, double par2, double par3, double par4, float par5) {
      Block var9 = par1.getStoredBlockID();
      if (var9.getMaterial() != Material.air && par1.func_145860_a(par5) < 1.0F) {
         Tessellator var10 = Tessellator.instance;
         this.bindTexture(TextureMap.locationBlocksTexture);
         RenderHelper.disableStandardItemLighting();
         HudCache.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glDisable(2884);
         if (Minecraft.isAmbientOcclusionEnabled()) {
            GL11.glShadeModel(7425);
         } else {
            GL11.glShadeModel(7424);
         }

         var10.startDrawingQuads();
         var10.setTranslation(
            (double)((float)par2 - (float)par1.xCoord + par1.func_145865_b(par5)),
            (double)((float)par3 - (float)par1.yCoord + par1.func_145862_c(par5)),
            (double)((float)par4 - (float)par1.zCoord + par1.func_145859_d(par5))
         );
         var10.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         if (var9 == Blocks.piston_head && par1.func_145860_a(par5) < 0.76119405F * 0.65686274F) {
            this.field_147516_b.renderPistonExtensionAllFaces(var9, par1.xCoord, par1.yCoord, par1.zCoord, false);
         } else if (par1.shouldPistonHeadBeRendered() && !par1.isExtending()) {
            Blocks.piston_head.func_150086_a(((BlockPistonBase)var9).getPistonExtensionTexture());
            this.field_147516_b
               .renderPistonExtensionAllFaces(Blocks.piston_head, par1.xCoord, par1.yCoord, par1.zCoord, par1.func_145860_a(par5) < 0.2037037F * 2.4545455F);
            Blocks.piston_head.func_150087_e();
            var10.setTranslation(
               (double)((float)par2 - (float)par1.xCoord), (double)((float)par3 - (float)par1.yCoord), (double)((float)par4 - (float)par1.zCoord)
            );
            this.field_147516_b.renderPistonBaseAllFaces(var9, par1.xCoord, par1.yCoord, par1.zCoord);
         } else {
            this.field_147516_b.renderBlockAllFaces(var9, par1.xCoord, par1.yCoord, par1.zCoord);
         }

         var10.setTranslation(0.0, 0.0, 0.0);
         var10.draw();
         RenderHelper.enableStandardItemLighting();
      }
   }

   @Override
   public void onWorldChange(World var1) {
      this.field_147516_b = new RenderBlocks(var1);
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityPiston)par1, par2, par3, par4, par5);
   }
}
