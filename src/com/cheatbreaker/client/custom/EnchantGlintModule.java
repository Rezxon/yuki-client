package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class EnchantGlintModule extends AbstractModule {
   public Setting inventoryGlint;
   public Setting droppedItemGlint;
   public Setting heldItemGlint;
   public Setting armorGlint;
   public Setting droppedItemGlintColor;
   public Setting inventoryGlintColor;
   public Setting heldItemGlintColor;
   public Setting armorGlintColor;
   public Setting showPotionColor;
   public Setting onlyRenderPotionGlint;
   public Setting excludePotionGlint;
   public Setting shinyPots;
   public Setting boxBoundary;
   public Setting type;

   public EnchantGlintModule() {
      super("Enchantment Glint");
      this.setDefaultState(true);
      new Setting(this, "label").setValue("Glint Options");
      this.inventoryGlint = new Setting(this, "Inventory Glint").setValue(true);
      this.droppedItemGlint = new Setting(this, "Dropped Item Glint").setValue(true);
      this.heldItemGlint = new Setting(this, "Held Item Glint").setValue(true);
      this.armorGlint = new Setting(this, "Armor Glint").setValue(true);
      new Setting(this, "label").setValue("Potion Options");
      this.showPotionColor = new Setting(this, "Show Potion Color").setValue(false).setParent(this.inventoryGlint);
      this.onlyRenderPotionGlint = new Setting(this, "Only Render Potion Glint (Inventory)").setValue(false).setParent(this.inventoryGlint);
      this.excludePotionGlint = new Setting(this, "Exclude Potion Glint (Inventory)").setValue(false).setParent(this.inventoryGlint);
      this.shinyPots = new Setting(this, "Shiny Pots").setValue(false).setParent(this.inventoryGlint);
      this.type = new Setting(this, "Type").setValue(0).method_467(-5, 3);
      this.boxBoundary = new Setting(this, "Shiny Pots Boundary").setValue("Entire Slot").method_468(new String[]{"Entire Slot", "To Border"});
      new Setting(this, "label").setValue("Color Options");
      this.inventoryGlintColor = new Setting(this, "Inventory Glint Color")
         .setValue(-8372020)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.inventoryGlint);
      this.droppedItemGlintColor = new Setting(this, "Dropped Item Glint Color")
         .setValue(-8372020)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.droppedItemGlint);
      this.heldItemGlintColor = new Setting(this, "Held Item Glint Color")
         .setValue(-8372020)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.heldItemGlint);
      this.armorGlintColor = new Setting(this, "Armor Glint Color")
         .setValue(-8372020)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.armorGlint);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/ench_sword.png"), 32, 32);
      this.setDescription("Customize the enchantment glint and/or enable shiny pots overlay.");
   }
}
