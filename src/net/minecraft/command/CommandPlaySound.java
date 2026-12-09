package net.minecraft.command;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;

public class CommandPlaySound extends CommandBase {
   @Override
   public String getCommandName() {
      return "playsound";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.playsound.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length < 2) {
         throw new WrongUsageException(this.getCommandUsage(sender));
      } else {
         byte var3 = 0;
         int var4 = var3 + 1;
         String var5 = args[var3];
         EntityPlayerMP var6 = getPlayer(sender, args[var4++]);
         double var7 = (double)var6.getCommandSenderPosition().posX;
         double var9 = (double)var6.getCommandSenderPosition().posY;
         double var11 = (double)var6.getCommandSenderPosition().posZ;
         double var13 = 1.0;
         double var15 = 1.0;
         double var17 = 0.0;
         if (args.length > var4) {
            var7 = clamp_coord(sender, var7, args[var4++]);
         }

         if (args.length > var4) {
            var9 = clamp_double(sender, var9, args[var4++], 0, 0);
         }

         if (args.length > var4) {
            var11 = clamp_coord(sender, var11, args[var4++]);
         }

         if (args.length > var4) {
            var13 = parseDouble(sender, args[var4++], 0.0, 1.954813441024413E38 * 1.7407408F);
         }

         if (args.length > var4) {
            var15 = parseDouble(sender, args[var4++], 0.0, (double)2);
         }

         if (args.length > var4) {
            var17 = parseDouble(sender, args[var4++], 0.0, 1.0);
         }

         double var19 = var13 > 1.0 ? var13 * (double)16 : (double)16;
         double var21 = var6.getDistance(var7, var9, var11);
         if (var21 > var19) {
            if (var17 <= 0.0) {
               throw new CommandException("commands.playsound.playerTooFar", var6.getCommandSenderName());
            }

            double var23 = var7 - var6.posX;
            double var25 = var9 - var6.posY;
            double var27 = var11 - var6.posZ;
            double var29 = Math.sqrt(var23 * var23 + var25 * var25 + var27 * var27);
            double var31 = var6.posX;
            double var33 = var6.posY;
            double var35 = var6.posZ;
            if (var29 > 0.0) {
               var31 += var23 / var29 * (double)2;
               var33 += var25 / var29 * (double)2;
               var35 += var27 / var29 * (double)2;
            }

            var6.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(var5, var31, var33, var35, (float)var17, (float)var15));
         } else {
            var6.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(var5, var7, var9, var11, (float)var13, (float)var15));
         }

         notifyOperators(sender, this, "commands.playsound.success", new Object[]{var5, var6.getCommandSenderName()});
      }
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1;
   }
}
