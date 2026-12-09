package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.authlib.Agent;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.net.Proxy;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;
import org.lwjgl.opengl.GL11;

public class AccountLoginButton extends GuiButton {
   private boolean field_583 = true;
   private String string;
   private ResourceLocation resourceLocation;
   private Map map;
   private String string2;

   public AccountLoginButton(int var1, Map var2, int var3, int var4, int var5, int var6) {
      super(var1, var3, var4, var5, var6, (String)var2.get("displayName"));
      this.field_583 = true;
      this.string = (String)var2.get("displayName");
      this.string2 = (String)var2.get("clientToken");
      this.map = var2;
      this.resourceLocation = ClientRef.cb.getHeadLocation(this.string, (String)var2.get("uuid"));
   }

   @Override
   public void drawButton(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         FontRenderer var4 = var1.fontRendererObj;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = var2 >= this.xPosition && var3 >= this.yPosition && var2 < this.xPosition + this.width && var3 < this.yPosition + this.height;
         int var5 = this.getHoverState(this.hovered);
         if (this.field_583) {
            Gui.drawRect(
               (float)this.xPosition,
               (float)this.yPosition,
               (float)(this.xPosition + this.width),
               (float)(this.yPosition + this.height),
               this.hovered ? -15395563 : -14540254
            );
         }

         this.mouseDragged(var1, var2, var3);
         int var6 = -1;
         if (!this.enabled) {
            var6 = -986896;
         } else if (this.hovered) {
            var6 = -3092272;
         }

         if (this.string.length() > 9) {
            float var10002 = (float)(this.xPosition + this.width / 2 + 12);
            float var10003 = (float)(this.yPosition + this.height / 2 - (this.field_583 ? 4 : 3));
            ClientRef.cb.playRegular16px.drawCenteredString(this.string, var10002, var10003, var6);
         } else {
            float var10002 = (float)(this.xPosition + this.width / 2 + 12);
            float var10003 = (float)(this.yPosition + this.height / 2 - (this.field_583 ? 5 : 4));
            ClientRef.cb.playRegular14px.drawCenteredString(this.string, var10002, var10003, var6);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.drawIcon(this.resourceLocation, 7.0F, (float)(this.xPosition + 10), (float)(this.yPosition + 5));
      }
   }

   public boolean method_281() {
      String buttonUuid = ((String)this.map.get("uuid")) == null ? "" : ((String)this.map.get("uuid")).replaceAll("-", "");
      String sessionUuid = Minecraft.getMinecraft().getSession().getPlayerID() == null
         ? ""
         : Minecraft.getMinecraft().getSession().getPlayerID().replaceAll("-", "");
      if (buttonUuid.equalsIgnoreCase(sessionUuid)) {
         return false;
      } else {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));

         for (Session session : ClientRef.cb.sessions) {
            if (session.getProfile().getId() != null
               && session.getProfile().getId().toString().replaceAll("-", "").equalsIgnoreCase(buttonUuid)) {
               Minecraft.getMinecraft().setSession(session);
               return true;
            }
         }

         // Microsoft accounts use the modern session service; their JWT access
         // token cannot be refreshed through the legacy Yggdrasil endpoint, so
         // reuse it directly instead of failing with an invalid session.
         String buttonToken = (String)this.map.get("accessToken");
         if (buttonToken != null && buttonToken.startsWith("eyJ") && buttonToken.split("\\.").length == 3) {
            String displayName = (String)this.map.get("displayName");
            Session msaSession = new Session(displayName, (String)this.map.get("uuid"), buttonToken, "mojang");
            ClientRef.cb.sessions.add(msaSession);
            Minecraft.getMinecraft().setSession(msaSession);
            return true;
         }

         YggdrasilAuthenticationService var21 = new YggdrasilAuthenticationService(Proxy.NO_PROXY, this.string2);
         YggdrasilUserAuthentication var22 = (YggdrasilUserAuthentication)var21.createUserAuthentication(Agent.MINECRAFT);
         var22.loadFromStorage(this.map);

         Session var3;
         try {
            var22.logIn();
            var3 = new Session(var22.getSelectedProfile().getName(), var22.getSelectedProfile().getId().toString(), var22.getAuthenticatedToken(), "mojang");
         } catch (AuthenticationException var18) {
            var18.printStackTrace();
            return false;
         }

         File var4 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "launcher_profiles.json");
         if (var4.exists() && !var22.getAuthenticatedToken().equals(this.map.get("accessToken"))) {
            try {
               FileReader var5 = new FileReader(var4);
               JsonParser var6 = new JsonParser();
               JsonElement var7 = var6.parse(var5);
               Entry var8 = null;

               for (Entry var10 : var7.getAsJsonObject().entrySet()) {
                  if (((String)var10.getKey()).equalsIgnoreCase("authenticationDatabase")) {
                     for (Entry var12 : ((JsonElement)var10.getValue()).getAsJsonObject().entrySet()) {
                        for (Entry var14 : ((JsonElement)var12.getValue()).getAsJsonObject().entrySet()) {
                           if (((String)var14.getKey()).equalsIgnoreCase("profiles")) {
                              for (Entry var16 : ((JsonElement)var14.getValue()).getAsJsonObject().entrySet()) {
                                 if (((String)var16.getKey()).replaceAll("-", "").equalsIgnoreCase(var3.getPlayerID().replaceAll("-", ""))) {
                                    var8 = var12;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var8 != null) {
                  this.map.put("accessToken", var22.getAuthenticatedToken());
                  ((JsonElement)var8.getValue()).getAsJsonObject().remove("accessToken");
                  ((JsonElement)var8.getValue()).getAsJsonObject().addProperty("accessToken", var22.getAuthenticatedToken());
                  System.out.println("Updated accessToken and logged user in.");
               }

               Gson var23 = new GsonBuilder().setPrettyPrinting().create();

               try {
                  DataOutputStream var24 = new DataOutputStream(new FileOutputStream(var4));
                  var24.writeBytes(var23.toJson(var7).replace("\n", "\r\n"));
                  var24.flush();
                  var24.close();
               } catch (Exception var17) {
                  var17.printStackTrace();
                  return false;
               }
            } catch (Exception var19) {
               var19.printStackTrace();
               return false;
            }
         }

         ClientRef.cb.sessions.add(var3);
         Minecraft.getMinecraft().setSession(var3);
         return true;
      }
   }
}
