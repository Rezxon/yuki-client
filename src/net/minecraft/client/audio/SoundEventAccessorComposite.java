package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.ResourceLocation;

public class SoundEventAccessorComposite implements ISoundEventAccessor {
   private final List soundPool = Lists.newArrayList();
   private final Random rnd = new Random();
   private final ResourceLocation field_148735_c;
   private final SoundCategory field_148732_d;
   private double eventPitch;
   private double eventVolume;

   public SoundEventAccessorComposite(ResourceLocation par1, double par2, double par3, SoundCategory par4) {
      this.field_148735_c = par1;
      this.eventVolume = par3;
      this.eventPitch = par2;
      this.field_148732_d = par4;
   }

   @Override
   public int func_148721_a() {
      int var1 = 0;

      for (ISoundEventAccessor var2 : (Iterable<ISoundEventAccessor>)(Iterable)this.soundPool) {
         var1 += var2.func_148721_a();
      }

      return var1;
   }

   public SoundPoolEntry func_148720_g() {
      int var1 = this.func_148721_a();
      if (!this.soundPool.isEmpty() && var1 != 0) {
         int var2 = this.rnd.nextInt(var1);

         for (ISoundEventAccessor var4 : (Iterable<ISoundEventAccessor>)(Iterable)this.soundPool) {
            var2 -= var4.func_148721_a();
            if (var2 < 0) {
               SoundPoolEntry var5 = (SoundPoolEntry)var4.func_148720_g();
               var5.setPitch(var5.getPitch() * this.eventPitch);
               var5.setVolume(var5.getVolume() * this.eventVolume);
               return var5;
            }
         }

         return SoundHandler.missing_sound;
      } else {
         return SoundHandler.missing_sound;
      }
   }

   public void addSoundToEventPool(ISoundEventAccessor var1) {
      this.soundPool.add(var1);
   }

   public ResourceLocation getSoundEventLocation() {
      return this.field_148735_c;
   }

   public SoundCategory getSoundCategory() {
      return this.field_148732_d;
   }
}
