package com.thevoxelbox.voxelmap;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.nethandler.shared.PacketAddWaypoint;
import com.cheatbreaker.client.nethandler.shared.PacketRemoveWaypoint;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.interfaces.IWaypointManager;
import com.thevoxelbox.voxelmap.util.ChatUtils;
import com.thevoxelbox.voxelmap.util.EntityWaypointContainer;
import com.thevoxelbox.voxelmap.util.FilesystemUtils;
import com.thevoxelbox.voxelmap.util.GameVariableAccessShim;
import com.thevoxelbox.voxelmap.util.Waypoint;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumChatFormatting;

public class WaypointManager implements IWaypointManager {
   public IVoxelMap master;
   public MapSettingsManager options = null;
   private ArrayList<Waypoint> wayPts = new ArrayList<>();
   private ArrayList<Waypoint> old2dWayPts = new ArrayList<>();
   private ArrayList<Waypoint> updatedPts;
   private String currentSubWorldName = "";
   private String currentSubWorldHash = "";
   private String currentSubWorldDescriptor = "";
   private EntityWaypointContainer entityWaypointContainer = null;
   private File settingsFile;
   private Object lock = new Object();

   public WaypointManager(IVoxelMap master) {
      this.master = master;
      this.options = master.getMapOptions();
   }

   public boolean method_487(String var1, int var2) {
      boolean var3 = true;

      for (Waypoint var5 : (Iterable<Waypoint>)(Iterable)this.getWaypoints()) {
         if (var5.name.equalsIgnoreCase(var1) && var5.dimensions.contains(var2)) {
            var3 = false;
         }
      }

      return var3;
   }

   @Override
   public ArrayList getWaypoints() {
      return this.wayPts;
   }

   @Override
   public void handleDeath() {
      TreeSet var1 = new TreeSet();

      for (Waypoint var3 : this.wayPts) {
         if (var3.name.equals("Latest Death")) {
            var3.name = "Previous Death";
         }

         if (var3.name.startsWith("Previous Death")) {
            if (this.options.sort > 1) {
               int var4 = 0;

               try {
                  if (var3.name.length() > 15) {
                     var4 = Integer.parseInt(var3.name.substring(15));
                  }
               } catch (Exception var6) {
                  var4 = 0;
               }

               var3.red = var3.red - (var3.red - 4.3076925F * 0.116071425F) / (float)8;
               var3.green = var3.green - (var3.green - 0.5625F * 0.8888889F) / (float)8;
               var3.blue = var3.blue - (var3.blue - 1.1123595F * 0.44949496F) / (float)8;
               var3.name = "Previous Death " + (var4 + 1);
            } else {
               var1.add(this.wayPts.indexOf(var3));
            }
         }
      }

      if (this.options.sort < 2 && var1.size() > 0) {
         for (Integer var11 : (Iterable<Integer>)(Iterable)var1.descendingSet()) {
            this.deleteWaypoint(var11);
         }
      }

      if (this.options.sort > 0) {
         EntityClientPlayerMP var8 = Minecraft.getMinecraft().thePlayer;
         TreeSet var10 = new TreeSet();
         var10.add(Minecraft.getMinecraft().thePlayer.dimension);
         this.addWaypoint(
            new Waypoint(
               "Latest Death",
               var8.dimension != -1 ? GameVariableAccessShim.xCoord() : GameVariableAccessShim.xCoord() * 8,
               var8.dimension != -1 ? GameVariableAccessShim.zCoord() : GameVariableAccessShim.zCoord() * 8,
               GameVariableAccessShim.yCoord() - 1,
               true,
               1.0F,
               1.0F,
               1.0F,
               "skull",
               this.currentSubWorldName,
               var10
            )
         );
      }
   }

   @Override
   public void newWorld(int dimension) {
      synchronized (this.lock) {
         for (Waypoint var4 : this.wayPts) {
            if (var4.dimensions.size() != 0 && !var4.dimensions.contains(dimension)) {
               var4.field_781 = false;
            } else {
               var4.field_781 = true;
            }
         }

         this.injectWaypointEntity();
      }
   }

   public void newSubWorldDescriptor(String descriptor) {
      this.currentSubWorldDescriptor = descriptor;
      synchronized (this.lock) {
         String var2 = this.method_483(descriptor);

         for (Waypoint var5 : this.wayPts) {
            if (var2 != "" && var5.world != "" && !var2.equals(var5.world)) {
               var5.inDimension = false;
            } else {
               var5.inDimension = true;
            }
         }
      }
   }

   @Override
   public void newSubWorldName(String name) {
      this.currentSubWorldName = name;
      this.newSubWorldDescriptor(this.currentSubWorldName);
   }

   @Override
   public void newSubWorldHash(String hash) {
      this.currentSubWorldHash = hash;
      if (this.currentSubWorldName.equals("")) {
         this.newSubWorldDescriptor(this.currentSubWorldHash);
      }
   }

   @Override
   public String getCurrentSubworldDescriptor() {
      return this.currentSubWorldDescriptor;
   }

   @Override
   public void saveWaypoints() {
      String var1 = this.master.getMap().getCurrentWorldName();
      if (var1.endsWith(":25565")) {
         int var2 = var1.lastIndexOf(":");
         if (var2 != -1) {
            var1 = var1.substring(0, var2);
         }
      }

      var1 = this.scrubFileName(var1);
      File var6 = FilesystemUtils.getAppDir("minecraft", true).getAbsoluteFile();
      File var3 = Minecraft.getMinecraft().mcDataDir.getAbsoluteFile();
      if (!var6.equals(var3)) {
         String var4 = "";
         if (Minecraft.getMinecraft().isJava64bit()) {
            var4 = var3.getName();
            if ((var4.equalsIgnoreCase("minecraft") || var4.equalsIgnoreCase(".")) && var3.getParentFile() != null) {
               var4 = var3.getParentFile().getName();
            }

            var4 = "~" + var4;
         }

         this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/VoxelMods/voxelMap", true), var1 + var4 + ".points");
         this.saveWaypointsTo(this.settingsFile);
         var6 = new File(Minecraft.getMinecraft().mcDataDir, "/mods/VoxelMods/voxelMap/");
         if (!var6.exists()) {
            var6.mkdirs();
         }

         this.settingsFile = new File(Minecraft.getMinecraft().mcDataDir, "/mods/VoxelMods/voxelMap/" + var1 + ".points");
         this.saveWaypointsTo(this.settingsFile);
      } else {
         this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/VoxelMods/voxelMap", true), var1 + ".points");
         this.saveWaypointsTo(this.settingsFile);
      }
   }

   public void saveWaypointsTo(File settingsFile) {
      try {
         PrintWriter var2 = new PrintWriter(new FileWriter(settingsFile));
         Date var3 = new Date();
         String var4 = new SimpleDateFormat("yyyyMMddHHmm").format(var3);
         var2.println("filetimestamp:" + var4);

         for (Waypoint var6 : this.wayPts) {
            if (!var6.field_778 && !var6.field_780 && !var6.isAutomated && !var6.name.startsWith("^")) {
               String var7 = "";

               for (Integer var9 : var6.dimensions) {
                  var7 = var7 + "" + var9 + "#";
               }

               if (var7.equals("")) {
                  var7 = "-1#0#";
               }

               var2.println(
                  "name:"
                     + this.method_483(var6.name)
                     + ",sworld:"
                     + var6.string
                     + ",x:"
                     + var6.z
                     + ",z:"
                     + var6.y
                     + ",y:"
                     + var6.x
                     + ",enabled:"
                     + Boolean.toString(var6.enabled)
                     + ",red:"
                     + var6.red
                     + ",green:"
                     + var6.green
                     + ",blue:"
                     + var6.blue
                     + ",suffix:"
                     + var6.imageSuffix
                     + ",world:"
                     + this.method_483(var6.world)
                     + ",dimensions:"
                     + var7
               );
            }
         }

         var2.close();
      } catch (Exception var10) {
         ChatUtils.chatInfo(EnumChatFormatting.YELLOW + "Error Saving Waypoints");
      }
   }

   public String method_483(String var1) {
      var1 = var1.replace(":", "~colon~");
      return var1.replace(",", "~comma~");
   }

   private String method_484(String var1) {
      var1 = var1.replace("~colon~", ":");
      return var1.replace("~comma~", ",");
   }

   public String scrubFileName(String input) {
      input = input.replace("<", "~less~");
      input = input.replace(">", "~greater~");
      input = input.replace(":", "~colon~");
      input = input.replace("\"", "~quote~");
      input = input.replace("/", "~slash~");
      input = input.replace("\\", "~backslash~");
      input = input.replace("|", "~pipe~");
      input = input.replace("?", "~question~");
      return input.replace("*", "~star~");
   }

   @Override
   public void loadWaypoints() {
      synchronized (this.lock) {
         boolean var2 = false;
         this.wayPts = new ArrayList<>();
         String var3 = this.master.getMap().getCurrentWorldName();
         if (var3.endsWith(":25565")) {
            int var4 = var3.lastIndexOf(":");
            if (var4 != -1) {
               var3 = var3.substring(0, var4);
            }
         }

         var3 = this.scrubFileName(var3);
         String var12 = this.scrubFileName(this.master.getMap().getCurrentWorldName());
         String var5 = this.master.getMap().getCurrentWorldName();
         int var6 = var5.lastIndexOf(":");
         if (var6 != -1) {
            var5 = var5.substring(0, var6);
         }

         var5 = this.scrubFileName(var5);
         String var7 = this.scrubFileName(var5 + "~colon~25565");
         var2 = this.loadWaypointsExtensible(var3);
         if (!var2) {
            var2 = this.loadOldWaypoints(var5, var7, var12);
         }

         if (!var2) {
            var2 = this.findReiWaypoints(var5);
         }

         if (!var2) {
            ChatUtils.chatInfo("§ENo waypoints exist for this world/server.");
         } else {
            this.populateOld2dWaypoints();
         }
      }

      this.newSubWorldDescriptor(this.currentSubWorldDescriptor);
   }

   private boolean loadWaypointsExtensible(String worldNameStandard) {
      File var2 = FilesystemUtils.getAppDir("minecraft", false).getAbsoluteFile();
      File var3 = Minecraft.getMinecraft().mcDataDir.getAbsoluteFile();
      if (!var2.equals(var3)) {
         long var4 = -1L;
         long var6 = -1L;
         String var8 = "";
         if (Minecraft.getMinecraft().isJava64bit()) {
            var8 = var3.getName();
            if ((var8.equalsIgnoreCase("minecraft") || var8.equalsIgnoreCase(".")) && var3.getParentFile() != null) {
               var8 = var3.getParentFile().getName();
            }

            var8 = "~" + var8;
         }

         File var9 = new File(Minecraft.getMinecraft().mcDataDir, "/mods/VoxelMods/voxelMap/" + worldNameStandard + ".points");
         var6 = this.getDateFromSave(var9);
         File var10 = new File(FilesystemUtils.getAppDir("minecraft/mods/VoxelMods/voxelMap", false), worldNameStandard + var8 + ".points");
         if (!var10.exists() && !var9.exists()) {
            var10 = new File(FilesystemUtils.getAppDir("minecraft/mods/VoxelMods/voxelMap", false), worldNameStandard + ".points");
         }

         var4 = this.getDateFromSave(var10);
         if (!var10.exists() && !var9.exists()) {
            return false;
         }

         if (!var10.exists()) {
            this.settingsFile = var9;
         } else if (!var9.exists()) {
            this.settingsFile = var10;
         } else {
            this.settingsFile = var4 > var6 ? var10 : var9;
         }
      } else {
         this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/VoxelMods/voxelMap", false), worldNameStandard + ".points");
      }

      if (this.settingsFile.exists()) {
         try {
            BufferedReader var27 = new BufferedReader(new FileReader(this.settingsFile));

            String var5;
            while ((var5 = var27.readLine()) != null) {
               if (!var5.startsWith("filetimestamp")) {
                  String[] var29 = var5.split(",");
                  String var7 = "";
                  String var31 = "";
                  int var32 = 0;
                  int var33 = 0;
                  int var11 = -1;
                  boolean var12 = false;
                  float var13 = 0.84782606F * 0.5897436F;
                  float var14 = 0.0F;
                  float var15 = 0.0F;
                  String var16 = "";
                  String var17 = "";
                  TreeSet var18 = new TreeSet();

                  for (int var19 = 0; var19 < var29.length; var19++) {
                     String[] var20 = var29[var19].split(":");
                     if (var20.length == 2) {
                        String var21 = var20[0];
                        String var22 = var20[1];
                        if (var21.equals("name")) {
                           var7 = this.method_484(var22);
                        } else if (var21.equals("sworld")) {
                           var31 = this.method_484(var22);
                        } else if (var21.equals("x")) {
                           var32 = Integer.parseInt(var22);
                        } else if (var21.equals("z")) {
                           var33 = Integer.parseInt(var22);
                        } else if (var21.equals("y")) {
                           var11 = Integer.parseInt(var22);
                        } else if (var21.equals("enabled")) {
                           var12 = Boolean.parseBoolean(var22);
                        } else if (var21.equals("red")) {
                           var13 = Float.parseFloat(var22);
                        } else if (var21.equals("green")) {
                           var14 = Float.parseFloat(var22);
                        } else if (var21.equals("blue")) {
                           var15 = Float.parseFloat(var22);
                        } else if (var21.equals("suffix")) {
                           var16 = var22;
                        } else if (var21.equals("world")) {
                           var17 = this.method_484(var22);
                        } else if (var21.equals("dimensions")) {
                           String[] var23 = var22.split("#");

                           for (int var24 = 0; var24 < var23.length; var24++) {
                              var18.add(Integer.parseInt(var23[var24]));
                           }

                           if (var18.size() == 0) {
                              var18.add(0);
                              var18.add(-1);
                           }
                        }
                     }
                  }

                  if (!var7.equals("")) {
                     this.method_488(var7, var31, var32, var33, var11, var12, var13, var14, var15, var16, var17, var18);
                  }
               }
            }

            var27.close();
            return true;
         } catch (Exception var25) {
            ChatUtils.chatInfo(EnumChatFormatting.YELLOW + "Error Loading Waypoints");
            System.err.println("waypoint load error: " + var25.getLocalizedMessage());
            return false;
         }
      } else {
         return false;
      }
   }

   private long getDateFromSave(File settingsFile) {
      if (settingsFile.exists()) {
         try {
            BufferedReader var2 = new BufferedReader(new FileReader(settingsFile));
            String var3 = var2.readLine();
            String[] var4 = var3.split(":");
            var2.close();
            if (var4[0].equals("filetimestamp")) {
               return Long.parseLong(var4[1]);
            }
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }

      return -1L;
   }

   private boolean loadOldWaypoints(String worldNameWithPort, String worldNameWithDefaultPort, String worldNameWithoutPort) {
      try {
         this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/zan", false), worldNameWithPort + ".points");
         if (!this.settingsFile.exists()) {
            this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/zan", false), worldNameWithDefaultPort + ".points");
         }

         if (!this.settingsFile.exists()) {
            this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/zan", false), worldNameWithoutPort + ".points");
         }

         if (!this.settingsFile.exists()) {
            this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft", false), worldNameWithoutPort + ".points");
         }

         if (!this.settingsFile.exists()) {
            return false;
         } else {
            TreeSet var4 = new TreeSet();
            var4.add(-1);
            var4.add(0);
            BufferedReader var5 = new BufferedReader(new FileReader(this.settingsFile));

            String var6;
            while ((var6 = var5.readLine()) != null) {
               String[] var7 = var6.split(":");
               if (var7.length == 4) {
                  this.method_488(
                     var7[0], "", Integer.parseInt(var7[1]), Integer.parseInt(var7[2]), -1, Boolean.parseBoolean(var7[3]), 0.0F, 1.0F, 0.0F, "", "", var4
                  );
               } else if (var7.length == 7) {
                  this.method_488(
                     var7[0],
                     "",
                     Integer.parseInt(var7[1]),
                     Integer.parseInt(var7[2]),
                     -1,
                     Boolean.parseBoolean(var7[3]),
                     Float.parseFloat(var7[4]),
                     Float.parseFloat(var7[5]),
                     Float.parseFloat(var7[6]),
                     "",
                     "",
                     var4
                  );
               } else if (var7.length == 8) {
                  if (!var7[3].contains("true") && !var7[3].contains("false")) {
                     this.method_488(
                        var7[0],
                        "",
                        Integer.parseInt(var7[1]),
                        Integer.parseInt(var7[2]),
                        Integer.parseInt(var7[3]),
                        Boolean.parseBoolean(var7[4]),
                        Float.parseFloat(var7[5]),
                        Float.parseFloat(var7[6]),
                        Float.parseFloat(var7[7]),
                        "",
                        "",
                        var4
                     );
                  } else {
                     this.method_488(
                        var7[0],
                        "",
                        Integer.parseInt(var7[1]),
                        Integer.parseInt(var7[2]),
                        -1,
                        Boolean.parseBoolean(var7[3]),
                        Float.parseFloat(var7[4]),
                        Float.parseFloat(var7[5]),
                        Float.parseFloat(var7[6]),
                        var7[7],
                        "",
                        var4
                     );
                  }
               } else if (var7.length == 9) {
                  this.method_488(
                     var7[0],
                     "",
                     Integer.parseInt(var7[1]),
                     Integer.parseInt(var7[2]),
                     Integer.parseInt(var7[3]),
                     Boolean.parseBoolean(var7[4]),
                     Float.parseFloat(var7[5]),
                     Float.parseFloat(var7[6]),
                     Float.parseFloat(var7[7]),
                     var7[8],
                     "",
                     var4
                  );
               }
            }

            var5.close();
            return true;
         }
      } catch (Exception var8) {
         ChatUtils.chatInfo(EnumChatFormatting.YELLOW + "Error Loading Waypoints");
         System.err.println("waypoint load error: " + var8.getLocalizedMessage());
         return false;
      }
   }

   private boolean findReiWaypoints(String worldNameWithoutPort) {
      boolean var2 = false;
      this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/rei_minimap", false), worldNameWithoutPort + ".points");
      if (!this.settingsFile.exists()) {
         this.settingsFile = new File(Minecraft.getMinecraft().mcDataDir, "/mods/rei_minimap/" + worldNameWithoutPort + ".points");
      }

      if (this.settingsFile.exists()) {
         this.loadReiWaypoints(this.settingsFile, 0);
         var2 = true;
      } else {
         for (int var3 = -25; var3 < 25; var3++) {
            this.settingsFile = new File(FilesystemUtils.getAppDir("minecraft/mods/rei_minimap", false), worldNameWithoutPort + ".DIM" + var3 + ".points");
            if (!this.settingsFile.exists()) {
               this.settingsFile = new File(Minecraft.getMinecraft().mcDataDir, "/mods/rei_minimap/" + worldNameWithoutPort + ".DIM" + var3 + ".points");
            }

            if (this.settingsFile.exists()) {
               var2 = true;
               this.loadReiWaypoints(this.settingsFile, var3);
            }
         }
      }

      return var2;
   }

   private void loadReiWaypoints(File settingsFile, int dimension) {
      try {
         if (settingsFile.exists()) {
            TreeSet var3 = new TreeSet();
            var3.add(dimension);
            BufferedReader var4 = new BufferedReader(new FileReader(settingsFile));

            String var5;
            while ((var5 = var4.readLine()) != null) {
               String[] var6 = var5.split(":");
               if (var6.length == 6) {
                  int var7 = Integer.parseInt(var6[5], 16);
                  float var8 = (float)(var7 >> 16 & 0xFF) / (float)255;
                  float var9 = (float)(var7 >> 8 & 0xFF) / (float)255;
                  float var10 = (float)(var7 >> 0 & 0xFF) / (float)255;
                  int var11 = Integer.parseInt(var6[1]);
                  int var12 = Integer.parseInt(var6[3]);
                  if (dimension == -1) {
                     var11 *= 8;
                     var12 *= 8;
                  }

                  this.method_488(var6[0], "", var11, var12, Integer.parseInt(var6[2]), Boolean.parseBoolean(var6[4]), var8, var9, var10, "", "", var3);
               }
            }

            var4.close();
         }
      } catch (Exception var13) {
         ChatUtils.chatInfo(EnumChatFormatting.YELLOW + "Error Loading Old Rei Waypoints");
         System.err.println("waypoint load error: " + var13.getLocalizedMessage());
      }
   }

   public void method_488(
      String var1, String var2, int var3, int var4, int var5, boolean var6, float var7, float var8, float var9, String var10, String var11, TreeSet var12
   ) {
      Waypoint var13 = new Waypoint(var1, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
      var13.string = var2;
      this.wayPts.add(var13);
   }

   public void populateOld2dWaypoints() {
      this.old2dWayPts = new ArrayList<>();

      for (Waypoint var2 : this.wayPts) {
         if (var2.getY() <= 0) {
            this.old2dWayPts.add(var2);
         }
      }
   }

   @Override
   public void check2dWaypoints() {
      if (Minecraft.getMinecraft().thePlayer.dimension == 0 && this.old2dWayPts.size() > 0) {
         this.updatedPts = new ArrayList<>();

         for (Waypoint var2 : this.old2dWayPts) {
            if (Math.abs(var2.getZ() - GameVariableAccessShim.xCoord()) < 400
               && Math.abs(var2.getX() - GameVariableAccessShim.zCoord()) < 400
               && Minecraft.getMinecraft().thePlayer.worldObj.getChunkFromBlockCoords(var2.getZ(), var2.getX()).isChunkLoaded) {
               var2.setY(Minecraft.getMinecraft().thePlayer.worldObj.getHeightValue(var2.getZ(), var2.getX()));
               this.updatedPts.add(var2);
               this.saveWaypoints();
            }
         }

         this.old2dWayPts.removeAll(this.updatedPts);
         System.out.println("remaining old 2d waypoints: " + this.old2dWayPts.size());
      }
   }

   private void deleteWaypoint(int i) {
      Waypoint var2 = this.wayPts.get(i);
      this.old2dWayPts.remove(this.wayPts.get(i));
      this.entityWaypointContainer.removeWaypoint(this.wayPts.get(i));
      this.wayPts.remove(i);
      this.saveWaypoints();
      if (var2.isAutomated) {
         CheatBreaker.getInstance().getNetHandler().sendPacketToQueue(new PacketRemoveWaypoint(var2.name, var2.string));
      }
   }

   @Override
   public void deleteWaypoint(Waypoint point) {
      this.old2dWayPts.remove(point);
      this.entityWaypointContainer.removeWaypoint(point);
      this.wayPts.remove(point);
      this.saveWaypoints();
      if (point.isAutomated) {
         CheatBreaker.getInstance().getNetHandler().sendPacketToQueue(new PacketRemoveWaypoint(point.name, point.string));
      }
   }

   @Override
   public void addWaypoint(Waypoint newWaypoint) {
      if (!newWaypoint.isAutomated && CheatBreaker.getInstance().getNetHandler().isVoiceChatEnabled()) {
         CheatBreaker.getInstance()
            .getNetHandler()
            .sendPacketToQueue(
               new PacketAddWaypoint(
                  newWaypoint.name,
                  newWaypoint.string,
                  new Color(newWaypoint.red, newWaypoint.green, newWaypoint.blue, 1.0F).getRGB(),
                  newWaypoint.z,
                  newWaypoint.x,
                  newWaypoint.y,
                  false,
                  newWaypoint.enabled
               )
            );
      } else {
         this.wayPts.add(newWaypoint);
         this.entityWaypointContainer.addWaypoint(newWaypoint);
         this.saveWaypoints();
      }
   }

   private void purgeWaypointEntity() {
      List var1 = Minecraft.getMinecraft().theWorld.getLoadedEntityList();

      for (int var2 = 0; var2 < var1.size(); var2++) {
         Entity var3 = (Entity)var1.get(var2);
         if (var3 instanceof EntityWaypointContainer) {
            var3.setDead();
         }
      }
   }

   public void injectWaypointEntity() {
      this.entityWaypointContainer = new EntityWaypointContainer(Minecraft.getMinecraft().theWorld);

      for (Waypoint var2 : this.wayPts) {
         this.entityWaypointContainer.addWaypoint(var2);
      }

      Minecraft.getMinecraft().theWorld.spawnEntityInWorld(this.entityWaypointContainer);
   }

   @Override
   public void moveWaypointEntityToBack() {
      List var1 = Minecraft.getMinecraft().theWorld.getLoadedEntityList();
      synchronized (var1) {
         int var3 = var1.indexOf(this.entityWaypointContainer);
         if (var3 == -1) {
            this.purgeWaypointEntity();
            this.injectWaypointEntity();
         } else {
            if (var3 != var1.size() - 1) {
               Collections.swap(var1, var3, var1.size() - 1);
            }
         }
      }
   }

   public ArrayList getWayPts() {
      return this.wayPts;
   }

   public ArrayList getOld2dWayPts() {
      return this.old2dWayPts;
   }

   public EntityWaypointContainer getEntityWaypointContainer() {
      return this.entityWaypointContainer;
   }
}
