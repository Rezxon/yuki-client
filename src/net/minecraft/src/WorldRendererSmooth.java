package net.minecraft.src;

import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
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

public class WorldRendererSmooth extends WorldRenderer {
   private WrUpdateState updateState = new WrUpdateState();
   public int activeSet = 0;
   public int[] activeListIndex = new int[]{0, 0};
   public int[][][] glWorkLists = new int[2][2][16];
   public boolean[] tempSkipRenderPass = new boolean[2];
   public TesselatorVertexState tempVertexState;

   public WorldRendererSmooth(World par1World, List par2List, int par3, int par4, int par5, int par6) {
      super(par1World, par2List, par3, par4, par5, par6);
   }

   private void checkGlWorkLists() {
      if (this.glWorkLists[0][0][0] <= 0) {
         int var1 = this.renderGlobal.displayListAllocator.allocateDisplayLists(64);

         for (int var2 = 0; var2 < 2; var2++) {
            int var3 = var1 + var2 * 2 * 16;

            for (int var4 = 0; var4 < 2; var4++) {
               int var5 = var3 + var4 * 16;

               for (int var6 = 0; var6 < 16; var6++) {
                  this.glWorkLists[var2][var4][var6] = var5 + var6;
               }
            }
         }
      }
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
         this.updateRenderer(0L);
         this.finishUpdate();
      }
   }

   public boolean updateRenderer(long finishTime) {
      if (this.worldObj == null) {
         return true;
      } else {
         this.needsUpdate = false;
         if (!this.isUpdating) {
            if (this.isWaitingOnOcclusionQuery_2) {
               GL11.glNewList(this.glRenderList + 2, 4864);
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

            Chunk.isLit = false;
         }

         int var3 = this.posX;
         int var4 = this.posY;
         int var5 = this.posZ;
         int var6 = this.posX + 16;
         int var7 = this.posY + 16;
         int var8 = this.posZ + 16;
         ChunkCacheOF var9 = null;
         RenderBlocks var10 = null;
         HashSet var11 = null;
         int var12 = 0;
         int var13 = 0;
         int var14 = 0;
         if (!this.isUpdating) {
            for (int var15 = 0; var15 < 2; var15++) {
               this.tempSkipRenderPass[var15] = true;
            }

            this.tempVertexState = null;
            Minecraft var26 = Minecraft.getMinecraft();
            EntityLivingBase var16 = var26.renderViewEntity;
            var12 = MathHelper.floor_double(var16.posX);
            var13 = MathHelper.floor_double(var16.posY);
            var14 = MathHelper.floor_double(var16.posZ);
            byte var17 = 1;
            var9 = new ChunkCacheOF(this.worldObj, var3 - var17, var4 - var17, var5 - var17, var6 + var17, var7 + var17, var8 + var17, var17);
            var10 = new RenderBlocks(var9);
            var11 = new HashSet();
            var11.addAll(this.tileEntityRenderers);
            this.tileEntityRenderers.clear();
         }

         if (this.isUpdating || !var9.extendedLevelsInChunkCache()) {
            this.bytesDrawn = 0;
            if (!this.isUpdating) {
               var9.renderStart();
            }

            this.tessellator = Tessellator.instance;
            this.checkGlWorkLists();

            for (int var27 = 0; var27 < 2; var27++) {
               boolean var29 = false;
               boolean var30 = false;
               boolean var18 = false;

               for (int var19 = var4; var19 < var7; var19++) {
                  if (this.isUpdating) {
                     this.isUpdating = false;
                     var9 = this.updateState.chunkcache;
                     var10 = this.updateState.renderblocks;
                     var11 = this.updateState.setOldEntityRenders;
                     var12 = this.updateState.viewEntityPosX;
                     var13 = this.updateState.viewEntityPosY;
                     var14 = this.updateState.viewEntityPosZ;
                     var27 = this.updateState.renderPass;
                     var19 = this.updateState.y;
                     var29 = this.updateState.flag;
                     var30 = this.updateState.hasRenderedBlocks;
                     var18 = this.updateState.hasGlList;
                     if (var18) {
                        this.preRenderBlocksSmooth(var27);
                     }
                  } else if (var18 && finishTime != 0L && System.nanoTime() - finishTime > 0L && this.activeListIndex[var27] < 15) {
                     if (var30) {
                        this.tempSkipRenderPass[var27] = false;
                     }

                     this.postRenderBlocksSmooth(var27, this.renderGlobal.renderViewEntity, false);
                     this.activeListIndex[var27]++;
                     this.updateState.chunkcache = var9;
                     this.updateState.renderblocks = var10;
                     this.updateState.setOldEntityRenders = var11;
                     this.updateState.viewEntityPosX = var12;
                     this.updateState.viewEntityPosY = var13;
                     this.updateState.viewEntityPosZ = var14;
                     this.updateState.renderPass = var27;
                     this.updateState.y = var19;
                     this.updateState.flag = var29;
                     this.updateState.hasRenderedBlocks = var30;
                     this.updateState.hasGlList = var18;
                     this.isUpdating = true;
                     return false;
                  }

                  for (int var20 = var5; var20 < var8; var20++) {
                     for (int var21 = var3; var21 < var6; var21++) {
                        Block var22 = var9.a_(var21, var19, var20);
                        if (var22.getMaterial() != Material.air) {
                           if (!var18) {
                              var18 = true;
                              this.preRenderBlocksSmooth(var27);
                           }

                           boolean var23 = var22.hasTileEntity();
                           if (var27 == 0 && var23) {
                              TileEntity var24 = var9.getTileEntity(var21, var19, var20);
                              if (TileEntityRendererDispatcher.instance.hasSpecialRenderer(var24)) {
                                 this.tileEntityRenderers.add(var24);
                              }
                           }

                           int var32 = var22.getRenderBlockPass();
                           if (var32 > var27) {
                              var29 = true;
                           }

                           boolean var25 = var32 == var27;
                           if (var25) {
                              var30 |= var10.renderBlockByRenderType(var22, var21, var19, var20);
                              if (var22.getRenderType() == 0 && var21 == var12 && var19 == var13 && var20 == var14) {
                                 var10.setRenderFromInside(true);
                                 var10.setRenderAllFaces(true);
                                 var10.renderBlockByRenderType(var22, var21, var19, var20);
                                 var10.setRenderFromInside(false);
                                 var10.setRenderAllFaces(false);
                              }
                           }
                        }
                     }
                  }
               }

               if (var30) {
                  this.tempSkipRenderPass[var27] = false;
               }

               if (var18) {
                  this.postRenderBlocksSmooth(var27, this.renderGlobal.renderViewEntity, true);
               } else {
                  var30 = false;
               }

               if (!var29) {
                  break;
               }
            }

            var9.renderFinish();
         }

         HashSet var28 = new HashSet();
         var28.addAll(this.tileEntityRenderers);
         var28.removeAll(var11);
         this.tileEntities.addAll(var28);
         var11.removeAll(this.tileEntityRenderers);
         this.tileEntities.removeAll(var11);
         this.isChunkLit = Chunk.isLit;
         this.isInitialized = true;
         chunksUpdated++;
         this.isVisible = true;
         this.isVisibleFromPosition = false;
         this.skipRenderPass[0] = this.tempSkipRenderPass[0];
         this.skipRenderPass[1] = this.tempSkipRenderPass[1];
         this.skipAllRenderPasses = this.skipRenderPass[0] && this.skipRenderPass[1];
         this.vertexState = this.tempVertexState;
         this.isUpdating = false;
         this.updateFinished();
         return true;
      }
   }

   public void preRenderBlocksSmooth(int renderpass) {
      GL11.glNewList(this.glWorkLists[this.activeSet][renderpass][this.activeListIndex[renderpass]], 4864);
      this.tessellator.setRenderingChunk(true);
      if (Config.method_411()) {
         this.tessellator.startDrawingQuads();
         this.tessellator.setTranslation((double)(-globalChunkOffsetX), 0.0, (double)(-globalChunkOffsetZ));
      } else {
         GL11.glPushMatrix();
         this.setupGLTranslation();
         float var2 = 0.63829786F * 1.5666682F;
         GL11.glTranslatef((float)-8, (float)-8, (float)-8);
         GL11.glScalef(var2, var2, var2);
         GL11.glTranslatef((float)8, (float)8, (float)8);
         this.tessellator.startDrawingQuads();
         this.tessellator.setTranslation((double)(-this.posX), (double)(-this.posY), (double)(-this.posZ));
      }
   }

   public void postRenderBlocksSmooth(int renderpass, EntityLivingBase entityLiving, boolean updateFinished) {
      if (Config.method_378() && renderpass == 1 && !this.tempSkipRenderPass[renderpass]) {
         TesselatorVertexState var4 = this.tessellator.getVertexState((float)entityLiving.posX, (float)entityLiving.posY, (float)entityLiving.posZ);
         if (this.tempVertexState == null) {
            this.tempVertexState = var4;
         } else {
            this.tempVertexState.addTessellatorVertexState(var4);
         }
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
      for (int var1 = 0; var1 < 2; var1++) {
         if (!this.skipRenderPass[var1]) {
            GL11.glNewList(this.glRenderList + var1, 4864);

            for (int var2 = 0; var2 <= this.activeListIndex[var1]; var2++) {
               int var3 = this.glWorkLists[this.activeSet][var1][var2];
               GL11.glCallList(var3);
            }

            GL11.glEndList();
         }
      }

      if (this.activeSet == 0) {
         this.activeSet = 1;
      } else {
         this.activeSet = 0;
      }

      for (int var4 = 0; var4 < 2; var4++) {
         if (!this.skipRenderPass[var4]) {
            for (int var6 = 0; var6 <= this.activeListIndex[var4]; var6++) {
               int var7 = this.glWorkLists[this.activeSet][var4][var6];
               GL11.glNewList(var7, 4864);
               GL11.glEndList();
            }
         }
      }

      for (int var5 = 0; var5 < 2; var5++) {
         this.activeListIndex[var5] = 0;
      }
   }
}
