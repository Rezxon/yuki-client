package net.minecraft.world;

import java.util.TreeMap;
import net.minecraft.nbt.NBTTagCompound;

public class GameRules {
   private TreeMap theGameRules = new TreeMap();

   public GameRules() {
      this.addGameRule("doFireTick", "true");
      this.addGameRule("mobGriefing", "true");
      this.addGameRule("keepInventory", "false");
      this.addGameRule("doMobSpawning", "true");
      this.addGameRule("doMobLoot", "true");
      this.addGameRule("doTileDrops", "true");
      this.addGameRule("commandBlockOutput", "true");
      this.addGameRule("naturalRegeneration", "true");
      this.addGameRule("doDaylightCycle", "true");
   }

   public void addGameRule(String par1Str, String par2Str) {
      this.theGameRules.put(par1Str, new GameRules.Value(par2Str));
   }

   public void setOrCreateGameRule(String par1Str, String par2Str) {
      GameRules.Value var3 = (GameRules.Value)this.theGameRules.get(par1Str);
      if (var3 != null) {
         var3.setValue(par2Str);
      } else {
         this.addGameRule(par1Str, par2Str);
      }
   }

   public String getGameRuleStringValue(String par1Str) {
      GameRules.Value var2 = (GameRules.Value)this.theGameRules.get(par1Str);
      return var2 != null ? var2.getGameRuleStringValue() : "";
   }

   public boolean getGameRuleBooleanValue(String par1Str) {
      GameRules.Value var2 = (GameRules.Value)this.theGameRules.get(par1Str);
      return var2 != null ? var2.getGameRuleBooleanValue() : false;
   }

   public NBTTagCompound writeGameRulesToNBT() {
      NBTTagCompound var1 = new NBTTagCompound();

      for (String var3 : (Iterable<String>)(Iterable)this.theGameRules.keySet()) {
         GameRules.Value var4 = (GameRules.Value)this.theGameRules.get(var3);
         var1.setString(var3, var4.getGameRuleStringValue());
      }

      return var1;
   }

   public void readGameRulesFromNBT(NBTTagCompound par1NBTTagCompound) {
      for (String var4 : (Iterable<String>)(Iterable)par1NBTTagCompound.getKeySet()) {
         String var5 = par1NBTTagCompound.getString(var4);
         this.setOrCreateGameRule(var4, var5);
      }
   }

   public String[] getRules() {
      return (String[])this.theGameRules.keySet().toArray(new String[0]);
   }

   public boolean hasRule(String par1Str) {
      return this.theGameRules.containsKey(par1Str);
   }

   public static class Value {
      private String valueString;
      private boolean valueBoolean;
      private int valueInteger;
      private double valueDouble;

      public Value(String par1Str) {
         this.setValue(par1Str);
      }

      public void setValue(String par1Str) {
         this.valueString = par1Str;
         if (par1Str != null) {
            if (par1Str.equals("false")) {
               this.valueBoolean = false;
               return;
            }

            if (par1Str.equals("true")) {
               this.valueBoolean = true;
               return;
            }
         }

         this.valueBoolean = Boolean.parseBoolean(par1Str);

         try {
            this.valueInteger = Integer.parseInt(par1Str);
         } catch (NumberFormatException var4) {
         }

         try {
            this.valueDouble = Double.parseDouble(par1Str);
         } catch (NumberFormatException var3) {
         }
      }

      public String getGameRuleStringValue() {
         return this.valueString;
      }

      public boolean getGameRuleBooleanValue() {
         return this.valueBoolean;
      }
   }
}
