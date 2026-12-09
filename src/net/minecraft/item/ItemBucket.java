package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class ItemBucket extends Item {
   private Block isFull;

   public ItemBucket(Block par1) {
      this.maxStackSize = 1;
      this.isFull = par1;
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      boolean var4 = this.isFull == Blocks.air;
      MovingObjectPosition var5 = this.getMovingObjectPositionFromPlayer(worldIn, player, var4);
      if (var5 == null) {
         return itemStackIn;
      } else {
         if (var5.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            int var6 = var5.blockX;
            int var7 = var5.blockY;
            int var8 = var5.blockZ;
            if (!worldIn.canMineBlock(player, var6, var7, var8)) {
               return itemStackIn;
            }

            if (var4) {
               if (!player.canPlayerEdit(var6, var7, var8, var5.sideHit, itemStackIn)) {
                  return itemStackIn;
               }

               Material var9 = worldIn.a_(var6, var7, var8).getMaterial();
               int var10 = worldIn.getBlockMetadata(var6, var7, var8);
               if (var9 == Material.water && var10 == 0) {
                  worldIn.setBlockToAir(var6, var7, var8);
                  return this.func_150910_a(itemStackIn, player, Items.water_bucket);
               }

               if (var9 == Material.lava && var10 == 0) {
                  worldIn.setBlockToAir(var6, var7, var8);
                  return this.func_150910_a(itemStackIn, player, Items.lava_bucket);
               }
            } else {
               if (this.isFull == Blocks.air) {
                  return new ItemStack(Items.bucket);
               }

               if (var5.sideHit == 0) {
                  var7--;
               }

               if (var5.sideHit == 1) {
                  var7++;
               }

               if (var5.sideHit == 2) {
                  var8--;
               }

               if (var5.sideHit == 3) {
                  var8++;
               }

               if (var5.sideHit == 4) {
                  var6--;
               }

               if (var5.sideHit == 5) {
                  var6++;
               }

               if (!player.canPlayerEdit(var6, var7, var8, var5.sideHit, itemStackIn)) {
                  return itemStackIn;
               }

               if (this.tryPlaceContainedLiquid(worldIn, var6, var7, var8) && !player.capabilities.isCreativeMode) {
                  return new ItemStack(Items.bucket);
               }
            }
         }

         return itemStackIn;
      }
   }

   private ItemStack func_150910_a(ItemStack par1, EntityPlayer par2, Item par3) {
      if (par2.capabilities.isCreativeMode) {
         return par1;
      } else if (--par1.stackSize <= 0) {
         return new ItemStack(par3);
      } else {
         if (!par2.inventory.addItemStackToInventory(new ItemStack(par3))) {
            par2.dropPlayerItemWithRandomChoice(new ItemStack(par3, 1, 0), false);
         }

         return par1;
      }
   }

   public boolean tryPlaceContainedLiquid(World par1, int par2, int par3, int par4) {
      if (this.isFull == Blocks.air) {
         return false;
      } else {
         Material var5 = par1.a_(par2, par3, par4).getMaterial();
         boolean var6 = !var5.isSolid();
         if (!par1.isAirBlock(par2, par3, par4) && !var6) {
            return false;
         } else {
            if (par1.provider.isHellWorld && this.isFull == Blocks.flowing_water) {
               par1.playSoundEffect(
                  (double)((float)par2 + 0.54545456F * 0.9166667F),
                  (double)((float)par3 + 1.3285714F * 0.37634408F),
                  (double)((float)par4 + 4.1875F * 0.11940298F),
                  "random.fizz",
                  0.011235955F * 44.5F,
                  19.0F * 0.1368421F + (par1.rand.nextFloat() - par1.rand.nextFloat()) * 0.51358026F * 1.5576923F
               );

               for (int var7 = 0; var7 < 8; var7++) {
                  par1.spawnParticle("largesmoke", (double)par2 + Math.random(), (double)par3 + Math.random(), (double)par4 + Math.random(), 0.0, 0.0, 0.0);
               }
            } else {
               if (!par1.isRemote && var6 && !var5.isLiquid()) {
                  par1.breakBlock(par2, par3, par4, true);
               }

               par1.setBlock(par2, par3, par4, this.isFull, 0, 3);
            }

            return true;
         }
      }
   }
}
