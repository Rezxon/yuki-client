package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.CancellableEvent;
import java.beans.ConstructorProperties;
import java.util.List;

public class CollisionEvent_2 extends CancellableEvent {
   private List boundingBoxes;
   private double x;
   private double y;
   private double z;

   @ConstructorProperties({"boxes", "x", "y", "z"})
   public CollisionEvent_2(List var1, double var2, double var4, double var6) {
      this.boundingBoxes = var1;
      this.x = var2;
      this.y = var4;
      this.z = var6;
   }

   public CollisionEvent_2() {
   }

   public List getBoundingBoxes() {
      return this.boundingBoxes;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getZ() {
      return this.z;
   }
}
