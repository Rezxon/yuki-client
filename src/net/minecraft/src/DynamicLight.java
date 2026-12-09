package net.minecraft.src;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;

public class DynamicLight {
   private Entity entity = null;
   private double offsetY = 0.0;
   private double lastPosX = (double)Integer.MIN_VALUE;
   private double lastPosY = (double)Integer.MIN_VALUE;
   private double lastPosZ = (double)Integer.MIN_VALUE;
   private int lastLightLevel = 0;
   private boolean underwater = false;
   private long timeCheckMs = 0L;
   private Set<BlockPos> setLitChunkPos = new HashSet<>();

   public DynamicLight(Entity entity) {
      this.entity = entity;
      this.offsetY = (double)entity.getEyeHeight();
   }

   public void update(RenderGlobal renderGlobal) {
      if (Config.method_410()) {
         long var2 = System.currentTimeMillis();
         if (var2 < this.timeCheckMs + 500L) {
            return;
         }

         this.timeCheckMs = var2;
      }

      double var31 = this.entity.posX - 0.8958332888368126 * 0.55813956F;
      double var4 = this.entity.posY - 0.48913044F * 1.022222216806294 + this.offsetY;
      double var6 = this.entity.posZ - 2.0769231F * 0.24074073436328922;
      int var8 = DynamicLights.getLightLevel(this.entity);
      double var9 = var31 - this.lastPosX;
      double var11 = var4 - this.lastPosY;
      double var13 = var6 - this.lastPosZ;
      double var15 = 0.10999999672174464 * 0.90909094F;
      if (Math.abs(var9) > var15 || Math.abs(var11) > var15 || Math.abs(var13) > var15 || this.lastLightLevel != var8) {
         this.lastPosX = var31;
         this.lastPosY = var4;
         this.lastPosZ = var6;
         this.lastLightLevel = var8;
         this.underwater = false;
         WorldClient var17 = renderGlobal.theWorld;
         if (var17 != null) {
            Block var18 = var17.a_(MathHelper.floor_double(var31), MathHelper.floor_double(var4), MathHelper.floor_double(var6));
            this.underwater = var18 == Blocks.water;
         }

         HashSet var32 = new HashSet();
         if (var8 > 0) {
            EnumFacing var19 = (MathHelper.floor_double(var31) & 15) >= 8 ? EnumFacing.EAST : EnumFacing.WEST;
            EnumFacing var20 = (MathHelper.floor_double(var4) & 15) >= 8 ? EnumFacing.UP : EnumFacing.DOWN;
            EnumFacing var21 = (MathHelper.floor_double(var6) & 15) >= 8 ? EnumFacing.SOUTH : EnumFacing.NORTH;
            var19 = this.getOpposite(var19);
            BlockPos var22 = new BlockPos(MathHelper.floor_double(var31), MathHelper.floor_double(var4), MathHelper.floor_double(var6));
            BlockPos var23 = new BlockPos(
               MathHelper.bucketInt(var22.getX(), 16) * 16, MathHelper.bucketInt(var22.getY(), 16) * 16, MathHelper.bucketInt(var22.getZ(), 16) * 16
            );
            BlockPos var24 = getRenderChunk(var23, var19);
            BlockPos var25 = getRenderChunk(var23, var21);
            BlockPos var26 = getRenderChunk(var24, var21);
            BlockPos var27 = getRenderChunk(var23, var20);
            BlockPos var28 = getRenderChunk(var27, var19);
            BlockPos var29 = getRenderChunk(var27, var21);
            BlockPos var30 = getRenderChunk(var28, var21);
            this.updateChunkLight(renderGlobal, var23, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var24, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var25, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var26, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var27, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var28, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var29, this.setLitChunkPos, var32);
            this.updateChunkLight(renderGlobal, var30, this.setLitChunkPos, var32);
         }

         this.updateLitChunks(renderGlobal);
         this.setLitChunkPos = var32;
      }
   }

   private EnumFacing getOpposite(EnumFacing facing) {
      switch (DynamicLight.NamelessClass293555990.$SwitchMap$net$minecraft$util$EnumFacing[facing.ordinal()]) {
         case 1:
            return EnumFacing.UP;
         case 2:
            return EnumFacing.DOWN;
         case 3:
            return EnumFacing.SOUTH;
         case 4:
            return EnumFacing.NORTH;
         case 5:
            return EnumFacing.WEST;
         case 6:
            return EnumFacing.EAST;
         default:
            return EnumFacing.DOWN;
      }
   }

   private static BlockPos getRenderChunk(BlockPos pos, EnumFacing facing) {
      return new BlockPos(pos.getX() + facing.getFrontOffsetX() * 16, pos.getY() + facing.getFrontOffsetY() * 16, pos.getZ() + facing.getFrontOffsetZ() * 16);
   }

   private void updateChunkLight(RenderGlobal renderGlobal, BlockPos pos, Set<BlockPos> setPrevPos, Set<BlockPos> setNewPos) {
      if (pos != null) {
         renderGlobal.markBlockForUpdate(pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8);
         if (setPrevPos != null) {
            setPrevPos.remove(pos);
         }

         if (setNewPos != null) {
            setNewPos.add(pos);
         }
      }
   }

   public void updateLitChunks(RenderGlobal renderGlobal) {
      for (BlockPos var3 : this.setLitChunkPos) {
         this.updateChunkLight(renderGlobal, var3, (Set<BlockPos>)null, (Set<BlockPos>)null);
      }
   }

   public Entity getEntity() {
      return this.entity;
   }

   public double getLastPosX() {
      return this.lastPosX;
   }

   public double getLastPosY() {
      return this.lastPosY;
   }

   public double getLastPosZ() {
      return this.lastPosZ;
   }

   public int getLastLightLevel() {
      return this.lastLightLevel;
   }

   public boolean isUnderwater() {
      return this.underwater;
   }

   public double getOffsetY() {
      return this.offsetY;
   }

   @Override
   public String toString() {
      return "Entity: " + this.entity + ", offsetY: " + this.offsetY;
   }

   public static class NamelessClass293555990 {
      public static final int[] $SwitchMap$net$minecraft$util$EnumFacing = new int[EnumFacing.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.DOWN.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.UP.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.NORTH.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.SOUTH.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.EAST.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$util$EnumFacing[EnumFacing.WEST.ordinal()] = 6;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
