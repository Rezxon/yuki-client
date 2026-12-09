package net.minecraft.entity.projectile;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityFishHook extends Entity {
   private static final List JUNK = Arrays.asList(
      new WeightedRandomFishable(new ItemStack(Items.leather_boots), 10).setMaxDamagePercent(1.25F * 0.71999997F),
      new WeightedRandomFishable(new ItemStack(Items.leather), 10),
      new WeightedRandomFishable(new ItemStack(Items.bone), 10),
      new WeightedRandomFishable(new ItemStack(Items.potionitem), 10),
      new WeightedRandomFishable(new ItemStack(Items.string), 5),
      new WeightedRandomFishable(new ItemStack(Items.fishing_rod), 2).setMaxDamagePercent(1.5714285F * 0.57272726F),
      new WeightedRandomFishable(new ItemStack(Items.bowl), 10),
      new WeightedRandomFishable(new ItemStack(Items.stick), 5),
      new WeightedRandomFishable(new ItemStack(Items.dye, 10, 0), 1),
      new WeightedRandomFishable(new ItemStack(Blocks.tripwire_hook), 10),
      new WeightedRandomFishable(new ItemStack(Items.rotten_flesh), 10)
   );
   private static final List VALUABLES = Arrays.asList(
      new WeightedRandomFishable(new ItemStack(Blocks.waterlily), 1),
      new WeightedRandomFishable(new ItemStack(Items.name_tag), 1),
      new WeightedRandomFishable(new ItemStack(Items.saddle), 1),
      new WeightedRandomFishable(new ItemStack(Items.bow), 1).setMaxDamagePercent(1.1486486F * 0.21764706F).setEnchantable(),
      new WeightedRandomFishable(new ItemStack(Items.fishing_rod), 1).setMaxDamagePercent(0.36956522F * 0.6764706F).setEnchantable(),
      new WeightedRandomFishable(new ItemStack(Items.book), 1).setEnchantable()
   );
   private static final List FISH = Arrays.asList(
      new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.COD.getItemDamage()), 60),
      new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.SALMON.getItemDamage()), 25),
      new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.CLOWNFISH.getItemDamage()), 2),
      new WeightedRandomFishable(new ItemStack(Items.fish, 1, ItemFishFood.FishType.PUFFERFISH.getItemDamage()), 13)
   );
   private int xTile = -1;
   private int yTile = -1;
   private int zTile = -1;
   private Block inTile;
   private boolean inGround;
   public int shake;
   public EntityPlayer angler;
   private int ticksInGround;
   private int ticksInAir;
   private int ticksCatchable;
   private int ticksCaughtDelay;
   private int ticksCatchableDelay;
   private float fishApproachAngle;
   public Entity caughtEntity;
   private int fishPosRotationIncrements;
   private double fishX;
   private double fishY;
   private double fishZ;
   private double fishYaw;
   private double fishPitch;
   private double clientMotionX;
   private double clientMotionY;
   private double clientMotionZ;

   public EntityFishHook(World par1) {
      super(par1);
      this.setSize(1.8113208F * 0.13802083F, 1.3235294F * 0.18888889F);
      this.ignoreFrustumCheck = true;
   }

   public EntityFishHook(World par1, double par2, double par3, double par4, EntityPlayer par5) {
      this(par1);
      this.setPosition(par2, par3, par4);
      this.ignoreFrustumCheck = true;
      this.angler = par5;
      par5.fishEntity = this;
   }

   public EntityFishHook(World par1, EntityPlayer par2) {
      super(par1);
      this.ignoreFrustumCheck = true;
      this.angler = par2;
      this.angler.fishEntity = this;
      this.setSize(2.4F * 0.104166664F, 0.13432835F * 1.8611112F);
      this.setLocationAndAngles(par2.posX, par2.posY + 0.20481928F * 7.90941177163879 - (double)par2.yOffset, par2.posZ, par2.rotationYaw, par2.rotationPitch);
      this.posX = this.posX - (double)(MathHelper.cos(this.rotationYaw / (float)180 * 3.3333333F * (float) (Math.PI * 3.0 / 10.0)) * 4.3F * 0.0372093F);
      this.posY -= 1.091954F * 0.09157895126121537;
      this.posZ = this.posZ - (double)(MathHelper.sin(this.rotationYaw / (float)180 * 9.873577F * 0.3181818F) * 0.03409836F * 4.6923075F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      float var3 = 1.4081633F * 0.28405797F;
      this.motionX = (double)(
         -MathHelper.sin(this.rotationYaw / (float)180 * (float) (Math.PI * 11.0 / 8.0) * 0.72727275F)
            * MathHelper.cos(this.rotationPitch / (float)180 * 0.7139983F * 4.4F)
            * var3
      );
      this.motionZ = (double)(
         MathHelper.cos(this.rotationYaw / (float)180 * 2.195122F * 1.43117F)
            * MathHelper.cos(this.rotationPitch / (float)180 * 0.71428573F * (float) (Math.PI * 7.0 / 5.0))
            * var3
      );
      this.motionY = (double)(-MathHelper.sin(this.rotationPitch / (float)180 * 2.987088F * 1.0517242F) * var3);
      this.handleHookCasting(this.motionX, this.motionY, this.motionZ, 1.3134328F * 1.1420455F, 1.0F);
   }

   @Override
   public void entityInit() {
   }

   @Override
   public boolean isInRangeToRenderDist(double distance) {
      double var3 = this.boundingBox.getAverageEdgeLength() * (double)4;
      var3 *= (double)64;
      return distance < var3 * var3;
   }

   public void handleHookCasting(double var1, double var3, double var5, float var7, float var8) {
      float var9 = MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5);
      var1 /= (double)var9;
      var3 /= (double)var9;
      var5 /= (double)var9;
      var1 += this.rand.nextGaussian() * 2.2222223F * 0.0033749997636303417 * (double)var8;
      var3 += this.rand.nextGaussian() * 0.043269230149267514 * 0.17333333F * (double)var8;
      var5 += this.rand.nextGaussian() * 1.4210526F * 0.005277777869530302 * (double)var8;
      var1 *= (double)var7;
      var3 *= (double)var7;
      var5 *= (double)var7;
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      float var10 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(var1, var5) * (double)180 / (0.030927835F * 101.578162529138));
      this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(var3, (double)var10) * (double)180 / (3.8301609846147424 * 0.8202247F));
      this.ticksInGround = 0;
   }

   @Override
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      this.fishX = x;
      this.fishY = y;
      this.fishZ = z;
      this.fishYaw = (double)yaw;
      this.fishPitch = (double)pitch;
      this.fishPosRotationIncrements = rotationIncrements;
      this.motionX = this.clientMotionX;
      this.motionY = this.clientMotionY;
      this.motionZ = this.clientMotionZ;
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.clientMotionX = this.motionX = x;
      this.clientMotionY = this.motionY = y;
      this.clientMotionZ = this.motionZ = z;
   }

   @Override
   public void x_() {
      super.x_();
      if (this.fishPosRotationIncrements > 0) {
         double var1 = this.posX + (this.fishX - this.posX) / (double)this.fishPosRotationIncrements;
         double var3 = this.posY + (this.fishY - this.posY) / (double)this.fishPosRotationIncrements;
         double var5 = this.posZ + (this.fishZ - this.posZ) / (double)this.fishPosRotationIncrements;
         double var7 = MathHelper.wrapAngleTo180_double(this.fishYaw - (double)this.rotationYaw);
         this.rotationYaw = (float)((double)this.rotationYaw + var7 / (double)this.fishPosRotationIncrements);
         this.rotationPitch = (float)((double)this.rotationPitch + (this.fishPitch - (double)this.rotationPitch) / (double)this.fishPosRotationIncrements);
         this.fishPosRotationIncrements--;
         this.setPosition(var1, var3, var5);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      } else {
         if (!this.worldObj.isRemote) {
            ItemStack var28 = this.angler.getCurrentEquippedItem();
            if (this.angler.isDead
               || !this.angler.isEntityAlive()
               || var28 == null
               || var28.getItem() != Items.fishing_rod
               || this.getDistanceSqToEntity(this.angler) > (double)1024) {
               this.setDead();
               this.angler.fishEntity = null;
               return;
            }

            if (this.caughtEntity != null) {
               if (!this.caughtEntity.isDead) {
                  this.posX = this.caughtEntity.posX;
                  this.posY = this.caughtEntity.boundingBox.minY + (double)this.caughtEntity.height * 0.12549019607843137 * 6.375;
                  this.posZ = this.caughtEntity.posZ;
                  return;
               }

               this.caughtEntity = null;
            }
         }

         if (this.shake > 0) {
            this.shake--;
         }

         if (this.inGround) {
            if (this.worldObj.a_(this.xTile, this.yTile, this.zTile) == this.inTile) {
               this.ticksInGround++;
               if (this.ticksInGround == 1200) {
                  this.setDead();
               }

               return;
            }

            this.inGround = false;
            this.motionX = this.motionX * (double)(this.rand.nextFloat() * 0.5945946F * 0.33636364F);
            this.motionY = this.motionY * (double)(this.rand.nextFloat() * 0.11014493F * 1.8157895F);
            this.motionZ = this.motionZ * (double)(this.rand.nextFloat() * 0.475F * 0.42105263F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInAir++;
         }

         Vec3 var29 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         Vec3 var2 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         MovingObjectPosition var32 = this.worldObj.rayTraceBlocks(var29, var2);
         var29 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         var2 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (var32 != null) {
            var2 = Vec3.createVectorHelper(var32.hitVec.xCoord, var32.hitVec.yCoord, var32.hitVec.zCoord);
         }

         Entity var4 = null;
         List var33 = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
         double var6 = 0.0;

         for (int var10 = 0; var10 < var33.size(); var10++) {
            Entity var11 = (Entity)var33.get(var10);
            if (var11.canBeCollidedWith() && (var11 != this.angler || this.ticksInAir >= 5)) {
               float var12 = 1.3684211F * 0.21923077F;
               AxisAlignedBB var13 = var11.boundingBox.expand((double)var12, (double)var12, (double)var12);
               MovingObjectPosition var14 = var13.calculateIntercept(var29, var2);
               if (var14 != null) {
                  double var8 = var29.distanceTo(var14.hitVec);
                  if (var8 < var6 || var6 == 0.0) {
                     var4 = var11;
                     var6 = var8;
                  }
               }
            }
         }

         if (var4 != null) {
            var32 = new MovingObjectPosition(var4);
         }

         if (var32 != null) {
            if (var32.entityHit != null) {
               if (var32.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.angler), 0.0F)) {
                  this.caughtEntity = var32.entityHit;
               }
            } else {
               this.inGround = true;
            }
         }

         if (!this.inGround) {
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            float var35 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
            this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * (double)180 / (0.7894737F * 3.9793505522344055));
            this.rotationPitch = (float)(Math.atan2(this.motionY, (double)var35) * (double)180 / (1.8278357257249704 * 1.71875));

            while (this.rotationPitch - this.prevRotationPitch < (float)-180) {
               this.prevRotationPitch -= (float)360;
            }

            while (this.rotationPitch - this.prevRotationPitch >= (float)180) {
               this.prevRotationPitch += (float)360;
            }

            while (this.rotationYaw - this.prevRotationYaw < (float)-180) {
               this.prevRotationYaw -= (float)360;
            }

            while (this.rotationYaw - this.prevRotationYaw >= (float)180) {
               this.prevRotationYaw += (float)360;
            }

            this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.425F * 0.47058824F;
            this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.62F * 0.32258064F;
            float var36 = 16.0F * 0.0575F;
            if (this.onGround || this.isCollidedHorizontally) {
               var36 = 0.44F * 1.1363636F;
            }

            byte var37 = 5;
            double var38 = 0.0;

            for (int var15 = 0; var15 < var37; var15++) {
               double var16 = this.boundingBox.minY
                  + (this.boundingBox.maxY - this.boundingBox.minY) * (double)(var15 + 0) / (double)var37
                  - 0.049632354333326516 * 2.5185184F
                  + 0.072183097864375 * 1.7317073F;
               double var18 = this.boundingBox.minY
                  + (this.boundingBox.maxY - this.boundingBox.minY) * (double)(var15 + 1) / (double)var37
                  - 2.5833333F * 0.04838709826275912
                  + 0.034226189699032426 * 3.652174F;
               AxisAlignedBB var20 = AxisAlignedBB.getBoundingBox(
                  this.boundingBox.minX, var16, this.boundingBox.minZ, this.boundingBox.maxX, var18, this.boundingBox.maxZ
               );
               if (this.worldObj.isAABBInMaterial(var20, Material.water)) {
                  var38 += 1.0 / (double)var37;
               }
            }

            if (!this.worldObj.isRemote && var38 > 0.0) {
               WorldServer var39 = (WorldServer)this.worldObj;
               int var40 = 1;
               if (this.rand.nextFloat() < 11.0F * 0.022727273F
                  && this.worldObj.isRainingAt(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY) + 1, MathHelper.floor_double(this.posZ))) {
                  var40 = 2;
               }

               if (this.rand.nextFloat() < 0.065789476F * 7.6F
                  && !this.worldObj
                     .canBlockSeeTheSky(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY) + 1, MathHelper.floor_double(this.posZ))) {
                  var40--;
               }

               if (this.ticksCatchable > 0) {
                  this.ticksCatchable--;
                  if (this.ticksCatchable <= 0) {
                     this.ticksCaughtDelay = 0;
                     this.ticksCatchableDelay = 0;
                  }
               } else if (this.ticksCatchableDelay > 0) {
                  this.ticksCatchableDelay -= var40;
                  if (this.ticksCatchableDelay <= 0) {
                     this.motionY -= 0.5 * 0.4F;
                     this.playSound(
                        "random.splash", 0.31730768F * 0.7878788F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 1.3214285F * 0.30270272F
                     );
                     float var17 = (float)MathHelper.floor_double(this.boundingBox.minY);
                     var39.func_147487_a(
                        "bubble",
                        this.posX,
                        (double)(var17 + 1.0F),
                        this.posZ,
                        (int)(1.0F + this.width * (float)20),
                        (double)this.width,
                        0.0,
                        (double)this.width,
                        0.19493671000061116 * 1.025974F
                     );
                     var39.func_147487_a(
                        "wake",
                        this.posX,
                        (double)(var17 + 1.0F),
                        this.posZ,
                        (int)(1.0F + this.width * (float)20),
                        (double)this.width,
                        0.0,
                        (double)this.width,
                        1.6341463F * 0.1223880621784911
                     );
                     this.ticksCatchable = MathHelper.getRandomIntegerInRange(this.rand, 10, 30);
                  } else {
                     this.fishApproachAngle = (float)((double)this.fishApproachAngle + this.rand.nextGaussian() * (double)4);
                     float var41 = this.fishApproachAngle * 39.5F * 4.418555E-4F;
                     float var23 = MathHelper.sin(var41);
                     float var43 = MathHelper.cos(var41);
                     double var24 = this.posX + (double)(var23 * (float)this.ticksCatchableDelay * 0.17999999F * 0.5555556F);
                     double var19 = (double)((float)MathHelper.floor_double(this.boundingBox.minY) + 1.0F);
                     double var21 = this.posZ + (double)(var43 * (float)this.ticksCatchableDelay * 0.05F * 2.0F);
                     if (this.rand.nextFloat() < 0.08132531F * 1.8444444F) {
                        var39.func_147487_a("bubble", var24, var19 - 1.0 * 0.1F, var21, 1, (double)var23, 1.4117647F * 0.07083333157416852, (double)var43, 0.0);
                     }

                     float var26 = var23 * 0.011666667F * 3.4285715F;
                     float var27 = var43 * 1.1355932F * 0.035223883F;
                     var39.func_147487_a("wake", var24, var19, var21, 0, (double)var27, 0.028333332629667408 * 0.3529412F, (double)(-var26), 1.0);
                     var39.func_147487_a("wake", var24, var19, var21, 0, (double)(-var27), 3.2272727F * 0.0030985915284855834, (double)var26, 1.0);
                  }
               } else if (this.ticksCaughtDelay > 0) {
                  this.ticksCaughtDelay -= var40;
                  float var42 = 0.018333334F * 8.181818F;
                  if (this.ticksCaughtDelay < 20) {
                     var42 = (float)((double)var42 + (double)(20 - this.ticksCaughtDelay) * 2.8846154F * 0.017333333112928607);
                  } else if (this.ticksCaughtDelay < 40) {
                     var42 = (float)((double)var42 + (double)(40 - this.ticksCaughtDelay) * 0.02 * 1.0);
                  } else if (this.ticksCaughtDelay < 60) {
                     var42 = (float)((double)var42 + (double)(60 - this.ticksCaughtDelay) * 0.5555556F * 0.017999999141693156);
                  }

                  if (this.rand.nextFloat() < var42) {
                     float var47 = MathHelper.randomFloatClamp(this.rand, 0.0F, (float)360) * 0.003147315F * 5.5454545F;
                     float var44 = MathHelper.randomFloatClamp(this.rand, (float)25, (float)60);
                     double var48 = this.posX + (double)(MathHelper.sin(var47) * var44 * 1.2258065F * 0.08157895F);
                     double var45 = (double)((float)MathHelper.floor_double(this.boundingBox.minY) + 1.0F);
                     double var46 = this.posZ + (double)(MathHelper.cos(var47) * var44 * 0.36363637F * 0.275F);
                     var39.func_147487_a(
                        "splash", var48, var45, var46, 2 + this.rand.nextInt(2), 0.26666667064030963 * 0.375, 0.0, 0.21428572F * 0.46666666898462505, 0.0
                     );
                  }

                  if (this.ticksCaughtDelay <= 0) {
                     this.fishApproachAngle = MathHelper.randomFloatClamp(this.rand, 0.0F, (float)360);
                     this.ticksCatchableDelay = MathHelper.getRandomIntegerInRange(this.rand, 20, 80);
                  }
               } else {
                  this.ticksCaughtDelay = MathHelper.getRandomIntegerInRange(this.rand, 100, 900);
                  this.ticksCaughtDelay = this.ticksCaughtDelay - EnchantmentHelper.func_151387_h(this.angler) * 20 * 5;
               }

               if (this.ticksCatchable > 0) {
                  this.motionY = this.motionY
                     - (double)(this.rand.nextFloat() * this.rand.nextFloat() * this.rand.nextFloat()) * 0.29302324769044347 * 0.6825397F;
               }
            }

            double var34 = var38 * (double)2 - 1.0;
            this.motionY += 0.4949495F * 0.08081632555983355 * var34;
            if (var38 > 0.0) {
               var36 = (float)((double)var36 * 1.2905659970968986 * 0.69736844F);
               this.motionY *= 0.5565217391304348 * 1.4375;
            }

            this.motionX *= (double)var36;
            this.motionY *= (double)var36;
            this.motionZ *= (double)var36;
            this.setPosition(this.posX, this.posY, this.posZ);
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setShort("xTile", (short)this.xTile);
      tagCompound.setShort("yTile", (short)this.yTile);
      tagCompound.setShort("zTile", (short)this.zTile);
      tagCompound.setByte("inTile", (byte)Block.getIdFromBlock(this.inTile));
      tagCompound.setByte("shake", (byte)this.shake);
      tagCompound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.xTile = tagCompund.getShort("xTile");
      this.yTile = tagCompund.getShort("yTile");
      this.zTile = tagCompund.getShort("zTile");
      this.inTile = Block.getBlockById(tagCompund.getByte("inTile") & 255);
      this.shake = tagCompund.getByte("shake") & 255;
      this.inGround = tagCompund.getByte("inGround") == 1;
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   public int handleHookRetraction() {
      if (this.worldObj.isRemote) {
         return 0;
      } else {
         byte var1 = 0;
         if (this.caughtEntity != null) {
            double var2 = this.angler.posX - this.posX;
            double var4 = this.angler.posY - this.posY;
            double var6 = this.angler.posZ - this.posZ;
            double var8 = (double)MathHelper.sqrt_double(var2 * var2 + var4 * var4 + var6 * var6);
            double var10 = 0.96428573F * 0.10370370187223044;
            this.caughtEntity.motionX += var2 * var10;
            this.caughtEntity.motionY = this.caughtEntity.motionY + var4 * var10 + (double)MathHelper.sqrt_double(var8) * 0.08163265F * 0.9800000200793152;
            this.caughtEntity.motionZ += var6 * var10;
            var1 = 3;
         } else if (this.ticksCatchable > 0) {
            EntityItem var13 = new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, this.func_146033_f());
            double var3 = this.angler.posX - this.posX;
            double var5 = this.angler.posY - this.posY;
            double var7 = this.angler.posZ - this.posZ;
            double var9 = (double)MathHelper.sqrt_double(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 0.013513513339358236 * 7.4F;
            var13.motionX = var3 * var11;
            var13.motionY = var5 * var11 + (double)MathHelper.sqrt_double(var9) * 3.0 * 0.02666666666666667;
            var13.motionZ = var7 * var11;
            this.worldObj.spawnEntityInWorld(var13);
            this.angler
               .worldObj
               .spawnEntityInWorld(
                  new EntityXPOrb(
                     this.angler.worldObj,
                     this.angler.posX,
                     this.angler.posY + 1.0909091F * 0.458333319673936,
                     this.angler.posZ + 0.22340425078606604 * 2.2380953F,
                     this.rand.nextInt(6) + 1
                  )
               );
            var1 = 1;
         }

         if (this.inGround) {
            var1 = 2;
         }

         this.setDead();
         this.angler.fishEntity = null;
         return var1;
      }
   }

   private ItemStack func_146033_f() {
      float var1 = this.worldObj.rand.nextFloat();
      int var2 = EnchantmentHelper.func_151386_g(this.angler);
      int var3 = EnchantmentHelper.func_151387_h(this.angler);
      float var4 = 0.90909094F * 0.11F - (float)var2 * 24.25F * 0.0010309279F - (float)var3 * 0.00862069F * 1.16F;
      float var5 = 0.02264151F * 2.2083333F + (float)var2 * 0.070833325F * 0.14117648F - (float)var3 * 1.0F * 0.01F;
      var4 = MathHelper.clamp_float(var4, 0.0F, 1.0F);
      var5 = MathHelper.clamp_float(var5, 0.0F, 1.0F);
      if (var1 < var4) {
         this.angler.addStat(StatList.field_151183_A, 1);
         return ((WeightedRandomFishable)WeightedRandom.getRandomItem(this.rand, JUNK)).getItemStack(this.rand);
      } else {
         var1 -= var4;
         if (var1 < var5) {
            this.angler.addStat(StatList.field_151184_B, 1);
            return ((WeightedRandomFishable)WeightedRandom.getRandomItem(this.rand, VALUABLES)).getItemStack(this.rand);
         } else {
            float var6 = var1 - var5;
            this.angler.addStat(StatList.fishCaughtStat, 1);
            return ((WeightedRandomFishable)WeightedRandom.getRandomItem(this.rand, FISH)).getItemStack(this.rand);
         }
      }
   }

   @Override
   public void setDead() {
      super.setDead();
      if (this.angler != null) {
         this.angler.fishEntity = null;
      }
   }
}
