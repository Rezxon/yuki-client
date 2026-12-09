package net.minecraft.stats;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

public class Achievement extends StatBase {
   public final int displayColumn;
   public final int displayRow;
   public final Achievement parentAchievement;
   private final String achievementDescription;
   private IStatStringFormat statStringFormatter;
   public final ItemStack theItemStack;
   private boolean isSpecial;

   public Achievement(String par1, String par2, int par3, int par4, Item par5, Achievement par6) {
      this(par1, par2, par3, par4, new ItemStack(par5), par6);
   }

   public Achievement(String par1, String par2, int par3, int par4, Block par5, Achievement par6) {
      this(par1, par2, par3, par4, new ItemStack(par5), par6);
   }

   public Achievement(String par1, String par2, int par3, int par4, ItemStack par5, Achievement par6) {
      super(par1, new ChatComponentTranslation("achievement." + par2));
      this.theItemStack = par5;
      this.achievementDescription = "achievement." + par2 + ".desc";
      this.displayColumn = par3;
      this.displayRow = par4;
      if (par3 < AchievementList.minDisplayColumn) {
         AchievementList.minDisplayColumn = par3;
      }

      if (par4 < AchievementList.minDisplayRow) {
         AchievementList.minDisplayRow = par4;
      }

      if (par3 > AchievementList.maxDisplayColumn) {
         AchievementList.maxDisplayColumn = par3;
      }

      if (par4 > AchievementList.maxDisplayRow) {
         AchievementList.maxDisplayRow = par4;
      }

      this.parentAchievement = par6;
   }

   public Achievement initIndependentStat() {
      this.isIndependent = true;
      return this;
   }

   public Achievement setSpecial() {
      this.isSpecial = true;
      return this;
   }

   public Achievement registerStat() {
      super.registerStat();
      AchievementList.achievementList.add(this);
      return this;
   }

   @Override
   public boolean isAchievement() {
      return true;
   }

   @Override
   public IChatComponent getStatName() {
      IChatComponent var1 = super.getStatName();
      var1.getChatStyle().setColor(this.getSpecial() ? EnumChatFormatting.DARK_PURPLE : EnumChatFormatting.GREEN);
      return var1;
   }

   public Achievement func_150953_b(Class par1) {
      return (Achievement)super.func_150953_b(par1);
   }

   public String getDescription() {
      return this.statStringFormatter != null
         ? this.statStringFormatter.formatString(StatCollector.translateToLocal(this.achievementDescription))
         : StatCollector.translateToLocal(this.achievementDescription);
   }

   public Achievement setStatStringFormatter(IStatStringFormat par1) {
      this.statStringFormatter = par1;
      return this;
   }

   public boolean getSpecial() {
      return this.isSpecial;
   }
}
