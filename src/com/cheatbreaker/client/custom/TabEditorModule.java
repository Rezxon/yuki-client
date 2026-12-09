package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.util.RenderUtil;
import java.awt.Color;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TabEditorModule extends AbstractModule {
   public static Setting background;
   public static Setting rowBackground;
   public static Setting hightlightBackgroundInTab;
   public static Setting backgroundColor;
   public static Setting pingRowColor;
   public static Setting rowColor;
   public static Setting hightlightedRowColor;
   public static Setting nameTextShadow;
   public static Setting showLogo;
   public static Setting hightlightNameInTab;
   public static Setting hightlightedNameColor;
   public static Setting displayIcons;
   public static Setting ping;
   public static Setting pingAsNumber;
   public static Setting pingTextShadow;
   public static Setting dynamicPingNumberColor;
   public static Setting staticPingColor;
   public static Setting lowPingColor;
   public static Setting mediumPingColor;
   public static Setting highPingColor;
   public static Setting extremelyHighPingColor;
   public static final ResourceLocation resourceLocation = new ResourceLocation("textures/gui/icons.png");
   private int pingColor;
   private Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)§[0-689A-E]");

   public TabEditorModule() {
      super("Player List");
      this.setDefaultAnchor(CBGuiAnchor.MIDDLE_TOP);
      this.setDefaultTranslations(0.0F, 12.0F);
      this.setDefaultState(false);
      this.enabled = false;
      new Setting(this, "label").setValue("Background Options");
      background = new Setting(this, "Show Background").setValue(true);
      rowBackground = new Setting(this, "Show Row Background").setValue(true);
      hightlightBackgroundInTab = new Setting(this, "Highlight Own Row").setValue(false);
      pingRowColor = new Setting(this, "Use Ping Color for Row Background").setValue(false);
      rowColor = new Setting(this, "Row Background Color").setValue(553648127).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(rowBackground);
      hightlightedRowColor = new Setting(this, "Highlighted Row Color")
         .setValue(1084882944)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(rowBackground);
      backgroundColor = new Setting(this, "Background Color")
         .setValue(Integer.MIN_VALUE)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(background);
      new Setting(this, "label").setValue("Name Options");
      nameTextShadow = new Setting(this, "Name Text Shadow").setValue(true);
      hightlightNameInTab = new Setting(this, "Highlight Own Name").setValue(false);
      hightlightedNameColor = new Setting(this, "Highlighted Name Color")
         .setValue(-3399134)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(hightlightNameInTab);
      new Setting(this, "label").setValue("Ping Options");
      ping = new Setting(this, "Show Ping").setValue(true);
      pingAsNumber = new Setting(this, "Show Ping as Number").setValue(false).setParent(ping);
      pingTextShadow = new Setting(this, "Ping Text Shadow").setValue(true).setParent(pingAsNumber);
      dynamicPingNumberColor = new Setting(this, "Dynamic Ping Number Color").setValue(true).setParent(pingAsNumber);
      staticPingColor = new Setting(this, "Static Ping Color")
         .setValue(-171)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(dynamicPingNumberColor);
      lowPingColor = new Setting(this, "Low Ping Color").setValue(-11141291).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(dynamicPingNumberColor);
      mediumPingColor = new Setting(this, "Medium Ping Color")
         .setValue(-171)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(dynamicPingNumberColor);
      highPingColor = new Setting(this, "High Ping Color").setValue(-43691).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(dynamicPingNumberColor);
      extremelyHighPingColor = new Setting(this, "Extremely High Ping Color")
         .setValue(-5636096)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(dynamicPingNumberColor);
      this.setDescription("Customize the player list tab.");
      this.setPreviewLabel("Tab", 1.0F);
      this.addEvent(RenderPreviewEvent.class, this::onPreviewDraw);
      this.addEvent(GuiDrawEvent.class, this::onGuiDraw);
   }

   public String valueString() {
      return null;
   }

   private void onPreviewDraw(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(((RenderPreviewEvent)event).method_531());
         this.render();
         GL11.glPopMatrix();
      }
   }

   private void onGuiDraw(Object event) {
      if (this.isRenderHud()) {
         ScoreObjective var48 = this.minecraft.theWorld.getScoreboard().getObjectiveInDisplaySlot(0);
         GL11.glPushMatrix();
         this.scaleAndTranslate(((GuiDrawEvent)event).getResolution());
         if (this.minecraft.gameSettings.keyBindPlayerList.getIsKeyPressed()
            && (!this.minecraft.isJava64bit() || this.minecraft.thePlayer.sendQueue.playerInfoList.size() > 1 || var48 != null)) {
            this.render();
         }

         GL11.glPopMatrix();
      }
   }

   private void render() {
      FontRenderer var8 = this.minecraft.fontRendererObj;
      ScoreObjective var48 = this.minecraft.theWorld.getScoreboard().getObjectiveInDisplaySlot(0);
      this.minecraft.mcProfiler.startSection("playerList");
      NetHandlerPlayClient var25 = this.minecraft.thePlayer.sendQueue;
      List var49 = var25.playerInfoList;
      int var41 = var25.currentServerMaxPlayers;
      int var16 = var41;

      int var17;
      for (var17 = 1; var16 > 20; var16 = (var41 + var17 - 1) / var17) {
         var17++;
      }

      int var27 = 300 / var17;
      if (var27 > 150) {
         var27 = 150;
      }

      int var6 = 0;
      int var50 = (var6 - var17 * var27) / 2;
      byte var29 = 0;
      if ((Boolean)background.getValue()) {
         Gui.drawRect(0.0F, (float)var29, (float)(var27 * var17 + 1), (float)(var29 + 9 * var16) + 1.0F, backgroundColor.getColorValue());
      }

      this.setDimensions(((float)(var50 + var27 * var17) + 0.55F) * 2.0F, (float)(var29 + 9 * var16 + 1));

      for (int var21 = 0; var21 < var41; var21++) {
         int var46 = var21 % var17 * var27 + 1;
         int var23 = var29 + var21 / var17 * 9 + 1;
         int pintColor = rowColor.getColorValue();
         if (var21 < var49.size()) {
            GuiPlayerInfo var51 = (GuiPlayerInfo)var49.get(var21);
            if (var51.responseTime < -1) {
               pintColor = lowPingColor.getColorValue();
            } else if (var51.responseTime < 150) {
               pintColor = lowPingColor.getColorValue();
            } else if (var51.responseTime < 300) {
               pintColor = mediumPingColor.getColorValue();
            } else if (var51.responseTime < 600) {
               pintColor = highPingColor.getColorValue();
            } else if (var51.responseTime < 1000) {
               pintColor = extremelyHighPingColor.getColorValue();
            } else {
               pintColor = rowColor.getColorValue();
            }
         }

         int alphaT = Math.min(rowColor.getColorValue() >> 24 & 0xFF, pintColor >> 24 & 0xFF);
         int redT = pintColor >> 16 & 0xFF;
         int greenT = pintColor >> 8 & 0xFF;
         int blueT = pintColor & 0xFF;
         if ((Boolean)rowBackground.getValue() && var21 >= var49.size()) {
            Gui.drawRect(
               (float)var46,
               (float)var23,
               (float)(var46 + var27 - 1),
               (float)(var23 + 8),
               (Boolean)pingRowColor.getValue() ? new Color(redT, greenT, blueT, alphaT).getRGB() : rowColor.getColorValue()
            );
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3008);
         if (var21 < var49.size()) {
            GuiPlayerInfo var51 = (GuiPlayerInfo)var49.get(var21);
            ScorePlayerTeam var31 = this.minecraft.theWorld.getScoreboard().getPlayersTeam(var51.name);
            String var32 = ScorePlayerTeam.formatPlayerName(var31, var51.name);
            if ((Boolean)rowBackground.getValue()) {
               if (var32.contains(Minecraft.getMinecraft().getSession().getUsername()) && (Boolean)hightlightBackgroundInTab.getValue()) {
                  Gui.drawRect((float)var46, (float)var23, (float)(var46 + var27 - 1), (float)(var23 + 8), hightlightedRowColor.getColorValue());
               } else {
                  Gui.drawRect(
                     (float)var46,
                     (float)var23,
                     (float)(var46 + var27 - 1),
                     (float)(var23 + 8),
                     (Boolean)pingRowColor.getValue() ? new Color(redT, greenT, blueT, alphaT).getRGB() : rowColor.getColorValue()
                  );
               }
            }

            if (var32.contains(Minecraft.getMinecraft().getSession().getUsername()) && (Boolean)hightlightNameInTab.getValue()) {
               var8.drawString(this.stripColor(var32), (float)var46, (float)var23, hightlightedNameColor.getColorValue(), (Boolean)nameTextShadow.getValue());
            } else {
               var8.drawString(var32, (float)var46, (float)var23, 16777215, (Boolean)nameTextShadow.getValue());
            }

            if (var48 != null) {
               int var33 = var46 + var8.getStringWidth(var32) + 5;
               int var34 = var46 + var27 - 12 - 5;
               if (var34 - var33 > 5) {
                  Score var54 = var48.getScoreboard().getValueFromObjective(var51.name, var48);
                  String var36 = EnumChatFormatting.YELLOW + "" + var54.getScorePoints();
                  var8.drawStringWithShadow(var36, (float)(var34 - var8.getStringWidth(var36)), (float)var23, 16777215);
               }
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            byte var55;
            if (var51.responseTime < -1) {
               var55 = 5;
               this.pingColor = lowPingColor.getColorValue();
            } else if (var51.responseTime < 150) {
               var55 = 0;
               this.pingColor = lowPingColor.getColorValue();
            } else if (var51.responseTime < 300) {
               var55 = 1;
               this.pingColor = mediumPingColor.getColorValue();
            } else if (var51.responseTime < 600) {
               var55 = 2;
               this.pingColor = highPingColor.getColorValue();
            } else if (var51.responseTime < 1000) {
               var55 = 3;
               this.pingColor = extremelyHighPingColor.getColorValue();
            } else {
               var55 = 4;
               this.pingColor = -1;
            }

            if (!(Boolean)dynamicPingNumberColor.getValue()) {
               this.pingColor = staticPingColor.getColorValue();
            }

            if (var51.responseTime != -1 && var51.responseTime != 0 && (Boolean)ping.getValue()) {
               this.minecraft.getTextureManager().bindTexture(resourceLocation);
               if (!(Boolean)pingAsNumber.getValue()) {
                  RenderUtil.method_496((float)(var46 + var27 - 12), (float)var23, 0.0F, (float)(176 + var55 * 8), 10, 8);
               } else {
                  var8.drawString(
                     var51.responseTime + "",
                     (float)var46 + (float)var27 - (float)var8.getStringWidth(var51.responseTime + ""),
                     (float)var23,
                     this.pingColor,
                     (Boolean)pingTextShadow.getValue()
                  );
               }
            }
         }
      }
   }

   private String stripColor(String input) {
      return input == null ? null : this.STRIP_COLOR_PATTERN.matcher(input).replaceAll("§r");
   }
}
