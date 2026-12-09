package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemMonsterPlacer extends Item {
   private IIcon theIcon;

   public ItemMonsterPlacer() {
      this.setHasSubtypes(true);
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public String getItemStackDisplayName(ItemStack par1) {
      String var2 = ("" + StatCollector.translateToLocal(this.getUnlocalizedName() + ".name")).trim();
      String var3 = EntityList.getStringFromID(par1.getMetadata());
      if (var3 != null) {
         var2 = var2 + " " + StatCollector.translateToLocal("entity." + var3 + ".name");
      }

      return var2;
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      EntityList.EntityEggInfo var3 = (EntityList.EntityEggInfo)EntityList.entityEggs.get(par1.getMetadata());
      return var3 != null ? (par2 == 0 ? var3.primaryColor : var3.secondaryColor) : 16777215;
   }

   @Override
   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @Override
   public IIcon getIconFromDamageForRenderPass(int par1, int par2) {
      return par2 > 0 ? this.theIcon : super.getIconFromDamageForRenderPass(par1, par2);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par3.isRemote) {
         return true;
      } else {
         Block var11 = par3.a_(par4, par5, par6);
         par4 += Facing.offsetsXForSide[par7];
         par5 += Facing.offsetsYForSide[par7];
         par6 += Facing.offsetsZForSide[par7];
         double var12 = 0.0;
         if (par7 == 1 && var11.getRenderType() == 11) {
            var12 = 0.27586206896551724 * 1.8125;
         }

         Entity var14 = spawnCreature(
            par3, par1.getMetadata(), (double)par4 + 0.7692307974459868 * 0.65F, (double)par5 + var12, (double)par6 + 0.2338709596478607 * 2.137931F
         );
         if (var14 != null) {
            if (var14 instanceof EntityLivingBase && par1.hasDisplayName()) {
               ((EntityLiving)var14).setCustomNameTag(par1.getDisplayName());
            }

            if (!par2.capabilities.isCreativeMode) {
               par1.stackSize--;
            }
         }

         return true;
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (worldIn.isRemote) {
         return itemStackIn;
      } else {
         MovingObjectPosition var4 = this.getMovingObjectPositionFromPlayer(worldIn, player, true);
         if (var4 == null) {
            return itemStackIn;
         } else {
            if (var4.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
               int var5 = var4.blockX;
               int var6 = var4.blockY;
               int var7 = var4.blockZ;
               if (!worldIn.canMineBlock(player, var5, var6, var7)) {
                  return itemStackIn;
               }

               if (!player.canPlayerEdit(var5, var6, var7, var4.sideHit, itemStackIn)) {
                  return itemStackIn;
               }

               if (worldIn.a_(var5, var6, var7) instanceof BlockLiquid) {
                  Entity var8 = spawnCreature(worldIn, itemStackIn.getMetadata(), (double)var5, (double)var6, (double)var7);
                  if (var8 != null) {
                     if (var8 instanceof EntityLivingBase && itemStackIn.hasDisplayName()) {
                        ((EntityLiving)var8).setCustomNameTag(itemStackIn.getDisplayName());
                     }

                     if (!player.capabilities.isCreativeMode) {
                        itemStackIn.stackSize--;
                     }
                  }
               }
            }

            return itemStackIn;
         }
      }
   }

   public static Entity spawnCreature(World par1, int par2, double par3, double par4, double par5) {
      if (!EntityList.entityEggs.containsKey(par2)) {
         return null;
      } else {
         Entity var8 = null;

         for (int var9 = 0; var9 < 1; var9++) {
            var8 = EntityList.createEntityByID(par2, par1);
            if (var8 != null && var8 instanceof EntityLivingBase) {
               EntityLiving var10 = (EntityLiving)var8;
               var8.setLocationAndAngles(par3, par4, par5, MathHelper.wrapAngleTo180_float(par1.rand.nextFloat() * (float)360), 0.0F);
               var10.rotationYawHead = var10.rotationYaw;
               var10.renderYawOffset = var10.rotationYaw;
               var10.onSpawnWithEgg((IEntityLivingData)null);
               par1.spawnEntityInWorld(var8);
               var10.playLivingSound();
            }
         }

         return var8;
      }
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      for (EntityList.EntityEggInfo var5 : (Iterable<EntityList.EntityEggInfo>)(Iterable)EntityList.entityEggs.values()) {
         par3.add(new ItemStack(par1, 1, var5.spawnedID));
      }
   }

   @Override
   public void registerIcons(IIconRegister register) {
      super.registerIcons(register);
      this.theIcon = register.registerIcon(this.getIconString() + "_overlay");
   }
}
