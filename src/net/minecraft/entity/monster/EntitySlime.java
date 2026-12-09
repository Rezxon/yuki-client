package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class EntitySlime extends EntityLiving implements IMob {
   public float squishAmount;
   public float squishFactor;
   public float prevSquishFactor;
   private int slimeJumpDelay;

   public EntitySlime(World par1) {
      super(par1);
      int var2 = 1 << this.rand.nextInt(3);
      this.yOffset = 0.0F;
      this.slimeJumpDelay = this.rand.nextInt(20) + 10;
      this.setSlimeSize(var2);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)1));
   }

   public void setSlimeSize(int par1) {
      this.dataWatcher.updateObject(16, new Byte((byte)par1));
      this.setSize(3.0F * 0.2F * (float)par1, 52.8F * 0.011363637F * (float)par1);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)(par1 * par1));
      this.setHealth(this.getMaxHealth());
      this.experienceValue = par1;
   }

   public int getSlimeSize() {
      return this.dataWatcher.getWatchableObjectByte(16);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("Size", this.getSlimeSize() - 1);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      int var2 = tagCompund.getInteger("Size");
      if (var2 < 0) {
         var2 = 0;
      }

      this.setSlimeSize(var2 + 1);
   }

   public String getSlimeParticle() {
      return "slime";
   }

   public String getJumpSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   @Override
   public void x_() {
      if (!this.worldObj.isRemote && this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL && this.getSlimeSize() > 0) {
         this.isDead = true;
      }

      this.squishFactor = this.squishFactor + (this.squishAmount - this.squishFactor) * 1.0425532F * 0.47959185F;
      this.prevSquishFactor = this.squishFactor;
      boolean var1 = this.onGround;
      super.x_();
      if (this.onGround && !var1) {
         int var2 = this.getSlimeSize();

         for (int var3 = 0; var3 < var2 * 8; var3++) {
            float var4 = this.rand.nextFloat() * 0.51282054F * 6.1261053F * 2.0F;
            float var5 = this.rand.nextFloat() * 1.2222222F * 0.4090909F + 0.5168539F * 0.9673913F;
            float var6 = MathHelper.sin(var4) * (float)var2 * 0.45876288F * 1.0898876F * var5;
            float var7 = MathHelper.cos(var4) * (float)var2 * 0.3880597F * 1.2884616F * var5;
            this.worldObj.spawnParticle(this.getSlimeParticle(), this.posX + (double)var6, this.boundingBox.minY, this.posZ + (double)var7, 0.0, 0.0, 0.0);
         }

         if (this.makesSoundOnLand()) {
            this.playSound(
               this.getJumpSound(),
               this.getSoundVolume(),
               ((this.rand.nextFloat() - this.rand.nextFloat()) * 1.5500001F * 0.12903225F + 1.0F) / (5.2F * 0.15384616F)
            );
         }

         this.squishAmount = -1.847826F * 0.27058825F;
      } else if (!this.onGround && var1) {
         this.squishAmount = 1.0F;
      }

      this.alterSquishAmount();
      if (this.worldObj.isRemote) {
         int var8 = this.getSlimeSize();
         this.setSize(0.9259259F * 0.64800006F * (float)var8, 1.8148148F * 0.33061227F * (float)var8);
      }
   }

   @Override
   public void updateEntityActionState() {
      this.despawnEntity();
      EntityPlayer var1 = this.worldObj.getClosestVulnerablePlayerToEntity(this, (double)16);
      if (var1 != null) {
         this.faceEntity(var1, (float)10, (float)20);
      }

      if (this.onGround && this.slimeJumpDelay-- <= 0) {
         this.slimeJumpDelay = this.getJumpDelay();
         if (var1 != null) {
            this.slimeJumpDelay /= 3;
         }

         this.isJumping = true;
         if (this.makesSoundOnJump()) {
            this.playSound(
               this.getJumpSound(),
               this.getSoundVolume(),
               ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.060606062F * 3.3F + 1.0F) * 0.90000004F * 0.8888889F
            );
         }

         this.moveStrafing = 1.0F - this.rand.nextFloat() * 2.0F;
         this.moveForward = (float)(1 * this.getSlimeSize());
      } else {
         this.isJumping = false;
         if (this.onGround) {
            this.moveStrafing = this.moveForward = 0.0F;
         }
      }
   }

   public void alterSquishAmount() {
      this.squishAmount *= 0.27333334F * 2.195122F;
   }

   public int getJumpDelay() {
      return this.rand.nextInt(20) + 10;
   }

   public EntitySlime createInstance() {
      return new EntitySlime(this.worldObj);
   }

   @Override
   public void setDead() {
      int var1 = this.getSlimeSize();
      if (!this.worldObj.isRemote && var1 > 1 && this.getHealth() <= 0.0F) {
         int var2 = 2 + this.rand.nextInt(3);

         for (int var3 = 0; var3 < var2; var3++) {
            float var4 = ((float)(var3 % 2) - 5.5714283F * 0.08974359F) * (float)var1 / (float)4;
            float var5 = ((float)(var3 / 2) - 0.745614F * 0.67058825F) * (float)var1 / (float)4;
            EntitySlime var6 = this.createInstance();
            var6.setSlimeSize(var1 / 2);
            var6.setLocationAndAngles(
               this.posX + (double)var4, this.posY + 0.69411767F * 0.7203389641300975, this.posZ + (double)var5, this.rand.nextFloat() * (float)360, 0.0F
            );
            this.worldObj.spawnEntityInWorld(var6);
         }
      }

      super.setDead();
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityIn) {
      if (this.canDamagePlayer()) {
         int var2 = this.getSlimeSize();
         if (this.canEntityBeSeen(entityIn)
            && this.getDistanceSqToEntity(entityIn) < 0.82222223F * 0.7297297203253447 * (double)var2 * 0.3125 * 1.92 * (double)var2
            && entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getAttackStrength())) {
            this.playSound("mob.attack", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.10666667F * 1.875F + 1.0F);
         }
      }
   }

   public boolean canDamagePlayer() {
      return this.getSlimeSize() > 1;
   }

   public int getAttackStrength() {
      return this.getSlimeSize();
   }

   @Override
   public String getHurtSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   @Override
   public String getDeathSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   @Override
   public Item getDropItem() {
      return this.getSlimeSize() == 1 ? Items.slime_ball : Item.getItemById(0);
   }

   @Override
   public boolean getCanSpawnHere() {
      Chunk var1 = this.worldObj.getChunkFromBlockCoords(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posZ));
      if (this.worldObj.getWorldInfo().getTerrainType() == WorldType.FLAT && this.rand.nextInt(4) != 1) {
         return false;
      } else {
         if (this.getSlimeSize() == 1 || this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL) {
            BiomeGenBase var2 = this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posZ));
            if (var2 == BiomeGenBase.swampland
               && this.posY > (double)50
               && this.posY < (double)70
               && this.rand.nextFloat() < 1.5F * 0.33333334F
               && this.rand.nextFloat() < this.worldObj.getCurrentMoonPhaseFactor()
               && this.worldObj.getBlockLightValue(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
                  <= this.rand.nextInt(8)) {
               return super.getCanSpawnHere();
            }

            if (this.rand.nextInt(10) == 0 && var1.getRandomWithSeed(987234911L).nextInt(10) == 0 && this.posY < (double)40) {
               return super.getCanSpawnHere();
            }
         }

         return false;
      }
   }

   @Override
   public float getSoundVolume() {
      return 1.0F * 0.4F * (float)this.getSlimeSize();
   }

   @Override
   public int getVerticalFaceSpeed() {
      return 0;
   }

   public boolean makesSoundOnJump() {
      return this.getSlimeSize() > 0;
   }

   public boolean makesSoundOnLand() {
      return this.getSlimeSize() > 2;
   }
}
