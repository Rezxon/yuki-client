package net.minecraft.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemFirework extends Item {
   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (!par3.isRemote) {
         EntityFireworkRocket var11 = new EntityFireworkRocket(
            par3, (double)((float)par4 + par8), (double)((float)par5 + par9), (double)((float)par6 + par10), par1
         );
         par3.spawnEntityInWorld(var11);
         if (!par2.capabilities.isCreativeMode) {
            par1.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      if (par1.hasTagCompound()) {
         NBTTagCompound var5 = par1.getTagCompound().getCompoundTag("Fireworks");
         if (var5 != null) {
            if (var5.hasKey("Flight", 99)) {
               par3.add(StatCollector.translateToLocal("item.fireworks.flight") + " " + var5.getByte("Flight"));
            }

            NBTTagList var6 = var5.getTagList("Explosions", 10);
            if (var6 != null && var6.tagCount() > 0) {
               for (int var7 = 0; var7 < var6.tagCount(); var7++) {
                  NBTTagCompound var8 = var6.getCompoundTagAt(var7);
                  ArrayList var9 = new ArrayList();
                  ItemFireworkCharge.func_150902_a(var8, var9);
                  if (var9.size() > 0) {
                     for (int var10 = 1; var10 < var9.size(); var10++) {
                        var9.set(var10, "  " + (String)var9.get(var10));
                     }

                     par3.addAll(var9);
                  }
               }
            }
         }
      }
   }
}
