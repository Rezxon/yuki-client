package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class EntityDamageSourceIndirect extends EntityDamageSource {
   private Entity indirectEntity;

   public EntityDamageSourceIndirect(String par1, Entity par2, Entity par3) {
      super(par1, par2);
      this.indirectEntity = par3;
   }

   @Override
   public Entity getSourceOfDamage() {
      return this.damageSourceEntity;
   }

   @Override
   public Entity getEntity() {
      return this.indirectEntity;
   }

   @Override
   public IChatComponent getDeathMessage(EntityLivingBase var1) {
      IChatComponent var2 = this.indirectEntity == null
         ? this.damageSourceEntity.getFormattedCommandSenderName()
         : this.indirectEntity.getFormattedCommandSenderName();
      ItemStack var3 = this.indirectEntity instanceof EntityLivingBase ? ((EntityLivingBase)this.indirectEntity).getHeldItem() : null;
      String var4 = "death.attack." + this.damageType;
      String var5 = var4 + ".item";
      return var3 != null && var3.hasDisplayName() && StatCollector.canTranslate(var5)
         ? new ChatComponentTranslation(var5, var1.getFormattedCommandSenderName(), var2, var3.func_151000_E())
         : new ChatComponentTranslation(var4, var1.getFormattedCommandSenderName(), var2);
   }
}
