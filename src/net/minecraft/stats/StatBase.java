package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.event.HoverEvent;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class StatBase {
   public final String statId;
   private final IChatComponent statName;
   public boolean isIndependent;
   private final IStatType type;
   private final IScoreObjectiveCriteria field_150957_c;
   private Class field_150956_d;
   private static NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.US);
   public static IStatType simpleStatType = new IStatType() {
      @Override
      public String format(int par1) {
         return StatBase.numberFormat.format((long)par1);
      }
   };
   private static DecimalFormat decimalFormat = new DecimalFormat("########0.00");
   public static IStatType timeStatType = new IStatType() {
      @Override
      public String format(int par1) {
         double var2 = (double)par1 / (double)20;
         double var4 = var2 / (double)60;
         double var6 = var4 / (double)60;
         double var8 = var6 / (double)24;
         double var10 = var8 / (double)365;
         return var10 > 3.5555556F * 0.1406249989522621
            ? StatBase.decimalFormat.format(var10) + " y"
            : (
               var8 > 2.5454545F * 0.19642857477373013
                  ? StatBase.decimalFormat.format(var8) + " d"
                  : (
                     var6 > 0.24444444F * 2.0454545426836686
                        ? StatBase.decimalFormat.format(var6) + " h"
                        : (var4 > 0.5491803187463465 * 0.9104478F ? StatBase.decimalFormat.format(var4) + " m" : var2 + " s")
                  )
            );
      }
   };
   public static IStatType distanceStatType = new IStatType() {
      @Override
      public String format(int par1) {
         double var2 = (double)par1 / (double)100;
         double var4 = var2 / (double)1000;
         return var4 > 0.15625 * 3.2
            ? StatBase.decimalFormat.format(var4) + " km"
            : (var2 > 0.2857143F * 1.7499999217689073 ? StatBase.decimalFormat.format(var2) + " m" : par1 + " cm");
      }
   };
   public static IStatType field_111202_k = new IStatType() {
      @Override
      public String format(int par1) {
         return StatBase.decimalFormat.format((double)par1 * 0.4F * 0.24999999627470976);
      }
   };

   public StatBase(String par1, IChatComponent par2, IStatType par3) {
      this.statId = par1;
      this.statName = par2;
      this.type = par3;
      this.field_150957_c = new ObjectiveStat(this);
      IScoreObjectiveCriteria.INSTANCES.put(this.field_150957_c.getName(), this.field_150957_c);
   }

   public StatBase(String par1, IChatComponent par2) {
      this(par1, par2, simpleStatType);
   }

   public StatBase initIndependentStat() {
      this.isIndependent = true;
      return this;
   }

   public StatBase registerStat() {
      if (StatList.oneShotStats.containsKey(this.statId)) {
         throw new RuntimeException(
            "Duplicate stat id: \"" + ((StatBase)StatList.oneShotStats.get(this.statId)).statName + "\" and \"" + this.statName + "\" at id " + this.statId
         );
      } else {
         StatList.allStats.add(this);
         StatList.oneShotStats.put(this.statId, this);
         return this;
      }
   }

   public boolean isAchievement() {
      return false;
   }

   public String func_75968_a(int par1) {
      return this.type.format(par1);
   }

   public IChatComponent getStatName() {
      IChatComponent var1 = this.statName.createCopy();
      var1.getChatStyle().setColor(EnumChatFormatting.GRAY);
      var1.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ACHIEVEMENT, new ChatComponentText(this.statId)));
      return var1;
   }

   public IChatComponent func_150955_j() {
      IChatComponent var1 = this.getStatName();
      IChatComponent var2 = new ChatComponentText("[").appendSibling(var1).appendText("]");
      var2.setChatStyle(var1.getChatStyle());
      return var2;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (p_equals_1_ != null && this.getClass() == p_equals_1_.getClass()) {
         StatBase var2 = (StatBase)p_equals_1_;
         return this.statId.equals(var2.statId);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.statId.hashCode();
   }

   @Override
   public String toString() {
      return "Stat{id="
         + this.statId
         + ", nameId="
         + this.statName
         + ", awardLocallyOnly="
         + this.isIndependent
         + ", formatter="
         + this.type
         + ", objectiveCriteria="
         + this.field_150957_c
         + '}';
   }

   public IScoreObjectiveCriteria func_150952_k() {
      return this.field_150957_c;
   }

   public Class func_150954_l() {
      return this.field_150956_d;
   }

   public StatBase func_150953_b(Class par1) {
      this.field_150956_d = par1;
      return this;
   }
}
