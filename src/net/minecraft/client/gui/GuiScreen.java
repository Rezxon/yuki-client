package net.minecraft.client.gui;

import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.base.Throwables;
import java.awt.Toolkit;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiScreen extends Gui {
   public static RenderItem itemRender = new RenderItem();
   public Minecraft mc;
   public int width;
   public int height;
   public List<GuiButton> buttonList = new ArrayList<>();
   public List labelList = new ArrayList();
   public boolean allowUserInput;
   public FontRenderer fontRendererObj;
   private GuiButton selectedButton;
   private int touchValue;
   private long lastMouseEvent;
   private int eventButton;
   public static ColorFade colorFade = new ColorFade(0, -553648128);
   public static ColorFade colorFade2 = new ColorFade(0, 1243487774);

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      for (int var4 = 0; var4 < this.buttonList.size(); var4++) {
         this.buttonList.get(var4).drawButton(this.mc, mouseX, mouseY);
      }

      for (int var5 = 0; var5 < this.labelList.size(); var5++) {
         ((GuiLabel)this.labelList.get(var5)).drawLabel(this.mc, mouseX, mouseY);
      }
   }

   public void keyTyped(char typedChar, int keyCode) {
      this.mc.dispatchKeypresses();
      if (Keyboard.isKeyDown(42) && keyCode == 15) {
         this.mc.displayGuiScreen(OverlayGui.createInstance(this.mc.currentScreen));
      }

      if (keyCode == 1) {
         if ((Boolean)ClientRef.cb.getGlobalSettings().guiBlur.getValue()) {
            this.mc.entityRenderer.method_142();
         }

         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      }
   }

   public static String getClipboardString() {
      try {
         Transferable var0 = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
         if (var0 != null && var0.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            return (String)var0.getTransferData(DataFlavor.stringFlavor);
         }
      } catch (Exception var1) {
      }

      return "";
   }

   public static void setClipboardString(String copyText) {
      try {
         StringSelection var1 = new StringSelection(copyText);
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(var1, (ClipboardOwner)null);
      } catch (Exception var2) {
      }
   }

   public void renderToolTip(ItemStack itemIn, int x, int y) {
      List var4 = itemIn.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);

      for (int var5 = 0; var5 < var4.size(); var5++) {
         if (var5 == 0) {
            var4.set(var5, itemIn.getRarity().rarityColor + (String)var4.get(var5));
         } else {
            var4.set(var5, EnumChatFormatting.GRAY + (String)var4.get(var5));
         }
      }

      this.drawHoveringText(var4, x, y);
   }

   public void drawCreativeTabHoveringText(String tabName, int mouseX, int mouseY) {
      this.drawHoveringText(Arrays.asList(tabName), mouseX, mouseY);
   }

   public void drawHoveringText(List textLines, int x, int y) {
      List lines = NameSpoofModule.spoofRenderedLines(textLines);
      if (lines == null || lines.isEmpty()) {
         return;
      }

      GL11.glDisable(32826);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         int var4 = 0;

         for (String var7 : (Iterable<String>)(Iterable)lines) {
            int var6 = this.fontRendererObj.getStringWidth(var7);
            if (var6 > var4) {
               var4 = var6;
            }
         }

         int var15 = x + 12;
         int var14 = y - 12;
         int var8 = 8;
         if (lines.size() > 1) {
            var8 += 2 + (lines.size() - 1) * 10;
         }

         if (var15 + var4 > this.width) {
            var15 -= 28 + var4;
         }

         if (var14 + var8 + 6 > this.height) {
            var14 = this.height - var8 - 6;
         }

         Gui.zLevel = 300.0F;
         itemRender.zLevel = 300.0F;
         int var9 = -267386864;
         Gui.drawGradientRect((float)(var15 - 3), (float)(var14 - 4), (float)(var15 + var4 + 3), (float)(var14 - 3), var9, var9);
         Gui.drawGradientRect((float)(var15 - 3), (float)(var14 + var8 + 3), (float)(var15 + var4 + 3), (float)(var14 + var8 + 4), var9, var9);
         Gui.drawGradientRect((float)(var15 - 3), (float)(var14 - 3), (float)(var15 + var4 + 3), (float)(var14 + var8 + 3), var9, var9);
         Gui.drawGradientRect((float)(var15 - 4), (float)(var14 - 3), (float)(var15 - 3), (float)(var14 + var8 + 3), var9, var9);
         Gui.drawGradientRect((float)(var15 + var4 + 3), (float)(var14 - 3), (float)(var15 + var4 + 4), (float)(var14 + var8 + 3), var9, var9);
         int var10 = 1347420415;
         int var11 = (var10 & 16711422) >> 1 | var10 & 0xFF000000;
         Gui.drawGradientRect((float)(var15 - 3), (float)(var14 - 3 + 1), (float)(var15 - 3 + 1), (float)(var14 + var8 + 3 - 1), var10, var11);
         Gui.drawGradientRect((float)(var15 + var4 + 2), (float)(var14 - 3 + 1), (float)(var15 + var4 + 3), (float)(var14 + var8 + 3 - 1), var10, var11);
         Gui.drawGradientRect((float)(var15 - 3), (float)(var14 - 3), (float)(var15 + var4 + 3), (float)(var14 - 3 + 1), var10, var10);
         Gui.drawGradientRect((float)(var15 - 3), (float)(var14 + var8 + 2), (float)(var15 + var4 + 3), (float)(var14 + var8 + 3), var11, var11);

         for (int var12 = 0; var12 < lines.size(); var12++) {
            String var13 = (String)lines.get(var12);
            this.fontRendererObj.drawStringWithShadow(var13, (float)var15, (float)var14, -1);
            if (var12 == 0) {
               var14 += 2;
            }

            var14 += 10;
         }

         Gui.zLevel = 0.0F;
         itemRender.zLevel = 0.0F;
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         RenderHelper.enableStandardItemLighting();
         GL11.glEnable(32826);
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0) {
         for (int var4 = 0; var4 < this.buttonList.size(); var4++) {
            GuiButton var5 = this.buttonList.get(var4);
            if (var5.mousePressed(this.mc, mouseX, mouseY)) {
               this.selectedButton = var5;
               var5.playPressSound(this.mc.getSoundHandler());
               this.actionPerformed(var5);
            }
         }
      }
   }

   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (this.selectedButton != null && state == 0) {
         this.selectedButton.mouseReleased(mouseX, mouseY);
         this.selectedButton = null;
      }
   }

   public void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
   }

   public void actionPerformed(GuiButton button) {
   }

   public void setWorldAndResolution(Minecraft mc, int width, int height) {
      this.mc = mc;
      this.fontRendererObj = mc.fontRendererObj;
      this.width = width;
      this.height = height;
      this.buttonList.clear();
      this.s_();
      this.handleMouseInput();
   }

   public void s_() {
   }

   public void handleMouseInput() {
      if ((Boolean)ClientRef.cb.getGlobalSettings().guiBlur.getValue() && this.mc.theWorld != null && this.mc.thePlayer != null) {
         this.mc.entityRenderer.method_139();
      }

      if (this.mc.guiScreen == null) {
         colorFade.method_246();
         colorFade2.method_246();
      }
   }

   public void handleInput() {
      if (Mouse.isCreated()) {
         while (Mouse.next()) {
            this.a_();
         }
      }

      if (Keyboard.isCreated()) {
         while (Keyboard.next()) {
            this.handleKeyboardInput();
         }
      }
   }

   public void a_() {
      int var1 = Mouse.getEventX() * this.width / this.mc.field_739;
      int var2 = this.height - Mouse.getEventY() * this.height / this.mc.field_740 - 1;
      int var3 = Mouse.getEventButton();
      if (Mouse.getEventButtonState()) {
         if (this.mc.gameSettings.touchscreen && this.eventButton++ > 0) {
            return;
         }

         this.touchValue = var3;
         this.lastMouseEvent = Minecraft.getSystemTime();
         this.mouseClicked(var1, var2, this.touchValue);
      } else if (var3 != -1) {
         if (this.mc.gameSettings.touchscreen && --this.eventButton > 0) {
            return;
         }

         this.touchValue = -1;
         this.mouseReleased(var1, var2, var3);
      } else if (this.touchValue != -1 && this.lastMouseEvent > 0L) {
         long var4 = Minecraft.getSystemTime() - this.lastMouseEvent;
         this.mouseClickMove(var1, var2, this.touchValue, var4);
      }
   }

   public void handleKeyboardInput() {
      if (Keyboard.getEventKeyState()) {
         this.keyTyped(Keyboard.getEventCharacter(), Keyboard.getEventKey());
      }
   }

   public void updateScreen() {
   }

   public void t_() {
   }

   public void method_560() {
      if ((Boolean)ClientRef.cb.getGlobalSettings().guiBlur.getValue()) {
         try {
            if (this.mc.entityRenderer.isShaderActive()) {
               ShaderGroup var1 = Minecraft.getMinecraft().entityRenderer.getShaderGroup();

               for (Shader var3 : (Iterable<Shader>)(Iterable)var1.getListShaders()) {
                  ShaderUniform var4 = var3.getShaderManager().getShaderUniformOrDefault("Progress");
                  if (var4 != null) {
                     var4.set(colorFade.method_242());
                  }
               }
            }

            GL11.glEnable(2929);
         } catch (IllegalArgumentException var51) {
            Throwables.propagate(var51);
         }
      }
   }

   public void drawDefaultBackground() {
      this.method_560();
      Gui.drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, colorFade.get(true).getRGB(), colorFade2.get(true).getRGB());
   }

   public void method_559(float var1, float var2) {
      ShaderGroup var3 = Minecraft.getMinecraft().entityRenderer.getShaderGroup();

      try {
         if (this.mc.entityRenderer.isShaderActive()) {
            for (Shader var5 : (Iterable<Shader>)(Iterable)var3.getListShaders()) {
               ShaderUniform var6 = var5.getShaderManager().getShaderUniformOrDefault("Progress");
               if (var6 != null) {
                  var6.set(0.5F);
               }
            }
         }
      } catch (IllegalArgumentException var7) {
         Throwables.propagate(var7);
      }

      Gui.drawGradientRect(0.0F, 0.0F, var1, var2, colorFade.get(true).getRGB(), colorFade2.get(true).getRGB());
   }

   public void drawWorldBackground(int tint) {
      if (this.mc.theWorld != null) {
         Gui.drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, -1072689136, -804253680);
      } else {
         this.drawBackground(tint);
      }
   }

   public void drawBackground(int tint) {
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      Tessellator var2 = Tessellator.instance;
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var3 = 32.0F;
      var2.startDrawingQuads();
      var2.setColorOpaque_I(4210752);
      var2.addVertexWithUV(0.0, (double)this.height, 0.0, 0.0, (double)((float)this.height / var3 + (float)tint));
      var2.addVertexWithUV((double)this.width, (double)this.height, 0.0, (double)((float)this.width / var3), (double)((float)this.height / var3 + (float)tint));
      var2.addVertexWithUV((double)this.width, 0.0, 0.0, (double)((float)this.width / var3), (double)tint);
      var2.addVertexWithUV(0.0, 0.0, 0.0, 0.0, (double)tint);
      var2.draw();
   }

   public boolean doesGuiPauseGame() {
      return true;
   }

   public void confirmClicked(boolean result, int id) {
   }

   public static boolean isCtrlKeyDown() {
      return Minecraft.isRunningOnMac ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
   }

   public static boolean isShiftKeyDown() {
      return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
   }
}
