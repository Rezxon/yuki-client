package net.minecraft.src;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

public class CustomItemProperties {
   public String name = null;
   public String basePath = null;
   public int type = 1;
   public int[] items = null;
   public String texture = null;
   public Map mapTextures = null;
   public RangeListInt damage = null;
   public boolean damagePercent = false;
   public int damageMask = 0;
   public RangeListInt stackSize = null;
   public RangeListInt enchantmentIds = null;
   public RangeListInt enchantmentLevels = null;
   public NbtTagValue[] nbtTagValues = null;
   public int blend = 1;
   public int speed = 0;
   public int rotation = 0;
   public int layer = 0;
   public int duration = 1;
   public int weight = 0;
   public IIcon textureIcon = null;
   public Map mapTextureIcons = null;
   public static final int TYPE_UNKNOWN = 0;
   public static final int TYPE_ITEM = 1;
   public static final int TYPE_ENCHANTMENT = 2;
   public static final int TYPE_ARMOR = 3;

   public CustomItemProperties(Properties props, String path) {
      this.name = parseName(path);
      this.basePath = parseBasePath(path);
      this.type = this.parseType(props.getProperty("type"));
      this.items = this.parseItems(props.getProperty("items"), props.getProperty("matchItems"));
      this.texture = parseTexture(props.getProperty("texture"), props.getProperty("tile"), props.getProperty("source"), path, this.basePath);
      this.mapTextures = parseTextures(props, this.basePath);
      String var3 = props.getProperty("damage");
      if (var3 != null) {
         this.damagePercent = var3.contains("%");
         var3.replace("%", "");
         this.damage = this.parseRangeListInt(var3);
         this.damageMask = this.parseInt(props.getProperty("damageMask"), 0);
      }

      this.stackSize = this.parseRangeListInt(props.getProperty("stackSize"));
      this.enchantmentIds = this.parseRangeListInt(props.getProperty("enchantmentIDs"));
      this.enchantmentLevels = this.parseRangeListInt(props.getProperty("enchantmentLevels"));
      this.nbtTagValues = this.parseNbtTagValues(props);
      this.blend = Blender.parseBlend(props.getProperty("blend"));
      this.speed = this.parseInt(props.getProperty("speed"), 0);
      this.rotation = this.parseInt(props.getProperty("rotation"), 0);
      this.layer = this.parseInt(props.getProperty("layer"), 0);
      this.weight = this.parseInt(props.getProperty("weight"), 0);
      this.duration = this.parseInt(props.getProperty("duration"), 1);
   }

   private static String parseName(String path) {
      String var1 = path;
      int var2 = path.lastIndexOf(47);
      if (var2 >= 0) {
         var1 = path.substring(var2 + 1);
      }

      int var3 = var1.lastIndexOf(46);
      if (var3 >= 0) {
         var1 = var1.substring(0, var3);
      }

      return var1;
   }

   private static String parseBasePath(String path) {
      int var1 = path.lastIndexOf(47);
      return var1 < 0 ? "" : path.substring(0, var1);
   }

   private int parseType(String str) {
      if (str == null) {
         return 1;
      } else if (str.equals("item")) {
         return 1;
      } else if (str.equals("enchantment")) {
         return 2;
      } else if (str.equals("armor")) {
         return 3;
      } else {
         Config.warn("Unknown method: " + str);
         return 0;
      }
   }

   private int[] parseItems(String str, String str2) {
      if (str == null) {
         str = str2;
      }

      if (str == null) {
         return null;
      } else {
         str = str.trim();
         TreeSet var3 = new TreeSet();
         String[] var4 = Config.tokenize(str, " ");

         for (int var6 = 0; var6 < var4.length; var6++) {
            String var7 = var4[var6];
            int var5 = Config.parseInt(var7, -1);
            if (var5 >= 0) {
               var3.add(new Integer(var5));
            } else {
               if (var7.contains("-")) {
                  String[] var9 = Config.tokenize(var7, "-");
                  if (var9.length == 2) {
                     int var10 = Config.parseInt(var9[0], -1);
                     int var8 = Config.parseInt(var9[1], -1);
                     if (var10 >= 0 && var8 >= 0) {
                        int var11 = Math.min(var10, var8);
                        int var12 = Math.max(var10, var8);

                        for (int var13 = var11; var13 <= var12; var13++) {
                           var3.add(new Integer(var13));
                        }
                        continue;
                     }
                  }
               }

               Object var19 = Item.itemRegistry.getObject(var7);
               if (!(var19 instanceof Item)) {
                  Config.dbg("Item not found: " + var7);
               } else {
                  Item var20 = (Item)var19;
                  int var18 = Item.getIdFromItem(var20);
                  if (var18 < 0) {
                     Config.dbg("Item not found: " + var7);
                  } else {
                     var3.add(new Integer(var18));
                  }
               }
            }
         }

         Integer[] var16 = (Integer[])var3.toArray(new Integer[var3.size()]);
         int[] var17 = new int[var16.length];

         for (int var15 = 0; var15 < var17.length; var15++) {
            var17[var15] = var16[var15];
         }

         return var17;
      }
   }

   private static String parseTexture(String texStr, String texStr2, String texStr3, String path, String basePath) {
      if (texStr == null) {
         texStr = texStr2;
      }

      if (texStr == null) {
         texStr = texStr3;
      }

      if (texStr != null) {
         String var8 = ".png";
         if (texStr.endsWith(var8)) {
            texStr = texStr.substring(0, texStr.length() - var8.length());
         }

         return fixTextureName(texStr, basePath);
      } else {
         String var5 = path;
         int var6 = path.lastIndexOf(47);
         if (var6 >= 0) {
            var5 = path.substring(var6 + 1);
         }

         int var7 = var5.lastIndexOf(46);
         if (var7 >= 0) {
            var5 = var5.substring(0, var7);
         }

         return fixTextureName(var5, basePath);
      }
   }

   private static Map parseTextures(Properties props, String basePath) {
      String var2 = "texture.";
      Map var3 = getMatchingProperties(props, var2);
      if (var3.size() <= 0) {
         return null;
      } else {
         Set var4 = var3.keySet();
         LinkedHashMap var5 = new LinkedHashMap();

         for (String var6 : (Iterable<String>)(Iterable)var4) {
            String var7 = (String)var3.get(var6);
            var7 = fixTextureName(var7, basePath);
            if (var6.startsWith(var2)) {
               var6 = var6.substring(var2.length());
            }

            var5.put(var6, var7);
         }

         return var5;
      }
   }

   private static String fixTextureName(String iconName, String basePath) {
      iconName = TextureUtils.fixResourcePath(iconName, basePath);
      if (!iconName.startsWith(basePath) && !iconName.startsWith("textures/") && !iconName.startsWith("mcpatcher/")) {
         iconName = basePath + "/" + iconName;
      }

      if (iconName.endsWith(".png")) {
         iconName = iconName.substring(0, iconName.length() - 4);
      }

      String var2 = "textures/blocks/";
      if (iconName.startsWith(var2)) {
         iconName = iconName.substring(var2.length());
      }

      if (iconName.startsWith("/")) {
         iconName = iconName.substring(1);
      }

      return iconName;
   }

   private int parseInt(String str, int defVal) {
      if (str == null) {
         return defVal;
      } else {
         str = str.trim();
         int var3 = Config.parseInt(str, Integer.MIN_VALUE);
         if (var3 == Integer.MIN_VALUE) {
            Config.warn("Invalid integer: " + str);
            return defVal;
         } else {
            return var3;
         }
      }
   }

   private RangeListInt parseRangeListInt(String str) {
      if (str == null) {
         return null;
      } else {
         String[] var2 = Config.tokenize(str, " ");
         RangeListInt var3 = new RangeListInt();

         for (int var4 = 0; var4 < var2.length; var4++) {
            String var5 = var2[var4];
            RangeInt var6 = this.parseRangeInt(var5);
            if (var6 == null) {
               Config.warn("Invalid range list: " + str);
               return null;
            }

            var3.addRange(var6);
         }

         return var3;
      }
   }

   private RangeInt parseRangeInt(String str) {
      if (str == null) {
         return null;
      } else {
         str = str.trim();
         int var2 = str.length() - str.replace("-", "").length();
         if (var2 > 1) {
            Config.warn("Invalid range: " + str);
            return null;
         } else {
            String[] var3 = Config.tokenize(str, "- ");
            int[] var4 = new int[var3.length];

            for (int var5 = 0; var5 < var3.length; var5++) {
               String var6 = var3[var5];
               int var7 = Config.parseInt(var6, -1);
               if (var7 < 0) {
                  Config.warn("Invalid range: " + str);
                  return null;
               }

               var4[var5] = var7;
            }

            if (var4.length == 1) {
               int var10 = var4[0];
               if (str.startsWith("-")) {
                  return new RangeInt(-1, var10);
               } else {
                  return str.endsWith("-") ? new RangeInt(var10, -1) : new RangeInt(var10, var10);
               }
            } else if (var4.length == 2) {
               int var9 = Math.min(var4[0], var4[1]);
               int var11 = Math.max(var4[0], var4[1]);
               return new RangeInt(var9, var11);
            } else {
               Config.warn("Invalid range: " + str);
               return null;
            }
         }
      }
   }

   private NbtTagValue[] parseNbtTagValues(Properties props) {
      Map var2 = getMatchingProperties(props, "nbt.");
      if (var2.size() <= 0) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();

         for (String var6 : (Iterable<String>)(Iterable)var2.keySet()) {
            String var7 = (String)var2.get(var6);
            NbtTagValue var8 = new NbtTagValue(var6, var7);
            var3.add(var8);
         }

         return (NbtTagValue[])var3.toArray(new NbtTagValue[var3.size()]);
      }
   }

   private static Map getMatchingProperties(Properties props, String keyPrefix) {
      LinkedHashMap var2 = new LinkedHashMap();

      for (String var5 : (Iterable<String>)(Iterable)props.keySet()) {
         String var6 = props.getProperty(var5);
         if (var5.startsWith(keyPrefix)) {
            var2.put(var5, var6);
         }
      }

      return var2;
   }

   public boolean isValid(String path) {
      if (this.name == null || this.name.length() <= 0) {
         Config.warn("No name found: " + path);
         return false;
      } else if (this.basePath == null) {
         Config.warn("No base path found: " + path);
         return false;
      } else if (this.type == 0) {
         Config.warn("No type defined: " + path);
         return false;
      } else if ((this.type == 1 || this.type == 3) && this.items == null) {
         Config.warn("No items defined: " + path);
         return false;
      } else if (this.texture == null && this.mapTextures == null) {
         Config.warn("No texture specified: " + path);
         return false;
      } else {
         return true;
      }
   }

   public void updateIcons(TextureMap textureMap) {
      if (this.texture != null) {
         this.textureIcon = registerIcon(this.texture, textureMap);
      }

      if (this.mapTextures != null) {
         this.mapTextureIcons = new LinkedHashMap();

         for (String var4 : (Iterable<String>)(Iterable)this.mapTextures.keySet()) {
            String var5 = (String)this.mapTextures.get(var4);
            IIcon var6 = registerIcon(var5, textureMap);
            this.mapTextureIcons.put(var4, var6);
         }
      }
   }

   private static IIcon registerIcon(String tileName, TextureMap textureMap) {
      if (tileName == null) {
         return null;
      } else {
         String var2 = tileName;
         if (!tileName.contains("/")) {
            var2 = "textures/blocks/" + tileName;
         }

         String var3 = var2 + ".png";
         ResourceLocation var4 = new ResourceLocation(var3);
         boolean var5 = Config.hasResource(var4);
         if (!var5) {
            Config.warn("File not found: " + var3);
         }

         return textureMap.registerIcon(tileName);
      }
   }
}
