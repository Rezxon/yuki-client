package com.thevoxelbox.voxelmap.util;

import java.io.File;
import net.minecraft.util.Util;

public class FilesystemUtils {
   public static File getAppDir(String par0Str, boolean createIfNotExist) {
      String var2 = System.getProperty("user.home", ".");
      File var3;
      switch (getOs()) {
         case LINUX:
         case SOLARIS:
            var3 = new File(var2, '.' + par0Str + '/');
            break;
         case WINDOWS:
            String var4 = System.getenv("APPDATA");
            if (var4 != null) {
               var3 = new File(var4, "." + par0Str + '/');
            } else {
               var3 = new File(var2, '.' + par0Str + '/');
            }
            break;
         case OSX:
            var3 = new File(var2, "Library/Application Support/" + par0Str);
            break;
         default:
            var3 = new File(var2, par0Str + '/');
      }

      if (createIfNotExist && !var3.exists() && !var3.mkdirs()) {
         throw new RuntimeException("The working directory could not be created: " + var3);
      } else {
         return var3;
      }
   }

   public static Util.EnumOS getOs() {
      String var0 = System.getProperty("os.name").toLowerCase();
      return var0.contains("unix")
         ? Util.EnumOS.LINUX
         : (
            var0.contains("linux")
               ? Util.EnumOS.LINUX
               : (
                  var0.contains("sunos")
                     ? Util.EnumOS.SOLARIS
                     : (
                        var0.contains("solaris")
                           ? Util.EnumOS.SOLARIS
                           : (var0.contains("mac") ? Util.EnumOS.OSX : (var0.contains("win") ? Util.EnumOS.WINDOWS : Util.EnumOS.UNKNOWN))
                     )
               )
         );
   }
}
