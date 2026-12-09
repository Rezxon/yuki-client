package net.minecraft.client.audio;

public class SoundEventAccessor implements ISoundEventAccessor {
   private final SoundPoolEntry field_148739_a;
   private final int field_148738_b;

   public SoundEventAccessor(SoundPoolEntry par1, int par2) {
      this.field_148739_a = par1;
      this.field_148738_b = par2;
   }

   @Override
   public int func_148721_a() {
      return this.field_148738_b;
   }

   public SoundPoolEntry func_148720_g() {
      return new SoundPoolEntry(this.field_148739_a);
   }
}
