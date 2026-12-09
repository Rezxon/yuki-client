package net.minecraft.entity.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;

public class EntityDragonPart extends Entity {
   public final IEntityMultiPart entityDragonObj;
   public final String field_146032_b;

   public EntityDragonPart(IEntityMultiPart par1, String par2, float par3, float par4) {
      super(par1.func_82194_d());
      this.setSize(par3, par4);
      this.entityDragonObj = par1;
      this.field_146032_b = par2;
   }

   @Override
   public void entityInit() {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return this.isEntityInvulnerable() ? false : this.entityDragonObj.attackEntityFromPart(this, source, amount);
   }

   @Override
   public boolean isEntityEqual(Entity entityIn) {
      return this == entityIn || this.entityDragonObj == entityIn;
   }
}
