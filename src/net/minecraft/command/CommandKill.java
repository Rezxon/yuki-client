package net.minecraft.command;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;

public class CommandKill extends CommandBase {
   @Override
   public String getCommandName() {
      return "kill";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 0;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.kill.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      EntityPlayerMP var3 = getCommandSenderAsPlayer(sender);
      var3.attackEntityFrom(DamageSource.outOfWorld, 2.9615386F * 1.1490053E38F);
      sender.addChatMessage(new ChatComponentTranslation("commands.kill.success"));
   }
}
