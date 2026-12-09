package com.cheatbreaker.client.util.worldborder;

import com.cheatbreaker.client.CheatBreaker;
import com.sun.javafx.geom.Vec2d;
import java.awt.Color;
import net.minecraft.entity.Entity;

public class WorldBorder {
   private String player;
   private String world;
   private Color color;
   private Vec2d vec2d;
   private Vec2d vec2d2;
   private Vec2d vec2d3;
   private Vec2d vec2d4;
   private Vec2d vec2d5;
   private Vec2d vec2d6;
   private boolean field_163;
   private boolean field_164;
   private int field_165;
   private int field_166;
   public final WorldBorderManager worldBorder;

   public WorldBorder(
      WorldBorderManager cBWorldBorder, String string, String string2, int n, double d, double d2, double d3, double d4, boolean bl, boolean bl2
   ) {
      this.worldBorder = cBWorldBorder;
      this.player = string;
      this.world = string2;
      this.color = new Color(n, true);
      this.field_163 = bl;
      this.field_164 = bl2;
      this.vec2d3 = this.vec2d = new Vec2d(d, d2);
      this.vec2d4 = this.vec2d2 = new Vec2d(d3, d4);
   }

   public boolean method_71() {
      return this.field_163 && this.field_166 != 0 && this.field_165 < this.field_166;
   }

   public boolean method_72(double d, double d2) {
      return !this.field_164
         || !this.world.equals(WorldBorderManager.getCheatbreaker(this.worldBorder).getNetHandler().getWorld())
         || d + 1.0 > this.method_59() && d < this.method_54() && d2 + 1.0 > this.method_57() && d2 < this.method_53();
   }

   public void ting() {
      if (this.method_71()) {
         double var1 = this.vec2d.x - this.vec2d5.x;
         double var3 = this.vec2d2.x - this.vec2d6.x;
         double var5 = this.vec2d.y - this.vec2d5.y;
         double var7 = this.vec2d2.y - this.vec2d6.y;
         double var9 = (double)((float)this.field_165 / (float)this.field_166);
         double var11 = this.vec2d.x - var1 * var9;
         double var13 = this.vec2d2.x - var3 * var9;
         double var15 = this.vec2d.y - var5 * var9;
         double var17 = this.vec2d2.y - var7 * var9;
         this.vec2d3 = new Vec2d(var11, var15);
         this.vec2d4 = new Vec2d(var13, var17);
         this.field_165++;
      } else if (this.vec2d2 != this.vec2d4 || this.vec2d != this.vec2d3) {
         this.vec2d = this.vec2d3;
         this.vec2d2 = this.vec2d4;
         this.vec2d4 = this.vec2d6;
         this.vec2d3 = this.vec2d5;
         this.field_166 = 0;
         this.field_165 = 0;
      }
   }

   public boolean worldEqualsWorld() {
      return CheatBreaker.getInstance().getNetHandler().getWorld().equals(this.world);
   }

   public double method_54() {
      return this.vec2d4.x;
   }

   public double method_53() {
      return this.vec2d4.y;
   }

   public double method_59() {
      return this.vec2d3.x;
   }

   public double method_57() {
      return this.vec2d3.y;
   }

   public double method_75(Entity entity) {
      return this.method_66(entity.posX, entity.posZ);
   }

   public double method_66(double d, double d2) {
      double var5 = d2 - this.method_57();
      double var7 = this.method_53() - d2;
      double var9 = d - this.method_59();
      double var11 = this.method_54() - d;
      double var13 = Math.min(var9, var11);
      var13 = Math.min(var13, var5);
      return Math.min(var13, var7);
   }

   public double method_63(double d, double d2) {
      double var5 = d2 - this.method_57();
      double var7 = this.method_53() - d2;
      return Math.min(var5, var7);
   }

   public double method_55(double d, double d2) {
      double var5 = d - this.method_59();
      double var7 = this.method_54() - d;
      return Math.min(var5, var7);
   }

   public String getPlayer2() {
      return this.player;
   }

   public String getWorld() {
      return this.world;
   }

   public Color method_65() {
      return this.color;
   }

   public Vec2d method_60() {
      return this.vec2d;
   }

   public Vec2d method_78() {
      return this.vec2d2;
   }

   public Vec2d method_77() {
      return this.vec2d3;
   }

   public Vec2d method_58() {
      return this.vec2d4;
   }

   public Vec2d method_79() {
      return this.vec2d5;
   }

   public Vec2d method_56() {
      return this.vec2d6;
   }

   public boolean method_80() {
      return this.field_163;
   }

   public boolean method_70() {
      return this.field_164;
   }

   public int method_52() {
      return this.field_165;
   }

   public int method_62() {
      return this.field_166;
   }

   public static String getPlayer(WorldBorder par1) {
      return par1.player;
   }

   public static Vec2d method_74(WorldBorder var0, Vec2d var1) {
      return var0.vec2d5 = var1;
   }

   public static Vec2d method_69(WorldBorder var0, Vec2d var1) {
      return var0.vec2d6 = var1;
   }

   public static int method_73(WorldBorder par1, int n) {
      return par1.field_165 = n;
   }

   public static int method_68(WorldBorder par1, int n) {
      return par1.field_166 = n;
   }

   public static boolean method_67(WorldBorder par1) {
      return par1.field_163;
   }

   public static Color method_64(WorldBorder par1) {
      return par1.color;
   }
}
