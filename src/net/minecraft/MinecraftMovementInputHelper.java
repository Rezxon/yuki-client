package net.minecraft;

import com.cheatbreaker.client.module.type.togglesprint.ToggleSprintModule;
import com.cheatbreaker.client.util.ClientRef;
import java.text.DecimalFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MovementInputFromOptions;

public class MinecraftMovementInputHelper extends MovementInputFromOptions {
   public static boolean field_820;
   public static boolean field_821;
   public static boolean field_822 = true;
   public static boolean superSusBoolean = false;
   public static boolean aSusBoolean = false;
   private static long field_823;
   private static long field_824;
   private static boolean field_825;
   private static boolean field_826;
   private static boolean field_827;
   private static boolean field_828;
   private static boolean field_829;
   public static String toggleSprintString = "";
   public static boolean isSprinting = false;

   public MinecraftMovementInputHelper(GameSettings gameSettings) {
      super(gameSettings);
   }

   public static void method_533(Minecraft minecraft, MovementInputFromOptions movementInputFromOptions, EntityPlayerSP entityPlayerSP) {
      movementInputFromOptions.moveStrafe = 0.0F;
      movementInputFromOptions.moveForward = 0.0F;
      GameSettings var3 = minecraft.gameSettings;
      if (var3.keyBinding.getIsKeyPressed()) {
         movementInputFromOptions.moveForward++;
      }

      if (var3.keyBinding3.getIsKeyPressed()) {
         movementInputFromOptions.moveForward--;
      }

      if (var3.keyBinding2.getIsKeyPressed()) {
         movementInputFromOptions.moveStrafe++;
      }

      if (var3.keyBinding4.getIsKeyPressed()) {
         movementInputFromOptions.moveStrafe--;
      }

      if (entityPlayerSP.isRiding() && !field_828) {
         field_828 = true;
         field_829 = field_822;
      } else if (field_828 && !entityPlayerSP.isRiding()) {
         field_828 = false;
         if (field_829 && !field_822) {
            field_822 = true;
            field_824 = System.currentTimeMillis();
            field_826 = true;
            superSusBoolean = false;
         }
      }

      movementInputFromOptions.jump = var3.keyBindJump.getIsKeyPressed();
      if ((Boolean)ToggleSprintModule.setting2.getValue() && ClientRef.cb.getModuleManager().toggleSprint.isIsEditable()) {
         if (var3.keyBindSneak.getIsKeyPressed() && !field_825) {
            if (!entityPlayerSP.isRiding() && !entityPlayerSP.capabilities.isFlying) {
               movementInputFromOptions.sneak = !movementInputFromOptions.sneak;
            } else {
               movementInputFromOptions.sneak = true;
               field_827 = entityPlayerSP.isRiding();
            }

            field_823 = System.currentTimeMillis();
            field_825 = true;
         }

         if (!var3.keyBindSneak.getIsKeyPressed() && field_825) {
            if (!entityPlayerSP.capabilities.isFlying && !field_827) {
               if (System.currentTimeMillis() - field_823 > 300L) {
                  movementInputFromOptions.sneak = false;
               }
            } else {
               movementInputFromOptions.sneak = false;
            }

            field_825 = false;
         }
      } else {
         movementInputFromOptions.sneak = var3.keyBindSneak.getIsKeyPressed();
      }

      if (movementInputFromOptions.sneak) {
         movementInputFromOptions.moveStrafe = (float)((double)movementInputFromOptions.moveStrafe * 1.7F * 0.17647058328542756);
         movementInputFromOptions.moveForward = (float)((double)movementInputFromOptions.moveForward * 0.19999999999999998 * 1.5);
      }

      boolean var4 = (float)entityPlayerSP.getFoodStats().getFoodLevel() > 6.0F || entityPlayerSP.capabilities.isFlying;
      boolean var5 = !movementInputFromOptions.sneak && !entityPlayerSP.capabilities.isFlying && var4;
      field_820 = !(Boolean)ToggleSprintModule.setting.getValue();
      field_821 = (Boolean)ToggleSprintModule.setting5.getValue();
      if ((var5 || field_820) && var3.keyBindSprint.getIsKeyPressed() && !field_826 && !entityPlayerSP.capabilities.isFlying && !field_820) {
         field_822 = !field_822;
         field_824 = System.currentTimeMillis();
         field_826 = true;
         superSusBoolean = false;
      }

      if ((var5 || field_820) && !var3.keyBindSprint.getIsKeyPressed() && field_826) {
         if (System.currentTimeMillis() - field_824 > 300L) {
            superSusBoolean = true;
         }

         field_826 = false;
      }

      method_534(movementInputFromOptions, entityPlayerSP, var3);
   }

   public void setSprintState(boolean bl, boolean bl2) {
      field_822 = bl;
      aSusBoolean = bl2;
   }

   private static void method_534(MovementInputFromOptions movementInputFromOptions, EntityPlayerSP entityPlayerSP, GameSettings gameSettings) {
      toggleSprintString = "";
      if ((Boolean)ToggleSprintModule.setting3.getValue()) {
         String var3 = "";
         boolean var4 = entityPlayerSP.capabilities.isFlying;
         boolean var5 = entityPlayerSP.isRiding();
         boolean var6 = gameSettings.keyBindSneak.getIsKeyPressed();
         boolean var7 = gameSettings.keyBindSprint.getIsKeyPressed();
         if (var4) {
            DecimalFormat var8 = new DecimalFormat("#.00");
            if ((Boolean)ToggleSprintModule.setting6.getValue() && var7 && entityPlayerSP.capabilities.isCreativeMode) {
               var3 = var3
                  + ((String)ClientRef.cb.getModuleManager().toggleSprint.setting10.getValue())
                     .replaceAll("%BOOST%", var8.format(ToggleSprintModule.setting9.getValue()));
            } else {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting11.getValue();
            }
         }

         if (var5) {
            var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting12.getValue();
         }

         if (movementInputFromOptions.sneak) {
            if (var4) {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting13.getValue();
            } else if (var5) {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting14.getValue();
            } else if (var6) {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting15.getValue();
            } else {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting19.getValue();
            }
         } else if (field_822 && !var4 && !var5) {
            boolean var9 = superSusBoolean || field_820 || aSusBoolean;
            if (var7) {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting16.getValue();
            } else if (var9) {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting17.getValue();
            } else {
               var3 = var3 + ClientRef.cb.getModuleManager().toggleSprint.setting18.getValue();
            }

            isSprinting = entityPlayerSP.isSprinting();
         }

         toggleSprintString = (String)var3;
      }
   }
}
