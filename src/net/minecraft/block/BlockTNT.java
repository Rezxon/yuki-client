package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.util.IIcon;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class BlockTNT extends Block {
   private IIcon field_150116_a;
   private IIcon field_150115_b;

   public BlockTNT() {
      super(Material.tnt);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 0 ? this.field_150115_b : (side == 1 ? this.field_150116_a : this.blockIcon);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      if (worldIn.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.onBlockDestroyedByPlayer(worldIn, x, y, z, 1);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (worldIn.isBlockIndirectlyGettingPowered(x, y, z)) {
         this.onBlockDestroyedByPlayer(worldIn, x, y, z, 1);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public int quantityDropped(Random random) {
      return 1;
   }

   @Override
   public void onBlockDestroyedByExplosion(World worldIn, int x, int y, int z, Explosion explosionIn) {
      if (!worldIn.isRemote) {
         EntityTNTPrimed var6 = new EntityTNTPrimed(
            worldIn,
            (double)((float)x + 2.0555556F * 0.24324325F),
            (double)((float)y + 0.627907F * 0.7962963F),
            (double)((float)z + 0.74603176F * 0.67021275F),
            explosionIn.getExplosivePlacedBy()
         );
         var6.fuse = worldIn.rand.nextInt(var6.fuse / 4) + var6.fuse / 8;
         worldIn.spawnEntityInWorld(var6);
      }
   }

   @Override
   public void onBlockDestroyedByPlayer(World worldIn, int x, int y, int z, int meta) {
      this.func_150114_a(worldIn, x, y, z, meta, (EntityLivingBase)null);
   }

   public void func_150114_a(World par1, int par2, int par3, int par4, int par5, EntityLivingBase par6) {
      if (!par1.isRemote && (par5 & 1) == 1) {
         EntityTNTPrimed var7 = new EntityTNTPrimed(
            par1,
            (double)((float)par2 + 0.4431818F * 1.1282052F),
            (double)((float)par3 + 4.5454545F * 0.11F),
            (double)((float)par4 + 1.2115384F * 0.41269842F),
            par6
         );
         par1.spawnEntityInWorld(var7);
         par1.playSoundAtEntity(var7, "game.tnt.primed", 1.0F, 1.0F);
      }
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.flint_and_steel) {
         this.func_150114_a(worldIn, x, y, z, 1, player);
         worldIn.setBlockToAir(x, y, z);
         player.getCurrentEquippedItem().damageItem(1, player);
         return true;
      } else {
         return super.onBlockActivated(worldIn, x, y, z, player, side, subX, subY, subZ);
      }
   }

   @Override
   public void onEntityCollidedWithBlock(World worldIn, int x, int y, int z, Entity entityIn) {
      if (entityIn instanceof EntityArrow && !worldIn.isRemote) {
         EntityArrow var6 = (EntityArrow)entityIn;
         if (var6.isBurning()) {
            this.func_150114_a(worldIn, x, y, z, 1, var6.shootingEntity instanceof EntityLivingBase ? (EntityLivingBase)var6.shootingEntity : null);
            worldIn.setBlockToAir(x, y, z);
         }
      }
   }

   @Override
   public boolean canDropFromExplosion(Explosion explosionIn) {
      return false;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
      this.field_150116_a = reg.registerIcon(this.getTextureName() + "_top");
      this.field_150115_b = reg.registerIcon(this.getTextureName() + "_bottom");
   }
}
