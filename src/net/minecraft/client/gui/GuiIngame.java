package net.minecraft.client.gui;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.CooldownsModule;
import com.cheatbreaker.client.custom.CrosshairModule;
import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.custom.PingSpoofModule;
import com.cheatbreaker.client.custom.TabEditorModule;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.event.type.ScoreboardDrawEvent;
import com.cheatbreaker.client.ui.module.CBModulePlaceGui;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Color;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.src.Config;
import net.minecraft.util.Direction;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class GuiIngame extends Gui {
   private static final ResourceLocation vignetteTexPath = new ResourceLocation("textures/misc/vignette.png");
   private static final ResourceLocation widgetsTexPath = new ResourceLocation("textures/gui/widgets.png");
   private static final ResourceLocation pumpkinBlurTexPath = new ResourceLocation("textures/misc/pumpkinblur.png");
   private static final ResourceLocation solidWhite = new ResourceLocation("client/solidwhite.png");
   private static final RenderItem itemRenderer = new RenderItem();
   private final Random rand = new Random();
   private final Minecraft mc;
   private final GuiNewChat persistantChatGUI;
   private int remainingHighlightTicks;
   private String recordPlaying = "";
   private int updateCounter;
   private boolean recordIsPlaying;
   public float prevVignetteBrightness = 1.0F;
   private int recordPlayingUpFor;
   private ItemStack highlightingItemStack;
   public static boolean field_90 = false;
   private int pingColor;
   private Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)§[0-689A-E]");

   public GuiIngame(Minecraft par1) {
      this.mc = par1;
      this.persistantChatGUI = new GuiNewChat(par1);
   }

   public void renderGameOverlay(float par1, boolean par2, int par3, int par4) {
      ScaledResolution var5 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      int var6 = var5.getScaledWidth();
      int var7 = var5.getScaledHeight();
      FontRenderer var8 = this.mc.fontRendererObj;
      this.mc.entityRenderer.setupOverlayRendering();
      GL11.glEnable(3042);
      if (!Minecraft.isFancyGraphicsEnabled() && !(Boolean)ClientRef.cb.getGlobalSettings().forceVignette.getValue()) {
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      } else {
         this.renderVignette(this.mc.thePlayer.getBrightness(par1), var6, var7);
      }

      ItemStack var9 = this.mc.thePlayer.inventory.armorItemInSlot(3);
      if (this.mc.gameSettings.thirdPersonView == 0 && var9 != null && var9.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
         this.renderPumpkinBlur(var6, var7);
      }

      if (!this.mc.thePlayer.isPotionActive(Potion.confusion)) {
         float var10 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * par1;
         if (var10 > 0.0F) {
            this.func_130015_b(var10, var6, var7);
         }
      }

      if (!this.mc.playerController.enableEverythingIsScrewedUpMode()) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.mc.getTextureManager().bindTexture(widgetsTexPath);
         InventoryPlayer var19 = this.mc.thePlayer.inventory;
         zLevel = -90.0F;
         method_209(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
         method_209(var6 / 2 - 91 - 1 + var19.currentItem * 20, var7 - 22 - 1, 0, 22, 24, 22);
         this.mc.getTextureManager().bindTexture(icons);
         GL11.glEnable(3042);
         GL11.glEnable(3008);
         OpenGlHelper.glBlendFunc(775, 769, 1, 0);
         if (this.mc.currentScreen == null || this.mc.currentScreen instanceof GuiChat) {
            if (ClientRef.cb.getModuleManager().crosshairModule.isIsEditable()) {
               GL11.glPushMatrix();
               float var20 = 1.0F;
               String var21 = (String)CrosshairModule.guiScale.getValue();
               switch (var21) {
                  case "Small":
                     var20 = 0.5F / CheatBreaker.method_338();
                     break;
                  case "Normal":
                     var20 = 1.0F / CheatBreaker.method_338();
                     break;
                  case "Large":
                     var20 = 1.5F / CheatBreaker.method_338();
                     break;
                  case "Auto":
                     var20 = 2.0F / CheatBreaker.method_338();
               }

               int var11 = (int)((float)var6 / var20);
               int var12 = (int)((float)var7 / var20);
               GL11.glScalef(var20, var20, var20);
               float var69 = (Float)CrosshairModule.size.getValue();
               boolean var74 = (Boolean)CrosshairModule.dot.getValue();
               float var23 = (Float)CrosshairModule.dotSize.getValue();
               float var24 = (Float)CrosshairModule.gap.getValue();
               float var25 = (Float)CrosshairModule.thickness.getValue();
               int var26 = CrosshairModule.crosshairColor.getColorValue();
               float var27 = (float)(var26 >> 24 & 0xFF) / 255.0F;
               float var28 = (float)(var26 >> 16 & 0xFF) / 255.0F;
               float var29 = (float)(var26 >> 8 & 0xFF) / 255.0F;
               float var30 = (float)(var26 & 0xFF) / 255.0F;
               int var31 = CrosshairModule.dotColor.getColorValue();
               int var32 = CrosshairModule.outlineColor.getColorValue();
               boolean var33 = (Boolean)CrosshairModule.outline.getValue();
               float var34 = (Float)CrosshairModule.outlineThickness.getValue();
               int var16 = var11 / 2;
               int var35 = var12 / 2;
               GL11.glColor4f(var28, var29, var30, var27);
               if (!(Boolean)CrosshairModule.usePackCrosshair.getValue()) {
                  if (!(Boolean)CrosshairModule.vanillaBlending.getValue()) {
                     Gui.drawBoxWithOutLine(
                        (float)var16 - var24 - var69,
                        (float)var35 - var25 / 2.0F,
                        (float)var16 - var24,
                        (float)var35 + var25 / 2.0F,
                        var33 ? var34 : 0.0F,
                        var32,
                        var26
                     );
                     Gui.drawBoxWithOutLine(
                        (float)var16 + var24,
                        (float)var35 - var25 / 2.0F,
                        (float)var16 + var24 + var69,
                        (float)var35 + var25 / 2.0F,
                        var33 ? var34 : 0.0F,
                        var32,
                        var26
                     );
                     Gui.drawBoxWithOutLine(
                        (float)var16 - var25 / 2.0F,
                        (float)var35 - var24 - var69,
                        (float)var16 + var25 / 2.0F,
                        (float)var35 - var24,
                        var33 ? var34 : 0.0F,
                        var32,
                        var26
                     );
                     Gui.drawBoxWithOutLine(
                        (float)var16 - var25 / 2.0F,
                        (float)var35 + var24,
                        (float)var16 + var25 / 2.0F,
                        (float)var35 + var24 + var69,
                        var33 ? var34 : 0.0F,
                        var32,
                        var26
                     );
                     if (var74) {
                        Gui.drawBoxWithOutLine(
                           (float)var16 - var23, (float)var35 - var23, (float)var16 + var23, (float)var35 + var23, var33 ? var34 : 0.0F, var32, var31
                        );
                     }
                  } else {
                     this.mc.getTextureManager().bindTexture(solidWhite);
                     method_209(var16 - (int)var24 - (int)var69, var35 - (int)var25, 0, 0, (int)var69, (int)var25);
                     method_209(var16 + (int)var24 - 1, var35 - (int)var25, 0, 0, (int)var69, (int)var25);
                     method_209(var16 - (int)var25, var35 - (int)var24 - (int)var69, 0, 0, (int)var25, (int)var69);
                     method_209(var16 - (int)var25, var35 + (int)var24 - 1, 0, 0, (int)var25, (int)var69);
                     this.mc.getTextureManager().bindTexture(icons);
                  }
               } else {
                  method_209(var11 / 2 - 7, var12 / 2 - 7, 0, 0, 16, 16);
               }

               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            } else {
               method_209(var6 / 2 - 7, var7 / 2 - 7, 0, 0, 16, 16);
            }
         }

         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         this.mc.mcProfiler.startSection("bossHealth");
         this.renderBossHealth();
         this.mc.mcProfiler.endSection();
         if (this.mc.playerController.method_513()) {
            this.renderIcons(var6, var7);
         }

         this.mc.mcProfiler.startSection("actionBar");
         GL11.glEnable(32826);
         RenderHelper.enableGUIStandardItemLighting();

         for (int var17 = 0; var17 < 9; var17++) {
            int var18 = var6 / 2 - 90 + var17 * 20 + 2;
            int var46 = var7 - 16 - 3;
            this.renderInventorySlot(var17, var18, var46, par1);
         }

         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         this.mc.mcProfiler.endSection();
         GL11.glDisable(3042);
      }

      if (this.mc.thePlayer.getSleepTimer() > 0) {
         this.mc.mcProfiler.startSection("sleep");
         GL11.glDisable(2929);
         GL11.glDisable(3008);
         int var61 = this.mc.thePlayer.getSleepTimer();
         float var63 = (float)var61 / 100.0F;
         if (var63 > 1.0F) {
            var63 = 1.0F - (float)(var61 - 100) / 10.0F;
         }

         int var59 = (int)(220.0F * var63) << 24 | 1052704;
         drawRect(0.0F, 0.0F, (float)var6, (float)var7, var59);
         GL11.glEnable(3008);
         GL11.glEnable(2929);
         this.mc.mcProfiler.endSection();
      }

      int var62 = 16777215;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      int var58 = var6 / 2 - 91;
      if (this.mc.thePlayer.isRidingHorse()) {
         this.mc.mcProfiler.startSection("jumpBar");
         this.mc.getTextureManager().bindTexture(Gui.icons);
         float var13 = this.mc.thePlayer.getHorseJumpPower();
         short var75 = 182;
         int var64 = (int)(var13 * (float)(var75 + 1));
         int var70 = var7 - 32 + 3;
         method_209(var58, var70, 0, 84, var75, 5);
         if (var64 > 0) {
            method_209(var58, var70, 0, 89, var64, 5);
         }

         this.mc.mcProfiler.endSection();
      } else if (this.mc.playerController.method_511()) {
         this.mc.mcProfiler.startSection("expBar");
         this.mc.getTextureManager().bindTexture(Gui.icons);
         int var60 = this.mc.thePlayer.xpBarCap();
         if (this.mc.thePlayer.experience >= 0.992F && !this.mc.isJava64bit() && this.mc.theWorld != null && (Boolean)CooldownsModule.useEXP.getValue()) {
            CooldownsModule.method_2("EnderPearl", (long)(this.mc.thePlayer.experience * 15900.0F), 368);
         }

         if (var60 > 0) {
            short var76 = 182;
            int var65 = (int)(this.mc.thePlayer.experience * (float)(var76 + 1));
            int var71 = var7 - 32 + 3;
            method_209(var58, var71, 0, 64, var76, 5);
            if (var65 > 0) {
               method_209(var58, var71, 0, 69, var65, 5);
            }
         }

         this.mc.mcProfiler.endSection();
         if (this.mc.thePlayer.experienceLevel > 0) {
            this.mc.mcProfiler.startSection("expLevel");
            boolean var84 = false;
            int var66 = var84 ? 16777215 : 8453920;
            String var77 = "" + this.mc.thePlayer.experienceLevel;
            int var50 = (var6 - var8.getStringWidth(var77)) / 2;
            int var52 = var7 - 31 - 4;
            boolean var15 = false;
            var8.drawString(var77, var50 + 1, var52, 0);
            var8.drawString(var77, var50 - 1, var52, 0);
            var8.drawString(var77, var50, var52 + 1, 0);
            var8.drawString(var77, var50, var52 - 1, 0);
            var8.drawString(var77, var50, var52, var66);
            this.mc.mcProfiler.endSection();
         }
      }

      if (this.mc.gameSettings.heldItemTooltips) {
         this.mc.mcProfiler.startSection("toolHighlight");
         if (this.recordPlayingUpFor > 0 && this.highlightingItemStack != null) {
            String var85 = this.highlightingItemStack.getDisplayName();
            int var47 = (var6 - var8.getStringWidth(var85)) / 2;
            int var67 = var7 - 59;
            if (!this.mc.playerController.method_513()) {
               var67 += 14;
            }

            int var72 = (int)((float)this.recordPlayingUpFor * 256.0F / 10.0F);
            if (var72 > 255) {
               var72 = 255;
            }

            if (var72 > 0) {
               GL11.glPushMatrix();
               GL11.glEnable(3042);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
               var8.drawStringWithShadow(var85, (float)var47, (float)var67, 16777215 + (var72 << 24));
               GL11.glDisable(3042);
               GL11.glPopMatrix();
            }
         }

         this.mc.mcProfiler.endSection();
      }

      if (this.mc.isDemo()) {
         this.mc.mcProfiler.startSection("demo");
         String var86 = "";
         if (this.mc.theWorld.getTotalWorldTime() >= 120500L) {
            var86 = I18n.format("demo.demoExpired");
         } else {
            var86 = I18n.format("demo.remainingTime", StringUtils.ticksToElapsedTime((int)(120500L - this.mc.theWorld.getTotalWorldTime())));
         }

         int var48 = var8.getStringWidth(var86);
         var8.drawStringWithShadow(var86, (float)(var6 - var48 - 10), 5.0F, 16777215);
         this.mc.mcProfiler.endSection();
      }

      if (this.mc.gameSettings.showDebugInfo) {
         this.mc.mcProfiler.startSection("debug");
         GL11.glPushMatrix();
         var8.drawStringWithShadow("Minecraft 1.7.10 (" + this.mc.debugProfilerName + ")", 2.0F, 2.0F, 16777215);
         var8.drawStringWithShadow(this.mc.debugInfoRenders(), 2.0F, 12.0F, 16777215);
         var8.drawStringWithShadow(this.mc.getEntityDebug(), 2.0F, 22.0F, 16777215);
         var8.drawStringWithShadow(this.mc.debugInfoEntities(), 2.0F, 32.0F, 16777215);
         var8.drawStringWithShadow(this.mc.getWorldProviderName(), 2.0F, 42.0F, 16777215);
         long var94 = Runtime.getRuntime().maxMemory();
         long var98 = Runtime.getRuntime().totalMemory();
         long var101 = Runtime.getRuntime().freeMemory();
         long var104 = var98 - var101;
         String var78 = "Used memory: " + var104 * 100L / var94 + "% (" + var104 / 1024L / 1024L + "MB) of " + var94 / 1024L / 1024L + "MB";
         int var14 = 14737632;
         this.drawString(var8, var78, var6 - var8.getStringWidth(var78) - 2, 2, 14737632);
         var78 = "Allocated memory: " + var98 * 100L / var94 + "% (" + var98 / 1024L / 1024L + "MB)";
         this.drawString(var8, var78, var6 - var8.getStringWidth(var78) - 2, 12, 14737632);
         var78 = "Display: " + Display.getWidth() + "x" + Display.getHeight() + " (" + Config.openGlVendor + ")";
         this.drawString(var8, var78, var6 - var8.getStringWidth(var78) - 2, 32, 14737632);
         var78 = Config.openGlRenderer;
         this.drawString(var8, var78, var6 - var8.getStringWidth(var78) - 2, 42, 14737632);
         var78 = Config.openGlVersion;
         this.drawString(var8, var78, var6 - var8.getStringWidth(var78) - 2, 52, 14737632);
         int var92 = MathHelper.floor_double(this.mc.thePlayer.posX);
         int var56 = MathHelper.floor_double(this.mc.thePlayer.posY);
         int var88 = MathHelper.floor_double(this.mc.thePlayer.posZ);
         this.drawString(var8, String.format("x: %.5f (%d) // c: %d (%d)", this.mc.thePlayer.posX, var92, var92 >> 4, var92 & 15), 2, 64, 14737632);
         this.drawString(var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.mc.thePlayer.boundingBox.minY, this.mc.thePlayer.posY), 2, 72, 14737632);
         this.drawString(var8, String.format("z: %.5f (%d) // c: %d (%d)", this.mc.thePlayer.posZ, var88, var88 >> 4, var88 & 15), 2, 80, 14737632);
         int var90 = MathHelper.floor_double((double)(this.mc.thePlayer.rotationYaw * 4.0F / 360.0F) + 0.5) & 3;
         this.drawString(
            var8, "f: " + var90 + " (" + Direction.directions[var90] + ") / " + MathHelper.wrapAngleTo180_float(this.mc.thePlayer.rotationYaw), 2, 88, 14737632
         );
         if (this.mc.theWorld != null && this.mc.theWorld.blockExists(var92, var56, var88)) {
            Chunk var36 = this.mc.theWorld.getChunkFromBlockCoords(var92, var88);
            this.drawString(
               var8,
               "lc: "
                  + (var36.getTopFilledSegment() + 15)
                  + " b: "
                  + var36.getBiomeGenForWorldCoords(var92 & 15, var88 & 15, this.mc.theWorld.getWorldChunkManager()).biomeName
                  + " bl: "
                  + var36.getSavedLightValue(EnumSkyBlock.Block, var92 & 15, var56, var88 & 15)
                  + " sl: "
                  + var36.getSavedLightValue(EnumSkyBlock.Sky, var92 & 15, var56, var88 & 15)
                  + " rl: "
                  + var36.getBlockLightValue(var92 & 15, var56, var88 & 15, 0),
               2,
               96,
               14737632
            );
         }

         this.drawString(
            var8,
            String.format(
               "ws: %.3f, fs: %.3f, g: %b, fl: %d",
               this.mc.thePlayer.capabilities.getWalkSpeed(),
               this.mc.thePlayer.capabilities.getFlySpeed(),
               this.mc.thePlayer.onGround,
               this.mc.theWorld.getHeightValue(var92, var88)
            ),
            2,
            104,
            14737632
         );
         if (this.mc.entityRenderer != null && this.mc.entityRenderer.isShaderActive()) {
            this.drawString(var8, String.format("shader: %s", this.mc.entityRenderer.getShaderGroup().getShaderGroupName()), 2, 112, 14737632);
         }

         GL11.glPopMatrix();
         this.mc.mcProfiler.endSection();
      }

      if (field_90) {
         this.mc.fontRendererObj.drawStringWithShadow("Uploading screenshot...", 4.0F, (float)(var5.getScaledHeight() - 24), -1);
      }

      if (this.mc.currentScreen instanceof CBModulesGui || this.mc.currentScreen instanceof CBModulePlaceGui) {
         ClientRef.cb.getEventBus().callEvent(new RenderPreviewEvent(var5));
      }

      ClientRef.cb.getEventBus().callEvent(new ScoreboardDrawEvent(var5));
      if (!this.mc.gameSettings.showDebugInfo || (Boolean)ClientRef.cb.getGlobalSettings().customCrosshair.getValue()) {
         HudCache.post(ClientRef.cb.getEventBus(), new GuiDrawEvent(var5));
      }

      if (this.mc.currentScreen == null) {
         OverlayGui.getInstance().renderGameOverlay();
      }

      if (this.updateCounter > 0) {
         this.mc.mcProfiler.startSection("overlayMessage");
         float var54 = (float)this.updateCounter - par1;
         int var49 = (int)(var54 * 255.0F / 20.0F);
         if (var49 > 255) {
            var49 = 255;
         }

         if (var49 > 8) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float)(var6 / 2), (float)(var7 - 68), 0.0F);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            int var68 = 16777215;
            if (this.recordIsPlaying) {
               var68 = Color.HSBtoRGB(var54 / 50.0F, 0.7F, 0.6F) & 16777215;
            }

            var8.drawString(this.recordPlaying, -var8.getStringWidth(this.recordPlaying) / 2, -4, var68 + (var49 << 24 & 0xFF000000));
            GL11.glDisable(3042);
            GL11.glPopMatrix();
         }

         this.mc.mcProfiler.endSection();
      }

      ScoreObjective var95 = this.mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(1);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glDisable(3008);
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, (float)(var7 - 48), 0.0F);
      this.mc.mcProfiler.startSection("chat");
      this.persistantChatGUI.drawChat(this.remainingHighlightTicks);
      this.mc.mcProfiler.endSection();
      GL11.glPopMatrix();
      var95 = this.mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(0);
      TabEditorModule var97 = ClientRef.cb.getModuleManager().tabEditorModule;
      if ((!var97.isRenderHud() || !var97.isIsEditable())
         && this.mc.gameSettings.keyBindPlayerList.getIsKeyPressed()
         && (!this.mc.isJava64bit() || this.mc.thePlayer.sendQueue.playerInfoList.size() > 1 || var95 != null)) {
         this.mc.mcProfiler.startSection("playerList");
         boolean var99 = var97.isIsEditable();
         NetHandlerPlayClient var100 = this.mc.thePlayer.sendQueue;
         List var102 = var100.playerInfoList;
         int var73 = var100.currentServerMaxPlayers;
         int var51 = var73;

         int var53;
         for (var53 = 1; var51 > 20; var51 = (var73 + var53 - 1) / var53) {
            var53++;
         }

         int var103 = 300 / var53;
         if (var103 > 150) {
            var103 = 150;
         }

         int var105 = (var6 - var53 * var103) / 2;
         byte var106 = 15;
         if (var99) {
            if ((Boolean)TabEditorModule.background.getValue()) {
               drawRect(
                  (float)(var105 - 1),
                  (float)(var106 - 1),
                  (float)(var105 + var103 * var53),
                  (float)(var106 + 9 * var51),
                  TabEditorModule.backgroundColor.getColorValue()
               );
            }
         } else {
            drawRect((float)(var105 - 1), (float)(var106 - 1), (float)(var105 + var103 * var53), (float)(var106 + 9 * var51), Integer.MIN_VALUE);
         }

         for (int var55 = 0; var55 < var73; var55++) {
            int var93 = var105 + var55 % var53 * var103;
            int var57 = var106 + var55 / var53 * 9;
            int var107 = TabEditorModule.rowColor.getColorValue();
            if (var55 < var102.size()) {
               GuiPlayerInfo var37 = (GuiPlayerInfo)var102.get(var55);
               int varP37 = PingSpoofModule.displayedPing(var37.name, var37.responseTime);
               if (varP37 < -1) {
                  var107 = TabEditorModule.lowPingColor.getColorValue();
               } else if (varP37 < 150) {
                  var107 = TabEditorModule.lowPingColor.getColorValue();
               } else if (varP37 < 300) {
                  var107 = TabEditorModule.mediumPingColor.getColorValue();
               } else if (varP37 < 600) {
                  var107 = TabEditorModule.highPingColor.getColorValue();
               } else if (varP37 < 1000) {
                  var107 = TabEditorModule.extremelyHighPingColor.getColorValue();
               } else {
                  var107 = TabEditorModule.rowColor.getColorValue();
               }
            }

            int var108 = Math.min(TabEditorModule.rowColor.getColorValue() >> 24 & 0xFF, var107 >> 24 & 0xFF);
            int var38 = var107 >> 16 & 0xFF;
            int var39 = var107 >> 8 & 0xFF;
            int var40 = var107 & 0xFF;
            if (var99) {
               if ((Boolean)TabEditorModule.rowBackground.getValue() && var55 >= var102.size()) {
                  drawRect(
                     (float)var93,
                     (float)var57,
                     (float)(var93 + var103 - 1),
                     (float)(var57 + 8),
                     (Boolean)TabEditorModule.pingRowColor.getValue() ? new Color(var38, var39, var40, var108).getRGB() : TabEditorModule.rowColor.getColorValue()
                  );
               }
            } else {
               drawRect((float)var93, (float)var57, (float)(var93 + var103 - 1), (float)(var57 + 8), 553648127);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3008);
            if (var55 < var102.size()) {
               GuiPlayerInfo var41 = (GuiPlayerInfo)var102.get(var55);
               int varP = PingSpoofModule.displayedPing(var41.name, var41.responseTime);
               ScorePlayerTeam var42 = this.mc.theWorld.getScoreboard().getPlayersTeam(var41.name);
               String var83 = ScorePlayerTeam.formatPlayerName(var42, NameSpoofModule.getDisplayName(var41.name));
               if ((Boolean)TabEditorModule.rowBackground.getValue() && var99) {
                  if (var83.contains(Minecraft.getMinecraft().getSession().getUsername()) && (Boolean)TabEditorModule.hightlightBackgroundInTab.getValue()) {
                     Gui.drawRect(
                        (float)var93, (float)var57, (float)(var93 + var103 - 1), (float)(var57 + 8), TabEditorModule.hightlightedRowColor.getColorValue()
                     );
                  } else {
                     Gui.drawRect(
                        (float)var93,
                        (float)var57,
                        (float)(var93 + var103 - 1),
                        (float)(var57 + 8),
                        (Boolean)TabEditorModule.pingRowColor.getValue() ? new Color(var38, var39, var40, var108).getRGB() : TabEditorModule.rowColor.getColorValue()
                     );
                  }
               }

               if (var83.contains(Minecraft.getMinecraft().getSession().getUsername()) && var99 && (Boolean)TabEditorModule.hightlightNameInTab.getValue()) {
                  var8.drawString(
                     this.stripColor(var83),
                     (float)var93,
                     (float)var57,
                     TabEditorModule.hightlightedNameColor.getColorValue(),
                     (Boolean)TabEditorModule.nameTextShadow.getValue()
                  );
               } else {
                  var8.drawString(var83, (float)var93, (float)var57, 16777215, !var99 || (Boolean)TabEditorModule.nameTextShadow.getValue());
               }

               if (var95 != null) {
                  int var89 = var93 + var8.getStringWidth(var83) + 5;
                  int var91 = var93 + var103 - 12 - 5;
                  if (var91 - var89 > 5) {
                     Score var43 = var95.getScoreboard().getValueFromObjective(var41.name, var95);
                     String var44 = EnumChatFormatting.YELLOW + "" + var43.getScorePoints();
                     var8.drawStringWithShadow(var44, (float)(var91 - var8.getStringWidth(var44)), (float)var57, 16777215);
                  }
               }

               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               byte var109;
               if (varP < -1) {
                  var109 = 5;
                  this.pingColor = TabEditorModule.lowPingColor.getColorValue();
               } else if (varP < 150) {
                  var109 = 0;
                  this.pingColor = TabEditorModule.lowPingColor.getColorValue();
               } else if (varP < 300) {
                  var109 = 1;
                  this.pingColor = TabEditorModule.mediumPingColor.getColorValue();
               } else if (varP < 600) {
                  var109 = 2;
                  this.pingColor = TabEditorModule.highPingColor.getColorValue();
               } else if (varP < 1000) {
                  var109 = 3;
                  this.pingColor = TabEditorModule.extremelyHighPingColor.getColorValue();
               } else {
                  var109 = 4;
                  this.pingColor = -1;
               }

               if (!(Boolean)TabEditorModule.dynamicPingNumberColor.getValue()) {
                  this.pingColor = TabEditorModule.staticPingColor.getColorValue();
               }

               if (varP != -1 && varP != 0 && (!var99 || (Boolean)TabEditorModule.ping.getValue())) {
                  this.mc.getTextureManager().bindTexture(icons);
                  byte var110 = 0;
                  boolean var45 = false;
                  if (!(Boolean)TabEditorModule.pingAsNumber.getValue()) {
                     zLevel += 100.0F;
                     method_209(var93 + var103 - 12, var57, var110 * 10, 176 + var109 * 8, 10, 8);
                     zLevel -= 100.0F;
                  } else {
                     var8.drawString(
                        varP + "",
                        (float)var93 + (float)var103 - (float)var8.getStringWidth(varP + ""),
                        (float)var57,
                        this.pingColor,
                        (Boolean)TabEditorModule.pingTextShadow.getValue()
                     );
                  }
               }
            }
         }
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3008);
   }

   private String stripColor(String input) {
      return input == null ? null : this.STRIP_COLOR_PATTERN.matcher(input).replaceAll("§r");
   }

   private void renderIcons(int var1, int var2) {
      boolean var3 = this.mc.thePlayer.hurtResistantTime / 3 % 2 == 1;
      if (this.mc.thePlayer.hurtResistantTime < 10) {
         var3 = false;
      }

      int var4 = MathHelper.ceiling_float_int(this.mc.thePlayer.getHealth());
      int var5 = MathHelper.ceiling_float_int(this.mc.thePlayer.prevHealth);
      this.rand.setSeed((long)(this.remainingHighlightTicks * 312871));
      boolean var6 = false;
      FoodStats var7 = this.mc.thePlayer.getFoodStats();
      int var8 = var7.getFoodLevel();
      int var9 = var7.getPrevFoodLevel();
      IAttributeInstance var10 = this.mc.thePlayer.getEntityAttribute(SharedMonsterAttributes.maxHealth);
      int var11 = var1 / 2 - 91;
      int var12 = var1 / 2 + 91;
      int var13 = var2 - 39;
      float var14 = (float)var10.getAttributeValue();
      float var15 = this.mc.thePlayer.getAbsorptionAmount();
      int var16 = MathHelper.ceiling_float_int((var14 + var15) / 2.0F / 10.0F);
      int var17 = Math.max(10 - (var16 - 2), 3);
      int var18 = var13 - (var16 - 1) * var17 - 10;
      float var19 = var15;
      int var20 = this.mc.thePlayer.getTotalArmorValue();
      int var21 = -1;
      if (this.mc.thePlayer.isPotionActive(Potion.regeneration)) {
         var21 = this.remainingHighlightTicks % MathHelper.ceiling_float_int(var14 + 5.0F);
      }

      this.mc.mcProfiler.startSection("armor");

      for (int var22 = 0; var22 < 10; var22++) {
         if (var20 > 0) {
            int var23 = var11 + var22 * 8;
            if (var22 * 2 + 1 < var20) {
               method_209(var23, var18, 34, 9, 9, 9);
            }

            if (var22 * 2 + 1 == var20) {
               method_209(var23, var18, 25, 9, 9, 9);
            }

            if (var22 * 2 + 1 > var20) {
               method_209(var23, var18, 16, 9, 9, 9);
            }
         }
      }

      this.mc.mcProfiler.endStartSection("health");

      for (int var371 = MathHelper.ceiling_float_int((var14 + var15) / 2.0F) - 1; var371 >= 0; var371--) {
         int var23x = 16;
         if (this.mc.thePlayer.isPotionActive(Potion.poison)) {
            var23x += 36;
         } else if (this.mc.thePlayer.isPotionActive(Potion.wither)) {
            var23x += 72;
         }

         byte var27 = 0;
         if (var3) {
            var27 = 1;
         }

         int var24 = MathHelper.ceiling_float_int((float)(var371 + 1) / 10.0F) - 1;
         int var25 = var11 + var371 % 10 * 8;
         int var26 = var13 - var24 * var17;
         if (var4 <= 4) {
            var26 += this.rand.nextInt(2);
         }

         if (var371 == var21) {
            var26 -= 2;
         }

         byte var28 = 0;
         if (this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
            var28 = 5;
         }

         method_209(var25, var26, 16 + var27 * 9, 9 * var28, 9, 9);
         if (var3) {
            if (var371 * 2 + 1 < var5) {
               method_209(var25, var26, var23x + 54, 9 * var28, 9, 9);
            }

            if (var371 * 2 + 1 == var5) {
               method_209(var25, var26, var23x + 63, 9 * var28, 9, 9);
            }
         }

         if (var19 > 0.0F) {
            if (var19 == var15 && var15 % 2.0F == 1.0F) {
               method_209(var25, var26, var23x + 153, 9 * var28, 9, 9);
            } else {
               method_209(var25, var26, var23x + 144, 9 * var28, 9, 9);
            }

            var19 -= 2.0F;
         } else {
            if (var371 * 2 + 1 < var4) {
               method_209(var25, var26, var23x + 36, 9 * var28, 9, 9);
            }

            if (var371 * 2 + 1 == var4) {
               method_209(var25, var26, var23x + 45, 9 * var28, 9, 9);
            }
         }
      }

      Entity var37 = this.mc.thePlayer.ridingEntity;
      if (var37 == null) {
         this.mc.mcProfiler.endStartSection("food");

         for (int var23xx = 0; var23xx < 10; var23xx++) {
            int var38 = var13;
            int var24x = 16;
            byte var29 = 0;
            if (this.mc.thePlayer.isPotionActive(Potion.hunger)) {
               var24x += 36;
               var29 = 13;
            }

            if (this.mc.thePlayer.getFoodStats().getSaturationLevel() <= 0.0F && this.remainingHighlightTicks % (var8 * 3 + 1) == 0) {
               var38 = var13 + (this.rand.nextInt(3) - 1);
            }

            if (var6) {
               var29 = 1;
            }

            int var26x = var12 - var23xx * 8 - 9;
            method_209(var26x, var38, 16 + var29 * 9, 27, 9, 9);
            if (var6) {
               if (var23xx * 2 + 1 < var9) {
                  method_209(var26x, var38, var24x + 54, 27, 9, 9);
               }

               if (var23xx * 2 + 1 == var9) {
                  method_209(var26x, var38, var24x + 63, 27, 9, 9);
               }
            }

            if (var23xx * 2 + 1 < var8) {
               method_209(var26x, var38, var24x + 36, 27, 9, 9);
            }

            if (var23xx * 2 + 1 == var8) {
               method_209(var26x, var38, var24x + 45, 27, 9, 9);
            }
         }
      } else if (var37 instanceof EntityLivingBase) {
         this.mc.mcProfiler.endStartSection("mountHealth");
         EntityLivingBase var39 = (EntityLivingBase)var37;
         int var38x = (int)Math.ceil((double)var39.getHealth());
         float var30 = var39.getMaxHealth();
         int var25x = (int)(var30 + 0.5F) / 2;
         if (var25x > 30) {
            var25x = 30;
         }

         int var26xx = var13;

         for (int var31 = 0; var25x > 0; var31 += 20) {
            int var32 = Math.min(var25x, 10);
            var25x -= var32;

            for (int var33 = 0; var33 < var32; var33++) {
               byte var34 = 52;
               byte var35 = 0;
               if (var6) {
                  var35 = 1;
               }

               int var36 = var12 - var33 * 8 - 9;
               method_209(var36, var26xx, var34 + var35 * 9, 9, 9, 9);
               if (var33 * 2 + 1 + var31 < var38x) {
                  method_209(var36, var26xx, var34 + 36, 9, 9, 9);
               }

               if (var33 * 2 + 1 + var31 == var38x) {
                  method_209(var36, var26xx, var34 + 45, 9, 9, 9);
               }
            }

            var26xx -= 10;
         }
      }

      this.mc.mcProfiler.endStartSection("air");
      if (this.mc.thePlayer.isInsideOfMaterial(Material.water)) {
         int var23xx = this.mc.thePlayer.getAir();
         int var38x = MathHelper.ceiling_double_int((double)(var23xx - 2) * 10.0 / 300.0);
         int var24xx = MathHelper.ceiling_double_int((double)var23xx * 10.0 / 300.0) - var38x;

         for (int var25x = 0; var25x < var38x + var24xx; var25x++) {
            if (var25x < var38x) {
               method_209(var12 - var25x * 8 - 9, var18, 16, 18, 9, 9);
            } else {
               method_209(var12 - var25x * 8 - 9, var18, 25, 18, 9, 9);
            }
         }
      }

      this.mc.mcProfiler.endSection();
   }

   private void renderBossHealth() {
      if (BossStatus.bossName != null && BossStatus.statusBarTime > 0) {
         this.mc.getTextureManager().bindTexture(icons);
      }
   }

   private void renderPumpkinBlur(int par1, int par2) {
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      this.mc.getTextureManager().bindTexture(pumpkinBlurTexPath);
      Tessellator var3 = Tessellator.instance;
      var3.startDrawingQuads();
      var3.addVertexWithUV(0.0, (double)par2, -90.0, 0.0, 1.0);
      var3.addVertexWithUV((double)par1, (double)par2, -90.0, 1.0, 1.0);
      var3.addVertexWithUV((double)par1, 0.0, -90.0, 1.0, 0.0);
      var3.addVertexWithUV(0.0, 0.0, -90.0, 0.0, 0.0);
      var3.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderVignette(float par1, int par2, int par3) {
      float var4 = (Float)ClientRef.cb.getGlobalSettings().vignetteOpacity.getValue();
      if ((Boolean)ClientRef.cb.getGlobalSettings().forceVignette.getValue()) {
         par1 = var4;
      } else {
         par1 = 1.0F - par1;
      }

      if (par1 < 0.0F) {
         par1 = 0.0F;
      }

      if (par1 > 1.0F) {
         par1 = 1.0F;
      }

      this.prevVignetteBrightness = (float)(
         (double)this.prevVignetteBrightness + (double)(par1 - this.prevVignetteBrightness) * 0.01863636277800753 * 0.5365854F
      );
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(0, 769, 1, 0);
      GL11.glColor4f(this.prevVignetteBrightness, this.prevVignetteBrightness, this.prevVignetteBrightness, 1.0F);
      this.mc.getTextureManager().bindTexture(vignetteTexPath);
      Tessellator var5 = Tessellator.instance;
      var5.startDrawingQuads();
      var5.addVertexWithUV(0.0, (double)par3, -90.0, 0.0, 1.0);
      var5.addVertexWithUV((double)par2, (double)par3, -90.0, 1.0, 1.0);
      var5.addVertexWithUV((double)par2, 0.0, -90.0, 1.0, 0.0);
      var5.addVertexWithUV(0.0, 0.0, -90.0, 0.0, 0.0);
      var5.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
   }

   private void func_130015_b(float par1, int par2, int par3) {
      if (par1 < 1.0F) {
         par1 *= par1;
         par1 *= par1;
         par1 = par1 * 0.8F + 0.2F;
      }

      GL11.glDisable(3008);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, par1);
      IIcon var4 = Blocks.portal.getBlockTextureFromSide(1);
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      float var5 = var4.method_313();
      float var6 = var4.method_310();
      float var7 = var4.method_311();
      float var8 = var4.method_312();
      Tessellator var9 = Tessellator.instance;
      var9.startDrawingQuads();
      var9.addVertexWithUV(0.0, (double)par3, -90.0, (double)var5, (double)var8);
      var9.addVertexWithUV((double)par2, (double)par3, -90.0, (double)var7, (double)var8);
      var9.addVertexWithUV((double)par2, 0.0, -90.0, (double)var7, (double)var6);
      var9.addVertexWithUV(0.0, 0.0, -90.0, (double)var5, (double)var6);
      var9.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderInventorySlot(int par1, int par2, int par3, float par4) {
      ItemStack var5 = this.mc.thePlayer.inventory.mainInventory[par1];
      if (var5 != null) {
         float var6 = (float)var5.animationsToGo - par4;
         if (var6 > 0.0F) {
            GL11.glPushMatrix();
            float var7 = 1.0F + var6 / 5.0F;
            GL11.glTranslatef((float)(par2 + 8), (float)(par3 + 12), 0.0F);
            GL11.glScalef(1.0F / var7, (var7 + 1.0F) / 2.0F, 1.0F);
            GL11.glTranslatef((float)(-(par2 + 8)), (float)(-(par3 + 12)), 0.0F);
         }

         itemRenderer.renderItemAndEffectIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), var5, par2, par3);
         if (var6 > 0.0F) {
            GL11.glPopMatrix();
         }

         itemRenderer.renderItemOverlayIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), var5, par2, par3);
      }
   }

   public void updateTick() {
      if (this.updateCounter > 0) {
         this.updateCounter--;
      }

      this.remainingHighlightTicks++;
      if (this.mc.thePlayer != null) {
         ItemStack var1 = this.mc.thePlayer.inventory.getCurrentItem();
         if (var1 == null) {
            this.recordPlayingUpFor = 0;
         } else if (this.highlightingItemStack != null
            && var1.getItem() == this.highlightingItemStack.getItem()
            && ItemStack.areItemStackTagsEqual(var1, this.highlightingItemStack)
            && (var1.isItemStackDamageable() || var1.getMetadata() == this.highlightingItemStack.getMetadata())) {
            if (this.recordPlayingUpFor > 0) {
               this.recordPlayingUpFor--;
            }
         } else {
            this.recordPlayingUpFor = 40;
         }

         this.highlightingItemStack = var1;
      }
   }

   public void setRecordPlayingMessage(String par1) {
      this.setRecordPlaying(I18n.format("record.nowPlaying", par1), true);
   }

   public void setRecordPlaying(String var1, boolean var2) {
      this.recordPlaying = var1;
      this.updateCounter = 60;
      this.recordIsPlaying = var2;
   }

   public GuiNewChat getChatGUI() {
      return this.persistantChatGUI;
   }

   public int getUpdateCounter() {
      return this.remainingHighlightTicks;
   }
}
