package net.minecraft.client.entity;

import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.src.CapeUtils;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;

public abstract class AbstractClientPlayer extends EntityPlayer implements SkinManager.SkinAvailableCallback {
   public static final ResourceLocation locationStevePng = new ResourceLocation("textures/entity/steve.png");
   private ResourceLocation locationSkin;
   private ResourceLocation locationCape;
   private ResourceLocation locationCape_2 = null;
   private String nameClear = null;

   public AbstractClientPlayer(World par1, GameProfile par2) {
      super(par1, par2);
      String var3 = this.getCommandSenderName();
      if (!var3.isEmpty()) {
         SkinManager var4 = Minecraft.getMinecraft().getSkinManager();
         var4.func_152790_a(par2, this, true);
      }

      this.nameClear = par2.getName();
      if (this.nameClear != null && !this.nameClear.isEmpty()) {
         this.nameClear = StringUtils.stripControlCodes(this.nameClear);
      }

      Cosmetic var6 = ClientRef.cb.method_345(this.getUniqueID());
      Cosmetic var5 = ClientRef.cb.method_340(this.getUniqueID());
      ClientRef.cb.getWebsocket().method_474(this);
      if (var6 == null) {
         CapeUtils.method_48(this, this.getGameProfile().getId());
      } else {
         this.setLocationOfCape(var6.getLocation());
         this.method_523(var6);
      }

      if (var5 != null) {
         this.method_522(var5);
      }
   }

   public boolean hasSkin() {
      // RenderPlayer uses this as the cape gate. A spoofed cape must also pass it,
      // even when the underlying player profile has no cape of its own.
      if (NameSpoofModule.getSpoofedCape(this.getCommandSenderName()) != null) {
         return true;
      }
      return !Config.method_421() ? false : (this.locationCape_2 != null ? true : this.locationCape != null);
   }

   public boolean hasCape() {
      return this.locationSkin != null;
   }

   public ResourceLocation getLocationSkin() {
      ResourceLocation spoof = NameSpoofModule.getSpoofedSkin(this.getCommandSenderName());
      if (spoof != null) {
         return spoof;
      }
      return this.locationSkin == null ? locationStevePng : this.locationSkin;
   }

   public ResourceLocation getLocationCape() {
      ResourceLocation spoof = NameSpoofModule.getSpoofedCape(this.getCommandSenderName());
      if (spoof != null) {
         return spoof;
      }
      if (!Config.method_421()) {
         return null;
      }
      return this.locationCape_2 != null ? this.locationCape_2 : this.locationCape;
   }

   public static ThreadDownloadImageData getDownloadImageSkin(ResourceLocation resourceLocationIn, String username) {
      TextureManager var2 = Minecraft.getMinecraft().getTextureManager();
      Object var3 = var2.getTexture(resourceLocationIn);
      if (var3 == null) {
         var3 = new ThreadDownloadImageData(
            (File)null,
            String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripControlCodes(username)),
            locationStevePng,
            new ImageBufferDownload()
         );
         var2.loadTexture(resourceLocationIn, (ITextureObject)var3);
      }

      return (ThreadDownloadImageData)var3;
   }

   public static ResourceLocation getLocationSkin(String username) {
      return new ResourceLocation("skins/" + StringUtils.stripControlCodes(username));
   }

   @Override
   public void onSkinAvailable(Type skinPart, ResourceLocation skinLoc) {
      switch (AbstractClientPlayer.SwitchType.$SwitchMap$com$mojang$authlib$minecraft$MinecraftProfileTexture$Type[skinPart.ordinal()]) {
         case 1:
            this.locationSkin = skinLoc;
            break;
         case 2:
            this.locationCape = skinLoc;
      }
   }

   public String h_() {
      return this.nameClear;
   }

   public ResourceLocation getLocationCape_2() {
      return this.locationCape_2;
   }

   public void setLocationOfCape(ResourceLocation locationOfCape) {
      this.locationCape_2 = locationOfCape;
   }

   public static final class SwitchType {
      public static final int[] $SwitchMap$com$mojang$authlib$minecraft$MinecraftProfileTexture$Type = new int[Type.values().length];

      static {
         try {
            $SwitchMap$com$mojang$authlib$minecraft$MinecraftProfileTexture$Type[Type.SKIN.ordinal()] = 1;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$com$mojang$authlib$minecraft$MinecraftProfileTexture$Type[Type.CAPE.ordinal()] = 2;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
