package net.minecraft.entity.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityCaveSpider extends EntitySpider {
   public EntityCaveSpider(World par1) {
      super(par1);
      this.setSize(0.60465115F * 1.1576923F, 1.25F * 0.4F);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)12);
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      if (super.attackEntityAsMob(par1)) {
         if (par1 instanceof EntityLivingBase) {
            byte var2 = 0;
            if (this.worldObj.difficultySetting == EnumDifficulty.NORMAL) {
               var2 = 7;
            } else if (this.worldObj.difficultySetting == EnumDifficulty.HARD) {
               var2 = 15;
            }

            if (var2 > 0) {
               ((EntityLivingBase)par1).addPotionEffect(new PotionEffect(Potion.poison.id, var2 * 20, 0));
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      return par1;
   }
}
