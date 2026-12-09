package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonBase extends Block {
   private final boolean isSticky;
   private IIcon innerTopIcon;
   private IIcon bottomIcon;
   private IIcon topIcon;

   public BlockPistonBase(boolean par1) {
      super(Material.piston);
      this.isSticky = par1;
      this.setStepSound(soundTypePiston);
      this.setHardness(0.21052632F * 2.375F);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   public IIcon getPistonExtensionTexture() {
      return this.topIcon;
   }

   public void func_150070_b(float par1, float par2, float par3, float par4, float par5, float par6) {
      this.setBlockBounds(par1, par2, par3, par4, par5, par6);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      int var3 = getPistonOrientation(meta);
      return var3 > 5
         ? this.topIcon
         : (
            side == var3
               ? (
                  !isExtended(meta) && this.minX <= 0.0 && this.maxZ <= 0.0 && this.minY <= 0.0 && this.minZ >= 1.0 && this.maxX >= 1.0 && this.maxY >= 1.0
                     ? this.topIcon
                     : this.innerTopIcon
               )
               : (side == Facing.oppositeSide[var3] ? this.bottomIcon : this.blockIcon)
         );
   }

   public static IIcon getPistonBaseIcon(String var0) {
      return var0 == "piston_side"
         ? Blocks.piston.blockIcon
         : (
            var0 == "piston_top_normal"
               ? Blocks.piston.topIcon
               : (var0 == "piston_top_sticky" ? Blocks.sticky_piston.topIcon : (var0 == "piston_inner" ? Blocks.piston.innerTopIcon : null))
         );
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("piston_side");
      this.topIcon = reg.registerIcon(this.isSticky ? "piston_top_sticky" : "piston_top_normal");
      this.innerTopIcon = reg.registerIcon("piston_inner");
      this.bottomIcon = reg.registerIcon("piston_bottom");
   }

   @Override
   public int getRenderType() {
      return 16;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      return false;
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = determineOrientation(worldIn, x, y, z, placer);
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
      if (!worldIn.isRemote) {
         this.updatePistonState(worldIn, x, y, z);
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote) {
         this.updatePistonState(worldIn, x, y, z);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      if (!worldIn.isRemote && worldIn.getTileEntity(x, y, z) == null) {
         this.updatePistonState(worldIn, x, y, z);
      }
   }

   private void updatePistonState(World var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4);
      int var6 = getPistonOrientation(var5);
      if (var6 != 7) {
         boolean var7 = this.isIndirectlyPowered(var1, var2, var3, var4, var6);
         if (var7 && !isExtended(var5)) {
            if (canExtend(var1, var2, var3, var4, var6)) {
               var1.addBlockEvent(var2, var3, var4, this, 0, var6);
            }
         } else if (!var7 && isExtended(var5)) {
            var1.setBlockMetadataWithNotify(var2, var3, var4, var6, 2);
            var1.addBlockEvent(var2, var3, var4, this, 1, var6);
         }
      }
   }

   private boolean isIndirectlyPowered(World var1, int var2, int var3, int var4, int var5) {
      return var5 != 0 && var1.getIndirectPowerOutput(var2, var3 - 1, var4, 0)
         ? true
         : (
            var5 != 1 && var1.getIndirectPowerOutput(var2, var3 + 1, var4, 1)
               ? true
               : (
                  var5 != 2 && var1.getIndirectPowerOutput(var2, var3, var4 - 1, 2)
                     ? true
                     : (
                        var5 != 3 && var1.getIndirectPowerOutput(var2, var3, var4 + 1, 3)
                           ? true
                           : (
                              var5 != 5 && var1.getIndirectPowerOutput(var2 + 1, var3, var4, 5)
                                 ? true
                                 : (
                                    var5 != 4 && var1.getIndirectPowerOutput(var2 - 1, var3, var4, 4)
                                       ? true
                                       : (
                                          var1.getIndirectPowerOutput(var2, var3, var4, 0)
                                             ? true
                                             : (
                                                var1.getIndirectPowerOutput(var2, var3 + 2, var4, 1)
                                                   ? true
                                                   : (
                                                      var1.getIndirectPowerOutput(var2, var3 + 1, var4 - 1, 2)
                                                         ? true
                                                         : (
                                                            var1.getIndirectPowerOutput(var2, var3 + 1, var4 + 1, 3)
                                                               ? true
                                                               : (
                                                                  var1.getIndirectPowerOutput(var2 - 1, var3 + 1, var4, 4)
                                                                     ? true
                                                                     : var1.getIndirectPowerOutput(var2 + 1, var3 + 1, var4, 5)
                                                               )
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   @Override
   public boolean onBlockEventReceived(World worldIn, int x, int y, int z, int eventId, int eventData) {
      if (!worldIn.isRemote) {
         boolean var7 = this.isIndirectlyPowered(worldIn, x, y, z, eventData);
         if (var7 && eventId == 1) {
            worldIn.setBlockMetadataWithNotify(x, y, z, eventData | 8, 2);
            return false;
         }

         if (!var7 && eventId == 0) {
            return false;
         }
      }

      if (eventId == 0) {
         if (!this.tryExtend(worldIn, x, y, z, eventData)) {
            return false;
         }

         worldIn.setBlockMetadataWithNotify(x, y, z, eventData | 8, 2);
         worldIn.playSoundEffect(
            (double)x + 0.5978261032238579 * 0.8363636F,
            (double)y + 0.12962962734028805 * 3.857143F,
            (double)z + 0.25 * 2.0,
            "tile.piston.out",
            0.31666666F * 1.5789474F,
            worldIn.rand.nextFloat() * 0.23507462F * 1.0634921F + 1.1216216F * 0.53493977F
         );
      } else if (eventId == 1) {
         TileEntity var16 = worldIn.getTileEntity(
            x + Facing.offsetsXForSide[eventData], y + Facing.offsetsYForSide[eventData], z + Facing.offsetsZForSide[eventData]
         );
         if (var16 instanceof TileEntityPiston) {
            ((TileEntityPiston)var16).clearPistonTileEntity();
         }

         worldIn.setBlock(x, y, z, Blocks.piston_extension, eventData, 3);
         worldIn.setTileEntity(x, y, z, BlockPistonMoving.getTileEntity(this, eventData, eventData, false, true));
         if (this.isSticky) {
            int var8 = x + Facing.offsetsXForSide[eventData] * 2;
            int var9 = y + Facing.offsetsYForSide[eventData] * 2;
            int var10 = z + Facing.offsetsZForSide[eventData] * 2;
            Block var11 = worldIn.a_(var8, var9, var10);
            int var12 = worldIn.getBlockMetadata(var8, var9, var10);
            boolean var13 = false;
            if (var11 == Blocks.piston_extension) {
               TileEntity var14 = worldIn.getTileEntity(var8, var9, var10);
               if (var14 instanceof TileEntityPiston) {
                  TileEntityPiston var15 = (TileEntityPiston)var14;
                  if (var15.getPistonOrientation() == eventData && var15.isExtending()) {
                     var15.clearPistonTileEntity();
                     var11 = var15.getStoredBlockID();
                     var12 = var15.getBlockMetadata();
                     var13 = true;
                  }
               }
            }

            if (var13
               || var11.getMaterial() == Material.air
               || !canPushBlock(var11, worldIn, var8, var9, var10, false)
               || var11.getMobilityFlag() != 0 && var11 != Blocks.piston && var11 != Blocks.sticky_piston) {
               if (!var13) {
                  worldIn.setBlockToAir(x + Facing.offsetsXForSide[eventData], y + Facing.offsetsYForSide[eventData], z + Facing.offsetsZForSide[eventData]);
               }
            } else {
               x += Facing.offsetsXForSide[eventData];
               y += Facing.offsetsYForSide[eventData];
               z += Facing.offsetsZForSide[eventData];
               worldIn.setBlock(x, y, z, Blocks.piston_extension, var12, 3);
               worldIn.setTileEntity(x, y, z, BlockPistonMoving.getTileEntity(var11, var12, eventData, false, false));
               worldIn.setBlockToAir(var8, var9, var10);
            }
         } else {
            worldIn.setBlockToAir(x + Facing.offsetsXForSide[eventData], y + Facing.offsetsYForSide[eventData], z + Facing.offsetsZForSide[eventData]);
         }

         worldIn.playSoundEffect(
            (double)x + 0.3124999953433872 * 1.6F,
            (double)y + 2.9687498728162662 * 0.16842106F,
            (double)z + 0.7727272476046547 * 0.64705884F,
            "tile.piston.in",
            2.4750001F * 0.2020202F,
            worldIn.rand.nextFloat() * 7.4545455F * 0.020121953F + 0.525F * 1.1428572F
         );
      }

      return true;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      if (isExtended(var5)) {
         float var6 = 8.090909F * 0.030898876F;
         switch (getPistonOrientation(var5)) {
            case 0:
               this.setBlockBounds(0.0F, 0.051282052F * 4.875F, 0.0F, 1.0F, 1.0F, 1.0F);
               break;
            case 1:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.11320755F * 6.625F, 1.0F);
               break;
            case 2:
               this.setBlockBounds(0.0F, 0.0F, 20.666666F * 0.012096775F, 1.0F, 1.0F, 1.0F);
               break;
            case 3:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 3.2F * 0.234375F);
               break;
            case 4:
               this.setBlockBounds(0.0664557F * 3.7619047F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
               break;
            case 5:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.34308508F * 2.1860466F, 1.0F, 1.0F);
         }
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getCollisionBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   public static int getPistonOrientation(int var0) {
      return var0 & 7;
   }

   public static boolean isExtended(int var0) {
      return (var0 & 8) != 0;
   }

   public static int determineOrientation(World var0, int var1, int var2, int var3, EntityLivingBase var4) {
      if (MathHelper.abs((float)var4.posX - (float)var1) < 2.0F && MathHelper.abs((float)var4.posZ - (float)var3) < 2.0F) {
         double var5 = var4.posY + 7.114545377443646 * 0.25581396F - (double)var4.yOffset;
         if (var5 - (double)var2 > (double)2) {
            return 1;
         }

         if ((double)var2 - var5 > 0.0) {
            return 0;
         }
      }

      int var7 = MathHelper.floor_double((double)(var4.rotationYaw * (float)4 / (float)360) + 0.41791045965822304 * 1.1964285F) & 3;
      return var7 == 0 ? 2 : (var7 == 1 ? 5 : (var7 == 2 ? 3 : (var7 == 3 ? 4 : 0)));
   }

   private static boolean canPushBlock(Block var0, World var1, int var2, int var3, int var4, boolean var5) {
      if (var0 == Blocks.obsidian) {
         return false;
      } else {
         if (var0 != Blocks.piston && var0 != Blocks.sticky_piston) {
            if (var0.getBlockHardness(var1, var2, var3, var4) == (float)-1) {
               return false;
            }

            if (var0.getMobilityFlag() == 2) {
               return false;
            }

            if (var0.getMobilityFlag() == 1) {
               if (!var5) {
                  return false;
               }

               return true;
            }
         } else if (isExtended(var1.getBlockMetadata(var2, var3, var4))) {
            return false;
         }

         return !(var0 instanceof ITileEntityProvider);
      }
   }

   private static boolean canExtend(World var0, int var1, int var2, int var3, int var4) {
      int var5 = var1 + Facing.offsetsXForSide[var4];
      int var6 = var2 + Facing.offsetsYForSide[var4];
      int var7 = var3 + Facing.offsetsZForSide[var4];

      for (int var8 = 0; var8 < 13; var8++) {
         if (var6 <= 0 || var6 >= 255) {
            return false;
         }

         Block var9 = var0.a_(var5, var6, var7);
         if (var9.getMaterial() != Material.air) {
            if (!canPushBlock(var9, var0, var5, var6, var7, true)) {
               return false;
            }

            if (var9.getMobilityFlag() != 1) {
               if (var8 == 12) {
                  return false;
               }

               var5 += Facing.offsetsXForSide[var4];
               var6 += Facing.offsetsYForSide[var4];
               var7 += Facing.offsetsZForSide[var4];
               continue;
            }
         }
         break;
      }

      return true;
   }

   private boolean tryExtend(World var1, int var2, int var3, int var4, int var5) {
      int var6 = var2 + Facing.offsetsXForSide[var5];
      int var7 = var3 + Facing.offsetsYForSide[var5];
      int var8 = var4 + Facing.offsetsZForSide[var5];
      int var9 = 0;

      while (var9 < 13) {
         if (var7 <= 0 || var7 >= 255) {
            return false;
         }

         Block var10 = var1.a_(var6, var7, var8);
         if (var10.getMaterial() == Material.air) {
            break;
         }

         if (!canPushBlock(var10, var1, var6, var7, var8, true)) {
            return false;
         }

         if (var10.getMobilityFlag() != 1) {
            if (var9 == 12) {
               return false;
            }

            var6 += Facing.offsetsXForSide[var5];
            var7 += Facing.offsetsYForSide[var5];
            var8 += Facing.offsetsZForSide[var5];
            var9++;
         } else {
            var10.dropBlockAsItem(var1, var6, var7, var8, var1.getBlockMetadata(var6, var7, var8), 0);
            var1.setBlockToAir(var6, var7, var8);
            break;
         }
      }

      var9 = var6;
      int var23 = var7;
      int var11 = var8;
      int var12 = 0;
      Block[] var13 = new Block[13];

      while (var6 != var2 || var7 != var3 || var8 != var4) {
         int var14 = var6 - Facing.offsetsXForSide[var5];
         int var15 = var7 - Facing.offsetsYForSide[var5];
         int var16 = var8 - Facing.offsetsZForSide[var5];
         Block var17 = var1.a_(var14, var15, var16);
         int var18 = var1.getBlockMetadata(var14, var15, var16);
         if (var17 == this && var14 == var2 && var15 == var3 && var16 == var4) {
            var1.setBlock(var6, var7, var8, Blocks.piston_extension, var5 | (this.isSticky ? 8 : 0), 4);
            var1.setTileEntity(var6, var7, var8, BlockPistonMoving.getTileEntity(Blocks.piston_head, var5 | (this.isSticky ? 8 : 0), var5, true, false));
         } else {
            var1.setBlock(var6, var7, var8, Blocks.piston_extension, var18, 4);
            var1.setTileEntity(var6, var7, var8, BlockPistonMoving.getTileEntity(var17, var18, var5, true, false));
         }

         var13[var12++] = var17;
         var6 = var14;
         var7 = var15;
         var8 = var16;
      }

      var6 = var9;
      var7 = var23;
      var8 = var11;
      var12 = 0;

      while (var6 != var2 || var7 != var3 || var8 != var4) {
         int var25 = var6 - Facing.offsetsXForSide[var5];
         int var26 = var7 - Facing.offsetsYForSide[var5];
         int var27 = var8 - Facing.offsetsZForSide[var5];
         var1.notifyBlocksOfNeighborChange(var25, var26, var27, var13[var12++]);
         var6 = var25;
         var7 = var26;
         var8 = var27;
      }

      return true;
   }
}
