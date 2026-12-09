package net.minecraft.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;

public class PotionEffect {
   private int potionID;
   private int duration;
   private int amplifier;
   private boolean isSplashPotion;
   private boolean isAmbient;
   private boolean isPotionDurationMax;

   public PotionEffect(int par1, int par2) {
      this(par1, par2, 0);
   }

   public PotionEffect(int par1, int par2, int par3) {
      this(par1, par2, par3, false);
   }

   public PotionEffect(int par1, int par2, int par3, boolean par4) {
      this.potionID = par1;
      this.duration = par2;
      this.amplifier = par3;
      this.isAmbient = par4;
   }

   public PotionEffect(PotionEffect par1) {
      this.potionID = par1.potionID;
      this.duration = par1.duration;
      this.amplifier = par1.amplifier;
   }

   public void combine(PotionEffect par1) {
      if (this.potionID != par1.potionID) {
         System.err.println("This method should only be called for matching effects!");
      }

      if (par1.amplifier > this.amplifier) {
         this.amplifier = par1.amplifier;
         this.duration = par1.duration;
      } else if (par1.amplifier == this.amplifier && this.duration < par1.duration) {
         this.duration = par1.duration;
      } else if (!par1.isAmbient && this.isAmbient) {
         this.isAmbient = par1.isAmbient;
      }
   }

   public int getPotionID() {
      return this.potionID;
   }

   public int getDuration() {
      return this.duration;
   }

   public int getAmplifier() {
      return this.amplifier;
   }

   public void setSplashPotion(boolean par1) {
      this.isSplashPotion = par1;
   }

   public boolean getIsAmbient() {
      return this.isAmbient;
   }

   public boolean onUpdate(EntityLivingBase par1) {
      if (this.duration > 0) {
         if (Potion.potionTypes[this.potionID].isReady(this.duration, this.amplifier)) {
            this.performEffect(par1);
         }

         this.deincrementDuration();
      }

      return this.duration > 0;
   }

   private int deincrementDuration() {
      return --this.duration;
   }

   public void performEffect(EntityLivingBase par1) {
      if (this.duration > 0) {
         Potion.potionTypes[this.potionID].performEffect(par1, this.amplifier);
      }
   }

   public String getEffectName() {
      return Potion.potionTypes[this.potionID].getName();
   }

   @Override
   public int hashCode() {
      return this.potionID;
   }

   @Override
   public String toString() {
      String var1 = "";
      if (this.getAmplifier() > 0) {
         var1 = this.getEffectName() + " x " + (this.getAmplifier() + 1) + ", Duration: " + this.getDuration();
      } else {
         var1 = this.getEffectName() + ", Duration: " + this.getDuration();
      }

      if (this.isSplashPotion) {
         var1 = var1 + ", Splash: true";
      }

      return Potion.potionTypes[this.potionID].isUsable() ? "(" + var1 + ")" : var1;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!(p_equals_1_ instanceof PotionEffect)) {
         return false;
      } else {
         PotionEffect var2 = (PotionEffect)p_equals_1_;
         return this.potionID == var2.potionID
            && this.amplifier == var2.amplifier
            && this.duration == var2.duration
            && this.isSplashPotion == var2.isSplashPotion
            && this.isAmbient == var2.isAmbient;
      }
   }

   public NBTTagCompound writeCustomPotionEffectToNBT(NBTTagCompound par1) {
      par1.setByte("Id", (byte)this.getPotionID());
      par1.setByte("Amplifier", (byte)this.getAmplifier());
      par1.setInteger("Duration", this.getDuration());
      par1.setBoolean("Ambient", this.getIsAmbient());
      return par1;
   }

   public static PotionEffect readCustomPotionEffectFromNBT(NBTTagCompound par1) {
      byte var1 = par1.getByte("Id");
      if (var1 >= 0 && var1 < Potion.potionTypes.length && Potion.potionTypes[var1] != null) {
         byte var2 = par1.getByte("Amplifier");
         int var3 = par1.getInteger("Duration");
         boolean var4 = par1.getBoolean("Ambient");
         return new PotionEffect(var1, var3, var2, var4);
      } else {
         return null;
      }
   }

   public void setPotionDurationMax(boolean par1) {
      this.isPotionDurationMax = par1;
   }

   public boolean getIsPotionDurationMax() {
      return this.isPotionDurationMax;
   }
}
