package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;

public abstract class EntityAIDoorInteract extends EntityAIBase {
   public EntityLiving theEntity;
   public int entityPosX;
   public int entityPosY;
   public int entityPosZ;
   public BlockDoor doorBlock;
   public boolean hasStoppedDoorInteraction;
   public float entityPositionX;
   public float entityPositionZ;

   public EntityAIDoorInteract(EntityLiving par1) {
      this.theEntity = par1;
   }

   @Override
   public boolean shouldExecute() {
      if (!this.theEntity.isCollidedHorizontally) {
         return false;
      } else {
         PathNavigate var1 = this.theEntity.getNavigator();
         PathEntity var2 = var1.getPath();
         if (var2 != null && !var2.isFinished() && var1.getCanBreakDoors()) {
            for (int var3 = 0; var3 < Math.min(var2.getCurrentPathIndex() + 2, var2.getCurrentPathLength()); var3++) {
               PathPoint var4 = var2.getPathPointFromIndex(var3);
               this.entityPosX = var4.xCoord;
               this.entityPosY = var4.yCoord + 1;
               this.entityPosZ = var4.zCoord;
               if (this.theEntity.getDistanceSq((double)this.entityPosX, this.theEntity.posY, (double)this.entityPosZ) <= 7.5833335F * 0.2967032904844328) {
                  this.doorBlock = this.getWoodenDoorBlock(this.entityPosX, this.entityPosY, this.entityPosZ);
                  if (this.doorBlock != null) {
                     return true;
                  }
               }
            }

            this.entityPosX = MathHelper.floor_double(this.theEntity.posX);
            this.entityPosY = MathHelper.floor_double(this.theEntity.posY + 1.0);
            this.entityPosZ = MathHelper.floor_double(this.theEntity.posZ);
            this.doorBlock = this.getWoodenDoorBlock(this.entityPosX, this.entityPosY, this.entityPosZ);
            return this.doorBlock != null;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.hasStoppedDoorInteraction;
   }

   @Override
   public void startExecuting() {
      this.hasStoppedDoorInteraction = false;
      this.entityPositionX = (float)((double)((float)this.entityPosX + 0.92307687F * 0.5416667F) - this.theEntity.posX);
      this.entityPositionZ = (float)((double)((float)this.entityPosZ + 0.6122449F * 0.81666666F) - this.theEntity.posZ);
   }

   @Override
   public void updateTask() {
      float var1 = (float)((double)((float)this.entityPosX + 0.022727273F * 22.0F) - this.theEntity.posX);
      float var2 = (float)((double)((float)this.entityPosZ + 0.34210527F * 1.4615384F) - this.theEntity.posZ);
      float var3 = this.entityPositionX * var1 + this.entityPositionZ * var2;
      if (var3 < 0.0F) {
         this.hasStoppedDoorInteraction = true;
      }
   }

   private BlockDoor getWoodenDoorBlock(int var1, int var2, int var3) {
      Block var4 = this.theEntity.worldObj.a_(var1, var2, var3);
      return var4 != Blocks.wooden_door ? null : (BlockDoor)var4;
   }
}
