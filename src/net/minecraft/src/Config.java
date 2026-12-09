package net.minecraft.src;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.init.Blocks;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;

public class Config {
   public static final String OF_NAME = "OptiFine";
   public static final String MC_VERSION = "1.7.10";
   public static final String OF_EDITION = "HD_U";
   public static final String OF_RELEASE = "D6";
   public static final String VERSION = "OptiFine_1.7.10_HD_U_D6";
   private static String newRelease = null;
   private static boolean notify64BitJava = false;
   public static String openGlVersion = null;
   public static String openGlRenderer = null;
   public static String openGlVendor = null;
   private static GameSettings gameSettings = null;
   private static Minecraft minecraft = null;
   private static boolean initialized = false;
   private static Thread minecraftThread = null;
   private static DisplayMode desktopDisplayMode = null;
   private static int antialiasingLevel = 0;
   private static int availableProcessors = 0;
   public static boolean zoomMode = false;
   private static int texturePackClouds = 0;
   public static boolean waterOpacityChanged = false;
   private static boolean field_733 = false;
   private static boolean field_734 = false;
   private static PrintStream systemOut = new PrintStream(new FileOutputStream(FileDescriptor.out));
   public static final Boolean DEF_FOG_FANCY = true;
   public static final Float DEF_FOG_START = 0.2F;
   public static final Boolean DEF_OCCLUSION_ENABLED = false;
   public static final Boolean DEF_OPTIMIZE_RENDER_DISTANCE = false;
   public static final Integer DEF_MIPMAP_TYPE = 0;
   public static final Integer DEF_MIPMAP_LEVEL = 9984;
   public static final Float DEF_ALPHA_FUNC_LEVEL = 0.1F;
   public static final Boolean DEF_LOAD_CHUNKS_FAR = false;
   public static final Integer DEF_UPDATES_PER_FRAME = 0;
   public static final Integer DEF_PRELOADED_CHUNKS = 25;
   public static final Integer DEF_CHUNKS_LIMIT = 3;
   public static final Boolean DEF_DYNAMIC_UPDATES = false;
   private static DefaultResourcePack defaultResourcePack = null;

   public static String getVersion() {
      return "OptiFine_1.7.10_HD_U_D6";
   }

   public static String getVersionDebug() {
      StringBuffer var0 = new StringBuffer(32);
      if (method_379()) {
         var0.append("DL: ");
         var0.append(String.valueOf(DynamicLights.getCount()));
         var0.append(", ");
      }

      var0.append("OptiFine_1.7.10_HD_U_D6");
      return var0.toString();
   }

   public static void initGameSettings(GameSettings settings) {
      if (gameSettings == null) {
         gameSettings = settings;
         minecraft = Minecraft.getMinecraft();
         desktopDisplayMode = Display.getDesktopDisplayMode();
         updateAvailableProcessors();
      }
   }

   public static void initDisplay() {
      checkInitialized();
      antialiasingLevel = gameSettings.field_199;
      checkDisplaySettings();
      checkDisplayMode();
      minecraftThread = Thread.currentThread();
      updateThreadPriorities();
   }

   public static void checkInitialized() {
      if (!initialized && Display.isCreated()) {
         initialized = true;
         checkOpenGlCaps();
      }
   }

   private static void checkOpenGlCaps() {
      log("");
      log(getVersion());
      log("Build: " + getBuild());
      log("OS: " + System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version"));
      log("Java: " + System.getProperty("java.version") + ", " + System.getProperty("java.vendor"));
      log("VM: " + System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor"));
      log("LWJGL: " + Sys.getVersion());
      openGlVersion = GL11.glGetString(7938);
      openGlRenderer = GL11.glGetString(7937);
      openGlVendor = GL11.glGetString(7936);
      log("OpenGL: " + openGlRenderer + ", version " + openGlVersion + ", " + openGlVendor);
      log("OpenGL Version: " + getOpenGlVersionString());
      if (!GLContext.getCapabilities().OpenGL12) {
         log("OpenGL Mipmap levels: Not available (GL12.GL_TEXTURE_MAX_LEVEL)");
      }

      if (!GLContext.getCapabilities().GL_NV_fog_distance) {
         log("OpenGL Fancy fog: Not available (GL_NV_fog_distance)");
      }

      if (!GLContext.getCapabilities().GL_ARB_occlusion_query) {
         log("OpenGL Occlussion culling: Not available (GL_ARB_occlusion_query)");
      }

      int var0 = Minecraft.getGLMaximumTextureSize();
      dbg("Maximum texture size: " + var0 + "x" + var0);
   }

   private static String getBuild() {
      try {
         InputStream var0 = Config.class.getResourceAsStream("/buildof.txt");
         return var0 == null ? null : readLines(var0)[0];
      } catch (Exception var21) {
         warn("" + var21.getClass().getName() + ": " + var21.getMessage());
         return null;
      }
   }

   public static boolean isFancyFogAvailable() {
      return GLContext.getCapabilities().GL_NV_fog_distance;
   }

   public static boolean isOcclusionAvailable() {
      return GLContext.getCapabilities().GL_ARB_occlusion_query;
   }

   public static String getOpenGlVersionString() {
      int var0 = getOpenGlVersion();
      return "" + var0 / 10 + "." + var0 % 10;
   }

   private static int getOpenGlVersion() {
      return !GLContext.getCapabilities().OpenGL11
         ? 10
         : (
            !GLContext.getCapabilities().OpenGL12
               ? 11
               : (
                  !GLContext.getCapabilities().OpenGL13
                     ? 12
                     : (
                        !GLContext.getCapabilities().OpenGL14
                           ? 13
                           : (
                              !GLContext.getCapabilities().OpenGL15
                                 ? 14
                                 : (
                                    !GLContext.getCapabilities().OpenGL20
                                       ? 15
                                       : (
                                          !GLContext.getCapabilities().OpenGL21
                                             ? 20
                                             : (
                                                !GLContext.getCapabilities().OpenGL30
                                                   ? 21
                                                   : (
                                                      !GLContext.getCapabilities().OpenGL31
                                                         ? 30
                                                         : (
                                                            !GLContext.getCapabilities().OpenGL32
                                                               ? 31
                                                               : (
                                                                  !GLContext.getCapabilities().OpenGL33
                                                                     ? 32
                                                                     : (!GLContext.getCapabilities().OpenGL40 ? 33 : 40)
                                                               )
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public static void updateThreadPriorities() {
      try {
         ThreadGroup var0 = Thread.currentThread().getThreadGroup();
         if (var0 == null) {
            return;
         }

         int var1 = (var0.activeCount() + 10) * 2;
         Thread[] var2 = new Thread[var1];
         var0.enumerate(var2, false);
         byte var3 = 5;
         byte var4 = 5;
         if (method_370()) {
            var4 = 3;
         }

         minecraftThread.setPriority(var3);

         for (int var5 = 0; var5 < var2.length; var5++) {
            Thread var6 = var2[var5];
            if (var6 != null && equals(var6.getName(), "Server thread") && var6.getPriority() != var4) {
               var6.setPriority(var4);
               dbg("Set server thread priority: " + var4 + ", " + var6);
            }
         }
      } catch (Throwable var71) {
         dbg(var71.getClass().getName() + ": " + var71.getMessage());
      }
   }

   public static boolean isMinecraftThread() {
      return Thread.currentThread() == minecraftThread;
   }

   private static void startVersionCheckThread() {
      VersionCheckThread var0 = new VersionCheckThread();
      var0.start();
   }

   public static boolean isMipmaps() {
      return gameSettings.mipmapLevels > 0;
   }

   public static int getMipmapLevels() {
      return gameSettings.mipmapLevels;
   }

   public static int getMipmapType() {
      if (gameSettings == null) {
         return DEF_MIPMAP_LEVEL;
      } else {
         switch (gameSettings.ofMipmapType) {
            case 0:
               return 9984;
            case 1:
               return 9986;
            case 2:
               if (method_416()) {
                  return 9985;
               }

               return 9986;
            case 3:
               if (method_416()) {
                  return 9987;
               }

               return 9986;
            default:
               return 9984;
         }
      }
   }

   public static boolean isUseAlphaFunc() {
      float var0 = getAlphaFuncLevel();
      return var0 > DEF_ALPHA_FUNC_LEVEL + 1.0E-5F;
   }

   public static float getAlphaFuncLevel() {
      return DEF_ALPHA_FUNC_LEVEL;
   }

   public static boolean isFogFancy() {
      return !isFancyFogAvailable() ? false : gameSettings.ofFogType == 2;
   }

   public static boolean isFogFast() {
      return gameSettings.ofFogType == 1;
   }

   public static boolean isFogOff() {
      return gameSettings.ofFogType == 3;
   }

   public static float getFogStart() {
      return gameSettings.mouseSensitivity_2;
   }

   public static boolean isOcclusionEnabled() {
      return gameSettings.advancedOpengl;
   }

   public static boolean isOcclusionFancy() {
      return !isOcclusionEnabled() ? false : gameSettings.ofOcclusionFancy;
   }

   public static boolean isViewBobbing_2() {
      return gameSettings.viewBobbing_2;
   }

   public static int getPreloadedChunks() {
      return gameSettings.ofPreloadedChunks;
   }

   public static void dbg(String s) {
      systemOut.print("[OptiFine] ");
      systemOut.println(s);
   }

   public static void warn(String s) {
      systemOut.print("[OptiFine] [WARN] ");
      systemOut.println(s);
   }

   public static void error(String s) {
      systemOut.print("[OptiFine] [ERROR] ");
      systemOut.println(s);
   }

   public static void log(String s) {
      dbg(s);
   }

   public static int getUpdatesPerFrame() {
      return gameSettings.ofChunkUpdates;
   }

   public static boolean method_409() {
      return gameSettings.field_212;
   }

   public static boolean isRainFancy() {
      return gameSettings.ofRain == 0 ? gameSettings.fancyGraphics : gameSettings.ofRain == 2;
   }

   public static boolean method_408() {
      return gameSettings.field_202 == 0 ? gameSettings.fancyGraphics : gameSettings.field_202 == 2;
   }

   public static boolean isRainOff() {
      return gameSettings.ofRain == 3;
   }

   public static boolean isCloudsFancy() {
      return gameSettings.ofClouds != 0 ? gameSettings.ofClouds == 2 : (texturePackClouds != 0 ? texturePackClouds == 2 : gameSettings.fancyGraphics);
   }

   public static boolean isCloudsOff() {
      return gameSettings.ofClouds != 0 ? gameSettings.ofClouds == 3 : (texturePackClouds != 0 ? texturePackClouds == 3 : false);
   }

   public static void updateTexturePackClouds() {
      texturePackClouds = 0;
      IResourceManager var0 = getResourceManager();
      if (var0 != null) {
         try {
            InputStream var1 = var0.getResource(new ResourceLocation("mcpatcher/color.properties")).getInputStream();
            if (var1 == null) {
               return;
            }

            Properties var2 = new Properties();
            var2.load(var1);
            var1.close();
            String var3 = var2.getProperty("clouds");
            if (var3 == null) {
               return;
            }

            dbg("Texture pack clouds: " + var3);
            var3 = var3.toLowerCase();
            if (var3.equals("fast")) {
               texturePackClouds = 1;
            }

            if (var3.equals("fancy")) {
               texturePackClouds = 2;
            }

            if (var3.equals("off")) {
               texturePackClouds = 3;
            }
         } catch (Exception var4) {
         }
      }
   }

   public static boolean method_406() {
      return gameSettings.field_200 == 0 ? gameSettings.fancyGraphics : gameSettings.field_200 == 2;
   }

   public static boolean method_397() {
      return gameSettings.field_201 == 0 ? gameSettings.fancyGraphics : gameSettings.field_201 == 2;
   }

   public static boolean isDroppedItemsFancy() {
      return gameSettings.ofDroppedItems == 0 ? gameSettings.fancyGraphics : gameSettings.ofDroppedItems == 2;
   }

   public static int limit(int val, int min, int max) {
      return val < min ? min : (val > max ? max : val);
   }

   public static float limit(float val, float min, float max) {
      return val < min ? min : (val > max ? max : val);
   }

   public static double limit(double val, double min, double max) {
      return val < min ? min : (val > max ? max : val);
   }

   public static float limitTo1(float val) {
      return val < 0.0F ? 0.0F : (val > 1.0F ? 1.0F : val);
   }

   public static boolean method_393() {
      return gameSettings.field_228 != 2;
   }

   public static boolean method_389() {
      return gameSettings.field_228 == 1;
   }

   public static boolean method_372() {
      return gameSettings.field_231;
   }

   public static boolean method_415() {
      return gameSettings.field_229 != 2;
   }

   public static boolean method_400() {
      return gameSettings.field_229 == 1;
   }

   public static boolean method_402() {
      return gameSettings.field_230;
   }

   public static boolean method_365() {
      return gameSettings.field_232;
   }

   public static boolean method_391() {
      return gameSettings.field_233;
   }

   public static boolean method_381() {
      return gameSettings.field_234;
   }

   public static boolean method_412() {
      return gameSettings.field_235;
   }

   public static boolean method_413() {
      return gameSettings.field_236;
   }

   public static boolean method_376() {
      return gameSettings.field_237;
   }

   public static boolean method_407() {
      return gameSettings.field_238;
   }

   public static boolean method_383() {
      return gameSettings.field_239;
   }

   public static boolean method_417() {
      return gameSettings.field_240;
   }

   public static boolean method_373() {
      return gameSettings.field_213;
   }

   public static float getAmbientOcclusionLevel() {
      return gameSettings.ofAoLevel;
   }

   private static Method getMethod(Class cls, String methodName, Object[] params) {
      Method[] var3 = cls.getMethods();

      for (int var4 = 0; var4 < var3.length; var4++) {
         Method var5 = var3[var4];
         if (var5.getName().equals(methodName) && var5.getParameterTypes().length == params.length) {
            return var5;
         }
      }

      warn("No method found for: " + cls.getName() + "." + methodName + "(" + arrayToString(params) + ")");
      return null;
   }

   public static String arrayToString(Object[] arr) {
      if (arr == null) {
         return "";
      } else {
         StringBuffer var1 = new StringBuffer(arr.length * 5);

         for (int var2 = 0; var2 < arr.length; var2++) {
            Object var3 = arr[var2];
            if (var2 > 0) {
               var1.append(", ");
            }

            var1.append(String.valueOf(var3));
         }

         return var1.toString();
      }
   }

   public static String arrayToString(int[] arr) {
      if (arr == null) {
         return "";
      } else {
         StringBuffer var1 = new StringBuffer(arr.length * 5);

         for (int var2 = 0; var2 < arr.length; var2++) {
            int var3 = arr[var2];
            if (var2 > 0) {
               var1.append(", ");
            }

            var1.append(String.valueOf(var3));
         }

         return var1.toString();
      }
   }

   public static Minecraft getMinecraft() {
      return minecraft;
   }

   public static TextureManager getTextureManager() {
      return minecraft.getTextureManager();
   }

   public static IResourceManager getResourceManager() {
      return minecraft.getResourceManager();
   }

   public static InputStream getResourceStream(ResourceLocation location) throws IOException {
      return getResourceStream(minecraft.getResourceManager(), location);
   }

   public static InputStream getResourceStream(IResourceManager resourceManager, ResourceLocation location) throws FileNotFoundException {
      IResource var2 = resourceManager.getResource(location);
      return var2 == null ? null : var2.getInputStream();
   }

   public static IResource getResource(ResourceLocation location) throws FileNotFoundException {
      return minecraft.getResourceManager().getResource(location);
   }

   public static boolean hasResource(ResourceLocation location) {
      try {
         IResource var1 = getResource(location);
         return var1 != null;
      } catch (IOException var2) {
         return false;
      }
   }

   public static boolean hasResource(IResourceManager resourceManager, ResourceLocation location) {
      try {
         IResource var2 = resourceManager.getResource(location);
         return var2 != null;
      } catch (IOException var3) {
         return false;
      }
   }

   public static IResourcePack[] getResourcePacks() {
      ResourcePackRepository var0 = minecraft.getResourcePackRepository();
      List var1 = var0.getRepositoryEntries();
      ArrayList var2 = new ArrayList();

      for (ResourcePackRepository.Entry var4 : (Iterable<ResourcePackRepository.Entry>)(Iterable)var1) {
         var2.add(var4.getResourcePack());
      }

      if (var0.getResourcePackInstance() != null) {
         var2.add(var0.getResourcePackInstance());
      }

      IResourcePack[] var5 = (IResourcePack[])var2.toArray(new IResourcePack[var2.size()]);
      return var5;
   }

   public static String getResourcePackNames() {
      IResourcePack[] var0 = getResourcePacks();
      if (var0.length <= 0) {
         return getDefaultResourcePack().getPackName();
      } else {
         String[] var1 = new String[var0.length];

         for (int var2 = 0; var2 < var0.length; var2++) {
            var1[var2] = var0[var2].getPackName();
         }

         return arrayToString(var1);
      }
   }

   public static DefaultResourcePack getDefaultResourcePack() {
      if (defaultResourcePack == null) {
         Minecraft var0 = Minecraft.getMinecraft();

         try {
            Field[] var1 = var0.getClass().getDeclaredFields();

            for (int var2 = 0; var2 < var1.length; var2++) {
               Field var3 = var1[var2];
               if (var3.getType() == DefaultResourcePack.class) {
                  var3.setAccessible(true);
                  defaultResourcePack = (DefaultResourcePack)var3.get(var0);
                  break;
               }
            }
         } catch (Exception var4) {
            warn("Error getting default resource pack: " + var4.getClass().getName() + ": " + var4.getMessage());
         }

         if (defaultResourcePack == null) {
            ResourcePackRepository var5 = var0.getResourcePackRepository();
            if (var5 != null) {
               defaultResourcePack = (DefaultResourcePack)var5.rprDefaultResourcePack;
            }
         }
      }

      return defaultResourcePack;
   }

   public static boolean isFromDefaultResourcePack(ResourceLocation loc) {
      IResourcePack var1 = getDefiningResourcePack(loc);
      return var1 == getDefaultResourcePack();
   }

   public static IResourcePack getDefiningResourcePack(ResourceLocation loc) {
      IResourcePack[] var1 = getResourcePacks();

      for (int var2 = var1.length - 1; var2 >= 0; var2--) {
         IResourcePack var3 = var1[var2];
         if (var3.resourceExists(loc)) {
            return var3;
         }
      }

      return getDefaultResourcePack().resourceExists(loc) ? getDefaultResourcePack() : null;
   }

   public static RenderGlobal getRenderGlobal() {
      return minecraft == null ? null : minecraft.renderGlobal;
   }

   public static int getMaxDynamicTileWidth() {
      return 64;
   }

   public static IIcon getSideGrassTexture(IBlockAccess blockAccess, int x, int y, int z, int side, IIcon icon) {
      if (!method_385()) {
         return icon;
      } else {
         IIcon var6 = TextureUtils.iconGrassTop;
         Object var7 = Blocks.grass;
         if (icon == TextureUtils.iconMyceliumSide) {
            var6 = TextureUtils.iconMyceliumTop;
            var7 = Blocks.mycelium;
         }

         if (method_390()) {
            y--;
            switch (side) {
               case 2:
                  z--;
                  break;
               case 3:
                  z++;
                  break;
               case 4:
                  x--;
                  break;
               case 5:
                  x++;
            }

            Block var8 = blockAccess.a_(x, y, z);
            if (var8 != var7) {
               return icon;
            }
         }

         return var6;
      }
   }

   public static IIcon getSideSnowGrassTexture(IBlockAccess blockAccess, int x, int y, int z, int side) {
      if (!method_385()) {
         return TextureUtils.iconGrassSideSnowed;
      } else {
         if (method_390()) {
            switch (side) {
               case 2:
                  z--;
                  break;
               case 3:
                  z++;
                  break;
               case 4:
                  x--;
                  break;
               case 5:
                  x++;
            }

            Block var5 = blockAccess.a_(x, y, z);
            if (var5 != Blocks.snow_layer && var5 != Blocks.snow) {
               return TextureUtils.iconGrassSideSnowed;
            }
         }

         return TextureUtils.iconSnow;
      }
   }

   public static boolean method_385() {
      return false;
   }

   public static boolean method_390() {
      return gameSettings.field_203 == 2;
   }

   public static boolean method_369() {
      return gameSettings.field_207;
   }

   public static boolean method_398() {
      return gameSettings.field_208;
   }

   public static boolean method_403() {
      return gameSettings.field_210;
   }

   public static boolean isVignetteEnabled() {
      return gameSettings.ofVignette == 0 ? gameSettings.fancyGraphics : gameSettings.ofVignette == 2;
   }

   public static boolean method_375() {
      return gameSettings.field_209;
   }

   public static void sleep(long ms) {
      try {
         Thread.currentThread();
         Thread.sleep(ms);
      } catch (InterruptedException var3) {
         var3.printStackTrace();
      }
   }

   public static boolean isTimeDayOnly() {
      return gameSettings.ofTime == 1;
   }

   public static boolean isTimeDefault() {
      return gameSettings.ofTime == 0 || gameSettings.ofTime == 2;
   }

   public static boolean isTimeNightOnly() {
      return gameSettings.ofTime == 3;
   }

   public static boolean isClearWater() {
      return gameSettings.ofClearWater;
   }

   public static int getAnisotropicFilterLevel() {
      return gameSettings.anisotropicFiltering;
   }

   public static boolean isAnisotropicFiltering() {
      return getAnisotropicFilterLevel() > 1;
   }

   public static int getAntialiasingLevel() {
      return antialiasingLevel;
   }

   public static boolean method_416() {
      return false;
   }

   public static boolean between(int val, int min, int max) {
      return val >= min && val <= max;
   }

   public static boolean method_392() {
      return gameSettings.field_241;
   }

   public static boolean method_371() {
      return gameSettings.field_214;
   }

   public static Dimension getFullscreenDimension() {
      if (desktopDisplayMode == null) {
         return null;
      } else if (gameSettings == null) {
         return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
      } else {
         String var0 = gameSettings.ofFullscreenMode;
         if (var0.equals("Default")) {
            return new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight());
         } else {
            String[] var1 = tokenize(var0, " x");
            return var1.length < 2
               ? new Dimension(desktopDisplayMode.getWidth(), desktopDisplayMode.getHeight())
               : new Dimension(parseInt(var1[0], -1), parseInt(var1[1], -1));
         }
      }
   }

   public static int parseInt(String str, int defVal) {
      try {
         if (str == null) {
            return defVal;
         } else {
            str = str.trim();
            return Integer.parseInt(str);
         }
      } catch (NumberFormatException var3) {
         return defVal;
      }
   }

   public static float parseFloat(String str, float defVal) {
      try {
         if (str == null) {
            return defVal;
         } else {
            str = str.trim();
            return Float.parseFloat(str);
         }
      } catch (NumberFormatException var3) {
         return defVal;
      }
   }

   public static boolean parseBoolean(String str, boolean defVal) {
      try {
         if (str == null) {
            return defVal;
         } else {
            str = str.trim();
            return Boolean.parseBoolean(str);
         }
      } catch (NumberFormatException var3) {
         return defVal;
      }
   }

   public static String[] tokenize(String str, String delim) {
      StringTokenizer var2 = new StringTokenizer(str, delim);
      ArrayList var3 = new ArrayList();

      while (var2.hasMoreTokens()) {
         String var4 = var2.nextToken();
         var3.add(var4);
      }

      return (String[])var3.toArray(new String[var3.size()]);
   }

   public static DisplayMode getDesktopDisplayMode() {
      return desktopDisplayMode;
   }

   public static DisplayMode[] getFullscreenDisplayModes() {
      try {
         DisplayMode[] var0 = Display.getAvailableDisplayModes();
         ArrayList var1 = new ArrayList();

         for (int var2 = 0; var2 < var0.length; var2++) {
            DisplayMode var3 = var0[var2];
            if (desktopDisplayMode == null
               || var3.getBitsPerPixel() == desktopDisplayMode.getBitsPerPixel() && var3.getFrequency() == desktopDisplayMode.getFrequency()) {
               var1.add(var3);
            }
         }

         DisplayMode[] var5 = (DisplayMode[])var1.toArray(new DisplayMode[var1.size()]);
         Comparator var6 = new Comparator() {
            @Override
            public int compare(Object o1, Object o2) {
               DisplayMode var3 = (DisplayMode)o1;
               DisplayMode var4 = (DisplayMode)o2;
               return var3.getWidth() != var4.getWidth()
                  ? var4.getWidth() - var3.getWidth()
                  : (var3.getHeight() != var4.getHeight() ? var4.getHeight() - var3.getHeight() : 0);
            }
         };
         Arrays.sort(var5, var6);
         return var5;
      } catch (Exception var41) {
         var41.printStackTrace();
         return new DisplayMode[]{desktopDisplayMode};
      }
   }

   public static String[] getFullscreenModes() {
      DisplayMode[] var0 = getFullscreenDisplayModes();
      String[] var1 = new String[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         DisplayMode var3 = var0[var2];
         String var4 = "" + var3.getWidth() + "x" + var3.getHeight();
         var1[var2] = var4;
      }

      return var1;
   }

   public static DisplayMode getDisplayMode(Dimension dim) throws LWJGLException {
      DisplayMode[] var1 = Display.getAvailableDisplayModes();

      for (int var2 = 0; var2 < var1.length; var2++) {
         DisplayMode var3 = var1[var2];
         if (var3.getWidth() == dim.width
            && var3.getHeight() == dim.height
            && (
               desktopDisplayMode == null
                  || var3.getBitsPerPixel() == desktopDisplayMode.getBitsPerPixel() && var3.getFrequency() == desktopDisplayMode.getFrequency()
            )) {
            return var3;
         }
      }

      return desktopDisplayMode;
   }

   public static boolean method_366() {
      return getAntialiasingLevel() > 0;
   }

   public static boolean method_418() {
      return gameSettings.field_242;
   }

   public static boolean method_374() {
      return gameSettings.field_243;
   }

   public static boolean method_404() {
      return gameSettings.field_244;
   }

   public static boolean method_401() {
      return gameSettings.field_215;
   }

   public static boolean method_405() {
      return gameSettings.field_216;
   }

   public static void method_367(String var0) {
   }

   public static boolean method_419() {
      return gameSettings.field_217;
   }

   public static boolean method_394() {
      return gameSettings.field_219;
   }

   public static boolean method_380() {
      return gameSettings.field_220;
   }

   public static boolean method_395() {
      return gameSettings.field_218;
   }

   public static boolean method_421() {
      return gameSettings.field_221;
   }

   public static boolean method_414() {
      return gameSettings.field_222 != 3;
   }

   public static boolean method_377() {
      return gameSettings.field_223;
   }

   public static boolean method_388() {
      return gameSettings.field_222 == 2;
   }

   public static boolean method_411() {
      return gameSettings.field_224;
   }

   public static boolean method_378() {
      return gameSettings.field_225 == 2;
   }

   public static String[] readLines(File file) throws IOException {
      FileInputStream var1 = new FileInputStream(file);
      return readLines(var1);
   }

   public static String[] readLines(InputStream is) throws IOException {
      ArrayList var1 = new ArrayList();
      InputStreamReader var2 = new InputStreamReader(is, "ASCII");
      BufferedReader var3 = new BufferedReader(var2);

      while (true) {
         String var4 = var3.readLine();
         if (var4 == null) {
            return (String[])var1.toArray(new String[var1.size()]);
         }

         var1.add(var4);
      }
   }

   public static String readFile(File file) throws IOException {
      FileInputStream var1 = new FileInputStream(file);
      return readInputStream(var1, "ASCII");
   }

   public static String readInputStream(InputStream in) throws IOException {
      return readInputStream(in, "ASCII");
   }

   public static String readInputStream(InputStream in, String encoding) throws IOException {
      InputStreamReader var2 = new InputStreamReader(in, encoding);
      BufferedReader var3 = new BufferedReader(var2);
      StringBuffer var4 = new StringBuffer();

      while (true) {
         String var5 = var3.readLine();
         if (var5 == null) {
            return var4.toString();
         }

         var4.append(var5);
         var4.append("\n");
      }
   }

   public static byte[] readAll(InputStream is) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      byte[] var2 = new byte[1024];

      while (true) {
         int var3 = is.read(var2);
         if (var3 < 0) {
            is.close();
            return var1.toByteArray();
         }

         var1.write(var2, 0, var3);
      }
   }

   public static GameSettings getGameSettings() {
      return gameSettings;
   }

   public static String getNewRelease() {
      return newRelease;
   }

   public static void method_387(String var0) {
   }

   public static int compareRelease(String rel1, String rel2) {
      String[] var2 = splitRelease(rel1);
      String[] var3 = splitRelease(rel2);
      String var4 = var2[0];
      String var5 = var3[0];
      if (!var4.equals(var5)) {
         return var4.compareTo(var5);
      } else {
         int var6 = parseInt(var2[1], -1);
         int var7 = parseInt(var3[1], -1);
         if (var6 != var7) {
            return var6 - var7;
         } else {
            String var8 = var2[2];
            String var9 = var3[2];
            if (!var8.equals(var9)) {
               if (var8.isEmpty()) {
                  return 1;
               }

               if (var9.isEmpty()) {
                  return -1;
               }
            }

            return var8.compareTo(var9);
         }
      }
   }

   private static String[] splitRelease(String relStr) {
      if (relStr != null && relStr.length() > 0) {
         Pattern var1 = Pattern.compile("([A-Z])([0-9]+)(.*)");
         Matcher var2 = var1.matcher(relStr);
         if (!var2.matches()) {
            return new String[]{"", "", ""};
         } else {
            String var3 = normalize(var2.group(1));
            String var4 = normalize(var2.group(2));
            String var5 = normalize(var2.group(3));
            return new String[]{var3, var4, var5};
         }
      } else {
         return new String[]{"", "", ""};
      }
   }

   public static int intHash(int x) {
      x = x ^ 61 ^ x >> 16;
      x += x << 3;
      x ^= x >> 4;
      x *= 668265261;
      return x ^ x >> 15;
   }

   public static int getRandom(int x, int y, int z, int face) {
      int var4 = intHash(face + 37);
      var4 = intHash(var4 + x);
      var4 = intHash(var4 + z);
      return intHash(var4 + y);
   }

   public static WorldServer getWorldServer() {
      if (minecraft == null) {
         return null;
      } else {
         WorldClient var0 = minecraft.theWorld;
         if (var0 == null) {
            return null;
         } else if (!minecraft.isJava64bit()) {
            return null;
         } else {
            IntegratedServer var1 = minecraft.getIntegratedServer();
            if (var1 == null) {
               return null;
            } else {
               WorldProvider var2 = var0.provider;
               if (var2 == null) {
                  return null;
               } else {
                  int var3 = var2.dimensionId;

                  try {
                     return var1.worldServerForDimension(var3);
                  } catch (NullPointerException var5) {
                     return null;
                  }
               }
            }
         }
      }
   }

   public static int getAvailableProcessors() {
      return availableProcessors;
   }

   public static void updateAvailableProcessors() {
      availableProcessors = Runtime.getRuntime().availableProcessors();
   }

   public static boolean isSingleProcessor() {
      return getAvailableProcessors() <= 1;
   }

   public static boolean method_370() {
      return !isSingleProcessor() ? false : gameSettings.field_197;
   }

   public static boolean method_386() {
      return !isSingleProcessor() ? false : gameSettings.field_198;
   }

   public static int getChunkViewDistance() {
      return gameSettings == null ? 10 : gameSettings.renderDistanceChunks;
   }

   public static boolean method_399(Object var0, Object var1) {
      return var0 == var1 ? true : (var0 == null ? false : var0.equals(var1));
   }

   public static boolean equals(Object o1, Object o2) {
      return o1 == o2 ? true : (o1 == null ? false : o1.equals(o2));
   }

   public static String normalize(String s) {
      return s == null ? "" : s;
   }

   public static void checkDisplaySettings() {
      // SDL GPU owns the window and has no LWJGL2 GL context to recreate. The
      // launcher sets this property for Vulkan launches (and the in-game switch
      // latches the Angelica config); recreating the display here would destroy
      // the SDL window and silently fall back to OpenGL.
      boolean sdlGpuRequested = Boolean.parseBoolean(System.getProperty("angelica.sdlgpu.enable", "false"));
      if (!sdlGpuRequested) {
         try {
            sdlGpuRequested = com.cheatbreaker.client.custom.AngelicaRendererIntegration.isSdlGpuRequested();
         } catch (Throwable ignored) {
         }
      }
      if (sdlGpuRequested) {
         return;
      }
      int var0 = getAntialiasingLevel();
      if (var0 > 0) {
         DisplayMode var1 = Display.getDisplayMode();
         // LWJGL 2 reports a bogus display mode (e.g. 0x840) right after
         // Display.create(); recreating the window with those dimensions produces
         // a zero-width window, so fall back to the desktop mode.
         if (var1.getWidth() < 320 || var1.getHeight() < 240) {
            var1 = Display.getDesktopDisplayMode();
         }
         dbg("FSAA Samples: " + var0);

         try {
            Display.destroy();
            Display.setDisplayMode(var1);
            Display.create(new PixelFormat().withDepthBits(24).withSamples(var0));
            Display.setResizable(false);
            Display.setResizable(true);
         } catch (LWJGLException var8) {
            warn("Error setting FSAA: " + var0 + "x");
            var8.printStackTrace();

            try {
               Display.setDisplayMode(var1);
               Display.create(new PixelFormat().withDepthBits(24));
               Display.setResizable(false);
               Display.setResizable(true);
            } catch (LWJGLException var7) {
               var7.printStackTrace();

               try {
                  Display.setDisplayMode(var1);
                  Display.create();
                  Display.setResizable(false);
                  Display.setResizable(true);
               } catch (LWJGLException var6) {
                  var6.printStackTrace();
               }
            }
         }

         if (Util.getOSType() != Util.EnumOS.OSX) {
            InputStream var2 = null;
            InputStream var3 = null;

            try {
               java.util.ArrayList<ByteBuffer> iconBuffers = new java.util.ArrayList<ByteBuffer>();
               String[] iconPaths = new String[]{"client/icon-16.png", "client/icon-32.png", "client/icon-48.png", "client/icon-256.png", "client/icon-1.png", "client/icon-2.png"};
               for (String iconPath : iconPaths) {
                  try {
                     InputStream iconStream = getDefaultResourcePack().getInputStream(new ResourceLocation(iconPath));
                     if (iconStream != null) {
                        iconBuffers.add(method_368(iconStream));
                     }
                  } catch (Exception ignored) {
                  }
               }
               if (!iconBuffers.isEmpty()) {
                  Display.setIcon(iconBuffers.toArray(new ByteBuffer[0]));
               }
            } catch (Exception var5) {
               warn(var5.getClass().getName() + ": " + var5.getMessage());
            }
         }

         // Display.destroy()/create() recreates the native window at the default
         // size, so pin it back to the desktop when the client is fullscreen.
         if (minecraft != null && minecraft.isFullScreen()) {
            try {
               DisplayMode var9 = Display.getDesktopDisplayMode();
               Display.setDisplayMode(var9);
               Display.setFullscreen(minecraft.isExclusiveFullscreen());
               Display.setLocation(0, 0);
               Display.setResizable(false);
               minecraft.field_739 = var9.getWidth();
               minecraft.field_740 = var9.getHeight();
            } catch (LWJGLException var10) {
               var10.printStackTrace();
            }
         }
      }
   }

   private static ByteBuffer method_368(InputStream var0) throws IOException {
      BufferedImage var1 = ImageIO.read(var0);
      int[] var2 = var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), (int[])null, 0, var1.getWidth());
      ByteBuffer var3 = ByteBuffer.allocate(4 * var2.length);

      for (int var7 : var2) {
         var3.putInt(var7 << 8 | var7 >> 24 & 0xFF);
      }

      ((Buffer)var3).flip();
      return var3;
   }

   private static ByteBuffer readIconImage(File par1File) throws IOException {
      BufferedImage var1 = ImageIO.read(par1File);
      int[] var2 = var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), (int[])null, 0, var1.getWidth());
      ByteBuffer var3 = ByteBuffer.allocate(4 * var2.length);

      for (int var7 : var2) {
         var3.putInt(var7 << 8 | var7 >> 24 & 0xFF);
      }

      ((Buffer)var3).flip();
      return var3;
   }

   public static void checkDisplayMode() {
      try {
         if (minecraft.isFullScreen()) {
            if (field_733) {
               return;
            }

            field_733 = true;
            field_734 = false;
            DisplayMode var0 = Display.getDisplayMode();
            Dimension var1 = getFullscreenDimension();
            if (var1 == null) {
               return;
            }

            if (var0.getWidth() == var1.width && var0.getHeight() == var1.height) {
               return;
            }

            DisplayMode var2 = getDisplayMode(var1);
            if (var2 == null) {
               return;
            }

            Display.setDisplayMode(var2);
            minecraft.field_739 = var2.getWidth();
            minecraft.field_740 = var2.getHeight();
            if (minecraft.field_739 <= 0) {
               minecraft.field_739 = 1;
            }

            if (minecraft.field_740 <= 0) {
               minecraft.field_740 = 1;
            }

            if (minecraft.currentScreen != null) {
               ScaledResolution var3 = new ScaledResolution(minecraft, minecraft.field_739, minecraft.field_740);
               int var4 = var3.getScaledWidth();
               int var5 = var3.getScaledHeight();
               minecraft.currentScreen.setWorldAndResolution(minecraft, var4, var5);
            }

            minecraft.loadingScreen = new LoadingScreenRenderer(minecraft);
            updateFramebufferSize();
            // YUKI: honour the selected mode after an FSAA display recreation.
            // Fullscreen is a real exclusive mode; Borderless is a pinned window.
            Display.setFullscreen(minecraft.isExclusiveFullscreen());
            Display.setLocation(0, 0);
            Display.setResizable(false);
            minecraft.gameSettings.updateVSync();
            GL11.glEnable(3553);
         } else {
            if (field_734) {
               return;
            }

            field_734 = true;
            field_733 = false;
            minecraft.gameSettings.updateVSync();
            Display.update();
            GL11.glEnable(3553);
            Display.setResizable(false);
            Display.setResizable(true);
         }
      } catch (Exception var61) {
         var61.printStackTrace();
      }
   }

   public static void updateFramebufferSize() {
      minecraft.getFramebuffer().createBindFramebuffer(minecraft.field_739, minecraft.field_740);
      if (minecraft.entityRenderer != null) {
         minecraft.entityRenderer.updateShaderGroupSize(minecraft.field_739, minecraft.field_740);
      }
   }

   public static Object[] addObjectToArray(Object[] arr, Object obj) {
      if (arr == null) {
         throw new NullPointerException("The given array is NULL");
      } else {
         int var2 = arr.length;
         int var3 = var2 + 1;
         Object[] var4 = (Object[])Array.newInstance(arr.getClass().getComponentType(), var3);
         System.arraycopy(arr, 0, var4, 0, var2);
         var4[var2] = obj;
         return var4;
      }
   }

   public static Object[] addObjectToArray(Object[] arr, Object obj, int index) {
      ArrayList var3 = new ArrayList<>(Arrays.asList(arr));
      var3.add(index, obj);
      Object[] var4 = (Object[])Array.newInstance(arr.getClass().getComponentType(), var3.size());
      return var3.toArray(var4);
   }

   public static Object[] addObjectsToArray(Object[] arr, Object[] objs) {
      if (arr == null) {
         throw new NullPointerException("The given array is NULL");
      } else if (objs.length == 0) {
         return arr;
      } else {
         int var2 = arr.length;
         int var3 = var2 + objs.length;
         Object[] var4 = (Object[])Array.newInstance(arr.getClass().getComponentType(), var3);
         System.arraycopy(arr, 0, var4, 0, var2);
         System.arraycopy(objs, 0, var4, var2, objs.length);
         return var4;
      }
   }

   public static boolean method_420() {
      return false;
   }

   public static void drawFps() {
      String var0 = minecraft.debugProfilerName;
      int var1 = var0.indexOf(32);
      if (var1 < 0) {
         var1 = 0;
      }

      String var2 = var0.substring(0, var1);
      String var3 = getUpdates(minecraft.debugProfilerName);
      int var4 = minecraft.renderGlobal.getCountActiveRenderers();
      int var5 = minecraft.renderGlobal.getCountEntitiesRendered();
      int var6 = minecraft.renderGlobal.getCountTileEntitiesRendered();
      String var7 = var2 + " fps, C: " + var4 + ", E: " + var5 + "+" + var6 + ", U: " + var3;
      minecraft.fontRendererObj.drawString(var7, 2, 2, -2039584);
   }

   private static String getUpdates(String str) {
      int var1 = str.indexOf(", ");
      if (var1 < 0) {
         return "";
      } else {
         var1 += 2;
         int var2 = str.indexOf(32, var1);
         return var2 < 0 ? "" : str.substring(var1, var2);
      }
   }

   public static int getBitsOs() {
      String var0 = System.getenv("ProgramFiles(X86)");
      return var0 != null ? 64 : 32;
   }

   public static int getBitsJre() {
      String[] var0 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

      for (int var1 = 0; var1 < var0.length; var1++) {
         String var2 = var0[var1];
         String var3 = System.getProperty(var2);
         if (var3 != null && var3.contains("64")) {
            return 64;
         }
      }

      return 32;
   }

   public static boolean isNotify64BitJava() {
      return notify64BitJava;
   }

   public static void setNotify64BitJava(boolean flag) {
      notify64BitJava = flag;
   }

   public static boolean method_396() {
      return false;
   }

   public static String fillLeft(String s, int len, char fillChar) {
      if (s == null) {
         s = "";
      }

      if (s.length() >= len) {
         return s;
      } else {
         StringBuffer var3 = new StringBuffer(s);

         while (var3.length() < len - s.length()) {
            var3.append(fillChar);
         }

         return var3.toString() + s;
      }
   }

   public static String fillRight(String s, int len, char fillChar) {
      if (s == null) {
         s = "";
      }

      if (s.length() >= len) {
         return s;
      } else {
         StringBuffer var3 = new StringBuffer(s);

         while (var3.length() < len) {
            var3.append(fillChar);
         }

         return var3.toString();
      }
   }

   public static int[] addIntToArray(int[] intArray, int intValue) {
      return addIntsToArray(intArray, new int[]{intValue});
   }

   public static int[] addIntsToArray(int[] intArray, int[] copyFrom) {
      if (intArray != null && copyFrom != null) {
         int var2 = intArray.length;
         int var3 = var2 + copyFrom.length;
         int[] var4 = new int[var3];
         System.arraycopy(intArray, 0, var4, 0, var2);

         for (int var5 = 0; var5 < copyFrom.length; var5++) {
            var4[var5 + var2] = copyFrom[var5];
         }

         return var4;
      } else {
         throw new NullPointerException("The given array is NULL");
      }
   }

   public static DynamicTexture getMojangLogoTexture(DynamicTexture texDefault) {
      try {
         ResourceLocation var1 = new ResourceLocation("textures/gui/title/mojang.png");
         InputStream var2 = getResourceStream(var1);
         return var2 == null ? texDefault : new DynamicTexture(ImageIO.read(var2));
      } catch (Exception var4) {
         warn(var4.getClass().getName() + ": " + var4.getMessage());
         return texDefault;
      }
   }

   public static void writeFile(File file, String str) throws IOException {
      FileOutputStream var2 = new FileOutputStream(file);
      byte[] var3 = str.getBytes("ASCII");
      var2.write(var3);
      var2.close();
   }

   public static boolean method_384() {
      return gameSettings.field_226;
   }

   public static boolean method_379() {
      return gameSettings.field_227 != 3;
   }

   public static boolean method_410() {
      return gameSettings.field_227 == 1;
   }

   public static boolean isDynamicHandLight() {
      return method_379();
   }
}
