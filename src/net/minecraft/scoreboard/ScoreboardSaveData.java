package net.minecraft.scoreboard;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.WorldSavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScoreboardSaveData extends WorldSavedData {
   private static final Logger logger = LogManager.getLogger();
   private Scoreboard theScoreboard;
   private NBTTagCompound field_96506_b;

   public ScoreboardSaveData() {
      this("scoreboard");
   }

   public ScoreboardSaveData(String par1) {
      super(par1);
   }

   public void func_96499_a(Scoreboard par1) {
      this.theScoreboard = par1;
      if (this.field_96506_b != null) {
         this.readFromNBT(this.field_96506_b);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound par1) {
      if (this.theScoreboard == null) {
         this.field_96506_b = par1;
      } else {
         this.func_96501_b(par1.getTagList("Objectives", 10));
         this.func_96500_c(par1.getTagList("PlayerScores", 10));
         if (par1.hasKey("DisplaySlots", 10)) {
            this.func_96504_c(par1.getCompoundTag("DisplaySlots"));
         }

         if (par1.hasKey("Teams", 9)) {
            this.func_96498_a(par1.getTagList("Teams", 10));
         }
      }
   }

   public void func_96498_a(NBTTagList par1) {
      for (int var2 = 0; var2 < par1.tagCount(); var2++) {
         NBTTagCompound var3 = par1.getCompoundTagAt(var2);
         ScorePlayerTeam var4 = this.theScoreboard.createTeam(var3.getString("Name"));
         var4.setTeamName(var3.getString("DisplayName"));
         var4.setNamePrefix(var3.getString("Prefix"));
         var4.setNameSuffix(var3.getString("Suffix"));
         if (var3.hasKey("AllowFriendlyFire", 99)) {
            var4.setAllowFriendlyFire(var3.getBoolean("AllowFriendlyFire"));
         }

         if (var3.hasKey("SeeFriendlyInvisibles", 99)) {
            var4.setSeeFriendlyInvisiblesEnabled(var3.getBoolean("SeeFriendlyInvisibles"));
         }

         this.func_96502_a(var4, var3.getTagList("Players", 8));
      }
   }

   public void func_96502_a(ScorePlayerTeam par1, NBTTagList par2) {
      for (int var3 = 0; var3 < par2.tagCount(); var3++) {
         this.theScoreboard.func_151392_a(par2.getStringTagAt(var3), par1.getRegisteredName());
      }
   }

   public void func_96504_c(NBTTagCompound par1) {
      for (int var2 = 0; var2 < 3; var2++) {
         if (par1.hasKey("slot_" + var2, 8)) {
            String var3 = par1.getString("slot_" + var2);
            ScoreObjective var4 = this.theScoreboard.getObjective(var3);
            this.theScoreboard.setObjectiveInDisplaySlot(var2, var4);
         }
      }
   }

   public void func_96501_b(NBTTagList par1) {
      for (int var2 = 0; var2 < par1.tagCount(); var2++) {
         NBTTagCompound var3 = par1.getCompoundTagAt(var2);
         IScoreObjectiveCriteria var4 = (IScoreObjectiveCriteria)IScoreObjectiveCriteria.INSTANCES.get(var3.getString("CriteriaName"));
         ScoreObjective var5 = this.theScoreboard.addScoreObjective(var3.getString("Name"), var4);
         var5.setDisplayName(var3.getString("DisplayName"));
      }
   }

   public void func_96500_c(NBTTagList par1) {
      for (int var2 = 0; var2 < par1.tagCount(); var2++) {
         NBTTagCompound var3 = par1.getCompoundTagAt(var2);
         ScoreObjective var4 = this.theScoreboard.getObjective(var3.getString("Objective"));
         Score var5 = this.theScoreboard.getValueFromObjective(var3.getString("Name"), var4);
         var5.setScorePoints(var3.getInteger("Score"));
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound par1) {
      if (this.theScoreboard == null) {
         logger.warn("Tried to save scoreboard without having a scoreboard...");
      } else {
         par1.setTag("Objectives", this.func_96505_b());
         par1.setTag("PlayerScores", this.func_96503_e());
         par1.setTag("Teams", this.func_96496_a());
         this.func_96497_d(par1);
      }
   }

   public NBTTagList func_96496_a() {
      NBTTagList var1 = new NBTTagList();

      for (ScorePlayerTeam var4 : (Iterable<ScorePlayerTeam>)(Iterable)this.theScoreboard.getTeams()) {
         NBTTagCompound var5 = new NBTTagCompound();
         var5.setString("Name", var4.getRegisteredName());
         var5.setString("DisplayName", var4.func_96669_c());
         var5.setString("Prefix", var4.getColorPrefix());
         var5.setString("Suffix", var4.getColorSuffix());
         var5.setBoolean("AllowFriendlyFire", var4.getAllowFriendlyFire());
         var5.setBoolean("SeeFriendlyInvisibles", var4.func_98297_h());
         NBTTagList var6 = new NBTTagList();

         for (String var8 : (Iterable<String>)(Iterable)var4.getMembershipCollection()) {
            var6.appendTag(new NBTTagString(var8));
         }

         var5.setTag("Players", var6);
         var1.appendTag(var5);
      }

      return var1;
   }

   public void func_96497_d(NBTTagCompound par1) {
      NBTTagCompound var2 = new NBTTagCompound();
      boolean var3 = false;

      for (int var4 = 0; var4 < 3; var4++) {
         ScoreObjective var5 = this.theScoreboard.getObjectiveInDisplaySlot(var4);
         if (var5 != null) {
            var2.setString("slot_" + var4, var5.getName());
            var3 = true;
         }
      }

      if (var3) {
         par1.setTag("DisplaySlots", var2);
      }
   }

   public NBTTagList func_96505_b() {
      NBTTagList var1 = new NBTTagList();

      for (ScoreObjective var4 : (Iterable<ScoreObjective>)(Iterable)this.theScoreboard.getScoreObjectives()) {
         NBTTagCompound var5 = new NBTTagCompound();
         var5.setString("Name", var4.getName());
         var5.setString("CriteriaName", var4.getCriteria().getName());
         var5.setString("DisplayName", var4.getDisplayName());
         var1.appendTag(var5);
      }

      return var1;
   }

   public NBTTagList func_96503_e() {
      NBTTagList var1 = new NBTTagList();

      for (Score var4 : (Iterable<Score>)(Iterable)this.theScoreboard.func_96528_e()) {
         NBTTagCompound var5 = new NBTTagCompound();
         var5.setString("Name", var4.getPlayerName());
         var5.setString("Objective", var4.func_96645_d().getName());
         var5.setInteger("Score", var4.getScorePoints());
         var1.appendTag(var5);
      }

      return var1;
   }
}
