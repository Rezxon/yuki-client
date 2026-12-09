package net.minecraft.entity.monster;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySnowman extends EntityGolem implements IRangedAttackMob {
   public EntitySnowman(World par1) {
      super(par1);
      this.setSize(0.73333335F * 0.54545456F, 7.3894734F * 0.24358974F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(1, new EntityAIArrowAttack(this, 0.18181818181818182 * 6.875, 20, (float)10));
      this.tasks.addTask(2, new EntityAIWander(this, 1.0));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, (float)6));
      this.tasks.addTask(4, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, true, false, IMob.b_));
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)4);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2159091F * 0.9263157916531338);
   }

   @Override
   public void i_() {
      super.i_();
      int var1 = MathHelper.floor_double(this.posX);
      int var2 = MathHelper.floor_double(this.posY);
      int var3 = MathHelper.floor_double(this.posZ);
      if (this.isWet()) {
         this.attackEntityFrom(DamageSource.drown, 1.0F);
      }

      if (this.worldObj.a_(var1, var3).getFloatTemperature(var1, var2, var3) > 1.0F) {
         this.attackEntityFrom(DamageSource.onFire, 1.0F);
      }

      for (int var4 = 0; var4 < 4; var4++) {
         var1 = MathHelper.floor_double(this.posX + (double)((float)(var4 % 2 * 2 - 1) * 5.1F * 0.04901961F));
         var2 = MathHelper.floor_double(this.posY);
         var3 = MathHelper.floor_double(this.posZ + (double)((float)(var4 / 2 % 2 * 2 - 1) * 0.34615386F * 0.7222222F));
         if (this.worldObj.a_(var1, var2, var3).getMaterial() == Material.air
            && this.worldObj.a_(var1, var3).getFloatTemperature(var1, var2, var3) < 0.5285714F * 1.5135136F
            && Blocks.snow_layer.canPlaceBlockAt(this.worldObj, var1, var2, var3)) {
            this.worldObj.setBlock(var1, var2, var3, Blocks.snow_layer);
         }
      }
   }

   @Override
   public Item getDropItem() {
      return Items.snowball;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(16);

      for (int var4 = 0; var4 < var3; var4++) {
         this.dropItem(Items.snowball, 1);
      }
   }

   @Override
   public void attackEntityWithRangedAttack(EntityLivingBase par1, float par2) {
      EntitySnowball var3 = new EntitySnowball(this.worldObj, this);
      double var4 = par1.posX - this.posX;
      double var6 = par1.posY + (double)par1.getEyeHeight() - 3.800000102953478 * 0.28947368F - var3.posY;
      double var8 = par1.posZ - this.posZ;
      float var10 = MathHelper.sqrt_double(var4 * var4 + var8 * var8) * 0.36585367F * 0.5466667F;
      var3.a_(var4, var6 + (double)var10, var8, 5.2869563F * 0.3026316F, (float)12);
      this.playSound("random.bow", 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.7809524F * 0.5121951F + 4.5176473F * 0.17708333F));
      this.worldObj.spawnEntityInWorld(var3);
   }
}
