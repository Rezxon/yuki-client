package net.minecraft.command.server;

import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.IPBanEntry;
import net.minecraft.util.IChatComponent;

public class CommandBanIp extends CommandBase {
   public static final Pattern field_147211_a = Pattern.compile(
      "^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$"
   );

   @Override
   public String getCommandName() {
      return "ban-ip";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 3;
   }

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return MinecraftServer.getServer().getConfigurationManager().getBannedIPs().isLanServer() && super.canCommandSenderUseCommand(sender);
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.banip.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length >= 1 && args[0].length() > 1) {
         Matcher var3 = field_147211_a.matcher(args[0]);
         IChatComponent var4 = null;
         if (args.length >= 2) {
            var4 = getChatComponentFromNthArg(sender, args, 1);
         }

         if (var3.matches()) {
            this.func_147210_a(sender, args[0], var4 == null ? null : var4.getUnformattedText());
         } else {
            EntityPlayerMP var5 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(args[0]);
            if (var5 == null) {
               throw new PlayerNotFoundException("commands.banip.invalid");
            }

            this.func_147210_a(sender, var5.getPlayerIP(), var4 == null ? null : var4.getUnformattedText());
         }
      } else {
         throw new WrongUsageException("commands.banip.usage");
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 1 ? getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames()) : null;
   }

   public void func_147210_a(ICommandSender par1, String par2, String par3) {
      IPBanEntry var4 = new IPBanEntry(par2, (Date)null, par1.getCommandSenderName(), (Date)null, par3);
      MinecraftServer.getServer().getConfigurationManager().getBannedIPs().addEntry(var4);
      List var5 = MinecraftServer.getServer().getConfigurationManager().getPlayersMatchingAddress(par2);
      String[] var6 = new String[var5.size()];
      int var7 = 0;

      for (EntityPlayerMP var8 : (Iterable<EntityPlayerMP>)(Iterable)var5) {
         var8.playerNetServerHandler.kickPlayerFromServer("You have been IP banned.");
         var6[var7++] = var8.getCommandSenderName();
      }

      if (var5.isEmpty()) {
         notifyOperators(par1, this, "commands.banip.success", new Object[]{par2});
      } else {
         notifyOperators(par1, this, "commands.banip.success.players", new Object[]{par2, joinNiceString(var6)});
      }
   }
}
