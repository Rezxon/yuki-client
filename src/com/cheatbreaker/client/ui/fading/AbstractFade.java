package com.cheatbreaker.client.ui.fading;

public abstract class AbstractFade {
   public long field_68;
   public long field_69;
   public long field_70;
   public boolean field_71 = true;
   public float field_72;
   public long field_73;
   public final float field_74;
   private boolean field_75;
   private int field_76 = 1;
   private int field_77 = 1;
   private long field_78;
   private boolean field_79;

   public AbstractFade(long l, float f) {
      this.field_70 = l;
      this.field_74 = f;
   }

   public abstract float getValue();

   public void method_246() {
      this.field_68 = System.currentTimeMillis();
      this.field_71 = true;
      this.field_78 = 0L;
   }

   public void inOutFade(float f) {
      this.field_68 = System.currentTimeMillis();
      if (f == 0.0F) {
         this.field_78 = 0L;
      } else {
         this.field_78 = (long)((float)this.field_70 * (1.0F - f));
      }

      this.field_71 = true;
   }

   public void method_244() {
      this.field_75 = true;
   }

   public boolean method_235() {
      return this.field_68 != 0L;
   }

   public boolean method_234() {
      return this.method_251() <= 0L && this.field_71;
   }

   public void method_240() {
      this.field_68 = 0L;
      this.field_76 = 1;
   }

   public float inOutFade(boolean bl) {
      if (bl && !this.field_79) {
         this.field_79 = true;
         this.inOutFade(this.method_239());
      } else if (this.field_79 && !bl) {
         this.field_79 = false;
         this.inOutFade(this.method_239());
      }

      if (this.field_68 == 0L) {
         return 0.0F;
      } else {
         float var2 = this.method_239();
         return this.field_79 ? var2 : 1.0F - var2;
      }
   }

   public boolean method_237() {
      return this.field_68 != 0L && this.method_251() > 0L;
   }

   private float method_239() {
      if (this.field_68 == 0L) {
         return 0.0F;
      } else {
         return this.method_251() <= 0L ? 1.0F : this.getValue();
      }
   }

   public float method_242() {
      if (this.field_68 == 0L) {
         return 0.0F;
      } else if (!this.method_234()) {
         return this.field_71 ? this.getValue() : this.field_72;
      } else {
         if (this.field_75 || this.field_77 >= 1 && this.field_76 < this.field_77) {
            this.method_246();
            this.field_76++;
         }

         return this.field_74;
      }
   }

   public void method_249() {
      this.field_71 = false;
      this.field_72 = this.getValue();
      this.field_73 = System.currentTimeMillis() - this.field_68;
   }

   public void method_245() {
      this.field_68 = System.currentTimeMillis() - this.field_73;
      this.field_71 = true;
   }

   public long method_241() {
      long var1;
      if (this.field_71) {
         var1 = this.method_251();
      } else {
         var1 = System.currentTimeMillis() - this.field_73 + this.field_70 - System.currentTimeMillis();
      }

      return Math.min(this.field_70, Math.max(0L, var1));
   }

   public long method_251() {
      return this.field_68 + this.field_70 - this.field_78 - System.currentTimeMillis();
   }

   public long method_250() {
      return this.field_68;
   }

   public long method_238() {
      return this.field_69;
   }

   public long method_252() {
      return this.field_70;
   }

   public boolean method_236() {
      return this.field_71;
   }

   public float method_253() {
      return this.field_72;
   }

   public long method_247() {
      return this.field_73;
   }

   public float method_233() {
      return this.field_74;
   }

   public void method_248(int n) {
      this.field_77 = n;
   }

   public boolean method_243() {
      return this.field_79;
   }
}
