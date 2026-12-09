package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings;

public class CommandGameMode extends CommandBase {
   @Override
   public String getCommandName() {
      return "gamemode";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.gamemode.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length > 0) {
         WorldSettings.GameType var3 = this.getGameModeFromCommand(sender, args[0]);
         EntityPlayerMP var4 = args.length >= 2 ? getPlayer(sender, args[1]) : getCommandSenderAsPlayer(sender);
         var4.setGameType(var3);
         var4.fallDistance = 0.0F;
         ChatComponentTranslation var5 = new ChatComponentTranslation("gameMode." + var3.getName());
         if (var4 != sender) {
            notifyOperators(sender, this, 1, "commands.gamemode.success.other", new Object[]{var4.getCommandSenderName(), var5});
         } else {
            notifyOperators(sender, this, 1, "commands.gamemode.success.self", new Object[]{var5});
         }
      } else {
         throw new WrongUsageException("commands.gamemode.usage");
      }
   }

   public WorldSettings.GameType getGameModeFromCommand(ICommandSender par1, String par2) {
      return par2.equalsIgnoreCase(WorldSettings.GameType.SURVIVAL.getName()) || par2.equalsIgnoreCase("s")
         ? WorldSettings.GameType.SURVIVAL
         : (
            par2.equalsIgnoreCase(WorldSettings.GameType.CREATIVE.getName()) || par2.equalsIgnoreCase("c")
               ? WorldSettings.GameType.CREATIVE
               : (
                  !par2.equalsIgnoreCase(WorldSettings.GameType.ADVENTURE.getName()) && !par2.equalsIgnoreCase("a")
                     ? WorldSettings.getGameTypeById(parseIntBounded(par1, par2, 0, WorldSettings.GameType.values().length - 2))
                     : WorldSettings.GameType.ADVENTURE
               )
         );
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 1
         ? getListOfStringsMatchingLastWord(args, new String[]{"survival", "creative", "adventure"})
         : (args.length == 2 ? getListOfStringsMatchingLastWord(args, this.getListOfPlayerUsernames()) : null);
   }

   public String[] getListOfPlayerUsernames() {
      return MinecraftServer.getServer().getAllUsernames();
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1;
   }
}
