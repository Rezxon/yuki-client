package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

public class GuiScreenRealmsProxy extends GuiScreen {
   private static RealmsScreen realmsScreen;

   public GuiScreenRealmsProxy(RealmsScreen par1) {
      realmsScreen = par1;
      super.buttonList = Collections.synchronizedList(new ArrayList<>());
   }

   public RealmsScreen func_154321_a() {
      return realmsScreen;
   }

   @Override
   public void s_() {
      realmsScreen.init();
      super.s_();
   }

   public void func_154325_a(String par1, int par2, int par3, int par4) {
      super.drawCenteredString(this.fontRendererObj, par1, par2, par3, par4);
   }

   public void func_154322_b(String par1, int par2, int par3, int par4) {
      super.drawString(this.fontRendererObj, par1, par2, par3, par4);
   }

   public static void method_37(int var0, int var1, int var2, int var3, int var4, int var5) {
      realmsScreen.blit(var0, var1, var2, var3, var4, var5);
      Gui.method_209(var0, var1, var2, var3, var4, var5);
   }

   public void drawGradientRect(int left, int top, int right, int bottom, int startColor, int endColor) {
      GuiScreen.drawGradientRect((float)left, (float)top, (float)right, (float)bottom, startColor, endColor);
   }

   @Override
   public void drawDefaultBackground() {
      super.drawDefaultBackground();
   }

   @Override
   public boolean doesGuiPauseGame() {
      return super.doesGuiPauseGame();
   }

   @Override
   public void drawWorldBackground(int tint) {
      super.drawWorldBackground(tint);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      realmsScreen.render(mouseX, mouseY, partialTicks);
   }

   @Override
   public void renderToolTip(ItemStack itemIn, int x, int y) {
      super.renderToolTip(itemIn, x, y);
   }

   @Override
   public void drawCreativeTabHoveringText(String tabName, int mouseX, int mouseY) {
      super.drawCreativeTabHoveringText(tabName, mouseX, mouseY);
   }

   @Override
   public void drawHoveringText(List textLines, int x, int y) {
      super.drawHoveringText(textLines, x, y);
   }

   @Override
   public void updateScreen() {
      realmsScreen.method_672();
      super.updateScreen();
   }

   public int func_154329_h() {
      return this.fontRendererObj.FONT_HEIGHT;
   }

   public int func_154326_c(String par1) {
      return this.fontRendererObj.getStringWidth(par1);
   }

   public void func_154319_c(String par1, int par2, int par3, int par4) {
      this.fontRendererObj.drawStringWithShadow(par1, (float)par2, (float)par3, par4);
   }

   public List func_154323_a(String par1, int par2) {
      return this.fontRendererObj.listFormattedStringToWidth(par1, par2);
   }

   @Override
   public final void actionPerformed(GuiButton button) {
      realmsScreen.buttonClicked(((GuiButtonRealmsProxy)button).getRealmsButton());
   }

   public void func_154324_i() {
      super.buttonList.clear();
   }

   public void func_154327_a(RealmsButton par1) {
      super.buttonList.add(par1.getProxy());
   }

   public List func_154320_j() {
      ArrayList var1 = new ArrayList(super.buttonList.size());

      for (GuiButton var3 : super.buttonList) {
         var1.add(((GuiButtonRealmsProxy)var3).getRealmsButton());
      }

      return var1;
   }

   public void func_154328_b(RealmsButton par1) {
      super.buttonList.remove(par1);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      realmsScreen.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void a_() {
      realmsScreen.method_674();
      super.a_();
   }

   @Override
   public void handleKeyboardInput() {
      realmsScreen.method_675();
      super.handleKeyboardInput();
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      realmsScreen.mouseReleased(mouseX, mouseY, state);
   }

   @Override
   public void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      realmsScreen.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      realmsScreen.keyPressed(typedChar, keyCode);
   }

   @Override
   public void confirmClicked(boolean result, int id) {
      realmsScreen.confirmResult(result, id);
   }

   @Override
   public void t_() {
      realmsScreen.method_673();
      super.t_();
   }
}
