package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import net.minecraft.util.ResourceLocation;

public class ServerAddressSimpleModule extends SimpleModule {
   private Setting hideInSingleplayer;

   public ServerAddressSimpleModule() {
      super("Server Address", "[minehq.com]");
      this.setDescription("Displays the server you are connected to.");
   }

   @Override
   public String valueString() {
      if (!this.minecraft.isJava64bit() && this.minecraft.theWorld != null) {
         return this.minecraft.currentServerData.serverIP;
      } else {
         return !(Boolean)this.hideInSingleplayer.getValue() ? "singleplayer" : null;
      }
   }

   @Override
   public String previewString() {
      return "minehq.com";
   }

   @Override
   public String labelName() {
      return null;
   }

   public boolean adaptiveWidth() {
      return true;
   }

   @Override
   public boolean icon() {
      return true;
   }

   @Override
   public boolean hasLabel() {
      return false;
   }

   @Override
   public ResourceLocation getIconTexture() {
      if (!this.minecraft.isJava64bit() && this.minecraft.theWorld != null) {
         return new ResourceLocation("servers/" + this.valueString() + "/icon");
      } else {
         return !(Boolean)this.hideInSingleplayer.getValue() ? null : new ResourceLocation("client/servericons/" + this.previewString() + ".png");
      }
   }

   @Override
   public void moreSettings() {
      this.hideInSingleplayer = new Setting(this, "Hide in Singleplayer").setValue(false);
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 64.0F, 40.0F, 56.0F, 80.0F);
   }
}
