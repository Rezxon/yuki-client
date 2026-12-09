package net.minecraft.scoreboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.server.MinecraftServer;

public class ServerScoreboard extends Scoreboard {
   private final MinecraftServer scoreboardMCServer;
   private final Set field_96553_b = new HashSet();
   private ScoreboardSaveData field_96554_c;

   public ServerScoreboard(MinecraftServer par1) {
      this.scoreboardMCServer = par1;
   }

   @Override
   public void func_96536_a(Score par1) {
      super.func_96536_a(par1);
      if (this.field_96553_b.contains(par1.func_96645_d())) {
         this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(par1, 0));
      }

      this.func_96551_b();
   }

   @Override
   public void func_96516_a(String par1) {
      super.func_96516_a(par1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3CPacketUpdateScore(par1));
      this.func_96551_b();
   }

   @Override
   public void setObjectiveInDisplaySlot(int var1, ScoreObjective var2) {
      ScoreObjective var3 = this.getObjectiveInDisplaySlot(var1);
      super.setObjectiveInDisplaySlot(var1, var2);
      if (var3 != var2 && var3 != null) {
         if (this.func_96552_h(var3) > 0) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(var1, var2));
         } else {
            this.func_96546_g(var3);
         }
      }

      if (var2 != null) {
         if (this.field_96553_b.contains(var2)) {
            this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3DPacketDisplayScoreboard(var1, var2));
         } else {
            this.func_96549_e(var2);
         }
      }

      this.func_96551_b();
   }

   @Override
   public boolean func_151392_a(String par1, String par2) {
      if (super.func_151392_a(par1, par2)) {
         ScorePlayerTeam var3 = this.getTeam(par2);
         this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var3, Arrays.asList(par1), 3));
         this.func_96551_b();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void removePlayerFromTeam(String par1, ScorePlayerTeam par2) {
      super.removePlayerFromTeam(par1, par2);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(par2, Arrays.asList(par1), 4));
      this.func_96551_b();
   }

   @Override
   public void func_96522_a(ScoreObjective par1) {
      super.func_96522_a(par1);
      this.func_96551_b();
   }

   @Override
   public void func_96532_b(ScoreObjective par1) {
      super.func_96532_b(par1);
      if (this.field_96553_b.contains(par1)) {
         this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3BPacketScoreboardObjective(par1, 2));
      }

      this.func_96551_b();
   }

   @Override
   public void func_96533_c(ScoreObjective par1) {
      super.func_96533_c(par1);
      if (this.field_96553_b.contains(par1)) {
         this.func_96546_g(par1);
      }

      this.func_96551_b();
   }

   @Override
   public void broadcastTeamCreated(ScorePlayerTeam var1) {
      super.broadcastTeamCreated(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var1, 0));
      this.func_96551_b();
   }

   @Override
   public void broadcastTeamRemoved(ScorePlayerTeam var1) {
      super.broadcastTeamRemoved(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var1, 2));
      this.func_96551_b();
   }

   @Override
   public void func_96513_c(ScorePlayerTeam var1) {
      super.func_96513_c(var1);
      this.scoreboardMCServer.getConfigurationManager().sendPacketToAllPlayers(new S3EPacketTeams(var1, 1));
      this.func_96551_b();
   }

   public void func_96547_a(ScoreboardSaveData par1) {
      this.field_96554_c = par1;
   }

   public void func_96551_b() {
      if (this.field_96554_c != null) {
         this.field_96554_c.markDirty();
      }
   }

   public List func_96550_d(ScoreObjective par1) {
      ArrayList var2 = new ArrayList();
      var2.add(new S3BPacketScoreboardObjective(par1, 0));

      for (int var3 = 0; var3 < 3; var3++) {
         if (this.getObjectiveInDisplaySlot(var3) == par1) {
            var2.add(new S3DPacketDisplayScoreboard(var3, par1));
         }
      }

      for (Score var4 : this.getSortedScores(par1)) {
         var2.add(new S3CPacketUpdateScore(var4, 0));
      }

      return var2;
   }

   public void func_96549_e(ScoreObjective par1) {
      List var2 = this.func_96550_d(par1);

      for (EntityPlayerMP var4 : (Iterable<EntityPlayerMP>)(Iterable)this.scoreboardMCServer.getConfigurationManager().playerEntityList) {
         for (Packet var6 : (Iterable<Packet>)(Iterable)var2) {
            var4.playerNetServerHandler.sendPacket(var6);
         }
      }

      this.field_96553_b.add(par1);
   }

   public List func_96548_f(ScoreObjective par1) {
      ArrayList var2 = new ArrayList();
      var2.add(new S3BPacketScoreboardObjective(par1, 1));

      for (int var3 = 0; var3 < 3; var3++) {
         if (this.getObjectiveInDisplaySlot(var3) == par1) {
            var2.add(new S3DPacketDisplayScoreboard(var3, par1));
         }
      }

      return var2;
   }

   public void func_96546_g(ScoreObjective par1) {
      List var2 = this.func_96548_f(par1);

      for (EntityPlayerMP var4 : (Iterable<EntityPlayerMP>)(Iterable)this.scoreboardMCServer.getConfigurationManager().playerEntityList) {
         for (Packet var6 : (Iterable<Packet>)(Iterable)var2) {
            var4.playerNetServerHandler.sendPacket(var6);
         }
      }

      this.field_96553_b.remove(par1);
   }

   public int func_96552_h(ScoreObjective par1) {
      int var2 = 0;

      for (int var3 = 0; var3 < 3; var3++) {
         if (this.getObjectiveInDisplaySlot(var3) == par1) {
            var2++;
         }
      }

      return var2;
   }
}
