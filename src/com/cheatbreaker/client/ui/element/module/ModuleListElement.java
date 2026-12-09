package com.cheatbreaker.client.ui.element.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.custom.AutoTextHook;
import com.cheatbreaker.client.custom.ExcludeEffectsElement;
import com.cheatbreaker.client.custom.OptimizationScreen;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.staff.StaffModule;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.element.type.ChoiceElement;
import com.cheatbreaker.client.ui.element.type.ColorPickerElement;
import com.cheatbreaker.client.ui.element.type.LabelElement;
import com.cheatbreaker.client.ui.element.type.SliderElement;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import com.cheatbreaker.client.ui.element.type.custom.CrosshairElement;
import com.cheatbreaker.client.ui.element.type.custom.GlobalSettingsElement;
import com.cheatbreaker.client.ui.element.type.custom.KeybindElement;
import com.cheatbreaker.client.ui.element.type.custom.WorldTimeElement;
import com.cheatbreaker.client.ui.element.type.custom.XRayOptionsElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public class ModuleListElement extends AbstractScrollableElement {
   private final int colour;
   public final List<ModuleSettingsElement> moduleSettingsElementList;
   public boolean field_677 = false;
   private GlobalSettingsElement globalSettingsElement;
   public AbstractScrollableElement scrollable;
   public boolean field_678 = false;
   public AbstractModule module = null;
   public ModulesGuiButtonElement applyToAllTextButton = null;
   public ModulesGuiButtonElement backButton = null;
   private Map<AbstractModule, List<AbstractModulesGuiElement>> moduleElementListMap;
   public List<AbstractModulesGuiElement> elementsList;
   public final CheatBreaker cb;

   public ModuleListElement(List list, float f, int n, int n2, int n3, int n4) {
      super(f, n, n2, n3, n4);
      this.cb = ClientRef.cb;
      this.field_677 = list == this.cb.getModuleManager().staffModules;
      this.colour = -12418828;
      this.globalSettingsElement = new GlobalSettingsElement(this, this.colour, f);
      this.moduleSettingsElementList = new ArrayList<>();

      for (AbstractModule var8 : (Iterable<AbstractModule>)(Iterable)list) {
         if (!var8.isStaffEnabledModule() || var8.isDefaultState()) {
            this.moduleSettingsElementList.add(new ModuleSettingsElement(this, this.colour, var8, f));
         }
      }

      this.applyToAllTextButton = new ModulesGuiButtonElement((AbstractScrollableElement)null, "arrow-64.png", this.x + 2, this.width + 4, 28, 28, -12418828, f);
      this.module = null;
      this.moduleElementListMap = new HashMap<>();

      for (AbstractModule var15 : (Iterable<AbstractModule>)(Iterable)list) {
         if ((!var15.isStaffEnabledModule() || var15.isDefaultState()) && var15 != this.cb.getModuleManager().minmap) {
            ArrayList var9 = new ArrayList();

            for (Setting var11 : var15.getSettingsList()) {
               if (!this.shouldShow(var11)) {
                  switch (ModuleListElement$1.$SwitchMap$com$cheatbreaker$client$config$Setting$Type[var11.getType().ordinal()]) {
                     case 1:
                        var9.add(new ToggleElement(var11, f));
                        break;
                     case 2:
                     case 3:
                     case 4:
                        if (var15.isStaffEnabledModule() && var11 == ((StaffModule)var15).getKeybindSetting()
                           || var15.isStaffEnabledModule() && var11 == var15.scale) {
                           break;
                        }

                        if (var11.getType().equals(Setting.Type.INT) && var11.getLabel().toLowerCase().contains("color")) {
                           var9.add(new ColorPickerElement(var11, f));
                        } else if (var15.guiAnchor != null || var11 != var15.scale) {
                           var9.add(new SliderElement(var11, f));
                        }
                        break;
                     case 5:
                        var9.add(new ChoiceElement(var11, f));
                        break;
                     case 6:
                        if (var11.getLabel().equalsIgnoreCase("label")) {
                           var9.add(new LabelElement(var11, f));
                        } else if (var11.getLabel().equalsIgnoreCase("preview")) {
                           var9.add(new CrosshairElement(f));
                        } else if (var11.getLabel().equalsIgnoreCase("excludeEffects")) {
                           var9.add(new ExcludeEffectsElement(Minecraft.getMinecraft().thePlayer.getActivePotionEffects(), "Exclude Effects", f));
                        }
                  }
               }
            }

            if (var15.isStaffEnabledModule()) {
               var9.add(new KeybindElement(((StaffModule)var15).getKeybindSetting(), f));
               if (var15 == this.cb.getModuleManager().xray) {
                  var9.add(new XRayOptionsElement(this.cb.getModuleManager().xray.getBlocks(), "Blocks", f));
               }
            }

            this.moduleElementListMap.put(var15, var9);
         }
      }

      this.elementsList = new ArrayList<>();

      for (Setting var16 : this.cb.getGlobalSettings().settingsList) {
         switch (ModuleListElement$1.$SwitchMap$com$cheatbreaker$client$config$Setting$Type[var16.getType().ordinal()]) {
            case 1:
               if (var16 != this.cb.getGlobalSettings().clearGlass) {
                  this.elementsList.add(new ToggleElement(var16, f));
               }
               break;
            case 2:
            case 3:
            case 4:
               if (var16.getType().equals(Setting.Type.INT) && var16.getLabel().toLowerCase().contains("color")) {
                  this.elementsList.add(new ColorPickerElement(var16, f));
               } else if (var16.getLabel().equals("World Time")) {
                  this.elementsList.add(new WorldTimeElement(var16, f));
               } else {
                  this.elementsList.add(new SliderElement(var16, f));
               }
               break;
            case 5:
               if (var16 != this.cb.getGlobalSettings().clearGlass) {
                  this.elementsList.add(new ChoiceElement(var16, f));
               }
               break;
            case 6:
               if (var16.getLabel().equalsIgnoreCase("label")) {
                  this.elementsList.add(new LabelElement(var16, f));
               }
         }
      }

      int var17 = 25;

      for (AbstractModulesGuiElement var18 : this.elementsList) {
         var17 += var18.getHeight();
      }

      int var20 = this.x + n3 - 120;
      int var12 = this.width + var17 + 4;
      this.backButton = new ModulesGuiButtonElement(
         this.cb.playBold18px, (AbstractScrollableElement)null, "Apply to all text", var20, var12, 110, 28, -12418828, f
      );
   }

   public boolean shouldShow(Setting var1) {
      return false;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      RenderUtil.method_494((double)this.x, (double)this.width, (double)(this.x + this.y), (double)(this.width + this.height + 2), 8.0, -657931);
      this.preDraw(mouseX, mouseY);
      if (this.module == null && !this.field_678) {
         this.field_57 = 72;
         if (!this.field_677) {
            this.globalSettingsElement.setDimensions(this.x + 4, this.width + 24, this.y - 12, 18);
            this.globalSettingsElement.yOffset = this.field_56;
            this.globalSettingsElement.handleDrawElement(mouseX, mouseY, partialTicks);
         }

         for (int var10 = 0; var10 < this.moduleSettingsElementList.size(); var10++) {
            ModuleSettingsElement var12 = this.moduleSettingsElementList.get(var10);
            var12.setDimensions(this.x + 4, this.width + (this.field_677 ? 4 : 44) + var10 * 20, this.y - 12, 18);
            var12.yOffset = this.field_56;
            var12.handleDrawElement(mouseX, mouseY, partialTicks);
            this.field_57 = this.field_57 + var12.getHeight() + 1;
         }
      } else if (this.field_678 && !this.field_677) {
         Gui.drawRect((float)(this.x + 32), (float)(this.width + 4), (float)(this.x + 33), (float)(this.width + this.height - 4), 791621423);
         this.field_57 = 25;
         this.applyToAllTextButton.setDimensions(this.x + 2, this.width + 2, 28, 28);
         this.applyToAllTextButton.yOffset = this.field_56;
         this.applyToAllTextButton.handleDrawElement(mouseX, mouseY, partialTicks);
         this.cb.ubuntuMedium16px.drawString(OptimizationScreen.titleFor(this).toUpperCase(), (float)(this.x + 38), (float)(this.width + 6), -1358954496);
         Gui.drawRect((float)(this.x + 38), (float)(this.width + 17), (float)(this.x + this.y - 6), (float)(this.width + 18), 791621423);
         int var9 = 0;

         for (AbstractModulesGuiElement var13 : this.elementsList) {
            if (var13.something == null || !this.shouldShow(var13.something)) {
               var13.setDimensions(this.x + 38, this.width + 22 + var9, this.y - 40, var13.getHeight());
               var13.yOffset = this.field_56;
               var13.handleDrawElement(mouseX, mouseY, partialTicks);
               var9 += 2 + var13.getHeight();
            }

            this.field_57 = this.field_57 + 2 + var13.getHeight();
         }

         this.backButton.yOffset = this.field_56;
         this.backButton.setDimensions(this.x + this.y - 118, this.width + this.field_57, 100, 20);
         this.backButton.handleDrawElement(mouseX, mouseY, partialTicks);
         this.field_57 += 24;
      } else {
         Gui.drawRect(
            (float)(this.x + 32),
            (float)(this.width + 4),
            (float)(this.x + 33),
            (float)(this.width + (this.height > this.field_57 ? this.height : this.field_57) - 4),
            791621423
         );
         this.field_57 = 37;
         this.applyToAllTextButton.setDimensions(this.x + 2, this.width + 2, 28, 28);
         this.applyToAllTextButton.yOffset = this.field_56;
         this.applyToAllTextButton.handleDrawElement(mouseX, mouseY, partialTicks);
         this.cb.ubuntuMedium16px.drawString((this.module.getName() + " Settings").toUpperCase(), (float)(this.x + 38), (float)(this.width + 6), -1358954496);
         Gui.drawRect((float)(this.x + 38), (float)(this.width + 17), (float)(this.x + this.y - 12), (float)(this.width + 18), 791621423);
         if (this.module.getDescription() != null) {
            this.cb.ubuntuMedium16px.drawString(this.module.getDescription(), (float)(this.x + 38), (float)(this.width + 19), -1358954496);
            if (this.module.getCreators() != null) {
               this.cb
                  .ubuntuMedium16px
                  .drawString("Original Creators: " + String.join(", ", this.module.getCreators()), (float)(this.x + 38), (float)(this.width + 28), -1358954496);
               Gui.drawRect((float)(this.x + 38), (float)(this.width + 39), (float)(this.x + this.y - 12), (float)(this.width + 40), 791621423);
            } else {
               Gui.drawRect((float)(this.x + 38), (float)(this.width + 30), (float)(this.x + this.y - 12), (float)(this.width + 31), 791621423);
            }
         }

         if (this.module == this.cb.getModuleManager().minmap) {
            try {
               String var7 = Keyboard.getKeyName(this.cb.getModuleManager().minmap.getVoxelMap().getMapOptions().keyBindMenu.getKeyCode());
               this.cb
                  .ubuntuMedium16px
                  .drawString(
                     ("PRESS '" + var7 + "' INGAME FOR ZAN'S MINIMAP OPTIONS.").toUpperCase(), (float)(this.x + 38), (float)(this.width + 44), -1895825408
                  );
            } catch (Exception var8) {
               this.cb
                  .ubuntuMedium16px
                  .drawString("PRESS 'M' INGAME FOR WAYPOINT OPTIONS.".toUpperCase(), (float)(this.x + 38), (float)(this.width + 44), -1895825408);
            }

            this.postDraw(mouseX, mouseY);
            return;
         }

         if (this.module.getSettingsList().isEmpty()) {
            this.cb
               .ubuntuMedium16px
               .drawString(
                  (this.module.getName().toUpperCase() + " DOES NOT HAVE ANY OPTIONS.").toUpperCase(),
                  (float)(this.x + 38),
                  (float)(this.width + (this.module.getDescription() == null ? 22 : (this.module.getCreators() == null ? 35 : 44))),
                  -1895825408
               );
         }

         int var4 = 0;

         for (AbstractModulesGuiElement var6 : this.moduleElementListMap.get(this.module)) {
            if (var6.something == null || !this.shouldShow(var6.something)) {
               var6.setDimensions(
                  this.x + 38,
                  this.width + (this.module.getDescription() == null ? 22 : (this.module.getCreators() == null ? 35 : 44)) + var4,
                  this.y - 40,
                  var6.getHeight()
               );
               var6.yOffset = this.field_56;
               var6.handleDrawElement(mouseX, mouseY, partialTicks);
               var4 += 2 + var6.getHeight();
            }

            this.field_57 = this.field_57 + 2 + var6.getHeight();
         }

         if (this.module.getDescription() != null) {
            if (this.module.getCreators() != null) {
               this.field_57 += 13;
            }
         } else {
            this.field_57 -= 13;
         }
      }

      this.postDraw(mouseX, mouseY);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      if (this.module == null && !this.field_678) {
         if (!this.globalSettingsElement.isMouseInside(mouseX, mouseY) || this.field_677) {
            for (ModuleSettingsElement var13 : this.moduleSettingsElementList) {
               if (var13.isMouseInside(mouseX, mouseY) && this.hasSettings(var13.module)) {
                  var13.handleMouseClick(mouseX, mouseY, button);
               }
            }
         } else {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            this.field_678 = true;
            this.field_56 = 0;
            this.field_55 = 0.0;
            this.yOffset = 0;
         }
      } else if (this.applyToAllTextButton.isMouseInside(mouseX, mouseY)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.module = null;
         this.field_678 = false;
         if (this.scrollable != null) {
            CBModulesGui.instance.currentScrollableElement = this.scrollable;
         }
      } else if (this.module != null && this.moduleElementListMap.containsKey(this.module)) {
         for (AbstractModulesGuiElement var12 : this.moduleElementListMap.get(this.module)) {
            if (var12.isMouseInside(mouseX, mouseY)) {
               var12.handleMouseClick(mouseX, mouseY, button);
            }
         }
      } else if (this.field_678) {
         if (this.backButton.isMouseInside(mouseX, mouseY)) {
            for (AbstractModule var6 : this.cb.getModuleManager().modules) {
               for (Setting var8 : var6.getSettingsList()) {
                  if (var8.getType() == Setting.Type.INT
                     && var8.getLabel().toLowerCase().contains("color")
                     && !var8.getLabel().toLowerCase().contains("background")
                     && !var8.getLabel().toLowerCase().contains("glint")
                     && !var8.getLabel().toLowerCase().contains("border")
                     && !var8.getLabel().toLowerCase().contains("outline")
                     && !var8.getLabel().toLowerCase().contains("overlay")
                     && !var8.getLabel().toLowerCase().contains("dot")
                     && !var8.getLabel().toLowerCase().contains("crosshair")
                     && !var8.getLabel().toLowerCase().contains("hit")) {
                     Minecraft.getMinecraft()
                        .getSoundHandler()
                        .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                     var8.setValue(this.cb.getGlobalSettings().defaultColor.getValue());
                  }
               }
            }
         } else {
            for (AbstractModulesGuiElement var5 : this.elementsList) {
               if (var5.isMouseInside(mouseX, mouseY)) {
                  var5.handleMouseClick(mouseX, mouseY, button);
               }
            }
         }
      }
   }

   @Override
   public boolean hasSettings(AbstractModule cBModule) {
      return !cBModule.getSettingsList().isEmpty() || cBModule.getName().contains("Zans");
   }

   @Override
   public void handleModuleMouseClick(AbstractModule cBModule) {
      Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
      this.field_56 = 0;
      this.field_55 = 0.0;
      this.yOffset = 0;
      this.module = cBModule;
      this.scrollable = null;
      AutoTextHook.open(cBModule);
   }
}
