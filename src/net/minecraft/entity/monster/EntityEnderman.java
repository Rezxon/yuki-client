package net.minecraft.entity.monster;

import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEnderman extends EntityMob {
   private static final UUID attackingSpeedBoostModifierUUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
   private static final AttributeModifier attackingSpeedBoostModifier = new AttributeModifier(
         attackingSpeedBoostModifierUUID, "Attacking speed boost", 2.1627907150819414 * 2.8666666F, 0
      )
      .setSaved(false);
   private static boolean[] carriableBlocks = new boolean[256];
   private int teleportDelay;
   private int stareTimer;
   private Entity lastEntityToAttack;
   private boolean isAggressive;

   public EntityEnderman(World par1) {
      super(par1);
      this.setSize(0.4029851F * 1.4888889F, 0.84583336F * 3.4285715F);
      this.stepHeight = 1.0F;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)40);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1.862069F * 0.16111111360077007);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)7);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
      this.dataWatcher.addObject(17, new Byte((byte)0));
      this.dataWatcher.addObject(18, new Byte((byte)0));
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setShort("carried", (short)Block.getIdFromBlock(this.getCarriedBlock()));
      tagCompound.setShort("carriedData", (short)this.getCarryingData());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setCarriedBlock(Block.getBlockById(tagCompund.getShort("carried")));
      this.setCarryingData(tagCompund.getShort("carriedData"));
   }

   @Override
   public Entity findPlayerToAttack() {
      EntityPlayer var1 = this.worldObj.getClosestVulnerablePlayerToEntity(this, (double)64);
      if (var1 != null) {
         if (this.shouldAttackPlayer(var1)) {
            this.isAggressive = true;
            if (this.stareTimer == 0) {
               this.worldObj.playSoundEffect(var1.posX, var1.posY, var1.posZ, "mob.endermen.stare", 1.0F, 1.0F);
            }

            if (this.stareTimer++ == 5) {
               this.stareTimer = 0;
               this.setScreaming(true);
               return var1;
            }
         } else {
            this.stareTimer = 0;
         }
      }

      return null;
   }

   private boolean shouldAttackPlayer(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.armorInventory[3];
      if (var2 != null && var2.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
         return false;
      } else {
         Vec3 var3 = par1.getLook(1.0F).normalize();
         Vec3 var4 = Vec3.createVectorHelper(
            this.posX - par1.posX, this.boundingBox.minY + (double)(this.height / 2.0F) - (par1.posY + (double)par1.getEyeHeight()), this.posZ - par1.posZ
         );
         double var5 = var4.lengthVector();
         var4 = var4.normalize();
         double var7 = var3.dotProduct(var4);
         return var7 > 1.0 - 0.6666667F * 0.03749999888241295 / var5 && par1.canEntityBeSeen(this);
      }
   }

   @Override
   public void i_() {
      if (this.isWet()) {
         this.attackEntityFrom(DamageSource.drown, 1.0F);
      }

      if (this.lastEntityToAttack != this.entityToAttack) {
         IAttributeInstance var1 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
         var1.removeModifier(attackingSpeedBoostModifier);
         if (this.entityToAttack != null) {
            var1.applyModifier(attackingSpeedBoostModifier);
         }
      }

      this.lastEntityToAttack = this.entityToAttack;
      if (!this.worldObj.isRemote && this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
         if (this.getCarriedBlock().getMaterial() == Material.air) {
            if (this.rand.nextInt(20) == 0) {
               int var6 = MathHelper.floor_double(this.posX - (double)2 + this.rand.nextDouble() * (double)4);
               int var2 = MathHelper.floor_double(this.posY + this.rand.nextDouble() * (double)3);
               int var3 = MathHelper.floor_double(this.posZ - (double)2 + this.rand.nextDouble() * (double)4);
               Block var4 = this.worldObj.a_(var6, var2, var3);
               if (carriableBlocks[Block.getIdFromBlock(var4)]) {
                  this.setCarriedBlock(var4);
                  this.setCarryingData(this.worldObj.getBlockMetadata(var6, var2, var3));
                  this.worldObj.setBlock(var6, var2, var3, Blocks.air);
               }
            }
         } else if (this.rand.nextInt(2000) == 0) {
            int var7 = MathHelper.floor_double(this.posX - 1.0 + this.rand.nextDouble() * (double)2);
            int var9 = MathHelper.floor_double(this.posY + this.rand.nextDouble() * (double)2);
            int var11 = MathHelper.floor_double(this.posZ - 1.0 + this.rand.nextDouble() * (double)2);
            Block var12 = this.worldObj.a_(var7, var9, var11);
            Block var5 = this.worldObj.a_(var7, var9 - 1, var11);
            if (var12.getMaterial() == Material.air && var5.getMaterial() != Material.air && var5.renderAsNormalBlock()) {
               this.worldObj.setBlock(var7, var9, var11, this.getCarriedBlock(), this.getCarryingData(), 3);
               this.setCarriedBlock(Blocks.air);
            }
         }
      }

      for (int var8 = 0; var8 < 2; var8++) {
         this.worldObj
            .spawnParticle(
               "portal",
               this.posX + (this.rand.nextDouble() - 1.1111112F * 0.4499999785423289) * (double)this.width,
               this.posY + this.rand.nextDouble() * (double)this.height - 1.76F * 0.14204545531514262,
               this.posZ + (this.rand.nextDouble() - 2.4F * 0.20833332505491078) * (double)this.width,
               (this.rand.nextDouble() - 2.374999982304871 * 0.21052632F) * (double)2,
               -this.rand.nextDouble(),
               (this.rand.nextDouble() - 0.390625 * 1.28) * (double)2
            );
      }

      if (this.worldObj.isDaytime() && !this.worldObj.isRemote) {
         float var10 = this.getBrightness(1.0F);
         if (var10 > 0.36363637F * 1.375F
            && this.worldObj.canBlockSeeTheSky(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
            && this.rand.nextFloat() * (float)30 < (var10 - 0.30322582F * 1.3191489F) * 2.0F) {
            this.entityToAttack = null;
            this.setScreaming(false);
            this.isAggressive = false;
            this.teleportRandomly();
         }
      }

      if (this.isWet() || this.isBurning()) {
         this.entityToAttack = null;
         this.setScreaming(false);
         this.isAggressive = false;
         this.teleportRandomly();
      }

      if (this.isScreaming() && !this.isAggressive && this.rand.nextInt(100) == 0) {
         this.setScreaming(false);
      }

      this.isJumping = false;
      if (this.entityToAttack != null) {
         this.faceEntity(this.entityToAttack, (float)100, (float)100);
      }

      if (!this.worldObj.isRemote && this.isEntityAlive()) {
         if (this.entityToAttack != null) {
            if (this.entityToAttack instanceof EntityPlayer && this.shouldAttackPlayer((EntityPlayer)this.entityToAttack)) {
               if (this.entityToAttack.getDistanceSqToEntity(this) < (double)16) {
                  this.teleportRandomly();
               }

               this.teleportDelay = 0;
            } else if (this.entityToAttack.getDistanceSqToEntity(this) > (double)256
               && this.teleportDelay++ >= 30
               && this.teleportToEntity(this.entityToAttack)) {
               this.teleportDelay = 0;
            }
         } else {
            this.setScreaming(false);
            this.teleportDelay = 0;
         }
      }

      super.i_();
   }

   public boolean teleportRandomly() {
      double var1 = this.posX + (this.rand.nextDouble() - 0.6328124952851795 * 0.79012346F) * (double)64;
      double var3 = this.posY + (double)(this.rand.nextInt(64) - 32);
      double var5 = this.posZ + (this.rand.nextDouble() - 0.1826923043417508 * 2.7368422F) * (double)64;
      return this.teleportTo(var1, var3, var5);
   }

   public boolean teleportToEntity(Entity par1) {
      Vec3 var2 = Vec3.createVectorHelper(
         this.posX - par1.posX, this.boundingBox.minY + (double)(this.height / 2.0F) - par1.posY + (double)par1.getEyeHeight(), this.posZ - par1.posZ
      );
      var2 = var2.normalize();
      double var3 = (double)16;
      double var5 = this.posX + (this.rand.nextDouble() - 0.11111111F * 4.499999966472387) * (double)8 - var2.xCoord * var3;
      double var7 = this.posY + (double)(this.rand.nextInt(16) - 8) - var2.yCoord * var3;
      double var9 = this.posZ + (this.rand.nextDouble() - 1.1590908980997634 * 0.43137255F) * (double)8 - var2.zCoord * var3;
      return this.teleportTo(var5, var7, var9);
   }

   public boolean teleportTo(double par1, double par2, double par3) {
      double var7 = this.posX;
      double var9 = this.posY;
      double var11 = this.posZ;
      this.posX = par1;
      this.posY = par2;
      this.posZ = par3;
      boolean var13 = false;
      int var14 = MathHelper.floor_double(this.posX);
      int var15 = MathHelper.floor_double(this.posY);
      int var16 = MathHelper.floor_double(this.posZ);
      if (this.worldObj.blockExists(var14, var15, var16)) {
         boolean var17 = false;

         while (!var17 && var15 > 0) {
            Block var18 = this.worldObj.a_(var14, var15 - 1, var16);
            if (var18.getMaterial().blocksMovement()) {
               var17 = true;
            } else {
               this.posY--;
               var15--;
            }
         }

         if (var17) {
            this.setPosition(this.posX, this.posY, this.posZ);
            if (this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty() && !this.worldObj.isAnyLiquid(this.boundingBox)) {
               var13 = true;
            }
         }
      }

      if (!var13) {
         this.setPosition(var7, var9, var11);
         return false;
      } else {
         short var30 = 128;

         for (int var31 = 0; var31 < var30; var31++) {
            double var19 = (double)var31 / ((double)var30 - 1.0);
            float var21 = (this.rand.nextFloat() - 0.546875F * 0.9142857F) * 4.1F * 0.04878049F;
            float var22 = (this.rand.nextFloat() - 0.6315789F * 0.7916667F) * 0.5833333F * 0.34285715F;
            float var23 = (this.rand.nextFloat() - 1.0416667F * 0.48F) * 0.21290323F * 0.93939394F;
            double var24 = var7 + (this.posX - var7) * var19 + (this.rand.nextDouble() - 0.89705884F * 0.5573770361092747) * (double)this.width * (double)2;
            double var26 = var9 + (this.posY - var9) * var19 + this.rand.nextDouble() * (double)this.height;
            double var28 = var11 + (this.posZ - var11) * var19 + (this.rand.nextDouble() - 1.8125000067520887 * 0.27586207F) * (double)this.width * (double)2;
            this.worldObj.spawnParticle("portal", var24, var26, var28, (double)var21, (double)var22, (double)var23);
         }

         this.worldObj.playSoundEffect(var7, var9, var11, "mob.endermen.portal", 1.0F, 1.0F);
         this.playSound("mob.endermen.portal", 1.0F, 1.0F);
         return true;
      }
   }

   @Override
   public String getLivingSound() {
      return this.isScreaming() ? "mob.endermen.scream" : "mob.endermen.idle";
   }

   @Override
   public String getHurtSound() {
      return "mob.endermen.hit";
   }

   @Override
   public String getDeathSound() {
      return "mob.endermen.death";
   }

   @Override
   public Item getDropItem() {
      return Items.ender_pearl;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      Item var3 = this.getDropItem();
      if (var3 != null) {
         int var4 = this.rand.nextInt(2 + par2);

         for (int var5 = 0; var5 < var4; var5++) {
            this.dropItem(var3, 1);
         }
      }
   }

   public void setCarriedBlock(Block var1) {
      this.dataWatcher.updateObject(16, (byte)(Block.getIdFromBlock(var1) & 0xFF));
   }

   public Block getCarriedBlock() {
      return Block.getBlockById(this.dataWatcher.getWatchableObjectByte(16));
   }

   public void setCarryingData(int par1) {
      this.dataWatcher.updateObject(17, (byte)(par1 & 0xFF));
   }

   public int getCarryingData() {
      return this.dataWatcher.getWatchableObjectByte(17);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setScreaming(true);
         if (source instanceof EntityDamageSource && source.getEntity() instanceof EntityPlayer) {
            this.isAggressive = true;
         }

         if (source instanceof EntityDamageSourceIndirect) {
            this.isAggressive = false;

            for (int var3 = 0; var3 < 64; var3++) {
               if (this.teleportRandomly()) {
                  return true;
               }
            }

            return false;
         } else {
            return super.attackEntityFrom(source, amount);
         }
      }
   }

   public boolean isScreaming() {
      return this.dataWatcher.getWatchableObjectByte(18) > 0;
   }

   public void setScreaming(boolean par1) {
      this.dataWatcher.updateObject(18, (byte)(par1 ? 1 : 0));
   }

   static {
      carriableBlocks[Block.getIdFromBlock(Blocks.grass)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.dirt)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.sand)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.gravel)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.yellow_flower)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.red_flower)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.brown_mushroom)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.red_mushroom)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.tnt)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.cactus)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.clay)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.pumpkin)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.melon_block)] = true;
      carriableBlocks[Block.getIdFromBlock(Blocks.mycelium)] = true;
   }
}
