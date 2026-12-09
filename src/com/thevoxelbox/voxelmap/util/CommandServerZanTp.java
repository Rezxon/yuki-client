package com.thevoxelbox.voxelmap.util;

import com.thevoxelbox.voxelmap.interfaces.IWaypointManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class CommandServerZanTp extends CommandBase {
   private IWaypointManager waypointManager;

   public CommandServerZanTp(IWaypointManager waypointManager) {
      this.waypointManager = waypointManager;
   }

   @Override
   public String getCommandName() {
      return "ztp";
   }

   @Override
   public String getCommandUsage(ICommandSender par1ICommandSender) {
      return "/ztp [waypointName]";
   }

   @Override
   public void processCommand(ICommandSender par1ICommandSender, String[] par2ArrayOfStr) {
      if (par2ArrayOfStr.length < 1) {
         throw new WrongUsageException("/ztp [waypointName]");
      } else {
         MinecraftServer var3 = MinecraftServer.getServer();
         EntityPlayerMP var4 = null;
         if (var4 == null) {
            var4 = getCommandSenderAsPlayer(par1ICommandSender);
         }

         if (var4 == null) {
            throw new PlayerNotFoundException();
         } else {
            String var5 = par2ArrayOfStr[0];

            for (int var6 = 1; var6 < par2ArrayOfStr.length; var6++) {
               var5 = var5 + " ";
               var5 = var5 + par2ArrayOfStr[var6];
            }

            ArrayList var17 = this.waypointManager.getWaypoints();
            Waypoint var7 = null;

            for (Waypoint var9 : (Iterable<Waypoint>)(Iterable)var17) {
               if (var9.name.equalsIgnoreCase(var5)) {
                  var7 = var9;
               }
            }

            boolean var18 = var4.dimension == -1;
            if (var7 != null && var4.worldObj != null) {
               int var19 = 30000000;
               int var10 = parseIntBounded(par1ICommandSender, "" + var7.getZ(), -var19, var19);
               int var11 = parseIntBounded(par1ICommandSender, "" + var7.getX(), -var19, var19);
               int var12 = var7.getY();
               if (!var18) {
                  if (var7.getY() == -1) {
                     var12 = var4.worldObj.getHeightValue(var10, var11);
                  }

                  if (var12 == 0) {
                     Chunk var20 = var4.worldObj.getChunkFromBlockCoords(var10, var11);
                     var12 = var4.worldObj.getHeightValue(var10, var11);
                  }
               } else {
                  Chunk var13 = var4.worldObj.getChunkFromBlockCoords(var10, var11);
                  var4.worldObj.getChunkProvider().loadChunk(var10, var11);
                  int var14 = -1;

                  for (int var15 = 0; var15 < 127; var15++) {
                     if (var12 + var15 < 127
                        && this.isBlockStandable(var4.worldObj, var10, var12 + var15, var11)
                        && this.isBlockOpen(var4.worldObj, var10, var12 + var15 + 1, var11)
                        && this.isBlockOpen(var4.worldObj, var10, var12 + var15 + 2, var11)) {
                        var14 = var12 + var15 + 1;
                        var15 = 128;
                     }

                     if (var12 - var15 > 0
                        && this.isBlockStandable(var4.worldObj, var10, var12 - var15, var11)
                        && this.isBlockOpen(var4.worldObj, var10, var12 - var15 + 1, var11)
                        && this.isBlockOpen(var4.worldObj, var10, var12 - var15 + 2, var11)) {
                        var14 = var12 - var15 + 1;
                        var15 = 128;
                     }
                  }

                  if (var14 == -1) {
                     return;
                  }

                  var12 = var14;
               }

               var4.setPositionAndUpdate((double)((float)var10 + 2.7407408F * 0.18243243F), (double)var12, (double)((float)var11 + 8.0F * 0.0625F));
            }
         }
      }
   }

   @Override
   public List addTabCompletionOptions(ICommandSender par1ICommandSender, String[] par2ArrayOfStr) {
      return par2ArrayOfStr.length != 1 && par2ArrayOfStr.length != 2
         ? null
         : getListOfStringsMatchingLastWord(par2ArrayOfStr, MinecraftServer.getServer().getAllUsernames());
   }

   private boolean isBlockStandable(World worldObj, int par1, int par2, int par3) {
      Block var5 = worldObj.a_(par1, par2, par3);
      if (var5.getMaterial() == Material.air) {
         return var5 instanceof BlockFence;
      } else {
         return var5 == null ? false : var5.getMaterial().isOpaque();
      }
   }

   private boolean isBlockOpen(World worldObj, int par1, int par2, int par3) {
      Block var5 = worldObj.a_(par1, par2, par3);
      return var5.getMaterial() == Material.air ? !(var5 instanceof BlockFence) : var5 == null;
   }
}
