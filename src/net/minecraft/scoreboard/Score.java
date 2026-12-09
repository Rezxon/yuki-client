package net.minecraft.scoreboard;

import java.util.Comparator;
import java.util.List;

public class Score {
   public static final Comparator scoreComparator = new Comparator() {
      public int compare(Score p_compare_1_, Score p_compare_2_) {
         return p_compare_1_.getScorePoints() > p_compare_2_.getScorePoints() ? 1 : (p_compare_1_.getScorePoints() < p_compare_2_.getScorePoints() ? -1 : 0);
      }

      @Override
      public int compare(Object p_compare_1_, Object p_compare_2_) {
         return this.compare((Score)p_compare_1_, (Score)p_compare_2_);
      }
   };
   private final Scoreboard theScoreboard;
   private final ScoreObjective theScoreObjective;
   private final String scorePlayerName;
   private int scorePoints;

   public Score(Scoreboard par1, ScoreObjective par2, String par3) {
      this.theScoreboard = par1;
      this.theScoreObjective = par2;
      this.scorePlayerName = par3;
   }

   public void increseScore(int var1) {
      if (this.theScoreObjective.getCriteria().isReadOnly()) {
         throw new IllegalStateException("Cannot modify read-only score");
      } else {
         this.setScorePoints(this.getScorePoints() + var1);
      }
   }

   public void decreaseScore(int var1) {
      if (this.theScoreObjective.getCriteria().isReadOnly()) {
         throw new IllegalStateException("Cannot modify read-only score");
      } else {
         this.setScorePoints(this.getScorePoints() - var1);
      }
   }

   public void func_96648_a() {
      if (this.theScoreObjective.getCriteria().isReadOnly()) {
         throw new IllegalStateException("Cannot modify read-only score");
      } else {
         this.increseScore(1);
      }
   }

   public int getScorePoints() {
      return this.scorePoints;
   }

   public void setScorePoints(int var1) {
      int var2 = this.scorePoints;
      this.scorePoints = var1;
      if (var2 != var1) {
         this.getScoreScoreboard().func_96536_a(this);
      }
   }

   public ScoreObjective func_96645_d() {
      return this.theScoreObjective;
   }

   public String getPlayerName() {
      return this.scorePlayerName;
   }

   public Scoreboard getScoreScoreboard() {
      return this.theScoreboard;
   }

   public void func_96651_a(List par1) {
      this.setScorePoints(this.theScoreObjective.getCriteria().func_96635_a(par1));
   }
}
