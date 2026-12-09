package net.minecraft.command.server;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CommandTestForBlock extends CommandBase {
   @Override
   public String getCommandName() {
      return "testforblock";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.testforblock.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length >= 4) {
         int var3 = sender.getCommandSenderPosition().posX;
         int var4 = sender.getCommandSenderPosition().posY;
         int var5 = sender.getCommandSenderPosition().posZ;
         var3 = MathHelper.floor_double(clamp_coord(sender, (double)var3, args[0]));
         var4 = MathHelper.floor_double(clamp_coord(sender, (double)var4, args[1]));
         var5 = MathHelper.floor_double(clamp_coord(sender, (double)var5, args[2]));
         Block var6 = Block.getBlockFromName(args[3]);
         if (var6 == null) {
            throw new NumberInvalidException("commands.setblock.notFound", args[3]);
         } else {
            int var7 = -1;
            if (args.length >= 5) {
               var7 = parseIntBounded(sender, args[4], -1, 15);
            }

            World var8 = sender.getEntityWorld();
            if (!var8.blockExists(var3, var4, var5)) {
               throw new CommandException("commands.testforblock.outOfWorld");
            } else {
               NBTTagCompound var9 = new NBTTagCompound();
               boolean var10 = false;
               if (args.length >= 6 && var6.hasTileEntity()) {
                  String var11 = getChatComponentFromNthArg(sender, args, 5).getUnformattedText();

                  try {
                     NBTBase var12 = JsonToNBT.func_150315_a(var11);
                     if (!(var12 instanceof NBTTagCompound)) {
                        throw new CommandException("commands.setblock.tagError", "Not a valid tag");
                     }

                     var9 = (NBTTagCompound)var12;
                     var10 = true;
                  } catch (NBTException var14) {
                     throw new CommandException("commands.setblock.tagError", var14.getMessage());
                  }
               }

               Block var18 = var8.a_(var3, var4, var5);
               if (var18 != var6) {
                  throw new CommandException("commands.testforblock.failed.tile", var3, var4, var5, var18.getLocalizedName(), var6.getLocalizedName());
               } else {
                  if (var7 > -1) {
                     int var19 = var8.getBlockMetadata(var3, var4, var5);
                     if (var19 != var7) {
                        throw new CommandException("commands.testforblock.failed.data", var3, var4, var5, var19, var7);
                     }
                  }

                  if (var10) {
                     TileEntity var20 = var8.getTileEntity(var3, var4, var5);
                     if (var20 == null) {
                        throw new CommandException("commands.testforblock.failed.tileEntity", var3, var4, var5);
                     }

                     NBTTagCompound var13 = new NBTTagCompound();
                     var20.writeToNBT(var13);
                     if (!this.func_147181_a(var9, var13)) {
                        throw new CommandException("commands.testforblock.failed.nbt", var3, var4, var5);
                     }
                  }

                  sender.addChatMessage(new ChatComponentTranslation("commands.testforblock.success", var3, var4, var5));
               }
            }
         }
      } else {
         throw new WrongUsageException("commands.testforblock.usage");
      }
   }

   public boolean func_147181_a(NBTBase par1, NBTBase par2) {
      if (par1 == par2) {
         return true;
      } else if (par1 == null) {
         return true;
      } else if (par2 == null) {
         return false;
      } else if (!par1.getClass().equals(par2.getClass())) {
         return false;
      } else if (!(par1 instanceof NBTTagCompound)) {
         return par1.equals(par2);
      } else {
         NBTTagCompound var3 = (NBTTagCompound)par1;
         NBTTagCompound var4 = (NBTTagCompound)par2;

         for (String var6 : (Iterable<String>)(Iterable)var3.getKeySet()) {
            NBTBase var7 = var3.getTag(var6);
            if (!this.func_147181_a(var7, var4.getTag(var6))) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender sender, String[] args) {
      return args.length == 4 ? getListOfStringsFromIterableMatchingLastWord(args, Block.blockRegistry.getKeys()) : null;
   }
}
