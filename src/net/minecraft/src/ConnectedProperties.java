package net.minecraft.src;

import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

public class ConnectedProperties {
   public String name = null;
   public String basePath = null;
   public int[] matchBlocks = null;
   public String[] matchTiles = null;
   public int method = 0;
   public String[] tiles = null;
   public int connect = 0;
   public int faces = 63;
   public int[] metadatas = null;
   public BiomeGenBase[] biomes = null;
   public int minHeight = 0;
   public int maxHeight = 1024;
   public int renderPass = 0;
   public boolean innerSeams = false;
   public int width = 0;
   public int height = 0;
   public int[] weights = null;
   public int symmetry = 1;
   public int[] sumWeights = null;
   public int sumAllWeights = 1;
   public IIcon[] matchTileIcons = null;
   public IIcon[] tileIcons = null;
   public static final int METHOD_NONE = 0;
   public static final int METHOD_CTM = 1;
   public static final int METHOD_HORIZONTAL = 2;
   public static final int METHOD_TOP = 3;
   public static final int METHOD_RANDOM = 4;
   public static final int METHOD_REPEAT = 5;
   public static final int METHOD_VERTICAL = 6;
   public static final int METHOD_FIXED = 7;
   public static final int METHOD_HORIZONTAL_VERTICAL = 8;
   public static final int METHOD_VERTICAL_HORIZONTAL = 9;
   public static final int CONNECT_NONE = 0;
   public static final int CONNECT_BLOCK = 1;
   public static final int CONNECT_TILE = 2;
   public static final int CONNECT_MATERIAL = 3;
   public static final int CONNECT_UNKNOWN = 128;
   public static final int FACE_BOTTOM = 1;
   public static final int FACE_TOP = 2;
   public static final int FACE_EAST = 4;
   public static final int FACE_WEST = 8;
   public static final int FACE_NORTH = 16;
   public static final int FACE_SOUTH = 32;
   public static final int FACE_SIDES = 60;
   public static final int FACE_ALL = 63;
   public static final int FACE_UNKNOWN = 128;
   public static final int SYMMETRY_NONE = 1;
   public static final int SYMMETRY_OPPOSITE = 2;
   public static final int SYMMETRY_ALL = 6;
   public static final int SYMMETRY_UNKNOWN = 128;

   public ConnectedProperties(Properties props, String path) {
      this.name = parseName(path);
      this.basePath = parseBasePath(path);
      this.matchBlocks = parseBlockIds(props.getProperty("matchBlocks"));
      this.matchTiles = this.parseMatchTiles(props.getProperty("matchTiles"));
      this.method = parseMethod(props.getProperty("method"));
      this.tiles = this.parseTileNames(props.getProperty("tiles"));
      this.connect = parseConnect(props.getProperty("connect"));
      this.faces = parseFaces(props.getProperty("faces"));
      this.metadatas = parseInts(props.getProperty("metadata"));
      this.biomes = parseBiomes(props.getProperty("biomes"));
      this.minHeight = parseInt(props.getProperty("minHeight"), -1);
      this.maxHeight = parseInt(props.getProperty("maxHeight"), 1024);
      this.renderPass = parseInt(props.getProperty("renderPass"));
      this.innerSeams = parseBoolean(props.getProperty("innerSeams"));
      this.width = parseInt(props.getProperty("width"));
      this.height = parseInt(props.getProperty("height"));
      this.weights = parseInts(props.getProperty("weights"));
      this.symmetry = parseSymmetry(props.getProperty("symmetry"));
   }

   private String[] parseMatchTiles(String str) {
      if (str == null) {
         return null;
      } else {
         String[] var2 = Config.tokenize(str, " ");

         for (int var3 = 0; var3 < var2.length; var3++) {
            String var4 = var2[var3];
            if (var4.endsWith(".png")) {
               var4 = var4.substring(0, var4.length() - 4);
            }

            var4 = TextureUtils.fixResourcePath(var4, this.basePath);
            var2[var3] = var4;
         }

         return var2;
      }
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

   private static BiomeGenBase[] parseBiomes(String str) {
      if (str == null) {
         return null;
      } else {
         String[] var1 = Config.tokenize(str, " ");
         ArrayList var2 = new ArrayList();

         for (int var3 = 0; var3 < var1.length; var3++) {
            String var4 = var1[var3];
            BiomeGenBase var5 = findBiome(var4);
            if (var5 == null) {
               Config.warn("Biome not found: " + var4);
            } else {
               var2.add(var5);
            }
         }

         return (BiomeGenBase[])var2.toArray(new BiomeGenBase[var2.size()]);
      }
   }

   private static BiomeGenBase findBiome(String biomeName) {
      biomeName = biomeName.toLowerCase();
      BiomeGenBase[] var1 = BiomeGenBase.getBiomeGenArray();

      for (int var2 = 0; var2 < var1.length; var2++) {
         BiomeGenBase var3 = var1[var2];
         if (var3 != null) {
            String var4 = var3.biomeName.replace(" ", "").toLowerCase();
            if (var4.equals(biomeName)) {
               return var3;
            }
         }
      }

      return null;
   }

   private String[] parseTileNames(String str) {
      if (str == null) {
         return null;
      } else {
         ArrayList var2 = new ArrayList();
         String[] var3 = Config.tokenize(str, " ,");

         for (int var4 = 0; var4 < var3.length; var4++) {
            String var5 = var3[var4];
            if (var5.contains("-")) {
               String[] var6 = Config.tokenize(var5, "-");
               if (var6.length == 2) {
                  int var7 = Config.parseInt(var6[0], -1);
                  int var8 = Config.parseInt(var6[1], -1);
                  if (var7 >= 0 && var8 >= 0) {
                     if (var7 <= var8) {
                        for (int var9 = var7; var9 <= var8; var9++) {
                           var2.add(String.valueOf(var9));
                        }
                        continue;
                     }

                     Config.warn("Invalid statusUpdateInterval: " + var5 + ", when parsing: " + str);
                     continue;
                  }
               }
            }

            var2.add(var5);
         }

         String[] var10 = (String[])var2.toArray(new String[var2.size()]);

         for (int var11 = 0; var11 < var10.length; var11++) {
            String var12 = var10[var11];
            var12 = TextureUtils.fixResourcePath(var12, this.basePath);
            if (!var12.startsWith(this.basePath) && !var12.startsWith("textures/") && !var12.startsWith("mcpatcher/")) {
               var12 = this.basePath + "/" + var12;
            }

            if (var12.endsWith(".png")) {
               var12 = var12.substring(0, var12.length() - 4);
            }

            String var14 = "textures/blocks/";
            if (var12.startsWith(var14)) {
               var12 = var12.substring(var14.length());
            }

            if (var12.startsWith("/")) {
               var12 = var12.substring(1);
            }

            var10[var11] = var12;
         }

         return var10;
      }
   }

   private static int parseInt(String str) {
      if (str == null) {
         return -1;
      } else {
         int var1 = Config.parseInt(str, -1);
         if (var1 < 0) {
            Config.warn("Invalid number: " + str);
         }

         return var1;
      }
   }

   private static int parseInt(String str, int defVal) {
      if (str == null) {
         return defVal;
      } else {
         int var2 = Config.parseInt(str, -1);
         if (var2 < 0) {
            Config.warn("Invalid number: " + str);
            return defVal;
         } else {
            return var2;
         }
      }
   }

   private static boolean parseBoolean(String str) {
      return str == null ? false : str.toLowerCase().equals("true");
   }

   private static int parseSymmetry(String str) {
      if (str == null) {
         return 1;
      } else if (str.equals("opposite")) {
         return 2;
      } else if (str.equals("all")) {
         return 6;
      } else {
         Config.warn("Unknown symmetry: " + str);
         return 1;
      }
   }

   private static int parseFaces(String str) {
      if (str == null) {
         return 63;
      } else {
         String[] var1 = Config.tokenize(str, " ,");
         int var2 = 0;

         for (int var3 = 0; var3 < var1.length; var3++) {
            String var4 = var1[var3];
            int var5 = parseFace(var4);
            var2 |= var5;
         }

         return var2;
      }
   }

   private static int parseFace(String str) {
      str = str.toLowerCase();
      if (str.equals("bottom")) {
         return 1;
      } else if (str.equals("top")) {
         return 2;
      } else if (str.equals("north")) {
         return 4;
      } else if (str.equals("south")) {
         return 8;
      } else if (str.equals("east")) {
         return 32;
      } else if (str.equals("west")) {
         return 16;
      } else if (str.equals("sides")) {
         return 60;
      } else if (str.equals("all")) {
         return 63;
      } else {
         Config.warn("Unknown face: " + str);
         return 128;
      }
   }

   private static int parseConnect(String str) {
      if (str == null) {
         return 0;
      } else if (str.equals("block")) {
         return 1;
      } else if (str.equals("tile")) {
         return 2;
      } else if (str.equals("material")) {
         return 3;
      } else {
         Config.warn("Unknown connect: " + str);
         return 128;
      }
   }

   private static int[] parseInts(String str) {
      if (str == null) {
         return null;
      } else {
         ArrayList var1 = new ArrayList();
         String[] var2 = Config.tokenize(str, " ,");

         for (int var3 = 0; var3 < var2.length; var3++) {
            String var4 = var2[var3];
            if (var4.contains("-")) {
               String[] var11 = Config.tokenize(var4, "-");
               if (var11.length != 2) {
                  Config.warn("Invalid statusUpdateInterval: " + var4 + ", when parsing: " + str);
               } else {
                  int var6 = Config.parseInt(var11[0], -1);
                  int var7 = Config.parseInt(var11[1], -1);
                  if (var6 >= 0 && var7 >= 0 && var6 <= var7) {
                     for (int var8 = var6; var8 <= var7; var8++) {
                        var1.add(var8);
                     }
                  } else {
                     Config.warn("Invalid statusUpdateInterval: " + var4 + ", when parsing: " + str);
                  }
               }
            } else {
               int var5 = Config.parseInt(var4, -1);
               if (var5 < 0) {
                  Config.warn("Invalid number: " + var4 + ", when parsing: " + str);
               } else {
                  var1.add(var5);
               }
            }
         }

         int[] var9 = new int[var1.size()];

         for (int var10 = 0; var10 < var9.length; var10++) {
            var9[var10] = (Integer)var1.get(var10);
         }

         return var9;
      }
   }

   private static int[] parseBlockIds(String str) {
      if (str == null) {
         return null;
      } else {
         ArrayList var1 = new ArrayList();
         String[] var2 = Config.tokenize(str, " ,");

         for (int var3 = 0; var3 < var2.length; var3++) {
            String var4 = var2[var3];
            if (var4.contains("-")) {
               String[] var11 = Config.tokenize(var4, "-");
               if (var11.length != 2) {
                  Config.warn("Invalid statusUpdateInterval: " + var4 + ", when parsing: " + str);
               } else {
                  int var6 = parseBlockId(var11[0]);
                  int var7 = parseBlockId(var11[1]);
                  if (var6 >= 0 && var7 >= 0 && var6 <= var7) {
                     for (int var8 = var6; var8 <= var7; var8++) {
                        var1.add(var8);
                     }
                  } else {
                     Config.warn("Invalid statusUpdateInterval: " + var4 + ", when parsing: " + str);
                  }
               }
            } else {
               int var5 = parseBlockId(var4);
               if (var5 < 0) {
                  Config.warn("Invalid block ID: " + var4 + ", when parsing: " + str);
               } else {
                  var1.add(var5);
               }
            }
         }

         int[] var9 = new int[var1.size()];

         for (int var10 = 0; var10 < var9.length; var10++) {
            var9[var10] = (Integer)var1.get(var10);
         }

         return var9;
      }
   }

   private static int parseBlockId(String blockStr) {
      int var1 = Config.parseInt(blockStr, -1);
      if (var1 >= 0) {
         return var1;
      } else {
         Block var2 = Block.getBlockFromName(blockStr);
         return var2 != null ? Block.getIdFromBlock(var2) : -1;
      }
   }

   private static int parseMethod(String str) {
      if (str == null) {
         return 1;
      } else if (str.equals("ctm") || str.equals("glass")) {
         return 1;
      } else if (str.equals("horizontal") || str.equals("bookshelf")) {
         return 2;
      } else if (str.equals("vertical")) {
         return 6;
      } else if (str.equals("top")) {
         return 3;
      } else if (str.equals("random")) {
         return 4;
      } else if (str.equals("repeat")) {
         return 5;
      } else if (str.equals("fixed")) {
         return 7;
      } else if (str.equals("horizontal+vertical") || str.equals("h+v")) {
         return 8;
      } else if (!str.equals("vertical+horizontal") && !str.equals("v+h")) {
         Config.warn("Unknown method: " + str);
         return 0;
      } else {
         return 9;
      }
   }

   public boolean isValid(String path) {
      if (this.name == null || this.name.length() <= 0) {
         Config.warn("No name found: " + path);
         return false;
      } else if (this.basePath == null) {
         Config.warn("No base path found: " + path);
         return false;
      } else {
         if (this.matchBlocks == null) {
            this.matchBlocks = this.detectMatchBlocks();
         }

         if (this.matchTiles == null && this.matchBlocks == null) {
            this.matchTiles = this.detectMatchTiles();
         }

         if (this.matchBlocks == null && this.matchTiles == null) {
            Config.warn("No matchBlocks or matchTiles specified: " + path);
            return false;
         } else if (this.method == 0) {
            Config.warn("No method: " + path);
            return false;
         } else if (this.tiles != null && this.tiles.length > 0) {
            if (this.connect == 0) {
               this.connect = this.detectConnect();
            }

            if (this.connect == 128) {
               Config.warn("Invalid connect in: " + path);
               return false;
            } else if (this.renderPass > 0) {
               Config.warn("Render pass not supported: " + this.renderPass);
               return false;
            } else if ((this.faces & 128) != 0) {
               Config.warn("Invalid faces in: " + path);
               return false;
            } else if ((this.symmetry & 128) != 0) {
               Config.warn("Invalid symmetry in: " + path);
               return false;
            } else {
               switch (this.method) {
                  case 1:
                     return this.isValidCtm(path);
                  case 2:
                     return this.isValidHorizontal(path);
                  case 3:
                     return this.isValidTop(path);
                  case 4:
                     return this.isValidRandom(path);
                  case 5:
                     return this.isValidRepeat(path);
                  case 6:
                     return this.isValidVertical(path);
                  case 7:
                     return this.isValidFixed(path);
                  case 8:
                     return this.isValidHorizontalVertical(path);
                  case 9:
                     return this.isValidVerticalHorizontal(path);
                  default:
                     Config.warn("Unknown method: " + path);
                     return false;
               }
            }
         } else {
            Config.warn("No tiles specified: " + path);
            return false;
         }
      }
   }

   private int detectConnect() {
      return this.matchBlocks != null ? 1 : (this.matchTiles != null ? 2 : 128);
   }

   private int[] detectMatchBlocks() {
      if (!this.name.startsWith("block")) {
         return null;
      } else {
         int var1 = "block".length();

         int var2;
         for (var2 = var1; var2 < this.name.length(); var2++) {
            char var3 = this.name.charAt(var2);
            if (var3 < '0' || var3 > '9') {
               break;
            }
         }

         if (var2 == var1) {
            return null;
         } else {
            String var5 = this.name.substring(var1, var2);
            int var4 = Config.parseInt(var5, -1);
            return var4 < 0 ? null : new int[]{var4};
         }
      }
   }

   private String[] detectMatchTiles() {
      IIcon var1 = getIcon(this.name);
      return var1 == null ? null : new String[]{this.name};
   }

   private static IIcon getIcon(String iconName) {
      return TextureMap.textureMapBlocks.method_667(iconName);
   }

   private boolean isValidCtm(String path) {
      if (this.tiles == null) {
         this.tiles = this.parseTileNames("0-11 16-27 32-43 48-58");
      }

      if (this.tiles.length < 47) {
         Config.warn("Invalid tiles, must be at least 47: " + path);
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidHorizontal(String path) {
      if (this.tiles == null) {
         this.tiles = this.parseTileNames("12-15");
      }

      if (this.tiles.length != 4) {
         Config.warn("Invalid tiles, must be exactly 4: " + path);
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidVertical(String path) {
      if (this.tiles == null) {
         Config.warn("No tiles defined for vertical: " + path);
         return false;
      } else if (this.tiles.length != 4) {
         Config.warn("Invalid tiles, must be exactly 4: " + path);
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidHorizontalVertical(String path) {
      if (this.tiles == null) {
         Config.warn("No tiles defined for horizontal+vertical: " + path);
         return false;
      } else if (this.tiles.length != 7) {
         Config.warn("Invalid tiles, must be exactly 7: " + path);
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidVerticalHorizontal(String path) {
      if (this.tiles == null) {
         Config.warn("No tiles defined for vertical+horizontal: " + path);
         return false;
      } else if (this.tiles.length != 7) {
         Config.warn("Invalid tiles, must be exactly 7: " + path);
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidRandom(String path) {
      if (this.tiles != null && this.tiles.length > 0) {
         if (this.weights != null) {
            if (this.weights.length > this.tiles.length) {
               Config.warn("More weights defined than tiles, trimming weights: " + path);
               int[] var2 = new int[this.tiles.length];
               System.arraycopy(this.weights, 0, var2, 0, var2.length);
               this.weights = var2;
            }

            if (this.weights.length < this.tiles.length) {
               Config.warn("Less weights defined than tiles, expanding weights: " + path);
               int[] var5 = new int[this.tiles.length];
               System.arraycopy(this.weights, 0, var5, 0, this.weights.length);
               int var3 = this.getAverage(this.weights);

               for (int var4 = this.weights.length; var4 < var5.length; var4++) {
                  var5[var4] = var3;
               }

               this.weights = var5;
            }

            this.sumWeights = new int[this.weights.length];
            int var7 = 0;

            for (int var6 = 0; var6 < this.weights.length; var6++) {
               var7 += this.weights[var6];
               this.sumWeights[var6] = var7;
            }

            this.sumAllWeights = var7;
            if (this.sumAllWeights <= 0) {
               Config.warn("Invalid sum of all weights: " + var7);
               this.sumAllWeights = 1;
            }
         }

         return true;
      } else {
         Config.warn("Tiles not defined: " + path);
         return false;
      }
   }

   private int getAverage(int[] vals) {
      if (vals.length <= 0) {
         return 0;
      } else {
         int var2 = 0;

         for (int var3 = 0; var3 < vals.length; var3++) {
            int var4 = vals[var3];
            var2 += var4;
         }

         return var2 / vals.length;
      }
   }

   private boolean isValidRepeat(String path) {
      if (this.tiles == null) {
         Config.warn("Tiles not defined: " + path);
         return false;
      } else if (this.width <= 0 || this.width > 16) {
         Config.warn("Invalid width: " + path);
         return false;
      } else if (this.height > 0 && this.height <= 16) {
         if (this.tiles.length != this.width * this.height) {
            Config.warn("Number of tiles does not equal width x height: " + path);
            return false;
         } else {
            return true;
         }
      } else {
         Config.warn("Invalid height: " + path);
         return false;
      }
   }

   private boolean isValidFixed(String path) {
      if (this.tiles == null) {
         Config.warn("Tiles not defined: " + path);
         return false;
      } else if (this.tiles.length != 1) {
         Config.warn("Number of tiles should be 1 for method: fixed.");
         return false;
      } else {
         return true;
      }
   }

   private boolean isValidTop(String path) {
      if (this.tiles == null) {
         this.tiles = this.parseTileNames("66");
      }

      if (this.tiles.length != 1) {
         Config.warn("Invalid tiles, must be exactly 1: " + path);
         return false;
      } else {
         return true;
      }
   }

   public void updateIcons(TextureMap textureMap) {
      if (this.matchTiles != null) {
         this.matchTileIcons = registerIcons(this.matchTiles, textureMap);
      }

      if (this.tiles != null) {
         this.tileIcons = registerIcons(this.tiles, textureMap);
      }
   }

   private static IIcon[] registerIcons(String[] tileNames, TextureMap textureMap) {
      if (tileNames == null) {
         return null;
      } else {
         ArrayList var2 = new ArrayList();

         for (int var3 = 0; var3 < tileNames.length; var3++) {
            String var4 = tileNames[var3];
            String var5 = var4;
            if (!var4.contains("/")) {
               var5 = "textures/blocks/" + var4;
            }

            String var6 = var5 + ".png";
            ResourceLocation var7 = new ResourceLocation(var6);
            boolean var8 = Config.hasResource(var7);
            if (!var8) {
               Config.warn("File not found: " + var6);
            }

            IIcon var9 = textureMap.registerIcon(var4);
            var2.add(var9);
         }

         return (IIcon[])var2.toArray(new IIcon[var2.size()]);
      }
   }

   @Override
   public String toString() {
      return "CTM name: "
         + this.name
         + ", basePath: "
         + this.basePath
         + ", matchBlocks: "
         + Config.arrayToString(this.matchBlocks)
         + ", matchTiles: "
         + Config.arrayToString(this.matchTiles);
   }
}
