package net.minecraft.util;

import net.minecraft.client.settings.GameSettings;

public class MovementInputFromOptions extends MovementInput {
   private GameSettings gameSettings;

   public MovementInputFromOptions(GameSettings par1) {
      this.gameSettings = par1;
   }

   @Override
   public void updatePlayerMoveState() {
      this.moveStrafe = 0.0F;
      this.moveForward = 0.0F;
      if (this.gameSettings.keyBinding.getIsKeyPressed()) {
         this.moveForward++;
      }

      if (this.gameSettings.keyBinding3.getIsKeyPressed()) {
         this.moveForward--;
      }

      if (this.gameSettings.keyBinding2.getIsKeyPressed()) {
         this.moveStrafe++;
      }

      if (this.gameSettings.keyBinding4.getIsKeyPressed()) {
         this.moveStrafe--;
      }

      this.jump = this.gameSettings.keyBindJump.getIsKeyPressed();
      this.sneak = this.gameSettings.keyBindSneak.getIsKeyPressed();
      if (this.sneak) {
         this.moveStrafe = (float)((double)this.moveStrafe * 0.07874999976530671 * 3.8095238F);
         this.moveForward = (float)((double)this.moveForward * 0.15600000446319592 * 1.9230769F);
      }
   }
}
