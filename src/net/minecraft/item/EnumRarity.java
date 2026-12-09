package net.minecraft.item;

import net.minecraft.util.EnumChatFormatting;

public enum EnumRarity {
   common(EnumChatFormatting.WHITE, "Common"),
   uncommon(EnumChatFormatting.YELLOW, "Uncommon"),
   rare(EnumChatFormatting.AQUA, "Rare"),
   epic(EnumChatFormatting.LIGHT_PURPLE, "Epic");

   public final EnumChatFormatting rarityColor;
   public final String rarityName;

   private EnumRarity(EnumChatFormatting par3, String par4) {
      this.rarityColor = par3;
      this.rarityName = par4;
   }
}
