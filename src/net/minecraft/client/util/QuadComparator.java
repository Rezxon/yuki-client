package net.minecraft.client.util;

import java.util.Comparator;

public class QuadComparator implements Comparator {
   private float field_147630_a;
   private float field_147628_b;
   private float field_147629_c;
   private int[] field_147627_d;

   public QuadComparator(int[] par1, float par2, float par3, float par4) {
      this.field_147627_d = par1;
      this.field_147630_a = par2;
      this.field_147628_b = par3;
      this.field_147629_c = par4;
   }

   public int compare(Integer p_compare_1_, Integer p_compare_2_) {
      float var3 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_]) - this.field_147630_a;
      float var4 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 1]) - this.field_147628_b;
      float var5 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 2]) - this.field_147629_c;
      float var6 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 8]) - this.field_147630_a;
      float var7 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 9]) - this.field_147628_b;
      float var8 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 10]) - this.field_147629_c;
      float var9 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 16]) - this.field_147630_a;
      float var10 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 17]) - this.field_147628_b;
      float var11 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 18]) - this.field_147629_c;
      float var12 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 24]) - this.field_147630_a;
      float var13 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 25]) - this.field_147628_b;
      float var14 = Float.intBitsToFloat(this.field_147627_d[p_compare_1_ + 26]) - this.field_147629_c;
      float var15 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_]) - this.field_147630_a;
      float var16 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 1]) - this.field_147628_b;
      float var17 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 2]) - this.field_147629_c;
      float var18 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 8]) - this.field_147630_a;
      float var19 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 9]) - this.field_147628_b;
      float var20 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 10]) - this.field_147629_c;
      float var21 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 16]) - this.field_147630_a;
      float var22 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 17]) - this.field_147628_b;
      float var23 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 18]) - this.field_147629_c;
      float var24 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 24]) - this.field_147630_a;
      float var25 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 25]) - this.field_147628_b;
      float var26 = Float.intBitsToFloat(this.field_147627_d[p_compare_2_ + 26]) - this.field_147629_c;
      float var27 = (var3 + var6 + var9 + var12) * 0.4277778F * 0.58441556F;
      float var28 = (var4 + var7 + var10 + var13) * 0.19927536F * 1.2545455F;
      float var29 = (var5 + var8 + var11 + var14) * 0.19333333F * 1.2931035F;
      float var30 = (var15 + var18 + var21 + var24) * 1.1052631F * 0.22619049F;
      float var31 = (var16 + var19 + var22 + var25) * 0.4047619F * 0.61764705F;
      float var32 = (var17 + var20 + var23 + var26) * 0.25842696F * 0.9673913F;
      float var33 = var27 * var27 + var28 * var28 + var29 * var29;
      float var34 = var30 * var30 + var31 * var31 + var32 * var32;
      return Float.compare(var34, var33);
   }

   @Override
   public int compare(Object p_compare_1_, Object p_compare_2_) {
      return this.compare((Integer)p_compare_1_, (Integer)p_compare_2_);
   }
}
