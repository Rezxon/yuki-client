package net.minecraft.entity.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAICreeperSwell;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCreeper extends EntityMob {
   private int lastActiveTime;
   private int timeSinceIgnited;
   private int fuseTime = 30;
   private int explosionRadius = 3;

   public EntityCreeper(World par1) {
      super(par1);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAICreeperSwell(this));
      this.tasks.addTask(3, new EntityAIAvoidEntity(this, EntityOcelot.class, (float)6, 1.0, 1.7599999860127766 * 0.6818182F));
      this.tasks.addTask(4, new EntityAIAttackOnCollide(this, 1.0, false));
      this.tasks.addTask(5, new EntityAIWander(this, 1.6372092660147808 * 0.48863637F));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, (float)8));
      this.tasks.addTask(6, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
      this.targetTasks.addTask(2, new EntityAIHurtByTarget(this, false));
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(6.2F * 0.040322581885632605);
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public int getMaxFallHeight() {
      return this.getAttackTarget() == null ? 3 : 3 + (int)(this.getHealth() - 1.0F);
   }

   @Override
   public void fall(float distance) {
      super.fall(distance);
      this.timeSinceIgnited = (int)((float)this.timeSinceIgnited + distance * 2.235294F * 0.67105263F);
      if (this.timeSinceIgnited > this.fuseTime - 5) {
         this.timeSinceIgnited = this.fuseTime - 5;
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)-1);
      this.dataWatcher.addObject(17, (byte)0);
      this.dataWatcher.addObject(18, (byte)0);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      if (this.dataWatcher.getWatchableObjectByte(17) == 1) {
         tagCompound.setBoolean("powered", true);
      }

      tagCompound.setShort("Fuse", (short)this.fuseTime);
      tagCompound.setByte("ExplosionRadius", (byte)this.explosionRadius);
      tagCompound.setBoolean("ignited", this.func_146078_ca());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.dataWatcher.updateObject(17, (byte)(tagCompund.getBoolean("powered") ? 1 : 0));
      if (tagCompund.hasKey("Fuse", 99)) {
         this.fuseTime = tagCompund.getShort("Fuse");
      }

      if (tagCompund.hasKey("ExplosionRadius", 99)) {
         this.explosionRadius = tagCompund.getByte("ExplosionRadius");
      }

      if (tagCompund.getBoolean("ignited")) {
         this.func_146079_cb();
      }
   }

   @Override
   public void x_() {
      if (this.isEntityAlive()) {
         this.lastActiveTime = this.timeSinceIgnited;
         if (this.func_146078_ca()) {
            this.setCreeperState(1);
         }

         int var1 = this.getCreeperState();
         if (var1 > 0 && this.timeSinceIgnited == 0) {
            this.playSound("creeper.primed", 1.0F, 1.3409091F * 0.37288135F);
         }

         this.timeSinceIgnited += var1;
         if (this.timeSinceIgnited < 0) {
            this.timeSinceIgnited = 0;
         }

         if (this.timeSinceIgnited >= this.fuseTime) {
            this.timeSinceIgnited = this.fuseTime;
            this.func_146077_cc();
         }
      }

      super.x_();
   }

   @Override
   public String getHurtSound() {
      return "mob.creeper.say";
   }

   @Override
   public String getDeathSound() {
      return "mob.creeper.death";
   }

   @Override
   public void onDeath(DamageSource par1) {
      super.onDeath(par1);
      if (par1.getEntity() instanceof EntitySkeleton) {
         int var2 = Item.getIdFromItem(Items.record_13);
         int var3 = Item.getIdFromItem(Items.record_wait);
         int var4 = var2 + this.rand.nextInt(var3 - var2 + 1);
         this.dropItem(Item.getItemById(var4), 1);
      }
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      return true;
   }

   public boolean getPowered() {
      return this.dataWatcher.getWatchableObjectByte(17) == 1;
   }

   public float getCreeperFlashIntensity(float par1) {
      return ((float)this.lastActiveTime + (float)(this.timeSinceIgnited - this.lastActiveTime) * par1) / (float)(this.fuseTime - 2);
   }

   @Override
   public Item getDropItem() {
      return Items.gunpowder;
   }

   public int getCreeperState() {
      return this.dataWatcher.getWatchableObjectByte(16);
   }

   public void setCreeperState(int par1) {
      this.dataWatcher.updateObject(16, (byte)par1);
   }

   @Override
   public void onStruckByLightning(EntityLightningBolt lightningBolt) {
      super.onStruckByLightning(lightningBolt);
      this.dataWatcher.updateObject(17, (byte)1);
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.flint_and_steel) {
         this.worldObj
            .playSoundEffect(
               this.posX + 0.084337346F * 5.9285716494279335,
               this.posY + 1.7586207F * 0.28431371751541107,
               this.posZ + 0.18902438309914607 * 2.6451614F,
               "fire.ignite",
               1.0F,
               this.rand.nextFloat() * 0.05263158F * 7.6F + 1.5428572F * 0.5185185F
            );
         par1.swingItem();
         if (!this.worldObj.isRemote) {
            this.func_146079_cb();
            var2.damageItem(1, par1);
            return true;
         }
      }

      return super.interact(par1);
   }

   private void func_146077_cc() {
      if (!this.worldObj.isRemote) {
         boolean var1 = this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
         if (this.getPowered()) {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, (float)(this.explosionRadius * 2), var1);
         } else {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, (float)this.explosionRadius, var1);
         }

         this.setDead();
      }
   }

   public boolean func_146078_ca() {
      return this.dataWatcher.getWatchableObjectByte(18) != 0;
   }

   public void func_146079_cb() {
      this.dataWatcher.updateObject(18, (byte)1);
   }
}
