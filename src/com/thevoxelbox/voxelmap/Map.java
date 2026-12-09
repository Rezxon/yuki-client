package com.thevoxelbox.voxelmap;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.module.ModuleRule;
import com.cheatbreaker.client.module.type.MiniMapModule;
import com.thevoxelbox.voxelmap.gui.GuiMinimapOptions;
import com.thevoxelbox.voxelmap.gui.GuiScreenAddWaypoint;
import com.thevoxelbox.voxelmap.gui.overridden.EnumOptionsMinimap;
import com.thevoxelbox.voxelmap.interfaces.IColorManager;
import com.thevoxelbox.voxelmap.interfaces.IDimensionManager;
import com.thevoxelbox.voxelmap.interfaces.IMap;
import com.thevoxelbox.voxelmap.interfaces.IRadar;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.interfaces.IWaypointManager;
import com.thevoxelbox.voxelmap.util.BlockIDRepository;
import com.thevoxelbox.voxelmap.util.CommandServerZanTp;
import com.thevoxelbox.voxelmap.util.EntityWaypointContainer;
import com.thevoxelbox.voxelmap.util.GLBufferedImage;
import com.thevoxelbox.voxelmap.util.GLUtils;
import com.thevoxelbox.voxelmap.util.GameVariableAccessShim;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import com.thevoxelbox.voxelmap.util.LayoutVariables;
import com.thevoxelbox.voxelmap.util.MapChunkCache;
import com.thevoxelbox.voxelmap.util.MapData;
import com.thevoxelbox.voxelmap.util.NetworkUtils;
import com.thevoxelbox.voxelmap.util.ReflectionUtils;
import com.thevoxelbox.voxelmap.util.RenderWaypointContainer;
import com.thevoxelbox.voxelmap.util.Waypoint;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D.Double;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiMemoryErrorScreen;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public class Map implements Runnable, IMap {
   private IVoxelMap master;
   public Minecraft game;
   public String zmodver = "v1.2.0";
   private World world = null;
   private int field_762 = 256;
   private boolean haveRenderManager = false;
   public MapSettingsManager options = null;
   public IRadar radar = null;
   public LayoutVariables layoutVariables = null;
   public IColorManager colorManager = null;
   public IWaypointManager waypointManager = null;
   public IDimensionManager dimensionManager = null;
   private int iMenu = Runtime.getRuntime().availableProcessors();
   public boolean fullscreenMap = this.iMenu > 0;
   private MapData[] mapData = new MapData[4];
   private MapChunkCache[] chunkCache = new MapChunkCache[4];
   private GLBufferedImage[] map = new GLBufferedImage[4];
   private GLBufferedImage roundImage;
   private boolean doFullRender = true;
   private DynamicTexture lightmapTexture = null;
   private boolean lastAboveHorizon = true;
   private final float[] lastLightBrightnessTable = new float[16];
   private float percentX = 0.0F;
   private float percentY = 0.0F;
   private float field_763 = 0.0F;
   private float field_764 = 0.0F;
   private int[] lastLightmapValues = new int[]{
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216,
      -16777216
   };
   private boolean lastSquareMap = false;
   public boolean needSkyColor = false;
   private boolean threading = true;
   private int field_765 = 0;
   private int scWidth = 0;
   public Random generator = new Random();
   public int field_766 = 1;
   private GuiScreen lastGuiScreen = null;
   private boolean checkMOTD = true;
   public boolean field_767 = false;
   public boolean active = false;
   public int zoom = 2;
   public int worldHeight = 37;
   public int field_768 = 37;
   public int availableProcessors;
   public int scHeight;
   private String worldName = "";
   private String[] sMenu = new String[8];
   private int ztimer = 0;
   private int lastSkyColor = 0;
   private int timer = 0;
   public boolean field_769 = true;
   private boolean needLight;
   public int field_770 = 0;
   public int field_771 = 0;
   private int heightMapFudge = 0;
   private int field_772 = 0;
   private int field_773 = 0;
   private boolean lastBeneathRendering = false;
   public int lastBiome = 0;
   private float lastPotion = 0.0F;
   public float field_774;
   public float field_775;
   public boolean enabled = false;
   public boolean field_776 = false;
   public MinecraftServer server;
   private String error = "";
   public Long newServerTime = 0L;
   public boolean zoomChanged = false;
   public ChatLine mostRecentLine = null;
   private int lastY = this.fullscreenMap ? 2 : 5;
   private int lastImageX = this.fullscreenMap ? 300 : 3000;
   public boolean lastFullscreen = false;
   public int northRotate = 0;
   public Thread zCalc = new Thread(this, "Voxelmap Map Calculation Thread");
   public boolean field_777 = this.fullscreenMap;
   private FontRenderer fontRenderer;
   private int[] wbi = new int[256];
   private boolean worldDownloaderExists = false;
   private boolean tf = false;
   private final int[] lightmapColors = new int[]{
      "minecraftxteria".toLowerCase().hashCode(),
      "jacoboom100".toLowerCase().hashCode(),
      "Laserpigofdoom".toLowerCase().hashCode(),
      "DesignVenomz".toLowerCase().hashCode(),
      "ElectronTowel".toLowerCase().hashCode(),
      "Fighterbear12".toLowerCase().hashCode(),
      "KillmurCS".toLowerCase().hashCode()
   };
   private boolean lastWorldDownloading = false;
   private final Object coordinateLock = new Object();

   public Map(IVoxelMap master) {
      this.master = master;
      this.game = GameVariableAccessShim.getMinecraft();
      this.options = master.getMapOptions();
      this.radar = master.getRadar();
      this.colorManager = master.getColorManager();
      this.waypointManager = master.getWaypointManager();
      this.dimensionManager = master.getDimensionManager();
      this.layoutVariables = new LayoutVariables();

      try {
         NetworkUtils.enumerateInterfaces();
      } catch (SocketException var6) {
         System.err.println("could not get network interface addresses");
         var6.printStackTrace();
      }

      ArrayList var2 = new ArrayList();
      var2.addAll(Arrays.asList(this.game.gameSettings.keyBindings));
      var2.addAll(Arrays.asList(this.options.keyBindings));
      this.game.gameSettings.keyBindings = (KeyBinding[])var2.toArray(new KeyBinding[var2.size()]);
      this.zCalc.start();
      this.zCalc.setPriority(5);
      this.mapData[0] = new MapData(32, 32);
      this.mapData[1] = new MapData(64, 64);
      this.mapData[2] = new MapData(128, 128);
      this.mapData[3] = new MapData(256, 256);
      this.chunkCache[0] = new MapChunkCache(3, 3, this);
      this.chunkCache[1] = new MapChunkCache(5, 5, this);
      this.chunkCache[2] = new MapChunkCache(9, 9, this);
      this.chunkCache[3] = new MapChunkCache(17, 17, this);
      this.map[0] = new GLBufferedImage(32, 32, 6);
      this.map[1] = new GLBufferedImage(64, 64, 6);
      this.map[2] = new GLBufferedImage(128, 128, 6);
      this.map[3] = new GLBufferedImage(256, 256, 6);
      this.roundImage = new GLBufferedImage(128, 128, 6);
      this.sMenu[0] = EnumChatFormatting.DARK_RED
         + "VoxelMap"
         + EnumChatFormatting.WHITE
         + "! "
         + this.zmodver
         + " "
         + I18nUtils.getString("minimap.ui.welcome1");
      this.sMenu[1] = I18nUtils.getString("minimap.ui.welcome2");
      this.sMenu[2] = I18nUtils.getString("minimap.ui.welcome3");
      this.sMenu[3] = I18nUtils.getString("minimap.ui.welcome4");
      this.sMenu[4] = EnumChatFormatting.AQUA
         + MapSettingsManager.getKeyDisplayString(this.options.keyBinding.getKeyCode())
         + EnumChatFormatting.WHITE
         + ": "
         + I18nUtils.getString("minimap.ui.welcome5a")
         + ", "
         + EnumChatFormatting.AQUA
         + ": "
         + MapSettingsManager.getKeyDisplayString(this.options.keyBindMenu.getKeyCode())
         + EnumChatFormatting.WHITE
         + ": "
         + I18nUtils.getString("minimap.ui.welcome5b");
      this.sMenu[5] = EnumChatFormatting.AQUA
         + MapSettingsManager.getKeyDisplayString(this.options.keyBinding2.getKeyCode())
         + EnumChatFormatting.WHITE
         + ": "
         + I18nUtils.getString("minimap.ui.welcome6");
      this.sMenu[6] = EnumChatFormatting.AQUA
         + MapSettingsManager.getKeyDisplayString(this.options.keyBinding3.getKeyCode())
         + EnumChatFormatting.WHITE
         + ": "
         + I18nUtils.getString("minimap.ui.welcome7");
      this.sMenu[7] = EnumChatFormatting.WHITE
         + MapSettingsManager.getKeyDisplayString(this.options.keyBinding.getKeyCode())
         + EnumChatFormatting.GRAY
         + ": "
         + I18nUtils.getString("minimap.ui.welcome8");
      if (GLUtils.fboEnabled) {
         GLUtils.setupFBO();
      }

      RenderManager var3 = RenderManager.instance;
      if (var3 != null) {
         Object var4 = ReflectionUtils.getPrivateFieldValueByType(var3, RenderManager.class, Map.class);
         if (var4 == null) {
            System.out.println("could not get entityRenderMap");
         } else {
            RenderWaypointContainer var5 = new RenderWaypointContainer(this.options);
            ((HashMap)var4).put(EntityWaypointContainer.class, var5);
            var5.setRenderManager(RenderManager.instance);
            this.haveRenderManager = true;
         }
      }
   }

   @Override
   public void forceFullRender(boolean forceFullRender) {
      this.field_769 = forceFullRender;
   }

   @Override
   public float method_584() {
      return this.field_774;
   }

   @Override
   public float method_583() {
      return this.field_775;
   }

   @Override
   public void run() {
      if (this.game != null) {
         while (true) {
            while (!this.field_777) {
               synchronized (this.zCalc) {
                  try {
                     this.zCalc.wait(0L);
                  } catch (InterruptedException var5) {
                  }
               }
            }

            for (this.active = true; this.game.thePlayer != null && this.active; this.active = false) {
               if (!this.options.field_633) {
                  try {
                     this.mapCalc(this.field_769);
                     if (!this.field_769) {
                        boolean var10 = !this.options.filtering && !this.worldDownloaderExists;
                        this.chunkCache[this.zoom].centerChunks(this.field_770, this.field_771);
                        this.chunkCache[this.zoom].calculateChunks(var10);
                        if (var10 != (!this.options.filtering && !this.worldDownloaderExists)) {
                           this.setChunksIsModifed(true);
                        }
                     }
                  } catch (Exception var9) {
                  }
               }

               this.field_769 = this.needLight;
               this.needLight = false;
            }

            synchronized (this.zCalc) {
               try {
                  this.zCalc.wait(0L);
               } catch (InterruptedException var7) {
               }
            }
         }
      }
   }

   @Override
   public void onTickInGame(Minecraft mc) {
      this.northRotate = this.options.oldNorth ? 90 : 0;
      if (this.game == null) {
         this.game = mc;
      }

      if (this.fontRenderer == null) {
         this.fontRenderer = this.game.fontRendererObj;
      }

      if (GLUtils.textureManager == null) {
         GLUtils.textureManager = this.game.getTextureManager();
      }

      if (this.lightmapTexture == null) {
         this.lightmapTexture = this.getLightmapTexture();
      }

      if (!this.haveRenderManager) {
         RenderManager var2 = RenderManager.instance;
         if (var2 != null) {
            Object var3 = ReflectionUtils.getPrivateFieldValueByType(var2, RenderManager.class, java.util.Map.class);
            if (var3 != null) {
               RenderWaypointContainer var4 = new RenderWaypointContainer(this.options);
               ((HashMap)var3).put(EntityWaypointContainer.class, var4);
               var4.setRenderManager(RenderManager.instance);
               this.haveRenderManager = true;
            }
         }
      }

      if (this.game.currentScreen == null && this.options.keyBindMenu.isPressed()) {
         this.field_766 = 0;
         if (this.options.welcome) {
            this.options.welcome = false;
            this.options.saveAll();
         }

         this.game.displayGuiScreen(new GuiMinimapOptions(this.master));
      }

      if (this.game.currentScreen == null && this.options.keyBinding3.isPressed()) {
         this.field_766 = 0;
         if (this.options.welcome) {
            this.options.welcome = false;
            this.options.saveAll();
         }

         float var9;
         float var12;
         float var13;
         if (this.waypointManager.getWaypoints().size() == 0) {
            var9 = 0.0F;
            var12 = 1.0F;
            var13 = 0.0F;
         } else {
            var9 = this.generator.nextFloat();
            var12 = this.generator.nextFloat();
            var13 = this.generator.nextFloat();
         }

         TreeSet var5 = new TreeSet();
         var5.add(this.game.thePlayer.dimension);
         Waypoint var6 = new Waypoint(
            "",
            GameVariableAccessShim.xCoord(),
            GameVariableAccessShim.zCoord(),
            GameVariableAccessShim.yCoord() - 1,
            true,
            var9,
            var12,
            var13,
            "",
            this.master.getWaypointManager().getCurrentSubworldDescriptor(),
            var5
         );
         var6.string = CheatBreaker.getInstance().getNetHandler().getWorld();
         this.game.displayGuiScreen(new GuiScreenAddWaypoint(this.master, null, var6, false));
      }

      if (this.game.currentScreen == null && this.options.keyBindMobToggle.isPressed()) {
         if (this.options.welcome) {
            this.options.welcome = false;
            this.options.saveAll();
         }

         this.master.getRadarOptions().setOptionValue(EnumOptionsMinimap.SHOWRADAR, 0);
         this.options.saveAll();
      }

      if (this.game.currentScreen == null && this.options.keyBinding.isPressed()) {
         if (this.options.welcome) {
            this.options.welcome = false;
            this.options.saveAll();
         }

         this.setZoom();
      }

      if (this.game.currentScreen == null && this.options.keyBinding2.isPressed()) {
         if (this.options.welcome) {
            this.options.welcome = false;
            this.options.saveAll();
         }

         this.field_767 = !this.field_767;
         if (this.zoom == 3) {
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (0.5x)";
         } else if (this.zoom == 2) {
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (1.0x)";
         } else if (this.zoom == 1) {
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (2.0x)";
         } else {
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (4.0x)";
         }
      }

      this.checkForChanges();
      if (this.game.currentScreen instanceof GuiGameOver && !(this.lastGuiScreen instanceof GuiGameOver)) {
         this.waypointManager.handleDeath();
      }

      this.lastGuiScreen = this.game.currentScreen;
      this.waypointManager.moveWaypointEntityToBack();
      this.getCurrentLightAndSkyColor();
      if (this.field_777) {
         if (!this.zCalc.isAlive() && this.field_777) {
            this.zCalc = new Thread(this, "Map Calculation");
            this.zCalc.setPriority(5);
            this.zCalc.start();
         }

         if (!(this.game.currentScreen instanceof GuiGameOver) && !(this.game.currentScreen instanceof GuiMemoryErrorScreen)) {
            synchronized (this.zCalc) {
               this.zCalc.notify();
            }
         }
      } else if (!this.field_777) {
         if (!this.options.field_633 && (MiniMapModule.state == ModuleRule.MINIMAP_ALLOWED || MiniMapModule.state == ModuleRule.SCOREBOARD)) {
            this.mapCalc(this.field_769);
            if (!this.field_769) {
               boolean var11 = !this.options.filtering && !this.worldDownloaderExists;
               this.chunkCache[this.zoom].centerChunks(this.field_770, this.field_771);
               this.chunkCache[this.zoom].calculateChunks(var11);
            }
         }

         this.field_769 = false;
      }

      if (this.field_766 == 1 && !this.options.welcome) {
         this.field_766 = 0;
      }

      if ((!mc.gameSettings.hideGUI || this.game.currentScreen != null)
         && (this.options.field_631 || this.game.currentScreen == null || this.game.currentScreen instanceof GuiChat)
         && !Keyboard.isKeyDown(61)) {
         this.checkMOTD = true;
      } else {
         this.checkMOTD = false;
      }

      this.lastPotion = GameVariableAccessShim.rotationYaw() + (float)180 + (float)this.northRotate;

      while (this.lastPotion >= (float)360) {
         this.lastPotion -= (float)360;
      }

      while (this.lastPotion < 0.0F) {
         this.lastPotion += (float)360;
      }

      if (!this.worldName.equals("") && this.ztimer == 0) {
         this.ztimer = 500;
      }

      if (this.ztimer > 0) {
         this.ztimer--;
      }

      if (this.ztimer == 0 && !this.worldName.equals("")) {
         this.worldName = "";
      }

      if (this.checkMOTD && (MiniMapModule.state == ModuleRule.MINIMAP_ALLOWED || MiniMapModule.state == ModuleRule.SCOREBOARD)) {
         this.drawMinimap(mc);
      }

      this.timer = this.timer > 5000 ? 0 : this.timer + 1;
      if (this.timer == 5000 && this.game.thePlayer.dimension == 0) {
         this.waypointManager.check2dWaypoints();
      }
   }

   private DynamicTexture getLightmapTexture() {
      Object var1 = ReflectionUtils.getPrivateFieldValueByType(this.game.entityRenderer, EntityRenderer.class, DynamicTexture.class);
      return var1 == null ? null : (DynamicTexture)var1;
   }

   public void getCurrentLightAndSkyColor() {
      if (this.haveRenderManager) {
         if (this.game.gameSettings.getGamma() != this.percentX) {
            this.lastAboveHorizon = true;
            this.percentX = this.game.gameSettings.getGamma();
         }

         for (int var1 = 0; var1 < 16; var1++) {
            if (this.world.provider.lightBrightnessTable[var1] != this.lastLightBrightnessTable[var1]) {
               this.lastAboveHorizon = true;
               this.lastLightBrightnessTable[var1] = this.world.provider.lightBrightnessTable[var1];
            }
         }

         float var7 = this.world.getSunBrightness(1.0F);
         if ((double)Math.abs(this.percentY - var7) > 0.008865979839073203 * 1.1279069F
            || (double)var7 == 1.0 && var7 != this.percentY
            || (double)var7 == 0.0 && var7 != this.percentY) {
            this.lastAboveHorizon = true;
            this.needSkyColor = true;
            this.percentY = var7;
         }

         float var2 = 0.0F;
         if (this.game.thePlayer.isPotionActive(Potion.nightVision)) {
            int var3 = this.game.thePlayer.getActivePotionEffect(Potion.nightVision).getDuration();
            var2 = var3 > 200
               ? 1.0F
               : 1.0384616F * 0.67407405F + MathHelper.sin(((float)var3 - 1.0F) * 7.1289988F * 0.44067797F * 0.09583334F * 2.0869565F) * 0.24615385F * 1.21875F;
         }

         if (this.field_764 != var2) {
            this.field_764 = var2;
            this.lastAboveHorizon = true;
         }

         int var8 = this.world.lastLightningBolt;
         if (this.field_763 != (float)var8) {
            this.field_763 = (float)var8;
            this.lastAboveHorizon = true;
         }

         boolean var4 = (this.timer - 50) % (this.game.thePlayer.dimension != -1 ? 500 : (this.lastLightBrightnessTable[0] == 0.0F ? 250 : 5000)) == 0;
         if (this.options.waterTransparency && (this.lastAboveHorizon || var4 || this.options.biomes)) {
            this.wbi = (int[])this.lightmapTexture.getTextureData().clone();
            byte var5 = 0;
            if (this.options.biomes) {
               var5 = 8;
            }

            for (int var6 = 0; var6 < 16; var6++) {
               if (this.wbi[var6 * 16 + var5] != this.lastLightmapValues[var6]) {
                  this.lastAboveHorizon = false;
               }
            }
         }

         boolean var9 = this.game.thePlayer.getPosition(0.0F).yCoord >= this.world.getHorizon();
         if (var9 != this.threading) {
            this.needSkyColor = true;
            this.threading = var9;
         }

         int var10 = this.world.a_(GameVariableAccessShim.xCoord(), GameVariableAccessShim.zCoord()).biomeID;
         if (var10 != this.field_765) {
            this.needSkyColor = true;
            this.field_765 = var10;
         }

         if (this.needSkyColor || var4) {
            this.colorManager.setSkyColor(this.getSkyColor());
         }
      }
   }

   private int getSkyColor() {
      this.needSkyColor = false;
      boolean var1 = this.game.thePlayer.getPosition(0.0F).yCoord >= this.world.getHorizon();
      float[] var2 = new float[16];
      FloatBuffer var3 = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(3106, var3);
      var3.get(var2);
      double var4 = (double)var2[0];
      double var6 = (double)var2[1];
      double var8 = (double)var2[2];
      int var10 = -16777216 + (int)(var4 * (double)255) * 65536 + (int)(var6 * (double)255) * 256 + (int)(var8 * (double)255);
      if (this.game.theWorld.provider.isSurfaceWorld() && this.game.gameSettings.getOptionFloatValue(GameSettings.Options.RENDER_DISTANCE) >= (float)4) {
         double var11;
         double var13;
         double var15;
         if (!var1) {
            var15 = 0.0;
            var13 = 0.0;
            var11 = 0.0;
         } else {
            Vec3 var17 = this.world.getSkyColor(this.game.thePlayer, 0.0F);
            var11 = var17.xCoord;
            var13 = var17.yCoord;
            var15 = var17.zCoord;
            if (this.world.provider.isSkyColored()) {
               var11 = var11 * 0.056521741437438815 * 3.5384614F + 1.1818181F * 0.0338461546414703;
               var13 = var13 * 0.24050632616520853 * 0.83157897F + 0.0338461546414703 * 1.1818181F;
               var15 = var15 * 0.3666666836650284 * 1.6363636F + 0.08695652F * 1.1499999957159162;
            }
         }

         boolean var23 = this.world.provider.doesXZShowFog(GameVariableAccessShim.xCoord(), GameVariableAccessShim.zCoord());
         float var18 = this.game.gameSettings.getOptionFloatValue(GameSettings.Options.RENDER_DISTANCE) * (float)16;
         float var19 = 0.0F;
         float var20 = 0.0F;
         if (var23) {
            var19 = var18 * 2.7941177F * 0.017894737F;
            var20 = Math.min(var18, (float)192) * 0.5294118F * 0.9444444F;
         } else {
            var20 = var18 * 1.5263158F * 0.5241379F;
         }

         float var21 = Math.max(
            0.0F, Math.min(1.0F, (var20 - ((float)GameVariableAccessShim.yCoord() - (float)this.game.theWorld.getHorizon())) / (var20 - var19))
         );
         int var22 = (int)(var21 * (float)255) * 16777216 + (int)(var11 * (double)255) * 65536 + (int)(var13 * (double)255) * 256 + (int)(var15 * (double)255);
         return this.colorManager.colorAdder(var22, var10);
      } else {
         return var10;
      }
   }

   @Override
   public void drawMinimap(Minecraft mc) {
      int var2 = 1;

      while (this.game.field_739 / (var2 + 1) >= 320 && this.game.field_740 / (var2 + 1) >= 240) {
         var2++;
      }

      var2 += this.field_767 ? 0 : this.options.field_640;
      if (var2 == 0) {
         var2 = 1;
      }

      double var3 = (double)(this.game.field_739 / var2);
      double var5 = (double)(this.game.field_740 / var2);
      this.availableProcessors = MathHelper.ceiling_double_int(var3);
      this.scHeight = MathHelper.ceiling_double_int(var5);
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, var3, var5, 0.0, (double)1000, (double)3000);
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, (float)-2000);
      if (this.options.field_641 != 0 && this.options.field_641 != 3) {
         this.worldHeight = this.availableProcessors - 37;
      } else {
         this.worldHeight = 37;
      }

      if (this.options.field_641 != 0 && this.options.field_641 != 1) {
         this.field_768 = this.scHeight - 37;
      } else {
         this.field_768 = 37;
      }

      GL11.glEnable(3042);
      HudCache.glBlendFunc(770, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (!this.options.field_633 && (MiniMapModule.state == ModuleRule.MINIMAP_ALLOWED || MiniMapModule.state == ModuleRule.SCOREBOARD)) {
         GL11.glEnable(2929);
         if (this.field_767) {
            this.renderMapFull(this.availableProcessors, this.scHeight);
         } else {
            this.renderMap(this.worldHeight, this.field_768, var2);
         }

         GL11.glDisable(2929);
         if (this.radar != null && this.options.radarAllowed && !this.field_767) {
            this.layoutVariables.updateVars(var2, this.worldHeight, this.field_768, this.zoom);
            this.radar.OnTickInGame(mc, this.layoutVariables);
         }

         if (!this.field_767) {
            this.drawDirections(this.worldHeight, this.field_768);
         }

         if ((this.options.field_637 || this.field_767) && !this.options.field_633) {
            if (this.field_767) {
               this.drawArrow(this.availableProcessors / 2, this.scHeight / 2);
            } else {
               this.drawArrow(this.worldHeight, this.field_768);
            }
         }

         if (this.lastWorldDownloading) {
            GLUtils.img(new ResourceLocation("voxelmap/lang/i18n.txt"));
            GLUtils.drawPre();
            GLUtils.setMap(this.worldHeight, this.field_768);
            GLUtils.drawPost();
         }
      }

      if (this.options.showUnderMenus && !CheatBreaker.getInstance().getModuleManager().coordinatesModule.isIsEditable()) {
         this.showCoords(this.worldHeight, this.field_768);
      }

      if (this.field_766 > 0) {
      }

      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glMatrixMode(5889);
      GL11.glPopMatrix();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
   }

   private void checkForChanges() {
      boolean var1 = false;
      MinecraftServer var2 = MinecraftServer.getServer();
      if (var2 != null && var2 != this.server) {
         this.server = var2;
         ICommandManager var3 = var2.getCommandManager();
         ServerCommandManager var4 = (ServerCommandManager)var3;
         var4.registerCommand(new CommandServerZanTp(this.waypointManager));
      }

      if (this.zoomChanged) {
         this.checkPermissionMessages();
      }

      if (GameVariableAccessShim.getWorld() != null && !GameVariableAccessShim.getWorld().equals(this.world)) {
         String var9;
         if (this.game.isJava64bit()) {
            var9 = this.getMapName();
         } else {
            var9 = this.getServerName();
            if (var9 != null) {
               var9 = var9.toLowerCase();
            }
         }

         if (!this.error.equals(var9) && var9 != null && !var9.equals("")) {
            this.lightmapTexture = this.getLightmapTexture();
            var1 = true;
            this.error = var9;
            this.waypointManager.loadWaypoints();
            this.options.radarAllowed = this.radar != null;
            this.options.cavesAllowed = this.radar != null;
            if (!this.game.isJava64bit()) {
               this.newServerTime = System.currentTimeMillis();
               this.zoomChanged = true;
            }

            this.dimensionManager.populateDimensions();
            this.lastWorldDownloading = false;
            if (this.game.thePlayer != null) {
               try {
                  Method var10 = ReflectionUtils.getMethodByType(0, EntityPlayer.class, String.class);
                  int var5 = ((String)var10.invoke(this.game.thePlayer)).toLowerCase().hashCode();

                  for (int var6 = 0; var6 < this.lightmapColors.length; var6++) {
                     if (var5 == this.lightmapColors[var6]) {
                        this.lastWorldDownloading = true;
                     }
                  }
               } catch (Exception var7) {
               }
            }
         }

         var1 = true;
         this.world = GameVariableAccessShim.getWorld();
         this.waypointManager.newWorld(this.game.thePlayer.dimension);
         this.dimensionManager.enteredDimension(this.world.provider.dimensionId);
      }

      if (this.colorManager.checkForChanges()) {
         var1 = true;
      }

      if (this.options.isChanged()) {
         var1 = true;
      }

      if (var1) {
         this.field_769 = true;
      }

      if (this.worldDownloaderExists && !this.tf) {
         this.setChunksIsModifed(true);
      }

      this.tf = this.worldDownloaderExists;
   }

   public String getMapName() {
      return this.game.getIntegratedServer().getWorldName();
   }

   public String getServerName() {
      try {
         ServerData var1 = this.game.getCurrentServerData();
         if (var1 != null) {
            boolean var2 = false;
            if (var1.populationInfo == null && var1.serverMOTD == null) {
               try {
                  String var3 = var1.serverIP;
                  int var4 = var3.lastIndexOf(":");
                  if (var4 != -1) {
                     var3 = var3.substring(0, var4);
                  }

                  InetAddress var5 = Inet4Address.getByName(var3);
                  var2 = NetworkUtils.isOnLan(var5);
               } catch (Exception var6) {
                  System.err.println("Error resolving address as part of LAN check (will assume internet server)");
                  var6.printStackTrace();
               }
            }

            if (var2) {
               System.out.println("LAN server detected!");
               return var1.serverName;
            }

            return var1.serverIP;
         }
      } catch (Exception var7) {
         System.err.println("error getting ServerData");
         var7.printStackTrace();
      }

      return "";
   }

   @Override
   public String getCurrentWorldName() {
      return this.error;
   }

   private void checkPermissionMessages() {
      if (System.currentTimeMillis() - this.newServerTime < 5000L) {
         GuiNewChat var1 = this.game.ingameGUI.getChatGUI();
         if (var1 == null) {
            System.out.println("failed to get guiNewChat");
         } else {
            Object var2 = ReflectionUtils.getPrivateFieldValueByType(var1, GuiNewChat.class, List.class, 1);
            if (var2 == null) {
               System.out.println("could not get chatlist");
            } else {
               boolean var3 = false;
               boolean var4 = false;

               for (int var5 = 0; var5 < ((List)var2).size(); var5++) {
                  ChatLine var6 = (ChatLine)((List)var2).get(var5);
                  if (var6.equals(this.mostRecentLine)) {
                     break;
                  }

                  String var7 = var6.getChatComponent().getFormattedText();
                  var7 = var7.replaceAll("ï¿½r", "");
                  if (var7.contains("ï¿½3 ï¿½6 ï¿½3 ï¿½6 ï¿½3 ï¿½6 ï¿½e")) {
                     var3 = true;
                     this.worldName = "Server disabled radar";
                  }

                  if (var7.contains("ï¿½3 ï¿½6 ï¿½3 ï¿½6 ï¿½3 ï¿½6 ï¿½d")) {
                     var4 = true;
                     this.worldName = "Server disabled cavemapping";
                  }
               }

               this.options.radarAllowed = this.options.radarAllowed && !var3;
               this.options.cavesAllowed = this.options.cavesAllowed && !var4;
               this.mostRecentLine = ((List)var2).size() > 0 ? (ChatLine)((List)var2).get(0) : null;
            }
         }
      } else {
         this.zoomChanged = false;
      }
   }

   @Override
   public void setPermissions(boolean hasRadarPermission, boolean hasCavemodePermission) {
      this.options.radarAllowed = hasRadarPermission;
      this.options.cavesAllowed = hasCavemodePermission;
   }

   public void setZoom() {
      if (this.field_766 != 0) {
         this.field_766 = 0;
         if (this.getMenu() != null) {
            this.setMenuNull();
         }
      } else {
         if (this.options.field_638 == 0) {
            this.options.field_638 = 3;
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (0.5x)";
         } else if (this.options.field_638 == 3) {
            this.options.field_638 = 2;
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (1.0x)";
         } else if (this.options.field_638 == 2) {
            this.options.field_638 = 1;
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (2.0x)";
         } else {
            this.options.field_638 = 0;
            this.worldName = I18nUtils.getString("minimap.ui.zoomlevel") + " (4.0x)";
         }

         this.options.saveAll();
         this.map[this.options.field_638].blank();
         this.needLight = true;
         this.field_769 = true;
      }
   }

   private void setChunksIsModifed(boolean modified) {
      Chunk var2 = this.game.theWorld.getChunkFromBlockCoords(this.field_770, this.field_771);
      int var3 = var2.xPosition;
      int var4 = var2.zPosition;
      int var5 = 0;

      for (boolean var6 = true; var6 && var5 < 25; var5++) {
         var6 = false;

         for (int var7 = var3 - var5; var7 <= var3 + var5; var7++) {
            Chunk var8 = this.game.theWorld.getChunkFromChunkCoords(var7, var4 - var5);
            if (var8.isChunkLoaded) {
               var8.isModified = modified;
               var6 = true;
            }

            var8 = this.game.theWorld.getChunkFromChunkCoords(var7, var4 + var5);
            if (var8.isChunkLoaded) {
               var8.isModified = modified;
               var6 = true;
            }
         }

         for (int var9 = var4 - var5 + 1; var9 <= var4 + var5 - 1; var9++) {
            Chunk var11 = this.game.theWorld.getChunkFromChunkCoords(var3 - var5, var9);
            if (var11.isChunkLoaded) {
               var11.isModified = modified;
               var6 = true;
            }

            var11 = this.game.theWorld.getChunkFromChunkCoords(var3 + var5, var9);
            if (var11.isChunkLoaded) {
               var11.isModified = modified;
               var6 = true;
            }
         }
      }
   }

   private void mapCalc(boolean full) {
      this.zoom = this.options.field_638;
      int var2 = GameVariableAccessShim.xCoord();
      int var3 = GameVariableAccessShim.zCoord();
      int var4 = GameVariableAccessShim.yCoord();
      int var5 = var2 - this.field_770;
      int var6 = var3 - this.field_771;
      int var7 = var4 - this.heightMapFudge;
      int var8 = (int)Math.pow((double)2, (double)this.zoom);
      boolean var9 = false;
      boolean var10 = false;
      boolean var11 = false;
      boolean var12 = false;
      int var13 = this.colorManager.getBlockColor(0, 0, 0);
      if (this.scWidth != var13) {
         var12 = true;
         this.scWidth = var13;
      }

      if (this.options.waterTransparency) {
         byte var14 = 0;
         if (this.options.biomes) {
            var14 = 8;
         }

         for (int var15 = 0; var15 < 16; var15++) {
            if (this.lastLightmapValues[var15] != this.wbi[var15 * 16 + var14]) {
               var11 = true;
               this.lastLightmapValues[var15] = this.wbi[var15 * 16 + var14];
            }
         }
      }

      if (var7 != 0) {
         this.lastSkyColor++;
      } else if (this.lastSkyColor != 0) {
         this.lastSkyColor++;
      }

      if (full || Math.abs(var7) >= this.lastY || this.lastSkyColor > this.lastImageX) {
         this.heightMapFudge = var4;
         var10 = true;
         this.lastSkyColor = 0;
      }

      if (var5 > 32 * var8 || var5 < -32 * var8 || var6 > 32 * var8 || var6 < -32 * var8) {
         full = true;
      }

      boolean var24 = false;
      boolean var25 = false;
      boolean var16 = false;
      if (this.game.thePlayer.dimension != -1) {
         if (this.options.cavesAllowed
            && this.options.hide
            && this.world
                  .getChunkFromBlockCoords(this.field_770, this.field_771)
                  .getSavedLightValue(EnumSkyBlock.Sky, this.field_770 & 15, Math.max(Math.min(GameVariableAccessShim.yCoord(), 255), 0), this.field_771 & 15)
               <= 0) {
            var25 = true;
         } else {
            var25 = false;
         }
      } else {
         var24 = true;
         var16 = this.world.getHeightValue(this.field_770, this.field_771) < GameVariableAccessShim.yCoord();
      }

      if (this.lastSquareMap != (var25 || var24 && (var4 <= 125 || !var16 && this.options.hide))) {
         this.lastSquareMap = var25 || var24 && (var4 <= 125 || !var16 && this.options.hide);
         full = true;
      }

      var9 = var10 && (var24 || var25);
      int var17 = -1;
      synchronized (this.coordinateLock) {
         if (!full) {
            this.map[this.zoom].moveY(var6);
            this.map[this.zoom].moveX(var5);
         }

         this.field_770 = var2;
         this.field_771 = var3;
      }

      var2 -= 16 * var8;
      var3 -= 16 * var8;
      if (!full) {
         this.mapData[this.zoom].moveZ(var6);
         this.mapData[this.zoom].moveX(var5);

         for (int var29 = var6 > 0 ? 32 * var8 - 1 : -var6 - 1; var29 >= (var6 > 0 ? 32 * var8 - var6 : 0); var29--) {
            for (int var19 = 0; var19 < 32 * var8; var19++) {
               var17 = this.getPixelColor(true, true, true, true, var24, var16, var25, this.world, var8, var2, var3, var19, var29);
               this.map[this.zoom].setRGB(var19, var29, var17);
            }
         }

         for (int var30 = 32 * var8 - 1; var30 >= 0; var30--) {
            for (int var32 = var5 > 0 ? 32 * var8 - var5 : 0; var32 < (var5 > 0 ? 32 * var8 : -var5); var32++) {
               var17 = this.getPixelColor(true, true, true, true, var24, var16, var25, this.world, var8, var2, var3, var32, var30);
               this.map[this.zoom].setRGB(var32, var30, var17);
            }
         }
      }

      if (full || this.options.blockTransparency && var10 || var9 || this.options.waterTransparency && var11 || var12) {
         for (int var31 = 32 * var8 - 1; var31 >= 0; var31--) {
            for (int var33 = 0; var33 < 32 * var8; var33++) {
               var17 = this.getPixelColor(full, full || var9, full, full || var11 || var9, var24, var16, var25, this.world, var8, var2, var3, var33, var31);
               this.map[this.zoom].setRGB(var33, var31, var17);
            }
         }
      }

      if ((full || var5 != 0 || var6 != 0 || !this.lastBeneathRendering) && this.field_767 && this.options.zoom > 0) {
         this.mapData[this.zoom].segmentBiomes();
         this.mapData[this.zoom].findCenterOfSegments();
      }

      this.lastBeneathRendering = this.field_767;
      if (full || var5 != 0 || var6 != 0 || var10 || var11 || var12) {
         this.doFullRender = true;
      }
   }

   @Override
   public void chunkCalc(Chunk chunk) {
      this.master.getNotifier().chunkChanged(chunk);
      this.rectangleCalc(chunk.xPosition * 16, chunk.zPosition * 16, chunk.xPosition * 16 + 15, chunk.zPosition * 16 + 15);
   }

   private void rectangleCalc(int left, int top, int right, int bottom) {
      boolean var5 = false;
      boolean var6 = false;
      boolean var7 = false;
      if (this.game.thePlayer.dimension != -1) {
         if (this.options.cavesAllowed
            && this.options.hide
            && this.world
                  .getChunkFromBlockCoords(this.field_770, this.field_771)
                  .getSavedLightValue(EnumSkyBlock.Sky, this.field_770 & 15, Math.max(Math.min(GameVariableAccessShim.yCoord(), 255), 0), this.field_771 & 15)
               <= 0) {
            var6 = true;
         } else {
            var6 = false;
         }
      } else {
         var5 = true;
         var7 = this.world.getHeightValue(this.field_770, this.field_771) < GameVariableAccessShim.yCoord();
      }

      int var8 = this.field_770;
      int var9 = this.field_771;
      int var10 = (int)Math.pow((double)2, (double)this.zoom);
      var8 -= 16 * var10;
      var9 -= 16 * var10;
      left = left - var8 - 1;
      right = right - var8 + 1;
      top = top - var9 - 1;
      bottom = bottom - var9 + 1;
      left = Math.max(0, left);
      right = Math.min(32 * var10 - 1, right);
      top = Math.max(0, top);
      bottom = Math.min(32 * var10 - 1, bottom);
      int var11 = 0;

      for (int var12 = bottom; var12 >= top; var12--) {
         for (int var13 = left; var13 <= right; var13++) {
            var11 = this.getPixelColor(true, true, true, true, var5, var7, var6, this.world, var10, var8, var9, var13, var12);
            this.map[this.zoom].setRGB(var13, var12, var11);
         }
      }

      this.doFullRender = true;
   }

   private int getPixelColor(
      boolean needBiome,
      boolean needHeightAndID,
      boolean needTint,
      boolean needLight,
      boolean nether,
      boolean netherPlayerInOpen,
      boolean caves,
      World world,
      int multi,
      int startX,
      int startZ,
      int imageX,
      int imageY
   ) {
      int var14 = 0;
      int var15 = 0;
      if (needBiome) {
         if (world.getChunkFromBlockCoords(startX + imageX, startZ + imageY).isChunkLoaded) {
            var15 = world.a_(startX + imageX, startZ + imageY).biomeID;
         } else {
            var15 = -1;
         }

         this.mapData[this.zoom].method_556(imageX, imageY, var15);
      } else {
         var15 = this.mapData[this.zoom].method_549(imageX, imageY);
      }

      if (this.options.zoom == 1) {
         if (var15 >= 0) {
            var14 = BiomeGenBase.getBiomeGenArray()[var15].color | 0xFF000000;
         } else {
            var14 = 0;
         }

         if (this.options.field_636 && ((startX + imageX) % 16 == 0 || (startZ + imageY) % 16 == 0)) {
            var14 = this.colorManager.colorAdder(2097152000, var14);
         }

         return var14;
      } else {
         int var16 = 0;
         boolean var17 = false;
         boolean var18 = false;
         if (needHeightAndID) {
            var16 = this.getBlockHeight(nether, netherPlayerInOpen, caves, world, startX + imageX, startZ + imageY, GameVariableAccessShim.yCoord());
            this.mapData[this.zoom].setLight(imageX, imageY, var16);
         } else {
            var16 = this.mapData[this.zoom].getLight(imageX, imageY);
         }

         if (var16 == -1) {
            var16 = this.heightMapFudge + 1;
            var18 = true;
         }

         int var19 = -1;
         int var20 = 0;
         if (needHeightAndID) {
            Block var21 = world.a_(startX + imageX, var16, startZ + imageY);
            if (var21.getMaterial() == Material.snow) {
               var19 = Block.blockRegistry.getIDForObject(var21);
               var20 = world.getBlockMetadata(startX + imageX, var16, startZ + imageY);
            } else {
               Block var22 = world.a_(startX + imageX, var16 - 1, startZ + imageY);
               var19 = Block.blockRegistry.getIDForObject(var22);
               var20 = world.getBlockMetadata(startX + imageX, var16 - 1, startZ + imageY);
            }

            if (this.options.field_635 && var19 != this.mapData[this.zoom].getOceanFloorHeight(imageX, imageY)) {
               var17 = true;
            }

            this.mapData[this.zoom].setOceanFloorHeight(imageX, imageY, var19);
            this.mapData[this.zoom].setOceanFloorMaterial(imageX, imageY, var20);
         } else {
            var19 = this.mapData[this.zoom].getOceanFloorHeight(imageX, imageY);
            var20 = this.mapData[this.zoom].getOceanFloorMaterial(imageX, imageY);
         }

         if (var19 == BlockIDRepository.lavaID) {
            var18 = false;
         }

         if (this.options.field_635) {
            var14 = this.colorManager.getBlockColor(var19, var20, var15);
         } else {
            var14 = this.colorManager.getBlockColorWithDefaultTint(var19, var20, var15);
         }

         if (var14 == -65025) {
            var14 = 0;
         }

         if (this.options.field_635 && var19 != -1) {
            int var37 = -1;
            if (!needTint && !var17) {
               var37 = this.mapData[this.zoom].getOceanFloorMetadata(imageX, imageY);
            } else {
               var37 = this.getBiomeTint(var19, var20, startX + imageX, var16 - 1, startZ + imageY);
               this.mapData[this.zoom].setOceanFloorMetadata(imageX, imageY, var37);
            }

            if (var37 != -1) {
               var14 = this.colorManager.colorMultiplier(var14, var37);
            }
         }

         var14 = this.applyHeight(var14, nether, netherPlayerInOpen, caves, world, multi, startX, startZ, imageX, imageY, var16, var18, 1);
         int var39 = var18 ? 0 : 255;
         if (needLight) {
            var39 = this.getLight(var14, var19, world, startX + imageX, startZ + imageY, var16, var18);
            this.mapData[this.zoom].setOceanFloorBiomeTint(imageX, imageY, var39);
         } else {
            var39 = this.mapData[this.zoom].getOceanFloorBiomeTint(imageX, imageY);
         }

         if (var39 == 0) {
            var14 = 0;
         } else if (var39 != 255) {
            var14 = this.colorManager.colorMultiplier(var14, var39);
         }

         if (this.options.showWaypoints) {
            Material var41 = ((Block)Block.blockRegistry.getObjectById(var19)).getMaterial();
            if (var41 == Material.water || var41 == Material.ice) {
               int var23;
               if (needHeightAndID) {
                  var23 = this.getSeafloorHeight(world, startX + imageX, startZ + imageY, var16);
                  this.mapData[this.zoom].setOceanFloorLight(imageX, imageY, var23);
               } else {
                  var23 = this.mapData[this.zoom].getOceanFloorLight(imageX, imageY);
               }

               int var24 = 0;
               if (needHeightAndID) {
                  Block var25 = world.a_(startX + imageX, var23 - 1, startZ + imageY);
                  var19 = Block.blockRegistry.getIDForObject(var25);
                  var20 = world.getBlockMetadata(startX + imageX, var23 - 1, startZ + imageY);
                  if (var25.getMaterial() == Material.water) {
                     var19 = BlockIDRepository.airID;
                     var20 = 0;
                  }

                  if (this.options.field_635 && var19 != this.mapData[this.zoom].getTransparentHeight(imageX, imageY)) {
                     var17 = true;
                  }

                  this.mapData[this.zoom].setTransparentHeight(imageX, imageY, var19);
                  this.mapData[this.zoom].setTransparentId(imageX, imageY, var20);
               } else {
                  var19 = this.mapData[this.zoom].getTransparentHeight(imageX, imageY);
                  var20 = this.mapData[this.zoom].getTransparentId(imageX, imageY);
               }

               if (this.options.field_635) {
                  var24 = this.colorManager.getBlockColor(var19, var20, var15);
               } else {
                  var24 = this.colorManager.getBlockColorWithDefaultTint(var19, var20, var15);
               }

               if (this.options.field_635 && var19 != -1) {
                  int var58 = -1;
                  if (!needTint && !var17) {
                     var58 = this.mapData[this.zoom].getTransparentMetadata(imageX, imageY);
                  } else {
                     var58 = this.getBiomeTint(var19, var20, startX + imageX, var23 - 1, startZ + imageY);
                     this.mapData[this.zoom].setTransparentMetadata(imageX, imageY, var58);
                  }

                  if (var58 != -1) {
                     var24 = this.colorManager.colorMultiplier(var24, var58);
                  }
               }

               var24 = this.applyHeight(var24, nether, netherPlayerInOpen, caves, world, multi, startX, startZ, imageX, imageY, var23, var18, 0);
               int var60 = 255;
               if (!needLight) {
                  var60 = this.mapData[this.zoom].getTransparentBiomeTint(imageX, imageY);
               } else {
                  var60 = this.getLight(var24, var19, world, startX + imageX, startZ + imageY, var23, var18);
                  if (this.options.waterTransparency
                     && var41 == Material.ice
                     && (var23 == var16 - 1 || world.a_(startX + imageX, var23, startZ + imageY).getMaterial() == Material.ice)) {
                     var60 = this.colorManager.colorMultiplier(var60, 5592405);
                  }

                  this.mapData[this.zoom].setTransparentBiomeTint(imageX, imageY, var60);
               }

               if (var60 == 0) {
                  var24 = 0;
               } else if (var60 != 255) {
                  var24 = this.colorManager.colorMultiplier(var24, var60);
               }

               var14 = this.colorManager.colorAdder(var14, var24);
            }
         }

         if (this.options.field_634) {
            int var42 = -1;
            if (needHeightAndID) {
               var42 = this.getTransparentHeight(nether, netherPlayerInOpen, caves, world, startX + imageX, startZ + imageY, var16);
               this.mapData[this.zoom].setTransparentLight(imageX, imageY, var42);
            } else {
               var42 = this.mapData[this.zoom].getTransparentLight(imageX, imageY);
            }

            if (!needHeightAndID) {
               var19 = this.mapData[this.zoom].getBiomeID(imageX, imageY);
               var20 = this.mapData[this.zoom].method_553(imageX, imageY);
            } else {
               if (var42 != -1 && var42 > var16) {
                  Block var46 = world.a_(startX + imageX, var42 - 1, startZ + imageY);
                  var19 = Block.blockRegistry.getIDForObject(var46);
                  var20 = world.getBlockMetadata(startX + imageX, var42 - 1, startZ + imageY);
               } else {
                  var19 = 0;
                  var20 = 0;
               }

               if (this.options.field_635 && var19 != this.mapData[this.zoom].getBiomeID(imageX, imageY)) {
                  var17 = true;
               }

               this.mapData[this.zoom].setBiomeID(imageX, imageY, var19);
               this.mapData[this.zoom].method_552(imageX, imageY, var20);
            }

            if (var19 != 0) {
               int var47 = 0;
               if (this.options.field_635) {
                  var47 = this.colorManager.getBlockColor(var19, var20, var15);
               } else {
                  var47 = this.colorManager.getBlockColorWithDefaultTint(var19, var20, var15);
               }

               if (this.options.field_635) {
                  int var53 = -1;
                  if (!needTint && !var17) {
                     var53 = this.mapData[this.zoom].method_551(imageX, imageY);
                  } else {
                     var53 = this.getBiomeTint(var19, var20, startX + imageX, var16, startZ + imageY);
                     this.mapData[this.zoom].method_555(imageX, imageY, var53);
                  }

                  if (var53 != -1) {
                     var47 = this.colorManager.colorMultiplier(var47, var53);
                  }
               }

               var47 = this.applyHeight(var47, nether, netherPlayerInOpen, caves, world, multi, startX, startZ, imageX, imageY, var42, var18, 2);
               int var55 = 255;
               if (needLight) {
                  var55 = this.getLight(var47, var19, world, startX + imageX, startZ + imageY, var42, var18);
                  this.mapData[this.zoom].method_550(imageX, imageY, var55);
               } else {
                  var55 = this.mapData[this.zoom].method_554(imageX, imageY);
               }

               if (var55 == 0) {
                  var47 = 0;
               } else if (var55 != 255) {
                  var47 = this.colorManager.colorMultiplier(var47, var55);
               }

               var14 = this.colorManager.colorAdder(var47, var14);
            }
         }

         if (this.options.zoom == 2) {
            int var44 = 0;
            if (var15 >= 0) {
               var44 = BiomeGenBase.getBiomeGenArray()[var15].color;
            }

            int var50 = var44 >> 16 & 0xFF;
            int var57 = var44 >> 8 & 0xFF;
            int var62 = var44 >> 0 & 0xFF;
            var44 = 2130706432 | (var50 & 0xFF) << 16 | (var57 & 0xFF) << 8 | var62 & 0xFF;
            var14 = this.colorManager.colorAdder(var44, var14);
         }

         if (this.options.field_636 && ((startX + imageX) % 16 == 0 || (startZ + imageY) % 16 == 0)) {
            var14 = this.colorManager.colorAdder(2097152000, var14);
         }

         return var14;
      }
   }

   private int getBiomeTint(int id, int metadata, int x, int y, int z) {
      int var6 = -1;
      if (this.colorManager.isOptifineInstalled()) {
         try {
            Integer[] var7 = this.colorManager.getBlockTintTables().get(id + " " + metadata);
            if (var7 != null) {
               int var8 = 0;
               int var9 = 0;
               int var10 = 0;

               for (int var11 = -1; var11 <= 1; var11++) {
                  for (int var12 = -1; var12 <= 1; var12++) {
                     int var13 = var7[this.world.a_(x + var12, z + var11).biomeID];
                     var8 += (var13 & 0xFF0000) >> 16;
                     var9 += (var13 & 0xFF00) >> 8;
                     var10 += var13 & 0xFF;
                  }
               }

               var6 = 0xFF000000 | (var8 / 9 & 0xFF) << 16 | (var9 / 9 & 0xFF) << 8 | var10 / 9 & 0xFF;
            } else {
               var6 = this.getBuiltInBiomeTint(id, metadata, x, y, z);
            }
         } catch (Exception var14) {
            var6 = this.getBuiltInBiomeTint(id, metadata, x, y, z);
         }
      } else {
         var6 = this.getBuiltInBiomeTint(id, metadata, x, y, z);
      }

      return var6;
   }

   private int getBuiltInBiomeTint(int id, int metadata, int x, int y, int z) {
      int var6 = -1;
      if (id == BlockIDRepository.grassID
         || id == BlockIDRepository.leavesID
         || id == BlockIDRepository.leaves2ID
         || id == BlockIDRepository.tallGrassID
         || id == BlockIDRepository.vineID
         || id == BlockIDRepository.tallFlowerID
         || id == BlockIDRepository.waterID
         || id == BlockIDRepository.flowingWaterID
         || this.colorManager.getBiomeTintsAvailable().contains(id)) {
         var6 = ((Block)Block.blockRegistry.getObjectById(id)).colorMultiplier(this.world, x, y, z) | 0xFF000000;
      }

      return var6;
   }

   private final int getBlockHeight(boolean nether, boolean netherPlayerInOpen, boolean caves, World world, int x, int z, int starty) {
      int var8 = world.getHeightValue(x, z);
      if ((nether || caves) && var8 >= starty && (!nether || starty <= 125 || this.options.hide && !netherPlayerInOpen)) {
         int var12 = this.heightMapFudge;
         Block var14 = world.a_(x, var12, z);
         if (var14.getLightOpacity() == 0 && var14.getMaterial() != Material.lava) {
            while (var12 > 0) {
               var14 = world.a_(x, --var12, z);
               if (var14.getLightOpacity() > 0 || var14.getMaterial() == Material.lava) {
                  return var12 + 1;
               }
            }

            return var12;
         } else {
            while (var12 <= starty + 10) {
               if (var12 < (nether && starty < 126 ? 127 : 255)) {
                  var14 = world.a_(x, ++var12, z);
                  if (var14.getLightOpacity() == 0 && var14.getMaterial() != Material.lava) {
                     return var12;
                  }
               }
            }

            return -1;
         }
      } else {
         int var9 = world.getPrecipitationHeight(x, z);
         if (var9 != var8) {
            Block var10 = world.a_(x, var9 - 1, z);
            if (var10.getMaterial() == Material.lava) {
               var8 = var9;
            }
         }

         for (int var13 = (var8 >> 4) * 16 + 15; var13 < this.field_762; var13 += 16) {
            Block var11 = world.a_(x, var13, z);
            if (var11.getLightOpacity() > 0) {
               var8 = var13 + 1;
            }
         }

         return var8;
      }
   }

   private final int getSeafloorHeight(World world, int x, int z, int height) {
      int var5 = height;

      for (Block var6 = world.a_(x, height - 1, z);
         var6.getLightOpacity() < 5 && var6.getMaterial() != Material.leaves && var5 > 1;
         var6 = world.a_(x, var5 - 1, z)
      ) {
         var5--;
      }

      return var5;
   }

   private final int getTransparentHeight(boolean nether, boolean netherPlayerInOpen, boolean caves, World world, int x, int z, int height) {
      int var8 = -1;
      if (!caves && !nether || nether && height > 125 && (!this.options.hide || netherPlayerInOpen)) {
         int var9 = world.getPrecipitationHeight(x, z);
         if (var9 <= height) {
            var8 = height + 1;
         } else {
            var8 = var9;
         }
      } else {
         var8 = height + 1;
      }

      Material var11 = world.a_(x, var8 - 1, z).getMaterial();
      if (var11 == Material.snow || var11 == Material.air) {
         var8 = -1;
      }

      return var8;
   }

   private int applyHeight(
      int color24,
      boolean nether,
      boolean netherPlayerInOpen,
      boolean caves,
      World world,
      int multi,
      int startX,
      int startZ,
      int imageX,
      int imageY,
      int height,
      boolean solid,
      int layer
   ) {
      if (color24 != this.colorManager.getAirColor() && color24 != 0) {
         int var14 = 0;
         if ((this.options.blockTransparency || this.options.squareMap) && !solid) {
            int var15 = 0;
            double var16 = 0.0;
            if (!this.options.squareMap) {
               if (this.options.blockTransparency) {
                  var15 = height - this.heightMapFudge;
                  var16 = Math.log10((double)Math.abs(var15) / (double)8 + 1.0) / (0.9382978533014774 * 1.9183674F);
                  if (var15 < 0) {
                     var16 = 0.0 - var16;
                  }
               }
            } else {
               if (imageX > 0 && imageY < 32 * multi - 1) {
                  if (layer == 0) {
                     var14 = this.mapData[this.zoom].getOceanFloorLight(imageX - 1, imageY + 1);
                  }

                  if (layer == 1) {
                     var14 = this.mapData[this.zoom].getLight(imageX - 1, imageY + 1);
                  }

                  if (layer == 2) {
                     var14 = this.mapData[this.zoom].getTransparentLight(imageX - 1, imageY + 1);
                     if (var14 == -1) {
                        Block var28 = Block.getBlockById(this.mapData[this.zoom].getBiomeID(imageX, imageY));
                        if (var28 instanceof BlockGlass || var28 instanceof BlockStainedGlass) {
                           var14 = this.mapData[this.zoom].getLight(imageX - 1, imageY + 1);
                        }
                     }
                  }
               } else {
                  if (layer == 0) {
                     int var18 = this.getBlockHeight(nether, netherPlayerInOpen, caves, world, startX + imageX - 1, startZ + imageY + 1, this.heightMapFudge);
                     var14 = this.getSeafloorHeight(world, startX + imageX - 1, startZ + imageY + 1, var18);
                  }

                  if (layer == 1) {
                     var14 = this.getBlockHeight(nether, netherPlayerInOpen, caves, world, startX + imageX - 1, startZ + imageY + 1, this.heightMapFudge);
                  }

                  if (layer == 2) {
                     int var27 = this.getBlockHeight(nether, netherPlayerInOpen, caves, world, startX + imageX - 1, startZ + imageY + 1, this.heightMapFudge);
                     var14 = this.getTransparentHeight(nether, netherPlayerInOpen, caves, world, startX + imageX - 1, startZ + imageY + 1, var27);
                     if (var14 == -1) {
                        Block var19 = world.a_(startX + imageX, height - 1, startZ + imageY);
                        if (var19 instanceof BlockGlass || var19 instanceof BlockStainedGlass) {
                           var14 = var27;
                        }
                     }
                  }
               }

               if (var14 == -1) {
                  var14 = height;
               }

               var15 = var14 - height;
               if (var15 != 0) {
                  var16 = var15 < 0 ? (double)-1 : (var15 > 0 ? 1.0 : 0.0);
                  var16 /= (double)8;
               }

               if (this.options.blockTransparency) {
                  var15 = height - this.heightMapFudge;
                  double var29 = Math.log10((double)Math.abs(var15) / (double)8 + 1.0) / (double)3;
                  var16 = var15 > 0 ? var16 + var29 : var16 - var29;
               }
            }

            int var30 = color24 >> 24 & 0xFF;
            int var31 = color24 >> 16 & 0xFF;
            int var20 = color24 >> 8 & 0xFF;
            int var21 = color24 >> 0 & 0xFF;
            if (var16 > 0.0) {
               var31 += (int)(var16 * (double)(255 - var31));
               var20 += (int)(var16 * (double)(255 - var20));
               var21 += (int)(var16 * (double)(255 - var21));
            } else if (var16 < 0.0) {
               var16 = Math.abs(var16);
               var31 -= (int)(var16 * (double)var31);
               var20 -= (int)(var16 * (double)var20);
               var21 -= (int)(var16 * (double)var21);
            }

            color24 = var30 * 16777216 + var31 * 65536 + var20 * 256 + var21;
         }
      }

      return color24;
   }

   private int getLight(int color24, int blockID, World world, int x, int z, int height, boolean solid) {
      int var8 = 255;
      if (solid) {
         var8 = 0;
      } else if (color24 != this.colorManager.getAirColor()
         && color24 != 0
         && this.options.waterTransparency
         && (
            !(Boolean)CheatBreaker.getInstance().getGlobalSettings().enableFpsBoost.getValue()
               || !(Boolean)CheatBreaker.getInstance().getGlobalSettings().fullBright.getValue()
         )) {
         Chunk var9 = world.getChunkFromBlockCoords(x, z);
         int var10 = var9.getSavedLightValue(EnumSkyBlock.Block, x & 15, Math.max(Math.min(height, 255), 0), z & 15);
         int var11 = var9.getSavedLightValue(EnumSkyBlock.Sky, x & 15, Math.max(Math.min(height, 255), 0), z & 15);
         if (blockID == BlockIDRepository.lavaID && var10 < 14) {
            var10 = 14;
         }

         var8 = this.wbi[var10 + var11 * 16];
      }

      return var8;
   }

   private void renderMap(int x, int y, int scScale) {
      boolean var4 = this.lastBiome != scScale || this.options.field_637 != this.lastFullscreen;
      this.lastBiome = scScale;
      this.lastFullscreen = this.options.field_637;
      if (GLUtils.hasAlphaBits) {
         GL11.glColorMask(false, false, false, true);
         GL11.glBindTexture(3553, 0);
         HudCache.glBlendFunc(0, 0);
         GL11.glColor3f(0.0F, 0.0F, (float)255);
         GL11.glBegin(7);
         GL11.glVertex2f((float)(x - 47), (float)(y + 47));
         GL11.glVertex2f((float)(x + 47), (float)(y + 47));
         GL11.glVertex2f((float)(x + 47), (float)(y - 47));
         GL11.glVertex2f((float)(x - 47), (float)(y - 47));
         GL11.glEnd();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glColorMask(true, true, true, true);
         HudCache.glBlendFunc(770, 771);
         GLUtils.img(new ResourceLocation("voxelmap/" + (this.options.field_637 ? "images/square.png" : "images/circle.png")));
         GLUtils.drawPre();
         GLUtils.setMap(x, y);
         GLUtils.drawPost();
         GL11.glColorMask(true, true, true, true);
         HudCache.glBlendFunc(772, 773);
         synchronized (this.coordinateLock) {
            if (this.doFullRender) {
               this.doFullRender = false;
               this.map[this.zoom].write();
               this.field_772 = this.field_770;
               this.field_773 = this.field_771;
            }
         }

         float var46 = 2.0F / (float)Math.pow((double)2, (double)this.zoom);
         this.field_774 = (float)(GameVariableAccessShim.xCoordDouble() - (double)this.field_772);
         this.field_775 = (float)(GameVariableAccessShim.zCoordDouble() - (double)this.field_773);
         this.field_774 *= var46;
         this.field_775 *= var46;
         if (this.zoom == 3) {
            GL11.glPushMatrix();
            GL11.glScalef(1.0625F * 0.47058824F, 3.0F * 0.16666667F, 1.0F);
            GLUtils.disp(this.map[this.zoom].index);
            GL11.glPopMatrix();
         } else {
            GLUtils.disp(this.map[this.zoom].index);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)x, (float)y, 0.0F);
         GL11.glRotatef(this.options.field_637 ? (float)this.northRotate : -this.lastPotion + (float)this.northRotate, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef((float)(-x), (float)(-y), 0.0F);
         GL11.glTranslatef(-this.field_774, -this.field_775, 0.0F);
         if (this.options.showBeacons) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
         }
      } else if (GLUtils.fboEnabled) {
         GL11.glBindTexture(3553, 0);
         GL11.glPushAttrib(22528);
         GL11.glViewport(0, 0, 256, 256);
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, (double)256, (double)256, 0.0, (double)1000, (double)3000);
         GL11.glMatrixMode(5888);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, (float)-2000);
         GLUtils.bindFrameBuffer();
         GL11.glDepthMask(false);
         GL11.glDisable(2929);
         if (var4) {
            GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GL11.glClear(16384);
         }

         HudCache.glBlendFunc(770, 0);
         GLUtils.img(new ResourceLocation("voxelmap/" + (this.options.field_637 ? "images/square.png" : "images/circle.png")));
         GLUtils.drawPre();
         GLUtils.ldrawthree(0.0, (double)256, 1.0, 0.0, 0.0);
         GLUtils.ldrawthree((double)256, (double)256, 1.0, 1.0, 0.0);
         GLUtils.ldrawthree((double)256, 0.0, 1.0, 1.0, 1.0);
         GLUtils.ldrawthree(0.0, 0.0, 1.0, 0.0, 1.0);
         GLUtils.drawPost();
         GL14.glBlendFuncSeparate(1, 0, 774, 0);
         synchronized (this.coordinateLock) {
            if (this.doFullRender) {
               this.doFullRender = false;
               this.map[this.zoom].write();
               this.field_772 = this.field_770;
               this.field_773 = this.field_771;
            }
         }

         float var48 = 2.0F / (float)Math.pow((double)2, (double)this.zoom);
         this.field_774 = (float)(GameVariableAccessShim.xCoordDouble() - (double)this.field_772);
         this.field_775 = (float)(GameVariableAccessShim.zCoordDouble() - (double)this.field_773);
         this.field_774 *= var48;
         this.field_775 *= var48;
         if (this.zoom == 3) {
            GL11.glPushMatrix();
            GL11.glScalef(0.3888889F * 1.2857143F, 0.7118644F * 0.70238096F, 1.0F);
            GLUtils.disp(this.map[this.zoom].index);
            GL11.glPopMatrix();
         } else {
            GLUtils.disp(this.map[this.zoom].index);
         }

         if (this.options.showBeacons) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
         }

         GL11.glTranslatef((float)128, (float)128, 0.0F);
         if (this.options.field_637) {
            GL11.glRotatef((float)(-this.northRotate), 0.0F, 0.0F, 1.0F);
         } else {
            GL11.glRotatef(this.lastPotion - (float)this.northRotate, 0.0F, 0.0F, 1.0F);
         }

         GL11.glTranslatef((float)-128, (float)-128, 0.0F);
         GL11.glTranslatef(-this.field_774 * (float)4, this.field_775 * (float)4, 0.0F);
         GLUtils.drawPre();
         GLUtils.ldrawthree(0.0, (double)256, 1.0, 0.0, 0.0);
         GLUtils.ldrawthree((double)256, (double)256, 1.0, 1.0, 0.0);
         GLUtils.ldrawthree((double)256, 0.0, 1.0, 1.0, 1.0);
         GLUtils.ldrawthree(0.0, 0.0, 1.0, 0.0, 1.0);
         GLUtils.drawPost();
         GL11.glDepthMask(true);
         GL11.glEnable(2929);
         GLUtils.unbindFrameBuffer();
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         GL11.glPushMatrix();
         HudCache.glBlendFunc(770, 0);
         GL11.glEnable(3008);
         GLUtils.disp(GLUtils.fboTextureID);
      } else {
         if (this.options.field_637) {
            if (this.options.showBeacons && this.zoom == 0 && this.enabled != this.field_774 > 1.0F) {
               this.enabled = this.field_774 > 1.0F;
               this.doFullRender = true;
            }

            if (this.options.showBeacons && this.zoom == 0 && this.field_776 != this.field_775 > 1.0F) {
               this.field_776 = this.field_775 > 1.0F;
               this.doFullRender = true;
            }
         }

         if (this.doFullRender) {
            this.doFullRender = false;
            if (this.options.field_637) {
               synchronized (this.coordinateLock) {
                  this.map[this.zoom].write();
                  this.field_772 = this.field_770;
                  this.field_773 = this.field_771;
               }
            } else {
               int var50 = this.map[this.zoom].getWidth();
               if (this.roundImage != null) {
                  this.roundImage.baleet();
               }

               this.roundImage = new GLBufferedImage(var50, var50, 6);
               Double var6 = new Double(
                  (double)(this.zoom * 10 / 6), (double)(this.zoom * 10 / 6), (double)(var50 - this.zoom * 2), (double)(var50 - this.zoom * 2)
               );
               Graphics2D var7 = this.roundImage.createGraphics();
               var7.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
               var7.setClip(var6);
               var7.setColor(new Color(0.46774194F * 0.2137931F, 0.0F, 0.0F, 0.23333333F * 0.42857143F));
               var7.fillRect(0, 0, var50, var50);
               synchronized (this.coordinateLock) {
                  var7.drawImage(this.map[this.zoom], 0, 0, null);
                  this.field_772 = this.field_770;
                  this.field_773 = this.field_771;
               }

               var7.dispose();
               this.roundImage.write();
            }
         }

         float var51 = 2.0F / (float)Math.pow((double)2, (double)this.zoom);
         this.field_774 = (float)(GameVariableAccessShim.xCoordDouble() - (double)this.field_772);
         this.field_775 = (float)(GameVariableAccessShim.zCoordDouble() - (double)this.field_773);
         this.field_774 *= var51;
         this.field_775 *= var51;
         HudCache.glBlendFunc(770, 0);
         if (this.zoom == 3) {
            GL11.glPushMatrix();
            GL11.glScalef(0.60215056F * 0.83035713F, 0.14864865F * 3.3636363F, 1.0F);
            GLUtils.disp(this.options.field_637 ? this.map[this.zoom].index : this.roundImage.index);
            GL11.glPopMatrix();
         } else {
            GLUtils.disp(this.options.field_637 ? this.map[this.zoom].index : this.roundImage.index);
         }

         if (this.options.showBeacons) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)x, (float)y, 0.0F);
         GL11.glRotatef(this.options.field_637 ? (float)this.northRotate : -this.lastPotion + (float)this.northRotate, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef((float)(-x), (float)(-y), 0.0F);
         GL11.glTranslatef(-this.field_774, -this.field_775, 0.0F);
      }

      GLUtils.drawPre();
      GLUtils.setMap(x, y);
      GLUtils.drawPost();
      GL11.glPopMatrix();
      HudCache.glBlendFunc(770, 771);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      if (this.options.field_637) {
         this.drawSquareMapFrame(x, y);
      } else {
         this.drawRoundMapFrame(x, y);
      }

      double var52 = GameVariableAccessShim.xCoordDouble();
      double var53 = GameVariableAccessShim.zCoordDouble();

      for (Waypoint var10 : this.waypointManager.getWaypoints()) {
         if (var10.isActive()) {
            double var11 = var52 - (double)var10.getZ() - 1.4821428F * 0.3373494092188482;
            double var13 = var53 - (double)var10.getX() - 0.85555553F * 0.5844155988920038;
            float var15 = (float)Math.toDegrees(Math.atan2(var11, var13));
            double var16 = Math.sqrt(var11 * var11 + var13 * var13);
            boolean var18 = false;
            if (this.options.field_637) {
               var18 = Math.abs(var11) / (Math.pow((double)2, (double)this.zoom) / (double)2) > 0.3943662F * 72.26785575830361
                  || Math.abs(var13) / (Math.pow((double)2, (double)this.zoom) / (double)2) > 99.74999554082771 * 0.2857143F;
               if (var18) {
                  var16 = var16 / Math.max(Math.abs(var11), Math.abs(var13)) * (double)30;
               } else {
                  var16 /= Math.pow((double)2, (double)this.zoom) / (double)2;
               }
            } else {
               var15 += this.lastPotion;
               var16 /= Math.pow((double)2, (double)this.zoom) / (double)2;
               var18 = var16 >= (double)31;
               if (var18) {
                  var16 = (double)34;
               }
            }

            if (var18) {
               try {
                  GL11.glPushMatrix();
                  GL11.glColor3f(var10.red, var10.green, var10.blue);
                  if (scScale >= 3) {
                     GLUtils.img(new ResourceLocation("voxelmap/images/marker" + var10.imageSuffix + ".png"));
                  } else {
                     GLUtils.img(new ResourceLocation("voxelmap/images/marker" + var10.imageSuffix + "Small.png"));
                  }

                  GL11.glTexParameteri(3553, 10241, 9729);
                  GL11.glTexParameteri(3553, 10240, 9729);
                  GL11.glTranslatef((float)x, (float)y, 0.0F);
                  GL11.glRotatef(-var15 + (float)this.northRotate, 0.0F, 0.0F, 1.0F);
                  GL11.glTranslatef((float)(-x), (float)(-y), 0.0F);
                  GL11.glTranslated(0.0, -var16, 0.0);
                  GLUtils.drawPre();
                  GLUtils.setMap(x, (float)y, 16);
                  GLUtils.drawPost();
               } catch (Exception var40) {
                  this.worldName = "Error: marker overlay not found!";
               } finally {
                  GL11.glPopMatrix();
               }
            } else {
               try {
                  GL11.glPushMatrix();
                  GL11.glColor3f(var10.red, var10.green, var10.blue);
                  if (scScale >= 3) {
                     GLUtils.img(new ResourceLocation("voxelmap/images/waypoint" + var10.imageSuffix + ".png"));
                  } else {
                     GLUtils.img(new ResourceLocation("voxelmap/images/waypoint" + var10.imageSuffix + "Small.png"));
                  }

                  GL11.glTexParameteri(3553, 10241, 9729);
                  GL11.glTexParameteri(3553, 10240, 9729);
                  GL11.glRotatef(-var15 + (float)this.northRotate, 0.0F, 0.0F, 1.0F);
                  GL11.glTranslated(0.0, -var16, 0.0);
                  GL11.glRotatef(-(-var15 + (float)this.northRotate), 0.0F, 0.0F, 1.0F);
                  GLUtils.drawPre();
                  GLUtils.setMap(x, (float)y, 16);
                  GLUtils.drawPost();
               } catch (Exception var38) {
                  this.worldName = "Error: waypoint overlay not found!";
               } finally {
                  GL11.glPopMatrix();
               }
            }
         }
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void drawArrow(int x, int y) {
      try {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         HudCache.glBlendFunc(770, 771);
         GL11.glPushMatrix();
         GLUtils.img(new ResourceLocation("voxelmap/images/mmarrow.png"));
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTranslatef((float)x, (float)y, 0.0F);
         GL11.glRotatef(this.lastPotion, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef((float)(-x), (float)(-y), 0.0F);
         GLUtils.drawPre();
         GLUtils.setMap(x, (float)y, 16);
         GLUtils.drawPost();
      } catch (Exception var7) {
         this.worldName = "Error: minimap arrow not found!";
      } finally {
         GL11.glPopMatrix();
      }
   }

   private void renderMapFull(int scWidth, int scHeight) {
      synchronized (this.coordinateLock) {
         if (this.doFullRender) {
            this.doFullRender = false;
            this.map[this.zoom].write();
            this.field_772 = this.field_770;
            this.field_773 = this.field_771;
         }
      }

      GLUtils.disp(this.map[this.zoom].index);
      if (this.options.showBeacons) {
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)scWidth / 2.0F, (float)scHeight / 2.0F, 0.0F);
      GL11.glRotatef((float)this.northRotate, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(-((float)scWidth / 2.0F), -((float)scHeight / 2.0F), 0.0F);
      GLUtils.drawPre();
      int var15 = scWidth / 2 - 128;
      int var4 = scHeight / 2 - 128;
      GLUtils.ldrawone(var15, var4 + 256, (double)67, 0.0, 1.0);
      GLUtils.ldrawone(var15 + 256, var4 + 256, (double)67, 1.0, 1.0);
      GLUtils.ldrawone(var15 + 256, var4, (double)67, 1.0, 0.0);
      GLUtils.ldrawone(var15, var4, (double)67, 0.0, 0.0);
      GLUtils.drawPost();
      GL11.glPopMatrix();
      if (this.options.zoom > 0) {
         int var5 = (int)Math.pow((double)2, (double)(3 - this.zoom));
         int var6 = (int)Math.pow((double)2, (double)this.zoom);
         var6 *= var6;
         ArrayList var7 = this.mapData[this.zoom].getBiomeLabels();
         GL11.glDisable(2929);

         for (int var8 = 0; var8 < var7.size(); var8++) {
            MapData.BiomeLabel var9 = (MapData.BiomeLabel)var7.get(var8);
            if (var9.size > var6) {
               String var10 = BiomeGenBase.getBiomeGenArray()[var9.biomeInt].biomeName;
               int var11 = this.chkLen(var10);
               int var12 = var9.x * var5;
               int var13 = var9.z * var5;
               if (this.options.oldNorth) {
                  this.write(var10, var15 + 256 - var13 - var11 / 2, var4 + var12 - 3, 16777215);
               } else {
                  this.write(var10, var15 + var12 - var11 / 2, var4 + var13 - 3, 16777215);
               }
            }
         }

         GL11.glEnable(2929);
      }
   }

   private void drawSquareMapFrame(int x, int y) {
      try {
         GLUtils.disp(this.colorManager.getMapImageInt());
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 10496);
         GL11.glTexParameteri(3553, 10243, 10496);
         GLUtils.drawPre();
         GLUtils.setMap(x, y);
         GLUtils.drawPost();
      } catch (Exception var4) {
         this.worldName = "error: minimap overlay not found!";
      }
   }

   private void drawRoundMapFrame(int x, int y) {
      try {
         GLUtils.img(new ResourceLocation("voxelmap/images/roundmap.png"));
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GLUtils.drawPre();
         GLUtils.setMap(x, y);
         GLUtils.drawPost();
      } catch (Exception var4) {
         this.worldName = "Error: minimap overlay not found!";
      }
   }

   private void drawDirections(int x, int y) {
      float var3;
      float var4;
      if (this.options.field_637) {
         var3 = (float)-90;
         var4 = (float)67;
      } else {
         var3 = -this.lastPotion - (float)90;
         var4 = (float)64;
      }

      GL11.glPushMatrix();
      GL11.glScalef(0.37254903F * 1.3421053F, 0.48958334F * 1.0212766F, 1.0F);
      GL11.glTranslated(
         (double)var4 * Math.sin(Math.toRadians(-((double)var3 - (double)90))), (double)var4 * Math.cos(Math.toRadians(-((double)var3 - (double)90))), 0.0
      );
      this.write("N", x * 2 - 2, y * 2 - 4, 16777215);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glScalef(2.3235295F * 0.21518987F, 4.647059F * 0.10759494F, 1.0F);
      GL11.glTranslated((double)var4 * Math.sin(Math.toRadians((double)(-var3))), (double)var4 * Math.cos(Math.toRadians((double)(-var3))), 0.0);
      this.write("E", x * 2 - 2, y * 2 - 4, 16777215);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glScalef(19.0F * 0.02631579F, 9.8F * 0.051020406F, 1.0F);
      GL11.glTranslated(
         (double)var4 * Math.sin(Math.toRadians(-((double)var3 + (double)90))), (double)var4 * Math.cos(Math.toRadians(-((double)var3 + (double)90))), 0.0
      );
      this.write("S", x * 2 - 2, y * 2 - 4, 16777215);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glScalef(1.037037F * 0.48214287F, 1.0731708F * 0.46590906F, 1.0F);
      GL11.glTranslated(
         (double)var4 * Math.sin(Math.toRadians(-((double)var3 + (double)180))), (double)var4 * Math.cos(Math.toRadians(-((double)var3 + (double)180))), 0.0
      );
      this.write("W", x * 2 - 2, y * 2 - 4, 16777215);
      GL11.glPopMatrix();
   }

   private void showCoords(int x, int y) {
      int var3;
      if (y > this.scHeight - 37 - 32 - 4 - 15) {
         var3 = y - 32 - 4 - 9;
      } else {
         var3 = y + 32 + 4;
      }

      if (!this.options.field_633 && !this.field_767) {
         GL11.glPushMatrix();
         GL11.glScalef(0.5625F * 0.8888889F, 4.142857F * 0.12068966F, 1.0F);
         String var7 = "";
         var7 = this.dCoord(GameVariableAccessShim.xCoord()) + ", " + this.dCoord(GameVariableAccessShim.zCoord());
         int var11 = this.chkLen(var7) / 2;
         this.write(var7, x * 2 - var11, var3 * 2, 16777215);
         var7 = Integer.toString(GameVariableAccessShim.yCoord());
         var11 = this.chkLen(var7) / 2;
         this.write(var7, x * 2 - var11, var3 * 2 + 10, 16777215);
         if (this.ztimer > 0) {
            var11 = this.chkLen(this.worldName) / 2;
            this.write(this.worldName, x * 2 - var11, var3 * 2 + 19, 16777215);
         }

         GL11.glPopMatrix();
      } else {
         String var4 = "";
         var4 = "("
            + this.dCoord(GameVariableAccessShim.xCoord())
            + ", "
            + GameVariableAccessShim.yCoord()
            + ", "
            + this.dCoord(GameVariableAccessShim.zCoord())
            + ") "
            + (int)this.lastPotion
            + "'";
         int var5 = this.chkLen(var4) / 2;
         this.write(var4, this.availableProcessors / 2 - var5, 5, 16777215);
         if (this.ztimer > 0) {
            var5 = this.chkLen(this.worldName) / 2;
            this.write(this.worldName, this.availableProcessors / 2 - var5, 15, 16777215);
         }
      }
   }

   private String dCoord(int paramInt1) {
      if (paramInt1 < 0) {
         return "-" + Math.abs(paramInt1);
      } else {
         return paramInt1 > 0 ? "+" + paramInt1 : " " + paramInt1;
      }
   }

   private int chkLen(String paramStr) {
      return this.fontRenderer.getStringWidth(paramStr);
   }

   private void write(String paramStr, int paramInt1, int paramInt2, int paramInt3) {
      this.fontRenderer.drawStringWithShadow(paramStr, (float)paramInt1, (float)paramInt2, paramInt3);
   }

   public void setMenuNull() {
      this.game.currentScreen = null;
   }

   public Object getMenu() {
      return this.game.currentScreen;
   }

   private void showMenu(int scWidth, int scHeight) {
      HudCache.glBlendFunc(770, 771);
      int var3 = 0;
      byte var4 = 2;
      String var5 = this.sMenu[0];

      int var6;
      for (var6 = 1; var6 < this.sMenu.length - 1; var6++) {
         if (this.chkLen(this.sMenu[var6]) > var3) {
            var3 = this.chkLen(this.sMenu[var6]);
         }
      }

      int var7 = this.chkLen(var5);
      int var8 = (int)((double)(scWidth + 5) / (double)2);
      int var9 = (int)((double)(scHeight + 5) / (double)2);
      String var10 = this.sMenu[this.sMenu.length - 1];
      int var11 = this.chkLen(var10);
      GL11.glDisable(3553);
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.12F * 5.8333335F);
      double var12 = (double)var8 - (double)var7 / (double)2 - (double)var4;
      double var14 = (double)var8 + (double)var7 / (double)2 + (double)var4;
      double var16 = (double)var9 - (double)(var6 - 1) / (double)2 * (double)10 - (double)var4 - (double)20;
      double var18 = (double)var9 - (double)(var6 - 1) / (double)2 * (double)10 + (double)var4 - (double)10;
      this.drawBox(var12, var14, var16, var18);
      var12 = (double)var8 - (double)var3 / (double)2 - (double)var4;
      var14 = (double)var8 + (double)var3 / (double)2 + (double)var4;
      var16 = (double)var9 - (double)(var6 - 1) / (double)2 * (double)10 - (double)var4;
      var18 = (double)var9 + (double)(var6 - 1) / (double)2 * (double)10 + (double)var4;
      this.drawBox(var12, var14, var16, var18);
      var12 = (double)var8 - (double)var11 / (double)2 - (double)var4;
      var14 = (double)var8 + (double)var11 / (double)2 + (double)var4;
      var16 = (double)var9 + (double)(var6 - 1) / (double)2 * (double)10 - (double)var4 + (double)10;
      var18 = (double)var9 + (double)(var6 - 1) / (double)2 * (double)10 + (double)var4 + (double)20;
      this.drawBox(var12, var14, var16, var18);
      GL11.glEnable(3553);
      this.write(var5, var8 - var7 / 2, var9 - (var6 - 1) * 10 / 2 - 19, 16777215);

      for (int var20 = 1; var20 < var6; var20++) {
         this.write(this.sMenu[var20], var8 - var3 / 2, var9 - (var6 - 1) * 10 / 2 + var20 * 10 - 9, 16777215);
      }

      this.write(var10, var8 - var11 / 2, (scHeight + 5) / 2 + (var6 - 1) * 10 / 2 + 11, 16777215);
   }

   private void drawBox(double leftX, double rightX, double topY, double botY) {
      GLUtils.drawPre();
      GLUtils.ldrawtwo(leftX, botY, 0.0);
      GLUtils.ldrawtwo(rightX, botY, 0.0);
      GLUtils.ldrawtwo(rightX, topY, 0.0);
      GLUtils.ldrawtwo(leftX, topY, 0.0);
      GLUtils.drawPost();
   }
}
