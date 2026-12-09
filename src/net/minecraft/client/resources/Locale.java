package net.minecraft.client.resources;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class Locale {
   private static final Splitter splitter = Splitter.on('=').limit(2);
   private static final Pattern field_135031_c = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
   public Map field_135032_a = Maps.newHashMap();
   private boolean field_135029_d;

   public synchronized void loadLocaleDataFiles(IResourceManager par1, List par2) {
      this.field_135032_a.clear();

      for (String var4 : (Iterable<String>)(Iterable)par2) {
         String var5 = String.format("lang/%s.lang", var4);

         for (String var7 : (Iterable<String>)(Iterable)par1.getResourceDomains()) {
            try {
               this.loadLocaleData(par1.getAllResources(new ResourceLocation(var7, var5)));
            } catch (IOException var9) {
            }
         }
      }

      this.checkUnicode();
   }

   public boolean isUnicode() {
      return this.field_135029_d;
   }

   private void checkUnicode() {
      this.field_135029_d = false;
      int var1 = 0;
      int var2 = 0;

      for (String var4 : (Iterable<String>)(Iterable)this.field_135032_a.values()) {
         int var5 = var4.length();
         var2 += var5;

         for (int var6 = 0; var6 < var5; var6++) {
            if (var4.charAt(var6) >= 256) {
               var1++;
            }
         }
      }

      float var7 = (float)var1 / (float)var2;
      this.field_135029_d = (double)var7 > 0.9749999872874471 * 0.102564104F;
   }

   private void loadLocaleData(List par1) throws IOException {
      for (IResource var3 : (Iterable<IResource>)(Iterable)par1) {
         this.loadLocaleData(var3.getInputStream());
      }
   }

   private void loadLocaleData(InputStream par1) throws IOException {
      for (String var3 : IOUtils.readLines(par1, Charsets.UTF_8)) {
         if (!var3.isEmpty() && var3.charAt(0) != '#') {
            String[] var4 = Iterables.toArray(splitter.split(var3), String.class);
            if (var4 != null && var4.length == 2) {
               String var5 = var4[0];
               String var6 = field_135031_c.matcher(var4[1]).replaceAll("%$1s");
               this.field_135032_a.put(var5, var6);
            }
         }
      }
   }

   private String translateKeyPrivate(String par1) {
      String var2 = (String)this.field_135032_a.get(par1);
      return var2 == null ? par1 : var2;
   }

   public String formatMessage(String par1, Object[] par2) {
      String var3 = this.translateKeyPrivate(par1);

      try {
         return String.format(var3, par2);
      } catch (IllegalFormatException var5) {
         return "Format error: " + var3;
      }
   }
}
