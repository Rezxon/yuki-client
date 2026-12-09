package net.minecraft.client.resources;

import com.google.common.base.Charsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import javax.imageio.ImageIO;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractResourcePack implements IResourcePack {
   private static final Logger resourceLog = LogManager.getLogger();
   public final File resourcePackFile;

   public AbstractResourcePack(File par1) {
      this.resourcePackFile = par1;
   }

   private static String locationToName(ResourceLocation par1) {
      return String.format("%s/%s/%s", "assets", par1.getResourceDomain(), par1.getResourcePath());
   }

   public static String getRelativeName(File par1, File par2) {
      return par1.toURI().relativize(par2.toURI()).getPath();
   }

   @Override
   public InputStream getInputStream(ResourceLocation par1) throws IOException {
      return this.getInputStreamByName(locationToName(par1));
   }

   @Override
   public boolean resourceExists(ResourceLocation par1) {
      return this.hasResourceName(locationToName(par1));
   }

   public abstract InputStream getInputStreamByName(String p_110591_1_) throws IOException;

   public abstract boolean hasResourceName(String p_110593_1_);

   public void logNameNotLowercase(String par1) {
      resourceLog.warn("ResourcePack: ignored non-lowercase namespace: %s in %s", par1, this.resourcePackFile);
   }

   @Override
   public IMetadataSection getPackMetadata(IMetadataSerializer par1, String par2) throws IOException {
      return readMetadata(par1, this.getInputStreamByName("pack.mcmeta"), par2);
   }

   public static IMetadataSection readMetadata(IMetadataSerializer par1, InputStream par2, String par3) {
      Object var3 = null;
      BufferedReader var4 = null;

      try {
         var4 = new BufferedReader(new InputStreamReader(par2, Charsets.UTF_8));
         var3 = new JsonParser().parse(var4).getAsJsonObject();
      } catch (RuntimeException var9) {
         throw new JsonParseException(var9);
      } finally {
         IOUtils.closeQuietly((Reader)var4);
      }

      return par1.parseMetadataSection(par3, (JsonObject)var3);
   }

   @Override
   public BufferedImage getPackImage() throws IOException {
      try {
         return ImageIO.read(this.getInputStreamByName("pack.png"));
      } catch (IOException var2) {
         return Config.getDefaultResourcePack().getPackImage();
      }
   }

   @Override
   public String getPackName() {
      return this.resourcePackFile.getName();
   }
}
