package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import java.util.List;

public class SoundList {
   private final List field_148577_a = Lists.newArrayList();
   private boolean replaceExisting;
   private SoundCategory field_148576_c;

   public List getSoundList() {
      return this.field_148577_a;
   }

   public boolean canReplaceExisting() {
      return this.replaceExisting;
   }

   public void setReplaceExisting(boolean var1) {
      this.replaceExisting = var1;
   }

   public SoundCategory getSoundCategory() {
      return this.field_148576_c;
   }

   public void setSoundCategory(SoundCategory var1) {
      this.field_148576_c = var1;
   }

   public static class SoundEntry {
      private String field_148569_a;
      private float field_148567_b = 1.0F;
      private float field_148568_c = 1.0F;
      private int field_148565_d = 1;
      private SoundList.SoundEntry.Type field_148566_e = SoundList.SoundEntry.Type.FILE;
      private boolean field_148564_f = false;

      public String getSoundEntryName() {
         return this.field_148569_a;
      }

      public void setSoundEntryName(String var1) {
         this.field_148569_a = var1;
      }

      public float getSoundEntryVolume() {
         return this.field_148567_b;
      }

      public void setSoundEntryVolume(float var1) {
         this.field_148567_b = var1;
      }

      public float getSoundEntryPitch() {
         return this.field_148568_c;
      }

      public void setSoundEntryPitch(float var1) {
         this.field_148568_c = var1;
      }

      public int getSoundEntryWeight() {
         return this.field_148565_d;
      }

      public void setSoundEntryWeight(int var1) {
         this.field_148565_d = var1;
      }

      public SoundList.SoundEntry.Type getSoundEntryType() {
         return this.field_148566_e;
      }

      public void setSoundEntryType(SoundList.SoundEntry.Type var1) {
         this.field_148566_e = var1;
      }

      public boolean isStreaming() {
         return this.field_148564_f;
      }

      public void setStreaming(boolean var1) {
         this.field_148564_f = var1;
      }

      public static enum Type {
         FILE("FILE", 0, "file"),
         SOUND_EVENT("SOUND_EVENT", 1, "event");

         private final String field_148583_c;
         private static final SoundList.SoundEntry.Type[] $VALUES = new SoundList.SoundEntry.Type[]{FILE, SOUND_EVENT};
         private static final SoundList.SoundEntry.Type[] $VALUES_2 = new SoundList.SoundEntry.Type[]{FILE, SOUND_EVENT};

         private Type(String par3, int par4, String par5) {
            this.field_148583_c = par5;
         }

         public static SoundList.SoundEntry.Type getType(String var0) {
            for (SoundList.SoundEntry.Type var4 : values()) {
               if (var4.field_148583_c.equals(var0)) {
                  return var4;
               }
            }

            return null;
         }
      }
   }
}
