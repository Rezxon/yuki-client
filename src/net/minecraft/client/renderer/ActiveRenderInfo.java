package net.minecraft.client.renderer;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class ActiveRenderInfo {
   public static float objectX;
   public static float objectY;
   public static float objectZ;
   private static IntBuffer viewport = GLAllocation.createDirectIntBuffer(16);
   private static FloatBuffer modelview = GLAllocation.createDirectFloatBuffer(16);
   private static FloatBuffer projection = GLAllocation.createDirectFloatBuffer(16);
   private static FloatBuffer objectCoords = GLAllocation.createDirectFloatBuffer(3);
   public static float rotationX;
   public static float rotationXZ;
   public static float rotationZ;
   public static float rotationYZ;
   public static float rotationXY;

   public static void method_210(RenderManager var0) {
      GL11.glGetFloat(2982, modelview);
      GL11.glGetFloat(2983, projection);
      GL11.glGetInteger(2978, viewport);
      float var2 = (float)((viewport.get(0) + viewport.get(2)) / 2);
      float var3 = (float)((viewport.get(1) + viewport.get(3)) / 2);
      GLU.gluUnProject(var2, var3, 0.0F, modelview, projection, viewport, objectCoords);
      objectX = objectCoords.get(0);
      objectY = objectCoords.get(1);
      objectZ = objectCoords.get(2);
      float var5 = var0.playerViewX;
      float var6 = var0.playerViewY;
      rotationX = MathHelper.cos(var6 * 5.7702723F * 0.54444444F / 180.0F);
      rotationZ = MathHelper.sin(var6 * (float) (Math.PI * 8) * 0.125F / 180.0F);
      rotationYZ = -rotationZ * MathHelper.sin(var5 * 6.524846F * 0.4814815F / 180.0F);
      rotationXY = rotationX * MathHelper.sin(var5 * 3.25F * 0.9666439F / 180.0F);
      rotationXZ = MathHelper.cos(var5 * 7.679449F * 0.4090909F / 180.0F);
   }

   public static Vec3 projectViewFromEntity(EntityLivingBase par1, double par2) {
      double var3 = par1.prevPosX + (par1.posX - par1.prevPosX) * par2;
      double var5 = par1.prevPosY + (par1.posY - par1.prevPosY) * par2 + (double)par1.getEyeHeight();
      double var7 = par1.prevPosZ + (par1.posZ - par1.prevPosZ) * par2;
      double var9 = var3 + (double)(objectX * 1.0F);
      double var11 = var5 + (double)(objectY * 1.0F);
      double var13 = var7 + (double)(objectZ * 1.0F);
      return Vec3.createVectorHelper(var9, var11, var13);
   }

   public static Block getBlockAtEntityViewpoint(World par1, EntityLivingBase par2, float par3) {
      Vec3 var3 = projectViewFromEntity(par2, (double)par3);
      ChunkPosition var4 = new ChunkPosition(var3);
      Block var5 = par1.a_(var4.chunkPosX, var4.chunkPosY, var4.chunkPosZ);
      if (var5.getMaterial().isLiquid()) {
         float var6 = BlockLiquid.getLiquidHeightPercent(par1.getBlockMetadata(var4.chunkPosX, var4.chunkPosY, var4.chunkPosZ)) - 0.11111111F;
         float var7 = (float)(var4.chunkPosY + 1) - var6;
         if (var3.yCoord >= (double)var7) {
            var5 = par1.a_(var4.chunkPosX, var4.chunkPosY + 1, var4.chunkPosZ);
         }
      }

      return var5;
   }
}
