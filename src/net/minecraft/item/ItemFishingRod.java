package net.minecraft.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemFishingRod extends Item {
   private IIcon theIcon;

   public ItemFishingRod() {
      this.setMaxDurability(64);
      this.setMaxStackSize(1);
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   @Override
   public boolean shouldRotateAroundWhenRendering() {
      return true;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (player.fishEntity != null) {
         int var4 = player.fishEntity.handleHookRetraction();
         itemStackIn.damageItem(var4, player);
         player.swingItem();
      } else {
         worldIn.playSoundAtEntity(
            player, "random.bow", 0.59375F * 0.84210527F, 3.3809524F * 0.11830986F / (itemRand.nextFloat() * 0.4375F * 0.9142857F + 2.5277777F * 0.31648353F)
         );
         if (!worldIn.isRemote) {
            worldIn.spawnEntityInWorld(new EntityFishHook(worldIn, player));
         }

         player.swingItem();
      }

      return itemStackIn;
   }

   @Override
   public void registerIcons(IIconRegister register) {
      this.itemIcon = register.registerIcon(this.getIconString() + "_uncast");
      this.theIcon = register.registerIcon(this.getIconString() + "_cast");
   }

   public IIcon func_94597_g() {
      return this.theIcon;
   }

   @Override
   public boolean isItemTool(ItemStack par1) {
      return super.isItemTool(par1);
   }

   @Override
   public int getItemEnchantability() {
      return 1;
   }
}
