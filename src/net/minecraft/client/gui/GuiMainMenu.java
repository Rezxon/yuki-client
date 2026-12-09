package net.minecraft.client.gui;

import com.cheatbreaker.client.ui.util.RenderUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

public class GuiMainMenu extends GuiScreen implements GuiYesNoCallback {
   private static final Logger logger = LogManager.getLogger();
   private static final Random rand = new Random();
   private float updateCounter;
   private String splashText;
   private GuiButton buttonResetDemo;
   private int panoramaTimer;
   private DynamicTexture viewportTexture;
   private final Object field_104025_t = new Object();
   private String field_92025_p;
   private String field_146972_A;
   private String field_104024_v;
   private static final ResourceLocation minecraftTitleTextures = new ResourceLocation("texts/splashes.txt");
   private static final ResourceLocation splashTexts = new ResourceLocation("textures/gui/title/minecraft.png");
   private static final ResourceLocation[] titlePanoramaPaths = new ResourceLocation[]{
      new ResourceLocation("textures/gui/title/background/panorama_0.png"),
      new ResourceLocation("textures/gui/title/background/panorama_1.png"),
      new ResourceLocation("textures/gui/title/background/panorama_2.png"),
      new ResourceLocation("textures/gui/title/background/panorama_3.png"),
      new ResourceLocation("textures/gui/title/background/panorama_4.png"),
      new ResourceLocation("textures/gui/title/background/panorama_5.png")
   };
   public static final String field_96138_a = "Please click " + EnumChatFormatting.UNDERLINE + "here" + EnumChatFormatting.RESET + " for more information.";
   private int field_92021_u;
   private int field_92020_v;
   private int field_92019_w;
   private int field_92024_r;
   private int field_92023_s;
   private int field_92022_t;
   private ResourceLocation resourceLocation;
   private double field_837;
   private float field_838 = 0.0F;
   private ResourceLocation resourceLocation2 = new ResourceLocation("client/logo_outer.png");
   private ResourceLocation field_110351_G = new ResourceLocation("client/logo_inner.png");

   public GuiMainMenu() {
      this.field_146972_A = field_96138_a;
      this.splashText = "missingno";
      BufferedReader var1 = null;

      try {
         ArrayList var2 = new ArrayList();
         var1 = new BufferedReader(
            new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(minecraftTitleTextures).getInputStream(), Charsets.UTF_8)
         );

         String var3;
         while ((var3 = var1.readLine()) != null) {
            var3 = var3.trim();
            if (!var3.isEmpty()) {
               var2.add(var3);
            }
         }

         if (!var2.isEmpty()) {
            do {
               this.splashText = (String)var2.get(rand.nextInt(var2.size()));
            } while (this.splashText.hashCode() == 125780783);
         }
      } catch (IOException var12) {
      } finally {
         if (var1 != null) {
            try {
               var1.close();
            } catch (IOException var11) {
            }
         }
      }

      this.updateCounter = rand.nextFloat();
      this.field_92025_p = "";
      if (!GLContext.getCapabilities().OpenGL20 && !OpenGlHelper.func_153193_b()) {
         this.field_92025_p = I18n.format("title.oldgl1");
         this.field_146972_A = I18n.format("title.oldgl2");
         this.field_104024_v = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
      }
   }

   @Override
   public void updateScreen() {
      this.panoramaTimer++;
      this.field_837 += 0.06283185307179587;
      this.field_838 = (float)((Math.sin(this.field_837) / 2.0 + 0.5) * 180.0);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
   }

   @Override
   public void s_() {
      this.viewportTexture = new DynamicTexture(256, 256);
      this.resourceLocation = this.mc.getTextureManager().getDynamicTextureLocation("background", this.viewportTexture);
      Calendar var1 = Calendar.getInstance();
      var1.setTime(new Date());
      if (var1.get(2) + 1 == 11 && var1.get(5) == 9) {
         this.splashText = "Happy birthday, ez!";
      } else if (var1.get(2) + 1 == 6 && var1.get(5) == 1) {
         this.splashText = "Happy birthday, Notch!";
      } else if (var1.get(2) + 1 == 12 && var1.get(5) == 24) {
         this.splashText = "Merry X-mas!";
      } else if (var1.get(2) + 1 == 1 && var1.get(5) == 1) {
         this.splashText = "Happy new year!";
      } else if (var1.get(2) + 1 == 10 && var1.get(5) == 31) {
         this.splashText = "OOoooOOOoooo! Spooky!";
      }

      boolean var2 = true;
      int var3 = this.height / 4 + 48;
      if (this.mc.isDemo()) {
         this.addDemoButtons(var3, 24);
      } else {
         this.addSingleplayerMultiplayerButtons(var3, 24);
      }

      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, var3 + 48, 98, 20, I18n.format("menu.options")));
      this.buttonList.add(new GuiButton(4, this.width / 2 + 2, var3 + 48, 98, 20, I18n.format("menu.quit")));
      this.buttonList.add(new GuiButtonLanguage(5, this.width / 2 - 124, var3 + 48));
      Object var5 = this.field_104025_t;
      Object var6 = this.field_104025_t;
      synchronized (this.field_104025_t) {
         this.field_92020_v = this.fontRendererObj.getStringWidth(this.field_92025_p);
         this.field_92021_u = this.fontRendererObj.getStringWidth(this.field_146972_A);
         int var6x = Math.max(this.field_92020_v, this.field_92021_u);
         this.field_92019_w = (this.width - var6x) / 2;
         this.field_92024_r = this.buttonList.get(0).yPosition - 24;
         this.field_92023_s = this.field_92019_w + var6x;
         this.field_92022_t = this.field_92024_r + 24;
      }
   }

   private void addSingleplayerMultiplayerButtons(int var1, int var2) {
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, var1, I18n.format("menu.singleplayer")));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 100, var1 + var2 * 1, I18n.format("menu.multiplayer")));
   }

   private void addDemoButtons(int var1, int var2) {
      this.buttonList.add(new GuiButton(11, this.width / 2 - 100, var1, I18n.format("menu.playdemo")));
      this.buttonList.add(this.buttonResetDemo = new GuiButton(12, this.width / 2 - 100, var1 + var2 * 1, I18n.format("menu.resetdemo")));
      ISaveFormat var3 = this.mc.getSaveLoader();
      WorldInfo var4 = var3.getWorldInfo("Demo_World");
      if (var4 == null) {
         this.buttonResetDemo.enabled = false;
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
      }

      if (button.id == 5) {
         this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
      }

      if (button.id == 1) {
         this.mc.displayGuiScreen(new GuiSelectWorld(this));
      }

      if (button.id == 2) {
         this.mc.displayGuiScreen(new GuiMultiplayer(this));
      }

      if (button.id == 14) {
         this.switchToRealms();
      }

      if (button.id == 4) {
         this.mc.shutdown();
      }

      if (button.id == 11) {
         this.mc.launchIntegratedServer("Demo_World", "Demo_World", DemoWorldServer.demoWorldSettings);
      }

      if (button.id == 12) {
         ISaveFormat var2 = this.mc.getSaveLoader();
         WorldInfo var3 = var2.getWorldInfo("Demo_World");
         if (var3 != null) {
            GuiYesNo var4 = GuiSelectWorld.func_152129_a(this, var3.getWorldName(), 12);
            this.mc.displayGuiScreen(var4);
         }
      }
   }

   private void switchToRealms() {
      RealmsBridge var1 = new RealmsBridge();
      var1.switchToRealms(this);
   }

   @Override
   public void confirmClicked(boolean result, int id) {
      if (result && id == 12) {
         ISaveFormat var6 = this.mc.getSaveLoader();
         var6.flushCache();
         var6.deleteWorldDirectory("Demo_World");
         this.mc.displayGuiScreen(this);
      } else if (id == 13) {
         if (result) {
            try {
               Class var3 = Class.forName("java.awt.Desktop");
               Object var4 = var3.getMethod("getDesktop").invoke(null);
               var3.getMethod("browse", URI.class).invoke(var4, new URI(this.field_104024_v));
            } catch (Throwable var5) {
               logger.error("Couldn't open link", var5);
            }
         }

         this.mc.displayGuiScreen(this);
      }
   }

   private void drawPanorama(int var1, int var2, float var3) {
      Tessellator var4 = Tessellator.instance;
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDisable(2884);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      byte var5 = 8;

      for (int var6 = 0; var6 < var5 * var5; var6++) {
         GL11.glPushMatrix();
         float var7 = ((float)(var6 % var5) / (float)var5 - 0.5F) / 64.0F;
         float var8 = ((float)(var6 / var5) / (float)var5 - 0.5F) / 64.0F;
         float var9 = 0.0F;
         GL11.glTranslatef(var7, var8, var9);
         GL11.glRotatef(MathHelper.sin(((float)this.panoramaTimer + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-((float)this.panoramaTimer + var3) * 0.055882353F * 1.7894737F, 0.0F, 1.0F, 0.0F);

         for (int var10 = 0; var10 < 6; var10++) {
            GL11.glPushMatrix();
            if (var10 == 1) {
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var10 == 2) {
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var10 == 3) {
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var10 == 4) {
               GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var10 == 5) {
               GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            this.mc.getTextureManager().bindTexture(titlePanoramaPaths[var10]);
            var4.startDrawingQuads();
            var4.setColorRGBA_I(16777215, 255 / (var6 + 1));
            float var11 = 0.0F;
            var4.addVertexWithUV(-1.0, -1.0, 1.0, (double)(0.0F + var11), (double)(0.0F + var11));
            var4.addVertexWithUV(1.0, -1.0, 1.0, (double)(1.0F - var11), (double)(0.0F + var11));
            var4.addVertexWithUV(1.0, 1.0, 1.0, (double)(1.0F - var11), (double)(1.0F - var11));
            var4.addVertexWithUV(-1.0, 1.0, 1.0, (double)(0.0F + var11), (double)(1.0F - var11));
            var4.draw();
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
         GL11.glColorMask(true, true, true, false);
      }

      var4.setTranslation(0.0, 0.0, 0.0);
      GL11.glColorMask(true, true, true, true);
      GL11.glMatrixMode(5889);
      GL11.glPopMatrix();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glEnable(2884);
      GL11.glEnable(2929);
   }

   private void rotateAndBlurSkybox(float var1) {
      this.mc.getTextureManager().bindTexture(this.resourceLocation);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColorMask(true, true, true, false);
      Tessellator var2 = Tessellator.instance;
      var2.startDrawingQuads();
      GL11.glDisable(3008);
      byte var3 = 3;

      for (int var4 = 0; var4 < var3; var4++) {
         var2.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F / (float)(var4 + 1));
         int var5 = this.width;
         int var6 = this.height;
         float var7 = (float)(var4 - var3 / 2) / 256.0F;
         var2.addVertexWithUV((double)var5, (double)var6, (double)zLevel, (double)(0.0F + var7), 1.0);
         var2.addVertexWithUV((double)var5, 0.0, (double)zLevel, (double)(1.0F + var7), 1.0);
         var2.addVertexWithUV(0.0, 0.0, (double)zLevel, (double)(1.0F + var7), 0.0);
         var2.addVertexWithUV(0.0, (double)var6, (double)zLevel, (double)(0.0F + var7), 0.0);
      }

      var2.draw();
      GL11.glEnable(3008);
      GL11.glColorMask(true, true, true, true);
   }

   private void renderSkybox(int var1, int var2, float var3) {
      // Astatine answers GL_VERSION with "Vulkan 1.3.x (Astatine)" and implements the LWJGL2
      // OpenGL API on top of Vulkan. Its default-framebuffer copy (glCopyTexSubImage2D) does not
      // produce a sampleable texture, which leaves the blurred panorama quad empty and the menu
      // showing the previous frame. Use the normal menu backdrop there instead; a real OpenGL
      // context keeps the vanilla panorama.
      if (com.cheatbreaker.client.custom.AngelicaRendererIntegration.isAstatineActive()) {
         com.cheatbreaker.client.custom.AngelicaRendererIntegration.drawMenuBackdrop(this.width, this.height);
         return;
      }
      this.mc.getFramebuffer().unbindFramebuffer();
      GL11.glViewport(0, 0, 256, 256);
      this.drawPanorama(var1, var2, var3);
      this.rotateAndBlurSkybox(var3);
      this.rotateAndBlurSkybox(var3);
      this.rotateAndBlurSkybox(var3);
      this.rotateAndBlurSkybox(var3);
      this.rotateAndBlurSkybox(var3);
      this.rotateAndBlurSkybox(var3);
      this.rotateAndBlurSkybox(var3);
      this.mc.getFramebuffer().bindFramebuffer(true);
      GL11.glViewport(0, 0, this.mc.field_739, this.mc.field_740);
      Tessellator var4 = Tessellator.instance;
      var4.startDrawingQuads();
      float var5 = this.width > this.height ? 120.0F / (float)this.width : 120.0F / (float)this.height;
      float var6 = (float)this.height * var5 / 256.0F;
      float var7 = (float)this.width * var5 / 256.0F;
      var4.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
      int var8 = this.width;
      int var9 = this.height;
      var4.addVertexWithUV(0.0, (double)var9, (double)zLevel, (double)(0.5F - var6), (double)(0.5F + var7));
      var4.addVertexWithUV((double)var8, (double)var9, (double)zLevel, (double)(0.5F - var6), (double)(0.5F - var7));
      var4.addVertexWithUV((double)var8, 0.0, (double)zLevel, (double)(0.5F + var6), (double)(0.5F - var7));
      var4.addVertexWithUV(0.0, 0.0, (double)zLevel, (double)(0.5F + var6), (double)(0.5F + var7));
      var4.draw();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      GL11.glDisable(3008);
      this.renderSkybox(mouseX, mouseY, partialTicks);
      GL11.glEnable(3008);
      Tessellator var4 = Tessellator.instance;
      short var5 = 274;
      int var6 = this.width / 2 - var5 / 2;
      boolean var7 = true;
      drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, -2130706433, 16777215);
      drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, 0, Integer.MIN_VALUE);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)(this.width / 2 - 40), (float)(this.height / 4 - 40), 0.0F);
      byte var8 = 40;
      GL11.glTranslatef((float)var8, (float)var8, (float)var8);
      GL11.glRotatef(this.field_838, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef((float)(-var8), (float)(-var8), (float)(-var8));
      RenderUtil.drawIcon(this.resourceLocation2, (float)var8, 0.0F, 0.0F);
      GL11.glPopMatrix();
      RenderUtil.drawIcon(this.field_110351_G, 40.0F, (float)(this.width / 2 - 40), (float)(this.height / 4 - 38));
      var4.setColorOpaque_I(-1);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)(this.width / 2 + 90), 70.0F, 0.0F);
      GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
      float var9 = 1.8F
         - MathHelper.abs(MathHelper.sin((float)(Minecraft.getSystemTime() % 1000L) / 1000.0F * 3.998391F * 0.78571427F * 2.0F) * 0.09589041F * 1.0428572F);
      var9 = var9 * 100.0F / (float)(this.fontRendererObj.getStringWidth(this.splashText) + 32);
      GL11.glScalef(var9, var9, var9);
      GL11.glPopMatrix();
      String var10 = "Yuki 1.7.10 Dev";
      this.drawString(this.fontRendererObj, var10, 2, this.height - 10, -1);
      String var11 = "Copyright Mojang AB. Do not distribute!";
      this.drawString(this.fontRendererObj, var11, this.width - this.fontRendererObj.getStringWidth(var11) - 2, this.height - 10, -1);
      if (this.field_92025_p != null && this.field_92025_p.length() > 0) {
         drawRect(
            (float)(this.field_92019_w - 2), (float)(this.field_92024_r - 2), (float)(this.field_92023_s + 2), (float)(this.field_92022_t - 1), 1428160512
         );
         this.drawString(this.fontRendererObj, this.field_92025_p, this.field_92019_w, this.field_92024_r, -1);
         this.drawString(this.fontRendererObj, this.field_146972_A, (this.width - this.field_92021_u) / 2, this.buttonList.get(0).yPosition - 12, -1);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      Object var5 = this.field_104025_t;
      Object var6 = this.field_104025_t;
      synchronized (this.field_104025_t) {
         if (this.field_92025_p.length() > 0
            && mouseX >= this.field_92019_w
            && mouseX <= this.field_92023_s
            && mouseY >= this.field_92024_r
            && mouseY <= this.field_92022_t) {
            GuiConfirmOpenLink var7 = new GuiConfirmOpenLink(this, this.field_104024_v, 13, true);
            var7.disableSecurityWarning();
            this.mc.displayGuiScreen(var7);
         }
      }
   }
}
