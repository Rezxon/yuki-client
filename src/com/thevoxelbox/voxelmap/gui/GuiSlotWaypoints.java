package com.thevoxelbox.voxelmap.gui;

import com.cheatbreaker.client.ui.util.RenderUtil;
import com.thevoxelbox.voxelmap.util.GLUtils;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import com.thevoxelbox.voxelmap.util.Waypoint;
import java.awt.Color;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiSlotWaypoints extends GuiSlot {
   private ArrayList<Waypoint> waypoints;
   public final GuiWaypoints parentGui;

   public GuiSlotWaypoints(GuiWaypoints par1GuiWaypoints) {
      super(par1GuiWaypoints.options.game, par1GuiWaypoints.getWidth(), par1GuiWaypoints.getHeight(), 54, par1GuiWaypoints.getHeight() - 65 + 4, 18);
      this.parentGui = par1GuiWaypoints;
      this.waypoints = new ArrayList<>();

      for (Waypoint var3 : this.parentGui.waypointManager.getWaypoints()) {
         if (var3.inDimension && var3.field_781) {
            this.waypoints.add(var3);
         }
      }
   }

   @Override
   public int getSize() {
      return this.waypoints.size();
   }

   @Override
   public void elementClicked(int par1, boolean par2, int par3, int par4) {
      this.parentGui.setSelectedWaypoint(this.waypoints.get(par1));
      int var5 = this.parentGui.getWidth() / 2 - 92 - 16;
      byte var6 = 3;
      short var7 = 215;
      if (this.mouseX >= var5 + var7 - 16 - var6 && this.mouseX <= var5 + var7 + var6) {
         this.parentGui.toggleWaypointVisibility();
      } else if (par2) {
         Mouse.next();
         this.parentGui.editWaypoint(this.parentGui.selectedWaypoint);
         return;
      }
   }

   @Override
   public boolean isSelected(int par1) {
      return this.waypoints.get(par1).equals(this.parentGui.selectedWaypoint);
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
      Waypoint var8 = this.waypoints.get(par1);
      String var9 = "";
      if (var8.inWorld) {
         var9 = "(Forced) ";
      } else {
         var9 = "(Server) ";
      }

      this.parentGui
         .drawCenteredString(
            this.parentGui.getFontRenderer(),
            var8.field_778 ? EnumChatFormatting.GRAY + var9 + EnumChatFormatting.RESET + var8.name : var8.name,
            this.parentGui.getWidth() / 2,
            par3 + 3,
            var8.getUnified()
         );
      byte var10 = 3;
      if (this.mouseX >= par2 - var10 && this.mouseY >= par3 && this.mouseX <= par2 + 215 + var10 && this.mouseY <= par3 + this.slotHeight) {
         String var11;
         if (this.mouseX >= par2 + 215 - 16 - var10 && this.mouseX <= par2 + 215 + var10) {
            var11 = var8.enabled ? I18nUtils.getString("minimap.waypoints.disable") : I18nUtils.getString("minimap.waypoints.enable");
         } else {
            var11 = "X: " + var8.getZ() + " Z: " + var8.getX();
            if (var8.getY() > 0) {
               var11 = var11 + " Y: " + var8.getY();
            }
         }

         GuiWaypoints.setTooltip(this.parentGui, var11);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GLUtils.img("textures/gui/container/inventory.png");
      int var14 = var8.enabled ? 72 : 90;
      short var12 = 216;
      RenderUtil.method_496((float)(par2 + 198), (float)(par3 - 2), (float)var14, (float)var12, 16, 16);
   }

   public void sortBy(int sortKey, boolean ascending) {
      final int var3 = ascending ? 1 : -1;
      this.parentGui.options.getClass();
      if (sortKey == 1) {
         final ArrayList var4 = this.parentGui.waypointManager.getWaypoints();
         Collections.sort(this.waypoints, new Comparator<Waypoint>() {
            public int compare(Waypoint waypoint1, Waypoint waypoint2) {
               return Double.compare((double)var4.indexOf(waypoint1), (double)var4.indexOf(waypoint2)) * var3;
            }
         });
      } else {
         this.parentGui.options.getClass();
         if (sortKey == 3) {
            if (ascending) {
               Collections.sort(this.waypoints);
            } else {
               Collections.sort(this.waypoints, Collections.reverseOrder());
            }
         } else {
            this.parentGui.options.getClass();
            if (sortKey == 2) {
               final Collator var5 = I18nUtils.getLocaleAwareCollator();
               Collections.sort(this.waypoints, new Comparator<Waypoint>() {
                  public int compare(Waypoint waypoint1, Waypoint waypoint2) {
                     return var5.compare(waypoint1.name, waypoint2.name) * var3;
                  }
               });
            } else {
               this.parentGui.options.getClass();
               if (sortKey == 4) {
                  Collections.sort(
                     this.waypoints,
                     new Comparator<Waypoint>() {
                        public int compare(Waypoint waypoint1, Waypoint waypoint2) {
                           float var3x = Color.RGBtoHSB(
                              (int)(waypoint1.red * (float)255), (int)(waypoint1.green * (float)255), (int)(waypoint1.blue * (float)255), null
                           )[0];
                           float var4 = Color.RGBtoHSB(
                              (int)(waypoint2.red * (float)255), (int)(waypoint2.green * (float)255), (int)(waypoint2.blue * (float)255), null
                           )[0];
                           return Double.compare((double)var3x, (double)var4) * var3;
                        }
                     }
                  );
               }
            }
         }
      }
   }
}
