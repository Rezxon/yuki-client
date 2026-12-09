package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class BlockSilverfish extends Block {
   public static final String[] field_150198_a = new String[]{"stone", "cobble", "brick", "mossybrick", "crackedbrick", "chiseledbrick"};

   public BlockSilverfish() {
      super(Material.clay);
      this.setHardness(0.0F);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      switch (meta) {
         case 1:
            return Blocks.cobblestone.getBlockTextureFromSide(side);
         case 2:
            return Blocks.stonebrick.getBlockTextureFromSide(side);
         case 3:
            return Blocks.stonebrick.getIcon(side, 1);
         case 4:
            return Blocks.stonebrick.getIcon(side, 2);
         case 5:
            return Blocks.stonebrick.getIcon(side, 3);
         default:
            return Blocks.stone.getBlockTextureFromSide(side);
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }

   @Override
   public void onBlockDestroyedByPlayer(World worldIn, int x, int y, int z, int meta) {
      if (!worldIn.isRemote) {
         EntitySilverfish var6 = new EntitySilverfish(worldIn);
         var6.setLocationAndAngles((double)x + 0.26530612F * 1.8846154364608463, (double)y, (double)z + 17.5 * 0.02857142857142857, 0.0F, 0.0F);
         worldIn.spawnEntityInWorld(var6);
         var6.spawnExplosionParticle();
      }

      super.onBlockDestroyedByPlayer(worldIn, x, y, z, meta);
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   public static boolean func_150196_a(Block par1) {
      return par1 == Blocks.stone || par1 == Blocks.cobblestone || par1 == Blocks.stonebrick;
   }

   public static int func_150195_a(Block par1, int par2) {
      if (par2 == 0) {
         if (par1 == Blocks.cobblestone) {
            return 1;
         }

         if (par1 == Blocks.stonebrick) {
            return 2;
         }
      } else if (par1 == Blocks.stonebrick) {
         switch (par2) {
            case 1:
               return 3;
            case 2:
               return 4;
            case 3:
               return 5;
         }
      }

      return 0;
   }

   public static ImmutablePair func_150197_b(int par1) {
      switch (par1) {
         case 1:
            return new ImmutablePair<>(Blocks.cobblestone, 0);
         case 2:
            return new ImmutablePair<>(Blocks.stonebrick, 0);
         case 3:
            return new ImmutablePair<>(Blocks.stonebrick, 1);
         case 4:
            return new ImmutablePair<>(Blocks.stonebrick, 2);
         case 5:
            return new ImmutablePair<>(Blocks.stonebrick, 3);
         default:
            return new ImmutablePair<>(Blocks.stone, 0);
      }
   }

   @Override
   public ItemStack createStackedBlock(int meta) {
      switch (meta) {
         case 1:
            return new ItemStack(Blocks.cobblestone);
         case 2:
            return new ItemStack(Blocks.stonebrick);
         case 3:
            return new ItemStack(Blocks.stonebrick, 1, 1);
         case 4:
            return new ItemStack(Blocks.stonebrick, 1, 2);
         case 5:
            return new ItemStack(Blocks.stonebrick, 1, 3);
         default:
            return new ItemStack(Blocks.stone);
      }
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      if (!worldIn.isRemote) {
         EntitySilverfish var8 = new EntitySilverfish(worldIn);
         var8.setLocationAndAngles((double)x + 0.1562499976716936 * 3.2F, (double)y, (double)z + 1.5555556F * 0.32142856595467556, 0.0F, 0.0F);
         worldIn.spawnEntityInWorld(var8);
         var8.spawnExplosionParticle();
      }
   }

   @Override
   public int getDamageValue(World worldIn, int x, int y, int z) {
      return worldIn.getBlockMetadata(x, y, z);
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 0; var4 < field_150198_a.length; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }
}
