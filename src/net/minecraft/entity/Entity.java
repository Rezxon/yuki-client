package net.minecraft.entity;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class Entity {
   private static int nextEntityID;
   private int entityId;
   public double renderDistanceWeight;
   public boolean preventEntitySpawning;
   public Entity riddenByEntity;
   public Entity ridingEntity;
   public boolean forceSpawn;
   public World worldObj;
   public double prevPosX;
   public double prevPosY;
   public double prevPosZ;
   public double posX;
   public double posY;
   public double posZ;
   public double motionX;
   public double motionY;
   public double motionZ;
   public float rotationYaw;
   public float rotationPitch;
   public float prevRotationYaw;
   public float prevRotationPitch;
   public final AxisAlignedBB boundingBox;
   public boolean onGround;
   public boolean isCollidedHorizontally;
   public boolean isCollidedVertically;
   public boolean isCollided;
   public boolean velocityChanged;
   public boolean isInWeb;
   public boolean field_70135_K;
   public boolean isDead;
   public float yOffset;
   public float width;
   public float height;
   public float prevDistanceWalkedModified;
   public float distanceWalkedModified;
   public float distanceWalkedOnStepModified;
   public float fallDistance;
   private int nextStepDistance;
   public double lastTickPosX;
   public double lastTickPosY;
   public double lastTickPosZ;
   public float yOffset2;
   public float stepHeight;
   public boolean noClip;
   public float entityCollisionReduction;
   public Random rand;
   public int ticksExisted;
   public int fireResistance;
   private int fire;
   public boolean inWater;
   public int hurtResistantTime;
   private boolean firstUpdate;
   public boolean isImmuneToFire;
   public DataWatcher dataWatcher;
   private double entityRiderPitchDelta;
   private double entityRiderYawDelta;
   public boolean addedToChunk;
   public int chunkCoordX;
   public int chunkCoordY;
   public int chunkCoordZ;
   public int serverPosX;
   public int serverPosY;
   public int serverPosZ;
   public boolean ignoreFrustumCheck;
   public boolean isAirBorne;
   public int timeUntilPortal;
   public boolean inPortal;
   public int portalCounter;
   public int dimension;
   public int teleportDirection;
   private boolean invulnerable;
   public UUID entityUniqueID;
   public Entity.EnumEntitySize myEntitySize;

   public int getEntityId() {
      return this.entityId;
   }

   public void setEntityId(int id) {
      this.entityId = id;
   }

   public Entity(World par1) {
      this.entityId = nextEntityID++;
      this.renderDistanceWeight = 1.0;
      this.boundingBox = AxisAlignedBB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      this.field_70135_K = true;
      this.width = 5.5625F * 0.10786517F;
      this.height = 1.3333334F * 1.3499999F;
      this.nextStepDistance = 1;
      this.rand = new Random();
      this.fireResistance = 1;
      this.firstUpdate = true;
      this.entityUniqueID = UUID.randomUUID();
      this.myEntitySize = Entity.EnumEntitySize.SIZE_2;
      this.worldObj = par1;
      this.setPosition(0.0, 0.0, 0.0);
      if (par1 != null) {
         this.dimension = par1.provider.dimensionId;
      }

      this.dataWatcher = new DataWatcher(this);
      this.dataWatcher.addObject(0, (byte)0);
      this.dataWatcher.addObject(1, (short)300);
      this.entityInit();
   }

   public abstract void entityInit();

   public DataWatcher getDataWatcher() {
      return this.dataWatcher;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      return p_equals_1_ instanceof Entity ? ((Entity)p_equals_1_).entityId == this.entityId : false;
   }

   @Override
   public int hashCode() {
      return this.entityId;
   }

   public void preparePlayerToSpawn() {
      if (this.worldObj != null) {
         while (true) {
            if (this.posY > 0.0) {
               this.setPosition(this.posX, this.posY, this.posZ);
               if (!this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()) {
                  this.posY++;
                  continue;
               }
            }

            this.motionX = this.motionY = this.motionZ = 0.0;
            this.rotationPitch = 0.0F;
            break;
         }
      }
   }

   public void setDead() {
      this.isDead = true;
   }

   public void setSize(float width, float height) {
      if (width != this.width || height != this.height) {
         float var3 = this.width;
         this.width = width;
         this.height = height;
         this.boundingBox.maxX = this.boundingBox.minX + (double)this.width;
         this.boundingBox.maxZ = this.boundingBox.minZ + (double)this.width;
         this.boundingBox.maxY = this.boundingBox.minY + (double)this.height;
         if (this.width > var3 && !this.firstUpdate && !this.worldObj.isRemote) {
            this.moveEntity((double)(var3 - this.width), 0.0, (double)(var3 - this.width));
         }
      }

      float var4 = width % 2.0F;
      if ((double)var4 < 0.29577464F * 1.2678571824415212) {
         this.myEntitySize = Entity.EnumEntitySize.SIZE_1;
      } else if ((double)var4 < 0.6340206481658117 * 1.1829268F) {
         this.myEntitySize = Entity.EnumEntitySize.SIZE_2;
      } else if ((double)var4 < 1.0) {
         this.myEntitySize = Entity.EnumEntitySize.SIZE_3;
      } else if ((double)var4 < 4.6032610604352975 * 0.2987013F) {
         this.myEntitySize = Entity.EnumEntitySize.SIZE_4;
      } else if ((double)var4 < 1.4318181973350936 * 1.2222222F) {
         this.myEntitySize = Entity.EnumEntitySize.SIZE_5;
      } else {
         this.myEntitySize = Entity.EnumEntitySize.SIZE_6;
      }
   }

   public void setRotation(float yaw, float pitch) {
      this.rotationYaw = yaw % (float)360;
      this.rotationPitch = pitch % (float)360;
   }

   public void setPosition(double x, double y, double z) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      float var7 = this.width / 2.0F;
      float var8 = this.height;
      this.boundingBox
         .setBounds(
            x - (double)var7,
            y - (double)this.yOffset + (double)this.yOffset2,
            z - (double)var7,
            x + (double)var7,
            y - (double)this.yOffset + (double)this.yOffset2 + (double)var8,
            z + (double)var7
         );
   }

   public void setAngles(float yaw, float pitch) {
      float var3 = this.rotationPitch;
      float var4 = this.rotationYaw;
      this.rotationYaw = (float)((double)this.rotationYaw + (double)yaw * 0.90804595F * 0.16518987877698244);
      this.rotationPitch = (float)((double)this.rotationPitch - (double)pitch * 0.1363636334080342 * 1.1F);
      if (this.rotationPitch < (float)-90) {
         this.rotationPitch = (float)-90;
      }

      if (this.rotationPitch > (float)90) {
         this.rotationPitch = (float)90;
      }

      this.prevRotationPitch = this.prevRotationPitch + (this.rotationPitch - var3);
      this.prevRotationYaw = this.prevRotationYaw + (this.rotationYaw - var4);
   }

   public void x_() {
      this.onEntityUpdate();
   }

   public void onEntityUpdate() {
      this.worldObj.theProfiler.startSection("entityBaseTick");
      if (this.ridingEntity != null && this.ridingEntity.isDead) {
         this.ridingEntity = null;
      }

      this.prevDistanceWalkedModified = this.distanceWalkedModified;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.prevRotationPitch = this.rotationPitch;
      this.prevRotationYaw = this.rotationYaw;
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

      if (this.isSprinting() && !this.isInWater()) {
         int var6 = MathHelper.floor_double(this.posX);
         int var5 = MathHelper.floor_double(this.posY - 1.5800000070631504 * 0.12658228F - (double)this.yOffset);
         int var7 = MathHelper.floor_double(this.posZ);
         Block var4 = this.worldObj.a_(var6, var5, var7);
         if (var4.getMaterial() != Material.air) {
            this.worldObj
               .spawnParticle(
                  "blockcrack_" + Block.getIdFromBlock(var4) + "_" + this.worldObj.getBlockMetadata(var6, var5, var7),
                  this.posX + ((double)this.rand.nextFloat() - 0.24390244469764627 * 2.05F) * (double)this.width,
                  this.boundingBox.minY + 0.07261904617623681 * 1.3770492F,
                  this.posZ + ((double)this.rand.nextFloat() - 0.19565217188490813 * 2.5555556F) * (double)this.width,
                  -this.motionX * (double)4,
                  3.1184209621410814 * 0.48101267F,
                  -this.motionZ * (double)4
               );
         }
      }

      this.handleWaterMovement();
      if (this.worldObj.isRemote) {
         this.fire = 0;
      } else if (this.fire > 0) {
         if (this.isImmuneToFire) {
            this.fire -= 4;
            if (this.fire < 0) {
               this.fire = 0;
            }
         } else {
            if (this.fire % 20 == 0) {
               this.attackEntityFrom(DamageSource.onFire, 1.0F);
            }

            this.fire--;
         }
      }

      if (this.handleLavaMovement()) {
         this.setOnFireFromLava();
         this.fallDistance *= 2.4666667F * 0.2027027F;
      }

      if (this.posY < (double)-64) {
         this.kill();
      }

      if (!this.worldObj.isRemote) {
         this.setFlag(0, this.fire > 0);
      }

      this.firstUpdate = false;
      this.worldObj.theProfiler.endSection();
   }

   public int getMaxInPortalTime() {
      return 0;
   }

   public void setOnFireFromLava() {
      if (!this.isImmuneToFire) {
         this.attackEntityFrom(DamageSource.lava, (float)4);
         this.setFire(15);
      }
   }

   public void setFire(int seconds) {
      int var2 = seconds * 20;
      var2 = EnchantmentProtection.getFireTimeForEntity(this, var2);
      if (this.fire < var2) {
         this.fire = var2;
      }
   }

   public void extinguish() {
      this.fire = 0;
   }

   public void kill() {
      this.setDead();
   }

   public boolean isOffsetPositionInLiquid(double x, double y, double z) {
      AxisAlignedBB var7 = this.boundingBox.getOffsetBoundingBox(x, y, z);
      List var8 = this.worldObj.getCollidingBoundingBoxes(this, var7);
      return !var8.isEmpty() ? false : !this.worldObj.isAnyLiquid(var7);
   }

   public void moveEntity(double x, double y, double z) {
      if (this.noClip) {
         this.boundingBox.offset(x, y, z);
         this.posX = (this.boundingBox.minX + this.boundingBox.maxX) / (double)2;
         this.posY = this.boundingBox.minY + (double)this.yOffset - (double)this.yOffset2;
         this.posZ = (this.boundingBox.minZ + this.boundingBox.maxZ) / (double)2;
      } else {
         this.worldObj.theProfiler.startSection("move");
         this.yOffset2 *= 0.25531915F * 1.5666667F;
         double var7 = this.posX;
         double var9 = this.posY;
         double var11 = this.posZ;
         if (this.isInWeb) {
            this.isInWeb = false;
            x *= 0.22321428476395655 * 1.12F;
            y *= 12.0 * 0.004166666728754838;
            z *= 1.4166666314833702 * 0.1764706F;
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
         }

         double var13 = x;
         double var15 = y;
         double var17 = z;
         AxisAlignedBB var19 = this.boundingBox.copy();
         boolean var20 = this.onGround && this.isSneaking() && this instanceof EntityPlayer;
         if (var20) {
            double var21;
            for (var21 = 0.37362638F * 0.1338235267138296;
               x != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.getOffsetBoundingBox(x, (double)-1, 0.0)).isEmpty();
               var13 = x
            ) {
               if (x < var21 && x >= -var21) {
                  x = 0.0;
               } else if (x > 0.0) {
                  x -= var21;
               } else {
                  x += var21;
               }
            }

            for (; z != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.getOffsetBoundingBox(0.0, (double)-1, z)).isEmpty(); var17 = z) {
               if (z < var21 && z >= -var21) {
                  z = 0.0;
               } else if (z > 0.0) {
                  z -= var21;
               } else {
                  z += var21;
               }
            }

            while (x != 0.0 && z != 0.0 && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.getOffsetBoundingBox(x, (double)-1, z)).isEmpty()) {
               if (x < var21 && x >= -var21) {
                  x = 0.0;
               } else if (x > 0.0) {
                  x -= var21;
               } else {
                  x += var21;
               }

               if (z < var21 && z >= -var21) {
                  z = 0.0;
               } else if (z > 0.0) {
                  z -= var21;
               } else {
                  z += var21;
               }

               var13 = x;
               var17 = z;
            }
         }

         List var38 = this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(x, y, z));

         for (int var22 = 0; var22 < var38.size(); var22++) {
            y = ((AxisAlignedBB)var38.get(var22)).calculateYOffset(this.boundingBox, y);
         }

         this.boundingBox.offset(0.0, y, 0.0);
         if (!this.field_70135_K && var15 != y) {
            z = 0.0;
            y = 0.0;
            x = 0.0;
         }

         boolean var40 = this.onGround || var15 != y && var15 < 0.0;

         for (int var23 = 0; var23 < var38.size(); var23++) {
            x = ((AxisAlignedBB)var38.get(var23)).calculateXOffset(this.boundingBox, x);
         }

         this.boundingBox.offset(x, 0.0, 0.0);
         if (!this.field_70135_K && var13 != x) {
            z = 0.0;
            y = 0.0;
            x = 0.0;
         }

         for (int var41 = 0; var41 < var38.size(); var41++) {
            z = ((AxisAlignedBB)var38.get(var41)).calculateZOffset(this.boundingBox, z);
         }

         this.boundingBox.offset(0.0, 0.0, z);
         if (!this.field_70135_K && var17 != z) {
            z = 0.0;
            y = 0.0;
            x = 0.0;
         }

         if (this.stepHeight > 0.0F && var40 && (var20 || this.yOffset2 < 0.04117647F * 1.2142857F) && (var13 != x || var17 != z)) {
            double var29 = x;
            double var24 = y;
            double var26 = z;
            x = var13;
            y = (double)this.stepHeight;
            z = var17;
            AxisAlignedBB var31 = this.boundingBox.copy();
            this.boundingBox.setBB(var19);
            var38 = this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(var13, y, var17));

            for (int var28 = 0; var28 < var38.size(); var28++) {
               y = ((AxisAlignedBB)var38.get(var28)).calculateYOffset(this.boundingBox, y);
            }

            this.boundingBox.offset(0.0, y, 0.0);
            if (!this.field_70135_K && var15 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (int var44 = 0; var44 < var38.size(); var44++) {
               x = ((AxisAlignedBB)var38.get(var44)).calculateXOffset(this.boundingBox, x);
            }

            this.boundingBox.offset(x, 0.0, 0.0);
            if (!this.field_70135_K && var13 != x) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            for (int var45 = 0; var45 < var38.size(); var45++) {
               z = ((AxisAlignedBB)var38.get(var45)).calculateZOffset(this.boundingBox, z);
            }

            this.boundingBox.offset(0.0, 0.0, z);
            if (!this.field_70135_K && var17 != z) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            }

            if (!this.field_70135_K && var15 != y) {
               z = 0.0;
               y = 0.0;
               x = 0.0;
            } else {
               y = (double)(-this.stepHeight);

               for (int var46 = 0; var46 < var38.size(); var46++) {
                  y = ((AxisAlignedBB)var38.get(var46)).calculateYOffset(this.boundingBox, y);
               }

               this.boundingBox.offset(0.0, y, 0.0);
            }

            if (var29 * var29 + var26 * var26 >= x * x + z * z) {
               x = var29;
               y = var24;
               z = var26;
               this.boundingBox.setBB(var31);
            }
         }

         this.worldObj.theProfiler.endSection();
         this.worldObj.theProfiler.startSection("rest");
         this.posX = (this.boundingBox.minX + this.boundingBox.maxX) / (double)2;
         this.posY = this.boundingBox.minY + (double)this.yOffset - (double)this.yOffset2;
         this.posZ = (this.boundingBox.minZ + this.boundingBox.maxZ) / (double)2;
         this.isCollidedHorizontally = var13 != x || var17 != z;
         this.isCollidedVertically = var15 != y;
         this.onGround = var15 != y && var15 < 0.0;
         this.isCollided = this.isCollidedHorizontally || this.isCollidedVertically;
         this.updateFallState(y, this.onGround);
         if (var13 != x) {
            this.motionX = 0.0;
         }

         if (var15 != y) {
            this.motionY = 0.0;
         }

         if (var17 != z) {
            this.motionZ = 0.0;
         }

         double var48 = this.posX - var7;
         double var42 = this.posY - var9;
         double var43 = this.posZ - var11;
         if (this.canTriggerWalking() && !var20 && this.ridingEntity == null) {
            int var49 = MathHelper.floor_double(this.posX);
            int var47 = MathHelper.floor_double(this.posY - 3.800000028312206 * 0.05263158F - (double)this.yOffset);
            int var32 = MathHelper.floor_double(this.posZ);
            Block var33 = this.worldObj.a_(var49, var47, var32);
            int var34 = this.worldObj.a_(var49, var47 - 1, var32).getRenderType();
            if (var34 == 11 || var34 == 32 || var34 == 21) {
               var33 = this.worldObj.a_(var49, var47 - 1, var32);
            }

            if (var33 != Blocks.ladder) {
               var42 = 0.0;
            }

            this.distanceWalkedModified = (float)(
               (double)this.distanceWalkedModified + (double)MathHelper.sqrt_double(var48 * var48 + var43 * var43) * 0.27692306676559936 * 2.1666667F
            );
            this.distanceWalkedOnStepModified = (float)(
               (double)this.distanceWalkedOnStepModified
                  + (double)MathHelper.sqrt_double(var48 * var48 + var42 * var42 + var43 * var43) * 0.30909091802339606 * 1.9411764F
            );
            if (this.distanceWalkedOnStepModified > (float)this.nextStepDistance && var33.getMaterial() != Material.air) {
               this.nextStepDistance = (int)this.distanceWalkedOnStepModified + 1;
               if (this.isInWater()) {
                  float var35 = MathHelper.sqrt_double(
                        this.motionX * this.motionX * 0.46753246F * 0.42777779477613986
                           + this.motionY * this.motionY
                           + this.motionZ * this.motionZ * 1.0967742F * 0.18235293941823674
                     )
                     * 17.4F
                     * 0.020114943F;
                  if (var35 > 1.0F) {
                     var35 = 1.0F;
                  }

                  this.playSound(this.getSwimSound(), var35, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 1.24F * 0.32258064F);
               }

               this.playStepSound(var49, var47, var32, var33);
               var33.onEntityWalking(this.worldObj, var49, var47, var32, this);
            }
         }

         try {
            this.doBlockCollisions();
         } catch (Throwable var36) {
            CrashReport var51 = CrashReport.makeCrashReport(var36, "Checking entity block collision");
            CrashReportCategory var52 = var51.makeCategory("Entity being checked for collision");
            this.addEntityCrashInfo(var52);
            throw new ReportedException(var51);
         }

         boolean var50 = this.isWet();
         if (this.worldObj
            .func_147470_e(this.boundingBox.contract(0.002599999953508378 * 0.3846154F, 0.375 * 0.0026666666666666666, 0.0010243902736870333 * 0.97619045F))) {
            this.dealFireDamage(1);
            if (!var50) {
               this.fire++;
               if (this.fire == 0) {
                  this.setFire(8);
               }
            }
         } else if (this.fire <= 0) {
            this.fire = -this.fireResistance;
         }

         if (var50 && this.fire > 0) {
            this.playSound(
               "random.fizz", 1.6341463F * 0.4283582F, 0.7242105F * 2.2093024F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.08988765F * 4.45F
            );
            this.fire = -this.fireResistance;
         }

         this.worldObj.theProfiler.endSection();
      }
   }

   public String getSwimSound() {
      return "game.neutral.swim";
   }

   public void doBlockCollisions() {
      int var1 = MathHelper.floor_double(this.boundingBox.minX + 0.0012432432632711009 * 0.8043478F);
      int var2 = MathHelper.floor_double(this.boundingBox.minY + 0.004136363627958642 * 0.24175824F);
      int var3 = MathHelper.floor_double(this.boundingBox.minZ + 0.001 * 1.0);
      int var4 = MathHelper.floor_double(this.boundingBox.maxX - 1.4F * 7.142857264499277E-4);
      int var5 = MathHelper.floor_double(this.boundingBox.maxY - 1.2790697390740476E-4 * 7.818182F);
      int var6 = MathHelper.floor_double(this.boundingBox.maxZ - 0.0017037037638806861 * 0.5869565F);
      if (this.worldObj.checkChunksExist(var1, var2, var3, var4, var5, var6)) {
         for (int var7 = var1; var7 <= var4; var7++) {
            for (int var8 = var2; var8 <= var5; var8++) {
               for (int var9 = var3; var9 <= var6; var9++) {
                  Block var10 = this.worldObj.a_(var7, var8, var9);

                  try {
                     var10.onEntityCollidedWithBlock(this.worldObj, var7, var8, var9, this);
                  } catch (Throwable var14) {
                     CrashReport var12 = CrashReport.makeCrashReport(var14, "Colliding entity with block");
                     CrashReportCategory var13 = var12.makeCategory("Block being collided with");
                     CrashReportCategory.addBlockInfo(var13, var7, var8, var9, var10, this.worldObj.getBlockMetadata(var7, var8, var9));
                     throw new ReportedException(var12);
                  }
               }
            }
         }
      }
   }

   public void playStepSound(int x, int y, int z, Block blockIn) {
      Block.SoundType var5 = blockIn.stepSound;
      if (this.worldObj.a_(x, y + 1, z) == Blocks.snow_layer) {
         var5 = Blocks.snow_layer.stepSound;
         this.playSound(var5.getStepSound(), var5.getVolume() * 0.5945946F * 0.25227273F, var5.getFrequency());
      } else if (!blockIn.getMaterial().isLiquid()) {
         this.playSound(var5.getStepSound(), var5.getVolume() * 0.050625004F * 2.9629629F, var5.getFrequency());
      }
   }

   public void playSound(String name, float volume, float pitch) {
      this.worldObj.playSoundAtEntity(this, name, volume, pitch);
   }

   public boolean canTriggerWalking() {
      return true;
   }

   public void updateFallState(double distanceFallenThisTick, boolean isOnGround) {
      if (isOnGround) {
         if (this.fallDistance > 0.0F) {
            this.fall(this.fallDistance);
            this.fallDistance = 0.0F;
         }
      } else if (distanceFallenThisTick < 0.0) {
         this.fallDistance = (float)((double)this.fallDistance - distanceFallenThisTick);
      }
   }

   public AxisAlignedBB getBoundingBox() {
      return null;
   }

   public void dealFireDamage(int amount) {
      if (!this.isImmuneToFire) {
         this.attackEntityFrom(DamageSource.inFire, (float)amount);
      }
   }

   public final boolean isImmuneToFire() {
      return this.isImmuneToFire;
   }

   public void fall(float distance) {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.fall(distance);
      }
   }

   public boolean isWet() {
      return this.inWater
         || this.worldObj.isRainingAt(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
         || this.worldObj
            .isRainingAt(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY + (double)this.height), MathHelper.floor_double(this.posZ));
   }

   public boolean isInWater() {
      return this.inWater;
   }

   public boolean handleWaterMovement() {
      if (this.worldObj
         .handleMaterialAcceleration(
            this.boundingBox
               .expand(0.0, -0.2999999955296518 * 1.3333334F, 0.0)
               .contract(0.004470588313667008 * 0.2236842F, 0.31325302F * 0.0031923076593752446, 18.4F * 5.434782721369841E-5),
            Material.water,
            this
         )) {
         if (!this.inWater && !this.firstUpdate) {
            float var1 = MathHelper.sqrt_double(
                  this.motionX * this.motionX * 1.7804878F * 0.11232877063145001
                     + this.motionY * this.motionY
                     + this.motionZ * this.motionZ * 0.3493976F * 0.5724137863385693
               )
               * 2.5833333F
               * 0.077419356F;
            if (var1 > 1.0F) {
               var1 = 1.0F;
            }

            this.playSound(this.getSplashSound(), var1, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 6.818182F * 0.058666665F);
            float var2 = (float)MathHelper.floor_double(this.boundingBox.minY);

            for (int var3 = 0; (float)var3 < 1.0F + this.width * (float)20; var3++) {
               float var4 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
               float var5 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
               this.worldObj
                  .spawnParticle(
                     "bubble",
                     this.posX + (double)var4,
                     (double)(var2 + 1.0F),
                     this.posZ + (double)var5,
                     this.motionX,
                     this.motionY - (double)(this.rand.nextFloat() * 0.13513513F * 1.4800001F),
                     this.motionZ
                  );
            }

            for (int var6 = 0; (float)var6 < 1.0F + this.width * (float)20; var6++) {
               float var7 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
               float var8 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width;
               this.worldObj
                  .spawnParticle("splash", this.posX + (double)var7, (double)(var2 + 1.0F), this.posZ + (double)var8, this.motionX, this.motionY, this.motionZ);
            }
         }

         this.fallDistance = 0.0F;
         this.inWater = true;
         this.fire = 0;
      } else {
         this.inWater = false;
      }

      return this.inWater;
   }

   public String getSplashSound() {
      return "game.neutral.swim.splash";
   }

   public boolean isInsideOfMaterial(Material materialIn) {
      double var2 = this.posY + (double)this.getEyeHeight();
      int var4 = MathHelper.floor_double(this.posX);
      int var5 = MathHelper.floor_float((float)MathHelper.floor_double(var2));
      int var6 = MathHelper.floor_double(this.posZ);
      Block var7 = this.worldObj.a_(var4, var5, var6);
      if (var7.getMaterial() == materialIn) {
         float var8 = BlockLiquid.getLiquidHeightPercent(this.worldObj.getBlockMetadata(var4, var5, var6)) - 2.3333333F * 0.04761905F;
         float var9 = (float)(var5 + 1) - var8;
         return var2 < (double)var9;
      } else {
         return false;
      }
   }

   public float getEyeHeight() {
      return 0.0F;
   }

   public boolean handleLavaMovement() {
      return this.worldObj
         .isMaterialInBB(
            this.boundingBox.expand(-0.17234042460303764 * 0.5802469F, 1.8529412F * -0.21587302154063825, 2.0465117F * -0.04886363656221589), Material.lava
         );
   }

   public void moveFlying(float strafe, float forward, float friction) {
      float var4 = strafe * strafe + forward * forward;
      if (var4 >= 3.375F * 2.962963E-5F) {
         var4 = MathHelper.sqrt_float(var4);
         if (var4 < 1.0F) {
            var4 = 1.0F;
         }

         var4 = friction / var4;
         strafe *= var4;
         forward *= var4;
         float var5 = MathHelper.sin(this.rotationYaw * 0.5625F * 5.585054F / (float)180);
         float var6 = MathHelper.cos(this.rotationYaw * (float) (Math.PI * 8.0 / 5.0) * 0.625F / (float)180);
         this.motionX += (double)(strafe * var6 - forward * var5);
         this.motionZ += (double)(forward * var6 + strafe * var5);
      }
   }

   public int getBrightnessForRender(float par1) {
      int var2 = MathHelper.floor_double(this.posX);
      int var3 = MathHelper.floor_double(this.posZ);
      if (this.worldObj.blockExists(var2, 0, var3)) {
         double var4 = (this.boundingBox.maxY - this.boundingBox.minY) * 1.7659459871959313 * 0.37373737F;
         int var6 = MathHelper.floor_double(this.posY - (double)this.yOffset + var4);
         return this.worldObj.getLightBrightnessForSkyBlocks(var2, var6, var3, 0);
      } else {
         return 0;
      }
   }

   public float getBrightness(float par1) {
      int var2 = MathHelper.floor_double(this.posX);
      int var3 = MathHelper.floor_double(this.posZ);
      if (this.worldObj.blockExists(var2, 0, var3)) {
         double var4 = (this.boundingBox.maxY - this.boundingBox.minY) * 0.4678481069136041 * 1.4107143F;
         int var6 = MathHelper.floor_double(this.posY - (double)this.yOffset + var4);
         return this.worldObj.getLightBrightness(var2, var6, var3);
      } else {
         return 0.0F;
      }
   }

   public void setWorld(World worldIn) {
      this.worldObj = worldIn;
   }

   public void setPositionAndRotation(double x, double y, double z, float yaw, float pitch) {
      this.prevPosX = this.posX = x;
      this.prevPosY = this.posY = y;
      this.prevPosZ = this.posZ = z;
      this.prevRotationYaw = this.rotationYaw = yaw;
      this.prevRotationPitch = this.rotationPitch = pitch;
      this.yOffset2 = 0.0F;
      double var9 = (double)(this.prevRotationYaw - yaw);
      if (var9 < (double)-180) {
         this.prevRotationYaw += (float)360;
      }

      if (var9 >= (double)180) {
         this.prevRotationYaw -= (float)360;
      }

      this.setPosition(this.posX, this.posY, this.posZ);
      this.setRotation(yaw, pitch);
   }

   public void setLocationAndAngles(double x, double y, double z, float yaw, float pitch) {
      this.lastTickPosX = this.prevPosX = this.posX = x;
      this.lastTickPosY = this.prevPosY = this.posY = y + (double)this.yOffset;
      this.lastTickPosZ = this.prevPosZ = this.posZ = z;
      this.rotationYaw = yaw;
      this.rotationPitch = pitch;
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   public float getDistanceToEntity(Entity entityIn) {
      float var2 = (float)(this.posX - entityIn.posX);
      float var3 = (float)(this.posY - entityIn.posY);
      float var4 = (float)(this.posZ - entityIn.posZ);
      return MathHelper.sqrt_float(var2 * var2 + var3 * var3 + var4 * var4);
   }

   public double getDistanceSq(double x, double y, double z) {
      double var7 = this.posX - x;
      double var9 = this.posY - y;
      double var11 = this.posZ - z;
      return var7 * var7 + var9 * var9 + var11 * var11;
   }

   public double getDistance(double x, double y, double z) {
      double var7 = this.posX - x;
      double var9 = this.posY - y;
      double var11 = this.posZ - z;
      return (double)MathHelper.sqrt_double(var7 * var7 + var9 * var9 + var11 * var11);
   }

   public double getDistanceSqToEntity(Entity entityIn) {
      double var2 = this.posX - entityIn.posX;
      double var4 = this.posY - entityIn.posY;
      double var6 = this.posZ - entityIn.posZ;
      return var2 * var2 + var4 * var4 + var6 * var6;
   }

   public void onCollideWithPlayer(EntityPlayer entityIn) {
   }

   public void applyEntityCollision(Entity entityIn) {
      if (entityIn.riddenByEntity != this && entityIn.ridingEntity != this) {
         double var2 = entityIn.posX - this.posX;
         double var4 = entityIn.posZ - this.posZ;
         double var6 = MathHelper.abs_max(var2, var4);
         if (var6 >= 1.2328767F * 0.008111111284350915) {
            var6 = (double)MathHelper.sqrt_double(var6);
            var2 /= var6;
            var4 /= var6;
            double var8 = 1.0 / var6;
            if (var8 > 1.0) {
               var8 = 1.0;
            }

            var2 *= var8;
            var4 *= var8;
            var2 *= 1.2878788F * 0.03882353107925109;
            var4 *= 0.23255815F * 0.2149999971166254;
            var2 *= (double)(1.0F - this.entityCollisionReduction);
            var4 *= (double)(1.0F - this.entityCollisionReduction);
            this.addVelocity(-var2, 0.0, -var4);
            entityIn.addVelocity(var2, 0.0, var4);
         }
      }
   }

   public void addVelocity(double x, double y, double z) {
      this.motionX += x;
      this.motionY += y;
      this.motionZ += z;
      this.isAirBorne = true;
   }

   public void setBeenAttacked() {
      this.velocityChanged = true;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setBeenAttacked();
         return false;
      }
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean canBePushed() {
      return false;
   }

   public void addToPlayerScore(Entity entityIn, int amount) {
   }

   public boolean isInRangeToRender3d(double x, double y, double z) {
      double var7 = this.posX - x;
      double var9 = this.posY - y;
      double var11 = this.posZ - z;
      double var13 = var7 * var7 + var9 * var9 + var11 * var11;
      return this.isInRangeToRenderDist(var13);
   }

   public boolean isInRangeToRenderDist(double distance) {
      double var3 = this.boundingBox.getAverageEdgeLength();
      var3 *= (double)64 * this.renderDistanceWeight;
      return distance < var3 * var3;
   }

   public boolean writeMountToNBT(NBTTagCompound tagCompund) {
      String var2 = this.getEntityString();
      if (!this.isDead && var2 != null) {
         tagCompund.setString("id", var2);
         this.writeToNBT(tagCompund);
         return true;
      } else {
         return false;
      }
   }

   public boolean writeToNBTOptional(NBTTagCompound tagCompund) {
      String var2 = this.getEntityString();
      if (!this.isDead && var2 != null && this.riddenByEntity == null) {
         tagCompund.setString("id", var2);
         this.writeToNBT(tagCompund);
         return true;
      } else {
         return false;
      }
   }

   public void writeToNBT(NBTTagCompound tagCompund) {
      try {
         tagCompund.setTag("Pos", this.newDoubleNBTList(this.posX, this.posY + (double)this.yOffset2, this.posZ));
         tagCompund.setTag("Motion", this.newDoubleNBTList(this.motionX, this.motionY, this.motionZ));
         tagCompund.setTag("Rotation", this.newFloatNBTList(this.rotationYaw, this.rotationPitch));
         tagCompund.setFloat("FallDistance", this.fallDistance);
         tagCompund.setShort("Fire", (short)this.fire);
         tagCompund.setShort("Air", (short)this.getAir());
         tagCompund.setBoolean("OnGround", this.onGround);
         tagCompund.setInteger("Dimension", this.dimension);
         tagCompund.setBoolean("Invulnerable", this.invulnerable);
         tagCompund.setInteger("PortalCooldown", this.timeUntilPortal);
         tagCompund.setLong("UUIDMost", this.getUniqueID().getMostSignificantBits());
         tagCompund.setLong("UUIDLeast", this.getUniqueID().getLeastSignificantBits());
         this.writeEntityToNBT(tagCompund);
         if (this.ridingEntity != null) {
            NBTTagCompound var2 = new NBTTagCompound();
            if (this.ridingEntity.writeMountToNBT(var2)) {
               tagCompund.setTag("Riding", var2);
            }
         }
      } catch (Throwable var5) {
         CrashReport var3 = CrashReport.makeCrashReport(var5, "Saving entity NBT");
         CrashReportCategory var4 = var3.makeCategory("Entity being saved");
         this.addEntityCrashInfo(var4);
         throw new ReportedException(var3);
      }
   }

   public void readFromNBT(NBTTagCompound tagCompund) {
      try {
         NBTTagList var2 = tagCompund.getTagList("Pos", 6);
         NBTTagList var6 = tagCompund.getTagList("Motion", 6);
         NBTTagList var7 = tagCompund.getTagList("Rotation", 5);
         this.motionX = var6.getDoubleAt(0);
         this.motionY = var6.getDoubleAt(1);
         this.motionZ = var6.getDoubleAt(2);
         if (Math.abs(this.motionX) > (double)10) {
            this.motionX = 0.0;
         }

         if (Math.abs(this.motionY) > (double)10) {
            this.motionY = 0.0;
         }

         if (Math.abs(this.motionZ) > (double)10) {
            this.motionZ = 0.0;
         }

         this.prevPosX = this.lastTickPosX = this.posX = var2.getDoubleAt(0);
         this.prevPosY = this.lastTickPosY = this.posY = var2.getDoubleAt(1);
         this.prevPosZ = this.lastTickPosZ = this.posZ = var2.getDoubleAt(2);
         this.prevRotationYaw = this.rotationYaw = var7.getFloatAt(0);
         this.prevRotationPitch = this.rotationPitch = var7.getFloatAt(1);
         this.fallDistance = tagCompund.getFloat("FallDistance");
         this.fire = tagCompund.getShort("Fire");
         this.setAir(tagCompund.getShort("Air"));
         this.onGround = tagCompund.getBoolean("OnGround");
         this.dimension = tagCompund.getInteger("Dimension");
         this.invulnerable = tagCompund.getBoolean("Invulnerable");
         this.timeUntilPortal = tagCompund.getInteger("PortalCooldown");
         if (tagCompund.hasKey("UUIDMost", 4) && tagCompund.hasKey("UUIDLeast", 4)) {
            this.entityUniqueID = new UUID(tagCompund.getLong("UUIDMost"), tagCompund.getLong("UUIDLeast"));
         }

         this.setPosition(this.posX, this.posY, this.posZ);
         this.setRotation(this.rotationYaw, this.rotationPitch);
         this.readEntityFromNBT(tagCompund);
         if (this.shouldSetPosAfterLoading()) {
            this.setPosition(this.posX, this.posY, this.posZ);
         }
      } catch (Throwable var5) {
         CrashReport var3 = CrashReport.makeCrashReport(var5, "Loading entity NBT");
         CrashReportCategory var4 = var3.makeCategory("Entity being loaded");
         this.addEntityCrashInfo(var4);
         throw new ReportedException(var3);
      }
   }

   public boolean shouldSetPosAfterLoading() {
      return true;
   }

   public final String getEntityString() {
      return EntityList.getEntityString(this);
   }

   public abstract void readEntityFromNBT(NBTTagCompound tagCompund);

   public abstract void writeEntityToNBT(NBTTagCompound tagCompound);

   public void method_469() {
   }

   public NBTTagList newDoubleNBTList(double... numbers) {
      NBTTagList var2 = new NBTTagList();

      for (double var6 : numbers) {
         var2.appendTag(new NBTTagDouble(var6));
      }

      return var2;
   }

   public NBTTagList newFloatNBTList(float... numbers) {
      NBTTagList var2 = new NBTTagList();

      for (float var6 : numbers) {
         var2.appendTag(new NBTTagFloat(var6));
      }

      return var2;
   }

   public float getShadowSize() {
      return this.height / 2.0F;
   }

   public EntityItem dropItem(Item itemIn, int size) {
      return this.dropItemWithOffset(itemIn, size, 0.0F);
   }

   public EntityItem dropItemWithOffset(Item itemIn, int size, float par3) {
      return this.entityDropItem(new ItemStack(itemIn, size, 0), par3);
   }

   public EntityItem entityDropItem(ItemStack itemStackIn, float offsetY) {
      if (itemStackIn.stackSize != 0 && itemStackIn.getItem() != null) {
         EntityItem var3 = new EntityItem(this.worldObj, this.posX, this.posY + (double)offsetY, this.posZ, itemStackIn);
         var3.delayBeforeCanPickup = 10;
         this.worldObj.spawnEntityInWorld(var3);
         return var3;
      } else {
         return null;
      }
   }

   public boolean isEntityAlive() {
      return !this.isDead;
   }

   public boolean isEntityInsideOpaqueBlock() {
      for (int var1 = 0; var1 < 8; var1++) {
         float var2 = ((float)((var1 >> 0) % 2) - 0.5425532F * 0.92156863F) * this.width * 1.1578947F * 0.6909091F;
         float var3 = ((float)((var1 >> 1) % 2) - 12.5F * 0.04F) * 0.111627914F * 0.8958333F;
         float var4 = ((float)((var1 >> 2) % 2) - 0.33333334F * 1.5F) * this.width * 0.0969697F * 8.25F;
         int var5 = MathHelper.floor_double(this.posX + (double)var2);
         int var6 = MathHelper.floor_double(this.posY + (double)this.getEyeHeight() + (double)var3);
         int var7 = MathHelper.floor_double(this.posZ + (double)var4);
         if (this.worldObj.a_(var5, var6, var7).isNormalCube()) {
            return true;
         }
      }

      return false;
   }

   public boolean b_(EntityPlayer var1) {
      return false;
   }

   public AxisAlignedBB getCollisionBox(Entity entityIn) {
      return null;
   }

   public void updateRidden() {
      if (this.ridingEntity.isDead) {
         this.ridingEntity = null;
      } else {
         this.motionX = 0.0;
         this.motionY = 0.0;
         this.motionZ = 0.0;
         this.x_();
         if (this.ridingEntity != null) {
            this.ridingEntity.updateRiderPosition();
            this.entityRiderYawDelta = this.entityRiderYawDelta + (double)(this.ridingEntity.rotationYaw - this.ridingEntity.prevRotationYaw);
            this.entityRiderPitchDelta = this.entityRiderPitchDelta + (double)(this.ridingEntity.rotationPitch - this.ridingEntity.prevRotationPitch);

            while (this.entityRiderYawDelta >= (double)180) {
               this.entityRiderYawDelta -= (double)360;
            }

            while (this.entityRiderYawDelta < (double)-180) {
               this.entityRiderYawDelta += (double)360;
            }

            while (this.entityRiderPitchDelta >= (double)180) {
               this.entityRiderPitchDelta -= (double)360;
            }

            while (this.entityRiderPitchDelta < (double)-180) {
               this.entityRiderPitchDelta += (double)360;
            }

            double var1 = this.entityRiderYawDelta * 0.6181818208615643 * 0.8088235F;
            double var3 = this.entityRiderPitchDelta * 0.9285714F * 0.5384615532745275;
            float var5 = (float)10;
            if (var1 > (double)var5) {
               var1 = (double)var5;
            }

            if (var1 < (double)(-var5)) {
               var1 = (double)(-var5);
            }

            if (var3 > (double)var5) {
               var3 = (double)var5;
            }

            if (var3 < (double)(-var5)) {
               var3 = (double)(-var5);
            }

            this.entityRiderYawDelta -= var1;
            this.entityRiderPitchDelta -= var3;
         }
      }
   }

   public void updateRiderPosition() {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.setPosition(this.posX, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ);
      }
   }

   public double getYOffset() {
      return (double)this.yOffset;
   }

   public double getMountedYOffset() {
      return (double)this.height * 1.0561798F * 0.7101063919841786;
   }

   public void mountEntity(Entity entityIn) {
      this.entityRiderPitchDelta = 0.0;
      this.entityRiderYawDelta = 0.0;
      if (entityIn == null) {
         if (this.ridingEntity != null) {
            this.setLocationAndAngles(
               this.ridingEntity.posX,
               this.ridingEntity.boundingBox.minY + (double)this.ridingEntity.height,
               this.ridingEntity.posZ,
               this.rotationYaw,
               this.rotationPitch
            );
            this.ridingEntity.riddenByEntity = null;
         }

         this.ridingEntity = null;
      } else {
         if (this.ridingEntity != null) {
            this.ridingEntity.riddenByEntity = null;
         }

         if (entityIn != null) {
            for (Entity var2 = entityIn.ridingEntity; var2 != null; var2 = var2.ridingEntity) {
               if (var2 == this) {
                  return;
               }
            }
         }

         this.ridingEntity = entityIn;
         entityIn.riddenByEntity = this;
      }
   }

   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      this.setPosition(x, y, z);
      this.setRotation(yaw, pitch);
      List var10 = this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox.contract(14.0 * 0.002232142857142857, 0.0, 6.8F * 0.004595588106391343));
      if (!var10.isEmpty()) {
         double var11 = 0.0;

         for (int var13 = 0; var13 < var10.size(); var13++) {
            AxisAlignedBB var14 = (AxisAlignedBB)var10.get(var13);
            if (var14.maxY > var11) {
               var11 = var14.maxY;
            }
         }

         y += var11 - this.boundingBox.minY;
         this.setPosition(x, y, z);
      }
   }

   public float getCollisionBorderSize() {
      return 0.10684932F * 0.9358974F;
   }

   public Vec3 getLookVec() {
      return null;
   }

   public void setInPortal() {
      if (this.timeUntilPortal > 0) {
         this.timeUntilPortal = this.getPortalCooldown();
      } else {
         double var1 = this.prevPosX - this.posX;
         double var3 = this.prevPosZ - this.posZ;
         if (!this.worldObj.isRemote && !this.inPortal) {
            this.teleportDirection = Direction.getMovementDirection(var1, var3);
         }

         this.inPortal = true;
      }
   }

   public int getPortalCooldown() {
      return 300;
   }

   public void setVelocity(double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
   }

   public void handleHealthUpdate(byte par1) {
   }

   public void performHurtAnimation() {
   }

   public ItemStack[] getInventory() {
      return null;
   }

   public void setCurrentItemOrArmor(int slotIn, ItemStack itemStackIn) {
   }

   public boolean isBurning() {
      boolean var1 = this.worldObj != null && this.worldObj.isRemote;
      return !this.isImmuneToFire && (this.fire > 0 || var1 && this.getFlag(0));
   }

   public boolean isRiding() {
      return this.ridingEntity != null;
   }

   public boolean isSneaking() {
      return this.getFlag(1);
   }

   public void setSneaking(boolean sneaking) {
      this.setFlag(1, sneaking);
   }

   public boolean isSprinting() {
      return this.getFlag(3);
   }

   public void setSprinting(boolean sprinting) {
      this.setFlag(3, sprinting);
   }

   public boolean isInvisible() {
      return this.getFlag(5);
   }

   public boolean isInvisibleToPlayer(EntityPlayer player) {
      return this.isInvisible();
   }

   public void setInvisible(boolean invisible) {
      this.setFlag(5, invisible);
   }

   public boolean isEating() {
      return this.getFlag(4);
   }

   public void setEating(boolean eating) {
      this.setFlag(4, eating);
   }

   public boolean getFlag(int flag) {
      return (this.dataWatcher.getWatchableObjectByte(0) & 1 << flag) != 0;
   }

   public void setFlag(int flag, boolean set) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(0);
      if (set) {
         this.dataWatcher.updateObject(0, (byte)(var3 | 1 << flag));
      } else {
         this.dataWatcher.updateObject(0, (byte)(var3 & ~(1 << flag)));
      }
   }

   public int getAir() {
      return this.dataWatcher.getWatchableObjectShort(1);
   }

   public void setAir(int air) {
      this.dataWatcher.updateObject(1, (short)air);
   }

   public void onStruckByLightning(EntityLightningBolt lightningBolt) {
      this.dealFireDamage(5);
      this.fire++;
      if (this.fire == 0) {
         this.setFire(8);
      }
   }

   public void onKillEntity(EntityLivingBase entityLivingIn) {
   }

   public boolean pushOutOfBlocks(double x, double y, double z) {
      int var7 = MathHelper.floor_double(x);
      int var8 = MathHelper.floor_double(y);
      int var9 = MathHelper.floor_double(z);
      double var10 = x - (double)var7;
      double var12 = y - (double)var8;
      double var14 = z - (double)var9;
      List var16 = this.worldObj.func_147461_a(this.boundingBox);
      if (var16.isEmpty() && !this.worldObj.isBlockFullCube(var7, var8, var9)) {
         return false;
      } else {
         boolean var17 = !this.worldObj.isBlockFullCube(var7 - 1, var8, var9);
         boolean var18 = !this.worldObj.isBlockFullCube(var7 + 1, var8, var9);
         boolean var19 = !this.worldObj.isBlockFullCube(var7, var8 - 1, var9);
         boolean var20 = !this.worldObj.isBlockFullCube(var7, var8 + 1, var9);
         boolean var21 = !this.worldObj.isBlockFullCube(var7, var8, var9 - 1);
         boolean var22 = !this.worldObj.isBlockFullCube(var7, var8, var9 + 1);
         byte var23 = 3;
         double var24 = (double)9999;
         if (var17 && var10 < var24) {
            var24 = var10;
            var23 = 0;
         }

         if (var18 && 1.0 - var10 < var24) {
            var24 = 1.0 - var10;
            var23 = 1;
         }

         if (var20 && 1.0 - var12 < var24) {
            var24 = 1.0 - var12;
            var23 = 3;
         }

         if (var21 && var14 < var24) {
            var24 = var14;
            var23 = 4;
         }

         if (var22 && 1.0 - var14 < var24) {
            var24 = 1.0 - var14;
            var23 = 5;
         }

         float var26 = this.rand.nextFloat() * 0.021276597F * 9.4F + 0.006329114F * 15.8F;
         if (var23 == 0) {
            this.motionX = (double)(-var26);
         }

         if (var23 == 1) {
            this.motionX = (double)var26;
         }

         if (var23 == 2) {
            this.motionY = (double)(-var26);
         }

         if (var23 == 3) {
            this.motionY = (double)var26;
         }

         if (var23 == 4) {
            this.motionZ = (double)(-var26);
         }

         if (var23 == 5) {
            this.motionZ = (double)var26;
         }

         return true;
      }
   }

   public void setInWeb() {
      this.isInWeb = true;
      this.fallDistance = 0.0F;
   }

   public String getCommandSenderName() {
      String var1 = EntityList.getEntityString(this);
      if (var1 == null) {
         var1 = "generic";
      }

      return StatCollector.translateToLocal("entity." + var1 + ".name");
   }

   public Entity[] getParts() {
      return null;
   }

   public boolean isEntityEqual(Entity entityIn) {
      return this == entityIn;
   }

   public float getRotationYawHead() {
      return 0.0F;
   }

   public void setRotationYawHead(float rotation) {
   }

   public boolean r_() {
      return true;
   }

   public boolean hitByEntity(Entity entityIn) {
      return false;
   }

   @Override
   public String toString() {
      return String.format(
         "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
         this.getClass().getSimpleName(),
         this.getCommandSenderName(),
         this.entityId,
         this.worldObj == null ? "~NULL~" : this.worldObj.getWorldInfo().getWorldName(),
         this.posX,
         this.posY,
         this.posZ
      );
   }

   public boolean isEntityInvulnerable() {
      return this.invulnerable;
   }

   public void copyLocationAndAnglesFrom(Entity entityIn) {
      this.setLocationAndAngles(entityIn.posX, entityIn.posY, entityIn.posZ, entityIn.rotationYaw, entityIn.rotationPitch);
   }

   public void copyDataFrom(Entity entityIn, boolean unused) {
      NBTTagCompound var3 = new NBTTagCompound();
      entityIn.writeToNBT(var3);
      this.readFromNBT(var3);
      this.timeUntilPortal = entityIn.timeUntilPortal;
      this.teleportDirection = entityIn.teleportDirection;
   }

   public void travelToDimension(int dimensionId) {
      if (!this.worldObj.isRemote && !this.isDead) {
         this.worldObj.theProfiler.startSection("changeDimension");
         MinecraftServer var2 = MinecraftServer.getServer();
         int var3 = this.dimension;
         WorldServer var4 = var2.worldServerForDimension(var3);
         WorldServer var5 = var2.worldServerForDimension(dimensionId);
         this.dimension = dimensionId;
         if (var3 == 1 && dimensionId == 1) {
            var5 = var2.worldServerForDimension(0);
            this.dimension = 0;
         }

         this.worldObj.removeEntity(this);
         this.isDead = false;
         this.worldObj.theProfiler.startSection("reposition");
         var2.getConfigurationManager().transferEntityToWorld(this, var3, var4, var5);
         this.worldObj.theProfiler.endStartSection("reloading");
         Entity var6 = EntityList.createEntityByName(EntityList.getEntityString(this), var5);
         if (var6 != null) {
            var6.copyDataFrom(this, true);
            if (var3 == 1 && dimensionId == 1) {
               ChunkCoordinates var7 = var5.getSpawnPoint();
               var7.posY = this.worldObj.getTopSolidOrLiquidBlock(var7.posX, var7.posZ);
               var6.setLocationAndAngles((double)var7.posX, (double)var7.posY, (double)var7.posZ, var6.rotationYaw, var6.rotationPitch);
            }

            var5.spawnEntityInWorld(var6);
         }

         this.isDead = true;
         this.worldObj.theProfiler.endSection();
         var4.resetUpdateEntityTick();
         var5.resetUpdateEntityTick();
         this.worldObj.theProfiler.endSection();
      }
   }

   public float getExplosionResistance(Explosion explosionIn, World worldIn, int x, int y, int z, Block blockIn) {
      return blockIn.getExplosionResistance(this);
   }

   public boolean func_145774_a(Explosion explosionIn, World worldIn, int x, int y, int z, Block blockIn, float unused) {
      return true;
   }

   public int getMaxFallHeight() {
      return 3;
   }

   public int getTeleportDirection() {
      return this.teleportDirection;
   }

   public boolean method_471() {
      return false;
   }

   public void addEntityCrashInfo(CrashReportCategory category) {
      category.addCrashSectionCallable("Entity Type", new Callable() {
         public String call() {
            return EntityList.getEntityString(Entity.this) + " (" + Entity.this.getClass().getCanonicalName() + ")";
         }
      });
      category.addCrashSection("Entity ID", this.entityId);
      category.addCrashSectionCallable("Entity Name", new Callable() {
         public String call() {
            return Entity.this.getCommandSenderName();
         }
      });
      category.addCrashSection("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.posX, this.posY, this.posZ));
      category.addCrashSection("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.motionX, this.motionY, this.motionZ));
   }

   public boolean canRenderOnFire() {
      return this.isBurning();
   }

   public UUID getUniqueID() {
      return this.entityUniqueID;
   }

   public boolean method_470() {
      return true;
   }

   public IChatComponent getFormattedCommandSenderName() {
      return new ChatComponentText(this.getCommandSenderName());
   }

   public void func_145781_i(int par1) {
   }

   public static enum EnumEntitySize {
      SIZE_1("SIZE_1", 0),
      SIZE_2("SIZE_2", 1),
      SIZE_3("SIZE_3", 2),
      SIZE_4("SIZE_4", 3),
      SIZE_5("SIZE_5", 4),
      SIZE_6("SIZE_6", 5);

      private static final Entity.EnumEntitySize[] $VALUES = new Entity.EnumEntitySize[]{SIZE_1, SIZE_2, SIZE_3, SIZE_4, SIZE_5, SIZE_6};
      private static final Entity.EnumEntitySize[] $VALUES_2 = new Entity.EnumEntitySize[]{SIZE_1, SIZE_2, SIZE_3, SIZE_4, SIZE_5, SIZE_6};

      private EnumEntitySize(String par3, int par4) {
      }

      public int multiplyBy32AndRound(double par1) {
         double var3 = par1 - ((double)MathHelper.floor_double(par1) + 1.4999999552965178 * 0.33333334F);
         switch (Entity.SwitchEnumEntitySize.$SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[this.ordinal()]) {
            case 1:
               if (var3 < 0.0) {
                  if (var3 < 0.13333334F * -2.3437498777639183) {
                     return MathHelper.ceiling_double_int(par1 * (double)32);
                  }
               } else if (var3 < 5.1538463F * 0.06063432706361044) {
                  return MathHelper.ceiling_double_int(par1 * (double)32);
               }

               return MathHelper.floor_double(par1 * (double)32);
            case 2:
               if (var3 < 0.0) {
                  if (var3 < -0.2 * 1.5625) {
                     return MathHelper.floor_double(par1 * (double)32);
                  }
               } else if (var3 < 0.3548728892431457 * 0.880597F) {
                  return MathHelper.floor_double(par1 * (double)32);
               }

               return MathHelper.ceiling_double_int(par1 * (double)32);
            case 3:
               if (var3 > 0.0) {
                  return MathHelper.floor_double(par1 * (double)32);
               }

               return MathHelper.ceiling_double_int(par1 * (double)32);
            case 4:
               if (var3 < 0.0) {
                  if (var3 < -0.9843749816645871 * 0.1904762F) {
                     return MathHelper.ceiling_double_int(par1 * (double)32);
                  }
               } else if (var3 < 0.6938776F * 0.2702205778135049) {
                  return MathHelper.ceiling_double_int(par1 * (double)32);
               }

               return MathHelper.floor_double(par1 * (double)32);
            case 5:
               if (var3 < 0.0) {
                  if (var3 < 0.11940298F * -1.570312536561688) {
                     return MathHelper.floor_double(par1 * (double)32);
                  }
               } else if (var3 < 0.3082627236984377 * 0.6082474F) {
                  return MathHelper.floor_double(par1 * (double)32);
               }

               return MathHelper.ceiling_double_int(par1 * (double)32);
            case 6:
            default:
               return var3 > 0.0 ? MathHelper.ceiling_double_int(par1 * (double)32) : MathHelper.floor_double(par1 * (double)32);
         }
      }
   }

   public static final class SwitchEnumEntitySize {
      public static final int[] $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize = new int[Entity.EnumEntitySize.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[Entity.EnumEntitySize.SIZE_1.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[Entity.EnumEntitySize.SIZE_2.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[Entity.EnumEntitySize.SIZE_3.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[Entity.EnumEntitySize.SIZE_4.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[Entity.EnumEntitySize.SIZE_5.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$entity$Entity$EnumEntitySize[Entity.EnumEntitySize.SIZE_6.ordinal()] = 6;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
