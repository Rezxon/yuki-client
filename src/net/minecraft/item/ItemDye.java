package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockLog;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemDye extends Item {
   public static final String[] dyeColorNames = new String[]{
      "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "lightBlue", "magenta", "orange", "white"
   };
   public static final String[] dyeIcons = new String[]{
      "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
   };
   public static final int[] dyeColors = new int[]{
      1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
   };
   private IIcon[] dyeIconArray;

   public ItemDye() {
      this.setHasSubtypes(true);
      this.setMaxDurability(0);
      this.setCreativeTab(CreativeTabs.tabMaterials);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      int var2 = MathHelper.clamp_int(par1, 0, 15);
      return this.dyeIconArray[var2];
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      int var2 = MathHelper.clamp_int(stack.getMetadata(), 0, 15);
      return super.getUnlocalizedName() + "." + dyeColorNames[var2];
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
         return false;
      } else {
         if (par1.getMetadata() == 15) {
            if (func_150919_a(par1, par3, par4, par5, par6)) {
               if (!par3.isRemote) {
                  par3.playAuxSFX(2005, par4, par5, par6, 0);
               }

               return true;
            }
         } else if (par1.getMetadata() == 3) {
            Block var11 = par3.a_(par4, par5, par6);
            int var12 = par3.getBlockMetadata(par4, par5, par6);
            if (var11 == Blocks.log && BlockLog.func_150165_c(var12) == 3) {
               if (par7 == 0) {
                  return false;
               }

               if (par7 == 1) {
                  return false;
               }

               if (par7 == 2) {
                  par6--;
               }

               if (par7 == 3) {
                  par6++;
               }

               if (par7 == 4) {
                  par4--;
               }

               if (par7 == 5) {
                  par4++;
               }

               if (par3.isAirBlock(par4, par5, par6)) {
                  int var13 = Blocks.cocoa.onBlockPlaced(par3, par4, par5, par6, par7, par8, par9, par10, 0);
                  par3.setBlock(par4, par5, par6, Blocks.cocoa, var13, 2);
                  if (!par2.capabilities.isCreativeMode) {
                     par1.stackSize--;
                  }
               }

               return true;
            }
         }

         return false;
      }
   }

   public static boolean func_150919_a(ItemStack stack, World worldIn, int x, int y, int z) {
      Block var5 = worldIn.a_(x, y, z);
      if (var5 instanceof IGrowable) {
         IGrowable var6 = (IGrowable)var5;
         if (var6.canFertilize(worldIn, x, y, z, worldIn.isRemote)) {
            if (!worldIn.isRemote) {
               if (var6.shouldFertilize(worldIn, worldIn.rand, x, y, z)) {
                  var6.fertilize(worldIn, worldIn.rand, x, y, z);
               }

               stack.stackSize--;
            }

            return true;
         }
      }

      return false;
   }

   public static void func_150918_a(World par1, int par2, int par3, int par4, int par5) {
      if (par5 == 0) {
         par5 = 15;
      }

      Block var5 = par1.a_(par2, par3, par4);
      if (var5.getMaterial() != Material.air) {
         var5.setBlockBoundsBasedOnState(par1, par2, par3, par4);

         for (int var6 = 0; var6 < par5; var6++) {
            double var7 = itemRand.nextGaussian() * 0.045333332973056376 * 0.44117647F;
            double var9 = itemRand.nextGaussian() * 0.026315789803903852 * 0.76F;
            double var11 = itemRand.nextGaussian() * 0.033809524865107236 * 0.5915493F;
            par1.spawnParticle(
               "happyVillager",
               (double)((float)par2 + itemRand.nextFloat()),
               (double)par3 + (double)itemRand.nextFloat() * var5.getBlockBoundsMaxX(),
               (double)((float)par4 + itemRand.nextFloat()),
               var7,
               var9,
               var11
            );
         }
      }
   }

   @Override
   public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
      if (target instanceof EntitySheep) {
         EntitySheep var4 = (EntitySheep)target;
         int var5 = BlockColored.func_150032_b(stack.getMetadata());
         if (!var4.getSheared() && var4.getFleeceColor() != var5) {
            var4.setFleeceColor(var5);
            stack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      for (int var4 = 0; var4 < 16; var4++) {
         par3.add(new ItemStack(par1, 1, var4));
      }
   }

   @Override
   public void registerIcons(IIconRegister register) {
      this.dyeIconArray = new IIcon[dyeIcons.length];

      for (int var2 = 0; var2 < dyeIcons.length; var2++) {
         this.dyeIconArray[var2] = register.registerIcon(this.getIconString() + "_" + dyeIcons[var2]);
      }
   }
}
