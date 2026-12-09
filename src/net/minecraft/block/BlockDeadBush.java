package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class BlockDeadBush extends BlockBush {
   public BlockDeadBush() {
      super(Material.vine);
      float var1 = 0.44680852F * 0.8952381F;
      this.setBlockBounds(
         0.5730337F * 0.87254906F - var1,
         0.0F,
         0.13793103F * 3.625F - var1,
         1.8181819F * 0.275F + var1,
         1.309091F * 0.6111111F,
         0.12711865F * 3.9333334F + var1
      );
   }

   @Override
   public boolean canPlaceBlockOn(Block ground) {
      return ground == Blocks.sand || ground == Blocks.hardened_clay || ground == Blocks.stained_hardened_clay || ground == Blocks.dirt;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public void harvestBlock(World worldIn, EntityPlayer player, int x, int y, int z, int meta) {
      if (!worldIn.isRemote && player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.shears) {
         player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(this)], 1);
         this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Blocks.deadbush, 1, meta));
      } else {
         super.harvestBlock(worldIn, player, x, y, z, meta);
      }
   }
}
