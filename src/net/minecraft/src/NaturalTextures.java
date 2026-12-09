package net.minecraft.src;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

public class NaturalTextures {
   private static NaturalProperties[] propertiesByIndex = new NaturalProperties[0];

   public static void update() {
      propertiesByIndex = new NaturalProperties[0];
      if (Config.method_377()) {
         String var0 = "optifine/natural.properties";

         try {
            ResourceLocation var1 = new ResourceLocation(var0);
            if (!Config.hasResource(var1)) {
               Config.dbg("NaturalTextures: configuration \"" + var0 + "\" not found");
               propertiesByIndex = makeDefaultProperties();
               return;
            }

            InputStream var2 = Config.getResourceStream(var1);
            ArrayList var3 = new ArrayList(256);
            String var4 = Config.readInputStream(var2);
            var2.close();
            String[] var5 = Config.tokenize(var4, "\n\r");
            Config.dbg("Natural Textures: Parsing configuration \"" + var0 + "\"");

            for (int var6 = 0; var6 < var5.length; var6++) {
               String var7 = var5[var6].trim();
               if (!var7.startsWith("#")) {
                  String[] var8 = Config.tokenize(var7, "=");
                  if (var8.length != 2) {
                     Config.warn("Natural Textures: Invalid \"" + var0 + "\" line: " + var7);
                  } else {
                     String var9 = var8[0].trim();
                     String var10 = var8[1].trim();
                     TextureAtlasSprite var11 = TextureMap.textureMapBlocks.method_667(var9);
                     if (var11 == null) {
                        Config.warn("Natural Textures: Texture not found: \"" + var0 + "\" line: " + var7);
                     } else {
                        int var12 = var11.getIndexInMap();
                        if (var12 < 0) {
                           Config.warn("Natural Textures: Invalid \"" + var0 + "\" line: " + var7);
                        } else {
                           NaturalProperties var13 = new NaturalProperties(var10);
                           if (var13.isValid()) {
                              while (var3.size() <= var12) {
                                 var3.add(null);
                              }

                              var3.set(var12, var13);
                              Config.dbg("NaturalTextures: " + var9 + " = " + var10);
                           }
                        }
                     }
                  }
               }
            }

            propertiesByIndex = (NaturalProperties[])var3.toArray(new NaturalProperties[var3.size()]);
         } catch (FileNotFoundException var14) {
            Config.warn("NaturalTextures: configuration \"" + var0 + "\" not found");
            propertiesByIndex = makeDefaultProperties();
            return;
         } catch (Exception var151) {
            var151.printStackTrace();
         }
      }
   }

   public static NaturalProperties getNaturalProperties(IIcon icon) {
      if (!(icon instanceof TextureAtlasSprite)) {
         return null;
      } else {
         TextureAtlasSprite var1 = (TextureAtlasSprite)icon;
         int var2 = var1.getIndexInMap();
         return var2 >= 0 && var2 < propertiesByIndex.length ? propertiesByIndex[var2] : null;
      }
   }

   private static NaturalProperties[] makeDefaultProperties() {
      Config.dbg("NaturalTextures: Checking default configuration.");
      ArrayList var0 = new ArrayList();
      setIconProperties(var0, "grass_top", "4F");
      setIconProperties(var0, "stone", "2F");
      setIconProperties(var0, "dirt", "4F");
      setIconProperties(var0, "grass_side", "F");
      setIconProperties(var0, "grass_side_overlay", "F");
      setIconProperties(var0, "stone_slab_top", "F");
      setIconProperties(var0, "bedrock", "2F");
      setIconProperties(var0, "sand", "4F");
      setIconProperties(var0, "gravel", "2");
      setIconProperties(var0, "log_oak", "2F");
      setIconProperties(var0, "log_oak_top", "4F");
      setIconProperties(var0, "gold_ore", "2F");
      setIconProperties(var0, "iron_ore", "2F");
      setIconProperties(var0, "coal_ore", "2F");
      setIconProperties(var0, "diamond_ore", "2F");
      setIconProperties(var0, "redstone_ore", "2F");
      setIconProperties(var0, "lapis_ore", "2F");
      setIconProperties(var0, "obsidian", "4F");
      setIconProperties(var0, "leaves_oak", "2F");
      setIconProperties(var0, "leaves_oak_opaque", "2F");
      setIconProperties(var0, "leaves_jungle", "2");
      setIconProperties(var0, "leaves_jungle_opaque", "2");
      setIconProperties(var0, "snow", "4F");
      setIconProperties(var0, "grass_side_snowed", "F");
      setIconProperties(var0, "cactus_side", "2F");
      setIconProperties(var0, "clay", "4F");
      setIconProperties(var0, "mycelium_side", "F");
      setIconProperties(var0, "mycelium_top", "4F");
      setIconProperties(var0, "farmland_wet", "2F");
      setIconProperties(var0, "farmland_dry", "2F");
      setIconProperties(var0, "netherrack", "4F");
      setIconProperties(var0, "soul_sand", "4F");
      setIconProperties(var0, "glowstone", "4");
      setIconProperties(var0, "log_spruce", "2F");
      setIconProperties(var0, "log_birch", "F");
      setIconProperties(var0, "leaves_spruce", "2F");
      setIconProperties(var0, "leaves_spruce_opaque", "2F");
      setIconProperties(var0, "log_jungle", "2F");
      setIconProperties(var0, "end_stone", "4");
      setIconProperties(var0, "sandstone_top", "4");
      setIconProperties(var0, "sandstone_bottom", "4F");
      setIconProperties(var0, "redstone_lamp_on", "4F");
      return (NaturalProperties[])var0.toArray(new NaturalProperties[var0.size()]);
   }

   private static void setIconProperties(List propsList, String iconName, String propStr) {
      TextureMap var3 = TextureMap.textureMapBlocks;
      TextureAtlasSprite var4 = var3.method_667(iconName);
      if (var4 == null) {
         Config.warn("*** NaturalProperties: Icon not found: " + iconName + " ***");
      } else if (!(var4 instanceof TextureAtlasSprite)) {
         Config.warn("*** NaturalProperties: Icon is not IconStitched: " + iconName + ": " + var4.getClass().getName() + " ***");
      } else {
         int var5 = var4.getIndexInMap();
         if (var5 < 0) {
            Config.warn("*** NaturalProperties: Invalid index for icon: " + iconName + ": " + var5 + " ***");
         } else if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/" + iconName + ".png"))) {
            while (var5 >= propsList.size()) {
               propsList.add(null);
            }

            NaturalProperties var6 = new NaturalProperties(propStr);
            propsList.set(var5, var6);
            Config.dbg("NaturalTextures: " + iconName + " = " + propStr);
         }
      }
   }
}
