package net.minecraft.nbt;

import java.util.ArrayList;
import java.util.Stack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JsonToNBT {
   private static final Logger logger = LogManager.getLogger();

   public static NBTBase func_150315_a(String par1) throws NBTException {
      par1 = par1.trim();
      int var1 = func_150310_b(par1);
      if (var1 != 1) {
         throw new NBTException("Encountered multiple top tags, only one expected");
      } else {
         Object var2 = null;
         if (par1.startsWith("{")) {
            var2 = func_150316_a("tag", par1);
         } else {
            var2 = func_150316_a(func_150313_b(par1, false), func_150311_c(par1, false));
         }

         return ((JsonToNBT.Any)var2).func_150489_a();
      }
   }

   public static int func_150310_b(String par1) throws NBTException {
      int var1 = 0;
      boolean var2 = false;
      Stack var3 = new Stack();

      for (int var4 = 0; var4 < par1.length(); var4++) {
         char var5 = par1.charAt(var4);
         if (var5 == '"') {
            if (var4 > 0 && par1.charAt(var4 - 1) == '\\') {
               if (!var2) {
                  throw new NBTException("Illegal use of \\\": " + par1);
               }
            } else {
               var2 = !var2;
            }
         } else if (!var2) {
            if (var5 != '{' && var5 != '[') {
               if (var5 == '}' && (var3.isEmpty() || (Character)var3.pop() != '{')) {
                  throw new NBTException("Unbalanced curly brackets {}: " + par1);
               }

               if (var5 == ']' && (var3.isEmpty() || (Character)var3.pop() != '[')) {
                  throw new NBTException("Unbalanced square brackets []: " + par1);
               }
            } else {
               if (var3.isEmpty()) {
                  var1++;
               }

               var3.push(var5);
            }
         }
      }

      if (var2) {
         throw new NBTException("Unbalanced quotation: " + par1);
      } else if (!var3.isEmpty()) {
         throw new NBTException("Unbalanced brackets: " + par1);
      } else {
         return var1 == 0 && !par1.isEmpty() ? 1 : var1;
      }
   }

   public static JsonToNBT.Any func_150316_a(String par1, String par2) throws NBTException {
      par2 = par2.trim();
      func_150310_b(par2);
      if (par2.startsWith("{")) {
         if (!par2.endsWith("}")) {
            throw new NBTException("Unable to locate ending bracket for: " + par2);
         } else {
            par2 = par2.substring(1, par2.length() - 1);
            JsonToNBT.Compound var14 = new JsonToNBT.Compound(par1);

            while (par2.length() > 0) {
               String var10 = func_150314_a(par2, false);
               if (var10.length() > 0) {
                  String var11 = func_150313_b(var10, false);
                  String var12 = func_150311_c(var10, false);
                  var14.field_150491_b.add(func_150316_a(var11, var12));
                  if (par2.length() < var10.length() + 1) {
                     break;
                  }

                  char var13 = par2.charAt(var10.length());
                  if (var13 != ',' && var13 != '{' && var13 != '}' && var13 != '[' && var13 != ']') {
                     throw new NBTException("Unexpected token '" + var13 + "' at: " + par2.substring(var10.length()));
                  }

                  par2 = par2.substring(var10.length() + 1);
               }
            }

            return var14;
         }
      } else if (!par2.startsWith("[") || par2.matches("\\[[-\\d|,\\s]+\\]")) {
         return new JsonToNBT.Primitive(par1, par2);
      } else if (!par2.endsWith("]")) {
         throw new NBTException("Unable to locate ending bracket for: " + par2);
      } else {
         par2 = par2.substring(1, par2.length() - 1);
         JsonToNBT.List var6 = new JsonToNBT.List(par1);

         while (par2.length() > 0) {
            String var2 = func_150314_a(par2, true);
            if (var2.length() > 0) {
               String var3 = func_150313_b(var2, true);
               String var4 = func_150311_c(var2, true);
               var6.field_150492_b.add(func_150316_a(var3, var4));
               if (par2.length() < var2.length() + 1) {
                  break;
               }

               char var5 = par2.charAt(var2.length());
               if (var5 != ',' && var5 != '{' && var5 != '}' && var5 != '[' && var5 != ']') {
                  throw new NBTException("Unexpected token '" + var5 + "' at: " + par2.substring(var2.length()));
               }

               par2 = par2.substring(var2.length() + 1);
            } else {
               logger.debug(par2);
            }
         }

         return var6;
      }
   }

   private static String func_150314_a(String par1, boolean par2) throws NBTException {
      int var2 = func_150312_a(par1, ':');
      if (var2 < 0 && !par2) {
         throw new NBTException("Unable to locate name/value separator for string: " + par1);
      } else {
         int var3 = func_150312_a(par1, ',');
         if (var3 >= 0 && var3 < var2 && !par2) {
            throw new NBTException("Name error at: " + par1);
         } else {
            if (par2 && (var2 < 0 || var2 > var3)) {
               var2 = -1;
            }

            Stack var4 = new Stack();
            int var5 = var2 + 1;
            boolean var6 = false;
            boolean var7 = false;
            boolean var8 = false;

            for (int var9 = 0; var5 < par1.length(); var5++) {
               char var10 = par1.charAt(var5);
               if (var10 == '"') {
                  if (var5 > 0 && par1.charAt(var5 - 1) == '\\') {
                     if (!var6) {
                        throw new NBTException("Illegal use of \\\": " + par1);
                     }
                  } else {
                     var6 = !var6;
                     if (var6 && !var8) {
                        var7 = true;
                     }

                     if (!var6) {
                        var9 = var5;
                     }
                  }
               } else if (!var6) {
                  if (var10 != '{' && var10 != '[') {
                     if (var10 == '}' && (var4.isEmpty() || (Character)var4.pop() != '{')) {
                        throw new NBTException("Unbalanced curly brackets {}: " + par1);
                     }

                     if (var10 == ']' && (var4.isEmpty() || (Character)var4.pop() != '[')) {
                        throw new NBTException("Unbalanced square brackets []: " + par1);
                     }

                     if (var10 == ',' && var4.isEmpty()) {
                        return par1.substring(0, var5);
                     }
                  } else {
                     var4.push(var10);
                  }
               }

               if (!Character.isWhitespace(var10)) {
                  if (!var6 && var7 && var9 != var5) {
                     return par1.substring(0, var9 + 1);
                  }

                  var8 = true;
               }
            }

            return par1.substring(0, var5);
         }
      }
   }

   private static String func_150313_b(String par1, boolean par2) throws NBTException {
      if (par2) {
         par1 = par1.trim();
         if (par1.startsWith("{") || par1.startsWith("[")) {
            return "";
         }
      }

      int var2 = par1.indexOf(58);
      if (var2 >= 0) {
         return par1.substring(0, var2).trim();
      } else if (par2) {
         return "";
      } else {
         throw new NBTException("Unable to locate name/value separator for string: " + par1);
      }
   }

   private static String func_150311_c(String par1, boolean par2) throws NBTException {
      if (par2) {
         par1 = par1.trim();
         if (par1.startsWith("{") || par1.startsWith("[")) {
            return par1;
         }
      }

      int var2 = par1.indexOf(58);
      if (var2 >= 0) {
         return par1.substring(var2 + 1).trim();
      } else if (par2) {
         return par1;
      } else {
         throw new NBTException("Unable to locate name/value separator for string: " + par1);
      }
   }

   private static int func_150312_a(String par1, char par2) {
      int var2 = 0;

      for (boolean var3 = false; var2 < par1.length(); var2++) {
         char var4 = par1.charAt(var2);
         if (var4 == '"') {
            if (var2 <= 0 || par1.charAt(var2 - 1) != '\\') {
               var3 = !var3;
            }
         } else if (!var3) {
            if (var4 == par2) {
               return var2;
            }

            if (var4 == '{' || var4 == '[') {
               return -1;
            }
         }
      }

      return -1;
   }

   public abstract static class Any {
      public String field_150490_a;

      public abstract NBTBase func_150489_a();
   }

   public static class Compound extends JsonToNBT.Any {
      public ArrayList field_150491_b = new ArrayList();

      public Compound(String par1) {
         this.field_150490_a = par1;
      }

      @Override
      public NBTBase func_150489_a() {
         NBTTagCompound var1 = new NBTTagCompound();

         for (JsonToNBT.Any var3 : (Iterable<JsonToNBT.Any>)(Iterable)this.field_150491_b) {
            var1.setTag(var3.field_150490_a, var3.func_150489_a());
         }

         return var1;
      }
   }

   public static class List extends JsonToNBT.Any {
      public ArrayList field_150492_b = new ArrayList();

      public List(String par1) {
         this.field_150490_a = par1;
      }

      @Override
      public NBTBase func_150489_a() {
         NBTTagList var1 = new NBTTagList();

         for (JsonToNBT.Any var3 : (Iterable<JsonToNBT.Any>)(Iterable)this.field_150492_b) {
            var1.appendTag(var3.func_150489_a());
         }

         return var1;
      }
   }

   public static class Primitive extends JsonToNBT.Any {
      public String field_150493_b;

      public Primitive(String par1, String par2) {
         this.field_150490_a = par1;
         this.field_150493_b = par2;
      }

      @Override
      public NBTBase func_150489_a() {
         try {
            if (this.field_150493_b.matches("[-+]?[0-9]*\\.?[0-9]+[d|D]")) {
               return new NBTTagDouble(Double.parseDouble(this.field_150493_b.substring(0, this.field_150493_b.length() - 1)));
            } else if (this.field_150493_b.matches("[-+]?[0-9]*\\.?[0-9]+[f|F]")) {
               return new NBTTagFloat(Float.parseFloat(this.field_150493_b.substring(0, this.field_150493_b.length() - 1)));
            } else if (this.field_150493_b.matches("[-+]?[0-9]+[b|B]")) {
               return new NBTTagByte(Byte.parseByte(this.field_150493_b.substring(0, this.field_150493_b.length() - 1)));
            } else if (this.field_150493_b.matches("[-+]?[0-9]+[l|L]")) {
               return new NBTTagLong(Long.parseLong(this.field_150493_b.substring(0, this.field_150493_b.length() - 1)));
            } else if (this.field_150493_b.matches("[-+]?[0-9]+[s|S]")) {
               return new NBTTagShort(Short.parseShort(this.field_150493_b.substring(0, this.field_150493_b.length() - 1)));
            } else if (this.field_150493_b.matches("[-+]?[0-9]+")) {
               return new NBTTagInt(Integer.parseInt(this.field_150493_b.substring(0, this.field_150493_b.length())));
            } else if (this.field_150493_b.matches("[-+]?[0-9]*\\.?[0-9]+")) {
               return new NBTTagDouble(Double.parseDouble(this.field_150493_b.substring(0, this.field_150493_b.length())));
            } else if (this.field_150493_b.equalsIgnoreCase("true") || this.field_150493_b.equalsIgnoreCase("false")) {
               return new NBTTagByte((byte)(Boolean.parseBoolean(this.field_150493_b) ? 1 : 0));
            } else if (this.field_150493_b.startsWith("[") && this.field_150493_b.endsWith("]")) {
               if (this.field_150493_b.length() > 2) {
                  String var1 = this.field_150493_b.substring(1, this.field_150493_b.length() - 1);
                  String[] var2 = var1.split(",");

                  try {
                     if (var2.length <= 1) {
                        return new NBTTagIntArray(new int[]{Integer.parseInt(var1.trim())});
                     } else {
                        int[] var3 = new int[var2.length];

                        for (int var4 = 0; var4 < var2.length; var4++) {
                           var3[var4] = Integer.parseInt(var2[var4].trim());
                        }

                        return new NBTTagIntArray(var3);
                     }
                  } catch (NumberFormatException var5) {
                     return new NBTTagString(this.field_150493_b);
                  }
               } else {
                  return new NBTTagIntArray();
               }
            } else {
               if (this.field_150493_b.startsWith("\"") && this.field_150493_b.endsWith("\"") && this.field_150493_b.length() > 2) {
                  this.field_150493_b = this.field_150493_b.substring(1, this.field_150493_b.length() - 1);
               }

               this.field_150493_b = this.field_150493_b.replaceAll("\\\\\"", "\"");
               return new NBTTagString(this.field_150493_b);
            }
         } catch (NumberFormatException var6) {
            this.field_150493_b = this.field_150493_b.replaceAll("\\\\\"", "\"");
            return new NBTTagString(this.field_150493_b);
         }
      }
   }
}
