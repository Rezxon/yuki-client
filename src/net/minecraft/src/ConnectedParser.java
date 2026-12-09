package net.minecraft.src;

import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.block.Block;
import net.minecraft.world.biome.BiomeGenBase;

public class ConnectedParser {
   private String context = null;
   private static final MatchBlock[] NO_MATCH_BLOCKS = new MatchBlock[0];

   public ConnectedParser(String context) {
      this.context = context;
   }

   public String parseName(String path) {
      String var2 = path;
      int var3 = path.lastIndexOf(47);
      if (var3 >= 0) {
         var2 = path.substring(var3 + 1);
      }

      int var4 = var2.lastIndexOf(46);
      if (var4 >= 0) {
         var2 = var2.substring(0, var4);
      }

      return var2;
   }

   public String parseBasePath(String path) {
      int var2 = path.lastIndexOf(47);
      return var2 < 0 ? "" : path.substring(0, var2);
   }

   public MatchBlock[] parseMatchBlocks(String propMatchBlocks) {
      if (propMatchBlocks == null) {
         return null;
      } else {
         ArrayList var2 = new ArrayList();
         String[] var3 = Config.tokenize(propMatchBlocks, " ");

         for (int var4 = 0; var4 < var3.length; var4++) {
            String var5 = var3[var4];
            MatchBlock[] var6 = this.parseMatchBlock(var5);
            if (var6 == null) {
               return NO_MATCH_BLOCKS;
            }

            var2.addAll(Arrays.asList(var6));
         }

         return (MatchBlock[])var2.toArray(new MatchBlock[var2.size()]);
      }
   }

   public MatchBlock[] parseMatchBlock(String blockStr) {
      if (blockStr == null) {
         return null;
      } else {
         blockStr = blockStr.trim();
         if (blockStr.length() <= 0) {
            return null;
         } else {
            String[] var2 = Config.tokenize(blockStr, ":");
            String var3 = "minecraft";
            boolean var4 = false;
            byte var5;
            if (var2.length > 1 && this.isFullBlockName(var2)) {
               var3 = var2[0];
               var5 = 1;
            } else {
               var3 = "minecraft";
               var5 = 0;
            }

            String var6 = var2[var5];
            String[] var7 = Arrays.copyOfRange(var2, var5 + 1, var2.length);
            Block[] var8 = this.parseBlockPart(var3, var6);
            if (var8 == null) {
               return null;
            } else {
               MatchBlock[] var9 = new MatchBlock[var8.length];

               for (int var10 = 0; var10 < var8.length; var10++) {
                  Block var11 = var8[var10];
                  int var12 = Block.getIdFromBlock(var11);
                  int[] var13 = null;
                  if (var7.length > 0) {
                     var13 = this.parseBlockMetadatas(var11, var7);
                     if (var13 == null) {
                        return null;
                     }
                  }

                  MatchBlock var14 = new MatchBlock(var12, var13);
                  var9[var10] = var14;
               }

               return var9;
            }
         }
      }
   }

   public boolean isFullBlockName(String[] parts) {
      if (parts.length < 2) {
         return false;
      } else {
         String var2 = parts[1];
         return var2.length() < 1 ? false : (this.startsWithDigit(var2) ? false : !var2.contains("="));
      }
   }

   public boolean startsWithDigit(String str) {
      if (str == null) {
         return false;
      } else if (str.length() < 1) {
         return false;
      } else {
         char var2 = str.charAt(0);
         return Character.isDigit(var2);
      }
   }

   public Block[] parseBlockPart(String domain, String blockPart) {
      if (this.startsWithDigit(blockPart)) {
         int[] var8 = this.parseIntList(blockPart);
         if (var8 == null) {
            return null;
         } else {
            Block[] var9 = new Block[var8.length];

            for (int var5 = 0; var5 < var8.length; var5++) {
               int var6 = var8[var5];
               Block var7 = Block.getBlockById(var6);
               if (var7 == null) {
                  this.warn("Block not found for id: " + var6);
                  return null;
               }

               var9[var5] = var7;
            }

            return var9;
         }
      } else {
         String var3 = domain + ":" + blockPart;
         Block var4 = Block.getBlockFromName(var3);
         if (var4 == null) {
            this.warn("Block not found for name: " + var3);
            return null;
         } else {
            return new Block[]{var4};
         }
      }
   }

   public int[] parseBlockMetadatas(Block block, String[] params) {
      if (params.length <= 0) {
         return null;
      } else {
         String var3 = params[0];
         if (this.startsWithDigit(var3)) {
            return this.parseIntList(var3);
         } else {
            this.warn("Invalid block metadata: " + var3);
            return null;
         }
      }
   }

   public BiomeGenBase[] parseBiomes(String str) {
      if (str == null) {
         return null;
      } else {
         String[] var2 = Config.tokenize(str, " ");
         ArrayList var3 = new ArrayList();

         for (int var4 = 0; var4 < var2.length; var4++) {
            String var5 = var2[var4];
            BiomeGenBase var6 = this.findBiome(var5);
            if (var6 == null) {
               this.warn("Biome not found: " + var5);
            } else {
               var3.add(var6);
            }
         }

         return (BiomeGenBase[])var3.toArray(new BiomeGenBase[var3.size()]);
      }
   }

   public BiomeGenBase findBiome(String biomeName) {
      biomeName = biomeName.toLowerCase();
      if (biomeName.equals("nether")) {
         return BiomeGenBase.hell;
      } else {
         BiomeGenBase[] var2 = BiomeGenBase.getBiomeGenArray();

         for (int var3 = 0; var3 < var2.length; var3++) {
            BiomeGenBase var4 = var2[var3];
            if (var4 != null) {
               String var5 = var4.biomeName.replace(" ", "").toLowerCase();
               if (var5.equals(biomeName)) {
                  return var4;
               }
            }
         }

         return null;
      }
   }

   public int parseInt(String str) {
      if (str == null) {
         return -1;
      } else {
         int var2 = Config.parseInt(str, -1);
         if (var2 < 0) {
            this.warn("Invalid number: " + str);
         }

         return var2;
      }
   }

   public int parseInt(String str, int defVal) {
      if (str == null) {
         return defVal;
      } else {
         int var3 = Config.parseInt(str, -1);
         if (var3 < 0) {
            this.warn("Invalid number: " + str);
            return defVal;
         } else {
            return var3;
         }
      }
   }

   public int[] parseIntList(String str) {
      if (str == null) {
         return null;
      } else {
         ArrayList var2 = new ArrayList();
         String[] var3 = Config.tokenize(str, " ,");

         for (int var4 = 0; var4 < var3.length; var4++) {
            String var5 = var3[var4];
            if (var5.contains("-")) {
               String[] var12 = Config.tokenize(var5, "-");
               if (var12.length != 2) {
                  this.warn("Invalid statusUpdateInterval: " + var5 + ", when parsing: " + str);
               } else {
                  int var7 = Config.parseInt(var12[0], -1);
                  int var8 = Config.parseInt(var12[1], -1);
                  if (var7 >= 0 && var8 >= 0 && var7 <= var8) {
                     for (int var9 = var7; var9 <= var8; var9++) {
                        var2.add(var9);
                     }
                  } else {
                     this.warn("Invalid statusUpdateInterval: " + var5 + ", when parsing: " + str);
                  }
               }
            } else {
               int var6 = Config.parseInt(var5, -1);
               if (var6 < 0) {
                  this.warn("Invalid number: " + var5 + ", when parsing: " + str);
               } else {
                  var2.add(var6);
               }
            }
         }

         int[] var10 = new int[var2.size()];

         for (int var11 = 0; var11 < var10.length; var11++) {
            var10[var11] = (Integer)var2.get(var11);
         }

         return var10;
      }
   }

   public void dbg(String str) {
      Config.dbg("" + this.context + ": " + str);
   }

   public void warn(String str) {
      Config.warn("" + this.context + ": " + str);
   }

   public RangeListInt parseRangeListInt(String str) {
      if (str == null) {
         return null;
      } else {
         RangeListInt var2 = new RangeListInt();
         String[] var3 = Config.tokenize(str, " ,");

         for (int var4 = 0; var4 < var3.length; var4++) {
            String var5 = var3[var4];
            RangeInt var6 = this.parseRangeInt(var5);
            if (var6 == null) {
               return null;
            }

            var2.addRange(var6);
         }

         return var2;
      }
   }

   private RangeInt parseRangeInt(String str) {
      if (str == null) {
         return null;
      } else if (str.indexOf(45) >= 0) {
         String[] var5 = Config.tokenize(str, "-");
         if (var5.length != 2) {
            this.warn("Invalid range: " + str);
            return null;
         } else {
            int var3 = Config.parseInt(var5[0], -1);
            int var4 = Config.parseInt(var5[1], -1);
            if (var3 >= 0 && var4 >= 0) {
               return new RangeInt(var3, var4);
            } else {
               this.warn("Invalid range: " + str);
               return null;
            }
         }
      } else {
         int var2 = Config.parseInt(str, -1);
         if (var2 < 0) {
            this.warn("Invalid integer: " + str);
            return null;
         } else {
            return new RangeInt(var2, var2);
         }
      }
   }

   public static boolean parseBoolean(String str) {
      return str == null ? false : str.toLowerCase().equals("true");
   }

   public static int parseColor(String str, int defVal) {
      if (str == null) {
         return defVal;
      } else {
         str = str.trim();

         try {
            return Integer.parseInt(str, 16) & 16777215;
         } catch (NumberFormatException var3) {
            return defVal;
         }
      }
   }
}
