package net.minecraft.stats;

import net.minecraft.item.Item;
import net.minecraft.util.IChatComponent;

public class StatCrafting extends StatBase {
   private final Item field_150960_a;

   public StatCrafting(String par1, IChatComponent par2, Item par3) {
      super(par1, par2);
      this.field_150960_a = par3;
   }

   public Item func_150959_a() {
      return this.field_150960_a;
   }
}
