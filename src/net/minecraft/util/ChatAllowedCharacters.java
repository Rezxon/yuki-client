package net.minecraft.util;

public class ChatAllowedCharacters {
   public static final char[] allowedCharacters = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

   public static boolean isAllowedCharacter(char par1) {
      return par1 != 167 && par1 >= ' ' && par1 != 127;
   }

   public static String filerAllowedCharacters(String par1) {
      StringBuilder var1 = new StringBuilder();

      for (char var5 : par1.toCharArray()) {
         if (isAllowedCharacter(var5)) {
            var1.append(var5);
         }
      }

      return var1.toString();
   }
}
