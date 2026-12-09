package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.MinecraftMovementInputHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class WTapSimpleModule extends SimpleModule {
   private final Minecraft mc = Minecraft.getMinecraft();
   private Setting counterType;
   private String counter;
   private String counter2;
   private String space;
   private Setting hideWhenNotAttacking;
   private Setting sprintChecker;
   public static List<Long> temphits = new ArrayList<>();
   public static List<Long> wTaps = new ArrayList<>();
   public static List<Long> sTaps = new ArrayList<>();
   public static long lastTapTime;
   public static long lastAttackTime;
   public static long lastComboTime;
   public static int lastAttacked = -1;
   public static int lastCombo;
   private boolean pressed;
   private boolean almostw;
   private int keyCode;

   public WTapSimpleModule() {
      super("WTap Counter", "[4 WTaps]");
      this.setDescription("Displays the amount of times you sprint reset via W and S tapping.");
      this.setCreators(new String[]{"AgentManny"});
      this.addEvent(TickEvent.class, this::checkTap);
   }

   @Override
   public String valueString() {
      return lastAttackTime == 0L && (Boolean)this.hideWhenNotAttacking.getValue() ? null : wTaps.size() + "";
   }

   @Override
   public String labelName() {
      return " "
         + Keyboard.getKeyName(this.keyCode)
         + "Tap"
         + (wTaps.size() != 1 ? "s" : "")
         + ((Boolean)this.sprintChecker.getValue() ? " | " + MinecraftMovementInputHelper.isSprinting : "");
   }

   @Override
   public String previewString() {
      return "4";
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 40.0F, 56.0F, 80.0F);
   }

   @Override
   public void moreSettings() {
      this.hideWhenNotAttacking = new Setting(this, "Hide When Not Attacking").setValue(false);
      this.sprintChecker = new Setting(this, "Show Sprint Checker (DEBUG PURPOSES ONLY)").setValue(false);
   }

   public void checkTap(Object tickEvent) {
      int forwardKeyCode = this.minecraft.gameSettings.keyBinding.getKeyCode();
      this.keyCode = forwardKeyCode;
      int button = this.keyCode != -99 && this.keyCode != -100 ? -1 : (this.keyCode == -99 ? 0 : 1);
      boolean pressed = (this.mc.currentScreen == null || this.mc.currentScreen instanceof GuiContainer || this.mc.currentScreen instanceof CBModulesGui)
         && (button != -1 ? Mouse.isButtonDown(button) : Keyboard.isKeyDown(forwardKeyCode));
      if (this.mc.gameSettings.keyBinding.getIsKeyPressed() && MinecraftMovementInputHelper.isSprinting) {
         if (temphits.size() > 0 && pressed && !this.pressed) {
            this.pressed = true;
            if (this.almostw) {
               wTaps.add(System.currentTimeMillis());
            }

            this.almostw = false;
            lastTapTime = System.currentTimeMillis();
            temphits.clear();
         } else if (temphits.size() > 0 && this.pressed && !pressed) {
            this.pressed = false;
            this.almostw = true;
         }
      }

      if (System.currentTimeMillis() - lastAttackTime > 2000L) {
         lastTapTime = 0L;
         lastAttackTime = 0L;
         wTaps.clear();
         sTaps.clear();
      }
   }
}
