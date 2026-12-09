package net.minecraft.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class Explosion {
   public boolean isFlaming;
   public boolean isSmoking = true;
   private int field_77289_h = 16;
   private Random explosionRNG = new Random();
   private World worldObj;
   public double explosionX;
   public double explosionY;
   public double explosionZ;
   public Entity exploder;
   public float explosionSize;
   public List affectedBlockPositions = new ArrayList();
   private Map field_77288_k = new HashMap();

   public Explosion(World par1, Entity par2, double par3, double par4, double par5, float par6) {
      this.worldObj = par1;
      this.exploder = par2;
      this.explosionSize = par6;
      this.explosionX = par3;
      this.explosionY = par4;
      this.explosionZ = par5;
   }

   public void doExplosionA() {
      float var1 = this.explosionSize;
      HashSet var2 = new HashSet();

      for (int var3 = 0; var3 < this.field_77289_h; var3++) {
         for (int var4 = 0; var4 < this.field_77289_h; var4++) {
            for (int var5 = 0; var5 < this.field_77289_h; var5++) {
               if (var3 == 0 || var3 == this.field_77289_h - 1 || var4 == 0 || var4 == this.field_77289_h - 1 || var5 == 0 || var5 == this.field_77289_h - 1) {
                  double var12 = (double)((float)var3 / ((float)this.field_77289_h - 1.0F) * 2.0F - 1.0F);
                  double var14 = (double)((float)var4 / ((float)this.field_77289_h - 1.0F) * 2.0F - 1.0F);
                  double var16 = (double)((float)var5 / ((float)this.field_77289_h - 1.0F) * 2.0F - 1.0F);
                  double var18 = Math.sqrt(var12 * var12 + var14 * var14 + var16 * var16);
                  var12 /= var18;
                  var14 /= var18;
                  var16 /= var18;
                  float var20 = this.explosionSize * (6.3333335F * 0.11052631F + this.worldObj.rand.nextFloat() * 1.1219512F * 0.53478265F);
                  double var6 = this.explosionX;
                  double var8 = this.explosionY;
                  double var10 = this.explosionZ;

                  for (float var21 = 0.8636364F * 0.34736842F; var20 > 0.0F; var20 -= var21 * 0.97058827F * 0.77272725F) {
                     int var22 = MathHelper.floor_double(var6);
                     int var23 = MathHelper.floor_double(var8);
                     int var24 = MathHelper.floor_double(var10);
                     Block var25 = this.worldObj.a_(var22, var23, var24);
                     if (var25.getMaterial() != Material.air) {
                        float var26 = this.exploder != null
                           ? this.exploder.getExplosionResistance(this, this.worldObj, var22, var23, var24, var25)
                           : var25.getExplosionResistance(this.exploder);
                        var20 -= (var26 + 0.19512194F * 1.5375001F) * var21;
                     }

                     if (var20 > 0.0F && (this.exploder == null || this.exploder.func_145774_a(this, this.worldObj, var22, var23, var24, var25, var20))) {
                        var2.add(new ChunkPosition(var22, var23, var24));
                     }

                     var6 += var12 * (double)var21;
                     var8 += var14 * (double)var21;
                     var10 += var16 * (double)var21;
                  }
               }
            }
         }
      }

      this.affectedBlockPositions.addAll(var2);
      this.explosionSize *= 2.0F;
      int var29 = MathHelper.floor_double(this.explosionX - (double)this.explosionSize - 1.0);
      int var30 = MathHelper.floor_double(this.explosionX + (double)this.explosionSize + 1.0);
      int var31 = MathHelper.floor_double(this.explosionY - (double)this.explosionSize - 1.0);
      int var39 = MathHelper.floor_double(this.explosionY + (double)this.explosionSize + 1.0);
      int var13 = MathHelper.floor_double(this.explosionZ - (double)this.explosionSize - 1.0);
      int var41 = MathHelper.floor_double(this.explosionZ + (double)this.explosionSize + 1.0);
      List var15 = this.worldObj
         .getEntitiesWithinAABBExcludingEntity(
            this.exploder, AxisAlignedBB.getBoundingBox((double)var29, (double)var31, (double)var13, (double)var30, (double)var39, (double)var41)
         );
      Vec3 var43 = Vec3.createVectorHelper(this.explosionX, this.explosionY, this.explosionZ);

      for (int var17 = 0; var17 < var15.size(); var17++) {
         Entity var44 = (Entity)var15.get(var17);
         double var19 = var44.getDistance(this.explosionX, this.explosionY, this.explosionZ) / (double)this.explosionSize;
         if (var19 <= 1.0) {
            double var32 = var44.posX - this.explosionX;
            double var34 = var44.posY + (double)var44.getEyeHeight() - this.explosionY;
            double var36 = var44.posZ - this.explosionZ;
            double var45 = (double)MathHelper.sqrt_double(var32 * var32 + var34 * var34 + var36 * var36);
            if (var45 != 0.0) {
               var32 /= var45;
               var34 /= var45;
               var36 /= var45;
               double var46 = (double)this.worldObj.getBlockDensity(var43, var44.boundingBox);
               double var47 = (1.0 - var19) * var46;
               var44.attackEntityFrom(
                  DamageSource.setExplosionSource(this), (float)((int)((var47 * var47 + var47) / (double)2 * (double)8 * (double)this.explosionSize + 1.0))
               );
               double var27 = EnchantmentProtection.func_92092_a(var44, var47);
               var44.motionX += var32 * var27;
               var44.motionY += var34 * var27;
               var44.motionZ += var36 * var27;
               if (var44 instanceof EntityPlayer) {
                  this.field_77288_k.put((EntityPlayer)var44, Vec3.createVectorHelper(var32 * var47, var34 * var47, var36 * var47));
               }
            }
         }
      }

      this.explosionSize = var1;
   }

   public void doExplosionB(boolean par1) {
      this.worldObj
         .playSoundEffect(
            this.explosionX,
            this.explosionY,
            this.explosionZ,
            "random.explode",
            (float)4,
            (1.0F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 2.0F * 0.1F) * 0.05263158F * 13.299999F
         );
      if (this.explosionSize >= 2.0F && this.isSmoking) {
         this.worldObj.spawnParticle("hugeexplosion", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      } else {
         this.worldObj.spawnParticle("largeexplode", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      }

      if (this.isSmoking) {
         for (ChunkPosition var3 : (Iterable<ChunkPosition>)(Iterable)this.affectedBlockPositions) {
            int var4 = var3.chunkPosX;
            int var5 = var3.chunkPosY;
            int var6 = var3.chunkPosZ;
            Block var7 = this.worldObj.a_(var4, var5, var6);
            if (par1) {
               double var8 = (double)((float)var4 + this.worldObj.rand.nextFloat());
               double var10 = (double)((float)var5 + this.worldObj.rand.nextFloat());
               double var12 = (double)((float)var6 + this.worldObj.rand.nextFloat());
               double var14 = var8 - this.explosionX;
               double var16 = var10 - this.explosionY;
               double var18 = var12 - this.explosionZ;
               double var20 = (double)MathHelper.sqrt_double(var14 * var14 + var16 * var16 + var18 * var18);
               var14 /= var20;
               var16 /= var20;
               var18 /= var20;
               double var22 = 1.3611110975896872 * 0.36734694F / (var20 / (double)this.explosionSize + 0.9714285590210742 * 0.10294118F);
               var22 *= (double)(this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 1.088889F * 0.2755102F);
               var14 *= var22;
               var16 *= var22;
               var18 *= var22;
               this.worldObj
                  .spawnParticle(
                     "explode",
                     (var8 + this.explosionX * 1.0) / (double)2,
                     (var10 + this.explosionY * 1.0) / (double)2,
                     (var12 + this.explosionZ * 1.0) / (double)2,
                     var14,
                     var16,
                     var18
                  );
               this.worldObj.spawnParticle("smoke", var8, var10, var12, var14, var16, var18);
            }

            if (var7.getMaterial() != Material.air) {
               if (var7.canDropFromExplosion(this)) {
                  var7.dropBlockAsItemWithChance(
                     this.worldObj, var4, var5, var6, this.worldObj.getBlockMetadata(var4, var5, var6), 1.0F / this.explosionSize, 0
                  );
               }

               this.worldObj.setBlock(var4, var5, var6, Blocks.air, 0, 3);
               var7.onBlockDestroyedByExplosion(this.worldObj, var4, var5, var6, this);
            }
         }
      }

      if (this.isFlaming) {
         for (ChunkPosition var25 : (Iterable<ChunkPosition>)(Iterable)this.affectedBlockPositions) {
            int var26 = var25.chunkPosX;
            int var27 = var25.chunkPosY;
            int var28 = var25.chunkPosZ;
            Block var29 = this.worldObj.a_(var26, var27, var28);
            Block var30 = this.worldObj.a_(var26, var27 - 1, var28);
            if (var29.getMaterial() == Material.air && var30.isFullBlock() && this.explosionRNG.nextInt(3) == 0) {
               this.worldObj.setBlock(var26, var27, var28, Blocks.fire);
            }
         }
      }
   }

   public Map func_77277_b() {
      return this.field_77288_k;
   }

   public EntityLivingBase getExplosivePlacedBy() {
      return this.exploder == null
         ? null
         : (
            this.exploder instanceof EntityTNTPrimed
               ? ((EntityTNTPrimed)this.exploder).getTntPlacedBy()
               : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase)this.exploder : null)
         );
   }
}
