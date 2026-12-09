package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

public class ItemPickaxe extends ItemTool {
   private static final Set effectiveBlocks = Sets.newHashSet(
      Blocks.cobblestone,
      Blocks.double_stone_slab,
      Blocks.stone_slab,
      Blocks.stone,
      Blocks.sandstone,
      Blocks.mossy_cobblestone,
      Blocks.iron_ore,
      Blocks.iron_block,
      Blocks.coal_ore,
      Blocks.gold_block,
      Blocks.gold_ore,
      Blocks.diamond_ore,
      Blocks.diamond_block,
      Blocks.ice,
      Blocks.netherrack,
      Blocks.lapis_ore,
      Blocks.lapis_block,
      Blocks.redstone_ore,
      Blocks.lit_redstone_ore,
      Blocks.rail,
      Blocks.detector_rail,
      Blocks.golden_rail,
      Blocks.activator_rail
   );

   public ItemPickaxe(Item.ToolMaterial par1) {
      super(2.0F, par1, effectiveBlocks);
   }

   @Override
   public boolean canItemHarvestBlock(Block var1) {
      return var1 == Blocks.obsidian
         ? this.toolMaterial.getHarvestLevel() == 3
         : (
            var1 == Blocks.diamond_block || var1 == Blocks.diamond_ore
               ? this.toolMaterial.getHarvestLevel() >= 2
               : (
                  var1 == Blocks.emerald_ore || var1 == Blocks.emerald_block
                     ? this.toolMaterial.getHarvestLevel() >= 2
                     : (
                        var1 == Blocks.gold_block || var1 == Blocks.gold_ore
                           ? this.toolMaterial.getHarvestLevel() >= 2
                           : (
                              var1 == Blocks.iron_block || var1 == Blocks.iron_ore
                                 ? this.toolMaterial.getHarvestLevel() >= 1
                                 : (
                                    var1 == Blocks.lapis_block || var1 == Blocks.lapis_ore
                                       ? this.toolMaterial.getHarvestLevel() >= 1
                                       : (
                                          var1 != Blocks.redstone_ore && var1 != Blocks.lit_redstone_ore
                                             ? (
                                                var1.getMaterial() == Material.rock
                                                   ? true
                                                   : (var1.getMaterial() == Material.iron ? true : var1.getMaterial() == Material.anvil)
                                             )
                                             : this.toolMaterial.getHarvestLevel() >= 2
                                       )
                                 )
                           )
                     )
               )
         );
   }

   @Override
   public float getStrVsBlock(ItemStack var1, Block var2) {
      return var2.getMaterial() != Material.iron && var2.getMaterial() != Material.anvil && var2.getMaterial() != Material.rock
         ? super.getStrVsBlock(var1, var2)
         : this.efficiencyOnProperMaterial;
   }
}
