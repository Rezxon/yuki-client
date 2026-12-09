package com.thevoxelbox.voxelmap;

public class VoxelMapInfo {
   public static final String string = "VoxelMap No Radar";
   public static final String string2 = "voxelmap";
   public static final String string3 = "1.7.10";
   public static final boolean field_804 = true;
   private boolean field_805 = true;
   public static final boolean field_806 = method_527("net.minecraftforge.common.MinecraftForge");
   public static VoxelMapInfo voxelMapInfo;

   public VoxelMapInfo() {
      voxelMapInfo = this;
   }

   public void method_528(boolean var1) {
      this.field_805 = var1;
   }

   public boolean method_526() {
      return this.field_805;
   }

   private static boolean method_527(String var0) {
      try {
         Class.forName(var0);
         return true;
      } catch (ClassNotFoundException var2) {
         return false;
      }
   }
}
