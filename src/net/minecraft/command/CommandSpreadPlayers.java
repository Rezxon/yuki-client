package net.minecraft.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class CommandSpreadPlayers extends CommandBase {
   @Override
   public String getCommandName() {
      return "spreadplayers";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public String getCommandUsage(ICommandSender sender) {
      return "commands.spreadplayers.usage";
   }

   @Override
   public void processCommand(ICommandSender sender, String[] args) {
      if (args.length < 6) {
         throw new WrongUsageException("commands.spreadplayers.usage");
      } else {
         byte var3 = 0;
         int var4 = var3 + 1;
         double var5 = clamp_coord(sender, Double.NaN, args[var3]);
         double var7 = clamp_coord(sender, Double.NaN, args[var4++]);
         double var9 = parseDouble(sender, args[var4++], 0.0);
         double var11 = parseDouble(sender, args[var4++], var9 + 1.0);
         boolean var13 = parseBoolean(sender, args[var4++]);
         ArrayList var14 = Lists.newArrayList();

         while (var4 < args.length) {
            String var15 = args[var4++];
            if (PlayerSelector.hasArguments(var15)) {
               EntityPlayerMP[] var21 = PlayerSelector.matchPlayers(sender, var15);
               if (var21 == null || var21.length == 0) {
                  throw new PlayerNotFoundException();
               }

               Collections.addAll(var14, var21);
            } else {
               EntityPlayerMP var16 = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(var15);
               if (var16 == null) {
                  throw new PlayerNotFoundException();
               }

               var14.add(var16);
            }
         }

         if (var14.isEmpty()) {
            throw new PlayerNotFoundException();
         } else {
            sender.addChatMessage(
               new ChatComponentTranslation("commands.spreadplayers.spreading." + (var13 ? "teams" : "players"), var14.size(), var11, var5, var7, var9)
            );
            this.func_110669_a(sender, var14, new CommandSpreadPlayers.Position(var5, var7), var9, var11, ((EntityLivingBase)var14.get(0)).worldObj, var13);
         }
      }
   }

   private void func_110669_a(ICommandSender par1, List par2, CommandSpreadPlayers.Position par3, double par4, double par5, World par6, boolean par7) {
      Random var10 = new Random();
      double var11 = par3.field_111101_a - par5;
      double var13 = par3.field_111100_b - par5;
      double var15 = par3.field_111101_a + par5;
      double var17 = par3.field_111100_b + par5;
      CommandSpreadPlayers.Position[] var19 = this.func_110670_a(var10, par7 ? this.func_110667_a(par2) : par2.size(), var11, var13, var15, var17);
      int var20 = this.func_110668_a(par3, par4, par6, var10, var11, var13, var15, var17, var19, par7);
      double var21 = this.func_110671_a(par2, par6, var19, par7);
      notifyOperators(
         par1, this, "commands.spreadplayers.success." + (par7 ? "teams" : "players"), new Object[]{var19.length, par3.field_111101_a, par3.field_111100_b}
      );
      if (var19.length > 1) {
         par1.addChatMessage(new ChatComponentTranslation("commands.spreadplayers.info." + (par7 ? "teams" : "players"), String.format("%.2f", var21), var20));
      }
   }

   private int func_110667_a(List par1) {
      HashSet var2 = Sets.newHashSet();

      for (EntityLivingBase var4 : (Iterable<EntityLivingBase>)(Iterable)par1) {
         if (var4 instanceof EntityPlayer) {
            var2.add(var4.getTeam());
         } else {
            var2.add(null);
         }
      }

      return var2.size();
   }

   private int func_110668_a(
      CommandSpreadPlayers.Position par1,
      double par2,
      World par3,
      Random par4,
      double par5,
      double par6,
      double par7,
      double par8,
      CommandSpreadPlayers.Position[] par9,
      boolean par10
   ) {
      boolean var16 = true;
      double var17 = 0.07317073F * 4.6505255773054726E39;

      int var19;
      for (var19 = 0; var19 < 10000 && var16; var19++) {
         var16 = false;
         var17 = 1.2666667F * 2.6864396124356022E38;

         for (int var22 = 0; var22 < par9.length; var22++) {
            CommandSpreadPlayers.Position var23 = par9[var22];
            int var20 = 0;
            CommandSpreadPlayers.Position var21 = new CommandSpreadPlayers.Position();

            for (int var24 = 0; var24 < par9.length; var24++) {
               if (var22 != var24) {
                  CommandSpreadPlayers.Position var25 = par9[var24];
                  double var26 = var23.func_111099_a(var25);
                  var17 = Math.min(var26, var17);
                  if (var26 < par2) {
                     var20++;
                     var21.field_111101_a = var21.field_111101_a + (var25.field_111101_a - var23.field_111101_a);
                     var21.field_111100_b = var21.field_111100_b + (var25.field_111100_b - var23.field_111100_b);
                  }
               }
            }

            if (var20 > 0) {
               var21.field_111101_a /= (double)var20;
               var21.field_111100_b /= (double)var20;
               double var32 = (double)var21.func_111096_b();
               if (var32 > 0.0) {
                  var21.func_111095_a();
                  var23.func_111094_b(var21);
               } else {
                  var23.func_111097_a(par4, par5, par6, par7, par8);
               }

               var16 = true;
            }

            if (var23.func_111093_a(par5, par6, par7, par8)) {
               var16 = true;
            }
         }

         if (!var16) {
            for (CommandSpreadPlayers.Position var29 : par9) {
               if (!var29.func_111098_b(par3)) {
                  var29.func_111097_a(par4, par5, par6, par7, par8);
                  var16 = true;
               }
            }
         }
      }

      if (var19 >= 10000) {
         throw new CommandException(
            "commands.spreadplayers.failure." + (par10 ? "teams" : "players"),
            par9.length,
            par1.field_111101_a,
            par1.field_111100_b,
            String.format("%.2f", var17)
         );
      } else {
         return var19;
      }
   }

   private double func_110671_a(List par1, World par2, CommandSpreadPlayers.Position[] par3, boolean par4) {
      double var5 = 0.0;
      int var7 = 0;
      HashMap var8 = Maps.newHashMap();

      for (int var9 = 0; var9 < par1.size(); var9++) {
         EntityLivingBase var10 = (EntityLivingBase)par1.get(var9);
         CommandSpreadPlayers.Position var11;
         if (par4) {
            Team var12 = var10 instanceof EntityPlayer ? var10.getTeam() : null;
            if (!var8.containsKey(var12)) {
               var8.put(var12, par3[var7++]);
            }

            var11 = (CommandSpreadPlayers.Position)var8.get(var12);
         } else {
            var11 = par3[var7++];
         }

         var10.setPositionAndUpdate(
            (double)((float)MathHelper.floor_double(var11.field_111101_a) + 0.09090909F * 5.5F),
            (double)var11.func_111092_a(par2),
            (double)MathHelper.floor_double(var11.field_111100_b) + 1.2692307314047457 * 0.3939394F
         );
         double var17 = 1.4980775528570095E308 * 1.2F;

         for (int var14 = 0; var14 < par3.length; var14++) {
            if (var11 != par3[var14]) {
               double var15 = var11.func_111099_a(par3[var14]);
               var17 = Math.min(var15, var17);
            }
         }

         var5 += var17;
      }

      return var5 / (double)par1.size();
   }

   private CommandSpreadPlayers.Position[] func_110670_a(Random par1, int par2, double par3, double par4, double par5, double par6) {
      CommandSpreadPlayers.Position[] var11 = new CommandSpreadPlayers.Position[par2];

      for (int var12 = 0; var12 < var11.length; var12++) {
         CommandSpreadPlayers.Position var13 = new CommandSpreadPlayers.Position();
         var13.func_111097_a(par1, par3, par4, par5, par6);
         var11[var12] = var13;
      }

      return var11;
   }

   public static class Position {
      public double field_111101_a;
      public double field_111100_b;

      public Position() {
      }

      public Position(double par1, double par2) {
         this.field_111101_a = par1;
         this.field_111100_b = par2;
      }

      public double func_111099_a(CommandSpreadPlayers.Position par1) {
         double var2 = this.field_111101_a - par1.field_111101_a;
         double var4 = this.field_111100_b - par1.field_111100_b;
         return Math.sqrt(var2 * var2 + var4 * var4);
      }

      public void func_111095_a() {
         double var1 = (double)this.func_111096_b();
         this.field_111101_a /= var1;
         this.field_111100_b /= var1;
      }

      public float func_111096_b() {
         return MathHelper.sqrt_double(this.field_111101_a * this.field_111101_a + this.field_111100_b * this.field_111100_b);
      }

      public void func_111094_b(CommandSpreadPlayers.Position par1) {
         this.field_111101_a = this.field_111101_a - par1.field_111101_a;
         this.field_111100_b = this.field_111100_b - par1.field_111100_b;
      }

      public boolean func_111093_a(double par1, double par2, double par3, double par4) {
         boolean var9 = false;
         if (this.field_111101_a < par1) {
            this.field_111101_a = par1;
            var9 = true;
         } else if (this.field_111101_a > par3) {
            this.field_111101_a = par3;
            var9 = true;
         }

         if (this.field_111100_b < par2) {
            this.field_111100_b = par2;
            var9 = true;
         } else if (this.field_111100_b > par4) {
            this.field_111100_b = par4;
            var9 = true;
         }

         return var9;
      }

      public int func_111092_a(World par1) {
         int var2 = MathHelper.floor_double(this.field_111101_a);
         int var3 = MathHelper.floor_double(this.field_111100_b);

         for (int var4 = 256; var4 > 0; var4--) {
            if (par1.a_(var2, var4, var3).getMaterial() != Material.air) {
               return var4 + 1;
            }
         }

         return 257;
      }

      public boolean func_111098_b(World par1) {
         int var2 = MathHelper.floor_double(this.field_111101_a);
         int var3 = MathHelper.floor_double(this.field_111100_b);
         short var4 = 256;
         if (var4 <= 0) {
            return false;
         } else {
            Material var5 = par1.a_(var2, var4, var3).getMaterial();
            return !var5.isLiquid() && var5 != Material.fire;
         }
      }

      public void func_111097_a(Random par1, double par2, double par3, double par4, double par5) {
         this.field_111101_a = MathHelper.getRandomDoubleInRange(par1, par2, par4);
         this.field_111100_b = MathHelper.getRandomDoubleInRange(par1, par3, par5);
      }
   }
}
