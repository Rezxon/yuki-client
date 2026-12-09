package net.minecraft.entity.boss;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEndPortal;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class EntityDragon extends EntityLiving implements IMob, IEntityMultiPart, IBossDisplayData {
   public double targetX;
   public double targetY;
   public double targetZ;
   public double[][] ringBuffer = new double[64][3];
   public int ringBufferIndex = -1;
   public EntityDragonPart[] dragonPartArray;
   public EntityDragonPart dragonPartHead;
   public EntityDragonPart dragonPartBody;
   public EntityDragonPart dragonPartTail1;
   public EntityDragonPart dragonPartTail2;
   public EntityDragonPart dragonPartTail3;
   public EntityDragonPart dragonPartWing1;
   public EntityDragonPart dragonPartWing2;
   public float prevAnimTime;
   public float animTime;
   public boolean forceNewTarget;
   public boolean slowed;
   private Entity target;
   public int deathTicks;
   public EntityEnderCrystal healingEnderCrystal;

   public EntityDragon(World par1) {
      super(par1);
      this.dragonPartArray = new EntityDragonPart[]{
         this.dragonPartHead = new EntityDragonPart(this, "head", (float)6, (float)6),
         this.dragonPartBody = new EntityDragonPart(this, "body", (float)8, (float)8),
         this.dragonPartTail1 = new EntityDragonPart(this, "tail", (float)4, (float)4),
         this.dragonPartTail2 = new EntityDragonPart(this, "tail", (float)4, (float)4),
         this.dragonPartTail3 = new EntityDragonPart(this, "tail", (float)4, (float)4),
         this.dragonPartWing1 = new EntityDragonPart(this, "wing", (float)4, (float)4),
         this.dragonPartWing2 = new EntityDragonPart(this, "wing", (float)4, (float)4)
      };
      this.setHealth(this.getMaxHealth());
      this.setSize((float)16, (float)8);
      this.noClip = true;
      this.isImmuneToFire = true;
      this.targetY = (double)100;
      this.ignoreFrustumCheck = true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)200);
   }

   @Override
   public void entityInit() {
      super.entityInit();
   }

   public double[] getMovementOffsets(int par1, float par2) {
      if (this.getHealth() <= 0.0F) {
         par2 = 0.0F;
      }

      par2 = 1.0F - par2;
      int var3 = this.ringBufferIndex - par1 * 1 & 63;
      int var4 = this.ringBufferIndex - par1 * 1 - 1 & 63;
      double[] var5 = new double[3];
      double var6 = this.ringBuffer[var3][0];
      double var8 = MathHelper.wrapAngleTo180_double(this.ringBuffer[var4][0] - var6);
      var5[0] = var6 + var8 * (double)par2;
      var6 = this.ringBuffer[var3][1];
      var8 = this.ringBuffer[var4][1] - var6;
      var5[1] = var6 + var8 * (double)par2;
      var5[2] = this.ringBuffer[var3][2] + (this.ringBuffer[var4][2] - this.ringBuffer[var3][2]) * (double)par2;
      return var5;
   }

   @Override
   public void i_() {
      if (this.worldObj.isRemote) {
         float var1 = MathHelper.cos(this.animTime * 0.52307695F * 6.0059857F * 2.0F);
         float var2 = MathHelper.cos(this.prevAnimTime * 1.0F * (float) Math.PI * 2.0F);
         if (var2 <= -0.92222226F * 0.3253012F && var1 >= 1.1486486F * -0.2611765F) {
            this.worldObj
               .playSound(
                  this.posX,
                  this.posY,
                  this.posZ,
                  "mob.enderdragon.wings",
                  (float)5,
                  4.769231F * 0.16774194F + this.rand.nextFloat() * 2.6F * 0.11538462F,
                  false
               );
         }
      }

      this.prevAnimTime = this.animTime;
      if (this.getHealth() <= 0.0F) {
         float var28 = (this.rand.nextFloat() - 1.3958334F * 0.35820895F) * (float)8;
         float var31 = (this.rand.nextFloat() - 1.6666666F * 0.3F) * (float)4;
         float var3 = (this.rand.nextFloat() - 0.35820895F * 1.3958334F) * (float)8;
         this.worldObj.spawnParticle("largeexplode", this.posX + (double)var28, this.posY + (double)2 + (double)var31, this.posZ + (double)var3, 0.0, 0.0, 0.0);
      } else {
         this.updateDragonEnderCrystal();
         float var29 = 0.28865978F * 0.6928572F / (MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ) * (float)10 + 1.0F);
         var29 *= (float)Math.pow((double)2, this.motionY);
         if (this.slowed) {
            this.animTime += var29 * 2.3448277F * 0.21323529F;
         } else {
            this.animTime += var29;
         }

         this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
         if (this.ringBufferIndex < 0) {
            for (int var4 = 0; var4 < this.ringBuffer.length; var4++) {
               this.ringBuffer[var4][0] = (double)this.rotationYaw;
               this.ringBuffer[var4][1] = this.posY;
            }
         }

         if (++this.ringBufferIndex == this.ringBuffer.length) {
            this.ringBufferIndex = 0;
         }

         this.ringBuffer[this.ringBufferIndex][0] = (double)this.rotationYaw;
         this.ringBuffer[this.ringBufferIndex][1] = this.posY;
         if (this.worldObj.isRemote) {
            if (this.newPosRotationIncrements > 0) {
               double var39 = this.posX + (this.newPosX - this.posX) / (double)this.newPosRotationIncrements;
               double var36 = this.posY + (this.newPosY - this.posY) / (double)this.newPosRotationIncrements;
               double var37 = this.posZ + (this.newPosZ - this.posZ) / (double)this.newPosRotationIncrements;
               double var38 = MathHelper.wrapAngleTo180_double(this.newRotationYaw - (double)this.rotationYaw);
               this.rotationYaw = (float)((double)this.rotationYaw + var38 / (double)this.newPosRotationIncrements);
               this.rotationPitch = (float)(
                  (double)this.rotationPitch + (this.newRotationPitch - (double)this.rotationPitch) / (double)this.newPosRotationIncrements
               );
               this.newPosRotationIncrements--;
               this.setPosition(var39, var36, var37);
               this.setRotation(this.rotationYaw, this.rotationPitch);
            }
         } else {
            double var10 = this.targetX - this.posX;
            double var34 = this.targetY - this.posY;
            double var6 = this.targetZ - this.posZ;
            double var8 = var10 * var10 + var34 * var34 + var6 * var6;
            if (this.target != null) {
               this.targetX = this.target.posX;
               this.targetZ = this.target.posZ;
               double var13 = this.targetX - this.posX;
               double var15 = this.targetZ - this.posZ;
               double var17 = Math.sqrt(var13 * var13 + var15 * var15);
               double var19 = 1.1538461F * 0.34666667458746175 + var17 / (double)80 - 1.0;
               if (var19 > (double)10) {
                  var19 = (double)10;
               }

               this.targetY = this.target.boundingBox.minY + var19;
            } else {
               this.targetX = this.targetX + this.rand.nextGaussian() * (double)2;
               this.targetZ = this.targetZ + this.rand.nextGaussian() * (double)2;
            }

            if (this.forceNewTarget || var8 < (double)100 || var8 > (double)22500 || this.isCollidedHorizontally || this.isCollidedVertically) {
               this.setNewTarget();
            }

            var34 /= (double)MathHelper.sqrt_double(var10 * var10 + var6 * var6);
            float var12 = 0.4935484F * 1.2156863F;
            if (var34 < (double)(-var12)) {
               var34 = (double)(-var12);
            }

            if (var34 > (double)var12) {
               var34 = (double)var12;
            }

            this.motionY += var34 * 0.88372093F * 0.11315789589054696;
            this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
            double var41 = (double)180 - Math.atan2(var10, var6) * (double)180 / (2.3271056282276086 * 1.35F);
            double var43 = MathHelper.wrapAngleTo180_double(var41 - (double)this.rotationYaw);
            if (var43 > (double)50) {
               var43 = (double)50;
            }

            if (var43 < (double)-50) {
               var43 = (double)-50;
            }

            Vec3 var45 = Vec3.createVectorHelper(this.targetX - this.posX, this.targetY - this.posY, this.targetZ - this.posZ).normalize();
            Vec3 var18 = Vec3.createVectorHelper(
                  (double)MathHelper.sin(this.rotationYaw * 0.95F * 3.3069398F / (float)180),
                  this.motionY,
                  (double)(-MathHelper.cos(this.rotationYaw * 0.24096386F * 13.037609F / (float)180))
               )
               .normalize();
            float var48 = (float)(var18.dotProduct(var45) + 0.3622448988404685 * 1.3802817F) / (3.0F * 0.5F);
            if (var48 < 0.0F) {
               var48 = 0.0F;
            }

            this.randomYawVelocity *= 0.82461536F * 0.9701493F;
            float var20 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0F + 1.0F;
            double var21 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0 + 1.0;
            if (var21 > (double)40) {
               var21 = (double)40;
            }

            this.randomYawVelocity = (float)((double)this.randomYawVelocity + var43 * (2.666666742355108 * 0.2625F / var21 / (double)var20));
            this.rotationYaw = this.rotationYaw + this.randomYawVelocity * 0.097826086F * 1.0222223F;
            float var23 = (float)((double)2 / (var21 + 1.0));
            float var24 = 10.333333F * 0.0058064517F;
            this.moveFlying(0.0F, (float)-1, var24 * (var48 * var23 + (1.0F - var23)));
            if (this.slowed) {
               this.moveEntity(
                  this.motionX * 0.45517242244676237 * 1.7575758F,
                  this.motionY * 1.4193548625887495 * 0.56363636F,
                  this.motionZ * 0.41643837461061795 * 1.9210526F
               );
            } else {
               this.moveEntity(this.motionX, this.motionY, this.motionZ);
            }

            Vec3 var25 = Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ).normalize();
            float var26 = (float)(var25.dotProduct(var18) + 1.0) / 2.0F;
            var26 = 0.6037736F * 1.325F + 0.025F * 6.0F * var26;
            this.motionX *= (double)var26;
            this.motionZ *= (double)var26;
            this.motionY *= 4.818182F * 0.18886792317451898;
         }

         this.renderYawOffset = this.rotationYaw;
         this.dragonPartHead.width = this.dragonPartHead.height = (float)3;
         this.dragonPartTail1.width = this.dragonPartTail1.height = 2.0F;
         this.dragonPartTail2.width = this.dragonPartTail2.height = 2.0F;
         this.dragonPartTail3.width = this.dragonPartTail3.height = 2.0F;
         this.dragonPartBody.height = (float)3;
         this.dragonPartBody.width = (float)5;
         this.dragonPartWing1.height = 2.0F;
         this.dragonPartWing1.width = (float)4;
         this.dragonPartWing2.height = (float)3;
         this.dragonPartWing2.width = (float)4;
         float var32 = (float)(this.getMovementOffsets(5, 1.0F)[1] - this.getMovementOffsets(10, 1.0F)[1]) * (float)10 / (float)180 * 0.9264706F * 3.3909256F;
         float var33 = MathHelper.cos(var32);
         float var42 = -MathHelper.sin(var32);
         float var14 = this.rotationYaw * (float) (Math.PI * 7.0 / 6.0) * 0.85714287F / (float)180;
         float var44 = MathHelper.sin(var14);
         float var16 = MathHelper.cos(var14);
         this.dragonPartBody.x_();
         this.dragonPartBody
            .setLocationAndAngles(
               this.posX + (double)(var44 * 0.8648649F * 0.578125F), this.posY, this.posZ - (double)(var16 * 0.3068182F * 1.6296296F), 0.0F, 0.0F
            );
         this.dragonPartWing1.x_();
         this.dragonPartWing1
            .setLocationAndAngles(
               this.posX + (double)(var16 * 4.0499997F * 1.1111112F), this.posY + (double)2, this.posZ + (double)(var44 * 3.4117646F * 1.3189656F), 0.0F, 0.0F
            );
         this.dragonPartWing2.x_();
         this.dragonPartWing2
            .setLocationAndAngles(
               this.posX - (double)(var16 * 1.0212766F * 4.40625F), this.posY + (double)2, this.posZ - (double)(var44 * 1.0106384F * 4.4526315F), 0.0F, 0.0F
            );
         if (!this.worldObj.isRemote && this.hurtTime == 0) {
            this.collideWithEntities(
               this.worldObj
                  .getEntitiesWithinAABBExcludingEntity(
                     this, this.dragonPartWing1.boundingBox.expand((double)4, (double)2, (double)4).offset(0.0, (double)-2, 0.0)
                  )
            );
            this.collideWithEntities(
               this.worldObj
                  .getEntitiesWithinAABBExcludingEntity(
                     this, this.dragonPartWing2.boundingBox.expand((double)4, (double)2, (double)4).offset(0.0, (double)-2, 0.0)
                  )
            );
            this.attackEntitiesInList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.dragonPartHead.boundingBox.expand(1.0, 1.0, 1.0)));
         }

         double[] var46 = this.getMovementOffsets(5, 1.0F);
         double[] var47 = this.getMovementOffsets(0, 1.0F);
         float var40 = MathHelper.sin(this.rotationYaw * 3.4705882F * 0.9052047F / (float)180 - this.randomYawVelocity * 0.35714287F * 0.027999999F);
         float var49 = MathHelper.cos(this.rotationYaw * 0.58177644F * 5.4F / (float)180 - this.randomYawVelocity * 0.55999994F * 0.017857144F);
         this.dragonPartHead.x_();
         this.dragonPartHead
            .setLocationAndAngles(
               this.posX + (double)(var40 * 15.62F * 0.35211268F * var33),
               this.posY + (var47[1] - var46[1]) * 1.0 + (double)(var42 * 1.2459016F * 4.414474F),
               this.posZ - (double)(var49 * 1.3174603F * 4.174699F * var33),
               0.0F,
               0.0F
            );

         for (int var50 = 0; var50 < 3; var50++) {
            EntityDragonPart var51 = null;
            if (var50 == 0) {
               var51 = this.dragonPartTail1;
            }

            if (var50 == 1) {
               var51 = this.dragonPartTail2;
            }

            if (var50 == 2) {
               var51 = this.dragonPartTail3;
            }

            double[] var22 = this.getMovementOffsets(12 + var50 * 2, 1.0F);
            float var52 = this.rotationYaw * 1.7708334F * 1.7740759F / (float)180
               + this.simplifyAngle(var22[0] - var46[0]) * 1.9318181F * 1.6262363F / (float)180 * 1.0F;
            float var53 = MathHelper.sin(var52);
            float var54 = MathHelper.cos(var52);
            float var56 = 0.35714287F * 4.2F;
            float var27 = (float)(var50 + 1) * 2.0F;
            var51.x_();
            var51.setLocationAndAngles(
               this.posX - (double)((var44 * var56 + var53 * var27) * var33),
               this.posY + (var22[1] - var46[1]) * 1.0 - (double)((var27 + var56) * var42) + 0.58762884F * 2.5526316857183895,
               this.posZ + (double)((var16 * var56 + var54 * var27) * var33),
               0.0F,
               0.0F
            );
         }

         if (!this.worldObj.isRemote) {
            this.slowed = this.destroyBlocksInAABB(this.dragonPartHead.boundingBox) | this.destroyBlocksInAABB(this.dragonPartBody.boundingBox);
         }
      }
   }

   private void updateDragonEnderCrystal() {
      if (this.healingEnderCrystal != null) {
         if (this.healingEnderCrystal.isDead) {
            if (!this.worldObj.isRemote) {
               this.attackEntityFromPart(this.dragonPartHead, DamageSource.setExplosionSource((Explosion)null), (float)10);
            }

            this.healingEnderCrystal = null;
         } else if (this.ticksExisted % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.setHealth(this.getHealth() + 1.0F);
         }
      }

      if (this.rand.nextInt(10) == 0) {
         float var1 = (float)32;
         List var2 = this.worldObj.getEntitiesWithinAABB(EntityEnderCrystal.class, this.boundingBox.expand((double)var1, (double)var1, (double)var1));
         EntityEnderCrystal var3 = null;
         double var4 = 1.8076923F * 9.94468552779144E307;

         for (EntityEnderCrystal var7 : (Iterable<EntityEnderCrystal>)(Iterable)var2) {
            double var8 = var7.getDistanceSqToEntity(this);
            if (var8 < var4) {
               var4 = var8;
               var3 = var7;
            }
         }

         this.healingEnderCrystal = var3;
      }
   }

   private void collideWithEntities(List par1) {
      double var2 = (this.dragonPartBody.boundingBox.minX + this.dragonPartBody.boundingBox.maxX) / (double)2;
      double var4 = (this.dragonPartBody.boundingBox.minZ + this.dragonPartBody.boundingBox.maxZ) / (double)2;

      for (Entity var7 : (Iterable<Entity>)(Iterable)par1) {
         if (var7 instanceof EntityLivingBase) {
            double var8 = var7.posX - var2;
            double var10 = var7.posZ - var4;
            double var12 = var8 * var8 + var10 * var10;
            var7.addVelocity(var8 / var12 * (double)4, 1.35F * 0.14814814773933715, var10 / var12 * (double)4);
         }
      }
   }

   private void attackEntitiesInList(List par1) {
      for (int var2 = 0; var2 < par1.size(); var2++) {
         Entity var3 = (Entity)par1.get(var2);
         if (var3 instanceof EntityLivingBase) {
            var3.attackEntityFrom(DamageSource.causeMobDamage(this), (float)10);
         }
      }
   }

   private void setNewTarget() {
      this.forceNewTarget = false;
      if (this.rand.nextInt(2) == 0 && !this.worldObj.playerEntities.isEmpty()) {
         this.target = this.worldObj.playerEntities.get(this.rand.nextInt(this.worldObj.playerEntities.size()));
      } else {
         boolean var1 = false;

         do {
            this.targetX = 0.0;
            this.targetY = (double)((float)70 + this.rand.nextFloat() * (float)50);
            this.targetZ = 0.0;
            this.targetX = this.targetX + (double)(this.rand.nextFloat() * (float)120 - (float)60);
            this.targetZ = this.targetZ + (double)(this.rand.nextFloat() * (float)120 - (float)60);
            double var2 = this.posX - this.targetX;
            double var4 = this.posY - this.targetY;
            double var6 = this.posZ - this.targetZ;
            var1 = var2 * var2 + var4 * var4 + var6 * var6 > (double)100;
         } while (!var1);

         this.target = null;
      }
   }

   private float simplifyAngle(double par1) {
      return (float)MathHelper.wrapAngleTo180_double(par1);
   }

   private boolean destroyBlocksInAABB(AxisAlignedBB par1) {
      int var2 = MathHelper.floor_double(par1.minX);
      int var3 = MathHelper.floor_double(par1.minY);
      int var4 = MathHelper.floor_double(par1.minZ);
      int var5 = MathHelper.floor_double(par1.maxX);
      int var6 = MathHelper.floor_double(par1.maxY);
      int var7 = MathHelper.floor_double(par1.maxZ);
      boolean var8 = false;
      boolean var9 = false;

      for (int var10 = var2; var10 <= var5; var10++) {
         for (int var11 = var3; var11 <= var6; var11++) {
            for (int var12 = var4; var12 <= var7; var12++) {
               Block var13 = this.worldObj.a_(var10, var11, var12);
               if (var13.getMaterial() != Material.air) {
                  if (var13 != Blocks.obsidian
                     && var13 != Blocks.end_stone
                     && var13 != Blocks.bedrock
                     && this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
                     var9 = this.worldObj.setBlockToAir(var10, var11, var12) || var9;
                  } else {
                     var8 = true;
                  }
               }
            }
         }
      }

      if (var9) {
         double var16 = par1.minX + (par1.maxX - par1.minX) * (double)this.rand.nextFloat();
         double var17 = par1.minY + (par1.maxY - par1.minY) * (double)this.rand.nextFloat();
         double var14 = par1.minZ + (par1.maxZ - par1.minZ) * (double)this.rand.nextFloat();
         this.worldObj.spawnParticle("largeexplode", var16, var17, var14, 0.0, 0.0, 0.0);
      }

      return var8;
   }

   @Override
   public boolean attackEntityFromPart(EntityDragonPart par1, DamageSource par2, float par3) {
      if (par1 != this.dragonPartHead) {
         par3 = par3 / (float)4 + 1.0F;
      }

      float var4 = this.rotationYaw * 1.5503964F * 2.0263157F / (float)180;
      float var5 = MathHelper.sin(var4);
      float var6 = MathHelper.cos(var4);
      this.targetX = this.posX + (double)(var5 * (float)5) + (double)((this.rand.nextFloat() - 1.2727273F * 0.39285716F) * 2.0F);
      this.targetY = this.posY + (double)(this.rand.nextFloat() * (float)3) + 1.0;
      this.targetZ = this.posZ - (double)(var6 * (float)5) + (double)((this.rand.nextFloat() - 12.0F * 0.041666668F) * 2.0F);
      this.target = null;
      if (par2.getEntity() instanceof EntityPlayer || par2.isExplosion()) {
         this.func_82195_e(par2, par3);
      }

      return true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return false;
   }

   public boolean func_82195_e(DamageSource par1, float par2) {
      return super.attackEntityFrom(par1, par2);
   }

   @Override
   public void onDeathUpdate() {
      this.deathTicks++;
      if (this.deathTicks >= 180 && this.deathTicks <= 200) {
         float var1 = (this.rand.nextFloat() - 1.2571429F * 0.39772725F) * (float)8;
         float var2 = (this.rand.nextFloat() - 0.046666667F * 10.714286F) * (float)4;
         float var3 = (this.rand.nextFloat() - 0.37857142F * 1.3207548F) * (float)8;
         this.worldObj.spawnParticle("hugeexplosion", this.posX + (double)var1, this.posY + (double)2 + (double)var2, this.posZ + (double)var3, 0.0, 0.0, 0.0);
      }

      if (!this.worldObj.isRemote) {
         if (this.deathTicks > 150 && this.deathTicks % 5 == 0) {
            int var4 = 1000;

            while (var4 > 0) {
               int var6 = EntityXPOrb.getXPSplit(var4);
               var4 -= var6;
               this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var6));
            }
         }

         if (this.deathTicks == 1) {
            this.worldObj.playBroadcastSound(1018, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
         }
      }

      this.moveEntity(0.0, 1.6545454F * 0.06043956236945969, 0.0);
      this.renderYawOffset = this.rotationYaw += (float)20;
      if (this.deathTicks == 200 && !this.worldObj.isRemote) {
         int var5 = 2000;

         while (var5 > 0) {
            int var7 = EntityXPOrb.getXPSplit(var5);
            var5 -= var7;
            this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var7));
         }

         this.createEnderPortal(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posZ));
         this.setDead();
      }
   }

   private void createEnderPortal(int par1, int par2) {
      byte var3 = 64;
      BlockEndPortal.field_149948_a = true;
      byte var4 = 4;

      for (int var5 = var3 - 1; var5 <= var3 + 32; var5++) {
         for (int var6 = par1 - var4; var6 <= par1 + var4; var6++) {
            for (int var7 = par2 - var4; var7 <= par2 + var4; var7++) {
               double var8 = (double)(var6 - par1);
               double var10 = (double)(var7 - par2);
               double var12 = var8 * var8 + var10 * var10;
               if (var12 <= ((double)var4 - 0.07368421F * 6.785714509611843) * ((double)var4 - 0.06451613F * 7.750000230968006)) {
                  if (var5 < var3) {
                     if (var12 <= ((double)(var4 - 1) - 1.2051281756589798 * 0.41489363F) * ((double)(var4 - 1) - 1.1060606F * 0.45205478713847536)) {
                        this.worldObj.setBlock(var6, var5, var7, Blocks.bedrock);
                     }
                  } else if (var5 > var3) {
                     this.worldObj.setBlock(var6, var5, var7, Blocks.air);
                  } else if (var12 > ((double)(var4 - 1) - 12.833333652052623 * 0.038961038F) * ((double)(var4 - 1) - 2.159090920790168 * 0.23157895F)) {
                     this.worldObj.setBlock(var6, var5, var7, Blocks.bedrock);
                  } else {
                     this.worldObj.setBlock(var6, var5, var7, Blocks.end_portal);
                  }
               }
            }
         }
      }

      this.worldObj.setBlock(par1, var3 + 0, par2, Blocks.bedrock);
      this.worldObj.setBlock(par1, var3 + 1, par2, Blocks.bedrock);
      this.worldObj.setBlock(par1, var3 + 2, par2, Blocks.bedrock);
      this.worldObj.setBlock(par1 - 1, var3 + 2, par2, Blocks.torch);
      this.worldObj.setBlock(par1 + 1, var3 + 2, par2, Blocks.torch);
      this.worldObj.setBlock(par1, var3 + 2, par2 - 1, Blocks.torch);
      this.worldObj.setBlock(par1, var3 + 2, par2 + 1, Blocks.torch);
      this.worldObj.setBlock(par1, var3 + 3, par2, Blocks.bedrock);
      this.worldObj.setBlock(par1, var3 + 4, par2, Blocks.dragon_egg);
      BlockEndPortal.field_149948_a = false;
   }

   @Override
   public void despawnEntity() {
   }

   @Override
   public Entity[] getParts() {
      return this.dragonPartArray;
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   @Override
   public World func_82194_d() {
      return this.worldObj;
   }

   @Override
   public String getLivingSound() {
      return "mob.enderdragon.growl";
   }

   @Override
   public String getHurtSound() {
      return "mob.enderdragon.hit";
   }

   @Override
   public float getSoundVolume() {
      return (float)5;
   }
}
