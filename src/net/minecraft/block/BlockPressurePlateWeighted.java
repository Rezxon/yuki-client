package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockPressurePlateWeighted extends BlockBasePressurePlate {
   private final int field_150068_a;

   public BlockPressurePlateWeighted(String par1, Material par2, int par3) {
      super(par1, par2);
      this.field_150068_a = par3;
   }

   @Override
   public int getPlateState(World var1, int var2, int var3, int var4) {
      int var5 = Math.min(var1.getEntitiesWithinAABB(Entity.class, this.getSensitiveAABB(var2, var3, var4)).size(), this.field_150068_a);
      if (var5 <= 0) {
         return 0;
      } else {
         float var6 = (float)Math.min(this.field_150068_a, var5) / (float)this.field_150068_a;
         return MathHelper.ceiling_float_int(var6 * (float)15);
      }
   }

   @Override
   public int getPowerFromMeta(int var1) {
      return var1;
   }

   @Override
   public int getMetaFromPower(int var1) {
      return var1;
   }

   @Override
   public int tickRate(World worldIn) {
      return 10;
   }
}
