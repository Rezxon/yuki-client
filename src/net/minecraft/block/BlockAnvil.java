package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockAnvil extends BlockFalling {
   public static final String[] anvilDamageNames = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
   private static final String[] anvilIconNames = new String[]{"anvil_top_damaged_0", "anvil_top_damaged_1", "anvil_top_damaged_2"};
   public int anvilRenderSide;
   private IIcon[] anvilIcons;

   public BlockAnvil() {
      super(Material.anvil);
      this.setLightOpacity(0);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      if (this.anvilRenderSide == 3 && side == 1) {
         int var3 = (meta >> 2) % this.anvilIcons.length;
         return this.anvilIcons[var3];
      } else {
         return this.blockIcon;
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("anvil_base");
      this.anvilIcons = new IIcon[anvilIconNames.length];

      for (int var2 = 0; var2 < this.anvilIcons.length; var2++) {
         this.anvilIcons[var2] = reg.registerIcon(anvilIconNames[var2]);
      }
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.11607142264137493 * 4.3076925F) & 3;
      int var8 = worldIn.getBlockMetadata(x, y, z) >> 2;
      var7 = ++var7 % 4;
      if (var7 == 0) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 2 | var8 << 2, 2);
      }

      if (var7 == 1) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 3 | var8 << 2, 2);
      }

      if (var7 == 2) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 0 | var8 << 2, 2);
      }

      if (var7 == 3) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 1 | var8 << 2, 2);
      }
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.isRemote) {
         return true;
      } else {
         player.displayGUIAnvil(x, y, z);
         return true;
      }
   }

   @Override
   public int getRenderType() {
      return 35;
   }

   @Override
   public int damageDropped(int meta) {
      return meta >> 2;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z) & 3;
      if (var5 != 3 && var5 != 1) {
         this.setBlockBounds(0.21428572F * 0.5833333F, 0.0F, 0.0F, 0.8783784F * 0.99615383F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 2.5555556F * 0.048913043F, 1.0F, 1.0F, 0.5833333F * 1.5F);
      }
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      list.add(new ItemStack(itemIn, 1, 0));
      list.add(new ItemStack(itemIn, 1, 1));
      list.add(new ItemStack(itemIn, 1, 2));
   }

   @Override
   public void onStartFalling(EntityFallingBlock var1) {
      var1.setHurtEntities(true);
   }

   @Override
   public void playSoundWhenFallen(World var1, int var2, int var3, int var4, int var5) {
      var1.playAuxSFX(1022, var2, var3, var4, 0);
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return true;
   }
}
