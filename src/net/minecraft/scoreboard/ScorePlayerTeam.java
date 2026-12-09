package net.minecraft.scoreboard;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class ScorePlayerTeam extends Team {
   private final Scoreboard theScoreboard;
   private final String field_96675_b;
   private final Set membershipSet = new HashSet();
   private String teamNameSPT;
   private String namePrefixSPT = "";
   private String colorSuffix = "";
   private boolean allowFriendlyFire = true;
   private boolean canSeeFriendlyInvisibles = true;

   public ScorePlayerTeam(Scoreboard par1, String par2) {
      this.theScoreboard = par1;
      this.field_96675_b = par2;
      this.teamNameSPT = par2;
   }

   @Override
   public String getRegisteredName() {
      return this.field_96675_b;
   }

   public String func_96669_c() {
      return this.teamNameSPT;
   }

   public void setTeamName(String par1) {
      if (par1 == null) {
         throw new IllegalArgumentException("Name cannot be null");
      } else {
         this.teamNameSPT = par1;
         this.theScoreboard.broadcastTeamRemoved(this);
      }
   }

   public Collection getMembershipCollection() {
      return this.membershipSet;
   }

   public String getColorPrefix() {
      return this.namePrefixSPT;
   }

   public void setNamePrefix(String par1) {
      if (par1 == null) {
         throw new IllegalArgumentException("Prefix cannot be null");
      } else {
         this.namePrefixSPT = par1;
         this.theScoreboard.broadcastTeamRemoved(this);
      }
   }

   public String getColorSuffix() {
      return this.colorSuffix;
   }

   public void setNameSuffix(String par1) {
      if (par1 == null) {
         throw new IllegalArgumentException("Suffix cannot be null");
      } else {
         this.colorSuffix = par1;
         this.theScoreboard.broadcastTeamRemoved(this);
      }
   }

   @Override
   public String formatString(String input) {
      return this.getColorPrefix() + input + this.getColorSuffix();
   }

   public static String formatPlayerName(Team par1, String par2) {
      return par1 == null ? par2 : par1.formatString(par2);
   }

   @Override
   public boolean getAllowFriendlyFire() {
      return this.allowFriendlyFire;
   }

   public void setAllowFriendlyFire(boolean par1) {
      this.allowFriendlyFire = par1;
      this.theScoreboard.broadcastTeamRemoved(this);
   }

   @Override
   public boolean func_98297_h() {
      return this.canSeeFriendlyInvisibles;
   }

   public void setSeeFriendlyInvisiblesEnabled(boolean par1) {
      this.canSeeFriendlyInvisibles = par1;
      this.theScoreboard.broadcastTeamRemoved(this);
   }

   public int func_98299_i() {
      int var1 = 0;
      if (this.getAllowFriendlyFire()) {
         var1 |= 1;
      }

      if (this.func_98297_h()) {
         var1 |= 2;
      }

      return var1;
   }

   public void func_98298_a(int par1) {
      this.setAllowFriendlyFire((par1 & 1) > 0);
      this.setSeeFriendlyInvisiblesEnabled((par1 & 2) > 0);
   }
}
