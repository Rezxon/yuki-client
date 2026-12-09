package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import java.util.regex.Pattern;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class PackDisplaySimpleModule extends SimpleModule {
   private Setting zipRemover;
   private Setting prefixRemover;
   private Setting stripColorCodes;
   private Setting excludeNeutralColors;
   private final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)§[0-9A-F]");
   private final Pattern STRIP_COLOR_PATTERN2 = Pattern.compile("(?i)§[1-69A-E]");

   public PackDisplaySimpleModule() {
      super("Pack Display", "Default");
      this.setDescription("Displays the active Resource Pack.");
      this.setCreators(new String[]{"canelex"});
   }

   @Override
   public String valueString() {
      String[] packs = Config.getResourcePackNames().split(",");
      String counter = packs[packs.length - 1];
      if ((Boolean)this.zipRemover.getValue()) {
         counter = packs[packs.length - 1].replace(".zip", "");
      }

      if ((Boolean)this.prefixRemover.getValue()) {
         counter = counter.substring(counter.indexOf("!") + 1).substring(counter.indexOf("#") + 1).trim();
         if (counter.substring(0, 1).contains("§") && counter.substring(2, 3).contains(" ")) {
            counter = counter.replaceFirst(" ", "");
         }
      }

      return (Boolean)this.stripColorCodes.getValue() ? this.stripColor(counter) : counter;
   }

   @Override
   public String labelName() {
      return null;
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 24.0F, 64.0F, 40.0F, 56.0F, 80.0F);
   }

   public boolean adaptiveWidth() {
      return true;
   }

   @Override
   public boolean icon() {
      return true;
   }

   @Override
   public boolean hasLabel() {
      return false;
   }

   @Override
   public boolean showBrackets() {
      return false;
   }

   @Override
   public ResourceLocation getIconTexture() {
      return CheatBreaker.icontexture;
   }

   private String stripColor(String input) {
      return input == null
         ? null
         : ((Boolean)this.excludeNeutralColors.getValue() ? this.STRIP_COLOR_PATTERN : this.STRIP_COLOR_PATTERN2).matcher(input).replaceAll("§r");
   }

   @Override
   public void moreSettings() {
      this.zipRemover = new Setting(this, "Remove zip string").setValue(true);
      this.prefixRemover = new Setting(this, "Remove prefixes").setValue(true);
      this.stripColorCodes = new Setting(this, "Strip Color Formatting").setValue(false);
      this.excludeNeutralColors = new Setting(this, "Strip Neutral Color Formatting").setValue(false).setParent(this.stripColorCodes);
   }
}
