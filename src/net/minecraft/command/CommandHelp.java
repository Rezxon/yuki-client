package net.minecraft.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

public class CommandHelp extends CommandBase {
   @Override
   public String getCommandName() {
      return "help";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.help.usage";
   }

   @Override
   public List getCommandAliases() {
      return Arrays.asList("?");
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      List var3 = this.getSortedPossibleCommands(sender);
      byte var4 = 7;
      int var5 = (var3.size() - 1) / var4;
      boolean var6 = false;

      int var7;
      try {
         var7 = args.length == 0 ? 0 : parseIntBounded(sender, args[0], 1, var5 + 1) - 1;
      } catch (NumberInvalidException var13) {
         Map var9 = this.getCommands();
         ICommand var10 = (ICommand)var9.get(args[0]);
         if (var10 != null) {
            throw new WrongUsageException(var10.getCommandUsage(sender));
         }

         if (MathHelper.parseIntWithDefault(args[0], -1) != -1) {
            throw var13;
         }

         throw new CommandNotFoundException();
      }

      int var8 = Math.min((var7 + 1) * var4, var3.size());
      ChatComponentTranslation var14 = new ChatComponentTranslation("commands.help.header", var7 + 1, var5 + 1);
      var14.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
      sender.addChatMessage(var14);

      for (int var15 = var7 * var4; var15 < var8; var15++) {
         ICommand var11 = (ICommand)var3.get(var15);
         ChatComponentTranslation var12 = new ChatComponentTranslation(var11.getCommandUsage(sender));
         var12.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + var11.getCommandName() + " "));
         sender.addChatMessage(var12);
      }

      if (var7 == 0 && sender instanceof EntityPlayer) {
         ChatComponentTranslation var16 = new ChatComponentTranslation("commands.help.footer");
         var16.getChatStyle().setColor(EnumChatFormatting.GREEN);
         sender.addChatMessage(var16);
      }
   }

   public List getSortedPossibleCommands(ICommandSender par1) {
      List var2 = MinecraftServer.getServer().getCommandManager().getPossibleCommands(par1);
      Collections.sort(var2);
      return var2;
   }

   public Map getCommands() {
      return MinecraftServer.getServer().getCommandManager().getCommands();
   }
}
