package net.minecraft.scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scoreboard {
   private final Map scoreObjectives = new HashMap();
   private final Map scoreObjectiveCriterias = new HashMap();
   private final Map field_96544_c = new HashMap();
   private final ScoreObjective[] objectiveDisplaySlots = new ScoreObjective[3];
   private final Map teams = new HashMap();
   private final Map teamMemberships = new HashMap();

   public ScoreObjective getObjective(String par1) {
      return (ScoreObjective)this.scoreObjectives.get(par1);
   }

   public ScoreObjective addScoreObjective(String par1, IScoreObjectiveCriteria par2) {
      ScoreObjective var3 = this.getObjective(par1);
      if (var3 != null) {
         throw new IllegalArgumentException("An objective with the name '" + par1 + "' already exists!");
      } else {
         var3 = new ScoreObjective(this, par1, par2);
         Object var4 = (List)this.scoreObjectiveCriterias.get(par2);
         if (var4 == null) {
            var4 = new ArrayList();
            this.scoreObjectiveCriterias.put(par2, var4);
         }

         ((List)var4).add(var3);
         this.scoreObjectives.put(par1, var3);
         this.func_96522_a(var3);
         return var3;
      }
   }

   public Collection func_96520_a(IScoreObjectiveCriteria par1) {
      Collection var2 = (Collection)this.scoreObjectiveCriterias.get(par1);
      return var2 == null ? new ArrayList() : new ArrayList(var2);
   }

   public Score getValueFromObjective(String var1, ScoreObjective var2) {
      Object var3 = (Map)this.field_96544_c.get(var1);
      if (var3 == null) {
         var3 = new HashMap();
         this.field_96544_c.put(var1, var3);
      }

      Score var4 = (Score)((Map)var3).get(var2);
      if (var4 == null) {
         var4 = new Score(this, var2, var1);
         ((Map)var3).put(var2, var4);
      }

      return var4;
   }

   public Collection<Score> getSortedScores(ScoreObjective var1) {
      ArrayList var2 = new ArrayList();

      for (Map var4 : (Iterable<Map>)(Iterable)this.field_96544_c.values()) {
         Score var5 = (Score)var4.get(var1);
         if (var5 != null) {
            var2.add(var5);
         }
      }

      Collections.sort(var2, Score.scoreComparator);
      return var2;
   }

   public Collection getScoreObjectives() {
      return this.scoreObjectives.values();
   }

   public Collection getObjectiveNames() {
      return this.field_96544_c.keySet();
   }

   public void func_96515_c(String par1) {
      Map var2 = (Map)this.field_96544_c.remove(par1);
      if (var2 != null) {
         this.func_96516_a(par1);
      }
   }

   public Collection func_96528_e() {
      Collection var1 = this.field_96544_c.values();
      ArrayList var2 = new ArrayList();

      for (Map var4 : (Iterable<Map>)(Iterable)var1) {
         var2.addAll(var4.values());
      }

      return var2;
   }

   public Map func_96510_d(String par1) {
      Object var2 = (Map)this.field_96544_c.get(par1);
      if (var2 == null) {
         var2 = new HashMap();
      }

      return (Map)var2;
   }

   public void func_96519_k(ScoreObjective par1) {
      this.scoreObjectives.remove(par1.getName());

      for (int var2 = 0; var2 < 3; var2++) {
         if (this.getObjectiveInDisplaySlot(var2) == par1) {
            this.setObjectiveInDisplaySlot(var2, (ScoreObjective)null);
         }
      }

      List var5 = (List)this.scoreObjectiveCriterias.get(par1.getCriteria());
      if (var5 != null) {
         var5.remove(par1);
      }

      for (Map var4 : (Iterable<Map>)(Iterable)this.field_96544_c.values()) {
         var4.remove(par1);
      }

      this.func_96533_c(par1);
   }

   public void setObjectiveInDisplaySlot(int var1, ScoreObjective var2) {
      this.objectiveDisplaySlots[var1] = var2;
   }

   public ScoreObjective getObjectiveInDisplaySlot(int var1) {
      return this.objectiveDisplaySlots[var1];
   }

   public ScorePlayerTeam getTeam(String par1) {
      return (ScorePlayerTeam)this.teams.get(par1);
   }

   public ScorePlayerTeam createTeam(String par1) {
      ScorePlayerTeam var2 = this.getTeam(par1);
      if (var2 != null) {
         throw new IllegalArgumentException("A team with the name '" + par1 + "' already exists!");
      } else {
         var2 = new ScorePlayerTeam(this, par1);
         this.teams.put(par1, var2);
         this.broadcastTeamCreated(var2);
         return var2;
      }
   }

   public void removeTeam(ScorePlayerTeam par1) {
      this.teams.remove(par1.getRegisteredName());

      for (String var3 : (Iterable<String>)(Iterable)par1.getMembershipCollection()) {
         this.teamMemberships.remove(var3);
      }

      this.func_96513_c(par1);
   }

   public boolean func_151392_a(String par1, String par2) {
      if (!this.teams.containsKey(par2)) {
         return false;
      } else {
         ScorePlayerTeam var3 = this.getTeam(par2);
         if (this.getPlayersTeam(par1) != null) {
            this.removePlayerFromTeams(par1);
         }

         this.teamMemberships.put(par1, var3);
         var3.getMembershipCollection().add(par1);
         return true;
      }
   }

   public boolean removePlayerFromTeams(String var1) {
      ScorePlayerTeam var2 = this.getPlayersTeam(var1);
      if (var2 != null) {
         this.removePlayerFromTeam(var1, var2);
         return true;
      } else {
         return false;
      }
   }

   public void removePlayerFromTeam(String par1, ScorePlayerTeam par2) {
      if (this.getPlayersTeam(par1) != par2) {
         throw new IllegalStateException("Player is either on another team or not on any team. Cannot remove from team '" + par2.getRegisteredName() + "'.");
      } else {
         this.teamMemberships.remove(par1);
         par2.getMembershipCollection().remove(par1);
      }
   }

   public Collection getTeamNames() {
      return this.teams.keySet();
   }

   public Collection getTeams() {
      return this.teams.values();
   }

   public ScorePlayerTeam getPlayersTeam(String par1) {
      return (ScorePlayerTeam)this.teamMemberships.get(par1);
   }

   public void func_96522_a(ScoreObjective var1) {
   }

   public void func_96532_b(ScoreObjective var1) {
   }

   public void func_96533_c(ScoreObjective var1) {
   }

   public void func_96536_a(Score par1) {
   }

   public void func_96516_a(String par1) {
   }

   public void broadcastTeamCreated(ScorePlayerTeam var1) {
   }

   public void broadcastTeamRemoved(ScorePlayerTeam var1) {
   }

   public void func_96513_c(ScorePlayerTeam var1) {
   }

   public static String getObjectiveDisplaySlot(int par1) {
      switch (par1) {
         case 0:
            return "list";
         case 1:
            return "sidebar";
         case 2:
            return "belowName";
         default:
            return null;
      }
   }

   public static int getObjectiveDisplaySlotNumber(String par1) {
      return par1.equalsIgnoreCase("list") ? 0 : (par1.equalsIgnoreCase("sidebar") ? 1 : (par1.equalsIgnoreCase("belowName") ? 2 : -1));
   }
}
