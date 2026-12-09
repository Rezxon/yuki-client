package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public class SoundPoolEntry {
   private final ResourceLocation field_148656_a;
   private final boolean field_148654_b;
   private double field_148655_c;
   private double field_148653_d;

   public SoundPoolEntry(ResourceLocation par1, double par2, double par3, boolean par4) {
      this.field_148656_a = par1;
      this.field_148655_c = par2;
      this.field_148653_d = par3;
      this.field_148654_b = par4;
   }

   public SoundPoolEntry(SoundPoolEntry par1) {
      this.field_148656_a = par1.field_148656_a;
      this.field_148655_c = par1.field_148655_c;
      this.field_148653_d = par1.field_148653_d;
      this.field_148654_b = par1.field_148654_b;
   }

   public ResourceLocation getSoundPoolEntryLocation() {
      return this.field_148656_a;
   }

   public double getPitch() {
      return this.field_148655_c;
   }

   public void setPitch(double var1) {
      this.field_148655_c = var1;
   }

   public double getVolume() {
      return this.field_148653_d;
   }

   public void setVolume(double var1) {
      this.field_148653_d = var1;
   }

   public boolean isStreamingSound() {
      return this.field_148654_b;
   }
}
