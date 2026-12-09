package net.minecraft.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum EnumChatFormatting {
   BLACK('0'),
   DARK_BLUE('1'),
   DARK_GREEN('2'),
   DARK_AQUA('3'),
   DARK_RED('4'),
   DARK_PURPLE('5'),
   GOLD('6'),
   GRAY('7'),
   DARK_GRAY('8'),
   BLUE('9'),
   GREEN('a'),
   AQUA('b'),
   RED('c'),
   LIGHT_PURPLE('d'),
   YELLOW('e'),
   WHITE('f'),
   OBFUSCATED('k', true),
   BOLD('l', true),
   STRIKETHROUGH('m', true),
   UNDERLINE('n', true),
   ITALIC('o', true),
   RESET('r');

   private static final Map nameMapping = new HashMap();
   private static final Map formattingCodeMapping = new HashMap();
   private static final Pattern formattingCodePattern = Pattern.compile("(?i)" + String.valueOf('§') + "[0-9A-FK-OR]");
   private final char formattingCode;
   private final boolean fancyStyling;
   private final String controlString;
   private static final Pattern pattern;

   private EnumChatFormatting(char par3) {
      this(par3, false);
   }

   private EnumChatFormatting(char par3, boolean par4) {
      this.formattingCode = par3;
      this.fancyStyling = par4;
      this.controlString = "§" + par3;
   }

   public char getFormattingCode() {
      return this.formattingCode;
   }

   public boolean isFancyStyling() {
      return this.fancyStyling;
   }

   public boolean isColor() {
      return !this.fancyStyling && this != RESET;
   }

   public String getFriendlyName() {
      return this.name().toLowerCase();
   }

   @Override
   public String toString() {
      return this.controlString;
   }

   public static String getTextWithoutFormattingCodes(String par1) {
      return par1 == null ? null : formattingCodePattern.matcher(par1).replaceAll("");
   }

   public static EnumChatFormatting getValueByName(String par1) {
      return par1 == null ? null : (EnumChatFormatting)formattingCodeMapping.get(par1.toLowerCase());
   }

   public static Collection getValidValues(boolean par1, boolean par2) {
      ArrayList var2 = new ArrayList();

      for (EnumChatFormatting var6 : values()) {
         if ((!var6.isColor() || par1) && (!var6.isFancyStyling() || par2)) {
            var2.add(var6.getFriendlyName());
         }
      }

      return var2;
   }

   public static String method_282(String var0) {
      Matcher var1 = pattern.matcher(var0);
      String var2 = "";

      while (var1.find()) {
         var2 = var1.group();
      }

      return var2;
   }

   static {
      for (EnumChatFormatting var3 : values()) {
         nameMapping.put(var3.getFormattingCode(), var3);
         formattingCodeMapping.put(var3.getFriendlyName(), var3);
      }

      pattern = Pattern.compile("(?i)" + String.valueOf('§') + "[0-9A-FR]");
   }
}
