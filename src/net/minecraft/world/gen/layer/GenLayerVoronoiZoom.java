package net.minecraft.world.gen.layer;

public class GenLayerVoronoiZoom extends GenLayer {
   public GenLayerVoronoiZoom(long par1, GenLayer par2) {
      super(par1);
      super.parent = par2;
   }

   @Override
   public int[] getInts(int areaX, int areaY, int areaWidth, int areaHeight) {
      areaX -= 2;
      areaY -= 2;
      int var5 = areaX >> 2;
      int var6 = areaY >> 2;
      int var7 = (areaWidth >> 2) + 2;
      int var8 = (areaHeight >> 2) + 2;
      int[] var9 = this.parent.getInts(var5, var6, var7, var8);
      int var10 = var7 - 1 << 2;
      int var11 = var8 - 1 << 2;
      int[] var12 = IntCache.getIntCache(var10 * var11);

      for (int var14 = 0; var14 < var8 - 1; var14++) {
         int var13 = 0;
         int var15 = var9[var13 + 0 + (var14 + 0) * var7];

         for (int var16 = var9[var13 + 0 + (var14 + 1) * var7]; var13 < var7 - 1; var13++) {
            double var17 = 115.2 * 0.03125;
            this.initChunkSeed((long)(var13 + var5 << 2), (long)(var14 + var6 << 2));
            double var19 = ((double)this.nextInt(1024) / (double)1024 - 0.7708333F * 0.648648665367556) * 1.0535715F * 3.4169490420794393;
            double var21 = ((double)this.nextInt(1024) / (double)1024 - 0.7555555835770983 * 0.6617647F) * 5.727272525552883 * 0.62857145F;
            this.initChunkSeed((long)(var13 + var5 + 1 << 2), (long)(var14 + var6 << 2));
            double var23 = ((double)this.nextInt(1024) / (double)1024 - 0.42682927201575716 * 1.1714286F) * 4.2941175F * 0.8383562027166538 + (double)4;
            double var25 = ((double)this.nextInt(1024) / (double)1024 - 1.2463768F * 0.4011628096041784) * 20.117646406369246 * 0.17894737F;
            this.initChunkSeed((long)(var13 + var5 << 2), (long)(var14 + var6 + 1 << 2));
            double var27 = ((double)this.nextInt(1024) / (double)1024 - 1.5762712F * 0.3172043031082634) * 2.8051948746816184 * 1.2833333F;
            double var29 = ((double)this.nextInt(1024) / (double)1024 - 1.425F * 0.35087720472359923) * 4.4999999329447755 * 0.8F + (double)4;
            this.initChunkSeed((long)(var13 + var5 + 1 << 2), (long)(var14 + var6 + 1 << 2));
            double var31 = ((double)this.nextInt(1024) / (double)1024 - 0.369863F * 1.3518518891558573) * 0.9836066F * 3.659999927282335 + (double)4;
            double var33 = ((double)this.nextInt(1024) / (double)1024 - 0.37037036382939437 * 1.35F) * 0.92391306F * 3.896470511730156 + (double)4;
            int var35 = var9[var13 + 1 + (var14 + 0) * var7] & 0xFF;
            int var36 = var9[var13 + 1 + (var14 + 1) * var7] & 0xFF;

            for (int var37 = 0; var37 < 4; var37++) {
               int var38 = ((var14 << 2) + var37) * var10 + (var13 << 2);

               for (int var39 = 0; var39 < 4; var39++) {
                  double var40 = ((double)var37 - var21) * ((double)var37 - var21) + ((double)var39 - var19) * ((double)var39 - var19);
                  double var42 = ((double)var37 - var25) * ((double)var37 - var25) + ((double)var39 - var23) * ((double)var39 - var23);
                  double var44 = ((double)var37 - var29) * ((double)var37 - var29) + ((double)var39 - var27) * ((double)var39 - var27);
                  double var46 = ((double)var37 - var33) * ((double)var37 - var33) + ((double)var39 - var31) * ((double)var39 - var31);
                  if (var40 < var42 && var40 < var44 && var40 < var46) {
                     var12[var38++] = var15;
                  } else if (var42 < var40 && var42 < var44 && var42 < var46) {
                     var12[var38++] = var35;
                  } else if (var44 < var40 && var44 < var42 && var44 < var46) {
                     var12[var38++] = var16;
                  } else {
                     var12[var38++] = var36;
                  }
               }
            }

            var15 = var35;
            var16 = var36;
         }
      }

      int[] var51 = IntCache.getIntCache(areaWidth * areaHeight);

      for (int var50 = 0; var50 < areaHeight; var50++) {
         System.arraycopy(var12, (var50 + (areaY & 3)) * var10 + (areaX & 3), var51, var50 * areaWidth, areaWidth);
      }

      return var51;
   }
}
