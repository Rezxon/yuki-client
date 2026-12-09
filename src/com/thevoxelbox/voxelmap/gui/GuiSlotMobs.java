package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.RadarSettingsManager;
import com.thevoxelbox.voxelmap.util.CustomMob;
import com.thevoxelbox.voxelmap.util.CustomMobsManager;
import com.thevoxelbox.voxelmap.util.EnumMobs;
import com.thevoxelbox.voxelmap.util.GLUtils;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiSlotMobs extends GuiSlot {
   private ArrayList<String> mobNames;
   private RadarSettingsManager options;
   public final GuiMobs parentGui;

   public GuiSlotMobs(GuiMobs par1GuiMobs) {
      super(par1GuiMobs.options.game, par1GuiMobs.getWidth(), par1GuiMobs.getHeight(), 32, par1GuiMobs.getHeight() - 41 + 4, 18);
      this.parentGui = par1GuiMobs;
      this.options = this.parentGui.options;
      this.mobNames = new ArrayList<>();

      for (EnumMobs var5 : EnumMobs.values()) {
         if (var5.isTopLevelUnit && (var5.isNeutral && this.options.showPlayers || var5.isHostile && this.options.showPlayerNames)) {
            this.mobNames.add(var5.name_2);
         }
      }

      for (CustomMob var8 : CustomMobsManager.mobs) {
         if (var8.isHostile && this.options.showPlayers || var8.isNeutral && this.options.showPlayerNames) {
            this.mobNames.add(var8.name);
         }
      }

      final Collator var7 = I18nUtils.getLocaleAwareCollator();
      Collections.sort(this.mobNames, new Comparator<String>() {
         public int compare(String name1, String name2) {
            name1 = GuiSlotMobs.getTranslatedName(name1);
            name2 = GuiSlotMobs.getTranslatedName(name2);
            return var7.compare(name1, name2);
         }
      });
   }

   private static String getTranslatedName(String name) {
      name = StatCollector.translateToLocal("entity." + name + ".name");
      return name.replaceAll("^entity.", "").replaceAll(".name$", "");
   }

   @Override
   public int getSize() {
      return this.mobNames.size();
   }

   @Override
   public void elementClicked(int par1, boolean par2, int par3, int par4) {
      this.parentGui.setSelectedMob(this.mobNames.get(par1));
      int var5 = this.parentGui.getWidth() / 2 - 92 - 16;
      byte var6 = 3;
      short var7 = 215;
      if (this.mouseX >= var5 + var7 - 16 - var6 && this.mouseX <= var5 + var7 + var6) {
         this.parentGui.toggleMobVisibility();
      } else if (par2) {
         Mouse.next();
         this.parentGui.toggleMobVisibility();
         return;
      }
   }

   @Override
   public boolean isSelected(int par1) {
      return this.mobNames.get(par1).equals(this.parentGui.tooltip);
   }

   @Override
   public int getContentHeight() {
      return this.getSize() * 18;
   }

   @Override
   public void drawBackground() {
      this.parentGui.drawDefaultBackground();
   }

   @Override
   public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5Tessellator, int par6, int par7) {
      String var8 = this.mobNames.get(par1);
      boolean var9 = false;
      boolean var10 = false;
      boolean var11 = true;
      EnumMobs var12 = EnumMobs.getMobByName(var8);
      if (var12 != null) {
         var9 = var12.isNeutral;
         var10 = var12.isHostile;
         var11 = var12.enabled;
      } else {
         CustomMob var13 = CustomMobsManager.getCustomMobByName(var8);
         if (var13 != null) {
            var9 = var13.isHostile;
            var10 = var13.isNeutral;
            var11 = var13.enabled;
         }
      }

      int var19 = var9 ? 255 : 0;
      int var14 = var10 ? 255 : 0;
      int var15 = -16777216 + (var19 << 16) + (var14 << 8) + 0;
      this.parentGui.drawCenteredString(this.parentGui.getFontRenderer(), getTranslatedName(var8), this.parentGui.getWidth() / 2, par3 + 3, var15);
      byte var16 = 3;
      if (this.mouseX >= par2 - var16 && this.mouseY >= par3 && this.mouseX <= par2 + 215 + var16 && this.mouseY <= par3 + this.slotHeight) {
         String var17;
         if (this.mouseX >= par2 + 215 - 16 - var16 && this.mouseX <= par2 + 215 + var16) {
            var17 = var11 ? I18nUtils.getString("options.minimap.mobs.disable") : I18nUtils.getString("options.minimap.mobs.enable");
         } else {
            var17 = var11 ? I18nUtils.getString("options.minimap.mobs.enabled") : I18nUtils.getString("options.minimap.mobs.disabled");
         }

         GuiMobs.setTooltip(this.parentGui, var17);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GLUtils.img("textures/gui/container/inventory.png");
      int var20 = var11 ? 72 : 90;
      short var18 = 216;
      GuiMobs.method_209(par2 + 198, par3 - 2, var20, var18, 16, 16);
   }
}
