package net.minecraft.entity.passive;

import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.world.World;

public abstract class EntityTameable extends EntityAnimal implements IEntityOwnable {
   public EntityAISit aiSit = new EntityAISit(this);

   public EntityTameable(World par1) {
      super(par1);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, "");
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      if (this.func_152113_b() == null) {
         tagCompound.setString("OwnerUUID", "");
      } else {
         tagCompound.setString("OwnerUUID", this.func_152113_b());
      }

      tagCompound.setBoolean("Sitting", this.isSitting());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      String var2 = "";
      if (tagCompund.hasKey("OwnerUUID", 8)) {
         var2 = tagCompund.getString("OwnerUUID");
      } else {
         String var3 = tagCompund.getString("Owner");
         var2 = PreYggdrasilConverter.func_152719_a(var3);
      }

      if (var2.length() > 0) {
         this.func_152115_b(var2);
         this.setTamed(true);
      }

      this.aiSit.setSitting(tagCompund.getBoolean("Sitting"));
      this.setSitting(tagCompund.getBoolean("Sitting"));
   }

   public void playTameEffect(boolean par1) {
      String var2 = "heart";
      if (!par1) {
         var2 = "smoke";
      }

      for (int var3 = 0; var3 < 7; var3++) {
         double var4 = this.rand.nextGaussian() * 0.027407408072951743 * 0.7297297F;
         double var6 = this.rand.nextGaussian() * 1.2692307F * 0.015757576326802872;
         double var8 = this.rand.nextGaussian() * 0.90816325F * 0.022022472293580703;
         this.worldObj
            .spawnParticle(
               var2,
               this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
               this.posY + 0.3552631590092281 * 1.4074074F + (double)(this.rand.nextFloat() * this.height),
               this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
               var4,
               var6,
               var8
            );
      }
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 7) {
         this.playTameEffect(true);
      } else if (par1 == 6) {
         this.playTameEffect(false);
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   public boolean isTamed() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 4) != 0;
   }

   public void setTamed(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 4));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -5));
      }
   }

   public boolean isSitting() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setSitting(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -2));
      }
   }

   @Override
   public String func_152113_b() {
      return this.dataWatcher.getWatchableObjectString(17);
   }

   public void func_152115_b(String par1) {
      this.dataWatcher.updateObject(17, par1);
   }

   public EntityLivingBase getOwner() {
      try {
         UUID var1 = UUID.fromString(this.func_152113_b());
         return var1 == null ? null : this.worldObj.getPlayerEntityByUUID(var1);
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }

   public boolean func_152114_e(EntityLivingBase par1) {
      return par1 == this.getOwner();
   }

   public EntityAISit getAISit() {
      return this.aiSit;
   }

   public boolean func_142018_a(EntityLivingBase par1, EntityLivingBase par2) {
      return true;
   }

   @Override
   public Team getTeam() {
      if (this.isTamed()) {
         EntityLivingBase var1 = this.getOwner();
         if (var1 != null) {
            return var1.getTeam();
         }
      }

      return super.getTeam();
   }

   @Override
   public boolean isOnSameTeam(EntityLivingBase par1) {
      if (this.isTamed()) {
         EntityLivingBase var2 = this.getOwner();
         if (par1 == var2) {
            return true;
         }

         if (var2 != null) {
            return var2.isOnSameTeam(par1);
         }
      }

      return super.isOnSameTeam(par1);
   }
}
