package net.minecraft.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

public class CommandTime extends CommandBase {
   @Override
   public String getCommandName() {
      return "time";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.time.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length > 1) {
         if (args[0].equals("set")) {
            int var4;
            if (args[1].equals("day")) {
               var4 = 1000;
            } else if (args[1].equals("night")) {
               var4 = 13000;
            } else {
               var4 = parseIntWithMin(sender, args[1], 0);
            }

            this.setTime(sender, var4);
            notifyOperators(sender, this, "commands.time.set", new Object[]{var4});
            return;
         }

         if (args[0].equals("add")) {
            int var3 = parseIntWithMin(sender, args[1], 0);
            this.addTime(sender, var3);
            notifyOperators(sender, this, "commands.time.added", new Object[]{var3});
            return;
         }
      }

      throw new WrongUsageException("commands.time.usage");
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 1
         ? getListOfStringsMatchingLastWord(args, new String[]{"set", "add"})
         : (args.length == 2 && args[0].equals("set") ? getListOfStringsMatchingLastWord(args, new String[]{"day", "night"}) : null);
   }

   public void setTime(ICommandSender par1, int par2) {
      for (int var3 = 0; var3 < MinecraftServer.getServer().worldServers.length; var3++) {
         MinecraftServer.getServer().worldServers[var3].setWorldTime((long)par2);
      }
   }

   public void addTime(ICommandSender par1, int par2) {
      for (int var3 = 0; var3 < MinecraftServer.getServer().worldServers.length; var3++) {
         WorldServer var4 = MinecraftServer.getServer().worldServers[var3];
         var4.setWorldTime(var4.getWorldTime() + (long)par2);
      }
   }
}
