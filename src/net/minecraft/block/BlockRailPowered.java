package net.minecraft.block;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockRailPowered extends BlockRailBase {
   public IIcon field_150059_b;

   public BlockRailPowered() {
      super(true);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return (meta & 8) == 0 ? this.blockIcon : this.field_150059_b;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.field_150059_b = reg.registerIcon(this.getTextureName() + "_powered");
   }

   public boolean func_150058_a(World par1, int par2, int par3, int par4, int par5, boolean par6, int par7) {
      if (par7 >= 8) {
         return false;
      } else {
         int var8 = par5 & 7;
         boolean var9 = true;
         switch (var8) {
            case 0:
               if (par6) {
                  par4++;
               } else {
                  par4--;
               }
               break;
            case 1:
               if (par6) {
                  par2--;
               } else {
                  par2++;
               }
               break;
            case 2:
               if (par6) {
                  par2--;
               } else {
                  par2++;
                  par3++;
                  var9 = false;
               }

               var8 = 1;
               break;
            case 3:
               if (par6) {
                  par2--;
                  par3++;
                  var9 = false;
               } else {
                  par2++;
               }

               var8 = 1;
               break;
            case 4:
               if (par6) {
                  par4++;
               } else {
                  par4--;
                  par3++;
                  var9 = false;
               }

               var8 = 0;
               break;
            case 5:
               if (par6) {
                  par4++;
                  par3++;
                  var9 = false;
               } else {
                  par4--;
               }

               var8 = 0;
         }

         return this.func_150057_a(par1, par2, par3, par4, par6, par7, var8) ? true : var9 && this.func_150057_a(par1, par2, par3 - 1, par4, par6, par7, var8);
      }
   }

   public boolean func_150057_a(World par1, int par2, int par3, int par4, boolean par5, int par6, int par7) {
      Block var8 = par1.a_(par2, par3, par4);
      if (var8 == this) {
         int var9 = par1.getBlockMetadata(par2, par3, par4);
         int var10 = var9 & 7;
         if (par7 == 1 && (var10 == 0 || var10 == 4 || var10 == 5)) {
            return false;
         }

         if (par7 == 0 && (var10 == 1 || var10 == 2 || var10 == 3)) {
            return false;
         }

         if ((var9 & 8) != 0) {
            if (par1.isBlockIndirectlyGettingPowered(par2, par3, par4)) {
               return true;
            }

            return this.func_150058_a(par1, par2, par3, par4, var9, par5, par6 + 1);
         }
      }

      return false;
   }

   @Override
   public void onRedstoneSignal(World var1, int var2, int var3, int var4, int var5, int var6, Block var7) {
      boolean var8 = var1.isBlockIndirectlyGettingPowered(var2, var3, var4);
      var8 = var8 || this.func_150058_a(var1, var2, var3, var4, var5, true, 0) || this.func_150058_a(var1, var2, var3, var4, var5, false, 0);
      boolean var9 = false;
      if (var8 && (var5 & 8) == 0) {
         var1.setBlockMetadataWithNotify(var2, var3, var4, var6 | 8, 3);
         var9 = true;
      } else if (!var8 && (var5 & 8) != 0) {
         var1.setBlockMetadataWithNotify(var2, var3, var4, var6, 3);
         var9 = true;
      }

      if (var9) {
         var1.notifyBlocksOfNeighborChange(var2, var3 - 1, var4, this);
         if (var6 == 2 || var6 == 3 || var6 == 4 || var6 == 5) {
            var1.notifyBlocksOfNeighborChange(var2, var3 + 1, var4, this);
         }
      }
   }
}
