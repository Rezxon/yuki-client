package net.minecraft.scoreboard;

import java.util.List;

public class ScoreDummyCriteria implements IScoreObjectiveCriteria {
   private final String field_96644_g;

   public ScoreDummyCriteria(String par1) {
      this.field_96644_g = par1;
      IScoreObjectiveCriteria.INSTANCES.put(par1, this);
   }

   @Override
   public String getName() {
      return this.field_96644_g;
   }

   @Override
   public int func_96635_a(List par1) {
      return 0;
   }

   @Override
   public boolean isReadOnly() {
      return false;
   }
}
