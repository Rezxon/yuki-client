package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSoup;

public class PotionCounterSimpleModule extends SimpleModule {
   private Setting counter;
   private Setting hideWhenEmpty;
   private Setting hideWhenSpecificAmount;
   private Setting exceedingAmount;

   public PotionCounterSimpleModule() {
      super("Potion Counter", "[10 Pots]");
      this.setDescription("Displays the amount of healing potions or soups in your inventory.");
      this.setCreators(new String[]{"Maxwell"});
   }

   @Override
   public String valueString() {
      return this.getItemFromPlayersInventory() == 0 && (Boolean)this.hideWhenEmpty.getValue()
            || (Boolean)this.hideWhenSpecificAmount.getValue() && this.getItemFromPlayersInventory() > (Integer)this.exceedingAmount.getValue()
         ? null
         : "" + this.getItemFromPlayersInventory();
   }

   @Override
   public String previewString() {
      return this.getItemFromPlayersInventory() != 0 ? "" + this.getItemFromPlayersInventory() : "10";
   }

   @Override
   public String labelName() {
      return " " + (this.getItemFromPlayersInventory() == 1 ? this.counter.getValue().toString().replaceAll("s", "") : this.counter.getValue().toString());
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 40.0F, 56.0F, 80.0F);
   }

   @Override
   public void moreSettings() {
      this.counter = new Setting(this, "Counter").setValue("Pots").method_468(new String[]{"Pots", "Soup"}).setParent(this.labelText);
      this.hideWhenEmpty = new Setting(this, "Hide When Empty").setValue(false);
      this.hideWhenSpecificAmount = new Setting(this, "Hide When Above Specific Amount").setValue(false);
      this.exceedingAmount = new Setting(this, "Exceeded Amount").setValue(10).method_467(0, 29).setParent(this.hideWhenSpecificAmount);
   }

   private int getItemFromPlayersInventory() {
      Minecraft mc = Minecraft.getMinecraft();
      EntityClientPlayerMP player = mc.thePlayer;
      return this.counter.getValue().equals("Pots")
         ? (int)Arrays.stream(player.inventory.mainInventory)
            .filter(Objects::nonNull)
            .filter(item -> item.getItem() instanceof ItemPotion)
            .filter(item -> item.getMetadata() == 16421 | item.getMetadata() == 16453)
            .count()
         : (int)Arrays.stream(player.inventory.mainInventory).filter(Objects::nonNull).filter(item -> item.getItem() instanceof ItemSoup).count();
   }
}
