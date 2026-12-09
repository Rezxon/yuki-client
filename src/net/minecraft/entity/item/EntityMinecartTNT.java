package net.minecraft.entity.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class EntityMinecartTNT extends EntityMinecart {
   private int minecartTNTFuse = -1;

   public EntityMinecartTNT(World par1) {
      super(par1);
   }

   public EntityMinecartTNT(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public int getMinecartType() {
      return 3;
   }

   @Override
   public Block getDefaultDisplayTile() {
      return Blocks.tnt;
   }

   @Override
   public void x_() {
      super.x_();
      if (this.minecartTNTFuse > 0) {
         this.minecartTNTFuse--;
         this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.87356323F * 0.5723684134214623, this.posZ, 0.0, 0.0, 0.0);
      } else if (this.minecartTNTFuse == 0) {
         this.explodeCart(this.motionX * this.motionX + this.motionZ * this.motionZ);
      }

      if (this.isCollidedHorizontally) {
         double var1 = this.motionX * this.motionX + this.motionZ * this.motionZ;
         if (var1 >= 0.6703297F * 0.014918032016137624) {
            this.explodeCart(var1);
         }
      }
   }

   @Override
   public void killMinecart(DamageSource par1) {
      super.killMinecart(par1);
      double var2 = this.motionX * this.motionX + this.motionZ * this.motionZ;
      if (!par1.isExplosion()) {
         this.entityDropItem(new ItemStack(Blocks.tnt, 1), 0.0F);
      }

      if (par1.isFireDamage() || par1.isExplosion() || var2 >= 0.125 * 0.08F) {
         this.explodeCart(var2);
      }
   }

   public void explodeCart(double par1) {
      if (!this.worldObj.isRemote) {
         double var3 = Math.sqrt(par1);
         if (var3 > (double)5) {
            var3 = (double)5;
         }

         this.worldObj
            .createExplosion(this, this.posX, this.posY, this.posZ, (float)((double)4 + this.rand.nextDouble() * 0.2F * 7.499999888241293 * var3), true);
         this.setDead();
      }
   }

   @Override
   public void fall(float distance) {
      if (distance >= (float)3) {
         float var2 = distance / (float)10;
         this.explodeCart((double)(var2 * var2));
      }

      super.fall(distance);
   }

   @Override
   public void onActivatorRailPass(int par1, int par2, int par3, boolean par4) {
      if (par4 && this.minecartTNTFuse < 0) {
         this.ignite();
      }
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 10) {
         this.ignite();
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   public void ignite() {
      this.minecartTNTFuse = 80;
      if (!this.worldObj.isRemote) {
         this.worldObj.setEntityState(this, (byte)10);
         this.worldObj.playSoundAtEntity(this, "game.tnt.primed", 1.0F, 1.0F);
      }
   }

   public int func_94104_d() {
      return this.minecartTNTFuse;
   }

   public boolean isIgnited() {
      return this.minecartTNTFuse > -1;
   }

   @Override
   public float getExplosionResistance(Explosion explosionIn, World worldIn, int x, int y, int z, Block blockIn) {
      return !this.isIgnited() || !BlockRailBase.isRailBlock(blockIn) && !BlockRailBase.isRailBlockAt(worldIn, x, y + 1, z)
         ? super.getExplosionResistance(explosionIn, worldIn, x, y, z, blockIn)
         : 0.0F;
   }

   @Override
   public boolean func_145774_a(Explosion explosionIn, World worldIn, int x, int y, int z, Block blockIn, float unused) {
      return !this.isIgnited() || !BlockRailBase.isRailBlock(blockIn) && !BlockRailBase.isRailBlockAt(worldIn, x, y + 1, z)
         ? super.func_145774_a(explosionIn, worldIn, x, y, z, blockIn, unused)
         : false;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.hasKey("TNTFuse", 99)) {
         this.minecartTNTFuse = tagCompund.getInteger("TNTFuse");
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("TNTFuse", this.minecartTNTFuse);
   }
}
