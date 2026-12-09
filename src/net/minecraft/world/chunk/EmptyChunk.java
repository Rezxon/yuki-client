package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public class EmptyChunk extends Chunk {
   public EmptyChunk(World par1, int par2, int par3) {
      super(par1, par2, par3);
   }

   @Override
   public boolean isAtLocation(int x, int z) {
      return x == this.xPosition && z == this.zPosition;
   }

   @Override
   public int getHeightValue(int x, int z) {
      return 0;
   }

   @Override
   public void generateHeightMap() {
   }

   @Override
   public void generateSkylightMap() {
   }

   @Override
   public Block getBlock(int var1, int var2, int var3) {
      return Blocks.air;
   }

   @Override
   public int getBlockLightOpacity(int var1, int var2, int var3) {
      return 255;
   }

   @Override
   public boolean setBlockIDWithMetadata(int var1, int var2, int var3, Block var4, int var5) {
      return true;
   }

   @Override
   public int getBlockMetadata(int par1, int par2, int par3) {
      return 0;
   }

   @Override
   public boolean setBlockMetadata(int par1, int par2, int par3, int par4) {
      return false;
   }

   @Override
   public int getSavedLightValue(EnumSkyBlock par1, int par2, int par3, int par4) {
      return 0;
   }

   @Override
   public void setLightValue(EnumSkyBlock par1, int par2, int par3, int par4, int par5) {
   }

   @Override
   public int getBlockLightValue(int par1, int par2, int par3, int par4) {
      return 0;
   }

   @Override
   public void addEntity(Entity var1) {
   }

   @Override
   public void removeEntity(Entity var1) {
   }

   @Override
   public void removeEntityAtIndex(Entity par1, int par2) {
   }

   @Override
   public boolean canBlockSeeTheSky(int par1, int par2, int par3) {
      return false;
   }

   @Override
   public TileEntity getBlockTileEntityInChunk(int var1, int var2, int var3) {
      return null;
   }

   @Override
   public void addTileEntity(TileEntity par1) {
   }

   @Override
   public void setBlockTileEntityInChunk(int var1, int var2, int var3, TileEntity var4) {
   }

   @Override
   public void removeTileEntity(int par1, int par2, int par3) {
   }

   @Override
   public void onChunkLoad() {
   }

   @Override
   public void onChunkUnload() {
   }

   @Override
   public void setChunkModified() {
   }

   @Override
   public void getEntitiesWithinAABBForEntity(Entity par1, AxisAlignedBB par2, List par3, IEntitySelector par4) {
   }

   @Override
   public void getEntitiesOfTypeWithinAAAB(Class par1, AxisAlignedBB par2, List par3, IEntitySelector par4) {
   }

   @Override
   public boolean needsSaving(boolean par1) {
      return false;
   }

   @Override
   public Random getRandomWithSeed(long par1) {
      return new Random(
         this.worldObj.getSeed()
               + (long)(this.xPosition * this.xPosition * 4987142)
               + (long)(this.xPosition * 5947611)
               + (long)(this.zPosition * this.zPosition) * 4392871L
               + (long)(this.zPosition * 389711)
            ^ par1
      );
   }

   @Override
   public boolean isEmpty() {
      return true;
   }

   @Override
   public boolean getAreLevelsEmpty(int par1, int par2) {
      return true;
   }
}
