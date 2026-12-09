package net.minecraft.command;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings;

public class CommandDefaultGameMode extends CommandGameMode {
   @Override
   public String getCommandName() {
      return "defaultgamemode";
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.defaultgamemode.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length > 0) {
         WorldSettings.GameType var3 = this.getGameModeFromCommand(sender, args[0]);
         this.setGameType(var3);
         notifyOperators(sender, this, "commands.defaultgamemode.success", new Object[]{new ChatComponentTranslation("gameMode." + var3.getName())});
      } else {
         throw new WrongUsageException("commands.defaultgamemode.usage");
      }
   }

   public void setGameType(WorldSettings.GameType par1) {
      MinecraftServer var2 = MinecraftServer.getServer();
      var2.setGameType(par1);
      if (var2.getForceGamemode()) {
         for (EntityPlayerMP var3 : (Iterable<EntityPlayerMP>)(Iterable)MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            var3.setGameType(par1);
            var3.fallDistance = 0.0F;
         }
      }
   }
}
