package com.thevoxelbox.voxelmap.util;

import com.cheatbreaker.client.CheatBreaker;
import java.io.Serializable;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

public class Waypoint implements Serializable, Comparable {
   private static final long serialVersionUID = 8136790917447997951L;
   public String name;
   public String imageSuffix = "";
   public String world = "";
   public boolean field_778 = false;
   public String string = "";
   public boolean isAutomated;
   public boolean field_780;
   public TreeSet<Integer> dimensions = new TreeSet<>();
   public int z;
   public int y;
   public int x;
   public boolean enabled;
   public boolean inWorld;
   public boolean inDimension = true;
   public boolean field_781 = true;
   public float red = 0.0F;
   public float green = 1.0F;
   public float blue = 0.0F;

   public Waypoint(
      String name,
      int x,
      int z,
      int y,
      boolean enabled,
      float red,
      float green,
      float blue,
      String suffix,
      String world,
      TreeSet dimensions,
      boolean isAutomated
   ) {
      this(name, x, z, y, enabled, red, green, blue, suffix, world, dimensions);
      this.field_778 = isAutomated;
      if (!dimensions.contains(Minecraft.getMinecraft().thePlayer.dimension)) {
         this.field_781 = false;
      }
   }

   public Waypoint(
      String var1,
      int var2,
      int var3,
      int var4,
      boolean var5,
      float var6,
      float var7,
      float var8,
      String var9,
      String var10,
      TreeSet var11,
      boolean var12,
      boolean var13
   ) {
      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
      this.field_778 = var12;
      this.field_780 = var13;
      if (!var11.contains(Minecraft.getMinecraft().thePlayer.dimension)) {
         this.field_781 = false;
      }
   }

   public Waypoint(String name, int x, int z, int y, boolean enabled, float red, float green, float blue, String suffix, String world, TreeSet dimensions) {
      this.name = name;
      this.z = x;
      this.y = z;
      this.x = y;
      this.enabled = enabled;
      this.red = red;
      this.green = green;
      this.blue = blue;
      this.imageSuffix = suffix;
      this.world = world;
      this.dimensions = dimensions;
   }

   public int getUnified() {
      return -16777216 + ((int)(this.red * (float)255) << 16) + ((int)(this.green * (float)255) << 8) + (int)(this.blue * (float)255);
   }

   public boolean isActive() {
      return this.enabled
         && (this.string.equals("") || this.string.equals(CheatBreaker.getInstance().getNetHandler().getWorld()))
         && this.inDimension
         && this.field_781;
   }

   public int getZ() {
      return Minecraft.getMinecraft().thePlayer.dimension == -1 && this.string.equals("") ? this.z / 8 : this.z;
   }

   public int getX() {
      return Minecraft.getMinecraft().thePlayer.dimension == -1 && this.string.equals("") ? this.y / 8 : this.y;
   }

   public int getY() {
      return this.x;
   }

   public void setZ(int z) {
      this.z = Minecraft.getMinecraft().thePlayer.dimension == -1 && this.string.equals("") ? z * 8 : z;
   }

   public void setX(int x) {
      this.y = Minecraft.getMinecraft().thePlayer.dimension == -1 && this.string.equals("") ? x * 8 : x;
   }

   public void setY(int y) {
      this.x = y;
   }

   @Override
   public int compareTo(Object arg0) {
      double var2 = this.getDistanceSqToEntity(Minecraft.getMinecraft().thePlayer);
      double var4 = ((Waypoint)arg0).getDistanceSqToEntity(Minecraft.getMinecraft().thePlayer);
      return Double.compare(var2, var4);
   }

   public double getDistanceSqToEntity(Entity par1Entity) {
      double var2 = (double)this.getZ() - par1Entity.posX;
      double var4 = (double)this.getY() - par1Entity.posY;
      double var6 = (double)this.getX() - par1Entity.posZ;
      return var2 * var2 + var4 * var4 + var6 * var6;
   }
}
