package net.minecraft.block;

import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockOldLeaf extends BlockLeaves {
   public static final String[][] field_150130_N = new String[][]{
      {"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"},
      {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}
   };
   public static final String[] field_150131_O = new String[]{"oak", "spruce", "birch", "jungle"};

   @Override
   public int getRenderColor(int meta) {
      return (meta & 3) == 1
         ? ColorizerFoliage.getFoliageColorPine()
         : ((meta & 3) == 2 ? ColorizerFoliage.getFoliageColorBirch() : super.getRenderColor(meta));
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      return (var5 & 3) == 1
         ? ColorizerFoliage.getFoliageColorPine()
         : ((var5 & 3) == 2 ? ColorizerFoliage.getFoliageColorBirch() : super.colorMultiplier(worldIn, x, y, z));
   }

   @Override
   public void func_150124_c(World par1, int par2, int par3, int par4, int par5, int par6) {
      if ((par5 & 3) == 0 && par1.rand.nextInt(par6) == 0) {
         this.dropBlockAsItem(par1, par2, par3, par4, new ItemStack(Items.apple, 1, 0));
      }
   }

   @Override
   public int func_150123_b(int par1) {
      int var2 = super.func_150123_b(par1);
      if ((par1 & 3) == 3) {
         var2 = 40;
      }

      return var2;
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return (meta & 3) == 1
         ? this.field_150129_M[this.field_150127_b][1]
         : (
            (meta & 3) == 3
               ? this.field_150129_M[this.field_150127_b][3]
               : ((meta & 3) == 2 ? this.field_150129_M[this.field_150127_b][2] : this.field_150129_M[this.field_150127_b][0])
         );
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      list.add(new ItemStack(itemIn, 1, 0));
      list.add(new ItemStack(itemIn, 1, 1));
      list.add(new ItemStack(itemIn, 1, 2));
      list.add(new ItemStack(itemIn, 1, 3));
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      for (int var2 = 0; var2 < field_150130_N.length; var2++) {
         this.field_150129_M[var2] = new IIcon[field_150130_N[var2].length];

         for (int var3 = 0; var3 < field_150130_N[var2].length; var3++) {
            this.field_150129_M[var2][var3] = reg.registerIcon(field_150130_N[var2][var3]);
         }
      }
   }

   @Override
   public String[] func_150125_e() {
      return field_150131_O;
   }
}
