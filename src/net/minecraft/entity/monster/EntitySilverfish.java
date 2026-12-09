package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class EntitySilverfish extends EntityMob {
   private int allySummonCooldown;

   public EntitySilverfish(World par1) {
      super(par1);
      this.setSize(0.41428575F * 0.7241379F, 5.2727275F * 0.13275862F);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)8);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4935483877294145 * 1.2156863F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public Entity findPlayerToAttack() {
      double var1 = (double)8;
      return this.worldObj.getClosestVulnerablePlayerToEntity(this, var1);
   }

   @Override
   public String getLivingSound() {
      return "mob.silverfish.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.silverfish.hit";
   }

   @Override
   public String getDeathSound() {
      return "mob.silverfish.kill";
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (this.allySummonCooldown <= 0 && (source instanceof EntityDamageSource || source == DamageSource.magic)) {
            this.allySummonCooldown = 20;
         }

         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public void attackEntity(Entity par1, float par2) {
      if (this.attackTime <= 0
         && par2 < 0.91525424F * 1.3111112F
         && par1.boundingBox.maxY > this.boundingBox.minY
         && par1.boundingBox.minY < this.boundingBox.maxY) {
         this.attackTime = 20;
         this.attackEntityAsMob(par1);
      }
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.silverfish.step", 1.1034483F * 0.13593751F, 1.0F);
   }

   @Override
   public Item getDropItem() {
      return Item.getItemById(0);
   }

   @Override
   public void x_() {
      this.renderYawOffset = this.rotationYaw;
      super.x_();
   }

   @Override
   public void updateEntityActionState() {
      super.updateEntityActionState();
      if (!this.worldObj.isRemote) {
         if (this.allySummonCooldown > 0) {
            this.allySummonCooldown--;
            if (this.allySummonCooldown == 0) {
               int var1 = MathHelper.floor_double(this.posX);
               int var2 = MathHelper.floor_double(this.posY);
               int var3 = MathHelper.floor_double(this.posZ);
               boolean var5 = false;

               for (int var6 = 0; !var5 && var6 <= 5 && var6 >= -5; var6 = var6 <= 0 ? 1 - var6 : 0 - var6) {
                  for (int var4 = 0; !var5 && var4 <= 10 && var4 >= -10; var4 = var4 <= 0 ? 1 - var4 : 0 - var4) {
                     for (int var7 = 0; !var5 && var7 <= 10 && var7 >= -10; var7 = var7 <= 0 ? 1 - var7 : 0 - var7) {
                        if (this.worldObj.a_(var1 + var4, var2 + var6, var3 + var7) == Blocks.monster_egg) {
                           if (!this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
                              int var8 = this.worldObj.getBlockMetadata(var1 + var4, var2 + var6, var3 + var7);
                              ImmutablePair var9 = BlockSilverfish.func_150197_b(var8);
                              this.worldObj.setBlock(var1 + var4, var2 + var6, var3 + var7, (Block)var9.getLeft(), (Integer)var9.getRight(), 3);
                           } else {
                              this.worldObj.breakBlock(var1 + var4, var2 + var6, var3 + var7, false);
                           }

                           Blocks.monster_egg.onBlockDestroyedByPlayer(this.worldObj, var1 + var4, var2 + var6, var3 + var7, 0);
                           if (this.rand.nextBoolean()) {
                              var5 = true;
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (this.entityToAttack == null && !this.hasPath()) {
            int var10 = MathHelper.floor_double(this.posX);
            int var11 = MathHelper.floor_double(this.posY + 0.4444444444444444 * 1.125);
            int var12 = MathHelper.floor_double(this.posZ);
            int var14 = this.rand.nextInt(6);
            Block var15 = this.worldObj.a_(var10 + Facing.offsetsXForSide[var14], var11 + Facing.offsetsYForSide[var14], var12 + Facing.offsetsZForSide[var14]);
            int var13 = this.worldObj
               .getBlockMetadata(var10 + Facing.offsetsXForSide[var14], var11 + Facing.offsetsYForSide[var14], var12 + Facing.offsetsZForSide[var14]);
            if (BlockSilverfish.func_150196_a(var15)) {
               this.worldObj
                  .setBlock(
                     var10 + Facing.offsetsXForSide[var14],
                     var11 + Facing.offsetsYForSide[var14],
                     var12 + Facing.offsetsZForSide[var14],
                     Blocks.monster_egg,
                     BlockSilverfish.func_150195_a(var15, var13),
                     3
                  );
               this.spawnExplosionParticle();
               this.setDead();
            } else {
               this.updateWanderPath();
            }
         } else if (this.entityToAttack != null && !this.hasPath()) {
            this.entityToAttack = null;
         }
      }
   }

   @Override
   public float getBlockPathWeight(int par1, int par2, int par3) {
      return this.worldObj.a_(par1, par2 - 1, par3) == Blocks.stone ? (float)10 : super.getBlockPathWeight(par1, par2, par3);
   }

   @Override
   public boolean y_() {
      return true;
   }

   @Override
   public boolean getCanSpawnHere() {
      if (super.getCanSpawnHere()) {
         EntityPlayer var1 = this.worldObj.getClosestPlayerToEntity(this, (double)5);
         return var1 == null;
      } else {
         return false;
      }
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.ARTHROPOD;
   }
}
