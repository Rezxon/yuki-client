package net.minecraft.command.server;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

public class CommandScoreboard extends CommandBase {
   @Override
   public String getCommandName() {
      return "scoreboard";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.scoreboard.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length >= 1) {
         if (args[0].equalsIgnoreCase("objectives")) {
            if (args.length == 1) {
               throw new WrongUsageException("commands.scoreboard.objectives.usage");
            }

            if (args[1].equalsIgnoreCase("list")) {
               this.listObjectives(sender);
            } else if (args[1].equalsIgnoreCase("add")) {
               if (args.length < 4) {
                  throw new WrongUsageException("commands.scoreboard.objectives.add.usage");
               }

               this.addObjective(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("remove")) {
               if (args.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.objectives.remove.usage");
               }

               this.removeObjective(sender, args[2]);
            } else {
               if (!args[1].equalsIgnoreCase("setdisplay")) {
                  throw new WrongUsageException("commands.scoreboard.objectives.usage");
               }

               if (args.length != 3 && args.length != 4) {
                  throw new WrongUsageException("commands.scoreboard.objectives.setdisplay.usage");
               }

               this.setObjectiveDisplay(sender, args, 2);
            }

            return;
         }

         if (args[0].equalsIgnoreCase("players")) {
            if (args.length == 1) {
               throw new WrongUsageException("commands.scoreboard.players.usage");
            }

            if (args[1].equalsIgnoreCase("list")) {
               if (args.length > 3) {
                  throw new WrongUsageException("commands.scoreboard.players.list.usage");
               }

               this.listPlayers(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("add")) {
               if (args.length != 5) {
                  throw new WrongUsageException("commands.scoreboard.players.add.usage");
               }

               this.setPlayer(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("remove")) {
               if (args.length != 5) {
                  throw new WrongUsageException("commands.scoreboard.players.remove.usage");
               }

               this.setPlayer(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("set")) {
               if (args.length != 5) {
                  throw new WrongUsageException("commands.scoreboard.players.set.usage");
               }

               this.setPlayer(sender, args, 2);
            } else {
               if (!args[1].equalsIgnoreCase("reset")) {
                  throw new WrongUsageException("commands.scoreboard.players.usage");
               }

               if (args.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.players.reset.usage");
               }

               this.resetPlayers(sender, args, 2);
            }

            return;
         }

         if (args[0].equalsIgnoreCase("teams")) {
            if (args.length == 1) {
               throw new WrongUsageException("commands.scoreboard.teams.usage");
            }

            if (args[1].equalsIgnoreCase("list")) {
               if (args.length > 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.list.usage");
               }

               this.listTeams(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("add")) {
               if (args.length < 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.add.usage");
               }

               this.addTeam(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("remove")) {
               if (args.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.remove.usage");
               }

               this.removeTeam(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("empty")) {
               if (args.length != 3) {
                  throw new WrongUsageException("commands.scoreboard.teams.empty.usage");
               }

               this.emptyTeam(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("join")) {
               if (args.length < 4 && (args.length != 3 || !(sender instanceof EntityPlayer))) {
                  throw new WrongUsageException("commands.scoreboard.teams.join.usage");
               }

               this.joinTeam(sender, args, 2);
            } else if (args[1].equalsIgnoreCase("leave")) {
               if (args.length < 3 && !(sender instanceof EntityPlayer)) {
                  throw new WrongUsageException("commands.scoreboard.teams.leave.usage");
               }

               this.leaveTeam(sender, args, 2);
            } else {
               if (!args[1].equalsIgnoreCase("option")) {
                  throw new WrongUsageException("commands.scoreboard.teams.usage");
               }

               if (args.length != 4 && args.length != 5) {
                  throw new WrongUsageException("commands.scoreboard.teams.option.usage");
               }

               this.setTeamOption(sender, args, 2);
            }

            return;
         }
      }

      throw new WrongUsageException("commands.scoreboard.usage");
   }

   public Scoreboard getScoreboard() {
      return MinecraftServer.getServer().worldServerForDimension(0).getScoreboard();
   }

   public ScoreObjective func_147189_a(String name, boolean edit) {
      Scoreboard var3 = this.getScoreboard();
      ScoreObjective var4 = var3.getObjective(name);
      if (var4 == null) {
         throw new CommandException("commands.scoreboard.objectiveNotFound", name);
      } else if (edit && var4.getCriteria().isReadOnly()) {
         throw new CommandException("commands.scoreboard.objectiveReadOnly", name);
      } else {
         return var4;
      }
   }

   public ScorePlayerTeam func_147183_a(String name) {
      Scoreboard var2 = this.getScoreboard();
      ScorePlayerTeam var3 = var2.getTeam(name);
      if (var3 == null) {
         throw new CommandException("commands.scoreboard.teamNotFound", name);
      } else {
         return var3;
      }
   }

   public void addObjective(ICommandSender sender, String[] args, int index) {
      String var4 = args[index++];
      String var5 = args[index++];
      Scoreboard var6 = this.getScoreboard();
      IScoreObjectiveCriteria var7 = (IScoreObjectiveCriteria)IScoreObjectiveCriteria.INSTANCES.get(var5);
      if (var7 == null) {
         throw new WrongUsageException("commands.scoreboard.objectives.add.wrongType", var5);
      } else if (var6.getObjective(var4) != null) {
         throw new CommandException("commands.scoreboard.objectives.add.alreadyExists", var4);
      } else if (var4.length() > 16) {
         throw new SyntaxErrorException("commands.scoreboard.objectives.add.tooLong", var4, 16);
      } else if (var4.length() == 0) {
         throw new WrongUsageException("commands.scoreboard.objectives.add.usage");
      } else {
         if (args.length > index) {
            String var8 = getChatComponentFromNthArg(sender, args, index).getUnformattedText();
            if (var8.length() > 32) {
               throw new SyntaxErrorException("commands.scoreboard.objectives.add.displayTooLong", var8, 32);
            }

            if (var8.length() > 0) {
               var6.addScoreObjective(var4, var7).setDisplayName(var8);
            } else {
               var6.addScoreObjective(var4, var7);
            }
         } else {
            var6.addScoreObjective(var4, var7);
         }

         notifyOperators(sender, this, "commands.scoreboard.objectives.add.success", new Object[]{var4});
      }
   }

   public void addTeam(ICommandSender var1, String[] var2, int var3) {
      String var4 = var2[var3++];
      Scoreboard var5 = this.getScoreboard();
      if (var5.getTeam(var4) != null) {
         throw new CommandException("commands.scoreboard.teams.add.alreadyExists", var4);
      } else if (var4.length() > 16) {
         throw new SyntaxErrorException("commands.scoreboard.teams.add.tooLong", var4, 16);
      } else if (var4.length() == 0) {
         throw new WrongUsageException("commands.scoreboard.teams.add.usage");
      } else {
         if (var2.length > var3) {
            String var6 = getChatComponentFromNthArg(var1, var2, var3).getUnformattedText();
            if (var6.length() > 32) {
               throw new SyntaxErrorException("commands.scoreboard.teams.add.displayTooLong", var6, 32);
            }

            if (var6.length() > 0) {
               var5.createTeam(var4).setTeamName(var6);
            } else {
               var5.createTeam(var4);
            }
         } else {
            var5.createTeam(var4);
         }

         notifyOperators(var1, this, "commands.scoreboard.teams.add.success", new Object[]{var4});
      }
   }

   public void setTeamOption(ICommandSender var1, String[] var2, int var3) {
      ScorePlayerTeam var4 = this.func_147183_a(var2[var3++]);
      if (var4 != null) {
         String var5 = var2[var3++].toLowerCase();
         if (!var5.equalsIgnoreCase("color") && !var5.equalsIgnoreCase("friendlyfire") && !var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
            throw new WrongUsageException("commands.scoreboard.teams.option.usage");
         }

         if (var2.length == 4) {
            if (var5.equalsIgnoreCase("color")) {
               throw new WrongUsageException(
                  "commands.scoreboard.teams.option.noValue", var5, joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false))
               );
            }

            if (!var5.equalsIgnoreCase("friendlyfire") && !var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
               throw new WrongUsageException("commands.scoreboard.teams.option.usage");
            }

            throw new WrongUsageException("commands.scoreboard.teams.option.noValue", var5, joinNiceStringFromCollection(Arrays.asList("true", "false")));
         }

         String var6 = var2[var3++];
         if (var5.equalsIgnoreCase("color")) {
            EnumChatFormatting var7 = EnumChatFormatting.getValueByName(var6);
            if (var7 == null || var7.isFancyStyling()) {
               throw new WrongUsageException(
                  "commands.scoreboard.teams.option.noValue", var5, joinNiceStringFromCollection(EnumChatFormatting.getValidValues(true, false))
               );
            }

            var4.setNamePrefix(var7.toString());
            var4.setNameSuffix(EnumChatFormatting.RESET.toString());
         } else if (var5.equalsIgnoreCase("friendlyfire")) {
            if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", var5, joinNiceStringFromCollection(Arrays.asList("true", "false")));
            }

            var4.setAllowFriendlyFire(var6.equalsIgnoreCase("true"));
         } else if (var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
            if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
               throw new WrongUsageException("commands.scoreboard.teams.option.noValue", var5, joinNiceStringFromCollection(Arrays.asList("true", "false")));
            }

            var4.setSeeFriendlyInvisiblesEnabled(var6.equalsIgnoreCase("true"));
         }

         notifyOperators(var1, this, "commands.scoreboard.teams.option.success", new Object[]{var5, var4.getRegisteredName(), var6});
      }
   }

   public void removeTeam(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      ScorePlayerTeam var5 = this.func_147183_a(var2[var3++]);
      if (var5 != null) {
         var4.removeTeam(var5);
         notifyOperators(var1, this, "commands.scoreboard.teams.remove.success", new Object[]{var5.getRegisteredName()});
      }
   }

   public void listTeams(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      if (var2.length > var3) {
         ScorePlayerTeam var5 = this.func_147183_a(var2[var3++]);
         if (var5 == null) {
            return;
         }

         Collection var6 = var5.getMembershipCollection();
         if (var6.size() <= 0) {
            throw new CommandException("commands.scoreboard.teams.list.player.empty", var5.getRegisteredName());
         }

         ChatComponentTranslation var7 = new ChatComponentTranslation("commands.scoreboard.teams.list.player.count", var6.size(), var5.getRegisteredName());
         var7.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var7);
         var1.addChatMessage(new ChatComponentText(joinNiceString(var6.toArray())));
      } else {
         Collection var10 = var4.getTeams();
         if (var10.size() <= 0) {
            throw new CommandException("commands.scoreboard.teams.list.empty");
         }

         ChatComponentTranslation var11 = new ChatComponentTranslation("commands.scoreboard.teams.list.count", var10.size());
         var11.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var11);

         for (ScorePlayerTeam var8 : (Iterable<ScorePlayerTeam>)(Iterable)var10) {
            var1.addChatMessage(
               new ChatComponentTranslation(
                  "commands.scoreboard.teams.list.entry", var8.getRegisteredName(), var8.func_96669_c(), var8.getMembershipCollection().size()
               )
            );
         }
      }
   }

   public void joinTeam(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      String var5 = var2[var3++];
      HashSet var6 = new HashSet();
      HashSet var7 = new HashSet();
      if (var1 instanceof EntityPlayer && var3 == var2.length) {
         String var10 = getCommandSenderAsPlayer(var1).getCommandSenderName();
         if (var4.func_151392_a(var10, var5)) {
            var6.add(var10);
         } else {
            var7.add(var10);
         }
      } else {
         while (var3 < var2.length) {
            String var8 = getPlayerName(var1, var2[var3++]);
            if (var4.func_151392_a(var8, var5)) {
               var6.add(var8);
            } else {
               var7.add(var8);
            }
         }
      }

      if (!var6.isEmpty()) {
         notifyOperators(var1, this, "commands.scoreboard.teams.join.success", new Object[]{var6.size(), var5, joinNiceString(var6.toArray(new String[0]))});
      }

      if (!var7.isEmpty()) {
         throw new CommandException("commands.scoreboard.teams.join.failure", var7.size(), var5, joinNiceString(var7.toArray(new String[0])));
      }
   }

   public void leaveTeam(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      HashSet var5 = new HashSet();
      HashSet var6 = new HashSet();
      if (var1 instanceof EntityPlayer && var3 == var2.length) {
         String var8 = getCommandSenderAsPlayer(var1).getCommandSenderName();
         if (var4.removePlayerFromTeams(var8)) {
            var5.add(var8);
         } else {
            var6.add(var8);
         }
      } else {
         while (var3 < var2.length) {
            String var7 = getPlayerName(var1, var2[var3++]);
            if (var4.removePlayerFromTeams(var7)) {
               var5.add(var7);
            } else {
               var6.add(var7);
            }
         }
      }

      if (!var5.isEmpty()) {
         notifyOperators(var1, this, "commands.scoreboard.teams.leave.success", new Object[]{var5.size(), joinNiceString(var5.toArray(new String[0]))});
      }

      if (!var6.isEmpty()) {
         throw new CommandException("commands.scoreboard.teams.leave.failure", var6.size(), joinNiceString(var6.toArray(new String[0])));
      }
   }

   public void emptyTeam(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      ScorePlayerTeam var5 = this.func_147183_a(var2[var3++]);
      if (var5 != null) {
         ArrayList var6 = new ArrayList(var5.getMembershipCollection());
         if (var6.isEmpty()) {
            throw new CommandException("commands.scoreboard.teams.empty.alreadyEmpty", var5.getRegisteredName());
         }

         for (String var8 : (Iterable<String>)(Iterable)var6) {
            var4.removePlayerFromTeam(var8, var5);
         }

         notifyOperators(var1, this, "commands.scoreboard.teams.empty.success", new Object[]{var6.size(), var5.getRegisteredName()});
      }
   }

   public void removeObjective(ICommandSender var1, String var2) {
      Scoreboard var3 = this.getScoreboard();
      ScoreObjective var4 = this.func_147189_a(var2, false);
      var3.func_96519_k(var4);
      notifyOperators(var1, this, "commands.scoreboard.objectives.remove.success", new Object[]{var2});
   }

   public void listObjectives(ICommandSender var1) {
      Scoreboard var2 = this.getScoreboard();
      Collection var3 = var2.getScoreObjectives();
      if (var3.size() <= 0) {
         throw new CommandException("commands.scoreboard.objectives.list.empty");
      } else {
         ChatComponentTranslation var4 = new ChatComponentTranslation("commands.scoreboard.objectives.list.count", var3.size());
         var4.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var4);

         for (ScoreObjective var6 : (Iterable<ScoreObjective>)(Iterable)var3) {
            var1.addChatMessage(
               new ChatComponentTranslation("commands.scoreboard.objectives.list.entry", var6.getName(), var6.getDisplayName(), var6.getCriteria().getName())
            );
         }
      }
   }

   public void setObjectiveDisplay(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      String var5 = var2[var3++];
      int var6 = Scoreboard.getObjectiveDisplaySlotNumber(var5);
      ScoreObjective var7 = null;
      if (var2.length == 4) {
         var7 = this.func_147189_a(var2[var3++], false);
      }

      if (var6 < 0) {
         throw new CommandException("commands.scoreboard.objectives.setdisplay.invalidSlot", var5);
      } else {
         var4.setObjectiveInDisplaySlot(var6, var7);
         if (var7 != null) {
            notifyOperators(
               var1, this, "commands.scoreboard.objectives.setdisplay.successSet", new Object[]{Scoreboard.getObjectiveDisplaySlot(var6), var7.getName()}
            );
         } else {
            notifyOperators(var1, this, "commands.scoreboard.objectives.setdisplay.successCleared", new Object[]{Scoreboard.getObjectiveDisplaySlot(var6)});
         }
      }
   }

   public void listPlayers(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      if (var2.length > var3) {
         String var5 = getPlayerName(var1, var2[var3++]);
         Map var6 = var4.func_96510_d(var5);
         if (var6.size() <= 0) {
            throw new CommandException("commands.scoreboard.players.list.player.empty", var5);
         }

         ChatComponentTranslation var7 = new ChatComponentTranslation("commands.scoreboard.players.list.player.count", var6.size(), var5);
         var7.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var7);

         for (Score var9 : (Iterable<Score>)(Iterable)var6.values()) {
            var1.addChatMessage(
               new ChatComponentTranslation(
                  "commands.scoreboard.players.list.player.entry", var9.getScorePoints(), var9.func_96645_d().getDisplayName(), var9.func_96645_d().getName()
               )
            );
         }
      } else {
         Collection var11 = var4.getObjectiveNames();
         if (var11.size() <= 0) {
            throw new CommandException("commands.scoreboard.players.list.empty");
         }

         ChatComponentTranslation var12 = new ChatComponentTranslation("commands.scoreboard.players.list.count", var11.size());
         var12.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
         var1.addChatMessage(var12);
         var1.addChatMessage(new ChatComponentText(joinNiceString(var11.toArray())));
      }
   }

   public void setPlayer(ICommandSender var1, String[] var2, int var3) {
      String var4 = var2[var3 - 1];
      String var5 = getPlayerName(var1, var2[var3++]);
      ScoreObjective var6 = this.func_147189_a(var2[var3++], true);
      int var7 = var4.equalsIgnoreCase("set") ? parseInt(var1, var2[var3++]) : parseIntWithMin(var1, var2[var3++], 1);
      Scoreboard var8 = this.getScoreboard();
      Score var9 = var8.getValueFromObjective(var5, var6);
      if (var4.equalsIgnoreCase("set")) {
         var9.setScorePoints(var7);
      } else if (var4.equalsIgnoreCase("add")) {
         var9.increseScore(var7);
      } else {
         var9.decreaseScore(var7);
      }

      notifyOperators(var1, this, "commands.scoreboard.players.set.success", new Object[]{var6.getName(), var5, var9.getScorePoints()});
   }

   public void resetPlayers(ICommandSender var1, String[] var2, int var3) {
      Scoreboard var4 = this.getScoreboard();
      String var5 = getPlayerName(var1, var2[var3++]);
      var4.func_96515_c(var5);
      notifyOperators(var1, this, "commands.scoreboard.players.reset.success", new Object[]{var5});
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      if (args.length == 1) {
         return getListOfStringsMatchingLastWord(args, new String[]{"objectives", "players", "teams"});
      } else {
         if (args[0].equalsIgnoreCase("objectives")) {
            if (args.length == 2) {
               return getListOfStringsMatchingLastWord(args, new String[]{"list", "add", "remove", "setdisplay"});
            }

            if (args[1].equalsIgnoreCase("add")) {
               if (args.length == 4) {
                  Set var3 = IScoreObjectiveCriteria.INSTANCES.keySet();
                  return getListOfStringsFromIterableMatchingLastWord(args, var3);
               }
            } else if (args[1].equalsIgnoreCase("remove")) {
               if (args.length == 3) {
                  return getListOfStringsFromIterableMatchingLastWord(args, this.func_147184_a(false));
               }
            } else if (args[1].equalsIgnoreCase("setdisplay")) {
               if (args.length == 3) {
                  return getListOfStringsMatchingLastWord(args, new String[]{"list", "sidebar", "belowName"});
               }

               if (args.length == 4) {
                  return getListOfStringsFromIterableMatchingLastWord(args, this.func_147184_a(false));
               }
            }
         } else if (args[0].equalsIgnoreCase("players")) {
            if (args.length == 2) {
               return getListOfStringsMatchingLastWord(args, new String[]{"set", "add", "remove", "reset", "list"});
            }

            if (!args[1].equalsIgnoreCase("set") && !args[1].equalsIgnoreCase("add") && !args[1].equalsIgnoreCase("remove")) {
               if ((args[1].equalsIgnoreCase("reset") || args[1].equalsIgnoreCase("list")) && args.length == 3) {
                  return getListOfStringsFromIterableMatchingLastWord(args, this.getScoreboard().getObjectiveNames());
               }
            } else {
               if (args.length == 3) {
                  return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
               }

               if (args.length == 4) {
                  return getListOfStringsFromIterableMatchingLastWord(args, this.func_147184_a(true));
               }
            }
         } else if (args[0].equalsIgnoreCase("teams")) {
            if (args.length == 2) {
               return getListOfStringsMatchingLastWord(args, new String[]{"add", "remove", "join", "leave", "empty", "list", "option"});
            }

            if (args[1].equalsIgnoreCase("join")) {
               if (args.length == 3) {
                  return getListOfStringsFromIterableMatchingLastWord(args, this.getScoreboard().getTeamNames());
               }

               if (args.length >= 4) {
                  return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
               }
            } else {
               if (args[1].equalsIgnoreCase("leave")) {
                  return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
               }

               if (!args[1].equalsIgnoreCase("empty") && !args[1].equalsIgnoreCase("list") && !args[1].equalsIgnoreCase("remove")) {
                  if (args[1].equalsIgnoreCase("option")) {
                     if (args.length == 3) {
                        return getListOfStringsFromIterableMatchingLastWord(args, this.getScoreboard().getTeamNames());
                     }

                     if (args.length == 4) {
                        return getListOfStringsMatchingLastWord(args, new String[]{"color", "friendlyfire", "seeFriendlyInvisibles"});
                     }

                     if (args.length == 5) {
                        if (args[3].equalsIgnoreCase("color")) {
                           return getListOfStringsFromIterableMatchingLastWord(args, EnumChatFormatting.getValidValues(true, false));
                        }

                        if (args[3].equalsIgnoreCase("friendlyfire") || args[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                           return getListOfStringsMatchingLastWord(args, new String[]{"true", "false"});
                        }
                     }
                  }
               } else if (args.length == 3) {
                  return getListOfStringsFromIterableMatchingLastWord(args, this.getScoreboard().getTeamNames());
               }
            }
         }

         return null;
      }
   }

   public List func_147184_a(boolean par1) {
      Collection var2 = this.getScoreboard().getScoreObjectives();
      ArrayList var3 = new ArrayList();

      for (ScoreObjective var5 : (Iterable<ScoreObjective>)(Iterable)var2) {
         if (!par1 || !var5.getCriteria().isReadOnly()) {
            var3.add(var5.getName());
         }
      }

      return var3;
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return args[0].equalsIgnoreCase("players") ? index == 2 : (!args[0].equalsIgnoreCase("teams") ? false : index == 2 || index == 3);
   }
}
