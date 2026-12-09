package net.minecraft.realms;

import net.minecraft.client.gui.GuiSlotRealmsProxy;

public class RealmsScrolledSelectionList {
   private final GuiSlotRealmsProxy proxy;

   public RealmsScrolledSelectionList(int par1, int par2, int par3, int par4, int par5) {
      this.proxy = new GuiSlotRealmsProxy(this, par1, par2, par3, par4, par5);
   }

   public void render(int p_render_1_, int p_render_2_, float p_render_3_) {
      this.proxy.drawScreen(p_render_1_, p_render_2_, p_render_3_);
   }

   public int width() {
      return this.proxy.func_154338_k();
   }

   public int ym() {
      return this.proxy.func_154339_l();
   }

   public int xm() {
      return this.proxy.func_154337_m();
   }

   public void renderItem(
      int p_renderItem_1_, int p_renderItem_2_, int p_renderItem_3_, int p_renderItem_4_, Tezzelator p_renderItem_5_, int p_renderItem_6_, int p_renderItem_7_
   ) {
   }

   public void renderItem(int p_renderItem_1_, int p_renderItem_2_, int p_renderItem_3_, int p_renderItem_4_, int p_renderItem_5_, int p_renderItem_6_) {
      this.renderItem(p_renderItem_1_, p_renderItem_2_, p_renderItem_3_, p_renderItem_4_, Tezzelator.instance, p_renderItem_5_, p_renderItem_6_);
   }

   public int getItemCount() {
      return 0;
   }

   public void selectItem(int p_selectItem_1_, boolean p_selectItem_2_, int p_selectItem_3_, int p_selectItem_4_) {
   }

   public boolean isSelectedItem(int p_isSelectedItem_1_) {
      return false;
   }

   public void renderBackground() {
   }

   public int getMaxPosition() {
      return 0;
   }

   public int getScrollbarPosition() {
      return this.proxy.func_154338_k() / 2 + 124;
   }
}
