package com.cheatbreaker.client.module;

import com.cheatbreaker.client.custom.BlockOverlayModule;
import com.cheatbreaker.client.custom.CPSModule;
import com.cheatbreaker.client.custom.ClassicPotAnimationModule;
import com.cheatbreaker.client.custom.ClockModule;
import com.cheatbreaker.client.custom.ComboCounterSimpleModule;
import com.cheatbreaker.client.custom.CooldownsModule;
import com.cheatbreaker.client.custom.CrosshairModule;
import com.cheatbreaker.client.custom.EnchantGlintModule;
import com.cheatbreaker.client.custom.FPSModule;
import com.cheatbreaker.client.custom.HideMods;
import com.cheatbreaker.client.custom.HitColorModule;
import com.cheatbreaker.client.custom.HurtCamModule;
import com.cheatbreaker.client.custom.KeyModModule;
import com.cheatbreaker.client.custom.KeybindFix;
import com.cheatbreaker.client.custom.NametagModule;
import com.cheatbreaker.client.custom.OptimizationModule;
import com.cheatbreaker.client.custom.PackDisplaySimpleModule;
import com.cheatbreaker.client.custom.PingSimpleModule;
import com.cheatbreaker.client.custom.PotionCounterSimpleModule;
import com.cheatbreaker.client.custom.ReachDisplaySimpleModule;
import com.cheatbreaker.client.custom.SaturationSimpleModule;
import com.cheatbreaker.client.custom.ServerAddressSimpleModule;
import com.cheatbreaker.client.custom.StaffBunnyhop;
import com.cheatbreaker.client.custom.TabEditorModule;
import com.cheatbreaker.client.custom.WTapSimpleModule;
import com.cheatbreaker.client.event.EventBus;
import com.cheatbreaker.client.event.type.DisconnectEvent;
import com.cheatbreaker.client.event.type.KeyboardEvent;
import com.cheatbreaker.client.event.type.LoadWorldEvent;
import com.cheatbreaker.client.module.staff.NametagsModule;
import com.cheatbreaker.client.module.staff.NoClipModule;
import com.cheatbreaker.client.module.staff.StaffModule;
import com.cheatbreaker.client.module.staff.TrimpModule;
import com.cheatbreaker.client.module.staff.XRayModule;
import com.cheatbreaker.client.module.type.CoordinatesModule;
import com.cheatbreaker.client.module.type.DirectionHudModule;
import com.cheatbreaker.client.module.type.MiniMapModule;
import com.cheatbreaker.client.module.type.MotionBlurModule;
import com.cheatbreaker.client.module.type.PotionStatusModule;
import com.cheatbreaker.client.module.type.ScoreboardModule;
import com.cheatbreaker.client.module.type.TeammatesModule;
import com.cheatbreaker.client.module.type.armourstatus.ArmourStatusModule;
import com.cheatbreaker.client.module.type.bossbar.BossBarModule;
import com.cheatbreaker.client.module.type.keystrokes.KeystrokesModule;
import com.cheatbreaker.client.module.type.notifications.CBNotificationsModule;
import com.cheatbreaker.client.module.type.togglesprint.ToggleSprintModule;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.PerspectiveHandler;
import com.cheatbreaker.client.util.voicechat.VoiceChat;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
   public final List<AbstractModule> modules = new ArrayList<>();
   public final List<StaffModule> staffModules;
   public final CoordinatesModule coordinatesModule;
   public final MiniMapModule minmap;
   public final ToggleSprintModule toggleSprint;
   public final PotionStatusModule potionStatus;
   public final ArmourStatusModule armourStatus;
   public final KeystrokesModule keyStrokes;
   public final ScoreboardModule scoreboard;
   public final CooldownsModule cooldowns;
   public final CBNotificationsModule notifications;
   public final DirectionHudModule directionHud;
   public final PotionCounterSimpleModule potionCounterSimpleModule;
   public final BossBarModule bossBar;
   public final MotionBlurModule motionBlur;
   public final EnchantGlintModule enchantGlintModule;
   public final CrosshairModule crosshairModule;
   public final HitColorModule hitColor;
   public final ClassicPotAnimationModule classicPotAnimation;
   public final NametagModule nametagModule;
   public final CPSModule cpsModule;
   public final KeyModModule keyModModule;
   public final FPSModule fpsModule;
   public final ComboCounterSimpleModule comboCounterSimpleModule;
   public final WTapSimpleModule wtapCounterSimpleModule = new WTapSimpleModule();
   public final ReachDisplaySimpleModule reachDisplaySimpleModule;
   public final ServerAddressSimpleModule serverAddressSimpleModule;
   public final PingSimpleModule pingSimpleModule;
   public final ClockModule clockModule;
   public final PackDisplaySimpleModule packDisplaySimpleModule;
   public final SaturationSimpleModule saturationSimpleModule;
   public final BlockOverlayModule blockOverlayModule;
   public final OptimizationModule optimizationModule;
   public final TabEditorModule tabEditorModule = new TabEditorModule();
   public final XRayModule xray;
   public final NametagsModule nametagsModule;
   public final NoClipModule noClipModule;
   public final StaffBunnyhop staffBunnyhop;
   public final PerspectiveHandler perspectiveHandler;
   public final TeammatesModule teammatesModule;
   public final VoiceChat voiceChat;
   public TrimpModule IllIllIIIlIIlllIIIllIllII;

   public ModuleManager(EventBus var1) {
      this.coordinatesModule = new CoordinatesModule();
      this.modules.add(this.coordinatesModule);
      this.minmap = new MiniMapModule();
      this.modules.add(this.minmap);
      this.toggleSprint = new ToggleSprintModule();
      this.modules.add(this.toggleSprint);
      this.potionStatus = new PotionStatusModule();
      this.modules.add(this.potionStatus);
      this.armourStatus = new ArmourStatusModule();
      this.modules.add(this.armourStatus);
      this.keyStrokes = new KeystrokesModule();
      this.modules.add(this.keyStrokes);
      this.scoreboard = new ScoreboardModule();
      this.modules.add(this.scoreboard);
      this.cooldowns = new CooldownsModule();
      this.cooldowns.setDefaultState(false);
      CooldownsModule.useEXP.setValue(false);
      this.notifications = new CBNotificationsModule();
      this.modules.add(this.notifications);
      this.modules.add(this.tabEditorModule);
      this.directionHud = new DirectionHudModule();
      this.modules.add(this.directionHud);
      this.crosshairModule = new CrosshairModule();
      this.crosshairModule.setDefaultState(false);
      this.enchantGlintModule = new EnchantGlintModule();
      this.modules.add(this.enchantGlintModule);
      this.bossBar = new BossBarModule();
      this.bossBar.setDefaultState(false);
      this.cpsModule = new CPSModule();
      this.modules.add(this.cpsModule);
      this.fpsModule = new FPSModule();
      this.modules.add(this.fpsModule);
      this.potionCounterSimpleModule = new PotionCounterSimpleModule();
      this.modules.add(this.potionCounterSimpleModule);
      this.comboCounterSimpleModule = new ComboCounterSimpleModule();
      this.comboCounterSimpleModule.setDefaultState(false);
      this.reachDisplaySimpleModule = new ReachDisplaySimpleModule();
      this.reachDisplaySimpleModule.setDefaultState(false);
      this.serverAddressSimpleModule = new ServerAddressSimpleModule();
      this.serverAddressSimpleModule.setDefaultState(false);
      this.pingSimpleModule = new PingSimpleModule();
      this.modules.add(this.pingSimpleModule);
      this.clockModule = new ClockModule();
      this.clockModule.setDefaultState(false);
      this.saturationSimpleModule = new SaturationSimpleModule();
      this.modules.add(this.saturationSimpleModule);
      this.packDisplaySimpleModule = new PackDisplaySimpleModule();
      this.modules.add(this.packDisplaySimpleModule);
      this.motionBlur = new MotionBlurModule();
      this.modules.add(this.motionBlur);
      this.hitColor = new HitColorModule();
      this.modules.add(this.hitColor);
      this.classicPotAnimation = new ClassicPotAnimationModule();
      this.modules.add(this.classicPotAnimation);
      this.nametagModule = new NametagModule();
      this.modules.add(this.nametagModule);
      this.blockOverlayModule = new BlockOverlayModule();
      this.modules.add(this.blockOverlayModule);
      this.optimizationModule = new OptimizationModule();
      this.modules.add(this.optimizationModule);
      this.modules.add(new HurtCamModule());
      this.keyModModule = new KeyModModule();
      this.modules.add(this.keyModModule);
      this.staffModules = new ArrayList<>();
      this.xray = new XRayModule("xray");
      this.staffModules.add(this.xray);
      this.nametagsModule = new NametagsModule("nametags");
      this.staffModules.add(this.nametagsModule);
      this.noClipModule = new NoClipModule("noclip");
      this.staffModules.add(this.noClipModule);
      this.staffBunnyhop = new StaffBunnyhop("bunnyhop");
      this.staffModules.add(this.staffBunnyhop);
      this.voiceChat = new VoiceChat();
      this.perspectiveHandler = new PerspectiveHandler();
      this.teammatesModule = new TeammatesModule();
      this.teammatesModule.method_301(true);
      var1.addEvent(LoadWorldEvent.class, var1x -> this.onLoadWorld(var1x));
      var1.addEvent(KeyboardEvent.class, var1x -> this.onKeyboard(var1x));
      var1.addEvent(DisconnectEvent.class, var1x -> {
         ClientRef.cb.method_344("", "", 0);

         for (AbstractModule var2 : this.staffModules) {
            var2.setState(false);
            var2.setStaffModuleEnabled(false);
         }
      });
      new KeybindFix();
      HideMods.apply(this);
   }

   private void onLoadWorld(LoadWorldEvent var1) {
      if ((Integer)ClientRef.cb.getGlobalSettings().worldTime.getValue() != -14490) {
         var1.getWorld().setWorldTime((long)((Integer)ClientRef.cb.getGlobalSettings().worldTime.getValue()).intValue());
      }
   }

   private void onKeyboard(KeyboardEvent var1) {
      if (var1.getKeyboardKey() != 0) {
         for (StaffModule var2 : this.staffModules) {
            StaffModule var5 = var2;
            if (var5.isDefaultState() && (Integer)var5.getKeybindSetting().getValue() == var1.getKeyboardKey()) {
               var5.setState(!var2.isIsEditable());
            }
         }
      }
   }

   /**
    * Registers an external module provided by an authorized integration.
    * Returns false for null/duplicate modules.
    */
   public synchronized boolean registerExternalModule(AbstractModule module) {
      if (module == null) {
         return false;
      }
      for (AbstractModule existing : this.modules) {
         if (existing == module) {
            return false;
         }
         if (existing.getClass().getName().equals(module.getClass().getName())) {
            return false;
         }
         if (existing.getName() != null && module.getName() != null && existing.getName().equalsIgnoreCase(module.getName())) {
            return false;
         }
      }
      this.modules.add(module);
      if (module.isIsEditable()) {
         module.addAllEvents();
      }
      return true;
   }
}
