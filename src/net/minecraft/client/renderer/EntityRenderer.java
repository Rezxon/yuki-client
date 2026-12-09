package net.minecraft.client.renderer;

import com.cheatbreaker.client.custom.HurtCamModule;
import com.cheatbreaker.client.custom.PerfTweaks;
import com.cheatbreaker.client.event.type.RenderWorldEvent;
import com.cheatbreaker.client.module.type.MotionBlurModule;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.PerspectiveHandler;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityRainFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.src.Config;
import net.minecraft.src.CustomColorizer;
import net.minecraft.src.ItemRendererOF;
import net.minecraft.src.RandomMobs;
import net.minecraft.src.RenderPlayerOF;
import net.minecraft.src.TextureUtils;
import net.minecraft.src.WrUpdates;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseFilter;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.GLU;
import org.lwjgl.util.glu.Project;

public class EntityRenderer implements IResourceManagerReloadListener {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation resourceLocation = new ResourceLocation("textures/environment/rain.png");
   private static final ResourceLocation resourceLocation2 = new ResourceLocation("textures/environment/snow.png");
   public static boolean anaglyphEnable;
   public static int anaglyphField;
   private static int field_298 = "7Hqvhj".length() * "raXIoG4y".length() * 2;
   private Minecraft mc;
   private float farPlaneDistance;
   public ItemRenderer itemRenderer;
   private final MapItemRenderer theMapItemRenderer;
   private int debugViewDirection;
   private Entity pointedEntity;
   private MouseFilter mouseFilter = new MouseFilter();
   private MouseFilter mouseFilter2 = new MouseFilter();
   private MouseFilter mouseFilter3 = new MouseFilter();
   private MouseFilter mouseFilter4 = new MouseFilter();
   private MouseFilter mouseFilter5 = new MouseFilter();
   private MouseFilter mouseFilter6 = new MouseFilter();
   private float thirdPersonDistance = 4.0F;
   private float thirdPersonDistanceTemp = 4.0F;
   private float field_305;
   private float field_306;
   private float field_307;
   private float field_308;
   private float field_309;
   private float field_310;
   private float field_311;
   private float field_312;
   private float smoothCamPartialTicks;
   private float debugCamFOV;
   private float prevDebugCamFOV;
   private float debugCamPitch;
   private float prevDebugCamPitch;
   private float chunkLoadTimer = 0.0F;
   private final DynamicTexture lightmapTexture;
   private final int[] lightmapColors;
   private final ResourceLocation locationLightMap;
   private float fovModifierHand;
   private float fovModifierHandPrev;
   private float fovMultiplierTemp;
   private float bossColorModifier;
   private float bossColorModifierPrev;
   private boolean cloudFog;
   private final IResourceManager resourceManager;
   public ShaderGroup theShaderGroup;
   private static final ResourceLocation[] shaderResourceLocations = new ResourceLocation[]{
      new ResourceLocation("shaders/post/notch.json"),
      new ResourceLocation("shaders/post/fxaa.json"),
      new ResourceLocation("shaders/post/art.json"),
      new ResourceLocation("shaders/post/bumpy.json"),
      new ResourceLocation("shaders/post/blobs2.json"),
      new ResourceLocation("shaders/post/pencil.json"),
      new ResourceLocation("shaders/post/color_convolve.json"),
      new ResourceLocation("shaders/post/deconverge.json"),
      new ResourceLocation("shaders/post/flip.json"),
      new ResourceLocation("shaders/post/invert.json"),
      new ResourceLocation("shaders/post/ntsc.json"),
      new ResourceLocation("shaders/post/outline.json"),
      new ResourceLocation("shaders/post/phosphor.json"),
      new ResourceLocation("shaders/post/scan_pincushion.json"),
      new ResourceLocation("shaders/post/sobel.json"),
      new ResourceLocation("shaders/post/bits.json"),
      new ResourceLocation("shaders/post/desaturate.json"),
      new ResourceLocation("shaders/post/green.json"),
      new ResourceLocation("shaders/post/blur.json"),
      new ResourceLocation("shaders/post/wobble.json"),
      new ResourceLocation("shaders/post/blobs.json"),
      new ResourceLocation("shaders/post/antialias.json")
   };
   private static final ResourceLocation animBlur = new ResourceLocation("shaders/post/animblur.json");
   private static final ResourceLocation fadeBlur = new ResourceLocation("shaders/post/fade_in_blur.json");
   private static final ResourceLocation resourceLocation3 = new ResourceLocation("shaders/post/motionblur.json");
   private static final ResourceLocation lunarMotionBlurResource = new ResourceLocation("shaders/post/lunar_motionblur.json");
   public static final int shaderCount = shaderResourceLocations.length;
   private int rendererUpdateCount;
   private double cameraZoom;
   private double cameraYaw;
   private double cameraPitch;
   private long prevFrameTime;
   private long renderEndNanoTime;
   private long chunkUpdateCostNanos = 1000000L;
   /** Client-thread timestamp of the last chunk-update pass; read by the frame pacer. */
   public static long chunkLoopEndNanos;
   private boolean cloudFog_2;
   public float torchFlickerX;
   public float field_314;
   public float field_315;
   public float field_316;
   private Random random;
   private int shaderIndex;
   public float[] rainXCoords;
   public float[] rainYCoords;
   public FloatBuffer fogColorBuffer;
   public float field_317;
   public float field_318;
   public float fogColorBlue;
   private float fogColor2;
   private float fogColor1;
   public int rainSoundCounter;
   private boolean lightmapUpdateNeeded = false;
   private World updatedWorld = null;
   private boolean showDebugInfo = false;
   public boolean fogStandard = false;
   private long lastServerTime = 0L;
   private int lastServerTicks = 0;
   private int serverWaitTime = 0;
   private int serverWaitTimeCurrent = 0;
   private float field_319 = 0.0F;
   private float field_320 = 0.0F;
   public long[] longArray = new long[512];
   public long[] longArray2 = new long[512];
   public long[] longArray3 = new long[512];
   public long[] longArray4 = new long[512];
   public int debugViewDirection_2 = 0;
   public long prevFrameTimeNano = -1L;
   private boolean lastShowDebugInfo = false;
   private boolean showExtendedDebugInfo = false;
   private long lastErrorCheckTimeMs = 0L;

   public EntityRenderer(Minecraft par1, IResourceManager par2) {
      this.rendererUpdateCount = shaderCount;
      this.cameraZoom = 1.0;
      this.prevFrameTime = Minecraft.getSystemTime();
      this.random = new Random();
      this.fogColorBuffer = GLAllocation.createDirectFloatBuffer(16);
      this.mc = par1;
      this.resourceManager = par2;
      this.theMapItemRenderer = new MapItemRenderer(par1.getTextureManager());
      this.itemRenderer = new ItemRenderer(par1);
      this.lightmapTexture = new DynamicTexture(16, 16);
      this.locationLightMap = par1.getTextureManager().getDynamicTextureLocation("lightMap", this.lightmapTexture);
      this.lightmapColors = this.lightmapTexture.getTextureData();
      this.theShaderGroup = null;
   }

   public boolean isShaderActive() {
      return OpenGlHelper.shadersSupported && this.theShaderGroup != null;
   }

   public void method_143() {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      this.theShaderGroup = null;
      this.rendererUpdateCount = shaderCount;
   }

   public void method_142() {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      this.theShaderGroup = null;
      this.rendererUpdateCount = shaderCount;
   }

   public void activateNextShader() {
      if (OpenGlHelper.isFramebufferEnabled() && OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         this.rendererUpdateCount = (this.rendererUpdateCount + 1) % (shaderResourceLocations.length + 1);
         if (this.rendererUpdateCount != shaderCount) {
            try {
               logger.info("Selecting effect " + shaderResourceLocations[this.rendererUpdateCount]);
               (this.theShaderGroup = new ShaderGroup(
                     this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), shaderResourceLocations[this.rendererUpdateCount]
                  ))
                  .createBindFramebuffers(this.mc.field_739, this.mc.field_740);
            } catch (IOException var2) {
               logger.warn("Failed to load shader: " + shaderResourceLocations[this.rendererUpdateCount], var2);
               this.rendererUpdateCount = shaderCount;
            } catch (JsonSyntaxException var3) {
               logger.warn("Failed to load shader: " + shaderResourceLocations[this.rendererUpdateCount], var3);
               this.rendererUpdateCount = shaderCount;
            }
         } else {
            this.theShaderGroup = null;
            logger.info("No effect selected");
         }
      }
   }

   public void method_139() {
      if (OpenGlHelper.isFramebufferEnabled() && OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         try {
            (this.theShaderGroup = new ShaderGroup(this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), animBlur))
               .createBindFramebuffers(this.mc.field_739, this.mc.field_740);
         } catch (Exception var2) {
         }
      }
   }

   public void method_141() {
      if (OpenGlHelper.isFramebufferEnabled() && OpenGlHelper.shadersSupported) {
         if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
         }

         try {
            if ((Boolean)MotionBlurModule.oldBlur.getValue()) {
               (this.theShaderGroup = new ShaderGroup(this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), resourceLocation3))
                  .createBindFramebuffers(this.mc.field_739, this.mc.field_740);
            } else {
               (this.theShaderGroup = new ShaderGroup(this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), lunarMotionBlurResource))
                  .createBindFramebuffers(this.mc.field_739, this.mc.field_740);
            }
         } catch (Exception var2) {
         }
      }
   }

   @Override
   public void onResourceManagerReload(IResourceManager par1ResourceManager) {
      if (this.theShaderGroup != null) {
         this.theShaderGroup.deleteShaderGroup();
      }

      if (this.rendererUpdateCount != shaderCount) {
         try {
            (this.theShaderGroup = new ShaderGroup(
                  this.mc.getTextureManager(), par1ResourceManager, this.mc.getFramebuffer(), shaderResourceLocations[this.rendererUpdateCount]
               ))
               .createBindFramebuffers(this.mc.field_739, this.mc.field_740);
         } catch (IOException var3) {
            logger.warn("Failed to load shader: " + shaderResourceLocations[this.rendererUpdateCount], var3);
            this.rendererUpdateCount = shaderCount;
         }
      }
   }

   public void updateRenderer() {
      if (OpenGlHelper.shadersSupported && ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
         ShaderLinkHelper.setNewStaticShaderLinkHelper();
      }

      this.updateFovModifierHand();
      this.updateTorchFlicker();
      this.fogColor2 = this.fogColor1;
      this.thirdPersonDistanceTemp = this.thirdPersonDistance;
      this.field_306 = this.field_305;
      this.field_308 = this.field_307;
      this.prevDebugCamFOV = this.debugCamFOV;
      this.prevDebugCamPitch = this.debugCamPitch;
      if (this.mc.gameSettings.smoothCamera) {
         float var1 = this.mc.gameSettings.mouseSensitivity * 2.2222223F * 0.27F + 0.2F;
         float var2 = var1 * var1 * var1 * 8.0F;
         this.field_311 = this.mouseFilter.smooth(this.field_309, 0.05F * var2);
         this.field_312 = this.mouseFilter2.smooth(this.field_310, 0.05F * var2);
         this.smoothCamPartialTicks = 0.0F;
         this.field_309 = 0.0F;
         this.field_310 = 0.0F;
      }

      if (this.mc.renderViewEntity == null) {
         this.mc.renderViewEntity = this.mc.thePlayer;
      }

      float var1 = this.mc
         .theWorld
         .getLightBrightness(
            MathHelper.floor_double(this.mc.renderViewEntity.posX),
            MathHelper.floor_double(this.mc.renderViewEntity.posY),
            MathHelper.floor_double(this.mc.renderViewEntity.posZ)
         );
      float var2 = (float)this.mc.gameSettings.renderDistanceChunks / 16.0F;
      float var3 = var1 * (1.0F - var2) + var2;
      this.fogColor1 = this.fogColor1 + (var3 - this.fogColor1) * 0.11395349F * 0.877551F;
      this.debugViewDirection++;
      this.itemRenderer.updateEquippedItem();
      this.addRainParticles();
      this.bossColorModifierPrev = this.bossColorModifier;
      if (BossStatus.hasColorModifier) {
         this.bossColorModifier += 0.05F;
         if (this.bossColorModifier > 1.0F) {
            this.bossColorModifier = 1.0F;
         }

         BossStatus.hasColorModifier = false;
      } else if (this.bossColorModifier > 0.0F) {
         this.bossColorModifier -= 0.0125F;
      }
   }

   public ShaderGroup getShaderGroup() {
      return this.theShaderGroup;
   }

   public void updateShaderGroupSize(int par1, int par2) {
      if (OpenGlHelper.shadersSupported && this.theShaderGroup != null) {
         this.theShaderGroup.createBindFramebuffers(par1, par2);
      }
   }

   public void getMouseOver(float par1) {
      if (this.mc.renderViewEntity != null && this.mc.theWorld != null) {
         this.mc.pointedEntity = null;
         double var2 = (double)this.mc.playerController.getBlockReachDistance();
         this.mc.objectMouseOver = this.mc.renderViewEntity.rayTrace(var2, par1);
         double var4 = var2;
         Vec3 var6 = this.mc.renderViewEntity.getPosition(par1);
         if (this.mc.playerController.method_514()) {
            var2 = (double)(field_298 >> 4);
            var4 = (double)(field_298 >> 4);
         } else {
            if (var2 > (double)(field_298 >> 5)) {
               var4 = (double)(field_298 >> 5);
            }

            var2 = var4;
         }

         if (this.mc.objectMouseOver != null) {
            var4 = this.mc.objectMouseOver.hitVec.distanceTo(var6);
         }

         Vec3 var7 = this.mc.renderViewEntity.getLook(par1);
         Vec3 var8 = var6.addVector(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2);
         this.pointedEntity = null;
         Vec3 var9 = null;
         float var10 = 1.0F;
         List var11 = this.mc
            .theWorld
            .getEntitiesWithinAABBExcludingEntity(
               this.mc.renderViewEntity,
               this.mc.renderViewEntity.boundingBox.addCoord(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2).expand(1.0, 1.0, 1.0)
            );
         double var12 = var4;

         for (int var14 = 0; var14 < var11.size(); var14++) {
            Entity var15 = (Entity)var11.get(var14);
            if (var15.canBeCollidedWith()) {
               float var16 = var15.getCollisionBorderSize();
               AxisAlignedBB var17 = var15.boundingBox.expand((double)var16, (double)var16, (double)var16);
               MovingObjectPosition var18 = var17.calculateIntercept(var6, var8);
               if (var17.isVecInside(var6)) {
                  if (0.0 < var12 || var12 == 0.0) {
                     this.pointedEntity = var15;
                     var9 = var18 == null ? var6 : var18.hitVec;
                     var12 = 0.0;
                  }
               } else if (var18 != null) {
                  double var19 = var6.distanceTo(var18.hitVec);
                  if (var19 < var12 || var12 == 0.0) {
                     boolean var21 = false;
                     if (var15 == this.mc.renderViewEntity.ridingEntity) {
                        if (var12 == 0.0) {
                           this.pointedEntity = var15;
                           var9 = var18.hitVec;
                        }
                     } else {
                        this.pointedEntity = var15;
                        var9 = var18.hitVec;
                        var12 = var19;
                     }
                  }
               }
            }
         }

         if (this.pointedEntity != null && (var12 < var4 || this.mc.objectMouseOver == null)) {
            this.mc.objectMouseOver = new MovingObjectPosition(this.pointedEntity, var9);
            if (this.pointedEntity instanceof EntityLivingBase || this.pointedEntity instanceof EntityItemFrame) {
               this.mc.pointedEntity = this.pointedEntity;
            }
         }
      }
   }

   private void updateFovModifierHand() {
      if (this.mc.renderViewEntity instanceof EntityPlayerSP) {
         EntityPlayerSP var1 = (EntityPlayerSP)this.mc.renderViewEntity;
         this.fovMultiplierTemp = var1.getFOVMultiplier();
      } else {
         this.fovMultiplierTemp = this.mc.thePlayer.getFOVMultiplier();
      }

      this.fovModifierHandPrev = this.fovModifierHand;
      this.fovModifierHand = this.fovModifierHand + (this.fovMultiplierTemp - this.fovModifierHand) * 0.18023255F * 2.7741935F;
      if (this.fovModifierHand > 1.5F) {
         this.fovModifierHand = 1.5F;
      }

      if (this.fovModifierHand < 0.1F) {
         this.fovModifierHand = 0.1F;
      }
   }

   private float getFOVModifier(float par1, boolean par2) {
      if (this.rainSoundCounter > 0) {
         return 90.0F;
      } else {
         EntityLivingBase var3 = this.mc.renderViewEntity;
         float var4 = 70.0F;
         if (par2) {
            var4 = this.mc.gameSettings.fovSetting;
            if (Config.method_384()) {
               var4 *= this.fovModifierHandPrev + (this.fovModifierHand - this.fovModifierHandPrev) * par1;
            }
         }

         boolean var5 = false;
         if (this.mc.currentScreen == null) {
            if (this.mc.gameSettings.ofKeyBindZoom.getKeyCode() < 0) {
               var5 = Mouse.isButtonDown(this.mc.gameSettings.ofKeyBindZoom.getKeyCode() + 100);
            } else {
               var5 = Keyboard.isKeyDown(this.mc.gameSettings.ofKeyBindZoom.getKeyCode());
            }
         }

         if (var5) {
            if (!Config.zoomMode) {
               Config.zoomMode = true;
               this.mc.gameSettings.smoothCamera = true;
            }

            if (Config.zoomMode) {
               var4 /= 4.0F;
            }
         } else if (Config.zoomMode) {
            Config.zoomMode = false;
            this.mc.gameSettings.smoothCamera = false;
            this.mouseFilter = new MouseFilter();
            this.mouseFilter2 = new MouseFilter();
         }

         if (var3.getHealth() <= 0.0F) {
            float var6 = (float)var3.deathTime + par1;
            var4 /= (1.0F - 500.0F / (var6 + 500.0F)) * 2.0F + 1.0F;
         }

         Block var7 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var3, par1);
         if (var7.getMaterial() == Material.water) {
            var4 = var4 * 60.0F / 70.0F;
         }

         return var4 + this.prevDebugCamFOV + (this.debugCamFOV - this.prevDebugCamFOV) * par1;
      }
   }

   private void hurtCameraEffect(float par1) {
      EntityLivingBase var2 = this.mc.renderViewEntity;
      if (var2 == null) {
         return;
      }

      float var3 = (float)var2.hurtTime - par1;
      if (var2.getHealth() <= 0.0F) {
         float var4 = (float)var2.deathTime + par1;
         GL11.glRotatef(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
      }

      if (var3 >= 0.0F) {
         float varMaxHurt = (float)var2.maxHurtTime;
         if (varMaxHurt <= 0.0F) {
            varMaxHurt = 10.0F;
         }

         var3 /= varMaxHurt;
         if (var3 > 1.0F) {
            var3 = 1.0F;
         } else if (var3 < 0.0F) {
            var3 = 0.0F;
         }

         float varSin = MathHelper.sin(var3 * var3 * var3 * var3 * 4.611111F * 0.6813093F);
         float var7 = var2.attackedAtYaw;
         float varStrength = HurtCamModule.getStrength();
         if (Float.isNaN(varStrength) || Float.isInfinite(varStrength)) {
            varStrength = 14.0F;
         }

         float varRot = -varSin * varStrength;
         if (Float.isNaN(varRot) || Float.isInfinite(varRot)) {
            varRot = 0.0F;
         }

         GL11.glRotatef(-var7, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(varRot, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(var7, 0.0F, 1.0F, 0.0F);
      }
   }

   private void setupViewBobbing(float par1) {
      if (this.mc.renderViewEntity instanceof EntityPlayer) {
         EntityPlayer var2 = (EntityPlayer)this.mc.renderViewEntity;
         float var3 = var2.distanceWalkedModified - var2.prevDistanceWalkedModified;
         float var4 = -(var2.distanceWalkedModified + var3 * par1);
         float var5 = var2.cameraYaw + (var2.prevCameraYaw - var2.cameraYaw) * par1;
         float var6 = var2.prevCameraPitch + (var2.cameraPitch - var2.prevCameraPitch) * par1;
         GL11.glTranslatef(
            MathHelper.sin(var4 * (float) Math.PI) * var5 * 0.5F * (Float)ClientRef.cb.getGlobalSettings().bobbingIntensity.getValue(),
            -Math.abs(
               MathHelper.cos(var4 * (float) (Math.PI * 12.0 / 5.0) * 0.41666666F) * var5 * (Float)ClientRef.cb.getGlobalSettings().bobbingIntensity.getValue()
            ),
            0.0F
         );
         GL11.glRotatef(
            MathHelper.sin(var4 * (float) Math.PI) * var5 * 3.0F * (Float)ClientRef.cb.getGlobalSettings().bobbingIntensity.getValue(), 0.0F, 0.0F, 1.0F
         );
         GL11.glRotatef(
            Math.abs(MathHelper.cos(var4 * (float) Math.PI - 0.2F) * var5) * 5.0F * (Float)ClientRef.cb.getGlobalSettings().bobbingIntensity.getValue(),
            1.0F,
            0.0F,
            0.0F
         );
         GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
      }
   }

   private void method_140(float var1) {
      PerspectiveHandler var2 = ClientRef.cb.getModuleManager().perspectiveHandler;
      EntityLivingBase var3 = this.mc.renderViewEntity;
      float var4 = var3.yOffset - 1.62F;
      double var5 = var3.prevPosX + (var3.posX - var3.prevPosX) * (double)var1;
      double var6 = var3.prevPosY + (var3.posY - var3.prevPosY) * (double)var1 - (double)var4;
      double var7 = var3.prevPosZ + (var3.posZ - var3.prevPosZ) * (double)var1;
      GL11.glRotatef(this.prevDebugCamPitch + (this.debugCamPitch - this.prevDebugCamPitch) * var1, 0.0F, 0.0F, 1.0F);
      if (var3.isPlayerSleeping()) {
         var4++;
         GL11.glTranslatef(0.0F, 0.3F, 0.0F);
         if (!this.mc.gameSettings.debugCamEnable) {
            Block var8 = this.mc.theWorld.a_(MathHelper.floor_double(var3.posX), MathHelper.floor_double(var3.posY), MathHelper.floor_double(var3.posZ));
            if (var8 == Blocks.bed) {
               int var9 = this.mc
                  .theWorld
                  .getBlockMetadata(MathHelper.floor_double(var3.posX), MathHelper.floor_double(var3.posY), MathHelper.floor_double(var3.posZ));
               int var10 = var9 & 3;
               GL11.glRotatef((float)(var10 * 90), 0.0F, 1.0F, 0.0F);
            }

            GL11.glRotatef(var2.field_914 + (var2.field_913 - var2.field_914) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
            GL11.glRotatef(var2.field_916 + (var2.field_915 - var2.field_916) * var1, -1.0F, 0.0F, 0.0F);
         }
      } else if (this.mc.gameSettings.thirdPersonView > 0) {
         double var11 = (double)(this.thirdPersonDistanceTemp + (this.thirdPersonDistance - this.thirdPersonDistanceTemp) * var1);
         if (this.mc.gameSettings.debugCamEnable) {
            float var12 = this.field_306 + (this.field_305 - this.field_306) * var1;
            float var13 = this.field_308 + (this.field_307 - this.field_308) * var1;
            GL11.glTranslatef(0.0F, 0.0F, (float)(-var11));
            GL11.glRotatef(var13, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
         } else {
            float var12 = var2.field_913;
            float var13 = var2.field_915;
            if (this.mc.gameSettings.thirdPersonView == 2) {
               var13 += 180.0F;
            }

            double var14 = (double)(-MathHelper.sin(var12 / 180.0F * 1.4545455F * 2.1598449F) * MathHelper.cos(var13 / 180.0F * 15.315265F * 0.20512821F))
               * var11;
            double var15 = (double)(MathHelper.cos(var12 / 180.0F * 1.6923077F * 1.8563957F) * MathHelper.cos(var13 / 180.0F * 0.97590363F * 3.219163F))
               * var11;
            double var16 = (double)(-MathHelper.sin(var13 / 180.0F * 2.8235295F * 1.1126474F)) * var11;

            for (int var17 = 0; var17 < 8; var17++) {
               float var18 = (float)((var17 & 1) * 2 - 1);
               float var19 = (float)((var17 >> 1 & 1) * 2 - 1);
               float var20 = (float)((var17 >> 2 & 1) * 2 - 1);
               var18 *= 0.1F;
               var19 *= 0.1F;
               var20 *= 0.1F;
               MovingObjectPosition var21 = this.mc
                  .theWorld
                  .rayTraceBlocks(
                     Vec3.createVectorHelper(var5 + (double)var18, var6 + (double)var19, var7 + (double)var20),
                     Vec3.createVectorHelper(var5 - var14 + (double)var18 + (double)var20, var6 - var16 + (double)var19, var7 - var15 + (double)var20)
                  );
               if (var21 != null) {
                  double var22 = var21.hitVec.distanceTo(Vec3.createVectorHelper(var5, var6, var7));
                  if (var22 < var11) {
                     var11 = var22;
                  }
               }
            }

            if (this.mc.gameSettings.thirdPersonView == 2) {
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            GL11.glRotatef(var2.field_915 - var13, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var2.field_913 - var12, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, (float)(-var11));
            GL11.glRotatef(var12 - var2.field_913, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var13 - var2.field_915, 1.0F, 0.0F, 0.0F);
         }
      } else {
         GL11.glTranslatef(0.0F, 0.0F, -0.1F);
      }

      if (!this.mc.gameSettings.debugCamEnable) {
         GL11.glRotatef(var2.field_916 + (var2.field_915 - var2.field_916) * var1, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(var2.field_914 + (var2.field_913 - var2.field_914) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslatef(0.0F, var4, 0.0F);
      var5 = var3.prevPosX + (var3.posX - var3.prevPosX) * (double)var1;
      var6 = var3.prevPosY + (var3.posY - var3.prevPosY) * (double)var1 - (double)var4;
      var7 = var3.prevPosZ + (var3.posZ - var3.prevPosZ) * (double)var1;
      this.cloudFog = this.mc.renderGlobal.hasCloudFog(var5, var6, var7, var1);
   }

   private void orientCamera(float par1) {
      EntityLivingBase var2 = this.mc.renderViewEntity;
      float var3 = var2.yOffset - 1.62F;
      double var4 = var2.prevPosX + (var2.posX - var2.prevPosX) * (double)par1;
      double var6 = var2.prevPosY + (var2.posY - var2.prevPosY) * (double)par1 - (double)var3;
      double var8 = var2.prevPosZ + (var2.posZ - var2.prevPosZ) * (double)par1;
      GL11.glRotatef(this.prevDebugCamPitch + (this.debugCamPitch - this.prevDebugCamPitch) * par1, 0.0F, 0.0F, 1.0F);
      if (var2.isPlayerSleeping()) {
         var3++;
         GL11.glTranslatef(0.0F, 0.3F, 0.0F);
         if (!this.mc.gameSettings.debugCamEnable) {
            Block var10 = this.mc.theWorld.a_(MathHelper.floor_double(var2.posX), MathHelper.floor_double(var2.posY), MathHelper.floor_double(var2.posZ));
            if (var10 == Blocks.bed) {
               int var11 = this.mc
                  .theWorld
                  .getBlockMetadata(MathHelper.floor_double(var2.posX), MathHelper.floor_double(var2.posY), MathHelper.floor_double(var2.posZ));
               int var12 = var11 & 3;
               GL11.glRotatef((float)(var12 * 90), 0.0F, 1.0F, 0.0F);
            }

            GL11.glRotatef(var2.prevRotationYaw + (var2.rotationYaw - var2.prevRotationYaw) * par1 + 180.0F, 0.0F, -1.0F, 0.0F);
            GL11.glRotatef(var2.prevRotationPitch + (var2.rotationPitch - var2.prevRotationPitch) * par1, -1.0F, 0.0F, 0.0F);
         }
      } else if (this.mc.gameSettings.thirdPersonView > 0) {
         double var30 = (double)(this.thirdPersonDistanceTemp + (this.thirdPersonDistance - this.thirdPersonDistanceTemp) * par1);
         if (this.mc.gameSettings.debugCamEnable) {
            float var31 = this.field_306 + (this.field_305 - this.field_306) * par1;
            float var13 = this.field_308 + (this.field_307 - this.field_308) * par1;
            GL11.glTranslatef(0.0F, 0.0F, (float)(-var30));
            GL11.glRotatef(var13, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var31, 0.0F, 1.0F, 0.0F);
         } else {
            float var32 = var2.rotationYaw;
            float var33 = var2.rotationPitch;
            if (this.mc.gameSettings.thirdPersonView == 2) {
               var33 += 180.0F;
            }

            double var14 = (double)(-MathHelper.sin(var32 / 180.0F * 1.6857327F * 1.8636364F) * MathHelper.cos(var33 / 180.0F * 3.0F * (float) (Math.PI / 3)))
               * var30;
            double var16 = (double)(
                  MathHelper.cos(var32 / 180.0F * (float) (Math.PI * 11.0 / 4.0) * 0.36363637F)
                     * MathHelper.cos(var33 / 180.0F * (float) (Math.PI * 4.0 / 3.0) * 0.75F)
               )
               * var30;
            double var18 = (double)(-MathHelper.sin(var33 / 180.0F * 1.3559322F * 2.3169246F)) * var30;

            for (int var20 = 0; var20 < 8; var20++) {
               float var21 = (float)((var20 & 1) * 2 - 1);
               float var22 = (float)((var20 >> 1 & 1) * 2 - 1);
               float var23 = (float)((var20 >> 2 & 1) * 2 - 1);
               var21 *= 0.1F;
               var22 *= 0.1F;
               var23 *= 0.1F;
               MovingObjectPosition var24 = this.mc
                  .theWorld
                  .rayTraceBlocks(
                     Vec3.createVectorHelper(var4 + (double)var21, var6 + (double)var22, var8 + (double)var23),
                     Vec3.createVectorHelper(var4 - var14 + (double)var21 + (double)var23, var6 - var18 + (double)var22, var8 - var16 + (double)var23)
                  );
               if (var24 != null) {
                  double var25 = var24.hitVec.distanceTo(Vec3.createVectorHelper(var4, var6, var8));
                  if (var25 < var30) {
                     var30 = var25;
                  }
               }
            }

            if (this.mc.gameSettings.thirdPersonView == 2) {
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            GL11.glRotatef(var2.rotationPitch - var33, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var2.rotationYaw - var32, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, (float)(-var30));
            GL11.glRotatef(var32 - var2.rotationYaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var33 - var2.rotationPitch, 1.0F, 0.0F, 0.0F);
         }
      } else {
         GL11.glTranslatef(0.0F, 0.0F, -0.1F);
      }

      if (!this.mc.gameSettings.debugCamEnable) {
         GL11.glRotatef(var2.prevRotationPitch + (var2.rotationPitch - var2.prevRotationPitch) * par1, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(var2.prevRotationYaw + (var2.rotationYaw - var2.prevRotationYaw) * par1 + 180.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslatef(0.0F, var3, 0.0F);
      var4 = var2.prevPosX + (var2.posX - var2.prevPosX) * (double)par1;
      var6 = var2.prevPosY + (var2.posY - var2.prevPosY) * (double)par1 - (double)var3;
      var8 = var2.prevPosZ + (var2.posZ - var2.prevPosZ) * (double)par1;
      this.cloudFog = this.mc.renderGlobal.hasCloudFog(var4, var6, var8, par1);
   }

   private void method_144(float var1, int var2, boolean var3) {
      this.farPlaneDistance = (float)(this.mc.gameSettings.renderDistanceChunks * 16);
      if (Config.isFogFancy()) {
         this.farPlaneDistance *= 0.95F;
      }

      if (Config.isFogFast()) {
         this.farPlaneDistance *= 0.83F;
      }

      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      float var4 = 0.07F;
      if (this.mc.gameSettings.anaglyph) {
         GL11.glTranslatef((float)(-(var2 * 2 - 1)) * 0.07F, 0.0F, 0.0F);
      }

      float var5 = this.farPlaneDistance * 2.0F;
      if (var5 < 128.0F) {
         var5 = 128.0F;
      }

      if (this.mc.theWorld.provider.dimensionId == 1) {
         var5 = 256.0F;
      }

      if (this.cameraZoom != 1.0) {
         GL11.glTranslatef((float)this.cameraYaw, (float)(-this.cameraPitch), 0.0F);
         GL11.glScaled(this.cameraZoom, this.cameraZoom, 1.0);
      }

      Project.gluPerspective(this.getFOVModifier(var1, true), (float)this.mc.field_739 / (float)this.mc.field_740, 0.05F, var5);
      if (this.mc.playerController.enableEverythingIsScrewedUpMode()) {
         float var6 = 0.6666667F;
         GL11.glScalef(1.0F, 0.6666667F, 1.0F);
      }

      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      if (this.mc.gameSettings.anaglyph) {
         GL11.glTranslatef((float)(var2 * 2 - 1) * 2.3333333F * 0.042857144F, 0.0F, 0.0F);
      }

      this.hurtCameraEffect(var1);
      if (this.mc.gameSettings.viewBobbing && (Boolean)ClientRef.cb.getGlobalSettings().bobScreen.getValue()) {
         this.setupViewBobbing(var1);
      }

      float var6 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * var1;
      if (var6 > 0.0F) {
         byte var7 = 20;
         if (this.mc.thePlayer.isPotionActive(Potion.confusion)) {
            var7 = 7;
         }

         float var8 = 5.0F / (var6 * var6 + 5.0F) - var6 * 0.168F * 0.23809524F;
         var8 *= var8;
         GL11.glRotatef(((float)this.debugViewDirection + var1) * (float)var7, 0.0F, 1.0F, 1.0F);
         GL11.glScalef(1.0F / var8, 1.0F, 1.0F);
         GL11.glRotatef(-((float)this.debugViewDirection + var1) * (float)var7, 0.0F, 1.0F, 1.0F);
      }

      if (var3) {
         this.method_140(var1);
      } else {
         this.orientCamera(var1);
      }

      if (this.rainSoundCounter > 0) {
         int var9 = this.rainSoundCounter - 1;
         if (var9 == 1) {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         }

         if (var9 == 2) {
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         }

         if (var9 == 3) {
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         }

         if (var9 == 4) {
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         }

         if (var9 == 5) {
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         }
      }
   }

   private void renderHand(float par1, int par2) {
      if (this.rainSoundCounter <= 0) {
         GL11.glMatrixMode(5889);
         GL11.glLoadIdentity();
         float var3 = 0.07F;
         if (this.mc.gameSettings.anaglyph) {
            GL11.glTranslatef((float)(-(par2 * 2 - 1)) * 0.07F, 0.0F, 0.0F);
         }

         if (this.cameraZoom != 1.0) {
            GL11.glTranslatef((float)this.cameraYaw, (float)(-this.cameraPitch), 0.0F);
            GL11.glScaled(this.cameraZoom, this.cameraZoom, 1.0);
         }

         Project.gluPerspective(this.getFOVModifier(par1, false), (float)this.mc.field_739 / (float)this.mc.field_740, 0.05F, this.farPlaneDistance * 2.0F);
         if (this.mc.playerController.enableEverythingIsScrewedUpMode()) {
            float var4 = 0.6666667F;
            GL11.glScalef(1.0F, 0.6666667F, 1.0F);
         }

         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         if (this.mc.gameSettings.anaglyph) {
            GL11.glTranslatef((float)(par2 * 2 - 1) * 0.45294118F * 0.22077923F, 0.0F, 0.0F);
         }

         GL11.glPushMatrix();
         this.hurtCameraEffect(par1);
         if (this.mc.gameSettings.viewBobbing && (Boolean)ClientRef.cb.getGlobalSettings().bobHand.getValue()) {
            this.setupViewBobbing(par1);
         }

         if (this.mc.gameSettings.thirdPersonView == 0
            && !this.mc.renderViewEntity.isPlayerSleeping()
            && !this.mc.gameSettings.hideGUI
            && !this.mc.playerController.enableEverythingIsScrewedUpMode()) {
            this.enableLightmap((double)par1);
            this.itemRenderer.renderItemInFirstPerson(par1);
            this.disableLightmap((double)par1);
         }

         GL11.glPopMatrix();
         if (this.mc.gameSettings.thirdPersonView == 0 && !this.mc.renderViewEntity.isPlayerSleeping()) {
            this.itemRenderer.renderOverlays(par1);
            this.hurtCameraEffect(par1);
         }

         if (this.mc.gameSettings.viewBobbing && (Boolean)ClientRef.cb.getGlobalSettings().bobHand.getValue()) {
            this.setupViewBobbing(par1);
         }
      }
   }

   public void disableLightmap(double par1) {
      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GL11.glDisable(3553);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   public void enableLightmap(double par1) {
      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      float var3 = 0.00390625F;
      GL11.glScalef(0.00390625F, 0.00390625F, 0.00390625F);
      GL11.glTranslatef(8.0F, 8.0F, 8.0F);
      GL11.glMatrixMode(5888);
      this.mc.getTextureManager().bindTexture(this.locationLightMap);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10242, 10496);
      GL11.glTexParameteri(3553, 10243, 10496);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   private void updateTorchFlicker() {
      this.field_314 = this.field_314 + (float)((Math.random() - Math.random()) * Math.random() * Math.random());
      this.field_316 = this.field_316 + (float)((Math.random() - Math.random()) * Math.random() * Math.random());
      this.field_314 = (float)((double)this.field_314 * 0.9593406631108456 * 0.9381443F);
      this.field_316 = (float)((double)this.field_316 * 0.8289473268133802 * 1.0857143F);
      this.torchFlickerX = this.torchFlickerX + (this.field_314 - this.torchFlickerX) * 1.0F;
      this.field_315 = this.field_315 + (this.field_316 - this.field_315) * 1.0F;
      this.cloudFog_2 = true;
   }

   private void updateLightmap(float par1) {
      WorldClient var2 = this.mc.theWorld;
      if (var2 != null) {
         if (CustomColorizer.updateLightmap(var2, this.torchFlickerX, this.lightmapColors, this.mc.thePlayer.isPotionActive(Potion.nightVision))) {
            this.lightmapTexture.updateDynamicTexture();
            this.cloudFog_2 = false;
            return;
         }

         for (int var3 = 0; var3 < 256; var3++) {
            float var4 = var2.getSunBrightness(1.0F) * 12.349999F * 0.07692308F + 0.05F;
            float var5 = var2.provider.lightBrightnessTable[var3 / 16] * var4;
            float var6 = var2.provider.lightBrightnessTable[var3 % 16] * (this.torchFlickerX * 8.555555F * 0.0116883125F + 1.5F);
            if (var2.lastLightningBolt > 0) {
               var5 = var2.provider.lightBrightnessTable[var3 / 16];
            }

            float var7 = var5 * (var2.getSunBrightness(1.0F) * 0.20689656F * 3.1416664F + 0.35F);
            float var8 = var5 * (var2.getSunBrightness(1.0F) * 1.56F * 0.41666666F + 0.35F);
            float var9 = var6 * ((var6 * 2.862069F * 0.20963857F + 0.4F) * 0.5733333F * 1.0465117F + 0.4F);
            float var10 = var6 * (var6 * var6 * 0.56666666F * 1.0588236F + 0.4F);
            float var11 = var7 + var6;
            float var12 = var8 + var9;
            float var13 = var5 + var10;
            var11 = var11 * 1.0933334F * 0.8780487F + 0.03F;
            var12 = var12 * 3.28F * 0.29268292F + 0.03F;
            var13 = var13 * 3.25F * 0.29538462F + 0.03F;
            if (this.bossColorModifier > 0.0F) {
               float var14 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * par1;
               var11 = var11 * (1.0F - var14) + var11 * 0.6034483F * 1.16F * var14;
               var12 = var12 * (1.0F - var14) + var12 * 0.09152543F * 6.5555553F * var14;
               var13 = var13 * (1.0F - var14) + var13 * 1.2878788F * 0.4658824F * var14;
            }

            if (var2.provider.dimensionId == 1) {
               var11 = 0.22F + var6 * 11.75F * 0.06382979F;
               var12 = 0.28F + var9 * 0.21875F * 3.4285715F;
               var13 = 0.25F + var10 * 1.1774193F * 0.6369863F;
            }

            if (this.mc.thePlayer.isPotionActive(Potion.nightVision)) {
               float var31 = this.getNightVisionBrightness(this.mc.thePlayer, par1);
               float var15 = 1.0F / var11;
               if (var15 > 1.0F / var12) {
                  var15 = 1.0F / var12;
               }

               if (var15 > 1.0F / var13) {
                  var15 = 1.0F / var13;
               }

               var11 = var11 * (1.0F - var31) + var11 * var15 * var31;
               var12 = var12 * (1.0F - var31) + var12 * var15 * var31;
               var13 = var13 * (1.0F - var31) + var13 * var15 * var31;
            }

            if (var11 > 1.0F) {
               var11 = 1.0F;
            }

            if (var12 > 1.0F) {
               var12 = 1.0F;
            }

            if (var13 > 1.0F) {
               var13 = 1.0F;
            }

            float var32 = this.mc.gameSettings.getGamma();
            float var33 = 1.0F - var11;
            float var16 = 1.0F - var12;
            float var17 = 1.0F - var13;
            var33 = 1.0F - var33 * var33 * var33 * var33;
            var16 = 1.0F - var16 * var16 * var16 * var16;
            var17 = 1.0F - var17 * var17 * var17 * var17;
            var11 = var11 * (1.0F - var32) + var33 * var32;
            var12 = var12 * (1.0F - var32) + var16 * var32;
            var13 = var13 * (1.0F - var32) + var17 * var32;
            var11 = var11 * 0.37818182F * 2.5384614F + 0.03F;
            var12 = var12 * 2.166857F * 0.443038F + 0.03F;
            var13 = var13 * 0.45913044F * 2.090909F + 0.03F;
            if (var11 > 1.0F) {
               var11 = 1.0F;
            }

            if (var12 > 1.0F) {
               var12 = 1.0F;
            }

            if (var13 > 1.0F) {
               var13 = 1.0F;
            }

            if (var11 < 0.0F) {
               var11 = 0.0F;
            }

            if (var12 < 0.0F) {
               var12 = 0.0F;
            }

            if (var13 < 0.0F) {
               var13 = 0.0F;
            }

            short var18 = 255;
            int var19 = (int)(var11 * 255.0F);
            int var20 = (int)(var12 * 255.0F);
            int var21 = (int)(var13 * 255.0F);
            this.lightmapColors[var3] = 0xFF000000 | var19 << 16 | var20 << 8 | var21;
         }

         this.lightmapTexture.updateDynamicTexture();
         this.cloudFog_2 = false;
      }
   }

   private float getNightVisionBrightness(EntityPlayer par1EntityPlayer, float par2) {
      int var3 = par1EntityPlayer.getActivePotionEffect(Potion.nightVision).getDuration();
      return var3 > 200 ? 1.0F : 0.7F + MathHelper.sin(((float)var3 - par2) * 3.3991003F * 0.92424244F * 2.2F * 0.09090909F) * 1.35F * 0.22222222F;
   }

   public void updateCameraAndRender(float par1) {
      this.mc.mcProfiler.startSection("lightTex");
      if (!this.lightmapUpdateNeeded) {
         TextureUtils.registerResourceListener();
         RenderPlayerOF.register();
         ItemRendererOF var2 = new ItemRendererOF(this.mc);
         this.itemRenderer = var2;
         RenderManager.instance.itemRenderer = var2;
         if (Config.getBitsOs() == 64 && Config.getBitsJre() == 32) {
            Config.setNotify64BitJava(true);
         }

         this.lightmapUpdateNeeded = true;
      }

      Config.checkDisplayMode();
      WorldClient var14 = this.mc.theWorld;
      if (var14 != null) {
         if (Config.getNewRelease() != null) {
            String var3 = "HD_U".replace("HD_U", "HD Ultra").replace("L", "Light");
            String var4 = var3 + " " + Config.getNewRelease();
            ChatComponentText var5 = new ChatComponentText("A new §eOptiFine§f version is available: §e" + var4 + "§f");
            this.mc.ingameGUI.getChatGUI().printChatMessage(var5);
            Config.method_387(null);
         }

         if (Config.isNotify64BitJava()) {
            Config.setNotify64BitJava(false);
            ChatComponentText var15 = new ChatComponentText(I18n.format("You can install §e64-bit Java§f to increase performance"));
            this.mc.ingameGUI.getChatGUI().printChatMessage(var15);
         }
      }

      if (this.mc.currentScreen instanceof GuiMainMenu) {
         this.updateMainMenu((GuiMainMenu)this.mc.currentScreen);
      }

      if (this.updatedWorld != var14) {
         RandomMobs.worldChanged(this.updatedWorld, var14);
         Config.updateThreadPriorities();
         this.lastServerTime = 0L;
         this.lastServerTicks = 0;
         this.updatedWorld = var14;
      }

      RenderBlocks.fancyGrass = Config.method_397() || Config.method_390();
      Blocks.leaves.setGraphicsLevel(Config.method_406());
      if (this.cloudFog_2) {
         this.updateLightmap(par1);
      }

      this.mc.mcProfiler.endSection();
      boolean var16 = Display.isActive();
      if (!var16 && this.mc.gameSettings.pauseOnLostFocus && (!this.mc.gameSettings.touchscreen || !Mouse.isButtonDown(1))) {
         if (Minecraft.getSystemTime() - this.prevFrameTime > 500L) {
            this.mc.displayInGameMenu();
         }
      } else {
         this.prevFrameTime = Minecraft.getSystemTime();
      }

      this.mc.mcProfiler.startSection("mouse");
      if (this.mc.refreshTexturePacksScheduled_2 && var16) {
         this.mc.mouseHelper.mouseXYChange();
         float var17 = this.mc.gameSettings.mouseSensitivity * 10.0F * 0.060000002F + 0.2F;
         float var19 = var17 * var17 * var17 * 8.0F;
         float var6 = (float)this.mc.mouseHelper.deltaX * var19;
         float var7 = (float)this.mc.mouseHelper.deltaY * var19;
         byte var8 = 1;
         if (this.mc.gameSettings.invertMouse) {
            var8 = -1;
         }

         PerspectiveHandler var9 = ClientRef.cb.getModuleManager().perspectiveHandler;
         if (!var9.field_912) {
            if (this.mc.gameSettings.smoothCamera) {
               this.field_309 += var6;
               this.field_310 += var7;
               float var10 = par1 - this.smoothCamPartialTicks;
               this.smoothCamPartialTicks = par1;
               var6 = this.field_311 * var10;
               var7 = this.field_312 * var10;
               this.mc.thePlayer.setAngles(var6, var7 * (float)var8);
            } else {
               this.mc.thePlayer.setAngles(var6, var7 * (float)var8);
            }
         } else if (this.mc.gameSettings.smoothCamera) {
            this.field_309 += var6;
            this.field_310 += var7;
            float var29 = par1 - this.smoothCamPartialTicks;
            this.smoothCamPartialTicks = par1;
            var6 = this.field_311 * var29;
            var7 = this.field_312 * var29;
            var9.method_651(var6, var7 * (float)var8);
         } else {
            var9.method_651(var6, var7 * (float)var8);
         }
      }

      this.mc.mcProfiler.endSection();
      if (!this.mc.skipRenderWorld) {
         anaglyphEnable = this.mc.gameSettings.anaglyph;
         final ScaledResolution var18 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
         int var20 = var18.getScaledWidth();
         int var23 = var18.getScaledHeight();
         final int var26 = Mouse.getX() * var20 / this.mc.field_739;
         final int var27 = var23 - Mouse.getY() * var23 / this.mc.field_740 - 1;
         int var28 = this.mc.getLimitFramerate();
         if (this.mc.theWorld != null) {
            this.mc.mcProfiler.startSection("level");
            if (this.mc.isFramerateLimitBelowMax()) {
               // Reserve the measured time the rest of the frame needs after the chunk
               // loop, otherwise optional chunk building overruns the frame budget and the
               // FPS cap is missed by roughly one chunk pass.
               long var29 = this.renderEndNanoTime + (long)(1000000000 / var28);
               if (com.cheatbreaker.client.custom.BetterFastRender.pacesFrames()) {
                  var29 -= com.cheatbreaker.client.custom.BetterFastRender.pacingTailNanos();
               }

               this.renderWorld(par1, var29);
            } else {
               this.renderWorld(par1, 0L);
            }

            if (OpenGlHelper.shadersSupported) {
               if (this.theShaderGroup != null) {
                  GL11.glMatrixMode(5890);
                  GL11.glPushMatrix();
                  GL11.glLoadIdentity();
                  this.theShaderGroup.loadShaderGroup(par1);
                  GL11.glPopMatrix();
               }

               this.mc.getFramebuffer().bindFramebuffer(true);
            }

            this.renderEndNanoTime = System.nanoTime();
            this.mc.mcProfiler.endStartSection("gui");
            if (!this.mc.gameSettings.hideGUI || this.mc.currentScreen != null) {
               GL11.glAlphaFunc(516, 0.1F);
               boolean var30 = this.mc.gameSettings.fancyGraphics;
               if (!Config.isVignetteEnabled() || com.cheatbreaker.client.custom.opt.OptRegistry.bool("a.disable_vignette", false)) {
                  this.mc.gameSettings.fancyGraphics = false;
               }

               this.mc.ingameGUI.renderGameOverlay(par1, this.mc.currentScreen != null, var26, var27);
               this.mc.gameSettings.fancyGraphics = var30;
               if (this.mc.gameSettings.field_206 && !this.mc.gameSettings.showDebugInfo) {
                  Config.drawFps();
               }
            }

            this.mc.mcProfiler.endSection();
         } else {
            GL11.glViewport(0, 0, this.mc.field_739, this.mc.field_740);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            this.setupOverlayRendering();
            this.renderEndNanoTime = System.nanoTime();
         }

         if (this.mc.currentScreen != null) {
            GL11.glClear(256);

            try {
               this.mc.currentScreen.drawScreen(var26, var27, par1);
               OverlayGui.getInstance().renderGameOverlay();
            } catch (Throwable var13) {
               CrashReport var11 = CrashReport.makeCrashReport(var13, "Rendering screen");
               CrashReportCategory var12 = var11.makeCategory("Screen render details");
               var12.addCrashSectionCallable("Screen name", new Callable() {
                  public String call() {
                     return EntityRenderer.lIIIIlIIllIIlIIlIIIlIIllI(EntityRenderer.this).currentScreen.getClass().getCanonicalName();
                  }
               });
               var12.addCrashSectionCallable("Mouse location", new Callable() {
                  public String call() {
                     return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", var26, var27, Mouse.getX(), Mouse.getY());
                  }
               });
               var12.addCrashSectionCallable(
                  "Screen size",
                  new Callable() {
                     public String call() {
                        return String.format(
                           "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
                           var18.getScaledWidth(),
                           var18.getScaledHeight(),
                           EntityRenderer.lIIIIlIIllIIlIIlIIIlIIllI(EntityRenderer.this).field_739,
                           EntityRenderer.lIIIIlIIllIIlIIlIIIlIIllI(EntityRenderer.this).field_740,
                           var18.getScaleFactor()
                        );
                     }
                  }
               );
               throw new ReportedException(var11);
            }
         }
      }

      this.frameFinish();
      this.waitForServerThread();
      if (this.mc.gameSettings.showDebugInfo != this.lastShowDebugInfo) {
         this.showExtendedDebugInfo = this.mc.gameSettings.showDebugProfilerChart;
         this.lastShowDebugInfo = this.mc.gameSettings.showDebugInfo;
      }

      if (this.mc.gameSettings.showDebugInfo) {
         this.showLagometer(this.mc.mcProfiler.timeTickNano, this.mc.mcProfiler.timeUpdateChunksNano);
      }

      if (this.mc.gameSettings.field_205) {
         this.mc.gameSettings.showDebugProfilerChart = true;
      }
   }

   public void func_152430_c(float par1) {
      this.setupOverlayRendering();
   }

   public void renderWorld(float par1, long par2) {
      float var4 = (float)((Integer)ClientRef.cb.getGlobalSettings().slowChunkLoading.getValue()).intValue();
      if (!(var4 > 100.0F) || !(Boolean)ClientRef.cb.getGlobalSettings().enableFpsBoost.getValue()) {
         this.chunkLoadTimer = 0.0F;
      }

      this.mc.mcProfiler.startSection("lightTex");
      if (this.cloudFog_2) {
         this.updateLightmap(par1);
      }

      GL11.glEnable(2884);
      GL11.glEnable(2929);
      GL11.glEnable(3008);
      GL11.glAlphaFunc(516, 0.1F);
      if (this.mc.renderViewEntity == null) {
         this.mc.renderViewEntity = this.mc.thePlayer;
      }

      boolean var5 = ClientRef.cb.getModuleManager().perspectiveHandler.field_912;
      this.mc.mcProfiler.endStartSection("pick");
      this.getMouseOver(par1);
      EntityLivingBase var6 = this.mc.renderViewEntity;
      RenderGlobal var7 = this.mc.renderGlobal;
      EffectRenderer var8 = this.mc.effectRenderer;
      double var9 = var6.lastTickPosX + (var6.posX - var6.lastTickPosX) * (double)par1;
      double var11 = var6.lastTickPosY + (var6.posY - var6.lastTickPosY) * (double)par1;
      double var13 = var6.lastTickPosZ + (var6.posZ - var6.lastTickPosZ) * (double)par1;
      this.mc.mcProfiler.endStartSection("center");

      for (int var15 = 0; var15 < 2; var15++) {
         if (this.mc.gameSettings.anaglyph) {
            anaglyphField = var15;
            if (anaglyphField == 0) {
               GL11.glColorMask(false, true, true, false);
            } else {
               GL11.glColorMask(true, false, false, false);
            }
         }

         this.mc.mcProfiler.endStartSection("clear");
         GL11.glViewport(0, 0, this.mc.field_739, this.mc.field_740);
         this.updateFogColor(par1);
         GL11.glClear(16640);
         GL11.glEnable(2884);
         this.mc.mcProfiler.endStartSection("camera");
         this.method_144(par1, var15, var5);
         ActiveRenderInfo.method_210(RenderManager.instance);
         this.mc.mcProfiler.endStartSection("frustrum");
         ClippingHelperImpl.getInstance();
         if (!Config.method_398() && !Config.method_403() && !Config.method_375()) {
            GL11.glDisable(3042);
         } else {
            this.setupFog(-1, par1);
            this.mc.mcProfiler.endStartSection("sky");
            var7.renderSky(par1);
         }

         GL11.glEnable(2912);
         this.setupFog(1, par1);
         if (this.mc.gameSettings.ambientOcclusion != 0) {
            GL11.glShadeModel(7425);
         }

         this.mc.mcProfiler.endStartSection("culling");
         Frustrum var16 = new Frustrum();
         var16.setPosition(var9, var11, var13);
         this.mc.renderGlobal.clipRenderersByFrustum(var16, par1);
         if (var15 == 0) {
            this.mc.mcProfiler.endStartSection("updatechunks");
            if (this.chunkLoadTimer == 0.0F) {
               long var17 = System.nanoTime();
               boolean var18 = this.mc.renderGlobal.updateRenderers(var6, false);
               this.chunkUpdateCostNanos = Math.max(300000L, System.nanoTime() - var17);
               while (!var18 && par2 != 0L) {
                  var17 = par2 - System.nanoTime();
                  if (var17 < this.chunkUpdateCostNanos || var17 > 1000000000L) {
                     break;
                  }

                  long var19 = System.nanoTime();
                  var18 = this.mc.renderGlobal.updateRenderers(var6, false);
                  this.chunkUpdateCostNanos = Math.max(300000L, System.nanoTime() - var19);
               }

               // Vanilla stopped only after a pass overran the deadline, which cost about
               // one chunk pass of accuracy (120 FPS measured as ~101). The loop above
               // never starts a pass that no longer fits, and this marker lets the pacer
               // learn how long the rest of the frame still needs.
               chunkLoopEndNanos = System.nanoTime();
            }

            this.chunkLoadTimer++;
            if (this.chunkLoadTimer >= 100.0F / var4) {
               this.chunkLoadTimer = 0.0F;
            }
         }

         if (var6.posY < 128.0) {
            this.renderCloudsCheck(var7, par1);
         }

         this.mc.mcProfiler.endStartSection("prepareterrain");
         this.setupFog(0, par1);
         GL11.glEnable(2912);
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         RenderHelper.disableStandardItemLighting();
         this.mc.mcProfiler.endStartSection("terrain");
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         var7.sortAndRender(var6, 0, (double)par1);
         GL11.glShadeModel(7424);
         GL11.glAlphaFunc(516, 0.1F);
         if (this.rainSoundCounter == 0) {
            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            RenderHelper.enableStandardItemLighting();
            this.mc.mcProfiler.endStartSection("entities");
            var7.renderEntities(var6, var16, par1);
            RenderHelper.disableStandardItemLighting();
            this.disableLightmap((double)par1);
            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            if (this.mc.objectMouseOver != null && var6.isInsideOfMaterial(Material.water) && var6 instanceof EntityPlayer && !this.mc.gameSettings.hideGUI) {
               EntityPlayer var19 = (EntityPlayer)var6;
               GL11.glDisable(3008);
               this.mc.mcProfiler.endStartSection("outline");
               if (!this.mc.gameSettings.hideGUI) {
                  var7.drawSelectionBox(var19, this.mc.objectMouseOver, 0, par1);
               }

               GL11.glEnable(3008);
            }
         }

         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         if (this.cameraZoom == 1.0
            && var6 instanceof EntityPlayer
            && !this.mc.gameSettings.hideGUI
            && this.mc.objectMouseOver != null
            && !var6.isInsideOfMaterial(Material.water)) {
            EntityPlayer var20 = (EntityPlayer)var6;
            GL11.glDisable(3008);
            this.mc.mcProfiler.endStartSection("outline");
            if (!this.mc.gameSettings.hideGUI) {
               var7.drawSelectionBox(var20, this.mc.objectMouseOver, 0, par1);
            }

            GL11.glEnable(3008);
         }

         this.mc.mcProfiler.endStartSection("destroyProgress");
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 1, 1, 0);
         var7.drawBlockDamageTexture(Tessellator.instance, var6, par1);
         GL11.glDisable(3042);
         if (this.rainSoundCounter == 0) {
            this.enableLightmap((double)par1);
            this.mc.mcProfiler.endStartSection("litParticles");
            var8.renderLitParticles(var6, par1);
            RenderHelper.disableStandardItemLighting();
            this.setupFog(0, par1);
            this.mc.mcProfiler.endStartSection("particles");
            var8.renderParticles(var6, par1);
            this.disableLightmap((double)par1);
         }

         GL11.glDepthMask(false);
         GL11.glEnable(2884);
         this.mc.mcProfiler.endStartSection("weather");
         this.renderRainSnow(par1);
         GL11.glDepthMask(true);
         ClientRef.cb.getEventBus().callEvent(new RenderWorldEvent(par1));
         GL11.glDisable(3042);
         GL11.glEnable(2884);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glAlphaFunc(516, 0.1F);
         this.setupFog(0, par1);
         GL11.glEnable(3042);
         GL11.glDepthMask(false);
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         WrUpdates.method_194();
         if (Config.method_408()) {
            this.mc.mcProfiler.endStartSection("water");
            if (this.mc.gameSettings.ambientOcclusion != 0) {
               GL11.glShadeModel(7425);
            }

            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            if (this.mc.gameSettings.anaglyph) {
               if (anaglyphField == 0) {
                  GL11.glColorMask(false, true, true, true);
               } else {
                  GL11.glColorMask(true, false, false, true);
               }

               var7.renderAllSortedRenderers(1, (double)par1);
            } else {
               var7.renderAllSortedRenderers(1, (double)par1);
            }

            GL11.glDisable(3042);
            GL11.glShadeModel(7424);
         } else {
            this.mc.mcProfiler.endStartSection("water");
            var7.renderAllSortedRenderers(1, (double)par1);
         }

         if (ClientRef.cb.getModuleManager().nametagsModule.isIsEditable()) {
            ((Buffer)ClientRef.cb.getModuleManager().nametagsModule.floatBuffer).rewind();
            GL11.glGetFloat(2982, ClientRef.cb.getModuleManager().nametagsModule.floatBuffer);
            ((Buffer)ClientRef.cb.getModuleManager().nametagsModule.floatBuffer2).rewind();
            GL11.glGetFloat(2983, ClientRef.cb.getModuleManager().nametagsModule.floatBuffer2);
         }

         if (ClientRef.cb.getModuleManager().teammatesModule.method_295()) {
            ((Buffer)ClientRef.cb.getModuleManager().teammatesModule.modelViewMatrixBuffer).rewind();
            GL11.glGetFloat(2982, ClientRef.cb.getModuleManager().teammatesModule.modelViewMatrixBuffer);
            ((Buffer)ClientRef.cb.getModuleManager().teammatesModule.projectionMatrixBuffer).rewind();
            GL11.glGetFloat(2983, ClientRef.cb.getModuleManager().teammatesModule.projectionMatrixBuffer);
         }

         WrUpdates.method_191();
         GL11.glDepthMask(true);
         GL11.glEnable(2884);
         GL11.glDisable(3042);
         GL11.glDisable(2912);
         if (var6.posY >= 128.0 + (double)(this.mc.gameSettings.ofCloudsHeight * 128.0F)) {
            this.mc.mcProfiler.endStartSection("aboveClouds");
            this.renderCloudsCheck(var7, par1);
         }

         this.mc.mcProfiler.endStartSection("hand");
         if (this.cameraZoom == 1.0) {
            GL11.glClear(256);
            this.renderHand(par1, var15);
         }

         if (!this.mc.gameSettings.anaglyph) {
            this.mc.mcProfiler.endSection();
            return;
         }
      }

      GL11.glColorMask(true, true, true, false);
      this.mc.mcProfiler.endSection();
   }

   private void renderCloudsCheck(RenderGlobal par1RenderGlobal, float par2) {
      if (this.mc.gameSettings.shouldRenderClouds() && !PerfTweaks.isCloudCulling() && !com.cheatbreaker.client.custom.opt.OptHooks.disableClouds()) {
         this.mc.mcProfiler.endStartSection("clouds");
         GL11.glPushMatrix();
         this.setupFog(0, par2);
         GL11.glEnable(2912);
         par1RenderGlobal.renderClouds(par2);
         GL11.glDisable(2912);
         this.setupFog(1, par2);
         GL11.glPopMatrix();
      }
   }

   private void addRainParticles() {
      try {
         if (com.cheatbreaker.client.custom.opt.OptHooks.disableRainSplash()) return;
      } catch (Throwable ignored) {}
      float var1 = this.mc.theWorld.getRainStrength(1.0F);
      if (!Config.isRainFancy()) {
         var1 /= 2.0F;
      }

      if (var1 != 0.0F && Config.method_407()) {
         this.random.setSeed((long)this.debugViewDirection * 312987231L);
         EntityLivingBase var2 = this.mc.renderViewEntity;
         WorldClient var3 = this.mc.theWorld;
         int var4 = MathHelper.floor_double(var2.posX);
         int var5 = MathHelper.floor_double(var2.posY);
         int var6 = MathHelper.floor_double(var2.posZ);
         byte var7 = 10;
         double var8 = 0.0;
         double var9 = 0.0;
         double var10 = 0.0;
         int var11 = 0;
         int var12 = (int)(100.0F * var1 * var1);
         if (this.mc.gameSettings.particleSetting == 1) {
            var12 >>= 1;
         } else if (this.mc.gameSettings.particleSetting == 2) {
            var12 = 0;
         }

         for (int var13 = 0; var13 < var12; var13++) {
            int var14 = var4 + this.random.nextInt(10) - this.random.nextInt(10);
            int var15 = var6 + this.random.nextInt(10) - this.random.nextInt(10);
            int var16 = var3.getPrecipitationHeight(var14, var15);
            Block var17 = var3.a_(var14, var16 - 1, var15);
            BiomeGenBase var18 = var3.a_(var14, var15);
            if (var16 <= var5 + 10 && var16 >= var5 - 10 && var18.canSpawnLightningBolt() && var18.getFloatTemperature(var14, var16, var15) >= 0.15F) {
               float var19 = this.random.nextFloat();
               float var20 = this.random.nextFloat();
               if (var17.getMaterial() == Material.lava) {
                  this.mc
                     .effectRenderer
                     .addEffect(
                        new EntitySmokeFX(
                           var3,
                           (double)((float)var14 + var19),
                           (double)((float)var16 + 0.1F) - var17.getBlockBoundsMaxZ(),
                           (double)((float)var15 + var20),
                           0.0,
                           0.0,
                           0.0
                        )
                     );
               } else if (var17.getMaterial() != Material.air) {
                  if (this.random.nextInt(++var11) == 0) {
                     var8 = (double)((float)var14 + var19);
                     var9 = (double)((float)var16 + 0.1F) - var17.getBlockBoundsMaxZ();
                     var10 = (double)((float)var15 + var20);
                  }

                  EntityRainFX var21 = new EntityRainFX(
                     var3, (double)((float)var14 + var19), (double)((float)var16 + 0.1F) - var17.getBlockBoundsMaxZ(), (double)((float)var15 + var20)
                  );
                  CustomColorizer.updateWaterFX(var21, var3);
                  this.mc.effectRenderer.addEffect(var21);
               }
            }
         }

         if (var11 > 0 && this.random.nextInt(3) < this.shaderIndex++) {
            this.shaderIndex = 0;
            if (var9 > var2.posY + 1.0
               && var3.getPrecipitationHeight(MathHelper.floor_double(var2.posX), MathHelper.floor_double(var2.posZ)) > MathHelper.floor_double(var2.posY)) {
               this.mc.theWorld.playSound(var8, var9, var10, "ambient.weather.rain", 0.1F, 0.5F, false);
            } else {
               this.mc.theWorld.playSound(var8, var9, var10, "ambient.weather.rain", 0.2F, 1.0F, false);
            }
         }
      }
   }

   public void renderRainSnow(float par1) {
      if (PerfTweaks.isWeatherCulling() || com.cheatbreaker.client.custom.opt.OptHooks.disableWeather()) {
         return;
      }

      float var2 = this.mc.theWorld.getRainStrength(par1);
      if (var2 > 0.0F) {
         this.enableLightmap((double)par1);
         if (this.rainXCoords == null) {
            this.rainXCoords = new float[1024];
            this.rainYCoords = new float[1024];

            for (int var3 = 0; var3 < 32; var3++) {
               for (int var4 = 0; var4 < 32; var4++) {
                  float var5 = (float)(var4 - 16);
                  float var6 = (float)(var3 - 16);
                  float var7 = MathHelper.sqrt_float(var5 * var5 + var6 * var6);
                  this.rainXCoords[var3 << 5 | var4] = -var6 / var7;
                  this.rainYCoords[var3 << 5 | var4] = var5 / var7;
               }
            }
         }

         if (Config.isRainOff()) {
            return;
         }

         EntityLivingBase var41 = this.mc.renderViewEntity;
         WorldClient var42 = this.mc.theWorld;
         int var43 = MathHelper.floor_double(var41.posX);
         int var44 = MathHelper.floor_double(var41.posY);
         int var45 = MathHelper.floor_double(var41.posZ);
         Tessellator var8 = Tessellator.instance;
         GL11.glDisable(2884);
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glAlphaFunc(516, 0.1F);
         double var9 = var41.lastTickPosX + (var41.posX - var41.lastTickPosX) * (double)par1;
         double var11 = var41.lastTickPosY + (var41.posY - var41.lastTickPosY) * (double)par1;
         double var13 = var41.lastTickPosZ + (var41.posZ - var41.lastTickPosZ) * (double)par1;
         int var15 = MathHelper.floor_double(var11);
         byte var16 = 5;
         if (Config.isRainFancy()) {
            var16 = 10;
         }

         boolean var17 = false;
         byte var18 = -1;
         float var19 = (float)this.debugViewDirection + par1;
         if (Config.isRainFancy()) {
            var16 = 10;
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         var17 = false;

         for (int var20 = var45 - var16; var20 <= var45 + var16; var20++) {
            for (int var21 = var43 - var16; var21 <= var43 + var16; var21++) {
               int var22 = (var20 - var45 + 16) * 32 + var21 - var43 + 16;
               float var23 = this.rainXCoords[var22] * 0.4871795F * 1.0263158F;
               float var24 = this.rainYCoords[var22] * 1.5F * 0.33333334F;
               BiomeGenBase var25 = var42.a_(var21, var20);
               if (var25.canSpawnLightningBolt() || var25.getEnableSnow()) {
                  int var26 = var42.getPrecipitationHeight(var21, var20);
                  int var27 = var44 - var16;
                  int var28 = var44 + var16;
                  if (var27 < var26) {
                     var27 = var26;
                  }

                  if (var28 < var26) {
                     var28 = var26;
                  }

                  float var29 = 1.0F;
                  int var30 = var26;
                  if (var26 < var15) {
                     var30 = var15;
                  }

                  if (var27 != var28) {
                     this.random.setSeed((long)(var21 * var21 * 3121 + var21 * 45238971 ^ var20 * var20 * 418711 + var20 * 13761));
                     float var31 = var25.getFloatTemperature(var21, var27, var20);
                     if (var42.getWorldChunkManager().getTemperatureAtHeight(var31, var26) >= 0.15F) {
                        if (var18 != 0) {
                           if (var18 >= 0) {
                              var8.draw();
                           }

                           var18 = 0;
                           this.mc.getTextureManager().bindTexture(resourceLocation);
                           var8.startDrawingQuads();
                        }

                        float var32 = (
                              (float)(this.debugViewDirection + var21 * var21 * 3121 + var21 * 45238971 + var20 * var20 * 418711 + var20 * 13761 & 31) + par1
                           )
                           / 32.0F
                           * (3.0F + this.random.nextFloat());
                        double var33 = (double)((float)var21 + 0.5F) - var41.posX;
                        double var35 = (double)((float)var20 + 0.5F) - var41.posZ;
                        float var37 = MathHelper.sqrt_double(var33 * var33 + var35 * var35) / (float)var16;
                        float var38 = 1.0F;
                        var8.setBrightness(var42.getLightBrightnessForSkyBlocks(var21, var30, var20, 0));
                        var8.setColorRGBA_F(1.0F, 1.0F, 1.0F, ((1.0F - var37 * var37) * 0.028985508F * 17.25F + 0.5F) * var2);
                        var8.setTranslation(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                        var8.addVertexWithUV(
                           (double)((float)var21 - var23) + 0.5,
                           (double)var27,
                           (double)((float)var20 - var24) + 0.5,
                           0.0,
                           (double)((float)var27 * 1.0F / 4.0F + var32 * 1.0F)
                        );
                        var8.addVertexWithUV(
                           (double)((float)var21 + var23) + 0.5,
                           (double)var27,
                           (double)((float)var20 + var24) + 0.5,
                           1.0,
                           (double)((float)var27 * 1.0F / 4.0F + var32 * 1.0F)
                        );
                        var8.addVertexWithUV(
                           (double)((float)var21 + var23) + 0.5,
                           (double)var28,
                           (double)((float)var20 + var24) + 0.5,
                           1.0,
                           (double)((float)var28 * 1.0F / 4.0F + var32 * 1.0F)
                        );
                        var8.addVertexWithUV(
                           (double)((float)var21 - var23) + 0.5,
                           (double)var28,
                           (double)((float)var20 - var24) + 0.5,
                           0.0,
                           (double)((float)var28 * 1.0F / 4.0F + var32 * 1.0F)
                        );
                        var8.setTranslation(0.0, 0.0, 0.0);
                     } else {
                        if (var18 != 1) {
                           if (var18 >= 0) {
                              var8.draw();
                           }

                           var18 = 1;
                           this.mc.getTextureManager().bindTexture(resourceLocation2);
                           var8.startDrawingQuads();
                        }

                        float var47 = ((float)(this.debugViewDirection & 511) + par1) / 512.0F;
                        float var48 = this.random.nextFloat() + var19 * 7.0F * 0.0014285714F * (float)this.random.nextGaussian();
                        float var34 = this.random.nextFloat() + var19 * (float)this.random.nextGaussian() * 4.0909092E-4F * 2.4444444F;
                        double var49 = (double)((float)var21 + 0.5F) - var41.posX;
                        double var50 = (double)((float)var20 + 0.5F) - var41.posZ;
                        float var39 = MathHelper.sqrt_double(var49 * var49 + var50 * var50) / (float)var16;
                        float var40 = 1.0F;
                        var8.setBrightness((var42.getLightBrightnessForSkyBlocks(var21, var30, var20, 0) * 3 + 15728880) / 4);
                        var8.setColorRGBA_F(1.0F, 1.0F, 1.0F, ((1.0F - var39 * var39) * 0.37349397F * 0.8032259F + 0.5F) * var2);
                        var8.setTranslation(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                        var8.addVertexWithUV(
                           (double)((float)var21 - var23) + 0.5,
                           (double)var27,
                           (double)((float)var20 - var24) + 0.5,
                           (double)(0.0F + var48),
                           (double)((float)var27 * 1.0F / 4.0F + var47 * 1.0F + var34)
                        );
                        var8.addVertexWithUV(
                           (double)((float)var21 + var23) + 0.5,
                           (double)var27,
                           (double)((float)var20 + var24) + 0.5,
                           (double)(1.0F + var48),
                           (double)((float)var27 * 1.0F / 4.0F + var47 * 1.0F + var34)
                        );
                        var8.addVertexWithUV(
                           (double)((float)var21 + var23) + 0.5,
                           (double)var28,
                           (double)((float)var20 + var24) + 0.5,
                           (double)(1.0F + var48),
                           (double)((float)var28 * 1.0F / 4.0F + var47 * 1.0F + var34)
                        );
                        var8.addVertexWithUV(
                           (double)((float)var21 - var23) + 0.5,
                           (double)var28,
                           (double)((float)var20 - var24) + 0.5,
                           (double)(0.0F + var48),
                           (double)((float)var28 * 1.0F / 4.0F + var47 * 1.0F + var34)
                        );
                        var8.setTranslation(0.0, 0.0, 0.0);
                     }
                  }
               }
            }
         }

         if (var18 >= 0) {
            var8.draw();
         }

         GL11.glEnable(2884);
         GL11.glDisable(3042);
         GL11.glAlphaFunc(516, 0.1F);
         this.disableLightmap((double)par1);
      }
   }

   public void setupOverlayRendering() {
      ScaledResolution var1 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      GL11.glClear(256);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, var1.getScaledWidth_double(), var1.getScaledHeight_double(), 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
   }

   private void updateFogColor(float par1) {
      WorldClient var2 = this.mc.theWorld;
      EntityLivingBase var3 = this.mc.renderViewEntity;
      float var4 = 0.25F + 0.75F * (float)this.mc.gameSettings.renderDistanceChunks / 16.0F;
      var4 = 1.0F - (float)Math.pow((double)var4, 0.25);
      Vec3 var5 = var2.getSkyColor(this.mc.renderViewEntity, par1);
      var5 = CustomColorizer.getWorldSkyColor(var5, var2, this.mc.renderViewEntity, par1);
      float var6 = (float)var5.xCoord;
      float var7 = (float)var5.yCoord;
      float var8 = (float)var5.zCoord;
      Vec3 var9 = var2.getFogColor(par1);
      var9 = CustomColorizer.getWorldFogColor(var9, var2, par1);
      this.field_317 = (float)var9.xCoord;
      this.field_318 = (float)var9.yCoord;
      this.fogColorBlue = (float)var9.zCoord;
      if (this.mc.gameSettings.renderDistanceChunks >= 4) {
         Vec3 var10 = MathHelper.sin(var2.getCelestialAngleRadians(par1)) > 0.0F
            ? Vec3.createVectorHelper(-1.0, 0.0, 0.0)
            : Vec3.createVectorHelper(1.0, 0.0, 0.0);
         float var11 = (float)var3.getLook(par1).dotProduct(var10);
         if (var11 < 0.0F) {
            var11 = 0.0F;
         }

         if (var11 > 0.0F) {
            float[] var12 = var2.provider.calcSunriseSunsetColors(var2.getCelestialAngle(par1), par1);
            if (var12 != null) {
               var11 *= var12[3];
               this.field_317 = this.field_317 * (1.0F - var11) + var12[0] * var11;
               this.field_318 = this.field_318 * (1.0F - var11) + var12[1] * var11;
               this.fogColorBlue = this.fogColorBlue * (1.0F - var11) + var12[2] * var11;
            }
         }
      }

      this.field_317 = this.field_317 + (var6 - this.field_317) * var4;
      this.field_318 = this.field_318 + (var7 - this.field_318) * var4;
      this.fogColorBlue = this.fogColorBlue + (var8 - this.fogColorBlue) * var4;
      float var24 = var2.getRainStrength(par1);
      if (var24 > 0.0F) {
         float var26 = 1.0F - var24 * 0.54761904F * 0.9130435F;
         float var28 = 1.0F - var24 * 1.6470588F * 0.24285714F;
         this.field_317 *= var26;
         this.field_318 *= var26;
         this.fogColorBlue *= var28;
      }

      float var27 = var2.getWeightedThunderStrength(par1);
      if (var27 > 0.0F) {
         float var29 = 1.0F - var27 * 4.0454545F * 0.123595506F;
         this.field_317 *= var29;
         this.field_318 *= var29;
         this.fogColorBlue *= var29;
      }

      Block var30 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var3, par1);
      if (this.cloudFog) {
         Vec3 var13 = var2.getCloudColour(par1);
         this.field_317 = (float)var13.xCoord;
         this.field_318 = (float)var13.yCoord;
         this.fogColorBlue = (float)var13.zCoord;
      } else if (var30.getMaterial() == Material.water) {
         float var31 = (float)EnchantmentHelper.getRespiration(var3) * 0.53968257F * 0.3705882F;
         this.field_317 = 0.02F + var31;
         this.field_318 = 0.02F + var31;
         this.fogColorBlue = 0.2F + var31;
         Vec3 var14 = CustomColorizer.getUnderwaterColor(
            this.mc.theWorld, this.mc.renderViewEntity.posX, this.mc.renderViewEntity.posY + 1.0, this.mc.renderViewEntity.posZ
         );
         if (var14 != null) {
            this.field_317 = (float)var14.xCoord;
            this.field_318 = (float)var14.yCoord;
            this.fogColorBlue = (float)var14.zCoord;
         }
      } else if (var30.getMaterial() == Material.lava) {
         this.field_317 = 0.6F;
         this.field_318 = 0.1F;
         this.fogColorBlue = 0.0F;
      }

      float var32 = this.fogColor2 + (this.fogColor1 - this.fogColor2) * par1;
      this.field_317 *= var32;
      this.field_318 *= var32;
      this.fogColorBlue *= var32;
      double var33 = var2.provider.getVoidFogYFactor();
      if (!Config.method_373()) {
         var33 = 1.0;
      }

      double var16 = (var3.lastTickPosY + (var3.posY - var3.lastTickPosY) * (double)par1) * var33;
      if (var3.isPotionActive(Potion.blindness)) {
         int var18 = var3.getActivePotionEffect(Potion.blindness).getDuration();
         if (var18 < 20) {
            var16 *= (double)(1.0F - (float)var18 / 20.0F);
         } else {
            var16 = 0.0;
         }
      }

      if (var16 < 1.0) {
         if (var16 < 0.0) {
            var16 = 0.0;
         }

         var16 *= var16;
         this.field_317 *= (float)var16;
         this.field_318 *= (float)var16;
         this.fogColorBlue *= (float)var16;
      }

      if (this.bossColorModifier > 0.0F) {
         float var35 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * par1;
         this.field_317 = this.field_317 * (1.0F - var35) + this.field_317 * 0.65F * 1.0769231F * var35;
         this.field_318 = this.field_318 * (1.0F - var35) + this.field_318 * 1.1714287F * 0.5121951F * var35;
         this.fogColorBlue = this.fogColorBlue * (1.0F - var35) + this.fogColorBlue * 1.4489796F * 0.41408452F * var35;
      }

      if (var3.isPotionActive(Potion.nightVision)) {
         float var36 = this.getNightVisionBrightness(this.mc.thePlayer, par1);
         float var19 = 1.0F / this.field_317;
         if (var19 > 1.0F / this.field_318) {
            var19 = 1.0F / this.field_318;
         }

         if (var19 > 1.0F / this.fogColorBlue) {
            var19 = 1.0F / this.fogColorBlue;
         }

         this.field_317 = this.field_317 * (1.0F - var36) + this.field_317 * var19 * var36;
         this.field_318 = this.field_318 * (1.0F - var36) + this.field_318 * var19 * var36;
         this.fogColorBlue = this.fogColorBlue * (1.0F - var36) + this.fogColorBlue * var19 * var36;
      }

      if (this.mc.gameSettings.anaglyph) {
         float var37 = (this.field_317 * 30.0F + this.field_318 * 59.0F + this.fogColorBlue * 11.0F) / 100.0F;
         float var38 = (this.field_317 * 30.0F + this.field_318 * 70.0F) / 100.0F;
         float var20 = (this.field_317 * 30.0F + this.fogColorBlue * 70.0F) / 100.0F;
         this.field_317 = var37;
         this.field_318 = var38;
         this.fogColorBlue = var20;
      }

      GL11.glClearColor(this.field_317, this.field_318, this.fogColorBlue, 0.0F);
   }

   private void setupFog(int par1, float par2) {
      EntityLivingBase var3 = this.mc.renderViewEntity;
      boolean var4 = false;
      this.fogStandard = false;
      if (var3 instanceof EntityPlayer) {
         var4 = ((EntityPlayer)var3).capabilities.isCreativeMode;
      }

      if (par1 == 999) {
         GL11.glFog(2918, this.setFogColorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
         GL11.glFogi(2917, 9729);
         GL11.glFogf(2915, 0.0F);
         GL11.glFogf(2916, 8.0F);
         if (GLContext.getCapabilities().GL_NV_fog_distance) {
            GL11.glFogi(34138, 34139);
         }

         GL11.glFogf(2915, 0.0F);
      } else {
         GL11.glFog(2918, this.setFogColorBuffer(this.field_317, this.field_318, this.fogColorBlue, 1.0F));
         GL11.glNormal3f(0.0F, -1.0F, 0.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         Block var5 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, var3, par2);
         if (var3.isPotionActive(Potion.blindness)) {
            float var6 = 5.0F;
            int var7 = var3.getActivePotionEffect(Potion.blindness).getDuration();
            if (var7 < 20) {
               var6 = 5.0F + (this.farPlaneDistance - 5.0F) * (1.0F - (float)var7 / 20.0F);
            }

            GL11.glFogi(2917, 9729);
            if (par1 < 0) {
               GL11.glFogf(2915, 0.0F);
               GL11.glFogf(2916, var6 * 8.25F * 0.0969697F);
            } else {
               GL11.glFogf(2915, var6 * 1.5F * 0.16666667F);
               GL11.glFogf(2916, var6);
            }

            if (Config.isFogFancy()) {
               GL11.glFogi(34138, 34139);
            }
         } else if (this.cloudFog) {
            GL11.glFogi(2917, 2048);
            GL11.glFogf(2914, 0.1F);
         } else if (var5.getMaterial() == Material.water) {
            GL11.glFogi(2917, 2048);
            if (var3.isPotionActive(Potion.waterBreathing)) {
               GL11.glFogf(2914, 0.05F);
            } else {
               GL11.glFogf(2914, 0.1F - (float)EnchantmentHelper.getRespiration(var3) * 0.089999996F * 0.33333334F);
            }

            if (Config.isClearWater()) {
               GL11.glFogf(2914, 0.02F);
            }
         } else if (var5.getMaterial() == Material.lava) {
            GL11.glFogi(2917, 2048);
            GL11.glFogf(2914, 2.0F);
         } else {
            float var10 = this.farPlaneDistance;
            try { if (com.cheatbreaker.client.custom.opt.OptHooks.disableFog()) var10 *= 4.0F; } catch (Throwable ignored) {}
            this.fogStandard = true;
            if (Config.method_373() && this.mc.theWorld.provider.getWorldHasVoidParticles() && !var4) {
               double var12 = (double)((var3.getBrightnessForRender(par2) & 15728640) >> 20) / 16.0
                  + (var3.lastTickPosY + (var3.posY - var3.lastTickPosY) * (double)par2 + 4.0) / 32.0;
               if (var12 < 1.0) {
                  if (var12 < 0.0) {
                     var12 = 0.0;
                  }

                  var12 *= var12;
                  float var9 = 100.0F * (float)var12;
                  if (var9 < 5.0F) {
                     var9 = 5.0F;
                  }

                  if (var10 > var9) {
                     var10 = var9;
                  }
               }
            }

            GL11.glFogi(2917, 9729);
            if (par1 < 0) {
               GL11.glFogf(2915, 0.0F);
               GL11.glFogf(2916, var10);
            } else {
               GL11.glFogf(2915, var10 * Config.getFogStart());
               GL11.glFogf(2916, var10);
            }

            if (GLContext.getCapabilities().GL_NV_fog_distance) {
               if (Config.isFogFancy()) {
                  GL11.glFogi(34138, 34139);
               }

               if (Config.isFogFast()) {
                  GL11.glFogi(34138, 34140);
               }
            }

            if (this.mc.theWorld.provider.doesXZShowFog((int)var3.posX, (int)var3.posZ)) {
               var10 = this.farPlaneDistance;
               GL11.glFogf(2915, var10 * 2.45F * 0.020408163F);
               GL11.glFogf(2916, var10);
            }
         }

         GL11.glEnable(2903);
         GL11.glColorMaterial(1028, 4608);
      }
   }

   private FloatBuffer setFogColorBuffer(float par1, float par2, float par3, float par4) {
      ((Buffer)this.fogColorBuffer).clear();
      this.fogColorBuffer.put(par1).put(par2).put(par3).put(par4);
      ((Buffer)this.fogColorBuffer).flip();
      return this.fogColorBuffer;
   }

   public MapItemRenderer getMapItemRenderer() {
      return this.theMapItemRenderer;
   }

   private void waitForServerThread() {
      this.serverWaitTimeCurrent = 0;
      if (!Config.method_370()) {
         this.lastServerTime = 0L;
         this.lastServerTicks = 0;
      } else if (this.mc.getIntegratedServer() != null) {
         IntegratedServer var1 = this.mc.getIntegratedServer();
         boolean var2 = this.mc.isGamePaused();
         if (!var2 && !(this.mc.currentScreen instanceof GuiDownloadTerrain)) {
            if (this.serverWaitTime > 0) {
               Config.sleep((long)this.serverWaitTime);
               this.serverWaitTimeCurrent = this.serverWaitTime;
            }

            long var3 = System.nanoTime() / 1000000L;
            if (this.lastServerTime != 0L && this.lastServerTicks != 0) {
               long var4 = var3 - this.lastServerTime;
               if (var4 < 0L) {
                  this.lastServerTime = var3;
                  var4 = 0L;
               }

               if (var4 >= 50L) {
                  this.lastServerTime = var3;
                  int var5 = var1.getTickCounter();
                  int var6 = var5 - this.lastServerTicks;
                  if (var6 < 0) {
                     this.lastServerTicks = var5;
                     var6 = 0;
                  }

                  if (var6 < 1 && this.serverWaitTime < 100) {
                     this.serverWaitTime += 2;
                  }

                  if (var6 > 1 && this.serverWaitTime > 0) {
                     this.serverWaitTime--;
                  }

                  this.lastServerTicks = var5;
               }
            } else {
               this.lastServerTime = var3;
               this.lastServerTicks = var1.getTickCounter();
               this.field_320 = 1.0F;
               this.field_319 = 50.0F;
            }
         } else {
            if (this.mc.currentScreen instanceof GuiDownloadTerrain) {
               Config.sleep(20L);
            }

            this.lastServerTime = 0L;
            this.lastServerTicks = 0;
         }
      }
   }

   private void showLagometer(long tickTimeNano, long chunkTimeNano) {
      if (this.mc.gameSettings.ofLagometer || this.showExtendedDebugInfo) {
         if (this.prevFrameTimeNano == -1L) {
            this.prevFrameTimeNano = System.nanoTime();
         }

         long var5 = System.nanoTime();
         int var7 = this.debugViewDirection_2 & this.longArray.length - 1;
         this.longArray2[var7] = tickTimeNano;
         this.longArray3[var7] = chunkTimeNano;
         this.longArray4[var7] = (long)this.serverWaitTimeCurrent;
         this.longArray[var7] = var5 - this.prevFrameTimeNano;
         this.debugViewDirection_2++;
         this.prevFrameTimeNano = var5;
         GL11.glClear(256);
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GL11.glEnable(2903);
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, (double)this.mc.field_739, (double)this.mc.field_740, 0.0, 1000.0, 3000.0);
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
         GL11.glLineWidth(1.0F);
         GL11.glDisable(3553);
         Tessellator var8 = Tessellator.instance;
         var8.startDrawing(1);

         for (int var9 = 0; var9 < this.longArray.length; var9++) {
            int var10 = (var9 - this.debugViewDirection_2 & this.longArray.length - 1) * 255 / this.longArray.length;
            long var11 = this.longArray[var9] / 200000L;
            float var13 = (float)this.mc.field_740;
            var8.setColorOpaque_I(-16777216 + var10 * 256);
            var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 - (float)var11 + 0.5F), 0.0);
            var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + 0.5F), 0.0);
            var13 -= (float)var11;
            long var14 = this.longArray2[var9] / 200000L;
            var8.setColorOpaque_I(-16777216 + var10 * 65536 + var10 * 256 + var10 * 1);
            var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + 0.5F), 0.0);
            var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + (float)var14 + 0.5F), 0.0);
            var13 += (float)var14;
            long var16 = this.longArray3[var9] / 200000L;
            var8.setColorOpaque_I(-16777216 + var10 * 65536);
            var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + 0.5F), 0.0);
            var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + (float)var16 + 0.5F), 0.0);
            var13 += (float)var16;
            long var18 = this.longArray4[var9];
            if (var18 > 0L) {
               long var20 = var18 * 1000000L / 200000L;
               var8.setColorOpaque_I(-16777216 + var10 * 1);
               var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + 0.5F), 0.0);
               var8.addVertex((double)((float)var9 + 0.5F), (double)(var13 + (float)var20 + 0.5F), 0.0);
            }
         }

         var8.draw();
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glEnable(3553);
      }
   }

   private void frameFinish() {
      if (this.mc.theWorld != null) {
         long var1 = System.currentTimeMillis();
         if (var1 > this.lastErrorCheckTimeMs + 10000L) {
            this.lastErrorCheckTimeMs = var1;
            int var2 = GL11.glGetError();
            if (var2 != 0) {
               String var3 = GLU.gluErrorString(var2);
               ChatComponentText var4 = new ChatComponentText("§eOpenGL Error§f: " + var2 + " (" + var3 + ")");
               this.mc.ingameGUI.getChatGUI().printChatMessage(var4);
            }
         }
      }
   }

   private void updateMainMenu(GuiMainMenu mainGui) {
      try {
         String var2 = null;
         Calendar var3 = Calendar.getInstance();
         var3.setTime(new Date());
         int var4 = var3.get(5);
         int var5 = var3.get(2) + 1;
         if (var4 == 8 && var5 == 4) {
            var2 = "Happy birthday, OptiFine!";
         }

         if (var4 == 14 && var5 == 8) {
            var2 = "Happy birthday, sp614x!";
         }

         if (var2 == null) {
            return;
         }

         Field[] var6 = GuiMainMenu.class.getDeclaredFields();

         for (int var7 = 0; var7 < var6.length; var7++) {
            if (var6[var7].getType() == String.class) {
               var6[var7].setAccessible(true);
               var6[var7].set(mainGui, var2);
               break;
            }
         }
      } catch (Throwable var8) {
      }
   }

   public static Minecraft lIIIIlIIllIIlIIlIIIlIIllI(EntityRenderer var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.client.renderer.EntityRenderer.lIIIIlIIllIIlIIlIIIlIIllI(Lnet/minecraft/client/renderer/EntityRenderer;)Lnet/minecraft/client/Minecraft;"
      );
   }
}
