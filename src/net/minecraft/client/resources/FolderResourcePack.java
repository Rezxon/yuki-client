package net.minecraft.client.resources;

import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

public class FolderResourcePack extends AbstractResourcePack {
   public FolderResourcePack(File par1) {
      super(par1);
   }

   @Override
   public InputStream getInputStreamByName(String par1) throws IOException {
      return new BufferedInputStream(new FileInputStream(new File(this.resourcePackFile, par1)));
   }

   @Override
   public boolean hasResourceName(String par1) {
      return new File(this.resourcePackFile, par1).isFile();
   }

   @Override
   public Set getResourceDomains() {
      HashSet var1 = Sets.newHashSet();
      File var2 = new File(this.resourcePackFile, "assets/");
      if (var2.isDirectory()) {
         for (File var6 : var2.listFiles((FileFilter)DirectoryFileFilter.DIRECTORY)) {
            String var7 = getRelativeName(var2, var6);
            if (!var7.equals(var7.toLowerCase())) {
               this.logNameNotLowercase(var7);
            } else {
               var1.add(var7.substring(0, var7.length() - 1));
            }
         }
      }

      return var1;
   }
}
