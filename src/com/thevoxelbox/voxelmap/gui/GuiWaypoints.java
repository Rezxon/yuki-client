package com.thevoxelbox.voxelmap.gui;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.nethandler.shared.PacketAddWaypoint;
import com.cheatbreaker.client.nethandler.shared.PacketRemoveWaypoint;
import com.thevoxelbox.voxelmap.MapSettingsManager;
import com.thevoxelbox.voxelmap.gui.overridden.GuiScreenMinimap;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.interfaces.IWaypointManager;
import com.thevoxelbox.voxelmap.util.GameVariableAccessShim;
import com.thevoxelbox.voxelmap.util.I18nUtils;
import com.thevoxelbox.voxelmap.util.Waypoint;
import java.awt.Color;
import java.util.Random;
import java.util.TreeSet;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.server.MinecraftServer;

public class GuiWaypoints extends GuiScreenMinimap implements GuiYesNoCallback {
   private final GuiScreen parentScreen;
   private IVoxelMap master;
   public final MapSettingsManager options;
   public final IWaypointManager waypointManager;
   public String screenTitle = "Waypoints";
   private GuiSlotWaypoints waypointList;
   private GuiButton buttonTeleport2;
   public boolean editClicked = false;
   private GuiButton buttonEdit;
   private boolean deleteClicked = false;
   private GuiButton buttonDelete;
   private GuiButton guiButton;
   private GuiButton buttonTeleport;
   private GuiButton buttonSortName;
   private GuiButton buttonSortCreated;
   private boolean addClicked = false;
   private String tooltip = null;
   public Waypoint selectedWaypoint = null;
   public Waypoint newWaypoint = null;
   private Random generator = new Random();
   private boolean changedSort = false;

   public GuiWaypoints(GuiScreen parentScreen, IVoxelMap master) {
      this.master = master;
      this.parentScreen = parentScreen;
      this.options = master.getMapOptions();
      this.waypointManager = master.getWaypointManager();
   }

   @Override
   public void s_() {
      boolean var1 = false;
      this.screenTitle = I18nUtils.getString("minimap.waypoints.title");
      this.waypointList = new GuiSlotWaypoints(this);
      this.waypointList.registerScrollButtons(7, 8);
      this.options.getClass();
      this.getButtonList().add(this.guiButton = new GuiButton(2, this.getWidth() / 2 - 154, 34, 77, 20, I18nUtils.getString("minimap.waypoints.sortbyname")));
      this.options.getClass();
      this.getButtonList()
         .add(this.buttonSortName = new GuiButton(3, this.getWidth() / 2 - 77, 34, 77, 20, I18nUtils.getString("minimap.waypoints.sortbydistance")));
      this.options.getClass();
      this.getButtonList().add(this.buttonTeleport = new GuiButton(1, this.getWidth() / 2, 34, 77, 20, I18nUtils.getString("minimap.waypoints.sortbycreated")));
      this.options.getClass();
      this.getButtonList()
         .add(this.buttonSortCreated = new GuiButton(4, this.getWidth() / 2 + 77, 34, 77, 20, I18nUtils.getString("minimap.waypoints.sortbycolor")));
      this.getButtonList()
         .add(this.buttonTeleport2 = new GuiButton(-1, this.getWidth() / 2 - 154, this.getHeight() - 52, 100, 20, I18nUtils.getString("selectServer.edit")));
      this.getButtonList()
         .add(this.buttonEdit = new GuiButton(-2, this.getWidth() / 2 - 50, this.getHeight() - 52, 100, 20, I18nUtils.getString("selectServer.delete")));
      this.getButtonList()
         .add(
            this.buttonDelete = new GuiButton(
               -3, this.getWidth() / 2 + 4 + 50, this.getHeight() - 52, 100, 20, I18nUtils.getString("minimap.waypoints.teleportto")
            )
         );
      this.getButtonList()
         .add(new GuiButton(-4, this.getWidth() / 2 - 154, this.getHeight() - 28, 100, 20, I18nUtils.getString("minimap.waypoints.newwaypoint")));
      this.getButtonList().add(new GuiButton(-5, this.getWidth() / 2 - 50, this.getHeight() - 28, 100, 20, I18nUtils.getString("menu.options")));
      this.getButtonList().add(new GuiButton(65336, this.getWidth() / 2 + 4 + 50, this.getHeight() - 28, 100, 20, I18nUtils.getString("gui.done")));
      boolean var2 = this.selectedWaypoint != null;
      this.buttonTeleport2.enabled = var2;
      this.buttonEdit.enabled = var2;
      this.buttonDelete.enabled = var2 && this.canTeleport();
      this.sort();
   }

   private void sort() {
      int var1 = Math.abs(this.options.biomeOverlay);
      boolean var2 = this.options.biomeOverlay > 0;
      this.waypointList.sortBy(var1, var2);
      String var3 = var2 ? "↑" : "↓";
      this.options.getClass();
      if (var1 == 2) {
         this.guiButton.displayString = var3 + " " + I18nUtils.getString("mco.configure.world.name") + " " + var3;
      } else {
         this.guiButton.displayString = I18nUtils.getString("mco.configure.world.name");
      }

      this.options.getClass();
      if (var1 == 3) {
         this.buttonSortName.displayString = var3 + " " + I18nUtils.getString("minimap.waypoints.sortbydistance") + " " + var3;
      } else {
         this.buttonSortName.displayString = I18nUtils.getString("minimap.waypoints.sortbydistance");
      }

      this.options.getClass();
      if (var1 == 1) {
         this.buttonTeleport.displayString = var3 + " " + I18nUtils.getString("minimap.waypoints.sortbycreated") + " " + var3;
      } else {
         this.buttonTeleport.displayString = I18nUtils.getString("minimap.waypoints.sortbycreated");
      }

      this.options.getClass();
      if (var1 == 4) {
         this.buttonSortCreated.displayString = var3 + " " + I18nUtils.getString("minimap.waypoints.sortbycolor") + " " + var3;
      } else {
         this.buttonSortCreated.displayString = I18nUtils.getString("minimap.waypoints.sortbycolor");
      }
   }

   @Override
   public void actionPerformed(GuiButton par1GuiButton) {
      if (par1GuiButton.enabled) {
         if (par1GuiButton.id > 0) {
            this.options.setSort(par1GuiButton.id);
            this.changedSort = true;
            this.sort();
         }

         if (par1GuiButton.id == -1 && !this.selectedWaypoint.inWorld) {
            this.editWaypoint(this.selectedWaypoint);
         }

         if (par1GuiButton.id == -2) {
            String var2 = this.selectedWaypoint.name;
            if (var2 != null && !this.selectedWaypoint.inWorld) {
               this.deleteClicked = true;
               String var3 = I18nUtils.getString("minimap.waypoints.deleteconfirm");
               String var4 = "'" + var2 + "' " + I18nUtils.getString("selectServer.deleteWarning");
               String var5 = I18nUtils.getString("selectServer.deleteButton");
               String var6 = I18nUtils.getString("gui.cancel");
               GuiYesNo var7 = new GuiYesNo(this, var3, var4, var5, var6, this.waypointManager.getWaypoints().indexOf(this.selectedWaypoint));
               this.getMinecraft().displayGuiScreen(var7);
            }
         }

         if (par1GuiButton.id == -3) {
            if (this.options.game.isJava64bit()) {
               this.options.game.thePlayer.sendChatMessage("/ztp " + this.selectedWaypoint.name);
               this.getMinecraft().displayGuiScreen((GuiScreen)null);
            } else {
               if (this.selectedWaypoint.getY() > 0) {
                  this.options
                     .game
                     .thePlayer
                     .sendChatMessage(
                        "/tp "
                           + this.options.game.thePlayer.getCommandSenderName()
                           + " "
                           + this.selectedWaypoint.getZ()
                           + " "
                           + this.selectedWaypoint.getY()
                           + " "
                           + this.selectedWaypoint.getX()
                     );
                  this.options
                     .game
                     .thePlayer
                     .sendChatMessage("/tppos " + this.selectedWaypoint.getZ() + " " + this.selectedWaypoint.getY() + " " + this.selectedWaypoint.getX());
               } else {
                  this.options
                     .game
                     .thePlayer
                     .sendChatMessage(
                        "/tp "
                           + this.options.game.thePlayer.getCommandSenderName()
                           + " "
                           + this.selectedWaypoint.getZ()
                           + " "
                           + (this.options.game.thePlayer.dimension != -1 ? "128" : "64")
                           + " "
                           + this.selectedWaypoint.getX()
                     );
                  this.options
                     .game
                     .thePlayer
                     .sendChatMessage(
                        "/tppos "
                           + this.selectedWaypoint.getZ()
                           + " "
                           + (this.options.game.thePlayer.dimension != -1 ? "256" : "64")
                           + " "
                           + this.selectedWaypoint.getX()
                     );
               }

               this.getMinecraft().displayGuiScreen((GuiScreen)null);
            }
         }

         if (par1GuiButton.id == -4) {
            this.addWaypoint();
         }

         if (par1GuiButton.id == -5) {
            this.getMinecraft().displayGuiScreen(new GuiWaypointsOptions(this, this.options));
         }

         if (par1GuiButton.id == 65336) {
            this.getMinecraft().displayGuiScreen(this.parentScreen);
         }
      }
   }

   @Override
   public void confirmClicked(boolean par1, int par2) {
      if (this.deleteClicked) {
         this.deleteClicked = false;
         if (par1) {
            this.waypointManager.deleteWaypoint(this.selectedWaypoint);
            this.selectedWaypoint = null;
         }

         this.getMinecraft().displayGuiScreen(this);
      }

      if (this.editClicked) {
         this.editClicked = false;
         if (par1) {
            this.waypointManager.saveWaypoints();
         }

         this.getMinecraft().displayGuiScreen(this);
      }

      if (this.addClicked) {
         this.addClicked = false;
         if (par1) {
            this.waypointManager.addWaypoint(this.newWaypoint);
            this.setSelectedWaypoint(this.newWaypoint);
         }

         this.getMinecraft().displayGuiScreen(this);
      }
   }

   public void setSelectedWaypoint(Waypoint waypoint) {
      this.selectedWaypoint = waypoint;
      boolean var2 = this.selectedWaypoint != null && !waypoint.inWorld;
      this.buttonTeleport2.enabled = var2;
      this.buttonEdit.enabled = var2;
      this.buttonDelete.enabled = var2 && this.canTeleport();
   }

   public void editWaypoint(Waypoint waypoint) {
      this.editClicked = true;
      this.getMinecraft().displayGuiScreen(new GuiScreenAddWaypoint(this.master, this, waypoint, true));
   }

   public void addWaypoint() {
      this.addClicked = true;
      float var1;
      float var2;
      float var3;
      if (this.waypointManager.getWaypoints().size() == 0) {
         var1 = 0.0F;
         var2 = 1.0F;
         var3 = 0.0F;
      } else {
         var1 = this.generator.nextFloat();
         var2 = this.generator.nextFloat();
         var3 = this.generator.nextFloat();
      }

      TreeSet var4 = new TreeSet();
      var4.add(this.options.game.thePlayer.dimension);
      this.newWaypoint = new Waypoint(
         "",
         this.options.game.thePlayer.dimension != -1 ? GameVariableAccessShim.xCoord() : GameVariableAccessShim.xCoord() * 8,
         this.options.game.thePlayer.dimension != -1 ? GameVariableAccessShim.zCoord() : GameVariableAccessShim.zCoord() * 8,
         GameVariableAccessShim.yCoord() - 1,
         true,
         var1,
         var2,
         var3,
         "",
         this.master.getWaypointManager().getCurrentSubworldDescriptor(),
         var4
      );
      this.newWaypoint.string = CheatBreaker.getInstance().getNetHandler().getWorld();
      this.getMinecraft().displayGuiScreen(new GuiScreenAddWaypoint(this.master, this, this.newWaypoint, false));
   }

   public void toggleWaypointVisibility() {
      this.selectedWaypoint.enabled = !this.selectedWaypoint.enabled;
      this.waypointManager.saveWaypoints();
      if (!this.selectedWaypoint.inWorld && this.selectedWaypoint.field_778) {
         CheatBreaker.getInstance().getNetHandler().sendPacketToQueue(new PacketRemoveWaypoint(this.selectedWaypoint.name, this.selectedWaypoint.string));
         CheatBreaker.getInstance()
            .getNetHandler()
            .sendPacketToQueue(
               new PacketAddWaypoint(
                  this.selectedWaypoint.name,
                  this.selectedWaypoint.string,
                  new Color(this.selectedWaypoint.red, this.selectedWaypoint.green, this.selectedWaypoint.blue).getRGB(),
                  this.selectedWaypoint.z,
                  this.selectedWaypoint.x,
                  this.selectedWaypoint.y,
                  false,
                  this.selectedWaypoint.enabled
               )
            );
      }
   }

   @Override
   public void drawScreen(int par1, int par2, float par3) {
      super.drawMap();
      this.tooltip = null;
      this.waypointList.drawScreen(par1, par2, par3);
      this.drawCenteredString(this.getFontRenderer(), this.screenTitle, this.getWidth() / 2, 20, 16777215);
      super.drawScreen(par1, par2, par3);
      if (this.tooltip != null) {
         this.drawTooltip(this.tooltip, par1, par2);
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

   public static String setTooltip(GuiWaypoints par0GuiWaypoints, String par1Str) {
      return par0GuiWaypoints.tooltip = par1Str;
   }

   public boolean canTeleport() {
      boolean var1 = this.options.game.isJava64bit();
      return var1 ? MinecraftServer.getServer().worldServers[0].getWorldInfo().areCommandsAllowed() : true;
   }

   public static GuiButton getButtonTeleport(GuiWaypoints par0GuiWaypoints) {
      return par0GuiWaypoints.buttonTeleport2;
   }

   public static GuiButton getButtonEdit(GuiWaypoints par0GuiWaypoints) {
      return par0GuiWaypoints.buttonEdit;
   }

   public static GuiButton getButtonDelete(GuiWaypoints par0GuiWaypoints) {
      return par0GuiWaypoints.buttonDelete;
   }

   @Override
   public void t_() {
      if (this.changedSort) {
         super.t_();
      }
   }
}
