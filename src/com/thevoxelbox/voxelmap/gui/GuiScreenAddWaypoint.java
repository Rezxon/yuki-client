package com.thevoxelbox.voxelmap.gui;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.nethandler.shared.PacketAddWaypoint;
import com.cheatbreaker.client.nethandler.shared.PacketRemoveWaypoint;
import com.thevoxelbox.voxelmap.VoxelMap;
import com.thevoxelbox.voxelmap.WaypointManager;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.interfaces.IColorManager;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.interfaces.IWaypointManager;
import com.thevoxelbox.voxelmap.util.Dimension;
import com.thevoxelbox.voxelmap.util.GLUtils;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import com.thevoxelbox.voxelmap.util.Waypoint;
import java.awt.Color;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiScreenAddWaypoint extends GuiScreenMinimap {
   public IVoxelMap master;
   public IWaypointManager waypointManager;
   public IColorManager colorManager;
   private GuiWaypoints parentGui;
   private GuiSlotDimensions dimensionList;
   public Dimension selectedDimension = null;
   private String tooltip = null;
   private GuiTextField waypointX;
   private GuiTextField waypointName;
   private GuiTextField waypointY;
   private GuiTextField waypointZ;
   private GuiButton buttonEnabled;
   public Waypoint waypoint;
   private boolean choosingColor = false;
   private float blue;
   private float red;
   private float green;
   private boolean enabled;
   private Random generator = new Random();
   private boolean field_782;

   public GuiScreenAddWaypoint(IVoxelMap var1, GuiWaypoints var2, Waypoint var3, boolean var4) {
      this.master = var1;
      this.waypointManager = var1.getWaypointManager();
      this.colorManager = var1.getColorManager();
      this.parentGui = var2;
      this.waypoint = var3;
      this.blue = this.waypoint.red;
      this.red = this.waypoint.green;
      this.green = this.waypoint.blue;
      this.enabled = this.waypoint.enabled;
      this.field_782 = var4;
   }

   @Override
   public void updateScreen() {
      this.waypointX.updateCursorCounter();
      this.waypointName.updateCursorCounter();
   }

   @Override
   public void s_() {
      Keyboard.enableRepeatEvents(true);
      this.getButtonList().clear();
      this.getButtonList().add(new GuiButton(0, this.getWidth() / 2 - 155, this.getHeight() / 6 + 168, 150, 20, I18nUtils.getString("addServer.add")));
      this.getButtonList().add(new GuiButton(1, this.getWidth() / 2 + 5, this.getHeight() / 6 + 168, 150, 20, I18nUtils.getString("gui.cancel")));
      this.waypointX = new GuiTextField(this.getFontRenderer(), this.getWidth() / 2 - 100, this.getHeight() / 6 + 0 + 13, 200, 20);
      this.waypointX.setFocused(true);
      this.waypointX.setText(this.waypoint.name);
      this.waypointName = new GuiTextField(this.getFontRenderer(), this.getWidth() / 2 - 100, this.getHeight() / 6 + 41 + 13, 56, 20);
      this.waypointName.setMaxStringLength(128);
      this.waypointName.setText("" + this.waypoint.getZ());
      this.waypointY = new GuiTextField(this.getFontRenderer(), this.getWidth() / 2 - 28, this.getHeight() / 6 + 41 + 13, 56, 20);
      this.waypointY.setMaxStringLength(128);
      this.waypointY.setText("" + this.waypoint.getX());
      this.waypointZ = new GuiTextField(this.getFontRenderer(), this.getWidth() / 2 + 44, this.getHeight() / 6 + 41 + 13, 56, 20);
      this.waypointZ.setMaxStringLength(128);
      this.waypointZ.setText("" + this.waypoint.getY());
      this.getButtonList()
         .add(
            this.buttonEnabled = new GuiButton(
               2, this.getWidth() / 2 - 101, this.getHeight() / 6 + 82 + 6, 100, 20, "Enabled: " + (this.waypoint.enabled ? "On" : "Off")
            )
         );
      ((GuiButton)this.getButtonList().get(0)).enabled = this.waypointX.getText().length() > 0;
      this.dimensionList = new GuiSlotDimensions(this);
      this.dimensionList.registerScrollButtons(7, 8);
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.enabled) {
         if (par1GuiButton.id == 2) {
            this.waypoint.enabled = !this.waypoint.enabled;
         }

         if (par1GuiButton.id == 1) {
            this.waypoint.red = this.blue;
            this.waypoint.green = this.red;
            this.waypoint.blue = this.green;
            this.waypoint.enabled = this.enabled;
            if (this.parentGui != null) {
               this.parentGui.confirmClicked(false, 0);
            } else {
               if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().guiBlur.getValue()) {
                  this.mc.entityRenderer.method_142();
               }

               this.getMinecraft().displayGuiScreen(null);
            }
         } else if (par1GuiButton.id == 0) {
            VoxelMap var2 = CheatBreaker.getInstance().getModuleManager().minmap.getVoxelMap();
            WaypointManager var3 = (WaypointManager)var2.getWaypointManager();
            String var4 = this.waypointX.getText();
            if (!this.field_782) {
               while (!var3.method_487(var4, this.selectedDimension == null ? this.mc.thePlayer.dimension : this.selectedDimension.ID)) {
                  var4 = var4 + "1";
               }
            }

            if (this.field_782) {
               CheatBreaker.getInstance().getNetHandler().sendPacketToQueue(new PacketRemoveWaypoint(this.waypoint.name, this.waypoint.string));
            }

            this.waypoint.name = var4;
            this.waypoint.setZ(Integer.parseInt(this.waypointName.getText()));
            this.waypoint.setX(Integer.parseInt(this.waypointY.getText()));
            this.waypoint.setY(Integer.parseInt(this.waypointZ.getText()));
            if (this.parentGui != null) {
               this.parentGui.confirmClicked(true, 0);
               if (this.field_782) {
                  CheatBreaker.getInstance()
                     .getNetHandler()
                     .sendPacketToQueue(
                        new PacketAddWaypoint(
                           this.waypoint.name,
                           this.waypoint.string,
                           new Color(this.waypoint.red, this.waypoint.green, this.waypoint.blue).getRGB(),
                           this.waypoint.z,
                           this.waypoint.x,
                           this.waypoint.y,
                           false,
                           this.waypoint.enabled
                        )
                     );
               }
            } else {
               this.waypointManager.addWaypoint(this.waypoint);
               if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().guiBlur.getValue()) {
                  Minecraft.getMinecraft().entityRenderer.method_142();
               }

               this.getMinecraft().displayGuiScreen(null);
            }
         }
      }
   }

   @Override
   public void keyTyped(char par1, int par2) {
      this.waypointX.textboxKeyTyped(par1, par2);
      this.waypointName.textboxKeyTyped(par1, par2);
      this.waypointY.textboxKeyTyped(par1, par2);
      this.waypointZ.textboxKeyTyped(par1, par2);
      if (par1 == '\t') {
         if (this.waypointX.isFocused()) {
            this.waypointX.setFocused(false);
            this.waypointName.setFocused(true);
            this.waypointY.setFocused(false);
            this.waypointZ.setFocused(false);
         } else if (this.waypointName.isFocused()) {
            this.waypointX.setFocused(false);
            this.waypointName.setFocused(false);
            this.waypointY.setFocused(true);
            this.waypointZ.setFocused(false);
         } else if (this.waypointY.isFocused()) {
            this.waypointX.setFocused(false);
            this.waypointName.setFocused(false);
            this.waypointY.setFocused(false);
            this.waypointZ.setFocused(true);
         } else if (this.waypointZ.isFocused()) {
            this.waypointX.setFocused(true);
            this.waypointName.setFocused(false);
            this.waypointY.setFocused(false);
            this.waypointZ.setFocused(false);
         }
      }

      if (par1 == '\r') {
         this.actionPerformed((GuiButton)this.getButtonList().get(0));
      }

      boolean var3 = this.waypointX.getText().length() > 0;

      try {
         int var4 = Integer.parseInt(this.waypointName.getText());
         var3 = var3;
      } catch (NumberFormatException var7) {
         var3 = false;
      }

      try {
         int var11 = Integer.parseInt(this.waypointY.getText());
         var3 = var3;
      } catch (NumberFormatException var6) {
         var3 = false;
      }

      try {
         int var12 = Integer.parseInt(this.waypointZ.getText());
         var3 = var3;
      } catch (NumberFormatException var5) {
         var3 = false;
      }

      ((GuiButton)this.getButtonList().get(0)).enabled = var3;
      if (par2 == 1) {
         this.waypoint.red = this.blue;
         this.waypoint.green = this.red;
         this.waypoint.blue = this.green;
         this.waypoint.enabled = this.enabled;
      }

      super.keyTyped(par1, par2);
   }

   @Override
   public void mouseClicked(int par1, int par2, int par3) {
      if (!this.choosingColor) {
         super.mouseClicked(par1, par2, par3);
         this.waypointX.mouseClicked(par1, par2, par3);
         this.waypointName.mouseClicked(par1, par2, par3);
         this.waypointY.mouseClicked(par1, par2, par3);
         this.waypointZ.mouseClicked(par1, par2, par3);
         if (par1 >= this.getWidth() / 2 + 85
            && par1 <= this.getWidth() / 2 + 101
            && par2 >= this.getHeight() / 6 + 82 + 11
            && par2 <= this.getHeight() / 6 + 82 + 21) {
            this.choosingColor = true;
         }
      } else if (par1 >= this.getWidth() / 2 - 128
         && par1 <= this.getWidth() / 2 + 128
         && par2 >= this.getHeight() / 2 - 128
         && par2 <= this.getHeight() / 2 + 128) {
         int var4 = this.colorManager.getColorPicker().getRGB(par1 - (this.getWidth() / 2 - 128), par2 - (this.getHeight() / 2 - 128));
         this.waypoint.red = (float)(var4 >> 16 & 0xFF) / (float)255;
         this.waypoint.green = (float)(var4 >> 8 & 0xFF) / (float)255;
         this.waypoint.blue = (float)(var4 >> 0 & 0xFF) / (float)255;
         this.choosingColor = false;
      }
   }

   @Override
   public void drawScreen(int par1, int par2, float par3) {
      super.drawMap();
      this.tooltip = null;
      this.buttonEnabled.displayString = I18nUtils.getString("minimap.waypoints.enabled")
         + " "
         + (this.waypoint.enabled ? I18nUtils.getString("options.on") : I18nUtils.getString("options.off"));
      this.drawDefaultBackground();
      this.dimensionList.drawScreen(par1, par2, par3);
      this.drawCenteredString(
         this.getFontRenderer(),
         this.parentGui != null && this.parentGui.editClicked ? I18nUtils.getString("minimap.waypoints.edit") : I18nUtils.getString("minimap.waypoints.new"),
         this.getWidth() / 2,
         20,
         16777215
      );
      this.drawString(this.getFontRenderer(), I18nUtils.getString("minimap.waypoints.name"), this.getWidth() / 2 - 100, this.getHeight() / 6 + 0, 10526880);
      this.drawString(this.getFontRenderer(), I18nUtils.getString("X"), this.getWidth() / 2 - 100, this.getHeight() / 6 + 41, 10526880);
      this.drawString(this.getFontRenderer(), I18nUtils.getString("Z"), this.getWidth() / 2 - 28, this.getHeight() / 6 + 41, 10526880);
      this.drawString(this.getFontRenderer(), I18nUtils.getString("Y"), this.getWidth() / 2 + 44, this.getHeight() / 6 + 41, 10526880);
      this.drawString(
         this.getFontRenderer(), I18nUtils.getString("minimap.waypoints.choosecolor"), this.getWidth() / 2 + 10, this.getHeight() / 6 + 82 + 11, 10526880
      );
      this.waypointX.drawTextBox();
      this.waypointName.drawTextBox();
      this.waypointY.drawTextBox();
      this.waypointZ.drawTextBox();
      GL11.glColor4f(this.waypoint.red, this.waypoint.green, this.waypoint.blue, 1.0F);
      GLUtils.disp(-1);
      method_209(this.getWidth() / 2 + 85, this.getHeight() / 6 + 82 + 11, 0, 0, 16, 10);
      super.drawScreen(par1, par2, par3);
      if (this.choosingColor) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GLUtils.img(new ResourceLocation("voxelmap/images/colorPicker.png"));
         method_209(this.getWidth() / 2 - 128, this.getHeight() / 2 - 128, 0, 0, 256, 256);
      }

      this.drawTooltip(this.tooltip, par1, par2);
   }

   public void setSelectedDimension(Dimension dimension) {
      this.selectedDimension = dimension;
   }

   public void toggleDimensionSelected() {
      if (this.waypoint.dimensions.size() > 1
         && this.waypoint.dimensions.contains(this.selectedDimension.ID)
         && this.selectedDimension.ID != Minecraft.getMinecraft().thePlayer.dimension) {
         this.waypoint.dimensions.remove(new Integer(this.selectedDimension.ID));
      } else if (!this.waypoint.dimensions.contains(this.selectedDimension.ID)) {
         this.waypoint.dimensions.add(new Integer(this.selectedDimension.ID));
      }
   }

   public void drawTooltip(String par1Str, int par2, int par3) {
      if (par1Str != null) {
         int var4 = par2 + 12;
         int var5 = par3 - 12;
         int var6 = this.getFontRenderer().getStringWidth(par1Str);
         drawGradientRect((float)(var4 - 3), (float)(var5 - 3), (float)(var4 + var6 + 3), (float)(var5 + 8 + 3), -1073741824, -1073741824);
         this.getFontRenderer().drawStringWithShadow(par1Str, (float)var4, (float)var5, -1);
      }
   }

   public static String setTooltip(GuiScreenAddWaypoint par0GuiWaypoint, String par1Str) {
      return par0GuiWaypoint.tooltip = par1Str;
   }
}
