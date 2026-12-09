package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.AbstractGui;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.mainmenu.cosmetics.GuiCosmetics;
import com.cheatbreaker.client.ui.mainmenu.element.IconButtonElement;
import com.cheatbreaker.client.ui.mainmenu.element.TextButtonElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.base.Charsets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.authlib.Agent;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

public class MainMenuBase extends AbstractGui {
   private final ResourceLocation resourceLocation3 = new ResourceLocation("client/logo_42.png");
   private DynamicTexture dynamicTexture;
   private ResourceLocation logo;
   private static int field_289 = 4100;
   private final IconButtonElement languageButton = new IconButtonElement(new ResourceLocation("client/icons/delete-64.png"));
   private final IconButtonElement exitButton = new IconButtonElement(6.0F, new ResourceLocation("client/icons/globe-24.png"));
   private final AccountList accountList;
   private final TextButtonElement optionsButton = new TextButtonElement("OPTIONS");
   private final TextButtonElement changelogButton = new TextButtonElement("CHANGELOG");
   private final TextButtonElement languageTextButton = new TextButtonElement("LANGUAGE");
   private final TextButtonElement cosmeticsButton = new TextButtonElement("COSMETICS");
   private final ColorFade colorFade3 = new ColorFade(251658240, -16777216);
   private final ResourceLocation[] resourceLocationArray = new ResourceLocation[]{
      new ResourceLocation("textures/gui/title/background/panorama_0.png"),
      new ResourceLocation("textures/gui/title/background/panorama_1.png"),
      new ResourceLocation("textures/gui/title/background/panorama_2.png"),
      new ResourceLocation("textures/gui/title/background/panorama_3.png"),
      new ResourceLocation("textures/gui/title/background/panorama_4.png"),
      new ResourceLocation("textures/gui/title/background/panorama_5.png")
   };
   private File launcherAccounts = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "launcher_profiles.json");
   private File mcDirAccountsFile = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "launcher_accounts.json");
   private File multimcAccountsFile = new File(
      StringUtils.substringBefore(Minecraft.getMinecraft().mcDataDir.toString(), File.separator + "instances") + File.separator + "accounts.json"
   );
   private List<Account> accountsList = new ArrayList<>();
   private float accountButtonWidth;
   public String clientToken = "";

   public MainMenuBase() {
      this.accountButtonWidth = (float)ClientRef.cb.robotoRegular13px.getStringWidth(Minecraft.getMinecraft().getSession().getUsername());
      String var10004 = Minecraft.getMinecraft().getSession().getUsername();
      this.accountList = new AccountList(
         this, var10004, ClientRef.cb.getHeadLocation(Minecraft.getMinecraft().getSession().getUsername(), Minecraft.getMinecraft().getSession().getPlayerID())
      );
      this.loadUpdatedAccounts();
   }

   private void loadUpdatedAccounts() {
      Minecraft mc = Minecraft.getMinecraft();
      ArrayList<HashMap<String, String>> var2 = new ArrayList<>();
      if (this.mcDirAccountsFile.exists()) {
         try {
            FileReader launcherProfiles = new FileReader(this.mcDirAccountsFile);
            JsonParser parser = new JsonParser();
            JsonElement elements = parser.parse(launcherProfiles);
            Iterator<Entry<String, JsonElement>> iterator = elements.getAsJsonObject().entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<String, JsonElement> entry = iterator.next();

               for (Entry<String, JsonElement> var4 : entry.getValue().getAsJsonObject().entrySet()) {
                  HashMap<String, String> var5 = new HashMap<>();

                  for (Entry<String, JsonElement> var7 : var4.getValue().getAsJsonObject().entrySet()) {
                     if (var7.getKey().equalsIgnoreCase("minecraftProfile")) {
                        for (Entry<String, JsonElement> o1 : var7.getValue().getAsJsonObject().entrySet()) {
                           if (o1.getKey().equals("id")) {
                              var5.put("uuid", o1.getValue().getAsString());
                           }

                           if (o1.getKey().equals("name")) {
                              var5.put("displayName", o1.getValue().getAsString());
                           }
                        }
                     } else if (var7.getKey().equalsIgnoreCase("username")
                        || var7.getKey().equalsIgnoreCase("name")
                        || var7.getKey().equalsIgnoreCase("id")
                        || var7.getKey().equalsIgnoreCase("accessToken")) {
                        var5.put(var7.getKey(), var7.getValue().getAsString());
                     }
                  }

                  var2.add(var5);
               }

               while (iterator.hasNext()) {
                  Object o2 = iterator.next();
                  Entry var10 = (Entry)o2;
                  if (var10.getKey().equals("mojangClientToken")) {
                     JsonPrimitive clientTokenPrim = (JsonPrimitive)var10.getValue();
                     this.clientToken = clientTokenPrim.getAsString();
                  }
               }
            }
         } catch (Exception var15) {
         }
      }

      this.accountsList.clear();
      this.accountButtonWidth = (float)ClientRef.cb.robotoRegular13px.getStringWidth(Minecraft.getMinecraft().getSession().getUsername());

      for (Map<String, String> var11 : var2) {
         String var21 = var11.get("displayName");
         Account var22 = new Account(var11.get("username"), this.clientToken, var11.get("accessToken"), var11.get("displayName"), var11.get("uuid"));
         this.accountsList.add(var22);
         float var13 = (float)ClientRef.cb.robotoRegular13px.getStringWidth(var22.getDisplayName());
         if (var13 > this.accountButtonWidth) {
            this.accountButtonWidth = var13;
         }

         if (mc.getSession() != null && var21 != null
            && var21.replaceAll("\u00a7.", "").equalsIgnoreCase(mc.getSession().getUsername())) {
            this.accountList.method_657(var22.getDisplayName());
            this.accountList.method_656(ClientRef.cb.getHeadLocation(var22.getDisplayName(), var22.getDisplayName()));
            this.updateAccountButtonSize();
         }
      }
   }

   private void loadAccounts() {
      Minecraft mc = Minecraft.getMinecraft();
      ArrayList var2 = new ArrayList();
      if (this.mcDirAccountsFile.exists()) {
         try {
            FileReader launcherProfiles = new FileReader(this.mcDirAccountsFile);
            JsonParser parser = new JsonParser();
            JsonElement elements = parser.parse(launcherProfiles);
            Iterator<Entry<String, JsonElement>> iterator = elements.getAsJsonObject().entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<String, JsonElement> entry = iterator.next();

               for (Entry<String, JsonElement> var4 : entry.getValue().getAsJsonObject().entrySet()) {
                  HashMap var5 = new HashMap();

                  for (Entry<String, JsonElement> var7 : var4.getValue().getAsJsonObject().entrySet()) {
                     if (var7.getKey().equalsIgnoreCase("minecraftProfile")) {
                        for (Entry<String, JsonElement> o1 : var7.getValue().getAsJsonObject().entrySet()) {
                           if (o1.getKey().equals("id")) {
                              var5.put("uuid", o1.getValue());
                           }

                           if (o1.getKey().equals("name")) {
                              var5.put("displayName", o1.getValue());
                           }
                        }
                     } else if (var7.getKey().equalsIgnoreCase("username")
                        || var7.getKey().equalsIgnoreCase("name")
                        || var7.getKey().equalsIgnoreCase("id")
                        || var7.getKey().equalsIgnoreCase("accessToken")) {
                        var5.put(var7.getKey(), var7.getValue().getAsString());
                     }
                  }

                  var2.add(var5);
               }

               while (iterator.hasNext()) {
                  Object o2 = iterator.next();
                  Entry var10 = (Entry)o2;
                  if (var10.getKey().equals("mojangClientToken")) {
                     JsonPrimitive clientTokenPrim = (JsonPrimitive)var10.getValue();
                     this.clientToken = clientTokenPrim.getAsString();
                  }
               }
            }
         } catch (Exception var16) {
         }
      }

      if (this.multimcAccountsFile.exists()) {
         try {
            FileReader launcherProfiles = new FileReader(this.multimcAccountsFile);
            JsonParser parser = new JsonParser();
            JsonElement elements = parser.parse(launcherProfiles);
            Iterator<Entry<String, JsonElement>> iterator = elements.getAsJsonObject().entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<String, JsonElement> entry = iterator.next();

               for (Entry<String, JsonElement> var4 : entry.getValue().getAsJsonObject().entrySet()) {
                  HashMap var5 = new HashMap();

                  for (Entry<String, JsonElement> var7x : var4.getValue().getAsJsonObject().entrySet()) {
                     if (var7x.getKey().equalsIgnoreCase("profiles")) {
                        for (Entry<String, JsonElement> o1 : var7x.getValue().getAsJsonObject().entrySet()) {
                           if (o1.getKey().equals("id")) {
                              var5.put("uuid", o1.getValue());
                           }

                           if (o1.getKey().equals("name")) {
                              var5.put("displayName", o1.getValue());
                           }
                        }
                     } else if (var7x.getKey().equalsIgnoreCase("username")
                        || var7x.getKey().equalsIgnoreCase("name")
                        || var7x.getKey().equalsIgnoreCase("id")
                        || var7x.getKey().equalsIgnoreCase("accessToken")) {
                        var5.put(var7x.getKey(), var7x.getValue().getAsString());
                     }
                  }

                  var2.add(var5);
               }

               while (iterator.hasNext()) {
                  Object o2 = iterator.next();
                  Entry var10 = (Entry)o2;
                  if (var10.getKey().equals("clientToken")) {
                     JsonPrimitive clientTokenPrim = (JsonPrimitive)var10.getValue();
                     this.clientToken = clientTokenPrim.getAsString();
                  }
               }
            }
         } catch (Exception var15) {
         }
      }

      this.accountsList.clear();
      this.accountButtonWidth = (float)ClientRef.cb.robotoRegular13px.getStringWidth(Minecraft.getMinecraft().getSession().getUsername());

      for (Object aVar2 : var2) {
         Map var11 = (Map)aVar2;
         JsonPrimitive displayNamePrim = (JsonPrimitive)var11.get("displayName");
         String usernamePrim = (String)var11.get("username");
         String accessTokenPrim = (String)var11.get("accessToken");
         JsonPrimitive uuidTokenPrim = (JsonPrimitive)var11.get("uuid");
         String clientToken = displayNamePrim.getAsString();
         Account var12;
         this.accountsList
            .add(var12 = new Account(usernamePrim, this.clientToken, accessTokenPrim, displayNamePrim.getAsString(), uuidTokenPrim.getAsString()));
         float var13 = (float)ClientRef.cb.robotoRegular13px.getStringWidth(var12.getDisplayName());
         if (var13 > this.accountButtonWidth) {
            this.accountButtonWidth = var13;
         }

         if (mc.getSession() != null && clientToken.equalsIgnoreCase(mc.getSession().getUsername())) {
            this.accountList.method_657(var12.getDisplayName());
            this.accountList.method_656(ClientRef.cb.getHeadLocation(var12.getDisplayName(), var12.getDisplayName()));
            this.updateAccountButtonSize();
         }
      }
   }

   @Override
   public void a_() {
      super.a_();
      if (this.accountList != null) {
         this.accountList.handleElementMouse();
      }
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      field_289++;
   }

   @Override
   public void s_() {
      super.s_();
      this.dynamicTexture = new DynamicTexture(256, 256);
      this.logo = this.mc.getTextureManager().getDynamicTextureLocation("background", this.dynamicTexture);
      this.optionsButton.setElementSize(124.0F, 6.0F, 42.0F, 20.0F);
      this.cosmeticsButton.setElementSize(167.0F, 6.0F, 48.0F, 20.0F);
      this.languageButton.setElementSize(this.getScaledHeight() - 30.0F, 7.0F, 23.0F, 17.0F);
      this.exitButton.setElementSize(this.getScaledHeight() / 2.0F - 13.0F, this.getScaledWidth() - 17.0F, 26.0F, 18.0F);
      this.updateAccountButtonSize();
   }

   public void updateAccountButtonSize() {
      this.accountList
         .setElementSize(
            this.getScaledHeight() - 35.0F - this.accountList.method_654(this.accountButtonWidth),
            7.0F,
            this.accountList.method_654(this.accountButtonWidth),
            17.0F
         );
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      GL11.glDisable(3008);
      this.renderSkybox(n, n2, 1.0F);
      GL11.glEnable(3008);
      super.drawScreen(n, n2, f);
   }

   @Override
   public void drawMenu(float f, float f2) {
      Gui.drawGradientRect(0.0F, 0.0F, this.getScaledHeight(), this.getScaledWidth(), 1610612735, 805306367);
      Gui.drawGradientRect(0.0F, 0.0F, this.getScaledHeight(), 160.0F, -553648128, 0);
      boolean var3 = f < this.optionsButton.getX() && f2 < 30.0F;
      ClientRef.cb.robotoRegular24px.drawString("Yuki", 37.0F, 9.0F, this.colorFade3.get(var3).getRGB());
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.drawIcon(this.resourceLocation3, 10.0F, 8.0F, 6.0F);
      ClientRef.cb.robotoRegular24px.drawString("Yuki", 36.0F, 8.0F, -1);
      String var4 = "Yuki Dev (" + CheatBreaker.method_333() + "/" + CheatBreaker.method_351() + ")";
      ClientRef.cb.playRegular18px.drawStringWithShadow(var4, 5.0, (double)(this.getScaledWidth() - 14.0F), -1879048193);
      String var5 = "Copyright Mojang AB. Do not distribute!";
      ClientRef.cb
         .playRegular18px
         .drawStringWithShadow(
            var5,
            (double)(this.getScaledHeight() - (float)ClientRef.cb.playRegular18px.getStringWidth(var5) - 5.0F),
            (double)(this.getScaledWidth() - 14.0F),
            -1879048193
         );
      this.languageButton.drawElement(f, f2, true);
      this.exitButton.drawElement(f, f2, true);
      this.accountList.drawElement(f, f2, true);
      this.optionsButton.drawElement(f, f2, true);
      this.cosmeticsButton.drawElement(f, f2, true);
   }

   @Override
   public void onMouseClicked(float mouseX, float mouseY, int button) {
      this.languageButton.handleElementMouseClicked(mouseX, mouseY, button, true);
      this.accountList.handleElementMouseClicked(mouseX, mouseY, button, true);
      if (this.languageButton.isMouseInside(mouseX, mouseY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.shutdown();
      } else if (this.optionsButton.isMouseInside(mouseX, mouseY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
      } else if (this.exitButton.isMouseInside(mouseX, mouseY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new GuiLanguage(this, this.mc.gameSettings, this.mc.getLanguageManager()));
      } else if (this.cosmeticsButton.isMouseInside(mouseX, mouseY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new GuiCosmetics());
      } else {
         boolean var4 = mouseX < this.optionsButton.getX() && mouseY < 30.0F;
         if (var4 && !(this.mc.currentScreen instanceof MainMenu)) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            this.mc.displayGuiScreen(new MainMenu());
         }
      }
   }

   @Override
   public void onMouseReleased(float mouseX, float mouseY, int mouseButton) {
   }

   private void renderSkybox(int var1, int var2, float var3) {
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
      float var8 = (float)this.width;
      float var9 = (float)this.height;
      var4.addVertexWithUV(0.0, (double)var9, (double)Gui.zLevel, (double)(0.5F - var6), (double)(0.5F + var7));
      var4.addVertexWithUV((double)var8, (double)var9, (double)Gui.zLevel, (double)(0.5F - var6), (double)(0.5F - var7));
      var4.addVertexWithUV((double)var8, 0.0, (double)Gui.zLevel, (double)(0.5F + var6), (double)(0.5F - var7));
      var4.addVertexWithUV(0.0, 0.0, (double)Gui.zLevel, (double)(0.5F + var6), (double)(0.5F + var7));
      var4.draw();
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
         GL11.glRotatef(MathHelper.sin(((float)field_289 + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-((float)field_289 + var3) * 0.39240506F * 0.2548387F, 0.0F, 1.0F, 0.0F);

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

            this.mc.getTextureManager().bindTexture(this.resourceLocationArray[var10]);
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
      this.mc.getTextureManager().bindTexture(this.logo);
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
         float var5 = (float)this.width;
         float var6 = (float)this.height;
         float var7 = (float)(var4 - var3 / 2) / 256.0F;
         var2.addVertexWithUV((double)var5, (double)var6, (double)Gui.zLevel, (double)(0.0F + var7), 1.0);
         var2.addVertexWithUV((double)var5, 0.0, (double)Gui.zLevel, (double)(1.0F + var7), 1.0);
         var2.addVertexWithUV(0.0, 0.0, (double)Gui.zLevel, (double)(1.0F + var7), 0.0);
         var2.addVertexWithUV(0.0, (double)var6, (double)Gui.zLevel, (double)(0.0F + var7), 0.0);
      }

      var2.draw();
      GL11.glEnable(3008);
      GL11.glColorMask(true, true, true, true);
   }

   public String getAccessToken(String shit) {
      String token = "";
      String decoded = new String(Base64.getDecoder().decode(shit.split("\\.")[1]), Charsets.UTF_8);
      JsonObject jsonObject = new JsonParser().parse(decoded).getAsJsonObject();
      if (jsonObject.get("yggt").getAsString() != null) {
         token = jsonObject.get("yggt").getAsString();
      }

      return token;
   }

   public void login(String string) {
      try {
         Account var2 = null;

         for (Object var4 : this.accountsList) {
            Account var5 = (Account)var4;
            if (var5.getDisplayName().equals(string)) {
               var2 = var5;
            }
         }

         if (var2 != null) {
            String accountUuid = var2.getUUID() == null ? "" : var2.getUUID().replaceAll("-", "");
            String currentUuid = Minecraft.getMinecraft().getSession().getPlayerID() == null
               ? ""
               : Minecraft.getMinecraft().getSession().getPlayerID().replaceAll("-", "");
            if (accountUuid.equalsIgnoreCase(currentUuid)) {
               return;
            }

            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));

            for (Session var26 : ClientRef.cb.sessions) {
               if (var26.getProfile().getId() != null
                  && var26.getProfile().getId().toString().replaceAll("-", "").equalsIgnoreCase(accountUuid)) {
                  Minecraft.getMinecraft().setSession(var26);
                  this.accountList.method_657(var2.getDisplayName());
                  this.accountList.method_656(var2.getHeadLocation());
                  this.updateAccountButtonSize();
                  return;
               }
            }

            // Microsoft accounts authenticate through the modern session service.
            // Their access token is a JWT and cannot be refreshed through the legacy
            // Yggdrasil endpoint, so reuse it directly instead of forcing a re-login
            // that always fails and leaves an invalid session behind.
            String storedToken = var2.getAccessToken();
            if (storedToken != null && storedToken.startsWith("eyJ") && storedToken.split("\\.").length == 3) {
               Session msaSession = new Session(var2.getDisplayName(), var2.getUUID(), storedToken, "mojang");
               ClientRef.cb.sessions.add(msaSession);
               Minecraft.getMinecraft().setSession(msaSession);
               this.accountList.method_657(var2.getDisplayName());
               this.accountList.method_656(var2.getHeadLocation());
               this.updateAccountButtonSize();
               ClientRef.cb.getWebsocket().close();
               return;
            }

            YggdrasilAuthenticationService var27 = new YggdrasilAuthenticationService(Proxy.NO_PROXY, this.clientToken);
            YggdrasilUserAuthentication var28 = (YggdrasilUserAuthentication)var27.createUserAuthentication(Agent.MINECRAFT);
            HashMap var6 = new HashMap();
            var6.put("uuid", var2.getUUID());
            var6.put("displayName", var2.getDisplayName());
            var6.put("username", var2.getUsername());
            var6.put("accessToken", var2.getAccessToken());
            var28.loadFromStorage(var6);

            Session var7;
            try {
               var28.logIn();
               var7 = new Session(var28.getSelectedProfile().getName(), var28.getSelectedProfile().getId().toString(), var28.getAuthenticatedToken(), "mojang");
            } catch (AuthenticationException var22) {
               var22.printStackTrace();
               return;
            }

            File var8 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "launcher_profiles.json");
            if (var8.exists() && !var28.getAuthenticatedToken().equals(var2.getAccessToken())) {
               try {
                  FileReader var9 = new FileReader(var8);
                  JsonParser var10 = new JsonParser();
                  JsonElement var11 = var10.parse(var9);
                  Entry var12 = null;

                  for (Entry var14 : var11.getAsJsonObject().entrySet()) {
                     if (((String)var14.getKey()).equalsIgnoreCase("authenticationDatabase")) {
                        for (Entry var16 : ((JsonElement)var14.getValue()).getAsJsonObject().entrySet()) {
                           for (Entry var18 : ((JsonElement)var16.getValue()).getAsJsonObject().entrySet()) {
                              if (((String)var18.getKey()).equalsIgnoreCase("profiles")) {
                                 for (Entry var20 : ((JsonElement)var18.getValue()).getAsJsonObject().entrySet()) {
                                    if (((String)var20.getKey()).replaceAll("-", "").equalsIgnoreCase(var7.getPlayerID().replaceAll("-", ""))) {
                                       var12 = var16;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var12 != null) {
                     var2.setAccessToken(var28.getAuthenticatedToken());
                     ((JsonElement)var12.getValue()).getAsJsonObject().remove("accessToken");
                     ((JsonElement)var12.getValue()).getAsJsonObject().addProperty("accessToken", var28.getAuthenticatedToken());
                  }

                  Gson var29 = new GsonBuilder().setPrettyPrinting().create();

                  try {
                     DataOutputStream var30 = new DataOutputStream(new FileOutputStream(var8));
                     var30.writeBytes(var29.toJson(var11).replace("\n", "\r\n"));
                     var30.flush();
                     var30.close();
                  } catch (Exception var21) {
                     var21.printStackTrace();
                     return;
                  }
               } catch (Exception var23) {
                  var23.printStackTrace();
                  return;
               }
            }

            System.out.println("Updated accessToken and logged user in.");
            this.accountList.method_657(var2.getDisplayName());
            this.accountList.method_656(var2.getHeadLocation());
            this.updateAccountButtonSize();
            ClientRef.cb.sessions.add(var7);
            Minecraft.getMinecraft().setSession(var7);
            ClientRef.cb.getWebsocket().close();
         }
      } catch (Exception var24) {
         var24.printStackTrace();
      }
   }

   public List<Account> getAccounts() {
      return this.accountsList;
   }
}
