package net.minecraft.client;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.HiddenUi;
import com.cheatbreaker.client.custom.HitFix;
import com.cheatbreaker.client.custom.BetterFastRender;
import com.cheatbreaker.client.custom.OptimizationSettings;
import com.cheatbreaker.client.event.type.ClickEvent;
import com.cheatbreaker.client.event.type.CollisionEvent;
import com.cheatbreaker.client.event.type.KeyboardEvent;
import com.cheatbreaker.client.event.type.LoadWorldEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.ui.AbstractGui;
import com.cheatbreaker.client.ui.mainmenu.LoadingScreen;
import com.cheatbreaker.client.ui.mainmenu.MainMenu;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.overlay.VoiceChatGui;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMemoryErrorScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.resources.ResourceIndex;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;
import net.minecraft.client.resources.data.FontMetadataSection;
import net.minecraft.client.resources.data.FontMetadataSectionSerializer;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.client.resources.data.LanguageMetadataSectionSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSectionSerializer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.IStatStringFormat;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MinecraftError;
import net.minecraft.util.MouseHelper;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.Session;
import net.minecraft.util.Timer;
import net.minecraft.util.Util;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import net.minecraftforge.client.ForgeHooksClient;

public class Minecraft implements IPlayerUsage {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation locationMojangPng = new ResourceLocation("textures/gui/title/mojang.png");
   public static final boolean isRunningOnMac = Util.getOSType() == Util.EnumOS.OSX;
   public static byte[] memoryReserve = new byte[10485760];
   private static final List<DisplayMode> macDisplayModes = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
   private final File fileResourcepacks;
   private final Multimap twitchDetails;
   public ServerData currentServerData;
   public ServerData currentServerData_2;
   public TextureManager renderEngine;
   private static Minecraft theMinecraft;
   public PlayerControllerMP playerController;
   private boolean fullscreen;
   private boolean hasCrashed;
   private CrashReport crashReporter;
   public int field_739;
   public int field_740;
   private Timer timer = new Timer();
   private PlayerUsageSnooper usageSnooper = new PlayerUsageSnooper("client", this, MinecraftServer.getCurrentTimeMillis());
   public WorldClient theWorld;
   public RenderGlobal renderGlobal;
   public EntityClientPlayerMP thePlayer;
   public EntityLivingBase renderViewEntity;
   public Entity pointedEntity;
   public EffectRenderer effectRenderer;
   private Session session;
   private boolean isGamePaused;
   public FontRenderer fontRendererObj;
   public FontRenderer standardGalacticFontRenderer;
   public GuiScreen currentScreen;
   public LoadingScreenRenderer loadingScreen;
   public EntityRenderer entityRenderer;
   private int leftClickCounter;
   private int field_741;
   private int field_742;
   private IntegratedServer theIntegratedServer;
   public GuiAchievement guiAchievement;
   public GuiIngame ingameGUI;
   public boolean skipRenderWorld;
   public MovingObjectPosition objectMouseOver;
   public GameSettings gameSettings;
   public MouseHelper mouseHelper;
   public final File mcDataDir;
   private final File fileAssets;
   private final String launchedVersion;
   private final Proxy proxy;
   private ISaveFormat saveLoader;
   public static int debugFPS;
   public static int field_743;
   private int joinPlayerCounter;
   private boolean refreshTexturePacksScheduled;
   public String serverName;
   public int rightClickDelayTimer;
   public boolean refreshTexturePacksScheduled_2;
   public long systemTime;
   private int serverPort;
   private final boolean integratedServerRunning;
   private final boolean demo;
   private NetworkManager myNetworkManager;
   private boolean jvm64bit;
   public final Profiler mcProfiler;
   private long systemTime_2 = -1L;
   private IReloadableResourceManager mcResourceManager;
   private final IMetadataSerializer metadataSerializer_;
   private List defaultResourcePacks = Lists.newArrayList();
   private DefaultResourcePack mcDefaultResourcePack;
   private ResourcePackRepository mcResourcePackRepository;
   private LanguageManager mcLanguageManager;
   private Framebuffer framebufferMc;
   private TextureMap textureMapBlocks;
   private SoundHandler mcSoundHandler;
   private MusicTicker mcMusicTicker;
   private ResourceLocation mojangLogo;
   private final MinecraftSessionService sessionService;
   private SkinManager skinManager;
   private final Queue scheduledTasks = Queues.newArrayDeque();
   private final Thread mcThread = Thread.currentThread();
   public volatile boolean running = true;
   public String debugProfilerName = "";
   public long prevFrameTime = getSystemTime();
   public int fpsCounter;
   public long debugUpdateTime = -1L;
   private String debug = "root";
   private LoadingScreen cbLoadingScreen;
   public GuiScreen guiScreen = null;
   private boolean field_747 = false;
   public boolean field_748 = false;
   public boolean togglechat = false;
   public boolean toggleScoreboard = false;
   public boolean freeTook = false;
   public boolean forceCrash;
   public boolean lastFullscreen;
   public static final String DISPLAY_FULLSCREEN = "Fullscreen";
   public static final String DISPLAY_BORDERLESS = "Borderless Fullscreen";
   public static final String DISPLAY_WINDOWED = "Windowed";
   private String displayMode = DISPLAY_FULLSCREEN;
   private String previousDisplayMode = DISPLAY_FULLSCREEN;
   private boolean currentlyBorderless;
   private boolean exclusiveFullscreen;

   public Timer getTimer() {
      return this.timer;
   }

   public Minecraft(
      Session par1, int par2, int par3, boolean par4, boolean par5, File par6, File par7, File par8, Proxy par9, String par10, Multimap par11, String par12
   ) {
      this.systemTime = getSystemTime();
      this.mcProfiler = new Profiler();
      this.metadataSerializer_ = new IMetadataSerializer();
      this.lastFullscreen = false;
      theMinecraft = this;
      this.mcDataDir = par6;
      this.fileAssets = par7;
      this.fileResourcepacks = par8;
      this.launchedVersion = par10;
      this.twitchDetails = par11;
      this.mcDefaultResourcePack = new DefaultResourcePack(new ResourceIndex(par7, par12).func_152782_a());
      this.addDefaultResourcePack();
      this.proxy = par9 == null ? Proxy.NO_PROXY : par9;
      this.sessionService = new YggdrasilAuthenticationService(par9, UUID.randomUUID().toString()).createMinecraftSessionService();
      this.startTimerHackThread();
      this.session = par1;
      logger.info("Setting user: " + par1.getUsername());
      logger.info("(Session ID is " + par1.getSessionID() + ")");
      this.demo = par5;
      this.field_739 = par2;
      this.field_740 = par3;
      this.field_741 = par2;
      this.field_742 = par3;
      this.displayMode = readSavedDisplayMode(par6);
      this.previousDisplayMode = DISPLAY_FULLSCREEN.equals(this.displayMode) ? DISPLAY_BORDERLESS : DISPLAY_FULLSCREEN;
      this.exclusiveFullscreen = DISPLAY_FULLSCREEN.equals(this.displayMode);
      this.currentlyBorderless = DISPLAY_BORDERLESS.equals(this.displayMode);
      this.fullscreen = !DISPLAY_WINDOWED.equals(this.displayMode);
      this.integratedServerRunning = isJvm64bit();
      ImageIO.setUseCache(false);
      Bootstrap.register();
   }

   private static boolean isJvm64bit() {
      String[] var2;
      String[] var0 = var2 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for (String var5 : var0) {
         String var6 = System.getProperty(var5);
         if (var6 != null && var6.contains("64")) {
            return true;
         }
      }

      return false;
   }

   public static String normalizeDisplayMode(String mode) {
      if (mode == null) {
         return DISPLAY_FULLSCREEN;
      }

      String trimmed = mode.trim();
      if (DISPLAY_BORDERLESS.equalsIgnoreCase(trimmed)) {
         return DISPLAY_BORDERLESS;
      }

      if (DISPLAY_WINDOWED.equalsIgnoreCase(trimmed)) {
         return DISPLAY_WINDOWED;
      }

      return DISPLAY_FULLSCREEN;
   }

   /** Read the saved Yuki display mode before GlobalSettings exists. */
   private static String readSavedDisplayMode(File mcDataDir) {
      File config = new File(mcDataDir, "config" + File.separator + "client" + File.separator + "global.cfg");
      BufferedReader reader = null;

      try {
         reader = new BufferedReader(new FileReader(config));
         String line;
         while ((line = reader.readLine()) != null) {
            int equals = line.indexOf('=');
            if (equals <= 0) {
               continue;
            }

            if ("Display Mode".equalsIgnoreCase(line.substring(0, equals).trim())) {
               return normalizeDisplayMode(line.substring(equals + 1).trim());
            }
         }
      } catch (Exception ignored) {
      } finally {
         if (reader != null) {
            try {
               reader.close();
            } catch (IOException ignored) {
            }
         }
      }

      return DISPLAY_FULLSCREEN;
   }

   public String getDisplayMode() {
      return this.displayMode;
   }

   public boolean isExclusiveFullscreen() {
      return this.exclusiveFullscreen;
   }

   public boolean isBorderlessFullscreen() {
      return this.currentlyBorderless;
   }

   public void applyDisplayMode(String mode) {
      this.applyDisplayMode(mode, false);
   }

   /** Apply one of the three Yuki display modes to the live LWJGL window. */
   public void applyDisplayMode(String mode, boolean updateSetting) {
      String normalized = normalizeDisplayMode(mode);
      if (!normalized.equals(this.displayMode) && !DISPLAY_WINDOWED.equals(this.displayMode)) {
         this.previousDisplayMode = this.displayMode;
      }

      this.displayMode = normalized;
      this.fullscreen = !DISPLAY_WINDOWED.equals(normalized);
      this.exclusiveFullscreen = DISPLAY_FULLSCREEN.equals(normalized);
      this.currentlyBorderless = DISPLAY_BORDERLESS.equals(normalized);
      if (this.gameSettings != null) {
         this.gameSettings.fullScreen = this.fullscreen;
      }

      if (!Display.isCreated()) {
         return;
      }

      try {
         if (this.exclusiveFullscreen) {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
            DisplayMode desktop = Display.getDesktopDisplayMode();
            Display.setFullscreen(false);
            Display.setDisplayMode(desktop);
            Display.setFullscreen(true);
            Display.setResizable(false);
            this.field_739 = Display.getWidth() > 0 ? Display.getWidth() : desktop.getWidth();
            this.field_740 = Display.getHeight() > 0 ? Display.getHeight() : desktop.getHeight();
         } else if (this.currentlyBorderless) {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
            Display.setFullscreen(false);
            DisplayMode desktop = Display.getDesktopDisplayMode();
            Display.setDisplayMode(desktop);
            Display.setLocation(0, 0);
            Display.setResizable(false);
            this.field_739 = Display.getWidth() > 0 ? Display.getWidth() : desktop.getWidth();
            this.field_740 = Display.getHeight() > 0 ? Display.getHeight() : desktop.getHeight();
         } else {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
            Display.setFullscreen(false);
            Display.setResizable(true);
            int width = Math.max(320, this.field_741);
            int height = Math.max(240, this.field_742);
            Display.setDisplayMode(new DisplayMode(width, height));
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            Display.setLocation(
               (int)((screen.getWidth() - (double)width) / 2.0),
               (int)((screen.getHeight() - (double)height) / 2.0)
            );
            this.field_739 = width;
            this.field_740 = height;
         }

         if (this.currentScreen != null) {
            this.resize(this.field_739, this.field_740);
         } else {
            this.updateFramebufferSize();
         }

         if (this.gameSettings != null) {
            com.cheatbreaker.client.custom.AngelicaRendererIntegration.setVSyncEnabledIfOpenGL(this.gameSettings.enableVsync);
         }

         this.resetSize();
         logger.info(
            "[YUKI] display mode=" + this.displayMode
               + " fullscreen=" + this.fullscreen
               + " exclusive=" + this.exclusiveFullscreen
               + " window=" + Display.getWidth() + "x" + Display.getHeight()
         );

         if (updateSetting && ClientRef.cb != null && ClientRef.cb.getGlobalSettings() != null) {
            ClientRef.cb.getGlobalSettings().displayMode.setValue(normalized, false);
         }
      } catch (Exception var4) {
         logger.error("Couldn't apply display mode " + normalized, var4);
      }
   }

   public Framebuffer getFramebuffer() {
      return this.framebufferMc;
   }

   private void startTimerHackThread() {
      Thread var1 = new Thread("Timer hack thread") {
         @Override
         public void run() {
            while (Minecraft.this.running) {
               try {
                  Thread.sleep(2147483647L);
               } catch (InterruptedException var2) {
               }
            }
         }
      };
      var1.setDaemon(true);
      var1.start();
   }

   public void crashed(CrashReport crash) {
      this.hasCrashed = true;
      this.crashReporter = crash;
   }

   public void displayCrashReport(CrashReport crashReportIn) {
      File var2 = new File(getMinecraft().mcDataDir, "crash-reports");
      File var3 = new File(var2, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
      System.out.println(crashReportIn.getCompleteReport());
      if (crashReportIn.getFile() != null) {
         System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + crashReportIn.getFile());
         System.exit(-1);
      } else if (crashReportIn.saveToFile(var3)) {
         System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var3.getAbsolutePath());
         System.exit(-1);
      } else {
         System.out.println("#@?@# Game crashed! Crash report could not be saved. #@?@#");
         System.exit(-2);
      }
   }

   public void dispatchKeypresses() {
      int var1 = Keyboard.getEventKey();
      if (var1 != 0
         && !Keyboard.isRepeatEvent()
         && (!(this.currentScreen instanceof GuiControls) || ((GuiControls)this.currentScreen).time <= getSystemTime() - 20L)
         && Keyboard.getEventKeyState()) {
         if (var1 == this.gameSettings.keyBinding9.getKeyCode()) {
            this.toggleFullscreen();
         } else if (var1 == this.gameSettings.keyBinding6.getKeyCode()) {
            ScreenShotHelper.method_629(this.mcDataDir, this.field_739, this.field_740, this.framebufferMc);
         }
      }
   }

   public void setServer(String serverHostname, int serverPort) {
      this.serverName = serverHostname;
      this.rightClickDelayTimer = serverPort;
   }

   private void startGame() throws LWJGLException {
      // The launcher writes -Dangelica.sdlgpu.enable; the in-game switch also
      // latches the Angelica config. Read both so a Vulkan launch is recognised
      // even when it came from the in-game renderer setting.
      boolean sdlGpuRequested = Boolean.parseBoolean(System.getProperty("angelica.sdlgpu.enable", "false"));
      if (!sdlGpuRequested) {
         try {
            sdlGpuRequested = com.cheatbreaker.client.custom.AngelicaRendererIntegration.isSdlGpuRequested();
         } catch (Throwable ignored) {
         }
      }

      // LWJGL3ify initializes SDL from Display.create(), but GameSettings loads
      // options first and updateVSync() calls Display.setVSyncEnabled(). That
      // call fails with "Video subsystem has not been initialized" unless SDL
      // is brought up before options are read. Sys.initialize() is idempotent,
      // and Display.create() still performs the actual window creation later.
      try {
         com.cheatbreaker.client.custom.AngelicaRendererIntegration.initializeSdlVideo();
      } catch (Throwable t) {
         if (sdlGpuRequested) {
            LWJGLException failure = new LWJGLException("Vulkan requested but SDL video initialization failed: " + t);
            failure.initCause(t);
            throw failure;
         }
         System.err.println("[YukiRenderer] SDL video pre-initialization failed: " + t);
      }

      this.gameSettings = new GameSettings(this, this.mcDataDir);
      if (this.gameSettings.field_258 > 0 && this.gameSettings.field_257 > 0) {
         this.field_739 = this.gameSettings.field_257;
         this.field_740 = this.gameSettings.field_258;
      }

      try {
         if (this.exclusiveFullscreen) {
            // True fullscreen: the OS owns the display mode. Do not set the
            // undecorated flag here or LWJGL will build a borderless window instead.
            this.gameSettings.fullScreen = true;
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
            DisplayMode bfrDesktop = Display.getDesktopDisplayMode();
            this.field_739 = bfrDesktop.getWidth();
            this.field_740 = bfrDesktop.getHeight();
            Display.setDisplayMode(bfrDesktop);
            Display.setFullscreen(true);
         } else if (this.currentlyBorderless) {
            // Borderless fullscreen: a screen-sized undecorated window, not a real
            // fullscreen display change.
            this.gameSettings.fullScreen = true;
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
            DisplayMode bfrDesktop = Display.getDesktopDisplayMode();
            this.field_739 = bfrDesktop.getWidth();
            this.field_740 = bfrDesktop.getHeight();
            Display.setDisplayMode(bfrDesktop);
            Display.setLocation(0, 0);
            Display.setResizable(false);
         } else {
            // Windowed mode: request the configured size. Do NOT touch AWT here
            // (Toolkit / GraphicsEnvironment): initialising the AWT toolkit before
            // Display.create() makes LWJGL 2 fall back to a 136x120 window on Windows,
            // which is what produced the unusable tiny window.
            int bfrW = Math.max(320, this.field_739);
            int bfrH = Math.max(240, this.field_740);

            this.field_739 = bfrW;
            this.field_740 = bfrH;
            Display.setDisplayMode(new DisplayMode(bfrW, bfrH));
         }
      } catch (LWJGLException var9) {
         var9.printStackTrace();
      }

      // Both fullscreen modes pin the window; only Windowed stays resizable.
      Display.setResizable(!this.fullscreen);
      Display.setTitle("Minecraft 1.7.10");
      logger.info("LWJGL Version: " + Sys.getVersion());
      Util.EnumOS var1 = Util.getOSType();
      if (var1 != Util.EnumOS.OSX) {
         try {
            java.util.ArrayList<ByteBuffer> iconBuffers = new java.util.ArrayList<ByteBuffer>();
            String[] iconPaths = new String[]{"client/icon-16.png", "client/icon-32.png", "client/icon-48.png", "client/icon-256.png", "client/icon-1.png", "client/icon-2.png"};
            for (String iconPath : iconPaths) {
               try {
                  InputStream iconStream = this.mcDefaultResourcePack.getInputStream(new ResourceLocation(iconPath));
                  if (iconStream != null) {
                     iconBuffers.add(this.readImageToBuffer(iconStream));
                  }
               } catch (Exception ignored) {
               }
            }
            if (!iconBuffers.isEmpty()) {
               Display.setIcon(iconBuffers.toArray(new ByteBuffer[0]));
            }
         } catch (Exception var8) {
            logger.error("Couldn't set icon", var8);
         }
      }

      try {
         // Angelica overwrites this method for the GL context and injects the SDL
         // GPU window at its head, so it must be the single window entry point.
         ForgeHooksClient.createDisplay();
         if (sdlGpuRequested && !com.cheatbreaker.client.custom.AngelicaRendererIntegration.isVulkanPresentationActive()) {
            // Angelica's injector falls through to a GL window when the SDL
            // device/window/presenter path fails. Vulkan was selected explicitly,
            // so report the real failure instead of pretending OpenGL was intended.
            throw new LWJGLException(
               "Vulkan requested but SDL GPU presentation is not active: "
                  + com.cheatbreaker.client.custom.AngelicaRendererIntegration.getFallbackReason());
         } else if (sdlGpuRequested) {
            com.cheatbreaker.client.custom.AngelicaRendererIntegration.logPresentationConfirmed();
         }
      } catch (LWJGLException var7) {
         logger.error("Couldn't create the game window", var7);

         if (sdlGpuRequested) {
            System.err.println("[YukiRenderer] Vulkan window creation failed; refusing the OpenGL fallback: " + var7);
            throw var7;
         }

         try {
            Thread.sleep(1000L);
         } catch (InterruptedException var61) {
         }

         if (this.fullscreen) {
            this.updateDisplayMode();
         }

         try {
            Display.create();
         } catch (LWJGLException var5) {
            var5.printStackTrace();
         }
      }

      // LWJGL 2 does not apply the windowed display mode requested before
      // Display.create(): on Windows the window comes out at the OS minimum
      // (136x120), which is the real cause of the "tiny window / world squeezed
      // into the bottom-left corner" bug. Resizing it after creation works, so
      // restore the configured resolution once, then trust the real window size.
      if (!this.fullscreen && !sdlGpuRequested) {
         try {
            logger.info("[YUKI] window after create: " + Display.getWidth() + "x" + Display.getHeight());
            if (Display.getWidth() < 320 || Display.getHeight() < 240) {
               Display.setDisplayMode(new DisplayMode(Math.max(320, this.field_739), Math.max(240, this.field_740)));
               Display.setLocation(0, 0);
               logger.info("[YUKI] window after resize: " + Display.getWidth() + "x" + Display.getHeight());
            }
         } catch (Throwable bfrResize) {
            logger.warn("Couldn't restore the window size", bfrResize);
         }
      } else if (this.exclusiveFullscreen && !sdlGpuRequested) {
         // Re-apply exclusive fullscreen after the native window exists. Some
         // LWJGL 2 builds only honour Display.setFullscreen() after Display.create().
         try {
            DisplayMode bfrDesktop = Display.getDesktopDisplayMode();
            if (Display.getWidth() <= 0 || Display.getHeight() <= 0) {
               Display.setFullscreen(false);
               Display.setDisplayMode(new DisplayMode(
                  Math.max(320, bfrDesktop.getWidth() - 1),
                  Math.max(240, bfrDesktop.getHeight() - 1)));
            }
            Display.setDisplayMode(bfrDesktop);
            Display.setFullscreen(true);
            Display.setResizable(false);
            this.field_739 = Display.getWidth() > 0 ? Display.getWidth() : bfrDesktop.getWidth();
            this.field_740 = Display.getHeight() > 0 ? Display.getHeight() : bfrDesktop.getHeight();
            logger.info("[YUKI] exclusive fullscreen " + this.field_739 + "x" + this.field_740);
         } catch (Throwable bfrFullscreen) {
            logger.warn("Couldn't apply exclusive fullscreen", bfrFullscreen);
         }
      } else if (!sdlGpuRequested) {
         // LWJGL ignores part of the pre-create geometry on Windows, so pin the
         // borderless window to the desktop once it actually exists. Re-reading the
         // real window size here is what keeps the framebuffer, the GL viewport and
         // the mouse coordinate space identical.
         try {
            DisplayMode bfrDesktop = Display.getDesktopDisplayMode();
            // LWJGL 2 sometimes creates the native window with a bogus geometry
            // (0-wide at y=screenHeight) even though the display mode is already the
            // desktop mode. `setDisplayMode(sameMode)` is a no-op, so nudge the mode
            // once and set it back: that goes through nResize() and forces the native
            // window to the real desktop size, which is what keeps the GL viewport and
            // the mouse hitboxes aligned.
            if (Display.getWidth() <= 0 || Display.getHeight() <= 0) {
               Display.setDisplayMode(new DisplayMode(
                  Math.max(320, bfrDesktop.getWidth() - 1),
                  Math.max(240, bfrDesktop.getHeight() - 1)));
            }
            Display.setDisplayMode(bfrDesktop);
            Display.setLocation(0, 0);
            Display.setResizable(false);
            this.field_739 = Display.getWidth() > 0 ? Display.getWidth() : bfrDesktop.getWidth();
            this.field_740 = Display.getHeight() > 0 ? Display.getHeight() : bfrDesktop.getHeight();
            logger.info("[YUKI] borderless fullscreen " + this.field_739 + "x" + this.field_740 + " at 0,0");
         } catch (Throwable bfrFullscreen) {
            logger.warn("Couldn't apply borderless fullscreen", bfrFullscreen);
         }
      }

      try {
         int bfrW = Display.getWidth();
         int bfrH = Display.getHeight();
         if (bfrW > 0 && bfrH > 0) {
            this.field_739 = bfrW;
            this.field_740 = bfrH;
         }
      } catch (Throwable bfrIgnored) {
      }

      OpenGlHelper.initializeTextures();
      (this.framebufferMc = new Framebuffer(this.field_739, this.field_740, true)).setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.guiAchievement = new GuiAchievement(this);
      this.metadataSerializer_.registerMetadataSectionType(new TextureMetadataSectionSerializer(), TextureMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new FontMetadataSectionSerializer(), FontMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new AnimationMetadataSectionSerializer(), AnimationMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new PackMetadataSectionSerializer(), PackMetadataSection.class);
      this.metadataSerializer_.registerMetadataSectionType(new LanguageMetadataSectionSerializer(), LanguageMetadataSection.class);
      this.saveLoader = new AnvilSaveConverter(new File(this.mcDataDir, "saves"));
      this.mcResourcePackRepository = new ResourcePackRepository(
         this.fileResourcepacks, new File(this.mcDataDir, "server-resource-packs"), this.mcDefaultResourcePack, this.metadataSerializer_, this.gameSettings
      );
      this.mcResourceManager = new SimpleReloadableResourceManager(this.metadataSerializer_);
      this.mcLanguageManager = new LanguageManager(this.metadataSerializer_, this.gameSettings.language);
      this.mcResourceManager.registerReloadListener(this.mcLanguageManager);
      this.refreshResources();
      this.renderEngine = new TextureManager(this.mcResourceManager);
      this.mcResourceManager.registerReloadListener(this.renderEngine);
      this.skinManager = new SkinManager(this.renderEngine, new File(this.fileAssets, "skins"), this.sessionService);
      (this.cbLoadingScreen = new LoadingScreen(8)).drawMenu(0.0F, 0.0F);
      this.cbLoadingScreen.newMessage("Sound Handler");
      this.mcSoundHandler = new SoundHandler(this.mcResourceManager, this.gameSettings);
      this.mcResourceManager.registerReloadListener(this.mcSoundHandler);
      this.mcMusicTicker = new MusicTicker(this);
      this.cbLoadingScreen.newMessage("Font Renderers");
      this.fontRendererObj = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/ascii.png"), this.renderEngine, false);
      if (this.gameSettings.language != null) {
         this.fontRendererObj.setBidiFlag(this.isUnicode());
         this.fontRendererObj.setUnicodeFlag(this.mcLanguageManager.isCurrentLanguageBidirectional());
      }

      this.standardGalacticFontRenderer = new FontRenderer(this.gameSettings, new ResourceLocation("textures/font/ascii_sga.png"), this.renderEngine, false);
      this.mcResourceManager.registerReloadListener(this.fontRendererObj);
      this.mcResourceManager.registerReloadListener(this.standardGalacticFontRenderer);
      this.mcResourceManager.registerReloadListener(new GrassColorReloadListener());
      this.mcResourceManager.registerReloadListener(new FoliageColorReloadListener());
      this.cbLoadingScreen.newMessage("Items");
      RenderManager.instance.itemRenderer = new ItemRenderer(this);
      this.cbLoadingScreen.newMessage("Entities");
      this.entityRenderer = new EntityRenderer(this, this.mcResourceManager);
      this.mcResourceManager.registerReloadListener(this.entityRenderer);
      AchievementList.openInventory.setStatStringFormatter(new IStatStringFormat() {
         @Override
         public String formatString(String var1) {
            try {
               return String.format(var1, GameSettings.getKeyDisplayString(Minecraft.this.gameSettings.keyBindInventory.getKeyCode()));
            } catch (Exception var3) {
               return "Error: " + var3.getLocalizedMessage();
            }
         }
      });
      this.mouseHelper = new MouseHelper();
      this.checkGLError("Pre startup");
      GL11.glEnable(3553);
      GL11.glShadeModel(7425);
      GL11.glClearDepth(1.0);
      GL11.glEnable(2929);
      GL11.glDepthFunc(515);
      GL11.glEnable(3008);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glCullFace(1029);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      this.checkGLError("Startup");
      this.cbLoadingScreen.newMessage("World");
      this.renderGlobal = new RenderGlobal(this);
      this.cbLoadingScreen.newMessage("Blocks");
      (this.textureMapBlocks = new TextureMap(0, "textures/blocks")).setAnisotropicFiltering(this.gameSettings.anisotropicFiltering);
      this.textureMapBlocks.setMipmapLevels(this.gameSettings.mipmapLevels);
      this.renderEngine.loadTextureMap(TextureMap.locationBlocksTexture, this.textureMapBlocks);
      this.renderEngine.loadTextureMap(TextureMap.locationItemsTexture, new TextureMap(1, "textures/items"));
      GL11.glViewport(0, 0, this.field_739, this.field_740);
      this.cbLoadingScreen.newMessage("Effects");
      this.effectRenderer = new EffectRenderer(this.theWorld, this.renderEngine);
      this.checkGLError("Post startup");
      this.ingameGUI = new GuiIngame(this);
      this.cbLoadingScreen.newMessage("Mods");
      try {
         new CheatBreaker().initialize();
      } catch (IOException sneaky$) {
         throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged
      }
      if (this.serverName != null) {
         ServerData var5 = new ServerData(this.serverName, this.serverName);
         this.setServerData(var5);
         this.displayGuiScreen(new GuiConnecting(new GuiMainMenu(), this, var5));
      } else {
         this.displayGuiScreen(new GuiMainMenu());
      }

      this.cbLoadingScreen = null;
      this.renderEngine.deleteTexture(this.mojangLogo);
      this.mojangLogo = null;
      this.loadingScreen = new LoadingScreenRenderer(this);
      if (this.gameSettings.fullScreen && !this.fullscreen) {
         this.toggleFullscreen();
      }

      try {
         com.cheatbreaker.client.custom.AngelicaRendererIntegration.setVSyncEnabledIfOpenGL(this.gameSettings.enableVsync);
      } catch (OpenGLException var4) {
         // A driver that rejects wglSwapIntervalEXT must not rewrite the user's setting.
         // BetterFastRender.vanillaVsyncGuard falls back to software pacing at the monitor
         // refresh, so keep enableVsync as configured and only report the failure once.
         logger.warn("[YUKI] driver refused VSync request; keeping configured setting and using software pacing", var4);
      }

      BetterFastRender.startup();
   }

   public boolean isUnicode() {
      return this.mcLanguageManager.isCurrentLocaleUnicode() || this.gameSettings.forceUnicodeFont;
   }

   public void refreshResources() {
      ArrayList var1 = Lists.newArrayList(this.defaultResourcePacks);

      for (ResourcePackRepository.Entry var3 : (Iterable<ResourcePackRepository.Entry>)(Iterable)this.mcResourcePackRepository.getRepositoryEntries()) {
         try {
            var1.add(var3.getResourcePack());
         } catch (Exception var5) {
         }
      }

      if (this.mcResourcePackRepository.getResourcePackInstance() != null) {
         var1.add(this.mcResourcePackRepository.getResourcePackInstance());
      }

      try {
         this.mcResourceManager.reloadResources(var1);
      } catch (RuntimeException var41) {
         logger.info("Caught error stitching, removing all assigned resourcepacks", var41);
         var1.clear();
         var1.addAll(this.defaultResourcePacks);
         this.mcResourcePackRepository.func_148527_a(Collections.emptyList());
         this.mcResourceManager.reloadResources(var1);
         this.gameSettings.resourcePacks.clear();
         this.gameSettings.saveOptions();
      }

      this.mcLanguageManager.parseLanguageMetadata(var1);
      if (this.renderGlobal != null) {
         this.renderGlobal.loadRenderers();
      }
   }

   private void addDefaultResourcePack() {
      this.defaultResourcePacks.add(this.mcDefaultResourcePack);
   }

   private ByteBuffer readImageToBuffer(InputStream imageStream) throws IOException {
      BufferedImage var2 = null;

      try {
         var2 = ImageIO.read(imageStream);
      } catch (IOException var9) {
         var9.printStackTrace();
      }

      int[] var3 = var2.getRGB(0, 0, var2.getWidth(), var2.getHeight(), null, 0, var2.getWidth());
      ByteBuffer var4 = ByteBuffer.allocate(4 * var3.length);

      for (int var8 : var3) {
         var4.putInt(var8 << 8 | var8 >> 24 & 0xFF);
      }

      ((Buffer)var4).flip();
      return var4;
   }

   private void updateDisplayMode() throws LWJGLException {
      HashSet var1 = new HashSet();

      try {
         Collections.addAll(var1, Display.getAvailableDisplayModes());
      } catch (LWJGLException var9) {
         var9.printStackTrace();
      }

      DisplayMode var2 = Display.getDesktopDisplayMode();
      if (!var1.contains(var2) && Util.getOSType() == Util.EnumOS.OSX) {
         for (DisplayMode var4 : macDisplayModes) {
            boolean var5 = true;

            for (DisplayMode var7 : (Iterable<DisplayMode>)(Iterable)var1) {
               if (var7.getBitsPerPixel() == 32 && var7.getWidth() == var4.getWidth() && var7.getHeight() == var4.getHeight()) {
                  var5 = false;
                  break;
               }
            }

            if (!var5) {
               for (DisplayMode var7x : (Iterable<DisplayMode>)(Iterable)var1) {
                  if (var7x.getBitsPerPixel() == 32 && var7x.getWidth() == var4.getWidth() / 2 && var7x.getHeight() == var4.getHeight() / 2) {
                     var2 = var7x;
                     break;
                  }
               }
            }
         }
      }

      try {
         Display.setDisplayMode(var2);
      } catch (LWJGLException var8) {
         var8.printStackTrace();
      }

      this.field_739 = var2.getWidth();
      this.field_740 = var2.getHeight();
   }

   private void loadScreen() throws LWJGLException {
      ScaledResolution var1 = new ScaledResolution(this, this.field_739, this.field_740);
      int var2 = var1.getScaleFactor();
      Framebuffer var3 = new Framebuffer(var1.getScaledWidth() * var2, var1.getScaledHeight() * var2, true);
      var3.bindFramebuffer(false);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, (double)var1.getScaledWidth(), (double)var1.getScaledHeight(), 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      GL11.glDisable(2929);
      GL11.glEnable(3553);

      try {
         this.mojangLogo = this.renderEngine
            .getDynamicTextureLocation("logo", new DynamicTexture(ImageIO.read(this.mcDefaultResourcePack.getInputStream(locationMojangPng))));
         this.renderEngine.bindTexture(this.mojangLogo);
      } catch (IOException var71) {
         logger.error("Unable to load logo: " + locationMojangPng, var71);
      }

      Tessellator var5 = Tessellator.instance;
      var5.startDrawingQuads();
      var5.setColorOpaque_I(16777215);
      var5.addVertexWithUV(0.0, (double)this.field_740, 0.0, 0.0, 0.0);
      var5.addVertexWithUV((double)this.field_739, (double)this.field_740, 0.0, 0.0, 0.0);
      var5.addVertexWithUV((double)this.field_739, 0.0, 0.0, 0.0, 0.0);
      var5.addVertexWithUV(0.0, 0.0, 0.0, 0.0, 0.0);
      var5.draw();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      var5.setColorOpaque_I(16777215);
      short var6 = 256;
      short var7 = 256;
      this.scaledTessellator((var1.getScaledWidth() - 256) / 2, (var1.getScaledHeight() - 256) / 2, 0, 0, 256, 256);
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      var3.unbindFramebuffer();
      var3.framebufferRender(var1.getScaledWidth() * var2, var1.getScaledHeight() * var2);
      GL11.glEnable(3008);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glFlush();
      this.resetSize();
   }

   public void scaledTessellator(int width, int height, int width2, int height2, int stdTextureWidth, int stdTextureHeight) {
      float var7 = 0.00390625F;
      float var8 = 0.00390625F;
      Tessellator var9 = Tessellator.instance;
      var9.startDrawingQuads();
      var9.addVertexWithUV(
         (double)(width + 0),
         (double)(height + stdTextureHeight),
         0.0,
         (double)((float)(width2 + 0) * 0.00390625F),
         (double)((float)(height2 + stdTextureHeight) * 0.00390625F)
      );
      var9.addVertexWithUV(
         (double)(width + stdTextureWidth),
         (double)(height + stdTextureHeight),
         0.0,
         (double)((float)(width2 + stdTextureWidth) * 0.00390625F),
         (double)((float)(height2 + stdTextureHeight) * 0.00390625F)
      );
      var9.addVertexWithUV(
         (double)(width + stdTextureWidth),
         (double)(height + 0),
         0.0,
         (double)((float)(width2 + stdTextureWidth) * 0.00390625F),
         (double)((float)(height2 + 0) * 0.00390625F)
      );
      var9.addVertexWithUV(
         (double)(width + 0), (double)(height + 0), 0.0, (double)((float)(width2 + 0) * 0.00390625F), (double)((float)(height2 + 0) * 0.00390625F)
      );
      var9.draw();
   }

   public ISaveFormat getSaveLoader() {
      return this.saveLoader;
   }

   public void displayGuiScreen(GuiScreen guiScreenIn) {
      this.guiScreen = this.currentScreen;
      if (this.currentScreen != null) {
         if (this.entityRenderer.isShaderActive()) {
            this.entityRenderer.method_142();
         }

         this.currentScreen.t_();
      }

      if (guiScreenIn == null && this.theWorld == null) {
         guiScreenIn = new GuiMainMenu();
      } else if (guiScreenIn == null && this.thePlayer.getHealth() <= 0.0F) {
         guiScreenIn = new GuiGameOver();
      }

      if (guiScreenIn instanceof GuiMainMenu) {
         this.gameSettings.showDebugInfo = false;
         if ((Boolean)ClientRef.cb.getGlobalSettings().clearChatOnRelog.getValue()) {
            this.ingameGUI.getChatGUI().clearChatMessages();
         }
      }

      if (guiScreenIn instanceof GuiMainMenu) {
         guiScreenIn = new com.cheatbreaker.client.ui.mainmenu.MainMenu();
      }

      if ((this.currentScreen = guiScreenIn) != null) {
         this.setIngameNotInFocus();
         ScaledResolution var2 = new ScaledResolution(this, this.field_739, this.field_740);
         int var3 = var2.getScaledWidth();
         int var4 = var2.getScaledHeight();
         guiScreenIn.setWorldAndResolution(this, var3, var4);
         OverlayGui.getInstance().setResolution(new ScaledResolution(this, this.field_739, this.field_740));
         this.skipRenderWorld = false;
      } else {
         this.mcSoundHandler.resumeSounds();
         this.setIngameFocus();
      }
   }

   private void checkGLError(String message) {
   }

   public void shutdownMinecraftApplet() {
      try {
         this.gameSettings.saveOptions();
         ClientRef.cb.configManager.write();
         ClientRef.cb.getWebsocket().close();
         logger.info("Stopping!");

         try {
            this.loadWorld((WorldClient)null);
         } catch (Throwable var7) {
         }

         try {
            GLAllocation.deleteTexturesAndDisplayLists();
         } catch (Throwable var6) {
         }

         this.mcSoundHandler.unloadSounds();
      } finally {
         com.cheatbreaker.client.custom.AngelicaRendererIntegration.shutdownFrameHooks();
         Display.destroy();
         if (!this.hasCrashed) {
            System.exit(0);
         }
      }

      System.gc();
   }

   public void run() {
      this.running = true;

      try {
         this.startGame();
      } catch (Throwable var11) {
         CrashReport var1 = CrashReport.makeCrashReport(var11, "Initializing game");
         var1.makeCategory("Initialization");
         this.displayCrashReport(this.addGraphicsAndWorldToCrashReport(var1));
         return;
      }

      try {
         try {
            while (this.running) {
               if (this.hasCrashed && this.crashReporter != null) {
                  this.displayCrashReport(this.crashReporter);
                  return;
               } else {
                  try {
                     this.runGameLoop();
                  } catch (OutOfMemoryError var10) {
                     this.freeMemory();
                     this.displayGuiScreen(new GuiMemoryErrorScreen());
                     System.gc();
                  }
               }
            }

            return;
         } catch (MinecraftError var12) {
         } catch (ReportedException var13) {
            this.addGraphicsAndWorldToCrashReport(var13.getCrashReport());
            this.freeMemory();
            logger.fatal("Reported exception thrown!", var13);
            this.displayCrashReport(var13.getCrashReport());
         } catch (Throwable var14) {
            CrashReport var1 = this.addGraphicsAndWorldToCrashReport(new CrashReport("Unexpected error", var14));
            this.freeMemory();
            logger.fatal("Unreported exception thrown!", var14);
            this.displayCrashReport(var1);
         }
      } finally {
         this.shutdownMinecraftApplet();
      }
   }

   private void runGameLoop() {
      // Non-Forge launch: Angelica's frame lifecycle mixin is not loaded.
      com.cheatbreaker.client.custom.AngelicaRendererIntegration.bootstrapFirstFrame();
      HitFix.beforeFrame(this);
      try { com.cheatbreaker.client.custom.opt.OptHooks.beginFrame(); } catch (Throwable ignored) {}
      this.mcProfiler.startSection("root");
      if (Display.isCreated() && Display.isCloseRequested()) {
         this.shutdown();
      }

      if (this.isGamePaused && this.theWorld != null) {
         float var1 = this.timer.renderPartialTicks;
         this.timer.updateTimer();
         this.timer.renderPartialTicks = var1;
      } else {
         this.timer.updateTimer();
      }

      if (this.refreshTexturePacksScheduled) {
         this.refreshTexturePacksScheduled = false;
         this.refreshResources();
      }

      long var2 = System.nanoTime();
      this.mcProfiler.startSection("tick");

      for (int var3 = 0; var3 < this.timer.elapsedTicks; var3++) {
         this.runTick();
      }

      this.mcProfiler.endStartSection("preRenderErrors");
      long var4 = System.nanoTime() - var2;
      this.checkGLError("Pre render");
      RenderBlocks.fancyGrass = this.gameSettings.fancyGraphics;
      this.mcProfiler.endStartSection("sound");
      this.mcSoundHandler.setListener(this.thePlayer, this.timer.renderPartialTicks);
      this.mcProfiler.endSection();
      this.mcProfiler.startSection("render");
      GL11.glPushMatrix();
      GL11.glClear(16640);
      // Keep the offscreen framebuffer in sync with the real window before binding it,
      // then re-assert the viewport: LWJGL keeps whatever viewport was last set, so a
      // stale (startup-sized) viewport clips the whole world into a tiny rectangle in
      // the bottom-left corner of an otherwise black window.
      BetterFastRender.ensureFramebuffer(this);
      this.framebufferMc.bindFramebuffer(true);
      GL11.glViewport(0, 0, Math.max(1, this.framebufferMc.framebufferWidth), Math.max(1, this.framebufferMc.framebufferHeight));
      this.mcProfiler.startSection("display");
      GL11.glEnable(3553);
      if (this.thePlayer != null && this.thePlayer.isEntityInsideOpaqueBlock()) {
         this.gameSettings.thirdPersonView = 0;
      }

      this.mcProfiler.endSection();
      if (!this.skipRenderWorld) {
         this.mcProfiler.endStartSection("gameRenderer");
         this.entityRenderer.updateCameraAndRender(this.timer.renderPartialTicks);
         this.mcProfiler.endSection();
      }

      GL11.glFlush();
      this.mcProfiler.endSection();
      if (!Display.isActive() && this.fullscreen && (Boolean)ClientRef.cb.getGlobalSettings().unfullscreenWhenNotInFocus.getValue()) {
         this.toggleFullscreen();
      }

      if (this.gameSettings.showDebugInfo && this.gameSettings.showDebugProfilerChart) {
         if (!this.mcProfiler.profilingEnabled) {
            this.mcProfiler.clearProfiling();
         }

         this.mcProfiler.profilingEnabled = true;
         this.displayDebugInfo(var4);
      } else {
         this.mcProfiler.profilingEnabled = false;
         this.debugUpdateTime = System.nanoTime();
      }

      this.guiAchievement.updateAchievementWindow();
      this.framebufferMc.unbindFramebuffer();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      // Blit to the window size tracked by resetSize(). Never read Display.getWidth()/
      // getHeight() here: LWJGL reports transient values (e.g. 0x859) while Windows is
      // resizing the window, which left an unpainted band at the top of the frame.
      int blitWidth = Math.max(1, this.field_739);
      int blitHeight = Math.max(1, this.field_740);
      GL11.glViewport(0, 0, blitWidth, blitHeight);
      this.framebufferMc.framebufferRender(blitWidth, blitHeight);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.entityRenderer.func_152430_c(this.timer.renderPartialTicks);
      GL11.glPopMatrix();
      this.mcProfiler.startSection("root");
      this.resetSize();
      Thread.yield();
      this.mcProfiler.startSection("stream");
      this.mcProfiler.startSection("update");
      this.mcProfiler.endStartSection("submit");
      this.mcProfiler.endSection();
      this.mcProfiler.endSection();
      this.checkGLError("Post render");
      this.fpsCounter++;
      this.isGamePaused = this.isSingleplayer() && this.currentScreen != null && this.currentScreen.doesGuiPauseGame() && !this.theIntegratedServer.getPublic();

      while (getSystemTime() >= this.prevFrameTime + 1000L) {
         field_743 = debugFPS;
         debugFPS = this.fpsCounter;
         this.debugProfilerName = debugFPS + " fps, " + WorldRenderer.chunksUpdated + " chunk updates";
         WorldRenderer.chunksUpdated = 0;
         this.prevFrameTime += 1000L;
         this.fpsCounter = 0;
         this.usageSnooper.addMemoryStatsToSnooper();
         if (!this.usageSnooper.isSnooperRunning()) {
            this.usageSnooper.startSnooper();
         }
      }

      this.mcProfiler.endSection();
      // In-world concrete caps are paced by BetterFastRender.endFrame() for accuracy;
      // vanilla Display.sync still owns menus, the unfocused cap and the custom limiter.
      if (!BetterFastRender.controlsFramerate()
         && !BetterFastRender.ownsConcreteCap()
         && (
            this.isFramerateLimitBelowMax()
               || (Boolean)ClientRef.cb.getGlobalSettings().useCustomFPSLimiter.getValue()
               || !Display.isActive() && (Boolean)ClientRef.cb.getGlobalSettings().limitWhenUnfocused.getValue()
               || this.theWorld == null && this.currentScreen != null
         )) {
         Display.sync(this.getLimitFramerate());
      }

      BetterFastRender.endFrame();
      // One-shot, Client-thread verification that the real presentation path
      // completed a frame (SDL GPU device + claimed window + presenter).
      try { com.cheatbreaker.client.custom.AngelicaRendererIntegration.logPostInitStatus(); } catch (Throwable ignored) {}
   }

   public void resetSize() {
      // Angelica's Forge mixin wraps Display.update() with frameEnd/frameBegin.
      // Do the same here so SDL GPU advances its frame/pool lifecycle.
      com.cheatbreaker.client.custom.AngelicaRendererIntegration.frameEnd();
      Display.update();
      com.cheatbreaker.client.custom.AngelicaRendererIntegration.frameBegin();
      int var1 = this.field_739;
      int var2 = this.field_740;
      // Always read the physical pixel size from LWJGL. Fractional DPI scaling and
      // programmatic resizes can change the drawable without setting wasResized(),
      // and reading it every frame keeps the framebuffer in sync. Transient values
      // (width 0 while Windows is mid-resize) are ignored.
      int var3 = Display.getWidth();
      int var4 = Display.getHeight();
      if (var3 > 0 && var4 > 0 && (var3 != var1 || var4 != var2)) {
         this.field_739 = var3;
         this.field_740 = var4;
         this.resize(this.field_739, this.field_740);
      }
   }

   public int getLimitFramerate() {
      int i = this.theWorld == null && this.currentScreen != null
         ? (this.currentScreen instanceof AbstractGui ? (Integer)ClientRef.cb.getGlobalSettings().mainMenuFPS.getValue() : 30)
         : (
            !Display.isActive() && (Boolean)ClientRef.cb.getGlobalSettings().limitWhenUnfocused.getValue()
               ? (Integer)ClientRef.cb.getGlobalSettings().unfocusedFPS.getValue()
               : (
                  (Boolean)ClientRef.cb.getGlobalSettings().useCustomFPSLimiter.getValue()
                     ? (Integer)ClientRef.cb.getGlobalSettings().customFPSLimit.getValue()
                     : this.gameSettings.limitFramerate
               )
         );
      // Recording-Friendly Mode caps the world FPS at the recording budget; menus and
      // unfocused limits keep their own values and are not touched.
      if (this.theWorld != null && com.cheatbreaker.client.custom.BetterFastRender.isRecordingFriendly()) {
         int j = com.cheatbreaker.client.custom.BetterFastRender.getRecordingFps();
         if (j > 30 && j < i) {
            i = j;
         }
      }
      return i;
   }

   public boolean isFramerateLimitBelowMax() {
      return (float)this.getLimitFramerate() < GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
   }

   public void freeMemory() {
      try {
         memoryReserve = new byte[0];
         this.renderGlobal.deleteAllDisplayLists();
      } catch (Throwable var4) {
      }

      try {
         System.gc();
      } catch (Throwable var3) {
      }

      try {
         System.gc();
         this.loadWorld((WorldClient)null);
      } catch (Throwable var2) {
      }

      System.gc();
   }

   private void updateDebugProfilerName(int keyCount) {
      List var2 = this.mcProfiler.getProfilingData(this.debug);
      if (var2 != null && !var2.isEmpty()) {
         Profiler.Result var3 = (Profiler.Result)var2.remove(0);
         if (keyCount == 0) {
            if (var3.field_76331_c.length() > 0) {
               int var4 = this.debug.lastIndexOf(".");
               if (var4 >= 0) {
                  this.debug = this.debug.substring(0, var4);
               }
            }
         } else {
            keyCount--;
            if (keyCount < var2.size() && !((Profiler.Result)var2.get(keyCount)).field_76331_c.equals("unspecified")) {
               if (this.debug.length() > 0) {
                  this.debug = this.debug + ".";
               }

               this.debug = this.debug + ((Profiler.Result)var2.get(keyCount)).field_76331_c;
            }
         }
      }
   }

   private void displayDebugInfo(long elapsedTicksTime) {
      if (this.mcProfiler.profilingEnabled) {
         List var3 = this.mcProfiler.getProfilingData(this.debug);
         Profiler.Result var4 = (Profiler.Result)var3.remove(0);
         GL11.glClear(256);
         GL11.glMatrixMode(5889);
         GL11.glEnable(2903);
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, (double)this.field_739, (double)this.field_740, 0.0, 1000.0, 3000.0);
         GL11.glMatrixMode(5888);
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
         GL11.glLineWidth(1.0F);
         GL11.glDisable(3553);
         Tessellator var5 = Tessellator.instance;
         short var6 = 160;
         int var7 = this.field_739 - 160 - 10;
         int var8 = this.field_740 - 320;
         GL11.glEnable(3042);
         var5.startDrawingQuads();
         var5.setColorRGBA_I(0, 200);
         var5.addVertex((double)((float)var7 - 176.00002F), (double)((float)var8 - 96.0F - 16.0F), 0.0);
         var5.addVertex((double)((float)var7 - 176.0F), (double)(var8 + 320), 0.0);
         var5.addVertex((double)((float)var7 + 176.0F), (double)(var8 + 320), 0.0);
         var5.addVertex((double)((float)var7 + 176.0F), (double)((float)var8 - 96.0F - 16.0F), 0.0);
         var5.draw();
         GL11.glDisable(3042);
         double var9 = 0.0;

         for (int var11 = 0; var11 < var3.size(); var11++) {
            Profiler.Result var12 = (Profiler.Result)var3.get(var11);
            int var13 = MathHelper.floor_double(var12.field_76332_a / 4.0) + 1;
            var5.startDrawing(6);
            var5.setColorOpaque_I(var12.func_76329_a());
            var5.addVertex((double)var7, (double)var8, 0.0);

            for (int var14 = var13; var14 >= 0; var14--) {
               float var15 = (float)((var9 + var12.field_76332_a * (double)var14 / (double)var13) * 2.8559932595432795 * 1.1F * 2.0 / 100.0);
               float var16 = MathHelper.sin(var15) * 160.0F;
               float var17 = MathHelper.cos(var15) * 160.0F * 0.032786883F * 15.250001F;
               var5.addVertex((double)((float)var7 + var16), (double)((float)var8 - var17), 0.0);
            }

            var5.draw();
            var5.startDrawing(5);
            var5.setColorOpaque_I((var12.func_76329_a() & 16711422) >> 1);

            for (int var23 = var13; var23 >= 0; var23--) {
               float var25 = (float)((var9 + var12.field_76332_a * (double)var23 / (double)var13) * 0.8F * 3.9269907584705193 * 2.0 / 100.0);
               float var27 = MathHelper.sin(var25) * 160.0F;
               float var33 = MathHelper.cos(var25) * 160.0F * 0.39411765F * 1.2686567F;
               var5.addVertex((double)((float)var7 + var27), (double)((float)var8 - var33), 0.0);
               var5.addVertex((double)((float)var7 + var27), (double)((float)var8 - var33 + 10.0F), 0.0);
            }

            var5.draw();
            var9 += var12.field_76332_a;
         }

         DecimalFormat var18 = new DecimalFormat("##0.00");
         GL11.glEnable(3553);
         String var19 = "";
         if (!var4.field_76331_c.equals("unspecified")) {
            var19 = var19 + "[0] ";
         }

         if (var4.field_76331_c.length() == 0) {
            var19 = var19 + "ROOT ";
         } else {
            var19 = var19 + var4.field_76331_c + " ";
         }

         int var22 = 16777215;
         this.fontRendererObj.drawStringWithShadow(var19, (float)(var7 - 160), (float)(var8 - 80 - 16), 16777215);
         this.fontRendererObj
            .drawStringWithShadow(
               var19 = var18.format(var4.field_76330_b) + "%",
               (float)(var7 + 160 - this.fontRendererObj.getStringWidth(var19)),
               (float)(var8 - 80 - 16),
               16777215
            );

         for (int var24 = 0; var24 < var3.size(); var24++) {
            Profiler.Result var26 = (Profiler.Result)var3.get(var24);
            String var28 = "";
            if (var26.field_76331_c.equals("unspecified")) {
               var28 = var28 + "[?] ";
            } else {
               var28 = var28 + "[" + (var24 + 1) + "] ";
            }

            var28 = var28 + var26.field_76331_c;
            this.fontRendererObj.drawStringWithShadow(var28, (float)(var7 - 160), (float)(var8 + 80 + var24 * 8 + 20), var26.func_76329_a());
            this.fontRendererObj
               .drawStringWithShadow(
                  var28 = var18.format(var26.field_76332_a) + "%",
                  (float)(var7 + 160 - 50 - this.fontRendererObj.getStringWidth(var28)),
                  (float)(var8 + 80 + var24 * 8 + 20),
                  var26.func_76329_a()
               );
            this.fontRendererObj
               .drawStringWithShadow(
                  var28 = var18.format(var26.field_76330_b) + "%",
                  (float)(var7 + 160 - this.fontRendererObj.getStringWidth(var28)),
                  (float)(var8 + 80 + var24 * 8 + 20),
                  var26.func_76329_a()
               );
         }
      }
   }

   public void shutdown() {
      this.running = false;
   }

   public void setIngameFocus() {
      if (Display.isActive() && !this.refreshTexturePacksScheduled_2) {
         this.refreshTexturePacksScheduled_2 = true;
         this.mouseHelper.grabMouseCursor();
         this.displayGuiScreen((GuiScreen)null);
         this.leftClickCounter = 10000;
      }
   }

   public void setIngameNotInFocus() {
      if (this.refreshTexturePacksScheduled_2) {
         KeyBinding.unPressAllKeys();
         this.refreshTexturePacksScheduled_2 = false;
         this.mouseHelper.ungrabMouseCursor();
      }
   }

   public void displayInGameMenu() {
      if (this.currentScreen == null) {
         this.displayGuiScreen(new GuiIngameMenu());
         if (this.isSingleplayer() && !this.theIntegratedServer.getPublic()) {
            this.mcSoundHandler.pauseSounds();
         }
      }
   }

   private void sendClickBlockToController(boolean leftClick) {
      if (!leftClick) {
         this.leftClickCounter = 0;
      }

      if (this.leftClickCounter <= 0) {
         if (leftClick && this.objectMouseOver != null && this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            int var2 = this.objectMouseOver.blockX;
            int var3 = this.objectMouseOver.blockY;
            int var4 = this.objectMouseOver.blockZ;
            if (this.theWorld.a_(var2, var3, var4).getMaterial() != Material.air) {
               this.playerController.onPlayerDamageBlock(var2, var3, var4, this.objectMouseOver.sideHit);
               if (this.thePlayer.isCurrentToolAdventureModeExempt(var2, var3, var4)) {
                  this.effectRenderer.addBlockHitEffects(var2, var3, var4, this.objectMouseOver.sideHit);
                  this.thePlayer.swingItem();
               }
            }
         } else {
            this.playerController.resetBlockRemoving();
         }
      }
   }

   private void clickMouse() {
      if (this.leftClickCounter <= 0) {
         this.thePlayer.swingItem();
         if (this.objectMouseOver == null) {
            logger.error("Null returned as 'hitResult', this shouldn't happen!");
            if (this.playerController.isNotCreative()) {
               this.leftClickCounter = 10;
            }
         } else {
            switch (Minecraft.SwitchMovingObjectType.$SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType[this.objectMouseOver
               .typeOfHit
               .ordinal()]) {
               case 1:
                  this.playerController.attackEntity(this.thePlayer, this.objectMouseOver.entityHit);
                  break;
               case 2:
                  int var1 = this.objectMouseOver.blockX;
                  int var2 = this.objectMouseOver.blockY;
                  int var3 = this.objectMouseOver.blockZ;
                  if (this.theWorld.a_(var1, var2, var3).getMaterial() != Material.air) {
                     this.playerController.clickBlock(var1, var2, var3, this.objectMouseOver.sideHit);
                  } else if (this.playerController.isNotCreative()) {
                     this.leftClickCounter = 10;
                  }
            }
         }
      }
   }

   private void rightClickMouse() {
      this.joinPlayerCounter = 4;
      boolean var1 = true;
      ItemStack var2 = this.thePlayer.inventory.getCurrentItem();
      if (this.objectMouseOver == null) {
         logger.warn("Null returned as 'hitResult', this shouldn't happen!");
      } else {
         switch (Minecraft.SwitchMovingObjectType.$SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType[this.objectMouseOver.typeOfHit.ordinal()]) {
            case 1:
               if (this.playerController.interactWithEntitySendPacket(this.thePlayer, this.objectMouseOver.entityHit)) {
                  var1 = false;
               }
               break;
            case 2:
               int var3 = this.objectMouseOver.blockX;
               int var4 = this.objectMouseOver.blockY;
               int var5 = this.objectMouseOver.blockZ;
               if (this.theWorld.a_(var3, var4, var5).getMaterial() != Material.air) {
                  int var6 = var2 != null ? var2.stackSize : 0;
                  if (this.playerController
                     .onPlayerRightClick(this.thePlayer, this.theWorld, var2, var3, var4, var5, this.objectMouseOver.sideHit, this.objectMouseOver.hitVec)) {
                     var1 = false;
                     this.thePlayer.swingItem();
                  }

                  if (var2 == null) {
                     return;
                  }

                  if (var2.stackSize == 0) {
                     this.thePlayer.inventory.mainInventory[this.thePlayer.inventory.currentItem] = null;
                  } else if (var2.stackSize != var6 || this.playerController.method_512()) {
                     this.entityRenderer.itemRenderer.resetEquippedProgress();
                  }
               }
         }
      }

      if (var1) {
         ItemStack var7 = this.thePlayer.inventory.getCurrentItem();
         if (var7 != null && this.playerController.sendUseItem(this.thePlayer, this.theWorld, var7)) {
            this.entityRenderer.itemRenderer.resetEquippedProgress2();
         }
      }
   }

   public void fixFullscreen() {
      boolean fullScreenNow = this.fullscreen;
      if (this.lastFullscreen != fullScreenNow) {
         this.fix(fullScreenNow);
         this.lastFullscreen = fullScreenNow;
      }
   }

   public void fix(boolean fullscreen) {
      this.applyDisplayMode(fullscreen ? this.displayMode : DISPLAY_WINDOWED);
   }

   public void toggleFullscreen() {
      String target;
      if (DISPLAY_WINDOWED.equals(this.displayMode)) {
         target = this.previousDisplayMode;
      } else {
         this.previousDisplayMode = this.displayMode;
         target = DISPLAY_WINDOWED;
      }

      this.applyDisplayMode(target, true);
   }

   public void resize(int width, int height) {
      this.field_739 = width <= 0 ? 1 : width;
      this.field_740 = height <= 0 ? 1 : height;
      if (this.currentScreen != null) {
         ScaledResolution var3 = new ScaledResolution(this, width, height);
         int var4 = var3.getScaledWidth();
         int var5 = var3.getScaledHeight();
         this.currentScreen.setWorldAndResolution(this, var4, var5);
      }

      this.loadingScreen = new LoadingScreenRenderer(this);
      this.updateFramebufferSize();
   }

   private void updateFramebufferSize() {
      int var1 = BetterFastRender.scaledWidth(this.field_739);
      int var2 = BetterFastRender.scaledHeight(this.field_740);
      this.framebufferMc.createBindFramebuffer(var1, var2);
      if (this.entityRenderer != null) {
         this.entityRenderer.updateShaderGroupSize(var1, var2);
      }

      // Re-assert the viewport immediately: createBindFramebuffer leaves the GL
      // viewport at the new size only when the FBO was actually recreated, and the
      // render loop assumes it already covers the whole framebuffer.
      GL11.glViewport(0, 0, Math.max(1, var1), Math.max(1, var2));
   }

   public void runTick() {
      HitFix.beforeTick(this);
      this.mcProfiler.startSection("scheduledExecutables");
      Queue var2 = this.scheduledTasks;
      Queue var12 = this.scheduledTasks;
      synchronized (this.scheduledTasks) {
         while (!this.scheduledTasks.isEmpty()) {
            ((FutureTask)this.scheduledTasks.poll()).run();
         }
      }

      this.mcProfiler.endSection();
      this.fontRendererObj.method_478();
      if (this.joinPlayerCounter > 0) {
         this.joinPlayerCounter--;
      }

      this.mcProfiler.startSection("gui");
      if (!this.isGamePaused) {
         this.ingameGUI.updateTick();
      }

      this.mcProfiler.endStartSection("pick");
      this.entityRenderer.getMouseOver(1.0F);
      this.mcProfiler.endStartSection("gameMode");
      if (!this.isGamePaused && this.theWorld != null) {
         this.playerController.updateController();
      }

      this.mcProfiler.endStartSection("textures");
      if (!this.isGamePaused) {
         this.renderEngine.tick();
      }

      if (this.currentScreen == null && this.thePlayer != null) {
         if (this.thePlayer.getHealth() <= 0.0F) {
            this.displayGuiScreen((GuiScreen)null);
         } else if (this.thePlayer.isPlayerSleeping() && this.theWorld != null) {
            this.displayGuiScreen(new GuiSleepMP());
         }
      } else if (this.currentScreen != null && this.currentScreen instanceof GuiSleepMP && !this.thePlayer.isPlayerSleeping()) {
         this.displayGuiScreen((GuiScreen)null);
      }

      if (this.currentScreen != null) {
         this.leftClickCounter = 10000;
      }

      ClientRef.cb.getEventBus().callEvent(new TickEvent());
      if (this.currentScreen != null) {
         try {
            this.currentScreen.handleInput();
         } catch (Throwable var9) {
            CrashReport var3 = CrashReport.makeCrashReport(var9, "Updating screen events");
            CrashReportCategory var5 = var3.makeCategory("Affected screen");
            var5.addCrashSectionCallable("Screen name", new Callable() {
               public String call() {
                  return Minecraft.this.currentScreen.getClass().getCanonicalName();
               }
            });
            throw new ReportedException(var3);
         }

         if (this.currentScreen != null) {
            try {
               this.currentScreen.updateScreen();
               OverlayGui.getInstance().pollNotifications();
            } catch (Throwable var8) {
               CrashReport var3 = CrashReport.makeCrashReport(var8, "Ticking screen");
               CrashReportCategory var5 = var3.makeCategory("Affected screen");
               var5.addCrashSectionCallable("Screen name", new Callable() {
                  public String call() {
                     return Minecraft.this.currentScreen.getClass().getCanonicalName();
                  }
               });
               throw new ReportedException(var3);
            }
         }
      }

      if (this.currentScreen == null || this.currentScreen.allowUserInput) {
         OverlayGui.getInstance().pollNotifications();
         this.mcProfiler.endStartSection("mouse");

         while (Mouse.next()) {
            int var7 = Mouse.getEventButton();
            KeyBinding.setKeyBindState(var7 - 100, Mouse.getEventButtonState());
            if (Mouse.getEventButtonState()) {
               KeyBinding.onTick(var7 - 100);
               ClientRef.cb.getEventBus().callEvent(new ClickEvent(var7));
            }

            ClientRef.cb.getEventBus().callEvent(new CollisionEvent(var7, Mouse.getEventButtonState()));
            long var8 = getSystemTime() - this.systemTime;
            if (var8 <= 200L) {
               int var9 = Mouse.getEventDWheel();
               if (var9 != 0) {
                  this.thePlayer.inventory.changeCurrentItem(var9);
                  if (this.gameSettings.noclip) {
                     if (var9 > 0) {
                        var9 = 1;
                     }

                     if (var9 < 0) {
                        var9 = -1;
                     }

                     GameSettings lIllIllIlIIllIllIlIlIIlIl = this.gameSettings;
                     lIllIllIlIIllIllIlIlIIlIl.noclipRate += (float)var9 * 0.13920455F * 1.7959183F;
                  }
               }

               if (this.currentScreen == null) {
                  if (!this.refreshTexturePacksScheduled_2 && Mouse.getEventButtonState()) {
                     this.setIngameFocus();
                  }
               } else if (this.currentScreen != null) {
                  this.currentScreen.a_();
               }
            }
         }

         if (this.leftClickCounter > 0) {
            this.leftClickCounter--;
         }

         this.mcProfiler.endStartSection("keyboard");

         while (Keyboard.next()) {
            KeyBinding.setKeyBindState(Keyboard.getEventKey(), Keyboard.getEventKeyState());
            if (Keyboard.getEventKeyState()) {
               KeyBinding.onTick(Keyboard.getEventKey());
            }

            if (this.systemTime_2 > 0L) {
               if (getSystemTime() - this.systemTime_2 >= 6000L) {
                  throw new ReportedException(new CrashReport("Manually triggered debug crash", new Throwable()));
               }

               if (!Keyboard.isKeyDown(46) || !Keyboard.isKeyDown(61)) {
                  this.systemTime_2 = -1L;
               }
            } else if (Keyboard.isKeyDown(46) && Keyboard.isKeyDown(61)) {
               this.systemTime_2 = getSystemTime();
            }

            this.dispatchKeypresses();
            if (Keyboard.getEventKeyState()) {
               if (Keyboard.isKeyDown(42) && Keyboard.getEventKey() == 15) {
                  this.displayGuiScreen(OverlayGui.createInstance(this.currentScreen));
               }

               ClientRef.cb.getEventBus().callEvent(new KeyboardEvent(Keyboard.getEventKey()));
               if (Keyboard.getEventKey() == ClientRef.cb.getGlobalSettings().keyBinding.getKeyCode()
                  && !(Boolean)ClientRef.cb.getGlobalSettings().streamerMode.getValue()
                  && !HiddenUi.blockRegularMenu(this)) {
                  this.displayGuiScreen(new CBModulesGui());
               }

               if (Keyboard.getEventKey() == ClientRef.cb.getGlobalSettings().keyBinding2.getKeyCode()) {
                  this.displayGuiScreen(new VoiceChatGui());
               }

               int var10 = ClientRef.cb.getGlobalSettings().keyBinding5.getKeyCode();
               if (var10 != 0 && Keyboard.getEventKey() == var10) {
                  this.field_748 = !this.field_748;
               }

               int tckeybind = ClientRef.cb.getGlobalSettings().toggleChat.getKeyCode();
               if (tckeybind != 0 && Keyboard.getEventKey() == tckeybind) {
                  this.togglechat = !this.togglechat;
               }

               int tskeybind = ClientRef.cb.getGlobalSettings().toggleScoreboard.getKeyCode();
               if (tskeybind != 0 && Keyboard.getEventKey() == tskeybind) {
                  this.toggleScoreboard = !this.toggleScoreboard;
               }

               int freekeybind = ClientRef.cb.getGlobalSettings().keyBinding4.getKeyCode();
               if (freekeybind != 0 && Keyboard.getEventKey() == freekeybind) {
                  this.freeTook = !this.freeTook;
               }

               if (Keyboard.getEventKey() == ClientRef.cb.getGlobalSettings().keyBinding4.getKeyCode()) {
                  ClientRef.cb.getModuleManager().perspectiveHandler.method_650();
               }

               if (Keyboard.getEventKey() == 62 && this.entityRenderer != null) {
                  this.entityRenderer.method_142();
               }

               if (this.currentScreen != null) {
                  this.currentScreen.handleKeyboardInput();
               } else {
                  if (Keyboard.getEventKey() == 1) {
                     this.displayInGameMenu();
                  }

                  if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                     boolean var11 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                     this.gameSettings.setOptionValue(GameSettings.Options.RENDER_DISTANCE, var11 ? -1 : 1);
                  }

                  if (Keyboard.getEventKey() == 30 && Keyboard.isKeyDown(61)) {
                  }

                  if (Keyboard.getEventKey() == 35 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.advancedItemTooltips = !this.gameSettings.advancedItemTooltips;
                     this.gameSettings.saveOptions();
                  }

                  if (Keyboard.getEventKey() == 48 && Keyboard.isKeyDown(61)) {
                     RenderManager.debugBoundingBox = !RenderManager.debugBoundingBox;
                  }

                  if (Keyboard.getEventKey() == 25 && Keyboard.isKeyDown(61)) {
                     this.gameSettings.pauseOnLostFocus = !this.gameSettings.pauseOnLostFocus;
                     this.gameSettings.saveOptions();
                  }

                  if (Keyboard.getEventKey() == 59) {
                     this.gameSettings.hideGUI = !this.gameSettings.hideGUI;
                  }

                  if (Keyboard.getEventKey() == 61) {
                     this.gameSettings.showDebugInfo = !this.gameSettings.showDebugInfo;
                     this.gameSettings.showDebugProfilerChart = GuiScreen.isShiftKeyDown();
                  }

                  if (this.gameSettings.keyBinding7.isPressed()) {
                     GameSettings lIllIllIlIIllIllIlIlIIlIl2 = this.gameSettings;
                     lIllIllIlIIllIllIlIlIIlIl2.thirdPersonView++;
                     if (this.gameSettings.thirdPersonView > 2) {
                        this.gameSettings.thirdPersonView = 0;
                     }
                  }

                  if (this.gameSettings.keyBinding8.isPressed()) {
                     this.gameSettings.smoothCamera = !this.gameSettings.smoothCamera;
                  }
               }

               if (this.gameSettings.showDebugInfo && this.gameSettings.showDebugProfilerChart) {
                  if (Keyboard.getEventKey() == 11) {
                     this.updateDebugProfilerName(0);
                  }

                  for (int var7x = 0; var7x < 9; var7x++) {
                     if (Keyboard.getEventKey() == 2 + var7x) {
                        this.updateDebugProfilerName(var7x + 1);
                     }
                  }
               }
            }
         }

         for (int var7xx = 0; var7xx < 9; var7xx++) {
            if (this.gameSettings.keyBindsHotbar[var7xx].isPressed()) {
               this.thePlayer.inventory.currentItem = var7xx;
            }
         }

         boolean var11 = this.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN;

         while (this.gameSettings.keyBindInventory.isPressed()) {
            if (this.playerController.isRidingHorse()) {
               this.thePlayer.sendHorseInteraction();
            } else {
               this.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.OPEN_INVENTORY_ACHIEVEMENT));
               this.displayGuiScreen(new GuiInventory(this.thePlayer));
            }
         }

         while (this.gameSettings.keyBindDrop.isPressed()) {
            this.thePlayer.dropOneItem(GuiScreen.isCtrlKeyDown());
         }

         while (this.gameSettings.keyBindChat.isPressed() && var11) {
            this.displayGuiScreen(new GuiChat());
         }

         if (this.currentScreen == null && this.gameSettings.keyBinding5.isPressed() && var11) {
            this.displayGuiScreen(new GuiChat("/"));
         }

         if (this.thePlayer.isUsingItem()) {
            if (!this.gameSettings.keyBindUseItem.getIsKeyPressed()) {
               this.playerController.onStoppedUsingItem(this.thePlayer);
            }

            while (this.gameSettings.keyBindAttack.isPressed()) {
            }

            while (this.gameSettings.keyBindUseItem.isPressed()) {
            }

            while (this.gameSettings.keyBindPickBlock.isPressed()) {
            }
         } else {
            while (this.gameSettings.keyBindAttack.isPressed()) {
               this.clickMouse();
            }

            while (this.gameSettings.keyBindUseItem.isPressed()) {
               this.rightClickMouse();
            }

            while (this.gameSettings.keyBindPickBlock.isPressed()) {
               this.middleClickMouse();
            }
         }

         if (this.gameSettings.keyBindUseItem.getIsKeyPressed() && this.joinPlayerCounter == 0 && !this.thePlayer.isUsingItem()) {
            this.rightClickMouse();
         }

         this.sendClickBlockToController(this.currentScreen == null && this.gameSettings.keyBindAttack.getIsKeyPressed() && this.refreshTexturePacksScheduled_2);
      }

      if (this.theWorld != null) {
         if (this.thePlayer != null) {
            this.serverPort++;
            if (this.serverPort == 30) {
               this.serverPort = 0;
               this.theWorld.joinEntityInSurroundings(this.thePlayer);
            }
         }

         this.mcProfiler.endStartSection("gameRenderer");
         if (!this.isGamePaused) {
            this.entityRenderer.updateRenderer();
         }

         this.mcProfiler.endStartSection("levelRenderer");
         if (!this.isGamePaused) {
            this.renderGlobal.updateClouds();
         }

         this.mcProfiler.endStartSection("level");
         if (!this.isGamePaused) {
            if (this.theWorld.lastLightningBolt > 0) {
               WorldClient liiiIllIIlIlIllIIIlIllIlI = this.theWorld;
               liiiIllIIlIlIllIIIlIllIlI.lastLightningBolt--;
            }

            this.theWorld.updateEntities();
         }
      }

      if (!this.isGamePaused) {
         this.mcMusicTicker.update();
         this.mcSoundHandler.update();
      }

      if (this.theWorld != null) {
         if (!this.isGamePaused) {
            this.theWorld.setAllowedSpawnTypes(this.theWorld.difficultySetting != EnumDifficulty.PEACEFUL, true);

            try {
               this.theWorld.tick();
            } catch (Throwable var10x) {
               CrashReport var3 = CrashReport.makeCrashReport(var10x, "Exception in world tick");
               if (this.theWorld == null) {
                  CrashReportCategory var5 = var3.makeCategory("Affected level");
                  var5.addCrashSection("Problem", "Level is null!");
               } else {
                  this.theWorld.addWorldInfoToCrashReport(var3);
               }

               throw new ReportedException(var3);
            }
         }

         this.mcProfiler.endStartSection("animateTick");
         if (!this.isGamePaused && this.theWorld != null) {
            this.theWorld
               .doVoidFogParticles(
                  MathHelper.floor_double(this.thePlayer.posX), MathHelper.floor_double(this.thePlayer.posY), MathHelper.floor_double(this.thePlayer.posZ)
               );
         }

         this.mcProfiler.endStartSection("particles");
         if (!this.isGamePaused) {
            this.effectRenderer.updateEffects();
         }
      } else if (this.myNetworkManager != null) {
         this.mcProfiler.endStartSection("pendingConnection");
         this.myNetworkManager.processReceivedPackets();
      }

      this.mcProfiler.endSection();
      this.systemTime = getSystemTime();
      HitFix.afterTick(this);
   }

   public void launchIntegratedServer(String folderName, String worldName, WorldSettings worldSettingsIn) {
      this.loadWorld((WorldClient)null);
      System.gc();
      ISaveHandler var4 = this.saveLoader.getSaveLoader(folderName, false);
      WorldInfo var5 = var4.loadWorldInfo();
      if (var5 == null && worldSettingsIn != null) {
         var5 = new WorldInfo(worldSettingsIn, folderName);
         var4.saveWorldInfo(var5);
      }

      if (worldSettingsIn == null) {
         worldSettingsIn = new WorldSettings(var5);
      }

      try {
         (this.theIntegratedServer = new IntegratedServer(this, folderName, worldName, worldSettingsIn)).startServerThread();
         this.jvm64bit = true;
      } catch (Throwable var10) {
         CrashReport var7 = CrashReport.makeCrashReport(var10, "Starting integrated server");
         CrashReportCategory var8 = var7.makeCategory("Starting integrated server");
         var8.addCrashSection("Level ID", folderName);
         var8.addCrashSection("Level Name", worldName);
         throw new ReportedException(var7);
      }

      this.loadingScreen.displaySavingString(I18n.format("menu.loadingLevel"));

      while (!this.theIntegratedServer.serverIsInRunLoop()) {
         String var6 = this.theIntegratedServer.getUserMessage();
         if (var6 != null) {
            this.loadingScreen.displayLoadingString(I18n.format(var6));
         } else {
            this.loadingScreen.displayLoadingString("");
         }

         try {
            Thread.sleep(200L);
         } catch (InterruptedException var9) {
         }
      }

      this.displayGuiScreen((GuiScreen)null);
      SocketAddress var11 = this.theIntegratedServer.getNetworkSystem().addLocalEndpoint();
      NetworkManager var12 = NetworkManager.provideLocalClient(var11);
      var12.setNetHandler(new NetHandlerLoginClient(var12, this, null));
      var12.scheduleOutboundPacket(new C00Handshake(5, var11.toString(), 0, EnumConnectionState.LOGIN));
      var12.scheduleOutboundPacket(new C00PacketLoginStart(this.getSession().getProfile()));
      this.myNetworkManager = var12;
   }

   public void loadWorld(WorldClient worldClientIn) {
      this.loadWorld(worldClientIn, "");
   }

   public void loadWorld(WorldClient worldClientIn, String loadingMessage) {
      ClientRef.cb.getNetHandler().method_155();
      if (worldClientIn == null) {
         NetHandlerPlayClient var3 = this.getNetHandler();
         if (var3 != null) {
            var3.cleanup();
         }

         if (this.theIntegratedServer != null) {
            this.theIntegratedServer.initiateShutdown();
         }

         this.theIntegratedServer = null;
         this.guiAchievement.clearAchievements();
         this.entityRenderer.getMapItemRenderer().func_148249_a();
      }

      this.renderViewEntity = null;
      this.myNetworkManager = null;
      if (this.loadingScreen != null) {
         this.loadingScreen.resetProgressAndMessage(loadingMessage);
         this.loadingScreen.displayLoadingString("");
      }

      if (worldClientIn == null && this.theWorld != null) {
         if (this.mcResourcePackRepository.getResourcePackInstance() != null) {
            this.scheduleResourcesRefresh();
         }

         this.mcResourcePackRepository.func_148529_f();
         this.setServerData((ServerData)null);
         this.jvm64bit = false;
      }

      this.mcSoundHandler.stopSounds();
      if ((this.theWorld = worldClientIn) != null) {
         ClientRef.cb.getEventBus().callEvent(new LoadWorldEvent(worldClientIn));
         if (this.renderGlobal != null) {
            this.renderGlobal.setWorldAndLoadRenderers(worldClientIn);
         }

         if (this.effectRenderer != null) {
            this.effectRenderer.clearEffects(worldClientIn);
         }

         if (this.thePlayer == null) {
            this.thePlayer = this.playerController.createPlayer(worldClientIn, new StatFileWriter());
            this.playerController.flipPlayer(this.thePlayer);
         }

         this.thePlayer.preparePlayerToSpawn();
         worldClientIn.spawnEntityInWorld(this.thePlayer);
         this.thePlayer.movementInput = new MovementInputFromOptions(this.gameSettings);
         this.playerController.setPlayerCapabilities(this.thePlayer);
         this.renderViewEntity = this.thePlayer;
      } else {
         this.saveLoader.flushCache();
         this.thePlayer = null;
      }

      System.gc();
      this.systemTime = 0L;
   }

   public String debugInfoRenders() {
      return this.renderGlobal.getDebugInfoRenders();
   }

   public String getEntityDebug() {
      return this.renderGlobal.getDebugInfoEntities();
   }

   public String getWorldProviderName() {
      return this.theWorld.getProviderName();
   }

   public String debugInfoEntities() {
      return "P: " + this.effectRenderer.getStatistics() + ". T: " + this.theWorld.getDebugLoadedEntities();
   }

   public void setDimensionAndSpawnPlayer(int dimension) {
      this.theWorld.setSpawnLocation();
      this.theWorld.removeAllEntities();
      int var2 = 0;
      String var3 = null;
      if (this.thePlayer != null) {
         var2 = this.thePlayer.getEntityId();
         this.theWorld.removeEntity(this.thePlayer);
         var3 = this.thePlayer.getClientBrand();
      }

      this.renderViewEntity = null;
      this.thePlayer = this.playerController.createPlayer(this.theWorld, this.thePlayer == null ? new StatFileWriter() : this.thePlayer.getStatFileWriter());
      this.thePlayer.dimension = dimension;
      this.renderViewEntity = this.thePlayer;
      this.thePlayer.preparePlayerToSpawn();
      this.thePlayer.setClientBrand(var3);
      this.theWorld.spawnEntityInWorld(this.thePlayer);
      this.playerController.flipPlayer(this.thePlayer);
      this.thePlayer.movementInput = new MovementInputFromOptions(this.gameSettings);
      this.thePlayer.setEntityId(var2);
      this.playerController.setPlayerCapabilities(this.thePlayer);
      if (this.currentScreen instanceof GuiGameOver) {
         this.displayGuiScreen((GuiScreen)null);
      }
   }

   public final boolean isDemo() {
      return this.demo;
   }

   public NetHandlerPlayClient getNetHandler() {
      return this.thePlayer != null ? this.thePlayer.sendQueue : null;
   }

   public static boolean isGuiEnabled() {
      return theMinecraft == null || !theMinecraft.gameSettings.hideGUI;
   }

   public static boolean isFancyGraphicsEnabled() {
      return theMinecraft != null && theMinecraft.gameSettings.fancyGraphics;
   }

   public static boolean isAmbientOcclusionEnabled() {
      return theMinecraft != null && theMinecraft.gameSettings.ambientOcclusion != 0;
   }

   private void middleClickMouse() {
      if (this.objectMouseOver != null) {
         boolean var1 = this.thePlayer.capabilities.isCreativeMode;
         int var2 = 0;
         boolean var3 = false;
         Item var8;
         if (this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            int var4 = this.objectMouseOver.blockX;
            int var5 = this.objectMouseOver.blockY;
            int var6 = this.objectMouseOver.blockZ;
            Block var7 = this.theWorld.a_(var4, var5, var6);
            if (var7.getMaterial() == Material.air) {
               return;
            }

            var8 = var7.getItem(this.theWorld, var4, var5, var6);
            if (var8 == null) {
               return;
            }

            var3 = var8.getHasSubtypes();
            Block var9 = var8 instanceof ItemBlock && !var7.isFlowerPot() ? Block.getBlockFromItem(var8) : var7;
            var2 = var9.getDamageValue(this.theWorld, var4, var5, var6);
         } else {
            if (this.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || this.objectMouseOver.entityHit == null || !var1) {
               return;
            }

            if (this.objectMouseOver.entityHit instanceof EntityPainting) {
               var8 = Items.painting;
            } else if (this.objectMouseOver.entityHit instanceof EntityLeashKnot) {
               var8 = Items.lead;
            } else if (this.objectMouseOver.entityHit instanceof EntityItemFrame) {
               EntityItemFrame var10 = (EntityItemFrame)this.objectMouseOver.entityHit;
               ItemStack var11 = var10.getDisplayedItem();
               if (var11 == null) {
                  var8 = Items.item_frame;
               } else {
                  var8 = var11.getItem();
                  var2 = var11.getMetadata();
                  var3 = true;
               }
            } else if (this.objectMouseOver.entityHit instanceof EntityMinecart) {
               EntityMinecart var12 = (EntityMinecart)this.objectMouseOver.entityHit;
               if (var12.getMinecartType() == 2) {
                  var8 = Items.item20;
               } else if (var12.getMinecartType() == 1) {
                  var8 = Items.item19;
               } else if (var12.getMinecartType() == 3) {
                  var8 = Items.item27;
               } else if (var12.getMinecartType() == 5) {
                  var8 = Items.item28;
               } else if (var12.getMinecartType() == 6) {
                  var8 = Items.command_block_minecart;
               } else {
                  var8 = Items.minecart;
               }
            } else if (this.objectMouseOver.entityHit instanceof EntityBoat) {
               var8 = Items.boat;
            } else {
               var8 = Items.spawn_egg;
               var2 = EntityList.getEntityID(this.objectMouseOver.entityHit);
               var3 = true;
               if (var2 <= 0 || !EntityList.entityEggs.containsKey(var2)) {
                  return;
               }
            }
         }

         this.thePlayer.inventory.setCurrentItem(var8, var2, var3, var1);
         if (var1) {
            int var4x = this.thePlayer.inventoryContainer.inventorySlots.size() - 9 + this.thePlayer.inventory.currentItem;
            this.playerController.sendSlotPacket(this.thePlayer.inventory.getStackInSlot(this.thePlayer.inventory.currentItem), var4x);
         }
      }
   }

   public CrashReport addGraphicsAndWorldToCrashReport(CrashReport theCrash) {
      theCrash.getCategory().addCrashSectionCallable("Launched Version", new Callable() {
         public String call() {
            return Minecraft.lIIIIlIIllIIlIIlIIIlIIllI(Minecraft.this);
         }
      });
      theCrash.getCategory().addCrashSectionCallable("LWJGL", new Callable() {
         public String call() {
            return Sys.getVersion();
         }
      });
      theCrash.getCategory().addCrashSectionCallable("OpenGL", new Callable() {
         public String call() {
            return GL11.glGetString(7937) + " GL version " + GL11.glGetString(7938) + ", " + GL11.glGetString(7936);
         }
      });
      theCrash.getCategory().addCrashSectionCallable("GL Caps", new Callable() {
         public String call() {
            return OpenGlHelper.func_153172_c();
         }
      });
      theCrash.getCategory()
         .addCrashSectionCallable(
            "Is Modded",
            new Callable() {
               public String call() {
                  String var1 = ClientBrandRetriever.getClientModName();
                  return !var1.equals("vanilla")
                     ? "Definitely; Client brand changed to '" + var1 + "'"
                     : (
                        Minecraft.class.getSigners() == null
                           ? "Very likely; Jar signature invalidated"
                           : "Probably not. Jar signature remains and client brand is untouched."
                     );
               }
            }
         );
      theCrash.getCategory().addCrashSectionCallable("Type", new Callable() {
         public String call() {
            return "Client (map_client.txt)";
         }
      });
      theCrash.getCategory().addCrashSectionCallable("Resource Packs", new Callable() {
         public String call() {
            return Minecraft.this.gameSettings.resourcePacks.toString();
         }
      });
      theCrash.getCategory().addCrashSectionCallable("Current Language", new Callable() {
         public String call() {
            return Minecraft.lIIIIIIIIIlIllIIllIlIIlIl(Minecraft.this).getCurrentLanguage().toString();
         }
      });
      theCrash.getCategory().addCrashSectionCallable("Profiler Position", new Callable() {
         public String call() {
            return Minecraft.this.mcProfiler.profilingEnabled ? Minecraft.this.mcProfiler.getNameOfLastSection() : "N/A (disabled)";
         }
      });
      theCrash.getCategory().addCrashSectionCallable("Vec3 Pool Size", new Callable() {
         public String call() {
            byte var1 = 0;
            int var2 = 56 * var1;
            int var3 = var2 / 1024 / 1024;
            byte var4 = 0;
            int var5 = 56 * var4;
            int var6 = var5 / 1024 / 1024;
            return var1 + " (" + var2 + " bytes; " + var3 + " MB) allocated, " + var4 + " (" + var5 + " bytes; " + var6 + " MB) used";
         }
      });
      theCrash.getCategory().addCrashSectionCallable("Anisotropic Filtering", new Callable() {
         public String func_152388_a() {
            return Minecraft.this.gameSettings.anisotropicFiltering == 1 ? "Off (1)" : "On (" + Minecraft.this.gameSettings.anisotropicFiltering + ")";
         }

         @Override
         public Object call() {
            return this.func_152388_a();
         }
      });
      if (this.theWorld != null) {
         this.theWorld.addWorldInfoToCrashReport(theCrash);
      }

      return theCrash;
   }

   public static Minecraft getMinecraft() {
      return theMinecraft;
   }

   // SRG compatibility shim for Angelica/merged-release classes compiled against SRG names.
   public static Minecraft func_71410_x() {
      return theMinecraft;
   }

   public void scheduleResourcesRefresh() {
      this.refreshTexturePacksScheduled = true;
   }

   @Override
   public void addServerStatsToSnooper(PlayerUsageSnooper playerSnooper) {
      playerSnooper.addClientStat("fps", debugFPS);
      playerSnooper.addClientStat("vsync_enabled", this.gameSettings.enableVsync);
      playerSnooper.addClientStat("display_frequency", Display.getDisplayMode().getFrequency());
      playerSnooper.addClientStat("display_type", this.fullscreen ? "fullscreen" : "windowed");
      playerSnooper.addClientStat("run_time", (MinecraftServer.getCurrentTimeMillis() - playerSnooper.getMinecraftStartTimeMillis()) / 60L * 1000L);
      playerSnooper.addClientStat("resource_packs", this.mcResourcePackRepository.getRepositoryEntries().size());
      int var2 = 0;

      for (ResourcePackRepository.Entry var4 : (Iterable<ResourcePackRepository.Entry>)(Iterable)this.mcResourcePackRepository.getRepositoryEntries()) {
         playerSnooper.addClientStat("resource_pack[" + var2++ + "]", var4.getResourcePackName());
      }

      if (this.theIntegratedServer != null && this.theIntegratedServer.getPlayerUsageSnooper() != null) {
         playerSnooper.addClientStat("snooper_partner", this.theIntegratedServer.getPlayerUsageSnooper().getUniqueID());
      }
   }

   @Override
   public void addServerTypeToSnooper(PlayerUsageSnooper playerSnooper) {
      playerSnooper.addStatToSnooper("opengl_version", GL11.glGetString(7938));
      playerSnooper.addStatToSnooper("opengl_vendor", GL11.glGetString(7936));
      playerSnooper.addStatToSnooper("client_brand", ClientBrandRetriever.getClientModName());
      playerSnooper.addStatToSnooper("launched_version", this.launchedVersion);
      ContextCapabilities var2 = GLContext.getCapabilities();
      playerSnooper.addStatToSnooper("gl_caps[ARB_arrays_of_arrays]", var2.GL_ARB_arrays_of_arrays);
      playerSnooper.addStatToSnooper("gl_caps[ARB_base_instance]", var2.GL_ARB_base_instance);
      playerSnooper.addStatToSnooper("gl_caps[ARB_blend_func_extended]", var2.GL_ARB_blend_func_extended);
      playerSnooper.addStatToSnooper("gl_caps[ARB_clear_buffer_object]", var2.GL_ARB_clear_buffer_object);
      playerSnooper.addStatToSnooper("gl_caps[ARB_color_buffer_float]", var2.GL_ARB_color_buffer_float);
      playerSnooper.addStatToSnooper("gl_caps[ARB_compatibility]", var2.GL_ARB_compatibility);
      playerSnooper.addStatToSnooper("gl_caps[ARB_compressed_texture_pixel_storage]", var2.GL_ARB_compressed_texture_pixel_storage);
      playerSnooper.addStatToSnooper("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
      playerSnooper.addStatToSnooper("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
      playerSnooper.addStatToSnooper("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
      playerSnooper.addStatToSnooper("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
      playerSnooper.addStatToSnooper("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
      playerSnooper.addStatToSnooper("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
      playerSnooper.addStatToSnooper("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
      playerSnooper.addStatToSnooper("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
      playerSnooper.addStatToSnooper("gl_caps[ARB_depth_clamp]", var2.GL_ARB_depth_clamp);
      playerSnooper.addStatToSnooper("gl_caps[ARB_depth_texture]", var2.GL_ARB_depth_texture);
      playerSnooper.addStatToSnooper("gl_caps[ARB_draw_buffers]", var2.GL_ARB_draw_buffers);
      playerSnooper.addStatToSnooper("gl_caps[ARB_draw_buffers_blend]", var2.GL_ARB_draw_buffers_blend);
      playerSnooper.addStatToSnooper("gl_caps[ARB_draw_elements_base_vertex]", var2.GL_ARB_draw_elements_base_vertex);
      playerSnooper.addStatToSnooper("gl_caps[ARB_draw_indirect]", var2.GL_ARB_draw_indirect);
      playerSnooper.addStatToSnooper("gl_caps[ARB_draw_instanced]", var2.GL_ARB_draw_instanced);
      playerSnooper.addStatToSnooper("gl_caps[ARB_explicit_attrib_location]", var2.GL_ARB_explicit_attrib_location);
      playerSnooper.addStatToSnooper("gl_caps[ARB_explicit_uniform_location]", var2.GL_ARB_explicit_uniform_location);
      playerSnooper.addStatToSnooper("gl_caps[ARB_fragment_layer_viewport]", var2.GL_ARB_fragment_layer_viewport);
      playerSnooper.addStatToSnooper("gl_caps[ARB_fragment_program]", var2.GL_ARB_fragment_program);
      playerSnooper.addStatToSnooper("gl_caps[ARB_fragment_shader]", var2.GL_ARB_fragment_shader);
      playerSnooper.addStatToSnooper("gl_caps[ARB_fragment_program_shadow]", var2.GL_ARB_fragment_program_shadow);
      playerSnooper.addStatToSnooper("gl_caps[ARB_framebuffer_object]", var2.GL_ARB_framebuffer_object);
      playerSnooper.addStatToSnooper("gl_caps[ARB_framebuffer_sRGB]", var2.GL_ARB_framebuffer_sRGB);
      playerSnooper.addStatToSnooper("gl_caps[ARB_geometry_shader4]", var2.GL_ARB_geometry_shader4);
      playerSnooper.addStatToSnooper("gl_caps[ARB_gpu_shader5]", var2.GL_ARB_gpu_shader5);
      playerSnooper.addStatToSnooper("gl_caps[ARB_half_float_pixel]", var2.GL_ARB_half_float_pixel);
      playerSnooper.addStatToSnooper("gl_caps[ARB_half_float_vertex]", var2.GL_ARB_half_float_vertex);
      playerSnooper.addStatToSnooper("gl_caps[ARB_instanced_arrays]", var2.GL_ARB_instanced_arrays);
      playerSnooper.addStatToSnooper("gl_caps[ARB_map_buffer_alignment]", var2.GL_ARB_map_buffer_alignment);
      playerSnooper.addStatToSnooper("gl_caps[ARB_map_buffer_range]", var2.GL_ARB_map_buffer_range);
      playerSnooper.addStatToSnooper("gl_caps[ARB_multisample]", var2.GL_ARB_multisample);
      playerSnooper.addStatToSnooper("gl_caps[ARB_multitexture]", var2.GL_ARB_multitexture);
      playerSnooper.addStatToSnooper("gl_caps[ARB_occlusion_query2]", var2.GL_ARB_occlusion_query2);
      playerSnooper.addStatToSnooper("gl_caps[ARB_pixel_buffer_object]", var2.GL_ARB_pixel_buffer_object);
      playerSnooper.addStatToSnooper("gl_caps[ARB_seamless_cube_map]", var2.GL_ARB_seamless_cube_map);
      playerSnooper.addStatToSnooper("gl_caps[ARB_shader_objects]", var2.GL_ARB_shader_objects);
      playerSnooper.addStatToSnooper("gl_caps[ARB_shader_stencil_export]", var2.GL_ARB_shader_stencil_export);
      playerSnooper.addStatToSnooper("gl_caps[ARB_shader_texture_lod]", var2.GL_ARB_shader_texture_lod);
      playerSnooper.addStatToSnooper("gl_caps[ARB_shadow]", var2.GL_ARB_shadow);
      playerSnooper.addStatToSnooper("gl_caps[ARB_shadow_ambient]", var2.GL_ARB_shadow_ambient);
      playerSnooper.addStatToSnooper("gl_caps[ARB_stencil_texturing]", var2.GL_ARB_stencil_texturing);
      playerSnooper.addStatToSnooper("gl_caps[ARB_sync]", var2.GL_ARB_sync);
      playerSnooper.addStatToSnooper("gl_caps[ARB_tessellation_shader]", var2.GL_ARB_tessellation_shader);
      playerSnooper.addStatToSnooper("gl_caps[ARB_texture_border_clamp]", var2.GL_ARB_texture_border_clamp);
      playerSnooper.addStatToSnooper("gl_caps[ARB_texture_buffer_object]", var2.GL_ARB_texture_buffer_object);
      playerSnooper.addStatToSnooper("gl_caps[ARB_texture_cube_map]", var2.GL_ARB_texture_cube_map);
      playerSnooper.addStatToSnooper("gl_caps[ARB_texture_cube_map_array]", var2.GL_ARB_texture_cube_map_array);
      playerSnooper.addStatToSnooper("gl_caps[ARB_texture_non_power_of_two]", var2.GL_ARB_texture_non_power_of_two);
      playerSnooper.addStatToSnooper("gl_caps[ARB_uniform_buffer_object]", var2.GL_ARB_uniform_buffer_object);
      playerSnooper.addStatToSnooper("gl_caps[ARB_vertex_blend]", var2.GL_ARB_vertex_blend);
      playerSnooper.addStatToSnooper("gl_caps[ARB_vertex_buffer_object]", var2.GL_ARB_vertex_buffer_object);
      playerSnooper.addStatToSnooper("gl_caps[ARB_vertex_program]", var2.GL_ARB_vertex_program);
      playerSnooper.addStatToSnooper("gl_caps[ARB_vertex_shader]", var2.GL_ARB_vertex_shader);
      playerSnooper.addStatToSnooper("gl_caps[EXT_bindable_uniform]", var2.GL_EXT_bindable_uniform);
      playerSnooper.addStatToSnooper("gl_caps[EXT_blend_equation_separate]", var2.GL_EXT_blend_equation_separate);
      playerSnooper.addStatToSnooper("gl_caps[EXT_blend_func_separate]", var2.GL_EXT_blend_func_separate);
      playerSnooper.addStatToSnooper("gl_caps[EXT_blend_minmax]", var2.GL_EXT_blend_minmax);
      playerSnooper.addStatToSnooper("gl_caps[EXT_blend_subtract]", var2.GL_EXT_blend_subtract);
      playerSnooper.addStatToSnooper("gl_caps[EXT_draw_instanced]", var2.GL_EXT_draw_instanced);
      playerSnooper.addStatToSnooper("gl_caps[EXT_framebuffer_multisample]", var2.GL_EXT_framebuffer_multisample);
      playerSnooper.addStatToSnooper("gl_caps[EXT_framebuffer_object]", var2.GL_EXT_framebuffer_object);
      playerSnooper.addStatToSnooper("gl_caps[EXT_framebuffer_sRGB]", var2.GL_EXT_framebuffer_sRGB);
      playerSnooper.addStatToSnooper("gl_caps[EXT_geometry_shader4]", var2.GL_EXT_geometry_shader4);
      playerSnooper.addStatToSnooper("gl_caps[EXT_gpu_program_parameters]", var2.GL_EXT_gpu_program_parameters);
      playerSnooper.addStatToSnooper("gl_caps[EXT_gpu_shader4]", var2.GL_EXT_gpu_shader4);
      playerSnooper.addStatToSnooper("gl_caps[EXT_multi_draw_arrays]", var2.GL_EXT_multi_draw_arrays);
      playerSnooper.addStatToSnooper("gl_caps[EXT_packed_depth_stencil]", var2.GL_EXT_packed_depth_stencil);
      playerSnooper.addStatToSnooper("gl_caps[EXT_paletted_texture]", var2.GL_EXT_paletted_texture);
      playerSnooper.addStatToSnooper("gl_caps[EXT_rescale_normal]", var2.GL_EXT_rescale_normal);
      playerSnooper.addStatToSnooper("gl_caps[EXT_separate_shader_objects]", var2.GL_EXT_separate_shader_objects);
      playerSnooper.addStatToSnooper("gl_caps[EXT_shader_image_load_store]", var2.GL_EXT_shader_image_load_store);
      playerSnooper.addStatToSnooper("gl_caps[EXT_shadow_funcs]", var2.GL_EXT_shadow_funcs);
      playerSnooper.addStatToSnooper("gl_caps[EXT_shared_texture_palette]", var2.GL_EXT_shared_texture_palette);
      playerSnooper.addStatToSnooper("gl_caps[EXT_stencil_clear_tag]", var2.GL_EXT_stencil_clear_tag);
      playerSnooper.addStatToSnooper("gl_caps[EXT_stencil_two_side]", var2.GL_EXT_stencil_two_side);
      playerSnooper.addStatToSnooper("gl_caps[EXT_stencil_wrap]", var2.GL_EXT_stencil_wrap);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_3d]", var2.GL_EXT_texture_3d);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_array]", var2.GL_EXT_texture_array);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_buffer_object]", var2.GL_EXT_texture_buffer_object);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_filter_anisotropic]", var2.GL_EXT_texture_filter_anisotropic);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_integer]", var2.GL_EXT_texture_integer);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_lod_bias]", var2.GL_EXT_texture_lod_bias);
      playerSnooper.addStatToSnooper("gl_caps[EXT_texture_sRGB]", var2.GL_EXT_texture_sRGB);
      playerSnooper.addStatToSnooper("gl_caps[EXT_vertex_shader]", var2.GL_EXT_vertex_shader);
      playerSnooper.addStatToSnooper("gl_caps[EXT_vertex_weighting]", var2.GL_EXT_vertex_weighting);
      playerSnooper.addStatToSnooper("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
      GL11.glGetError();
      playerSnooper.addStatToSnooper("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
      GL11.glGetError();
      playerSnooper.addStatToSnooper("gl_caps[gl_max_vertex_attribs]", GL11.glGetInteger(34921));
      GL11.glGetError();
      playerSnooper.addStatToSnooper("gl_caps[gl_max_vertex_texture_image_units]", GL11.glGetInteger(35660));
      GL11.glGetError();
      playerSnooper.addStatToSnooper("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(34930));
      GL11.glGetError();
      playerSnooper.addStatToSnooper("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(35071));
      GL11.glGetError();
      playerSnooper.addStatToSnooper("gl_max_texture_size", getGLMaximumTextureSize());
   }

   public static int getGLMaximumTextureSize() {
      for (int var0 = 16384; var0 > 0; var0 >>= 1) {
         GL11.glTexImage2D(32868, 0, 6408, var0, var0, 0, 6408, 5121, (ByteBuffer)null);
         int var2 = GL11.glGetTexLevelParameteri(32868, 0, 4096);
         if (var2 != 0) {
            return var0;
         }
      }

      return -1;
   }

   @Override
   public boolean isSnooperEnabled() {
      return false;
   }

   public void setServerData(ServerData serverDataIn) {
      this.currentServerData_2 = this.currentServerData;
      this.currentServerData = serverDataIn;
   }

   public ServerData getCurrentServerData() {
      return this.currentServerData;
   }

   public boolean isJava64bit() {
      return this.jvm64bit;
   }

   public boolean isSingleplayer() {
      return this.jvm64bit && this.theIntegratedServer != null;
   }

   public IntegratedServer getIntegratedServer() {
      return this.theIntegratedServer;
   }

   public static void stopIntegratedServer() {
      if (theMinecraft != null) {
         IntegratedServer var0 = theMinecraft.getIntegratedServer();
         if (var0 != null) {
            var0.stopServer();
         }
      }
   }

   public PlayerUsageSnooper getPlayerUsageSnooper() {
      return this.usageSnooper;
   }

   public static long getSystemTime() {
      return Sys.getTime() * 1000L / Sys.getTimerResolution();
   }

   public boolean isFullScreen() {
      return this.fullscreen;
   }

   public Session getSession() {
      return this.session;
   }

   public Multimap getTwitchDetails() {
      return this.twitchDetails;
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public TextureManager getTextureManager() {
      return this.renderEngine;
   }

   public IResourceManager getResourceManager() {
      return this.mcResourceManager;
   }

   public ResourcePackRepository getResourcePackRepository() {
      return this.mcResourcePackRepository;
   }

   public LanguageManager getLanguageManager() {
      return this.mcLanguageManager;
   }

   public TextureMap getTextureMapBlocks() {
      return this.textureMapBlocks;
   }

   public boolean isIntegratedServerRunning() {
      return this.integratedServerRunning;
   }

   public boolean isGamePaused() {
      return this.isGamePaused;
   }

   public SoundHandler getSoundHandler() {
      return this.mcSoundHandler;
   }

   public MusicTicker.MusicType getAmbientMusicType() {
      return this.currentScreen instanceof GuiWinGame
         ? MusicTicker.MusicType.CREDITS
         : (
            this.thePlayer != null
               ? (
                  this.thePlayer.worldObj.provider instanceof WorldProviderHell
                     ? MusicTicker.MusicType.NETHER
                     : (
                        this.thePlayer.worldObj.provider instanceof WorldProviderEnd
                           ? (BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? MusicTicker.MusicType.END_BOSS : MusicTicker.MusicType.END)
                           : (
                              this.thePlayer.capabilities.isCreativeMode && this.thePlayer.capabilities.allowFlying
                                 ? MusicTicker.MusicType.CREATIVE
                                 : MusicTicker.MusicType.GAME
                           )
                     )
               )
               : MusicTicker.MusicType.MENU
         );
   }

   public ListenableFuture addScheduledTask(Callable callableToSchedule) {
      Validate.notNull(callableToSchedule);
      if (!this.isCallingFromMinecraftThread()) {
         ListenableFutureTask var2 = ListenableFutureTask.create(callableToSchedule);
         Queue var4 = this.scheduledTasks;
         Queue var5 = this.scheduledTasks;
         synchronized (this.scheduledTasks) {
            this.scheduledTasks.add(var2);
            return var2;
         }
      } else {
         try {
            return Futures.immediateFuture(callableToSchedule.call());
         } catch (Exception var8) {
            return Futures.immediateFailedCheckedFuture(var8);
         }
      }
   }

   public ListenableFuture addScheduledTask(Runnable runnableToSchedule) {
      Validate.notNull(runnableToSchedule);
      return this.addScheduledTask(Executors.callable(runnableToSchedule));
   }

   public boolean isCallingFromMinecraftThread() {
      return Thread.currentThread() == this.mcThread;
   }

   public MinecraftSessionService getSessionService() {
      return this.sessionService;
   }

   public SkinManager getSkinManager() {
      return this.skinManager;
   }

   public void setSession(Session session) {
      this.session = session;
   }

   public static native void method_424(String var0, String var1, String var2, AtomicBoolean var3);

   public DefaultResourcePack getMcDefaultResourcePack() {
      return this.mcDefaultResourcePack;
   }

   public LoadingScreen getCbLoadingScreen() {
      return this.cbLoadingScreen;
   }

   static {
      try { com.cheatbreaker.client.custom.opt.OptRegistry.init(); } catch (Throwable ignored) {}
      OptimizationSettings.startup();
   }

   public static LanguageManager lIIIIIIIIIlIllIIllIlIIlIl(Minecraft var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.client.Minecraft.lIIIIIIIIIlIllIIllIlIIlIl(Lnet/minecraft/client/Minecraft;)Lnet/minecraft/client/resources/LanguageManager;"
      );
   }

   public static String lIIIIlIIllIIlIIlIIIlIIllI(Minecraft var0) {
      throw new NoSuchMethodError(
         "not present in the original jar: net.minecraft.client.Minecraft.lIIIIlIIllIIlIIlIIIlIIllI(Lnet/minecraft/client/Minecraft;)Ljava/lang/String;"
      );
   }

   public static final class SwitchMovingObjectType {
      public static final int[] $SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType = new int[MovingObjectPosition.MovingObjectType.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType[MovingObjectPosition.MovingObjectType.ENTITY.ordinal()] = 1;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$util$MovingObjectPosition$MovingObjectType[MovingObjectPosition.MovingObjectType.BLOCK.ordinal()] = 2;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
