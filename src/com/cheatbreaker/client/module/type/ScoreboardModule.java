package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.custom.PingSpoofModule;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.event.type.ScoreboardDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.ModuleRule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.regex.Pattern;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

public class ScoreboardModule extends AbstractModule {
   public Setting removeNumbers;
   public static ModuleRule rule = ModuleRule.MINIMAP_ALLOWED;
   public Setting textShadow;
   public Setting customTextColor;
   public Setting textColor;
   public Setting scoreboardnumbersColor;
   public Setting backgroundColor;
   public Setting borderColor;
   private Setting background;
   private Setting padding;
   private Setting border;
   private Setting borderThickness;
   private Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)" + String.valueOf('§') + "[0-689A-E]");

   public ScoreboardModule() {
      super("Scoreboard");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_MIDDLE);
      new Setting(this, "label").setValue("Background Options");
      this.background = new Setting(this, "Show Background").setValue(true);
      this.border = new Setting(this, "Show Border").setValue(false).setParent(this.background);
      this.borderThickness = new Setting(this, "Border Thickness").setValue(0.5F).method_467(0.5F, 3.0F).setParent(this.border);
      new Setting(this, "label").setValue("General Options");
      this.removeNumbers = new Setting(this, "Remove Scoreboard numbers").setValue(true);
      this.textShadow = new Setting(this, "Text Shadow").setValue(false);
      new Setting(this, "label").setValue("Color Options");
      this.customTextColor = new Setting(this, "Custom Text Color").setValue(false);
      this.textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(this.customTextColor);
      this.scoreboardnumbersColor = new Setting(this, "Scorebaord Numbers Color").setValue(-43691).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.backgroundColor = new Setting(this, "Background Color")
         .setValue(1342177280)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.background);
      this.borderColor = new Setting(this, "Border Color").setValue(-1627389952).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(this.border);
      this.setDescription("Customize the Vanilla scoreboard to your liking.");
      this.addEvent(RenderPreviewEvent.class, this::render);
      this.addEvent(ScoreboardDrawEvent.class, this::method_462);
      this.setDefaultState(true);
   }

   private void render(Object event) {
      RenderPreviewEvent var1x = (RenderPreviewEvent)event;
      if (this.isRenderHud() && this.minecraft.theWorld.getScoreboard().getObjectiveInDisplaySlot(1) == null) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(var1x.method_531());
         GL11.glTranslatef(this.isRemoveNumbers() ? -12.0F : 2.0F, this.field_4, 0.0F);
         Scoreboard var2 = new Scoreboard();
         ScoreObjective var3 = new ScoreObjective(var2, "Yuki", IScoreObjectiveCriteria.DUMMY);
         var3.setDisplayName("§b§lYuki §f§lClient");
         var2.getValueFromObjective("§7§m------------------", var3);
         var2.getValueFromObjective("§fYour Ping: §b0ms", var3);
         var2.getValueFromObjective("§fTheir Ping: §b0ms", var3);
         var2.getValueFromObjective("§7§m------------------", var3);
         this.method_461(
            var3, var1x.method_531().getScaledHeight(), var1x.method_531().getScaledWidth(), this.minecraft.fontRendererObj, (Float)this.scale.getValue()
         );
         GL11.glPopMatrix();
      }
   }

   private void method_462(Object event) {
      ScoreboardDrawEvent var1x = (ScoreboardDrawEvent)event;
      if (this.isRenderHud() && !this.minecraft.toggleScoreboard) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(var1x.method_571());
         GL11.glTranslatef(this.isRemoveNumbers() ? -12.0F : 2.0F, this.field_4, 0.0F);
         ScoreObjective var2 = this.minecraft.theWorld.getScoreboard().getObjectiveInDisplaySlot(1);
         if (var2 != null) {
            this.method_461(
               var2, var1x.method_571().getScaledHeight(), var1x.method_571().getScaledWidth(), this.minecraft.fontRendererObj, (Float)this.scale.getValue()
            );
         }

         GL11.glPopMatrix();
      }
   }

   private void method_461(ScoreObjective var1, int var2, int var3, FontRenderer var4, float var5) {
      boolean customTextColorEnabled = (Boolean)this.customTextColor.getValue();
      int rgb = this.backgroundColor.getColorValue();
      int backgroundA = Math.min(255, (rgb >> 24 & 0xFF) + 16);
      int backgroundR = rgb >> 16 & 0xFF;
      int backgroundG = rgb >> 8 & 0xFF;
      int backgroundB = rgb & 0xFF;
      Scoreboard var6 = var1.getScoreboard();
      Collection var7 = var6.getSortedScores(var1);
      boolean var8 = this.isRemoveNumbers();
      if (var7.size() <= 15) {
         int var9 = var4.getStringWidth(var1.getDisplayName());
         int var10 = var9 + 16;

         for (Score var13 : (Iterable<Score>)(Iterable)var7) {
            ScorePlayerTeam var14 = var6.getPlayersTeam(var13.getPlayerName());
            String var11 = ScorePlayerTeam.formatPlayerName(var14, NameSpoofModule.getDisplayName(var13.getPlayerName())) + ": " + EnumChatFormatting.RED + var13.getScorePoints();
            var9 = Math.max(var9, var4.getStringWidth(var11));
         }

         byte var25 = 0;
         byte var26 = 3;
         byte var27 = 0;
         int var15 = 0;
         Iterator var16 = var7.iterator();
         int var17 = 0;

         while (var16.hasNext()) {
            Score var18 = (Score)var16.next();
            var15++;
            ScorePlayerTeam var19 = var6.getPlayersTeam(var18.getPlayerName());
            String var20 = ScorePlayerTeam.formatPlayerName(var19, NameSpoofModule.getDisplayName(var18.getPlayerName()));
            String var21 = "" + var18.getScorePoints();
            int var22 = var25 - var15 * var4.FONT_HEIGHT;
            int var23 = var9 + var26 + 6;
            if (var23 < var10) {
               var23 = var10;
            }

            if ((Boolean)this.background.getValue()) {
               Gui.drawRect(
                  (float)(var27 - 2 + (var8 ? 14 : 0)), (float)var22, (float)var23, (float)(var22 + var4.FONT_HEIGHT), this.backgroundColor.getColorValue()
               );
            }

            var17 = var23 - (var27 - 2 + (var8 ? 14 : 0));
            this.minecraft
               .fontRendererObj
               .drawString(
                  customTextColorEnabled ? this.stripColor(var20) : var20,
                  (float)var27 + (float)(var8 ? 16 : 0),
                  (float)var22,
                  customTextColorEnabled ? this.textColor.getColorValue() : -1,
                  (Boolean)this.textShadow.getValue()
               );
            if (!var8) {
               this.minecraft
                  .fontRendererObj
                  .drawString(
                     var21,
                     (float)(var23 - var4.getStringWidth(var21) - 2),
                     (float)var22,
                     this.scoreboardnumbersColor.getColorValue(),
                     (Boolean)this.textShadow.getValue()
                  );
            }

            if (var15 == var7.size()) {
               String var24 = PingSpoofModule.spoofedPingText(var1.getDisplayName(), Minecraft.getMinecraft().getSession().getUsername());
               if ((Boolean)this.background.getValue()) {
                  Gui.drawRect(
                     (float)(var27 - 2 + (var8 ? 14 : 0)),
                     (float)(var22 - var4.FONT_HEIGHT - 1),
                     (float)var23,
                     (float)(var22 - 1),
                     new Color(backgroundR, backgroundG, backgroundB, backgroundA).getRGB()
                  );
                  Gui.drawRect((float)(var27 - 2 + (var8 ? 14 : 0)), (float)(var22 - 1), (float)var23, (float)var22, this.backgroundColor.getColorValue());
               }

               this.minecraft
                  .fontRendererObj
                  .drawString(
                     customTextColorEnabled ? this.stripColor(var24) : var24,
                     (float)var27 + (float)(var9 / 2) - (float)(var4.getStringWidth(var24) / 2) + (float)(var8 ? 14 : 0),
                     (float)var22 - (float)var4.FONT_HEIGHT,
                     customTextColorEnabled ? this.textColor.getColorValue() : -1,
                     (Boolean)this.textShadow.getValue()
                  );
            }
         }

         int var23x = var9 + var26 + 6;
         if (var23x < var10) {
            var23x = var10;
         }

         if ((Boolean)this.border.getValue()) {
            float bT = (Float)this.borderThickness.getValue();
            Gui.drawOutline(
               (float)(var27 - 2 + (var8 ? 14 : 0)) - bT,
               (float)(-(var7.size() * var4.FONT_HEIGHT + 10)) - bT,
               (float)var23x + bT,
               0.0F + bT,
               bT,
               this.borderColor.getColorValue()
            );
         }

         this.setDimensions((float)var17, (float)(var7.size() * var4.FONT_HEIGHT + 10));
      }
   }

   private boolean isRemoveNumbers() {
      return rule == ModuleRule.MINIMAP_ALLOWED ? (Boolean)this.removeNumbers.getValue() : rule == ModuleRule.MINIMAP_NOT_ALLOWED;
   }

   private String stripColor(String input) {
      return input == null ? null : this.STRIP_COLOR_PATTERN.matcher(input).replaceAll("§r");
   }
}
