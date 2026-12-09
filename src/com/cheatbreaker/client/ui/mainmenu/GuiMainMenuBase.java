package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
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

public class GuiMainMenuBase extends GuiScreen implements GuiYesNoCallback {
   private static final Logger logger = LogManager.getLogger();
   private static final Random random = new Random();
   private float field_94;
   private String string;
   private GuiButton guiButton;
   private static int field_97;
   private DynamicTexture dynamicTexture;
   private final Object object = new Object();
   private String string2;
   private String string3;
   private String string4;
   private static final ResourceLocation resourceLocation3 = new ResourceLocation("texts/splashes.txt");
   private static final ResourceLocation resourceLocation4 = new ResourceLocation("textures/gui/title/minecraft.png");
   private static final ResourceLocation[] resourceLocationArray = new ResourceLocation[]{
      new ResourceLocation("textures/gui/title/background/panorama_0.png"),
      new ResourceLocation("textures/gui/title/background/panorama_1.png"),
      new ResourceLocation("textures/gui/title/background/panorama_2.png"),
      new ResourceLocation("textures/gui/title/background/panorama_3.png"),
      new ResourceLocation("textures/gui/title/background/panorama_4.png"),
      new ResourceLocation("textures/gui/title/background/panorama_5.png")
   };
   public static final String string5 = "Please click " + EnumChatFormatting.UNDERLINE + "here" + EnumChatFormatting.RESET + " for more information.";
   private int field_107;
   private int field_108;
   private int field_109;
   private int field_110;
   private int field_111;
   private int field_112;
   private ResourceLocation resourceLocation5;
   private List list2;
   private AccountLoginButton accountLoginButton;
   private boolean field_116 = false;

   public GuiMainMenuBase() {
      this.string3 = string5;
      this.string = "missingno";
      this.list2 = new ArrayList();
      BufferedReader var1 = null;

      try {
         ArrayList var2 = new ArrayList();
         var1 = new BufferedReader(
            new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(resourceLocation3).getInputStream(), Charsets.UTF_8)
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
               this.string = (String)var2.get(random.nextInt(var2.size()));
            } while (this.string.hashCode() == 125780783);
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

      this.field_94 = random.nextFloat();
      this.string2 = "";
      if (!GLContext.getCapabilities().OpenGL20 && !OpenGlHelper.func_153193_b()) {
         this.string2 = I18n.format("title.oldgl1");
         this.string3 = I18n.format("title.oldgl2");
         this.string4 = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
      }
   }

   @Override
   public void updateScreen() {
      field_97++;
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void keyTyped(char var1, int var2) {
      this.mc.dispatchKeypresses();
      if (var2 == 1) {
         this.mc.displayGuiScreen(new GuiMainMenu());
      }
   }

   @Override
   public void s_() {
      this.dynamicTexture = new DynamicTexture(256, 256);
      this.resourceLocation5 = this.mc.getTextureManager().getDynamicTextureLocation("background", this.dynamicTexture);
      Calendar var1 = Calendar.getInstance();
      var1.setTime(new Date());
      this.buttonList.add(new MainMenuButton(0, 45, 0, 50, 25, "OPTIONS", false));
      this.buttonList.add(new MainMenuButton(5, 95, 0, 50, 25, "LANGUAGE", false));
      this.buttonList.add(new MainMenuButton(66, 145, 0, 65, 25, "COSMETICS", false));
      this.buttonList.add(new MainMenuIconButton(4, new ResourceLocation("client/icons/exit-64.png"), this.width - 65, 0, 65, 25, "EXIT", false));
      File var2 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "launcher_profiles.json");
      ArrayList var3 = new ArrayList();
      if (var2.exists()) {
         try {
            FileReader var4 = new FileReader(var2);
            JsonParser var5 = new JsonParser();
            JsonElement var6 = var5.parse(var4);
            String var7 = "";

            for (Entry var9 : var6.getAsJsonObject().entrySet()) {
               if (((String)var9.getKey()).equalsIgnoreCase("clientToken")) {
                  var7 = ((JsonElement)var9.getValue()).getAsString();
               }

               if (((String)var9.getKey()).equalsIgnoreCase("authenticationDatabase")) {
                  for (Entry var11 : ((JsonElement)var9.getValue()).getAsJsonObject().entrySet()) {
                     HashMap var12 = new HashMap();
                     var12.put("clientToken", var7);

                     for (Entry var14 : ((JsonElement)var11.getValue()).getAsJsonObject().entrySet()) {
                        if (((String)var14.getKey()).equalsIgnoreCase("profiles")) {
                           for (Entry var16 : ((JsonElement)var14.getValue()).getAsJsonObject().entrySet()) {
                              var12.put("uuid", var16.getKey());

                              for (Entry var18 : ((JsonElement)var16.getValue()).getAsJsonObject().entrySet()) {
                                 var12.put("displayName", ((JsonElement)var18.getValue()).getAsString());
                              }
                           }
                        } else if (((String)var14.getKey()).equalsIgnoreCase("username")
                           || ((String)var14.getKey()).equalsIgnoreCase("displayName")
                           || ((String)var14.getKey()).equalsIgnoreCase("uuid")
                           || ((String)var14.getKey()).equalsIgnoreCase("accessToken")) {
                           var12.put(var14.getKey(), ((JsonElement)var14.getValue()).getAsString());
                        }
                     }

                     var3.add(var12);
                  }
               }
            }
         } catch (Exception var21) {
            var21.printStackTrace();
         }
      }

      this.accountLoginButton = null;
      this.list2.clear();
      int var22 = 0;

      for (Map var25 : (Iterable<Map>)(Iterable)var3) {
         String var27 = (String)var25.get("displayName");
         AccountLoginButton var29 = new AccountLoginButton(50, var25, this.width - 200, var22 * 25, 130, 25);
         this.list2.add(var29);
         if (this.mc.getSession() != null && var27.equalsIgnoreCase(this.mc.getSession().getUsername())) {
            this.accountLoginButton = var29;
            if (var22 != 0) {
               AccountLoginButton var30 = (AccountLoginButton)this.list2.get(0);
               var30.yPosition = var22 * 25;
               this.accountLoginButton.yPosition = 0;
            }
         }

         var22++;
      }

      if (this.accountLoginButton == null && !this.list2.isEmpty()) {
         this.accountLoginButton = (AccountLoginButton)this.list2.get(0);
      }

      Object var26 = this.object;
      synchronized (this.object) {
         this.field_108 = this.fontRendererObj.getStringWidth(this.string2);
         this.field_107 = this.fontRendererObj.getStringWidth(this.string3);
         int var28 = Math.max(this.field_108, this.field_107);
         this.field_109 = (this.width - var28) / 2;
         this.field_110 = this.buttonList.get(0).yPosition - 24;
         this.field_111 = this.field_109 + var28;
         this.field_112 = this.field_110 + 24;
      }
   }

   public void method_436(int var1, int var2) {
      this.buttonList.add(new MainMenuButton(1, this.width / 2 - 65, var1 + 24, 130, 24, I18n.format("menu.singleplayer")));
      this.buttonList.add(new MainMenuButton(2, this.width / 2 - 65, var1 + 52, 130, 24, I18n.format("menu.multiplayer")));
   }

   @Override
   public void actionPerformed(GuiButton var1) {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
      }

      if (var1.id == 5) {
         this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
      }

      if (var1.id == 66) {
         this.mc.displayGuiScreen(new CosmeticsMenu());
      }

      if (var1.id == 1) {
         this.mc.displayGuiScreen(new GuiSelectWorld(this));
      }

      if (var1.id == 2) {
         this.mc.displayGuiScreen(new GuiMultiplayer(this));
      }

      if (var1.id == 14) {
         this.method_431();
      }

      if (var1.id == 4) {
         this.mc.shutdown();
      }

      if (var1.id == 11) {
         this.mc.launchIntegratedServer("Demo_World", "Demo_World", DemoWorldServer.demoWorldSettings);
      }

      if (var1.id == 12) {
         ISaveFormat var2 = this.mc.getSaveLoader();
         WorldInfo var3 = var2.getWorldInfo("Demo_World");
         if (var3 != null) {
            GuiYesNo var4 = GuiSelectWorld.func_152129_a(this, var3.getWorldName(), 12);
            this.mc.displayGuiScreen(var4);
         }
      }
   }

   private void method_431() {
      RealmsBridge var1 = new RealmsBridge();
      var1.switchToRealms(this);
   }

   @Override
   public void confirmClicked(boolean var1, int var2) {
      if (var1 && var2 == 12) {
         ISaveFormat var6 = this.mc.getSaveLoader();
         var6.flushCache();
         var6.deleteWorldDirectory("Demo_World");
         this.mc.displayGuiScreen(this);
      } else if (var2 == 13) {
         if (var1) {
            try {
               Class var3 = Class.forName("java.awt.Desktop");
               Object var4 = var3.getMethod("getDesktop").invoke(null);
               var3.getMethod("browse", URI.class).invoke(var4, new URI(this.string4));
            } catch (Throwable var5) {
               logger.error("Couldn't open link", var5);
            }
         }

         this.mc.displayGuiScreen(this);
      }
   }

   private void method_434(int var1, int var2, float var3) {
      Tessellator var4 = Tessellator.instance;
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      Project.gluPerspective((float)120, 1.0F, 0.026190476F * 1.9090909F, (float)10);
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glRotatef((float)180, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef((float)90, 0.0F, 0.0F, 1.0F);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDisable(2884);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      byte var5 = 8;

      for (int var6 = 0; var6 < var5 * var5; var6++) {
         GL11.glPushMatrix();
         float var7 = ((float)(var6 % var5) / (float)var5 - 0.2840909F * 1.76F) / (float)64;
         float var8 = ((float)(var6 / var5) / (float)var5 - 0.6666667F * 0.75F) / (float)64;
         float var9 = 0.0F;
         GL11.glTranslatef(var7, var8, var9);
         GL11.glRotatef(MathHelper.sin(((float)field_97 + var3) / (float)400) * (float)25 + (float)20, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-((float)field_97 + var3) * 0.10666667F * 0.9375F, 0.0F, 1.0F, 0.0F);

         for (int var10 = 0; var10 < 6; var10++) {
            GL11.glPushMatrix();
            if (var10 == 1) {
               GL11.glRotatef((float)90, 0.0F, 1.0F, 0.0F);
            }

            if (var10 == 2) {
               GL11.glRotatef((float)180, 0.0F, 1.0F, 0.0F);
            }

            if (var10 == 3) {
               GL11.glRotatef((float)-90, 0.0F, 1.0F, 0.0F);
            }

            if (var10 == 4) {
               GL11.glRotatef((float)90, 1.0F, 0.0F, 0.0F);
            }

            if (var10 == 5) {
               GL11.glRotatef((float)-90, 1.0F, 0.0F, 0.0F);
            }

            this.mc.getTextureManager().bindTexture(resourceLocationArray[var10]);
            var4.startDrawingQuads();
            var4.setColorRGBA_I(8421504, 255 / (var6 + 1));
            float var11 = 0.0F;
            var4.addVertexWithUV((double)-1, (double)-1, 1.0, (double)(0.0F + var11), (double)(0.0F + var11));
            var4.addVertexWithUV(1.0, (double)-1, 1.0, (double)(1.0F - var11), (double)(0.0F + var11));
            var4.addVertexWithUV(1.0, 1.0, 1.0, (double)(1.0F - var11), (double)(1.0F - var11));
            var4.addVertexWithUV((double)-1, 1.0, 1.0, (double)(0.0F + var11), (double)(1.0F - var11));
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

   private void method_435(float var1) {
      this.mc.getTextureManager().bindTexture(this.resourceLocation5);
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
         float var7 = (float)(var4 - var3 / 2) / (float)256;
         var2.addVertexWithUV((double)var5, (double)var6, (double)zLevel, (double)(0.0F + var7), 1.0);
         var2.addVertexWithUV((double)var5, 0.0, (double)zLevel, (double)(1.0F + var7), 1.0);
         var2.addVertexWithUV(0.0, 0.0, (double)zLevel, (double)(1.0F + var7), 0.0);
         var2.addVertexWithUV(0.0, (double)var6, (double)zLevel, (double)(0.0F + var7), 0.0);
      }

      var2.draw();
      GL11.glEnable(3008);
      GL11.glColorMask(true, true, true, true);
   }

   private void method_432(int var1, int var2, float var3) {
      this.mc.getFramebuffer().unbindFramebuffer();
      GL11.glViewport(0, 0, 256, 256);
      this.method_434(var1, var2, var3);
      this.method_435(var3);
       this.method_435(var3);
       this.method_435(var3);
      GL11.glViewport(0, 0, this.mc.field_739, this.mc.field_740);
      Tessellator var4 = Tessellator.instance;
      var4.startDrawingQuads();
      float var5 = this.width > this.height ? (float)120 / (float)this.width : (float)120 / (float)this.height;
      float var6 = (float)this.height * var5 / (float)256;
      float var7 = (float)this.width * var5 / (float)256;
      var4.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
      int var8 = this.width;
      int var9 = this.height;
      var4.addVertexWithUV(0.0, (double)var9, (double)zLevel, (double)(0.021052632F * 23.75F - var6), (double)(2.0666666F * 0.24193549F + var7));
      var4.addVertexWithUV((double)var8, (double)var9, (double)zLevel, (double)(24.5F * 0.020408163F - var6), (double)(0.12962963F * 3.857143F - var7));
      var4.addVertexWithUV((double)var8, 0.0, (double)zLevel, (double)(1.1315789F * 0.44186047F + var6), (double)(11.5F * 0.04347826F - var7));
      var4.addVertexWithUV(0.0, 0.0, (double)zLevel, (double)(0.050847456F * 9.833334F + var6), (double)(0.45918366F * 1.0888889F + var7));
      var4.draw();
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      GL11.glDisable(3008);
      this.method_432(var1, var2, var3);
      GL11.glEnable(3008);
      short var4 = 274;
      int var5 = this.width / 2 - var4 / 2;
      byte var6 = 30;
      drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, -2147483648, 1073741824);
      Gui.drawRect(0.0F, 0.0F, (float)this.width, (float)25, -819846622);
      String var7 = "Yuki Dev (" + CheatBreaker.method_333() + "/" + CheatBreaker.method_351() + ")";
      this.drawString(this.fontRendererObj, var7, 2, this.height - 10, -1);
      String var8 = "Copyright Mojang AB. Do not distribute!";
      this.drawString(this.fontRendererObj, var8, this.width - this.fontRendererObj.getStringWidth(var8) - 2, this.height - 10, -1);
      if (this.string2 != null && this.string2.length() > 0) {
         drawRect((float)(this.field_109 - 2), (float)(this.field_110 - 2), (float)(this.field_111 + 2), (float)(this.field_112 - 1), 1428160512);
         this.drawString(this.fontRendererObj, this.string2, this.field_109, this.field_110, -1);
         this.drawString(this.fontRendererObj, this.string3, (this.width - this.field_107) / 2, this.buttonList.get(0).yPosition - 12, -1);
      }

      GL11.glPushMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var9 = (float)30;
      float var10 = (float)15;
      float var11 = 0.0F;
      float var12 = 0.0F;
      float var13 = (float)10;
      float var14 = (float)5;
      GL11.glEnable(3042);
      this.mc.renderEngine.bindTexture(new ResourceLocation("client/icons/cb.png"));
      GL11.glBegin(7);
      GL11.glTexCoord2d((double)(var11 / (float)5), (double)(var12 / (float)5));
      GL11.glVertex2d((double)var13, (double)var14);
      GL11.glTexCoord2d((double)(var11 / (float)5), (double)((var12 + (float)5) / (float)5));
      GL11.glVertex2d((double)var13, (double)(var14 + var10));
      GL11.glTexCoord2d((double)((var11 + (float)5) / (float)5), (double)((var12 + (float)5) / (float)5));
      GL11.glVertex2d((double)(var13 + var9), (double)(var14 + var10));
      GL11.glTexCoord2d((double)((var11 + (float)5) / (float)5), (double)(var12 / (float)5));
      GL11.glVertex2d((double)(var13 + var9), (double)var14);
      GL11.glEnd();
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public void method_433(int var1, int var2) {
      for (int var3 = 0; var3 < this.buttonList.size(); var3++) {
         this.buttonList.get(var3).drawButton(this.mc, var1, var2);
      }

      for (int var8 = 0; var8 < this.labelList.size(); var8++) {
         ((GuiLabel)this.labelList.get(var8)).drawLabel(this.mc, var1, var2);
      }

      if (this.accountLoginButton != null) {
         if (!this.field_116) {
            this.field_116 = var1 > this.accountLoginButton.xPosition
               && var1 < this.accountLoginButton.xPosition + this.accountLoginButton.getWidth()
               && var2 > this.accountLoginButton.yPosition
               && var2 < this.accountLoginButton.yPosition + this.accountLoginButton.getHeight();
         } else {
            this.field_116 = var1 > this.accountLoginButton.xPosition
               && var1 < this.accountLoginButton.xPosition + this.accountLoginButton.getWidth()
               && var2 > this.accountLoginButton.yPosition
               && var2 < this.accountLoginButton.yPosition + 25 * this.list2.size();
         }

         this.accountLoginButton.drawButton(this.mc, var1, var2);
         if (this.field_116) {
            int var4 = this.list2.size();
            int var5 = this.accountLoginButton.getHeight();

            for (int var6 = 0; var6 < var4; var6++) {
               AccountLoginButton var7 = (AccountLoginButton)this.list2.get(var6);
               if (var7 != this.accountLoginButton) {
                  var7.drawButton(this.mc, var1, var2);
               }

               var5 += var7.getHeight();
            }
         }
      }
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      Object var4 = this.object;
      if (var1 <= 45 && var2 <= 25) {
         this.mc.displayGuiScreen(new GuiMainMenu());
      }

      if (this.field_116) {
         int var5 = this.list2.size();
         int var6 = this.accountLoginButton.getHeight();

         for (int var7 = 0; var7 < var5; var7++) {
            AccountLoginButton var8 = (AccountLoginButton)this.list2.get(var7);
            if (var8 != this.accountLoginButton && var1 < var8.xPosition + var8.getWidth() && var2 > var8.yPosition && var2 < var8.yPosition + var8.getHeight()
               )
             {
               if (var8.method_281() && var8 != this.accountLoginButton) {
                  this.accountLoginButton.yPosition = var8.yPosition;
                  var8.yPosition = 0;
                  this.accountLoginButton = var8;
               }
               break;
            }

            var6 += var8.getHeight();
         }
      }

      synchronized (this.object) {
         if (this.string2.length() > 0 && var1 >= this.field_109 && var1 <= this.field_111 && var2 >= this.field_110 && var2 <= this.field_112) {
            GuiConfirmOpenLink var12 = new GuiConfirmOpenLink(this, this.string4, 13, true);
            var12.disableSecurityWarning();
            this.mc.displayGuiScreen(var12);
         }
      }
   }
}
