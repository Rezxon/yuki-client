package net.minecraft.tileentity;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityEnchantmentTable extends TileEntity {
   public int tickCount;
   public float pageFlip;
   public float pageFlipPrev;
   public float field_145932_k;
   public float field_145929_l;
   public float bookSpread;
   public float bookSpreadPrev;
   public float bookRotation;
   public float bookRotationPrev;
   public float field_145924_q;
   private static Random field_145923_r = new Random();
   private String field_145922_s;

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      if (this.func_145921_b()) {
         compound.setString("CustomName", this.field_145922_s);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      if (compound.hasKey("CustomName", 8)) {
         this.field_145922_s = compound.getString("CustomName");
      }
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      this.bookSpreadPrev = this.bookSpread;
      this.bookRotationPrev = this.bookRotation;
      EntityPlayer var1 = this.worldObj
         .getClosestPlayer(
            (double)((float)this.xCoord + 0.26923078F * 1.8571428F),
            (double)((float)this.yCoord + 0.33766234F * 1.4807693F),
            (double)((float)this.zCoord + 0.075F * 6.6666665F),
            (double)3
         );
      if (var1 != null) {
         double var2 = var1.posX - (double)((float)this.xCoord + 0.26785713F * 1.8666667F);
         double var4 = var1.posZ - (double)((float)this.zCoord + 0.7311828F * 0.6838235F);
         this.field_145924_q = (float)Math.atan2(var4, var2);
         this.bookSpread += 1.3589743F * 0.07358491F;
         if (this.bookSpread < 0.25882354F * 1.9318181F || field_145923_r.nextInt(40) == 0) {
            float var6 = this.field_145932_k;

            do {
               this.field_145932_k = this.field_145932_k + (float)(field_145923_r.nextInt(4) - field_145923_r.nextInt(4));
            } while (var6 == this.field_145932_k);
         }
      } else {
         this.field_145924_q += 0.93421054F * 0.02140845F;
         this.bookSpread -= 0.04411765F * 2.2666667F;
      }

      while (this.bookRotation >= 0.25F * (float) (Math.PI * 4)) {
         this.bookRotation -= 2.2666667F * 2.7719936F;
      }

      while (this.bookRotation < 0.37037036F * -8.482301F) {
         this.bookRotation += 0.06F * 104.71976F;
      }

      while (this.field_145924_q >= 2.857143F * 1.0995574F) {
         this.field_145924_q -= 1.125F * 5.585054F;
      }

      while (this.field_145924_q < 0.3188406F * -9.853177F) {
         this.field_145924_q += 0.962963F * 6.524846F;
      }

      float var7 = this.field_145924_q - this.bookRotation;

      while (var7 >= 4.28399F * 0.73333335F) {
         var7 -= 7.127196F * 0.8815789F;
      }

      while (var7 < -0.9519978F * 3.3F) {
         var7 += 0.3043478F * 20.644753F;
      }

      this.bookRotation += var7 * 2.3F * 0.17391305F;
      if (this.bookSpread < 0.0F) {
         this.bookSpread = 0.0F;
      }

      if (this.bookSpread > 1.0F) {
         this.bookSpread = 1.0F;
      }

      this.tickCount++;
      this.pageFlipPrev = this.pageFlip;
      float var3 = (this.field_145932_k - this.pageFlip) * 0.054545455F * 7.3333335F;
      float var8 = 0.27272728F * 0.73333335F;
      if (var3 < -var8) {
         var3 = -var8;
      }

      if (var3 > var8) {
         var3 = var8;
      }

      this.field_145929_l = this.field_145929_l + (var3 - this.field_145929_l) * 14.5F * 0.062068965F;
      this.pageFlip = this.pageFlip + this.field_145929_l;
   }

   public String func_145919_a() {
      return this.func_145921_b() ? this.field_145922_s : "container.enchant";
   }

   public boolean func_145921_b() {
      return this.field_145922_s != null && this.field_145922_s.length() > 0;
   }

   public void func_145920_a(String par1) {
      this.field_145922_s = par1;
   }
}
