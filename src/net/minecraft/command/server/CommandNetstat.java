package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.NetworkStatistics;
import net.minecraft.util.ChatComponentText;

public class CommandNetstat extends CommandBase {
   @Override
   public String getCommandName() {
      return "netstat";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.players.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (sender instanceof EntityPlayer) {
         sender.addChatMessage(new ChatComponentText("Command is not available for players"));
      } else if (args.length <= 0 || args[0].length() <= 1) {
         String var9 = "reads: " + NetworkManager.STATISTICS.func_152465_a();
         var9 = var9 + ", writes: " + NetworkManager.STATISTICS.func_152471_b();
         sender.addChatMessage(new ChatComponentText(var9));
      } else if ("hottest-read".equals(args[0])) {
         sender.addChatMessage(new ChatComponentText(NetworkManager.STATISTICS.func_152477_e().toString()));
      } else if ("hottest-write".equals(args[0])) {
         sender.addChatMessage(new ChatComponentText(NetworkManager.STATISTICS.func_152475_g().toString()));
      } else if ("most-read".equals(args[0])) {
         sender.addChatMessage(new ChatComponentText(NetworkManager.STATISTICS.func_152467_f().toString()));
      } else if ("most-write".equals(args[0])) {
         sender.addChatMessage(new ChatComponentText(NetworkManager.STATISTICS.func_152470_h().toString()));
      } else if ("packet-read".equals(args[0])) {
         if (args.length > 1 && args[1].length() > 0) {
            try {
               int var4 = Integer.parseInt(args[1].trim());
               NetworkStatistics.PacketStat var3 = NetworkManager.STATISTICS.func_152466_a(var4);
               this.func_152375_a(sender, var4, var3);
            } catch (Exception var7) {
               sender.addChatMessage(new ChatComponentText("Packet " + args[1] + " not found!"));
            }
         } else {
            sender.addChatMessage(new ChatComponentText("Packet id is missing"));
         }
      } else if ("packet-write".equals(args[0])) {
         if (args.length > 1 && args[1].length() > 0) {
            try {
               int var11 = Integer.parseInt(args[1].trim());
               NetworkStatistics.PacketStat var8 = NetworkManager.STATISTICS.func_152468_b(var11);
               this.func_152375_a(sender, var11, var8);
            } catch (Exception var6) {
               sender.addChatMessage(new ChatComponentText("Packet " + args[1] + " not found!"));
            }
         } else {
            sender.addChatMessage(new ChatComponentText("Packet id is missing"));
         }
      } else if ("read-count".equals(args[0])) {
         sender.addChatMessage(new ChatComponentText("total-read-count" + String.valueOf(NetworkManager.STATISTICS.func_152472_c())));
      } else if ("write-count".equals(args[0])) {
         sender.addChatMessage(new ChatComponentText("total-write-count" + String.valueOf(NetworkManager.STATISTICS.func_152473_d())));
      } else {
         sender.addChatMessage(new ChatComponentText("Unrecognized: " + args[0]));
      }
   }

   private void func_152375_a(ICommandSender par1, int par2, NetworkStatistics.PacketStat par3) {
      if (par3 != null) {
         par1.addChatMessage(new ChatComponentText(par3.toString()));
      } else {
         par1.addChatMessage(new ChatComponentText("Packet " + par2 + " not found!"));
      }
   }
}
