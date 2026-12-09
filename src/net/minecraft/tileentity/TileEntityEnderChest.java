package net.minecraft.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;

public class TileEntityEnderChest extends TileEntity {
   public float field_145972_a;
   public float prevLidAngle;
   public int field_145973_j;
   private int field_145974_k;

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (++this.field_145974_k % 20 * 4 == 0) {
         this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, Blocks.ender_chest, 1, this.field_145973_j);
      }

      this.prevLidAngle = this.field_145972_a;
      float var1 = 0.18780488F * 0.53246754F;
      if (this.field_145973_j > 0 && this.field_145972_a == 0.0F) {
         double var4 = (double)this.xCoord + 0.046153847F * 10.833333104641905;
         double var2 = (double)this.zCoord + 0.5714286F * 0.8749999608844536;
         this.worldObj
            .playSoundEffect(
               var4,
               (double)this.yCoord + 0.09374999720603236 * 5.3333335F,
               var2,
               "random.chestopen",
               0.03723404F * 13.428572F,
               this.worldObj.rand.nextFloat() * 1.2876712F * 0.07765958F + 3.2999997F * 0.27272728F
            );
      }

      if (this.field_145973_j == 0 && this.field_145972_a > 0.0F || this.field_145973_j > 0 && this.field_145972_a < 1.0F) {
         float var9 = this.field_145972_a;
         if (this.field_145973_j > 0) {
            this.field_145972_a += var1;
         } else {
            this.field_145972_a -= var1;
         }

         if (this.field_145972_a > 1.0F) {
            this.field_145972_a = 1.0F;
         }

         float var5 = 0.5078125F * 0.9846154F;
         if (this.field_145972_a < var5 && var9 >= var5) {
            double var8 = (double)this.xCoord + 0.30851064299285125 * 1.6206896F;
            double var6 = (double)this.zCoord + 0.36029410375133986 * 1.3877552F;
            this.worldObj
               .playSoundEffect(
                  var8,
                  (double)this.yCoord + 0.49180328637737974 * 1.0166667F,
                  var6,
                  "random.chestclosed",
                  3.2F * 0.15625F,
                  this.worldObj.rand.nextFloat() * 1.1566265F * 0.08645834F + 3.5549998F * 0.25316456F
               );
         }

         if (this.field_145972_a < 0.0F) {
            this.field_145972_a = 0.0F;
         }
      }
   }

   @Override
   public boolean receiveClientEvent(int id, int type) {
      if (id == 1) {
         this.field_145973_j = type;
         return true;
      } else {
         return super.receiveClientEvent(id, type);
      }
   }

   @Override
   public void invalidate() {
      this.updateContainingBlockInfo();
      super.invalidate();
   }

   public void func_145969_a() {
      this.field_145973_j++;
      this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, Blocks.ender_chest, 1, this.field_145973_j);
   }

   public void func_145970_b() {
      this.field_145973_j--;
      this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, Blocks.ender_chest, 1, this.field_145973_j);
   }

   public boolean func_145971_a(EntityPlayer par1) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : par1.getDistanceSq(
               (double)this.xCoord + 0.5308642F * 0.9418604977553839,
               (double)this.yCoord + 0.3064516176170167 * 1.6315789F,
               (double)this.zCoord + 0.42352942F * 1.1805555428504761
            )
            <= (double)64;
   }
}
