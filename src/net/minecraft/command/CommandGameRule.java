package net.minecraft.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.GameRules;

public class CommandGameRule extends CommandBase {
   @Override
   public String getCommandName() {
      return "gamerule";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.gamerule.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length == 2) {
         String var3 = args[0];
         String var4 = args[1];
         GameRules var5 = this.getGameRules();
         if (var5.hasRule(var3)) {
            var5.setOrCreateGameRule(var3, var4);
            notifyOperators(sender, this, "commands.gamerule.success", new Object[0]);
         } else {
            notifyOperators(sender, this, "commands.gamerule.norule", new Object[]{var3});
         }
      } else if (args.length == 1) {
         String var6 = args[0];
         GameRules var7 = this.getGameRules();
         if (var7.hasRule(var6)) {
            String var9 = var7.getGameRuleStringValue(var6);
            sender.addChatMessage(new ChatComponentText(var6).appendText(" = ").appendText(var9));
         } else {
            notifyOperators(sender, this, "commands.gamerule.norule", new Object[]{var6});
         }
      } else {
         if (args.length != 0) {
            throw new WrongUsageException("commands.gamerule.usage");
         }

         GameRules var8 = this.getGameRules();
         sender.addChatMessage(new ChatComponentText(joinNiceString(var8.getRules())));
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 1
         ? getListOfStringsMatchingLastWord(args, this.getGameRules().getRules())
         : (args.length == 2 ? getListOfStringsMatchingLastWord(args, new String[]{"true", "false"}) : null);
   }

   private GameRules getGameRules() {
      return MinecraftServer.getServer().worldServerForDimension(0).getGameRules();
   }
}
