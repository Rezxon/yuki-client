package net.minecraft.scoreboard;

public class ScoreObjective {
   private final Scoreboard theScoreboard;
   private final String name;
   private final IScoreObjectiveCriteria objectiveCriteria;
   private String displayName;

   public ScoreObjective(Scoreboard par1, String par2, IScoreObjectiveCriteria par3) {
      this.theScoreboard = par1;
      this.name = par2;
      this.objectiveCriteria = par3;
      this.displayName = par2;
   }

   public Scoreboard getScoreboard() {
      return this.theScoreboard;
   }

   public String getName() {
      return this.name;
   }

   public IScoreObjectiveCriteria getCriteria() {
      return this.objectiveCriteria;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public void setDisplayName(String par1) {
      this.displayName = par1;
      this.theScoreboard.func_96532_b(this);
   }
}
