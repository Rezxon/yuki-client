package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityAIFollowOwner extends EntityAIBase {
   private EntityTameable thePet;
   private EntityLivingBase theOwner;
   public World theWorld;
   private double field_75336_f;
   private PathNavigate petPathfinder;
   private int field_75343_h;
   public float maxDist;
   public float minDist;
   private boolean field_75344_i;

   public EntityAIFollowOwner(EntityTameable par1, double par2, float par3, float par4) {
      this.thePet = par1;
      this.theWorld = par1.worldObj;
      this.field_75336_f = par2;
      this.petPathfinder = par1.getNavigator();
      this.minDist = par3;
      this.maxDist = par4;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      EntityLivingBase var1 = this.thePet.getOwner();
      if (var1 == null) {
         return false;
      } else if (this.thePet.isSitting()) {
         return false;
      } else if (this.thePet.getDistanceSqToEntity(var1) < (double)(this.minDist * this.minDist)) {
         return false;
      } else {
         this.theOwner = var1;
         return true;
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.petPathfinder.noPath()
         && this.thePet.getDistanceSqToEntity(this.theOwner) > (double)(this.maxDist * this.maxDist)
         && !this.thePet.isSitting();
   }

   @Override
   public void startExecuting() {
      this.field_75343_h = 0;
      this.field_75344_i = this.thePet.getNavigator().getAvoidsWater();
      this.thePet.getNavigator().setAvoidsWater(false);
   }

   @Override
   public void resetTask() {
      this.theOwner = null;
      this.petPathfinder.clearPathEntity();
      this.thePet.getNavigator().setAvoidsWater(this.field_75344_i);
   }

   @Override
   public void updateTask() {
      this.thePet.getLookHelper().setLookPositionWithEntity(this.theOwner, (float)10, (float)this.thePet.getVerticalFaceSpeed());
      if (!this.thePet.isSitting() && --this.field_75343_h <= 0) {
         this.field_75343_h = 10;
         if (!this.petPathfinder.tryMoveToEntityLiving(this.theOwner, this.field_75336_f)
            && !this.thePet.getLeashed()
            && this.thePet.getDistanceSqToEntity(this.theOwner) >= (double)144) {
            int var1 = MathHelper.floor_double(this.theOwner.posX) - 2;
            int var2 = MathHelper.floor_double(this.theOwner.posZ) - 2;
            int var3 = MathHelper.floor_double(this.theOwner.boundingBox.minY);

            for (int var4 = 0; var4 <= 4; var4++) {
               for (int var5 = 0; var5 <= 4; var5++) {
                  if ((var4 < 1 || var5 < 1 || var4 > 3 || var5 > 3)
                     && World.doesBlockHaveSolidTopSurface(this.theWorld, var1 + var4, var3 - 1, var2 + var5)
                     && !this.theWorld.a_(var1 + var4, var3, var2 + var5).isNormalCube()
                     && !this.theWorld.a_(var1 + var4, var3 + 1, var2 + var5).isNormalCube()) {
                     this.thePet
                        .setLocationAndAngles(
                           (double)((float)(var1 + var4) + 0.25308642F * 1.9756098F),
                           (double)var3,
                           (double)((float)(var2 + var5) + 1.2586207F * 0.39726025F),
                           this.thePet.rotationYaw,
                           this.thePet.rotationPitch
                        );
                     this.petPathfinder.clearPathEntity();
                     return;
                  }
               }
            }
         }
      }
   }
}
