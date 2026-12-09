package net.minecraft.client.audio;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class MovingSoundMinecart extends MovingSound {
   private final EntityMinecart field_147670_k;
   private float field_147669_l = 0.0F;

   public MovingSoundMinecart(EntityMinecart par1) {
      super(new ResourceLocation("minecraft:minecart.base"));
      this.field_147670_k = par1;
      this.repeat = true;
      this.repeatDelay = 0;
   }

   @Override
   public void update() {
      if (this.field_147670_k.isDead) {
         this.donePlaying = true;
      } else {
         this.xPosF = (float)this.field_147670_k.posX;
         this.yPosF = (float)this.field_147670_k.posY;
         this.zPosF = (float)this.field_147670_k.posZ;
         float var1 = MathHelper.sqrt_double(
            this.field_147670_k.motionX * this.field_147670_k.motionX + this.field_147670_k.motionZ * this.field_147670_k.motionZ
         );
         if ((double)var1 >= 0.6744186F * 0.014827585688811012) {
            this.field_147669_l = MathHelper.clamp_float(this.field_147669_l + 0.9230769F * 0.0027083333F, 0.0F, 1.0F);
            this.volume = 0.0F + MathHelper.clamp_float(var1, 0.0F, 0.16216217F * 3.0833333F) * 0.33333334F * 2.1F;
         } else {
            this.field_147669_l = 0.0F;
            this.volume = 0.0F;
         }
      }
   }
}
