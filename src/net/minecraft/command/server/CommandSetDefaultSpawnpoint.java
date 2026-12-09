package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.ChunkCoordinates;

public class CommandSetDefaultSpawnpoint extends CommandBase {
   @Override
   public String getCommandName() {
      return "setworldspawn";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.setworldspawn.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length == 3) {
         if (sender.getEntityWorld() == null) {
            throw new WrongUsageException("commands.setworldspawn.usage");
         }

         byte var3 = 0;
         int var4 = var3 + 1;
         int var5 = parseIntBounded(sender, args[var3], -30000000, 30000000);
         int var6 = parseIntBounded(sender, args[var4++], 0, 256);
         int var7 = parseIntBounded(sender, args[var4++], -30000000, 30000000);
         sender.getEntityWorld().setSpawnLocation(var5, var6, var7);
         notifyOperators(sender, this, "commands.setworldspawn.success", new Object[]{var5, var6, var7});
      } else {
         if (args.length != 0) {
            throw new WrongUsageException("commands.setworldspawn.usage");
         }

         ChunkCoordinates var8 = getCommandSenderAsPlayer(sender).getCommandSenderPosition();
         sender.getEntityWorld().setSpawnLocation(var8.posX, var8.posY, var8.posZ);
         notifyOperators(sender, this, "commands.setworldspawn.success", new Object[]{var8.posX, var8.posY, var8.posZ});
      }
   }
}
