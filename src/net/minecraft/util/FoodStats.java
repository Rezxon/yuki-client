package net.minecraft.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumDifficulty;

public class FoodStats {
   private int foodLevel = 20;
   private float foodSaturationLevel = (float)5;
   public float foodExhaustionLevel;
   private int foodTimer;
   private int prevFoodLevel = 20;

   public void addStats(int par1, float par2) {
      this.foodLevel = Math.min(par1 + this.foodLevel, 20);
      this.foodSaturationLevel = Math.min(this.foodSaturationLevel + (float)par1 * par2 * 2.0F, (float)this.foodLevel);
   }

   public void addStats(ItemFood var1, ItemStack var2) {
      this.addStats(var1.getHealAmount(var2), var1.getSaturationModifier(var2));
   }

   public void onUpdate(EntityPlayer par1) {
      EnumDifficulty var2 = par1.worldObj.difficultySetting;
      this.prevFoodLevel = this.foodLevel;
      if (this.foodExhaustionLevel > (float)4) {
         this.foodExhaustionLevel -= (float)4;
         if (this.foodSaturationLevel > 0.0F) {
            this.foodSaturationLevel = Math.max(this.foodSaturationLevel - 1.0F, 0.0F);
         } else if (var2 != EnumDifficulty.PEACEFUL) {
            this.foodLevel = Math.max(this.foodLevel - 1, 0);
         }
      }

      if (par1.worldObj.getGameRules().getGameRuleBooleanValue("naturalRegeneration") && this.foodLevel >= 18 && par1.shouldHeal()) {
         this.foodTimer++;
         if (this.foodTimer >= 80) {
            par1.heal(1.0F);
            this.addExhaustion((float)3);
            this.foodTimer = 0;
         }
      } else if (this.foodLevel <= 0) {
         this.foodTimer++;
         if (this.foodTimer >= 80) {
            if (par1.getHealth() > (float)10 || var2 == EnumDifficulty.HARD || par1.getHealth() > 1.0F && var2 == EnumDifficulty.NORMAL) {
               par1.attackEntityFrom(DamageSource.starve, 1.0F);
            }

            this.foodTimer = 0;
         }
      } else {
         this.foodTimer = 0;
      }
   }

   public void readNBT(NBTTagCompound par1) {
      if (par1.hasKey("foodLevel", 99)) {
         this.foodLevel = par1.getInteger("foodLevel");
         this.foodTimer = par1.getInteger("foodTickTimer");
         this.foodSaturationLevel = par1.getFloat("foodSaturationLevel");
         this.foodExhaustionLevel = par1.getFloat("foodExhaustionLevel");
      }
   }

   public void writeNBT(NBTTagCompound par1) {
      par1.setInteger("foodLevel", this.foodLevel);
      par1.setInteger("foodTickTimer", this.foodTimer);
      par1.setFloat("foodSaturationLevel", this.foodSaturationLevel);
      par1.setFloat("foodExhaustionLevel", this.foodExhaustionLevel);
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public int getPrevFoodLevel() {
      return this.prevFoodLevel;
   }

   public boolean needFood() {
      return this.foodLevel < 20;
   }

   public void addExhaustion(float par1) {
      this.foodExhaustionLevel = Math.min(this.foodExhaustionLevel + par1, (float)40);
   }

   public float getSaturationLevel() {
      return this.foodSaturationLevel;
   }

   public void setFoodLevel(int par1) {
      this.foodLevel = par1;
   }

   public void setFoodSaturationLevel(float par1) {
      this.foodSaturationLevel = par1;
   }
}
