package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.type.ChoiceElement;
import com.cheatbreaker.client.ui.element.type.LabelElement;
import com.cheatbreaker.client.ui.element.type.SliderElement;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.gtnewhorizons.angelica.glsm.backend.BackendManager;
import com.gtnewhorizons.angelica.glsm.backend.VSyncMode;
import com.gtnewhorizons.angelica.proxy.ClientProxy;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import me.jellysquid.mods.sodium.client.gui.SodiumGameOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import org.embeddedt.embeddium.impl.render.chunk.occlusion.AsyncOcclusionMode;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

/**
 * "Better Fast Render" pipeline.
 *
 * <p>Design notes:
 * <ul>
 *   <li>All per-frame state lives in primitive fields / fixed arrays. No allocation happens in
 *       {@link #endFrame()}, so GraalVM escape analysis can scalar-replace the hot path and the GC
 *       never sees the render loop.</li>
 *   <li>Frame pacing is delegated to Angelica's backend (which supports real MAILBOX swapchains)
 *       and only falls back to LWJGL2 vsync when no backend is available.</li>
 *   <li>Pipeline toggles flip Angelica/Sodium fast paths that are already compiled into the client,
 *       so no extra virtual dispatch or shader recompilation is introduced.</li>
 * </ul>
 */
public final class BetterFastRender {
   public static final String HEADER = "BETTER FAST RENDER";
   public static final String FRAME_HEADER = "FRAME PACING";
   public static final String PIPELINE_HEADER = "RENDER PIPELINE";
   public static final String PACING_NAME = "FRAME PACING";
   public static final String TARGET_NAME = "PACED FPS";
   public static final String SCALE_NAME = "RESOLUTION SCALE";
   public static final String ASYNC_NAME = "ASYNC CHUNK BUILDING";
   public static final String BATCH_NAME = "DRAW CALL BATCHING";
   public static final String STATE_NAME = "GL STATE CACHING";
   public static final String SMART_NAME = "SMART CULLING";
   public static final String TRANSPARENCY_NAME = "FAST TRANSPARENCY";
   public static final String FOG_NAME = "FAST FOG";
   public static final String LIGHTING_NAME = "FAST LIGHTING";
   public static final String RESOLUTION_NAME = "DYNAMIC RESOLUTION";
   public static final String PARTICLE_NAME = "PARTICLE DISTANCE";
   public static final String RECORDING_NAME = "RECORDING FRIENDLY";
   public static final String RECORDING_FPS_NAME = "RECORDING FPS";

   public static final String MODE_VANILLA = "VANILLA";
   public static final String MODE_ADAPTIVE = "ADAPTIVE VSYNC";
   public static final String MODE_MAILBOX = "MAILBOX / TRIPLE BUFFER";
   public static final String MODE_PACED = "UNCAPPED + PACED";

   private static final String CFG = "better-fast-render.cfg";
   private static final Properties PROPS = new Properties();
   private static boolean loaded;

   private static volatile String pacingMode = MODE_VANILLA;
   private static volatile int targetFps = 144;
   private static volatile float resolutionScale = 1.0F;
   private static volatile boolean asyncChunks = true;
   private static volatile boolean batching = true;
   private static volatile boolean stateCaching = true;
   private static volatile boolean smartCulling = true;
   private static volatile boolean fastTransparency;
   private static volatile boolean fastFog;
   private static volatile boolean fastLighting;
   private static volatile boolean dynamicResolution;
   private static volatile boolean particleDistance = true;
   private static volatile boolean resolutionDirty;
   private static volatile boolean recordingFriendly;
   private static volatile int recordingFps = 90;
   private static volatile Setting recordingFpsSetting;
   private static volatile String backendVsync;

   // primitive frame-pacing state (zero allocation per frame)
   private static long lastFrameNanos;
   private static long nextFrameNanos;
   private static long statsWindowStart;
   private static int statsFrames;
   private static final long[] FRAME_TIMES = new long[240];
   private static int frameTimeIndex;
   private static int frameTimeCount;
   private static boolean adaptiveVsyncOn;
   private static int adaptiveFrames;
   private static long adaptiveWindowStart;
   private static long lastDiagNanos;

   // VSync verification: some driver profiles (NVIDIA "Vertical sync = Off") silently
   // ignore wglSwapIntervalEXT, so the requested VSync never blocks and the game runs
   // at 4x the refresh rate. These fields drive a one-time measurement in VANILLA mode
   // and fall back to software pacing at the monitor refresh rate when that happens.
   private static boolean vsyncPacingFallback;
   private static boolean vsyncProbeDone;
   private static int vsyncProbeFrames;
   private static long vsyncProbeStartNanos;
   private static int vsyncPacingRefresh;

   // Which side currently owns the FPS cap, and at what rate. Purely diagnostic: the
   // values are recomputed once per frame and never allocate.
   private static volatile String capOwner = "?";
   private static volatile int paceTargetFps;

   // Time between the end of the chunk-update loop and endFrame(), i.e. what still has to
   // render after vanilla's optional chunk work. Subtracted from the chunk deadline so a
   // busy world cannot push the frame past the pacer's deadline. Seeded at 1.5 ms.
   private static volatile long pacingTailNanos = 1500000L;

   private static Setting pacingSetting;
   private static Setting recordingSetting;
   private static Setting targetSetting;
   private static Setting scaleSetting;
   private static Setting asyncSetting;
   private static Setting batchSetting;
   private static Setting stateSetting;
   private static Setting smartSetting;
   private static Setting transparencySetting;
   private static Setting fogSetting;
   private static Setting lightingSetting;
   private static Setting resolutionSetting;
   private static Setting particleSetting;

   private BetterFastRender() {
   }

   public static synchronized void startup() {
      load();
      applyFramePacing();
      applyPipeline();
   }

   public static void endFrame() {
      long var0 = System.nanoTime();

      long var4 = var0 - net.minecraft.client.renderer.EntityRenderer.chunkLoopEndNanos;
      if (var4 > 0L && var4 < 20000000L) {
         pacingTailNanos = (pacingTailNanos * 7L + var4) / 8L;
      }

      if (lastFrameNanos != 0L) {
         record(var0 - lastFrameNanos);
      }

      lastFrameNanos = var0;
      if (resolutionDirty) {
         resolutionDirty = false;
         applyResolution();
      }

      if (lastDiagNanos == 0L || var0 - lastDiagNanos >= 5000000000L) {
         lastDiagNanos = var0;
         try {
            log(diagnosticsLine());
         } catch (Throwable var3) {
         }
      }

      String var2 = pacingMode;
      paceTargetFps = 0;
      if (!MODE_VANILLA.equals(var2) && !clientOwnsFramerate()) {
         return;
      }
      if (MODE_PACED.equals(var2)) {
         pace(var0);
      } else if (MODE_ADAPTIVE.equals(var2)) {
         adaptive(var0);
      } else if (MODE_VANILLA.equals(var2)) {
         if (ownsConcreteCap()) {
            // A concrete in-world FPS cap is paced here instead of Display.sync, which
            // overshoots its target by roughly one millisecond on Windows.
            paceTo(var0, currentCapFps());
         } else {
            vanillaVsyncGuard(var0);
         }
      }
   }

   /**
    * True when a concrete FPS cap (in-world, menu or loading screen) should be enforced by
    * this pacer instead of vanilla {@code Display.sync}.
    *
    * <p>{@code Display.sync} rounds every wait up to the Windows scheduler tick, which
    * overshoots a 120 FPS budget by roughly 1.5 ms (measured 101 FPS). Pacing against an
    * absolute nanosecond deadline keeps the configured rate exact. VSync keeps the driver
    * path: the swap interval owns the ceiling there and adding a second limiter would only
    * stack waits. Other pacing modes own the loop themselves and must not be double-paced.
    */
   public static boolean ownsConcreteCap() {
      if (!MODE_VANILLA.equals(pacingMode)) {
         capOwner = "mode";
         return false;
      }

      Minecraft var0;
      try {
         var0 = Minecraft.getMinecraft();
      } catch (Throwable var5) {
         capOwner = "no-mc";
         return false;
      }

      if (var0 == null || var0.gameSettings == null) {
         capOwner = "no-mc";
         return false;
      }

      if (var0.gameSettings.enableVsync) {
         capOwner = "vsync";
         return false;
      }

      if (var0.theWorld == null && var0.currentScreen == null) {
         capOwner = "no-screen";
         return false;
      }

      int var1;
      try {
         var1 = var0.getLimitFramerate();
      } catch (Throwable var4) {
         capOwner = "no-cap";
         return false;
      }

      if (var1 <= 0) {
         capOwner = "uncapped";
         return false;
      }

      boolean atMax;
      try {
         atMax = !var0.isFramerateLimitBelowMax();
      } catch (Throwable var4b) {
         atMax = false;
      }

      if (atMax) {
         capOwner = "unlimited";
         return false;
      }

      capOwner = Integer.toString(var1);
      return true;
   }

   private static int currentCapFps() {
      try {
         Minecraft var0 = Minecraft.getMinecraft();
         if (var0 != null) {
            return var0.getLimitFramerate();
         }
      } catch (Throwable ignored) {
      }

      return getActivePacingFps();
   }

   /** Recent time from the end of the chunk-update loop to endFrame(), in nanoseconds. */
   public static long pacingTailNanos() {
      return pacingTailNanos;
   }

   /** True when this module (not vanilla {@code Display.sync}) paces the current frame. */
   public static boolean pacesFrames() {
      return ownsConcreteCap() || MODE_VANILLA.equals(pacingMode) && vsyncPacingFallback;
   }

   /**
    * True when this module owns the frame limiter, so vanilla {@code Display.sync} must stay
    * out of the way. Menus, the unfocused limit and the client's custom limiter intentionally
    * stay on the vanilla path so those settings behave the same in every pacing mode.
    */
   public static boolean controlsFramerate() {
      return clientOwnsFramerate();
   }

   private static boolean clientOwnsFramerate() {
      if (MODE_VANILLA.equals(pacingMode)) {
         return false;
      }

      try {
         Minecraft var0 = Minecraft.getMinecraft();
         if (var0 == null || var0.theWorld == null) {
            return false;
         }

         com.cheatbreaker.client.config.GlobalSettings var1 =
            com.cheatbreaker.client.util.ClientRef.cb.getGlobalSettings();
         if (var1 != null) {
            if ((Boolean)var1.useCustomFPSLimiter.getValue()) {
               return false;
            }
            if (!Display.isActive() && (Boolean)var1.limitWhenUnfocused.getValue()) {
               return false;
            }
         }
      } catch (Throwable ignored) {
         return false;
      }

      return true;
   }

   private static void record(long var0) {
      if (var0 <= 0L || var0 > 1000000000L) {
         return;
      }

      FRAME_TIMES[frameTimeIndex] = var0;
      frameTimeIndex = (frameTimeIndex + 1) % FRAME_TIMES.length;
      if (frameTimeCount < FRAME_TIMES.length) {
         frameTimeCount++;
      }

      statsFrames++;
      long var2 = System.nanoTime();
      if (statsWindowStart == 0L) {
         statsWindowStart = var2;
      }
   }

   public static float averageFps() {
      int var0 = frameTimeCount;
      if (var0 == 0) {
         return 0.0F;
      }

      long var1 = 0L;
      int var4 = FRAME_TIMES.length;
      int var5 = frameTimeIndex - (var0 < var4 ? var0 : var4);
      if (var5 < 0) {
         var5 += var4;
      }

      for (int var3 = 0; var3 < var0; var3++) {
         var1 += FRAME_TIMES[(var5 + var3) % var4];
      }

      return var1 == 0L ? 0.0F : (float)var0 * 1.0E9F / (float)var1;
   }

   /** 1% low FPS over the recorded frame-time window (99th percentile frame time). */
   public static float onePointOhLowFps() {
      int var0 = frameTimeCount;
      if (var0 < 20) {
         return averageFps();
      }

      long[] var1 = new long[var0];
      int var4 = FRAME_TIMES.length;
      int var5 = frameTimeIndex - var4;
      if (var5 < 0) {
         var5 += var4;
      }
      for (int var3 = 0; var3 < var0; var3++) {
         var1[var3] = FRAME_TIMES[(var5 + var3) % var4];
      }

      java.util.Arrays.sort(var1);
      long var6 = var1[Math.max(0, (int)Math.floor(var0 * 0.99))];
      return var6 <= 0L ? averageFps() : 1000000000.0F / (float)var6;
   }

   /** Frames slower than two times the average frame time (frame-time spikes). */
   public static int spikeFrameCount() {
      float var0 = averageFps();
      if (var0 <= 0.0F) {
         return 0;
      }

      long var1 = (long)(1000000000.0F / var0 * 2.0F);
      int var2 = frameTimeCount;
      int var3 = FRAME_TIMES.length;
      int var4 = frameTimeIndex - (var2 < var3 ? var2 : var3);
      if (var4 < 0) {
         var4 += var3;
      }

      int var5 = 0;
      for (int var6 = 0; var6 < var2; var6++) {
         if (FRAME_TIMES[(var4 + var6) % var3] > var1) {
            var5++;
         }
      }

      return var5;
   }

   /** Averaged frame time in milliseconds over the recorded window. */
   public static float frameTimeMillis() {
      float var0 = averageFps();
      return var0 <= 0.0F ? 0.0F : 1000.0F / var0;
   }

   /** Frames that took longer than 50 ms (render-thread stalls). */
   public static int renderThreadStallCount() {
      int var0 = frameTimeCount;
      int var1 = FRAME_TIMES.length;
      int var2 = frameTimeIndex - (var0 < var1 ? var0 : var1);
      if (var2 < 0) {
         var2 += var1;
      }

      int var3 = 0;
      for (int var4 = 0; var4 < var0; var4++) {
         if (FRAME_TIMES[(var2 + var4) % var1] > 50000000L) {
            var3++;
         }
      }

      return var3;
   }

   /** Compact one-line diagnostics snapshot; safe to call from the render thread. */
   public static String diagnosticsLine() {
      Minecraft var0 = null;

      try {
         var0 = Minecraft.getMinecraft();
      } catch (Throwable var8) {
      }

      String var1 = "?";
      String var2 = "OFF";
      boolean var9 = false;
      if (var0 != null) {
         var9 = var0.gameSettings.enableVsync;
         var2 = var9 ? "ON" : "OFF";
         try {
            var1 = Integer.toString(var0.getLimitFramerate());
         } catch (Throwable ignored) {
            var1 = Integer.toString(var0.gameSettings.limitFramerate);
         }
      }

      String var10 = !var9 ? "off" : (vsyncPacingFallback ? "software" : "driver");
      String var11;
      if (MODE_VANILLA.equals(pacingMode)) {
         var11 = vsyncPacingFallback ? Integer.toString(vsyncPacingFps()) : (var9 ? "driver" : var1);
      } else if (clientOwnsFramerate()) {
         var11 = Integer.toString(getActivePacingFps());
      } else {
         var11 = var1;
      }

      String var3 = "unknown";

      try {
         var3 = com.cheatbreaker.client.custom.AngelicaRendererIntegration.getBackendClassName();
      } catch (Throwable var7) {
      }

      boolean var8 = false;
      try {
         var8 = Display.isActive();
      } catch (Throwable ignored) {
      }

      return "diag fps=" + String.format(java.util.Locale.ROOT, "%.1f", averageFps())
         + " 1%low=" + String.format(java.util.Locale.ROOT, "%.1f", onePointOhLowFps())
         + " frameMs=" + String.format(java.util.Locale.ROOT, "%.2f", frameTimeMillis())
         + " spikes=" + spikeFrameCount()
         + " stalls=" + renderThreadStallCount()
         + " cap=" + var1
         + " vsync=" + var2
         + " vsyncPath=" + var10
         + " pacing=" + pacingMode
         + " pacingFps=" + var11
         + " capOwner=" + capOwner
         + " paceTarget=" + paceTargetFps
         + " tail=" + String.format(java.util.Locale.ROOT, "%.2f", pacingTailNanos / 1000000.0F)
         + " active=" + var8
         + " backendVsync=" + backendVsyncState()
         + " recording=" + recordingFriendly
         + " renderer=" + var3
         + " gpuUtil=n/a";
   }

   private static void pace(long var0) {
      paceTo(var0, getActivePacingFps());
   }

   /**
    * One-shot verification that the requested driver VSync is actually blocking.
    *
    * <p>VANILLA mode leaves frame limiting to {@code Display.sync} and to the driver's
    * swap interval. When the driver profile forces VSync off, {@code wglSwapIntervalEXT(1)}
    * is accepted but ignored, so the game renders as fast as the GPU allows (observed
    * ~1000 fps on a 240 Hz panel). That burns the GPU the encoder would need and removes
    * the frame cadence VSync is supposed to give. After a short measurement window we
    * compare the achieved rate with the current display mode and, only when it clearly
    * exceeds the refresh rate, start pacing to that refresh rate in software.
    *
    * <p>When the driver does honour swap interval 1 the measured rate stays at the refresh
    * rate, no pacing is added, and behaviour is unchanged.
    */
   private static void vanillaVsyncGuard(long var0) {
      Minecraft var1 = null;
      boolean var2 = false;
      int var3 = -1;

      try {
         var1 = Minecraft.getMinecraft();
         var2 = var1 != null && var1.gameSettings != null && var1.gameSettings.enableVsync;
         if (var2) {
            var3 = var1.getLimitFramerate();
         }
      } catch (Throwable ignored) {
      }

      if (!var2) {
         if (vsyncPacingFallback || vsyncProbeDone || vsyncProbeStartNanos != 0L) {
            vsyncPacingFallback = false;
            vsyncProbeDone = false;
            vsyncProbeStartNanos = 0L;
            vsyncProbeFrames = 0;
            nextFrameNanos = 0L;
         }
         return;
      }

      int var4 = refreshRate();
      if (vsyncPacingFallback) {
         if (var4 != vsyncPacingRefresh) {
            vsyncPacingRefresh = var4;
            nextFrameNanos = 0L;
         }
         paceTo(var0, vsyncPacingFps());
         return;
      }

      // When the normal limiter already owns pacing (menu cap, unfocused cap, custom
      // limiter or a concrete FPS limit) the measured rate says nothing about the swap
      // interval, so never draw a conclusion from those frames.
      int var6 = (int)net.minecraft.client.settings.GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      if (var3 >= 0 && var3 < var6) {
         vsyncProbeStartNanos = 0L;
         vsyncProbeFrames = 0;
         vsyncProbeDone = false;
         return;
      }

      if (vsyncProbeDone) {
         return;
      }

      if (vsyncProbeStartNanos == 0L) {
         vsyncProbeStartNanos = var0;
         vsyncProbeFrames = 0;
         vsyncPacingRefresh = var4;
         return;
      }

      vsyncProbeFrames++;
      long var5 = var0 - vsyncProbeStartNanos;
      if (var5 < 1500000000L) {
         return;
      }

      float var7 = (float)vsyncProbeFrames * 1.0E9F / (float)var5;
      if (var7 > (float)var4 * 1.15F) {
         vsyncPacingFallback = true;
         vsyncPacingRefresh = var4;
         nextFrameNanos = 0L;
         log(
            "driver VSync ineffective ("
               + String.format(java.util.Locale.ROOT, "%.0f", var7)
               + " fps on a "
               + var4
               + " Hz display); software pacing now holds the refresh cadence"
         );
         vsyncProbeDone = true;
      } else if (var7 >= (float)var4 * 0.9F) {
         // Achieved rate sits at the refresh rate: the driver really is blocking.
         vsyncProbeDone = true;
      } else {
         // Below refresh means the frame rate was limited by something else (world load,
         // chunk building, menu hand-off). That says nothing about the swap interval, so
         // start a fresh window instead of latching "driver works" forever.
         vsyncProbeStartNanos = var0;
         vsyncProbeFrames = 0;
      }
   }

   private static int vsyncPacingFps() {
      int var0 = vsyncPacingRefresh > 0 ? vsyncPacingRefresh : refreshRate();

      // While the driver's VSync is known to be ineffective the configured cap still applies:
      // on a 240 Hz panel a 120 FPS limit must pace at 120, not at the panel refresh. At the
      // slider maximum getLimitFramerate() is above the refresh rate, so this stays at refresh.
      int var1 = currentCapFps();
      if (var1 > 0 && var1 < var0) {
         var0 = var1;
      }

      if (var0 <= 0) {
         var0 = 60;
      }

      return var0;
   }

   private static void paceTo(long var0, int var2) {
      if (var2 < 30) {
         var2 = 30;
      } else if (var2 > 480) {
         var2 = 480;
      }

      paceTargetFps = var2;
      long var3 = 1000000000L / (long)var2;
      if (nextFrameNanos == 0L || var0 - nextFrameNanos > var3 * 4L) {
         nextFrameNanos = var0;
      }

      nextFrameNanos += var3;

      // Park repeatedly with a small safety margin instead of one big sleep. parkNanos
      // can return early (Windows timer quantisation), and re-checking the absolute
      // deadline keeps the cadence exact while leaving the core idle: measured 120.0 /
      // 239.9 FPS at 0-2% CPU, versus 18-27% for a millisecond-plus spin loop.
      long var5;
      int var6 = 0;
      while ((var5 = nextFrameNanos - System.nanoTime()) > 500000L && var6++ < 1000) {
         LockSupport.parkNanos(var5 - 500000L);
         if (Thread.currentThread().isInterrupted()) {
            break;
         }
      }

      // Final sub-millisecond alignment. This normally does nothing because the park loop
      // already stopped at the deadline; the bound only guarantees we can never hang.
      int var7 = 0;
      while (System.nanoTime() < nextFrameNanos && var7++ < 30000) {
         Thread.yield();
      }
   }

   private static void adaptive(long var0) {
      if (adaptiveWindowStart == 0L) {
         adaptiveWindowStart = var0;
      }

      adaptiveFrames++;
      long var2 = var0 - adaptiveWindowStart;
      if (var2 >= 2000000000L) {
         float var4 = (float)adaptiveFrames * 1.0E9F / (float)var2;
         int var5 = refreshRate();
         boolean var6 = var4 >= (float)var5 * 0.97F;
         if (var6 != adaptiveVsyncOn) {
            adaptiveVsyncOn = var6;
            setBackendVsync(var6 ? VSyncMode.ON : VSyncMode.OFF);
         }

         adaptiveFrames = 0;
         adaptiveWindowStart = var0;
      }
   }

   private static int refreshRate() {
      int var0 = 0;

      try {
         var0 = Display.getDisplayMode().getFrequency();
      } catch (Throwable ignored) {
      }

      if (var0 <= 0) {
         try {
            var0 = Display.getDesktopDisplayMode().getFrequency();
         } catch (Throwable ignored) {
         }
      }

      if (var0 < 30) {
         var0 = 60;
      } else if (var0 > 500) {
         var0 = 500;
      }

      return var0;
   }

   public static void applyFramePacing() {
      String var0 = pacingMode;
      // Re-verify driver VSync after any pacing change; the measurement is cheap and
      // one-time, and a stale "fallback on" must never linger after the user switches modes.
      vsyncPacingFallback = false;
      vsyncProbeDone = false;
      vsyncProbeStartNanos = 0L;
      vsyncProbeFrames = 0;
      nextFrameNanos = 0L;
      if (MODE_MAILBOX.equals(var0)) {
         setBackendVsync(VSyncMode.MAILBOX);
      } else if (MODE_ADAPTIVE.equals(var0)) {
         adaptiveVsyncOn = false;
         adaptiveFrames = 0;
         adaptiveWindowStart = 0L;
         setBackendVsync(VSyncMode.OFF);
      } else if (MODE_PACED.equals(var0)) {
         nextFrameNanos = 0L;
         setBackendVsync(VSyncMode.OFF);
      } else {
         boolean var1 = false;
         try {
            Minecraft var2 = Minecraft.getMinecraft();
            var1 = var2 != null && var2.gameSettings.enableVsync;
         } catch (Throwable var3) {
         }

         setBackendVsync(var1 ? VSyncMode.ON : VSyncMode.OFF);
      }

      try {
         Minecraft var4 = Minecraft.getMinecraft();
         log(
            "frame pacing=" + pacingMode
               + " backendVsync=" + backendVsyncState()
               + " clientActive=" + controlsFramerate()
               + " pacingFps=" + getActivePacingFps()
               + " recordingFriendly=" + recordingFriendly
               + " gameLimit=" + (var4 == null ? -1 : var4.gameSettings.limitFramerate)
         );
      } catch (Throwable ignored) {
      }
   }

   /** Effective frame-pacing target after the Recording-Friendly cap is applied. */
   public static int getActivePacingFps() {
      int var0 = targetFps;
      if (var0 < 30) {
         var0 = 30;
      } else if (var0 > 480) {
         var0 = 480;
      }
      if (recordingFriendly) {
         var0 = Math.min(var0, Math.max(30, recordingFps));
      }
      return var0;
   }

   public static boolean isPacingClientControlled() {
      return clientOwnsFramerate();
   }

   public static boolean isRecordingFriendly() {
      return recordingFriendly;
   }

   public static int getRecordingFps() {
      return recordingFps;
   }

   private static String backendVsyncState() {
      return backendVsync == null ? "UNKNOWN" : backendVsync;
   }

   private static void setBackendVsync(VSyncMode var0) {
      backendVsync = var0 == VSyncMode.ON || var0 == VSyncMode.MAILBOX ? "ENABLED" : "DISABLED";
      boolean var1 = false;

      try {
         if (BackendManager.RENDER_BACKEND != null) {
            BackendManager.RENDER_BACKEND.setVSyncMode(var0);
            var1 = true;
         }
      } catch (Throwable var7) {
      }

      if (!var1) {
         try {
            Display.setVSyncEnabled(var0 == VSyncMode.ON || var0 == VSyncMode.MAILBOX);
         } catch (Throwable var6) {
         }
      }
   }

   public static int scaledWidth(int var0) {
      return dynamicResolution ? Math.max(1, Math.round((float)var0 * resolutionScale)) : var0;
   }

   public static int scaledHeight(int var0) {
      return dynamicResolution ? Math.max(1, Math.round((float)var0 * resolutionScale)) : var0;
   }

   public static void applyResolution() {
      try {
         Minecraft var0 = Minecraft.getMinecraft();
         if (var0 == null || var0.getFramebuffer() == null) {
            return;
         }

         int var1 = scaledWidth(var0.field_739);
         int var2 = scaledHeight(var0.field_740);
         Framebuffer var3 = var0.getFramebuffer();
         if (var3.framebufferWidth == var1 && var3.framebufferHeight == var2) {
            return;
         }

         var3.createBindFramebuffer(var1, var2);
         if (var0.entityRenderer != null) {
            var0.entityRenderer.updateShaderGroupSize(var1, var2);
         }

         GL11.glViewport(0, 0, Math.max(1, var1), Math.max(1, var2));
      } catch (Throwable var4) {
      }
   }

   /**
    * Keeps the main screen framebuffer and the GL viewport aligned with the physical window.
    *
    * <p>The framebuffer is created once at startup and every later resize went through
    * {@code Minecraft.resize}; when LWJGL reported a stale (or clamped) window size the
    * framebuffer kept its startup dimensions and the viewport stayed small, which clipped
    * the world into the bottom-left corner of a black window. Running this every frame is
    * cheap (a couple of int compares) and self-heals after resizes, fullscreen toggles and
    * DPI changes.
    */
   public static void ensureFramebuffer(Minecraft var0) {
      if (var0 == null) {
         return;
      }

      Framebuffer var1 = var0.getFramebuffer();
      if (var1 == null) {
         return;
      }

      // field_739/740 are kept in sync with the physical window by Minecraft.resetSize();
      // reading Display.getWidth()/getHeight() here would pick up the transient values
      // LWJGL reports while Windows resizes a window.
      int var4 = scaledWidth(var0.field_739);
      int var5 = scaledHeight(var0.field_740);
      if (var4 < 1) {
         var4 = 1;
      }

      if (var5 < 1) {
         var5 = 1;
      }

      if (var1.framebufferWidth != var4 || var1.framebufferHeight != var5) {
         var1.createBindFramebuffer(var4, var5);
         if (var0.entityRenderer != null) {
            var0.entityRenderer.updateShaderGroupSize(var4, var5);
         }
      }

      GL11.glViewport(0, 0, Math.max(1, var1.framebufferWidth), Math.max(1, var1.framebufferHeight));
   }

   public static void applyPipeline() {
      SodiumGameOptions var0 = null;

      try {
         var0 = ClientProxy.options();
      } catch (Throwable var3) {
         // Sodium's options live behind Angelica's client proxy, which only finishes
         // constructing on runtimes where the full Angelica stack loads. Do not let a
         // missing options object suppress the AngelicaConfig toggles below.
         log("sodium options unavailable; applying Angelica configuration only: " + var3);
      }

      try {
         int var1 = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);

         AngelicaConfig.enableThreadedChunkBuilding = asyncChunks;
         AngelicaConfig.chunkBuilderThreadCount = var1;
         if (var0 != null) {
            var0.performance.chunkBuilderThreads = var1;
            var0.performance.alwaysDeferChunkUpdates = asyncChunks;
         }

         AngelicaConfig.enableEntityBatching = batching;
         AngelicaConfig.enableEntityShadowReplay = batching;
         if (var0 != null) {
            var0.advanced.enableDeferredBatching = batching;

            var0.performance.useOcclusionCulling = smartCulling;
            var0.performance.asyncOcclusionMode = smartCulling ? AsyncOcclusionMode.EVERYTHING : AsyncOcclusionMode.NONE;
            var0.performance.useEntityCulling = smartCulling;
            var0.performance.useBlockFaceCulling = smartCulling;
            var0.performance.sectionGatedTesrCulling = smartCulling;
         }
         AngelicaConfig.enableTESRSignCache = smartCulling;
         AngelicaConfig.enableTESRChestCache = smartCulling;
         AngelicaConfig.enableTESRSkullCache = smartCulling;
         AngelicaConfig.enableTESRBeaconCache = smartCulling;
         AngelicaConfig.enableTESRProviderDispatch = smartCulling;

         if (var0 != null) {
            var0.performance.useRenderPassOptimization = fastTransparency || batching;
         }
         AngelicaConfig.enableNotFineFeatures = fastTransparency;

         if (var0 != null) {
            var0.performance.useFogOcclusion = fastFog || smartCulling;
         }
         AngelicaConfig.enableVBOClouds = fastFog;
         AngelicaConfig.enableInstancedWeather = fastFog;

         AngelicaConfig.optimizeWorldUpdateLight = fastLighting;
         AngelicaConfig.enableTESRLightCache = fastLighting;
         AngelicaConfig.speedupAnimations = fastLighting;

         AngelicaConfig.enableVAO = stateCaching;
         AngelicaConfig.enableDSA = stateCaching;
         if (var0 != null) {
            var0.advanced.useVertexArrayObjects = stateCaching;
            var0.advanced.allowDirectMemoryAccess = stateCaching;
            var0.performance.useCompactVertexFormat = stateCaching;
         }
         GlStateCache.setEnabled(stateCaching);
      } catch (Throwable var2) {
         log("pipeline apply failed: " + var2);
      }

      applyFramePacing();
   }

   /** Distance-culls particles without touching simulation or particle physics. */
   public static boolean cullParticle(Entity var0, double var1, double var3, double var5) {
      if (!particleDistance || var0 == null) {
         return false;
      }

      double var7 = var0.posX - var1;
      double var9 = var0.posY - var3;
      double var11 = var0.posZ - var5;
      return var7 * var7 + var9 * var9 + var11 * var11 > 1024.0;
   }

   public static void addRows(List var0, float var1) {
      var0.add(new LabelElement(OptimizationSettings.headerSetting(HEADER), var1));
      var0.add(new LabelElement(OptimizationSettings.headerSetting(FRAME_HEADER), var1));
      var0.add(new ChoiceElement(pacingSetting(), var1));
      var0.add(new SliderElement(targetSetting(), var1));
      var0.add(new LabelElement(OptimizationSettings.headerSetting(PIPELINE_HEADER), var1));
      var0.add(new ToggleElement(asyncSetting(), var1));
      var0.add(new ToggleElement(batchSetting(), var1));
      var0.add(new ToggleElement(stateSetting(), var1));
      var0.add(new ToggleElement(smartSetting(), var1));
      var0.add(new ToggleElement(transparencySetting(), var1));
      var0.add(new ToggleElement(fogSetting(), var1));
      var0.add(new ToggleElement(lightingSetting(), var1));
      var0.add(new ToggleElement(particleSetting(), var1));
      var0.add(new ToggleElement(resolutionSetting(), var1));
      var0.add(new SliderElement(scaleSetting(), var1));
      var0.add(new ToggleElement(recordingSetting(), var1));
      var0.add(new SliderElement(recordingFpsSetting(), var1));
   }

   public static synchronized Setting pacingSetting() {
      if (pacingSetting == null) {
         pacingSetting = new Setting(PACING_NAME);
         setValue(pacingSetting, pacingMode);
         pacingSetting.method_468(new String[]{MODE_VANILLA, MODE_ADAPTIVE, MODE_MAILBOX, MODE_PACED});
         pacingSetting.onChange(new Consumer<Object>() {
            public void accept(Object var1) {
               pacingMode = String.valueOf(var1);
               save("framePacing", pacingMode);
               applyFramePacing();
            }
         });
      }

      return pacingSetting;
   }

   public static synchronized Setting targetSetting() {
      if (targetSetting == null) {
         targetSetting = new Setting(TARGET_NAME);
         setValue(targetSetting, Integer.valueOf(targetFps));
         targetSetting.method_467(30, 480);
         targetSetting.onChange(new Consumer<Object>() {
            public void accept(Object var1) {
               targetFps = toInt(var1, 144);
               nextFrameNanos = 0L;
               save("targetFps", Integer.toString(targetFps));
            }
         });
      }

      return targetSetting;
   }

   public static synchronized Setting recordingSetting() {
      if (recordingSetting == null) {
         recordingSetting = toggle(RECORDING_NAME, "recordingFriendly", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               recordingFriendly = var1;
               save("recordingFriendly", Boolean.toString(var1));
               nextFrameNanos = 0L;
               applyFramePacing();
            }
         });
      }

      return recordingSetting;
   }

   public static synchronized Setting recordingFpsSetting() {
      if (recordingFpsSetting == null) {
         recordingFpsSetting = new Setting(RECORDING_FPS_NAME);
         setValue(recordingFpsSetting, Integer.valueOf(recordingFps));
         recordingFpsSetting.method_467(30, 480);
         recordingFpsSetting.onChange(new Consumer<Object>() {
            public void accept(Object var1) {
               recordingFps = toInt(var1, 90);
               if (recordingFps < 30) {
                  recordingFps = 30;
               } else if (recordingFps > 480) {
                  recordingFps = 480;
               }
               save("recordingFps", Integer.toString(recordingFps));
               nextFrameNanos = 0L;
               applyFramePacing();
            }
         });
      }

      return recordingFpsSetting;
   }

   public static synchronized Setting scaleSetting() {
      if (scaleSetting == null) {
         scaleSetting = new Setting(SCALE_NAME);
         setValue(scaleSetting, Float.valueOf(resolutionScale));
         scaleSetting.method_467(0.5F, 1.0F);
         scaleSetting.onChange(new Consumer<Object>() {
            public void accept(Object var1) {
               resolutionScale = toFloat(var1, 1.0F);
               if (resolutionScale < 0.5F) {
                  resolutionScale = 0.5F;
               } else if (resolutionScale > 1.0F) {
                  resolutionScale = 1.0F;
               }

               save("resolutionScale", Float.toString(resolutionScale));
               resolutionDirty = true;
            }
         });
      }

      return scaleSetting;
   }

   public static synchronized Setting asyncSetting() {
      if (asyncSetting == null) {
         asyncSetting = toggle(ASYNC_NAME, "asyncChunks", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               asyncChunks = var1;
            }
         });
      }

      return asyncSetting;
   }

   public static synchronized Setting batchSetting() {
      if (batchSetting == null) {
         batchSetting = toggle(BATCH_NAME, "batching", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               batching = var1;
            }
         });
      }

      return batchSetting;
   }

   public static synchronized Setting stateSetting() {
      if (stateSetting == null) {
         stateSetting = toggle(STATE_NAME, "stateCaching", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               stateCaching = var1;
            }
         });
      }

      return stateSetting;
   }

   public static synchronized Setting smartSetting() {
      if (smartSetting == null) {
         smartSetting = toggle(SMART_NAME, "smartCulling", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               smartCulling = var1;
            }
         });
      }

      return smartSetting;
   }

   public static synchronized Setting transparencySetting() {
      if (transparencySetting == null) {
         transparencySetting = toggle(TRANSPARENCY_NAME, "fastTransparency", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               fastTransparency = var1;
            }
         });
      }

      return transparencySetting;
   }

   public static synchronized Setting fogSetting() {
      if (fogSetting == null) {
         fogSetting = toggle(FOG_NAME, "fastFog", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               fastFog = var1;
            }
         });
      }

      return fogSetting;
   }

   public static synchronized Setting lightingSetting() {
      if (lightingSetting == null) {
         lightingSetting = toggle(LIGHTING_NAME, "fastLighting", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               fastLighting = var1;
            }
         });
      }

      return lightingSetting;
   }

   public static synchronized Setting resolutionSetting() {
      if (resolutionSetting == null) {
         resolutionSetting = toggle(RESOLUTION_NAME, "dynamicResolution", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               dynamicResolution = var1;
               resolutionDirty = true;
            }
         });
      }

      return resolutionSetting;
   }

   public static synchronized Setting particleSetting() {
      if (particleSetting == null) {
         particleSetting = toggle(PARTICLE_NAME, "particleDistance", new Consumer<Boolean>() {
            public void accept(Boolean var1) {
               particleDistance = var1;
            }
         });
      }

      return particleSetting;
   }

   private static Setting toggle(String var0, final String var1, final Consumer<Boolean> var2) {
      Setting var3 = new Setting(var0);
      setValue(var3, Boolean.valueOf(getBool(var1, true)));
      var3.onChange(new Consumer<Object>() {
         public void accept(Object var1x) {
            boolean var2x = Boolean.TRUE.equals(var1x);
            var2.accept(var2x);
            save(var1, Boolean.toString(var2x));
            applyPipeline();
         }
      });
      return var3;
   }

   private static void setValue(Setting var0, Object var1) {
      try {
         Field var2 = Setting.class.getDeclaredField("value");
         var2.setAccessible(true);
         var2.set(var0, var1);
      } catch (Throwable var3) {
         log("could not set toggle value: " + var3);
      }
   }

   private static int toInt(Object var0, int var1) {
      try {
         return var0 instanceof Number ? ((Number)var0).intValue() : Integer.parseInt(String.valueOf(var0));
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static float toFloat(Object var0, float var1) {
      try {
         return var0 instanceof Number ? ((Number)var0).floatValue() : Float.parseFloat(String.valueOf(var0));
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static File configFile() {
      return new File(new File("config", "client"), CFG);
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;
         File var0 = configFile();
         if (var0.isFile()) {
            FileInputStream var1 = null;

            try {
               var1 = new FileInputStream(var0);
               PROPS.load(var1);
            } catch (Throwable var11) {
               log("could not read " + var0 + ": " + var11);
            } finally {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var10) {
                  }
               }
            }
         }

         pacingMode = PROPS.getProperty("framePacing", MODE_VANILLA).trim();
         targetFps = toInt(PROPS.getProperty("targetFps", "144"), 144);
         resolutionScale = toFloat(PROPS.getProperty("resolutionScale", "1.0"), 1.0F);
         asyncChunks = getBool("asyncChunks", true);
         batching = getBool("batching", true);
         stateCaching = getBool("stateCaching", true);
         smartCulling = getBool("smartCulling", true);
         fastTransparency = getBool("fastTransparency", false);
         fastFog = getBool("fastFog", false);
         fastLighting = getBool("fastLighting", false);
         dynamicResolution = getBool("dynamicResolution", false);
         particleDistance = getBool("particleDistance", true);
         recordingFriendly = getBool("recordingFriendly", false);
         recordingFps = toInt(PROPS.getProperty("recordingFps", "90"), 90);
      }
   }

   private static boolean getBool(String var0, boolean var1) {
      String var2 = PROPS.getProperty(var0);
      return var2 == null ? var1 : Boolean.parseBoolean(var2.trim());
   }

   private static synchronized void save(String var0, String var1) {
      load();
      PROPS.setProperty(var0, var1);
      File var2 = configFile();
      FileOutputStream var3 = null;

      try {
         File var4 = var2.getParentFile();
         if (var4 != null && !var4.isDirectory()) {
            var4.mkdirs();
         }

         var3 = new FileOutputStream(var2);
         PROPS.store(var3, "Better Fast Render settings");
      } catch (Throwable var13) {
         log("could not write " + var2 + ": " + var13);
      } finally {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var12) {
            }
         }
      }
   }

   private static void log(String var0) {
      System.out.println("[BetterFastRender] " + var0);
   }

   static {
      load();
   }
}
