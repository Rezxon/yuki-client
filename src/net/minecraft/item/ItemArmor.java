package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.command.IEntitySelector;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemArmor extends Item {
   private static final int[] maxDamageArray = new int[]{11, 16, 15, 13};
   private static final String[] CLOTH_OVERLAY_NAMES = new String[]{
      "leather_helmet_overlay", "leather_chestplate_overlay", "leather_leggings_overlay", "leather_boots_overlay"
   };
   public static final String[] EMPTY_SLOT_NAMES = new String[]{
      "empty_armor_slot_helmet", "empty_armor_slot_chestplate", "empty_armor_slot_leggings", "empty_armor_slot_boots"
   };
   private static final IBehaviorDispenseItem dispenserBehavior = new BehaviorDefaultDispenseItem() {
      @Override
      public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
         EnumFacing var3 = BlockDispenser.getFacingDirection(source.getBlockMetadata());
         int var4 = source.getXInt() + var3.getFrontOffsetX();
         int var5 = source.getYInt() + var3.getFrontOffsetY();
         int var6 = source.getZInt() + var3.getFrontOffsetZ();
         AxisAlignedBB var7 = AxisAlignedBB.getBoundingBox((double)var4, (double)var5, (double)var6, (double)(var4 + 1), (double)(var5 + 1), (double)(var6 + 1));
         List var8 = source.getWorld().selectEntitiesWithinAABB(EntityLivingBase.class, var7, new IEntitySelector.ArmoredMob(stack));
         if (var8.size() > 0) {
            EntityLivingBase var9 = (EntityLivingBase)var8.get(0);
            int var10 = var9 instanceof EntityPlayer ? 1 : 0;
            int var11 = EntityLiving.a_(stack);
            ItemStack var12 = stack.copy();
            var12.stackSize = 1;
            var9.setCurrentItemOrArmor(var11 - var10, var12);
            if (var9 instanceof EntityLiving) {
               ((EntityLiving)var9).setEquipmentDropChance(var11, 2.0F);
            }

            stack.stackSize--;
            return stack;
         } else {
            return super.dispenseStack(source, stack);
         }
      }
   };
   public final int armorType;
   public final int damageReduceAmount;
   public final int renderIndex;
   private final ItemArmor.ArmorMaterial material;
   private IIcon overlayIcon;
   private IIcon emptySlotIcon;

   public ItemArmor(ItemArmor.ArmorMaterial par1, int par2, int par3) {
      this.material = par1;
      this.armorType = par3;
      this.renderIndex = par2;
      this.damageReduceAmount = par1.getDamageReductionAmount(par3);
      this.setMaxDurability(par1.getDurability(par3));
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabCombat);
      BlockDispenser.dispenseBehaviorRegistry.putObject(this, dispenserBehavior);
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      if (par2 > 0) {
         return 16777215;
      } else {
         int var3 = this.getColor(par1);
         if (var3 < 0) {
            var3 = 16777215;
         }

         return var3;
      }
   }

   @Override
   public boolean requiresMultipleRenderPasses() {
      return this.material == ItemArmor.ArmorMaterial.CLOTH;
   }

   @Override
   public int getItemEnchantability() {
      return this.material.getEnchantability();
   }

   public ItemArmor.ArmorMaterial getArmorMaterial() {
      return this.material;
   }

   public boolean hasColor(ItemStack par1) {
      return this.material != ItemArmor.ArmorMaterial.CLOTH
         ? false
         : (
            !par1.hasTagCompound()
               ? false
               : (!par1.getTagCompound().hasKey("display", 10) ? false : par1.getTagCompound().getCompoundTag("display").hasKey("color", 3))
         );
   }

   public int getColor(ItemStack par1) {
      if (this.material != ItemArmor.ArmorMaterial.CLOTH) {
         return -1;
      } else {
         NBTTagCompound var2 = par1.getTagCompound();
         if (var2 == null) {
            return 10511680;
         } else {
            NBTTagCompound var3 = var2.getCompoundTag("display");
            return var3 == null ? 10511680 : (var3.hasKey("color", 3) ? var3.getInteger("color") : 10511680);
         }
      }
   }

   @Override
   public IIcon getIconFromDamageForRenderPass(int par1, int par2) {
      return par2 == 1 ? this.overlayIcon : super.getIconFromDamageForRenderPass(par1, par2);
   }

   public void removeColor(ItemStack par1) {
      if (this.material == ItemArmor.ArmorMaterial.CLOTH) {
         NBTTagCompound var2 = par1.getTagCompound();
         if (var2 != null) {
            NBTTagCompound var3 = var2.getCompoundTag("display");
            if (var3.hasKey("color")) {
               var3.removeTag("color");
            }
         }
      }
   }

   public void func_82813_b(ItemStack par1, int par2) {
      if (this.material != ItemArmor.ArmorMaterial.CLOTH) {
         throw new UnsupportedOperationException("Can't dye non-leather!");
      } else {
         NBTTagCompound var3 = par1.getTagCompound();
         if (var3 == null) {
            var3 = new NBTTagCompound();
            par1.setTagCompound(var3);
         }

         NBTTagCompound var4 = var3.getCompoundTag("display");
         if (!var3.hasKey("display", 10)) {
            var3.setTag("display", var4);
         }

         var4.setInteger("color", par2);
      }
   }

   @Override
   public boolean getIsRepairable(ItemStack par1, ItemStack par2) {
      return this.material.getBaseItemForRepair() == par2.getItem() ? true : super.getIsRepairable(par1, par2);
   }

   @Override
   public void registerIcons(IIconRegister register) {
      super.registerIcons(register);
      if (this.material == ItemArmor.ArmorMaterial.CLOTH) {
         this.overlayIcon = register.registerIcon(CLOTH_OVERLAY_NAMES[this.armorType]);
      }

      this.emptySlotIcon = register.registerIcon(EMPTY_SLOT_NAMES[this.armorType]);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      int var4 = EntityLiving.a_(itemStackIn) - 1;
      ItemStack var5 = player.getCurrentArmor(var4);
      if (var5 == null) {
         player.setCurrentItemOrArmor(var4, itemStackIn.copy());
         itemStackIn.stackSize = 0;
      }

      return itemStackIn;
   }

   public static IIcon getBackgroundIcon(int var0) {
      switch (var0) {
         case 0:
            return Items.itemArmor12.emptySlotIcon;
         case 1:
            return Items.itemArmor13.emptySlotIcon;
         case 2:
            return Items.itemArmor14.emptySlotIcon;
         case 3:
            return Items.diamond_boots.emptySlotIcon;
         default:
            return null;
      }
   }

   public static enum ArmorMaterial {
      CLOTH("CLOTH", 0, 5, new int[]{1, 3, 2, 1}, 15),
      CHAIN("CHAIN", 1, 15, new int[]{2, 5, 4, 1}, 12),
      IRON("IRON", 2, 15, new int[]{2, 6, 5, 2}, 9),
      GOLD("GOLD", 3, 7, new int[]{2, 5, 3, 1}, 25),
      DIAMOND("DIAMOND", 4, 33, new int[]{3, 8, 6, 3}, 10);

      private int maxDamageFactor;
      private int[] damageReductionAmountArray;
      private int enchantability;
      private static final ItemArmor.ArmorMaterial[] $VALUES = new ItemArmor.ArmorMaterial[]{CLOTH, CHAIN, IRON, GOLD, DIAMOND};
      private static final ItemArmor.ArmorMaterial[] $VALUES_2 = new ItemArmor.ArmorMaterial[]{CLOTH, CHAIN, IRON, GOLD, DIAMOND};

      private ArmorMaterial(String par3, int par4, int par5, int[] par6, int par7) {
         this.maxDamageFactor = par5;
         this.damageReductionAmountArray = par6;
         this.enchantability = par7;
      }

      public int getDurability(int par1) {
         return ItemArmor.maxDamageArray[par1] * this.maxDamageFactor;
      }

      public int getDamageReductionAmount(int par1) {
         return this.damageReductionAmountArray[par1];
      }

      public int getEnchantability() {
         return this.enchantability;
      }

      public Item getBaseItemForRepair() {
         return this == CLOTH
            ? Items.leather
            : (
               this == CHAIN
                  ? Items.iron_ingot
                  : (this == GOLD ? Items.gold_ingot : (this == IRON ? Items.iron_ingot : (this == DIAMOND ? Items.diamond : null)))
            );
      }
   }
}
