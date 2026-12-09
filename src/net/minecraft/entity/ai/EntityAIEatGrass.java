package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityAIEatGrass extends EntityAIBase {
   private EntityLiving grassEaterEntity;
   private World entityWorld;
   public int eatingGrassTimer;

   public EntityAIEatGrass(EntityLiving par1) {
      this.grassEaterEntity = par1;
      this.entityWorld = par1.worldObj;
      this.setMutexBits(7);
   }

   @Override
   public boolean shouldExecute() {
      if (this.grassEaterEntity.getRNG().nextInt(this.grassEaterEntity.l_() ? 50 : 1000) != 0) {
         return false;
      } else {
         int var1 = MathHelper.floor_double(this.grassEaterEntity.posX);
         int var2 = MathHelper.floor_double(this.grassEaterEntity.posY);
         int var3 = MathHelper.floor_double(this.grassEaterEntity.posZ);
         return this.entityWorld.a_(var1, var2, var3) == Blocks.tallgrass && this.entityWorld.getBlockMetadata(var1, var2, var3) == 1
            ? true
            : this.entityWorld.a_(var1, var2 - 1, var3) == Blocks.grass;
      }
   }

   @Override
   public void startExecuting() {
      this.eatingGrassTimer = 40;
      this.entityWorld.setEntityState(this.grassEaterEntity, (byte)10);
      this.grassEaterEntity.getNavigator().clearPathEntity();
   }

   @Override
   public void resetTask() {
      this.eatingGrassTimer = 0;
   }

   @Override
   public boolean continueExecuting() {
      return this.eatingGrassTimer > 0;
   }

   public int getEatingGrassTimer() {
      return this.eatingGrassTimer;
   }

   @Override
   public void updateTask() {
      this.eatingGrassTimer = Math.max(0, this.eatingGrassTimer - 1);
      if (this.eatingGrassTimer == 4) {
         int var1 = MathHelper.floor_double(this.grassEaterEntity.posX);
         int var2 = MathHelper.floor_double(this.grassEaterEntity.posY);
         int var3 = MathHelper.floor_double(this.grassEaterEntity.posZ);
         if (this.entityWorld.a_(var1, var2, var3) == Blocks.tallgrass) {
            if (this.entityWorld.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
               this.entityWorld.breakBlock(var1, var2, var3, false);
            }

            this.grassEaterEntity.eatGrassBonus();
         } else if (this.entityWorld.a_(var1, var2 - 1, var3) == Blocks.grass) {
            if (this.entityWorld.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
               this.entityWorld.playAuxSFX(2001, var1, var2 - 1, var3, Block.getIdFromBlock(Blocks.grass));
               this.entityWorld.setBlock(var1, var2 - 1, var3, Blocks.dirt, 0, 2);
            }

            this.grassEaterEntity.eatGrassBonus();
         }
      }
   }
}
