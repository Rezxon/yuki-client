package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntitySpider extends EntityMob {
   public EntitySpider(World par1) {
      super(par1);
      this.setSize(1.1257732F * 1.2435898F, 1.3166667F * 0.6835443F);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   @Override
   public void x_() {
      super.x_();
      if (!this.worldObj.isRemote) {
         this.setBesideClimbableBlock(this.isCollidedHorizontally);
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)16);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(6.239999739646926 * 0.12820514F);
   }

   @Override
   public Entity findPlayerToAttack() {
      float var1 = this.getBrightness(1.0F);
      if (var1 < 0.025641026F * 19.5F) {
         double var2 = (double)16;
         return this.worldObj.getClosestVulnerablePlayerToEntity(this, var2);
      } else {
         return null;
      }
   }

   @Override
   public String getLivingSound() {
      return "mob.spider.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.spider.say";
   }

   @Override
   public String getDeathSound() {
      return "mob.spider.death";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.spider.step", 0.067857146F * 2.2105262F, 1.0F);
   }

   @Override
   public void attackEntity(Entity par1, float par2) {
      float var3 = this.getBrightness(1.0F);
      if (var3 > 0.56363636F * 0.88709676F && this.rand.nextInt(100) == 0) {
         this.entityToAttack = null;
      } else if (!(par2 > 2.0F) || !(par2 < (float)6) || this.rand.nextInt(10) != 0) {
         super.attackEntity(par1, par2);
      } else if (this.onGround) {
         double var4 = par1.posX - this.posX;
         double var6 = par1.posZ - this.posZ;
         float var8 = MathHelper.sqrt_double(var4 * var4 + var6 * var6);
         this.motionX = var4 / (double)var8 * 0.48387098262759126 * 1.0333333F * 0.4734693913547161 * 1.6896552F + this.motionX * 0.002020202050305376 * 99.0;
         this.motionZ = var6 / (double)var8 * 1.6166667260891883 * 0.30927834F * 0.65957445F * 1.2129032788614096
            + this.motionZ * 5.1764708F * 0.038636362955959395;
         this.motionY = 0.33469386788171257 * 1.195122F;
      }
   }

   @Override
   public Item getDropItem() {
      return Items.string;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      super.dropFewItems(par1, par2);
      if (par1 && (this.rand.nextInt(3) == 0 || this.rand.nextInt(1 + par2) > 0)) {
         this.dropItem(Items.spider_eye, 1);
      }
   }

   @Override
   public boolean m_() {
      return this.isBesideClimbableBlock();
   }

   @Override
   public void setInWeb() {
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.ARTHROPOD;
   }

   @Override
   public boolean isPotionApplicable(PotionEffect par1) {
      return par1.getPotionID() == Potion.poison.id ? false : super.isPotionApplicable(par1);
   }

   public boolean isBesideClimbableBlock() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         var2 = (byte)(var2 | 1);
      } else {
         var2 = (byte)(var2 & -2);
      }

      this.dataWatcher.updateObject(16, var2);
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      Object var2 = super.onSpawnWithEgg(par1);
      if (this.worldObj.rand.nextInt(100) == 0) {
         EntitySkeleton var3 = new EntitySkeleton(this.worldObj);
         var3.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
         var3.onSpawnWithEgg((IEntityLivingData)null);
         this.worldObj.spawnEntityInWorld(var3);
         var3.mountEntity(this);
      }

      if (var2 == null) {
         var2 = new EntitySpider.GroupData();
         if (this.worldObj.difficultySetting == EnumDifficulty.HARD
            && this.worldObj.rand.nextFloat() < 0.07105263F * 1.4074074F * this.worldObj.getTensionFactorForBlock(this.posX, this.posY, this.posZ)) {
            ((EntitySpider.GroupData)var2).func_111104_a(this.worldObj.rand);
         }
      }

      if (var2 instanceof EntitySpider.GroupData) {
         int var4 = ((EntitySpider.GroupData)var2).field_111105_a;
         if (var4 > 0 && Potion.potionTypes[var4] != null) {
            this.addPotionEffect(new PotionEffect(var4, Integer.MAX_VALUE));
         }
      }

      return (IEntityLivingData)var2;
   }

   public static class GroupData implements IEntityLivingData {
      public int field_111105_a;

      public void func_111104_a(Random par1) {
         int var2 = par1.nextInt(5);
         if (var2 <= 1) {
            this.field_111105_a = Potion.moveSpeed.id;
         } else if (var2 <= 2) {
            this.field_111105_a = Potion.damageBoost.id;
         } else if (var2 <= 3) {
            this.field_111105_a = Potion.regeneration.id;
         } else if (var2 <= 4) {
            this.field_111105_a = Potion.invisibility.id;
         }
      }
   }
}
