package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public class PositionedSoundRecord extends PositionedSound {
   public static PositionedSoundRecord createPositionedSoundRecord(ResourceLocation soundResource, float pitch) {
      return new PositionedSoundRecord(soundResource, 0.82608694F * 0.3026316F, pitch, false, 0, ISound.AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
   }

   public static PositionedSoundRecord createPositionedSoundRecord(ResourceLocation soundResource) {
      return new PositionedSoundRecord(soundResource, 1.0F, 1.0F, false, 0, ISound.AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
   }

   public static PositionedSoundRecord createRecordSoundAtPosition(ResourceLocation soundResource, float xPosition, float yPosition, float zPosition) {
      return new PositionedSoundRecord(soundResource, (float)4, 1.0F, false, 0, ISound.AttenuationType.LINEAR, xPosition, yPosition, zPosition);
   }

   public PositionedSoundRecord(ResourceLocation par1, float par2, float par3, float par4, float par5, float par6) {
      this(par1, par2, par3, false, 0, ISound.AttenuationType.LINEAR, par4, par5, par6);
   }

   private PositionedSoundRecord(
      ResourceLocation par1, float par2, float par3, boolean par4, int par5, ISound.AttenuationType par6, float par7, float par8, float par9
   ) {
      super(par1);
      this.volume = par2;
      this.pitch = par3;
      this.xPosF = par7;
      this.yPosF = par8;
      this.zPosF = par9;
      this.repeat = par4;
      this.repeatDelay = par5;
      this.attenuationType = par6;
   }
}
