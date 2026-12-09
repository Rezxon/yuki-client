package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemSlab extends ItemBlock {
   private final boolean field_150948_b;
   private final BlockSlab field_150949_c;
   private final BlockSlab field_150947_d;

   public ItemSlab(Block par1, BlockSlab par2, BlockSlab par3, boolean par4) {
      super(par1);
      this.field_150949_c = par2;
      this.field_150947_d = par3;
      this.field_150948_b = par4;
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return Block.getBlockFromItem(this).getIcon(2, par1);
   }

   @Override
   public int getMetadata(int par1) {
      return par1;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      return this.field_150949_c.getFullSlabName(stack.getMetadata());
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (this.field_150948_b) {
         return super.onItemUse(par1, par2, par3, par4, par5, par6, par7, par8, par9, par10);
      } else if (par1.stackSize == 0) {
         return false;
      } else if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
         return false;
      } else {
         Block var11 = par3.a_(par4, par5, par6);
         int var12 = par3.getBlockMetadata(par4, par5, par6);
         int var13 = var12 & 7;
         boolean var14 = (var12 & 8) != 0;
         if ((par7 == 1 && !var14 || par7 == 0 && var14) && var11 == this.field_150949_c && var13 == par1.getMetadata()) {
            if (par3.checkNoEntityCollision(this.field_150947_d.getCollisionBoundingBoxFromPool(par3, par4, par5, par6))
               && par3.setBlock(par4, par5, par6, this.field_150947_d, var13, 3)) {
               par3.playSoundEffect(
                  (double)((float)par4 + 0.7714286F * 0.6481481F),
                  (double)((float)par5 + 0.6363636F * 0.7857143F),
                  (double)((float)par6 + 1.9333333F * 0.2586207F),
                  this.field_150947_d.stepSound.getPlaceSound(),
                  (this.field_150947_d.stepSound.getVolume() + 1.0F) / 2.0F,
                  this.field_150947_d.stepSound.getFrequency() * 0.9125F * 0.8767123F
               );
               par1.stackSize--;
            }

            return true;
         } else {
            return this.func_150946_a(par1, par2, par3, par4, par5, par6, par7)
               ? true
               : super.onItemUse(par1, par2, par3, par4, par5, par6, par7, par8, par9, par10);
         }
      }
   }

   @Override
   public boolean func_150936_a(World par1, int par2, int par3, int par4, int par5, EntityPlayer par6, ItemStack par7) {
      int var8 = par2;
      int var9 = par3;
      int var10 = par4;
      Block var11 = par1.a_(par2, par3, par4);
      int var12 = par1.getBlockMetadata(par2, par3, par4);
      int var13 = var12 & 7;
      boolean var14 = (var12 & 8) != 0;
      if ((par5 == 1 && !var14 || par5 == 0 && var14) && var11 == this.field_150949_c && var13 == par7.getMetadata()) {
         return true;
      } else {
         if (par5 == 0) {
            par3--;
         }

         if (par5 == 1) {
            par3++;
         }

         if (par5 == 2) {
            par4--;
         }

         if (par5 == 3) {
            par4++;
         }

         if (par5 == 4) {
            par2--;
         }

         if (par5 == 5) {
            par2++;
         }

         Block var15 = par1.a_(par2, par3, par4);
         int var16 = par1.getBlockMetadata(par2, par3, par4);
         var13 = var16 & 7;
         return var15 == this.field_150949_c && var13 == par7.getMetadata() ? true : super.func_150936_a(par1, var8, var9, var10, par5, par6, par7);
      }
   }

   private boolean func_150946_a(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7) {
      if (par7 == 0) {
         par5--;
      }

      if (par7 == 1) {
         par5++;
      }

      if (par7 == 2) {
         par6--;
      }

      if (par7 == 3) {
         par6++;
      }

      if (par7 == 4) {
         par4--;
      }

      if (par7 == 5) {
         par4++;
      }

      Block var8 = par3.a_(par4, par5, par6);
      int var9 = par3.getBlockMetadata(par4, par5, par6);
      int var10 = var9 & 7;
      if (var8 == this.field_150949_c && var10 == par1.getMetadata()) {
         if (par3.checkNoEntityCollision(this.field_150947_d.getCollisionBoundingBoxFromPool(par3, par4, par5, par6))
            && par3.setBlock(par4, par5, par6, this.field_150947_d, var10, 3)) {
            par3.playSoundEffect(
               (double)((float)par4 + 0.67391306F * 0.7419355F),
               (double)((float)par5 + 0.27450982F * 1.8214285F),
               (double)((float)par6 + 0.18292683F * 2.7333333F),
               this.field_150947_d.stepSound.getPlaceSound(),
               (this.field_150947_d.stepSound.getVolume() + 1.0F) / 2.0F,
               this.field_150947_d.stepSound.getFrequency() * 8.0F * 0.1F
            );
            par1.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }
}
