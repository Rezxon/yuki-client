package net.minecraft.client.renderer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.shader.TesselatorVertexState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.src.ChunkCacheOF;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.GL11;

public class WorldRenderer {
   public TesselatorVertexState vertexState;
   public World worldObj;
   public int glRenderList;
   public Tessellator tessellator = Tessellator.instance;
   public static volatile int chunksUpdated;
   public int posX;
   public int posY;
   public int posZ;
   public int posXMinus;
   public int posYMinus;
   public int posZMinus;
   public int posXClip;
   public int posYClip;
   public int posZClip;
   public boolean isInFrustum;
   public boolean[] skipRenderPass = new boolean[]{true, true};
   public int posXPlus;
   public int posYPlus;
   public int posZPlus;
   public volatile boolean needsUpdate;
   public AxisAlignedBB rendererBoundingBox;
   public int chunkIndex;
   public boolean isVisible;
   public boolean isWaitingOnOcclusionQuery;
   public int glOcclusionQuery;
   public boolean isChunkLit;
   public boolean isInitialized;
   public List tileEntityRenderers = new ArrayList();
   public List tileEntities;
   public int bytesDrawn;
   public boolean isVisibleFromPosition = false;
   public double visibleFromX;
   public double visibleFromY;
   public double visibleFromZ;
   public boolean isInFrustrumFully = false;
   public boolean isWaitingOnOcclusionQuery_2 = false;
   public volatile boolean isUpdating = false;
   public float sortDistanceToEntitySquared;
   public double distanceToEntityXzSq;
   public boolean skipAllRenderPasses = true;
   public boolean inSortedWorldRenderers;
   public boolean needVertexStateResort;
   public RenderGlobal renderGlobal;
   public static int globalChunkOffsetX = 0;
   public static int globalChunkOffsetZ = 0;

   public WorldRenderer(World par1World, List par2List, int par3, int par4, int par5, int par6) {
      this.renderGlobal = Minecraft.getMinecraft().renderGlobal;
      this.glRenderList = -1;
      this.isInFrustum = false;
      this.isVisible = true;
      this.isInitialized = false;
      this.worldObj = par1World;
      this.vertexState = null;
      this.tileEntities = par2List;
      this.glRenderList = par6;
      this.posX = -999;
      this.setPosition(par3, par4, par5);
      this.needsUpdate = false;
   }

   public void setPosition(int par1, int par2, int par3) {
      if (par1 != this.posX || par2 != this.posY || par3 != this.posZ) {
         this.setDontDraw();
         this.posX = par1;
         this.posY = par2;
         this.posZ = par3;
         this.posXPlus = par1 + 8;
         this.posYPlus = par2 + 8;
         this.posZPlus = par3 + 8;
         this.posXClip = par1 & 1023;
         this.posYClip = par2;
         this.posZClip = par3 & 1023;
         this.posXMinus = par1 - this.posXClip;
         this.posYMinus = par2 - this.posYClip;
         this.posZMinus = par3 - this.posZClip;
         this.rendererBoundingBox = AxisAlignedBB.getBoundingBox(
            (double)par1, (double)par2, (double)par3, (double)(par1 + 16), (double)(par2 + 16), (double)(par3 + 16)
         );
         this.isWaitingOnOcclusionQuery_2 = true;
         this.markDirty();
         this.isVisibleFromPosition = false;
      }
   }

   public void setupGLTranslation() {
      GL11.glTranslatef((float)this.posXClip, (float)this.posYClip, (float)this.posZClip);
   }

   public void updateRenderer(EntityLivingBase par1) {
      if (this.worldObj != null) {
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

         this.isVisible = true;
         this.isVisibleFromPosition = false;
         if (this.needsUpdate) {
            this.needsUpdate = false;
            int var2 = this.posX;
            int var3 = this.posY;
            int var4 = this.posZ;
            int var5 = this.posX + 16;
            int var6 = this.posY + 16;
            int var7 = this.posZ + 16;

            for (int var8 = 0; var8 < 2; var8++) {
               this.skipRenderPass[var8] = true;
            }

            this.skipAllRenderPasses = true;
            Chunk.isLit = false;
            HashSet var28 = new HashSet();
            var28.addAll(this.tileEntityRenderers);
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
               this.vertexState = null;
               this.tessellator = Tessellator.instance;

               for (int var17 = 0; var17 < 2; var17++) {
                  boolean var18 = false;
                  boolean var19 = false;
                  boolean var20 = false;

                  for (int var21 = var3; var21 < var6; var21++) {
                     for (int var22 = var4; var22 < var7; var22++) {
                        for (int var23 = var2; var23 < var5; var23++) {
                           Block var24 = var15.a_(var23, var21, var22);
                           if (var24.getMaterial() != Material.air) {
                              if (!var20) {
                                 var20 = true;
                                 this.preRenderBlocks(var17);
                              }

                              boolean var25 = false;
                              var25 = var24.hasTileEntity();
                              if (var17 == 0 && var25) {
                                 TileEntity var26 = var15.getTileEntity(var23, var21, var22);
                                 if (TileEntityRendererDispatcher.instance.hasSpecialRenderer(var26)) {
                                    this.tileEntityRenderers.add(var26);
                                 }
                              }

                              int var32 = var24.getRenderBlockPass();
                              if (var32 > var17) {
                                 var18 = true;
                              }

                              boolean var27 = var32 == var17;
                              if (var27) {
                                 var19 |= var16.renderBlockByRenderType(var24, var23, var21, var22);
                                 if (var24.getRenderType() == 0 && var23 == var11 && var21 == var12 && var22 == var13) {
                                    var16.setRenderFromInside(true);
                                    var16.setRenderAllFaces(true);
                                    var16.renderBlockByRenderType(var24, var23, var21, var22);
                                    var16.setRenderFromInside(false);
                                    var16.setRenderAllFaces(false);
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var19) {
                     this.skipRenderPass[var17] = false;
                  }

                  if (var20) {
                     this.postRenderBlocks(var17, par1);
                  } else {
                     var19 = false;
                  }

                  if (!var18) {
                     break;
                  }
               }

               var15.renderFinish();
            }

            HashSet var29 = new HashSet();
            var29.addAll(this.tileEntityRenderers);
            var29.removeAll(var28);
            this.tileEntities.addAll(var29);
            var28.removeAll(this.tileEntityRenderers);
            this.tileEntities.removeAll(var28);
            this.isChunkLit = Chunk.isLit;
            this.isInitialized = true;
            this.skipAllRenderPasses = this.skipRenderPass[0] && this.skipRenderPass[1];
            this.updateFinished();
         }
      }
   }

   public void preRenderBlocks(int renderpass) {
      GL11.glNewList(this.glRenderList + renderpass, 4864);
      this.tessellator.setRenderingChunk(true);
      if (Config.method_411()) {
         this.tessellator.startDrawingQuads();
         this.tessellator.setTranslation((double)(-globalChunkOffsetX), 0.0, (double)(-globalChunkOffsetZ));
      } else {
         GL11.glPushMatrix();
         this.setupGLTranslation();
         float var2 = 6.571429F * 0.15217406F;
         GL11.glTranslatef((float)-8, (float)-8, (float)-8);
         GL11.glScalef(var2, var2, var2);
         GL11.glTranslatef((float)8, (float)8, (float)8);
         this.tessellator.startDrawingQuads();
         this.tessellator.setTranslation((double)(-this.posX), (double)(-this.posY), (double)(-this.posZ));
      }
   }

   public void postRenderBlocks(int renderpass, EntityLivingBase entityLiving) {
      if (Config.method_378() && renderpass == 1 && !this.skipRenderPass[renderpass]) {
         this.vertexState = this.tessellator.getVertexState((float)entityLiving.posX, (float)entityLiving.posY, (float)entityLiving.posZ);
      }

      this.bytesDrawn = this.bytesDrawn + this.tessellator.draw();
      this.tessellator.setRenderingChunk(false);
      if (!Config.method_411()) {
         GL11.glPopMatrix();
      }

      GL11.glEndList();
      this.tessellator.setTranslation(0.0, 0.0, 0.0);
   }

   public void updateRendererSort(EntityLivingBase par1) {
      if (this.vertexState != null && !this.skipRenderPass[1]) {
         this.tessellator = Tessellator.instance;
         this.preRenderBlocks(1);
         this.tessellator.setVertexState(this.vertexState);
         this.postRenderBlocks(1, par1);
      }
   }

   public float distanceToEntitySquared(Entity par1Entity) {
      float var2 = (float)(par1Entity.posX - (double)this.posXPlus);
      float var3 = (float)(par1Entity.posY - (double)this.posYPlus);
      float var4 = (float)(par1Entity.posZ - (double)this.posZPlus);
      return var2 * var2 + var3 * var3 + var4 * var4;
   }

   public void setDontDraw() {
      for (int var1 = 0; var1 < 2; var1++) {
         this.skipRenderPass[var1] = true;
      }

      this.skipAllRenderPasses = true;
      this.isInFrustum = false;
      this.isInitialized = false;
      this.vertexState = null;
   }

   public void stopRendering() {
      this.setDontDraw();
      this.worldObj = null;
   }

   public int getGLCallListForPass(int par1) {
      return this.glRenderList + par1;
   }

   public void updateInFrustum(ICamera par1ICamera) {
      this.isInFrustum = par1ICamera.isBoundingBoxInFrustum(this.rendererBoundingBox);
      if (this.isInFrustum && Config.isOcclusionFancy()) {
         this.isInFrustrumFully = par1ICamera.isBoundingBoxInFrustumFully(this.rendererBoundingBox);
      } else {
         this.isInFrustrumFully = false;
      }
   }

   public void callOcclusionQueryList() {
      GL11.glCallList(this.glRenderList + 2);
   }

   public boolean skipAllRenderPasses() {
      return this.skipAllRenderPasses;
   }

   public void markDirty() {
      this.needsUpdate = true;
   }

   public void updateFinished() {
      if (!this.skipAllRenderPasses && !this.inSortedWorldRenderers) {
         Minecraft.getMinecraft().renderGlobal.addToSortedWorldRenderers(this);
      }
   }

   public void updateDistanceToEntitySquared(Entity entity) {
      double var2 = entity.posX - (double)this.posXPlus;
      double var4 = entity.posY - (double)this.posYPlus;
      double var6 = entity.posZ - (double)this.posZPlus;
      double var8 = var2 * var2 + var6 * var6;
      this.distanceToEntityXzSq = var8;
      this.sortDistanceToEntitySquared = (float)(var8 + var4 * var4);
   }
}
