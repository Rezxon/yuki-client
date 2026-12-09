package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public abstract class TileEntitySpecialRenderer {
   public TileEntityRendererDispatcher field_147501_a;

   public abstract void renderTileEntityAt(TileEntity p_147500_1_, double p_147500_2_, double p_147500_4_, double p_147500_6_, float p_147500_8_);

   public void bindTexture(ResourceLocation par1) {
      TextureManager var2 = this.field_147501_a.renderEngine;
      if (var2 != null) {
         var2.bindTexture(par1);
      }
   }

   public void func_147497_a(TileEntityRendererDispatcher par1) {
      this.field_147501_a = par1;
   }

   public void onWorldChange(World var1) {
   }

   public FontRenderer func_147498_b() {
      return this.field_147501_a.getFontRenderer();
   }
}
