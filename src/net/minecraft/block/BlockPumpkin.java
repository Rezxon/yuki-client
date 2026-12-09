package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockPumpkin extends BlockDirectional {
   private boolean field_149985_a;
   private IIcon field_149984_b;
   private IIcon field_149986_M;

   public BlockPumpkin(boolean par1) {
      super(Material.gourd);
      this.setTickRandomly(true);
      this.field_149985_a = par1;
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 1
         ? this.field_149984_b
         : (
            side == 0
               ? this.field_149984_b
               : (
                  meta == 2 && side == 2
                     ? this.field_149986_M
                     : (
                        meta == 3 && side == 5
                           ? this.field_149986_M
                           : (meta == 0 && side == 3 ? this.field_149986_M : (meta == 1 && side == 4 ? this.field_149986_M : this.blockIcon))
                     )
               )
         );
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      if (worldIn.a_(x, y - 1, z) == Blocks.snow && worldIn.a_(x, y - 2, z) == Blocks.snow) {
         if (!worldIn.isRemote) {
            worldIn.setBlock(x, y, z, getBlockById(0), 0, 2);
            worldIn.setBlock(x, y - 1, z, getBlockById(0), 0, 2);
            worldIn.setBlock(x, y - 2, z, getBlockById(0), 0, 2);
            EntitySnowman var9 = new EntitySnowman(worldIn);
            var9.setLocationAndAngles(
               (double)x + 0.41111112F * 1.2162162005422412, (double)y - 0.406249983857076 * 4.8F, (double)z + 0.26315789803903855 * 1.9F, 0.0F, 0.0F
            );
            worldIn.spawnEntityInWorld(var9);
            worldIn.notifyBlockChange(x, y, z, getBlockById(0));
            worldIn.notifyBlockChange(x, y - 1, z, getBlockById(0));
            worldIn.notifyBlockChange(x, y - 2, z, getBlockById(0));
         }

         for (int var10 = 0; var10 < 120; var10++) {
            worldIn.spawnParticle(
               "snowshovel",
               (double)x + worldIn.rand.nextDouble(),
               (double)(y - 2) + worldIn.rand.nextDouble() * 1.4482758F * 1.7261905447831256,
               (double)z + worldIn.rand.nextDouble(),
               0.0,
               0.0,
               0.0
            );
         }
      } else if (worldIn.a_(x, y - 1, z) == Blocks.iron_block && worldIn.a_(x, y - 2, z) == Blocks.iron_block) {
         boolean var5 = worldIn.a_(x - 1, y - 1, z) == Blocks.iron_block && worldIn.a_(x + 1, y - 1, z) == Blocks.iron_block;
         boolean var6 = worldIn.a_(x, y - 1, z - 1) == Blocks.iron_block && worldIn.a_(x, y - 1, z + 1) == Blocks.iron_block;
         if (var5 || var6) {
            worldIn.setBlock(x, y, z, getBlockById(0), 0, 2);
            worldIn.setBlock(x, y - 1, z, getBlockById(0), 0, 2);
            worldIn.setBlock(x, y - 2, z, getBlockById(0), 0, 2);
            if (var5) {
               worldIn.setBlock(x - 1, y - 1, z, getBlockById(0), 0, 2);
               worldIn.setBlock(x + 1, y - 1, z, getBlockById(0), 0, 2);
            } else {
               worldIn.setBlock(x, y - 1, z - 1, getBlockById(0), 0, 2);
               worldIn.setBlock(x, y - 1, z + 1, getBlockById(0), 0, 2);
            }

            EntityIronGolem var7 = new EntityIronGolem(worldIn);
            var7.setPlayerCreated(true);
            var7.setLocationAndAngles(
               (double)x + 1.0357143F * 0.48275862862749147, (double)y - 2.0 * 0.975, (double)z + 0.4236111026947147 * 1.1803279F, 0.0F, 0.0F
            );
            worldIn.spawnEntityInWorld(var7);

            for (int var8 = 0; var8 < 120; var8++) {
               worldIn.spawnParticle(
                  "snowballpoof",
                  (double)x + worldIn.rand.nextDouble(),
                  (double)(y - 2) + worldIn.rand.nextDouble() * 0.7826087F * 4.983333382838302,
                  (double)z + worldIn.rand.nextDouble(),
                  0.0,
                  0.0,
                  0.0
               );
            }

            worldIn.notifyBlockChange(x, y, z, getBlockById(0));
            worldIn.notifyBlockChange(x, y - 1, z, getBlockById(0));
            worldIn.notifyBlockChange(x, y - 2, z, getBlockById(0));
            if (var5) {
               worldIn.notifyBlockChange(x - 1, y - 1, z, getBlockById(0));
               worldIn.notifyBlockChange(x + 1, y - 1, z, getBlockById(0));
            } else {
               worldIn.notifyBlockChange(x, y - 1, z - 1, getBlockById(0));
               worldIn.notifyBlockChange(x, y - 1, z + 1, getBlockById(0));
            }
         }
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return worldIn.a_(x, y, z).blockMaterial.isReplaceable() && World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z);
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 2.012987000521208 * 1.2419355F) & 3;
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149986_M = reg.registerIcon(this.getTextureName() + "_face_" + (this.field_149985_a ? "on" : "off"));
      this.field_149984_b = reg.registerIcon(this.getTextureName() + "_top");
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
   }
}
