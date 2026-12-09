package net.minecraft.command;

import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;

public class CommandSetSpawnpoint extends CommandBase {
   @Override
   public String getCommandName() {
      return "spawnpoint";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.spawnpoint.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      EntityPlayerMP var3 = args.length == 0 ? getCommandSenderAsPlayer(sender) : getPlayer(sender, args[0]);
      if (args.length == 4) {
         if (var3.worldObj != null) {
            byte var4 = 1;
            int var5 = 30000000;
            int var6 = var4 + 1;
            int var7 = parseIntBounded(sender, args[var4], -var5, var5);
            int var8 = parseIntBounded(sender, args[var6++], 0, 256);
            int var9 = parseIntBounded(sender, args[var6++], -var5, var5);
            var3.setSpawnChunk(new ChunkCoordinates(var7, var8, var9), true);
            notifyOperators(sender, this, "commands.spawnpoint.success", new Object[]{var3.getCommandSenderName(), var7, var8, var9});
         }
      } else {
         if (args.length > 1) {
            throw new WrongUsageException("commands.spawnpoint.usage");
         }

         ChunkCoordinates var10 = var3.getCommandSenderPosition();
         var3.setSpawnChunk(var10, true);
         notifyOperators(sender, this, "commands.spawnpoint.success", new Object[]{var3.getCommandSenderName(), var10.posX, var10.posY, var10.posZ});
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length != 1 && args.length != 2 ? null : getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return index == 0;
   }
}
