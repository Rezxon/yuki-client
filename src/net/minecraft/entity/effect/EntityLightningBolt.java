package net.minecraft.entity.effect;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityLightningBolt extends EntityWeatherEffect {
   private int lightningState;
   public long boltVertex;
   private int boltLivingTime;

   public EntityLightningBolt(World par1, double par2, double par3, double par4) {
      super(par1);
      this.setLocationAndAngles(par2, par3, par4, 0.0F, 0.0F);
      this.lightningState = 2;
      this.boltVertex = this.rand.nextLong();
      this.boltLivingTime = this.rand.nextInt(3) + 1;
      if (!par1.isRemote
         && par1.getGameRules().getGameRuleBooleanValue("doFireTick")
         && (par1.difficultySetting == EnumDifficulty.NORMAL || par1.difficultySetting == EnumDifficulty.HARD)
         && par1.doChunksNearChunkExist(MathHelper.floor_double(par2), MathHelper.floor_double(par3), MathHelper.floor_double(par4), 10)) {
         int var8 = MathHelper.floor_double(par2);
         int var9 = MathHelper.floor_double(par3);
         int var10 = MathHelper.floor_double(par4);
         if (par1.a_(var8, var9, var10).getMaterial() == Material.air && Blocks.fire.canPlaceBlockAt(par1, var8, var9, var10)) {
            par1.setBlock(var8, var9, var10, Blocks.fire);
         }

         for (int var12 = 0; var12 < 4; var12++) {
            var9 = MathHelper.floor_double(par2) + this.rand.nextInt(3) - 1;
            var10 = MathHelper.floor_double(par3) + this.rand.nextInt(3) - 1;
            int var11 = MathHelper.floor_double(par4) + this.rand.nextInt(3) - 1;
            if (par1.a_(var9, var10, var11).getMaterial() == Material.air && Blocks.fire.canPlaceBlockAt(par1, var9, var10, var11)) {
               par1.setBlock(var9, var10, var11, Blocks.fire);
            }
         }
      }
   }

   @Override
   public void x_() {
      super.x_();
      if (this.lightningState == 2) {
         this.worldObj
            .playSoundEffect(
               this.posX,
               this.posY,
               this.posZ,
               "ambient.weather.thunder",
               (float)10000,
               0.88767123F * 0.90123457F + this.rand.nextFloat() * 0.622449F * 0.32131147F
            );
         this.worldObj
            .playSoundEffect(
               this.posX, this.posY, this.posZ, "random.explode", 2.0F, 0.8627451F * 0.57954544F + this.rand.nextFloat() * 1.2769231F * 0.15662651F
            );
      }

      this.lightningState--;
      if (this.lightningState < 0) {
         if (this.boltLivingTime == 0) {
            this.setDead();
         } else if (this.lightningState < -this.rand.nextInt(10)) {
            this.boltLivingTime--;
            this.lightningState = 1;
            this.boltVertex = this.rand.nextLong();
            if (!this.worldObj.isRemote
               && this.worldObj.getGameRules().getGameRuleBooleanValue("doFireTick")
               && this.worldObj
                  .doChunksNearChunkExist(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ), 10)) {
               int var1 = MathHelper.floor_double(this.posX);
               int var2 = MathHelper.floor_double(this.posY);
               int var3 = MathHelper.floor_double(this.posZ);
               if (this.worldObj.a_(var1, var2, var3).getMaterial() == Material.air && Blocks.fire.canPlaceBlockAt(this.worldObj, var1, var2, var3)) {
                  this.worldObj.setBlock(var1, var2, var3, Blocks.fire);
               }
            }
         }
      }

      if (this.lightningState >= 0) {
         if (this.worldObj.isRemote) {
            this.worldObj.lastLightningBolt = 2;
         } else {
            double var6 = (double)3;
            List var7 = this.worldObj
               .getEntitiesWithinAABBExcludingEntity(
                  this,
                  AxisAlignedBB.getBoundingBox(
                     this.posX - var6, this.posY - var6, this.posZ - var6, this.posX + var6, this.posY + (double)6 + var6, this.posZ + var6
                  )
               );

            for (int var4 = 0; var4 < var7.size(); var4++) {
               Entity var5 = (Entity)var7.get(var4);
               var5.onStruckByLightning(this);
            }
         }
      }
   }

   @Override
   public void entityInit() {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
   }
}
