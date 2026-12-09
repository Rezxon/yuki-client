package net.minecraft.client.settings;

import com.cheatbreaker.client.util.ClientRef;
import com.google.common.collect.Maps;
import com.google.common.primitives.Ints;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.src.ClearWater;
import net.minecraft.src.Config;
import net.minecraft.src.CustomColorizer;
import net.minecraft.src.CustomSky;
import net.minecraft.src.DynamicLights;
import net.minecraft.src.NaturalTextures;
import net.minecraft.src.RandomMobs;
import net.minecraft.src.TextureUtils;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class GameSettings {
   private static final Logger logger = LogManager.getLogger();
   private static final Gson gson = new Gson();
   private static final ParameterizedType typeListString = new ParameterizedType() {
      @Override
      public Type[] getActualTypeArguments() {
         return new Type[]{String.class};
      }

      @Override
      public Type getRawType() {
         return List.class;
      }

      @Override
      public Type getOwnerType() {
         return null;
      }
   };
   private static final String[] stringArray = new String[]{
      "options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"
   };
   private static final String[] stringArray2 = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
   private static final String[] stringArray3 = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
   private static final String[] stringArray4 = new String[]{
      "options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"
   };
   private static final String[] stringArray5 = new String[]{
      "options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"
   };
   private static final String[] stringArray6 = new String[]{
      "options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"
   };
   private static final String[] stringArray7 = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
   public float mouseSensitivity = 0.5F;
   public boolean invertMouse;
   public int renderDistanceChunks = -1;
   public boolean viewBobbing = true;
   public boolean anaglyph;
   public boolean advancedOpengl;
   public boolean fboEnable = true;
   public int limitFramerate = 120;
   public boolean fancyGraphics = true;
   public int ambientOcclusion = 2;
   public int ofFogType = 1;
   public float mouseSensitivity_2 = 0.8F;
   public int ofMipmapType = 0;
   public boolean viewBobbing_2 = false;
   public int ofPreloadedChunks = 0;
   public boolean ofOcclusionFancy = false;
   public boolean ofSmoothFps = false;
   public boolean field_197 = Config.isSingleProcessor();
   public boolean field_198 = Config.isSingleProcessor();
   public float ofAoLevel = 1.0F;
   public int field_199 = 0;
   public int ofClouds = 0;
   public float ofCloudsHeight = 0.0F;
   public int field_200 = 0;
   public int field_201 = 0;
   public int ofRain = 0;
   public int field_202 = 0;
   public int ofDroppedItems = 0;
   public int field_203 = 3;
   public int field_204 = 4000;
   public boolean ofLagometer = false;
   public boolean field_205 = false;
   public boolean field_206 = false;
   public boolean field_207 = true;
   public boolean field_208 = true;
   public boolean field_209 = true;
   public boolean field_210 = true;
   public int ofVignette = 0;
   public int ofChunkUpdates = 1;
   public int field_211 = 0;
   public boolean field_212 = false;
   public int ofTime = 0;
   public boolean ofClearWater = false;
   public boolean field_213 = true;
   public boolean field_214 = false;
   public String ofFullscreenMode = "Default";
   public boolean field_215 = true;
   public boolean field_216 = true;
   public boolean field_217 = true;
   public boolean field_218 = true;
   public boolean field_219 = true;
   public boolean field_220 = true;
   public boolean field_221 = true;
   public int field_222 = 2;
   public boolean field_223 = false;
   public boolean ofFastMath = false;
   public boolean field_224 = false;
   public int field_225 = 2;
   public boolean field_226 = true;
   public int field_227 = 3;
   public int field_228 = 0;
   public int field_229 = 0;
   public boolean field_230 = true;
   public boolean field_231 = true;
   public boolean field_232 = true;
   public boolean field_233 = true;
   public boolean field_234 = true;
   public boolean field_235 = true;
   public boolean field_236 = true;
   public boolean field_237 = true;
   public boolean field_238 = true;
   public boolean field_239 = true;
   public boolean field_240 = true;
   public boolean field_241 = true;
   public boolean field_242 = true;
   public boolean field_243 = true;
   public boolean field_244 = true;
   public static final int field_245 = 0;
   public static final int field_246 = 1;
   public static final int field_247 = 2;
   public static final int field_248 = 3;
   public static final int field_249 = 0;
   public static final int field_250 = 1;
   public static final int field_251 = 2;
   public static final int field_252 = 0;
   public static final int field_253 = 1;
   public static final int field_254 = 2;
   public static final String DEFAULT_STR = "Default";
   public KeyBinding ofKeyBindZoom;
   public File optionsFileOF;
   public boolean clouds = true;
   public List resourcePacks = new ArrayList();
   public EntityPlayer.EnumChatVisibility chatVisibility = EntityPlayer.EnumChatVisibility.FULL;
   public boolean chatColours = true;
   public boolean field_255 = true;
   public boolean field_256 = true;
   public float chatOpacity = 1.0F;
   public boolean snooperEnabled = true;
   public boolean fullScreen;
   public boolean enableVsync = true;
   private static boolean vsyncWarningLogged;
   public boolean hideServerAddress;
   public boolean advancedItemTooltips;
   public boolean pauseOnLostFocus = true;
   public boolean showCape = true;
   public boolean touchscreen;
   public int field_257;
   public int field_258;
   public boolean heldItemTooltips = true;
   public float chatScale = 1.0F;
   public float chatWidth = 1.0F;
   public float field_259 = 0.44366196F;
   public float field_260 = 1.0F;
   public boolean showInventoryAchievementHint = true;
   public int mipmapLevels = 4;
   public int anisotropicFiltering = 1;
   private Map mapSoundLevels = Maps.newEnumMap(SoundCategory.class);
   public float field_261 = 0.5F;
   public float field_262 = 1.0F;
   public float field_263 = 1.0F;
   public float field_264 = 0.5412844F;
   public float field_265 = 0.31690142F;
   public int field_266 = 1;
   public boolean streamSendMetadata = true;
   public String streamPreferredServer = "";
   public int field_267 = 0;
   public int field_268 = 0;
   public int field_269 = 0;
   public KeyBinding keyBinding = new KeyBinding("key.forward", 17, "key.categories.movement");
   public KeyBinding keyBinding2 = new KeyBinding("key.left", 30, "key.categories.movement");
   public KeyBinding keyBinding3 = new KeyBinding("key.back", 31, "key.categories.movement");
   public KeyBinding keyBinding4 = new KeyBinding("key.right", 32, "key.categories.movement");
   public KeyBinding keyBindJump = new KeyBinding("key.jump", 57, "key.categories.movement");
   public KeyBinding keyBindSneak = new KeyBinding("key.sneak", 42, "key.categories.movement");
   public KeyBinding keyBindInventory = new KeyBinding("key.inventory", 18, "key.categories.inventory");
   public KeyBinding keyBindUseItem = new KeyBinding("key.use", -99, "key.categories.gameplay");
   public KeyBinding keyBindDrop = new KeyBinding("key.drop", 16, "key.categories.gameplay");
   public KeyBinding keyBindAttack = new KeyBinding("key.attack", -100, "key.categories.gameplay");
   public KeyBinding keyBindPickBlock = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
   public KeyBinding keyBindSprint = new KeyBinding("key.sprint", 29, "key.categories.gameplay");
   public KeyBinding keyBindChat = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
   public KeyBinding keyBindPlayerList = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
   public KeyBinding keyBinding5 = new KeyBinding("key.command", 53, "key.categories.multiplayer");
   public KeyBinding keyBinding6 = new KeyBinding("key.screenshot", 60, "key.categories.misc");
   public KeyBinding keyBinding7 = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
   public KeyBinding keyBinding8 = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
   public KeyBinding keyBinding9 = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
   public KeyBinding[] keyBindsHotbar = new KeyBinding[]{
      new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"),
      new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"),
      new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"),
      new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"),
      new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"),
      new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"),
      new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"),
      new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"),
      new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")
   };
   public KeyBinding[] keyBindings = ArrayUtils.addAll(
      new KeyBinding[]{
         this.keyBindAttack,
         this.keyBindUseItem,
         this.keyBinding,
         this.keyBinding2,
         this.keyBinding3,
         this.keyBinding4,
         this.keyBindJump,
         this.keyBindSneak,
         this.keyBindDrop,
         this.keyBindInventory,
         this.keyBindChat,
         this.keyBindPlayerList,
         this.keyBindPickBlock,
         this.keyBinding5,
         this.keyBinding6,
         this.keyBinding7,
         this.keyBinding8,
         this.keyBindSprint,
         this.keyBinding9
      },
      this.keyBindsHotbar
   );
   public Minecraft mc;
   public File optionsFile;
   public EnumDifficulty difficulty = EnumDifficulty.NORMAL;
   public boolean hideGUI;
   public int thirdPersonView;
   public boolean showDebugInfo;
   public boolean showDebugProfilerChart;
   public String lastServer = "";
   public boolean noclip;
   public boolean smoothCamera;
   public boolean debugCamEnable;
   public float noclipRate = 1.0F;
   public float debugCamRate = 1.0F;
   public float fovSetting = 70.0F;
   private float gammaSetting;
   public float saturation;
   public int guiScale;
   public int particleSetting;
   public String language = "en_US";
   public boolean forceUnicodeFont = false;

   public float getGamma() {
      return (Boolean)ClientRef.cb.getGlobalSettings().enableFpsBoost.getValue() && (Boolean)ClientRef.cb.getGlobalSettings().fullBright.getValue() ? 100.0F : this.gammaSetting;
   }

   public GameSettings(Minecraft par1Minecraft, File par2File) {
      this.mc = par1Minecraft;
      this.optionsFile = new File(par2File, "options.txt");
      this.optionsFileOF = new File(par2File, "optionsof.txt");
      this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      this.ofKeyBindZoom = new KeyBinding("Zoom", 29, "key.categories.misc");
      this.keyBindings = ArrayUtils.add(this.keyBindings, this.ofKeyBindZoom);
      GameSettings.Options.RENDER_DISTANCE.setValueMax(32.0F);
      this.renderDistanceChunks = par1Minecraft.isIntegratedServerRunning() ? 12 : 8;
      this.loadOptions();
      Config.initGameSettings(this);
   }

   public GameSettings() {
      this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      this.ofKeyBindZoom = new KeyBinding("Zoom", 29, "key.categories.misc");
      this.keyBindings = ArrayUtils.add(this.keyBindings, this.ofKeyBindZoom);
   }

   public static String getKeyDisplayString(int par0) {
      return par0 < 0 ? I18n.format("key.mouseButton", par0 + 101) : (Objects.equals(Keyboard.getKeyName(par0), "LMENU") ? "ALT" : Keyboard.getKeyName(par0));
   }

   public static boolean isKeyDown(KeyBinding par0KeyBinding) {
      return par0KeyBinding.getKeyCode() == 0
         ? false
         : (par0KeyBinding.getKeyCode() < 0 ? Mouse.isButtonDown(par0KeyBinding.getKeyCode() + 100) : Keyboard.isKeyDown(par0KeyBinding.getKeyCode()));
   }

   public void setOptionKeyBinding(KeyBinding var1, int var2) {
      var1.setKeyCode(var2);
      this.saveOptions();
   }

   public void setOptionFloatValue(GameSettings.Options par1EnumOptions, float par2) {
      if (par1EnumOptions == GameSettings.Options.CLOUD_HEIGHT) {
         this.ofCloudsHeight = par2;
      }

      if (par1EnumOptions == GameSettings.Options.AO_LEVEL) {
         this.ofAoLevel = par2;
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.SENSITIVITY) {
         this.mouseSensitivity = par2;
      }

      if (par1EnumOptions == GameSettings.Options.FOV) {
         this.fovSetting = par2;
      }

      if (par1EnumOptions == GameSettings.Options.GAMMA) {
         this.gammaSetting = par2;
      }

      if (par1EnumOptions == GameSettings.Options.FRAMERATE_LIMIT) {
         if (par2 <= 0) {
            // Slider value 0 == VSync: uncapped, VSync owns the frame rate.
            this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
            this.enableVsync = true;
         } else {
            // Concrete cap: the manual limiter owns pacing, VSync must stay out of the way.
            this.limitFramerate = (int)par2;
            this.enableVsync = false;
         }

         this.updateVSync();
      }

      if (par1EnumOptions == GameSettings.Options.CHAT_OPACITY) {
         this.chatOpacity = par2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (par1EnumOptions == GameSettings.Options.options10) {
         this.field_260 = par2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (par1EnumOptions == GameSettings.Options.options11) {
         this.field_259 = par2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (par1EnumOptions == GameSettings.Options.options9) {
         this.chatWidth = par2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (par1EnumOptions == GameSettings.Options.CHAT_SCALE) {
         this.chatScale = par2;
         this.mc.ingameGUI.getChatGUI().refreshChat();
      }

      if (par1EnumOptions == GameSettings.Options.ANISOTROPIC_FILTERING) {
         int var3 = this.anisotropicFiltering;
         this.anisotropicFiltering = (int)par2;
         if ((float)var3 != par2) {
            this.mc.getTextureMapBlocks().setAnisotropicFiltering(this.anisotropicFiltering);
            this.mc.scheduleResourcesRefresh();
         }
      }

      if (par1EnumOptions == GameSettings.Options.MIPMAP_LEVELS) {
         int var4 = this.mipmapLevels;
         this.mipmapLevels = (int)par2;
         if ((float)var4 != par2) {
            this.mc.getTextureMapBlocks().setMipmapLevels(this.mipmapLevels);
            this.mc.scheduleResourcesRefresh();
         }
      }

      if (par1EnumOptions == GameSettings.Options.RENDER_DISTANCE) {
         this.renderDistanceChunks = (int)par2;
      }
   }

   public void setOptionValue(GameSettings.Options par1EnumOptions, int par2) {
      if (par1EnumOptions == GameSettings.Options.options21) {
         switch (this.ofFogType) {
            case 1:
               this.ofFogType = 2;
               if (!Config.isFancyFogAvailable()) {
                  this.ofFogType = 3;
               }
               break;
            case 2:
               this.ofFogType = 3;
               break;
            case 3:
               this.ofFogType = 1;
               break;
            default:
               this.ofFogType = 1;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options22) {
         this.mouseSensitivity_2 += 0.2F;
         if (this.mouseSensitivity_2 > 0.81F) {
            this.mouseSensitivity_2 = 0.2F;
         }
      }

      if (par1EnumOptions == GameSettings.Options.MIPMAP_TYPE) {
         this.ofMipmapType++;
         if (this.ofMipmapType > 3) {
            this.ofMipmapType = 0;
         }

         TextureUtils.refreshBlockTextures();
      }

      if (par1EnumOptions == GameSettings.Options.options23) {
         this.viewBobbing_2 = !this.viewBobbing_2;
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options24) {
         this.ofPreloadedChunks += 2;
         if (this.ofPreloadedChunks > 8) {
            this.ofPreloadedChunks = 0;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options25) {
         this.ofSmoothFps = !this.ofSmoothFps;
      }

      if (par1EnumOptions == GameSettings.Options.options48) {
         this.field_197 = !this.field_197;
         Config.updateAvailableProcessors();
         if (!Config.isSingleProcessor()) {
            this.field_197 = false;
         }

         Config.updateThreadPriorities();
      }

      if (par1EnumOptions == GameSettings.Options.options26) {
         this.ofClouds++;
         if (this.ofClouds > 3) {
            this.ofClouds = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options27) {
         this.field_200++;
         if (this.field_200 > 2) {
            this.field_200 = 0;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options28) {
         this.field_201++;
         if (this.field_201 > 2) {
            this.field_201 = 0;
         }

         RenderBlocks.fancyGrass = Config.method_397();
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options69) {
         this.ofDroppedItems++;
         if (this.ofDroppedItems > 2) {
            this.ofDroppedItems = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options29) {
         this.ofRain++;
         if (this.ofRain > 3) {
            this.ofRain = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options30) {
         this.field_202++;
         if (this.field_202 > 2) {
            this.field_202 = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options31) {
         this.field_228++;
         if (this.field_228 > 2) {
            this.field_228 = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options32) {
         this.field_229++;
         if (this.field_229 > 2) {
            this.field_229 = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options33) {
         this.field_230 = !this.field_230;
      }

      if (par1EnumOptions == GameSettings.Options.options34) {
         this.field_231 = !this.field_231;
      }

      if (par1EnumOptions == GameSettings.Options.options38) {
         this.field_232 = !this.field_232;
      }

      if (par1EnumOptions == GameSettings.Options.options39) {
         this.field_233 = !this.field_233;
      }

      if (par1EnumOptions == GameSettings.Options.options40) {
         this.field_234 = !this.field_234;
      }

      if (par1EnumOptions == GameSettings.Options.options41) {
         this.field_235 = !this.field_235;
      }

      if (par1EnumOptions == GameSettings.Options.options49) {
         this.field_236 = !this.field_236;
      }

      if (par1EnumOptions == GameSettings.Options.options50) {
         this.field_237 = !this.field_237;
      }

      if (par1EnumOptions == GameSettings.Options.options52) {
         this.field_239 = !this.field_239;
      }

      if (par1EnumOptions == GameSettings.Options.options53) {
         this.field_240 = !this.field_240;
      }

      if (par1EnumOptions == GameSettings.Options.options55) {
         this.field_241 = !this.field_241;
      }

      if (par1EnumOptions == GameSettings.Options.options57) {
         this.field_242 = !this.field_242;
      }

      if (par1EnumOptions == GameSettings.Options.ANIMATED_TEXTURES) {
         this.field_244 = !this.field_244;
      }

      if (par1EnumOptions == GameSettings.Options.options58) {
         this.field_243 = !this.field_243;
      }

      if (par1EnumOptions == GameSettings.Options.options51) {
         this.field_238 = !this.field_238;
      }

      if (par1EnumOptions == GameSettings.Options.options35) {
         this.ofLagometer = !this.ofLagometer;
      }

      if (par1EnumOptions == GameSettings.Options.options36) {
         this.field_206 = !this.field_206;
      }

      if (par1EnumOptions == GameSettings.Options.options37) {
         this.field_204 *= 10;
         if (this.field_204 > 40000) {
            this.field_204 = 40;
         }
      }

      if (par1EnumOptions == GameSettings.Options.BETTER_GRASS) {
         this.field_203++;
         if (this.field_203 > 3) {
            this.field_203 = 1;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options64) {
         this.field_222++;
         if (this.field_222 > 3) {
            this.field_222 = 1;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.WEATHER) {
         this.field_207 = !this.field_207;
      }

      if (par1EnumOptions == GameSettings.Options.options42) {
         this.field_208 = !this.field_208;
      }

      if (par1EnumOptions == GameSettings.Options.options43) {
         this.field_209 = !this.field_209;
      }

      if (par1EnumOptions == GameSettings.Options.options44) {
         this.field_210 = !this.field_210;
      }

      if (par1EnumOptions == GameSettings.Options.options45) {
         this.ofVignette++;
         if (this.ofVignette > 2) {
            this.ofVignette = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options46) {
         this.ofChunkUpdates++;
         if (this.ofChunkUpdates > 5) {
            this.ofChunkUpdates = 1;
         }
      }

      if (par1EnumOptions == GameSettings.Options.options67) {
      }

      if (par1EnumOptions == GameSettings.Options.options47) {
         this.field_212 = !this.field_212;
      }

      if (par1EnumOptions == GameSettings.Options.TIME) {
         this.ofTime++;
         if (this.ofTime > 3) {
            this.ofTime = 0;
         }
      }

      if (par1EnumOptions == GameSettings.Options.CLEAR_WATER) {
         this.ofClearWater = !this.ofClearWater;
         this.updateWaterOpacity();
      }

      if (par1EnumOptions == GameSettings.Options.DEPTH_FOG) {
         this.field_213 = !this.field_213;
      }

      if (par1EnumOptions == GameSettings.Options.options65) {
         int[] var4 = new int[]{0, 2, 4, 6, 8, 12, 16};
         int var3 = this.field_199;
         if (var3 >= 16) {
            this.field_199 = 0;
         } else {
            this.field_199 = var4[Ints.indexOf(var4, var3) + 1];
         }

         this.field_199 = Config.limit(this.field_199, 0, 16);
      }

      if (par1EnumOptions == GameSettings.Options.options54) {
         this.field_205 = !this.field_205;
      }

      if (par1EnumOptions == GameSettings.Options.BETTER_SNOW) {
         this.field_214 = !this.field_214;
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options59) {
         this.field_215 = !this.field_215;
         CustomColorizer.updateUseDefaultColorMultiplier();
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options60) {
         this.field_216 = !this.field_216;
         RandomMobs.resetTextures();
      }

      if (par1EnumOptions == GameSettings.Options.options61) {
         this.field_217 = !this.field_217;
         CustomColorizer.updateUseDefaultColorMultiplier();
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options62) {
         this.field_218 = !this.field_218;
         this.mc.fontRendererObj.onResourceManagerReload(Config.getResourceManager());
         this.mc.standardGalacticFontRenderer.onResourceManagerReload(Config.getResourceManager());
      }

      if (par1EnumOptions == GameSettings.Options.options63) {
         this.field_219 = !this.field_219;
         CustomColorizer.update();
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.CUSTOM_SKY) {
         this.field_220 = !this.field_220;
         CustomSky.update();
      }

      if (par1EnumOptions == GameSettings.Options.SHOW_CAPES) {
         this.field_221 = !this.field_221;
         this.mc.renderGlobal.updateCapes();
      }

      if (par1EnumOptions == GameSettings.Options.options66) {
         this.field_223 = !this.field_223;
         NaturalTextures.update();
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options71) {
         this.ofFastMath = !this.ofFastMath;
         MathHelper.fastMath = this.ofFastMath;
      }

      if (par1EnumOptions == GameSettings.Options.options72) {
         this.field_224 = !this.field_224;
         if (this.field_224) {
            this.mc.entityRenderer.method_143();
         }

         Config.updateFramebufferSize();
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options73) {
         if (this.field_225 == 1) {
            this.field_225 = 2;
         } else {
            this.field_225 = 1;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options70) {
         this.field_198 = !this.field_198;
         Config.updateAvailableProcessors();
         if (!Config.isSingleProcessor()) {
            this.field_198 = false;
         }

         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options56) {
         List var8 = Arrays.asList(Config.getFullscreenModes());
         if (this.ofFullscreenMode.equals("Default")) {
            String var5 = (String)var8.get(0);
            if (var5 != null) {
               this.ofFullscreenMode = var5;
            }
         } else {
            int var6 = var8.indexOf(this.ofFullscreenMode);
            if (var6 < 0) {
               this.ofFullscreenMode = "Default";
            } else if (++var6 >= var8.size()) {
               this.ofFullscreenMode = "Default";
            } else {
               this.ofFullscreenMode = (String)var8.get(var6);
            }
         }
      }

      if (par1EnumOptions == GameSettings.Options.options74) {
         this.field_226 = !this.field_226;
      }

      if (par1EnumOptions == GameSettings.Options.DYNAMIC_LIGHTS) {
         switch (this.field_227) {
            case 1:
               this.field_227 = 2;
               break;
            case 3:
               this.field_227 = 1;
               break;
            default:
               this.field_227 = 3;
         }

         DynamicLights.removeLights(this.mc.renderGlobal);
      }

      if (par1EnumOptions == GameSettings.Options.options68) {
         this.heldItemTooltips = !this.heldItemTooltips;
      }

      if (par1EnumOptions == GameSettings.Options.INVERT_MOUSE) {
         this.invertMouse = !this.invertMouse;
      }

      if (par1EnumOptions == GameSettings.Options.options5) {
         this.guiScale = this.guiScale + par2 & 3;
      }

      if (par1EnumOptions == GameSettings.Options.PARTICLES) {
         this.particleSetting = (this.particleSetting + par2) % 3;
      }

      if (par1EnumOptions == GameSettings.Options.options) {
         this.viewBobbing = !this.viewBobbing;
      }

      if (par1EnumOptions == GameSettings.Options.RENDER_CLOUDS) {
         this.clouds = !this.clouds;
      }

      if (par1EnumOptions == GameSettings.Options.FORCE_UNICODE_FONT) {
         this.forceUnicodeFont = !this.forceUnicodeFont;
         this.mc.fontRendererObj.setBidiFlag(this.mc.getLanguageManager().isCurrentLocaleUnicode() || this.forceUnicodeFont);
      }

      if (par1EnumOptions == GameSettings.Options.ADVANCED_OPENGL) {
         if (!Config.isOcclusionAvailable()) {
            this.ofOcclusionFancy = false;
            this.advancedOpengl = false;
         } else if (!this.advancedOpengl) {
            this.advancedOpengl = true;
            this.ofOcclusionFancy = false;
         } else if (!this.ofOcclusionFancy) {
            this.ofOcclusionFancy = true;
         } else {
            this.ofOcclusionFancy = false;
            this.advancedOpengl = false;
         }

         this.mc.renderGlobal.setAllRenderersVisible();
      }

      if (par1EnumOptions == GameSettings.Options.FBO_ENABLE) {
         this.fboEnable = !this.fboEnable;
      }

      if (par1EnumOptions == GameSettings.Options.options2) {
         this.anaglyph = !this.anaglyph;
         this.mc.refreshResources();
      }

      if (par1EnumOptions == GameSettings.Options.DIFFICULTY) {
         this.difficulty = EnumDifficulty.getDifficultyEnum(this.difficulty.getDifficultyId() + par2 & 3);
      }

      if (par1EnumOptions == GameSettings.Options.options3) {
         this.fancyGraphics = !this.fancyGraphics;
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.options4) {
         this.ambientOcclusion = (this.ambientOcclusion + par2) % 3;
         this.mc.renderGlobal.loadRenderers();
      }

      if (par1EnumOptions == GameSettings.Options.CHAT_VISIBILITY) {
         this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility((this.chatVisibility.getChatVisibility() + par2) % 3);
      }

      if (par1EnumOptions == GameSettings.Options.options17) {
         this.field_266 = (this.field_266 + par2) % 3;
      }

      if (par1EnumOptions == GameSettings.Options.STREAM_SEND_METADATA) {
         this.streamSendMetadata = !this.streamSendMetadata;
      }

      if (par1EnumOptions == GameSettings.Options.options18) {
         this.field_267 = (this.field_267 + par2) % 3;
      }

      if (par1EnumOptions == GameSettings.Options.options19) {
         this.field_268 = (this.field_268 + par2) % 3;
      }

      if (par1EnumOptions == GameSettings.Options.options20) {
         this.field_269 = (this.field_269 + par2) % 2;
      }

      if (par1EnumOptions == GameSettings.Options.options6) {
         this.chatColours = !this.chatColours;
      }

      if (par1EnumOptions == GameSettings.Options.options7) {
         this.field_255 = !this.field_255;
      }

      if (par1EnumOptions == GameSettings.Options.options8) {
         this.field_256 = !this.field_256;
      }

      if (par1EnumOptions == GameSettings.Options.SNOOPER_ENABLED) {
         this.snooperEnabled = !this.snooperEnabled;
      }

      if (par1EnumOptions == GameSettings.Options.SHOW_CAPE) {
         this.showCape = !this.showCape;
      }

      if (par1EnumOptions == GameSettings.Options.TOUCHSCREEN) {
         this.touchscreen = !this.touchscreen;
      }

      if (par1EnumOptions == GameSettings.Options.USE_FULLSCREEN) {
         this.fullScreen = !this.fullScreen;
         if (this.mc.isFullScreen() != this.fullScreen) {
            this.mc.toggleFullscreen();
         }
      }

      if (par1EnumOptions == GameSettings.Options.ENABLE_VSYNC) {
         this.enableVsync = !this.enableVsync;
         this.updateVSync();
      }

      this.saveOptions();
   }

   public float getOptionFloatValue(GameSettings.Options par1EnumOptions) {
      return par1EnumOptions == GameSettings.Options.CLOUD_HEIGHT
         ? this.ofCloudsHeight
         : (
            par1EnumOptions == GameSettings.Options.AO_LEVEL
               ? this.ofAoLevel
               : (
                  par1EnumOptions == GameSettings.Options.FRAMERATE_LIMIT
                     ? (
                        (float)this.limitFramerate == GameSettings.Options.FRAMERATE_LIMIT.getValueMax() && this.enableVsync
                           ? 0.0F
                           : (float)this.limitFramerate
                     )
                     : (
                        par1EnumOptions == GameSettings.Options.FOV
                           ? this.fovSetting
                           : (
                              par1EnumOptions == GameSettings.Options.GAMMA
                                 ? this.gammaSetting
                                 : (
                                    par1EnumOptions == GameSettings.Options.SATURATION
                                       ? this.saturation
                                       : (
                                          par1EnumOptions == GameSettings.Options.SENSITIVITY
                                             ? this.mouseSensitivity
                                             : (
                                                par1EnumOptions == GameSettings.Options.CHAT_OPACITY
                                                   ? this.chatOpacity
                                                   : (
                                                      par1EnumOptions == GameSettings.Options.options10
                                                         ? this.field_260
                                                         : (
                                                            par1EnumOptions == GameSettings.Options.options11
                                                               ? this.field_259
                                                               : (
                                                                  par1EnumOptions == GameSettings.Options.CHAT_SCALE
                                                                     ? this.chatScale
                                                                     : (
                                                                        par1EnumOptions == GameSettings.Options.options9
                                                                           ? this.chatWidth
                                                                           : (
                                                                              par1EnumOptions == GameSettings.Options.FRAMERATE_LIMIT
                                                                                 ? (float)this.limitFramerate
                                                                                 : (
                                                                                    par1EnumOptions == GameSettings.Options.ANISOTROPIC_FILTERING
                                                                                       ? (float)this.anisotropicFiltering
                                                                                       : (
                                                                                          par1EnumOptions == GameSettings.Options.MIPMAP_LEVELS
                                                                                             ? (float)this.mipmapLevels
                                                                                             : (
                                                                                                par1EnumOptions == GameSettings.Options.RENDER_DISTANCE
                                                                                                   ? (float)this.renderDistanceChunks
                                                                                                   : (
                                                                                                      par1EnumOptions == GameSettings.Options.options12
                                                                                                         ? this.field_261
                                                                                                         : (
                                                                                                            par1EnumOptions == GameSettings.Options.options13
                                                                                                               ? this.field_262
                                                                                                               : (
                                                                                                                  par1EnumOptions
                                                                                                                        == GameSettings.Options.options14
                                                                                                                     ? this.field_263
                                                                                                                     : (
                                                                                                                        par1EnumOptions
                                                                                                                              == GameSettings.Options.options15
                                                                                                                           ? this.field_264
                                                                                                                           : (
                                                                                                                              par1EnumOptions
                                                                                                                                    == GameSettings.Options.options16
                                                                                                                                 ? this.field_265
                                                                                                                                 : 0.0F
                                                                                                                           )
                                                                                                                     )
                                                                                                               )
                                                                                                         )
                                                                                                   )
                                                                                             )
                                                                                       )
                                                                                 )
                                                                           )
                                                                     )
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

   public boolean getOptionOrdinalValue(GameSettings.Options par1EnumOptions) {
      switch (GameSettings.SwitchOptions.$SwitchMap$net$minecraft$client$settings$GameSettings$Options[par1EnumOptions.ordinal()]) {
         case 1:
            return this.invertMouse;
         case 2:
            return this.viewBobbing;
         case 3:
            return this.anaglyph;
         case 4:
            return this.advancedOpengl;
         case 5:
            return this.fboEnable;
         case 6:
            return this.clouds;
         case 7:
            return this.chatColours;
         case 8:
            return this.field_255;
         case 9:
            return this.field_256;
         case 10:
            return this.snooperEnabled;
         case 11:
            return this.fullScreen;
         case 12:
            return this.enableVsync;
         case 13:
            return this.showCape;
         case 14:
            return this.touchscreen;
         case 15:
            return this.streamSendMetadata;
         case 16:
            return this.forceUnicodeFont;
         default:
            return false;
      }
   }

   private static String getTranslation(String[] par0ArrayOfStr, int par1) {
      if (par1 < 0 || par1 >= par0ArrayOfStr.length) {
         par1 = 0;
      }

      return I18n.format(par0ArrayOfStr[par1]);
   }

   public String getKeyBinding(GameSettings.Options par1EnumOptions) {
      String var2 = I18n.format(par1EnumOptions.getEnumString()) + ": ";
      if (var2 == null) {
         var2 = par1EnumOptions.getEnumString();
      }

      if (par1EnumOptions == GameSettings.Options.RENDER_DISTANCE) {
         int var10 = (int)this.getOptionFloatValue(par1EnumOptions);
         String var8 = "Tiny";
         byte var12 = 2;
         if (var10 >= 4) {
            var8 = "Short";
            var12 = 4;
         }

         if (var10 >= 8) {
            var8 = "Normal";
            var12 = 8;
         }

         if (var10 >= 16) {
            var8 = "Far";
            var12 = 16;
         }

         if (var10 >= 32) {
            var8 = "Extreme";
            var12 = 32;
         }

         int var6 = this.renderDistanceChunks - var12;
         String var7 = var8;
         if (var6 > 0) {
            var7 = var8 + "+";
         }

         return var2 + var10 + " " + var7 + "";
      } else if (par1EnumOptions == GameSettings.Options.ADVANCED_OPENGL) {
         return !this.advancedOpengl ? var2 + "OFF" : (this.ofOcclusionFancy ? var2 + "Fancy" : var2 + "Fast");
      } else if (par1EnumOptions == GameSettings.Options.options21) {
         switch (this.ofFogType) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            case 3:
               return var2 + "OFF";
            default:
               return var2 + "OFF";
         }
      } else if (par1EnumOptions == GameSettings.Options.options22) {
         return var2 + this.mouseSensitivity_2;
      } else if (par1EnumOptions == GameSettings.Options.MIPMAP_TYPE) {
         switch (this.ofMipmapType) {
            case 0:
               return var2 + "Nearest";
            case 1:
               return var2 + "Linear";
            case 2:
               return var2 + "Bilinear";
            case 3:
               return var2 + "Trilinear";
            default:
               return var2 + "Nearest";
         }
      } else if (par1EnumOptions == GameSettings.Options.options23) {
         return this.viewBobbing_2 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options24) {
         return this.ofPreloadedChunks == 0 ? var2 + "OFF" : var2 + this.ofPreloadedChunks;
      } else if (par1EnumOptions == GameSettings.Options.options25) {
         return this.ofSmoothFps ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options48) {
         return this.field_197 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options26) {
         switch (this.ofClouds) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            case 3:
               return var2 + "OFF";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options27) {
         switch (this.field_200) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options28) {
         switch (this.field_201) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options69) {
         switch (this.ofDroppedItems) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options29) {
         switch (this.ofRain) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            case 3:
               return var2 + "OFF";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options30) {
         switch (this.field_202) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            case 3:
               return var2 + "OFF";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options31) {
         switch (this.field_228) {
            case 1:
               return var2 + "Dynamic";
            case 2:
               return var2 + "OFF";
            default:
               return var2 + "ON";
         }
      } else if (par1EnumOptions == GameSettings.Options.options32) {
         switch (this.field_229) {
            case 1:
               return var2 + "Dynamic";
            case 2:
               return var2 + "OFF";
            default:
               return var2 + "ON";
         }
      } else if (par1EnumOptions == GameSettings.Options.options33) {
         return this.field_230 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options34) {
         return this.field_231 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options38) {
         return this.field_232 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options39) {
         return this.field_233 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options40) {
         return this.field_234 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options41) {
         return this.field_235 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options49) {
         return this.field_236 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options50) {
         return this.field_237 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options52) {
         return this.field_239 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options53) {
         return this.field_240 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options55) {
         return this.field_241 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options57) {
         return this.field_242 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.ANIMATED_TEXTURES) {
         return this.field_244 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options58) {
         return this.field_243 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options51) {
         return this.field_238 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options35) {
         return this.ofLagometer ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options36) {
         return this.field_206 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options37) {
         return this.field_204 <= 40
            ? var2 + "Default (2s)"
            : (this.field_204 <= 400 ? var2 + "20s" : (this.field_204 <= 4000 ? var2 + "3min" : var2 + "30min"));
      } else if (par1EnumOptions == GameSettings.Options.BETTER_GRASS) {
         switch (this.field_203) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            default:
               return var2 + "OFF";
         }
      } else if (par1EnumOptions == GameSettings.Options.options64) {
         switch (this.field_222) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            default:
               return var2 + "OFF";
         }
      } else if (par1EnumOptions == GameSettings.Options.WEATHER) {
         return this.field_207 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options42) {
         return this.field_208 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options43) {
         return this.field_209 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options44) {
         return this.field_210 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options45) {
         switch (this.ofVignette) {
            case 1:
               return var2 + "Fast";
            case 2:
               return var2 + "Fancy";
            default:
               return var2 + "Default";
         }
      } else if (par1EnumOptions == GameSettings.Options.options46) {
         return var2 + this.ofChunkUpdates;
      } else if (par1EnumOptions == GameSettings.Options.options67) {
         return this.field_211 == 1 ? var2 + "Smooth" : (this.field_211 == 2 ? var2 + "Multi-Core" : var2 + "Default");
      } else if (par1EnumOptions == GameSettings.Options.options47) {
         return this.field_212 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.TIME) {
         return this.ofTime == 1 ? var2 + "Day Only" : (this.ofTime == 3 ? var2 + "Night Only" : var2 + "Default");
      } else if (par1EnumOptions == GameSettings.Options.CLEAR_WATER) {
         return this.ofClearWater ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.DEPTH_FOG) {
         return this.field_213 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options65) {
         return this.field_199 == 0 ? var2 + "OFF" : var2 + this.field_199;
      } else if (par1EnumOptions == GameSettings.Options.options54) {
         return this.field_205 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.BETTER_SNOW) {
         return this.field_214 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options59) {
         return this.field_215 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options60) {
         return this.field_216 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options61) {
         return this.field_217 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options62) {
         return this.field_218 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options63) {
         return this.field_219 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.CUSTOM_SKY) {
         return this.field_220 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.SHOW_CAPES) {
         return this.field_221 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options66) {
         return this.field_223 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options71) {
         return this.ofFastMath ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options72) {
         return this.field_224 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options73) {
         return this.field_225 == 1 ? var2 + "Fast" : var2 + "Fancy";
      } else if (par1EnumOptions == GameSettings.Options.options70) {
         return this.field_198 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.options74) {
         return this.field_226 ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.DYNAMIC_LIGHTS) {
         return this.field_227 == 1 ? var2 + "Fast" : (this.field_227 == 2 ? var2 + "Fancy" : var2 + "OFF");
      } else if (par1EnumOptions == GameSettings.Options.options56) {
         return var2 + this.ofFullscreenMode;
      } else if (par1EnumOptions == GameSettings.Options.options68) {
         return this.heldItemTooltips ? var2 + "ON" : var2 + "OFF";
      } else if (par1EnumOptions == GameSettings.Options.FRAMERATE_LIMIT) {
         float var9 = this.getOptionFloatValue(par1EnumOptions);
         return var9 == 0.0F
            ? var2 + "VSync"
            : (var9 == par1EnumOptions.getValueMax() ? var2 + I18n.format("options.framerateLimit.max") : var2 + (int)var9 + " fps");
      } else if (par1EnumOptions.getEnumFloat()) {
         float var4 = this.getOptionFloatValue(par1EnumOptions);
         float var11 = par1EnumOptions.normalizeValue(var4);
         return par1EnumOptions == GameSettings.Options.SENSITIVITY
            ? (
               var11 == 0.0F
                  ? var2 + I18n.format("options.sensitivity.min")
                  : (var11 == 1.0F ? var2 + I18n.format("options.sensitivity.max") : var2 + (int)(var11 * 200.0F) + "%")
            )
            : (
               par1EnumOptions == GameSettings.Options.FOV
                  ? (var4 == 70.0F ? var2 + I18n.format("options.fov.min") : (var4 == 110.0F ? var2 + I18n.format("options.fov.max") : var2 + (int)var4))
                  : (
                     par1EnumOptions == GameSettings.Options.FRAMERATE_LIMIT
                        ? (var4 == par1EnumOptions.getValueMax() ? var2 + I18n.format("options.framerateLimit.max") : var2 + (int)var4 + " fps")
                        : (
                           par1EnumOptions == GameSettings.Options.GAMMA
                              ? (
                                 var11 == 0.0F
                                    ? var2 + I18n.format("options.gamma.min")
                                    : (var11 == 1.0F ? var2 + I18n.format("options.gamma.max") : var2 + "+" + (int)(var11 * 100.0F) + "%")
                              )
                              : (
                                 par1EnumOptions == GameSettings.Options.SATURATION
                                    ? var2 + (int)(var11 * 400.0F) + "%"
                                    : (
                                       par1EnumOptions == GameSettings.Options.CHAT_OPACITY
                                          ? var2 + (int)(var11 * 90.0F + 10.0F) + "%"
                                          : (
                                             par1EnumOptions == GameSettings.Options.options11
                                                ? var2 + GuiNewChat.calculateChatboxHeight(var11) + "px"
                                                : (
                                                   par1EnumOptions == GameSettings.Options.options10
                                                      ? var2 + GuiNewChat.calculateChatboxHeight(var11) + "px"
                                                      : (
                                                         par1EnumOptions == GameSettings.Options.options9
                                                            ? var2 + GuiNewChat.calculateChatboxWidth(var11) + "px"
                                                            : (
                                                               par1EnumOptions == GameSettings.Options.RENDER_DISTANCE
                                                                  ? var2 + (int)var4 + " chunks"
                                                                  : (
                                                                     par1EnumOptions == GameSettings.Options.ANISOTROPIC_FILTERING
                                                                        ? (var4 == 1.0F ? var2 + I18n.format("options.off") : var2 + (int)var4)
                                                                        : (
                                                                           par1EnumOptions == GameSettings.Options.MIPMAP_LEVELS
                                                                              ? (var4 == 0.0F ? var2 + I18n.format("options.off") : var2 + (int)var4)
                                                                              : (
                                                                                 par1EnumOptions == GameSettings.Options.options16
                                                                                    ? var2 + " fps"
                                                                                    : (
                                                                                       par1EnumOptions == GameSettings.Options.options15
                                                                                          ? var2 + " Kbps"
                                                                                          : (
                                                                                             par1EnumOptions == GameSettings.Options.options12
                                                                                                ? var2
                                                                                                : (
                                                                                                   var11 == 0.0F
                                                                                                      ? var2 + I18n.format("options.off")
                                                                                                      : var2 + (int)(var11 * 100.0F) + "%"
                                                                                                )
                                                                                          )
                                                                                    )
                                                                              )
                                                                        )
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
      } else if (par1EnumOptions.getEnumBoolean()) {
         boolean var5 = this.getOptionOrdinalValue(par1EnumOptions);
         return var5 ? var2 + I18n.format("options.on") : var2 + I18n.format("options.off");
      } else if (par1EnumOptions == GameSettings.Options.DIFFICULTY) {
         return var2 + I18n.format(this.difficulty.getDifficultyResourceKey());
      } else if (par1EnumOptions == GameSettings.Options.options5) {
         return var2 + getTranslation(stringArray, this.guiScale);
      } else if (par1EnumOptions == GameSettings.Options.CHAT_VISIBILITY) {
         return var2 + I18n.format(this.chatVisibility.getResourceKey());
      } else if (par1EnumOptions == GameSettings.Options.PARTICLES) {
         return var2 + getTranslation(stringArray2, this.particleSetting);
      } else if (par1EnumOptions == GameSettings.Options.options4) {
         return var2 + getTranslation(stringArray3, this.ambientOcclusion);
      } else if (par1EnumOptions == GameSettings.Options.options17) {
         return var2 + getTranslation(stringArray4, this.field_266);
      } else if (par1EnumOptions == GameSettings.Options.options18) {
         return var2 + getTranslation(stringArray5, this.field_267);
      } else if (par1EnumOptions == GameSettings.Options.options19) {
         return var2 + getTranslation(stringArray6, this.field_268);
      } else if (par1EnumOptions == GameSettings.Options.options20) {
         return var2 + getTranslation(stringArray7, this.field_269);
      } else if (par1EnumOptions == GameSettings.Options.options3) {
         if (this.fancyGraphics) {
            return var2 + I18n.format("options.graphics.fancy");
         } else {
            String var3 = "options.graphics.fast";
            return var2 + I18n.format("options.graphics.fast");
         }
      } else {
         return var2;
      }
   }

   public void loadOptions() {
      try {
         if (!this.optionsFile.exists()) {
            return;
         }

         BufferedReader var1 = new BufferedReader(new FileReader(this.optionsFile));
         String var2 = "";
         this.mapSoundLevels.clear();

         while ((var2 = var1.readLine()) != null) {
            try {
               String[] var3 = var2.split(":");
               if (var3[0].equals("mouseSensitivity")) {
                  this.mouseSensitivity = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("invertYMouse")) {
                  this.invertMouse = var3[1].equals("true");
               }

               if (var3[0].equals("fov")) {
                  this.fovSetting = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("gamma")) {
                  this.gammaSetting = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("saturation")) {
                  this.saturation = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("fov")) {
                  this.fovSetting = this.parseFloat(var3[1]) * 40.0F + 70.0F;
               }

               if (var3[0].equals("renderDistance")) {
                  this.renderDistanceChunks = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("guiScale")) {
                  this.guiScale = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("particles")) {
                  this.particleSetting = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("bobView")) {
                  this.viewBobbing = var3[1].equals("true");
               }

               if (var3[0].equals("anaglyph3d")) {
                  this.anaglyph = var3[1].equals("true");
               }

               if (var3[0].equals("advancedOpengl")) {
                  this.advancedOpengl = var3[1].equals("true");
               }

               if (var3[0].equals("maxFps")) {
                  this.limitFramerate = Integer.parseInt(var3[1]);
                  this.enableVsync = false;
                  if (this.limitFramerate <= 0) {
                     this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
                     this.enableVsync = true;
                  }

                  this.updateVSync();
               }

               if (var3[0].equals("fboEnable")) {
                  this.fboEnable = var3[1].equals("true");
               }

               if (var3[0].equals("difficulty")) {
                  this.difficulty = EnumDifficulty.getDifficultyEnum(Integer.parseInt(var3[1]));
               }

               if (var3[0].equals("fancyGraphics")) {
                  this.fancyGraphics = var3[1].equals("true");
               }

               if (var3[0].equals("ao")) {
                  if (var3[1].equals("true")) {
                     this.ambientOcclusion = 2;
                  } else if (var3[1].equals("false")) {
                     this.ambientOcclusion = 0;
                  } else {
                     this.ambientOcclusion = Integer.parseInt(var3[1]);
                  }
               }

               if (var3[0].equals("clouds")) {
                  this.clouds = var3[1].equals("true");
               }

               if (var3[0].equals("resourcePacks")) {
                  this.resourcePacks = gson.fromJson(var2.substring(var2.indexOf(58) + 1), typeListString);
                  if (this.resourcePacks == null) {
                     this.resourcePacks = new ArrayList();
                  }
               }

               if (var3[0].equals("lastServer") && var3.length >= 2) {
                  this.lastServer = var2.substring(var2.indexOf(58) + 1);
               }

               if (var3[0].equals("lang") && var3.length >= 2) {
                  this.language = var3[1];
               }

               if (var3[0].equals("chatVisibility")) {
                  this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility(Integer.parseInt(var3[1]));
               }

               if (var3[0].equals("chatColors")) {
                  this.chatColours = var3[1].equals("true");
               }

               if (var3[0].equals("chatLinks")) {
                  this.field_255 = var3[1].equals("true");
               }

               if (var3[0].equals("chatLinksPrompt")) {
                  this.field_256 = var3[1].equals("true");
               }

               if (var3[0].equals("chatOpacity")) {
                  this.chatOpacity = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("snooperEnabled")) {
                  this.snooperEnabled = var3[1].equals("true");
               }

               if (var3[0].equals("fullscreen")) {
                  this.fullScreen = var3[1].equals("true");
               }

               if (var3[0].equals("enableVsync")) {
                  this.enableVsync = var3[1].equals("true");
                  this.updateVSync();
               }

               if (var3[0].equals("hideServerAddress")) {
                  this.hideServerAddress = var3[1].equals("true");
               }

               if (var3[0].equals("advancedItemTooltips")) {
                  this.advancedItemTooltips = var3[1].equals("true");
               }

               if (var3[0].equals("pauseOnLostFocus")) {
                  this.pauseOnLostFocus = var3[1].equals("true");
               }

               if (var3[0].equals("showCape")) {
                  this.showCape = var3[1].equals("true");
               }

               if (var3[0].equals("touchscreen")) {
                  this.touchscreen = var3[1].equals("true");
               }

               if (var3[0].equals("overrideHeight")) {
                  this.field_258 = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("overrideWidth")) {
                  this.field_257 = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("heldItemTooltips")) {
                  this.heldItemTooltips = var3[1].equals("true");
               }

               if (var3[0].equals("chatHeightFocused")) {
                  this.field_260 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("chatHeightUnfocused")) {
                  this.field_259 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("chatScale")) {
                  this.chatScale = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("chatWidth")) {
                  this.chatWidth = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("showInventoryAchievementHint")) {
                  this.showInventoryAchievementHint = var3[1].equals("true");
               }

               if (var3[0].equals("mipmapLevels")) {
                  this.mipmapLevels = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("anisotropicFiltering")) {
                  this.anisotropicFiltering = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("streamBytesPerPixel")) {
                  this.field_261 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("streamMicVolume")) {
                  this.field_262 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("streamSystemVolume")) {
                  this.field_263 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("streamKbps")) {
                  this.field_264 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("streamFps")) {
                  this.field_265 = this.parseFloat(var3[1]);
               }

               if (var3[0].equals("streamCompression")) {
                  this.field_266 = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("streamSendMetadata")) {
                  this.streamSendMetadata = var3[1].equals("true");
               }

               if (var3[0].equals("streamPreferredServer") && var3.length >= 2) {
                  this.streamPreferredServer = var2.substring(var2.indexOf(58) + 1);
               }

               if (var3[0].equals("streamChatEnabled")) {
                  this.field_267 = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("streamChatUserFilter")) {
                  this.field_268 = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("streamMicToggleBehavior")) {
                  this.field_269 = Integer.parseInt(var3[1]);
               }

               if (var3[0].equals("forceUnicodeFont")) {
                  this.forceUnicodeFont = var3[1].equals("true");
               }

               for (KeyBinding var7 : this.keyBindings) {
                  if (!var7.isCheatBreaker && var3[0].equals("key_" + var7.getKeyDescription())) {
                     int var8 = Integer.parseInt(var3[1]);
                     if (var7 != this.keyBindAttack || var8 == -100 || var8 == -99) {
                        var7.setKeyCode(var8);
                     }
                  }
               }

               for (SoundCategory var12 : SoundCategory.values()) {
                  if (var3[0].equals("soundCategory_" + var12.getCategoryName())) {
                     this.mapSoundLevels.put(var12, this.parseFloat(var3[1]));
                  }
               }
            } catch (Exception var91) {
               logger.warn("Skipping bad option: " + var2);
               var91.printStackTrace();
            }
         }

         KeyBinding.resetKeyBindingArrayAndHash();
         var1.close();
      } catch (Exception var101) {
         logger.error("Failed to load options", var101);
      }

      this.loadOfOptions();
   }

   private float parseFloat(String par1Str) {
      return par1Str.equals("true") ? 1.0F : (par1Str.equals("false") ? 0.0F : Float.parseFloat(par1Str));
   }

   public void saveOptions() {
      try {
         PrintWriter var1 = new PrintWriter(new FileWriter(this.optionsFile));
         var1.println("invertYMouse:" + this.invertMouse);
         var1.println("mouseSensitivity:" + this.mouseSensitivity);
         var1.println("fov:" + (this.fovSetting - 70.0F) / 40.0F);
         var1.println("gamma:" + this.gammaSetting);
         var1.println("saturation:" + this.saturation);
         var1.println("renderDistance:" + Config.limit(this.renderDistanceChunks, 2, 16));
         var1.println("guiScale:" + this.guiScale);
         var1.println("particles:" + this.particleSetting);
         var1.println("bobView:" + this.viewBobbing);
         var1.println("anaglyph3d:" + this.anaglyph);
         var1.println("advancedOpengl:" + this.advancedOpengl);
         var1.println("maxFps:" + this.limitFramerate);
         var1.println("fboEnable:" + this.fboEnable);
         var1.println("difficulty:" + this.difficulty.getDifficultyId());
         var1.println("fancyGraphics:" + this.fancyGraphics);
         var1.println("ao:" + this.ambientOcclusion);
         var1.println("clouds:" + this.clouds);
         var1.println("resourcePacks:" + gson.toJson(this.resourcePacks));
         var1.println("lastServer:" + this.lastServer);
         var1.println("lang:" + this.language);
         var1.println("chatVisibility:" + this.chatVisibility.getChatVisibility());
         var1.println("chatColors:" + this.chatColours);
         var1.println("chatLinks:" + this.field_255);
         var1.println("chatLinksPrompt:" + this.field_256);
         var1.println("chatOpacity:" + this.chatOpacity);
         var1.println("snooperEnabled:" + this.snooperEnabled);
         var1.println("fullscreen:" + this.fullScreen);
         var1.println("enableVsync:" + this.enableVsync);
         var1.println("hideServerAddress:" + this.hideServerAddress);
         var1.println("advancedItemTooltips:" + this.advancedItemTooltips);
         var1.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
         var1.println("showCape:" + this.showCape);
         var1.println("touchscreen:" + this.touchscreen);
         var1.println("overrideWidth:" + this.field_257);
         var1.println("overrideHeight:" + this.field_258);
         var1.println("heldItemTooltips:" + this.heldItemTooltips);
         var1.println("chatHeightFocused:" + this.field_260);
         var1.println("chatHeightUnfocused:" + this.field_259);
         var1.println("chatScale:" + this.chatScale);
         var1.println("chatWidth:" + this.chatWidth);
         var1.println("showInventoryAchievementHint:" + this.showInventoryAchievementHint);
         var1.println("mipmapLevels:" + this.mipmapLevels);
         var1.println("anisotropicFiltering:" + this.anisotropicFiltering);
         var1.println("streamBytesPerPixel:" + this.field_261);
         var1.println("streamMicVolume:" + this.field_262);
         var1.println("streamSystemVolume:" + this.field_263);
         var1.println("streamKbps:" + this.field_264);
         var1.println("streamFps:" + this.field_265);
         var1.println("streamCompression:" + this.field_266);
         var1.println("streamSendMetadata:" + this.streamSendMetadata);
         var1.println("streamPreferredServer:" + this.streamPreferredServer);
         var1.println("streamChatEnabled:" + this.field_267);
         var1.println("streamChatUserFilter:" + this.field_268);
         var1.println("streamMicToggleBehavior:" + this.field_269);
         var1.println("forceUnicodeFont:" + this.forceUnicodeFont);

         for (KeyBinding var5 : this.keyBindings) {
            if (!var5.isCheatBreaker) {
               var1.println("key_" + var5.getKeyDescription() + ":" + var5.getKeyCode());
            }
         }

         for (SoundCategory var6 : SoundCategory.values()) {
            var1.println("soundCategory_" + var6.getCategoryName() + ":" + this.getSoundLevel(var6));
         }

         var1.close();
      } catch (Exception var71) {
         logger.error("Failed to save options", var71);
      }

      this.saveOfOptions();
      this.sendSettingsToServer();
   }

   public float getSoundLevel(SoundCategory par1) {
      return this.mapSoundLevels.containsKey(par1) ? (Float)this.mapSoundLevels.get(par1) : 1.0F;
   }

   public void setSoundLevel(SoundCategory par1, float par2) {
      this.mc.getSoundHandler().setSoundLevel(par1, par2);
      this.mapSoundLevels.put(par1, par2);
   }

   public void sendSettingsToServer() {
      if (this.mc.thePlayer != null) {
         this.mc
            .thePlayer
            .sendQueue
            .addToSendQueue(
               new C15PacketClientSettings(this.language, this.renderDistanceChunks, this.chatVisibility, this.chatColours, this.difficulty, this.showCape)
            );
      }
   }

   public boolean shouldRenderClouds() {
      return this.renderDistanceChunks >= 4 && this.clouds;
   }

   public void loadOfOptions() {
      try {
         File var1 = this.optionsFileOF;
         if (!var1.exists()) {
            var1 = this.optionsFile;
         }

         if (!var1.exists()) {
            return;
         }

         BufferedReader var2 = new BufferedReader(new FileReader(var1));
         String var3 = "";

         while ((var3 = var2.readLine()) != null) {
            try {
               String[] var4 = var3.split(":");
               if (var4[0].equals("ofRenderDistanceChunks") && var4.length >= 2) {
                  this.renderDistanceChunks = Integer.valueOf(var4[1]);
                  this.renderDistanceChunks = Config.limit(this.renderDistanceChunks, 2, 32);
               }

               if (var4[0].equals("ofFogType") && var4.length >= 2) {
                  this.ofFogType = Integer.valueOf(var4[1]);
                  this.ofFogType = Config.limit(this.ofFogType, 1, 3);
               }

               if (var4[0].equals("ofFogStart") && var4.length >= 2) {
                  this.mouseSensitivity_2 = Float.valueOf(var4[1]);
                  if (this.mouseSensitivity_2 < 0.2F) {
                     this.mouseSensitivity_2 = 0.2F;
                  }

                  if (this.mouseSensitivity_2 > 0.81F) {
                     this.mouseSensitivity_2 = 0.8F;
                  }
               }

               if (var4[0].equals("ofMipmapType") && var4.length >= 2) {
                  this.ofMipmapType = Integer.valueOf(var4[1]);
                  this.ofMipmapType = Config.limit(this.ofMipmapType, 0, 3);
               }

               if (var4[0].equals("ofLoadFar") && var4.length >= 2) {
                  this.viewBobbing_2 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofPreloadedChunks") && var4.length >= 2) {
                  this.ofPreloadedChunks = Integer.valueOf(var4[1]);
                  if (this.ofPreloadedChunks < 0) {
                     this.ofPreloadedChunks = 0;
                  }

                  if (this.ofPreloadedChunks > 8) {
                     this.ofPreloadedChunks = 8;
                  }
               }

               if (var4[0].equals("ofOcclusionFancy") && var4.length >= 2) {
                  this.ofOcclusionFancy = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofSmoothFps") && var4.length >= 2) {
                  this.ofSmoothFps = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofSmoothWorld") && var4.length >= 2) {
                  this.field_197 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAoLevel") && var4.length >= 2) {
                  this.ofAoLevel = Float.valueOf(var4[1]);
                  this.ofAoLevel = Config.limit(this.ofAoLevel, 0.0F, 1.0F);
               }

               if (var4[0].equals("ofClouds") && var4.length >= 2) {
                  this.ofClouds = Integer.valueOf(var4[1]);
                  this.ofClouds = Config.limit(this.ofClouds, 0, 3);
               }

               if (var4[0].equals("ofCloudsHeight") && var4.length >= 2) {
                  this.ofCloudsHeight = Float.valueOf(var4[1]);
                  this.ofCloudsHeight = Config.limit(this.ofCloudsHeight, 0.0F, 1.0F);
               }

               if (var4[0].equals("ofTrees") && var4.length >= 2) {
                  this.field_200 = Integer.valueOf(var4[1]);
                  this.field_200 = Config.limit(this.field_200, 0, 2);
               }

               if (var4[0].equals("ofGrass") && var4.length >= 2) {
                  this.field_201 = Integer.valueOf(var4[1]);
                  this.field_201 = Config.limit(this.field_201, 0, 2);
               }

               if (var4[0].equals("ofDroppedItems") && var4.length >= 2) {
                  this.ofDroppedItems = Integer.valueOf(var4[1]);
                  this.ofDroppedItems = Config.limit(this.ofDroppedItems, 0, 2);
               }

               if (var4[0].equals("ofRain") && var4.length >= 2) {
                  this.ofRain = Integer.valueOf(var4[1]);
                  this.ofRain = Config.limit(this.ofRain, 0, 3);
               }

               if (var4[0].equals("ofWater") && var4.length >= 2) {
                  this.field_202 = Integer.valueOf(var4[1]);
                  this.field_202 = Config.limit(this.field_202, 0, 3);
               }

               if (var4[0].equals("ofAnimatedWater") && var4.length >= 2) {
                  this.field_228 = Integer.valueOf(var4[1]);
                  this.field_228 = Config.limit(this.field_228, 0, 2);
               }

               if (var4[0].equals("ofAnimatedLava") && var4.length >= 2) {
                  this.field_229 = Integer.valueOf(var4[1]);
                  this.field_229 = Config.limit(this.field_229, 0, 2);
               }

               if (var4[0].equals("ofAnimatedFire") && var4.length >= 2) {
                  this.field_230 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedPortal") && var4.length >= 2) {
                  this.field_231 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedRedstone") && var4.length >= 2) {
                  this.field_232 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedExplosion") && var4.length >= 2) {
                  this.field_233 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedFlame") && var4.length >= 2) {
                  this.field_234 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedSmoke") && var4.length >= 2) {
                  this.field_235 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofVoidParticles") && var4.length >= 2) {
                  this.field_236 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofWaterParticles") && var4.length >= 2) {
                  this.field_237 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofPortalParticles") && var4.length >= 2) {
                  this.field_239 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofPotionParticles") && var4.length >= 2) {
                  this.field_240 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofDrippingWaterLava") && var4.length >= 2) {
                  this.field_241 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedTerrain") && var4.length >= 2) {
                  this.field_242 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedTextures") && var4.length >= 2) {
                  this.field_244 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAnimatedItems") && var4.length >= 2) {
                  this.field_243 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofRainSplash") && var4.length >= 2) {
                  this.field_238 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofLagometer") && var4.length >= 2) {
                  this.ofLagometer = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofShowFps") && var4.length >= 2) {
                  this.field_206 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAutoSaveTicks") && var4.length >= 2) {
                  this.field_204 = Integer.valueOf(var4[1]);
                  this.field_204 = Config.limit(this.field_204, 40, 40000);
               }

               if (var4[0].equals("ofBetterGrass") && var4.length >= 2) {
                  this.field_203 = Integer.valueOf(var4[1]);
                  this.field_203 = Config.limit(this.field_203, 1, 3);
               }

               if (var4[0].equals("ofConnectedTextures") && var4.length >= 2) {
                  this.field_222 = Integer.valueOf(var4[1]);
                  this.field_222 = Config.limit(this.field_222, 1, 3);
               }

               if (var4[0].equals("ofWeather") && var4.length >= 2) {
                  this.field_207 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofSky") && var4.length >= 2) {
                  this.field_208 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofStars") && var4.length >= 2) {
                  this.field_209 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofSunMoon") && var4.length >= 2) {
                  this.field_210 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofVignette") && var4.length >= 2) {
                  this.ofVignette = Integer.valueOf(var4[1]);
                  this.ofVignette = Config.limit(this.ofVignette, 0, 2);
               }

               if (var4[0].equals("ofChunkUpdates") && var4.length >= 2) {
                  this.ofChunkUpdates = Integer.valueOf(var4[1]);
                  this.ofChunkUpdates = Config.limit(this.ofChunkUpdates, 1, 5);
               }

               if (var4[0].equals("ofChunkLoading") && var4.length >= 2) {
               }

               if (var4[0].equals("ofChunkUpdatesDynamic") && var4.length >= 2) {
                  this.field_212 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofTime") && var4.length >= 2) {
                  this.ofTime = Integer.valueOf(var4[1]);
                  this.ofTime = Config.limit(this.ofTime, 0, 3);
               }

               if (var4[0].equals("ofClearWater") && var4.length >= 2) {
                  this.ofClearWater = Boolean.valueOf(var4[1]);
                  this.updateWaterOpacity();
               }

               if (var4[0].equals("ofDepthFog") && var4.length >= 2) {
                  this.field_213 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofAaLevel") && var4.length >= 2) {
                  this.field_199 = Integer.valueOf(var4[1]);
                  this.field_199 = Config.limit(this.field_199, 0, 16);
               }

               if (var4[0].equals("ofProfiler") && var4.length >= 2) {
                  this.field_205 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofBetterSnow") && var4.length >= 2) {
                  this.field_214 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofSwampColors") && var4.length >= 2) {
                  this.field_215 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofRandomMobs") && var4.length >= 2) {
                  this.field_216 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofSmoothBiomes") && var4.length >= 2) {
                  this.field_217 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofCustomFonts") && var4.length >= 2) {
                  this.field_218 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofCustomColors") && var4.length >= 2) {
                  this.field_219 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofCustomSky") && var4.length >= 2) {
                  this.field_220 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofShowCapes") && var4.length >= 2) {
                  this.field_221 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofNaturalTextures") && var4.length >= 2) {
                  this.field_223 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofLazyChunkLoading") && var4.length >= 2) {
                  this.field_198 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofDynamicFov") && var4.length >= 2) {
                  this.field_226 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofDynamicLights") && var4.length >= 2) {
                  this.field_227 = Integer.valueOf(var4[1]);
                  this.field_227 = Config.limit(this.field_227, 1, 3);
               }

               if (var4[0].equals("ofFullscreenMode") && var4.length >= 2) {
                  this.ofFullscreenMode = var4[1];
               }

               if (var4[0].equals("ofFastMath") && var4.length >= 2) {
                  this.ofFastMath = Boolean.valueOf(var4[1]);
                  MathHelper.fastMath = this.ofFastMath;
               }

               if (var4[0].equals("ofFastRender") && var4.length >= 2) {
                  this.field_224 = Boolean.valueOf(var4[1]);
               }

               if (var4[0].equals("ofTranslucentBlocks") && var4.length >= 2) {
                  this.field_225 = Integer.valueOf(var4[1]);
                  this.field_225 = Config.limit(this.field_225, 1, 2);
               }
            } catch (Exception var51) {
               Config.dbg("Skipping bad option: " + var3);
               var51.printStackTrace();
            }
         }

         KeyBinding.resetKeyBindingArrayAndHash();
         var2.close();
      } catch (Exception var61) {
         Config.warn("Failed to load options");
         var61.printStackTrace();
      }
   }

   public void saveOfOptions() {
      try {
         PrintWriter var1 = new PrintWriter(new FileWriter(this.optionsFileOF));
         var1.println("ofRenderDistanceChunks:" + this.renderDistanceChunks);
         var1.println("ofFogType:" + this.ofFogType);
         var1.println("ofFogStart:" + this.mouseSensitivity_2);
         var1.println("ofMipmapType:" + this.ofMipmapType);
         var1.println("ofLoadFar:" + this.viewBobbing_2);
         var1.println("ofPreloadedChunks:" + this.ofPreloadedChunks);
         var1.println("ofOcclusionFancy:" + this.ofOcclusionFancy);
         var1.println("ofSmoothFps:" + this.ofSmoothFps);
         var1.println("ofSmoothWorld:" + this.field_197);
         var1.println("ofAoLevel:" + this.ofAoLevel);
         var1.println("ofClouds:" + this.ofClouds);
         var1.println("ofCloudsHeight:" + this.ofCloudsHeight);
         var1.println("ofTrees:" + this.field_200);
         var1.println("ofGrass:" + this.field_201);
         var1.println("ofDroppedItems:" + this.ofDroppedItems);
         var1.println("ofRain:" + this.ofRain);
         var1.println("ofWater:" + this.field_202);
         var1.println("ofAnimatedWater:" + this.field_228);
         var1.println("ofAnimatedLava:" + this.field_229);
         var1.println("ofAnimatedFire:" + this.field_230);
         var1.println("ofAnimatedPortal:" + this.field_231);
         var1.println("ofAnimatedRedstone:" + this.field_232);
         var1.println("ofAnimatedExplosion:" + this.field_233);
         var1.println("ofAnimatedFlame:" + this.field_234);
         var1.println("ofAnimatedSmoke:" + this.field_235);
         var1.println("ofVoidParticles:" + this.field_236);
         var1.println("ofWaterParticles:" + this.field_237);
         var1.println("ofPortalParticles:" + this.field_239);
         var1.println("ofPotionParticles:" + this.field_240);
         var1.println("ofDrippingWaterLava:" + this.field_241);
         var1.println("ofAnimatedTerrain:" + this.field_242);
         var1.println("ofAnimatedTextures:" + this.field_244);
         var1.println("ofAnimatedItems:" + this.field_243);
         var1.println("ofRainSplash:" + this.field_238);
         var1.println("ofLagometer:" + this.ofLagometer);
         var1.println("ofShowFps:" + this.field_206);
         var1.println("ofAutoSaveTicks:" + this.field_204);
         var1.println("ofBetterGrass:" + this.field_203);
         var1.println("ofConnectedTextures:" + this.field_222);
         var1.println("ofWeather:" + this.field_207);
         var1.println("ofSky:" + this.field_208);
         var1.println("ofStars:" + this.field_209);
         var1.println("ofSunMoon:" + this.field_210);
         var1.println("ofVignette:" + this.ofVignette);
         var1.println("ofChunkUpdates:" + this.ofChunkUpdates);
         var1.println("ofChunkLoading:" + this.field_211);
         var1.println("ofChunkUpdatesDynamic:" + this.field_212);
         var1.println("ofTime:" + this.ofTime);
         var1.println("ofClearWater:" + this.ofClearWater);
         var1.println("ofDepthFog:" + this.field_213);
         var1.println("ofAaLevel:" + this.field_199);
         var1.println("ofProfiler:" + this.field_205);
         var1.println("ofBetterSnow:" + this.field_214);
         var1.println("ofSwampColors:" + this.field_215);
         var1.println("ofRandomMobs:" + this.field_216);
         var1.println("ofSmoothBiomes:" + this.field_217);
         var1.println("ofCustomFonts:" + this.field_218);
         var1.println("ofCustomColors:" + this.field_219);
         var1.println("ofCustomSky:" + this.field_220);
         var1.println("ofShowCapes:" + this.field_221);
         var1.println("ofNaturalTextures:" + this.field_223);
         var1.println("ofLazyChunkLoading:" + this.field_198);
         var1.println("ofDynamicFov:" + this.field_226);
         var1.println("ofDynamicLights:" + this.field_227);
         var1.println("ofFullscreenMode:" + this.ofFullscreenMode);
         var1.println("ofFastMath:" + this.ofFastMath);
         var1.println("ofFastRender:" + this.field_224);
         var1.println("ofTranslucentBlocks:" + this.field_225);
         var1.close();
      } catch (Exception var21) {
         Config.warn("Failed to save options");
         var21.printStackTrace();
      }
   }

   public void resetSettings() {
      this.renderDistanceChunks = 8;
      this.viewBobbing = true;
      this.anaglyph = false;
      this.advancedOpengl = false;
      this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      this.enableVsync = true;
      this.updateVSync();
      this.mipmapLevels = 4;
      this.anisotropicFiltering = 1;
      this.fancyGraphics = true;
      this.ambientOcclusion = 2;
      this.clouds = true;
      this.fovSetting = 70.0F;
      this.gammaSetting = 0.0F;
      this.guiScale = 0;
      this.particleSetting = 0;
      this.heldItemTooltips = true;
      this.ofFogType = 1;
      this.mouseSensitivity_2 = 0.8F;
      this.ofMipmapType = 0;
      this.viewBobbing_2 = false;
      this.ofPreloadedChunks = 0;
      this.ofOcclusionFancy = false;
      this.ofSmoothFps = false;
      Config.updateAvailableProcessors();
      this.field_197 = Config.isSingleProcessor();
      this.field_198 = Config.isSingleProcessor();
      this.ofFastMath = false;
      this.field_224 = false;
      this.field_225 = 2;
      this.field_226 = true;
      this.field_227 = 3;
      this.ofAoLevel = 1.0F;
      this.field_199 = 0;
      this.ofClouds = 0;
      this.ofCloudsHeight = 0.0F;
      this.field_200 = 0;
      this.field_201 = 0;
      this.ofRain = 0;
      this.field_202 = 0;
      this.field_203 = 3;
      this.field_204 = 4000;
      this.ofLagometer = false;
      this.field_206 = false;
      this.field_205 = false;
      this.field_207 = true;
      this.field_208 = true;
      this.field_209 = true;
      this.field_210 = true;
      this.ofVignette = 0;
      this.ofChunkUpdates = 1;
      this.field_211 = 0;
      this.field_212 = false;
      this.ofTime = 0;
      this.ofClearWater = false;
      this.field_213 = true;
      this.field_214 = false;
      this.ofFullscreenMode = "Default";
      this.field_215 = true;
      this.field_216 = true;
      this.field_217 = true;
      this.field_218 = true;
      this.field_219 = true;
      this.field_220 = true;
      this.field_221 = true;
      this.field_222 = 2;
      this.field_223 = false;
      this.field_228 = 0;
      this.field_229 = 0;
      this.field_230 = true;
      this.field_231 = true;
      this.field_232 = true;
      this.field_233 = true;
      this.field_234 = true;
      this.field_235 = true;
      this.field_236 = true;
      this.field_237 = true;
      this.field_238 = true;
      this.field_239 = true;
      this.field_240 = true;
      this.field_241 = true;
      this.field_242 = true;
      this.field_243 = true;
      this.field_244 = true;
      this.mc.renderGlobal.updateCapes();
      this.updateWaterOpacity();
      this.mc.renderGlobal.setAllRenderersVisible();
      this.mc.refreshResources();
      this.saveOptions();
   }

   public void updateVSync() {
      if (this.enableVsync) {
         // VSync on == uncapped (FPS slider 0 / monitor refresh); a concrete cap is owned by the limiter.
         this.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
      }

      try {
         com.cheatbreaker.client.custom.AngelicaRendererIntegration.setVSyncEnabledIfOpenGL(this.enableVsync);
      } catch (Throwable t) {
         // Never let a driver/context failure rewrite or abort the configured setting.
         // The software pacing fallback in BetterFastRender still enforces the cadence.
         if (!vsyncWarningLogged) {
            vsyncWarningLogged = true;
            System.out.println("[YUKI] VSync backend call failed (keeping setting): " + t);
         }
      }
   }

   private void updateWaterOpacity() {
      if (this.mc.isJava64bit() && this.mc.getIntegratedServer() != null) {
         Config.waterOpacityChanged = true;
      }

      ClearWater.updateWaterOpacity(this, this.mc.theWorld);
   }

   public void updateChunkLoading() {
      if (this.mc.renderGlobal != null) {
         this.mc.renderGlobal.loadRenderers();
      }
   }

   public void setAllAnimations(boolean flag) {
      int var2 = flag ? 0 : 2;
      this.field_228 = var2;
      this.field_229 = var2;
      this.field_230 = flag;
      this.field_231 = flag;
      this.field_232 = flag;
      this.field_233 = flag;
      this.field_234 = flag;
      this.field_235 = flag;
      this.field_236 = flag;
      this.field_237 = flag;
      this.field_238 = flag;
      this.field_239 = flag;
      this.field_240 = flag;
      this.particleSetting = flag ? 0 : 2;
      this.field_241 = flag;
      this.field_242 = flag;
      this.field_243 = flag;
      this.field_244 = flag;
   }

   public static enum Options {
      INVERT_MOUSE("INVERT_MOUSE", 0, "INVERT_MOUSE", 0, "options.invertMouse", false, true),
      SENSITIVITY("SENSITIVITY", 1, "SENSITIVITY", 1, "options.sensitivity", true, false),
      FOV("FOV", 2, "FOV", 2, "options.fov", true, false, 30.0F, 110.0F, 1.0F),
      GAMMA("GAMMA", 3, "GAMMA", 3, "options.gamma", true, false),
      SATURATION("SATURATION", 4, "SATURATION", 4, "options.saturation", true, false),
      RENDER_DISTANCE("RENDER_DISTANCE", 5, "RENDER_DISTANCE", 5, "options.renderDistance", true, false, 2.0F, 16.0F, 1.0F),
      options("VIEW_BOBBING", 6, "VIEW_BOBBING", 6, "options.viewBobbing", false, true),
      options2("ANAGLYPH", 7, "ANAGLYPH", 7, "options.anaglyph", false, true),
      ADVANCED_OPENGL("ADVANCED_OPENGL", 8, "ADVANCED_OPENGL", 8, "options.advancedOpengl", false, true),
      FRAMERATE_LIMIT("FRAMERATE_LIMIT", 9, "FRAMERATE_LIMIT", 9, "options.framerateLimit", true, false, 0.0F, 260.0F, 5.0F),
      FBO_ENABLE("FBO_ENABLE", 10, "FBO_ENABLE", 10, "options.fboEnable", false, true),
      DIFFICULTY("DIFFICULTY", 11, "DIFFICULTY", 11, "options.difficulty", false, false),
      options3("GRAPHICS", 12, "GRAPHICS", 12, "options.graphics", false, false),
      options4("AMBIENT_OCCLUSION", 13, "AMBIENT_OCCLUSION", 13, "options.ao", false, false),
      options5("GUI_SCALE", 14, "GUI_SCALE", 14, "options.guiScale", false, false),
      RENDER_CLOUDS("RENDER_CLOUDS", 15, "RENDER_CLOUDS", 15, "options.renderClouds", false, true),
      PARTICLES("PARTICLES", 16, "PARTICLES", 16, "options.particles", false, false),
      CHAT_VISIBILITY("CHAT_VISIBILITY", 17, "CHAT_VISIBILITY", 17, "options.chat.visibility", false, false),
      options6("CHAT_COLOR", 18, "CHAT_COLOR", 18, "options.chat.color", false, true),
      options7("CHAT_LINKS", 19, "CHAT_LINKS", 19, "options.chat.links", false, true),
      CHAT_OPACITY("CHAT_OPACITY", 20, "CHAT_OPACITY", 20, "options.chat.opacity", true, false),
      options8("CHAT_LINKS_PROMPT", 21, "CHAT_LINKS_PROMPT", 21, "options.chat.links.prompt", false, true),
      SNOOPER_ENABLED("SNOOPER_ENABLED", 22, "SNOOPER_ENABLED", 22, "options.snooper", false, true),
      USE_FULLSCREEN("USE_FULLSCREEN", 23, "USE_FULLSCREEN", 23, "options.fullscreen", false, true),
      ENABLE_VSYNC("ENABLE_VSYNC", 24, "ENABLE_VSYNC", 24, "options.vsync", false, true),
      SHOW_CAPE("SHOW_CAPE", 25, "SHOW_CAPE", 25, "options.showCape", false, true),
      TOUCHSCREEN("TOUCHSCREEN", 26, "TOUCHSCREEN", 26, "options.touchscreen", false, true),
      CHAT_SCALE("CHAT_SCALE", 27, "CHAT_SCALE", 27, "options.chat.scale", true, false),
      options9("CHAT_WIDTH", 28, "CHAT_WIDTH", 28, "options.chat.width", true, false),
      options10("CHAT_HEIGHT_FOCUSED", 29, "CHAT_HEIGHT_FOCUSED", 29, "options.chat.height.focused", true, false),
      options11("CHAT_HEIGHT_UNFOCUSED", 30, "CHAT_HEIGHT_UNFOCUSED", 30, "options.chat.height.unfocused", true, false),
      MIPMAP_LEVELS("MIPMAP_LEVELS", 31, "MIPMAP_LEVELS", 31, "options.mipmapLevels", true, false, 0.0F, 4.0F, 1.0F),
      ANISOTROPIC_FILTERING(
         "ANISOTROPIC_FILTERING", 32, "ANISOTROPIC_FILTERING", 32, "options.anisotropicFiltering", true, false, 1.0F, 16.0F, 0.0F, null, null
      ),
      FORCE_UNICODE_FONT("FORCE_UNICODE_FONT", 33, "FORCE_UNICODE_FONT", 33, "options.forceUnicodeFont", false, true),
      options12("STREAM_BYTES_PER_PIXEL", 34, "STREAM_BYTES_PER_PIXEL", 34, "options.stream.bytesPerPixel", true, false),
      options13("STREAM_VOLUME_MIC", 35, "STREAM_VOLUME_MIC", 35, "options.stream.micVolumne", true, false),
      options14("STREAM_VOLUME_SYSTEM", 36, "STREAM_VOLUME_SYSTEM", 36, "options.stream.systemVolume", true, false),
      options15("STREAM_KBPS", 37, "STREAM_KBPS", 37, "options.stream.kbps", true, false),
      options16("STREAM_FPS", 38, "STREAM_FPS", 38, "options.stream.fps", true, false),
      options17("STREAM_COMPRESSION", 39, "STREAM_COMPRESSION", 39, "options.stream.compression", false, false),
      STREAM_SEND_METADATA("STREAM_SEND_METADATA", 40, "STREAM_SEND_METADATA", 40, "options.stream.sendMetadata", false, true),
      options18("STREAM_CHAT_ENABLED", 41, "STREAM_CHAT_ENABLED", 41, "options.stream.chat.enabled", false, false),
      options19("STREAM_CHAT_USER_FILTER", 42, "STREAM_CHAT_USER_FILTER", 42, "options.stream.chat.userFilter", false, false),
      options20("STREAM_MIC_TOGGLE_BEHAVIOR", 43, "STREAM_MIC_TOGGLE_BEHAVIOR", 43, "options.stream.micToggleBehavior", false, false),
      options21("FOG_FANCY", 44, "FOG", 999, "Fog", false, false),
      options22("FOG_START", 45, "", 999, "Fog Start", false, false),
      MIPMAP_TYPE("MIPMAP_TYPE", 46, "", 999, "Mipmap Type", false, false),
      options23("LOAD_FAR", 47, "", 999, "Load Far", false, false),
      options24("PRELOADED_CHUNKS", 48, "", 999, "Preloaded Chunks", false, false),
      options25("SMOOTH_FPS", 49, "", 999, "Smooth FPS", false, false),
      options26("CLOUDS", 50, "", 999, "Clouds", false, false),
      CLOUD_HEIGHT("CLOUD_HEIGHT", 51, "", 999, "Cloud Height", true, false),
      options27("TREES", 52, "", 999, "Trees", false, false),
      options28("GRASS", 53, "", 999, "Grass", false, false),
      options29("RAIN", 54, "", 999, "Rain & Snow", false, false),
      options30("WATER", 55, "", 999, "Water", false, false),
      options31("ANIMATED_WATER", 56, "", 999, "Water Animated", false, false),
      options32("ANIMATED_LAVA", 57, "", 999, "Lava Animated", false, false),
      options33("ANIMATED_FIRE", 58, "", 999, "Fire Animated", false, false),
      options34("ANIMATED_PORTAL", 59, "", 999, "Portal Animated", false, false),
      AO_LEVEL("AO_LEVEL", 60, "", 999, "Smooth Lighting Level", true, false),
      options35("LAGOMETER", 61, "", 999, "Lagometer", false, false),
      options36("SHOW_FPS", 62, "", 999, "Show FPS", false, false),
      options37("AUTOSAVE_TICKS", 63, "", 999, "Autosave", false, false),
      BETTER_GRASS("BETTER_GRASS", 64, "", 999, "Better Grass", false, false),
      options38("ANIMATED_REDSTONE", 65, "", 999, "Redstone Animated", false, false),
      options39("ANIMATED_EXPLOSION", 66, "", 999, "Explosion Animated", false, false),
      options40("ANIMATED_FLAME", 67, "", 999, "Flame Animated", false, false),
      options41("ANIMATED_SMOKE", 68, "", 999, "Smoke Animated", false, false),
      WEATHER("WEATHER", 69, "", 999, "Weather", false, false),
      options42("SKY", 70, "", 999, "Sky", false, false),
      options43("STARS", 71, "", 999, "Stars", false, false),
      options44("SUN_MOON", 72, "", 999, "Sun & Moon", false, false),
      options45("VIGNETTE", 73, "", 999, "Vignette", false, false),
      options46("CHUNK_UPDATES", 74, "", 999, "Chunk Updates", false, false),
      options47("CHUNK_UPDATES_DYNAMIC", 75, "", 999, "Dynamic Updates", false, false),
      TIME("TIME", 76, "", 999, "Time", false, false),
      CLEAR_WATER("CLEAR_WATER", 77, "", 999, "Clear Water", false, false),
      options48("SMOOTH_WORLD", 78, "", 999, "Smooth World", false, false),
      DEPTH_FOG("DEPTH_FOG", 79, "", 999, "Depth Fog", false, false),
      options49("VOID_PARTICLES", 80, "", 999, "Void Particles", false, false),
      options50("WATER_PARTICLES", 81, "", 999, "Water Particles", false, false),
      options51("RAIN_SPLASH", 82, "", 999, "Rain Splash", false, false),
      options52("PORTAL_PARTICLES", 83, "", 999, "Portal Particles", false, false),
      options53("POTION_PARTICLES", 84, "", 999, "Potion Particles", false, false),
      options54("PROFILER", 85, "", 999, "Debug Profiler", false, false),
      options55("DRIPPING_WATER_LAVA", 86, "", 999, "Dripping Water/Lava", false, false),
      BETTER_SNOW("BETTER_SNOW", 87, "", 999, "Better Snow", false, false),
      options56("FULLSCREEN_MODE", 88, "", 999, "Fullscreen Mode", false, false),
      options57("ANIMATED_TERRAIN", 89, "", 999, "Terrain Animated", false, false),
      options58("ANIMATED_ITEMS", 90, "", 999, "Items Animated", false, false),
      options59("SWAMP_COLORS", 91, "", 999, "Swamp Colors", false, false),
      options60("RANDOM_MOBS", 92, "", 999, "Random Mobs", false, false),
      options61("SMOOTH_BIOMES", 93, "", 999, "Smooth Biomes", false, false),
      options62("CUSTOM_FONTS", 94, "", 999, "Custom Fonts", false, false),
      options63("CUSTOM_COLORS", 95, "", 999, "Custom Colors", false, false),
      SHOW_CAPES("SHOW_CAPES", 96, "", 999, "Show Capes", false, false),
      options64("CONNECTED_TEXTURES", 97, "", 999, "Connected Textures", false, false),
      options65("AA_LEVEL", 98, "", 999, "Antialiasing", false, false),
      ANIMATED_TEXTURES("ANIMATED_TEXTURES", 99, "", 999, "Textures Animated", false, false),
      options66("NATURAL_TEXTURES", 100, "", 999, "Natural Textures", false, false),
      options67("CHUNK_LOADING", 101, "", 999, "Chunk Loading", false, false),
      options68("HELD_ITEM_TOOLTIPS", 102, "", 999, "Held Item Tooltips", false, false),
      options69("DROPPED_ITEMS", 103, "", 999, "Dropped Items", false, false),
      options70("LAZY_CHUNK_LOADING", 104, "", 999, "Lazy Chunk Loading", false, false),
      CUSTOM_SKY("CUSTOM_SKY", 105, "", 999, "Custom Sky", false, false),
      options71("FAST_MATH", 106, "", 999, "Fast Math", false, false),
      options72("FAST_RENDER", 107, "", 999, "Fast Render", false, false),
      options73("TRANSLUCENT_BLOCKS", 108, "", 999, "Translucent Blocks", false, false),
      options74("DYNAMIC_FOV", 109, "", 999, "Dynamic FOV", false, false),
      DYNAMIC_LIGHTS("DYNAMIC_LIGHTS", 110, "", 999, "Dynamic Lights", false, false);

      private final boolean enumFloat;
      private final boolean enumBoolean;
      private final String enumString;
      private final float valueStep;
      private float valueMin;
      private float valueMax;
      private static final GameSettings.Options[] optionsArray = new GameSettings.Options[]{
         INVERT_MOUSE,
         SENSITIVITY,
         FOV,
         GAMMA,
         SATURATION,
         RENDER_DISTANCE,
         options,
         options2,
         ADVANCED_OPENGL,
         FRAMERATE_LIMIT,
         FBO_ENABLE,
         DIFFICULTY,
         options3,
         options4,
         options5,
         RENDER_CLOUDS,
         PARTICLES,
         CHAT_VISIBILITY,
         options6,
         options7,
         CHAT_OPACITY,
         options8,
         SNOOPER_ENABLED,
         USE_FULLSCREEN,
         ENABLE_VSYNC,
         SHOW_CAPE,
         TOUCHSCREEN,
         CHAT_SCALE,
         options9,
         options10,
         options11,
         MIPMAP_LEVELS,
         ANISOTROPIC_FILTERING,
         FORCE_UNICODE_FONT,
         options12,
         options13,
         options14,
         options15,
         options16,
         options17,
         STREAM_SEND_METADATA,
         options18,
         options19,
         options20
      };
      private static final GameSettings.Options[] optionsArray2 = new GameSettings.Options[]{
         INVERT_MOUSE,
         SENSITIVITY,
         FOV,
         GAMMA,
         SATURATION,
         RENDER_DISTANCE,
         options,
         options2,
         ADVANCED_OPENGL,
         FRAMERATE_LIMIT,
         FBO_ENABLE,
         DIFFICULTY,
         options3,
         options4,
         options5,
         RENDER_CLOUDS,
         PARTICLES,
         CHAT_VISIBILITY,
         options6,
         options7,
         CHAT_OPACITY,
         options8,
         SNOOPER_ENABLED,
         USE_FULLSCREEN,
         ENABLE_VSYNC,
         SHOW_CAPE,
         TOUCHSCREEN,
         CHAT_SCALE,
         options9,
         options10,
         options11,
         MIPMAP_LEVELS,
         ANISOTROPIC_FILTERING,
         FORCE_UNICODE_FONT,
         options12,
         options13,
         options14,
         options15,
         options16,
         options17,
         STREAM_SEND_METADATA,
         options18,
         options19,
         options20,
         options21,
         options22,
         MIPMAP_TYPE,
         options23,
         options24,
         options25,
         options26,
         CLOUD_HEIGHT,
         options27,
         options28,
         options29,
         options30,
         options31,
         options32,
         options33,
         options34,
         AO_LEVEL,
         options35,
         options36,
         options37,
         BETTER_GRASS,
         options38,
         options39,
         options40,
         options41,
         WEATHER,
         options42,
         options43,
         options44,
         options45,
         options46,
         options47,
         TIME,
         CLEAR_WATER,
         options48,
         DEPTH_FOG,
         options49,
         options50,
         options51,
         options52,
         options53,
         options54,
         options55,
         BETTER_SNOW,
         options56,
         options57,
         options58,
         options59,
         options60,
         options61,
         options62,
         options63,
         SHOW_CAPES,
         options64,
         options65,
         ANIMATED_TEXTURES,
         options66,
         options67,
         options68,
         options69,
         options70,
         CUSTOM_SKY,
         options71,
         options72,
         options73,
         options74,
         DYNAMIC_LIGHTS
      };

      public static GameSettings.Options getEnumOptions(int par0) {
         for (GameSettings.Options var4 : values()) {
            if (var4.returnEnumOrdinal() == par0) {
               return var4;
            }
         }

         return null;
      }

      private Options(String par3, int par4, String par1Str, int par6, String par3Str, boolean par8, boolean par5) {
         this(par3, par4, par1Str, par6, par3Str, par8, par5, 0.0F, 1.0F, 0.0F);
      }

      private Options(String par3, int par4, String par5, int par6, String par7, boolean par8, boolean par9, float par10, float par11, float par12) {
         this.enumString = par7;
         this.enumFloat = par8;
         this.enumBoolean = par9;
         this.valueMin = par10;
         this.valueMax = par11;
         this.valueStep = par12;
      }

      public boolean getEnumFloat() {
         return this.enumFloat;
      }

      public boolean getEnumBoolean() {
         return this.enumBoolean;
      }

      public int returnEnumOrdinal() {
         return this.ordinal();
      }

      public String getEnumString() {
         return this.enumString;
      }

      public float getValueMax() {
         return this.valueMax;
      }

      public void setValueMax(float par1) {
         this.valueMax = par1;
      }

      public float normalizeValue(float par1) {
         return MathHelper.clamp_float((this.snapToStepClamp(par1) - this.valueMin) / (this.valueMax - this.valueMin), 0.0F, 1.0F);
      }

      public float denormalizeValue(float par1) {
         return this.snapToStepClamp(this.valueMin + (this.valueMax - this.valueMin) * MathHelper.clamp_float(par1, 0.0F, 1.0F));
      }

      public float snapToStepClamp(float par1) {
         par1 = this.snapToStep(par1);
         return MathHelper.clamp_float(par1, this.valueMin, this.valueMax);
      }

      public float snapToStep(float par1) {
         if (this.valueStep > 0.0F) {
            par1 = this.valueStep * (float)Math.round(par1 / this.valueStep);
         }

         return par1;
      }

      private Options(
         String par3, int par4, String par5, int par6, String par7, boolean par8, boolean par9, float par10, float par11, float par12, Object par13
      ) {
         this(par3, par4, par5, par6, par7, par8, par9, par10, par11, par12);
      }

      private Options(String x0, int x1, String x2, int x3, String x4, boolean x5, boolean x6, float x7, float x8, float x9, Object x10, Object x11) {
         this(x0, x1, x2, x3, x4, x5, x6, x7, x8, x9, x10);
      }
   }

   public static final class SwitchOptions {
      public static final int[] $SwitchMap$net$minecraft$client$settings$GameSettings$Options = new int[GameSettings.Options.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.INVERT_MOUSE.ordinal()] = 1;
         } catch (NoSuchFieldError var16) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.options.ordinal()] = 2;
         } catch (NoSuchFieldError var15) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.options2.ordinal()] = 3;
         } catch (NoSuchFieldError var14) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.ADVANCED_OPENGL.ordinal()] = 4;
         } catch (NoSuchFieldError var13) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.FBO_ENABLE.ordinal()] = 5;
         } catch (NoSuchFieldError var12) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.RENDER_CLOUDS.ordinal()] = 6;
         } catch (NoSuchFieldError var11) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.options6.ordinal()] = 7;
         } catch (NoSuchFieldError var10) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.options7.ordinal()] = 8;
         } catch (NoSuchFieldError var9) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.options8.ordinal()] = 9;
         } catch (NoSuchFieldError var8) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.SNOOPER_ENABLED.ordinal()] = 10;
         } catch (NoSuchFieldError var7) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.USE_FULLSCREEN.ordinal()] = 11;
         } catch (NoSuchFieldError var6) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.ENABLE_VSYNC.ordinal()] = 12;
         } catch (NoSuchFieldError var5) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.SHOW_CAPE.ordinal()] = 13;
         } catch (NoSuchFieldError var4) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.TOUCHSCREEN.ordinal()] = 14;
         } catch (NoSuchFieldError var3) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.STREAM_SEND_METADATA.ordinal()] = 15;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$client$settings$GameSettings$Options[GameSettings.Options.FORCE_UNICODE_FONT.ordinal()] = 16;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
