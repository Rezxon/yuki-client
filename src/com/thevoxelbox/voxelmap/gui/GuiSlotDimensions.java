package com.thevoxelbox.voxelmap.gui;

import com.thevoxelbox.voxelmap.gui.overridden.GuiSlotMinimap;
import com.thevoxelbox.voxelmap.interfaces.IDimensionManager;
import com.thevoxelbox.voxelmap.util.Dimension;
import com.thevoxelbox.voxelmap.util.GLUtils;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiSlotDimensions extends GuiSlotMinimap {
   private IDimensionManager dimensionManager;
   public final GuiScreenAddWaypoint parentGui;

   public GuiSlotDimensions(GuiScreenAddWaypoint par1GuiWaypoints) {
      super(
         Minecraft.getMinecraft(),
         par1GuiWaypoints.getWidth(),
         par1GuiWaypoints.getHeight(),
         par1GuiWaypoints.getHeight() / 6 + 123 - 14,
         par1GuiWaypoints.getHeight() / 6 + 164 + 3,
         18
      );
      this.parentGui = par1GuiWaypoints;
      this.setSlotWidth(175);
      this.setSlotXBoundsFromLeft((this.parentGui.getWidth() - this.slotWidth) / 2);
      this.setShowSlotBG(false);
      this.setShowSelectionBox(false);
      this.setShowTopBottomBG(false);
      this.dimensionManager = this.parentGui.master.getDimensionManager();
      this.scrollBy(
         this.dimensionManager.getDimensions().indexOf(this.dimensionManager.getDimensionByID(this.parentGui.waypoint.dimensions.first())) * this.slotHeight
      );
   }

   @Override
   public int getSize() {
      return this.dimensionManager.getDimensions().size();
   }

   @Override
   public void elementClicked(int par1, boolean par2, int x, int y) {
      this.parentGui.setSelectedDimension(this.dimensionManager.getDimensions().get(par1));
      int var5 = this.parentGui.getWidth() / 2 - this.slotWidth / 2;
      byte var6 = 4;
      byte var7 = 16;
      int var8 = this.slotWidth;
      if (this.mouseX >= var5 + var8 - var7 - var6 && this.mouseX <= var5 + var8) {
         this.parentGui.toggleDimensionSelected();
      } else if (par2) {
         Mouse.next();
         this.parentGui.toggleDimensionSelected();
         return;
      }
   }

   @Override
   public boolean isSelected(int par1) {
      return this.dimensionManager.getDimensions().get(par1).equals(this.parentGui.selectedDimension);
   }

   @Override
   public int getContentHeight() {
      return this.getSize() * 18;
   }

   @Override
   public void drawBackground() {
   }

   @Override
   public void overlayBackground(int par1, int par2, int par3, int par4) {
   }

   @Override
   public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5Tessellator, int x, int y) {
      Dimension var8 = this.dimensionManager.getDimensions().get(par1);
      String var9 = var8.name;
      if (var9.equals("notLoaded") || var9.equals("failedToLoad")) {
         var9 = "dimension " + var8.ID + "(" + Minecraft.getMinecraft().theWorld.provider.getClass().getSimpleName() + ")";
      }

      this.parentGui.drawCenteredString(this.parentGui.getFontRenderer(), var8.name, this.parentGui.getWidth() / 2, par3 + 3, 16777215);
      byte var10 = 4;
      byte var11 = 16;
      par2 = this.parentGui.getWidth() / 2 - this.slotWidth / 2;
      int var12 = this.slotWidth;
      if (this.mouseX >= par2 + var10 && this.mouseY >= par3 && this.mouseX <= par2 + var12 + var10 && this.mouseY <= par3 + this.slotHeight) {
         Object var13 = null;
         if (this.mouseX >= par2 + var12 - var11 - var10 && this.mouseX <= par2 + var12) {
            var13 = this.parentGui.waypoint.dimensions.contains(var8.ID)
               ? I18nUtils.getString("minimap.waypoints.dimension.applies")
               : I18nUtils.getString("minimap.waypoints.dimension.notapplies");
         } else {
            var13 = null;
         }

         GuiScreenAddWaypoint.setTooltip(this.parentGui, (String)var13);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GLUtils.img("textures/gui/container/beacon.png");
      int var18 = this.parentGui.waypoint.dimensions.contains(var8.ID) ? 91 : 113;
      short var14 = 222;
      GuiScreenAddWaypoint.method_209(par2 + var12 - var11, par3 - 2, var18, var14, 16, 16);
   }
}
