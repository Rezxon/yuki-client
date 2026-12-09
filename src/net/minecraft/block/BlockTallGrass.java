package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.IIcon;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTallGrass extends BlockBush implements IGrowable {
   private static final String[] field_149871_a = new String[]{"deadbush", "tallgrass", "fern"};
   private IIcon[] field_149870_b;

   public BlockTallGrass() {
      super(Material.vine);
      float var1 = 0.8064516F * 0.496F;
      this.setBlockBounds(
         0.2972973F * 1.6818181F - var1,
         0.0F,
         0.20192307F * 2.4761906F - var1,
         0.18032786F * 2.7727275F + var1,
         1.0222223F * 0.7826087F,
         1.2266667F * 0.4076087F + var1
      );
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      if (meta >= this.field_149870_b.length) {
         meta = 0;
      }

      return this.field_149870_b[meta];
   }

   @Override
   public int getBlockColor() {
      double var1 = 0.2413793F * 2.071428611114318;
      double var3 = 1.0;
      return ColorizerGrass.getGrassColor(var1, var3);
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return this.canPlaceBlockOn(worldIn.a_(x, y - 1, z));
   }

   @Override
   public int getRenderColor(int meta) {
      return meta == 0 ? 16777215 : ColorizerGrass.getGrassColor(2.4999999627470975 * 0.2F, 1.0);
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      return var5 == 0 ? 16777215 : worldIn.a_(x, z).getBiomeGrassColor(x, y, z);
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return random.nextInt(8) == 0 ? Items.wheat_seeds : null;
   }

   @Override
   public int quantityDroppedWithBonus(int maxBonus, Random random) {
      return 1 + random.nextInt(maxBonus * 2 + 1);
   }

   @Override
   public void harvestBlock(World worldIn, EntityPlayer player, int x, int y, int z, int meta) {
      if (!worldIn.isRemote && player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.shears) {
         player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(this)], 1);
         this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Blocks.tallgrass, 1, meta));
      } else {
         super.harvestBlock(worldIn, player, x, y, z, meta);
      }
   }

   @Override
   public int getDamageValue(World worldIn, int x, int y, int z) {
      return worldIn.getBlockMetadata(x, y, z);
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 1; var4 < 3; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149870_b = new IIcon[field_149871_a.length];

      for (int var2 = 0; var2 < this.field_149870_b.length; var2++) {
         this.field_149870_b[var2] = reg.registerIcon(field_149871_a[var2]);
      }
   }

   @Override
   public boolean canFertilize(World worldIn, int x, int y, int z, boolean isClient) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      return var6 != 0;
   }

   @Override
   public boolean shouldFertilize(World worldIn, Random random, int x, int y, int z) {
      return true;
   }

   @Override
   public void fertilize(World worldIn, Random random, int x, int y, int z) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      byte var7 = 2;
      if (var6 == 2) {
         var7 = 3;
      }

      if (Blocks.double_plant.canPlaceBlockAt(worldIn, x, y, z)) {
         Blocks.double_plant.func_149889_c(worldIn, x, y, z, var7, 2);
      }
   }
}
