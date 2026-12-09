package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public interface ISound {
   ResourceLocation getSoundLocation();

   boolean canRepeat();

   int getRepeatDelay();

   float getVolume();

   float getPitch();

   float getXPosF();

   float getYPosF();

   float getZPosF();

   ISound.AttenuationType getAttenuationType();

   public static enum AttenuationType {
      NONE("NONE", 0, 0),
      LINEAR("LINEAR", 1, 2);

      private final int field_148589_c;
      private static final ISound.AttenuationType[] $VALUES = new ISound.AttenuationType[]{NONE, LINEAR};
      private static final ISound.AttenuationType[] $VALUES_2 = new ISound.AttenuationType[]{NONE, LINEAR};

      private AttenuationType(String par3, int par4, int par5) {
         this.field_148589_c = par5;
      }

      public int getTypeInt() {
         return this.field_148589_c;
      }
   }
}
