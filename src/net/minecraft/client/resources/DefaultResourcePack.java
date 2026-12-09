package net.minecraft.client.resources;

import com.cheatbreaker.client.util.cbagent.CBAgentResources;
import com.google.common.collect.ImmutableSet;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

public class DefaultResourcePack implements IResourcePack {
   public static final Set defaultResourceDomains = ImmutableSet.of("minecraft", "realms");
   private final Map field_152781_b;

   public DefaultResourcePack(Map par1GuiScreen) {
      this.field_152781_b = par1GuiScreen;
   }

   @Override
   public InputStream getInputStream(ResourceLocation par1ResourceLocation) throws IOException {
      InputStream var2 = this.getResourceStream(par1ResourceLocation);
      if (var2 != null) {
         return var2;
      } else {
         InputStream var3 = this.func_152780_c(par1ResourceLocation);
         if (var3 != null) {
            return var3;
         } else if (CBAgentResources.existsBytes(par1ResourceLocation.getResourcePath())) {
            return new ByteArrayInputStream(CBAgentResources.getBytesNative(par1ResourceLocation.getResourcePath()));
         } else {
            throw new FileNotFoundException(par1ResourceLocation.getResourcePath());
         }
      }
   }

   public InputStream func_152780_c(ResourceLocation par1) throws IOException {
      File var2 = (File)this.field_152781_b.get(par1.toString());
      return var2 != null && var2.isFile() ? new FileInputStream(var2) : null;
   }

   public InputStream getResourceStream(ResourceLocation par1ResourceLocation) {
      return (InputStream)(CBAgentResources.existsBytes("assets/" + par1ResourceLocation.getResourceDomain() + "/" + par1ResourceLocation.getResourcePath())
         ? new ByteArrayInputStream(
            CBAgentResources.getBytesNative("assets/" + par1ResourceLocation.getResourceDomain() + "/" + par1ResourceLocation.getResourcePath())
         )
         : DefaultResourcePack.class.getResourceAsStream("/assets/" + par1ResourceLocation.getResourceDomain() + "/" + par1ResourceLocation.getResourcePath()));
   }

   @Override
   public boolean resourceExists(ResourceLocation par1ResourceLocation) {
      return this.getResourceStream(par1ResourceLocation) != null || this.field_152781_b.containsKey(par1ResourceLocation.toString());
   }

   @Override
   public Set getResourceDomains() {
      return defaultResourceDomains;
   }

   @Override
   public IMetadataSection getPackMetadata(IMetadataSerializer par1MetadataSerializer, String par2Str) throws IOException {
      try {
         FileInputStream var3 = new FileInputStream((File)this.field_152781_b.get("pack.mcmeta"));
         return AbstractResourcePack.readMetadata(par1MetadataSerializer, var3, par2Str);
      } catch (RuntimeException var4) {
         return null;
      } catch (FileNotFoundException var5) {
         return null;
      }
   }

   @Override
   public BufferedImage getPackImage() throws IOException {
      return CBAgentResources.existsBytes("pack.png")
         ? ImageIO.read(new ByteArrayInputStream(CBAgentResources.getBytesNative("pack.png")))
         : ImageIO.read(DefaultResourcePack.class.getResourceAsStream("/" + new ResourceLocation("pack.png").getResourcePath()));
   }

   @Override
   public String getPackName() {
      return "Default";
   }
}
