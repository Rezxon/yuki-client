package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSettings;

public class CommandPublishLocalServer extends CommandBase {
   @Override
   public String getCommandName() {
      return "publish";
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.publish.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      String var3 = MinecraftServer.getServer().shareToLAN(WorldSettings.GameType.SURVIVAL, false);
      if (var3 != null) {
         notifyOperators(sender, this, "commands.publish.started", new Object[]{var3});
      } else {
         notifyOperators(sender, this, "commands.publish.failed", new Object[0]);
      }
   }
}
