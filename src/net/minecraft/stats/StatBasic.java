package net.minecraft.stats;

import net.minecraft.util.IChatComponent;

public class StatBasic extends StatBase {
   public StatBasic(String par1, IChatComponent par2, IStatType par3) {
      super(par1, par2, par3);
   }

   public StatBasic(String par1, IChatComponent par2) {
      super(par1, par2);
   }

   @Override
   public StatBase registerStat() {
      super.registerStat();
      StatList.generalStats.add(this);
      return this;
   }
}
