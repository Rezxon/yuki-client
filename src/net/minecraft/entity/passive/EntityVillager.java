package net.minecraft.entity.passive;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.INpc;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIFollowGolem;
import net.minecraft.entity.ai.EntityAILookAtTradePlayer;
import net.minecraft.entity.ai.EntityAIMoveIndoors;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAIPlay;
import net.minecraft.entity.ai.EntityAIRestrictOpenDoor;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITradePlayer;
import net.minecraft.entity.ai.EntityAIVillagerMate;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Tuple;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class EntityVillager extends EntityAgeable implements INpc, IMerchant {
   private int randomTickDivider;
   private boolean isMating;
   private boolean isPlaying;
   public Village villageObj;
   private EntityPlayer buyingPlayer;
   private MerchantRecipeList buyingList;
   private int timeUntilReset;
   private boolean needsInitilization;
   private int wealth;
   private String lastBuyingPlayer;
   private boolean isLookingForHome;
   private float field_82191_bN;
   private static final Map villagersSellingList = new HashMap();
   private static final Map blacksmithSellingList = new HashMap();

   public EntityVillager(World par1) {
      this(par1, 0);
   }

   public EntityVillager(World par1, int par2) {
      super(par1);
      this.setProfession(par2);
      this.setSize(2.8148148F * 0.2131579F, 0.24637681F * 7.305882F);
      this.getNavigator().setBreakDoors(true);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIAvoidEntity(this, EntityZombie.class, (float)8, 0.2808510495829557 * 2.1363637F, 0.4441558530950331 * 1.3508772F));
      this.tasks.addTask(1, new EntityAITradePlayer(this));
      this.tasks.addTask(1, new EntityAILookAtTradePlayer(this));
      this.tasks.addTask(2, new EntityAIMoveIndoors(this));
      this.tasks.addTask(3, new EntityAIRestrictOpenDoor(this));
      this.tasks.addTask(4, new EntityAIOpenDoor(this, true));
      this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 0.7538461745843384 * 0.79591835F));
      this.tasks.addTask(6, new EntityAIVillagerMate(this));
      this.tasks.addTask(7, new EntityAIFollowGolem(this));
      this.tasks.addTask(8, new EntityAIPlay(this, 0.14222222222222222 * 2.25));
      this.tasks.addTask(9, new EntityAIWatchClosest2(this, EntityPlayer.class, (float)3, 1.0F));
      this.tasks.addTask(9, new EntityAIWatchClosest2(this, EntityVillager.class, (float)5, 0.011724138F * 1.7058823F));
      this.tasks.addTask(9, new EntityAIWander(this, 0.25531915F * 2.350000005836288));
      this.tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, (float)8));
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5492958F * 0.9102563963447412);
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void updateAITick() {
      if (--this.randomTickDivider <= 0) {
         this.worldObj
            .villageCollectionObj
            .addVillagerPosition(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ));
         this.randomTickDivider = 70 + this.rand.nextInt(50);
         this.villageObj = this.worldObj
            .villageCollectionObj
            .findNearestVillage(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ), 32);
         if (this.villageObj == null) {
            this.detachHome();
         } else {
            ChunkCoordinates var1 = this.villageObj.getCenter();
            this.setHomeArea(var1.posX, var1.posY, var1.posZ, (int)((float)this.villageObj.getVillageRadius() * 0.5769231F * 1.0400001F));
            if (this.isLookingForHome) {
               this.isLookingForHome = false;
               this.villageObj.setDefaultPlayerReputation(5);
            }
         }
      }

      if (!this.isTrading() && this.timeUntilReset > 0) {
         this.timeUntilReset--;
         if (this.timeUntilReset <= 0) {
            if (this.needsInitilization) {
               if (this.buyingList.size() > 1) {
                  for (MerchantRecipe var2 : (Iterable<MerchantRecipe>)(Iterable)this.buyingList) {
                     if (var2.isRecipeDisabled()) {
                        var2.func_82783_a(this.rand.nextInt(6) + this.rand.nextInt(6) + 2);
                     }
                  }
               }

               this.addDefaultEquipmentAndRecipies(1);
               this.needsInitilization = false;
               if (this.villageObj != null && this.lastBuyingPlayer != null) {
                  this.worldObj.setEntityState(this, (byte)14);
                  this.villageObj.setReputationForPlayer(this.lastBuyingPlayer, 1);
               }
            }

            this.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 0));
         }
      }

      super.updateAITick();
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      boolean var3 = var2 != null && var2.getItem() == Items.spawn_egg;
      if (!var3 && this.isEntityAlive() && !this.isTrading() && !this.l_()) {
         if (!this.worldObj.isRemote) {
            this.a_(par1);
            par1.displayGUIMerchant(this, this.getCustomNameTag());
         }

         return true;
      } else {
         return super.interact(par1);
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("Profession", this.getProfession());
      tagCompound.setInteger("Riches", this.wealth);
      if (this.buyingList != null) {
         tagCompound.setTag("Offers", this.buyingList.getRecipiesAsTags());
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setProfession(tagCompund.getInteger("Profession"));
      this.wealth = tagCompund.getInteger("Riches");
      if (tagCompund.hasKey("Offers", 10)) {
         NBTTagCompound var2 = tagCompund.getCompoundTag("Offers");
         this.buyingList = new MerchantRecipeList(var2);
      }
   }

   @Override
   public boolean canDespawn() {
      return false;
   }

   @Override
   public String getLivingSound() {
      return this.isTrading() ? "mob.villager.haggle" : "mob.villager.idle";
   }

   @Override
   public String getHurtSound() {
      return "mob.villager.hit";
   }

   @Override
   public String getDeathSound() {
      return "mob.villager.death";
   }

   public void setProfession(int par1) {
      this.dataWatcher.updateObject(16, par1);
   }

   public int getProfession() {
      return this.dataWatcher.getWatchableObjectInt(16);
   }

   public boolean isMating() {
      return this.isMating;
   }

   public void setMating(boolean par1) {
      this.isMating = par1;
   }

   public void setPlaying(boolean par1) {
      this.isPlaying = par1;
   }

   public boolean isPlaying() {
      return this.isPlaying;
   }

   @Override
   public void setRevengeTarget(EntityLivingBase par1) {
      super.setRevengeTarget(par1);
      if (this.villageObj != null && par1 != null) {
         this.villageObj.addOrRenewAgressor(par1);
         if (par1 instanceof EntityPlayer) {
            byte var2 = -1;
            if (this.l_()) {
               var2 = -3;
            }

            this.villageObj.setReputationForPlayer(par1.getCommandSenderName(), var2);
            if (this.isEntityAlive()) {
               this.worldObj.setEntityState(this, (byte)13);
            }
         }
      }
   }

   @Override
   public void onDeath(DamageSource par1) {
      if (this.villageObj != null) {
         Entity var2 = par1.getEntity();
         if (var2 != null) {
            if (var2 instanceof EntityPlayer) {
               this.villageObj.setReputationForPlayer(var2.getCommandSenderName(), -2);
            } else if (var2 instanceof IMob) {
               this.villageObj.endMatingSeason();
            }
         } else if (var2 == null) {
            EntityPlayer var3 = this.worldObj.getClosestPlayerToEntity(this, (double)16);
            if (var3 != null) {
               this.villageObj.endMatingSeason();
            }
         }
      }

      super.onDeath(par1);
   }

   @Override
   public void a_(EntityPlayer var1) {
      this.buyingPlayer = var1;
   }

   @Override
   public EntityPlayer getCustomer() {
      return this.buyingPlayer;
   }

   public boolean isTrading() {
      return this.buyingPlayer != null;
   }

   @Override
   public void useRecipe(MerchantRecipe par1) {
      par1.incrementToolUses();
      this.livingSoundTime = -this.getTalkInterval();
      this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
      if (par1.hasSameIDsAs((MerchantRecipe)this.buyingList.get(this.buyingList.size() - 1))) {
         this.timeUntilReset = 40;
         this.needsInitilization = true;
         if (this.buyingPlayer != null) {
            this.lastBuyingPlayer = this.buyingPlayer.getCommandSenderName();
         } else {
            this.lastBuyingPlayer = null;
         }
      }

      if (par1.getItemToBuy().getItem() == Items.emerald) {
         this.wealth = this.wealth + par1.getItemToBuy().stackSize;
      }
   }

   @Override
   public void verifySellingItem(ItemStack var1) {
      if (!this.worldObj.isRemote && this.livingSoundTime > -this.getTalkInterval() + 20) {
         this.livingSoundTime = -this.getTalkInterval();
         if (var1 != null) {
            this.playSound("mob.villager.yes", this.getSoundVolume(), this.getSoundPitch());
         } else {
            this.playSound("mob.villager.no", this.getSoundVolume(), this.getSoundPitch());
         }
      }
   }

   @Override
   public MerchantRecipeList getRecipes(EntityPlayer par1) {
      if (this.buyingList == null) {
         this.addDefaultEquipmentAndRecipies(1);
      }

      return this.buyingList;
   }

   private float adjustProbability(float par1) {
      float var2 = par1 + this.field_82191_bN;
      return var2 > 0.5538461F * 1.625F ? 1.8125F * 0.49655172F - (var2 - 0.6086956F * 1.4785714F) : var2;
   }

   private void addDefaultEquipmentAndRecipies(int par1) {
      if (this.buyingList != null) {
         this.field_82191_bN = MathHelper.sqrt_float((float)this.buyingList.size()) * 1.5250001F * 0.13114753F;
      } else {
         this.field_82191_bN = 0.0F;
      }

      MerchantRecipeList var2 = new MerchantRecipeList();
      switch (this.getProfession()) {
         case 0:
            func_146091_a(var2, Items.wheat, this.rand, this.adjustProbability(6.6363635F * 0.13561644F));
            func_146091_a(var2, Item.getItemFromBlock(Blocks.wool), this.rand, this.adjustProbability(0.11111111F * 4.5F));
            func_146091_a(var2, Items.item25, this.rand, this.adjustProbability(0.77586204F * 0.64444447F));
            func_146091_a(var2, Items.cooked_fish, this.rand, this.adjustProbability(0.855814F * 0.4673913F));
            func_146089_b(var2, Items.bread, this.rand, this.adjustProbability(0.7112903F * 1.2653061F));
            func_146089_b(var2, Items.melon, this.rand, this.adjustProbability(0.71428573F * 0.42000002F));
            func_146089_b(var2, Items.apple, this.rand, this.adjustProbability(0.18095239F * 1.6578947F));
            func_146089_b(var2, Items.cookie, this.rand, this.adjustProbability(0.90909094F * 0.33F));
            func_146089_b(var2, Items.shears, this.rand, this.adjustProbability(0.16F * 1.8750001F));
            func_146089_b(var2, Items.flint_and_steel, this.rand, this.adjustProbability(0.3F * 1.0F));
            func_146089_b(var2, Items.item26, this.rand, this.adjustProbability(12.300001F * 0.024390243F));
            func_146089_b(var2, Items.arrow, this.rand, this.adjustProbability(0.6388889F * 0.7826087F));
            if (this.rand.nextFloat() < this.adjustProbability(0.510989F * 0.97849464F)) {
               var2.add(
                  new MerchantRecipe(new ItemStack(Blocks.gravel, 10), new ItemStack(Items.emerald), new ItemStack(Items.flint, 4 + this.rand.nextInt(2), 0))
               );
            }
            break;
         case 1:
            func_146091_a(var2, Items.paper, this.rand, this.adjustProbability(0.23414634F * 3.4166667F));
            func_146091_a(var2, Items.book, this.rand, this.adjustProbability(3.2142856F * 0.2488889F));
            func_146091_a(var2, Items.written_book, this.rand, this.adjustProbability(0.03846154F * 7.8F));
            func_146089_b(var2, Item.getItemFromBlock(Blocks.bookshelf), this.rand, this.adjustProbability(1.0689656F * 0.7483871F));
            func_146089_b(var2, Item.getItemFromBlock(Blocks.glass), this.rand, this.adjustProbability(1.0340909F * 0.1934066F));
            func_146089_b(var2, Items.compass, this.rand, this.adjustProbability(0.6136364F * 0.32592592F));
            func_146089_b(var2, Items.clock, this.rand, this.adjustProbability(0.12162162F * 1.6444445F));
            if (this.rand.nextFloat() < this.adjustProbability(0.4915254F * 0.1424138F)) {
               Enchantment var9 = Enchantment.enchantmentsBookList[this.rand.nextInt(Enchantment.enchantmentsBookList.length)];
               int var11 = MathHelper.getRandomIntegerInRange(this.rand, var9.getMinLevel(), var9.getMaxLevel());
               ItemStack var12 = Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(var9, var11));
               int var8 = 2 + this.rand.nextInt(5 + var11 * 10) + 3 * var11;
               var2.add(new MerchantRecipe(new ItemStack(Items.book), new ItemStack(Items.emerald, var8), var12));
            }
            break;
         case 2:
            func_146089_b(var2, Items.ender_eye, this.rand, this.adjustProbability(3.3333333F * 0.09F));
            func_146089_b(var2, Items.experience_bottle, this.rand, this.adjustProbability(0.3882353F * 0.5151515F));
            func_146089_b(var2, Items.redstone, this.rand, this.adjustProbability(0.42666668F * 0.9375F));
            func_146089_b(var2, Item.getItemFromBlock(Blocks.glowstone), this.rand, this.adjustProbability(0.2875F * 1.0434784F));
            Item[] var4 = new Item[]{
               Items.iron_sword, Items.diamond_sword, Items.itemArmor9, Items.itemArmor13, Items.iron_axe, Items.item9, Items.iron_pickaxe, Items.item8
            };

            for (Item var7 : var4) {
               if (this.rand.nextFloat() < this.adjustProbability(0.68115944F * 0.07340425F)) {
                  var2.add(
                     new MerchantRecipe(
                        new ItemStack(var7, 1, 0),
                        new ItemStack(Items.emerald, 2 + this.rand.nextInt(3), 0),
                        EnchantmentHelper.addRandomEnchantment(this.rand, new ItemStack(var7, 1, 0), 5 + this.rand.nextInt(15))
                     )
                  );
               }
            }
            break;
         case 3:
            func_146091_a(var2, Items.coal, this.rand, this.adjustProbability(0.29473683F * 2.375F));
            func_146091_a(var2, Items.iron_ingot, this.rand, this.adjustProbability(0.3425926F * 1.4594594F));
            func_146091_a(var2, Items.gold_ingot, this.rand, this.adjustProbability(0.36875F * 1.3559322F));
            func_146091_a(var2, Items.diamond, this.rand, this.adjustProbability(0.76086956F * 0.6571429F));
            func_146089_b(var2, Items.iron_sword, this.rand, this.adjustProbability(4.0526314F * 0.12337663F));
            func_146089_b(var2, Items.diamond_sword, this.rand, this.adjustProbability(6.0F * 0.083333336F));
            func_146089_b(var2, Items.iron_axe, this.rand, this.adjustProbability(1.0246913F * 0.2927711F));
            func_146089_b(var2, Items.item9, this.rand, this.adjustProbability(0.07954545F * 3.7714288F));
            func_146089_b(var2, Items.iron_pickaxe, this.rand, this.adjustProbability(0.6707317F * 0.74545455F));
            func_146089_b(var2, Items.item8, this.rand, this.adjustProbability(0.8088235F * 0.6181818F));
            func_146089_b(var2, Items.iron_shovel, this.rand, this.adjustProbability(0.020689655F * 9.666667F));
            func_146089_b(var2, Items.item7, this.rand, this.adjustProbability(1.0208334F * 0.19591837F));
            func_146089_b(var2, Items.item14, this.rand, this.adjustProbability(0.68292683F * 0.29285714F));
            func_146089_b(var2, Items.item15, this.rand, this.adjustProbability(0.30864197F * 0.648F));
            func_146089_b(var2, Items.itemArmor11, this.rand, this.adjustProbability(4.7647057F * 0.041975312F));
            func_146089_b(var2, Items.diamond_boots, this.rand, this.adjustProbability(3.642857F * 0.05490196F));
            func_146089_b(var2, Items.itemArmor8, this.rand, this.adjustProbability(0.925F * 0.21621622F));
            func_146089_b(var2, Items.itemArmor12, this.rand, this.adjustProbability(0.035714287F * 5.6F));
            func_146089_b(var2, Items.itemArmor9, this.rand, this.adjustProbability(0.2101695F * 0.9516129F));
            func_146089_b(var2, Items.itemArmor13, this.rand, this.adjustProbability(0.98214287F * 0.20363636F));
            func_146089_b(var2, Items.itemArmor10, this.rand, this.adjustProbability(2.967742F * 0.067391306F));
            func_146089_b(var2, Items.itemArmor14, this.rand, this.adjustProbability(0.11168831F * 1.7906977F));
            func_146089_b(var2, Items.itemArmor7, this.rand, this.adjustProbability(1.75F * 0.057142857F));
            func_146089_b(var2, Items.itemArmor4, this.rand, this.adjustProbability(0.10909091F * 0.9166667F));
            func_146089_b(var2, Items.itemArmor5, this.rand, this.adjustProbability(0.8636364F * 0.11578947F));
            func_146089_b(var2, Items.itemArmor6, this.rand, this.adjustProbability(1.7058823F * 0.05862069F));
            break;
         case 4:
            func_146091_a(var2, Items.coal, this.rand, this.adjustProbability(0.16770834F * 4.173913F));
            func_146091_a(var2, Items.item17, this.rand, this.adjustProbability(1.0735294F * 0.46575344F));
            func_146091_a(var2, Items.item23, this.rand, this.adjustProbability(0.27906978F * 1.7916666F));
            func_146089_b(var2, Items.saddle, this.rand, this.adjustProbability(1.4545455F * 0.06875F));
            func_146089_b(var2, Items.itemArmor2, this.rand, this.adjustProbability(0.22987014F * 1.3050847F));
            func_146089_b(var2, Items.leather_boots, this.rand, this.adjustProbability(0.10588236F * 2.8333333F));
            func_146089_b(var2, Items.itemArmor, this.rand, this.adjustProbability(0.36363637F * 0.825F));
            func_146089_b(var2, Items.itemArmor3, this.rand, this.adjustProbability(0.112676054F * 2.6625001F));
            func_146089_b(var2, Items.item18, this.rand, this.adjustProbability(0.18F * 1.6666666F));
            func_146089_b(var2, Items.item24, this.rand, this.adjustProbability(1.0769231F * 0.27857143F));
      }

      if (var2.isEmpty()) {
         func_146091_a(var2, Items.gold_ingot, this.rand, 1.0F);
      }

      Collections.shuffle(var2);
      if (this.buyingList == null) {
         this.buyingList = new MerchantRecipeList();
      }

      for (int var10 = 0; var10 < par1 && var10 < var2.size(); var10++) {
         this.buyingList.addToListWithCheck((MerchantRecipe)var2.get(var10));
      }
   }

   @Override
   public void setRecipes(MerchantRecipeList par1) {
   }

   private static void func_146091_a(MerchantRecipeList par1, Item par2, Random par3, float par4) {
      if (par3.nextFloat() < par4) {
         par1.add(new MerchantRecipe(func_146088_a(par2, par3), Items.emerald));
      }
   }

   private static ItemStack func_146088_a(Item par1, Random par2) {
      return new ItemStack(par1, func_146092_b(par1, par2), 0);
   }

   private static int func_146092_b(Item par1, Random par2) {
      Tuple var2 = (Tuple)villagersSellingList.get(par1);
      return var2 == null
         ? 1
         : (
            (Integer)var2.getFirst() >= (Integer)var2.getSecond()
               ? (Integer)var2.getFirst()
               : (Integer)var2.getFirst() + par2.nextInt((Integer)var2.getSecond() - (Integer)var2.getFirst())
         );
   }

   private static void func_146089_b(MerchantRecipeList par1, Item par2, Random par3, float par4) {
      if (par3.nextFloat() < par4) {
         int var4 = func_146090_c(par2, par3);
         ItemStack var5;
         ItemStack var6;
         if (var4 < 0) {
            var5 = new ItemStack(Items.emerald, 1, 0);
            var6 = new ItemStack(par2, -var4, 0);
         } else {
            var5 = new ItemStack(Items.emerald, var4, 0);
            var6 = new ItemStack(par2, 1, 0);
         }

         par1.add(new MerchantRecipe(var5, var6));
      }
   }

   private static int func_146090_c(Item par1, Random par2) {
      Tuple var2 = (Tuple)blacksmithSellingList.get(par1);
      return var2 == null
         ? 1
         : (
            (Integer)var2.getFirst() >= (Integer)var2.getSecond()
               ? (Integer)var2.getFirst()
               : (Integer)var2.getFirst() + par2.nextInt((Integer)var2.getSecond() - (Integer)var2.getFirst())
         );
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 12) {
         this.generateRandomParticles("heart");
      } else if (par1 == 13) {
         this.generateRandomParticles("angryVillager");
      } else if (par1 == 14) {
         this.generateRandomParticles("happyVillager");
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   private void generateRandomParticles(String par1) {
      for (int var2 = 0; var2 < 5; var2++) {
         double var3 = this.rand.nextGaussian() * 0.004262295281877453 * 4.6923075F;
         double var5 = this.rand.nextGaussian() * 1.8367347F * 0.010888889134077383;
         double var7 = this.rand.nextGaussian() * 0.005050505001853163 * 3.96F;
         this.worldObj
            .spawnParticle(
               par1,
               this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
               this.posY + 1.0 + (double)(this.rand.nextFloat() * this.height),
               this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
               var3,
               var5,
               var7
            );
      }
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      par1 = super.onSpawnWithEgg(par1);
      this.setProfession(this.worldObj.rand.nextInt(5));
      return par1;
   }

   public void setLookingForHome() {
      this.isLookingForHome = true;
   }

   public EntityVillager createChild(EntityAgeable par1) {
      EntityVillager var2 = new EntityVillager(this.worldObj);
      var2.onSpawnWithEgg((IEntityLivingData)null);
      return var2;
   }

   @Override
   public boolean allowLeashing() {
      return false;
   }

   static {
      villagersSellingList.put(Items.coal, new Tuple(16, 24));
      villagersSellingList.put(Items.iron_ingot, new Tuple(8, 10));
      villagersSellingList.put(Items.gold_ingot, new Tuple(8, 10));
      villagersSellingList.put(Items.diamond, new Tuple(4, 6));
      villagersSellingList.put(Items.paper, new Tuple(24, 36));
      villagersSellingList.put(Items.book, new Tuple(11, 13));
      villagersSellingList.put(Items.written_book, new Tuple(1, 1));
      villagersSellingList.put(Items.ender_pearl, new Tuple(3, 4));
      villagersSellingList.put(Items.ender_eye, new Tuple(2, 3));
      villagersSellingList.put(Items.item17, new Tuple(14, 18));
      villagersSellingList.put(Items.item23, new Tuple(14, 18));
      villagersSellingList.put(Items.item25, new Tuple(14, 18));
      villagersSellingList.put(Items.cooked_fish, new Tuple(9, 13));
      villagersSellingList.put(Items.wheat_seeds, new Tuple(34, 48));
      villagersSellingList.put(Items.item22, new Tuple(30, 38));
      villagersSellingList.put(Items.item21, new Tuple(30, 38));
      villagersSellingList.put(Items.wheat, new Tuple(18, 22));
      villagersSellingList.put(Item.getItemFromBlock(Blocks.wool), new Tuple(14, 22));
      villagersSellingList.put(Items.rotten_flesh, new Tuple(36, 64));
      blacksmithSellingList.put(Items.flint_and_steel, new Tuple(3, 4));
      blacksmithSellingList.put(Items.shears, new Tuple(3, 4));
      blacksmithSellingList.put(Items.iron_sword, new Tuple(7, 11));
      blacksmithSellingList.put(Items.diamond_sword, new Tuple(12, 14));
      blacksmithSellingList.put(Items.iron_axe, new Tuple(6, 8));
      blacksmithSellingList.put(Items.item9, new Tuple(9, 12));
      blacksmithSellingList.put(Items.iron_pickaxe, new Tuple(7, 9));
      blacksmithSellingList.put(Items.item8, new Tuple(10, 12));
      blacksmithSellingList.put(Items.iron_shovel, new Tuple(4, 6));
      blacksmithSellingList.put(Items.item7, new Tuple(7, 8));
      blacksmithSellingList.put(Items.item14, new Tuple(4, 6));
      blacksmithSellingList.put(Items.item15, new Tuple(7, 8));
      blacksmithSellingList.put(Items.itemArmor11, new Tuple(4, 6));
      blacksmithSellingList.put(Items.diamond_boots, new Tuple(7, 8));
      blacksmithSellingList.put(Items.itemArmor8, new Tuple(4, 6));
      blacksmithSellingList.put(Items.itemArmor12, new Tuple(7, 8));
      blacksmithSellingList.put(Items.itemArmor9, new Tuple(10, 14));
      blacksmithSellingList.put(Items.itemArmor13, new Tuple(16, 19));
      blacksmithSellingList.put(Items.itemArmor10, new Tuple(8, 10));
      blacksmithSellingList.put(Items.itemArmor14, new Tuple(11, 14));
      blacksmithSellingList.put(Items.itemArmor7, new Tuple(5, 7));
      blacksmithSellingList.put(Items.itemArmor4, new Tuple(5, 7));
      blacksmithSellingList.put(Items.itemArmor5, new Tuple(11, 15));
      blacksmithSellingList.put(Items.itemArmor6, new Tuple(9, 11));
      blacksmithSellingList.put(Items.bread, new Tuple(-4, -2));
      blacksmithSellingList.put(Items.melon, new Tuple(-8, -4));
      blacksmithSellingList.put(Items.apple, new Tuple(-8, -4));
      blacksmithSellingList.put(Items.cookie, new Tuple(-10, -7));
      blacksmithSellingList.put(Item.getItemFromBlock(Blocks.glass), new Tuple(-5, -3));
      blacksmithSellingList.put(Item.getItemFromBlock(Blocks.bookshelf), new Tuple(3, 4));
      blacksmithSellingList.put(Items.itemArmor2, new Tuple(4, 5));
      blacksmithSellingList.put(Items.leather_boots, new Tuple(2, 4));
      blacksmithSellingList.put(Items.itemArmor, new Tuple(2, 4));
      blacksmithSellingList.put(Items.itemArmor3, new Tuple(2, 4));
      blacksmithSellingList.put(Items.saddle, new Tuple(6, 8));
      blacksmithSellingList.put(Items.experience_bottle, new Tuple(-4, -1));
      blacksmithSellingList.put(Items.redstone, new Tuple(-4, -1));
      blacksmithSellingList.put(Items.compass, new Tuple(10, 12));
      blacksmithSellingList.put(Items.clock, new Tuple(10, 12));
      blacksmithSellingList.put(Item.getItemFromBlock(Blocks.glowstone), new Tuple(-3, -1));
      blacksmithSellingList.put(Items.item18, new Tuple(-7, -5));
      blacksmithSellingList.put(Items.item24, new Tuple(-7, -5));
      blacksmithSellingList.put(Items.item26, new Tuple(-8, -6));
      blacksmithSellingList.put(Items.ender_eye, new Tuple(7, 11));
      blacksmithSellingList.put(Items.arrow, new Tuple(-12, -8));
   }
}
