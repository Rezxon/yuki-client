package com.cheatbreaker.client.util.title;

public class Title {
   private final Title.TitleType titleEnum;
   private final String message;
   private final float scale;
   private final long displayTimeMs;
   private final long fadeInTimeMs;
   private final long fadeOutTimeMs;
   public final long currentTimeMillis = System.currentTimeMillis();

   public Title(String string, Title.TitleType titleEnum, float f, long l, long l2, long l3) {
      this.message = string;
      this.scale = f;
      this.titleEnum = titleEnum;
      this.displayTimeMs = l == 0L ? 5000L : l;
      this.fadeInTimeMs = l2;
      this.fadeOutTimeMs = l3;
   }

   public boolean method_664() {
      return System.currentTimeMillis() < this.currentTimeMillis + this.fadeInTimeMs;
   }

   public boolean method_662() {
      return System.currentTimeMillis() > this.currentTimeMillis + this.displayTimeMs - this.fadeOutTimeMs;
   }

   public Title.TitleType getTitleEnum() {
      return this.titleEnum;
   }

   public String getMessage() {
      return this.message;
   }

   public float getScale() {
      return this.scale;
   }

   public long getDisplayTimeMs() {
      return this.displayTimeMs;
   }

   public long getFadeInTimeMs() {
      return this.fadeInTimeMs;
   }

   public long getFadeOutTimeMs() {
      return this.fadeOutTimeMs;
   }

   public static Title.TitleType getTitleEnum2(Title llllIlIIIIIllIIlIlllIllll2) {
      return llllIlIIIIIllIIlIlllIllll2.titleEnum;
   }

   public static float getScale2(Title llllIlIIIIIllIIlIlllIllll2) {
      return llllIlIIIIIllIIlIlllIllll2.scale;
   }

   public static long getFadeInTimeMs2(Title llllIlIIIIIllIIlIlllIllll2) {
      return llllIlIIIIIllIIlIlllIllll2.fadeInTimeMs;
   }

   public static long getDisplayTimeMs2(Title llllIlIIIIIllIIlIlllIllll2) {
      return llllIlIIIIIllIIlIlllIllll2.displayTimeMs;
   }

   public static long getFadeOutTimeMs2(Title llllIlIIIIIllIIlIlllIllll2) {
      return llllIlIIIIIllIIlIlllIllll2.fadeOutTimeMs;
   }

   public static String getMessage2(Title llllIlIIIIIllIIlIlllIllll2) {
      return llllIlIIIIIllIIlIlllIllll2.message;
   }

   public static enum TitleType {
      SUBTITLE,
      TITLE;
   }
}
