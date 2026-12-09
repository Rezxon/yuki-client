package com.cheatbreaker.client.custom;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.gtnewhorizons.angelica.config.RenderBackendChoice;
import com.gtnewhorizons.angelica.config.SdlGpuDriver;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Read-only view of the Angelica renderer state plus the two opt-in mutators
 * used by the in-game settings UI. The launcher owns the actual selection
 * (system properties + config file); this class must never pretend Vulkan is
 * active until the SDL GPU backend owns a real device and presentation window.
 */
public final class AngelicaRendererIntegration {
   public static final String RESTART_FLAG_PROP = "yuki.renderer.restartRequired";

   public static final String ENABLE_PROP = "angelica.sdlgpu.enable";
   public static final String DRIVER_PROP = "angelica.sdlgpu.driver";
   public static final String PRESENTER_DISABLED_PROP = "angelica.sdlgpu.disablePresenterThread";

   private static final String GATE_CLASS = "com.gtnewhorizons.angelica.sdlgpu.SDLGPUGate";
   private static final String BACKEND_MANAGER_CLASS = "com.gtnewhorizons.angelica.glsm.backend.BackendManager";
   private static final String SDL_BACKEND_CLASS = "com.gtnewhorizons.angelica.sdlgpu.SDLGPURenderBackend";

   private static String lastFallbackReason = "";
   private static boolean fallbackActivated = false;
   private static boolean postInitLogged = false;
   private static boolean backendInitialized = false;
   private static String cachedGpuName = null;

   private AngelicaRendererIntegration() {}

   public enum RendererState {
      OPENGL_SELECTED("OpenGL selected"),
      VULKAN_SELECTED("Vulkan selected"),
      VULKAN_INITIALIZING("Vulkan initializing"),
      VULKAN_ACTIVE("Vulkan active"),
      VULKAN_FAILED("Vulkan failed"),
      VULKAN_UNSUPPORTED("Vulkan unsupported");

      private final String label;

      RendererState(String label) {
         this.label = label;
      }

      public String getLabel() {
         return this.label;
      }
   }

   public static boolean isAngelicaPresent() {
      try {
         Class.forName("com.gtnewhorizons.angelica.config.AngelicaConfig");
         return true;
      } catch (Throwable t) {
         return false;
      }
   }

   // ------------------------------------------------------------------
   // SDL GPU gate / device reflection
   // ------------------------------------------------------------------

   /**
    * Bring up SDL video before any LWJGL3ify Display call can check SDL state.
    * LWJGL3ify's Display.create() calls this itself, but GameSettings reads
    * options and touches Display.setVSyncEnabled() first. The call is a no-op
    * on the LWJGL2/OpenGL path because org.lwjglx.Sys is absent there.
    */
   public static void initializeSdlVideo() throws Throwable {
      Class<?> sys = Class.forName("org.lwjglx.Sys");
      sys.getMethod("initialize").invoke(null);
   }

   /**
    * Angelica's normal Forge mixin calls GLStateManager.initialize() after the
    * window exists. This non-Forge launcher does not load that mixin, so the
    * one-time GLSM init must be performed explicitly. It selects the
    * already-engaged SDL backend, creates its presenter, and initializes the
    * DSA/capability state that OptiFine's texture setup expects.
    */
   public static void bootstrapFirstFrame() {
      frameHook("bootstrapFirstFrame");
   }

   public static void frameEnd() {
      frameHook("frameEnd");
   }

   public static void frameBegin() {
      frameHook("frameBegin");
   }

   public static void shutdownFrameHooks() {
      frameHook("shutdown");
   }

   private static void frameHook(String name) {
      if (!isSdlGpuRequested()) return;
      try {
         Class.forName("com.gtnewhorizons.angelica.glsm.hooks.FrameHooks")
            .getMethod(name).invoke(null);
      } catch (Throwable t) {
         throw new IllegalStateException("Angelica frame hook " + name + " failed", t);
      }
   }

   /**
    * Called once after SDL GPU has claimed the window.
    */
   public static synchronized void initializeSelectedBackend() throws Throwable {
      if (backendInitialized) return;

      Class<?> glsm = Class.forName("com.gtnewhorizons.angelica.glsm.GLStateManager");
      Method setDrawable = null;
      for (Method method : glsm.getMethods()) {
         if ("setDrawableGL".equals(method.getName()) && method.getParameterTypes().length == 1) {
            setDrawable = method;
            break;
         }
      }
      if (setDrawable == null) throw new NoSuchMethodException("GLStateManager.setDrawableGL");
      setDrawable.invoke(null, Display.getDrawable());
      gateCall("ensureDrawableInstalled");

      Class<?> configClass = Class.forName("com.gtnewhorizons.angelica.glsm.hooks.GLSMInitConfig");
      Object builder = configClass.getMethod("builder").invoke(null);
      boolean dsaEnabled = true;
      try {
         Field dsaField = Class.forName("com.gtnewhorizons.angelica.config.AngelicaConfig").getField("enableDSA");
         Object value = dsaField.get(null);
         if (value instanceof Boolean) dsaEnabled = ((Boolean) value).booleanValue();
      } catch (Throwable ignored) {
      }
      builder = builder.getClass().getMethod("enableDSA", boolean.class).invoke(builder, Boolean.valueOf(dsaEnabled));
      Object config = builder.getClass().getMethod("build").invoke(builder);
      glsm.getMethod("initialize", configClass).invoke(null, config);

      backendInitialized = true;
   }

   private static Object gateCall(String method) {
      try {
         Class<?> gate = Class.forName(GATE_CLASS);
         return gate.getMethod(method).invoke(null);
      } catch (Throwable t) {
         return null;
      }
   }

   private static boolean gateBool(String method) {
      Object v = gateCall(method);
      return v instanceof Boolean && ((Boolean) v).booleanValue();
   }

   private static String gateString(String method) {
      Object v = gateCall(method);
      return v == null ? "" : String.valueOf(v);
   }

   public static boolean isSdlGpuEngaged() {
      return gateBool("isEngaged");
   }

   public static boolean isSdlGpuDeviceReady() {
      return gateBool("isDeviceReady");
   }

   public static boolean isSdlGpuAvailable() {
      return gateBool("isSDLGPUAvailable");
   }

   /** True when Angelica's BackendManager actually selected SDLGPURenderBackend. */
   public static boolean isSdlGpuActive() {
      return gateBool("isActive");
   }

   public static String missingSdlRequirement() {
      return gateString("missingRequirement");
   }

   public static String getInitFailureDetail() {
      try {
         Class<?> gate = Class.forName(GATE_CLASS);
         Field f = gate.getDeclaredField("initFailure");
         f.setAccessible(true);
         Object t = f.get(null);
         if (t instanceof Throwable) {
            Throwable th = (Throwable) t;
            String msg = th.getMessage();
            return th.getClass().getName() + (msg == null || msg.isEmpty() ? "" : ": " + msg);
         }
      } catch (Throwable ignored) {}
      return "";
   }

   public static String getSdlError() {
      try {
         Class<?> sdl = Class.forName("org.lwjgl.sdl.SDL_Error");
         Object err = sdl.getMethod("SDL_GetError").invoke(null);
         return err == null ? "" : String.valueOf(err).trim();
      } catch (Throwable ignored) {}
      return "";
   }

   public static String getAvailableSdlGpuDrivers() {
      try {
         Class<?> sdl = Class.forName("org.lwjgl.sdl.SDL_GPUDevice");
         Object n = sdl.getMethod("SDL_GetNumGPUDrivers").invoke(null);
         int count = (n instanceof Integer) ? ((Integer) n).intValue() : -1;
         if (count < 0) return "";
         StringBuilder sb = new StringBuilder();
         for (int i = 0; i < count; i++) {
            Object name = sdl.getMethod("SDL_GetGPUDriver", int.class).invoke(null, Integer.valueOf(i));
            if (name == null) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(String.valueOf(name));
         }
         return sb.toString();
      } catch (Throwable ignored) {}
      return "";
   }

   public static String getVulkanLoaderStatus() {
      try {
         System.loadLibrary("vulkan-1");
         return "vulkan-1.dll loadable";
      } catch (Throwable t) {
         String msg = t.getMessage();
         return "vulkan-1.dll not loadable" + (msg == null ? "" : ": " + msg);
      }
   }

   private static Object sdlDevice() {
      return gateCall("device");
   }

   private static long invokeLong(Object target, String method) {
      if (target == null) return 0L;
      try {
         Object v = target.getClass().getMethod(method).invoke(target);
         return v instanceof Number ? ((Number) v).longValue() : 0L;
      } catch (Throwable t) {
         return 0L;
      }
   }

   private static int invokeInt(Object target, String method) {
      if (target == null) return 0;
      try {
         Object v = target.getClass().getMethod(method).invoke(target);
         return v instanceof Number ? ((Number) v).intValue() : 0;
      } catch (Throwable t) {
         return 0;
      }
   }

   private static String invokeString(Object target, String method) {
      if (target == null) return "";
      try {
         Object v = target.getClass().getMethod(method).invoke(target);
         return v == null ? "" : String.valueOf(v);
      } catch (Throwable t) {
         return "";
      }
   }

   public static long getSdlDeviceHandle() {
      return invokeLong(sdlDevice(), "getDevice");
   }

   public static long getClaimedWindow() {
      return invokeLong(sdlDevice(), "getClaimedWindow");
   }

   public static String getSdlDeviceName() {
      return invokeString(sdlDevice(), "getDeviceName");
   }

   public static String getSdlDriverVersion() {
      return invokeString(sdlDevice(), "getDriverVersion");
   }

   public static String getSdlDriverInfo() {
      return invokeString(sdlDevice(), "getDriverInfo");
   }

   public static int getSwapchainFormat() {
      return invokeInt(sdlDevice(), "getSwapchainTextureFormat");
   }

   public static boolean isPresenterDisabled() {
      return Boolean.getBoolean(PRESENTER_DISABLED_PROP);
   }

   /** The presenter is private on SDLGPURenderBackend; reflect it without touching GL. */
   public static boolean hasPresenter() {
      try {
         Class<?> bm = Class.forName(BACKEND_MANAGER_CLASS);
         Field backendField = bm.getDeclaredField("RENDER_BACKEND");
         backendField.setAccessible(true);
         Object backend = backendField.get(null);
         if (backend == null) return false;
         Field presenterField = backend.getClass().getDeclaredField("presenter");
         presenterField.setAccessible(true);
         return presenterField.get(backend) != null;
      } catch (Throwable t) {
         return false;
      }
   }

   public static String getBackendClassName() {
      try {
         Class<?> bm = Class.forName(BACKEND_MANAGER_CLASS);
         Field backendField = bm.getDeclaredField("RENDER_BACKEND");
         backendField.setAccessible(true);
         Object backend = backendField.get(null);
         return backend == null ? "(none)" : backend.getClass().getName();
      } catch (Throwable t) {
         return "(unknown)";
      }
   }

   public static boolean isDisplayCreated() {
      try {
         return Display.isCreated();
      } catch (Throwable t) {
         return false;
      }
   }

   /**
    * LWJGL3ify's Display.setVSyncEnabled() requires an OpenGL context. Under
    * SDL GPU there is no OpenGL context and Angelica owns presentation/VSync,
    * so every legacy VSync call must be a no-op on that path.
    */
   public static void setVSyncEnabledIfOpenGL(boolean enabled) {
      if (isSdlGpuRequested()) return;
      Display.setVSyncEnabled(enabled);
   }

   // ------------------------------------------------------------------
   // Requested state
   // ------------------------------------------------------------------

   /**
    * Angelica's BackendOptions prefers the system-property override and only then
    * uses the latched config. Mirror that order exactly; a stale config must not
    * make the client report a different request than the engine acted on.
    */
   public static boolean isSdlGpuRequested() {
      String prop = System.getProperty(ENABLE_PROP);
      if (prop != null && !prop.trim().isEmpty()) {
         return Boolean.parseBoolean(prop.trim());
      }
      if (!isAngelicaPresent()) return false;
      try {
         return AngelicaConfig.sdlGpuConfigured();
      } catch (Throwable t) {
         return false;
      }
   }

   public static String getRequestSource() {
      String prop = System.getProperty(ENABLE_PROP);
      if (prop != null && !prop.trim().isEmpty()) return "system property";
      return isAngelicaPresent() ? "config" : "angelica missing";
   }

   public static String getEffectiveDriverName() {
      String prop = System.getProperty(DRIVER_PROP);
      if (prop != null && !prop.trim().isEmpty()) return prop.trim();
      try {
         String name = AngelicaConfig.sdlGpuDriverName();
         if (name != null && !name.trim().isEmpty()) return name.trim();
         SdlGpuDriver d = AngelicaConfig.sdlGpuDriver;
         return d == null ? "AUTO" : d.name();
      } catch (Throwable t) {
         return "AUTO";
      }
   }

   public static String getRequestedRendererName() {
      if (!isAngelicaPresent()) return isSdlGpuRequested() ? "SDL GPU (Angelica missing)" : "OpenGL";
      if (!isSdlGpuRequested()) return "OpenGL";
      return "SDL GPU/" + getEffectiveDriverName().toUpperCase();
   }

   // ------------------------------------------------------------------
   // Runtime state
   // ------------------------------------------------------------------

   /**
    * Strongest runtime evidence available from outside Angelica:
    * backend selected + engaged + device ready + no init failure + a real
    * device handle + a claimed presentation window (+ presenter unless the
    * presenter thread was explicitly disabled).
    */
   public static boolean isVulkanPresentationActive() {
      if (!isSdlGpuRequested() || !isAngelicaPresent()) return false;
      if (!isSdlGpuAvailable()) return false;
      if (!isSdlGpuActive()) return false;
      if (!isSdlGpuEngaged()) return false;
      if (!isSdlGpuDeviceReady()) return false;
      if (!getInitFailureDetail().isEmpty()) return false;
      if (getSdlDeviceHandle() == 0L) return false;
      if (getClaimedWindow() == 0L) return false;
      if (!isPresenterDisabled() && !hasPresenter()) return false;
      return true;
   }

   public static RendererState getRendererState() {
      if (!isSdlGpuRequested()) return RendererState.OPENGL_SELECTED;
      if (!isAngelicaPresent()) return RendererState.VULKAN_UNSUPPORTED;
      String missing = missingSdlRequirement();
      if (missing != null && !missing.trim().isEmpty()) return RendererState.VULKAN_UNSUPPORTED;
      if (!isSdlGpuAvailable()) return RendererState.VULKAN_UNSUPPORTED;
      if (isVulkanPresentationActive()) return RendererState.VULKAN_ACTIVE;
      if (!getInitFailureDetail().isEmpty()) return RendererState.VULKAN_FAILED;
      if (isSdlGpuDeviceReady() && isDisplayCreated() && !isSdlGpuEngaged()) return RendererState.VULKAN_FAILED;
      if (isSdlGpuDeviceReady() || isSdlGpuEngaged() || isSdlGpuActive()) return RendererState.VULKAN_INITIALIZING;
      return RendererState.VULKAN_SELECTED;
   }

   public static String getActiveRendererName() {
      RendererState state = getRendererState();
      if (state == RendererState.VULKAN_ACTIVE) {
         String driver = getEffectiveDriverName();
         String up = driver == null ? "" : driver.toUpperCase();
         if (up.contains("VULKAN")) return "Vulkan (SDL GPU)";
         if (up.contains("D3D12") || up.contains("DIRECT3D")) return "Direct3D 12 (SDL GPU)";
         if (up.contains("METAL")) return "Metal (SDL GPU)";
         return driver + " (SDL GPU)";
      }
      if (state == RendererState.OPENGL_SELECTED) return "OpenGL";
      String backend = getBackendClassName();
      if (backend.contains("SDLGPU")) return "SDL GPU (not presenting)";
      if (state == RendererState.VULKAN_FAILED) return "OpenGL (Vulkan failed)";
      return "OpenGL (Vulkan requested, not active)";
   }

   public static boolean isExperimentalRendererActive() {
      return getRendererState() == RendererState.VULKAN_ACTIVE;
   }

   public static boolean isFallbackActivated() {
      if (fallbackActivated) return true;
      if (!isSdlGpuRequested()) return false;
      RendererState state = getRendererState();
      if (state == RendererState.VULKAN_ACTIVE) return false;
      if (state == RendererState.VULKAN_FAILED) return true;
      // The device was probed but the SDL window never took over: the game is
      // already running on the OpenGL backend.
      return isSdlGpuDeviceReady() && isDisplayCreated() && !isSdlGpuEngaged();
   }

   public static String getFallbackReason() {
      if (lastFallbackReason != null && !lastFallbackReason.isEmpty()) return lastFallbackReason;
      if (!isSdlGpuRequested()) return "";
      RendererState state = getRendererState();
      if (state == RendererState.VULKAN_ACTIVE) return "";

      StringBuilder b = new StringBuilder();
      String missing = missingSdlRequirement();
      String initFail = getInitFailureDetail();
      String sdlErr = getSdlError();
      String drivers = getAvailableSdlGpuDrivers();
      if (missing != null && !missing.trim().isEmpty()) append(b, missing);
      if (initFail != null && !initFail.trim().isEmpty()) append(b, initFail);
      if (sdlErr != null && !sdlErr.trim().isEmpty()) append(b, "SDL_GetError: " + sdlErr);
      if (state == RendererState.VULKAN_UNSUPPORTED && b.length() == 0) append(b, "SDL GPU is not available on this SDL/LWJGL build");
      if (state == RendererState.VULKAN_SELECTED && b.length() == 0) append(b, "SDL GPU requested; waiting for device probe");
      if (state == RendererState.VULKAN_INITIALIZING && b.length() == 0) append(b, "SDL GPU device is initializing");
      if (state == RendererState.VULKAN_FAILED && b.length() == 0) {
         if (isDisplayCreated() && !isSdlGpuEngaged()) append(b, "display was created with OpenGL; SDL GPU never took the window");
         else if (!isSdlGpuActive()) append(b, "SDL GPU backend was not selected by BackendManager");
         else if (!hasPresenter() && !isPresenterDisabled()) append(b, "SDL presenter was not created");
         else append(b, "SDL GPU presentation path did not initialize");
      }
      if (b.length() == 0) append(b, "Vulkan requested but not active");
      if (drivers != null && !drivers.trim().isEmpty()) append(b, "Drivers: " + drivers);
      return b.toString();
   }

   private static void append(StringBuilder b, String s) {
      if (s == null || s.trim().isEmpty()) return;
      if (b.length() > 0) b.append(" | ");
      b.append(s);
   }

   private static String getInitFailureMessage() {
      return getInitFailureDetail();
   }

   public static void markFallback(String reason) {
      fallbackActivated = true;
      lastFallbackReason = reason == null ? "" : reason;
      System.err.println("[YukiRenderer] Vulkan/SDL GPU fallback to OpenGL: " + lastFallbackReason);
   }

   public static String getGpuName() {
      if (cachedGpuName != null) return cachedGpuName;
      if (!isDisplayCreated()) return "Pending (window not created)";
      try {
         String renderer = GL11.glGetString(GL11.GL_RENDERER);
         String vendor = GL11.glGetString(GL11.GL_VENDOR);
         if (renderer == null) renderer = "Unknown GPU";
         if (vendor == null || vendor.trim().isEmpty()) {
            cachedGpuName = renderer;
            return cachedGpuName;
         }
         cachedGpuName = renderer.toLowerCase().contains(vendor.toLowerCase()) ? renderer : vendor + " " + renderer;
         return cachedGpuName;
      } catch (Throwable t) {
         return "Unknown GPU";
      }
   }

   public static String getInitStatus() {
      RendererState state = getRendererState();
      if (state == RendererState.VULKAN_FAILED) return state.getLabel() + ": " + truncate(getFallbackReason(), 90);
      if (state == RendererState.VULKAN_UNSUPPORTED) return state.getLabel() + ": " + truncate(getFallbackReason(), 90);
      return state.getLabel();
   }

   private static String truncate(String s, int max) {
      if (s == null) return "";
      if (s.length() <= max) return s;
      return s.substring(0, Math.max(0, max - 3)) + "...";
   }

   public static boolean isRestartRequired() {
      return "true".equals(System.getProperty(RESTART_FLAG_PROP));
   }

   public static boolean isSdlGpuConfigured() {
      return isSdlGpuRequested();
   }

   private static String displayState() {
      try {
         return Display.isCreated() ? (Display.getWidth() + "x" + Display.getHeight()) : "not created";
      } catch (Throwable t) {
         return "unknown";
      }
   }

   private static String oneLineStatus() {
      Object dev = sdlDevice();
      return "state=" + getRendererState().getLabel()
         + " requested=" + getRequestedRendererName()
         + " source=" + getRequestSource()
         + " active=" + getActiveRendererName()
         + " backend=" + getBackendClassName()
         + " gpu=" + getGpuName()
         + " display=" + displayState()
         + " deviceReady=" + isSdlGpuDeviceReady()
         + " engaged=" + isSdlGpuEngaged()
         + " gateActive=" + isSdlGpuActive()
         + " device=" + getSdlDeviceHandle()
         + " window=" + getClaimedWindow()
         + " presenter=" + (hasPresenter() ? "yes" : "no")
         + " presenterDisabled=" + isPresenterDisabled()
         + " sdlDevice=" + invokeString(dev, "getDeviceName")
         + " driver=" + invokeString(dev, "getDriverVersion")
         + " swapchainFormat=" + getSwapchainFormat()
         + " initFailure=" + (getInitFailureDetail().isEmpty() ? "(none)" : getInitFailureDetail());
   }

   public static String getDiagnosticReport() {
      StringBuilder sb = new StringBuilder();
      sb.append("Angelica present: ").append(isAngelicaPresent()).append('\n');
      sb.append("Requested: ").append(getRequestedRendererName()).append('\n');
      sb.append("Request source: ").append(getRequestSource()).append('\n');
      sb.append("State: ").append(getRendererState().getLabel()).append('\n');
      sb.append("Active: ").append(getActiveRendererName()).append('\n');
      sb.append("GPU: ").append(getGpuName()).append('\n');
      sb.append("Status: ").append(getInitStatus()).append('\n');
      sb.append("Fallback: ").append(isFallbackActivated()).append('\n');
      sb.append("Fallback reason: ").append(getFallbackReason()).append('\n');
      sb.append("Init failure: ").append(getInitFailureDetail()).append('\n');
      sb.append("Missing requirement: ").append(missingSdlRequirement()).append('\n');
      sb.append("SDL_GPU available: ").append(isSdlGpuAvailable()).append('\n');
      sb.append("SDL_GPU backend selected: ").append(isSdlGpuActive()).append('\n');
      sb.append("SDL_GPU engaged: ").append(isSdlGpuEngaged()).append('\n');
      sb.append("SDL_GPU device ready: ").append(isSdlGpuDeviceReady()).append('\n');
      sb.append("SDL device handle: ").append(getSdlDeviceHandle()).append('\n');
      sb.append("SDL device name: ").append(getSdlDeviceName()).append('\n');
      sb.append("SDL driver version: ").append(getSdlDriverVersion()).append('\n');
      sb.append("SDL driver info: ").append(getSdlDriverInfo()).append('\n');
      sb.append("Claimed window: ").append(getClaimedWindow()).append('\n');
      sb.append("Swapchain format: ").append(getSwapchainFormat()).append('\n');
      sb.append("Presenter: ").append(hasPresenter()).append('\n');
      sb.append("Presenter disabled: ").append(isPresenterDisabled()).append('\n');
      sb.append("Backend class: ").append(getBackendClassName()).append('\n');
      sb.append("SDL error: ").append(getSdlError()).append('\n');
      sb.append("SDL GPU drivers: ").append(getAvailableSdlGpuDrivers()).append('\n');
      sb.append("Vulkan loader: ").append(getVulkanLoaderStatus()).append('\n');
      sb.append("Restart required: ").append(isRestartRequired()).append('\n');
      try {
         sb.append("Angelica renderBackend: ").append(AngelicaConfig.renderBackend).append('\n');
         sb.append("Angelica sdlGpuDriver: ").append(AngelicaConfig.sdlGpuDriver).append('\n');
         sb.append("sdlGpuConfigured: ").append(AngelicaConfig.sdlGpuConfigured()).append('\n');
      } catch (Throwable ignored) {}
      return sb.toString();
   }

   // ------------------------------------------------------------------
   // Opt-in mutators (launcher is authoritative; these are for the UI)
   // ------------------------------------------------------------------

   public static void requestVulkanRenderer() {
      if (!isAngelicaPresent()) return;
      try {
         boolean changed = false;
         if (AngelicaConfig.renderBackend != RenderBackendChoice.SDL_GPU) {
            AngelicaConfig.renderBackend = RenderBackendChoice.SDL_GPU;
            changed = true;
         }
         if (AngelicaConfig.sdlGpuDriver != SdlGpuDriver.VULKAN) {
            AngelicaConfig.sdlGpuDriver = SdlGpuDriver.VULKAN;
            changed = true;
         }
         System.setProperty(ENABLE_PROP, "true");
         System.setProperty(DRIVER_PROP, "vulkan");
         try {
            ConfigurationManager.save(AngelicaConfig.class);
         } catch (Throwable t) {
            System.err.println("[YukiRenderer] Failed to save Angelica renderer config: " + t);
         }
         if (changed || !isSdlGpuEngaged()) {
            System.setProperty(RESTART_FLAG_PROP, "true");
            System.out.println("[YukiRenderer] Requested Angelica SDL_GPU/VULKAN. Restart required for backend switch.");
         }
      } catch (Throwable t) {
         System.err.println("[YukiRenderer] Failed to request Vulkan renderer: " + t);
      }
   }

   public static void requestOpenGLRenderer() {
      if (!isAngelicaPresent()) return;
      try {
         boolean changed = false;
         if (AngelicaConfig.renderBackend != RenderBackendChoice.OPENGL) {
            AngelicaConfig.renderBackend = RenderBackendChoice.OPENGL;
            changed = true;
         }
         System.setProperty(ENABLE_PROP, "false");
         try {
            ConfigurationManager.save(AngelicaConfig.class);
         } catch (Throwable t) {
            System.err.println("[YukiRenderer] Failed to save Angelica renderer config: " + t);
         }
         if (changed || isSdlGpuEngaged()) {
            System.setProperty(RESTART_FLAG_PROP, "true");
         }
      } catch (Throwable t) {
         System.err.println("[YukiRenderer] Failed to request OpenGL renderer: " + t);
      }
   }

   // ------------------------------------------------------------------
   // Logging
   // ------------------------------------------------------------------

   public static void logStartupStatus() {
      try {
         if (!isAngelicaPresent()) {
            System.out.println("[YukiRenderer] Angelica not present; OpenGL mode. requested=" + getRequestedRendererName());
            return;
         }
         System.out.println("[YukiRenderer] startup " + oneLineStatus());
         String reason = getFallbackReason();
         if (!reason.isEmpty() && getRendererState() != RendererState.VULKAN_ACTIVE) {
            System.err.println("[YukiRenderer] renderer detail: " + reason);
         }
         String missing = missingSdlRequirement();
         if (missing != null && !missing.trim().isEmpty()) System.err.println("[YukiRenderer] SDL GPU requirement: " + missing);
         String drivers = getAvailableSdlGpuDrivers();
         if (drivers != null && !drivers.trim().isEmpty()) System.out.println("[YukiRenderer] SDL GPU drivers: " + drivers);
         System.out.println("[YukiRenderer] Vulkan loader: " + getVulkanLoaderStatus());
      } catch (Throwable t) {
         System.err.println("[YukiRenderer] Status log failed: " + t);
      }
   }

   /**
    * Log only after every presentation requirement has been proven. This is
    * called immediately after window creation/backend init, before any UI can
    * display a renderer name.
    */
   public static void logPresentationConfirmed() {
      if (!isVulkanPresentationActive()) return;
      try {
         System.out.println("[YukiRenderer] Vulkan presentation active " + oneLineStatus());
      } catch (Throwable t) {
         System.err.println("[YukiRenderer] Presentation status log failed: " + t);
      }
   }

   /**
    * Called once from the Client thread after the first rendered frame. This is
    * the earliest point at which the SDL device/swapchain/presenter path has
    * actually been exercised by the game loop.
    */
   public static void logPostInitStatus() {
      if (postInitLogged) return;
      postInitLogged = true;
      try {
         System.out.println("[YukiRenderer] post-init " + oneLineStatus());
         if (getRendererState() == RendererState.VULKAN_ACTIVE) {
            System.out.println("[YukiRenderer] Vulkan presentation confirmed: device=" + getSdlDeviceName()
               + " driver=" + getSdlDriverVersion() + " window=" + getClaimedWindow()
               + " swapchainFormat=" + getSwapchainFormat());
         } else if (isSdlGpuRequested()) {
            System.err.println("[YukiRenderer] Vulkan requested but not presenting: " + getFallbackReason());
         }
      } catch (Throwable t) {
         System.err.println("[YukiRenderer] Post-init status log failed: " + t);
      }
   }
}
