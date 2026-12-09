package net.minecraft.world.gen.layer;

public class GenLayerEdge extends GenLayer {
   private final GenLayerEdge.Mode field_151627_c;

   public GenLayerEdge(long par1, GenLayer par2, GenLayerEdge.Mode par3) {
      super(par1);
      this.parent = par2;
      this.field_151627_c = par3;
   }

   @Override
   public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
      switch (GenLayerEdge.SwitchMode.$SwitchMap$net$minecraft$world$gen$layer$GenLayerEdge$Mode[this.field_151627_c.ordinal()]) {
         case 1:
         default:
            return this.getIntsCoolWarm(areaX, areaY, areaWidth, areaHeight);
         case 2:
            return this.getIntsHeatIce(areaX, areaY, areaWidth, areaHeight);
         case 3:
            return this.getIntsSpecial(areaX, areaY, areaWidth, areaHeight);
      }
   }

   private int[] getIntsCoolWarm(int var1, int var2, int var3, int var4) {
      int var5 = var1 - 1;
      int var6 = var2 - 1;
      int var7 = 1 + var3 + 1;
      int var8 = 1 + var4 + 1;
      int[] var9 = this.parent.getInts(var5, var6, var7, var8);
      int[] var10 = IntCache.getIntCache(var3 * var4);

      for (int var11 = 0; var11 < var4; var11++) {
         for (int var12 = 0; var12 < var3; var12++) {
            this.initChunkSeed((long)(var12 + var1), (long)(var11 + var2));
            int var13 = var9[var12 + 1 + (var11 + 1) * var7];
            if (var13 == 1) {
               int var14 = var9[var12 + 1 + (var11 + 1 - 1) * var7];
               int var15 = var9[var12 + 1 + 1 + (var11 + 1) * var7];
               int var16 = var9[var12 + 1 - 1 + (var11 + 1) * var7];
               int var17 = var9[var12 + 1 + (var11 + 1 + 1) * var7];
               boolean var18 = var14 == 3 || var15 == 3 || var16 == 3 || var17 == 3;
               boolean var19 = var14 == 4 || var15 == 4 || var16 == 4 || var17 == 4;
               if (var18 || var19) {
                  var13 = 2;
               }
            }

            var10[var12 + var11 * var3] = var13;
         }
      }

      return var10;
   }

   private int[] getIntsHeatIce(int var1, int var2, int var3, int var4) {
      int var5 = var1 - 1;
      int var6 = var2 - 1;
      int var7 = 1 + var3 + 1;
      int var8 = 1 + var4 + 1;
      int[] var9 = this.parent.getInts(var5, var6, var7, var8);
      int[] var10 = IntCache.getIntCache(var3 * var4);

      for (int var11 = 0; var11 < var4; var11++) {
         for (int var12 = 0; var12 < var3; var12++) {
            int var13 = var9[var12 + 1 + (var11 + 1) * var7];
            if (var13 == 4) {
               int var14 = var9[var12 + 1 + (var11 + 1 - 1) * var7];
               int var15 = var9[var12 + 1 + 1 + (var11 + 1) * var7];
               int var16 = var9[var12 + 1 - 1 + (var11 + 1) * var7];
               int var17 = var9[var12 + 1 + (var11 + 1 + 1) * var7];
               boolean var18 = var14 == 2 || var15 == 2 || var16 == 2 || var17 == 2;
               boolean var19 = var14 == 1 || var15 == 1 || var16 == 1 || var17 == 1;
               if (var19 || var18) {
                  var13 = 3;
               }
            }

            var10[var12 + var11 * var3] = var13;
         }
      }

      return var10;
   }

   private int[] getIntsSpecial(int var1, int var2, int var3, int var4) {
      int[] var5 = this.parent.getInts(var1, var2, var3, var4);
      int[] var6 = IntCache.getIntCache(var3 * var4);

      for (int var7 = 0; var7 < var4; var7++) {
         for (int var8 = 0; var8 < var3; var8++) {
            this.initChunkSeed((long)(var8 + var1), (long)(var7 + var2));
            int var9 = var5[var8 + var7 * var3];
            if (var9 != 0 && this.nextInt(13) == 0) {
               var9 |= 1 + this.nextInt(15) << 8 & 3840;
            }

            var6[var8 + var7 * var3] = var9;
         }
      }

      return var6;
   }

   public static enum Mode {
      COOL_WARM("COOL_WARM", 0),
      HEAT_ICE("HEAT_ICE", 1),
      SPECIAL("SPECIAL", 2);

      private static final GenLayerEdge.Mode[] $VALUES = new GenLayerEdge.Mode[]{COOL_WARM, HEAT_ICE, SPECIAL};
      private static final GenLayerEdge.Mode[] $VALUES_2 = new GenLayerEdge.Mode[]{COOL_WARM, HEAT_ICE, SPECIAL};

      private Mode(String par3, int par4) {
      }
   }

   public static final class SwitchMode {
      public static final int[] $SwitchMap$net$minecraft$world$gen$layer$GenLayerEdge$Mode = new int[GenLayerEdge.Mode.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$world$gen$layer$GenLayerEdge$Mode[GenLayerEdge.Mode.COOL_WARM.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            $SwitchMap$net$minecraft$world$gen$layer$GenLayerEdge$Mode[GenLayerEdge.Mode.HEAT_ICE.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$world$gen$layer$GenLayerEdge$Mode[GenLayerEdge.Mode.SPECIAL.ordinal()] = 3;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
