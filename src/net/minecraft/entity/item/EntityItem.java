package net.minecraft.entity.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityItem extends Entity {
   private static final Logger logger = LogManager.getLogger();
   public int age;
   public int delayBeforeCanPickup;
   private int health = 5;
   private String field_145801_f;
   private String field_145802_g;
   public float hoverStart;

   public EntityItem(World par1, double par2, double par3, double par4) {
      super(par1);
      this.hoverStart = (float)(Math.random() * 1.1111112F * 2.82743325340829 * (double)2);
      this.setSize(1.3571429F * 0.18421052F, 2.15625F * 0.11594203F);
      this.yOffset = this.height / 2.0F;
      this.setPosition(par2, par3, par4);
      this.rotationYaw = (float)(Math.random() * (double)360);
      this.motionX = (double)((float)(Math.random() * 0.12266667083422352 * 1.6304348F - 0.2999999955296518 * 0.33333334F));
      this.motionY = 4.611111F * 0.043373494123855334;
      this.motionZ = (double)((float)(Math.random() * 4.1578946F * 0.048101267991224966 - 0.44329897F * 0.2255814004300607));
   }

   public EntityItem(World par1, double par2, double par3, double par4, ItemStack par5) {
      this(par1, par2, par3, par4);
      this.setEntityItemStack(par5);
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   public EntityItem(World par1) {
      super(par1);
      this.hoverStart = (float)(Math.random() * Math.PI * 1.0 * (double)2);
      this.setSize(0.29166666F * 0.85714287F, 3.12F * 0.08012821F);
      this.yOffset = this.height / 2.0F;
   }

   @Override
   public void entityInit() {
      this.getDataWatcher().addObjectByDataType(10, 5);
   }

   @Override
   public void x_() {
      if (this.getEntityItem() == null) {
         this.setDead();
      } else {
         super.x_();
         if (this.delayBeforeCanPickup > 0) {
            this.delayBeforeCanPickup--;
         }

         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.015609755748655738 * 2.5625;
         this.noClip = this.pushOutOfBlocks(this.posX, (this.boundingBox.minY + this.boundingBox.maxY) / (double)2, this.posZ);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         boolean var1 = (int)this.prevPosX != (int)this.posX || (int)this.prevPosY != (int)this.posY || (int)this.prevPosZ != (int)this.posZ;
         if (var1 || this.ticksExisted % 25 == 0) {
            if (this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)).getMaterial()
               == Material.lava) {
               this.motionY = 0.017391304606976715 * 11.5;
               this.motionX = (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.0625F * 3.2F);
               this.motionZ = (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.3529412F * 0.56666666F);
               this.playSound("random.fizz", 1.1267606F * 0.355F, 2.0F + this.rand.nextFloat() * 0.115068495F * 3.4761906F);
            }

            if (!this.worldObj.isRemote) {
               this.searchForOtherItemsNearby();
            }
         }

         float var2 = 3.811111F * 0.25714287F;
         if (this.onGround) {
            var2 = this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness
               * 0.33333334F
               * 2.94F;
         }

         this.motionX *= (double)var2;
         this.motionY *= 1.65666675063353 * 0.5915493F;
         this.motionZ *= (double)var2;
         if (this.onGround) {
            this.motionY *= 1.2619047F * -0.39622642935362146;
         }

         this.age++;
         if (!this.worldObj.isRemote && this.age >= 6000) {
            this.setDead();
         }
      }
   }

   private void searchForOtherItemsNearby() {
      for (EntityItem var2 : (Iterable<EntityItem>)(Iterable)this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.boundingBox.expand(1.0 * 0.5, 0.0, 0.7702702380080059 * 0.64912283F))) {
         this.combineItems(var2);
      }
   }

   public boolean combineItems(EntityItem par1) {
      if (par1 == this) {
         return false;
      } else if (par1.isEntityAlive() && this.isEntityAlive()) {
         ItemStack var2 = this.getEntityItem();
         ItemStack var3 = par1.getEntityItem();
         if (var3.getItem() != var2.getItem()) {
            return false;
         } else if (var3.hasTagCompound() ^ var2.hasTagCompound()) {
            return false;
         } else if (var3.hasTagCompound() && !var3.getTagCompound().equals(var2.getTagCompound())) {
            return false;
         } else if (var3.getItem() == null) {
            return false;
         } else if (var3.getItem().getHasSubtypes() && var3.getMetadata() != var2.getMetadata()) {
            return false;
         } else if (var3.stackSize < var2.stackSize) {
            return par1.combineItems(this);
         } else if (var3.stackSize + var2.stackSize > var3.getMaxStackSize()) {
            return false;
         } else {
            var3.stackSize = var3.stackSize + var2.stackSize;
            par1.delayBeforeCanPickup = Math.max(par1.delayBeforeCanPickup, this.delayBeforeCanPickup);
            par1.age = Math.min(par1.age, this.age);
            par1.setEntityItemStack(var3);
            this.setDead();
            return true;
         }
      } else {
         return false;
      }
   }

   public void setAgeToCreativeDespawnTime() {
      this.age = 4800;
   }

   @Override
   public boolean handleWaterMovement() {
      return this.worldObj.handleMaterialAcceleration(this.boundingBox, Material.water, this);
   }

   @Override
   public void dealFireDamage(int amount) {
      this.attackEntityFrom(DamageSource.inFire, (float)amount);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (this.getEntityItem() != null && this.getEntityItem().getItem() == Items.nether_star && source.isExplosion()) {
         return false;
      } else {
         this.setBeenAttacked();
         this.health = (int)((float)this.health - amount);
         if (this.health <= 0) {
            this.setDead();
         }

         return false;
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setShort("Health", (short)((byte)this.health));
      tagCompound.setShort("Age", (short)this.age);
      if (this.getThrower() != null) {
         tagCompound.setString("Thrower", this.field_145801_f);
      }

      if (this.getOwner() != null) {
         tagCompound.setString("Owner", this.field_145802_g);
      }

      if (this.getEntityItem() != null) {
         tagCompound.setTag("Item", this.getEntityItem().writeToNBT(new NBTTagCompound()));
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.health = tagCompund.getShort("Health") & 255;
      this.age = tagCompund.getShort("Age");
      if (tagCompund.hasKey("Owner")) {
         this.field_145802_g = tagCompund.getString("Owner");
      }

      if (tagCompund.hasKey("Thrower")) {
         this.field_145801_f = tagCompund.getString("Thrower");
      }

      NBTTagCompound var2 = tagCompund.getCompoundTag("Item");
      this.setEntityItemStack(ItemStack.loadItemStackFromNBT(var2));
      if (this.getEntityItem() == null) {
         this.setDead();
      }
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityIn) {
      if (!this.worldObj.isRemote) {
         ItemStack var2 = this.getEntityItem();
         int var3 = var2.stackSize;
         if (this.delayBeforeCanPickup == 0
            && (this.field_145802_g == null || 6000 - this.age <= 200 || this.field_145802_g.equals(entityIn.getCommandSenderName()))
            && entityIn.inventory.addItemStackToInventory(var2)) {
            if (var2.getItem() == Item.getItemFromBlock(Blocks.log)) {
               entityIn.triggerAchievement(AchievementList.mineWood);
            }

            if (var2.getItem() == Item.getItemFromBlock(Blocks.log2)) {
               entityIn.triggerAchievement(AchievementList.mineWood);
            }

            if (var2.getItem() == Items.leather) {
               entityIn.triggerAchievement(AchievementList.killCow);
            }

            if (var2.getItem() == Items.diamond) {
               entityIn.triggerAchievement(AchievementList.diamonds);
            }

            if (var2.getItem() == Items.blaze_rod) {
               entityIn.triggerAchievement(AchievementList.blazeRod);
            }

            if (var2.getItem() == Items.diamond && this.getThrower() != null) {
               EntityPlayer var4 = this.worldObj.getPlayerEntityByName(this.getThrower());
               if (var4 != null && var4 != entityIn) {
                  var4.triggerAchievement(AchievementList.field_150966_x);
               }
            }

            this.worldObj
               .playSoundAtEntity(
                  entityIn, "random.pop", 0.45454547F * 0.44F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.1388889F * 5.0399995F + 1.0F) * 2.0F
               );
            entityIn.onItemPickup(this, var3);
            if (var2.stackSize <= 0) {
               this.setDead();
            }
         }
      }
   }

   @Override
   public String getCommandSenderName() {
      return StatCollector.translateToLocal("item." + this.getEntityItem().getUnlocalizedName());
   }

   @Override
   public boolean r_() {
      return false;
   }

   @Override
   public void travelToDimension(int dimensionId) {
      super.travelToDimension(dimensionId);
      if (!this.worldObj.isRemote) {
         this.searchForOtherItemsNearby();
      }
   }

   public ItemStack getEntityItem() {
      ItemStack var1 = this.getDataWatcher().getWatchableObjectItemStack(10);
      return var1 == null ? new ItemStack(Blocks.stone) : var1;
   }

   public void setEntityItemStack(ItemStack par1) {
      this.getDataWatcher().updateObject(10, par1);
      this.getDataWatcher().setObjectWatched(10);
   }

   public String getOwner() {
      return this.field_145802_g;
   }

   public void setOwner(String var1) {
      this.field_145802_g = var1;
   }

   public String getThrower() {
      return this.field_145801_f;
   }

   public void setThrower(String var1) {
      this.field_145801_f = var1;
   }
}
