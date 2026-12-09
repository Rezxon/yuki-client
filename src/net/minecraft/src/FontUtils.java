package net.minecraft.src;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import net.minecraft.util.ResourceLocation;

public class FontUtils {
   public static Properties readFontProperties(ResourceLocation locationFontTexture) {
      String var1 = locationFontTexture.getResourcePath();
      Properties var2 = new Properties();
      String var3 = ".png";
      if (!var1.endsWith(var3)) {
         return var2;
      } else {
         String var4 = var1.substring(0, var1.length() - var3.length()) + ".properties";

         try {
            ResourceLocation var5 = new ResourceLocation(locationFontTexture.getResourceDomain(), var4);
            InputStream var6 = Config.getResourceStream(Config.getResourceManager(), var5);
            if (var6 == null) {
               return var2;
            }

            Config.log("Loading " + var4);
            var2.load(var6);
         } catch (FileNotFoundException var7) {
         } catch (IOException var8) {
            var8.printStackTrace();
         }

         return var2;
      }
   }

   public static void readCustomCharWidths(Properties props, float[] charWidth) {
      for (String var4 : (Iterable<String>)(Iterable)props.keySet()) {
         String var5 = "width.";
         if (var4.startsWith(var5)) {
            String var6 = var4.substring(var5.length());
            int var7 = Config.parseInt(var6, -1);
            if (var7 >= 0 && var7 < charWidth.length) {
               String var8 = props.getProperty(var4);
               float var9 = Config.parseFloat(var8, (float)-1);
               if (var9 >= 0.0F) {
                  charWidth[var7] = var9;
               }
            }
         }
      }
   }

   public static float readFloat(Properties props, String key, float defOffset) {
      String var3 = props.getProperty(key);
      if (var3 == null) {
         return defOffset;
      } else {
         float var4 = Config.parseFloat(var3, 0.3030303F * 4.0E-45F);
         if (var4 == 0.26373628F * 5.0E-45F) {
            Config.warn("Invalid value for " + key + ": " + var3);
            return defOffset;
         } else {
            return var4;
         }
      }
   }

   public static ResourceLocation getHdFontLocation(ResourceLocation fontLoc) {
      if (!Config.method_395()) {
         return fontLoc;
      } else if (fontLoc == null) {
         return fontLoc;
      } else {
         String var1 = fontLoc.getResourcePath();
         String var2 = "textures/";
         String var3 = "mcpatcher/";
         if (!var1.startsWith(var2)) {
            return fontLoc;
         } else {
            var1 = var1.substring(var2.length());
            var1 = var3 + var1;
            ResourceLocation var4 = new ResourceLocation(fontLoc.getResourceDomain(), var1);
            return Config.hasResource(Config.getResourceManager(), var4) ? var4 : fontLoc;
         }
      }
   }
}
