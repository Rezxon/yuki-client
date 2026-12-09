package com.cheatbreaker.client.config;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.staff.StaffModule;
import com.cheatbreaker.client.ui.element.type.ColorPickerColorElement;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.dash.Station;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

public class ConfigManager {
   private File file;
   private File file2;
   private File file3;
   private File file4;
   private final CheatBreaker cb;

   public ConfigManager() {
      this.cb = ClientRef.cb;
      this.file = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client");
      this.file2 = new File(this.file + File.separator + "global.cfg");
      this.file3 = new File(this.file + File.separator + "mutes.cfg");
      this.file4 = new File(this.file + File.separator + "default.cfg");
   }

   public void write() {
      try {
         if (this.createRequiredFiles()) {
            if (this.cb.getModuleManager() != null && this.cb.getModuleManager().minmap != null && this.cb.getModuleManager().minmap.getVoxelMap() != null) {
               this.cb.getModuleManager().minmap.getVoxelMap().getMapOptions().saveAll();
            }
            this.writeGlobalConfig(this.file2);
            this.method_637(this.file3);
            if (this.cb.activeProfile == null) {
               if (this.cb.profiles == null || this.cb.profiles.isEmpty()) {
                  this.cb.profiles = new ArrayList<>();
                  this.cb.profiles.add(new Profile("default", true));
               }
               this.cb.activeProfile = this.cb.profiles.get(0);
            }
            this.writeProfile(this.cb.activeProfile.getName());
         }
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   public void read() {
      try {
         if (this.createRequiredFiles()) {
            this.readGlobalConfig(this.file2);
            this.method_638(this.file3);
            if (this.cb.profiles == null || this.cb.profiles.isEmpty()) {
               this.cb.profiles = new ArrayList<>();
               this.cb.profiles.add(new Profile("default", true));
            }
            if (this.cb.activeProfile == null) {
               this.cb.activeProfile = this.cb.profiles.get(0);
            } else {
               this.readProfile(this.cb.activeProfile.getName());
            }

            if (this.cb.getModuleManager() != null && this.cb.getModuleManager().minmap != null && this.cb.getModuleManager().minmap.getVoxelMap() != null) {
               this.cb.getModuleManager().minmap.getVoxelMap().getMapOptions().loadAll();
            }
         }
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   private boolean createRequiredFiles() throws IOException {
      return (this.file.exists() || this.file.mkdirs())
         && (this.file4.exists() || this.file4.createNewFile())
         && (this.file2.exists() || this.file2.createNewFile());
   }

   public void readProfile(String name) {
      if (name.equalsIgnoreCase("default")) {
         if (this.cb.profiles == null || this.cb.profiles.isEmpty()) {
            this.cb.profiles = new ArrayList<>();
            this.cb.profiles.add(new Profile("default", true));
         }
         this.cb.activeProfile = this.cb.profiles.get(0);

         for (AbstractModule var3 : this.cb.getModuleManager().modules) {
            var3.setState(var3.defaultRenderHud);
            var3.setAnchor(var3.defaultGuiAnchor);
            var3.setTranslations(var3.height, var3.field_3);
            var3.setRenderHud(var3.staffModule);

            for (int var4 = 0; var4 < var3.getSettingsList().size(); var4++) {
               try {
                  var3.getSettingsList().get(var4).setValue(var3.getDefaultSettingsValues().get(var4), false);
               } catch (Exception var20) {
                  var20.printStackTrace();
               }
            }
         }
      } else {
         File var25 = new File(this.file + File.separator + "profiles");
         File var26;
         if (!var25.exists() && !var25.mkdirs()) {
            var26 = null;
         } else {
            var26 = new File(var25 + File.separator + name + ".cfg");
         }

         if (!var26.exists()) {
            this.writeProfile(name);
         } else {
            ArrayList var27 = new ArrayList();
            var27.addAll(this.cb.getModuleManager().modules);
            var27.addAll(this.cb.getModuleManager().staffModules);

            try {
               BufferedReader var5 = new BufferedReader(new FileReader(var26));
               AbstractModule var6 = null;

               String var7;
               label228:
               while ((var7 = var5.readLine()) != null) {
                  try {
                     if (!var7.startsWith("#") && var7.length() != 0) {
                        if (var7.startsWith("[")) {
                           for (AbstractModule var31 : (Iterable<AbstractModule>)(Iterable)var27) {
                              if (("[" + var31.getName() + "]").equalsIgnoreCase(var7)) {
                                 var6 = var31;
                                 break;
                              }
                           }
                        } else if (var6 != null) {
                           if (var7.startsWith("-")) {
                              String[] var28 = var7.replaceFirst("-", "").split("=", 2);
                              if (var28.length == 2) {
                                 try {
                                    String var32 = var28[0];
                                    switch (var32) {
                                       case "State":
                                          if (!var6.isStaffEnabledModule()) {
                                             var6.setState(Boolean.parseBoolean(var28[1]));
                                          }
                                          break;
                                       case "RenderHUD":
                                          var6.setRenderHud(Boolean.parseBoolean(var28[1]));
                                          break;
                                       case "Position":
                                          if (var6.getGuiAnchor() != null) {
                                             for (CBGuiAnchor var14 : CBGuiAnchor.values()) {
                                                if (var14.getLabel().toLowerCase().equalsIgnoreCase(var28[1].toLowerCase())) {
                                                   var6.setAnchor(var14);
                                                   break;
                                                }
                                             }
                                          }
                                          break;
                                       case "xTranslation":
                                          var6.method_206(Float.parseFloat(var28[1]));
                                          break;
                                       case "yTranslation":
                                          var6.method_207(Float.parseFloat(var28[1]));
                                    }
                                 } catch (Exception var21) {
                                    var21.printStackTrace();
                                 }
                              }
                           } else {
                              String[] var8 = var7.split("=", 2);
                              if (var8.length == 2) {
                                 for (Setting var11 : var6.getSettingsList()) {
                                    if (!var11.getLabel().equalsIgnoreCase("label") && var11.getLabel().toLowerCase().equalsIgnoreCase(var8[0].toLowerCase())) {
                                       try {
                                          switch (ConfigManager$1.$SwitchMap$com$cheatbreaker$client$config$Setting$Type[var11.getType().ordinal()]) {
                                             case 1:
                                                var11.setValue(Boolean.parseBoolean(var8[1]));
                                                continue label228;
                                             case 2:
                                                if (var6.isStaffEnabledModule() && var11 == ((StaffModule)var6).getKeybindSetting()) {
                                                   ((StaffModule)var6).getKeybindSetting().setValue(Integer.parseInt(var8[1]));
                                                   continue label228;
                                                }

                                                if (var8[1].contains("rainbow")) {
                                                   String[] var34 = var8[1].split(";");
                                                   int var9 = Integer.parseInt(var34[0]);
                                                   var11.rainbow = true;
                                                   if (var9 <= (Integer)var11.method_465() && var9 >= (Integer)var11.method_466()) {
                                                      var11.setValue(var9);
                                                   }
                                                } else {
                                                   int var35 = Integer.parseInt(var8[1]);
                                                   var11.rainbow = false;
                                                   if (var35 <= (Integer)var11.method_465() && var35 >= (Integer)var11.method_466()) {
                                                      var11.setValue(var35);
                                                   }
                                                }
                                                continue label228;
                                             case 3:
                                                float var12 = Float.parseFloat(var8[1]);
                                                if (var12 <= (Float)var11.method_465() && var12 >= (Float)var11.method_466()) {
                                                   var11.setValue(var12);
                                                }
                                                continue label228;
                                             case 4:
                                                double var13 = Double.parseDouble(var8[1]);
                                                if (var13 <= (Double)var11.method_465() && var13 >= (Double)var11.method_466()) {
                                                   var11.setValue(var13);
                                                }
                                                continue label228;
                                             case 5:
                                                boolean var15 = false;
                                                Object[] var16 = var11.method_464();
                                                int var17 = var16.length;
                                                int var18 = 0;

                                                for (; var18 < var17; var18++) {
                                                   Object var19 = var16[var18];
                                                   if (((String)var19).toLowerCase().equalsIgnoreCase(var8[1].toLowerCase())) {
                                                      var15 = true;
                                                   }
                                                }

                                                if (var15) {
                                                   var11.setValue(var8[1]);
                                                }
                                                continue label228;
                                             case 6:
                                                if (!var11.getLabel().equalsIgnoreCase("label")) {
                                                   if (var11 == this.cb.getModuleManager().toggleSprint.setting10) {
                                                      var8[1] = var8[1].replaceAll("%FPS%", "%BOOST%");
                                                   }

                                                   var11.setValue(var8[1].replaceAll("&([abcdefghijklmrABCDEFGHIJKLMNR0-9])|(&$)", "§$1"));
                                                }
                                             default:
                                                continue label228;
                                          }
                                       } catch (Exception var22) {
                                          var22.printStackTrace();
                                          if (var11 == this.cb.getModuleManager().keyStrokes.boxSize) {
                                             this.cb.getModuleManager().keyStrokes.initialize();
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } catch (Exception var23) {
                     var23.printStackTrace();
                  }
               }

               var5.close();
            } catch (IOException var24) {
               var24.printStackTrace();
            }

            this.writeProfile(name);
         }
      }
   }

   public void readGlobalConfig(File file) {
      if (!file.exists()) {
         this.writeGlobalConfig(file);
      } else {
         try {
            BufferedReader var2 = new BufferedReader(new FileReader(file));

            String var3;
            label255:
            while ((var3 = var2.readLine()) != null) {
               try {
                  if (!var3.startsWith("#") && var3.length() != 0) {
                     String[] var4 = var3.split("=", 2);
                     if (var4.length == 2) {
                        if (var4[0].equalsIgnoreCase("FavoriteColors")) {
                           String[] var29 = var4[1].split(",");

                           for (String var45 : var29) {
                              try {
                                 this.cb.getGlobalSettings().favouriteColors.add(new ColorPickerColorElement(1.0F, Integer.parseInt(var45), 1.0F));
                              } catch (NumberFormatException var21) {
                                 var21.printStackTrace();
                              }
                           }
                        } else if (var4[0].equalsIgnoreCase("FavoriteStations")) {
                           String[] var28 = var4[1].split(",");

                           for (String var44 : var28) {
                              try {
                                 for (Station var53 : this.cb.getRadioManager().getStations()) {
                                    if (var53.getName().equalsIgnoreCase(var44)) {
                                       var53.setFavourite(true);
                                    }
                                 }
                              } catch (NumberFormatException var22) {
                                 var22.printStackTrace();
                              }
                           }
                        } else if (var4[0].equalsIgnoreCase("XrayBlocks")) {
                           this.cb.getModuleManager().xray.getBlocks().clear();
                           String[] var27 = var4[1].split(",");

                           for (String var43 : var27) {
                              try {
                                 this.cb.getModuleManager().xray.getBlocks().add(Integer.parseInt(var43));
                              } catch (NumberFormatException var20) {
                                 var20.printStackTrace();
                              }
                           }
                        } else if (var4[0].startsWith("key_")) {
                           for (KeyBinding var57 : Minecraft.getMinecraft().gameSettings.keyBindings) {
                              if (var57.isCheatBreaker && var4[0].equalsIgnoreCase("key_" + var57.getKeyDescription())) {
                                 var57.setKeyCode(Integer.parseInt(var4[1]));
                              }
                           }
                        } else if (var4[0].equalsIgnoreCase("ProfileIndexes")) {
                           String[] var5 = var4[1].split("]\\[");

                           for (String var9 : var5) {
                              var9 = var9.replaceFirst("\\[", "");
                              String[] var47 = var9.split(",", 2);

                              try {
                                 int var51 = Integer.parseInt(var47[1]);

                                 for (Profile var59 : this.cb.profiles) {
                                    if (var51 != 0 && var59.getName().equalsIgnoreCase(var47[0])) {
                                       var59.index = var51;
                                    }
                                 }
                              } catch (NumberFormatException var23) {
                              }
                           }
                        } else if (var4[0].equalsIgnoreCase("ActiveProfile")) {
                           File var46 = null;
                           File var50 = new File(this.file + File.separator + "profiles");
                           if (var50.exists() || var50.mkdirs()) {
                              var46 = new File(var50 + File.separator + var4[1] + ".cfg");
                           }

                           if (var46 != null && var46.exists()) {
                              Profile var55 = null;

                              for (Profile var14 : this.cb.profiles) {
                                 if (var4[1].equalsIgnoreCase(var14.getName())) {
                                    var55 = var14;
                                 }
                              }

                              if (var55 != null && !var55.getName().toLowerCase().equalsIgnoreCase("default")) {
                                 this.cb.activeProfile = var55;
                              }
                           }
                        } else {
                           for (Setting var11 : this.cb.getGlobalSettings().settingsList) {
                              if (!var11.getLabel().equalsIgnoreCase("label") && var11.getLabel().toLowerCase().equalsIgnoreCase(var4[0].toLowerCase())) {
                                 try {
                                    switch (ConfigManager$1.$SwitchMap$com$cheatbreaker$client$config$Setting$Type[var11.getType().ordinal()]) {
                                       case 1:
                                          var11.setValue(Boolean.parseBoolean(var4[1]));
                                          continue label255;
                                       case 2:
                                          if (var4[1].contains("rainbow")) {
                                             String[] var54 = var4[1].split(";");
                                             int var8 = Integer.parseInt(var54[0]);
                                             var11.rainbow = true;
                                             if (var8 <= (Integer)var11.method_465() && var8 >= (Integer)var11.method_466()) {
                                                var11.setValue(var8);
                                             }
                                          } else {
                                             int var7 = Integer.parseInt(var4[1]);
                                             var11.rainbow = false;
                                             if (var7 <= (Integer)var11.method_465() && var7 >= (Integer)var11.method_466()) {
                                                var11.setValue(var7);
                                             }
                                          }
                                          continue label255;
                                       case 3:
                                          float var12 = Float.parseFloat(var4[1]);
                                          if (var12 <= (Float)var11.method_465() && var12 >= (Float)var11.method_466()) {
                                             var11.setValue(var12);
                                          }
                                          continue label255;
                                       case 4:
                                          double var13 = Double.parseDouble(var4[1]);
                                          if (var13 <= (Double)var11.method_465() && var13 >= (Double)var11.method_466()) {
                                             var11.setValue(var13);
                                          }
                                          continue label255;
                                       case 5:
                                          boolean var15 = false;
                                          Object[] var16 = var11.method_464();
                                          int var17 = var16.length;
                                          int var18 = 0;

                                          for (; var18 < var17; var18++) {
                                             Object var19 = var16[var18];
                                             if (((String)var19).toLowerCase().equalsIgnoreCase(var4[1].toLowerCase())) {
                                                var15 = true;
                                             }
                                          }

                                          if (var15) {
                                             var11.setValue(var4[1]);
                                          }
                                       default:
                                          continue label255;
                                    }
                                 } catch (Exception var24) {
                                    var24.printStackTrace();
                                 }
                              }
                           }
                        }
                     }
                  }
               } catch (Exception var25) {
                  var25.printStackTrace();
               }
            }

            var2.close();
         } catch (IOException var26) {
            var26.printStackTrace();
         }

         this.writeGlobalConfig(file);
      }
   }

   public void writeGlobalConfig(File file) {
      try {
         BufferedWriter var2 = new BufferedWriter(new FileWriter(file));
         var2.write("################################");
         var2.newLine();
         var2.write("# MC_Client: GLOBAL SETTINGS");
         var2.newLine();
         var2.write("################################");
         var2.newLine();
         var2.newLine();
         if (this.cb.activeProfile != null && !this.cb.activeProfile.getName().equals("default")) {
            var2.write("ActiveProfile=" + this.cb.activeProfile.getName());
            var2.newLine();
         }

         for (Setting var4 : this.cb.getGlobalSettings().settingsList) {
            if (!var4.getLabel().equalsIgnoreCase("label")) {
               if (var4.rainbow) {
                  var2.write(var4.getLabel() + "=" + var4.getValue() + ";rainbow");
               } else {
                  var2.write(var4.getLabel() + "=" + var4.getValue());
               }

               var2.newLine();
            }
         }

         for (KeyBinding var7 : Minecraft.getMinecraft().gameSettings.keyBindings) {
            if (var7.isCheatBreaker) {
               var2.write("key_" + var7.getKeyDescription() + "=" + var7.getKeyCode());
               var2.newLine();
            }
         }

         String var16 = "";

         for (ColorPickerColorElement var17 : this.cb.getGlobalSettings().favouriteColors) {
            var16 = var16
               + var17.color
               + (this.cb.getGlobalSettings().favouriteColors.indexOf(var17) == this.cb.getGlobalSettings().favouriteColors.size() - 1 ? "" : ",");
         }

         if (var16 != "") {
            var2.write("FavoriteColors=" + var16);
            var2.newLine();
         }

         String var18 = "";

         for (Station var10 : this.cb.getRadioManager().getStations()) {
            if (var10.isFavourite()) {
               if (var18.length() != 0) {
                  var18 = var18 + ",";
               }

               var18 = var18 + var10.getName();
            }
         }

         if (var18 != "") {
            var2.write("FavoriteStations=" + var18);
            var2.newLine();
         }

         String var19 = "";

         for (int var11 : this.cb.getModuleManager().xray.getBlocks()) {
            if (var19.length() != 0) {
               var19 = var19 + ",";
            }

            var19 = var19 + var11;
         }

         var2.write("XrayBlocks=" + var19);
         var2.newLine();
         var2.write("ProfileIndexes=");

         for (Profile var13 : this.cb.profiles) {
            var2.write("[" + var13.getName() + "," + var13.index + "]");
         }

         var2.newLine();
         var2.close();
      } catch (IOException var14) {
         var14.printStackTrace();
      }
   }

   public void method_638(File var1) {
      try {
         if (!var1.exists()) {
            this.method_637(var1);
            return;
         }

         BufferedReader var2 = new BufferedReader(new FileReader(var1));

         String var3;
         while ((var3 = var2.readLine()) != null) {
            try {
               UUID var4 = UUID.fromString(var3);
               this.cb.getNetHandler().getUuidList().add(var4);
            } catch (Exception var5) {
            }
         }
      } catch (IOException var6) {
      }
   }

   public void method_637(File var1) {
      try {
         if (!var1.exists()) {
            var1.createNewFile();
         }

         BufferedWriter var2 = new BufferedWriter(new FileWriter(var1));

         for (UUID var4 : this.cb.getNetHandler().getUuidList()) {
            var2.write(var4.toString());
            var2.newLine();
         }

         var2.close();
      } catch (IOException var5) {
      }
   }

   public void writeProfile(String string) {
      if (!string.equalsIgnoreCase("default")) {
         File var2 = new File(this.file + File.separator + "profiles");
         File var3;
         if (!var2.exists() && !var2.mkdirs()) {
            var3 = null;
         } else {
            var3 = new File(var2 + File.separator + string + ".cfg");
         }

         ArrayList var4 = new ArrayList();
         var4.addAll(this.cb.getModuleManager().modules);
         var4.addAll(this.cb.getModuleManager().staffModules);

         try {
            BufferedWriter var5 = new BufferedWriter(new FileWriter(var3));
            var5.write("################################");
            var5.newLine();
            var5.write("# MC_Client: MODULE SETTINGS");
            var5.newLine();
            var5.write("################################");
            var5.newLine();
            var5.newLine();

            for (AbstractModule var7 : (Iterable<AbstractModule>)(Iterable)var4) {
               var5.write("[" + var7.getName() + "]");
               var5.newLine();
               var5.write("-State=" + var7.isIsEditable());
               var5.newLine();
               if (var7.getGuiAnchor() != null) {
                  var5.write("-Position=" + var7.getGuiAnchor().getLabel());
                  var5.newLine();
               }

               var5.write("-xTranslation=" + var7.method_205());
               var5.newLine();
               var5.write("-yTranslation=" + var7.method_204());
               var5.newLine();
               var5.write("-RenderHUD=" + var7.isRenderHud());
               var5.newLine();

               for (Setting var9 : var7.getSettingsList()) {
                  if (var9 == this.cb.getModuleManager().coordinatesModule.customLine2) {
                     var5.write("# Customize your HUD info display string.");
                     var5.newLine();
                     var5.write("# (& color formatting is allowed)");
                     var5.newLine();
                     var5.write("# Optional uses:");
                     var5.newLine();
                     var5.write("# %FPS% - Display current FPS.");
                     var5.newLine();
                     var5.write("# %DIR% - Display current look direction.");
                     var5.newLine();
                     var5.write("# %CPS% - Display CPS.");
                     var5.newLine();
                     var5.write("# %COORDS% - Display coordinates.");
                     var5.newLine();
                     var5.write("# %IP% - Current server IP.");
                     var5.newLine();
                     var5.write("# %X% - Your X location.");
                     var5.newLine();
                     var5.write("# %Y% - Your (foot) Y location.");
                     var5.newLine();
                     var5.write("# %Z% - Your Z location.");
                     var5.newLine();
                     var5.write("# %NL% - Break into a new line.");
                     var5.newLine();
                  }

                  if (!var9.getLabel().equalsIgnoreCase("label")) {
                     if (var9.getType() == Setting.Type.STRING) {
                        var5.write(var9.getLabel() + "=" + (var9.getValue() + "").replaceAll("§", "&"));
                     } else if (var9.rainbow) {
                        var5.write(var9.getLabel() + "=" + var9.getValue() + ";rainbow");
                     } else {
                        var5.write(var9.getLabel() + "=" + var9.getValue());
                     }

                     var5.newLine();
                  }
               }

               var5.newLine();
            }

            var5.close();
         } catch (IOException var10) {
            var10.printStackTrace();
         }
      }
   }
}
