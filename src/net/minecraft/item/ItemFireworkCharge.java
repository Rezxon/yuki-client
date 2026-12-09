package net.minecraft.item;

import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemFireworkCharge extends Item {
   private IIcon field_150904_a;

   @Override
   public IIcon getIconFromDamageForRenderPass(int par1, int par2) {
      return par2 > 0 ? this.field_150904_a : super.getIconFromDamageForRenderPass(par1, par2);
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      if (par2 != 1) {
         return super.getColorFromItemStack(par1, par2);
      } else {
         NBTBase var3 = func_150903_a(par1, "Colors");
         if (var3 != null && var3 instanceof NBTTagIntArray) {
            NBTTagIntArray var4 = (NBTTagIntArray)var3;
            int[] var5 = var4.getIntArray();
            if (var5.length == 1) {
               return var5[0];
            } else {
               int var6 = 0;
               int var7 = 0;
               int var8 = 0;

               for (int var12 : var5) {
                  var6 += (var12 & 0xFF0000) >> 16;
                  var7 += (var12 & 0xFF00) >> 8;
                  var8 += (var12 & 0xFF) >> 0;
               }

               var6 /= var5.length;
               var7 /= var5.length;
               var8 /= var5.length;
               return var6 << 16 | var7 << 8 | var8;
            }
         } else {
            return 9079434;
         }
      }
   }

   @Override
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   public static NBTBase func_150903_a(ItemStack par1, String par2) {
      if (par1.hasTagCompound()) {
         NBTTagCompound var2 = par1.getTagCompound().getCompoundTag("Explosion");
         if (var2 != null) {
            return var2.getTag(par2);
         }
      }

      return null;
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      if (par1.hasTagCompound()) {
         NBTTagCompound var5 = par1.getTagCompound().getCompoundTag("Explosion");
         if (var5 != null) {
            func_150902_a(var5, par3);
         }
      }
   }

   public static void func_150902_a(NBTTagCompound par1, List par2) {
      byte var2 = par1.getByte("Type");
      if (var2 >= 0 && var2 <= 4) {
         par2.add(StatCollector.translateToLocal("item.fireworksCharge.type." + var2).trim());
      } else {
         par2.add(StatCollector.translateToLocal("item.fireworksCharge.type").trim());
      }

      int[] var3 = par1.getIntArray("Colors");
      if (var3.length > 0) {
         boolean var6 = true;
         String var7 = "";

         for (int var5 : var3) {
            if (!var6) {
               var7 = var7 + ", ";
            }

            var6 = false;
            boolean var10 = false;

            for (int var11 = 0; var11 < 16; var11++) {
               if (var5 == ItemDye.dyeColors[var11]) {
                  var10 = true;
                  var7 = var7 + StatCollector.translateToLocal("item.fireworksCharge." + ItemDye.dyeColorNames[var11]);
                  break;
               }
            }

            if (!var10) {
               var7 = var7 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
         }

         par2.add(var7);
      }

      int[] var15 = par1.getIntArray("FadeColors");
      if (var15.length > 0) {
         boolean var16 = true;
         String var18 = StatCollector.translateToLocal("item.fireworksCharge.fadeTo") + " ";

         for (int var21 : var15) {
            if (!var16) {
               var18 = var18 + ", ";
            }

            var16 = false;
            boolean var22 = false;

            for (int var12 = 0; var12 < 16; var12++) {
               if (var21 == ItemDye.dyeColors[var12]) {
                  var22 = true;
                  var18 = var18 + StatCollector.translateToLocal("item.fireworksCharge." + ItemDye.dyeColorNames[var12]);
                  break;
               }
            }

            if (!var22) {
               var18 = var18 + StatCollector.translateToLocal("item.fireworksCharge.customColor");
            }
         }

         par2.add(var18);
      }

      boolean var17 = par1.getBoolean("Trail");
      if (var17) {
         par2.add(StatCollector.translateToLocal("item.fireworksCharge.trail"));
      }

      boolean var19 = par1.getBoolean("Flicker");
      if (var19) {
         par2.add(StatCollector.translateToLocal("item.fireworksCharge.flicker"));
      }
   }

   @Override
   public void registerIcons(IIconRegister register) {
      super.registerIcons(register);
      this.field_150904_a = register.registerIcon(this.getIconString() + "_overlay");
   }
}
