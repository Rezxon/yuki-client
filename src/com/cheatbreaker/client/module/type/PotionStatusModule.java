package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.module.CBPositionEnum;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

public class PotionStatusModule extends AbstractModule {
   private final Setting showWhileTying;
   private final Setting showWhileTyping;
   private final Setting effectName;
   private final Setting showIcon;
   public Setting showPotionInfoInInventory;
   private final Setting textShadow;
   private final Setting showEffectName;
   private final Setting nameColor;
   private final Setting durationColor;
   private final Setting label;
   private final Setting blink;
   private final Setting blinkDuration;
   private final Setting effectNameBlink;
   private final Setting effectIconBlink;
   private final Setting durationBlink;
   private final Setting blinkSpeed;
   private final Setting effectSpacing;
   private Setting iconSize;
   private final ResourceLocation inventoryBackground = new ResourceLocation("textures/gui/container/inventory.png");
   private int ticks = 0;
   public static Map colorsForPotions = new Builder<Integer, Integer>()
      .put(1, -11141121)
      .put(2, -10851199)
      .put(3, -2506685)
      .put(4, -11910633)
      .put(5, -7134173)
      .put(8, -1)
      .put(10, -3318613)
      .put(12, -1795526)
      .put(13, -13741415)
      .put(14, -8420462)
      .put(15, -14737629)
      .put(16, -14737503)
      .put(17, -10979757)
      .put(18, -12038840)
      .put(19, -11627727)
      .put(20, -13293017)
      .put(22, -14331227)
      .build();
   public static Map colorsForPotions1 = new Builder<Integer, Integer>()
      .put(1, -7405569)
      .put(2, -10528630)
      .put(3, -10240)
      .put(4, -9728589)
      .put(5, -5177344)
      .put(8, -2097153)
      .put(10, -36483)
      .put(11, -11511440)
      .put(12, -24259)
      .put(13, -7229441)
      .put(14, -5592406)
      .put(15, -7975034)
      .put(16, -14263332)
      .put(17, -11818424)
      .put(18, -9474163)
      .put(19, -14689758)
      .put(20, -5276243)
      .put(22, -7866)
      .build();
   private final Setting colorNameBasedOnEffect;
   private final Setting colorDurationBasedOnEffect;
   private final Setting texturePackOverrideColors;
   private final Setting colorType;
   private final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)§[0-9A-F]");
   private final Setting excludeSpecificTime;
   private final Setting excludeDuration;
   private final Setting excludePerm;
   private final Setting excludeSpeed;
   private final Setting excludeSlowness;
   private final Setting excludeStrength;
   private final Setting excludeJumpBoost;
   private final Setting excludeRegen;
   private final Setting excludeAbsorption;
   private final Setting excludeRes;
   private final Setting excludeFireRes;
   private final Setting excludeWaterBreathing;
   private final Setting excludeNightVision;
   private final Setting excludeBlindness;
   private final Setting excludeNausea;
   private final Setting excludeWeakness;
   private final Setting excludeHunger;
   private final Setting excludePoison;
   private final Setting excludeWither;
   private final Setting excludeHaste;
   private final Setting excludeMiningFatigue;
   private final Setting excludeInvis;

   public PotionStatusModule() {
      super("Potion Effects");
      this.setDefaultState(false);
      this.setDefaultAnchor(CBGuiAnchor.LEFT_MIDDLE);
      this.showWhileTying = new Setting(this, "label").setValue("General Options");
      this.showWhileTyping = new Setting(this, "Show While Typing").setValue(true);
      this.effectName = new Setting(this, "Effect Name").setValue(true);
      this.showIcon = new Setting(this, "Show Icon").setValue(true);
      this.showPotionInfoInInventory = new Setting(this, "Show Potion info in inventory").setValue(false);
      this.textShadow = new Setting(this, "Text Shadow").setValue(true);
      this.effectSpacing = new Setting(this, "Effect Spacing").setValue(4.0F).method_467(0.0F, 15.0F);
      this.label = new Setting(this, "label").setValue("Blink Options");
      this.blink = new Setting(this, "Blink").setValue(true);
      this.effectNameBlink = new Setting(this, "Make Effect Name Text Blink").setValue(false).setParent(this.blink);
      this.effectIconBlink = new Setting(this, "Make Effect Icon Blink").setValue(false).setParent(this.blink);
      this.durationBlink = new Setting(this, "Make Duration Text Blink").setValue(true).setParent(this.blink);
      this.blinkDuration = new Setting(this, "Blink Duration").setValue(10).method_467(2, 20).setParent(this.blink);
      this.blinkSpeed = new Setting(this, "Blink Speed").setValue(10).method_467(2, 20).setParent(this.blink);
      this.showEffectName = new Setting(this, "label").setValue("Color Options");
      this.texturePackOverrideColors = new Setting(this, "Override Colors With Packs").setValue(true);
      this.colorNameBasedOnEffect = new Setting(this, "Color Name Based On").setValue("Static").method_468(new String[]{"Static", "Effect", "Duration"});
      this.colorDurationBasedOnEffect = new Setting(this, "Color Duration Based On").setValue("Static").method_468(new String[]{"Static", "Effect", "Duration"});
      this.colorType = new Setting(this, "Color Type").setValue("Lunar").method_468(new String[]{"Lunar", "Other"});
      this.nameColor = new Setting(this, "Name Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(this.effectName);
      this.durationColor = new Setting(this, "Duration Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      new Setting(this, "label").setValue("Excluding Options");
      this.excludeSpecificTime = new Setting(this, "Exclude Effects Above Specific Duration").setValue(false);
      this.excludeDuration = new Setting(this, "Exclude Effects Duration").setValue(30).method_467(2, 90).setParent(this.excludeSpecificTime);
      this.excludePerm = new Setting(this, "Exclude Permanent Effects").setValue(false);
      this.excludeSpeed = new Setting(this, "Exclude Speed").setValue(false);
      this.excludeSlowness = new Setting(this, "Exclude Slowness").setValue(false);
      this.excludeStrength = new Setting(this, "Exclude Strength").setValue(false);
      this.excludeJumpBoost = new Setting(this, "Exclude Jump Boost").setValue(false);
      this.excludeRegen = new Setting(this, "Exclude Regeneration").setValue(false);
      this.excludeAbsorption = new Setting(this, "Exclude Absorption").setValue(false);
      this.excludeRes = new Setting(this, "Exclude Resistance").setValue(false);
      this.excludeFireRes = new Setting(this, "Exclude Fire Resistance").setValue(false);
      this.excludeWaterBreathing = new Setting(this, "Exclude Water Breathing").setValue(false);
      this.excludeNightVision = new Setting(this, "Exclude Night Vision").setValue(false);
      this.excludeBlindness = new Setting(this, "Exclude Blindness").setValue(false);
      this.excludeNausea = new Setting(this, "Exclude Nausea").setValue(false);
      this.excludeWeakness = new Setting(this, "Exclude Weakness").setValue(false);
      this.excludeHunger = new Setting(this, "Exclude Hunger").setValue(false);
      this.excludePoison = new Setting(this, "Exclude Poison").setValue(false);
      this.excludeWither = new Setting(this, "Exclude Wither").setValue(false);
      this.excludeHaste = new Setting(this, "Exclude Haste").setValue(false);
      this.excludeMiningFatigue = new Setting(this, "Exclude Mining Fatigue").setValue(false);
      this.excludeInvis = new Setting(this, "Exclude Invisibility").setValue(false);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/speed_icon.png"), 28, 28);
      this.setDescription("Displays your active potion effects.");
      this.setCreators(new String[]{"bspkrs", "jadedcat"});
      this.addEvent(TickEvent.class, this::onTick);
      this.addEvent(RenderPreviewEvent.class, this::onPreviewDraw);
      this.addEvent(GuiDrawEvent.class, this::onGuiDraw);
   }

   private void onTick(Object event) {
      this.ticks++;
   }

   private void onPreviewDraw(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         Collection<PotionEffect> var2 = this.minecraft.thePlayer.getActivePotionEffects();
         if (var2.isEmpty()) {
            GL11.glPushMatrix();
            this.scaleAndTranslate(((RenderPreviewEvent)event).method_531());
            HashMap<Integer, PotionEffect> potionList = new HashMap<>();
            PotionEffect speed = new PotionEffect(Potion.moveSpeed.id, 1200, 3);
            PotionEffect strength = new PotionEffect(Potion.damageBoost.id, 30, 3);
            potionList.put(speed.getPotionID(), speed);
            potionList.put(strength.getPotionID(), strength);
            var2 = potionList.values();
            this.info(var2);
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
      }
   }

   private void onGuiDraw(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         if ((Boolean)this.showWhileTyping.getValue() || !this.minecraft.ingameGUI.getChatGUI().getChatOpen()) {
            GL11.glPushMatrix();
            this.scaleAndTranslate(((GuiDrawEvent)event).getResolution());
            Collection<PotionEffect> var2 = this.minecraft.thePlayer.getActivePotionEffects();
            if (var2.isEmpty()) {
               GL11.glPopMatrix();
               GL11.glPopMatrix();
               return;
            }

            this.info(var2);
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
      }
   }

   private void info(Collection<PotionEffect> effects) {
      boolean packOverride = (Boolean)this.texturePackOverrideColors.getValue();
      CBPositionEnum var3 = this.getPosition();
      float height = 0.0F;
      float width = 0.0F;
      boolean tS = (Boolean)this.textShadow.getValue();
      float potionSpacing = (Float)this.effectSpacing.getValue();
      float var6 = potionSpacing + 18.0F;
      float iconPos = (Boolean)this.showIcon.getValue() ? 20.0F : 0.0F;

      for (PotionEffect potionEffects : effects) {
         Potion var9 = Potion.potionTypes[potionEffects.getPotionID()];
         int var10 = 0;
         int var11 = 0;
         if (!this.excludePotions(potionEffects)) {
            boolean var12 = this.shouldBlink((float)potionEffects.getDuration());
            if ((Boolean)this.effectName.getValue()) {
               String effectName = StatCollector.translateToLocal(potionEffects.getEffectName()) + this.getLevelName(potionEffects.getAmplifier());
               var11 = this.minecraft.fontRendererObj.getStringWidth(effectName) + (int)iconPos;
               if (var12 || !(Boolean)this.effectNameBlink.getValue()) {
                  if (var3 == CBPositionEnum.RIGHT) {
                     this.minecraft
                        .fontRendererObj
                        .drawString(
                           (packOverride ? effectName : this.stripColor(effectName)) + "§r",
                           this.getWidth() - (float)var11,
                           height,
                           this.potionColor(this.nameColor.getColorValue(), this.colorNameBasedOnEffect.getValue(), potionEffects),
                           tS
                        );
                  } else if (var3 == CBPositionEnum.LEFT) {
                     this.minecraft
                        .fontRendererObj
                        .drawString(
                           (packOverride ? effectName : this.stripColor(effectName)) + "§r",
                           iconPos,
                           height,
                           this.potionColor(this.nameColor.getColorValue(), this.colorNameBasedOnEffect.getValue(), potionEffects),
                           tS
                        );
                  } else if (var3 == CBPositionEnum.CENTER) {
                     this.minecraft
                        .fontRendererObj
                        .drawString(
                           (packOverride ? effectName : this.stripColor(effectName)) + "§r",
                           this.getWidth() / 2.0F - (float)(var11 / 2) + iconPos,
                           height,
                           this.potionColor(this.nameColor.getColorValue(), this.colorNameBasedOnEffect.getValue(), potionEffects),
                           tS
                        );
                  }

                  if ((float)var11 > width) {
                     width = (float)var11;
                  }
               }
            }

            String duration = Potion.getDurationString(potionEffects);
            var10 = this.minecraft.fontRendererObj.getStringWidth(duration) + (int)iconPos;
            if (var12 || !(Boolean)this.durationBlink.getValue()) {
               if (var3 == CBPositionEnum.RIGHT) {
                  this.minecraft
                     .fontRendererObj
                     .drawString(
                        duration + "§r",
                        this.getWidth() - (float)var10,
                        height + (float)((Boolean)this.effectName.getValue() ? 10 : 5),
                        this.potionColor(this.durationColor.getColorValue(), this.colorDurationBasedOnEffect.getValue(), potionEffects),
                        tS
                     );
               } else if (var3 == CBPositionEnum.LEFT) {
                  this.minecraft
                     .fontRendererObj
                     .drawString(
                        duration + "§r",
                        iconPos,
                        height + (float)((Boolean)this.effectName.getValue() ? 10 : 5),
                        this.potionColor(this.durationColor.getColorValue(), this.colorDurationBasedOnEffect.getValue(), potionEffects),
                        tS
                     );
               } else if (var3 == CBPositionEnum.CENTER) {
                  this.minecraft
                     .fontRendererObj
                     .drawString(
                        duration + "§r",
                        this.getWidth() / 2.0F - (float)(var10 / 2) + iconPos,
                        height + (float)((Boolean)this.effectName.getValue() ? 10 : 5),
                        this.potionColor(this.durationColor.getColorValue(), this.colorDurationBasedOnEffect.getValue(), potionEffects),
                        tS
                     );
               }
            }

            if (var9.hasStatusIcon() && (Boolean)this.showIcon.getValue() && (var12 || !(Boolean)this.effectIconBlink.getValue())) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               this.minecraft.getTextureManager().bindTexture(this.inventoryBackground);
               int var14 = var9.getStatusIconIndex();
               if (var3 == CBPositionEnum.RIGHT) {
                  RenderUtil.method_496(this.getWidth() - 20.0F, height, (float)(var14 % 8 * 18), (float)(198 + var14 / 8 * 18), 18, 18);
               } else if (var3 == CBPositionEnum.LEFT) {
                  RenderUtil.method_496(0.0F, height, (float)(var14 % 8 * 18), (float)(198 + var14 / 8 * 18), 18, 18);
               } else if (var3 == CBPositionEnum.CENTER) {
                  RenderUtil.method_496(this.getWidth() / 2.0F - (float)(var11 / 2), height, (float)(var14 % 8 * 18), (float)(198 + var14 / 8 * 18), 18, 18);
               }
            }
         } else {
            height -= var6;
         }

         if ((float)var10 > width) {
            width = (float)var10;
         }

         height += var6;
         GL11.glScalef(1.0F, 1.0F, 1.0F);
      }

      this.setDimensions(width, height - potionSpacing);
   }

   private int potionColor(int staticColor, Object option, PotionEffect effects) {
      int time = effects.getDuration();
      String var5 = (String)option;
      switch (var5) {
         case "Effect":
            Potion var9 = Potion.potionTypes[effects.getPotionID()];
            if (colorsForPotions.containsKey(effects.getPotionID())) {
               return (Integer)(this.colorType.getValue().equals("Lunar") ? colorsForPotions : colorsForPotions1).get(effects.getPotionID());
            } else {
               if (!var9.isBadEffect()) {
                  return -15691760;
               }

               return -7335920;
            }
         case "Duration":
            if (time >= 1200) {
               return -16733696;
            } else if (time >= 600) {
               return -11141291;
            } else {
               if (time >= 200) {
                  return -171;
               }

               return time >= 100 ? -43691 : -5636096;
            }
         default:
            return staticColor;
      }
   }

   private boolean shouldBlink(float f) {
      int var2 = (Integer)this.blinkSpeed.getValue();
      if ((Boolean)this.blink.getValue() && f <= (float)((Integer)this.blinkDuration.getValue() * 20)) {
         if (this.ticks > var2 * 2) {
            this.ticks = 0;
         }

         return this.ticks <= var2;
      } else {
         return true;
      }
   }

   public boolean excludePotions(PotionEffect var1) {
      if ((Boolean)this.excludeSpecificTime.getValue() && (float)var1.getDuration() > (float)((Integer)this.excludeDuration.getValue() * 20)) {
         return true;
      } else if ((Boolean)this.excludePerm.getValue() && var1.getIsPotionDurationMax()) {
         return true;
      } else {
         switch (var1.getPotionID()) {
            case 1:
               return (Boolean)this.excludeSpeed.getValue();
            case 2:
               return (Boolean)this.excludeSlowness.getValue();
            case 3:
               return (Boolean)this.excludeHaste.getValue();
            case 4:
               return (Boolean)this.excludeMiningFatigue.getValue();
            case 5:
               return (Boolean)this.excludeStrength.getValue();
            case 6:
            case 7:
            case 21:
            default:
               return false;
            case 8:
               return (Boolean)this.excludeJumpBoost.getValue();
            case 9:
               return (Boolean)this.excludeNausea.getValue();
            case 10:
               return (Boolean)this.excludeRegen.getValue();
            case 11:
               return (Boolean)this.excludeRes.getValue();
            case 12:
               return (Boolean)this.excludeFireRes.getValue();
            case 13:
               return (Boolean)this.excludeWaterBreathing.getValue();
            case 14:
               return (Boolean)this.excludeInvis.getValue();
            case 15:
               return (Boolean)this.excludeBlindness.getValue();
            case 16:
               return (Boolean)this.excludeNightVision.getValue();
            case 17:
               return (Boolean)this.excludeHunger.getValue();
            case 18:
               return (Boolean)this.excludeWeakness.getValue();
            case 19:
               return (Boolean)this.excludePoison.getValue();
            case 20:
               return (Boolean)this.excludeWither.getValue();
            case 22:
               return (Boolean)this.excludeAbsorption.getValue();
         }
      }
   }

   private String getLevelName(int level) {
      switch (level) {
         case 1:
            return " II";
         case 2:
            return " III";
         case 3:
            return " IV";
         case 4:
            return " V";
         case 5:
            return " VI";
         case 6:
            return " VII";
         case 7:
            return " VIII";
         case 8:
            return " IX";
         case 9:
            return " X";
         default:
            return level > 9 ? " " + level + 1 : "";
      }
   }

   private String stripColor(String input) {
      return input == null ? null : this.STRIP_COLOR_PATTERN.matcher(input).replaceAll("§r");
   }
}
