package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityMinecart extends Entity {
   private boolean isInReverse;
   private String entityName;
   private static final int[][][] matrix = new int[][][]{
      {{0, 0, -1}, {0, 0, 1}},
      {{-1, 0, 0}, {1, 0, 0}},
      {{-1, -1, 0}, {1, 0, 0}},
      {{-1, 0, 0}, {1, -1, 0}},
      {{0, 0, -1}, {0, -1, 1}},
      {{0, -1, -1}, {0, 0, 1}},
      {{0, 0, 1}, {1, 0, 0}},
      {{0, 0, 1}, {-1, 0, 0}},
      {{0, 0, -1}, {-1, 0, 0}},
      {{0, 0, -1}, {1, 0, 0}}
   };
   private int turnProgress;
   private double minecartX;
   private double minecartY;
   private double minecartZ;
   private double minecartYaw;
   private double minecartPitch;
   private double velocityX;
   private double velocityY;
   private double velocityZ;

   public EntityMinecart(World par1) {
      super(par1);
      this.preventEntitySpawning = true;
      this.setSize(0.8630137F * 1.1355556F, 1.7405405F * 0.4021739F);
      this.yOffset = this.height / 2.0F;
   }

   public static EntityMinecart createMinecart(World par1, double par2, double par3, double par4, int par5) {
      switch (par5) {
         case 1:
            return new EntityMinecartChest(par1, par2, par3, par4);
         case 2:
            return new EntityMinecartFurnace(par1, par2, par3, par4);
         case 3:
            return new EntityMinecartTNT(par1, par2, par3, par4);
         case 4:
            return new EntityMinecartMobSpawner(par1, par2, par3, par4);
         case 5:
            return new EntityMinecartHopper(par1, par2, par3, par4);
         case 6:
            return new EntityMinecartCommandBlock(par1, par2, par3, par4);
         default:
            return new EntityMinecartEmpty(par1, par2, par3, par4);
      }
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(1));
      this.dataWatcher.addObject(19, new Float(0.0F));
      this.dataWatcher.addObject(20, new Integer(0));
      this.dataWatcher.addObject(21, new Integer(6));
      this.dataWatcher.addObject(22, (byte)0);
   }

   @Override
   public AxisAlignedBB getCollisionBox(Entity entityIn) {
      return entityIn.canBePushed() ? entityIn.boundingBox : null;
   }

   @Override
   public AxisAlignedBB getBoundingBox() {
      return null;
   }

   @Override
   public boolean canBePushed() {
      return true;
   }

   public EntityMinecart(World par1, double par2, double par3, double par4) {
      this(par1);
      this.setPosition(par2, par3, par4);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = par2;
      this.prevPosY = par3;
      this.prevPosZ = par4;
   }

   @Override
   public double getMountedYOffset() {
      return (double)this.height * 0.0 - 1.6511627F * 0.1816901532507826;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.worldObj.isRemote || this.isDead) {
         return true;
      } else if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setRollingDirection(-this.getRollingDirection());
         this.setRollingAmplitude(10);
         this.setBeenAttacked();
         this.setDamage(this.getDamage() + amount * (float)10);
         boolean var3 = source.getEntity() instanceof EntityPlayer && ((EntityPlayer)source.getEntity()).capabilities.isCreativeMode;
         if (var3 || this.getDamage() > (float)40) {
            if (this.riddenByEntity != null) {
               this.riddenByEntity.mountEntity(this);
            }

            if (var3 && !this.isCustomInventoryName()) {
               this.setDead();
            } else {
               this.killMinecart(source);
            }
         }

         return true;
      }
   }

   public void killMinecart(DamageSource par1) {
      this.setDead();
      ItemStack var2 = new ItemStack(Items.minecart, 1);
      if (this.entityName != null) {
         var2.setStackDisplayName(this.entityName);
      }

      this.entityDropItem(var2, 0.0F);
   }

   @Override
   public void performHurtAnimation() {
      this.setRollingDirection(-this.getRollingDirection());
      this.setRollingAmplitude(10);
      this.setDamage(this.getDamage() + this.getDamage() * (float)10);
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public void setDead() {
      super.setDead();
   }

   @Override
   public void x_() {
      if (this.getRollingAmplitude() > 0) {
         this.setRollingAmplitude(this.getRollingAmplitude() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      if (this.posY < (double)-64) {
         this.kill();
      }

      if (!this.worldObj.isRemote && this.worldObj instanceof WorldServer) {
         this.worldObj.theProfiler.startSection("portal");
         MinecraftServer var2 = ((WorldServer)this.worldObj).func_73046_m();
         int var1 = this.getMaxInPortalTime();
         if (this.inPortal) {
            if (var2.method_669()) {
               if (this.ridingEntity == null && this.portalCounter++ >= var1) {
                  this.portalCounter = var1;
                  this.timeUntilPortal = this.getPortalCooldown();
                  byte var3;
                  if (this.worldObj.provider.dimensionId == -1) {
                     var3 = 0;
                  } else {
                     var3 = -1;
                  }

                  this.travelToDimension(var3);
               }

               this.inPortal = false;
            }
         } else {
            if (this.portalCounter > 0) {
               this.portalCounter -= 4;
            }

            if (this.portalCounter < 0) {
               this.portalCounter = 0;
            }
         }

         if (this.timeUntilPortal > 0) {
            this.timeUntilPortal--;
         }

         this.worldObj.theProfiler.endSection();
      }

      if (this.worldObj.isRemote) {
         if (this.turnProgress > 0) {
            double var19 = this.posX + (this.minecartX - this.posX) / (double)this.turnProgress;
            double var4 = this.posY + (this.minecartY - this.posY) / (double)this.turnProgress;
            double var6 = this.posZ + (this.minecartZ - this.posZ) / (double)this.turnProgress;
            double var8 = MathHelper.wrapAngleTo180_double(this.minecartYaw - (double)this.rotationYaw);
            this.rotationYaw = (float)((double)this.rotationYaw + var8 / (double)this.turnProgress);
            this.rotationPitch = (float)((double)this.rotationPitch + (this.minecartPitch - (double)this.rotationPitch) / (double)this.turnProgress);
            this.turnProgress--;
            this.setPosition(var19, var4, var6);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         }
      } else {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.10204082F * 0.39199997780323104;
         int var20 = MathHelper.floor_double(this.posX);
         int var18 = MathHelper.floor_double(this.posY);
         int var21 = MathHelper.floor_double(this.posZ);
         if (BlockRailBase.isRailBlockAt(this.worldObj, var20, var18 - 1, var21)) {
            var18--;
         }

         double var22 = 1.7599999475479142 * 0.22727273F;
         double var23 = 2.2857144F * 0.003417968597204897;
         Block var24 = this.worldObj.a_(var20, var18, var21);
         if (BlockRailBase.isRailBlock(var24)) {
            int var9 = this.worldObj.getBlockMetadata(var20, var18, var21);
            this.func_145821_a(var20, var18, var21, var22, var23, var24, var9);
            if (var24 == Blocks.activator_rail) {
               this.onActivatorRailPass(var20, var18, var21, (var9 & 8) != 0);
            }
         } else {
            this.func_94088_b(var22);
         }

         this.doBlockCollisions();
         this.rotationPitch = 0.0F;
         double var25 = this.prevPosX - this.posX;
         double var11 = this.prevPosZ - this.posZ;
         if (var25 * var25 + var11 * var11 > 0.0010156249990541256 * 0.9846154F) {
            this.rotationYaw = (float)(Math.atan2(var11, var25) * (double)180 / (15.75 * 0.19946620022792338));
            if (this.isInReverse) {
               this.rotationYaw += (float)180;
            }
         }

         double var13 = (double)MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw);
         if (var13 < (double)-170 || var13 >= (double)170) {
            this.rotationYaw += (float)180;
            this.isInReverse = !this.isInReverse;
         }

         this.setRotation(this.rotationYaw, this.rotationPitch);
         List var15 = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(3.8823528F * 0.05151515377153494, 0.0, 0.2413793F * 0.8285714567924037));
         if (var15 != null && !var15.isEmpty()) {
            for (int var16 = 0; var16 < var15.size(); var16++) {
               Entity var17 = (Entity)var15.get(var16);
               if (var17 != this.riddenByEntity && var17.canBePushed() && var17 instanceof EntityMinecart) {
                  var17.applyEntityCollision(this);
               }
            }
         }

         if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
            if (this.riddenByEntity.ridingEntity == this) {
               this.riddenByEntity.ridingEntity = null;
            }

            this.riddenByEntity = null;
         }
      }
   }

   public void onActivatorRailPass(int par1, int par2, int par3, boolean par4) {
   }

   public void func_94088_b(double par1) {
      if (this.motionX < -par1) {
         this.motionX = -par1;
      }

      if (this.motionX > par1) {
         this.motionX = par1;
      }

      if (this.motionZ < -par1) {
         this.motionZ = -par1;
      }

      if (this.motionZ > par1) {
         this.motionZ = par1;
      }

      if (this.onGround) {
         this.motionX *= 0.3579545362413794 * 1.3968254F;
         this.motionY *= 0.6071428493881713 * 0.8235294F;
         this.motionZ *= 1.0 * 0.5;
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (!this.onGround) {
         this.motionX *= 4.0416665F * 0.23505155268606412;
         this.motionY *= 0.7124999698251495 * 1.3333334F;
         this.motionZ *= 0.04222222169240316 * 22.5;
      }
   }

   public void func_145821_a(int par1, int par2, int par3, double par4, double par5, Block par6, int par7) {
      this.fallDistance = 0.0F;
      Vec3 var10 = this.func_70489_a(this.posX, this.posY, this.posZ);
      this.posY = (double)par2;
      boolean var11 = false;
      boolean var12 = false;
      if (par6 == Blocks.golden_rail) {
         var11 = (par7 & 8) != 0;
         var12 = !var11;
      }

      if (((BlockRailBase)par6).isPowered()) {
         par7 &= 7;
      }

      if (par7 >= 2 && par7 <= 5) {
         this.posY = (double)(par2 + 1);
      }

      if (par7 == 2) {
         this.motionX -= par5;
      }

      if (par7 == 3) {
         this.motionX += par5;
      }

      if (par7 == 4) {
         this.motionZ += par5;
      }

      if (par7 == 5) {
         this.motionZ -= par5;
      }

      int[][] var13 = matrix[par7];
      double var14 = (double)(var13[1][0] - var13[0][0]);
      double var16 = (double)(var13[1][2] - var13[0][2]);
      double var18 = Math.sqrt(var14 * var14 + var16 * var16);
      double var20 = this.motionX * var14 + this.motionZ * var16;
      if (var20 < 0.0) {
         var14 = -var14;
         var16 = -var16;
      }

      double var22 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (var22 > (double)2) {
         var22 = (double)2;
      }

      this.motionX = var22 * var14 / var18;
      this.motionZ = var22 * var16 / var18;
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
         double var24 = (double)((EntityLivingBase)this.riddenByEntity).moveForward;
         if (var24 > 0.0) {
            double var26 = -Math.sin((double)(this.riddenByEntity.rotationYaw * 0.9361702F * 3.3557923F / (float)180));
            double var28 = Math.cos((double)(this.riddenByEntity.rotationYaw * 19.666666F * 0.15974201F / (float)180));
            double var30 = this.motionX * this.motionX + this.motionZ * this.motionZ;
            if (var30 < 0.6666667F * 0.014999999552965177) {
               this.motionX += var26 * 0.5263158F * 0.18999999320507074;
               this.motionZ += var28 * 0.13265306F * 0.7538461745843386;
               var12 = false;
            }
         }
      }

      if (var12) {
         double var49 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var49 < 0.04714285794569523 * 0.6363636F) {
            this.motionX *= 0.0;
            this.motionY *= 0.0;
            this.motionZ *= 0.0;
         } else {
            this.motionX *= 0.2788461525676519 * 1.7931035F;
            this.motionY *= 0.0;
            this.motionZ *= 1.0307692F * 0.48507462772873733;
         }
      }

      double var50 = 0.0;
      double var52 = (double)par1 + 0.5476190351845188 * 0.9130435F + (double)var13[0][0] * 0.9285714F * 0.5384615532745275;
      double var53 = (double)par3 + 0.6904762F * 0.7241379429412372 + (double)var13[0][2] * 1.8444444F * 0.271084344746984;
      double var54 = (double)par1 + 6.25 * 0.08 + (double)var13[1][0] * 0.5 * 1.0;
      double var32 = (double)par3 + 1.1136364F * 0.44897958746754796 + (double)var13[1][2] * 1.35F * 0.37037036382939437;
      var14 = var54 - var52;
      var16 = var32 - var53;
      if (var14 == 0.0) {
         this.posX = (double)par1 + 1.0 * 0.5;
         var50 = this.posZ - (double)par3;
      } else if (var16 == 0.0) {
         this.posZ = (double)par3 + 0.8152174F * 0.6133333450317385;
         var50 = this.posX - (double)par1;
      } else {
         double var34 = this.posX - var52;
         double var36 = this.posZ - var53;
         var50 = (var34 * var14 + var36 * var16) * (double)2;
      }

      this.posX = var52 + var14 * var50;
      this.posZ = var53 + var16 * var50;
      this.setPosition(this.posX, this.posY + (double)this.yOffset, this.posZ);
      double var55 = this.motionX;
      double var56 = this.motionZ;
      if (this.riddenByEntity != null) {
         var55 *= 0.7279411968887889 * 1.030303F;
         var56 *= 0.4946808560826003 * 1.516129F;
      }

      if (var55 < -par4) {
         var55 = -par4;
      }

      if (var55 > par4) {
         var55 = par4;
      }

      if (var56 < -par4) {
         var56 = -par4;
      }

      if (var56 > par4) {
         var56 = par4;
      }

      this.moveEntity(var55, 0.0, var56);
      if (var13[0][1] != 0 && MathHelper.floor_double(this.posX) - par1 == var13[0][0] && MathHelper.floor_double(this.posZ) - par3 == var13[0][2]) {
         this.setPosition(this.posX, this.posY + (double)var13[0][1], this.posZ);
      } else if (var13[1][1] != 0 && MathHelper.floor_double(this.posX) - par1 == var13[1][0] && MathHelper.floor_double(this.posZ) - par3 == var13[1][2]) {
         this.setPosition(this.posX, this.posY + (double)var13[1][1], this.posZ);
      }

      this.applyDrag();
      Vec3 var38 = this.func_70489_a(this.posX, this.posY, this.posZ);
      if (var38 != null && var10 != null) {
         double var39 = (var10.yCoord - var38.yCoord) * 0.029797979510933662 * 1.6779661F;
         var22 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var22 > 0.0) {
            this.motionX = this.motionX / var22 * (var22 + var39);
            this.motionZ = this.motionZ / var22 * (var22 + var39);
         }

         this.setPosition(this.posX, var38.yCoord, this.posZ);
      }

      int var57 = MathHelper.floor_double(this.posX);
      int var40 = MathHelper.floor_double(this.posZ);
      if (var57 != par1 || var40 != par3) {
         var22 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.motionX = var22 * (double)(var57 - par1);
         this.motionZ = var22 * (double)(var40 - par3);
      }

      if (var11) {
         double var41 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var41 > 0.004038461390331658 * 2.4761906F) {
            double var43 = 0.7F * 0.08571428717399132;
            this.motionX = this.motionX + this.motionX / var41 * var43;
            this.motionZ = this.motionZ + this.motionZ / var41 * var43;
         } else if (par7 == 1) {
            if (this.worldObj.a_(par1 - 1, par2, par3).isNormalCube()) {
               this.motionX = 1.08F * 0.018518517782658735;
            } else if (this.worldObj.a_(par1 + 1, par2, par3).isNormalCube()) {
               this.motionX = -0.06080000057983399 * 0.32894737F;
            }
         } else if (par7 == 0) {
            if (this.worldObj.a_(par1, par2, par3 - 1).isNormalCube()) {
               this.motionZ = 0.5833333F * 0.0342857154534788;
            } else if (this.worldObj.a_(par1, par2, par3 + 1).isNormalCube()) {
               this.motionZ = -0.0302564106263431 * 0.66101694F;
            }
         }
      }
   }

   public void applyDrag() {
      if (this.riddenByEntity != null) {
         this.motionX *= 1.5272727F * 0.6527976164272448;
         this.motionY *= 0.0;
         this.motionZ *= 3.9167856985634684 * 0.25454545F;
      } else {
         this.motionX *= 0.7836734366188548 * 1.225F;
         this.motionY *= 0.0;
         this.motionZ *= 1.8560000322659824 * 0.51724136F;
      }
   }

   public Vec3 func_70495_a(double par1, double par2, double par3, double par4) {
      int var9 = MathHelper.floor_double(par1);
      int var10 = MathHelper.floor_double(par2);
      int var11 = MathHelper.floor_double(par3);
      if (BlockRailBase.isRailBlockAt(this.worldObj, var9, var10 - 1, var11)) {
         var10--;
      }

      Block var12 = this.worldObj.a_(var9, var10, var11);
      if (!BlockRailBase.isRailBlock(var12)) {
         return null;
      } else {
         int var13 = this.worldObj.getBlockMetadata(var9, var10, var11);
         if (((BlockRailBase)var12).isPowered()) {
            var13 &= 7;
         }

         par2 = (double)var10;
         if (var13 >= 2 && var13 <= 5) {
            par2 = (double)(var10 + 1);
         }

         int[][] var14 = matrix[var13];
         double var15 = (double)(var14[1][0] - var14[0][0]);
         double var17 = (double)(var14[1][2] - var14[0][2]);
         double var19 = Math.sqrt(var15 * var15 + var17 * var17);
         var15 /= var19;
         var17 /= var19;
         par1 += var15 * par4;
         par3 += var17 * par4;
         if (var14[0][1] != 0 && MathHelper.floor_double(par1) - var9 == var14[0][0] && MathHelper.floor_double(par3) - var11 == var14[0][2]) {
            par2 += (double)var14[0][1];
         } else if (var14[1][1] != 0 && MathHelper.floor_double(par1) - var9 == var14[1][0] && MathHelper.floor_double(par3) - var11 == var14[1][2]) {
            par2 += (double)var14[1][1];
         }

         return this.func_70489_a(par1, par2, par3);
      }
   }

   public Vec3 func_70489_a(double par1, double par2, double par3) {
      int var7 = MathHelper.floor_double(par1);
      int var8 = MathHelper.floor_double(par2);
      int var9 = MathHelper.floor_double(par3);
      if (BlockRailBase.isRailBlockAt(this.worldObj, var7, var8 - 1, var9)) {
         var8--;
      }

      Block var10 = this.worldObj.a_(var7, var8, var9);
      if (BlockRailBase.isRailBlock(var10)) {
         int var11 = this.worldObj.getBlockMetadata(var7, var8, var9);
         par2 = (double)var8;
         if (((BlockRailBase)var10).isPowered()) {
            var11 &= 7;
         }

         if (var11 >= 2 && var11 <= 5) {
            par2 = (double)(var8 + 1);
         }

         int[][] var12 = matrix[var11];
         double var13 = 0.0;
         double var15 = (double)var7 + 0.48979592F * 1.0208333231922655 + (double)var12[0][0] * 1.3437500050058588 * 0.37209302F;
         double var17 = (double)var8 + 1.1666666F * 0.42857144316848494 + (double)var12[0][1] * 1.1707316800854455 * 0.42708334F;
         double var19 = (double)var9 + 0.27551020542217863 * 1.8148148F + (double)var12[0][2] * 0.21212122F * 2.357142786894528;
         double var21 = (double)var7 + 0.125 * 4.0 + (double)var12[1][0] * 0.09836066F * 5.083333232336576;
         double var23 = (double)var8 + 1.0 * 0.5 + (double)var12[1][1] * 2.4705882F * 0.20238095467863712;
         double var25 = (double)var9 + 0.7461538680488548 * 0.6701031F + (double)var12[1][2] * 1.8461539F * 0.2708333319880896;
         double var27 = var21 - var15;
         double var29 = (var23 - var17) * (double)2;
         double var31 = var25 - var19;
         if (var27 == 0.0) {
            par1 = (double)var7 + 1.0256410005608338 * 0.4875F;
            var13 = par3 - (double)var9;
         } else if (var31 == 0.0) {
            par3 = (double)var9 + 0.16847825912311534 * 2.967742F;
            var13 = par1 - (double)var7;
         } else {
            double var33 = par1 - var15;
            double var35 = par3 - var19;
            var13 = (var33 * var27 + var35 * var31) * (double)2;
         }

         par1 = var15 + var27 * var13;
         par2 = var17 + var29 * var13;
         par3 = var19 + var31 * var13;
         if (var29 < 0.0) {
            par2++;
         }

         if (var29 > 0.0) {
            par2 += 2.5666666F * 0.19480519963066795;
         }

         return Vec3.createVectorHelper(par1, par2, par3);
      } else {
         return null;
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      if (tagCompund.getBoolean("CustomDisplayTile")) {
         this.func_145819_k(tagCompund.getInteger("DisplayTile"));
         this.setDisplayTileData(tagCompund.getInteger("DisplayData"));
         this.setDisplayTileOffset(tagCompund.getInteger("DisplayOffset"));
      }

      if (tagCompund.hasKey("CustomName", 8) && tagCompund.getString("CustomName").length() > 0) {
         this.entityName = tagCompund.getString("CustomName");
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      if (this.hasDisplayTile()) {
         tagCompound.setBoolean("CustomDisplayTile", true);
         tagCompound.setInteger("DisplayTile", this.getDisplayTile().getMaterial() == Material.air ? 0 : Block.getIdFromBlock(this.getDisplayTile()));
         tagCompound.setInteger("DisplayData", this.getDisplayTileData());
         tagCompound.setInteger("DisplayOffset", this.getDisplayTileOffset());
      }

      if (this.entityName != null && this.entityName.length() > 0) {
         tagCompound.setString("CustomName", this.entityName);
      }
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   @Override
   public void applyEntityCollision(Entity entityIn) {
      if (!this.worldObj.isRemote && entityIn != this.riddenByEntity) {
         if (entityIn instanceof EntityLivingBase
            && !(entityIn instanceof EntityPlayer)
            && !(entityIn instanceof EntityIronGolem)
            && this.getMinecartType() == 0
            && this.motionX * this.motionX + this.motionZ * this.motionZ > 0.59615386F * 0.016774193290369076
            && this.riddenByEntity == null
            && entityIn.ridingEntity == null) {
            entityIn.mountEntity(this);
         }

         double var2 = entityIn.posX - this.posX;
         double var4 = entityIn.posZ - this.posZ;
         double var6 = var2 * var2 + var4 * var4;
         if (var6 >= 1.2820513F * 7.799999542602353E-5) {
            var6 = (double)MathHelper.sqrt_double(var6);
            var2 /= var6;
            var4 /= var6;
            double var8 = 1.0 / var6;
            if (var8 > 1.0) {
               var8 = 1.0;
            }

            var2 *= var8;
            var4 *= var8;
            var2 *= 1.1666666F * 0.08571428991093942;
            var4 *= 4.3333335F * 0.02307692257433955;
            var2 *= (double)(1.0F - this.entityCollisionReduction);
            var4 *= (double)(1.0F - this.entityCollisionReduction);
            var2 *= 0.70731705F * 0.7068965706119361;
            var4 *= 0.33783785F * 1.479999968242646;
            if (entityIn instanceof EntityMinecart) {
               double var10 = entityIn.posX - this.posX;
               double var12 = entityIn.posZ - this.posZ;
               Vec3 var14 = Vec3.createVectorHelper(var10, 0.0, var12).normalize();
               Vec3 var15 = Vec3.createVectorHelper(
                     (double)MathHelper.cos(this.rotationYaw * 0.6315789F * 4.974189F / (float)180),
                     0.0,
                     (double)MathHelper.sin(this.rotationYaw * ((float) Math.PI * 2.0F / 9.0F) * 4.5F / (float)180)
                  )
                  .normalize();
               double var16 = Math.abs(var14.dotProduct(var15));
               if (var16 < 0.2046511613013875 * 3.909091F) {
                  return;
               }

               double var18 = entityIn.motionX + this.motionX;
               double var20 = entityIn.motionZ + this.motionZ;
               if (((EntityMinecart)entityIn).getMinecartType() == 2 && this.getMinecartType() != 2) {
                  this.motionX *= 0.47567569808946103 * 0.42045453F;
                  this.motionZ *= 0.257894744730227 * 0.7755102F;
                  this.addVelocity(entityIn.motionX - var2, 0.0, entityIn.motionZ - var4);
                  entityIn.motionX *= 0.39506173F * 2.404687451908831;
                  entityIn.motionZ *= 1.2307693F * 0.7718749615596622;
               } else if (((EntityMinecart)entityIn).getMinecartType() != 2 && this.getMinecartType() == 2) {
                  entityIn.motionX *= 2.9F * 0.06896551600109245;
                  entityIn.motionZ *= 0.10625000118743627 * 1.882353F;
                  entityIn.addVelocity(this.motionX + var2, 0.0, this.motionZ + var4);
                  this.motionX *= 0.838235289477147 * 1.1333333F;
                  this.motionZ *= 0.9109588688769701 * 1.0428572F;
               } else {
                  var18 /= (double)2;
                  var20 /= (double)2;
                  this.motionX *= 1.5614035F * 0.12808988920600256;
                  this.motionZ *= 0.17826087175954716 * 1.1219512F;
                  this.addVelocity(var18 - var2, 0.0, var20 - var4);
                  entityIn.motionX *= 0.28947368F * 0.6909091049482016;
                  entityIn.motionZ *= 1.0 * 0.2F;
                  entityIn.addVelocity(var18 + var2, 0.0, var20 + var4);
               }
            } else {
               this.addVelocity(-var2, 0.0, -var4);
               entityIn.addVelocity(var2 / (double)4, 0.0, var4 / (double)4);
            }
         }
      }
   }

   @Override
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      this.minecartX = x;
      this.minecartY = y;
      this.minecartZ = z;
      this.minecartYaw = (double)yaw;
      this.minecartPitch = (double)pitch;
      this.turnProgress = rotationIncrements + 2;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.velocityX = this.motionX = x;
      this.velocityY = this.motionY = y;
      this.velocityZ = this.motionZ = z;
   }

   public void setDamage(float par1) {
      this.dataWatcher.updateObject(19, par1);
   }

   public float getDamage() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public void setRollingAmplitude(int par1) {
      this.dataWatcher.updateObject(17, par1);
   }

   public int getRollingAmplitude() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setRollingDirection(int par1) {
      this.dataWatcher.updateObject(18, par1);
   }

   public int getRollingDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public abstract int getMinecartType();

   public Block getDisplayTile() {
      if (!this.hasDisplayTile()) {
         return this.getDefaultDisplayTile();
      } else {
         int var1 = this.getDataWatcher().getWatchableObjectInt(20) & 65535;
         return Block.getBlockById(var1);
      }
   }

   public Block getDefaultDisplayTile() {
      return Blocks.air;
   }

   public int getDisplayTileData() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTileData() : this.getDataWatcher().getWatchableObjectInt(20) >> 16;
   }

   public int getDefaultDisplayTileData() {
      return 0;
   }

   public int getDisplayTileOffset() {
      return !this.hasDisplayTile() ? this.getDefaultDisplayTileOffset() : this.getDataWatcher().getWatchableObjectInt(21);
   }

   public int getDefaultDisplayTileOffset() {
      return 6;
   }

   public void func_145819_k(int par1) {
      this.getDataWatcher().updateObject(20, par1 & 65535 | this.getDisplayTileData() << 16);
      this.setHasDisplayTile(true);
   }

   public void setDisplayTileData(int par1) {
      this.getDataWatcher().updateObject(20, Block.getIdFromBlock(this.getDisplayTile()) & 65535 | par1 << 16);
      this.setHasDisplayTile(true);
   }

   public void setDisplayTileOffset(int par1) {
      this.getDataWatcher().updateObject(21, par1);
      this.setHasDisplayTile(true);
   }

   public boolean hasDisplayTile() {
      return this.getDataWatcher().getWatchableObjectByte(22) == 1;
   }

   public void setHasDisplayTile(boolean par1) {
      this.getDataWatcher().updateObject(22, (byte)(par1 ? 1 : 0));
   }

   public void setMinecartName(String par1) {
      this.entityName = par1;
   }

   @Override
   public String getCommandSenderName() {
      return this.entityName != null ? this.entityName : super.getCommandSenderName();
   }

   public boolean isCustomInventoryName() {
      return this.entityName != null;
   }

   public String func_95999_t() {
      return this.entityName;
   }
}
