package net.minecraft.realms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiButtonRealmsProxy;

public class RealmsButton {
   private GuiButtonRealmsProxy proxy;

   public RealmsButton(int par1, int par2, int par3, String par4) {
      this.proxy = new GuiButtonRealmsProxy(this, par1, par2, par3, par4);
   }

   public RealmsButton(int par1, int par2, int par3, int par4, int par5, String par6) {
      this.proxy = new GuiButtonRealmsProxy(this, par1, par2, par3, par6, par4, par5);
   }

   public GuiButton getProxy() {
      return this.proxy;
   }

   public int id() {
      return this.proxy.getId();
   }

   public boolean active() {
      return this.proxy.getEnabled();
   }

   public void active(boolean p_active_1_) {
      this.proxy.setEnabled(p_active_1_);
   }

   public void msg(String p_msg_1_) {
      this.proxy.setText(p_msg_1_);
   }

   public int getWidth() {
      return this.proxy.getButtonWidth();
   }

   public int getHeight() {
      return this.proxy.getHeight2();
   }

   public int y() {
      return this.proxy.getPositionY();
   }

   public void render(int p_render_1_, int p_render_2_) {
      this.proxy.drawButton(Minecraft.getMinecraft(), p_render_1_, p_render_2_);
   }

   public void clicked(int var1, int var2) {
   }

   public void released(int var1, int var2) {
   }

   public void blit(int p_blit_1_, int p_blit_2_, int p_blit_3_, int p_blit_4_, int p_blit_5_, int p_blit_6_) {
      GuiButtonRealmsProxy.method_209(p_blit_1_, p_blit_2_, p_blit_3_, p_blit_4_, p_blit_5_, p_blit_6_);
   }

   public void renderBg(int var1, int var2) {
   }

   public int getYImage(boolean p_getYImage_1_) {
      return this.proxy.func_154312_c(p_getYImage_1_);
   }
}
