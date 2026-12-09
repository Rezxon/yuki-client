package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public class ItemEnderEye extends Item {
   public ItemEnderEye() {
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      Block var11 = par3.a_(par4, par5, par6);
      int var12 = par3.getBlockMetadata(par4, par5, par6);
      if (!par2.canPlayerEdit(par4, par5, par6, par7, par1) || var11 != Blocks.end_portal_frame || BlockEndPortalFrame.isEnderEyeInserted(var12)) {
         return false;
      } else if (par3.isRemote) {
         return true;
      } else {
         par3.setBlockMetadataWithNotify(par4, par5, par6, var12 + 4, 2);
         par3.updateNeighborsAboutBlockChange(par4, par5, par6, Blocks.end_portal_frame);
         par1.stackSize--;

         for (int var13 = 0; var13 < 16; var13++) {
            double var14 = (double)((float)par4 + ((float)5 + itemRand.nextFloat() * (float)6) / (float)16);
            double var16 = (double)((float)par5 + 7.0F * 0.116071425F);
            double var18 = (double)((float)par6 + ((float)5 + itemRand.nextFloat() * (float)6) / (float)16);
            double var20 = 0.0;
            double var22 = 0.0;
            double var24 = 0.0;
            par3.spawnParticle("smoke", var14, var16, var18, var20, var22, var24);
         }

         int var26 = var12 & 3;
         int var27 = 0;
         int var15 = 0;
         boolean var28 = false;
         boolean var17 = true;
         int var29 = Direction.enderEyeMetaToDirection[var26];

         for (int var19 = -2; var19 <= 2; var19++) {
            int var21 = par4 + Direction.offsetX[var29] * var19;
            int var33 = par6 + Direction.offsetZ[var29] * var19;
            if (par3.a_(var21, par5, var33) == Blocks.end_portal_frame) {
               if (!BlockEndPortalFrame.isEnderEyeInserted(par3.getBlockMetadata(var21, par5, var33))) {
                  var17 = false;
                  break;
               }

               var15 = var19;
               if (!var28) {
                  var27 = var19;
                  var28 = true;
               }
            }
         }

         if (var17 && var15 == var27 + 2) {
            for (int var30 = var27; var30 <= var15; var30++) {
               int var40 = par4 + Direction.offsetX[var29] * var30;
               int var34 = par6 + Direction.offsetZ[var29] * var30;
               var40 += Direction.offsetX[var26] * 4;
               var34 += Direction.offsetZ[var26] * 4;
               if (par3.a_(var40, par5, var34) != Blocks.end_portal_frame || !BlockEndPortalFrame.isEnderEyeInserted(par3.getBlockMetadata(var40, par5, var34))
                  )
                {
                  var17 = false;
                  break;
               }
            }

            for (int var31 = var27 - 1; var31 <= var15 + 1; var31 += 4) {
               for (int var42 = 1; var42 <= 3; var42++) {
                  int var36 = par4 + Direction.offsetX[var29] * var31;
                  int var44 = par6 + Direction.offsetZ[var29] * var31;
                  var36 += Direction.offsetX[var26] * var42;
                  var44 += Direction.offsetZ[var26] * var42;
                  if (par3.a_(var36, par5, var44) != Blocks.end_portal_frame
                     || !BlockEndPortalFrame.isEnderEyeInserted(par3.getBlockMetadata(var36, par5, var44))) {
                     var17 = false;
                     break;
                  }
               }
            }

            if (var17) {
               for (int var32 = var27; var32 <= var15; var32++) {
                  for (int var43 = 1; var43 <= 3; var43++) {
                     int var38 = par4 + Direction.offsetX[var29] * var32;
                     int var46 = par6 + Direction.offsetZ[var29] * var32;
                     var38 += Direction.offsetX[var26] * var43;
                     var46 += Direction.offsetZ[var26] * var43;
                     par3.setBlock(var38, par5, var46, Blocks.end_portal, 0, 2);
                  }
               }
            }
         }

         return true;
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      MovingObjectPosition var4 = this.getMovingObjectPositionFromPlayer(worldIn, player, false);
      if (var4 != null
         && var4.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
         && worldIn.a_(var4.blockX, var4.blockY, var4.blockZ) == Blocks.end_portal_frame) {
         return itemStackIn;
      } else {
         if (!worldIn.isRemote) {
            ChunkPosition var5 = worldIn.findClosestStructure("Stronghold", (int)player.posX, (int)player.posY, (int)player.posZ);
            if (var5 != null) {
               EntityEnderEye var6 = new EntityEnderEye(worldIn, player.posX, player.posY + 2.75 * 0.5890909090909091 - (double)player.yOffset, player.posZ);
               var6.moveTowards((double)var5.chunkPosX, var5.chunkPosY, (double)var5.chunkPosZ);
               worldIn.spawnEntityInWorld(var6);
               worldIn.playSoundAtEntity(
                  player, "random.bow", 0.7F * 0.71428573F, 0.4F * 1.0F / (itemRand.nextFloat() * 0.38F * 1.0526316F + 1.4339622F * 0.55789477F)
               );
               worldIn.playAuxSFXAtEntity((EntityPlayer)null, 1002, (int)player.posX, (int)player.posY, (int)player.posZ, 0);
               if (!player.capabilities.isCreativeMode) {
                  itemStackIn.stackSize--;
               }
            }
         }

         return itemStackIn;
      }
   }
}
