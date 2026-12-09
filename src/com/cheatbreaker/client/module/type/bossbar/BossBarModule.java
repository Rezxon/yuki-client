package com.cheatbreaker.client.module.type.bossbar;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import net.minecraft.util.ResourceLocation;

public class BossBarModule extends AbstractModule {
   private Setting textColor;
   private Setting renderHealth;
   private Setting renderText;
   private Setting textShadow;
   private Setting bossTexture;
   public static final ResourceLocation defaultBossBar = new ResourceLocation("textures/gui/defaultbossbar.png");
   public static final ResourceLocation lunarBossBar = new ResourceLocation("textures/gui/lunarbossbar.png");
   private Setting customBossBarColor;

   public BossBarModule() {
      super("Boss bar");
      this.setDefaultAnchor(CBGuiAnchor.MIDDLE_TOP);
      this.renderText = new Setting(this, "Render Text").setValue(true);
      this.renderHealth = new Setting(this, "Render Health").setValue(true);
      this.textShadow = new Setting(this, "Text Shadow").setValue(true);
      this.bossTexture = new Setting(this, "Boss Bar Texture").setValue("Texture Pack").method_468(new String[]{"Texture Pack", "Default", "Lunar"});
      this.textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.customBossBarColor = new Setting(this, "Custom Boss Bar Color").setValue(-65337).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewLabel("Boss Bar", 1.0F);
      this.setDescription("Displays the current boss and health.");
      this.addEvent(GuiDrawEvent.class, this::method_272);
      this.addEvent(RenderPreviewEvent.class, this::onPreviewDraw);
      this.setDefaultState(true);
   }

   public void onPreviewDraw(Object var1) {
   }

   public void method_272(Object var1) {
   }

   public void render(String var1, float var2) {
   }
}
