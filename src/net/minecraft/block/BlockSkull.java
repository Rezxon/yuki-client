package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSkull extends BlockContainer {
   public BlockSkull() {
      super(Material.circuits);
      this.setBlockBounds(1.5F * 0.16666667F, 0.0F, 0.4034091F * 0.6197183F, 0.9518072F * 0.7879747F, 0.35897437F * 1.3928571F, 1.2597402F * 0.5953608F);
   }

   @Override
   public int getRenderType() {
      return -1;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z) & 7;
      switch (var5) {
         case 1:
         default:
            this.setBlockBounds(0.34444442F * 0.7258065F, 0.0F, 0.4010417F * 0.6233766F, 9.6F * 0.078125F, 0.054347824F * 9.200001F, 1.0476191F * 0.71590906F);
            break;
         case 2:
            this.setBlockBounds(0.09117647F * 2.7419355F, 0.27419356F * 0.9117647F, 8.5F * 0.05882353F, 2.368421F * 0.31666666F, 1.44F * 0.5208333F, 1.0F);
            break;
         case 3:
            this.setBlockBounds(0.5F * 0.5F, 0.6455696F * 0.3872549F, 0.0F, 0.1734694F * 4.3235292F, 0.6818182F * 1.1F, 0.13414635F * 3.7272725F);
            break;
         case 4:
            this.setBlockBounds(2.5F * 0.2F, 0.09375F * 2.6666667F, 2.1612904F * 0.115671635F, 1.0F, 2.3636363F * 0.3173077F, 0.06849315F * 10.95F);
            break;
         case 5:
            this.setBlockBounds(0.0F, 1.1230769F * 0.22260274F, 0.92156863F * 0.2712766F, 1.36F * 0.36764705F, 1.5F * 0.5F, 0.9361702F * 0.8011364F);
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getCollisionBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 4.013158070991582 * 0.6229508F) & 3;
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntitySkull();
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.skull;
   }

   @Override
   public int getDamageValue(World worldIn, int x, int y, int z) {
      TileEntity var5 = worldIn.getTileEntity(x, y, z);
      return var5 != null && var5 instanceof TileEntitySkull ? ((TileEntitySkull)var5).getSkullType() : super.getDamageValue(worldIn, x, y, z);
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
   }

   @Override
   public void onBlockHarvested(World worldIn, int x, int y, int z, int meta, EntityPlayer player) {
      if (player.capabilities.isCreativeMode) {
         meta |= 8;
         worldIn.setBlockMetadataWithNotify(x, y, z, meta, 4);
      }

      super.onBlockHarvested(worldIn, x, y, z, meta, player);
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      if (!worldIn.isRemote) {
         if ((meta & 8) == 0) {
            ItemStack var7 = new ItemStack(Items.skull, 1, this.getDamageValue(worldIn, x, y, z));
            TileEntitySkull var8 = (TileEntitySkull)worldIn.getTileEntity(x, y, z);
            if (var8.getSkullType() == 3 && var8.func_152108_a() != null) {
               var7.setTagCompound(new NBTTagCompound());
               NBTTagCompound var9 = new NBTTagCompound();
               NBTUtil.writeGameProfileToNBT(var9, var8.func_152108_a());
               var7.getTagCompound().setTag("SkullOwner", var9);
            }

            this.dropBlockAsItem(worldIn, x, y, z, var7);
         }

         super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.skull;
   }

   public void makeWither(World var1, int var2, int var3, int var4, TileEntitySkull var5) {
      if (var5.getSkullType() == 1 && var3 >= 2 && var1.difficultySetting != EnumDifficulty.PEACEFUL && !var1.isRemote) {
         for (int var6 = -2; var6 <= 0; var6++) {
            if (var1.a_(var2, var3 - 1, var4 + var6) == Blocks.soul_sand
               && var1.a_(var2, var3 - 1, var4 + var6 + 1) == Blocks.soul_sand
               && var1.a_(var2, var3 - 2, var4 + var6 + 1) == Blocks.soul_sand
               && var1.a_(var2, var3 - 1, var4 + var6 + 2) == Blocks.soul_sand
               && this.func_149966_a(var1, var2, var3, var4 + var6, 1)
               && this.func_149966_a(var1, var2, var3, var4 + var6 + 1, 1)
               && this.func_149966_a(var1, var2, var3, var4 + var6 + 2, 1)) {
               var1.setBlockMetadataWithNotify(var2, var3, var4 + var6, 8, 2);
               var1.setBlockMetadataWithNotify(var2, var3, var4 + var6 + 1, 8, 2);
               var1.setBlockMetadataWithNotify(var2, var3, var4 + var6 + 2, 8, 2);
               var1.setBlock(var2, var3, var4 + var6, getBlockById(0), 0, 2);
               var1.setBlock(var2, var3, var4 + var6 + 1, getBlockById(0), 0, 2);
               var1.setBlock(var2, var3, var4 + var6 + 2, getBlockById(0), 0, 2);
               var1.setBlock(var2, var3 - 1, var4 + var6, getBlockById(0), 0, 2);
               var1.setBlock(var2, var3 - 1, var4 + var6 + 1, getBlockById(0), 0, 2);
               var1.setBlock(var2, var3 - 1, var4 + var6 + 2, getBlockById(0), 0, 2);
               var1.setBlock(var2, var3 - 2, var4 + var6 + 1, getBlockById(0), 0, 2);
               if (!var1.isRemote) {
                  EntityWither var7 = new EntityWither(var1);
                  var7.setLocationAndAngles(
                     (double)var2 + 0.5074627F * 0.9852941297381396,
                     (double)var3 - 0.3020833213296206 * 4.8F,
                     (double)(var4 + var6) + 2.199999982515971 * 0.6818182F,
                     (float)90,
                     0.0F
                  );
                  var7.renderYawOffset = (float)90;
                  var7.func_82206_m();
                  if (!var1.isRemote) {
                     for (EntityPlayer var9 : (Iterable<EntityPlayer>)(Iterable)var1.getEntitiesWithinAABB(EntityPlayer.class, var7.boundingBox.expand((double)50, (double)50, (double)50))) {
                        var9.triggerAchievement(AchievementList.spawnWither);
                     }
                  }

                  var1.spawnEntityInWorld(var7);
               }

               for (int var10 = 0; var10 < 120; var10++) {
                  var1.spawnParticle(
                     "snowballpoof",
                     (double)var2 + var1.rand.nextDouble(),
                     (double)(var3 - 2) + var1.rand.nextDouble() * 1.1237288226412823 * 3.4705882F,
                     (double)(var4 + var6 + 1) + var1.rand.nextDouble(),
                     0.0,
                     0.0,
                     0.0
                  );
               }

               var1.notifyBlockChange(var2, var3, var4 + var6, getBlockById(0));
               var1.notifyBlockChange(var2, var3, var4 + var6 + 1, getBlockById(0));
               var1.notifyBlockChange(var2, var3, var4 + var6 + 2, getBlockById(0));
               var1.notifyBlockChange(var2, var3 - 1, var4 + var6, getBlockById(0));
               var1.notifyBlockChange(var2, var3 - 1, var4 + var6 + 1, getBlockById(0));
               var1.notifyBlockChange(var2, var3 - 1, var4 + var6 + 2, getBlockById(0));
               var1.notifyBlockChange(var2, var3 - 2, var4 + var6 + 1, getBlockById(0));
               return;
            }
         }

         for (int var11 = -2; var11 <= 0; var11++) {
            if (var1.a_(var2 + var11, var3 - 1, var4) == Blocks.soul_sand
               && var1.a_(var2 + var11 + 1, var3 - 1, var4) == Blocks.soul_sand
               && var1.a_(var2 + var11 + 1, var3 - 2, var4) == Blocks.soul_sand
               && var1.a_(var2 + var11 + 2, var3 - 1, var4) == Blocks.soul_sand
               && this.func_149966_a(var1, var2 + var11, var3, var4, 1)
               && this.func_149966_a(var1, var2 + var11 + 1, var3, var4, 1)
               && this.func_149966_a(var1, var2 + var11 + 2, var3, var4, 1)) {
               var1.setBlockMetadataWithNotify(var2 + var11, var3, var4, 8, 2);
               var1.setBlockMetadataWithNotify(var2 + var11 + 1, var3, var4, 8, 2);
               var1.setBlockMetadataWithNotify(var2 + var11 + 2, var3, var4, 8, 2);
               var1.setBlock(var2 + var11, var3, var4, getBlockById(0), 0, 2);
               var1.setBlock(var2 + var11 + 1, var3, var4, getBlockById(0), 0, 2);
               var1.setBlock(var2 + var11 + 2, var3, var4, getBlockById(0), 0, 2);
               var1.setBlock(var2 + var11, var3 - 1, var4, getBlockById(0), 0, 2);
               var1.setBlock(var2 + var11 + 1, var3 - 1, var4, getBlockById(0), 0, 2);
               var1.setBlock(var2 + var11 + 2, var3 - 1, var4, getBlockById(0), 0, 2);
               var1.setBlock(var2 + var11 + 1, var3 - 2, var4, getBlockById(0), 0, 2);
               if (!var1.isRemote) {
                  EntityWither var12 = new EntityWither(var1);
                  var12.setLocationAndAngles(
                     (double)(var2 + var11) + 0.2696629213483146 * 5.5625,
                     (double)var3 - 0.11666666410891952 * 12.428572F,
                     (double)var4 + 0.09433961924644257 * 5.3F,
                     0.0F,
                     0.0F
                  );
                  var12.func_82206_m();
                  if (!var1.isRemote) {
                     for (EntityPlayer var14 : (Iterable<EntityPlayer>)(Iterable)var1.getEntitiesWithinAABB(EntityPlayer.class, var12.boundingBox.expand((double)50, (double)50, (double)50))) {
                        var14.triggerAchievement(AchievementList.spawnWither);
                     }
                  }

                  var1.spawnEntityInWorld(var12);
               }

               for (int var15 = 0; var15 < 120; var15++) {
                  var1.spawnParticle(
                     "snowballpoof",
                     (double)(var2 + var11 + 1) + var1.rand.nextDouble(),
                     (double)(var3 - 2) + var1.rand.nextDouble() * 2.9391303129142132 * 1.3269231F,
                     (double)var4 + var1.rand.nextDouble(),
                     0.0,
                     0.0,
                     0.0
                  );
               }

               var1.notifyBlockChange(var2 + var11, var3, var4, getBlockById(0));
               var1.notifyBlockChange(var2 + var11 + 1, var3, var4, getBlockById(0));
               var1.notifyBlockChange(var2 + var11 + 2, var3, var4, getBlockById(0));
               var1.notifyBlockChange(var2 + var11, var3 - 1, var4, getBlockById(0));
               var1.notifyBlockChange(var2 + var11 + 1, var3 - 1, var4, getBlockById(0));
               var1.notifyBlockChange(var2 + var11 + 2, var3 - 1, var4, getBlockById(0));
               var1.notifyBlockChange(var2 + var11 + 1, var3 - 2, var4, getBlockById(0));
               return;
            }
         }
      }
   }

   private boolean func_149966_a(World par1, int par2, int par3, int par4, int par5) {
      if (par1.a_(par2, par3, par4) != this) {
         return false;
      } else {
         TileEntity var6 = par1.getTileEntity(par2, par3, par4);
         return var6 != null && var6 instanceof TileEntitySkull ? ((TileEntitySkull)var6).getSkullType() == par5 : false;
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return Blocks.soul_sand.getBlockTextureFromSide(side);
   }

   @Override
   public String getItemIconName() {
      return this.getTextureName() + "_" + "";
   }
}
