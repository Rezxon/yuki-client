package net.minecraft.entity.monster;

import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityPigZombie extends EntityZombie {
   private static final UUID field_110189_bq = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");
   private static final AttributeModifier field_110190_br = new AttributeModifier(field_110189_bq, "Attacking speed boost", 1.6977272405296817 * 0.26506025F, 0)
      .setSaved(false);
   private int angerLevel;
   private int randomSoundDelay;
   private Entity field_110191_bu;

   public EntityPigZombie(World par1) {
      super(par1);
      this.isImmuneToFire = true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(field_110186_bp).setBaseValue(0.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.9705882625183853 * 0.5151515F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)5);
   }

   @Override
   public boolean isAIEnabled() {
      return false;
   }

   @Override
   public void x_() {
      if (this.field_110191_bu != this.entityToAttack && !this.worldObj.isRemote) {
         IAttributeInstance var1 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
         var1.removeModifier(field_110190_br);
         if (this.entityToAttack != null) {
            var1.applyModifier(field_110190_br);
         }
      }

      this.field_110191_bu = this.entityToAttack;
      if (this.randomSoundDelay > 0 && --this.randomSoundDelay == 0) {
         this.playSound(
            "mob.zombiepig.zpigangry",
            this.getSoundVolume() * 2.0F,
            ((this.rand.nextFloat() - this.rand.nextFloat()) * 1.4F * 0.14285715F + 1.0F) * 0.5882353F * 3.0599997F
         );
      }

      super.x_();
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
         && this.worldObj.checkNoEntityCollision(this.boundingBox)
         && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
         && !this.worldObj.isAnyLiquid(this.boundingBox);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setShort("Anger", (short)this.angerLevel);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.angerLevel = tagCompund.getShort("Anger");
   }

   @Override
   public Entity findPlayerToAttack() {
      return this.angerLevel == 0 ? null : super.findPlayerToAttack();
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         Entity var3 = source.getEntity();
         if (var3 instanceof EntityPlayer) {
            List var4 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand((double)32, (double)32, (double)32));

            for (int var5 = 0; var5 < var4.size(); var5++) {
               Entity var6 = (Entity)var4.get(var5);
               if (var6 instanceof EntityPigZombie) {
                  EntityPigZombie var7 = (EntityPigZombie)var6;
                  var7.becomeAngryAt(var3);
               }
            }

            this.becomeAngryAt(var3);
         }

         return super.attackEntityFrom(source, amount);
      }
   }

   private void becomeAngryAt(Entity par1) {
      this.entityToAttack = par1;
      this.angerLevel = 400 + this.rand.nextInt(400);
      this.randomSoundDelay = this.rand.nextInt(40);
   }

   @Override
   public String getLivingSound() {
      return "mob.zombiepig.zpig";
   }

   @Override
   public String getHurtSound() {
      return "mob.zombiepig.zpighurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.zombiepig.zpigdeath";
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(2 + par2);

      for (int var4 = 0; var4 < var3; var4++) {
         this.dropItem(Items.rotten_flesh, 1);
      }

      var3 = this.rand.nextInt(2 + par2);

      for (int var6 = 0; var6 < var3; var6++) {
         this.dropItem(Items.gold_nugget, 1);
      }
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      return false;
   }

   @Override
   public void dropRareDrop(int par1) {
      this.dropItem(Items.gold_ingot, 1);
   }

   @Override
   public void addRandomArmor() {
      this.setCurrentItemOrArmor(0, new ItemStack(Items.golden_sword));
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      super.onSpawnWithEgg(par1);
      this.setVillager(false);
      return par1;
   }
}
