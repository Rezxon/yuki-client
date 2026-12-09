package net.minecraft.client.renderer;

import com.cheatbreaker.client.custom.BlockOverlayModule;

import com.cheatbreaker.client.custom.CullingSettings;
import com.cheatbreaker.client.custom.PerfTweaks;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.hologram.Hologram;
import com.google.common.collect.Maps;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityAuraFX;
import net.minecraft.client.particle.EntityBlockDustFX;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.client.particle.EntityBubbleFX;
import net.minecraft.client.particle.EntityCloudFX;
import net.minecraft.client.particle.EntityCritFX;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityDropParticleFX;
import net.minecraft.client.particle.EntityEnchantmentTableParticleFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFireworkSparkFX;
import net.minecraft.client.particle.EntityFishWakeFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.client.particle.EntityFootStepFX;
import net.minecraft.client.particle.EntityHeartFX;
import net.minecraft.client.particle.EntityHugeExplodeFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.client.particle.EntityLavaFX;
import net.minecraft.client.particle.EntityNoteFX;
import net.minecraft.client.particle.EntityPortalFX;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.client.particle.EntitySnowShovelFX;
import net.minecraft.client.particle.EntitySpellParticleFX;
import net.minecraft.client.particle.EntitySplashFX;
import net.minecraft.client.particle.EntitySuspendFX;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.util.RenderDistanceSorter;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemRecord;
import net.minecraft.profiler.Profiler;
import net.minecraft.src.CompactArrayList;
import net.minecraft.src.Config;
import net.minecraft.src.CustomColorizer;
import net.minecraft.src.CustomSky;
import net.minecraft.src.DynamicLights;
import net.minecraft.src.EntitySorterFast;
import net.minecraft.src.RandomMobs;
import net.minecraft.src.WrDisplayListAllocator;
import net.minecraft.src.WrUpdates;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.IWorldAccess;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ARBOcclusionQuery;
import org.lwjgl.opengl.GL11;

public class RenderGlobal implements IWorldAccess {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation locationMoonPhasesPng = new ResourceLocation("textures/environment/moon_phases.png");
   private static final ResourceLocation locationSunPng = new ResourceLocation("textures/environment/sun.png");
   private static final ResourceLocation locationCloudsPng = new ResourceLocation("textures/environment/clouds.png");
   private static final ResourceLocation locationEndSkyPng = new ResourceLocation("textures/environment/end_sky.png");
   public List tileEntities = new ArrayList();
   public WorldClient theWorld;
   public final TextureManager renderEngine;
   public CompactArrayList worldRenderersToUpdate = new CompactArrayList(100, 0.8F);
   private WorldRenderer[] sortedWorldRenderers;
   private WorldRenderer[] worldRenderers;
   private int renderChunksWide;
   private int renderChunksTall;
   private int renderChunksDeep;
   public int glRenderListBase;
   public Minecraft mc;
   public RenderBlocks renderBlocksRg;
   private IntBuffer glOcclusionQueryBase;
   private boolean occlusionEnabled;
   private int cloudTickCounter;
   private int starGLCallList;
   private int glSkyList;
   private int glSkyList2;
   private int minBlockX;
   private int minBlockY;
   private int minBlockZ;
   private int maxBlockX;
   private int maxBlockY;
   private int maxBlockZ;
   public final Map damagedBlocks = new HashMap();
   private final Map mapSoundPositions = Maps.newHashMap();
   private IIcon[] destroyBlockIcons;
   private boolean displayListEntitiesDirty;
   private int displayListEntities;
   private int renderDistanceChunks = -1;
   private int renderEntitiesStartupCounter = 2;
   private int countEntitiesTotal;
   private int countEntitiesRendered;
   private int countEntitiesHidden;
   public IntBuffer occlusionResult = GLAllocation.createDirectIntBuffer(64);
   private int renderersLoaded;
   private int renderersBeingClipped;
   private int renderersBeingOccluded;
   private int renderersBeingRendered;
   private int renderersSkippingRenderPass;
   private int dummyRenderInt;
   private int worldRenderersCheckIndex;
   private List glRenderLists = new ArrayList();
   private RenderList[] allRenderLists = new RenderList[]{new RenderList(), new RenderList(), new RenderList(), new RenderList()};
   public double prevSortX = -9999.0;
   public double prevSortY = -9999.0;
   public double prevSortZ = -9999.0;
   public double prevRenderSortX = -9999.0;
   public double prevRenderSortY = -9999.0;
   public double prevRenderSortZ = -9999.0;
   public int prevChunkSortX = -999;
   public int prevChunkSortY = -999;
   public int prevChunkSortZ = -999;
   public int frustumCheckOffset;
   private IntBuffer glListBuffer = BufferUtils.createIntBuffer(65536);
   public double prevReposX;
   public double prevReposY;
   public double prevReposZ;
   public Entity renderedEntity;
   private int worldRenderersCheckIndex_2 = -1;
   private boolean isFancyGlListClouds = false;
   private int cloudTickCounterGlList = -99999;
   private double cloudPlayerX = 0.0;
   private double cloudPlayerY = 0.0;
   private double cloudPlayerZ = 0.0;
   private int countSortedWorldRenderers = 0;
   private int renderDistanceChunks_2 = 0;
   private int vertexResortCounter = 30;
   public WrDisplayListAllocator displayListAllocator = new WrDisplayListAllocator();
   public EntityLivingBase renderViewEntity;
   private int renderEntitiesStartupCounter_2;
   private long lastMovedTime = System.currentTimeMillis();
   private long lastActionTime = System.currentTimeMillis();
   private static AxisAlignedBB AABB_INFINITE = AxisAlignedBB.getBoundingBox(
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.NEGATIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY,
      Double.POSITIVE_INFINITY
   );

   public RenderGlobal(Minecraft par1Minecraft) {
      this.worldRenderersCheckIndex_2 = GLAllocation.generateDisplayLists(1);
      this.mc = par1Minecraft;
      this.renderEngine = par1Minecraft.getTextureManager();
      byte var2 = 65;
      byte var3 = 16;
      this.glRenderListBase = GLAllocation.generateDisplayLists(202800);
      this.displayListEntitiesDirty = false;
      this.displayListEntities = GLAllocation.generateDisplayLists(1);
      this.occlusionEnabled = OpenGlCapsChecker.checkARBOcclusion();
      if (this.occlusionEnabled) {
         ((Buffer)this.occlusionResult).clear();
         (this.glOcclusionQueryBase = GLAllocation.createDirectIntBuffer(67600)).clear();
         ((Buffer)this.glOcclusionQueryBase).position(0);
         ((Buffer)this.glOcclusionQueryBase).limit(67600);
         ARBOcclusionQuery.glGenQueriesARB(this.glOcclusionQueryBase);
      }

      this.starGLCallList = GLAllocation.generateDisplayLists(3);
      GL11.glPushMatrix();
      GL11.glNewList(this.starGLCallList, 4864);
      this.renderStars();
      GL11.glEndList();
      GL11.glPopMatrix();
      Tessellator var4 = Tessellator.instance;
      GL11.glNewList(this.glSkyList = this.starGLCallList + 1, 4864);
      byte var5 = 64;
      byte var6 = 6;
      float var7 = 16.0F;

      for (int var8 = -384; var8 <= 384; var8 += 64) {
         for (int var9 = -384; var9 <= 384; var9 += 64) {
            var4.startDrawingQuads();
            var4.addVertex((double)(var8 + 0), 16.0, (double)(var9 + 0));
            var4.addVertex((double)(var8 + 64), 16.0, (double)(var9 + 0));
            var4.addVertex((double)(var8 + 64), 16.0, (double)(var9 + 64));
            var4.addVertex((double)(var8 + 0), 16.0, (double)(var9 + 64));
            var4.draw();
         }
      }

      GL11.glEndList();
      GL11.glNewList(this.glSkyList2 = this.starGLCallList + 2, 4864);
      float var11 = -16.0F;
      var4.startDrawingQuads();

      for (int var12 = -384; var12 <= 384; var12 += 64) {
         for (int var10 = -384; var10 <= 384; var10 += 64) {
            var4.addVertex((double)(var12 + 64), -16.0, (double)(var10 + 0));
            var4.addVertex((double)(var12 + 0), -16.0, (double)(var10 + 0));
            var4.addVertex((double)(var12 + 0), -16.0, (double)(var10 + 64));
            var4.addVertex((double)(var12 + 64), -16.0, (double)(var10 + 64));
         }
      }

      var4.draw();
      GL11.glEndList();
   }

   private void renderStars() {
      Random random = new Random(10842L);
      Tessellator iiiIllIIllIIIIllIllIIIlIl = Tessellator.instance;
      iiiIllIIllIIIIllIllIIIlIl.startDrawingQuads();

      for (int i = 0; i < 1500; i++) {
         double n = (double)(random.nextFloat() * 2.0F - 1.0F);
         double n2 = (double)(random.nextFloat() * 2.0F - 1.0F);
         double n3 = (double)(random.nextFloat() * 2.0F - 1.0F);
         double n4 = (double)(0.15F + random.nextFloat() * 0.1F);
         double a = n * n + n2 * n2 + n3 * n3;
         if (a < 1.0 && a > 0.01) {
            double n5 = 1.0 / Math.sqrt(a);
            double y = n * n5;
            double x = n2 * n5;
            double x2 = n3 * n5;
            double n6 = y * 100.0;
            double n7 = x * 100.0;
            double n8 = x2 * 100.0;
            double atan2 = Math.atan2(y, x2);
            double sin = Math.sin(atan2);
            double cos = Math.cos(atan2);
            double atan3 = Math.atan2(Math.sqrt(y * y + x2 * x2), x);
            double sin2 = Math.sin(atan3);
            double cos2 = Math.cos(atan3);
            double n9 = random.nextDouble() * Math.PI * 2.0;
            double sin3 = Math.sin(n9);
            double cos3 = Math.cos(n9);

            for (int j = 0; j < 4; j++) {
               double n10 = 0.0;
               double n11 = (double)((j & 2) - 1) * n4;
               double n12 = (double)((j + 1 & 2) - 1) * n4;
               double n13 = n11 * cos3 - n12 * sin3;
               double n14 = n12 * cos3 + n11 * sin3;
               double n15 = n13 * sin2 + 0.0 * cos2;
               double n16 = 0.0 * sin2 - n13 * cos2;
               iiiIllIIllIIIIllIllIIIlIl.addVertex(n6 + (n16 * sin - n14 * cos), n7 + n15, n8 + n14 * sin + n16 * cos);
            }
         }
      }

      iiiIllIIllIIIIllIllIIIlIl.draw();
   }

   public void setWorldAndLoadRenderers(WorldClient par1WorldClient) {
      if (this.theWorld != null) {
         this.theWorld.removeWorldAccess(this);
      }

      this.prevSortX = -9999.0;
      this.prevSortY = -9999.0;
      this.prevSortZ = -9999.0;
      this.prevRenderSortX = -9999.0;
      this.prevRenderSortY = -9999.0;
      this.prevRenderSortZ = -9999.0;
      this.prevChunkSortX = -9999;
      this.prevChunkSortY = -9999;
      this.prevChunkSortZ = -9999;
      RenderManager.instance.set(par1WorldClient);
      this.theWorld = par1WorldClient;
      this.renderBlocksRg = new RenderBlocks(par1WorldClient);
      if (Config.method_379()) {
         DynamicLights.clear();
      }

      if (par1WorldClient != null) {
         par1WorldClient.addWorldAccess(this);
         this.loadRenderers();
      }
   }

   public void loadRenderers() {
      if (this.theWorld != null) {
         Blocks.leaves.setGraphicsLevel(Config.method_406());
         Blocks.leaves2.setGraphicsLevel(Config.method_406());
         this.renderDistanceChunks = this.mc.gameSettings.renderDistanceChunks;
         WrUpdates.method_192();
         if (this.worldRenderers != null) {
            for (int i = 0; i < this.worldRenderers.length; i++) {
               this.worldRenderers[i].stopRendering();
            }
         }

         if (Config.method_379()) {
            DynamicLights.clear();
         }

         int illlIIIlIlllIllIlIIlllIlI = this.mc.gameSettings.renderDistanceChunks;
         int n = 16;
         if (Config.isViewBobbing_2() && illlIIIlIlllIllIlIIlllIlI < 16) {
            illlIIIlIlllIllIlIIlllIlI = 16;
         }

         this.renderDistanceChunks_2 = Config.limit(Config.getPreloadedChunks(), 0, Config.limit(16 - illlIIIlIlllIllIlIIlllIlI, 0, 8));
         int n2 = illlIIIlIlllIllIlIIlllIlI + this.renderDistanceChunks_2;
         int n3 = 32;
         if (n2 > 32) {
            n2 = 32;
         }

         this.prevReposX = -9999.0;
         this.prevReposY = -9999.0;
         this.prevReposZ = -9999.0;
         int n4 = n2 * 2 + 1;
         this.renderChunksWide = n4;
         this.renderChunksTall = 16;
         this.renderChunksDeep = n4;
         this.worldRenderers = new WorldRenderer[this.renderChunksWide * this.renderChunksTall * this.renderChunksDeep];
         this.sortedWorldRenderers = new WorldRenderer[this.renderChunksWide * this.renderChunksTall * this.renderChunksDeep];
         this.countSortedWorldRenderers = 0;
         this.displayListAllocator.resetAllocatedLists();
         int n5 = 0;
         int n6 = 0;
         this.minBlockX = 0;
         this.minBlockY = 0;
         this.minBlockZ = 0;
         this.maxBlockX = this.renderChunksWide;
         this.maxBlockY = this.renderChunksTall;
         this.maxBlockZ = this.renderChunksDeep;

         for (int j = 0; j < this.worldRenderersToUpdate.size(); j++) {
            WorldRenderer lllIIllIllIllIIIIIlIlIlII = (WorldRenderer)this.worldRenderersToUpdate.get(j);
            if (lllIIllIllIllIIIIIlIlIlII != null) {
               lllIIllIllIllIIIIIlIlIlII.needsUpdate = false;
            }
         }

         this.worldRenderersToUpdate.clear();
         this.tileEntities.clear();
         this.onStaticEntitiesChanged();

         for (int k = 0; k < this.renderChunksWide; k++) {
            for (int l = 0; l < this.renderChunksTall; l++) {
               for (int n7 = 0; n7 < this.renderChunksDeep; n7++) {
                  int n8 = (n7 * this.renderChunksTall + l) * this.renderChunksWide + k;
                  this.worldRenderers[n8] = WrUpdates.makeWorldRenderer(this.theWorld, this.tileEntities, k * 16, l * 16, n7 * 16, this.glRenderListBase + n5);
                  if (this.occlusionEnabled) {
                     this.worldRenderers[n8].glOcclusionQuery = this.glOcclusionQueryBase.get(n6);
                  }

                  this.worldRenderers[n8].isWaitingOnOcclusionQuery = false;
                  this.worldRenderers[n8].isVisible = true;
                  this.worldRenderers[n8].isInFrustum = false;
                  this.worldRenderers[n8].chunkIndex = n6++;
                  if (this.theWorld.blockExists(k << 4, 0, n7 << 4)) {
                     this.worldRenderers[n8].markDirty();
                     this.worldRenderersToUpdate.add(this.worldRenderers[n8]);
                  }

                  n5 += 3;
               }
            }
         }

         if (this.theWorld != null) {
            EntityLivingBase iiIlIlllIlIllIIlIIIIIIllI = this.mc.renderViewEntity;
            if (iiIlIlllIlIllIIlIIIIIIllI == null) {
               iiIlIlllIlIllIIlIIIIIIllI = this.mc.thePlayer;
            }

            if (iiIlIlllIlIllIIlIIIIIIllI != null) {
               this.markRenderersForNewPosition(
                  MathHelper.floor_double(iiIlIlllIlIllIIlIIIIIIllI.posX),
                  MathHelper.floor_double(iiIlIlllIlIllIIlIIIIIIllI.posY),
                  MathHelper.floor_double(iiIlIlllIlIllIIlIIIIIIllI.posZ)
               );
               EntitySorterFast c = new EntitySorterFast(iiIlIlllIlIllIIlIIIIIIllI);
               c.prepareToSort(this.sortedWorldRenderers, this.countSortedWorldRenderers);
               Arrays.sort(this.sortedWorldRenderers, 0, this.countSortedWorldRenderers, c);
            }
         }

         this.renderEntitiesStartupCounter = 2;
      }
   }

   public void renderEntities(EntityLivingBase par1, ICamera par2, float par3) {
      boolean var4 = false;
      if (this.renderEntitiesStartupCounter > 0) {
         this.renderEntitiesStartupCounter--;
      } else {
         double var5 = par1.prevPosX + (par1.posX - par1.prevPosX) * (double)par3;
         double var7 = par1.prevPosY + (par1.posY - par1.prevPosY) * (double)par3;
         double var9 = par1.prevPosZ + (par1.posZ - par1.prevPosZ) * (double)par3;
         this.theWorld.theProfiler.startSection("prepare");
         TileEntityRendererDispatcher.instance
            .cacheActiveRenderInfo(this.theWorld, this.mc.getTextureManager(), this.mc.fontRendererObj, this.mc.renderViewEntity, par3);
         RenderManager.instance
            .cacheActiveRenderInfo(
               this.theWorld, this.mc.getTextureManager(), this.mc.fontRendererObj, this.mc.renderViewEntity, this.mc.pointedEntity, this.mc.gameSettings, par3
            );
         this.countEntitiesTotal = 0;
         this.countEntitiesRendered = 0;
         this.countEntitiesHidden = 0;
         this.renderEntitiesStartupCounter_2 = 0;
         EntityLivingBase var11 = this.mc.renderViewEntity;
         double var12 = var11.lastTickPosX + (var11.posX - var11.lastTickPosX) * (double)par3;
         double var14 = var11.lastTickPosY + (var11.posY - var11.lastTickPosY) * (double)par3;
         double var16 = var11.lastTickPosZ + (var11.posZ - var11.lastTickPosZ) * (double)par3;
         TileEntityRendererDispatcher.staticPlayerX = var12;
         TileEntityRendererDispatcher.staticPlayerY = var14;
         TileEntityRendererDispatcher.staticPlayerZ = var16;
         this.theWorld.theProfiler.endStartSection("staticentities");
         if (this.displayListEntitiesDirty) {
            RenderManager.renderPosX = 0.0;
            RenderManager.renderPosY = 0.0;
            RenderManager.renderPosZ = 0.0;
            this.rebuildDisplayListEntities();
         }

         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         GL11.glTranslated(-var12, -var14, -var16);
         GL11.glCallList(this.displayListEntities);
         GL11.glPopMatrix();
         RenderManager.renderPosX = var12;
         RenderManager.renderPosY = var14;
         RenderManager.renderPosZ = var16;
         this.mc.entityRenderer.enableLightmap((double)par3);
         this.theWorld.theProfiler.endStartSection("global");
         List var19 = this.theWorld.getLoadedEntityList();
         this.countEntitiesTotal = var19.size();
         if (Config.isFogOff() && this.mc.entityRenderer.fogStandard) {
            GL11.glDisable(2912);
         }

         for (int var20 = 0; var20 < this.theWorld.weatherEffects.size(); var20++) {
            Entity var13 = (Entity)this.theWorld.weatherEffects.get(var20);
            this.countEntitiesRendered++;
            if (var13.isInRangeToRender3d(var5, var7, var9)) {
               RenderManager.instance.renderEntitySimple(var13, par3);
            }
         }

         this.theWorld.theProfiler.endStartSection("entities");
         boolean var21 = this.mc.gameSettings.fancyGraphics;
         this.mc.gameSettings.fancyGraphics = Config.isDroppedItemsFancy();
         Hologram.method_87();

         for (int var22 = 0; var22 < var19.size(); var22++) {
            Entity var24 = (Entity)var19.get(var22);
            boolean var15 = PerfTweaks.keepEntity(var24, var5, var7, var9)
               && var24.isInRangeToRender3d(var5, var7, var9)
               && (var24.ignoreFrustumCheck || par2.isBoundingBoxInFrustum(var24.boundingBox) || var24.riddenByEntity == this.mc.thePlayer);
            if (var15) {
               try {
                  int edPct = com.cheatbreaker.client.custom.opt.OptRegistry.integer("e.entity_distance", 100);
                  if (edPct < 100 && var24 != this.mc.renderViewEntity && var24.riddenByEntity != this.mc.thePlayer) {
                     double ed = (double)edPct / 100.0;
                     double maxSq = 16384.0 * ed * ed;
                     double dx = var24.posX - var5; double dy = var24.posY - var7; double dz = var24.posZ - var9;
                     if (dx * dx + dy * dy + dz * dz > maxSq) var15 = false;
                  }
               } catch (Throwable ignored) {}
            }
            if (!var15 && var24 instanceof EntityLiving) {
               EntityLiving var27 = (EntityLiving)var24;
               if (var27.getLeashed() && var27.getLeashedToEntity() != null) {
                  var15 = par2.isBoundingBoxInFrustum(var27.getLeashedToEntity().boundingBox);
               }
            }

            if (CullingSettings.keepEntity(var15, var24, par1, var5, var7, var9, this.theWorld)
               && (var24 != this.mc.renderViewEntity || this.mc.gameSettings.thirdPersonView != 0 || this.mc.renderViewEntity.isPlayerSleeping())
               && this.theWorld.blockExists(MathHelper.floor_double(var24.posX), 0, MathHelper.floor_double(var24.posZ))) {
               this.countEntitiesRendered++;
               if (var24.getClass() == EntityItemFrame.class) {
                  var24.renderDistanceWeight = 0.06;
               }

               this.renderedEntity = var24;
               RenderManager.instance.renderEntitySimple(var24, par3);
               this.renderedEntity = null;
            }
         }

         this.mc.gameSettings.fancyGraphics = var21;
         this.theWorld.theProfiler.endStartSection("blockentities");
         RenderHelper.enableStandardItemLighting();

         for (int var23 = 0; var23 < this.tileEntities.size(); var23++) {
            TileEntity var25 = (TileEntity)this.tileEntities.get(var23);
            AxisAlignedBB var26 = this.getTileEntityBoundingBox(var25);
            if (PerfTweaks.cullTileEntity(var25, var5, var7, var9)) {
               continue;
            }
            if (!com.cheatbreaker.client.custom.opt.OptHooks.shouldRenderTileEntity(var25, var5, var7, var9)) {
               continue;
            }

            if ((var26 == AABB_INFINITE || par2.isBoundingBoxInFrustum(var26)) && !CullingSettings.cullTile(var26, var5, var7, var9, this.theWorld)) {
               Class var28 = var25.getClass();
               if (var28 == TileEntitySign.class && !Config.zoomMode) {
                  EntityClientPlayerMP var17 = this.mc.thePlayer;
                  if (var25.getDistanceSq(var17.posX, var17.posY, var17.posZ) > 256.0) {
                     FontRenderer var18 = TileEntityRendererDispatcher.instance.getFontRenderer();
                     var18.randomStyle_2 = false;
                     TileEntityRendererDispatcher.instance.renderTileEntity(var25, par3);
                     this.renderEntitiesStartupCounter_2++;
                     var18.randomStyle_2 = true;
                     continue;
                  }
               }

               if (var28 != TileEntityChest.class || this.theWorld.a_(var25.xCoord, var25.yCoord, var25.zCoord) instanceof BlockChest) {
                  TileEntityRendererDispatcher.instance.renderTileEntity(var25, par3);
                  this.renderEntitiesStartupCounter_2++;
               }
            }
         }

         this.mc.entityRenderer.disableLightmap((double)par3);
         this.theWorld.theProfiler.endSection();
      }
   }

   public String getDebugInfoRenders() {
      return "C: "
         + this.renderersBeingRendered
         + "/"
         + this.renderersLoaded
         + ". F: "
         + this.renderersBeingClipped
         + ", O: "
         + this.renderersBeingOccluded
         + ", E: "
         + this.renderersSkippingRenderPass;
   }

   public String getDebugInfoEntities() {
      return "E: "
         + this.countEntitiesRendered
         + "/"
         + this.countEntitiesTotal
         + ". B: "
         + this.countEntitiesHidden
         + ", I: "
         + (this.countEntitiesTotal - this.countEntitiesHidden - this.countEntitiesRendered)
         + ", "
         + Config.getVersionDebug();
   }

   @Override
   public void onStaticEntitiesChanged() {
      this.displayListEntitiesDirty = true;
   }

   public void rebuildDisplayListEntities() {
      this.theWorld.theProfiler.startSection("staticentityrebuild");
      GL11.glPushMatrix();
      GL11.glNewList(this.displayListEntities, 4864);
      List liiiiIllllIIIIlIlIIIIlIlI = this.theWorld.getLoadedEntityList();
      this.displayListEntitiesDirty = false;

      for (int i = 0; i < liiiiIllllIIIIlIlIIIIlIlI.size(); i++) {
         Entity liIllIlIIlIIllIIlIIIIIllI = (Entity)liiiiIllllIIIIlIlIIIIlIlI.get(i);
         if (RenderManager.instance.getEntityRenderObject(liIllIlIIlIIllIIlIIIIIllI).isStaticEntity()) {
            this.displayListEntitiesDirty = this.displayListEntitiesDirty || !RenderManager.instance.renderEntityStatic(liIllIlIIlIIllIIlIIIIIllI, 0.0F, true);
         }
      }

      GL11.glEndList();
      GL11.glPopMatrix();
      this.theWorld.theProfiler.endSection();
   }

   private void markRenderersForNewPosition(int x, int y, int z) {
      x -= 8;
      y -= 8;
      z -= 8;
      this.minBlockX = Integer.MAX_VALUE;
      this.minBlockY = Integer.MAX_VALUE;
      this.minBlockZ = Integer.MAX_VALUE;
      this.maxBlockX = Integer.MIN_VALUE;
      this.maxBlockY = Integer.MIN_VALUE;
      this.maxBlockZ = Integer.MIN_VALUE;
      int var4 = this.renderChunksWide * 16;
      int var5 = var4 / 2;

      for (int var6 = 0; var6 < this.renderChunksWide; var6++) {
         int var7 = var6 * 16;
         int var8 = var7 + var5 - x;
         if (var8 < 0) {
            var8 -= var4 - 1;
         }

         int var9 = var7 - var8 / var4 * var4;
         if (var9 < this.minBlockX) {
            this.minBlockX = var9;
         }

         if (var9 > this.maxBlockX) {
            this.maxBlockX = var9;
         }

         for (int var10 = 0; var10 < this.renderChunksDeep; var10++) {
            int var11 = var10 * 16;
            int var12 = var11 + var5 - z;
            if (var12 < 0) {
               var12 -= var4 - 1;
            }

            int var13 = var11 - var12 / var4 * var4;
            if (var13 < this.minBlockZ) {
               this.minBlockZ = var13;
            }

            if (var13 > this.maxBlockZ) {
               this.maxBlockZ = var13;
            }

            for (int var14 = 0; var14 < this.renderChunksTall; var14++) {
               int var15 = var14 * 16;
               if (var15 < this.minBlockY) {
                  this.minBlockY = var15;
               }

               if (var15 > this.maxBlockY) {
                  this.maxBlockY = var15;
               }

               WorldRenderer var16 = this.worldRenderers[(var10 * this.renderChunksTall + var14) * this.renderChunksWide + var6];
               boolean var17 = var16.needsUpdate;
               var16.setPosition(var9, var15, var13);
               if (!var17 && var16.needsUpdate) {
                  this.worldRenderersToUpdate.add(var16);
               }
            }
         }
      }
   }

   public int sortAndRender(EntityLivingBase player, int renderPass, double partialTicks) {
      this.renderViewEntity = player;
      if (Config.method_379()) {
         DynamicLights.update(this);
      }

      Profiler var5 = this.theWorld.theProfiler;
      var5.startSection("sortchunks");
      if (this.worldRenderersToUpdate.size() < 10) {
         byte var6 = 10;

         for (int var7 = 0; var7 < var6; var7++) {
            this.worldRenderersCheckIndex = (this.worldRenderersCheckIndex + 1) % this.worldRenderers.length;
            WorldRenderer var8 = this.worldRenderers[this.worldRenderersCheckIndex];
            if (var8.needsUpdate && !this.worldRenderersToUpdate.contains(var8)) {
               this.worldRenderersToUpdate.add(var8);
            }
         }
      }

      if (this.mc.gameSettings.renderDistanceChunks != this.renderDistanceChunks && !Config.isViewBobbing_2()) {
         this.loadRenderers();
      }

      if (renderPass == 0) {
         this.renderersLoaded = 0;
         this.dummyRenderInt = 0;
         this.renderersBeingClipped = 0;
         this.renderersBeingOccluded = 0;
         this.renderersBeingRendered = 0;
         this.renderersSkippingRenderPass = 0;
      }

      boolean var34 = this.prevChunkSortX != player.chunkCoordX || this.prevChunkSortY != player.chunkCoordY || this.prevChunkSortZ != player.chunkCoordZ;
      if (!var34) {
         double var35 = player.posX - this.prevSortX;
         double var9 = player.posY - this.prevSortY;
         double var11 = player.posZ - this.prevSortZ;
         if (com.cheatbreaker.client.custom.opt.OptHooks.shouldLazyChunkSort(var35, var9, var11)) {
            var34 = false;
         } else {
            var34 = var35 * var35 + var9 * var9 + var11 * var11 > 16.0;
         }
      }

      if (var34) {
         this.prevChunkSortX = player.chunkCoordX;
         this.prevChunkSortY = player.chunkCoordY;
         this.prevChunkSortZ = player.chunkCoordZ;
         this.prevSortX = player.posX;
         this.prevSortY = player.posY;
         this.prevSortZ = player.posZ;
         int var36 = this.renderDistanceChunks_2 * 16;
         double var39 = player.posX - this.prevReposX;
         double var10 = player.posY - this.prevReposY;
         double var12 = player.posZ - this.prevReposZ;
         if (var39 * var39 + var10 * var10 + var12 * var12 > (double)(var36 * var36) + 16.0) {
            this.prevReposX = player.posX;
            this.prevReposY = player.posY;
            this.prevReposZ = player.posZ;
            this.markRenderersForNewPosition(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ));
         }

         EntitySorterFast var14 = new EntitySorterFast(player);
         var14.prepareToSort(this.sortedWorldRenderers, this.countSortedWorldRenderers);
         Arrays.sort(this.sortedWorldRenderers, 0, this.countSortedWorldRenderers, var14);
         if (Config.method_411()) {
            int var15 = (int)player.posX;
            int var16 = (int)player.posZ;
            short var17 = 2000;
            if (Math.abs(var15 - WorldRenderer.globalChunkOffsetX) > 2000 || Math.abs(var16 - WorldRenderer.globalChunkOffsetZ) > 2000) {
               WorldRenderer.globalChunkOffsetX = var15;
               WorldRenderer.globalChunkOffsetZ = var16;
               this.loadRenderers();
            }
         }
      }

      if (Config.method_378()) {
         double var37 = player.posX - this.prevRenderSortX;
         double var41 = player.posY - this.prevRenderSortY;
         double var44 = player.posZ - this.prevRenderSortZ;
         int var13 = Math.min(27, this.countSortedWorldRenderers);
         if (var37 * var37 + var41 * var41 + var44 * var44 > 1.0) {
            this.prevRenderSortX = player.posX;
            this.prevRenderSortY = player.posY;
            this.prevRenderSortZ = player.posZ;

            for (int var46 = 0; var46 < var13; var46++) {
               WorldRenderer var49 = this.sortedWorldRenderers[var46];
               if (var49.vertexState != null && var49.sortDistanceToEntitySquared < 1152.0F) {
                  var49.needVertexStateResort = true;
                  if (this.vertexResortCounter > var46) {
                     this.vertexResortCounter = var46;
                  }
               }
            }
         }

         if (this.vertexResortCounter < var13) {
            while (this.vertexResortCounter < var13) {
               WorldRenderer var47 = this.sortedWorldRenderers[this.vertexResortCounter];
               this.vertexResortCounter++;
               if (var47.needVertexStateResort) {
                  var47.updateRendererSort(player);
                  break;
               }
            }
         }
      }

      RenderHelper.disableStandardItemLighting();
      WrUpdates.preRender(this, player);
      if (this.mc.gameSettings.ofSmoothFps && renderPass == 0) {
         GL11.glFinish();
      }

      boolean var38 = false;
      int var40 = 0;
      int var42;
      if (this.occlusionEnabled && this.mc.gameSettings.advancedOpengl && !this.mc.gameSettings.anaglyph && renderPass == 0) {
         double var43 = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
         double var45 = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
         double var48 = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;
         boolean var50 = false;
         int var51 = Math.min(20, this.countSortedWorldRenderers);
         this.checkOcclusionQueryResult(0, var51, player.posX, player.posY, player.posZ);

         for (int var18 = 0; var18 < var51; var18++) {
            this.sortedWorldRenderers[var18].isVisible = true;
         }

         var5.endStartSection("render");
         var42 = 0 + this.renderSortedRenderers(0, var51, renderPass, partialTicks);
         int var52 = var51;
         int var19 = 0;
         byte var20 = 40;
         int var21 = this.renderChunksWide;

         while (var52 < this.countSortedWorldRenderers) {
            var5.endStartSection("occ");
            int var22 = var52;
            if (var19 < var21) {
               var19++;
            } else {
               var19--;
            }

            var52 += var19 * 40;
            if (var52 <= var22) {
               var52 = var22 + 10;
            }

            if (var52 > this.countSortedWorldRenderers) {
               var52 = this.countSortedWorldRenderers;
            }

            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(3008);
            GL11.glDisable(2912);
            GL11.glColorMask(false, false, false, false);
            GL11.glDepthMask(false);
            var5.startSection("check");
            this.checkOcclusionQueryResult(var22, var52, player.posX, player.posY, player.posZ);
            var5.endSection();
            GL11.glPushMatrix();
            float var23 = 0.0F;
            float var24 = 0.0F;
            float var25 = 0.0F;

            for (int var26 = var22; var26 < var52; var26++) {
               WorldRenderer var27 = this.sortedWorldRenderers[var26];
               if (var27.skipAllRenderPasses()) {
                  var27.isInFrustum = false;
               } else if (var27.isUpdating || var27.isWaitingOnOcclusionQuery_2) {
                  var27.isVisible = true;
               } else if (var27.isInFrustum) {
                  if (Config.isOcclusionFancy() && !var27.isInFrustrumFully) {
                     var27.isVisible = true;
                  } else if (var27.isInFrustum && !var27.isWaitingOnOcclusionQuery) {
                     if (var27.isVisibleFromPosition) {
                        if ((double)(
                              Math.abs((float)(var27.visibleFromX - player.posX))
                                 + Math.abs((float)(var27.visibleFromY - player.posY))
                                 + Math.abs((float)(var27.visibleFromZ - player.posZ))
                           )
                           < 10.0 + (double)var26 / 1000.0) {
                           var27.isVisible = true;
                           continue;
                        }

                        var27.isVisibleFromPosition = false;
                     }

                     float var28 = (float)((double)var27.posXMinus - var43);
                     float var29 = (float)((double)var27.posYMinus - var45);
                     float var30 = (float)((double)var27.posZMinus - var48);
                     float var31 = var28 - var23;
                     float var32 = var29 - var24;
                     float var33 = var30 - var25;
                     if (var31 != 0.0F || var32 != 0.0F || var33 != 0.0F) {
                        GL11.glTranslatef(var31, var32, var33);
                        var23 += var31;
                        var24 += var32;
                        var25 += var33;
                     }

                     var5.startSection("bb");
                     ARBOcclusionQuery.glBeginQueryARB(35092, var27.glOcclusionQuery);
                     var27.callOcclusionQueryList();
                     ARBOcclusionQuery.glEndQueryARB(35092);
                     var5.endSection();
                     var27.isWaitingOnOcclusionQuery = true;
                     var40++;
                  }
               }
            }

            GL11.glPopMatrix();
            if (this.mc.gameSettings.anaglyph) {
               if (EntityRenderer.anaglyphField == 0) {
                  GL11.glColorMask(false, true, true, true);
               } else {
                  GL11.glColorMask(true, false, false, true);
               }
            } else {
               GL11.glColorMask(true, true, true, true);
            }

            GL11.glDepthMask(true);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
            GL11.glEnable(2912);
            var5.endStartSection("render");
            var42 += this.renderSortedRenderers(var22, var52, renderPass, partialTicks);
         }
      } else {
         var5.endStartSection("render");
         var42 = 0 + this.renderSortedRenderers(0, this.countSortedWorldRenderers, renderPass, partialTicks);
      }

      var5.endSection();
      WrUpdates.method_193();
      return var42;
   }

   private void checkOcclusionQueryResult(int startIndex, int endIndex, double px, double py, double pz) {
      for (int var9 = startIndex; var9 < endIndex; var9++) {
         WorldRenderer var10 = this.sortedWorldRenderers[var9];
         if (var10.isWaitingOnOcclusionQuery) {
            ((Buffer)this.occlusionResult).clear();
            ARBOcclusionQuery.glGetQueryObjectuARB(var10.glOcclusionQuery, 34919, this.occlusionResult);
            if (this.occlusionResult.get(0) != 0) {
               var10.isWaitingOnOcclusionQuery = false;
               ((Buffer)this.occlusionResult).clear();
               ARBOcclusionQuery.glGetQueryObjectuARB(var10.glOcclusionQuery, 34918, this.occlusionResult);
               if (!var10.isUpdating && !var10.isWaitingOnOcclusionQuery_2) {
                  boolean var11 = var10.isVisible;
                  var10.isVisible = this.occlusionResult.get(0) > 0;
                  if (var11 && var10.isVisible) {
                     var10.isVisibleFromPosition = true;
                     var10.visibleFromX = px;
                     var10.visibleFromY = py;
                     var10.visibleFromZ = pz;
                  }
               } else {
                  var10.isVisible = true;
               }
            }
         }
      }
   }

   private int renderSortedRenderers(int par1, int par2, int par3, double par4) {
      if (Config.method_411()) {
         return this.renderSortedRenderersFast(par1, par2, par3, par4);
      } else {
         this.glRenderLists.clear();
         int var6 = 0;
         int var7 = par1;
         int var8 = par2;
         byte var9 = 1;
         if (par3 == 1) {
            var7 = this.countSortedWorldRenderers - 1 - par1;
            var8 = this.countSortedWorldRenderers - 1 - par2;
            var9 = -1;
         }

         for (int var10 = var7; var10 != var8; var10 += var9) {
            if (par3 == 0) {
               this.renderersLoaded++;
               if (this.sortedWorldRenderers[var10].skipRenderPass[par3]) {
                  this.renderersSkippingRenderPass++;
               } else if (!this.sortedWorldRenderers[var10].isInFrustum) {
                  this.renderersBeingClipped++;
               } else if (this.occlusionEnabled && !this.sortedWorldRenderers[var10].isVisible) {
                  this.renderersBeingOccluded++;
               } else {
                  this.renderersBeingRendered++;
               }
            }

            if (!this.sortedWorldRenderers[var10].skipRenderPass[par3]
               && this.sortedWorldRenderers[var10].isInFrustum
               && (!this.occlusionEnabled || this.sortedWorldRenderers[var10].isVisible)
               && this.sortedWorldRenderers[var10].getGLCallListForPass(par3) >= 0) {
               this.glRenderLists.add(this.sortedWorldRenderers[var10]);
               var6++;
            }
         }

         if (var6 == 0) {
            return 0;
         } else {
            EntityLivingBase var22 = this.mc.renderViewEntity;
            double var11 = var22.lastTickPosX + (var22.posX - var22.lastTickPosX) * par4;
            double var13 = var22.lastTickPosY + (var22.posY - var22.lastTickPosY) * par4;
            double var15 = var22.lastTickPosZ + (var22.posZ - var22.lastTickPosZ) * par4;
            int var17 = 0;

            for (int var18 = 0; var18 < this.allRenderLists.length; var18++) {
               this.allRenderLists[var18].resetList();
            }

            for (int var23 = 0; var23 < this.glRenderLists.size(); var23++) {
               WorldRenderer var19 = (WorldRenderer)this.glRenderLists.get(var23);
               int var20 = -1;

               for (int var21 = 0; var21 < var17; var21++) {
                  if (this.allRenderLists[var21].rendersChunk(var19.posXMinus, var19.posYMinus, var19.posZMinus)) {
                     var20 = var21;
                  }
               }

               if (var20 < 0) {
                  var20 = var17++;
                  this.allRenderLists[var20].setupRenderList(var19.posXMinus, var19.posYMinus, var19.posZMinus, var11, var13, var15);
               }

               this.allRenderLists[var20].addGLRenderList(var19.getGLCallListForPass(par3));
            }

            if (Config.isFogOff() && this.mc.entityRenderer.fogStandard) {
               GL11.glDisable(2912);
            }

            int var24 = MathHelper.floor_double(var11);
            int var25 = MathHelper.floor_double(var15);
            Arrays.sort(this.allRenderLists, new RenderDistanceSorter(var24 - (var24 & 1023), var25 - (var25 & 1023)));
            this.renderAllRenderLists(par3, par4);
            return var6;
         }
      }
   }

   private int renderSortedRenderersFast(int startIndex, int endIndex, int renderPass, double partialTicks) {
      ((Buffer)this.glListBuffer).clear();
      int var6 = 0;
      boolean var7 = this.mc.gameSettings.showDebugInfo;
      int var8 = startIndex;
      int var9 = endIndex;
      byte var10 = 1;
      if (renderPass == 1) {
         var8 = this.countSortedWorldRenderers - 1 - startIndex;
         var9 = this.countSortedWorldRenderers - 1 - endIndex;
         var10 = -1;
      }

      for (int var11 = var8; var11 != var9; var11 += var10) {
         WorldRenderer var12 = this.sortedWorldRenderers[var11];
         if (var7 && renderPass == 0) {
            this.renderersLoaded++;
            if (var12.skipRenderPass[renderPass]) {
               this.renderersSkippingRenderPass++;
            } else if (!var12.isInFrustum) {
               this.renderersBeingClipped++;
            } else if (this.occlusionEnabled && !var12.isVisible) {
               this.renderersBeingOccluded++;
            } else {
               this.renderersBeingRendered++;
            }
         }

         if (var12.isInFrustum && !var12.skipRenderPass[renderPass] && (!this.occlusionEnabled || var12.isVisible)) {
            int var13 = var12.getGLCallListForPass(renderPass);
            if (var13 >= 0) {
               this.glListBuffer.put(var13);
               var6++;
            }
         }
      }

      if (var6 == 0) {
         return 0;
      } else {
         if (Config.isFogOff() && this.mc.entityRenderer.fogStandard) {
            GL11.glDisable(2912);
         }

         ((Buffer)this.glListBuffer).flip();
         EntityLivingBase var18 = this.mc.renderViewEntity;
         double var19 = var18.lastTickPosX + (var18.posX - var18.lastTickPosX) * partialTicks - (double)WorldRenderer.globalChunkOffsetX;
         double var14 = var18.lastTickPosY + (var18.posY - var18.lastTickPosY) * partialTicks;
         double var16 = var18.lastTickPosZ + (var18.posZ - var18.lastTickPosZ) * partialTicks - (double)WorldRenderer.globalChunkOffsetZ;
         this.mc.entityRenderer.enableLightmap(partialTicks);
         GL11.glTranslatef((float)(-var19), (float)(-var14), (float)(-var16));
         GL11.glCallLists(this.glListBuffer);
         GL11.glTranslatef((float)var19, (float)var14, (float)var16);
         this.mc.entityRenderer.disableLightmap(partialTicks);
         return var6;
      }
   }

   public void renderAllRenderLists(int par1, double par2) {
      this.mc.entityRenderer.enableLightmap(par2);

      for (int var4 = 0; var4 < this.allRenderLists.length; var4++) {
         this.allRenderLists[var4].callLists();
      }

      this.mc.entityRenderer.disableLightmap(par2);
   }

   public void updateClouds() {
      this.cloudTickCounter++;
      if (this.cloudTickCounter % 20 == 0) {
         Iterator<DestroyBlockProgress> iterator = this.damagedBlocks.values().iterator();

         while (iterator.hasNext()) {
            if (this.cloudTickCounter - iterator.next().getCreationCloudUpdateTick() > 400) {
               iterator.remove();
            }
         }
      }
   }

   public void renderSky(float par1) {
      if (com.cheatbreaker.client.custom.opt.OptHooks.disableSky()) return;
      if (this.mc.theWorld.provider.dimensionId == 1) {
         if (!Config.method_398()) {
            return;
         }

         GL11.glDisable(2912);
         GL11.glDisable(3008);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         RenderHelper.disableStandardItemLighting();
         GL11.glDepthMask(false);
         this.renderEngine.bindTexture(locationEndSkyPng);
         Tessellator var2 = Tessellator.instance;

         for (int var3 = 0; var3 < 6; var3++) {
            GL11.glPushMatrix();
            if (var3 == 1) {
               GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 2) {
               GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 3) {
               GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 4) {
               GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var3 == 5) {
               GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            var2.startDrawingQuads();
            var2.setColorOpaque_I(2631720);
            var2.addVertexWithUV(-100.0, -100.0, -100.0, 0.0, 0.0);
            var2.addVertexWithUV(-100.0, -100.0, 100.0, 0.0, 16.0);
            var2.addVertexWithUV(100.0, -100.0, 100.0, 16.0, 16.0);
            var2.addVertexWithUV(100.0, -100.0, -100.0, 16.0, 0.0);
            var2.draw();
            GL11.glPopMatrix();
         }

         GL11.glDepthMask(true);
         GL11.glEnable(3553);
         GL11.glEnable(3008);
      } else if (this.mc.theWorld.provider.isSurfaceWorld()) {
         GL11.glDisable(3553);
         Vec3 var21 = CustomColorizer.getSkyColor(
            this.theWorld.getSkyColor(this.mc.renderViewEntity, par1),
            this.mc.theWorld,
            this.mc.renderViewEntity.posX,
            this.mc.renderViewEntity.posY + 1.0,
            this.mc.renderViewEntity.posZ
         );
         float var22 = (float)var21.xCoord;
         float var4 = (float)var21.yCoord;
         float var5 = (float)var21.zCoord;
         if (this.mc.gameSettings.anaglyph) {
            float var6 = (var22 * 30.0F + var4 * 59.0F + var5 * 11.0F) / 100.0F;
            float var7 = (var22 * 30.0F + var4 * 70.0F) / 100.0F;
            float var8 = (var22 * 30.0F + var5 * 70.0F) / 100.0F;
            var22 = var6;
            var4 = var7;
            var5 = var8;
         }

         GL11.glColor3f(var22, var4, var5);
         Tessellator var23 = Tessellator.instance;
         GL11.glDepthMask(false);
         GL11.glEnable(2912);
         GL11.glColor3f(var22, var4, var5);
         if (Config.method_398()) {
            GL11.glCallList(this.glSkyList);
         }

         GL11.glDisable(2912);
         GL11.glDisable(3008);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         RenderHelper.disableStandardItemLighting();
         float[] var24 = this.theWorld.provider.calcSunriseSunsetColors(this.theWorld.getCelestialAngle(par1), par1);
         if (var24 != null && Config.method_403()) {
            GL11.glDisable(3553);
            GL11.glShadeModel(7425);
            GL11.glPushMatrix();
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(MathHelper.sin(this.theWorld.getCelestialAngleRadians(par1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            float var25 = var24[0];
            float var9 = var24[1];
            float var10 = var24[2];
            if (this.mc.gameSettings.anaglyph) {
               float var11 = (var25 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
               float var12 = (var25 * 30.0F + var9 * 70.0F) / 100.0F;
               float var13 = (var25 * 30.0F + var10 * 70.0F) / 100.0F;
               var25 = var11;
               var9 = var12;
               var10 = var13;
            }

            var23.startDrawing(6);
            var23.setColorRGBA_F(var25, var9, var10, var24[3]);
            var23.addVertex(0.0, 100.0, 0.0);
            byte var29 = 16;
            var23.setColorRGBA_F(var24[0], var24[1], var24[2], 0.0F);

            for (int var31 = 0; var31 <= 16; var31++) {
               float var34 = (float)var31 * (float) Math.PI * 2.0F / 16.0F;
               float var14 = MathHelper.sin(var34);
               float var15 = MathHelper.cos(var34);
               var23.addVertex((double)(var14 * 120.0F), (double)(var15 * 120.0F), (double)(-var15 * 40.0F * var24[3]));
            }

            var23.draw();
            GL11.glPopMatrix();
            GL11.glShadeModel(7424);
         }

         GL11.glEnable(3553);
         OpenGlHelper.glBlendFunc(770, 1, 1, 0);
         GL11.glPushMatrix();
         float var26 = 1.0F - this.theWorld.getRainStrength(par1);
         float var27 = 0.0F;
         float var28 = 0.0F;
         float var30 = 0.0F;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, var26);
         GL11.glTranslatef(0.0F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         CustomSky.renderSky(this.theWorld, this.renderEngine, this.theWorld.getCelestialAngle(par1), var26);
         GL11.glRotatef(this.theWorld.getCelestialAngle(par1) * 360.0F, 1.0F, 0.0F, 0.0F);
         if (Config.method_403()) {
            float var32 = 30.0F;
            this.renderEngine.bindTexture(locationSunPng);
            var23.startDrawingQuads();
            var23.addVertexWithUV(-30.0, 100.0, -30.0, 0.0, 0.0);
            var23.addVertexWithUV(30.0, 100.0, -30.0, 1.0, 0.0);
            var23.addVertexWithUV(30.0, 100.0, 30.0, 1.0, 1.0);
            var23.addVertexWithUV(-30.0, 100.0, 30.0, 0.0, 1.0);
            var23.draw();
            float var35 = 20.0F;
            this.renderEngine.bindTexture(locationMoonPhasesPng);
            int var37 = this.theWorld.getMoonPhase();
            int var38 = var37 % 4;
            int var16 = var37 / 4 % 2;
            float var17 = (float)(var38 + 0) / 4.0F;
            float var18 = (float)(var16 + 0) / 2.0F;
            float var19 = (float)(var38 + 1) / 4.0F;
            float var20 = (float)(var16 + 1) / 2.0F;
            var23.startDrawingQuads();
            var23.addVertexWithUV(-20.0, -100.0, 20.0, (double)var19, (double)var20);
            var23.addVertexWithUV(20.0, -100.0, 20.0, (double)var17, (double)var20);
            var23.addVertexWithUV(20.0, -100.0, -20.0, (double)var17, (double)var18);
            var23.addVertexWithUV(-20.0, -100.0, -20.0, (double)var19, (double)var18);
            var23.draw();
         }

         GL11.glDisable(3553);
         float var33 = this.theWorld.getStarBrightness(par1) * var26;
         if (var33 > 0.0F && Config.method_375() && !CustomSky.hasSkyLayers(this.theWorld)) {
            GL11.glColor4f(var33, var33, var33, var33);
            GL11.glCallList(this.starGLCallList);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3042);
         GL11.glEnable(3008);
         GL11.glEnable(2912);
         GL11.glPopMatrix();
         GL11.glDisable(3553);
         GL11.glColor3f(0.0F, 0.0F, 0.0F);
         double var36 = this.mc.thePlayer.getPosition(par1).yCoord - this.theWorld.getHorizon();
         if (var36 < 0.0) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 12.0F, 0.0F);
            GL11.glCallList(this.glSkyList2);
            GL11.glPopMatrix();
            float var39 = 1.0F;
            float var40 = -((float)(var36 + 65.0));
            float var41 = -1.0F;
            var23.startDrawingQuads();
            var23.setColorRGBA_I(0, 255);
            var23.addVertex(-1.0, (double)var40, 1.0);
            var23.addVertex(1.0, (double)var40, 1.0);
            var23.addVertex(1.0, -1.0, 1.0);
            var23.addVertex(-1.0, -1.0, 1.0);
            var23.addVertex(-1.0, -1.0, -1.0);
            var23.addVertex(1.0, -1.0, -1.0);
            var23.addVertex(1.0, (double)var40, -1.0);
            var23.addVertex(-1.0, (double)var40, -1.0);
            var23.addVertex(1.0, -1.0, -1.0);
            var23.addVertex(1.0, -1.0, 1.0);
            var23.addVertex(1.0, (double)var40, 1.0);
            var23.addVertex(1.0, (double)var40, -1.0);
            var23.addVertex(-1.0, (double)var40, -1.0);
            var23.addVertex(-1.0, (double)var40, 1.0);
            var23.addVertex(-1.0, -1.0, 1.0);
            var23.addVertex(-1.0, -1.0, -1.0);
            var23.addVertex(-1.0, -1.0, -1.0);
            var23.addVertex(-1.0, -1.0, 1.0);
            var23.addVertex(1.0, -1.0, 1.0);
            var23.addVertex(1.0, -1.0, -1.0);
            var23.draw();
         }

         if (this.theWorld.provider.isSkyColored()) {
            GL11.glColor3f(var22 * 0.2F + 0.04F, var4 * 0.2F + 0.04F, var5 * 0.6F + 0.1F);
         } else {
            GL11.glColor3f(var22, var4, var5);
         }

         if (this.mc.gameSettings.renderDistanceChunks <= 4) {
            GL11.glColor3f(this.mc.entityRenderer.field_317, this.mc.entityRenderer.field_318, this.mc.entityRenderer.fogColorBlue);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -((float)(var36 - 16.0)), 0.0F);
         if (Config.method_398()) {
            GL11.glCallList(this.glSkyList2);
         }

         GL11.glPopMatrix();
         GL11.glEnable(3553);
         GL11.glDepthMask(true);
      }
   }

   public void renderClouds(float par1) {
      if (!Config.isCloudsOff() && this.mc.theWorld.provider.isSurfaceWorld()) {
         if (Config.isCloudsFancy()) {
            this.renderCloudsFancy(par1);
         } else {
            par1 = 0.0F;
            GL11.glDisable(2884);
            float var3 = (float)(this.mc.renderViewEntity.lastTickPosY + (this.mc.renderViewEntity.posY - this.mc.renderViewEntity.lastTickPosY) * (double)par1);
            byte var4 = 32;
            byte var5 = 8;
            Tessellator var6 = Tessellator.instance;
            this.renderEngine.bindTexture(locationCloudsPng);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            if (this.isFancyGlListClouds || this.cloudTickCounter >= this.cloudTickCounterGlList + 20) {
               GL11.glNewList(this.worldRenderersCheckIndex_2, 4864);
               Vec3 var7 = this.theWorld.getCloudColour(par1);
               float var8 = (float)var7.xCoord;
               float var9 = (float)var7.yCoord;
               float var10 = (float)var7.zCoord;
               if (this.mc.gameSettings.anaglyph) {
                  float var11 = (var8 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
                  float var12 = (var8 * 30.0F + var9 * 70.0F) / 100.0F;
                  float var13 = (var8 * 30.0F + var10 * 70.0F) / 100.0F;
                  var8 = var11;
                  var9 = var12;
                  var10 = var13;
               }

               float var31 = 4.8828125E-4F;
               double var32 = this.mc.renderViewEntity.prevPosX
                  + (this.mc.renderViewEntity.posX - this.mc.renderViewEntity.prevPosX) * (double)par1
                  + (double)((float)this.cloudTickCounter + par1) * 0.03F;
               double var14 = this.mc.renderViewEntity.prevPosZ + (this.mc.renderViewEntity.posZ - this.mc.renderViewEntity.prevPosZ) * (double)par1;
               int var16 = MathHelper.floor_double(var32 / 2048.0);
               int var17 = MathHelper.floor_double(var14 / 2048.0);
               double var18 = var32 - (double)(var16 * 2048);
               double var20 = var14 - (double)(var17 * 2048);
               float var22 = this.theWorld.provider.getCloudHeight() - var3 + 0.33F + this.mc.gameSettings.ofCloudsHeight * 128.0F;
               float var23 = (float)(var18 * 4.8828125E-4);
               float var24 = (float)(var20 * 4.8828125E-4);
               var6.startDrawingQuads();
               var6.setColorRGBA_F(var8, var9, var10, 0.8F);

               for (int var25 = -256; var25 < 256; var25 += 32) {
                  for (int var26 = -256; var26 < 256; var26 += 32) {
                     var6.addVertexWithUV(
                        (double)(var25 + 0),
                        (double)var22,
                        (double)(var26 + 32),
                        (double)((float)(var25 + 0) * 4.8828125E-4F + var23),
                        (double)((float)(var26 + 32) * 4.8828125E-4F + var24)
                     );
                     var6.addVertexWithUV(
                        (double)(var25 + 32),
                        (double)var22,
                        (double)(var26 + 32),
                        (double)((float)(var25 + 32) * 4.8828125E-4F + var23),
                        (double)((float)(var26 + 32) * 4.8828125E-4F + var24)
                     );
                     var6.addVertexWithUV(
                        (double)(var25 + 32),
                        (double)var22,
                        (double)(var26 + 0),
                        (double)((float)(var25 + 32) * 4.8828125E-4F + var23),
                        (double)((float)(var26 + 0) * 4.8828125E-4F + var24)
                     );
                     var6.addVertexWithUV(
                        (double)(var25 + 0),
                        (double)var22,
                        (double)(var26 + 0),
                        (double)((float)(var25 + 0) * 4.8828125E-4F + var23),
                        (double)((float)(var26 + 0) * 4.8828125E-4F + var24)
                     );
                  }
               }

               var6.draw();
               GL11.glEndList();
               this.isFancyGlListClouds = false;
               this.cloudTickCounterGlList = this.cloudTickCounter;
               this.cloudPlayerX = this.mc.renderViewEntity.prevPosX;
               this.cloudPlayerY = this.mc.renderViewEntity.prevPosY;
               this.cloudPlayerZ = this.mc.renderViewEntity.prevPosZ;
            }

            EntityLivingBase var28 = this.mc.renderViewEntity;
            double var29 = var28.prevPosX + (var28.posX - var28.prevPosX) * (double)par1;
            double var30 = var28.prevPosY + (var28.posY - var28.prevPosY) * (double)par1;
            double var33 = var28.prevPosZ + (var28.posZ - var28.prevPosZ) * (double)par1;
            float var34 = (float)(var29 - this.cloudPlayerX + (double)((float)(this.cloudTickCounter - this.cloudTickCounterGlList) + par1) * 0.03);
            float var15 = (float)(var30 - this.cloudPlayerY);
            float var35 = (float)(var33 - this.cloudPlayerZ);
            GL11.glTranslatef(-var34, -var15, -var35);
            GL11.glCallList(this.worldRenderersCheckIndex_2);
            GL11.glTranslatef(var34, var15, var35);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2884);
         }
      }
   }

   public boolean hasCloudFog(double par1, double par3, double par5, float par7) {
      return false;
   }

   public void renderCloudsFancy(float par1) {
      par1 = 0.0F;
      GL11.glDisable(2884);
      float var3 = (float)(this.mc.renderViewEntity.lastTickPosY + (this.mc.renderViewEntity.posY - this.mc.renderViewEntity.lastTickPosY) * (double)par1);
      Tessellator var4 = Tessellator.instance;
      float var5 = 12.0F;
      float var6 = 4.0F;
      double var7 = (
            this.mc.renderViewEntity.prevPosX
               + (this.mc.renderViewEntity.posX - this.mc.renderViewEntity.prevPosX) * (double)par1
               + (double)((float)this.cloudTickCounter + par1) * 0.03F
         )
         / 12.0;
      double var9 = (this.mc.renderViewEntity.prevPosZ + (this.mc.renderViewEntity.posZ - this.mc.renderViewEntity.prevPosZ) * (double)par1) / 12.0 + 0.33F;
      float var11 = this.theWorld.provider.getCloudHeight() - var3 + 0.33F + this.mc.gameSettings.ofCloudsHeight * 128.0F;
      int var12 = MathHelper.floor_double(var7 / 2048.0);
      int var13 = MathHelper.floor_double(var9 / 2048.0);
      double var14 = var7 - (double)(var12 * 2048);
      double var16 = var9 - (double)(var13 * 2048);
      this.renderEngine.bindTexture(locationCloudsPng);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      if (!this.isFancyGlListClouds || this.cloudTickCounter >= this.cloudTickCounterGlList + 20) {
         GL11.glNewList(this.worldRenderersCheckIndex_2, 4864);
         Vec3 var18 = this.theWorld.getCloudColour(par1);
         float var19 = (float)var18.xCoord;
         float var20 = (float)var18.yCoord;
         float var21 = (float)var18.zCoord;
         if (this.mc.gameSettings.anaglyph) {
            float var22 = (var19 * 30.0F + var20 * 59.0F + var21 * 11.0F) / 100.0F;
            float var23 = (var19 * 30.0F + var20 * 70.0F) / 100.0F;
            float var24 = (var19 * 30.0F + var21 * 70.0F) / 100.0F;
            var19 = var22;
            var20 = var23;
            var21 = var24;
         }

         float var44 = (float)(var14 * 0.0);
         float var45 = (float)(var16 * 0.0);
         float var47 = 0.00390625F;
         float var25 = (float)MathHelper.floor_double(var14) * 0.00390625F;
         float var26 = (float)MathHelper.floor_double(var16) * 0.00390625F;
         float var27 = (float)(var14 - (double)MathHelper.floor_double(var14));
         float var28 = (float)(var16 - (double)MathHelper.floor_double(var16));
         byte var29 = 8;
         byte var30 = 4;
         float var31 = 9.765625E-4F;
         GL11.glScalef(12.0F, 1.0F, 12.0F);

         for (int var32 = 0; var32 < 2; var32++) {
            if (var32 == 0) {
               GL11.glColorMask(false, false, false, false);
            } else if (this.mc.gameSettings.anaglyph) {
               if (EntityRenderer.anaglyphField == 0) {
                  GL11.glColorMask(false, true, true, true);
               } else {
                  GL11.glColorMask(true, false, false, true);
               }
            } else {
               GL11.glColorMask(true, true, true, true);
            }

            for (int var33 = -3; var33 <= 4; var33++) {
               for (int var34 = -3; var34 <= 4; var34++) {
                  var4.startDrawingQuads();
                  float var35 = (float)(var33 * 8);
                  float var36 = (float)(var34 * 8);
                  float var37 = var35 - var27;
                  float var38 = var36 - var28;
                  if (var11 > -5.0F) {
                     var4.setColorRGBA_F(var19 * 0.7F, var20 * 0.7F, var21 * 0.7F, 0.8F);
                     var4.setNormal(0.0F, -1.0F, 0.0F);
                     var4.addVertexWithUV(
                        (double)(var37 + 0.0F),
                        (double)(var11 + 0.0F),
                        (double)(var38 + 8.0F),
                        (double)((var35 + 0.0F) * 0.00390625F + var25),
                        (double)((var36 + 8.0F) * 0.00390625F + var26)
                     );
                     var4.addVertexWithUV(
                        (double)(var37 + 8.0F),
                        (double)(var11 + 0.0F),
                        (double)(var38 + 8.0F),
                        (double)((var35 + 8.0F) * 0.00390625F + var25),
                        (double)((var36 + 8.0F) * 0.00390625F + var26)
                     );
                     var4.addVertexWithUV(
                        (double)(var37 + 8.0F),
                        (double)(var11 + 0.0F),
                        (double)(var38 + 0.0F),
                        (double)((var35 + 8.0F) * 0.00390625F + var25),
                        (double)((var36 + 0.0F) * 0.00390625F + var26)
                     );
                     var4.addVertexWithUV(
                        (double)(var37 + 0.0F),
                        (double)(var11 + 0.0F),
                        (double)(var38 + 0.0F),
                        (double)((var35 + 0.0F) * 0.00390625F + var25),
                        (double)((var36 + 0.0F) * 0.00390625F + var26)
                     );
                  }

                  if (var11 <= 5.0F) {
                     var4.setColorRGBA_F(var19, var20, var21, 0.8F);
                     var4.setNormal(0.0F, 1.0F, 0.0F);
                     var4.addVertexWithUV(
                        (double)(var37 + 0.0F),
                        (double)(var11 + 4.0F - 9.765625E-4F),
                        (double)(var38 + 8.0F),
                        (double)((var35 + 0.0F) * 0.00390625F + var25),
                        (double)((var36 + 8.0F) * 0.00390625F + var26)
                     );
                     var4.addVertexWithUV(
                        (double)(var37 + 8.0F),
                        (double)(var11 + 4.0F - 9.765625E-4F),
                        (double)(var38 + 8.0F),
                        (double)((var35 + 8.0F) * 0.00390625F + var25),
                        (double)((var36 + 8.0F) * 0.00390625F + var26)
                     );
                     var4.addVertexWithUV(
                        (double)(var37 + 8.0F),
                        (double)(var11 + 4.0F - 9.765625E-4F),
                        (double)(var38 + 0.0F),
                        (double)((var35 + 8.0F) * 0.00390625F + var25),
                        (double)((var36 + 0.0F) * 0.00390625F + var26)
                     );
                     var4.addVertexWithUV(
                        (double)(var37 + 0.0F),
                        (double)(var11 + 4.0F - 9.765625E-4F),
                        (double)(var38 + 0.0F),
                        (double)((var35 + 0.0F) * 0.00390625F + var25),
                        (double)((var36 + 0.0F) * 0.00390625F + var26)
                     );
                  }

                  var4.setColorRGBA_F(var19 * 0.9F, var20 * 0.9F, var21 * 0.9F, 0.8F);
                  if (var33 > -1) {
                     var4.setNormal(-1.0F, 0.0F, 0.0F);

                     for (int var39 = 0; var39 < 8; var39++) {
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var39 + 0.0F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + 8.0F),
                           (double)((var35 + (float)var39 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 8.0F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var39 + 0.0F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + 8.0F),
                           (double)((var35 + (float)var39 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 8.0F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var39 + 0.0F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + 0.0F),
                           (double)((var35 + (float)var39 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 0.0F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var39 + 0.0F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + 0.0F),
                           (double)((var35 + (float)var39 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 0.0F) * 0.00390625F + var26)
                        );
                     }
                  }

                  if (var33 <= 1) {
                     var4.setNormal(1.0F, 0.0F, 0.0F);

                     for (int var51 = 0; var51 < 8; var51++) {
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var51 + 1.0F - 9.765625E-4F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + 8.0F),
                           (double)((var35 + (float)var51 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 8.0F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var51 + 1.0F - 9.765625E-4F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + 8.0F),
                           (double)((var35 + (float)var51 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 8.0F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var51 + 1.0F - 9.765625E-4F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + 0.0F),
                           (double)((var35 + (float)var51 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 0.0F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + (float)var51 + 1.0F - 9.765625E-4F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + 0.0F),
                           (double)((var35 + (float)var51 + 0.5F) * 0.00390625F + var25),
                           (double)((var36 + 0.0F) * 0.00390625F + var26)
                        );
                     }
                  }

                  var4.setColorRGBA_F(var19 * 0.8F, var20 * 0.8F, var21 * 0.8F, 0.8F);
                  if (var34 > -1) {
                     var4.setNormal(0.0F, 0.0F, -1.0F);

                     for (int var52 = 0; var52 < 8; var52++) {
                        var4.addVertexWithUV(
                           (double)(var37 + 0.0F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + (float)var52 + 0.0F),
                           (double)((var35 + 0.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var52 + 0.5F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + 8.0F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + (float)var52 + 0.0F),
                           (double)((var35 + 8.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var52 + 0.5F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + 8.0F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + (float)var52 + 0.0F),
                           (double)((var35 + 8.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var52 + 0.5F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + 0.0F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + (float)var52 + 0.0F),
                           (double)((var35 + 0.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var52 + 0.5F) * 0.00390625F + var26)
                        );
                     }
                  }

                  if (var34 <= 1) {
                     var4.setNormal(0.0F, 0.0F, 1.0F);

                     for (int var53 = 0; var53 < 8; var53++) {
                        var4.addVertexWithUV(
                           (double)(var37 + 0.0F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + (float)var53 + 1.0F - 9.765625E-4F),
                           (double)((var35 + 0.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var53 + 0.5F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + 8.0F),
                           (double)(var11 + 4.0F),
                           (double)(var38 + (float)var53 + 1.0F - 9.765625E-4F),
                           (double)((var35 + 8.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var53 + 0.5F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + 8.0F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + (float)var53 + 1.0F - 9.765625E-4F),
                           (double)((var35 + 8.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var53 + 0.5F) * 0.00390625F + var26)
                        );
                        var4.addVertexWithUV(
                           (double)(var37 + 0.0F),
                           (double)(var11 + 0.0F),
                           (double)(var38 + (float)var53 + 1.0F - 9.765625E-4F),
                           (double)((var35 + 0.0F) * 0.00390625F + var25),
                           (double)((var36 + (float)var53 + 0.5F) * 0.00390625F + var26)
                        );
                     }
                  }

                  var4.draw();
               }
            }
         }

         GL11.glEndList();
         this.isFancyGlListClouds = true;
         this.cloudTickCounterGlList = this.cloudTickCounter;
         this.cloudPlayerX = this.mc.renderViewEntity.prevPosX;
         this.cloudPlayerY = this.mc.renderViewEntity.prevPosY;
         this.cloudPlayerZ = this.mc.renderViewEntity.prevPosZ;
      }

      EntityLivingBase var41 = this.mc.renderViewEntity;
      double var42 = var41.prevPosX + (var41.posX - var41.prevPosX) * (double)par1;
      double var43 = var41.prevPosY + (var41.posY - var41.prevPosY) * (double)par1;
      double var46 = var41.prevPosZ + (var41.posZ - var41.prevPosZ) * (double)par1;
      float var48 = (float)(var42 - this.cloudPlayerX + (double)((float)(this.cloudTickCounter - this.cloudTickCounterGlList) + par1) * 0.03);
      float var49 = (float)(var43 - this.cloudPlayerY);
      float var50 = (float)(var46 - this.cloudPlayerZ);
      GL11.glTranslatef(-var48, -var49, -var50);
      GL11.glCallList(this.worldRenderersCheckIndex_2);
      GL11.glTranslatef(var48, var49, var50);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
      GL11.glEnable(2884);
   }

   public boolean updateRenderers(EntityLivingBase entityliving, boolean flag) {
      this.renderViewEntity = entityliving;
      if (WrUpdates.hasWrUpdater()) {
         return WrUpdates.updateRenderers(this, entityliving, flag);
      } else if (this.worldRenderersToUpdate.size() <= 0) {
         return false;
      } else {
         int var3 = 0;
         int var4 = Config.getUpdatesPerFrame();
         if (Config.method_409() && !this.isMoving(entityliving)) {
            var4 *= 3;
         }
         try {
            int cap = com.cheatbreaker.client.custom.opt.OptRegistry.integer("c.chunk_updates_cap", 0);
            if (cap > 0 && var4 > cap) var4 = cap;
         } catch (Throwable ignored) {}

         byte var5 = 4;
         int var6 = 0;
         WorldRenderer var7 = null;
         float var8 = Float.MAX_VALUE;
         int var9 = -1;

         for (int var10 = 0; var10 < this.worldRenderersToUpdate.size(); var10++) {
            WorldRenderer var11 = (WorldRenderer)this.worldRenderersToUpdate.get(var10);
            if (var11 != null) {
               var6++;
               if (!var11.needsUpdate) {
                  this.worldRenderersToUpdate.set(var10, null);
               } else {
                  float var12 = var11.distanceToEntitySquared(entityliving);
                  if (var12 <= 256.0F && this.isActingNow()) {
                     var11.updateRenderer(entityliving);
                     var11.needsUpdate = false;
                     this.worldRenderersToUpdate.set(var10, null);
                     var3++;
                  } else {
                     if (var12 > 256.0F && var3 >= var4) {
                        break;
                     }

                     if (!var11.isInFrustum) {
                        var12 *= 4.0F;
                     }

                     if (var7 == null) {
                        var7 = var11;
                        var8 = var12;
                        var9 = var10;
                     } else if (var12 < var8) {
                        var7 = var11;
                        var8 = var12;
                        var9 = var10;
                     }
                  }
               }
            }
         }

         if (var7 != null) {
            var7.updateRenderer(entityliving);
            var7.needsUpdate = false;
            this.worldRenderersToUpdate.set(var9, null);
            var3++;
            float var15 = var8 / 5.0F;

            for (int var16 = 0; var16 < this.worldRenderersToUpdate.size() && var3 < var4; var16++) {
               WorldRenderer var17 = (WorldRenderer)this.worldRenderersToUpdate.get(var16);
               if (var17 != null) {
                  float var13 = var17.distanceToEntitySquared(entityliving);
                  if (!var17.isInFrustum) {
                     var13 *= 4.0F;
                  }

                  if (Math.abs(var13 - var8) < var15) {
                     var17.updateRenderer(entityliving);
                     var17.needsUpdate = false;
                     this.worldRenderersToUpdate.set(var16, null);
                     var3++;
                  }
               }
            }
         }

         if (var6 == 0) {
            this.worldRenderersToUpdate.clear();
         }

         this.worldRenderersToUpdate.compact();
         return true;
      }
   }

   public void drawBlockDamageTexture(Tessellator par1Tessellator, EntityPlayer par2EntityPlayer, float par3) {
      this.drawBlockDamageTexture(par1Tessellator, par2EntityPlayer, par3);
   }

   public void drawBlockDamageTexture(Tessellator par1Tessellator, EntityLivingBase par2EntityPlayer, float par3) {
      double var4 = par2EntityPlayer.lastTickPosX + (par2EntityPlayer.posX - par2EntityPlayer.lastTickPosX) * (double)par3;
      double var6 = par2EntityPlayer.lastTickPosY + (par2EntityPlayer.posY - par2EntityPlayer.lastTickPosY) * (double)par3;
      double var8 = par2EntityPlayer.lastTickPosZ + (par2EntityPlayer.posZ - par2EntityPlayer.lastTickPosZ) * (double)par3;
      if (!this.damagedBlocks.isEmpty()) {
         OpenGlHelper.glBlendFunc(774, 768, 1, 0);
         this.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
         GL11.glPushMatrix();
         GL11.glPolygonOffset(-3.0F, -3.0F);
         GL11.glEnable(32823);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(3008);
         par1Tessellator.startDrawingQuads();
         par1Tessellator.setTranslation(-var4, -var6, -var8);
         par1Tessellator.disableColor();
         Iterator var10 = this.damagedBlocks.values().iterator();

         while (var10.hasNext()) {
            DestroyBlockProgress var11 = (DestroyBlockProgress)var10.next();
            double var12 = (double)var11.getPartialBlockX() - var4;
            double var14 = (double)var11.getPartialBlockY() - var6;
            double var16 = (double)var11.getPartialBlockZ() - var8;
            if (var12 * var12 + var14 * var14 + var16 * var16 > 1024.0) {
               var10.remove();
            } else {
               Block var18 = this.theWorld.a_(var11.getPartialBlockX(), var11.getPartialBlockY(), var11.getPartialBlockZ());
               if (var18.getMaterial() != Material.air) {
                  this.renderBlocksRg
                     .renderBlockUsingTexture(
                        var18,
                        var11.getPartialBlockX(),
                        var11.getPartialBlockY(),
                        var11.getPartialBlockZ(),
                        this.destroyBlockIcons[var11.getPartialBlockDamage()]
                     );
               }
            }
         }

         par1Tessellator.draw();
         par1Tessellator.setTranslation(0.0, 0.0, 0.0);
         GL11.glDisable(3008);
         GL11.glPolygonOffset(0.0F, 0.0F);
         GL11.glDisable(32823);
         GL11.glEnable(3008);
         GL11.glDepthMask(true);
         GL11.glPopMatrix();
      }
   }

   public void drawSelectionBox(EntityPlayer par1EntityPlayer, MovingObjectPosition par2MovingObjectPosition, int par3, float par4) {
      BlockOverlayModule var5 = ClientRef.cb.getModuleManager().blockOverlayModule;
      int var6 = BlockOverlayModule.outlineColor.getColorValue();
      int var7 = BlockOverlayModule.overlayColor.getColorValue();
      float var8 = (Float)BlockOverlayModule.lineWidth.getValue();
      float var9 = (float)(var6 >> 24 & 0xFF) / 255.0F;
      float var10 = (float)(var6 >> 16 & 0xFF) / 255.0F;
      float var11 = (float)(var6 >> 8 & 0xFF) / 255.0F;
      float var12 = (float)(var6 & 0xFF) / 255.0F;
      float var13 = (float)(var7 >> 24 & 0xFF) / 255.0F;
      float var14 = (float)(var7 >> 16 & 0xFF) / 255.0F;
      float var15 = (float)(var7 >> 8 & 0xFF) / 255.0F;
      float var16 = (float)(var7 & 0xFF) / 255.0F;
      if (par3 == 0 && par2MovingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         if (var5.isIsEditable()) {
            GL11.glLineWidth(var8);
         } else {
            GL11.glLineWidth(2.0F);
         }

         GL11.glDisable(3553);
         GL11.glDepthMask(false);
         float var17 = 0.002F;
         Block var18 = this.theWorld.a_(par2MovingObjectPosition.blockX, par2MovingObjectPosition.blockY, par2MovingObjectPosition.blockZ);
         if (var18.getMaterial() != Material.air) {
            var18.setBlockBoundsBasedOnState(this.theWorld, par2MovingObjectPosition.blockX, par2MovingObjectPosition.blockY, par2MovingObjectPosition.blockZ);
            double var19 = par1EntityPlayer.lastTickPosX + (par1EntityPlayer.posX - par1EntityPlayer.lastTickPosX) * (double)par4;
            double var21 = par1EntityPlayer.lastTickPosY + (par1EntityPlayer.posY - par1EntityPlayer.lastTickPosY) * (double)par4;
            double var23 = par1EntityPlayer.lastTickPosZ + (par1EntityPlayer.posZ - par1EntityPlayer.lastTickPosZ) * (double)par4;
            if (!var5.isIsEditable()) {
               GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
               drawOutlinedBoundingBox(
                  var18.getSelectedBoundingBoxFromPool(
                        this.theWorld, par2MovingObjectPosition.blockX, par2MovingObjectPosition.blockY, par2MovingObjectPosition.blockZ
                     )
                     .expand(0.002F, 0.002F, 0.002F)
                     .getOffsetBoundingBox(-var19, -var21, -var23),
                  -1
               );
            } else if (var18.getMaterial() != Material.plants && var18.getMaterial() != Material.vine || !(Boolean)BlockOverlayModule.hidePlants.getValue()) {
               if (!BlockOverlayModule.outline.getValue().equals("OFF")) {
                  GL11.glColor4f(var10, var11, var12, var9);
                  drawOutlinedBoundingBox(
                     var18.getSelectedBoundingBoxFromPool(
                           this.theWorld, par2MovingObjectPosition.blockX, par2MovingObjectPosition.blockY, par2MovingObjectPosition.blockZ
                        )
                        .expand(0.002F, 0.002F, 0.002F)
                        .getOffsetBoundingBox(-var19, -var21, -var23),
                     -1
                  );
               }

               if (!BlockOverlayModule.overlay.getValue().equals("OFF")) {
                  GL11.glColor4f(var14, var15, var16, var13);
                  getDaFill(
                     var18.getSelectedBoundingBoxFromPool(
                           this.theWorld, par2MovingObjectPosition.blockX, par2MovingObjectPosition.blockY, par2MovingObjectPosition.blockZ
                        )
                        .expand(0.002F, 0.002F, 0.002F)
                        .getOffsetBoundingBox(-var19, -var21, -var23),
                     -1
                  );
               }
            }
         }

         GL11.glDepthMask(true);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
      }
   }

   public static void drawOutlinedBoundingBox(AxisAlignedBB par1, int par2) {
      Tessellator var2 = Tessellator.instance;
      var2.startDrawing(3);
      if (par2 != -1) {
         var2.setColorOpaque_I(par2);
      }

      var2.addVertex(par1.minX, par1.minY, par1.minZ);
      var2.addVertex(par1.maxX, par1.minY, par1.minZ);
      var2.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var2.addVertex(par1.minX, par1.minY, par1.maxZ);
      var2.addVertex(par1.minX, par1.minY, par1.minZ);
      var2.draw();
      var2.startDrawing(3);
      if (par2 != -1) {
         var2.setColorOpaque_I(par2);
      }

      var2.addVertex(par1.minX, par1.maxY, par1.minZ);
      var2.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var2.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var2.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var2.addVertex(par1.minX, par1.maxY, par1.minZ);
      var2.draw();
      var2.startDrawing(1);
      if (par2 != -1) {
         var2.setColorOpaque_I(par2);
      }

      var2.addVertex(par1.minX, par1.minY, par1.minZ);
      var2.addVertex(par1.minX, par1.maxY, par1.minZ);
      var2.addVertex(par1.maxX, par1.minY, par1.minZ);
      var2.addVertex(par1.maxX, par1.maxY, par1.minZ);
      var2.addVertex(par1.maxX, par1.minY, par1.maxZ);
      var2.addVertex(par1.maxX, par1.maxY, par1.maxZ);
      var2.addVertex(par1.minX, par1.minY, par1.maxZ);
      var2.addVertex(par1.minX, par1.maxY, par1.maxZ);
      var2.draw();
   }

   public static void getDaFill(AxisAlignedBB var0, int var1) {
      Tessellator var2 = Tessellator.instance;
      var2.startDrawing(7);
      if (var1 != -1) {
         var2.setColorOpaque_I(var1);
      }

      var2.addVertex(var0.minX, var0.minY, var0.minZ);
      var2.addVertex(var0.minX, var0.maxY, var0.minZ);
      var2.addVertex(var0.maxX, var0.minY, var0.minZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.minZ);
      var2.addVertex(var0.maxX, var0.minY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.minX, var0.minY, var0.maxZ);
      var2.addVertex(var0.minX, var0.maxY, var0.maxZ);
      var2.draw();
      var2.startDrawing(7);
      if (var1 != -1) {
         var2.setColorOpaque_I(var1);
      }

      var2.addVertex(var0.maxX, var0.maxY, var0.minZ);
      var2.addVertex(var0.maxX, var0.minY, var0.minZ);
      var2.addVertex(var0.minX, var0.maxY, var0.minZ);
      var2.addVertex(var0.minX, var0.minY, var0.minZ);
      var2.addVertex(var0.minX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.minX, var0.minY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.minY, var0.maxZ);
      var2.draw();
      var2.startDrawing(7);
      if (var1 != -1) {
         var2.setColorOpaque_I(var1);
      }

      var2.addVertex(var0.minX, var0.maxY, var0.minZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.minZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.minX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.minX, var0.maxY, var0.minZ);
      var2.addVertex(var0.minX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.minZ);
      var2.draw();
      var2.startDrawing(7);
      if (var1 != -1) {
         var2.setColorOpaque_I(var1);
      }

      var2.addVertex(var0.minX, var0.minY, var0.minZ);
      var2.addVertex(var0.maxX, var0.minY, var0.minZ);
      var2.addVertex(var0.maxX, var0.minY, var0.maxZ);
      var2.addVertex(var0.minX, var0.minY, var0.maxZ);
      var2.addVertex(var0.minX, var0.minY, var0.minZ);
      var2.addVertex(var0.minX, var0.minY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.minY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.minY, var0.minZ);
      var2.draw();
      var2.startDrawing(7);
      if (var1 != -1) {
         var2.setColorOpaque_I(var1);
      }

      var2.addVertex(var0.minX, var0.minY, var0.minZ);
      var2.addVertex(var0.minX, var0.maxY, var0.minZ);
      var2.addVertex(var0.minX, var0.minY, var0.maxZ);
      var2.addVertex(var0.minX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.minY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.minY, var0.minZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.minZ);
      var2.draw();
      var2.startDrawing(7);
      if (var1 != -1) {
         var2.setColorOpaque_I(var1);
      }

      var2.addVertex(var0.minX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.minX, var0.minY, var0.maxZ);
      var2.addVertex(var0.minX, var0.maxY, var0.minZ);
      var2.addVertex(var0.minX, var0.minY, var0.minZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.minZ);
      var2.addVertex(var0.maxX, var0.minY, var0.minZ);
      var2.addVertex(var0.maxX, var0.maxY, var0.maxZ);
      var2.addVertex(var0.maxX, var0.minY, var0.maxZ);
      var2.draw();
   }

   public void markBlocksForUpdate(int par1, int par2, int par3, int par4, int par5, int par6) {
      int var7 = MathHelper.bucketInt(par1, 16);
      int var8 = MathHelper.bucketInt(par2, 16);
      int var9 = MathHelper.bucketInt(par3, 16);
      int var10 = MathHelper.bucketInt(par4, 16);
      int var11 = MathHelper.bucketInt(par5, 16);
      int var12 = MathHelper.bucketInt(par6, 16);

      for (int var13 = var7; var13 <= var10; var13++) {
         int var14 = var13 % this.renderChunksWide;
         if (var14 < 0) {
            var14 += this.renderChunksWide;
         }

         for (int var15 = var8; var15 <= var11; var15++) {
            int var16 = var15 % this.renderChunksTall;
            if (var16 < 0) {
               var16 += this.renderChunksTall;
            }

            for (int var17 = var9; var17 <= var12; var17++) {
               int var18 = var17 % this.renderChunksDeep;
               if (var18 < 0) {
                  var18 += this.renderChunksDeep;
               }

               WorldRenderer var19 = this.worldRenderers[(var18 * this.renderChunksTall + var16) * this.renderChunksWide + var14];
               if (var19 != null && !var19.needsUpdate) {
                  this.worldRenderersToUpdate.add(var19);
                  var19.markDirty();
               }
            }
         }
      }
   }

   @Override
   public void markBlockForUpdate(int n, int n2, int n3) {
      this.markBlocksForUpdate(n - 1, n2 - 1, n3 - 1, n + 1, n2 + 1, n3 + 1);
   }

   @Override
   public void markBlockForRenderUpdate(int n, int n2, int n3) {
      this.markBlocksForUpdate(n - 1, n2 - 1, n3 - 1, n + 1, n2 + 1, n3 + 1);
   }

   @Override
   public void markBlockRangeForRenderUpdate(int par1, int par2, int par3, int par4, int par5, int par6) {
      this.markBlocksForUpdate(par1 - 1, par2 - 1, par3 - 1, par4 + 1, par5 + 1, par6 + 1);
   }

   public void clipRenderersByFrustum(ICamera par1ICamera, float par2) {
      boolean var3 = !Config.isFogOff();
      double var4 = (double)(this.renderDistanceChunks * 16 * this.renderDistanceChunks * 16);

      for (int var6 = 0; var6 < this.countSortedWorldRenderers; var6++) {
         WorldRenderer var7 = this.sortedWorldRenderers[var6];
         if (!var7.skipAllRenderPasses()) {
            if (var3 && var7.distanceToEntityXzSq > var4) {
               var7.isInFrustum = false;
            } else {
               var7.updateInFrustum(par1ICamera);
            }
         }
      }
   }

   @Override
   public void playRecord(String par1Str, int par2, int par3, int par4) {
      ChunkCoordinates var5 = new ChunkCoordinates(par2, par3, par4);
      ISound var6 = (ISound)this.mapSoundPositions.get(var5);
      if (var6 != null) {
         this.mc.getSoundHandler().stopSound(var6);
         this.mapSoundPositions.remove(var5);
      }

      if (par1Str != null) {
         ItemRecord var7 = ItemRecord.getRecord(par1Str);
         if (var7 != null) {
            this.mc.ingameGUI.setRecordPlayingMessage(var7.getRecordNameLocal());
         }

         ResourceLocation var8 = null;
         if (var8 == null) {
            var8 = new ResourceLocation(par1Str);
         }

         PositionedSoundRecord var9 = PositionedSoundRecord.createRecordSoundAtPosition(var8, (float)par2, (float)par3, (float)par4);
         this.mapSoundPositions.put(var5, var9);
         this.mc.getSoundHandler().playSound(var9);
      }
   }

   @Override
   public void playSound(String soundName, double x, double y, double z, float volume, float pitch) {
   }

   @Override
   public void playSoundToNearExcept(EntityPlayer par1EntityPlayer, String par2Str, double par3, double par5, double par7, float par9, float par10) {
   }

   @Override
   public void spawnParticle(String par1Str, double par2, double par4, double par6, double par8, double par10, double par12) {
      try {
         this.doSpawnParticle(par1Str, par2, par4, par6, par8, par10, par12);
      } catch (Throwable var17) {
         CrashReport var15 = CrashReport.makeCrashReport(var17, "Exception while adding particle");
         CrashReportCategory var16 = var15.makeCategory("Particle being added");
         var16.addCrashSection("Name", par1Str);
         var16.addCrashSectionCallable("Position", new Callable() {
            public String call() {
               return "";
            }
         });
         throw new ReportedException(var15);
      }
   }

   public EntityFX doSpawnParticle(String par1Str, double par2, double par4, double par6, double par8, double par10, double par12) {
      if (this.mc != null && this.mc.renderViewEntity != null && this.mc.effectRenderer != null) {
         int var14 = this.mc.gameSettings.particleSetting;
         if (var14 == 1 && this.theWorld.rand.nextInt(3) == 0) {
            var14 = 2;
         }

         double var15 = this.mc.renderViewEntity.posX - par2;
         double var17 = this.mc.renderViewEntity.posY - par4;
         double var19 = this.mc.renderViewEntity.posZ - par6;
         Object var21 = null;
         if (par1Str.equals("hugeexplosion")) {
            if (Config.method_391()) {
               this.mc.effectRenderer.addEffect((EntityFX)(var21 = new EntityHugeExplodeFX(this.theWorld, par2, par4, par6, par8, par10, par12)));
            }
         } else if (par1Str.equals("largeexplode")) {
            if (Config.method_391()) {
               this.mc
                  .effectRenderer
                  .addEffect((EntityFX)(var21 = new EntityLargeExplodeFX(this.renderEngine, this.theWorld, par2, par4, par6, par8, par10, par12)));
            }
         } else if (par1Str.equals("fireworksSpark")) {
            this.mc
               .effectRenderer
               .addEffect((EntityFX)(var21 = new EntityFireworkSparkFX(this.theWorld, par2, par4, par6, par8, par10, par12, this.mc.effectRenderer)));
         }

         if (var21 != null) {
            return (EntityFX)var21;
         } else {
            double var22 = 16.0;
            double var24 = 16.0;
            if (par1Str.equals("crit")) {
               var22 = 196.0;
            }

            if (var15 * var15 + var17 * var17 + var19 * var19 > var22 * var22) {
               return null;
            } else if (var14 > 1) {
               return null;
            } else {
               if (par1Str.equals("bubble")) {
                  var21 = new EntityBubbleFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  CustomColorizer.updateWaterFX((EntityFX)var21, this.theWorld);
               } else if (par1Str.equals("suspended")) {
                  if (Config.method_376()) {
                     var21 = new EntitySuspendFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  }
               } else if (par1Str.equals("depthsuspend")) {
                  if (Config.method_413()) {
                     var21 = new EntityAuraFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  }
               } else if (par1Str.equals("townaura")) {
                  var21 = new EntityAuraFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  CustomColorizer.updateMyceliumFX((EntityFX)var21);
               } else if (par1Str.equals("crit")) {
                  var21 = new EntityCritFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("magicCrit")) {
                  var21 = new EntityCritFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  ((EntityFX)var21).setRBGColorF(
                     ((EntityFX)var21).getRedColorF() * 0.3F, ((EntityFX)var21).getGreenColorF() * 0.8F, ((EntityFX)var21).getBlueColorF()
                  );
                  ((EntityFX)var21).nextTextureIndexX();
               } else if (par1Str.equals("smoke")) {
                  if (Config.method_412()) {
                     var21 = new EntitySmokeFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  }
               } else if (par1Str.equals("mobSpell")) {
                  if (Config.method_417()) {
                     var21 = new EntitySpellParticleFX(this.theWorld, par2, par4, par6, 0.0, 0.0, 0.0);
                     ((EntityFX)var21).setRBGColorF((float)par8, (float)par10, (float)par12);
                  }
               } else if (par1Str.equals("mobSpellAmbient")) {
                  if (Config.method_417()) {
                     var21 = new EntitySpellParticleFX(this.theWorld, par2, par4, par6, 0.0, 0.0, 0.0);
                     ((EntityFX)var21).setAlphaF(0.15F);
                     ((EntityFX)var21).setRBGColorF((float)par8, (float)par10, (float)par12);
                  }
               } else if (par1Str.equals("spell")) {
                  if (Config.method_417()) {
                     var21 = new EntitySpellParticleFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  }
               } else if (par1Str.equals("instantSpell")) {
                  if (Config.method_417()) {
                     var21 = new EntitySpellParticleFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                     ((EntitySpellParticleFX)var21).setBaseSpellTextureIndex(144);
                  }
               } else if (par1Str.equals("witchMagic")) {
                  if (Config.method_417()) {
                     var21 = new EntitySpellParticleFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                     ((EntitySpellParticleFX)var21).setBaseSpellTextureIndex(144);
                     float var26 = this.theWorld.rand.nextFloat() * 0.5F + 0.35F;
                     ((EntityFX)var21).setRBGColorF(1.0F * var26, 0.0F * var26, 1.0F * var26);
                  }
               } else if (par1Str.equals("note")) {
                  var21 = new EntityNoteFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("portal")) {
                  if (Config.method_383()) {
                     var21 = new EntityPortalFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                     CustomColorizer.updatePortalFX((EntityFX)var21);
                  }
               } else if (par1Str.equals("enchantmenttable")) {
                  var21 = new EntityEnchantmentTableParticleFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("explode")) {
                  if (Config.method_391()) {
                     var21 = new EntityExplodeFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  }
               } else if (par1Str.equals("flame")) {
                  if (Config.method_381()) {
                     var21 = new EntityFlameFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  }
               } else if (par1Str.equals("lava")) {
                  var21 = new EntityLavaFX(this.theWorld, par2, par4, par6);
               } else if (par1Str.equals("footstep")) {
                  var21 = new EntityFootStepFX(this.renderEngine, this.theWorld, par2, par4, par6);
               } else if (par1Str.equals("splash")) {
                  var21 = new EntitySplashFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  CustomColorizer.updateWaterFX((EntityFX)var21, this.theWorld);
               } else if (par1Str.equals("wake")) {
                  var21 = new EntityFishWakeFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("largesmoke")) {
                  if (Config.method_412()) {
                     var21 = new EntitySmokeFX(this.theWorld, par2, par4, par6, par8, par10, par12, 2.5F);
                  }
               } else if (par1Str.equals("cloud")) {
                  var21 = new EntityCloudFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("reddust")) {
                  if (Config.method_365()) {
                     var21 = new EntityReddustFX(this.theWorld, par2, par4, par6, (float)par8, (float)par10, (float)par12);
                     CustomColorizer.updateReddustFX((EntityFX)var21, this.theWorld, var15, var17, var19);
                  }
               } else if (par1Str.equals("snowballpoof")) {
                  var21 = new EntityBreakingFX(this.theWorld, par2, par4, par6, Items.snowball);
               } else if (par1Str.equals("dripWater")) {
                  if (Config.method_392()) {
                     var21 = new EntityDropParticleFX(this.theWorld, par2, par4, par6, Material.water);
                  }
               } else if (par1Str.equals("dripLava")) {
                  if (Config.method_392()) {
                     var21 = new EntityDropParticleFX(this.theWorld, par2, par4, par6, Material.lava);
                  }
               } else if (par1Str.equals("snowshovel")) {
                  var21 = new EntitySnowShovelFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("slime")) {
                  var21 = new EntityBreakingFX(this.theWorld, par2, par4, par6, Items.slime_ball);
               } else if (par1Str.equals("heart")) {
                  var21 = new EntityHeartFX(this.theWorld, par2, par4, par6, par8, par10, par12);
               } else if (par1Str.equals("angryVillager")) {
                  var21 = new EntityHeartFX(this.theWorld, par2, par4 + 0.5, par6, par8, par10, par12);
                  ((EntityFX)var21).setParticleTextureIndex(81);
                  ((EntityFX)var21).setRBGColorF(1.0F, 1.0F, 1.0F);
               } else if (par1Str.equals("happyVillager")) {
                  var21 = new EntityAuraFX(this.theWorld, par2, par4, par6, par8, par10, par12);
                  ((EntityFX)var21).setParticleTextureIndex(82);
                  ((EntityFX)var21).setRBGColorF(1.0F, 1.0F, 1.0F);
               } else if (par1Str.startsWith("iconcrack_")) {
                  String[] var29 = par1Str.split("_", 3);
                  int var27 = Integer.parseInt(var29[1]);
                  if (var29.length > 2) {
                     var21 = new EntityBreakingFX(this.theWorld, par2, par4, par6, par8, par10, par12, Item.getItemById(var27), Integer.parseInt(var29[2]));
                  } else {
                     var21 = new EntityBreakingFX(this.theWorld, par2, par4, par6, par8, par10, par12, Item.getItemById(var27), 0);
                  }
               } else if (par1Str.startsWith("blockcrack_")) {
                  String[] var30 = par1Str.split("_", 3);
                  Block var32 = Block.getBlockById(Integer.parseInt(var30[1]));
                  int var28 = Integer.parseInt(var30[2]);
                  var21 = new EntityDiggingFX(this.theWorld, par2, par4, par6, par8, par10, par12, var32, var28).applyRenderColor(var28);
               } else if (par1Str.startsWith("blockdust_")) {
                  String[] var31 = par1Str.split("_", 3);
                  Block var33 = Block.getBlockById(Integer.parseInt(var31[1]));
                  int var34 = Integer.parseInt(var31[2]);
                  var21 = new EntityBlockDustFX(this.theWorld, par2, par4, par6, par8, par10, par12, var33, var34).applyRenderColor(var34);
               }

               if (var21 != null) {
                  this.mc.effectRenderer.addEffect((EntityFX)var21);
               }

               return (EntityFX)var21;
            }
         }
      } else {
         return null;
      }
   }

   @Override
   public void onEntityCreate(Entity par1Entity) {
      RandomMobs.entityLoaded(par1Entity, this.theWorld);
      if (Config.method_379()) {
         DynamicLights.entityAdded(par1Entity, this);
      }
   }

   @Override
   public void onEntityDestroy(Entity par1Entity) {
      if (Config.method_379()) {
         DynamicLights.entityRemoved(par1Entity, this);
      }
   }

   public void deleteAllDisplayLists() {
      GLAllocation.deleteDisplayLists(this.glRenderListBase);
      this.displayListAllocator.deleteDisplayLists();
   }

   @Override
   public void broadcastSound(int par1, int par2, int par3, int par4, int par5) {
      Random var6 = this.theWorld.rand;
      switch (par1) {
         case 1013:
         case 1018:
            if (this.mc.renderViewEntity != null) {
               double var7 = (double)par2 - this.mc.renderViewEntity.posX;
               double var9 = (double)par3 - this.mc.renderViewEntity.posY;
               double var11 = (double)par4 - this.mc.renderViewEntity.posZ;
               double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
               double var15 = this.mc.renderViewEntity.posX;
               double var17 = this.mc.renderViewEntity.posY;
               double var19 = this.mc.renderViewEntity.posZ;
               if (var13 > 0.0) {
                  var15 += var7 / var13 * 2.0;
                  var17 += var9 / var13 * 2.0;
                  var19 += var11 / var13 * 2.0;
               }

               if (par1 == 1013) {
                  this.theWorld.playSound(var15, var17, var19, "mob.wither.spawn", 1.0F, 1.0F, false);
               } else if (par1 == 1018) {
                  this.theWorld.playSound(var15, var17, var19, "mob.enderdragon.end", 5.0F, 1.0F, false);
               }
            }
      }
   }

   @Override
   public void playAuxSFX(EntityPlayer par1EntityPlayer, int par2, int par3, int par4, int par5, int par6) {
      label257: {
         Random var7 = this.theWorld.rand;
         switch (par2) {
            case 1000:
               this.theWorld.playSound((double)par3, (double)par4, (double)par5, "random.click", 1.0F, 1.0F, false);
               return;
            case 1001:
               this.theWorld.playSound((double)par3, (double)par4, (double)par5, "random.click", 1.0F, 1.2F, false);
               return;
            case 1002:
               this.theWorld.playSound((double)par3, (double)par4, (double)par5, "random.bow", 1.0F, 1.2F, false);
               return;
            case 1003:
               if (Math.random() < 0.5) {
                  this.theWorld
                     .playSound(
                        (double)par3 + 0.5,
                        (double)par4 + 0.5,
                        (double)par5 + 0.5,
                        "random.door_open",
                        1.0F,
                        this.theWorld.rand.nextFloat() * 0.1F + 0.9F,
                        false
                     );
               } else {
                  this.theWorld
                     .playSound(
                        (double)par3 + 0.5,
                        (double)par4 + 0.5,
                        (double)par5 + 0.5,
                        "random.door_close",
                        1.0F,
                        this.theWorld.rand.nextFloat() * 0.1F + 0.9F,
                        false
                     );
               }

               return;
            case 1004:
               this.theWorld
                  .playSound(
                     (double)((float)par3 + 0.5F),
                     (double)((float)par4 + 0.5F),
                     (double)((float)par5 + 0.5F),
                     "random.fizz",
                     0.5F,
                     2.6F + (var7.nextFloat() - var7.nextFloat()) * 0.8F,
                     false
                  );
               return;
            case 1005:
               if (Item.getItemById(par6) instanceof ItemRecord) {
                  this.theWorld.playRecord("records." + ((ItemRecord)Item.getItemById(par6)).recordName, par3, par4, par5);
               } else {
                  this.theWorld.playRecord((String)null, par3, par4, par5);
               }

               return;
            case 1007:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.ghast.charge",
                     10.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1008:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.ghast.fireball",
                     10.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1009:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.ghast.fireball",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1010:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.zombie.wood",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1011:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.zombie.metal",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1012:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.zombie.woodbreak",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1014:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.wither.shoot",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1015:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.bat.takeoff",
                     0.05F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1016:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.zombie.infect",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1017:
               this.theWorld
                  .playSound(
                     (double)par3 + 0.5,
                     (double)par4 + 0.5,
                     (double)par5 + 0.5,
                     "mob.zombie.unfect",
                     2.0F,
                     (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F,
                     false
                  );
               return;
            case 1020:
               this.theWorld
                  .playSound(
                     (double)((float)par3 + 0.5F),
                     (double)((float)par4 + 0.5F),
                     (double)((float)par5 + 0.5F),
                     "random.anvil_break",
                     1.0F,
                     this.theWorld.rand.nextFloat() * 0.1F + 0.9F,
                     false
                  );
               return;
            case 1021:
               this.theWorld
                  .playSound(
                     (double)((float)par3 + 0.5F),
                     (double)((float)par4 + 0.5F),
                     (double)((float)par5 + 0.5F),
                     "random.anvil_use",
                     1.0F,
                     this.theWorld.rand.nextFloat() * 0.1F + 0.9F,
                     false
                  );
               return;
            case 1022:
               this.theWorld
                  .playSound(
                     (double)((float)par3 + 0.5F),
                     (double)((float)par4 + 0.5F),
                     (double)((float)par5 + 0.5F),
                     "random.anvil_land",
                     0.3F,
                     this.theWorld.rand.nextFloat() * 0.1F + 0.9F,
                     false
                  );
               return;
            case 2000:
               int var36 = par6 % 3 - 1;
               int var39 = par6 / 3 % 3 - 1;
               double var41 = (double)par3 + (double)var36 * 0.6 + 0.5;
               double var45 = (double)par4 + 0.5;
               double var49 = (double)par5 + (double)var39 * 0.6 + 0.5;

               for (int var53 = 0; var53 < 10; var53++) {
                  double var54 = var7.nextDouble() * 0.2 + 0.01;
                  this.spawnParticle(
                     "smoke",
                     var41 + (double)var36 * 0.01 + (var7.nextDouble() - 0.5) * (double)var39 * 0.5,
                     var45 + (var7.nextDouble() - 0.5) * 0.5,
                     var49 + (double)var39 * 0.01 + (var7.nextDouble() - 0.5) * (double)var36 * 0.5,
                     (double)var36 * var54 + var7.nextGaussian() * 0.01,
                     -0.03 + var7.nextGaussian() * 0.01,
                     (double)var39 * var54 + var7.nextGaussian() * 0.01
                  );
               }
            case 2001:
               break;
            case 2002:
               double var35 = (double)par3;
               double var40 = (double)par4;
               double var44 = (double)par5;
               String var48 = "iconcrack_" + Item.getIdFromItem(Items.potionitem) + "_" + par6;

               for (int var51 = 0; var51 < 8; var51++) {
                   this.doSpawnParticle(var48, var35, var40, var44, var7.nextGaussian() * 0.15, var7.nextDouble() * 0.2, var7.nextGaussian() * 0.15);
               }

               int var52 = Items.potionitem.getColorFromDamage(par6);
               float var16 = (float)(var52 >> 16 & 0xFF) / 255.0F;
               float var17 = (float)(var52 >> 8 & 0xFF) / 255.0F;
               float var18 = (float)(var52 >> 0 & 0xFF) / 255.0F;
               String var19 = "spell";
               if (Items.potionitem.isEffectInstant(par6)) {
                  var19 = "instantSpell";
               }

               for (int var20 = 0; var20 < 100; var20++) {
                  double var21 = var7.nextDouble() * 4.0;
                  double var23 = var7.nextDouble() * Math.PI * 2.0;
                  double var25 = Math.cos(var23) * var21;
                  double var27 = 0.01 + var7.nextDouble() * 0.5;
                  double var29 = Math.sin(var23) * var21;
                  EntityFX var31 = this.doSpawnParticle(var19, var35 + var25 * 0.1, var40 + 0.3, var44 + var29 * 0.1, var25, var27, var29);
                  if (var31 != null) {
                     float var32 = 0.75F + var7.nextFloat() * 0.25F;
                     var31.setRBGColorF(var16 * var32, var17 * var32, var18 * var32);
                     var31.multiplyVelocity((float)var21);
                     // ClassicPotRender.registerParticle(var31);
                  }
               }

               this.theWorld
                  .playSound(
                     (double)par3 + 0.5, (double)par4 + 0.5, (double)par5 + 0.5, "game.potion.smash", 1.0F, this.theWorld.rand.nextFloat() * 0.1F + 0.9F, false
                  );
               return;
            case 2003:
               double var33 = (double)par3 + 0.5;
               double var10 = (double)par4;
               double var43 = (double)par5 + 0.5;
               String var47 = "iconcrack_" + Item.getIdFromItem(Items.ender_eye);

               for (int var15 = 0; var15 < 8; var15++) {
                  this.spawnParticle(var47, var33, var10, var43, var7.nextGaussian() * 0.15, var7.nextDouble() * 0.2, var7.nextGaussian() * 0.15);
               }

               for (double var50 = 0.0; var50 < Math.PI * 2; var50 += Math.PI / 20) {
                  this.spawnParticle(
                     "portal", var33 + Math.cos(var50) * 5.0, var10 - 0.4, var43 + Math.sin(var50) * 5.0, Math.cos(var50) * -5.0, 0.0, Math.sin(var50) * -5.0
                  );
                  this.spawnParticle(
                     "portal", var33 + Math.cos(var50) * 5.0, var10 - 0.4, var43 + Math.sin(var50) * 5.0, Math.cos(var50) * -7.0, 0.0, Math.sin(var50) * -7.0
                  );
               }
            case 2004:
               for (int var34 = 0; var34 < 20; var34++) {
                  double var38 = (double)par3 + 0.5 + ((double)this.theWorld.rand.nextFloat() - 0.5) * 2.0;
                  double var42 = (double)par4 + 0.5 + ((double)this.theWorld.rand.nextFloat() - 0.5) * 2.0;
                  double var46 = (double)par5 + 0.5 + ((double)this.theWorld.rand.nextFloat() - 0.5) * 2.0;
                  this.theWorld.spawnParticle("smoke", var38, var42, var46, 0.0, 0.0, 0.0);
                  this.theWorld.spawnParticle("flame", var38, var42, var46, 0.0, 0.0, 0.0);
               }
            case 2005:
               break label257;
            case 2006:
               Block var8 = this.theWorld.a_(par3, par4, par5);
               if (var8.getMaterial() != Material.air) {
                  double var9 = (double)Math.min(0.2F + (float)par6 / 15.0F, 10.0F);
                  if (var9 > 2.5) {
                     var9 = 2.5;
                  }

                  int var11 = (int)(150.0 * var9);

                  for (int var12 = 0; var12 < var11; var12++) {
                     float var13 = MathHelper.randomFloatClamp(var7, 0.0F, (float) (Math.PI * 2));
                     double var14 = (double)MathHelper.randomFloatClamp(var7, 0.75F, 1.0F);
                     this.theWorld
                        .spawnParticle(
                           "blockdust_" + Block.getIdFromBlock(var8) + "_" + this.theWorld.getBlockMetadata(par3, par4, par5),
                           (double)((float)par3 + 0.5F),
                           (double)((float)par4 + 1.0F),
                           (double)((float)par5 + 0.5F),
                           (double)(MathHelper.cos(var13) * 0.2F) * var14 * var14 * (var9 + 0.2),
                           0.2F + var9 / 100.0,
                           (double)(MathHelper.sin(var13) * 0.2F) * var14 * var14 * (var9 + 0.2)
                        );
                  }
               }

               return;
            default:
               return;
         }

         Block var37 = Block.getBlockById(par6 & 4095);
         if (var37.getMaterial() != Material.air) {
            this.mc
               .getSoundHandler()
               .playSound(
                  new PositionedSoundRecord(
                     new ResourceLocation(var37.stepSound.getDigResourcePath()),
                     (var37.stepSound.getVolume() + 1.0F) / 2.0F,
                     var37.stepSound.getFrequency() * 0.8F,
                     (float)par3 + 0.5F,
                     (float)par4 + 0.5F,
                     (float)par5 + 0.5F
                  )
               );
         }

         this.mc.effectRenderer.addBlockDestroyEffects(par3, par4, par5, var37, par6 >> 12 & 0xFF);
         return;
      }

      ItemDye.func_150918_a(this.theWorld, par3, par4, par5, par6);
   }

   @Override
   public void destroyBlockPartially(int par1, int par2, int par3, int par4, int par5) {
      if (par5 >= 0 && par5 < 10) {
         DestroyBlockProgress var6 = (DestroyBlockProgress)this.damagedBlocks.get(par1);
         if (var6 == null || var6.getPartialBlockX() != par2 || var6.getPartialBlockY() != par3 || var6.getPartialBlockZ() != par4) {
            var6 = new DestroyBlockProgress(par1, par2, par3, par4);
            this.damagedBlocks.put(par1, var6);
         }

         var6.setPartialBlockDamage(par5);
         var6.setCloudUpdateTick(this.cloudTickCounter);
      } else {
         this.damagedBlocks.remove(par1);
      }
   }

   public void registerDestroyBlockIcons(IIconRegister par1IconRegister) {
      this.destroyBlockIcons = new IIcon[10];

      for (int var2 = 0; var2 < this.destroyBlockIcons.length; var2++) {
         this.destroyBlockIcons[var2] = par1IconRegister.registerIcon("destroy_stage_" + var2);
      }
   }

   public void setAllRenderersVisible() {
      if (this.worldRenderers != null) {
         for (int i = 0; i < this.worldRenderers.length; i++) {
            this.worldRenderers[i].isVisible = true;
         }
      }
   }

   public boolean isMoving(EntityLivingBase entityliving) {
      if (this.isMovingNow(entityliving)) {
         this.lastMovedTime = System.currentTimeMillis();
         return true;
      } else {
         return System.currentTimeMillis() - this.lastMovedTime < 2000L;
      }
   }

   private boolean isMovingNow(EntityLivingBase entityliving) {
      double var2 = 0.001;
      return entityliving.isSneaking()
         || (double)entityliving.prevSwingProgress > 0.001
         || this.mc.mouseHelper.deltaX != 0
         || this.mc.mouseHelper.deltaY != 0
         || Math.abs(entityliving.posX - entityliving.prevPosX) > 0.001
         || Math.abs(entityliving.posY - entityliving.prevPosY) > 0.001
         || Math.abs(entityliving.posZ - entityliving.prevPosZ) > 0.001;
   }

   public boolean isActing() {
      if (this.isActingNow()) {
         this.lastActionTime = System.currentTimeMillis();
         return true;
      } else {
         return System.currentTimeMillis() - this.lastActionTime < 500L;
      }
   }

   public boolean isActingNow() {
      return Mouse.isButtonDown(0) || Mouse.isButtonDown(1);
   }

   public int renderAllSortedRenderers(int renderPass, double partialTicks) {
      return this.renderSortedRenderers(0, this.countSortedWorldRenderers, renderPass, partialTicks);
   }

   public void updateCapes() {
   }

   public AxisAlignedBB getTileEntityBoundingBox(TileEntity te) {
      if (!te.hasWorldObj()) {
         return AABB_INFINITE;
      } else {
         Block var2 = te.getBlockType();
         if (var2 == Blocks.enchanting_table) {
            return AxisAlignedBB.getBoundingBox(
               (double)te.xCoord, (double)te.yCoord, (double)te.zCoord, (double)(te.xCoord + 1), (double)(te.yCoord + 1), (double)(te.zCoord + 1)
            );
         } else if (var2 != Blocks.chest && var2 != Blocks.trapped_chest) {
            if (var2 != null && var2 != Blocks.beacon) {
               AxisAlignedBB var3 = var2.getCollisionBoundingBoxFromPool(te.getWorld(), te.xCoord, te.yCoord, te.zCoord);
               if (var3 != null) {
                  return var3;
               }
            }

            return AABB_INFINITE;
         } else {
            return AxisAlignedBB.getBoundingBox(
               (double)(te.xCoord - 1), (double)te.yCoord, (double)(te.zCoord - 1), (double)(te.xCoord + 2), (double)(te.yCoord + 2), (double)(te.zCoord + 2)
            );
         }
      }
   }

   public void addToSortedWorldRenderers(WorldRenderer wr) {
      if (!wr.inSortedWorldRenderers) {
         int var2 = this.countSortedWorldRenderers;
         wr.updateDistanceToEntitySquared(this.renderViewEntity);
         float var3 = wr.sortDistanceToEntitySquared;
         if (this.countSortedWorldRenderers > 0) {
            int var4 = 0;
            int var5 = this.countSortedWorldRenderers - 1;
            int var6 = (var4 + var5) / 2;

            while (var4 <= var5) {
               var6 = (var4 + var5) / 2;
               if (var3 < this.sortedWorldRenderers[var6].sortDistanceToEntitySquared) {
                  var5 = var6 - 1;
               } else {
                  var4 = var6 + 1;
               }
            }

            if (var4 > var6) {
               var2 = var6 + 1;
            } else {
               var2 = var6;
            }
         }

         int var7 = this.countSortedWorldRenderers - var2;
         if (var7 > 0) {
            System.arraycopy(this.sortedWorldRenderers, var2, this.sortedWorldRenderers, var2 + 1, var7);
         }

         this.sortedWorldRenderers[var2] = wr;
         wr.inSortedWorldRenderers = true;
         this.countSortedWorldRenderers++;
      }
   }

   public int getCountRenderers() {
      return this.renderersLoaded;
   }

   public int getCountActiveRenderers() {
      return this.renderersBeingRendered;
   }

   public int getCountEntitiesRendered() {
      return this.countEntitiesRendered;
   }

   public int getCountTileEntitiesRendered() {
      return this.renderEntitiesStartupCounter_2;
   }
}
