package net.minecraft.block;

import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockNetherWart extends BlockBush {
   private IIcon[] field_149883_a;

   public BlockNetherWart() {
      this.setTickRandomly(true);
      float var1 = 1.2678572F * 0.39436617F;
      this.setBlockBounds(
         0.15168539F * 3.2962964F - var1,
         0.0F,
         26.5F * 0.018867925F - var1,
         0.048913043F * 10.222222F + var1,
         0.22222222F * 1.125F,
         0.5307692F * 0.942029F + var1
      );
      this.setCreativeTab((CreativeTabs)null);
   }

   @Override
   public boolean canPlaceBlockOn(Block ground) {
      return ground == Blocks.soul_sand;
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return this.canPlaceBlockOn(worldIn.a_(x, y - 1, z));
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      if (var6 < 3 && random.nextInt(10) == 0) {
         worldIn.setBlockMetadataWithNotify(x, y, z, ++var6, 2);
      }

      super.updateTick(worldIn, x, y, z, random);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return meta >= 3 ? this.field_149883_a[2] : (meta > 0 ? this.field_149883_a[1] : this.field_149883_a[0]);
   }

   @Override
   public int getRenderType() {
      return 6;
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      if (!worldIn.isRemote) {
         int var8 = 1;
         if (meta >= 3) {
            var8 = 2 + worldIn.rand.nextInt(3);
            if (fortune > 0) {
               var8 += worldIn.rand.nextInt(fortune + 1);
            }
         }

         for (int var9 = 0; var9 < var8; var9++) {
            this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Items.nether_wart));
         }
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.nether_wart;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149883_a = new IIcon[3];

      for (int var2 = 0; var2 < this.field_149883_a.length; var2++) {
         this.field_149883_a[var2] = reg.registerIcon(this.getTextureName() + "_stage_" + var2);
      }
   }
}
