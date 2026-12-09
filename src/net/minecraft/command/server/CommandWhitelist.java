package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;

public class CommandWhitelist extends CommandBase {
   @Override
   public String getCommandName() {
      return "whitelist";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.whitelist.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length >= 1) {
         MinecraftServer var3 = MinecraftServer.getServer();
         if (args[0].equals("on")) {
            var3.getConfigurationManager().setWhiteListEnabled(true);
            notifyOperators(sender, this, "commands.whitelist.enabled", new Object[0]);
            return;
         }

         if (args[0].equals("off")) {
            var3.getConfigurationManager().setWhiteListEnabled(false);
            notifyOperators(sender, this, "commands.whitelist.disabled", new Object[0]);
            return;
         }

         if (args[0].equals("list")) {
            sender.addChatMessage(
               new ChatComponentTranslation(
                  "commands.whitelist.list",
                  var3.getConfigurationManager().getWhitelistedPlayerNames().length,
                  var3.getConfigurationManager().getAvailablePlayerDat().length
               )
            );
            String[] var6 = var3.getConfigurationManager().getWhitelistedPlayerNames();
            sender.addChatMessage(new ChatComponentText(joinNiceString(var6)));
            return;
         }

         if (args[0].equals("add")) {
            if (args.length < 2) {
               throw new WrongUsageException("commands.whitelist.add.usage");
            }

            GameProfile var5 = var3.getPlayerProfileCache().getGameProfileForUsername(args[1]);
            if (var5 == null) {
               throw new CommandException("commands.whitelist.add.failed", args[1]);
            }

            var3.getConfigurationManager().addWhitelistedPlayer(var5);
            notifyOperators(sender, this, "commands.whitelist.add.success", new Object[]{args[1]});
            return;
         }

         if (args[0].equals("remove")) {
            if (args.length < 2) {
               throw new WrongUsageException("commands.whitelist.remove.usage");
            }

            GameProfile var4 = var3.getConfigurationManager().getWhitelistedPlayers().func_152706_a(args[1]);
            if (var4 == null) {
               throw new CommandException("commands.whitelist.remove.failed", args[1]);
            }

            var3.getConfigurationManager().removePlayerFromWhitelist(var4);
            notifyOperators(sender, this, "commands.whitelist.remove.success", new Object[]{args[1]});
            return;
         }

         if (args[0].equals("reload")) {
            var3.getConfigurationManager().loadWhiteList();
            notifyOperators(sender, this, "commands.whitelist.reloaded", new Object[0]);
            return;
         }
      }

      throw new WrongUsageException("commands.whitelist.usage");
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (args.length == 1) {
         return getListOfStringsMatchingLastWord(args, new String[]{"on", "off", "list", "add", "remove", "reload"});
      } else {
         if (args.length == 2) {
            if (args[0].equals("remove")) {
               return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getConfigurationManager().getWhitelistedPlayerNames());
            }

            if (args[0].equals("add")) {
               return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getPlayerProfileCache().func_152654_a());
            }
         }

         return null;
      }
   }
}
