package net.minecraft.client.settings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IntHashMap;

public class KeyBinding implements Comparable {
   private static final List keybindArray = new ArrayList();
   private static final IntHashMap hash = new IntHashMap();
   private static final Set keybindSet = new HashSet();
   private final String keyDescription;
   private final int keyCodeDefault;
   private final String keyCategory;
   private int keyCode;
   private boolean pressed;
   private int pressTime;
   public boolean isCheatBreaker = false;

   public static void onTick(int keyCode) {
      if (keyCode != 0) {
         KeyBinding var1 = (KeyBinding)hash.lookup(keyCode);
         if (var1 != null) {
            var1.pressTime++;
         }
      }
   }

   public static void setKeyBindState(int keyCode, boolean pressed) {
      if (keyCode != 0) {
         KeyBinding var2 = (KeyBinding)hash.lookup(keyCode);
         if (var2 != null) {
            var2.pressed = pressed;
         }
      }
   }

   public static void unPressAllKeys() {
      for (KeyBinding var1 : (Iterable<KeyBinding>)(Iterable)keybindArray) {
         var1.unpressKey();
      }
   }

   public static void resetKeyBindingArrayAndHash() {
      hash.clearMap();

      for (KeyBinding var1 : (Iterable<KeyBinding>)(Iterable)keybindArray) {
         hash.addKey(var1.keyCode, var1);
      }
   }

   public static Set getKeybinds() {
      return keybindSet;
   }

   public KeyBinding(String par1, int par2, String par3) {
      this(par1, par2, par3, false);
   }

   public KeyBinding(String keyDescription, int keyCode, String keyCategory, boolean b) {
      this.keyDescription = keyDescription;
      this.keyCode = keyCode;
      this.keyCodeDefault = keyCode;
      this.keyCategory = keyCategory;
      this.isCheatBreaker = b;
      keybindArray.add(this);
      hash.addKey(keyCode, this);
      keybindSet.add(keyCategory);
   }

   public boolean getIsKeyPressed() {
      return this.pressed;
   }

   public String getKeyCategory() {
      return this.keyCategory;
   }

   public boolean isPressed() {
      if (this.pressTime == 0) {
         return false;
      } else {
         this.pressTime--;
         return true;
      }
   }

   private void unpressKey() {
      this.pressTime = 0;
      this.pressed = false;
   }

   public String getKeyDescription() {
      return this.keyDescription;
   }

   public int getKeyCodeDefault() {
      return this.keyCodeDefault;
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public void setKeyCode(int keyCode) {
      GameSettings var2 = Minecraft.getMinecraft().gameSettings;
      if (var2 == null || this != var2.keyBindAttack || keyCode == -100 || keyCode == -99) {
         this.keyCode = keyCode;
      }
   }

   public int compareTo(KeyBinding p_compareTo_1_) {
      int var2 = I18n.format(this.keyCategory).compareTo(I18n.format(p_compareTo_1_.keyCategory));
      if (var2 == 0) {
         var2 = I18n.format(this.keyDescription).compareTo(I18n.format(p_compareTo_1_.keyDescription));
      }

      return var2;
   }

   @Override
   public int compareTo(Object p_compareTo_1_) {
      return this.compareTo((KeyBinding)p_compareTo_1_);
   }
}
