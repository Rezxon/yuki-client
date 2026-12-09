package net.minecraft.item.crafting;

import java.util.ArrayList;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class RecipeFireworks implements IRecipe {
   private ItemStack field_92102_a;

   @Override
   public boolean matches(InventoryCrafting par1, World par2) {
      this.field_92102_a = null;
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;
      int var7 = 0;
      int var8 = 0;

      for (int var9 = 0; var9 < par1.getSizeInventory(); var9++) {
         ItemStack var10 = par1.getStackInSlot(var9);
         if (var10 != null) {
            if (var10.getItem() == Items.gunpowder) {
               var4++;
            } else if (var10.getItem() == Items.firework_charge) {
               var6++;
            } else if (var10.getItem() == Items.dye) {
               var5++;
            } else if (var10.getItem() == Items.paper) {
               var3++;
            } else if (var10.getItem() == Items.glowstone_dust) {
               var7++;
            } else if (var10.getItem() == Items.diamond) {
               var7++;
            } else if (var10.getItem() == Items.fire_charge) {
               var8++;
            } else if (var10.getItem() == Items.feather) {
               var8++;
            } else if (var10.getItem() == Items.gold_nugget) {
               var8++;
            } else {
               if (var10.getItem() != Items.skull) {
                  return false;
               }

               var8++;
            }
         }
      }

      var7 += var5 + var8;
      if (var4 > 3 || var3 > 1) {
         return false;
      } else if (var4 >= 1 && var3 == 1 && var7 == 0) {
         this.field_92102_a = new ItemStack(Items.fireworks);
         if (var6 > 0) {
            NBTTagCompound var17 = new NBTTagCompound();
            NBTTagCompound var19 = new NBTTagCompound();
            NBTTagList var21 = new NBTTagList();

            for (int var24 = 0; var24 < par1.getSizeInventory(); var24++) {
               ItemStack var29 = par1.getStackInSlot(var24);
               if (var29 != null && var29.getItem() == Items.firework_charge && var29.hasTagCompound() && var29.getTagCompound().hasKey("Explosion", 10)) {
                  var21.appendTag(var29.getTagCompound().getCompoundTag("Explosion"));
               }
            }

            var19.setTag("Explosions", var21);
            var19.setByte("Flight", (byte)var4);
            var17.setTag("Fireworks", var19);
            this.field_92102_a.setTagCompound(var17);
         }

         return true;
      } else if (var4 == 1 && var3 == 0 && var6 == 0 && var5 > 0 && var8 <= 1) {
         this.field_92102_a = new ItemStack(Items.firework_charge);
         NBTTagCompound var16 = new NBTTagCompound();
         NBTTagCompound var18 = new NBTTagCompound();
         byte var20 = 0;
         ArrayList var23 = new ArrayList();

         for (int var27 = 0; var27 < par1.getSizeInventory(); var27++) {
            ItemStack var14 = par1.getStackInSlot(var27);
            if (var14 != null) {
               if (var14.getItem() == Items.dye) {
                  var23.add(ItemDye.dyeColors[var14.getMetadata()]);
               } else if (var14.getItem() == Items.glowstone_dust) {
                  var18.setBoolean("Flicker", true);
               } else if (var14.getItem() == Items.diamond) {
                  var18.setBoolean("Trail", true);
               } else if (var14.getItem() == Items.fire_charge) {
                  var20 = 1;
               } else if (var14.getItem() == Items.feather) {
                  var20 = 4;
               } else if (var14.getItem() == Items.gold_nugget) {
                  var20 = 2;
               } else if (var14.getItem() == Items.skull) {
                  var20 = 3;
               }
            }
         }

         int[] var28 = new int[var23.size()];

         for (int var30 = 0; var30 < var28.length; var30++) {
            var28[var30] = (Integer)var23.get(var30);
         }

         var18.setIntArray("Colors", var28);
         var18.setByte("Type", var20);
         var16.setTag("Explosion", var18);
         this.field_92102_a.setTagCompound(var16);
         return true;
      } else if (var4 == 0 && var3 == 0 && var6 == 1 && var5 > 0 && var5 == var7) {
         ArrayList var11 = new ArrayList();

         for (int var12 = 0; var12 < par1.getSizeInventory(); var12++) {
            ItemStack var13 = par1.getStackInSlot(var12);
            if (var13 != null) {
               if (var13.getItem() == Items.dye) {
                  var11.add(ItemDye.dyeColors[var13.getMetadata()]);
               } else if (var13.getItem() == Items.firework_charge) {
                  this.field_92102_a = var13.copy();
                  this.field_92102_a.stackSize = 1;
               }
            }
         }

         int[] var22 = new int[var11.size()];

         for (int var25 = 0; var25 < var22.length; var25++) {
            var22[var25] = (Integer)var11.get(var25);
         }

         if (this.field_92102_a != null && this.field_92102_a.hasTagCompound()) {
            NBTTagCompound var26 = this.field_92102_a.getTagCompound().getCompoundTag("Explosion");
            if (var26 == null) {
               return false;
            } else {
               var26.setIntArray("FadeColors", var22);
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting par1) {
      return this.field_92102_a.copy();
   }

   @Override
   public int getRecipeSize() {
      return 10;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return this.field_92102_a;
   }
}
