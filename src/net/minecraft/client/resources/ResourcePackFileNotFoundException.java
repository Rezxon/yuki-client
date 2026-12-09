package net.minecraft.client.resources;

import java.io.File;
import java.io.FileNotFoundException;

public class ResourcePackFileNotFoundException extends FileNotFoundException {
   public ResourcePackFileNotFoundException(File par1, String par2) {
      super(String.format("'%s' in ResourcePack '%s'", par2, par1));
   }
}
