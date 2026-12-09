package net.minecraft.server.management;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;

public class ItemInWorldManager {
   public World theWorld;
   public EntityPlayerMP thisPlayerMP;
   private WorldSettings.GameType gameType = WorldSettings.GameType.NOT_SET;
   private boolean isDestroyingBlock;
   private int initialDamage;
   private int curBlockX;
   private int curBlockY;
   private int curBlockZ;
   private int curblockDamage;
   private boolean receivedFinishDiggingPacket;
   private int posX;
   private int posY;
   private int posZ;
   private int initialBlockDamage;
   private int durabilityRemainingOnBlock = -1;

   public ItemInWorldManager(World par1) {
      this.theWorld = par1;
   }

   public void setGameType(WorldSettings.GameType par1) {
      this.gameType = par1;
      par1.configurePlayerCapabilities(this.thisPlayerMP.capabilities);
      this.thisPlayerMP.sendPlayerAbilities();
   }

   public WorldSettings.GameType getGameType() {
      return this.gameType;
   }

   public boolean isCreative() {
      return this.gameType.isCreative();
   }

   public void initializeGameType(WorldSettings.GameType par1) {
      if (this.gameType == WorldSettings.GameType.NOT_SET) {
         this.gameType = par1;
      }

      this.setGameType(this.gameType);
   }

   public void updateBlockRemoving() {
      this.curblockDamage++;
      if (this.receivedFinishDiggingPacket) {
         int var3 = this.curblockDamage - this.initialBlockDamage;
         Block var4 = this.theWorld.a_(this.posX, this.posY, this.posZ);
         if (var4.getMaterial() == Material.air) {
            this.receivedFinishDiggingPacket = false;
         } else {
            float var1 = var4.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.posX, this.posY, this.posZ)
               * (float)(var3 + 1);
            int var2 = (int)(var1 * (float)10);
            if (var2 != this.durabilityRemainingOnBlock) {
               this.theWorld.destroyBlockInWorldPartially(this.thisPlayerMP.getEntityId(), this.posX, this.posY, this.posZ, var2);
               this.durabilityRemainingOnBlock = var2;
            }

            if (var1 >= 1.0F) {
               this.receivedFinishDiggingPacket = false;
               this.tryHarvestBlock(this.posX, this.posY, this.posZ);
            }
         }
      } else if (this.isDestroyingBlock) {
         Block var7 = this.theWorld.a_(this.curBlockX, this.curBlockY, this.curBlockZ);
         if (var7.getMaterial() == Material.air) {
            this.theWorld.destroyBlockInWorldPartially(this.thisPlayerMP.getEntityId(), this.curBlockX, this.curBlockY, this.curBlockZ, -1);
            this.durabilityRemainingOnBlock = -1;
            this.isDestroyingBlock = false;
         } else {
            int var8 = this.curblockDamage - this.initialDamage;
            float var5 = var7.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.curBlockX, this.curBlockY, this.curBlockZ)
               * (float)(var8 + 1);
            int var6 = (int)(var5 * (float)10);
            if (var6 != this.durabilityRemainingOnBlock) {
               this.theWorld.destroyBlockInWorldPartially(this.thisPlayerMP.getEntityId(), this.curBlockX, this.curBlockY, this.curBlockZ, var6);
               this.durabilityRemainingOnBlock = var6;
            }
         }
      }
   }

   public void onBlockClicked(int par1, int par2, int par3, int par4) {
      if (!this.gameType.isAdventure() || this.thisPlayerMP.isCurrentToolAdventureModeExempt(par1, par2, par3)) {
         if (this.isCreative()) {
            if (!this.theWorld.extinguishFire((EntityPlayer)null, par1, par2, par3, par4)) {
               this.tryHarvestBlock(par1, par2, par3);
            }
         } else {
            this.theWorld.extinguishFire((EntityPlayer)null, par1, par2, par3, par4);
            this.initialDamage = this.curblockDamage;
            float var5 = 1.0F;
            Block var6 = this.theWorld.a_(par1, par2, par3);
            if (var6.getMaterial() != Material.air) {
               var6.onBlockClicked(this.theWorld, par1, par2, par3, this.thisPlayerMP);
               var5 = var6.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, par1, par2, par3);
            }

            if (var6.getMaterial() != Material.air && var5 >= 1.0F) {
               this.tryHarvestBlock(par1, par2, par3);
            } else {
               this.isDestroyingBlock = true;
               this.curBlockX = par1;
               this.curBlockY = par2;
               this.curBlockZ = par3;
               int var7 = (int)(var5 * (float)10);
               this.theWorld.destroyBlockInWorldPartially(this.thisPlayerMP.getEntityId(), par1, par2, par3, var7);
               this.durabilityRemainingOnBlock = var7;
            }
         }
      }
   }

   public void blockRemoving(int var1, int var2, int var3) {
      if (var1 == this.curBlockX && var2 == this.curBlockY && var3 == this.curBlockZ) {
         int var4 = this.curblockDamage - this.initialDamage;
         Block var5 = this.theWorld.a_(var1, var2, var3);
         if (var5.getMaterial() != Material.air) {
            float var6 = var5.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, var1, var2, var3) * (float)(var4 + 1);
            if (var6 >= 0.77466667F * 0.90361446F) {
               this.isDestroyingBlock = false;
               this.theWorld.destroyBlockInWorldPartially(this.thisPlayerMP.getEntityId(), var1, var2, var3, -1);
               this.tryHarvestBlock(var1, var2, var3);
            } else if (!this.receivedFinishDiggingPacket) {
               this.isDestroyingBlock = false;
               this.receivedFinishDiggingPacket = true;
               this.posX = var1;
               this.posY = var2;
               this.posZ = var3;
               this.initialBlockDamage = this.initialDamage;
            }
         }
      }
   }

   public void cancelDestroyingBlock(int par1, int par2, int par3) {
      this.isDestroyingBlock = false;
      this.theWorld.destroyBlockInWorldPartially(this.thisPlayerMP.getEntityId(), this.curBlockX, this.curBlockY, this.curBlockZ, -1);
   }

   private boolean removeBlock(int par1, int par2, int par3) {
      Block var4 = this.theWorld.a_(par1, par2, par3);
      int var5 = this.theWorld.getBlockMetadata(par1, par2, par3);
      var4.onBlockHarvested(this.theWorld, par1, par2, par3, var5, this.thisPlayerMP);
      boolean var6 = this.theWorld.setBlockToAir(par1, par2, par3);
      if (var6) {
         var4.onBlockDestroyedByPlayer(this.theWorld, par1, par2, par3, var5);
      }

      return var6;
   }

   public boolean tryHarvestBlock(int par1, int par2, int par3) {
      if (this.gameType.isAdventure() && !this.thisPlayerMP.isCurrentToolAdventureModeExempt(par1, par2, par3)) {
         return false;
      } else if (this.gameType.isCreative() && this.thisPlayerMP.getHeldItem() != null && this.thisPlayerMP.getHeldItem().getItem() instanceof ItemSword) {
         return false;
      } else {
         Block var4 = this.theWorld.a_(par1, par2, par3);
         int var5 = this.theWorld.getBlockMetadata(par1, par2, par3);
         this.theWorld
            .playAuxSFXAtEntity(
               this.thisPlayerMP, 2001, par1, par2, par3, Block.getIdFromBlock(var4) + (this.theWorld.getBlockMetadata(par1, par2, par3) << 12)
            );
         boolean var6 = this.removeBlock(par1, par2, par3);
         if (this.isCreative()) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S23PacketBlockChange(par1, par2, par3, this.theWorld));
         } else {
            ItemStack var7 = this.thisPlayerMP.getCurrentEquippedItem();
            boolean var8 = this.thisPlayerMP.canHarvestBlock(var4);
            if (var7 != null) {
               var7.onBlockDestroyed(this.theWorld, var4, par1, par2, par3, this.thisPlayerMP);
               if (var7.stackSize == 0) {
                  this.thisPlayerMP.destroyCurrentEquippedItem();
               }
            }

            if (var6 && var8) {
               var4.harvestBlock(this.theWorld, this.thisPlayerMP, par1, par2, par3, var5);
            }
         }

         return var6;
      }
   }

   public boolean tryUseItem(EntityPlayer par1, World par2, ItemStack par3) {
      int var4 = par3.stackSize;
      int var5 = par3.getMetadata();
      ItemStack var6 = par3.useItemRightClick(par2, par1);
      if (var6 != par3 || var6 != null && (var6.stackSize != var4 || var6.getMaxItemUseDuration() > 0 || var6.getMetadata() != var5)) {
         par1.inventory.mainInventory[par1.inventory.currentItem] = var6;
         if (this.isCreative()) {
            var6.stackSize = var4;
            if (var6.isItemStackDamageable()) {
               var6.setMetadata(var5);
            }
         }

         if (var6.stackSize == 0) {
            par1.inventory.mainInventory[par1.inventory.currentItem] = null;
         }

         if (!par1.isUsingItem()) {
            ((EntityPlayerMP)par1).sendContainerToPlayer(par1.inventoryContainer);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean activateBlockOrUseItem(
      EntityPlayer player, World worldIn, ItemStack stack, int par4, int par5, int par6, int par7, float par8, float par9, float par10
   ) {
      if ((!player.isSneaking() || player.getHeldItem() == null)
         && worldIn.a_(par4, par5, par6).onBlockActivated(worldIn, par4, par5, par6, player, par7, par8, par9, par10)) {
         return true;
      } else if (stack == null) {
         return false;
      } else if (this.isCreative()) {
         int var11 = stack.getMetadata();
         int var12 = stack.stackSize;
         boolean var13 = stack.tryPlaceItemIntoWorld(player, worldIn, par4, par5, par6, par7, par8, par9, par10);
         stack.setMetadata(var11);
         stack.stackSize = var12;
         return var13;
      } else {
         return stack.tryPlaceItemIntoWorld(player, worldIn, par4, par5, par6, par7, par8, par9, par10);
      }
   }

   public void setWorld(WorldServer par1) {
      this.theWorld = par1;
   }
}
