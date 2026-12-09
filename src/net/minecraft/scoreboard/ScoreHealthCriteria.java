package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class ScoreHealthCriteria extends ScoreDummyCriteria {
   public ScoreHealthCriteria(String par1) {
      super(par1);
   }

   @Override
   public int func_96635_a(List par1) {
      float var2 = 0.0F;

      for (EntityPlayer var3 : (Iterable<EntityPlayer>)(Iterable)par1) {
         var2 += var3.getHealth() + var3.getAbsorptionAmount();
      }

      if (par1.size() > 0) {
         var2 /= (float)par1.size();
      }

      return MathHelper.ceiling_float_int(var2);
   }

   @Override
   public boolean isReadOnly() {
      return true;
   }
}
