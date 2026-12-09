package net.minecraft.command;

public class PlayerNotFoundException extends CommandException {
   public PlayerNotFoundException() {
      this("commands.generic.player.notFound");
   }

   public PlayerNotFoundException(String par1, Object... par2) {
      super(par1, par2);
   }
}
