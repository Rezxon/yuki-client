package net.minecraft.entity.item;

import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFallingBlock extends Entity {
   private Block blockObj;
   public int metadata;
   public int fallTime;
   public boolean shouldDropItem = true;
   private boolean field_145808_f;
   private boolean hurtEntities;
   private int fallHurtMax = 40;
   private float fallHurtAmount = 2.0F;
   public NBTTagCompound tileEntityData;

   public EntityFallingBlock(World par1) {
      super(par1);
   }

   public EntityFallingBlock(World par1, double par2, double par3, double par4, Block par5) {
      this(par1, par2, par3, par4, par5, 0);
   }

   public EntityFallingBlock(World par1, double par2, double par3, double par4, Block par5, int par6) {
      super(par1);
      this.blockObj = par5;
      this.metadata = par6;
      this.preventEntitySpawning = true;
      this.setSize(4.125F * 0.23757577F, 0.8888372F * 1.1025641F);
      this.yOffset = this.height / 2.0F;
      this.setPosition(par2, par3, par4);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = par2;
      this.prevPosY = par3;
      this.prevPosZ = par4;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void entityInit() {
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public void x_() {
      if (this.blockObj.getMaterial() == Material.air) {
         this.setDead();
      } else {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.fallTime++;
         this.motionY -= 0.029176469854252565 * 1.3709677F;
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= 0.5522388F * 1.7745945776754095;
         this.motionY *= 0.8292683F * 1.1817647516717145;
         this.motionZ *= 0.367499996200204 * 2.6666667F;
         if (!this.worldObj.isRemote) {
            int var1 = MathHelper.floor_double(this.posX);
            int var2 = MathHelper.floor_double(this.posY);
            int var3 = MathHelper.floor_double(this.posZ);
            if (this.fallTime == 1) {
               if (this.worldObj.a_(var1, var2, var3) != this.blockObj) {
                  this.setDead();
                  return;
               }

               this.worldObj.setBlockToAir(var1, var2, var3);
            }

            if (this.onGround) {
               this.motionX *= 0.2100000014305115 * 3.3333333F;
               this.motionZ *= 1.0169492F * 0.6883333051999416;
               this.motionY *= -0.28947368057811035 * 1.7272727F;
               if (this.worldObj.a_(var1, var2, var3) != Blocks.piston_extension) {
                  this.setDead();
                  if (!this.field_145808_f
                     && this.worldObj.canPlaceEntityOnSide(this.blockObj, var1, var2, var3, true, 1, (Entity)null, (ItemStack)null)
                     && !BlockFalling.canFallBelow(this.worldObj, var1, var2 - 1, var3)
                     && this.worldObj.setBlock(var1, var2, var3, this.blockObj, this.metadata, 3)) {
                     if (this.blockObj instanceof BlockFalling) {
                        ((BlockFalling)this.blockObj).playSoundWhenFallen(this.worldObj, var1, var2, var3, this.metadata);
                     }

                     if (this.tileEntityData != null && this.blockObj instanceof ITileEntityProvider) {
                        TileEntity var4 = this.worldObj.getTileEntity(var1, var2, var3);
                        if (var4 != null) {
                           NBTTagCompound var5 = new NBTTagCompound();
                           var4.writeToNBT(var5);

                           for (String var7 : (Iterable<String>)(Iterable)this.tileEntityData.getKeySet()) {
                              NBTBase var8 = this.tileEntityData.getTag(var7);
                              if (!var7.equals("x") && !var7.equals("y") && !var7.equals("z")) {
                                 var5.setTag(var7, var8.copy());
                              }
                           }

                           var4.readFromNBT(var5);
                           var4.markDirty();
                        }
                     }
                  } else if (this.shouldDropItem && !this.field_145808_f) {
                     this.entityDropItem(new ItemStack(this.blockObj, 1, this.blockObj.damageDropped(this.metadata)), 0.0F);
                  }
               }
            } else if (this.fallTime > 100 && !this.worldObj.isRemote && (var2 < 1 || var2 > 256) || this.fallTime > 600) {
               if (this.shouldDropItem) {
                  this.entityDropItem(new ItemStack(this.blockObj, 1, this.blockObj.damageDropped(this.metadata)), 0.0F);
               }

               this.setDead();
            }
         }
      }
   }

   @Override
   public void fall(float distance) {
      if (this.hurtEntities) {
         int var2 = MathHelper.ceiling_float_int(distance - 1.0F);
         if (var2 > 0) {
            ArrayList var3 = new ArrayList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox));
            boolean var4 = this.blockObj == Blocks.anvil;
            DamageSource var5 = var4 ? DamageSource.anvil : DamageSource.fallingBlock;

            for (Entity var7 : (Iterable<Entity>)(Iterable)var3) {
               var7.attackEntityFrom(var5, (float)Math.min(MathHelper.floor_float((float)var2 * this.fallHurtAmount), this.fallHurtMax));
            }

            if (var4 && (double)this.rand.nextFloat() < 30.5 * 0.001639344286723215 + (double)var2 * 0.045454544469344736 * 1.1F) {
               int var9 = this.metadata >> 2;
               int var8 = this.metadata & 3;
               if (++var9 > 2) {
                  this.field_145808_f = true;
               } else {
                  this.metadata = var8 | var9 << 2;
               }
            }
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setByte("Tile", (byte)Block.getIdFromBlock(this.blockObj));
      tagCompound.setInteger("TileID", Block.getIdFromBlock(this.blockObj));
      tagCompound.setByte("Data", (byte)this.metadata);
      tagCompound.setByte("Time", (byte)this.fallTime);
      tagCompound.setBoolean("DropItem", this.shouldDropItem);
      tagCompound.setBoolean("HurtEntities", this.hurtEntities);
      tagCompound.setFloat("FallHurtAmount", this.fallHurtAmount);
      tagCompound.setInteger("FallHurtMax", this.fallHurtMax);
      if (this.tileEntityData != null) {
         tagCompound.setTag("TileEntityData", this.tileEntityData);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      if (tagCompund.hasKey("TileID", 99)) {
         this.blockObj = Block.getBlockById(tagCompund.getInteger("TileID"));
      } else {
         this.blockObj = Block.getBlockById(tagCompund.getByte("Tile") & 255);
      }

      this.metadata = tagCompund.getByte("Data") & 255;
      this.fallTime = tagCompund.getByte("Time") & 255;
      if (tagCompund.hasKey("HurtEntities", 99)) {
         this.hurtEntities = tagCompund.getBoolean("HurtEntities");
         this.fallHurtAmount = tagCompund.getFloat("FallHurtAmount");
         this.fallHurtMax = tagCompund.getInteger("FallHurtMax");
      } else if (this.blockObj == Blocks.anvil) {
         this.hurtEntities = true;
      }

      if (tagCompund.hasKey("DropItem", 99)) {
         this.shouldDropItem = tagCompund.getBoolean("DropItem");
      }

      if (tagCompund.hasKey("TileEntityData", 10)) {
         this.tileEntityData = tagCompund.getCompoundTag("TileEntityData");
      }

      if (this.blockObj.getMaterial() == Material.air) {
         this.blockObj = Blocks.sand;
      }
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   public World getWorldObj() {
      return this.worldObj;
   }

   public void setHurtEntities(boolean var1) {
      this.hurtEntities = var1;
   }

   @Override
   public boolean canRenderOnFire() {
      return false;
   }

   @Override
   public void addEntityCrashInfo(CrashReportCategory category) {
      super.addEntityCrashInfo(category);
      category.addCrashSection("Immitating block ID", Block.getIdFromBlock(this.blockObj));
      category.addCrashSection("Immitating block data", this.metadata);
   }

   public Block getBlock() {
      return this.blockObj;
   }
}
