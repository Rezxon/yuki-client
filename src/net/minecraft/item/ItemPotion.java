package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemPotion extends Item {
   private HashMap effectCache = new HashMap();
   private static final Map field_77835_b = new LinkedHashMap();
   private IIcon field_94591_c;
   private IIcon field_94590_d;
   private IIcon field_94592_ct;

   public ItemPotion() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
      this.setMaxDurability(0);
      this.setCreativeTab(CreativeTabs.tabBrewing);
   }

   public List getEffects(ItemStack par1) {
      if (par1.hasTagCompound() && par1.getTagCompound().hasKey("CustomPotionEffects", 9)) {
         ArrayList var7 = new ArrayList();
         NBTTagList var3 = par1.getTagCompound().getTagList("CustomPotionEffects", 10);

         for (int var4 = 0; var4 < var3.tagCount(); var4++) {
            NBTTagCompound var5 = var3.getCompoundTagAt(var4);
            PotionEffect var6 = PotionEffect.readCustomPotionEffectFromNBT(var5);
            if (var6 != null) {
               var7.add(var6);
            }
         }

         return var7;
      } else {
         List var2 = (List)this.effectCache.get(par1.getMetadata());
         if (var2 == null) {
            var2 = PotionHelper.getPotionEffects(par1.getMetadata(), false);
            this.effectCache.put(par1.getMetadata(), var2);
         }

         return var2;
      }
   }

   public List getEffects(int par1) {
      List var2 = (List)this.effectCache.get(par1);
      if (var2 == null) {
         var2 = PotionHelper.getPotionEffects(par1, false);
         this.effectCache.put(par1, var2);
      }

      return var2;
   }

   @Override
   public ItemStack onItemUseFinish(ItemStack var1, World var2, EntityPlayer var3) {
      if (!var3.capabilities.isCreativeMode) {
         var1.stackSize--;
      }

      if (!var2.isRemote) {
         List var4 = this.getEffects(var1);
         if (var4 != null) {
            for (PotionEffect var6 : (Iterable<PotionEffect>)(Iterable)var4) {
               var3.addPotionEffect(new PotionEffect(var6));
            }
         }
      }

      if (!var3.capabilities.isCreativeMode) {
         if (var1.stackSize <= 0) {
            return new ItemStack(Items.glass_bottle);
         }

         var3.inventory.addItemStackToInventory(new ItemStack(Items.glass_bottle));
      }

      return var1;
   }

   @Override
   public int getMaxItemUseDuration(ItemStack par1) {
      return 32;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.drink;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (isSplash(itemStackIn.getMetadata())) {
         if (!player.capabilities.isCreativeMode) {
            itemStackIn.stackSize--;
         }

         worldIn.playSoundAtEntity(
            player,
            "random.bow",
            0.872093F * 0.5733333F,
            0.80246913F * 0.49846154F / (itemRand.nextFloat() * 0.29690722F * 1.3472222F + 0.7058824F * 1.1333333F)
         );
         if (!worldIn.isRemote) {
            worldIn.spawnEntityInWorld(new EntityPotion(worldIn, player, itemStackIn));
         }

         return itemStackIn;
      } else {
         player.setItemInUse(itemStackIn, this.getMaxItemUseDuration(itemStackIn));
         return itemStackIn;
      }
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      return false;
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return isSplash(par1) ? this.field_94591_c : this.field_94590_d;
   }

   @Override
   public IIcon getIconFromDamageForRenderPass(int par1, int par2) {
      return par2 == 0 ? this.field_94592_ct : super.getIconFromDamageForRenderPass(par1, par2);
   }

   public static boolean isSplash(int par1) {
      return (par1 & 16384) != 0;
   }

   public int getColorFromDamage(int par1) {
      return PotionHelper.func_77915_a(par1, false);
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      return par2 > 0 ? 16777215 : this.getColorFromDamage(par1.getMetadata());
   }

   @Override
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   public boolean isEffectInstant(int par1) {
      List var2 = this.getEffects(par1);
      if (var2 != null && !var2.isEmpty()) {
         for (PotionEffect var4 : (Iterable<PotionEffect>)(Iterable)var2) {
            if (Potion.potionTypes[var4.getPotionID()].isInstant()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public String getItemStackDisplayName(ItemStack par1) {
      if (par1.getMetadata() == 0) {
         return StatCollector.translateToLocal("item.emptyPotion.name").trim();
      } else {
         String var2 = "";
         if (isSplash(par1.getMetadata())) {
            var2 = StatCollector.translateToLocal("potion.prefix.grenade").trim() + " ";
         }

         List var3 = Items.potionitem.getEffects(par1);
         if (var3 != null && !var3.isEmpty()) {
            String var5 = ((PotionEffect)var3.get(0)).getEffectName();
            var5 = var5 + ".postfix";
            return var2 + StatCollector.translateToLocal(var5).trim();
         } else {
            String var4 = PotionHelper.func_77905_c(par1.getMetadata());
            return StatCollector.translateToLocal(var4).trim() + " " + super.getItemStackDisplayName(par1);
         }
      }
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      if (par1.getMetadata() != 0) {
         List var5 = Items.potionitem.getEffects(par1);
         HashMultimap var6 = HashMultimap.create();
         if (var5 != null && !var5.isEmpty()) {
            for (PotionEffect var17 : (Iterable<PotionEffect>)(Iterable)var5) {
               Object var9 = StatCollector.translateToLocal(var17.getEffectName()).trim();
               Potion var10 = Potion.potionTypes[var17.getPotionID()];
               Map var11 = var10.func_111186_k();
               if (var11 != null && var11.size() > 0) {
                  for (Entry var13 : (Iterable<Entry>)(Iterable)var11.entrySet()) {
                     AttributeModifier var14 = (AttributeModifier)var13.getValue();
                     AttributeModifier var15 = new AttributeModifier(var14.getName(), var10.func_111183_a(var17.getAmplifier(), var14), var14.getOperation());
                     var6.put(((IAttribute)var13.getKey()).getAttributeUnlocalizedName(), var15);
                  }
               }

               if (var17.getAmplifier() > 0) {
                  var9 = var9 + " " + StatCollector.translateToLocal("potion.potency." + var17.getAmplifier()).trim();
               }

               if (var17.getDuration() > 20) {
                  var9 = var9 + " (" + Potion.getDurationString(var17) + ")";
               }

               if (var10.isBadEffect()) {
                  par3.add(EnumChatFormatting.RED + (String)var9);
               } else {
                  par3.add(EnumChatFormatting.GRAY + (String)var9);
               }
            }
         } else {
            Object var8 = StatCollector.translateToLocal("potion.empty").trim();
            par3.add(EnumChatFormatting.GRAY + (String)var8);
         }

         if (!var6.isEmpty()) {
            par3.add("");
            par3.add(EnumChatFormatting.DARK_PURPLE + StatCollector.translateToLocal("potion.effects.whenDrank"));

            for (Entry var18 : (Iterable<Entry>)(Iterable)var6.entries()) {
               AttributeModifier var19 = (AttributeModifier)var18.getValue();
               double var20 = var19.getAmount();
               double var21;
               if (var19.getOperation() != 1 && var19.getOperation() != 2) {
                  var21 = var19.getAmount();
               } else {
                  var21 = var19.getAmount() * (double)100;
               }

               if (var20 > 0.0) {
                  par3.add(
                     EnumChatFormatting.BLUE
                        + StatCollector.translateToLocalFormatted(
                           "attribute.modifier.plus." + var19.getOperation(),
                           ItemStack.field_111284_a.format(var21),
                           StatCollector.translateToLocal("attribute.name." + (String)var18.getKey())
                        )
                  );
               } else if (var20 < 0.0) {
                  var21 *= (double)-1;
                  par3.add(
                     EnumChatFormatting.RED
                        + StatCollector.translateToLocalFormatted(
                           "attribute.modifier.take." + var19.getOperation(),
                           ItemStack.field_111284_a.format(var21),
                           StatCollector.translateToLocal("attribute.name." + (String)var18.getKey())
                        )
                  );
               }
            }
         }
      }
   }

   @Override
   public boolean hasEffect(ItemStack par1) {
      List var2 = this.getEffects(par1);
      return var2 != null && !var2.isEmpty();
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      super.getSubItems(par1, par2, par3);
      if (field_77835_b.isEmpty()) {
         for (int var5 = 0; var5 <= 15; var5++) {
            for (int var4 = 0; var4 <= 1; var4++) {
               int var6;
               if (var4 == 0) {
                  var6 = var5 | 8192;
               } else {
                  var6 = var5 | 16384;
               }

               for (int var7 = 0; var7 <= 2; var7++) {
                  int var8 = var6;
                  if (var7 != 0) {
                     if (var7 == 1) {
                        var8 = var6 | 32;
                     } else if (var7 == 2) {
                        var8 = var6 | 64;
                     }
                  }

                  List var9 = PotionHelper.getPotionEffects(var8, false);
                  if (var9 != null && !var9.isEmpty()) {
                     field_77835_b.put(var9, var8);
                  }
               }
            }
         }
      }

      for (int var10 : (Iterable<Integer>)(Iterable)field_77835_b.values()) {
         par3.add(new ItemStack(par1, 1, var10));
      }
   }

   @Override
   public void registerIcons(IIconRegister register) {
      this.field_94590_d = register.registerIcon(this.getIconString() + "_bottle_drinkable");
      this.field_94591_c = register.registerIcon(this.getIconString() + "_bottle_splash");
      this.field_94592_ct = register.registerIcon(this.getIconString() + "_overlay");
   }

   public static IIcon func_94589_d(String par1) {
      return par1.equals("bottle_drinkable")
         ? Items.potionitem.field_94590_d
         : (par1.equals("bottle_splash") ? Items.potionitem.field_94591_c : (par1.equals("overlay") ? Items.potionitem.field_94592_ct : null));
   }
}
