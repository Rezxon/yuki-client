package net.minecraft.command.server;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;

public class CommandAchievement extends CommandBase {
   @Override
   public String getCommandName() {
      return "achievement";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.achievement.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length >= 2) {
         StatBase var3 = StatList.getOneShotStat(args[1]);
         if (var3 == null && !args[1].equals("*")) {
            throw new CommandException("commands.achievement.unknownAchievement", args[1]);
         }

         EntityPlayerMP var4;
         if (args.length >= 3) {
            var4 = getPlayer(sender, args[2]);
         } else {
            var4 = getCommandSenderAsPlayer(sender);
         }

         if (args[0].equalsIgnoreCase("give")) {
            if (var3 == null) {
               for (Achievement var6 : (Iterable<Achievement>)(Iterable)AchievementList.achievementList) {
                  var4.triggerAchievement(var6);
               }

               notifyOperators(sender, this, "commands.achievement.give.success.all", new Object[]{var4.getCommandSenderName()});
            } else {
               if (var3 instanceof Achievement) {
                  Achievement var9 = (Achievement)var3;

                  ArrayList var10;
                  for (var10 = Lists.newArrayList();
                     var9.parentAchievement != null && !var4.getStatFile().hasAchievementUnlocked(var9.parentAchievement);
                     var9 = var9.parentAchievement
                  ) {
                     var10.add(var9.parentAchievement);
                  }

                  for (Achievement var8 : (Iterable<Achievement>)(Iterable)Lists.reverse(var10)) {
                     var4.triggerAchievement(var8);
                  }
               }

               var4.triggerAchievement(var3);
               notifyOperators(sender, this, "commands.achievement.give.success.one", new Object[]{var4.getCommandSenderName(), var3.func_150955_j()});
            }

            return;
         }
      }

      throw new WrongUsageException("commands.achievement.usage");
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (args.length == 1) {
         return getListOfStringsMatchingLastWord(args, new String[]{"give"});
      } else if (args.length != 2) {
         return args.length == 3 ? getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames()) : null;
      } else {
         ArrayList var3 = Lists.newArrayList();

         for (StatBase var5 : (Iterable<StatBase>)(Iterable)StatList.allStats) {
            var3.add(var5.statId);
         }

         return getListOfStringsFromIterableMatchingLastWord(args, var3);
      }
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return index == 2;
   }
}
