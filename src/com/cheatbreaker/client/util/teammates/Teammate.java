package com.cheatbreaker.client.util.teammates;

import java.awt.Color;
import javafx.geometry.Point3D;

public class Teammate {
   private String string;
   private boolean field_578 = false;
   private Point3D point3D;
   private long field_580;
   private Color color;
   private long field_582;

   public void method_280(Color color) {
      this.color = color;
   }

   public Teammate(String string, boolean bl) {
      this.string = string;
      this.field_578 = bl;
      this.field_580 = System.currentTimeMillis();
   }

   public void method_279(double d, double d2, double d3, long l) {
      this.point3D = new Point3D(d, d2, d3);
      this.field_580 = System.currentTimeMillis();
      this.field_582 = l;
   }

   public Point3D method_278() {
      return this.point3D;
   }

   public long method_277() {
      return this.field_580;
   }

   public String method_276() {
      return this.string;
   }

   public long method_274() {
      return this.field_582;
   }

   public boolean method_273() {
      return this.field_578;
   }

   public Color method_275() {
      return this.color;
   }
}
