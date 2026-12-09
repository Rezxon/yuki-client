package net.minecraft.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.EnumDifficulty;

public class CommandDifficulty extends CommandBase {
   @Override
   public String getCommandName() {
      return "difficulty";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.difficulty.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length > 0) {
         EnumDifficulty var3 = this.func_147201_h(sender, args[0]);
         MinecraftServer.getServer().setDifficultyForAllWorlds(var3);
         notifyOperators(sender, this, "commands.difficulty.success", new Object[]{new ChatComponentTranslation(var3.getDifficultyResourceKey())});
      } else {
         throw new WrongUsageException("commands.difficulty.usage");
      }
   }

   public EnumDifficulty func_147201_h(ICommandSender par1, String par2) {
      return par2.equalsIgnoreCase("peaceful") || par2.equalsIgnoreCase("p")
         ? EnumDifficulty.PEACEFUL
         : (
            par2.equalsIgnoreCase("easy") || par2.equalsIgnoreCase("e")
               ? EnumDifficulty.EASY
               : (
                  !par2.equalsIgnoreCase("normal") && !par2.equalsIgnoreCase("n")
                     ? (
                        !par2.equalsIgnoreCase("hard") && !par2.equalsIgnoreCase("h")
                           ? EnumDifficulty.getDifficultyEnum(parseIntBounded(par1, par2, 0, 3))
                           : EnumDifficulty.HARD
                     )
                     : EnumDifficulty.NORMAL
               )
         );
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 1 ? getListOfStringsMatchingLastWord(args, new String[]{"peaceful", "easy", "normal", "hard"}) : null;
   }
}
