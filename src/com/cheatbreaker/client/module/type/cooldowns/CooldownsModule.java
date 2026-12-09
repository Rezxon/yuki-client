package com.cheatbreaker.client.module.type.cooldowns;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.module.CBModulePlaceGui;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.google.common.eventbus.Subscribe;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.opengl.GL11;

public class CooldownsModule extends AbstractModule {
   private static List<CooldownRenderer> real = new ArrayList<>();
   public Setting colorTheme;
   private Setting listMode;
   private Setting coloredColor;
   private List<CooldownRenderer> fake = new ArrayList<>();

   public CooldownsModule() {
      super("Cooldowns");
      this.setDefaultAnchor(CBGuiAnchor.MIDDLE_TOP);
      this.setDefaultTranslations(0.0F, (float)5);
      this.colorTheme = new Setting(this, "Color Theme").setValue("Bright").method_468(new String[]{"Bright", "Dark", "Colored"});
      this.listMode = new Setting(this, "List Mode").setValue("horizontal").method_468(new String[]{"vertical", "horizontal"});
      this.coloredColor = new Setting(this, "Colored color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.addEvent(TickEvent.class, this::onTick);
      this.addEvent(RenderPreviewEvent.class, this::renderPreview);
      this.addEvent(GuiDrawEvent.class, this::renderReal);
      this.setDefaultState(true);
   }

   public void onTick(TickEvent cBTickEvent) {
      if (!real.isEmpty()) {
         real.removeIf(CooldownRenderer::isTimeOver);
      }

      if (!this.fake.isEmpty()) {
         this.fake.removeIf(CooldownRenderer::isTimeOver);
      }
   }

   @Subscribe
   public void renderPreview(RenderPreviewEvent guiDrawEvent) {
      if (this.isRenderHud()) {
         if (real.isEmpty()) {
            GL11.glPushMatrix();
            if (this.fake.isEmpty()) {
               this.fake.add(new CooldownRenderer("CombatTag", 283, 30000L));
               this.fake.add(new CooldownRenderer("EnderPearl", 368, 12000L));
            }

            this.scaleAndTranslate(guiDrawEvent.method_531());
            float var2 = 1.0F / CheatBreaker.method_338();
            GL11.glScalef(var2, var2, var2);
            boolean var3 = ((String)this.listMode.getValue()).equalsIgnoreCase("vertical");
            byte var4 = 36;
            byte var5 = 36;
            int var6 = var3 ? var4 : this.fake.size() * var4;
            int var7 = var3 ? this.fake.size() * var5 : var5;
            this.setDimensions((float)((int)((float)var6 * var2)), (float)((int)((float)var7 * var2)));

            for (int var8 = 0; var8 < this.fake.size(); var8++) {
               CooldownRenderer var9 = this.fake.get(var8);
               if (((String)this.listMode.getValue()).equalsIgnoreCase("vertical")) {
                  var9.method_595(this.colorTheme, this.width / 2.0F - (float)(var4 / 2), (float)(var8 * var5), this.coloredColor.getColorValue());
               } else {
                  var9.method_595(this.colorTheme, (float)(var8 * var4), 0.0F, this.coloredColor.getColorValue());
               }
            }

            GL11.glPopMatrix();
         }
      }
   }

   @Subscribe
   public void renderReal(GuiDrawEvent guiDrawEvent) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         if (real.size() > 0) {
            this.scaleAndTranslate(guiDrawEvent.getResolution());
            float var2 = 1.0F / CheatBreaker.method_338();
            GL11.glScalef(var2, var2, var2);
            boolean var3 = ((String)this.listMode.getValue()).equalsIgnoreCase("vertical");
            byte var4 = 36;
            byte var5 = 36;
            int var6 = var3 ? var4 : real.size() * var4;
            int var7 = var3 ? real.size() * var5 : var5;
            this.setDimensions((float)((int)((float)var6 * var2)), (float)((int)((float)var7 * var2)));

            for (int var8 = 0; var8 < real.size(); var8++) {
               CooldownRenderer var9 = real.get(var8);
               if (((String)this.listMode.getValue()).equalsIgnoreCase("vertical")) {
                  var9.method_595(this.colorTheme, this.width / 2.0F - (float)(var4 / 2), (float)(var8 * var5), this.coloredColor.getColorValue());
               } else {
                  var9.method_595(this.colorTheme, (float)(var8 * var4), 0.0F, this.coloredColor.getColorValue());
               }
            }
         } else if (!(this.minecraft.currentScreen instanceof CBModulesGui) && !(this.minecraft.currentScreen instanceof CBModulePlaceGui)) {
            this.setDimensions((float)50, (float)24);
            this.scaleAndTranslate(guiDrawEvent.getResolution());
         }

         GL11.glPopMatrix();
      }
   }

   public static void method_356(String name, long duration, int itemId) {
      for (CooldownRenderer var5 : real) {
         if (var5.getName().equalsIgnoreCase(name) && var5.getItemId() == itemId) {
            var5.updateTime();
            var5.setDuration(duration);
            return;
         }
      }

      real.add(new CooldownRenderer(name, itemId, duration));
   }
}
