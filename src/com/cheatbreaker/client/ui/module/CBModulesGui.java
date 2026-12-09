package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.ExtendedBox;
import com.cheatbreaker.client.custom.HiddenUi;
import com.cheatbreaker.client.custom.OptimizationScreen;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.element.module.ModuleListElement;
import com.cheatbreaker.client.ui.element.module.ModulePreviewContainer;
import com.cheatbreaker.client.ui.element.module.ModulesGuiButtonElement;
import com.cheatbreaker.client.ui.element.profile.ProfilesListElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import com.cheatbreaker.client.util.ClientDiagnosticReport;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class CBModulesGui extends GuiScreen {
   public static CBModulesGui instance;
   private final ResourceLocation cogIcon = new ResourceLocation("client/icons/cog-64.png");
   private final ResourceLocation deleteIcon = new ResourceLocation("client/icons/delete-64.png");
   private final ResourceLocation resourceLocation = new ResourceLocation("client/logo_full_white.png");
   private final List<CBModulePosition> positions = new ArrayList<>();
   private final List<AbstractScrollableElement> list = new ArrayList<>();
   private final List<ModulesGuiButtonElement> buttons = new ArrayList<>();
   private List<AbstractModule> modules;
   private ModulesGuiButtonElement helpButton;
   public ModulesGuiButtonElement showGuidesButton;
   private ModulesGuiButtonElement bugReportButton;
   @Deprecated
   public AbstractScrollableElement abstractScrollableElement;
   @Deprecated
   public AbstractScrollableElement abstractScrollableElement2;
   public AbstractScrollableElement abstractScrollableElement3;
   public AbstractScrollableElement profilesElement;
   public AbstractScrollableElement modulesElement;
   public AbstractScrollableElement staffModulesElement;
   public AbstractScrollableElement abstractScrollableElement4 = null;
   public AbstractScrollableElement currentScrollableElement = null;
   private static AbstractModule draggingModule;
   private boolean field_43 = false;
   private float field_44;
   private float field_45;
   private List<ModuleActionData> redo;
   private List<ModuleActionData> undoList;
   private int arrowKeyMoves;
   private int someMouseX;
   private boolean field_46 = false;
   private ModuleDataHolder dataHolder;
   private boolean ifBugReportIsClicked = false;
   public static boolean allMenusClosed = false;
   private int someMouseY;
   private ExtendedBox bugReportBox;
   private int field_47 = 0;
   public CheatBreaker cb;
   public float masterHeightWidth;
   public boolean notMaster;

   public CBModulesGui() {
      this.cb = ClientRef.cb;
      this.masterHeightWidth = 0.0F;
      this.notMaster = !CheatBreaker.method_351().equalsIgnoreCase("master");
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
      this.mc.entityRenderer.method_142();
   }

   @Override
   public void s_() {
      this.handleMouseInput();
      Keyboard.enableRepeatEvents(true);
      this.modules = new ArrayList<>();
      this.modules.addAll(this.cb.getModuleManager().modules);
      this.redo = new ArrayList<>();
      this.undoList = new ArrayList<>();
      this.arrowKeyMoves = -1;
      this.someMouseX = -1;
      this.someMouseY = 0;
      instance = this;
      draggingModule = null;
      allMenusClosed = false;
      this.abstractScrollableElement4 = null;
      this.currentScrollableElement = null;
      this.dataHolder = null;
      allMenusClosed = false;
      float var1 = 1.0F / CheatBreaker.method_338();
      int var2 = (int)((float)this.width / var1);
      int var3 = (int)((float)this.height / var1);
      this.list.clear();
      this.buttons.clear();
      List var4 = this.cb.getModuleManager().modules;
      List var5 = this.cb.getModuleManager().staffModules;
      this.list.add(this.modulesElement = new ModulePreviewContainer(var1, var2 / 2 - 565, var3 / 2 + 14, 370, var3 / 2 - 35));
      this.list.add(this.staffModulesElement = new OptimizationScreen(var5, var1, var2 / 2 + 195, var3 / 2 + 14, 370, var3 / 2 - 35));
      this.list.add(this.abstractScrollableElement3 = new OptimizationScreen(var4, var1, var2 / 2 + 195, var3 / 2 + 14, 370, var3 / 2 - 35));
      this.list.add(this.profilesElement = new ProfilesListElement(var1, var2 / 2 - 565, var3 / 2 + 14, 370, var3 / 2 - 35));
      this.helpButton = new ModulesGuiButtonElement((AbstractScrollableElement)null, "eye-64.png", 4, var3 - 32, 28, 28, -12418828, var1);
      this.showGuidesButton = new ModulesGuiButtonElement((AbstractScrollableElement)null, "?", 36, var3 - 32, 28, 28, -12418828, var1);
      if (this.notMaster) {
         this.bugReportButton = new ModulesGuiButtonElement(null, "Bug report", 68, var3 - 32, 140, 28, -12418828, var1);
         this.bugReportBox = new ExtendedBox(this.mc.fontRendererObj, 68, var3 - 58, 140, 20);
      }

      if (this.cb.isUsingStaffModules()) {
         this.buttons.add(new ModulesGuiButtonElement(this.staffModulesElement, "Staff Mods", var2 / 2 - 50, var3 / 2 - 44, 100, 20, -9442858, var1));
      }

      this.buttons.add(new ModulesGuiButtonElement(this.modulesElement, "Mods", var2 / 2 - 50, var3 / 2 - 19, 100, 28, -13916106, var1));
      this.buttons.add(new ModulesGuiButtonElement(this.abstractScrollableElement3, "cog-64.png", var2 / 2 + 54, var3 / 2 - 19, 28, 28, -12418828, var1));
      this.buttons.add(new ModulesGuiButtonElement(this.profilesElement, "profiles-64.png", var2 / 2 - 82, var3 / 2 - 19, 28, 28, -12418828, var1));
      allMenusClosed = false;
      this.abstractScrollableElement4 = null;
      this.field_47 = 5;
   }

   @Override
   public void updateScreen() {
      float var1 = 1.0F / CheatBreaker.method_338();
      int var2 = (int)((float)this.width / var1);
      int var10000 = (int)((float)this.height / var1);
      this.setFocusedElement(var2);
      if (this.ifBugReportIsClicked && this.notMaster) {
         this.bugReportBox.method_25();
      }

      if (!this.positions.isEmpty()) {
         boolean var4 = Keyboard.isKeyDown(203);
         boolean var5 = Keyboard.isKeyDown(205);
         boolean var6 = Keyboard.isKeyDown(200);
         boolean var7 = Keyboard.isKeyDown(208);
         if (var4 || var5 || var6 || var7) {
            this.someMouseY++;
            if (this.someMouseY > 10) {
               for (CBModulePosition var9 : this.positions) {
                  AbstractModule var10 = var9.module;
                  if (var10 != null) {
                     if (var4) {
                        var10.setTranslations((float)((int)var10.method_205() - 1), (float)((int)var10.method_204()));
                     } else if (var5) {
                        var10.setTranslations((float)((int)var10.method_205() + 1), (float)((int)var10.method_204()));
                     } else if (var6) {
                        var10.setTranslations((float)((int)var10.method_205()), (float)((int)var10.method_204() - 1));
                     } else if (var7) {
                        var10.setTranslations((float)((int)var10.method_205()), (float)((int)var10.method_204() + 1));
                     }
                  }
               }
            }
         }
      }

      float var11 = this.field_47 > 30 ? 2.0F + (float)this.field_47 / 2.0F : 4.0F;
      if ((float)this.field_47 + var11 >= 255.0F) {
         this.field_47 = 255;
      } else {
         this.field_47 = (int)((float)this.field_47 + var11);
      }
   }

   private float getIntersectionFloat(Rectangle rectangle, Rectangle rectangle2) {
      float var3 = (float)Math.max(Math.abs(rectangle.x - rectangle2.x) - rectangle2.width / 2, 0);
      float var4 = (float)Math.max(Math.abs(rectangle.y - rectangle2.y) - rectangle2.height / 2, 0);
      return var3 * var3 + var4 * var4;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float f) {
      super.drawScreen(mouseX, mouseY, f);
      this.method_560();
      ScaledResolution var4 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      float var5 = 1.0F / CheatBreaker.method_338();
      if (draggingModule != null) {
         if (!Mouse.isButtonDown(1)) {
            RenderUtil.method_494(2.0, 0.0, 2.5, (double)this.height, 0.0, -15599126);
            RenderUtil.method_494((double)((float)this.width - 2.5F), 0.0, (double)(this.width - 2), (double)this.height, 0.0, -15599126);
            RenderUtil.method_494(0.0, 2.0, (double)this.width, 2.5, 0.0, -15599126);
            RenderUtil.method_494(0.0, (double)((float)this.height - 3.5F), (double)this.width, (double)(this.height - 3), 0.0, -15599126);
         }

         this.modules
            .sort(
               (var2x, var3x) -> {
                  if (var2x != draggingModule && var3x != draggingModule && var2x.getGuiAnchor() != null && var3x.getGuiAnchor() != null) {
                     float[] var4x = var2x.getScaledPoints(var4, true);
                     float[] var50x = var3x.getScaledPoints(var4, true);
                     float[] var6 = draggingModule.getScaledPoints(var4, true);
                     Rectangle var70 = new Rectangle(
                        (int)(var4x[0] * (Float)var2x.scale.getValue()),
                        (int)(var4x[1] * (Float)var2x.scale.getValue()),
                        (int)(var2x.width * (Float)var2x.scale.getValue()),
                        (int)(var2x.field_4 * (Float)var2x.scale.getValue())
                     );
                     Rectangle var8x = new Rectangle(
                        (int)(var50x[0] * (Float)var3x.scale.getValue()),
                        (int)(var50x[1] * (Float)var3x.scale.getValue()),
                        (int)(var3x.width * (Float)var3x.scale.getValue()),
                        (int)(var3x.field_4 * (Float)var3x.scale.getValue())
                     );
                     Rectangle var9x = new Rectangle(
                        (int)(var6[0] * (Float)draggingModule.scale.getValue()),
                        (int)(var6[1] * (Float)draggingModule.scale.getValue()),
                        (int)(draggingModule.width * (Float)draggingModule.scale.getValue()),
                        (int)(draggingModule.field_4 * (Float)draggingModule.scale.getValue())
                     );

                     try {
                        return this.getIntersectionFloat(var70, var9x) > this.getIntersectionFloat(var8x, var9x) ? -1 : 1;
                     } catch (Exception var11) {
                        return 0;
                     }
                  } else {
                     return 0;
                  }
               }
            );
         CBModulePosition var9 = this.getModulePosition(draggingModule);
         if (var9 != null) {
            this.positions.remove(var9);
            this.positions.add(var9);
         }

         for (CBModulePosition var10 : this.positions) {
            this.method_456(var10, mouseX, mouseY, var4);
            if ((Boolean)this.cb.getGlobalSettings().snapModules.getValue() && this.field_43 && !Mouse.isButtonDown(1) && var10.module == draggingModule) {
               for (AbstractModule var12 : this.modules) {
                  if (this.getModulePosition(var12) == null
                     && var12.getGuiAnchor() != null
                     && var12.isIsEditable()
                     && (!var12.getName().contains("Zans") || !this.cb.getModuleManager().minmap.getVoxelMap().getMapOptions().field_633)) {
                     float var13 = this.masterHeightWidth;
                     float var14 = this.masterHeightWidth;
                     if (var12.width < var13) {
                        var12.width = var13;
                     }

                     if (var12.field_4 < var14) {
                        var12.field_4 = var14;
                     }

                     if (var10.module.width < var13) {
                        var10.module.width = var13;
                     }

                     if (var10.module.field_4 < var14) {
                        var10.module.field_4 = var14;
                     }

                     boolean var15 = true;
                     boolean var16 = true;
                     float[] var17 = var12.getScaledPoints(var4, true);
                     float[] var18 = var10.module.getScaledPoints(var4, true);
                     float var19 = var17[0] * (Float)var12.scale.getValue() - var18[0] * (Float)var10.module.scale.getValue();
                     float var20 = (var17[0] + var12.width) * (Float)var12.scale.getValue()
                        - (var18[0] + var10.module.width) * (Float)var10.module.scale.getValue();
                     float var21 = (var17[0] + var12.width) * (Float)var12.scale.getValue() - var18[0] * (Float)var10.module.scale.getValue();
                     float var22 = var17[0] * (Float)var12.scale.getValue() - (var18[0] + var10.module.width) * (Float)var10.module.scale.getValue();
                     float var23 = var17[1] * (Float)var12.scale.getValue() - var18[1] * (Float)var10.module.scale.getValue();
                     float var7 = (var17[1] + var12.field_4) * (Float)var12.scale.getValue()
                        - (var18[1] + var10.module.field_4) * (Float)var10.module.scale.getValue();
                     float var8 = (var17[1] + var12.field_4) * (Float)var12.scale.getValue() - var18[1] * (Float)var10.module.scale.getValue();
                     float var24 = var17[1] * (Float)var12.scale.getValue() - (var18[1] + var10.module.field_4) * (Float)var10.module.scale.getValue();
                     byte var25 = 2;
                     if (var19 >= (float)(-var25) && var19 <= (float)var25) {
                        var15 = false;
                        this.method_448(var19);
                     }

                     if (var20 >= (float)(-var25) && var20 <= (float)var25 && var15) {
                        var15 = false;
                        this.method_448(var20);
                     }

                     if (var22 >= (float)(-var25) && var22 <= (float)var25 && var15) {
                        var15 = false;
                        this.method_448(var22);
                     }

                     if (var21 >= (float)(-var25) && var21 <= (float)var25 && var15) {
                        this.method_448(var21);
                     }

                     if (var23 >= (float)(-var25) && var23 <= (float)var25) {
                        var16 = false;
                        this.method_447(var23);
                     }

                     if (var7 >= (float)(-var25) && var7 <= (float)var25 && var16) {
                        var16 = false;
                        this.method_447(var7);
                     }

                     if (var24 >= (float)(-var25) && var24 <= (float)var25 && var16) {
                        var16 = false;
                        this.method_447(var24);
                     }

                     if (var8 >= (float)(-var25) && var8 <= (float)var25 && var16) {
                        this.method_447(var8);
                     }
                  }
               }
            }
         }
      } else if (this.dataHolder != null) {
         float var29 = 1.0F;
         switch (CBModulesGui$1.$SwitchMap$com$cheatbreaker$client$ui$module$ResizeCorner[this.dataHolder.resizeCorner.ordinal()]) {
            case 1:
               int var34 = mouseY - this.dataHolder.mouseY + (mouseX - this.dataHolder.mouseX);
               var29 = this.dataHolder.scale - (float)var34 / 115.0F;
               break;
            case 2:
               int var33 = mouseY - this.dataHolder.mouseY + (mouseX - this.dataHolder.mouseX);
               var29 = this.dataHolder.scale + (float)var33 / 115.0F;
               break;
            case 3:
               int var32 = mouseX - this.dataHolder.mouseX - (mouseY - this.dataHolder.mouseY);
               var29 = this.dataHolder.scale - (float)var32 / 115.0F;
               break;
            case 4:
               int var31 = mouseX - this.dataHolder.mouseX - (mouseY - this.dataHolder.mouseY);
               var29 = this.dataHolder.scale + (float)var31 / 115.0F;
         }

         if (var29 >= 0.5F && var29 <= 1.5F) {
            this.dataHolder.module.scale.setValue((float)((double)Math.round((double)var29 * 100.0) / 100.0));
         }
      }

      this.method_457(var4);
      boolean var30 = true;

      for (AbstractModule var35 : this.modules) {
         boolean var37 = this.method_453(var5, var35, var4, mouseX, mouseY, var30);
         if (!var37) {
            var30 = false;
         }
      }

      GL11.glPushMatrix();
      GL11.glScalef(var5, var5, var5);
      int var36 = (int)((float)this.width / var5);
      int var38 = (int)((float)this.height / var5);
      this.helpButton.handleDrawElement(mouseX, mouseY, f);
      this.showGuidesButton.handleDrawElement(mouseX, mouseY, f);
      if (this.notMaster) {
         this.bugReportButton.handleDrawElement(mouseX, mouseY, f);
         if (this.ifBugReportIsClicked) {
            this.mc.fontRendererObj.drawString("Bug Description (Press ENTER to send)", 39, var38 - 70, -1);
            this.bugReportBox.method_11();
         }
      }

      float var39 = (float)(this.field_47 * 8) / 255.0F;
      GL11.glPushMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, var39);
      int var40 = 16777215;
      if (var39 / 4.0F > 0.0F && var39 / 4.0F < 1.0F) {
         var40 = new Color(1.0F, 1.0F, 1.0F, var39 / 4.0F).getRGB();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, var39);
      if (var39 > 1.0F) {
         GL11.glTranslatef(-((float)(this.field_47 * 2) - 32.0F) / 12.0F - 1.0F, 0.0F, 0.0F);
      }

      RenderUtil.method_501(
         new ResourceLocation("client/logo_white.png"),
         (float)(var36 / 2 - 31),
         (float)(var38 / 2 - 55 - (this.cb.isUsingStaffModules() ? 22 : 0)),
         51.0F,
         30.0F
      );
      if (var39 > 2.0F) {
         this.cb
            .playBold18px
            .drawString(HiddenUi.title1(this, "| YUKI"), (float)(var36 / 2 + 18), (float)(var38 / 2 - 45 - (this.cb.isUsingStaffModules() ? 22 : 0)), var40);
         this.cb
            .playRegular18px
            .drawString(
               HiddenUi.title2(this, "CLIENT"),
               (float)(var36 / 2 + HiddenUi.title2X(this, 53)),
               (float)(var38 / 2 - 45 - (this.cb.isUsingStaffModules() ? 22 : 0)),
               var40
            );
      }

      GL11.glPopMatrix();

      for (ModulesGuiButtonElement var44 : this.buttons) {
         var44.handleDrawElement(mouseX, mouseY, f);
      }

      if (draggingModule == null) {
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         RenderUtil.method_499(var36 / 2 - 185, var38 / 2 + 15, var36 / 2 + 185, var38 - 20, (float)var4.getScaleFactor() * var5, var38);

         for (AbstractScrollableElement var45 : this.list) {
            if (var45 == this.abstractScrollableElement4 || var45 == this.currentScrollableElement) {
               var45.handleDrawElement(mouseX, mouseY, f);
            }
         }

         GL11.glDisable(3089);
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
      if (this.arrowKeyMoves != -1) {
         if (Mouse.isButtonDown(0)) {
            if (this.arrowKeyMoves != mouseX && this.someMouseX != mouseY) {
               Gui.drawRect((float)mouseX, (float)this.someMouseX, (float)mouseX + 0.5F, (float)mouseY, -1358888961);
               Gui.drawRect((float)this.arrowKeyMoves - 0.5F, (float)mouseY, (float)mouseX + 0.5F, (float)mouseY + 0.5F, -1358888961);
               Gui.drawRect((float)this.arrowKeyMoves - 0.5F, (float)this.someMouseX, (float)this.arrowKeyMoves, (float)mouseY, -1358888961);
               Gui.drawRect((float)this.arrowKeyMoves - 0.5F, (float)this.someMouseX - 0.5F, (float)mouseX + 0.5F, (float)this.someMouseX, -1358888961);
               Gui.drawRect((float)this.arrowKeyMoves, (float)this.someMouseX, (float)mouseX, (float)mouseY, 520159231);
            }
         } else {
            this.positions.clear();

            for (AbstractModule var46 : this.modules) {
               if (var46.getGuiAnchor() != null
                  && var46.isIsEditable()
                  && (!var46.getName().contains("Zans") || !this.cb.getModuleManager().minmap.getVoxelMap().getMapOptions().field_633)) {
                  float[] var47 = var46.getScaledPoints(var4, true);
                  float var48 = var5 / (Float)var46.scale.getValue();
                  Rectangle var49 = new Rectangle(
                     (int)(var47[0] * (Float)var46.scale.getValue() - 2.0F),
                     (int)(var47[1] * (Float)var46.scale.getValue() - 2.0F),
                     (int)(var46.width * (Float)var46.scale.getValue() + 4.0F),
                     (int)(var46.field_4 * (Float)var46.scale.getValue() + 4.0F)
                  );
                  int var50 = Math.min(this.arrowKeyMoves, mouseX);
                  int var51 = Math.min(this.someMouseX, mouseY);
                  int var52 = Math.max(this.arrowKeyMoves, mouseX) - var50;
                  int var53 = Math.max(this.someMouseX, mouseY) - var51;
                  Rectangle var54 = new Rectangle(var50, var51, var52, var53);
                  if (var49.intersects(var54)) {
                     float var27 = (float)mouseX - var46.method_205();
                     float var28 = (float)mouseY - var46.method_204();
                     this.positions.add(new CBModulePosition(var46, var27, var28));
                  }
               }
            }

            this.arrowKeyMoves = -1;
            this.someMouseX = -1;
         }
      }

      if (this.showGuidesButton.isMouseInside(mouseX, mouseY)
         && (this.abstractScrollableElement4 == null || !this.abstractScrollableElement4.isMouseInside(mouseX, mouseY))) {
         this.drawHelpMenu(var5);
      }
   }

   private void drawHelpMenu(float f) {
      GL11.glPushMatrix();
      GL11.glTranslatef(4.0F, (float)this.height - 185.0F * f, 0.0F);
      GL11.glScalef(f, f, f);
      Gui.drawRect(0.0F, 0.0F, 240.0F, 140.0F, -1895825408);
      this.cb.ubuntuMedium16px.drawString("Shortcuts & Movement", 4.0F, 2.0F, -1);
      Gui.drawRect(4.0F, 12.0F, 234.0F, 12.5F, 1342177279);
      byte var2 = 16;
      this.renderRoundButton("Mouse1", 6, var2);
      this.cb
         .playRegular16px
         .drawString("| " + EnumChatFormatting.AQUA + "HOLD" + EnumChatFormatting.RESET + " Add mods to selected region", 80.0F, (float)var2, -1);
      int var3 = var2 + 12;
      this.renderRoundButton("Mouse1", 6, var3);
      this.cb.playRegular16px.drawString("| " + EnumChatFormatting.AQUA + "HOLD" + EnumChatFormatting.RESET + " Select & drag mods", 80.0F, (float)var3, -1);
      var3 += 12;
      this.renderRoundButton("Mouse2", 6, var3);
      this.cb
         .playRegular16px
         .drawString("| " + EnumChatFormatting.AQUA + "CLICK" + EnumChatFormatting.RESET + " Reset mod to closest position", 80.0F, (float)var3, -1);
      var3 += 12;
      this.renderRoundButton("Mouse2", 6, var3);
      this.cb
         .playRegular16px
         .drawString("| " + EnumChatFormatting.AQUA + "HOLD" + EnumChatFormatting.RESET + " Don't lock mods while dragging", 80.0F, (float)var3, -1);
      var3 += 12;
      this.renderRoundButton("CTRL", 6, var3);
      this.cb.playRegular16px.drawString("+", 30.0F, (float)var3, -1);
      this.renderRoundButton("Mouse1", 36, var3);
      this.cb.playRegular16px.drawString("| Toggle (multiple) mod selection", 80.0F, (float)var3, -1);
      var3 += 12;
      this.renderRoundButton("CTRL", 6, var3);
      this.cb.playRegular16px.drawString("+", 30.0F, (float)var3, -1);
      this.renderRoundButton("Z", 36, var3);
      this.cb.playRegular16px.drawString("| Undo mod movements", 80.0F, (float)var3, -1);
      var3 += 12;
      this.renderRoundButton("CTRL", 6, var3);
      this.cb.playRegular16px.drawString("+", 30.0F, (float)var3, -1);
      this.renderRoundButton("Y", 36, var3);
      this.cb.playRegular16px.drawString("| Redo mod movements", 80.0F, (float)var3, -1);
      var2 = 112;
      this.renderRoundButton("Up", 31, var2);
      var3 = var2 + 12;
      this.renderRoundButton("Left", 6, var3);
      this.renderRoundButton("Down", 26, var3);
      this.renderRoundButton("Right", 51, var3);
      this.cb.playRegular16px.drawString("| Move selected mod with precision", 80.0F, (float)var3, -1);
      GL11.glPopMatrix();
   }

   private void renderRoundButton(String string, int n, int n2) {
      CBFontRenderer var4 = this.cb.playRegular16px;
      float var5 = (float)var4.getStringWidth(string);
      RenderUtil.method_494((double)n, (double)n2, (double)((float)n + var5 + 4.0F), (double)(n2 + 10), 2.0, -1073741825);
      var4.drawString(string, (float)(n + 2), (float)n2, -16777216);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int n3) {
      ScaledResolution var4 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      if (this.abstractScrollableElement4 != null && this.abstractScrollableElement4.isMouseInside(mouseX, mouseY)) {
         this.abstractScrollableElement4.handleMouseClick(mouseX, mouseY, n3);
      } else {
         if (draggingModule == null || !this.field_43) {
            AbstractModule var6 = this.method_458(var4, mouseX, mouseY);
            if (var6 != null) {
               float[] var18 = var6.getScaledPoints(var4, true);
               boolean var19 = var6.isIsEditable()
                  && !var6.getSettingsList().isEmpty()
                  && (float)mouseX >= var18[0] * (Float)var6.scale.getValue()
                  && (float)mouseX <= (var18[0] + 10.0F) * (Float)var6.scale.getValue()
                  && (float)mouseY >= (var18[1] + var6.field_4 - 10.0F) * (Float)var6.scale.getValue()
                  && (float)mouseY <= (var18[1] + var6.field_4 + 2.0F) * (Float)var6.scale.getValue();
               boolean var15 = var6.isIsEditable()
                  && (float)mouseX > (var18[0] + var6.width - 10.0F) * (Float)var6.scale.getValue()
                  && (float)mouseX < (var18[0] + var6.width + 2.0F) * (Float)var6.scale.getValue()
                  && (float)mouseY > (var18[1] + var6.field_4 - 10.0F) * (Float)var6.scale.getValue()
                  && (float)mouseY < (var18[1] + var6.field_4 + 2.0F) * (Float)var6.scale.getValue();
               if (var19) {
                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  ((ModuleListElement)this.abstractScrollableElement3).field_678 = false;
                  ((ModuleListElement)this.abstractScrollableElement3).module = var6;
                  this.currentScrollableElement = this.abstractScrollableElement3;
               } else if (var15) {
                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  var6.setState(false);
               }

               return;
            }
         }

         for (AbstractModule var7 : this.modules) {
            if (var7.getGuiAnchor() != null && var7.isIsEditable() && var7 != this.cb.getModuleManager().minmap) {
               float[] var12 = var7.getScaledPoints(var4, true);
               boolean var5 = (float)mouseX > var12[0] * (Float)var7.scale.getValue()
                  && (float)mouseX < (var12[0] + var7.width) * (Float)var7.scale.getValue()
                  && (float)mouseY > var12[1] * (Float)var7.scale.getValue()
                  && (float)mouseY < (var12[1] + var7.field_4) * (Float)var7.scale.getValue();
               boolean var8 = this.dataHolder != null && this.dataHolder.module == var7 && this.dataHolder.resizeCorner == ResizeCorner.TOP_RIGHT
                  || !var5
                     && (float)mouseX >= (var12[0] + var7.width - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseX <= (var12[0] + var7.width + 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY >= (var12[1] - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY <= (var12[1] + 5.0F) * (Float)var7.scale.getValue();
               boolean var9 = this.dataHolder != null && this.dataHolder.module == var7 && this.dataHolder.resizeCorner == ResizeCorner.BOTTOM_LEFT
                  || !var5
                     && (float)mouseX >= (var12[0] - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseX <= (var12[0] + 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY >= (var12[1] + var7.field_4 - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY <= (var12[1] + var7.field_4 + 5.0F) * (Float)var7.scale.getValue();
               boolean var10 = this.dataHolder != null && this.dataHolder.module == var7 && this.dataHolder.resizeCorner == ResizeCorner.TOP_LEFT
                  || !var5
                     && (float)mouseX >= (var12[0] - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseX <= (var12[0] + 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY >= (var12[1] - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY <= (var12[1] + 5.0F) * (Float)var7.scale.getValue();
               boolean var11 = this.dataHolder != null && this.dataHolder.module == var7 && this.dataHolder.resizeCorner == ResizeCorner.BOTTOM_RIGHT
                  || !var5
                     && (float)mouseX >= (var12[0] + var7.width - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseX <= (var12[0] + var7.width + 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY >= (var12[1] + var7.field_4 - 5.0F) * (Float)var7.scale.getValue()
                     && (float)mouseY <= (var12[1] + var7.field_4 + 5.0F) * (Float)var7.scale.getValue();
               if (this.arrowKeyMoves == -1 && (var8 || var9 || var10 || var11)) {
                  CBGuiAnchor var13;
                  ResizeCorner var20;
                  if (var8) {
                     var20 = ResizeCorner.TOP_RIGHT;
                     var13 = CBGuiAnchor.LEFT_BOTTOM;
                  } else if (var9) {
                     var20 = ResizeCorner.BOTTOM_LEFT;
                     var13 = CBGuiAnchor.RIGHT_TOP;
                  } else if (var10) {
                     var20 = ResizeCorner.TOP_LEFT;
                     var13 = CBGuiAnchor.RIGHT_BOTTOM;
                  } else {
                     var20 = ResizeCorner.BOTTOM_RIGHT;
                     var13 = CBGuiAnchor.LEFT_TOP;
                  }

                  if (!this.method_452(var4, mouseX, mouseY)) {
                     if (n3 == 0) {
                        this.redo.add(new ModuleActionData(this, this.positions));
                        this.dataHolder = new ModuleDataHolder(this, var7, var20, mouseX, mouseY);
                        this.method_455(var7, var13, mouseX, mouseY, var4);
                     } else if (n3 == 1) {
                        CBGuiAnchor var14 = var7.getGuiAnchor();
                        this.method_455(var7, var13, mouseX, mouseY, var4);
                        var7.scale.setValue(1.0F);
                        this.method_455(var7, var14, mouseX, mouseY, var4);
                     }

                     return;
                  }
               }
            }
         }

         if (draggingModule == null) {
            if (this.helpButton.isMouseInside(mouseX, mouseY)) {
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               this.field_46 = !this.field_46;
            } else if (this.notMaster && this.bugReportButton.isMouseInside(mouseX, mouseY)) {
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               boolean var21 = this.ifBugReportIsClicked = !this.ifBugReportIsClicked;
               if (this.ifBugReportIsClicked) {
                  this.bugReportBox.method_24(true);
               }
            }

            this.method_449(mouseX, mouseY, n3);
            this.method_459(var4, mouseX, mouseY, n3);
         }

         for (ModulesGuiButtonElement var22 : this.buttons) {
            if (var22.isMouseInside(mouseX, mouseY)) {
               return;
            }
         }

         boolean var23 = this.method_452(var4, mouseX, mouseY);
         if (var23) {
            return;
         }

         if (!this.positions.isEmpty()) {
            this.positions.clear();
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         }

         this.arrowKeyMoves = mouseX;
         this.someMouseX = mouseY;
      }

      if (!this.positions.isEmpty()) {
         this.someMouseY = 0;
      }
   }

   @Override
   public void a_() {
      super.a_();
      int var1 = Mouse.getEventDWheel();
      if (this.abstractScrollableElement4 != null) {
         this.abstractScrollableElement4.onScroll(var1);
      }
   }

   private void method_455(AbstractModule var1, CBGuiAnchor var2, int var3, int var4, ScaledResolution var5) {
      if (var2 != var1.getGuiAnchor()) {
         float[] var6 = var1.getScaledPoints(var5, true);
         var1.setAnchor(var2);
         float[] var7 = var1.getScaledPoints(var5, false);
         var1.setTranslations(
            var6[0] * (Float)var1.scale.getValue() - var7[0] * (Float)var1.scale.getValue(),
            var6[1] * (Float)var1.scale.getValue() - var7[1] * (Float)var1.scale.getValue()
         );
      }
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int button) {
      ScaledResolution var4 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      if (this.dataHolder != null && button == 0) {
         this.method_455(this.dataHolder.module, this.dataHolder.anchor, mouseX, mouseY, var4);
         this.dataHolder = null;
      }

      if (draggingModule != null && button == 0) {
         if (this.field_43) {
            for (CBModulePosition var6 : this.positions) {
               CBGuiAnchor var7 = CBAnchorHelper.getAnchor((float)mouseX, (float)mouseY, var4);
               if (var7 != CBGuiAnchor.MIDDLE_MIDDLE && var7 != var6.module.getGuiAnchor() && this.field_43) {
                  this.method_455(var6.module, var7, mouseX, mouseY, var4);
                  var6.x = (float)mouseX - var6.module.method_205();
                  var6.y = (float)mouseY - var6.module.method_204();
               }
            }

            if (this.getModulePosition(draggingModule) == null) {
               float[] var9 = draggingModule.getScaledPoints(var4, true);
               float var10 = (float)mouseX - draggingModule.method_205();
               float var8 = (float)mouseY - draggingModule.method_204();
               this.positions.add(new CBModulePosition(draggingModule, var10, var8));
            }

            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            draggingModule = null;
         } else {
            draggingModule = null;
         }
      }
   }

   @Override
   public void keyTyped(char c, int n) {
      if (n == 1) {
         this.cb.configManager.write();
      }

      super.keyTyped(c, n);
      if (this.ifBugReportIsClicked && this.notMaster) {
         if (n == 28) {
            ClientDiagnosticReport.method_325(this.bugReportBox.method_21());
         }

         this.bugReportBox.method_26(c, n);
      }

      if (n == 44 && isCtrlKeyDown()) {
         if (!this.redo.isEmpty()) {
            int var19 = this.redo.size() - 1;
            ModuleActionData var20 = this.redo.get(this.redo.size() - 1);

            for (int var21 = 0; var21 < var20.modules.size(); var21++) {
               AbstractModule var14 = var20.modules.get(var21);
               float var15 = var20.xTranslations.get(var21);
               float var16 = var20.yTranslations.get(var21);
               CBGuiAnchor var17 = var20.anchors.get(var21);
               Float var18 = var20.scales.get(var21);
               var14.setAnchor(var17);
               var14.setTranslations(var15, var16);
               var14.scale.setValue(var18);
            }

            if (this.undoList.size() > 50) {
               this.undoList.remove(0);
            }

            this.undoList.add(var20);
            this.redo.remove(var19);
         }
      } else if (n == 21 && isCtrlKeyDown()) {
         if (!this.undoList.isEmpty()) {
            int var8 = this.undoList.size() - 1;
            ModuleActionData var9 = this.undoList.get(this.undoList.size() - 1);

            for (int var10 = 0; var10 < var9.modules.size(); var10++) {
               AbstractModule var3 = var9.modules.get(var10);
               float var4 = var9.xTranslations.get(var10);
               float var5 = var9.yTranslations.get(var10);
               CBGuiAnchor var6 = var9.anchors.get(var10);
               Float var7 = var9.scales.get(var10);
               var3.setAnchor(var6);
               var3.setTranslations(var4, var5);
               var3.scale.setValue(var7);
            }

            if (this.undoList.size() > 50) {
               this.undoList.remove(0);
            }

            this.redo.add(var9);
            this.undoList.remove(var8);
         }
      } else {
         this.someMouseY = 0;

         for (CBModulePosition var12 : this.positions) {
            AbstractModule var13 = var12.module;
            if (var13 != null) {
               switch (n) {
                  case 200:
                     var13.setTranslations(var13.method_205(), var13.method_204() - 1.0F);
                  case 201:
                  case 202:
                  case 204:
                  case 206:
                  case 207:
                  default:
                     break;
                  case 203:
                     var13.setTranslations(var13.method_205() - 1.0F, var13.method_204());
                     break;
                  case 205:
                     var13.setTranslations(var13.method_205() + 1.0F, var13.method_204());
                     break;
                  case 208:
                     var13.setTranslations(var13.method_205(), var13.method_204() + 1.0F);
               }
            }
         }
      }
   }

   private void method_448(float var1) {
      for (CBModulePosition var3 : this.positions) {
         var3.module.setTranslations(var3.module.method_205() + var1, var3.module.method_204());
      }
   }

   private void method_447(float var1) {
      for (CBModulePosition var3 : this.positions) {
         var3.module.setTranslations(var3.module.method_205(), var3.module.method_204() + var1);
      }
   }

   private void method_459(ScaledResolution scaledResolution, int n, int n2, int n3) {
      for (AbstractModule var6 : this.modules) {
         if (var6.getGuiAnchor() != null
            && var6.isIsEditable()
            && (!var6.getName().contains("Zans") || !this.cb.getModuleManager().minmap.getVoxelMap().getMapOptions().field_633)) {
            float var7 = var6.width;
            float var8 = var6.field_4;
            float var9 = this.masterHeightWidth;
            float var10 = this.masterHeightWidth;
            if (var7 < var9) {
               var6.width = var9;
            }

            if (var8 < var10) {
               var6.field_4 = var10;
            }

            float[] var11 = var6.getScaledPoints(scaledResolution, true);
            boolean var12 = (float)n > var11[0] * (Float)var6.scale.getValue()
               && (float)n < (var11[0] + var6.width) * (Float)var6.scale.getValue()
               && (float)n2 > var11[1] * (Float)var6.scale.getValue()
               && (float)n2 < (var11[1] + var6.field_4) * (Float)var6.scale.getValue();
            if (var12) {
               boolean var13 = !var6.getSettingsList().isEmpty()
                  && (float)n >= var11[0] * (Float)var6.scale.getValue()
                  && (float)n <= (var11[0] + 10.0F) * (Float)var6.scale.getValue()
                  && (float)n2 >= (var11[1] + var6.field_4 - 10.0F) * (Float)var6.scale.getValue()
                  && (float)n2 <= (var11[1] + var6.field_4 + 2.0F) * (Float)var6.scale.getValue();
               boolean var14 = (float)n > (var11[0] + var6.width - 10.0F) * (Float)var6.scale.getValue()
                  && (float)n < (var11[0] + var6.width + 2.0F) * (Float)var6.scale.getValue()
                  && (float)n2 > (var11[1] + var6.field_4 - 10.0F) * (Float)var6.scale.getValue()
                  && (float)n2 < (var11[1] + var6.field_4 + 2.0F) * (Float)var6.scale.getValue();
               if (n3 == 0 && !var13 && !var14 && var6 != this.cb.getModuleManager().minmap) {
                  boolean var15 = true;
                  if (this.getModulePosition(var6) != null) {
                     this.removePositionForModule(var6);
                     var15 = false;
                  }

                  float var16 = (float)n - var6.method_205() * (Float)var6.scale.getValue();
                  float var17 = (float)n2 - var6.method_204() * (Float)var6.scale.getValue();
                  this.field_44 = (float)n;
                  this.field_45 = (float)n2;
                  this.field_43 = false;
                  draggingModule = var6;
                  if (this.getModulePosition(var6) == null) {
                     if (!isCtrlKeyDown() && var15) {
                        this.positions.clear();
                     }

                     if (var15 || !isCtrlKeyDown()) {
                        this.positions.add(new CBModulePosition(var6, var16, var17));
                     }
                  }

                  this.method_450(scaledResolution, n, n2);
               }

               if (n3 != 0 || this.abstractScrollableElement4 != null && this.abstractScrollableElement4.isMouseInside(n, n2)) {
                  if (n3 == 1) {
                     Minecraft.getMinecraft()
                        .getSoundHandler()
                        .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                     float[] var18 = CBAnchorHelper.getPositions(var6.getGuiAnchor());
                     var6.setTranslations(var18[0], var18[1]);
                  }
               } else if (var13) {
                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  ((ModuleListElement)this.abstractScrollableElement3).field_678 = false;
                  ((ModuleListElement)this.abstractScrollableElement3).module = var6;
                  this.currentScrollableElement = this.abstractScrollableElement3;
               } else if (var14) {
                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  var6.setState(false);
               }

               if (var6 != this.cb.getModuleManager().minmap) {
                  break;
               }
            }
         }
      }
   }

   private void method_449(int n, int n2, int n3) {
      for (ModulesGuiButtonElement var5 : this.buttons) {
         if (n3 == 0 && var5.isMouseInside(n, n2) && !allMenusClosed) {
            if (var5.abstractScrollableElement != null
               && this.abstractScrollableElement4 != var5.abstractScrollableElement
               && this.currentScrollableElement == null) {
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               this.currentScrollableElement = var5.abstractScrollableElement;
            } else if (var5.abstractScrollableElement != null && this.currentScrollableElement == null) {
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               allMenusClosed = true;
            }
         }
      }
   }

   private AbstractModule method_458(ScaledResolution scaledResolution, int n, int n2) {
      for (AbstractModule var5 : this.modules) {
         if (var5.getGuiAnchor() != null) {
            float[] var8 = var5.getScaledPoints(scaledResolution, true);
            boolean var6 = !var5.getSettingsList().isEmpty()
               && (float)n >= var8[0] * (Float)var5.scale.getValue()
               && (float)n <= (var8[0] + 10.0F) * (Float)var5.scale.getValue()
               && (float)n2 >= (var8[1] + var5.field_4 - 10.0F) * (Float)var5.scale.getValue()
               && (float)n2 <= (var8[1] + var5.field_4 + 2.0F) * (Float)var5.scale.getValue();
            boolean var7 = (float)n > (var8[0] + var5.width - 10.0F) * (Float)var5.scale.getValue()
               && (float)n < (var8[0] + var5.width + 2.0F) * (Float)var5.scale.getValue()
               && (float)n2 > (var8[1] + var5.field_4 - 10.0F) * (Float)var5.scale.getValue()
               && (float)n2 < (var8[1] + var5.field_4 + 2.0F) * (Float)var5.scale.getValue();
            if (var7 || var6) {
               return var5;
            }
         }
      }

      return null;
   }

   private boolean method_452(ScaledResolution scaledResolution, int mouseX, int mouseY) {
      boolean var4 = false;

      for (AbstractModule var6 : this.modules) {
         if (var6.getGuiAnchor() != null) {
            float[] var7 = var6.getScaledPoints(scaledResolution, true);
            boolean var8 = (float)mouseX > var7[0] * (Float)var6.scale.getValue()
               && (float)mouseX < (var7[0] + var6.width) * (Float)var6.scale.getValue()
               && (float)mouseY > var7[1] * (Float)var6.scale.getValue()
               && (float)mouseY < (var7[1] + var6.field_4) * (Float)var6.scale.getValue();
            var4 = var4 || var8;
         }
      }

      return var4;
   }

   private boolean method_453(float f, AbstractModule cBModule, ScaledResolution scaledResolution, int n, int n2, boolean bl) {
      if (cBModule.getGuiAnchor() != null
         && cBModule.isIsEditable()
         && cBModule != this.cb.getModuleManager().minmap
         && (cBModule.enabled || cBModule.isRenderHud())) {
         boolean var7 = false;
         float var8 = this.masterHeightWidth;
         if (cBModule.width < var8) {
            cBModule.width = var8;
         }

         if (cBModule.field_4 < var8) {
            cBModule.field_4 = var8;
         }

         GL11.glPushMatrix();
         float[] var9 = cBModule.getScaledPoints(scaledResolution, true);
         cBModule.scaleAndTranslate(scaledResolution);
         boolean var10 = this.arrowKeyMoves != -1;
         if (var10) {
            Rectangle var11 = new Rectangle(
               (int)(var9[0] * (Float)cBModule.scale.getValue() - 2.0F),
               (int)(var9[1] * (Float)cBModule.scale.getValue() - 2.0F),
               (int)(cBModule.width * (Float)cBModule.scale.getValue() + 4.0F),
               (int)(cBModule.field_4 * (Float)cBModule.scale.getValue() + 4.0F)
            );
            int var12 = Math.min(this.arrowKeyMoves, n);
            int var13 = Math.min(this.someMouseX, n2);
            int var14 = Math.max(this.arrowKeyMoves, n) - var12;
            int var15 = Math.max(this.someMouseX, n2) - var13;
            Rectangle var16 = new Rectangle(var12, var13, var14, var15);
            var10 = var11.intersects(var16);
         }

         float[] var19 = cBModule.getScaledPoints(scaledResolution, true);
         boolean var20 = (float)n > var19[0] * (Float)cBModule.scale.getValue()
            && (float)n < (var19[0] + cBModule.width) * (Float)cBModule.scale.getValue()
            && (float)n2 > var19[1] * (Float)cBModule.scale.getValue()
            && (float)n2 < (var19[1] + cBModule.field_4) * (Float)cBModule.scale.getValue();
         if (!this.field_46) {
            if (this.getModulePosition(cBModule) == null && !var10) {
               Gui.drawRectWithOutline(0.0F, 0.0F, cBModule.width, cBModule.field_4, 0.5F, 1879048191, 452984831);
            } else {
               Gui.drawRectWithOutline(0.0F, 0.0F, cBModule.width, cBModule.field_4, 0.5F, -1627324417, 452984831);
            }
         }

         if (!this.field_46 && var20) {
            boolean var24 = !cBModule.getSettingsList().isEmpty()
               && (float)n >= (var19[0] + 2.0F) * (Float)cBModule.scale.getValue()
               && (float)n <= (var19[0] + 10.0F) * (Float)cBModule.scale.getValue()
               && (float)n2 >= (var19[1] + cBModule.field_4 - 8.0F) * (Float)cBModule.scale.getValue()
               && (float)n2 <= (var19[1] + cBModule.field_4 - 2.0F) * (Float)cBModule.scale.getValue();
            boolean var21 = (float)n > (var19[0] + cBModule.width - 10.0F) * (Float)cBModule.scale.getValue()
               && (float)n < (var19[0] + cBModule.width - 2.0F) * (Float)cBModule.scale.getValue()
               && (float)n2 > (var19[1] + cBModule.field_4 - 8.0F) * (Float)cBModule.scale.getValue()
               && (float)n2 < (var19[1] + cBModule.field_4 - 2.0F) * (Float)cBModule.scale.getValue();
            if (!cBModule.getSettingsList().isEmpty()) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, var24 ? 1.0F : 0.6F);
               RenderUtil.drawIcon(this.cogIcon, 3.0F, 2.0F, cBModule.field_4 - 7.5F);
            }

            GL11.glColor4f(0.8F, 0.2F, 0.2F, var21 ? 1.0F : 0.6F);
            RenderUtil.drawIcon(this.deleteIcon, 3.0F, cBModule.width - 8.0F, cBModule.field_4 - 7.5F);
         }

         GL11.glPushMatrix();
         float var25 = f / (Float)cBModule.scale.getValue();
         GL11.glScalef(var25, var25, var25);
         if (bl) {
            boolean var22 = this.dataHolder != null && this.dataHolder.module == cBModule && this.dataHolder.resizeCorner == ResizeCorner.TOP_RIGHT
               || !var20
                  && (float)n >= (var19[0] + cBModule.width - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n <= (var19[0] + cBModule.width + 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 >= (var19[1] - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 <= (var19[1] + 5.0F) * (Float)cBModule.scale.getValue();
            boolean var26 = this.dataHolder != null && this.dataHolder.module == cBModule && this.dataHolder.resizeCorner == ResizeCorner.BOTTOM_LEFT
               || !var20
                  && (float)n >= (var19[0] - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n <= (var19[0] + 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 >= (var19[1] + cBModule.field_4 - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 <= (var19[1] + cBModule.field_4 + 5.0F) * (Float)cBModule.scale.getValue();
            boolean var28 = this.dataHolder != null && this.dataHolder.module == cBModule && this.dataHolder.resizeCorner == ResizeCorner.TOP_LEFT
               || !var20
                  && (float)n >= (var19[0] - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n <= (var19[0] + 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 >= (var19[1] - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 <= (var19[1] + 5.0F) * (Float)cBModule.scale.getValue();
            boolean var17 = this.dataHolder != null && this.dataHolder.module == cBModule && this.dataHolder.resizeCorner == ResizeCorner.BOTTOM_RIGHT
               || !var20
                  && (float)n >= (var19[0] + cBModule.width - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n <= (var19[0] + cBModule.width + 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 >= (var19[1] + cBModule.field_4 - 5.0F) * (Float)cBModule.scale.getValue()
                  && (float)n2 <= (var19[1] + cBModule.field_4 + 5.0F) * (Float)cBModule.scale.getValue();
            GL11.glPushMatrix();
            float var18 = 4.0F;
            if (this.arrowKeyMoves == -1 && var28) {
               GL11.glTranslatef(0.0F, 0.0F, 0.0F);
               Gui.drawRect(-var18 / 2.0F, -var18 / 2.0F, var18 / 2.0F, var18 / 2.0F, -16711936);
            }

            if (this.arrowKeyMoves == -1 && var22) {
               GL11.glTranslatef(cBModule.width / var25, 0.0F, 0.0F);
               Gui.drawRect(-var18 / 2.0F, -var18 / 2.0F, var18 / 2.0F, var18 / 2.0F, -16711936);
            }

            if (this.arrowKeyMoves == -1 && var17) {
               GL11.glTranslatef(cBModule.width / var25, cBModule.field_4 / var25, 0.0F);
               Gui.drawRect(-var18 / 2.0F, -var18 / 2.0F, var18 / 2.0F, var18 / 2.0F, -16711936);
            }

            if (this.arrowKeyMoves == -1 && var26) {
               GL11.glTranslatef(0.0F, cBModule.field_4 / var25, 0.0F);
               Gui.drawRect(-var18 / 2.0F, -var18 / 2.0F, var18 / 2.0F, var18 / 2.0F, -16711936);
            }

            GL11.glPopMatrix();
            var7 = this.arrowKeyMoves == -1 && (var28 || var22 || var26 || var17);
         }

         boolean var23 = var9[1] - (float)this.cb.ubuntuMedium16px.getHeight() - 6.0F < 0.0F;
         float var27 = var23 ? cBModule.field_4 * (Float)cBModule.scale.getValue() / f : (float)(-this.cb.ubuntuMedium16px.getHeight() - 4);
         if ((Boolean)this.cb.getGlobalSettings().showModName.getValue()) {
            switch (CBModulesGui$1.$SwitchMap$com$cheatbreaker$client$ui$module$CBPositionEnum[cBModule.getPosition().ordinal()]) {
               case 1:
                  float var31 = 0.0F;
                  this.cb.ubuntuMedium16px.drawStringWithShadow(cBModule.getName(), (double)var31, (double)var27, -1);
                  break;
               case 2:
                  float var30 = cBModule.width * (Float)cBModule.scale.getValue() / f / 2.0F;
                  this.cb.ubuntuMedium16px.drawCenteredStringWithShadow(cBModule.getName(), var30, var27, -1);
                  break;
               case 3:
                  float var29 = cBModule.width * (Float)cBModule.scale.getValue() / f - (float)this.cb.ubuntuMedium16px.getStringWidth(cBModule.getName());
                  this.cb.ubuntuMedium16px.drawStringWithShadow(cBModule.getName(), (double)var29, (double)var27, -1);
            }
         }

         GL11.glPopMatrix();
         GL11.glPopMatrix();
         return !var7;
      } else {
         return true;
      }
   }

   private void method_457(ScaledResolution scaledResolution) {
      if (!Mouse.isButtonDown(1) && draggingModule != null) {
         List var2 = this.positions;

         for (CBModulePosition var4 : this.positions) {
            if (var4.module == draggingModule && (Boolean)this.cb.getGlobalSettings().snapModules.getValue()) {
               Object var5 = null;

               for (AbstractModule var7 : this.modules) {
                  if (this.getModulePosition(var7) == null
                     && var7.getGuiAnchor() != null
                     && var7.isIsEditable()
                     && var7 != this.cb.getModuleManager().minmap
                     && (var7.enabled || var7.isRenderHud())
                     && (var5 == null || var5 == var7)) {
                     float var8 = this.masterHeightWidth;
                     float var9 = this.masterHeightWidth;
                     if (var7.width < var8) {
                        var7.width = var8;
                     }

                     if (var7.field_4 < var9) {
                        var7.field_4 = var9;
                     }

                     if (var4.module.width < var8) {
                        var4.module.width = var8;
                     }

                     if (var4.module.field_4 < var9) {
                        var4.module.field_4 = var9;
                     }

                     float[] var10 = var7.getScaledPoints(scaledResolution, true);
                     float[] var11 = var4.module.getScaledPoints(scaledResolution, true);
                     boolean var12 = false;
                     float var13 = var10[0] * (Float)var7.scale.getValue() - var11[0] * (Float)var4.module.scale.getValue();
                     float var14 = (var10[0] + var7.width) * (Float)var7.scale.getValue()
                        - (var11[0] + var4.module.width) * (Float)var4.module.scale.getValue();
                     float var15 = (var10[0] + var7.width) * (Float)var7.scale.getValue() - var11[0] * (Float)var4.module.scale.getValue();
                     float var16 = var10[0] * (Float)var7.scale.getValue() - (var11[0] + var4.module.width) * (Float)var4.module.scale.getValue();
                     float var17 = var10[1] * (Float)var7.scale.getValue() - var11[1] * (Float)var4.module.scale.getValue();
                     float var18 = (var10[1] + var7.field_4) * (Float)var7.scale.getValue()
                        - (var11[1] + var4.module.field_4) * (Float)var4.module.scale.getValue();
                     float var19 = (var10[1] + var7.field_4) * (Float)var7.scale.getValue() - var11[1] * (Float)var4.module.scale.getValue();
                     float var20 = var10[1] * (Float)var7.scale.getValue() - (var11[1] + var4.module.field_4) * (Float)var4.module.scale.getValue();
                     byte var21 = 2;
                     if (var13 >= (float)(-var21) && var13 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           (double)(var10[0] * (Float)var7.scale.getValue() - 0.5F),
                           0.0,
                           (double)(var10[0] * (Float)var7.scale.getValue()),
                           (double)this.height,
                           0.0,
                           -3596854
                        );
                     }

                     if (var14 >= (float)(-var21) && var14 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           (double)((var10[0] + var7.width) * (Float)var7.scale.getValue()),
                           0.0,
                           (double)((var10[0] + var7.width) * (Float)var7.scale.getValue() + 0.5F),
                           (double)this.height,
                           0.0,
                           -3596854
                        );
                     }

                     if (var16 >= (float)(-var21) && var16 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           (double)(var10[0] * (Float)var7.scale.getValue()),
                           0.0,
                           (double)(var10[0] * (Float)var7.scale.getValue() + 0.5F),
                           (double)this.height,
                           0.0,
                           -3596854
                        );
                     }

                     if (var15 >= (float)(-var21) && var15 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           (double)((var10[0] + var7.width) * (Float)var7.scale.getValue()),
                           0.0,
                           (double)((var10[0] + var7.width) * (Float)var7.scale.getValue() + 0.5F),
                           (double)this.height,
                           0.0,
                           -3596854
                        );
                     }

                     if (var17 >= (float)(-var21) && var17 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           0.0,
                           (double)(var10[1] * (Float)var7.scale.getValue()),
                           (double)this.width,
                           (double)(var10[1] * (Float)var7.scale.getValue() + 0.5F),
                           0.0,
                           -3596854
                        );
                     }

                     if (var18 >= (float)(-var21) && var18 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           0.0,
                           (double)((var10[1] + var7.field_4) * (Float)var7.scale.getValue()),
                           (double)this.width,
                           (double)((var10[1] + var7.field_4) * (Float)var7.scale.getValue() + 0.5F),
                           0.0,
                           -3596854
                        );
                     }

                     if (var20 >= (float)(-var21) && var20 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           0.0,
                           (double)(var10[1] * (Float)var7.scale.getValue()),
                           (double)this.width,
                           (double)(var10[1] * (Float)var7.scale.getValue() + 0.5F),
                           0.0,
                           -3596854
                        );
                     }

                     if (var19 >= (float)(-var21) && var19 <= (float)var21) {
                        var12 = true;
                        RenderUtil.method_494(
                           0.0,
                           (double)((var10[1] + var7.field_4) * (Float)var7.scale.getValue() - 0.5F),
                           (double)this.width,
                           (double)((var10[1] + var7.field_4) * (Float)var7.scale.getValue()),
                           0.0,
                           -3596854
                        );
                     }

                     if (var12) {
                        GL11.glPushMatrix();
                        var7.scaleAndTranslate(scaledResolution);
                        Gui.drawRectWithOutline(0.0F, 0.0F, var7.width, var7.field_4, 0.5F, 0, 449387978);
                        GL11.glPopMatrix();
                     }
                  }
               }
            }
         }
      }
   }

   private float method_454(AbstractModule cBModule, float f, float[] arrf, int n) {
      float var5 = f;
      float var6 = 2.0F;
      if (f + arrf[0] * (Float)cBModule.scale.getValue() < var6) {
         var5 = -arrf[0] * (Float)cBModule.scale.getValue() + var6;
      } else if (f + arrf[0] * (Float)cBModule.scale.getValue() + (float)n > (float)this.width - var6) {
         var5 = (float)this.width - arrf[0] * (Float)cBModule.scale.getValue() - (float)n - var6;
      }

      return var5;
   }

   private float method_451(AbstractModule cBModule, float f, float[] arrf, int n) {
      float var5 = f;
      float var6 = 2.0F;
      if (f + arrf[1] * (Float)cBModule.scale.getValue() < var6) {
         var5 = -arrf[1] * (Float)cBModule.scale.getValue() + var6;
      } else if (f + arrf[1] * (Float)cBModule.scale.getValue() + (float)n > (float)this.height - var6) {
         var5 = (float)this.height - arrf[1] * (Float)cBModule.scale.getValue() - (float)n - var6;
      }

      return var5;
   }

   private void method_456(CBModulePosition CBModulePosition, int n, int n2, ScaledResolution scaledResolution) {
      if (CBModulePosition.module.getGuiAnchor() != null
         && CBModulePosition.module.isIsEditable()
         && CBModulePosition.module != this.cb.getModuleManager().minmap
         && (CBModulePosition.module.enabled || CBModulePosition.module.isRenderHud())) {
         float var5 = (float)n - CBModulePosition.x;
         float var6 = (float)n2 - CBModulePosition.y;
         if (!this.field_43 && CBModulePosition.module == draggingModule && ((float)n != this.field_44 || (float)n2 != this.field_45)) {
            if (this.redo.size() > 50) {
               this.redo.remove(0);
            }

            this.redo.add(new ModuleActionData(this, this.positions));
            this.cb.createNewProfile();
            this.field_43 = true;
         }

         float[] var7 = CBModulePosition.module.getScaledPoints(scaledResolution, false);
         if (!Mouse.isButtonDown(1) && this.field_43 && CBModulePosition.module == draggingModule) {
            float var8 = var5;
            float var9 = var6;
            var5 = this.method_454(CBModulePosition.module, var5, var7, (int)(CBModulePosition.module.width * (Float)CBModulePosition.module.scale.getValue()));
            var6 = this.method_451(
               CBModulePosition.module, var6, var7, (int)(CBModulePosition.module.field_4 * (Float)CBModulePosition.module.scale.getValue())
            );
            float var10 = var8 - var5;
            float var11 = var9 - var6;

            for (CBModulePosition var13 : this.positions) {
               if (var13 != CBModulePosition) {
                  var7 = var13.module.getScaledPoints(scaledResolution, false);
                  float var14 = this.method_454(
                     var13.module, var13.module.method_205() - var10, var7, (int)(var13.module.width * (Float)var13.module.scale.getValue())
                  );
                  float var15 = this.method_451(
                     var13.module, var13.module.method_204() - var11, var7, (int)(var13.module.field_4 * (Float)var13.module.scale.getValue())
                  );
                  var13.module.setTranslations(var14, var15);
               }
            }
         }

         if (this.field_43) {
            CBModulePosition.module.setTranslations(var5, var6);
         }
      }
   }

   private void setFocusedElement(int n) {
      if (allMenusClosed) {
         if (this.abstractScrollableElement4 != null) {
            this.setFocusedElement(this.abstractScrollableElement4, true, n);
         }
      } else if (this.currentScrollableElement != null) {
         if (this.abstractScrollableElement4 != null) {
            this.setFocusedElement(this.abstractScrollableElement4, true, n);
         }

         this.setFocusedElement(this.currentScrollableElement, false, n);
      }
   }

   private void setFocusedElement(AbstractScrollableElement lllIllIllIlIllIlIIllllIIl2, boolean bl, int n) {
      if (bl) {
         lllIllIllIlIllIlIIllllIIl2.x = lllIllIllIlIllIlIIllllIIl2.field_58;
         allMenusClosed = false;
         this.abstractScrollableElement4 = null;
      } else {
         lllIllIllIlIllIlIIllllIIl2.x = n / 2 - 185;
         this.currentScrollableElement = null;
         this.abstractScrollableElement4 = lllIllIllIlIllIlIIllllIIl2;
      }
   }

   public static float getSmoothFloat(float f) {
      float var1 = f / (float)(Minecraft.debugFPS + 1);
      return var1 < 1.0F ? 1.0F : var1;
   }

   private CBModulePosition getModulePosition(AbstractModule cBModule) {
      for (CBModulePosition var3 : this.positions) {
         if (cBModule == var3.module) {
            return var3;
         }
      }

      return null;
   }

   private void method_450(ScaledResolution scaledResolution, int n, int n2) {
      for (CBModulePosition var5 : this.positions) {
         if (var5.module != null && var5.module.getGuiAnchor() != null) {
            var5.x = (float)n - var5.module.method_205();
            var5.y = (float)n2 - var5.module.method_204();
         }
      }
   }

   private void removePositionForModule(AbstractModule cBModule) {
      this.positions.removeIf(var1xx -> var1xx.module == cBModule);
   }
}
