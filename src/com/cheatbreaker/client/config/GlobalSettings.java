package com.cheatbreaker.client.config;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.HideSettings;
import com.cheatbreaker.client.network.messages.Message;
import com.cheatbreaker.client.ui.element.type.ColorPickerColorElement;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.dash.DashUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.apache.commons.lang3.ArrayUtils;

public class GlobalSettings {
   public KeyBinding keyBinding;
   public KeyBinding keyBinding2;
   public KeyBinding keyBinding3;
   public KeyBinding keyBinding4;
   public KeyBinding keyBinding5;
   public KeyBinding toggleChat;
   public KeyBinding toggleScoreboard;
   public final List<Setting> settingsList = new ArrayList<>();
   private List<String[]> list;
   private List<String> list2;
   public boolean isDebug = false;
   public String string = "http://moosecbapi.000webhostapp.com/crash-report-upload.php";
   public String string2 = "http://moosecbapi.000webhostapp.com/debug-upload.php";
   public String string3 = "https://cheatbreaker.com/api/cosmetic/";
   public String string4 = "https://cheatbreaker.com/api/cosmetic/all";
   public String mojangStatusURL = "https://status.mojang.com/check";
   public int reconnectTime = 60;
   public boolean field_134 = true;
   private Setting label;
   public Setting microphone;
   public Setting radioVolume;
   public Setting microphoneVolume2;
   public Setting speakerVolume;
   public Setting pinRadio;
   public Setting muteCheatBreakerSounds;
   private Setting label2;
   public Setting enableFpsBoost;
   public Setting slowChunkLoading;
   public Setting fullBright;
   public Setting entityShadows;
   public Setting fireOnEntities;
   public Setting fireInFirstPerson;
   public Setting useCustomFPSLimiter;
   public Setting customFPSLimit;
   public Setting limitWhenUnfocused;
   public Setting unfocusedFPS;
   public Setting mainMenuFPS;
   private Setting label3;
   public Setting enableTeamView;
   public Setting showDistance;
   public Setting showOffScreenMarker;
   private Setting microphoneVolume;
   public Setting guiBlur;
   public Setting blurType;
   public Setting worldTime;
   public Setting streamerMode;
   public Setting lookView;
   public Setting toggleFreelook;
   public Setting displayMode;
   public Setting unfullscreenWhenNotInFocus;
   public Setting snapModules;
   public Setting showModName;
   public Setting useBackgroundOverlay;
   private Setting fpsBoostLabel;
   public Setting customCrosshair;
   public Setting showChatBackground;
   public Setting chatInputBackground;
   public Setting chatHeightFix;
   public Setting unlimitedChat;
   public Setting clearChatOnRelog;
   public Setting bobScreen;
   public Setting bobHand;
   public Setting bobHand2;
   public Setting bobbingIntensity;
   public Setting shutterSound;
   public Setting sendScreenshotMessage;
   public Setting compactOptions;
   public Setting copyAutomatically;
   public Setting openOption;
   public Setting copyOption;
   public Setting uploadOption;
   public Setting keybindFix;
   public Setting excludeSneakKeybind;
   public Setting excludeThrowKeybind;
   public Setting generalSettingsLabel;
   public Setting showPotionInfo;
   public Setting shiftEffects;
   public Setting showAchievements;
   public Setting forceVignette;
   public Setting vignetteOpacity;
   public Setting fireOpacity;
   public Setting fireYPosition;
   public Setting cameraShakeD;
   public Setting cameraShakeV;
   public Setting fixYRotation;
   public Setting rotate3DItemsTowardsPlayer;
   private Setting modScaling;
   private Setting modScalingMultiplier;
   private Setting crosshairScaling;
   private Setting crosshairScalingMultiplier;
   private Setting hotbarScaling;
   private Setting hotbarScalingMultiplier;
   private Setting inventoryScaling;
   private Setting inventoryScalingMultiplier;
   private Setting rpcSettings;
   public Setting showRPC;
   public Setting showServer;
   public Setting showAccount;
   public Setting clearGlass;
   public Setting redString;
   public Setting transparentBackground2;
   public Setting inventoryBackground;
   private final Setting packSettingsLabel;
   public Setting packMenu;
   public Setting transparentBackground;
   public Setting packFolderInfo;
   public Setting packFolderIcons;
   public Setting packIcons;
   public Setting packDescriptions;
   public Setting packSearchBar;
   public Setting packSortMethod;
   public Setting packSmoothScrolling;
   public Setting packListBackgroundColor;
   private Setting crosshairSettingsLabel;
   public Setting setting;
   public Setting setting2;
   public Setting setting3;
   public Setting setting4;
   public Setting setting5;
   public Setting setting6;
   private Setting colorOptionsLabel;
   public Setting defaultColor;
   public List<ColorPickerColorElement> favouriteColors = new ArrayList<>();
   public List<ColorPickerColorElement> list3 = new ArrayList<>();
   public final CheatBreaker cb;
   private Setting overallSettings;

   public GlobalSettings() {
      this.cb = ClientRef.cb;
      String[] microphones = CheatBreaker.method_336();
      this.label = new Setting(this.settingsList, "label").setValue("Audio Settings");
      if (microphones.length > 0) {
         this.microphone = new Setting(this.settingsList, "Microphone").setValue(microphones[0]).method_468(microphones).onChange(var0 -> {
            try {
               System.out.println("[CB] Updated audio device!");
               Message.h(CheatBreaker.method_331((String)var0));
            } catch (UnsatisfiedLinkError var3) {
            }
         });
      } else {
         this.microphone = new Setting(this.settingsList, "Microphone").setValue("Unknown").setDefaultValue("Unknown").onChange(var0 -> {
            try {
               System.out.println("[CB] Updated audio device!");
               Message.h(CheatBreaker.method_331((String)var0));
            } catch (UnsatisfiedLinkError var3) {
            }
         });
      }

      this.muteCheatBreakerSounds = new Setting(this.settingsList, "Mute Yuki sounds").setValue(false);
      this.pinRadio = new Setting(this.settingsList, "Pin Radio Player").setValue(false);
      this.radioVolume = new Setting(this.settingsList, "Radio Volume").onChange(var0 -> {
         if (DashUtil.isPlayerNotNull()) {
            DashUtil.getDashPlayer().setFloatControlValue(Float.parseFloat(var0.toString()));
         }
      }).setValue(85).method_467(0, 100);
      this.microphoneVolume2 = new Setting(this.settingsList, "Microphone Volume").onChange(var0 -> {
         try {
            Message.l(Float.parseFloat(var0.toString()));
         } catch (UnsatisfiedLinkError var2x) {
         }
      }).setValue(70).method_467(0, 100);
      this.speakerVolume = new Setting(this.settingsList, "Speaker Volume").onChange(volume -> {
         try {
            float var1x = 20000.0F / (float)(20000 - Math.max(0, Math.min(19500, (Integer)volume * 195)));
            Message.m(var1x);
         } catch (UnsatisfiedLinkError var2x) {
         }
      }).setValue(85).method_467(0, 100);
      this.label2 = new Setting(this.settingsList, "label").setValue("FPS Boost");
      this.enableFpsBoost = new Setting(this.settingsList, "Enable FPS Boost").setValue(true);
      this.slowChunkLoading = new Setting(this.settingsList, "Slow chunk loading (%)").method_467(1, 100).setValue(10);
      this.fullBright = new Setting(this.settingsList, "Fullbright").setValue(true);
      this.entityShadows = new Setting(this.settingsList, "Entity Shadows").setValue(true);
      this.fireOnEntities = new Setting(this.settingsList, "Fire on entities").setValue(true);
      this.fireInFirstPerson = new Setting(this.settingsList, "Fire in first person").setValue(true);
      new Setting(this.settingsList, "label").setValue("FPS Limiting Settings");
      this.useCustomFPSLimiter = new Setting(this.settingsList, "Use Custom FPS Limiter").setValue(false);
      this.customFPSLimit = new Setting(this.settingsList, "Maximum FPS").method_467(5, 1000).setValue(390);
      this.limitWhenUnfocused = new Setting(this.settingsList, "Limit When Game is Unfocused").setValue(false);
      this.unfocusedFPS = new Setting(this.settingsList, "Unfocused FPS").method_467(15, 390).setValue(60);
      // Performance build: the main menu is a real rendered scene (skybox/backdrop) and
      // holding it at 90 FPS makes the client look slow before a match. 500 is the
      // slider maximum, so a fresh profile runs the menu as fast as the renderer can.
      this.mainMenuFPS = new Setting(this.settingsList, "Main Menu FPS").method_467(30, 500).setValue(500);
      this.label3 = new Setting(this.settingsList, "label").setValue("Team View Settings");
      this.enableTeamView = new Setting(this.settingsList, "Enable Team View").setValue(true);
      this.showOffScreenMarker = new Setting(this.settingsList, "Show off-screen marker").setValue(true);
      this.showDistance = new Setting(this.settingsList, "Show distance").setValue(true);
      this.microphoneVolume = new Setting(this.settingsList, "label").setValue("General Settings");
      this.guiBlur = new Setting(this.settingsList, "GUI Blur").setValue(false);
      this.worldTime = new Setting(this.settingsList, "World Time").setValue(-14490).method_467(-22880, -6100);
      this.streamerMode = new Setting(this.settingsList, "Streamer Mode").setValue(false);
      this.lookView = new Setting(this.settingsList, "Look View").setValue("Third").method_468(new String[]{"Third", "Reverse", "First"});
      this.snapModules = new Setting(this.settingsList, "Snap mods to other mods (GUI)").setValue(true);
      this.showModName = new Setting(this.settingsList, "Show mod name (GUI)").setValue(true);
      this.useBackgroundOverlay = new Setting(this.settingsList, "Use Background Overlay (GUI)").setValue(true);
      this.displayMode = new Setting(this.settingsList, "Display Mode")
         .method_468("Fullscreen", "Borderless Fullscreen", "Windowed")
         .setValue("Fullscreen")
         .setDefaultValue("Fullscreen")
         .onChange(var0 -> {
            String mode = String.valueOf(var0);
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && !mode.equals(mc.getDisplayMode())) {
               mc.applyDisplayMode(mode);
            }
         });
      this.unfullscreenWhenNotInFocus = new Setting(this.settingsList, "Unfullscreen When Unfocused").setValue(false);
      this.fpsBoostLabel = new Setting(this.settingsList, "label").setValue("Render Settings");
      this.showPotionInfo = new Setting(this.settingsList, "Show Potion info in inventory").setValue(true);
      this.shiftEffects = new Setting(this.settingsList, "Shift Potion info in inventory").setValue(false);
      this.showAchievements = new Setting(this.settingsList, "Show Achievements").setValue(true);
      this.forceVignette = new Setting(this.settingsList, "Force Vignette").setValue(false);
      this.vignetteOpacity = new Setting(this.settingsList, "Forced Vignette Opacity").method_467(0.0F, 1.0F).setValue(1.0F);
      this.fireOpacity = new Setting(this.settingsList, "First Person Fire Opacity").method_467(0.0F, 1.0F).setValue(0.9F);
      this.fireYPosition = new Setting(this.settingsList, "First Person Fire Y Position").method_467(-1.0F, 0.0F).setValue(-0.3F);
      this.fixYRotation = new Setting(this.settingsList, "Rotate Dropped items towards camera").setValue(false);
      this.rotate3DItemsTowardsPlayer = new Setting(this.settingsList, "Make 3D items face the player").setValue(false);
      this.customCrosshair = new Setting(this.settingsList, "Show HUD while in debug view").setValue(false);
      this.clearGlass = new Setting(this.settingsList, "Clear Glass").setValue("OFF").method_468(new String[]{"OFF", "REGULAR", "ALL"});
      this.redString = new Setting(this.settingsList, "Red String").setValue(false);
      this.transparentBackground2 = new Setting(this.settingsList, "Transparent background").setValue(false);
      this.inventoryBackground = new Setting(this.settingsList, "Inventory background").setValue(true);
      this.packSettingsLabel = new Setting(this.settingsList, "label").setValue("Resource Pack Settings");
      this.packMenu = new Setting(this.settingsList, "New Pack Menu (Debugging)").setValue(true);
      this.transparentBackground = new Setting(this.settingsList, "Transparent background (alt)").setValue(false);
      this.packFolderInfo = new Setting(this.settingsList, "Show Pack Folder Information").setValue(true);
      this.packFolderIcons = new Setting(this.settingsList, "Show Pack Folder Icons").setValue(true);
      this.packIcons = new Setting(this.settingsList, "Show Pack Icons").setValue(true);
      this.packDescriptions = new Setting(this.settingsList, "Show Pack Descriptions").setValue(true);
      this.packSearchBar = new Setting(this.settingsList, "Show Search Bar").setValue(true);
      this.packSortMethod = new Setting(this.settingsList, "Sort Method").setValue("A-Z").method_468(new String[]{"A-Z", "Z-A"});
      this.packSmoothScrolling = new Setting(this.settingsList, "Smooth Scrolling").setValue(false);
      this.packListBackgroundColor = new Setting(this.settingsList, "List Background color")
         .setValue(Integer.MIN_VALUE)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      new Setting(this.settingsList, "label").setValue("View Bobbing Settings");
      this.bobScreen = new Setting(this.settingsList, "Bob screen").setValue(true);
      this.bobHand = new Setting(this.settingsList, "Bob hand").setValue(true);
      this.bobbingIntensity = new Setting(this.settingsList, "Bobbing Intensity").method_467(0.0F, 1.0F).setValue(1.0F);
      new Setting(this.settingsList, "label").setValue("Chat Settings");
      this.showChatBackground = new Setting(this.settingsList, "Show chat background").setValue("ON").method_468(new String[]{"ON", "While Typing", "OFF"});
      this.chatInputBackground = new Setting(this.settingsList, "Show chat input field background").setValue(true);
      this.chatHeightFix = new Setting(this.settingsList, "Chat Height Fix").setValue(false);
      this.unlimitedChat = new Setting(this.settingsList, "Unlimited Chat").setValue(false);
      this.clearChatOnRelog = new Setting(this.settingsList, "Clear Chat on Relog").setValue(true);
      new Setting(this.settingsList, "label").setValue("Screenshot Settings");
      this.shutterSound = new Setting(this.settingsList, "Make Shutter Sound").setValue(true);
      this.copyAutomatically = new Setting(this.settingsList, "Copy Screenshot Automatically").setValue(false);
      this.sendScreenshotMessage = new Setting(this.settingsList, "Send Message").setValue(true);
      this.compactOptions = new Setting(this.settingsList, "Compact Options").setValue(false).setParent(this.sendScreenshotMessage);
      this.openOption = new Setting(this.settingsList, "Show Open Option").setValue(true).setParent(this.sendScreenshotMessage);
      this.copyOption = new Setting(this.settingsList, "Show Copy Option").setValue(true).setParent(this.sendScreenshotMessage);
      this.uploadOption = new Setting(this.settingsList, "Show Upload Option").setValue(true).setParent(this.sendScreenshotMessage);
      new Setting(this.settingsList, "label").setValue("Keybind Handling Settings");
      this.keybindFix = new Setting(this.settingsList, "Modern Keybind Handing").setValue(true);
      this.excludeSneakKeybind = new Setting(this.settingsList, "Exclude Sneak Keybind").setValue(true);
      this.excludeThrowKeybind = new Setting(this.settingsList, "Exclude Block/Throw Keybind").setValue(true);
      this.rpcSettings = new Setting(this.settingsList, "label").setValue("Discord Rich Presence Settings");
      this.showRPC = new Setting(this.settingsList, "Show Discord Rich Presence").setValue(true);
      this.showServer = new Setting(this.settingsList, "Show server you're on").setValue(true).setParent(this.showRPC);
      this.showAccount = new Setting(this.settingsList, "Show account you're on").setValue(true).setParent(this.showRPC);
      this.colorOptionsLabel = new Setting(this.settingsList, "label").setValue("Color Options");
      this.defaultColor = new Setting(this.settingsList, "Default color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.list = new ArrayList<>();
      this.list.add(new String[]{"Minemen Club", "minemen.club"});
      this.list2 = new ArrayList<>();
      this.list2.add("xyz.com");
      GameSettings var2 = Minecraft.getMinecraft().gameSettings;
      this.keyBinding3 = new KeyBinding("Voice Chat", 47, "Yuki Client", true);
      this.keyBinding = new KeyBinding("Open Menu", 54, "Yuki Client", true);
      this.keyBinding2 = new KeyBinding("Open Voice Menu", 25, "Yuki Client", true);
      this.keyBinding4 = new KeyBinding("Drag to look", 56, "Yuki Client", true);
      this.keyBinding5 = new KeyBinding("Hide name plates", 0, "Yuki Client", true);
      this.toggleChat = new KeyBinding("Toggle Chat", 0, "Yuki Client", true);
      this.toggleScoreboard = new KeyBinding("Toggle Scoreboard", 0, "Yuki Client", true);
      var2.keyBindings = ArrayUtils.addAll(
         var2.keyBindings, this.keyBinding3, this.keyBinding, this.keyBinding2, this.keyBinding4, this.keyBinding5, this.toggleChat, this.toggleScoreboard
      );
      HideSettings.apply(this);
   }

   public boolean isFavouriteColor(int n) {
      for (ColorPickerColorElement var3 : this.favouriteColors) {
         if (var3.color == n) {
            return true;
         }
      }

      return false;
   }

   public void removeFavouriteColor(int n) {
      this.favouriteColors.removeIf(var1xx -> var1xx.color == n);
   }

   public List<String[]> method_50() {
      return this.list;
   }

   public List<String> method_49() {
      return this.list2;
   }

   public Setting getCrosshairSettingsLabel() {
      return this.crosshairSettingsLabel;
   }
}
