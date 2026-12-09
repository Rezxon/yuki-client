package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

public class ItemHangingEntity extends Item {
   private final Class hangingEntityClass;

   public ItemHangingEntity(Class par1) {
      this.hangingEntityClass = par1;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par7 == 0) {
         return false;
      } else if (par7 == 1) {
         return false;
      } else {
         int var11 = Direction.facingToDirection[par7];
         EntityHanging var12 = this.createHangingEntity(par3, par4, par5, par6, var11);
         if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
            return false;
         } else {
            if (var12 != null && var12.onValidSurface()) {
               if (!par3.isRemote) {
                  par3.spawnEntityInWorld(var12);
               }

               par1.stackSize--;
            }

            return true;
         }
      }
   }

   private EntityHanging createHangingEntity(World par1, int par2, int par3, int par4, int par5) {
      return (EntityHanging)(this.hangingEntityClass == EntityPainting.class
         ? new EntityPainting(par1, par2, par3, par4, par5)
         : (this.hangingEntityClass == EntityItemFrame.class ? new EntityItemFrame(par1, par2, par3, par4, par5) : null));
   }
}
