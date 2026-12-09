package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.util.ClientRef;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class KeybindFix {
   private boolean hadAScreen;
   private Minecraft minecraft;

   public KeybindFix() {
      ClientRef.cb.getEventBus().addEvent(TickEvent.class, this::handleTick);
      this.minecraft = Minecraft.getMinecraft();
   }

   public void handleTick(Object event) {
      boolean hasScreen = this.minecraft.currentScreen != null;
      if (!hasScreen && this.hadAScreen && (Boolean)ClientRef.cb.getGlobalSettings().keybindFix.getValue()) {
         Class<?> gameSettingsClass = GameSettings.class;
         Field[] fields = gameSettingsClass.getDeclaredFields();

         for (Field field : fields) {
            if (field.getType().equals(KeyBinding.class)) {
               field.setAccessible(true);

               try {
                  KeyBinding keyBinding = (KeyBinding)field.get(this.minecraft.gameSettings);
                  boolean excludeSneak = !(Boolean)ClientRef.cb.getGlobalSettings().excludeSneakKeybind.getValue()
                     || !keyBinding.getKeyDescription().equalsIgnoreCase("key.sneak");
                  boolean excludeThrow = !(Boolean)ClientRef.cb.getGlobalSettings().excludeThrowKeybind.getValue()
                     || !keyBinding.getKeyDescription().equalsIgnoreCase("key.use");
                  if (!keyBinding.getKeyDescription().equalsIgnoreCase("key.inventory")
                     && !keyBinding.getKeyDescription().equalsIgnoreCase("key.chat")
                     && !keyBinding.getKeyDescription().equalsIgnoreCase("key.command")
                     && excludeSneak
                     && excludeThrow
                     && keyBinding.getKeyCode() > 0
                     && Keyboard.isKeyDown(keyBinding.getKeyCode())) {
                     KeyBinding.setKeyBindState(keyBinding.getKeyCode(), true);
                     KeyBinding.onTick(keyBinding.getKeyCode());
                  }
               } catch (Exception var12) {
                  var12.printStackTrace();
               }
            }
         }
      }

      this.hadAScreen = hasScreen;
   }
}
