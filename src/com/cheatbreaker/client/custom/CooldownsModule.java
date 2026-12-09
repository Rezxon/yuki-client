package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.type.cooldowns.CooldownRenderer;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.google.common.eventbus.Subscribe;
import java.util.ArrayList;
import java.util.List;

public class CooldownsModule extends AbstractModule {
   private static List<CooldownRenderer> real = new ArrayList<>();
   public Setting colorTheme;
   private Setting listMode;
   public static Setting useEXP;
   public static Setting decimals;
   public static Setting radius;
   private Setting coloredColor;
   private List<CooldownRenderer> fake = new ArrayList<>();

   public CooldownsModule() {
      super("Cooldowns");
      this.setDefaultAnchor(CBGuiAnchor.MIDDLE_TOP);
      this.setDefaultTranslations(0.0F, 5.0F);
      this.colorTheme = new Setting(this, "Color Theme").setValue("Bright").method_468(new String[]{"Bright", "Dark", "Colored"});
      this.listMode = new Setting(this, "List Mode").setValue("horizontal").method_468(new String[]{"vertical", "horizontal"});
      useEXP = new Setting(this, "Use Pearl Cooldown via XP").setValue(true);
      decimals = new Setting(this, "Decimals").setValue(1).method_467(0, 3);
      this.coloredColor = new Setting(this, "Colored color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setDescription("Allows servers to display items or abilities that are on cooldown.");
      this.setCreators(new String[]{"OpTic"});
      this.addEvent(TickEvent.class, this::onTick);
      this.addEvent(RenderPreviewEvent.class, this::renderPreview);
      this.addEvent(GuiDrawEvent.class, this::renderReal);
      this.setDefaultState(true);
   }

   public void onTick(Object var1) {
   }

   @Subscribe
   public void renderPreview(Object var1) {
   }

   @Subscribe
   public void renderReal(Object var1) {
   }

   public static void method_2(String var0, long var1, int var3) {
   }
}
