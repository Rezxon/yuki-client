package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class EntityDamageSource extends DamageSource {
   public Entity damageSourceEntity;

   public EntityDamageSource(String par1, Entity par2) {
      super(par1);
      this.damageSourceEntity = par2;
   }

   @Override
   public Entity getEntity() {
      return this.damageSourceEntity;
   }

   @Override
   public IChatComponent getDeathMessage(EntityLivingBase var1) {
      ItemStack var2 = this.damageSourceEntity instanceof EntityLivingBase ? ((EntityLivingBase)this.damageSourceEntity).getHeldItem() : null;
      String var3 = "death.attack." + this.damageType;
      String var4 = var3 + ".item";
      return var2 != null && var2.hasDisplayName() && StatCollector.canTranslate(var4)
         ? new ChatComponentTranslation(
            var4, var1.getFormattedCommandSenderName(), this.damageSourceEntity.getFormattedCommandSenderName(), var2.func_151000_E()
         )
         : new ChatComponentTranslation(var3, var1.getFormattedCommandSenderName(), this.damageSourceEntity.getFormattedCommandSenderName());
   }

   @Override
   public boolean isDifficultyScaled() {
      return this.damageSourceEntity != null && this.damageSourceEntity instanceof EntityLivingBase && !(this.damageSourceEntity instanceof EntityPlayer);
   }
}
