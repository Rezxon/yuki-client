package net.minecraft.command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandHandler implements ICommandManager {
   private static final Logger logger = LogManager.getLogger();
   private final Map commandMap = new HashMap();
   private final Set commandSet = new HashSet();

   @Override
   public int executeCommand(ICommandSender par1, String par2) {
      par2 = par2.trim();
      if (par2.startsWith("/")) {
         par2 = par2.substring(1);
      }

      String[] var3 = par2.split(" ");
      String var4 = var3[0];
      var3 = dropFirstString(var3);
      ICommand var5 = (ICommand)this.commandMap.get(var4);
      int var6 = this.getUsernameIndex(var5, var3);
      int var7 = 0;

      try {
         if (var5 == null) {
            throw new CommandNotFoundException();
         }

         if (var5.canCommandSenderUseCommand(par1)) {
            if (var6 > -1) {
               EntityPlayerMP[] var9 = PlayerSelector.matchPlayers(par1, var3[var6]);
               String var10 = var3[var6];

               for (EntityPlayerMP var14 : var9) {
                  var3[var6] = var14.getCommandSenderName();

                  try {
                     var5.processCommand(par1, var3);
                     var7++;
                  } catch (CommandException var18) {
                     ChatComponentTranslation var16 = new ChatComponentTranslation(var18.getMessage(), var18.getErrorOjbects());
                     var16.getChatStyle().setColor(EnumChatFormatting.RED);
                     par1.addChatMessage(var16);
                  }
               }

               var3[var6] = var10;
            } else {
               try {
                  var5.processCommand(par1, var3);
                  var7++;
               } catch (CommandException var17) {
                  ChatComponentTranslation var26 = new ChatComponentTranslation(var17.getMessage(), var17.getErrorOjbects());
                  var26.getChatStyle().setColor(EnumChatFormatting.RED);
                  par1.addChatMessage(var26);
               }
            }
         } else {
            ChatComponentTranslation var27 = new ChatComponentTranslation("commands.generic.permission");
            var27.getChatStyle().setColor(EnumChatFormatting.RED);
            par1.addChatMessage(var27);
         }
      } catch (WrongUsageException var19) {
         ChatComponentTranslation var25 = new ChatComponentTranslation(
            "commands.generic.usage", new ChatComponentTranslation(var19.getMessage(), var19.getErrorOjbects())
         );
         var25.getChatStyle().setColor(EnumChatFormatting.RED);
         par1.addChatMessage(var25);
      } catch (CommandException var20) {
         ChatComponentTranslation var24 = new ChatComponentTranslation(var20.getMessage(), var20.getErrorOjbects());
         var24.getChatStyle().setColor(EnumChatFormatting.RED);
         par1.addChatMessage(var24);
      } catch (Throwable var21) {
         ChatComponentTranslation var8 = new ChatComponentTranslation("commands.generic.exception");
         var8.getChatStyle().setColor(EnumChatFormatting.RED);
         par1.addChatMessage(var8);
         logger.error("Couldn't process command: '" + par2 + "'", var21);
      }

      return var7;
   }

   public ICommand registerCommand(ICommand par1) {
      List var2 = par1.getCommandAliases();
      this.commandMap.put(par1.getCommandName(), par1);
      this.commandSet.add(par1);
      if (var2 != null) {
         for (String var4 : (Iterable<String>)(Iterable)var2) {
            ICommand var5 = (ICommand)this.commandMap.get(var4);
            if (var5 == null || !var5.getCommandName().equals(var4)) {
               this.commandMap.put(var4, par1);
            }
         }
      }

      return par1;
   }

   private static String[] dropFirstString(String[] par1) {
      String[] var1 = new String[par1.length - 1];

      for (int var2 = 1; var2 < par1.length; var2++) {
         var1[var2 - 1] = par1[var2];
      }

      return var1;
   }

   @Override
   public List getPossibleCommands(ICommandSender par1, String par2) {
      String[] var3 = par2.split(" ", -1);
      String var4 = var3[0];
      if (var3.length == 1) {
         ArrayList var8 = new ArrayList();

         for (Entry var7 : (Iterable<Entry>)(Iterable)this.commandMap.entrySet()) {
            if (CommandBase.doesStringStartWith(var4, (String)var7.getKey()) && ((ICommand)var7.getValue()).canCommandSenderUseCommand(par1)) {
               var8.add(var7.getKey());
            }
         }

         return var8;
      } else {
         if (var3.length > 1) {
            ICommand var5 = (ICommand)this.commandMap.get(var4);
            if (var5 != null) {
               return var5.addTabCompletionOptions(par1, dropFirstString(var3));
            }
         }

         return null;
      }
   }

   @Override
   public List getPossibleCommands(ICommandSender par1) {
      ArrayList var2 = new ArrayList();

      for (ICommand var4 : (Iterable<ICommand>)(Iterable)this.commandSet) {
         if (var4.canCommandSenderUseCommand(par1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   @Override
   public Map getCommands() {
      return this.commandMap;
   }

   private int getUsernameIndex(ICommand par1, String[] par2) {
      if (par1 == null) {
         return -1;
      } else {
         for (int var3 = 0; var3 < par2.length; var3++) {
            if (par1.isUsernameIndex(par2, var3) && PlayerSelector.matchesMultiplePlayers(par2[var3])) {
               return var3;
            }
         }

         return -1;
      }
   }
}
