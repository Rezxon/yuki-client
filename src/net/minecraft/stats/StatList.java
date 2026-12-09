package net.minecraft.stats;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ChatComponentTranslation;

public class StatList {
   public static Map oneShotStats = new HashMap();
   public static List allStats = new ArrayList();
   public static List generalStats = new ArrayList();
   public static List itemStats = new ArrayList();
   public static List objectMineStats = new ArrayList();
   public static StatBase leaveGameStat = new StatBasic("stat.leaveGame", new ChatComponentTranslation("stat.leaveGame")).initIndependentStat().registerStat();
   public static StatBase minutesPlayedStat = new StatBasic("stat.playOneMinute", new ChatComponentTranslation("stat.playOneMinute"), StatBase.timeStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceWalkedStat = new StatBasic("stat.walkOneCm", new ChatComponentTranslation("stat.walkOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceSwumStat = new StatBasic("stat.swimOneCm", new ChatComponentTranslation("stat.swimOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceFallenStat = new StatBasic("stat.fallOneCm", new ChatComponentTranslation("stat.fallOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceClimbedStat = new StatBasic("stat.climbOneCm", new ChatComponentTranslation("stat.climbOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceFlownStat = new StatBasic("stat.flyOneCm", new ChatComponentTranslation("stat.flyOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceDoveStat = new StatBasic("stat.diveOneCm", new ChatComponentTranslation("stat.diveOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceByMinecartStat = new StatBasic(
         "stat.minecartOneCm", new ChatComponentTranslation("stat.minecartOneCm"), StatBase.distanceStatType
      )
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceByBoatStat = new StatBasic("stat.boatOneCm", new ChatComponentTranslation("stat.boatOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase distanceByPigStat = new StatBasic("stat.pigOneCm", new ChatComponentTranslation("stat.pigOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase field_151185_q = new StatBasic("stat.horseOneCm", new ChatComponentTranslation("stat.horseOneCm"), StatBase.distanceStatType)
      .initIndependentStat()
      .registerStat();
   public static StatBase jumpStat = new StatBasic("stat.jump", new ChatComponentTranslation("stat.jump")).initIndependentStat().registerStat();
   public static StatBase dropStat = new StatBasic("stat.drop", new ChatComponentTranslation("stat.drop")).initIndependentStat().registerStat();
   public static StatBase damageDealtStat = new StatBasic("stat.damageDealt", new ChatComponentTranslation("stat.damageDealt"), StatBase.field_111202_k)
      .registerStat();
   public static StatBase damageTakenStat = new StatBasic("stat.damageTaken", new ChatComponentTranslation("stat.damageTaken"), StatBase.field_111202_k)
      .registerStat();
   public static StatBase deathsStat = new StatBasic("stat.deaths", new ChatComponentTranslation("stat.deaths")).registerStat();
   public static StatBase mobKillsStat = new StatBasic("stat.mobKills", new ChatComponentTranslation("stat.mobKills")).registerStat();
   public static StatBase animalsBredStat = new StatBasic("stat.animalsBred", new ChatComponentTranslation("stat.animalsBred")).registerStat();
   public static StatBase playerKillsStat = new StatBasic("stat.playerKills", new ChatComponentTranslation("stat.playerKills")).registerStat();
   public static StatBase fishCaughtStat = new StatBasic("stat.fishCaught", new ChatComponentTranslation("stat.fishCaught")).registerStat();
   public static StatBase field_151183_A = new StatBasic("stat.junkFished", new ChatComponentTranslation("stat.junkFished")).registerStat();
   public static StatBase field_151184_B = new StatBasic("stat.treasureFished", new ChatComponentTranslation("stat.treasureFished")).registerStat();
   public static final StatBase[] mineBlockStatArray = new StatBase[4096];
   public static final StatBase[] objectCraftStats = new StatBase[32000];
   public static final StatBase[] objectUseStats = new StatBase[32000];
   public static final StatBase[] objectBreakStats = new StatBase[32000];

   public static void func_151178_a() {
      func_151181_c();
      initStats();
      func_151179_e();
      initCraftableStats();
      AchievementList.init();
      EntityList.func_151514_a();
   }

   private static void initCraftableStats() {
      HashSet var0 = new HashSet();

      for (IRecipe var2 : (Iterable<IRecipe>)(Iterable)CraftingManager.getInstance().getRecipeList()) {
         if (var2.getRecipeOutput() != null) {
            var0.add(var2.getRecipeOutput().getItem());
         }
      }

      for (ItemStack var6 : (Iterable<ItemStack>)(Iterable)FurnaceRecipes.instance().getSmeltingList().values()) {
         var0.add(var6.getItem());
      }

      for (Item var7 : (Iterable<Item>)(Iterable)var0) {
         if (var7 != null) {
            int var3 = Item.getIdFromItem(var7);
            objectCraftStats[var3] = new StatCrafting(
                  "stat.craftItem." + var3, new ChatComponentTranslation("stat.craftItem", new ItemStack(var7).func_151000_E()), var7
               )
               .registerStat();
         }
      }

      replaceAllSimilarBlocks(objectCraftStats);
   }

   private static void func_151181_c() {
      for (Block var1 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
         if (Item.getItemFromBlock(var1) != null) {
            int var2 = Block.getIdFromBlock(var1);
            if (var1.getEnableStats()) {
               mineBlockStatArray[var2] = new StatCrafting(
                     "stat.mineBlock." + var2, new ChatComponentTranslation("stat.mineBlock", new ItemStack(var1).func_151000_E()), Item.getItemFromBlock(var1)
                  )
                  .registerStat();
               objectMineStats.add((StatCrafting)mineBlockStatArray[var2]);
            }
         }
      }

      replaceAllSimilarBlocks(mineBlockStatArray);
   }

   private static void initStats() {
      for (Item var1 : (Iterable<Item>)(Iterable)Item.itemRegistry) {
         if (var1 != null) {
            int var2 = Item.getIdFromItem(var1);
            objectUseStats[var2] = new StatCrafting(
                  "stat.useItem." + var2, new ChatComponentTranslation("stat.useItem", new ItemStack(var1).func_151000_E()), var1
               )
               .registerStat();
            if (!(var1 instanceof ItemBlock)) {
               itemStats.add((StatCrafting)objectUseStats[var2]);
            }
         }
      }

      replaceAllSimilarBlocks(objectUseStats);
   }

   private static void func_151179_e() {
      for (Item var1 : (Iterable<Item>)(Iterable)Item.itemRegistry) {
         if (var1 != null) {
            int var2 = Item.getIdFromItem(var1);
            if (var1.isDamageable()) {
               objectBreakStats[var2] = new StatCrafting(
                     "stat.breakItem." + var2, new ChatComponentTranslation("stat.breakItem", new ItemStack(var1).func_151000_E()), var1
                  )
                  .registerStat();
            }
         }
      }

      replaceAllSimilarBlocks(objectBreakStats);
   }

   private static void replaceAllSimilarBlocks(StatBase[] par1) {
      func_151180_a(par1, Blocks.water, Blocks.flowing_water);
      func_151180_a(par1, Blocks.lava, Blocks.flowing_lava);
      func_151180_a(par1, Blocks.lit_pumpkin, Blocks.pumpkin);
      func_151180_a(par1, Blocks.lit_furnace, Blocks.furnace);
      func_151180_a(par1, Blocks.lit_redstone_ore, Blocks.redstone_ore);
      func_151180_a(par1, Blocks.powered_repeater, Blocks.unpowered_repeater);
      func_151180_a(par1, Blocks.powered_comparator, Blocks.unpowered_comparator);
      func_151180_a(par1, Blocks.redstone_torch, Blocks.unlit_redstone_torch);
      func_151180_a(par1, Blocks.lit_redstone_lamp, Blocks.redstone_lamp);
      func_151180_a(par1, Blocks.red_mushroom, Blocks.brown_mushroom);
      func_151180_a(par1, Blocks.double_stone_slab, Blocks.stone_slab);
      func_151180_a(par1, Blocks.double_wooden_slab, Blocks.wooden_slab);
      func_151180_a(par1, Blocks.grass, Blocks.dirt);
      func_151180_a(par1, Blocks.farmland, Blocks.dirt);
   }

   private static void func_151180_a(StatBase[] par1, Block par2, Block par3) {
      int var3 = Block.getIdFromBlock(par2);
      int var4 = Block.getIdFromBlock(par3);
      if (par1[var3] != null && par1[var4] == null) {
         par1[var4] = par1[var3];
      } else {
         allStats.remove(par1[var3]);
         objectMineStats.remove(par1[var3]);
         generalStats.remove(par1[var3]);
         par1[var3] = par1[var4];
      }
   }

   public static StatBase func_151182_a(EntityList.EntityEggInfo par1) {
      String var1 = EntityList.getStringFromID(par1.spawnedID);
      return var1 == null
         ? null
         : new StatBase("stat.killEntity." + var1, new ChatComponentTranslation("stat.entityKill", new ChatComponentTranslation("entity." + var1 + ".name")))
            .registerStat();
   }

   public static StatBase func_151176_b(EntityList.EntityEggInfo par1) {
      String var1 = EntityList.getStringFromID(par1.spawnedID);
      return var1 == null
         ? null
         : new StatBase(
               "stat.entityKilledBy." + var1, new ChatComponentTranslation("stat.entityKilledBy", new ChatComponentTranslation("entity." + var1 + ".name"))
            )
            .registerStat();
   }

   public static StatBase getOneShotStat(String var0) {
      return (StatBase)oneShotStats.get(var0);
   }
}
