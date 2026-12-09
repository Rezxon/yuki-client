package net.minecraft.src;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

public class CustomItems {
   private static CustomItemProperties[][] itemProperties = (CustomItemProperties[][])null;
   private static Map mapPotionIds = null;

   public static void updateIcons(TextureMap textureMap) {
      itemProperties = (CustomItemProperties[][])null;
      if (Config.method_420()) {
         IResourcePack[] var1 = Config.getResourcePacks();

         for (int var2 = var1.length - 1; var2 >= 0; var2--) {
            IResourcePack var3 = var1[var2];
            updateIcons(textureMap, var3);
         }

         updateIcons(textureMap, Config.getDefaultResourcePack());
      }
   }

   public static void updateIcons(TextureMap textureMap, IResourcePack rp) {
      String[] var2 = collectFiles(rp, "mcpatcher/cit/", ".properties");
      Map var3 = makeAutoImageProperties(rp);
      if (var3.size() > 0) {
         Set var4 = var3.keySet();
         String[] var5 = (String[])var4.toArray(new String[var4.size()]);
         var2 = (String[])Config.addObjectsToArray(var2, var5);
      }

      Arrays.sort((Object[])var2);
      List var13 = makePropertyList(itemProperties);

      for (int var14 = 0; var14 < var2.length; var14++) {
         String var6 = var2[var14];
         Config.dbg("CustomItems: " + var6);

         try {
            CustomItemProperties var7 = null;
            if (var3.containsKey(var6)) {
               var7 = (CustomItemProperties)var3.get(var6);
            }

            if (var7 == null) {
               ResourceLocation var8 = new ResourceLocation(var6);
               InputStream var9 = rp.getInputStream(var8);
               if (var9 == null) {
                  Config.warn("CustomItems file not found: " + var6);
                  continue;
               }

               Properties var10 = new Properties();
               var10.load(var9);
               var7 = new CustomItemProperties(var10, var6);
            }

            if (var7.isValid(var6)) {
               var7.updateIcons(textureMap);
               addToItemList(var7, var13);
            }
         } catch (FileNotFoundException var11) {
            Config.warn("CustomItems file not found: " + var6);
         } catch (IOException var12) {
            var12.printStackTrace();
         }
      }

      itemProperties = propertyListToArray(var13);
   }

   private static Map makeAutoImageProperties(IResourcePack rp) {
      HashMap var1 = new HashMap();
      var1.putAll(makePotionImageProperties(rp, false));
      var1.putAll(makePotionImageProperties(rp, true));
      return var1;
   }

   private static Map makePotionImageProperties(IResourcePack rp, boolean splash) {
      HashMap var2 = new HashMap();
      String var3 = "mcpatcher/cit/potion/";
      if (splash) {
         var3 = var3 + "splash/";
      } else {
         var3 = var3 + "normal/";
      }

      String var4 = ".png";
      String[] var5 = collectFiles(rp, var3, var4);

      for (int var6 = 0; var6 < var5.length; var6++) {
         String var7 = var5[var6];
         if (var7.startsWith(var3) && var7.endsWith(var4)) {
            String var8 = var7.substring(var3.length(), var7.length() - var4.length());
            Properties var9 = makePotionProperties(var8, splash, var7);
            if (var9 != null) {
               String var10 = var7.substring(0, var7.length() - var4.length()) + ".properties";
               CustomItemProperties var11 = new CustomItemProperties(var9, var10);
               var2.put(var10, var11);
            }
         } else {
            Config.warn("Invalid potion name: " + var7);
         }
      }

      return var2;
   }

   private static Properties makePotionProperties(String name, boolean splash, String path) {
      if (name.equals("empty") && !splash) {
         int var8 = Item.getIdFromItem(Items.glass_bottle);
         Properties var9 = new Properties();
         var9.put("type", "item");
         var9.put("items", "" + var8);
         return var9;
      } else {
         int var3 = Item.getIdFromItem(Items.potionitem);
         int[] var4 = (int[])getMapPotionIds().get(name);
         if (var4 == null) {
            Config.warn("Potion not found for image: " + path);
            return null;
         } else {
            StringBuffer var5 = new StringBuffer();

            for (int var6 = 0; var6 < var4.length; var6++) {
               int var7 = var4[var6];
               if (splash) {
                  var7 |= 16384;
               }

               if (var6 > 0) {
                  var5.append(" ");
               }

               var5.append(var7);
            }

            short var10 = 16447;
            Properties var11 = new Properties();
            var11.put("type", "item");
            var11.put("items", "" + var3);
            var11.put("damage", "" + var5.toString());
            var11.put("damageMask", "" + var10);
            return var11;
         }
      }
   }

   private static Map getMapPotionIds() {
      if (mapPotionIds == null) {
         mapPotionIds = new LinkedHashMap();
         mapPotionIds.put("water", new int[]{0});
         mapPotionIds.put("awkward", new int[]{16});
         mapPotionIds.put("thick", new int[]{32});
         mapPotionIds.put("potent", new int[]{48});
         mapPotionIds.put("regeneration", getPotionIds(1));
         mapPotionIds.put("moveSpeed", getPotionIds(2));
         mapPotionIds.put("fireResistance", getPotionIds(3));
         mapPotionIds.put("poison", getPotionIds(4));
         mapPotionIds.put("heal", getPotionIds(5));
         mapPotionIds.put("nightVision", getPotionIds(6));
         mapPotionIds.put("clear", getPotionIds(7));
         mapPotionIds.put("bungling", getPotionIds(23));
         mapPotionIds.put("charming", getPotionIds(39));
         mapPotionIds.put("rank", getPotionIds(55));
         mapPotionIds.put("weakness", getPotionIds(8));
         mapPotionIds.put("damageBoost", getPotionIds(9));
         mapPotionIds.put("moveSlowdown", getPotionIds(10));
         mapPotionIds.put("diffuse", getPotionIds(11));
         mapPotionIds.put("smooth", getPotionIds(27));
         mapPotionIds.put("refined", getPotionIds(43));
         mapPotionIds.put("acrid", getPotionIds(59));
         mapPotionIds.put("harm", getPotionIds(12));
         mapPotionIds.put("waterBreathing", getPotionIds(13));
         mapPotionIds.put("invisibility", getPotionIds(14));
         mapPotionIds.put("thin", getPotionIds(15));
         mapPotionIds.put("debonair", getPotionIds(31));
         mapPotionIds.put("sparkling", getPotionIds(47));
         mapPotionIds.put("stinky", getPotionIds(63));
      }

      return mapPotionIds;
   }

   private static int[] getPotionIds(int baseId) {
      return new int[]{baseId, baseId + 16, baseId + 32, baseId + 48};
   }

   private static int getPotionNameDamage(String name) {
      String var1 = "potion." + name;
      Potion[] var2 = Potion.potionTypes;

      for (int var3 = 0; var3 < var2.length; var3++) {
         Potion var4 = var2[var3];
         if (var4 != null) {
            String var5 = var4.getName();
            if (var1.equals(var5)) {
               return var4.getId();
            }
         }
      }

      return -1;
   }

   private static List makePropertyList(CustomItemProperties[][] propsArr) {
      ArrayList var1 = new ArrayList();
      if (propsArr != null) {
         for (int var2 = 0; var2 < propsArr.length; var2++) {
            CustomItemProperties[] var3 = propsArr[var2];
            ArrayList var4 = null;
            if (var3 != null) {
               var4 = new ArrayList<>(Arrays.asList(var3));
            }

            var1.add(var4);
         }
      }

      return var1;
   }

   private static String[] collectFiles(IResourcePack rp, String prefix, String suffix) {
      if (rp instanceof DefaultResourcePack) {
         return collectFilesDefault(rp);
      } else if (!(rp instanceof AbstractResourcePack)) {
         return new String[0];
      } else {
         AbstractResourcePack var3 = (AbstractResourcePack)rp;
         File var4 = ResourceUtils.getResourcePackFile(var3);
         return var4 == null
            ? new String[0]
            : (var4.isDirectory() ? collectFilesFolder(var4, "", prefix, suffix) : (var4.isFile() ? collectFilesZIP(var4, prefix, suffix) : new String[0]));
      }
   }

   private static String[] collectFilesDefault(IResourcePack rp) {
      return new String[0];
   }

   private static String[] collectFilesFolder(File tpFile, String basePath, String prefix, String suffix) {
      ArrayList var4 = new ArrayList();
      String var5 = "assets/minecraft/";
      File[] var6 = tpFile.listFiles();
      if (var6 == null) {
         return new String[0];
      } else {
         for (int var7 = 0; var7 < var6.length; var7++) {
            File var8 = var6[var7];
            if (var8.isFile()) {
               String var13 = basePath + var8.getName();
               if (var13.startsWith(var5)) {
                  var13 = var13.substring(var5.length());
                  if (var13.startsWith(prefix) && var13.endsWith(suffix)) {
                     var4.add(var13);
                  }
               }
            } else if (var8.isDirectory()) {
               String var9 = basePath + var8.getName() + "/";
               String[] var10 = collectFilesFolder(var8, var9, prefix, suffix);

               for (int var11 = 0; var11 < var10.length; var11++) {
                  String var12 = var10[var11];
                  var4.add(var12);
               }
            }
         }

         return (String[])var4.toArray(new String[var4.size()]);
      }
   }

   private static String[] collectFilesZIP(File tpFile, String prefix, String suffix) {
      ArrayList var3 = new ArrayList();
      String var4 = "assets/minecraft/";

      try {
         ZipFile var5 = new ZipFile(tpFile);
         Enumeration var6 = var5.entries();

         while (var6.hasMoreElements()) {
            ZipEntry var7 = (ZipEntry)var6.nextElement();
            String var8 = var7.getName();
            if (var8.startsWith(var4)) {
               var8 = var8.substring(var4.length());
               if (var8.startsWith(prefix) && var8.endsWith(suffix)) {
                  var3.add(var8);
               }
            }
         }

         var5.close();
         return (String[])var3.toArray(new String[var3.size()]);
      } catch (IOException var9) {
         var9.printStackTrace();
         return new String[0];
      }
   }

   private static CustomItemProperties[][] propertyListToArray(List list) {
      CustomItemProperties[][] var1 = new CustomItemProperties[list.size()][];

      for (int var2 = 0; var2 < list.size(); var2++) {
         List var3 = (List)list.get(var2);
         if (var3 != null) {
            CustomItemProperties[] var4 = (CustomItemProperties[])var3.toArray(new CustomItemProperties[var3.size()]);
            Arrays.sort(var4, new CustomItemsComparator());
            var1[var2] = var4;
         }
      }

      return var1;
   }

   private static void addToItemList(CustomItemProperties cp, List itemList) {
      if (cp.items != null) {
         for (int var2 = 0; var2 < cp.items.length; var2++) {
            int var3 = cp.items[var2];
            if (var3 <= 0) {
               Config.warn("Invalid item ID: " + var3);
            } else {
               addToList(cp, itemList, var3);
            }
         }
      }
   }

   private static void addToList(CustomItemProperties cp, List list, int id) {
      while (id >= list.size()) {
         list.add(null);
      }

      Object var3 = (List)list.get(id);
      if (var3 == null) {
         var3 = new ArrayList();
         list.set(id, var3);
      }

      ((List)var3).add(cp);
   }

   public static IIcon getCustomItemTexture(ItemStack itemStack, IIcon icon) {
      if (itemProperties == null) {
         return icon;
      } else if (itemStack == null) {
         return icon;
      } else {
         Item var2 = itemStack.getItem();
         int var3 = Item.getIdFromItem(var2);
         if (var3 >= 0 && var3 < itemProperties.length) {
            CustomItemProperties[] var4 = itemProperties[var3];
            if (var4 != null) {
               for (int var5 = 0; var5 < var4.length; var5++) {
                  CustomItemProperties var6 = var4[var5];
                  IIcon var7 = getCustomItemTexture(var6, itemStack, icon);
                  if (var7 != null) {
                     return var7;
                  }
               }
            }
         }

         return icon;
      }
   }

   public static IIcon getCustomPotionTexture(ItemPotion item, int damage) {
      if (itemProperties == null) {
         return null;
      } else {
         int var2 = Item.getIdFromItem(item);
         if (var2 >= 0 && var2 < itemProperties.length) {
            CustomItemProperties[] var3 = itemProperties[var2];
            if (var3 != null) {
               for (int var4 = 0; var4 < var3.length; var4++) {
                  CustomItemProperties var5 = var3[var4];
                  IIcon var6 = getCustomPotionTexture(var5, item, damage);
                  if (var6 != null) {
                     return var6;
                  }
               }
            }
         }

         return null;
      }
   }

   private static IIcon getCustomPotionTexture(CustomItemProperties cip, ItemPotion item, int damage) {
      if (cip.damage != null) {
         if (cip.damageMask != 0) {
            damage &= cip.damageMask;
         }

         if (!cip.damage.isInRange(damage)) {
            return null;
         }
      }

      return cip.textureIcon;
   }

   private static IIcon getCustomItemTexture(CustomItemProperties cip, ItemStack itemStack, IIcon icon) {
      Item var3 = itemStack.getItem();
      if (cip.damage != null) {
         int var4 = itemStack.getMetadata();
         if (cip.damageMask != 0) {
            var4 &= cip.damageMask;
         }

         int var5 = var3.getMaxDurability();
         if (cip.damagePercent) {
            var4 = (int)((double)(var4 * 100) / (double)var5);
         }

         if (!cip.damage.isInRange(var4)) {
            return null;
         }
      }

      if (cip.stackSize != null && !cip.stackSize.isInRange(itemStack.stackSize)) {
         return null;
      } else {
         if (cip.enchantmentIds != null) {
            int[] var6 = getEnchantmentIds(itemStack);
            boolean var7 = false;

            for (int var8 = 0; var8 < var6.length; var8++) {
               int var10 = var6[var8];
               if (cip.enchantmentIds.isInRange(var10)) {
                  var7 = true;
                  break;
               }
            }

            if (!var7) {
               return null;
            }
         }

         if (cip.enchantmentLevels != null) {
            int[] var12 = getEnchantmentLevels(itemStack);
            boolean var13 = false;

            for (int var9 = 0; var9 < var12.length; var9++) {
               int var11 = var12[var9];
               if (cip.enchantmentLevels.isInRange(var11)) {
                  var13 = true;
                  break;
               }
            }

            if (!var13) {
               return null;
            }
         }

         if (cip.nbtTagValues != null) {
         }

         return cip.textureIcon;
      }
   }

   private static int[] getEnchantmentIds(ItemStack itemStack) {
      Map var1 = EnchantmentHelper.getEnchantments(itemStack);
      Set var2 = var1.keySet();
      int[] var3 = new int[var2.size()];
      int var4 = 0;

      for (Integer var6 : (Iterable<Integer>)(Iterable)var2) {
         var3[var4] = var6;
         var4++;
      }

      return var3;
   }

   private static int[] getEnchantmentLevels(ItemStack itemStack) {
      Map var1 = EnchantmentHelper.getEnchantments(itemStack);
      Collection var2 = var1.values();
      int[] var3 = new int[var2.size()];
      int var4 = 0;

      for (Integer var6 : (Iterable<Integer>)(Iterable)var2) {
         var3[var4] = var6;
         var4++;
      }

      return var3;
   }

   public static ResourceLocation getLocationItemGlint(ItemStack par2ItemStack, ResourceLocation resItemGlint) {
      return resItemGlint;
   }
}
