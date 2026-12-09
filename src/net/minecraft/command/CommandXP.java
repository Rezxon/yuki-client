package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class CommandXP extends CommandBase {
   @Override
   public String getCommandName() {
      return "xp";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.xp.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length <= 0) {
         throw new WrongUsageException("commands.xp.usage");
      } else {
         String var3 = args[0];
         boolean var4 = var3.endsWith("l") || var3.endsWith("L");
         if (var4 && var3.length() > 1) {
            var3 = var3.substring(0, var3.length() - 1);
         }

         int var5 = parseInt(sender, var3);
         boolean var6 = var5 < 0;
         if (var6) {
            var5 *= -1;
         }

         EntityPlayerMP var7;
         if (args.length > 1) {
            var7 = getPlayer(sender, args[1]);
         } else {
            var7 = getCommandSenderAsPlayer(sender);
         }

         if (var4) {
            if (var6) {
               var7.addExperienceLevel(-var5);
               notifyOperators(sender, this, "commands.xp.success.negative.levels", new Object[]{var5, var7.getCommandSenderName()});
            } else {
               var7.addExperienceLevel(var5);
               notifyOperators(sender, this, "commands.xp.success.levels", new Object[]{var5, var7.getCommandSenderName()});
            }
         } else {
            if (var6) {
               throw new WrongUsageException("commands.xp.failure.widthdrawXp");
            }

            var7.addExperience(var5);
            notifyOperators(sender, this, "commands.xp.success", new Object[]{var5, var7.getCommandSenderName()});
         }
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 2 ? getListOfStringsMatchingLastWord(args, this.getAllUsernames()) : null;
   }

   public String[] getAllUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1;
   }
}
