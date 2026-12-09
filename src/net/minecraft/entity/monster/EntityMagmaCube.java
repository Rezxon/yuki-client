package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityMagmaCube extends EntitySlime {
   public EntityMagmaCube(World par1) {
      super(par1);
      this.isImmuneToFire = true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2173913F * 0.92000004386902);
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
         && this.worldObj.checkNoEntityCollision(this.boundingBox)
         && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
         && !this.worldObj.isAnyLiquid(this.boundingBox);
   }

   @Override
   public int getTotalArmorValue() {
      return this.getSlimeSize() * 3;
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return 15728880;
   }

   @Override
   public float getBrightness(float par1) {
      return 1.0F;
   }

   @Override
   public String getSlimeParticle() {
      return "flame";
   }

   @Override
   public EntitySlime createInstance() {
      return new EntityMagmaCube(this.worldObj);
   }

   @Override
   public Item getDropItem() {
      return Items.magma_cream;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      Item var3 = this.getDropItem();
      if (var3 != null && this.getSlimeSize() > 1) {
         int var4 = this.rand.nextInt(4) - 2;
         if (par2 > 0) {
            var4 += this.rand.nextInt(par2 + 1);
         }

         for (int var5 = 0; var5 < var4; var5++) {
            this.dropItem(var3, 1);
         }
      }
   }

   @Override
   public boolean isBurning() {
      return false;
   }

   @Override
   public int getJumpDelay() {
      return super.getJumpDelay() * 4;
   }

   @Override
   public void alterSquishAmount() {
      this.squishAmount *= 1.5F * 0.59999996F;
   }

   @Override
   public void k_() {
      this.motionY = (double)(12.179999F * 0.03448276F + (float)this.getSlimeSize() * 0.0058139535F * 17.2F);
      this.isAirBorne = true;
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public boolean canDamagePlayer() {
      return true;
   }

   @Override
   public int getAttackStrength() {
      return super.getAttackStrength() + 2;
   }

   @Override
   public String getJumpSound() {
      return this.getSlimeSize() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
   }

   @Override
   public boolean handleLavaMovement() {
      return false;
   }

   @Override
   public boolean makesSoundOnLand() {
      return true;
   }
}
