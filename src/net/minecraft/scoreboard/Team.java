package net.minecraft.scoreboard;

public abstract class Team {
   public boolean isSameTeam(Team other) {
      return other == null ? false : this == other;
   }

   public abstract String getRegisteredName();

   public abstract String formatString(String input);

   public abstract boolean func_98297_h();

   public abstract boolean getAllowFriendlyFire();
}
