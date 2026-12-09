package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class ItemLead extends Item {
   public ItemLead() {
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      Block var11 = par3.a_(par4, par5, par6);
      if (var11.getRenderType() == 11) {
         if (par3.isRemote) {
            return true;
         } else {
            func_150909_a(par2, par3, par4, par5, par6);
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean func_150909_a(EntityPlayer par1, World par2, int par3, int par4, int par5) {
      EntityLeashKnot var5 = EntityLeashKnot.getKnotForBlock(par2, par3, par4, par5);
      boolean var6 = false;
      double var7 = (double)7;
      List var9 = par2.getEntitiesWithinAABB(
         EntityLiving.class,
         AxisAlignedBB.getBoundingBox(
            (double)par3 - var7, (double)par4 - var7, (double)par5 - var7, (double)par3 + var7, (double)par4 + var7, (double)par5 + var7
         )
      );
      if (var9 != null) {
         for (EntityLiving var11 : (Iterable<EntityLiving>)(Iterable)var9) {
            if (var11.getLeashed() && var11.getLeashedToEntity() == par1) {
               if (var5 == null) {
                  var5 = EntityLeashKnot.func_110129_a(par2, par3, par4, par5);
               }

               var11.setLeashedToEntity(var5, true);
               var6 = true;
            }
         }
      }

      return var6;
   }
}
