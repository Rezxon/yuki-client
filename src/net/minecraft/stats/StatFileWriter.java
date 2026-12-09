package net.minecraft.stats;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.TupleIntJsonSerializable;

public class StatFileWriter {
   public final Map field_150875_a = Maps.newConcurrentMap();

   public boolean hasAchievementUnlocked(Achievement par1) {
      return this.writeStat(par1) > 0;
   }

   public boolean canUnlockAchievement(Achievement par1) {
      return par1.parentAchievement == null || this.hasAchievementUnlocked(par1.parentAchievement);
   }

   public int func_150874_c(Achievement par1) {
      if (this.hasAchievementUnlocked(par1)) {
         return 0;
      } else {
         int var2 = 0;

         for (Achievement var3 = par1.parentAchievement; var3 != null && !this.hasAchievementUnlocked(var3); var2++) {
            var3 = var3.parentAchievement;
         }

         return var2;
      }
   }

   public void func_150871_b(EntityPlayer par1, StatBase par2, int par3) {
      if (!par2.isAchievement() || this.canUnlockAchievement((Achievement)par2)) {
         this.func_150873_a(par1, par2, this.writeStat(par2) + par3);
      }
   }

   public void func_150873_a(EntityPlayer par1, StatBase par2, int par3) {
      TupleIntJsonSerializable var4 = (TupleIntJsonSerializable)this.field_150875_a.get(par2);
      if (var4 == null) {
         var4 = new TupleIntJsonSerializable();
         this.field_150875_a.put(par2, var4);
      }

      var4.setIntegerValue(par3);
   }

   public int writeStat(StatBase par1) {
      TupleIntJsonSerializable var2 = (TupleIntJsonSerializable)this.field_150875_a.get(par1);
      return var2 == null ? 0 : var2.getIntegerValue();
   }

   public IJsonSerializable func_150870_b(StatBase par1) {
      TupleIntJsonSerializable var2 = (TupleIntJsonSerializable)this.field_150875_a.get(par1);
      return var2 != null ? var2.getJsonSerializableValue() : null;
   }

   public IJsonSerializable func_150872_a(StatBase par1, IJsonSerializable par2) {
      TupleIntJsonSerializable var3 = (TupleIntJsonSerializable)this.field_150875_a.get(par1);
      if (var3 == null) {
         var3 = new TupleIntJsonSerializable();
         this.field_150875_a.put(par1, var3);
      }

      var3.setJsonSerializableValue(par2);
      return par2;
   }
}
