package net.minecraft.entity.monster;

import java.util.List;
import java.util.UUID;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityWitch extends EntityMob implements IRangedAttackMob {
   private static final UUID field_110184_bp = UUID.fromString("5CD17E52-A79A-43D3-A529-90FDE04B181E");
   private static final AttributeModifier field_110185_bq = new AttributeModifier(
         field_110184_bp, "Drinking speed penalty", -0.9749999447912009 * 0.25641027F, 0
      )
      .setSaved(false);
   private static final Item[] witchDrops = new Item[]{
      Items.glowstone_dust, Items.sugar, Items.redstone, Items.spider_eye, Items.glass_bottle, Items.gunpowder, Items.stick, Items.stick
   };
   private int witchAttackTimer;

   public EntityWitch(World par1) {
      super(par1);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIArrowAttack(this, 1.0, 60, (float)10));
      this.tasks.addTask(2, new EntityAIWander(this, 1.0));
      this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, (float)8));
      this.tasks.addTask(3, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(21, (byte)0);
   }

   @Override
   public String getLivingSound() {
      return "mob.witch.idle";
   }

   @Override
   public String getHurtSound() {
      return "mob.witch.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.witch.death";
   }

   public void setAggressive(boolean par1) {
      this.getDataWatcher().updateObject(21, (byte)(par1 ? 1 : 0));
   }

   public boolean getAggressive() {
      return this.getDataWatcher().getWatchableObjectByte(21) == 1;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)26);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5639534926715898 * 0.44329897F);
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void i_() {
      if (!this.worldObj.isRemote) {
         if (this.getAggressive()) {
            if (this.witchAttackTimer-- <= 0) {
               this.setAggressive(false);
               ItemStack var5 = this.getHeldItem();
               this.setCurrentItemOrArmor(0, (ItemStack)null);
               if (var5 != null && var5.getItem() == Items.potionitem) {
                  List var6 = Items.potionitem.getEffects(var5);
                  if (var6 != null) {
                     for (PotionEffect var4 : (Iterable<PotionEffect>)(Iterable)var6) {
                        this.addPotionEffect(new PotionEffect(var4));
                     }
                  }
               }

               this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).removeModifier(field_110185_bq);
            }
         } else {
            short var1 = -1;
            if (this.rand.nextFloat() < 0.4893617F * 0.30652174F && this.isInsideOfMaterial(Material.water) && !this.isPotionActive(Potion.waterBreathing)) {
               var1 = 8237;
            } else if (this.rand.nextFloat() < 2.4736843F * 0.060638297F && this.isBurning() && !this.isPotionActive(Potion.fireResistance)) {
               var1 = 16307;
            } else if (this.rand.nextFloat() < 0.058227852F * 0.8586956F && this.getHealth() < this.getMaxHealth()) {
               var1 = 16341;
            } else if (this.rand.nextFloat() < 0.20052084F * 1.2467532F
               && this.getAttackTarget() != null
               && !this.isPotionActive(Potion.moveSpeed)
               && this.getAttackTarget().getDistanceSqToEntity(this) > (double)121) {
               var1 = 16274;
            } else if (this.rand.nextFloat() < 0.058333334F * 4.285714F
               && this.getAttackTarget() != null
               && !this.isPotionActive(Potion.moveSpeed)
               && this.getAttackTarget().getDistanceSqToEntity(this) > (double)121) {
               var1 = 16274;
            }

            if (var1 > -1) {
               this.setCurrentItemOrArmor(0, new ItemStack(Items.potionitem, 1, var1));
               this.witchAttackTimer = this.getHeldItem().getMaxItemUseDuration();
               this.setAggressive(true);
               IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
               var2.removeModifier(field_110185_bq);
               var2.applyModifier(field_110185_bq);
            }
         }

         if (this.rand.nextFloat() < 0.95384616F * 7.8629033E-4F) {
            this.worldObj.setEntityState(this, (byte)15);
         }
      }

      super.i_();
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 15) {
         for (int var2 = 0; var2 < this.rand.nextInt(35) + 10; var2++) {
            this.worldObj
               .spawnParticle(
                  "witchMagic",
                  this.posX + this.rand.nextGaussian() * 2.643333183858133 * 0.04918033F,
                  this.boundingBox.maxY + 0.19318181190116368 * 2.5882354F + this.rand.nextGaussian() * 0.7474999586585916 * 0.17391305F,
                  this.posZ + this.rand.nextGaussian() * 0.11194444367455109 * 1.1612903F,
                  0.0,
                  0.0,
                  0.0
               );
         }
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   @Override
   public float applyPotionDamageCalculations(DamageSource par1, float par2) {
      par2 = super.applyPotionDamageCalculations(par1, par2);
      if (par1.getEntity() == this) {
         par2 = 0.0F;
      }

      if (par1.isMagicDamage()) {
         par2 = (float)((double)par2 * 1.8F * 0.08333333554091282);
      }

      return par2;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(3) + 1;

      for (int var4 = 0; var4 < var3; var4++) {
         int var5 = this.rand.nextInt(3);
         Item var6 = witchDrops[this.rand.nextInt(witchDrops.length)];
         if (par2 > 0) {
            var5 += this.rand.nextInt(par2 + 1);
         }

         for (int var7 = 0; var7 < var5; var7++) {
            this.dropItem(var6, 1);
         }
      }
   }

   @Override
   public void attackEntityWithRangedAttack(EntityLivingBase par1, float par2) {
      if (!this.getAggressive()) {
         EntityPotion var3 = new EntityPotion(this.worldObj, this, 32732);
         var3.rotationPitch -= (float)-20;
         double var4 = par1.posX + par1.motionX - this.posX;
         double var6 = par1.posY + (double)par1.getEyeHeight() - 2.75 * 0.40000000866976654 - this.posY;
         double var8 = par1.posZ + par1.motionZ - this.posZ;
         float var10 = MathHelper.sqrt_double(var4 * var4 + var8 * var8);
         if (var10 >= (float)8 && !par1.isPotionActive(Potion.moveSlowdown)) {
            var3.setPotionDamage(32698);
         } else if (par1.getHealth() >= (float)8 && !par1.isPotionActive(Potion.poison)) {
            var3.setPotionDamage(32660);
         } else if (var10 <= (float)3 && !par1.isPotionActive(Potion.weakness) && this.rand.nextFloat() < 0.27325583F * 0.9148936F) {
            var3.setPotionDamage(32696);
         }

         var3.a_(var4, var6 + (double)(var10 * 0.007792208F * 25.666666F), var8, 1.4318181F * 0.52380955F, (float)8);
         this.worldObj.spawnEntityInWorld(var3);
      }
   }
}
