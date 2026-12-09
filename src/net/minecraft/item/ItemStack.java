package net.minecraft.item;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.NameSpoofModule;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDurability;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public final class ItemStack {
   public static final DecimalFormat field_111284_a = new DecimalFormat("#.###");
   public int stackSize;
   public int animationsToGo;
   private Item theItem;
   public NBTTagCompound stackTagCompound;
   private int metadata;
   private EntityItemFrame itemFrame;

   public ItemStack(Block par1) {
      this(par1, 1);
   }

   public ItemStack(Block par1, int par2) {
      this(par1, par2, 0);
   }

   public ItemStack(Block par1, int par2, int par3) {
      this(Item.getItemFromBlock(par1), par2, par3);
   }

   public ItemStack(Item par1) {
      this(par1, 1);
   }

   public ItemStack(Item par1, int par2) {
      this(par1, par2, 0);
   }

   public ItemStack(Item par1, int par2, int par3) {
      this.theItem = par1;
      this.stackSize = par2;
      this.metadata = par3;
      if (this.metadata < 0) {
         this.metadata = 0;
      }
   }

   public static ItemStack loadItemStackFromNBT(NBTTagCompound par1) {
      ItemStack var1 = new ItemStack();
      var1.readFromNBT(par1);
      return var1.getItem() != null ? var1 : null;
   }

   private ItemStack() {
   }

   public ItemStack splitStack(int par1) {
      ItemStack var2 = new ItemStack(this.theItem, par1, this.metadata);
      if (this.stackTagCompound != null) {
         var2.stackTagCompound = (NBTTagCompound)this.stackTagCompound.copy();
      }

      this.stackSize -= par1;
      return var2;
   }

   public Item getItem() {
      return this.theItem;
   }

   public IIcon getIconIndex() {
      return this.getItem().getIconIndex(this);
   }

   public int getItemSpriteNumber() {
      return this.getItem().getSpriteNumber();
   }

   public boolean tryPlaceItemIntoWorld(EntityPlayer par1, World par2, int par3, int par4, int par5, int par6, float par7, float par8, float par9) {
      boolean var10 = this.getItem().onItemUse(this, par1, par2, par3, par4, par5, par6, par7, par8, par9);
      if (var10) {
         par1.addStat(StatList.objectUseStats[Item.getIdFromItem(this.theItem)], 1);
      }

      return var10;
   }

   public float getStrVsBlock(Block var1) {
      return this.getItem().getStrVsBlock(this, var1);
   }

   public ItemStack useItemRightClick(World var1, EntityPlayer var2) {
      return this.getItem().onItemRightClick(this, var1, var2);
   }

   public ItemStack onItemUseFinish(World var1, EntityPlayer var2) {
      return this.getItem().onItemUseFinish(this, var1, var2);
   }

   public NBTTagCompound writeToNBT(NBTTagCompound par1) {
      par1.setShort("id", (short)Item.getIdFromItem(this.theItem));
      par1.setByte("Count", (byte)this.stackSize);
      par1.setShort("Damage", (short)this.metadata);
      if (this.stackTagCompound != null) {
         par1.setTag("tag", this.stackTagCompound);
      }

      return par1;
   }

   public void readFromNBT(NBTTagCompound par1) {
      this.theItem = Item.getItemById(par1.getShort("id"));
      this.stackSize = par1.getByte("Count");
      this.metadata = par1.getShort("Damage");
      if (this.metadata < 0) {
         this.metadata = 0;
      }

      if (par1.hasKey("tag", 10)) {
         this.stackTagCompound = par1.getCompoundTag("tag");
      }
   }

   public int getMaxStackSize() {
      return this.getItem().getItemStackLimit();
   }

   public boolean isStackable() {
      return this.getMaxStackSize() > 1 && (!this.isItemStackDamageable() || !this.isItemDamaged());
   }

   public boolean isItemStackDamageable() {
      return this.theItem.getMaxDurability() <= 0 ? false : !this.hasTagCompound() || !this.getTagCompound().getBoolean("Unbreakable");
   }

   public boolean getHasSubtypes() {
      return this.theItem.getHasSubtypes();
   }

   public boolean isItemDamaged() {
      return this.isItemStackDamageable() && this.metadata > 0;
   }

   public int getCurrentDurability() {
      return this.metadata;
   }

   public int getMetadata() {
      return this.metadata;
   }

   public void setMetadata(int var1) {
      this.metadata = var1;
      if (this.metadata < 0) {
         this.metadata = 0;
      }
   }

   public int getMaxDurability() {
      return this.theItem.getMaxDurability();
   }

   public boolean attemptDamageItem(int par1, Random par2) {
      if (!this.isItemStackDamageable()) {
         return false;
      } else {
         if (par1 > 0) {
            int var3 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, this);
            int var4 = 0;

            for (int var5 = 0; var3 > 0 && var5 < par1; var5++) {
               if (EnchantmentDurability.negateDamage(this, var3, par2)) {
                  var4++;
               }
            }

            par1 -= var4;
            if (par1 <= 0) {
               return false;
            }
         }

         this.metadata += par1;
         return this.metadata > this.getMaxDurability();
      }
   }

   public void damageItem(int par1, EntityLivingBase par2) {
      if ((!(par2 instanceof EntityPlayer) || !((EntityPlayer)par2).capabilities.isCreativeMode)
         && this.isItemStackDamageable()
         && this.attemptDamageItem(par1, par2.getRNG())) {
         par2.renderBrokenItemStack(this);
         this.stackSize--;
         if (par2 instanceof EntityPlayer) {
            EntityPlayer var3 = (EntityPlayer)par2;
            var3.addStat(StatList.objectBreakStats[Item.getIdFromItem(this.theItem)], 1);
            if (this.stackSize == 0 && this.getItem() instanceof ItemBow) {
               var3.destroyCurrentEquippedItem();
            }
         }

         if (this.stackSize < 0) {
            this.stackSize = 0;
         }

         this.metadata = 0;
      }
   }

   public void hitEntity(EntityLivingBase par1, EntityPlayer par2) {
      boolean var3 = this.theItem.hitEntity(this, par1, par2);
      if (var3) {
         par2.addStat(StatList.objectUseStats[Item.getIdFromItem(this.theItem)], 1);
      }
   }

   public void onBlockDestroyed(World var1, Block var2, int var3, int var4, int var5, EntityPlayer var6) {
      boolean var7 = this.theItem.onBlockDestroyed(this, var1, var2, var3, var4, var5, var6);
      if (var7) {
         var6.addStat(StatList.objectUseStats[Item.getIdFromItem(this.theItem)], 1);
      }
   }

   public boolean canItemHarvestBlock(Block var1) {
      return this.theItem.canItemHarvestBlock(var1);
   }

   public boolean interactWithEntity(EntityPlayer par1, EntityLivingBase par2) {
      return this.theItem.itemInteractionForEntity(this, par1, par2);
   }

   public ItemStack copy() {
      ItemStack var1 = new ItemStack(this.theItem, this.stackSize, this.metadata);
      if (this.stackTagCompound != null) {
         var1.stackTagCompound = (NBTTagCompound)this.stackTagCompound.copy();
      }

      return var1;
   }

   public static boolean areItemStackTagsEqual(ItemStack par1, ItemStack par2) {
      return par1 == null && par2 == null
         ? true
         : (
            par1 == null || par2 == null
               ? false
               : (
                  par1.stackTagCompound == null && par2.stackTagCompound != null
                     ? false
                     : par1.stackTagCompound == null || par1.stackTagCompound.equals(par2.stackTagCompound)
               )
         );
   }

   public static boolean areItemStacksEqual(ItemStack par1, ItemStack par2) {
      return par1 == null && par2 == null ? true : (par1 != null && par2 != null ? par1.isItemStackEqual(par2) : false);
   }

   private boolean isItemStackEqual(ItemStack par1) {
      return this.stackSize != par1.stackSize
         ? false
         : (
            this.theItem != par1.theItem
               ? false
               : (
                  this.metadata != par1.metadata
                     ? false
                     : (
                        this.stackTagCompound == null && par1.stackTagCompound != null
                           ? false
                           : this.stackTagCompound == null || this.stackTagCompound.equals(par1.stackTagCompound)
                     )
               )
         );
   }

   public boolean isItemEqual(ItemStack par1) {
      return this.theItem == par1.theItem && this.metadata == par1.metadata;
   }

   public String getUnlocalizedName() {
      return this.theItem.getUnlocalizedName(this);
   }

   public static ItemStack copyItemStack(ItemStack par1) {
      return par1 == null ? null : par1.copy();
   }

   @Override
   public String toString() {
      return this.stackSize + "x" + this.theItem.getUnlocalizedName() + "@" + this.metadata;
   }

   public void updateAnimation(World par1, Entity par2, int par3, boolean par4) {
      if (this.animationsToGo > 0) {
         this.animationsToGo--;
      }

      this.theItem.onUpdate(this, par1, par2, par3, par4);
   }

   public void onCrafting(World par1, EntityPlayer par2, int par3) {
      par2.addStat(StatList.objectCraftStats[Item.getIdFromItem(this.theItem)], par3);
      this.theItem.onCreated(this, par1, par2);
   }

   public int getMaxItemUseDuration() {
      return this.getItem().getMaxItemUseDuration(this);
   }

   public EnumAction getItemUseAction() {
      return this.getItem().getItemUseAction(this);
   }

   public void onPlayerStoppedUsing(World par1, EntityPlayer par2, int par3) {
      this.getItem().onPlayerStoppedUsing(this, par1, par2, par3);
   }

   public boolean hasTagCompound() {
      return this.stackTagCompound != null;
   }

   public NBTTagCompound getTagCompound() {
      return this.stackTagCompound;
   }

   public NBTTagList getEnchantmentTagList() {
      return this.stackTagCompound == null ? null : this.stackTagCompound.getTagList("ench", 10);
   }

   public void setTagCompound(NBTTagCompound par1) {
      this.stackTagCompound = par1;
   }

   public String getDisplayName() {
      String var1 = this.getItem().getItemStackDisplayName(this);
      if (this.stackTagCompound != null && this.stackTagCompound.hasKey("display", 10)) {
         NBTTagCompound var2 = this.stackTagCompound.getCompoundTag("display");
         if (var2.hasKey("Name", 8)) {
            var1 = var2.getString("Name");
         }
      }

      return NameSpoofModule.spoofRenderedText(var1);
   }

   public ItemStack setStackDisplayName(String par1) {
      if (this.stackTagCompound == null) {
         this.stackTagCompound = new NBTTagCompound();
      }

      if (!this.stackTagCompound.hasKey("display", 10)) {
         this.stackTagCompound.setTag("display", new NBTTagCompound());
      }

      this.stackTagCompound.getCompoundTag("display").setString("Name", par1);
      return this;
   }

   public void func_135074_t() {
      if (this.stackTagCompound != null && this.stackTagCompound.hasKey("display", 10)) {
         NBTTagCompound var1 = this.stackTagCompound.getCompoundTag("display");
         var1.removeTag("Name");
         if (var1.hasNoTags()) {
            this.stackTagCompound.removeTag("display");
            if (this.stackTagCompound.hasNoTags()) {
               this.setTagCompound((NBTTagCompound)null);
            }
         }
      }
   }

   public boolean hasDisplayName() {
      return this.stackTagCompound == null
         ? false
         : (!this.stackTagCompound.hasKey("display", 10) ? false : this.stackTagCompound.getCompoundTag("display").hasKey("Name", 8));
   }

   public List getTooltip(EntityPlayer par1, boolean par2) {
      ArrayList var3 = new ArrayList();
      if (this.isTooltipPartShown(TooltipPart.DISPLAY_NAME)) {
         String var5 = this.getDisplayName();
         if (this.hasDisplayName()) {
            var5 = EnumChatFormatting.ITALIC + var5 + EnumChatFormatting.RESET;
         }

         if (par2) {
            String var6 = "";
            if (var5.length() > 0) {
               var5 = var5 + " (";
               var6 = ")";
            }

            int var4 = Item.getIdFromItem(this.theItem);
            if (this.getHasSubtypes()) {
               var5 = var5 + String.format("#%04d/%d%s", var4, this.metadata, var6);
            } else {
               var5 = var5 + String.format("#%04d%s", var4, var6);
            }
         } else if (!this.hasDisplayName() && this.theItem == Items.filled_map) {
            var5 = var5 + " #" + this.metadata;
         }

         var3.add(var5);
      }

      if (this.isTooltipPartShown(TooltipPart.ITEM_STACK_INFORMATION)) {
         this.theItem.addInformation(this, par1, var3, par2);
      }

      if (this.hasTagCompound()) {
         if (this.isTooltipPartShown(TooltipPart.ENCHANTMENTS)) {
            NBTTagList var14 = this.getEnchantmentTagList();
            if (var14 != null) {
               for (int var13 = 0; var13 < var14.tagCount(); var13++) {
                  short var17 = var14.getCompoundTagAt(var13).getShort("id");
                  short var7 = var14.getCompoundTagAt(var13).getShort("lvl");
                  if (Enchantment.enchantmentsList[var17] != null) {
                     var3.add(Enchantment.enchantmentsList[var17].getTranslatedName(var7));
                  }
               }
            }
         }

         if (this.stackTagCompound.hasKey("display", 10)) {
            NBTTagCompound var15 = this.stackTagCompound.getCompoundTag("display");
            if (this.isTooltipPartShown(TooltipPart.COLOR) && var15.hasKey("color", 3)) {
               if (par2) {
                  var3.add("Color: #" + Integer.toHexString(var15.getInteger("color")).toUpperCase());
               } else {
                  var3.add(EnumChatFormatting.ITALIC + StatCollector.translateToLocal("item.dyed"));
               }
            }

            if (this.isTooltipPartShown(TooltipPart.LORE) && var15.getTagId("Lore") == 9) {
               NBTTagList var18 = var15.getTagList("Lore", 8);
               if (var18.tagCount() > 0) {
                  for (int var20 = 0; var20 < var18.tagCount(); var20++) {
                     var3.add(EnumChatFormatting.DARK_PURPLE + "" + EnumChatFormatting.ITALIC + var18.getStringTagAt(var20));
                  }
               }
            }
         }
      }

      if (this.isTooltipPartShown(TooltipPart.ATTRIBUTE_MODIFIERS)) {
         Multimap var16 = this.getAttributeModifiers();
         if (!var16.isEmpty() && CheatBreaker.getInstance().getGlobalSettings().field_134) {
            var3.add("");

            for (Entry var21 : (Iterable<Entry>)(Iterable)var16.entries()) {
               AttributeModifier var8 = (AttributeModifier)var21.getValue();
               double var9 = var8.getAmount();
               if (var8.getID() == Item.itemModifierUUID) {
                  var9 += (double)EnchantmentHelper.func_152377_a(this, EnumCreatureAttribute.UNDEFINED);
               }

               double var11;
               if (var8.getOperation() != 1 && var8.getOperation() != 2) {
                  var11 = var9;
               } else {
                  var11 = var9 * (double)100;
               }

               if (var9 > 0.0) {
                  var3.add(
                     EnumChatFormatting.BLUE
                        + StatCollector.translateToLocalFormatted(
                           "attribute.modifier.plus." + var8.getOperation(),
                           field_111284_a.format(var11),
                           StatCollector.translateToLocal("attribute.name." + (String)var21.getKey())
                        )
                  );
               } else if (var9 < 0.0) {
                  var11 *= (double)-1;
                  var3.add(
                     EnumChatFormatting.RED
                        + StatCollector.translateToLocalFormatted(
                           "attribute.modifier.take." + var8.getOperation(),
                           field_111284_a.format(var11),
                           StatCollector.translateToLocal("attribute.name." + (String)var21.getKey())
                        )
                  );
               }
            }
         }
      }

      if (this.isTooltipPartShown(TooltipPart.UNBREAKABLE) && this.hasTagCompound() && this.getTagCompound().getBoolean("Unbreakable")) {
         var3.add(EnumChatFormatting.BLUE + StatCollector.translateToLocal("item.unbreakable"));
      }

      if (this.isTooltipPartShown(TooltipPart.DURABILITY) && par2 && this.isItemDamaged()) {
         var3.add("Durability: " + (this.getMaxDurability() - this.getCurrentDurability()) + " / " + this.getMaxDurability());
      }

      return var3;
   }

   private boolean isTooltipPartShown(TooltipPart var1) {
      if (!this.hasTagCompound()) {
         return true;
      } else if (!this.getTagCompound().hasKey("hidden")) {
         return true;
      } else {
         NBTTagCompound var2 = this.getTagCompound().getCompoundTag("hidden");
         return !var2.hasKey(var1.name()) || var2.getByte(var1.name()) != 1;
      }
   }

   public boolean hasEffect() {
      return this.getItem().hasEffect(this);
   }

   public EnumRarity getRarity() {
      return this.getItem().getRarity(this);
   }

   public boolean isItemEnchantable() {
      return !this.getItem().isItemTool(this) ? false : !this.isItemEnchanted();
   }

   public void addEnchantment(Enchantment par1, int par2) {
      if (this.stackTagCompound == null) {
         this.setTagCompound(new NBTTagCompound());
      }

      if (!this.stackTagCompound.hasKey("ench", 9)) {
         this.stackTagCompound.setTag("ench", new NBTTagList());
      }

      NBTTagList var3 = this.stackTagCompound.getTagList("ench", 10);
      NBTTagCompound var4 = new NBTTagCompound();
      var4.setShort("id", (short)par1.effectId);
      var4.setShort("lvl", (short)((byte)par2));
      var3.appendTag(var4);
   }

   public boolean isItemEnchanted() {
      return this.stackTagCompound != null && this.stackTagCompound.hasKey("ench", 9);
   }

   public void setTagInfo(String par1, NBTBase par2) {
      if (this.stackTagCompound == null) {
         this.setTagCompound(new NBTTagCompound());
      }

      this.stackTagCompound.setTag(par1, par2);
   }

   public boolean canEditBlocks() {
      return this.getItem().method_472();
   }

   public boolean isOnItemFrame() {
      return this.itemFrame != null;
   }

   public void setItemFrame(EntityItemFrame par1) {
      this.itemFrame = par1;
   }

   public EntityItemFrame getItemFrame() {
      return this.itemFrame;
   }

   public int getRepairCost() {
      return this.hasTagCompound() && this.stackTagCompound.hasKey("RepairCost", 3) ? this.stackTagCompound.getInteger("RepairCost") : 0;
   }

   public void setRepairCost(int par1) {
      if (!this.hasTagCompound()) {
         this.stackTagCompound = new NBTTagCompound();
      }

      this.stackTagCompound.setInteger("RepairCost", par1);
   }

   public Multimap getAttributeModifiers() {
      Object var1;
      if (this.hasTagCompound() && this.stackTagCompound.hasKey("AttributeModifiers", 9)) {
         var1 = HashMultimap.create();
         NBTTagList var2 = this.stackTagCompound.getTagList("AttributeModifiers", 10);

         for (int var3 = 0; var3 < var2.tagCount(); var3++) {
            NBTTagCompound var4 = var2.getCompoundTagAt(var3);
            AttributeModifier var5 = SharedMonsterAttributes.readAttributeModifierFromNBT(var4);
            if (var5.getID().getLeastSignificantBits() != 0L && var5.getID().getMostSignificantBits() != 0L) {
               ((Multimap)var1).put(var4.getString("AttributeName"), var5);
            }
         }
      } else {
         var1 = this.getItem().getItemAttributeModifiers();
      }

      return (Multimap)var1;
   }

   public void setItem(Item var1) {
      this.theItem = var1;
   }

   public IChatComponent func_151000_E() {
      IChatComponent var1 = new ChatComponentText("[").appendText(this.getDisplayName()).appendText("]");
      if (this.theItem != null) {
         NBTTagCompound var2 = new NBTTagCompound();
         this.writeToNBT(var2);
         var1.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new ChatComponentText(var2.toString())));
         var1.getChatStyle().setColor(this.getRarity().rarityColor);
      }

      return var1;
   }
}
