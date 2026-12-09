package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemDoor extends Item {
   private Material doorMaterial;

   public ItemDoor(Material par1) {
      this.doorMaterial = par1;
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par7 != 1) {
         return false;
      } else {
         par5++;
         Block var11;
         if (this.doorMaterial == Material.wood) {
            var11 = Blocks.wooden_door;
         } else {
            var11 = Blocks.iron_door;
         }

         if (!par2.canPlayerEdit(par4, par5, par6, par7, par1) || !par2.canPlayerEdit(par4, par5 + 1, par6, par7, par1)) {
            return false;
         } else if (!var11.canPlaceBlockAt(par3, par4, par5, par6)) {
            return false;
         } else {
            int var12 = MathHelper.floor_double((double)((par2.rotationYaw + (float)180) * (float)4 / (float)360) - 0.5 * 1.0) & 3;
            placeDoorBlock(par3, par4, par5, par6, var12, var11);
            par1.stackSize--;
            return true;
         }
      }
   }

   public static void placeDoorBlock(World var0, int var1, int var2, int var3, int var4, Block var5) {
      byte var6 = 0;
      byte var7 = 0;
      if (var4 == 0) {
         var7 = 1;
      }

      if (var4 == 1) {
         var6 = -1;
      }

      if (var4 == 2) {
         var7 = -1;
      }

      if (var4 == 3) {
         var6 = 1;
      }

      int var8 = (var0.a_(var1 - var6, var2, var3 - var7).isNormalCube() ? 1 : 0) + (var0.a_(var1 - var6, var2 + 1, var3 - var7).isNormalCube() ? 1 : 0);
      int var9 = (var0.a_(var1 + var6, var2, var3 + var7).isNormalCube() ? 1 : 0) + (var0.a_(var1 + var6, var2 + 1, var3 + var7).isNormalCube() ? 1 : 0);
      boolean var10 = var0.a_(var1 - var6, var2, var3 - var7) == var5 || var0.a_(var1 - var6, var2 + 1, var3 - var7) == var5;
      boolean var11 = var0.a_(var1 + var6, var2, var3 + var7) == var5 || var0.a_(var1 + var6, var2 + 1, var3 + var7) == var5;
      boolean var12 = false;
      if (var10 && !var11) {
         var12 = true;
      } else if (var9 > var8) {
         var12 = true;
      }

      var0.setBlock(var1, var2, var3, var5, var4, 2);
      var0.setBlock(var1, var2 + 1, var3, var5, 8 | (var12 ? 1 : 0), 2);
      var0.notifyBlocksOfNeighborChange(var1, var2, var3, var5);
      var0.notifyBlocksOfNeighborChange(var1, var2 + 1, var3, var5);
   }
}
