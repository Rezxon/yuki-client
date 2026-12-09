package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;

public class CommandOp extends CommandBase {
   @Override
   public String getCommandName() {
      return "op";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.op.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length == 1 && args[0].length() > 0) {
         MinecraftServer var3 = MinecraftServer.getServer();
         GameProfile var4 = var3.getPlayerProfileCache().getGameProfileForUsername(args[0]);
         if (var4 == null) {
            throw new CommandException("commands.op.failed", args[0]);
         } else {
            var3.getConfigurationManager().addOp(var4);
            notifyOperators(sender, this, "commands.op.success", new Object[]{args[0]});
         }
      } else {
         throw new WrongUsageException("commands.op.usage");
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (args.length == 1) {
         String var3 = args[args.length - 1];
         ArrayList var4 = new ArrayList();

         for (GameProfile var8 : MinecraftServer.getServer().getGameProfiles()) {
            if (!MinecraftServer.getServer().getConfigurationManager().canSendCommands(var8) && doesStringStartWith(var3, var8.getName())) {
               var4.add(var8.getName());
            }
         }

         return var4;
      } else {
         return null;
      }
   }
}
