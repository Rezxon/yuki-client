package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.custom.opt.OptCategory;
import com.cheatbreaker.client.custom.opt.OptEntry;
import com.cheatbreaker.client.custom.opt.OptRegistry;
import com.cheatbreaker.client.module.AbstractModule;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class OptimizationModule extends AbstractModule {
   private boolean syncing;

   public OptimizationModule() {
      super("Optimizations");
      this.setDescription("Performance optimizations. Master toggle enables/disables all optimization features.");
      this.setDefaultState(true);
      this.setRenderHud(false);
      this.setStaffModuleEnabled(false);
      this.setPreviewLabel("OPT", 2.0F);

      OptRegistry.init();
      rebuildSettings();
   }

   private void rebuildSettings() {
      List<Setting> settings = new ArrayList<Setting>();

      Setting master = new Setting("Enable Optimizations");
      master.setValue(Boolean.valueOf(OptRegistry.isMasterEnabled()), false);
      master.onChange(new Consumer<Object>() {
         @Override
         public void accept(Object o) {
            if (syncing) return;
            syncing = true;
            try {
               OptRegistry.setMasterEnabled(Boolean.TRUE.equals(o));
               setState(Boolean.TRUE.equals(o));
            } finally {
               syncing = false;
            }
         }
      });
      settings.add(master);

      // Keep legacy system optimization controls accessible
      settings.add(OptimizationSettings.headerSetting("SYSTEM"));
      settings.add(OptimizationSettings.cpuSetSetting());
      settings.add(OptimizationSettings.gpuPrioritySetting());
      settings.add(OptimizationSettings.winPrioritySetting());

      for (OptCategory cat : OptCategory.values()) {
         settings.add(OptimizationSettings.headerSetting(cat.label.toUpperCase()));
         for (OptEntry e : OptRegistry.all()) {
            if (e.category != cat) continue;
            Setting s = e.setting;
            // Ensure changes persist through OptRegistry save
            s.onChange(new Consumer<Object>() {
               @Override
               public void accept(Object o) {
                  // Persist and apply immediately. The registry previously only
                  // applied on startup/master-toggle, so single settings looked
                  // like they did nothing until the client was restarted.
                  try { OptRegistry.apply(); } catch (Throwable ignored) {}
                  try { OptRegistry.save(); } catch (Throwable ignored) {}
               }
            });
            settings.add(s);
         }
      }

      this.setSettingsList(settings);
      this.getDefaultSettingsValues().clear();
      for (Setting s : settings) this.getDefaultSettingsValues().add(s.getValue());
   }

   @Override
   public void setState(boolean state) {
      super.setState(state);
      if (syncing) return;
      syncing = true;
      try {
         OptRegistry.setMasterEnabled(state);
         // sync master setting UI value
         for (Setting s : getSettingsList()) {
            if ("Enable Optimizations".equals(s.getLabel())) {
               s.setValue(Boolean.valueOf(state), false);
               break;
            }
         }
      } catch (Throwable ignored) {
      } finally {
         syncing = false;
      }
   }
}
