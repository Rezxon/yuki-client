package net.minecraft.util;

public class ChatComponentTranslationFormatException extends IllegalArgumentException {
   public ChatComponentTranslationFormatException(ChatComponentTranslation par1, String par2) {
      super(String.format("Error parsing: %s: %s", par1, par2));
   }

   public ChatComponentTranslationFormatException(ChatComponentTranslation par1, int par2) {
      super(String.format("Invalid index %d requested for %s", par2, par1));
   }

   public ChatComponentTranslationFormatException(ChatComponentTranslation par1, Throwable par2) {
      super(String.format("Error while parsing: %s", par1), par2);
   }
}
