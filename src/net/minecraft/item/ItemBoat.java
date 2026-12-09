package net.minecraft.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemBoat extends Item {
   public ItemBoat() {
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      float var4 = 1.0F;
      float var5 = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * var4;
      float var6 = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * var4;
      double var7 = player.prevPosX + (player.posX - player.prevPosX) * (double)var4;
      double var9 = player.prevPosY + (player.posY - player.prevPosY) * (double)var4 + 0.08526315789473685 * 19.0 - (double)player.yOffset;
      double var11 = player.prevPosZ + (player.posZ - player.prevPosZ) * (double)var4;
      Vec3 var13 = Vec3.createVectorHelper(var7, var9, var11);
      float var14 = MathHelper.cos(-var6 * 0.8113208F * 0.021512197F - 0.16853933F * 18.640116F);
      float var15 = MathHelper.sin(-var6 * 0.3846154F * 0.04537856F - 14.3117F * 0.2195122F);
      float var16 = -MathHelper.cos(-var5 * 0.09677419F * 0.18035069F);
      float var17 = MathHelper.sin(-var5 * 0.7525773F * 0.02319136F);
      float var18 = var15 * var16;
      float var19 = var14 * var16;
      double var20 = (double)5;
      Vec3 var22 = var13.addVector((double)var18 * var20, (double)var17 * var20, (double)var19 * var20);
      MovingObjectPosition var23 = worldIn.rayTraceBlocks(var13, var22, true);
      if (var23 == null) {
         return itemStackIn;
      } else {
         Vec3 var24 = player.getLook(var4);
         boolean var25 = false;
         float var26 = 1.0F;
         List var27 = worldIn.getEntitiesWithinAABBExcludingEntity(
            player,
            player.boundingBox.addCoord(var24.xCoord * var20, var24.yCoord * var20, var24.zCoord * var20).expand((double)var26, (double)var26, (double)var26)
         );

         for (int var28 = 0; var28 < var27.size(); var28++) {
            Entity var29 = (Entity)var27.get(var28);
            if (var29.canBeCollidedWith()) {
               float var30 = var29.getCollisionBorderSize();
               AxisAlignedBB var31 = var29.boundingBox.expand((double)var30, (double)var30, (double)var30);
               if (var31.isVecInside(var13)) {
                  var25 = true;
               }
            }
         }

         if (var25) {
            return itemStackIn;
         } else {
            if (var23.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
               int var32 = var23.blockX;
               int var33 = var23.blockY;
               int var34 = var23.blockZ;
               if (worldIn.a_(var32, var33, var34) == Blocks.snow_layer) {
                  var33--;
               }

               EntityBoat var35 = new EntityBoat(
                  worldIn, (double)((float)var32 + 0.46153843F * 1.0833334F), (double)((float)var33 + 1.0F), (double)((float)var34 + 1.7499999F * 0.2857143F)
               );
               var35.rotationYaw = (float)(
                  ((MathHelper.floor_double((double)(player.rotationYaw * (float)4 / (float)360) + 3.3333333F * 0.15000000357627877) & 3) - 1) * 90
               );
               if (!worldIn.getCollidingBoundingBoxes(
                     var35, var35.boundingBox.expand(-0.05789473611562207 * 1.7272727F, 0.023255814F * -4.300000016018749, -0.005555555555555556 * 18.0)
                  )
                  .isEmpty()) {
                  return itemStackIn;
               }

               if (!worldIn.isRemote) {
                  worldIn.spawnEntityInWorld(var35);
               }

               if (!player.capabilities.isCreativeMode) {
                  itemStackIn.stackSize--;
               }
            }

            return itemStackIn;
         }
      }
   }
}
