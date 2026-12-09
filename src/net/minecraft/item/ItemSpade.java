package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public class ItemSpade extends ItemTool {
   private static final Set field_150916_c = Sets.newHashSet(
      Blocks.grass, Blocks.dirt, Blocks.sand, Blocks.gravel, Blocks.snow_layer, Blocks.snow, Blocks.clay, Blocks.farmland, Blocks.soul_sand, Blocks.mycelium
   );

   public ItemSpade(Item.ToolMaterial par1) {
      super(1.0F, par1, field_150916_c);
   }

   @Override
   public boolean canItemHarvestBlock(Block var1) {
      return var1 == Blocks.snow_layer ? true : var1 == Blocks.snow;
   }
}
