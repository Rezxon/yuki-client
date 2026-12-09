package net.minecraft.src;

import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.shader.TesselatorVertexState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.GL11;

public class WorldRendererThreaded extends WorldRenderer {
   private int glRenderListWork;
   private int glRenderListBoundingBox;
   public boolean[] tempSkipRenderPass = new boolean[2];
   public TesselatorVertexState tempVertexState;
   private Tessellator tessellatorWork = null;

   public WorldRendererThreaded(World par1World, List par2List, int par3, int par4, int par5, int par6) {
      super(par1World, par2List, par3, par4, par5, par6);
      RenderGlobal var7 = Minecraft.getMinecraft().renderGlobal;
      this.glRenderListWork = var7.displayListAllocator.allocateDisplayLists(2);
      this.glRenderListBoundingBox = this.glRenderList + 2;
   }

   @Override
   public void setPosition(int px, int py, int pz) {
      if (this.isUpdating) {
         WrUpdates.method_190();
      }

      super.setPosition(px, py, pz);
   }

   public void updateRenderer() {
      if (this.worldObj != null) {
         this.updateRenderer((IWrUpdateListener)null);
         this.finishUpdate();
      }
   }

   public void updateRenderer(IWrUpdateListener updateListener) {
      if (this.worldObj != null) {
         this.needsUpdate = false;
         int var2 = this.posX;
         int var3 = this.posY;
         int var4 = this.posZ;
         int var5 = this.posX + 16;
         int var6 = this.posY + 16;
         int var7 = this.posZ + 16;

         for (int var8 = 0; var8 < this.tempSkipRenderPass.length; var8++) {
            this.tempSkipRenderPass[var8] = true;
         }

         Chunk.isLit = false;
         HashSet var29 = new HashSet();
         var29.addAll(this.tileEntityRenderers);
         this.tileEntityRenderers.clear();
         Minecraft var9 = Minecraft.getMinecraft();
         EntityLivingBase var10 = var9.renderViewEntity;
         int var11 = MathHelper.floor_double(var10.posX);
         int var12 = MathHelper.floor_double(var10.posY);
         int var13 = MathHelper.floor_double(var10.posZ);
         byte var14 = 1;
         ChunkCacheOF var15 = new ChunkCacheOF(this.worldObj, var2 - var14, var3 - var14, var4 - var14, var5 + var14, var6 + var14, var7 + var14, var14);
         if (!var15.extendedLevelsInChunkCache()) {
            chunksUpdated++;
            var15.renderStart();
            RenderBlocks var16 = new RenderBlocks(var15);
            this.bytesDrawn = 0;
            this.tempVertexState = null;
            this.tessellator = Tessellator.instance;
            WrUpdateControl var17 = new WrUpdateControl();

            for (int var18 = 0; var18 < 2; var18++) {
               var17.setRenderPass(var18);
               boolean var19 = false;
               boolean var20 = false;
               boolean var21 = false;

               for (int var22 = var3; var22 < var6; var22++) {
                  if (var20 && updateListener != null) {
                     updateListener.updating(var17);
                     this.tessellator = Tessellator.instance;
                  }

                  for (int var23 = var4; var23 < var7; var23++) {
                     for (int var24 = var2; var24 < var5; var24++) {
                        Block var25 = var15.a_(var24, var22, var23);
                        if (var25.getMaterial() != Material.air) {
                           if (!var21) {
                              var21 = true;
                              this.preRenderBlocksThreaded(var18);
                           }

                           boolean var26 = false;
                           var26 = var25.hasTileEntity();
                           if (var18 == 0 && var26) {
                              TileEntity var27 = var15.getTileEntity(var24, var22, var23);
                              if (TileEntityRendererDispatcher.instance.hasSpecialRenderer(var27)) {
                                 this.tileEntityRenderers.add(var27);
                              }
                           }

                           int var33 = var25.getRenderBlockPass();
                           if (var33 > var18) {
                              var19 = true;
                           }

                           boolean var28 = var33 == var18;
                           if (var28) {
                              var20 |= var16.renderBlockByRenderType(var25, var24, var22, var23);
                              if (var25.getRenderType() == 0 && var24 == var11 && var22 == var12 && var23 == var13) {
                                 var16.setRenderFromInside(true);
                                 var16.setRenderAllFaces(true);
                                 var16.renderBlockByRenderType(var25, var24, var22, var23);
                                 var16.setRenderFromInside(false);
                                 var16.setRenderAllFaces(false);
                              }
                           }
                        }
                     }
                  }
               }

               if (var20) {
                  this.tempSkipRenderPass[var18] = false;
               }

               if (var21) {
                  if (updateListener != null) {
                     updateListener.updating(var17);
                  }

                  this.tessellator = Tessellator.instance;
                  this.postRenderBlocksThreaded(var18, this.renderGlobal.renderViewEntity);
               } else {
                  var20 = false;
               }

               if (!var19) {
                  break;
               }
            }

            var15.renderFinish();
         }

         HashSet var30 = new HashSet();
         var30.addAll(this.tileEntityRenderers);
         var30.removeAll(var29);
         this.tileEntities.addAll(var30);
         var29.removeAll(this.tileEntityRenderers);
         this.tileEntities.removeAll(var29);
         this.isChunkLit = Chunk.isLit;
         this.isInitialized = true;
      }
   }

   public void preRenderBlocksThreaded(int renderpass) {
      GL11.glNewList(this.glRenderListWork + renderpass, 4864);
      this.tessellator.setRenderingChunk(true);
      if (Config.method_411()) {
         this.tessellator.startDrawingQuads();
         this.tessellator.setTranslation((double)(-globalChunkOffsetX), 0.0, (double)(-globalChunkOffsetZ));
      } else {
         GL11.glPushMatrix();
         this.setupGLTranslation();
         float var2 = 26.0F * 0.038461573F;
         GL11.glTranslatef((float)-8, (float)-8, (float)-8);
         GL11.glScalef(var2, var2, var2);
         GL11.glTranslatef((float)8, (float)8, (float)8);
         this.tessellator.startDrawingQuads();
         this.tessellator.setTranslation((double)(-this.posX), (double)(-this.posY), (double)(-this.posZ));
      }
   }

   public void postRenderBlocksThreaded(int renderpass, EntityLivingBase entityLiving) {
      if (Config.method_378() && renderpass == 1 && !this.tempSkipRenderPass[renderpass]) {
         this.tempVertexState = this.tessellator.getVertexState((float)entityLiving.posX, (float)entityLiving.posY, (float)entityLiving.posZ);
      }

      this.bytesDrawn = this.bytesDrawn + this.tessellator.draw();
      this.tessellator.setRenderingChunk(false);
      if (!Config.method_411()) {
         GL11.glPopMatrix();
      }

      GL11.glEndList();
      this.tessellator.setTranslation(0.0, 0.0, 0.0);
   }

   public void finishUpdate() {
      int var1 = this.glRenderList;
      this.glRenderList = this.glRenderListWork;
      this.glRenderListWork = var1;

      for (int var2 = 0; var2 < 2; var2++) {
         if (!this.skipRenderPass[var2]) {
            GL11.glNewList(this.glRenderListWork + var2, 4864);
            GL11.glEndList();
         }
      }

      for (int var3 = 0; var3 < 2; var3++) {
         this.skipRenderPass[var3] = this.tempSkipRenderPass[var3];
      }

      this.skipAllRenderPasses = this.skipRenderPass[0] && this.skipRenderPass[1];
      if (this.isWaitingOnOcclusionQuery_2 && !this.skipAllRenderPasses()) {
         GL11.glNewList(this.glRenderListBoundingBox, 4864);
         RenderItem.renderAABB(
            AxisAlignedBB.getBoundingBox(
               (double)this.posXClip,
               (double)this.posYClip,
               (double)this.posZClip,
               (double)(this.posXClip + 16),
               (double)(this.posYClip + 16),
               (double)(this.posZClip + 16)
            )
         );
         GL11.glEndList();
         this.isWaitingOnOcclusionQuery_2 = false;
      }

      this.vertexState = this.tempVertexState;
      this.isVisible = true;
      this.isVisibleFromPosition = false;
      this.updateFinished();
   }

   @Override
   public void callOcclusionQueryList() {
      GL11.glCallList(this.glRenderListBoundingBox);
   }
}
