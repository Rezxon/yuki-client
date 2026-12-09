package net.minecraft.entity.item;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityMinecartChest extends EntityMinecartContainer {
   public EntityMinecartChest(World par1) {
      super(par1);
   }

   public EntityMinecartChest(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public void killMinecart(DamageSource par1) {
      super.killMinecart(par1);
      this.dropItemWithOffset(Item.getItemFromBlock(Blocks.chest), 1, 0.0F);
   }

   @Override
   public int getSizeInventory() {
      return 27;
   }

   @Override
   public int getMinecartType() {
      return 1;
   }

   @Override
   public Block getDefaultDisplayTile() {
      return Blocks.chest;
   }

   @Override
   public int getDefaultDisplayTileOffset() {
      return 8;
   }
}
