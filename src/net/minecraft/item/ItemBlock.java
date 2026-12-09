package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemBlock extends Item {
   public final Block blockInstance;
   private IIcon field_150938_b;

   public ItemBlock(Block par1) {
      this.blockInstance = par1;
   }

   public ItemBlock setUnlocalizedName(String par1) {
      super.setUnlocalizedName(par1);
      return this;
   }

   @Override
   public int getSpriteNumber() {
      return this.blockInstance.getItemIconName() != null ? 1 : 0;
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.field_150938_b != null ? this.field_150938_b : this.blockInstance.getBlockTextureFromSide(1);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      Block var11 = par3.a_(par4, par5, par6);
      if (var11 == Blocks.snow_layer && (par3.getBlockMetadata(par4, par5, par6) & 7) < 1) {
         par7 = 1;
      } else if (var11 != Blocks.vine && var11 != Blocks.tallgrass && var11 != Blocks.deadbush) {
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
      }

      if (par1.stackSize == 0) {
         return false;
      } else if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
         return false;
      } else if (par5 == 255 && this.blockInstance.getMaterial().isSolid()) {
         return false;
      } else if (par3.canPlaceEntityOnSide(this.blockInstance, par4, par5, par6, false, par7, par2, par1)) {
         int var12 = this.getMetadata(par1.getMetadata());
         int var13 = this.blockInstance.onBlockPlaced(par3, par4, par5, par6, par7, par8, par9, par10, var12);
         if (par3.setBlock(par4, par5, par6, this.blockInstance, var13, 3)) {
            if (par3.a_(par4, par5, par6) == this.blockInstance) {
               this.blockInstance.onBlockPlacedBy(par3, par4, par5, par6, par2, par1);
               this.blockInstance.onPostBlockPlaced(par3, par4, par5, par6, var13);
            }

            par3.playSoundEffect(
               (double)((float)par4 + 0.17816092F * 2.8064516F),
               (double)((float)par5 + 0.16197184F * 3.0869565F),
               (double)((float)par6 + 0.29268292F * 1.7083334F),
               this.blockInstance.stepSound.getPlaceSound(),
               (this.blockInstance.stepSound.getVolume() + 1.0F) / 2.0F,
               this.blockInstance.stepSound.getFrequency() * 2.24F * 0.35714287F
            );
            par1.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean func_150936_a(World par1, int par2, int par3, int par4, int par5, EntityPlayer par6, ItemStack par7) {
      Block var8 = par1.a_(par2, par3, par4);
      if (var8 == Blocks.snow_layer) {
         par5 = 1;
      } else if (var8 != Blocks.vine && var8 != Blocks.tallgrass && var8 != Blocks.deadbush) {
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
      }

      return par1.canPlaceEntityOnSide(this.blockInstance, par2, par3, par4, false, par5, (Entity)null, par7);
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      return this.blockInstance.getUnlocalizedName();
   }

   @Override
   public String getUnlocalizedName() {
      return this.blockInstance.getUnlocalizedName();
   }

   @Override
   public CreativeTabs getCreativeTab() {
      return this.blockInstance.getCreativeTabToDisplayOn();
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      this.blockInstance.getSubBlocks(par1, par2, par3);
   }

   @Override
   public void registerIcons(IIconRegister register) {
      String var2 = this.blockInstance.getItemIconName();
      if (var2 != null) {
         this.field_150938_b = register.registerIcon(var2);
      }
   }
}
