package net.minecraft.tileentity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;

public class TileEntityPiston extends TileEntity {
   private Block storedBlock;
   private int storedMetadata;
   private int storedOrientation;
   private boolean extending;
   private boolean shouldHeadBeRendered;
   private float progress;
   private float lastProgress;
   private List pushedObjects = new ArrayList();

   public TileEntityPiston() {
   }

   public TileEntityPiston(Block par1, int par2, int par3, boolean par4, boolean par5) {
      this.storedBlock = par1;
      this.storedMetadata = par2;
      this.storedOrientation = par3;
      this.extending = par4;
      this.shouldHeadBeRendered = par5;
   }

   public Block getStoredBlockID() {
      return this.storedBlock;
   }

   @Override
   public int getBlockMetadata() {
      return this.storedMetadata;
   }

   public boolean isExtending() {
      return this.extending;
   }

   public int getPistonOrientation() {
      return this.storedOrientation;
   }

   public boolean shouldPistonHeadBeRendered() {
      return this.shouldHeadBeRendered;
   }

   public float func_145860_a(float par1) {
      if (par1 > 1.0F) {
         par1 = 1.0F;
      }

      return this.lastProgress + (this.progress - this.lastProgress) * par1;
   }

   public float func_145865_b(float par1) {
      return this.extending
         ? (this.func_145860_a(par1) - 1.0F) * (float)Facing.offsetsXForSide[this.storedOrientation]
         : (1.0F - this.func_145860_a(par1)) * (float)Facing.offsetsXForSide[this.storedOrientation];
   }

   public float func_145862_c(float par1) {
      return this.extending
         ? (this.func_145860_a(par1) - 1.0F) * (float)Facing.offsetsYForSide[this.storedOrientation]
         : (1.0F - this.func_145860_a(par1)) * (float)Facing.offsetsYForSide[this.storedOrientation];
   }

   public float func_145859_d(float par1) {
      return this.extending
         ? (this.func_145860_a(par1) - 1.0F) * (float)Facing.offsetsZForSide[this.storedOrientation]
         : (1.0F - this.func_145860_a(par1)) * (float)Facing.offsetsZForSide[this.storedOrientation];
   }

   private void func_145863_a(float par1, float par2) {
      if (this.extending) {
         par1 = 1.0F - par1;
      } else {
         par1--;
      }

      AxisAlignedBB var3 = Blocks.piston_extension
         .func_149964_a(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.storedBlock, par1, this.storedOrientation);
      if (var3 != null) {
         List var4 = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)null, var3);
         if (!var4.isEmpty()) {
            this.pushedObjects.addAll(var4);

            for (Entity var6 : (Iterable<Entity>)(Iterable)this.pushedObjects) {
               var6.moveEntity(
                  (double)(par2 * (float)Facing.offsetsXForSide[this.storedOrientation]),
                  (double)(par2 * (float)Facing.offsetsYForSide[this.storedOrientation]),
                  (double)(par2 * (float)Facing.offsetsZForSide[this.storedOrientation])
               );
            }

            this.pushedObjects.clear();
         }
      }
   }

   public void clearPistonTileEntity() {
      if (this.lastProgress < 1.0F && this.worldObj != null) {
         this.lastProgress = this.progress = 1.0F;
         this.worldObj.removeTileEntity(this.xCoord, this.yCoord, this.zCoord);
         this.invalidate();
         if (this.worldObj.a_(this.xCoord, this.yCoord, this.zCoord) == Blocks.piston_extension) {
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.storedBlock, this.storedMetadata, 3);
            this.worldObj.notifyBlockOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.storedBlock);
         }
      }
   }

   @Override
   public void updateEntity() {
      this.lastProgress = this.progress;
      if (this.lastProgress >= 1.0F) {
         this.func_145863_a(1.0F, 0.49038458F * 0.50980395F);
         this.worldObj.removeTileEntity(this.xCoord, this.yCoord, this.zCoord);
         this.invalidate();
         if (this.worldObj.a_(this.xCoord, this.yCoord, this.zCoord) == Blocks.piston_extension) {
            this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, this.storedBlock, this.storedMetadata, 3);
            this.worldObj.notifyBlockOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.storedBlock);
         }
      } else {
         this.progress += 0.38636363F * 1.2941177F;
         if (this.progress >= 1.0F) {
            this.progress = 1.0F;
         }

         if (this.extending) {
            this.func_145863_a(this.progress, this.progress - this.lastProgress + 1.1777778F * 0.053066038F);
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.storedBlock = Block.getBlockById(compound.getInteger("blockId"));
      this.storedMetadata = compound.getInteger("blockData");
      this.storedOrientation = compound.getInteger("facing");
      this.lastProgress = this.progress = compound.getFloat("progress");
      this.extending = compound.getBoolean("extending");
   }

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      compound.setInteger("blockId", Block.getIdFromBlock(this.storedBlock));
      compound.setInteger("blockData", this.storedMetadata);
      compound.setInteger("facing", this.storedOrientation);
      compound.setFloat("progress", this.lastProgress);
      compound.setBoolean("extending", this.extending);
   }
}
