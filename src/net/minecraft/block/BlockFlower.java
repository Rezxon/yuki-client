package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class BlockFlower extends BlockBush {
   private static final String[][] field_149860_M = new String[][]{
      {"flower_dandelion"},
      {
            "flower_rose",
            "flower_blue_orchid",
            "flower_allium",
            "flower_houstonia",
            "flower_tulip_red",
            "flower_tulip_orange",
            "flower_tulip_white",
            "flower_tulip_pink",
            "flower_oxeye_daisy"
      }
   };
   public static final String[] field_149859_a = new String[]{
      "poppy", "blueOrchid", "allium", "houstonia", "tulipRed", "tulipOrange", "tulipWhite", "tulipPink", "oxeyeDaisy"
   };
   public static final String[] field_149858_b = new String[]{"dandelion"};
   private IIcon[] field_149861_N;
   private int field_149862_O;

   public BlockFlower(int par1) {
      super(Material.plants);
      this.field_149862_O = par1;
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      if (meta >= this.field_149861_N.length) {
         meta = 0;
      }

      return this.field_149861_N[meta];
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149861_N = new IIcon[field_149860_M[this.field_149862_O].length];

      for (int var2 = 0; var2 < this.field_149861_N.length; var2++) {
         this.field_149861_N[var2] = reg.registerIcon(field_149860_M[this.field_149862_O][var2]);
      }
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 0; var4 < this.field_149861_N.length; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }

   public static BlockFlower func_149857_e(String par1) {
      for (String var4 : field_149858_b) {
         if (var4.equals(par1)) {
            return Blocks.yellow_flower;
         }
      }

      for (String var8 : field_149859_a) {
         if (var8.equals(par1)) {
            return Blocks.red_flower;
         }
      }

      return null;
   }

   public static int func_149856_f(String par1) {
      for (int var1 = 0; var1 < field_149858_b.length; var1++) {
         if (field_149858_b[var1].equals(par1)) {
            return var1;
         }
      }

      for (int var2 = 0; var2 < field_149859_a.length; var2++) {
         if (field_149859_a[var2].equals(par1)) {
            return var2;
         }
      }

      return 0;
   }
}
