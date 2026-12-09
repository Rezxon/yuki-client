package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockSkull;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemSkull extends Item {
   private static final String[] skullTypes = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};
   public static final String[] field_94587_a = new String[]{"skeleton", "wither", "zombie", "steve", "creeper"};
   private IIcon[] field_94586_c;

   public ItemSkull() {
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par7 == 0) {
         return false;
      } else if (!par3.a_(par4, par5, par6).getMaterial().isSolid()) {
         return false;
      } else {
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

         if (!par3.isRemote) {
            par3.setBlock(par4, par5, par6, Blocks.skull, par7, 2);
            int var11 = 0;
            if (par7 == 1) {
               var11 = MathHelper.floor_double((double)(par2.rotationYaw * (float)16 / (float)360) + 0.9411765F * 0.5312499980209395) & 15;
            }

            TileEntity var12 = par3.getTileEntity(par4, par5, par6);
            if (var12 != null && var12 instanceof TileEntitySkull) {
               if (par1.getMetadata() == 3) {
                  GameProfile var13 = null;
                  if (par1.hasTagCompound()) {
                     NBTTagCompound var14 = par1.getTagCompound();
                     if (var14.hasKey("SkullOwner", 10)) {
                        var13 = NBTUtil.readGameProfileFromNBT(var14.getCompoundTag("SkullOwner"));
                     } else if (var14.hasKey("SkullOwner", 8) && var14.getString("SkullOwner").length() > 0) {
                        var13 = new GameProfile((UUID)null, var14.getString("SkullOwner"));
                     }
                  }

                  ((TileEntitySkull)var12).func_152106_a(var13);
               } else {
                  ((TileEntitySkull)var12).func_152107_a(par1.getMetadata());
               }

               ((TileEntitySkull)var12).setSkullRotation(var11);
               ((BlockSkull)Blocks.skull).makeWither(par3, par4, par5, par6, (TileEntitySkull)var12);
            }

            par1.stackSize--;
         }

         return true;
      }
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      for (int var4 = 0; var4 < skullTypes.length; var4++) {
         par3.add(new ItemStack(par1, 1, var4));
      }
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      if (par1 < 0 || par1 >= skullTypes.length) {
         par1 = 0;
      }

      return this.field_94586_c[par1];
   }

   @Override
   public int getMetadata(int par1) {
      return par1;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      int var2 = stack.getMetadata();
      if (var2 < 0 || var2 >= skullTypes.length) {
         var2 = 0;
      }

      return super.getUnlocalizedName() + "." + skullTypes[var2];
   }

   @Override
   public String getItemStackDisplayName(ItemStack par1) {
      if (par1.getMetadata() == 3 && par1.hasTagCompound()) {
         if (par1.getTagCompound().hasKey("SkullOwner", 10)) {
            return StatCollector.translateToLocalFormatted(
               "item.skull.player.name", NBTUtil.readGameProfileFromNBT(par1.getTagCompound().getCompoundTag("SkullOwner")).getName()
            );
         }

         if (par1.getTagCompound().hasKey("SkullOwner", 8)) {
            return StatCollector.translateToLocalFormatted("item.skull.player.name", par1.getTagCompound().getString("SkullOwner"));
         }
      }

      return super.getItemStackDisplayName(par1);
   }

   @Override
   public void registerIcons(IIconRegister register) {
      this.field_94586_c = new IIcon[field_94587_a.length];

      for (int var2 = 0; var2 < field_94587_a.length; var2++) {
         this.field_94586_c[var2] = register.registerIcon(this.getIconString() + "_" + field_94587_a[var2]);
      }
   }
}
