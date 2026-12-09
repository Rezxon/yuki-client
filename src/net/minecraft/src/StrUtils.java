package net.minecraft.src;

import java.util.ArrayList;
import java.util.StringTokenizer;

public class StrUtils {
   public static boolean equalsMask(String str, String mask, char wildChar, char wildCharSingle) {
      if (mask != null && str != null) {
         if (mask.indexOf(wildChar) < 0) {
            return mask.indexOf(wildCharSingle) < 0 ? mask.equals(str) : equalsMaskSingle(str, mask, wildCharSingle);
         } else {
            ArrayList var4 = new ArrayList();
            String var5 = "" + wildChar;
            if (mask.startsWith(var5)) {
               var4.add("");
            }

            StringTokenizer var6 = new StringTokenizer(mask, var5);

            while (var6.hasMoreElements()) {
               var4.add(var6.nextToken());
            }

            if (mask.endsWith(var5)) {
               var4.add("");
            }

            String var7 = (String)var4.get(0);
            if (!startsWithMaskSingle(str, var7, wildCharSingle)) {
               return false;
            } else {
               String var8 = (String)var4.get(var4.size() - 1);
               if (!endsWithMaskSingle(str, var8, wildCharSingle)) {
                  return false;
               } else {
                  int var9 = 0;

                  for (int var10 = 0; var10 < var4.size(); var10++) {
                     String var11 = (String)var4.get(var10);
                     if (var11.length() > 0) {
                        int var12 = indexOfMaskSingle(str, var11, var9, wildCharSingle);
                        if (var12 < 0) {
                           return false;
                        }

                        var9 = var12 + var11.length();
                     }
                  }

                  return true;
               }
            }
         }
      } else {
         return mask == str;
      }
   }

   private static boolean equalsMaskSingle(String str, String mask, char wildCharSingle) {
      if (str != null && mask != null) {
         if (str.length() != mask.length()) {
            return false;
         } else {
            for (int var3 = 0; var3 < mask.length(); var3++) {
               char var4 = mask.charAt(var3);
               if (var4 != wildCharSingle && str.charAt(var3) != var4) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return str == mask;
      }
   }

   private static int indexOfMaskSingle(String str, String mask, int startPos, char wildCharSingle) {
      if (str != null && mask != null) {
         if (startPos >= 0 && startPos <= str.length()) {
            if (str.length() < startPos + mask.length()) {
               return -1;
            } else {
               for (int var4 = startPos; var4 + mask.length() <= str.length(); var4++) {
                  String var5 = str.substring(var4, var4 + mask.length());
                  if (equalsMaskSingle(var5, mask, wildCharSingle)) {
                     return var4;
                  }
               }

               return -1;
            }
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private static boolean endsWithMaskSingle(String str, String mask, char wildCharSingle) {
      if (str != null && mask != null) {
         if (str.length() < mask.length()) {
            return false;
         } else {
            String var3 = str.substring(str.length() - mask.length(), str.length());
            return equalsMaskSingle(var3, mask, wildCharSingle);
         }
      } else {
         return str == mask;
      }
   }

   private static boolean startsWithMaskSingle(String str, String mask, char wildCharSingle) {
      if (str != null && mask != null) {
         if (str.length() < mask.length()) {
            return false;
         } else {
            String var3 = str.substring(0, mask.length());
            return equalsMaskSingle(var3, mask, wildCharSingle);
         }
      } else {
         return str == mask;
      }
   }

   public static boolean equalsMask(String str, String[] masks, char wildChar) {
      for (int var3 = 0; var3 < masks.length; var3++) {
         String var4 = masks[var3];
         if (equalsMask(str, var4, wildChar)) {
            return true;
         }
      }

      return false;
   }

   public static boolean equalsMask(String str, String mask, char wildChar) {
      if (mask != null && str != null) {
         if (mask.indexOf(wildChar) < 0) {
            return mask.equals(str);
         } else {
            ArrayList var3 = new ArrayList();
            String var4 = "" + wildChar;
            if (mask.startsWith(var4)) {
               var3.add("");
            }

            StringTokenizer var5 = new StringTokenizer(mask, var4);

            while (var5.hasMoreElements()) {
               var3.add(var5.nextToken());
            }

            if (mask.endsWith(var4)) {
               var3.add("");
            }

            String var6 = (String)var3.get(0);
            if (!str.startsWith(var6)) {
               return false;
            } else {
               String var7 = (String)var3.get(var3.size() - 1);
               if (!str.endsWith(var7)) {
                  return false;
               } else {
                  int var8 = 0;

                  for (int var9 = 0; var9 < var3.size(); var9++) {
                     String var10 = (String)var3.get(var9);
                     if (var10.length() > 0) {
                        int var11 = str.indexOf(var10, var8);
                        if (var11 < 0) {
                           return false;
                        }

                        var8 = var11 + var10.length();
                     }
                  }

                  return true;
               }
            }
         }
      } else {
         return mask == str;
      }
   }

   public static String[] split(String str, String separators) {
      if (str != null && str.length() > 0) {
         if (separators == null) {
            return new String[]{str};
         } else {
            ArrayList var2 = new ArrayList();
            int var3 = 0;

            for (int var4 = 0; var4 < str.length(); var4++) {
               char var5 = str.charAt(var4);
               if (equals(var5, separators)) {
                  var2.add(str.substring(var3, var4));
                  var3 = var4 + 1;
               }
            }

            var2.add(str.substring(var3, str.length()));
            return (String[])var2.toArray(new String[var2.size()]);
         }
      } else {
         return new String[0];
      }
   }

   private static boolean equals(char ch, String matches) {
      for (int var2 = 0; var2 < matches.length(); var2++) {
         if (matches.charAt(var2) == ch) {
            return true;
         }
      }

      return false;
   }

   public static boolean equalsTrim(String a, String b) {
      if (a != null) {
         a = a.trim();
      }

      if (b != null) {
         b = b.trim();
      }

      return equals(a, b);
   }

   public static boolean isEmpty(String string) {
      return string == null ? true : string.trim().length() <= 0;
   }

   public static String stringInc(String str) {
      int var1 = parseInt(str, -1);
      if (var1 == -1) {
         return "";
      } else {
         String var2 = "" + ++var1;
         return var2.length() > str.length() ? "" : fillLeft("" + var1, str.length(), '0');
      }
   }

   public static int parseInt(String s, int defVal) {
      if (s == null) {
         return defVal;
      } else {
         try {
            return Integer.parseInt(s);
         } catch (NumberFormatException var3) {
            return defVal;
         }
      }
   }

   public static boolean isFilled(String string) {
      return !isEmpty(string);
   }

   public static String addIfNotContains(String target, String source) {
      for (int var2 = 0; var2 < source.length(); var2++) {
         if (target.indexOf(source.charAt(var2)) < 0) {
            target = target + source.charAt(var2);
         }
      }

      return target;
   }

   public static String fillLeft(String s, int len, char fillChar) {
      if (s == null) {
         s = "";
      }

      if (s.length() >= len) {
         return s;
      } else {
         StringBuffer var3 = new StringBuffer(s);

         while (var3.length() < len) {
            var3.insert(0, fillChar);
         }

         return var3.toString();
      }
   }

   public static String fillRight(String s, int len, char fillChar) {
      if (s == null) {
         s = "";
      }

      if (s.length() >= len) {
         return s;
      } else {
         StringBuffer var3 = new StringBuffer(s);

         while (var3.length() < len) {
            var3.append(fillChar);
         }

         return var3.toString();
      }
   }

   public static boolean equals(Object a, Object b) {
      return a == b ? true : (a != null && a.equals(b) ? true : b != null && b.equals(a));
   }

   public static boolean startsWith(String str, String[] prefixes) {
      if (str == null) {
         return false;
      } else if (prefixes == null) {
         return false;
      } else {
         for (int var2 = 0; var2 < prefixes.length; var2++) {
            String var3 = prefixes[var2];
            if (str.startsWith(var3)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean endsWith(String str, String[] suffixes) {
      if (str == null) {
         return false;
      } else if (suffixes == null) {
         return false;
      } else {
         for (int var2 = 0; var2 < suffixes.length; var2++) {
            String var3 = suffixes[var2];
            if (str.endsWith(var3)) {
               return true;
            }
         }

         return false;
      }
   }

   public static String removePrefix(String str, String prefix) {
      if (str != null && prefix != null) {
         if (str.startsWith(prefix)) {
            str = str.substring(prefix.length());
         }

         return str;
      } else {
         return str;
      }
   }

   public static String removeSuffix(String str, String suffix) {
      if (str != null && suffix != null) {
         if (str.endsWith(suffix)) {
            str = str.substring(0, str.length() - suffix.length());
         }

         return str;
      } else {
         return str;
      }
   }

   public static String replaceSuffix(String str, String suffix, String suffixNew) {
      if (str == null || suffix == null) {
         return str;
      } else if (!str.endsWith(suffix)) {
         return str;
      } else {
         if (suffixNew == null) {
            suffixNew = "";
         }

         str = str.substring(0, str.length() - suffix.length());
         return str + suffixNew;
      }
   }

   public static String replacePrefix(String str, String prefix, String prefixNew) {
      if (str == null || prefix == null) {
         return str;
      } else if (!str.startsWith(prefix)) {
         return str;
      } else {
         if (prefixNew == null) {
            prefixNew = "";
         }

         str = str.substring(prefix.length());
         return prefixNew + str;
      }
   }

   public static int findPrefix(String[] strs, String prefix) {
      if (strs != null && prefix != null) {
         for (int var2 = 0; var2 < strs.length; var2++) {
            String var3 = strs[var2];
            if (var3.startsWith(prefix)) {
               return var2;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static int findSuffix(String[] strs, String suffix) {
      if (strs != null && suffix != null) {
         for (int var2 = 0; var2 < strs.length; var2++) {
            String var3 = strs[var2];
            if (var3.endsWith(suffix)) {
               return var2;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static String[] remove(String[] strs, int start, int end) {
      if (strs == null) {
         return strs;
      } else if (end > 0 && start < strs.length) {
         if (start >= end) {
            return strs;
         } else {
            ArrayList var3 = new ArrayList(strs.length);

            for (int var4 = 0; var4 < strs.length; var4++) {
               String var5 = strs[var4];
               if (var4 < start || var4 >= end) {
                  var3.add(var5);
               }
            }

            return (String[])var3.toArray(new String[var3.size()]);
         }
      } else {
         return strs;
      }
   }

   public static String removeSuffix(String str, String[] suffixes) {
      if (str != null && suffixes != null) {
         int var2 = str.length();

         for (int var3 = 0; var3 < suffixes.length; var3++) {
            String var4 = suffixes[var3];
            str = removeSuffix(str, var4);
            if (str.length() != var2) {
               break;
            }
         }

         return str;
      } else {
         return str;
      }
   }

   public static String removePrefix(String str, String[] prefixes) {
      if (str != null && prefixes != null) {
         int var2 = str.length();

         for (int var3 = 0; var3 < prefixes.length; var3++) {
            String var4 = prefixes[var3];
            str = removePrefix(str, var4);
            if (str.length() != var2) {
               break;
            }
         }

         return str;
      } else {
         return str;
      }
   }

   public static String removePrefixSuffix(String str, String[] prefixes, String[] suffixes) {
      str = removePrefix(str, prefixes);
      return removeSuffix(str, suffixes);
   }

   public static String removePrefixSuffix(String str, String prefix, String suffix) {
      return removePrefixSuffix(str, new String[]{prefix}, new String[]{suffix});
   }

   public static String getSegment(String str, String start, String end) {
      if (str != null && start != null && end != null) {
         int var3 = str.indexOf(start);
         if (var3 < 0) {
            return null;
         } else {
            int var4 = str.indexOf(end, var3);
            return var4 < 0 ? null : str.substring(var3, var4 + end.length());
         }
      } else {
         return null;
      }
   }
}
