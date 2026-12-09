package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class BlockPressurePlate extends BlockBasePressurePlate {
   private BlockPressurePlate.Sensitivity field_150069_a;

   public BlockPressurePlate(String par1, Material par2, BlockPressurePlate.Sensitivity par3) {
      super(par1, par2);
      this.field_150069_a = par3;
   }

   @Override
   public int getMetaFromPower(int var1) {
      return var1 > 0 ? 1 : 0;
   }

   @Override
   public int getPowerFromMeta(int var1) {
      return var1 == 1 ? 15 : 0;
   }

   @Override
   public int getPlateState(World var1, int var2, int var3, int var4) {
      List var5 = null;
      if (this.field_150069_a == BlockPressurePlate.Sensitivity.everything) {
         var5 = var1.getEntitiesWithinAABBExcludingEntity((Entity)null, this.getSensitiveAABB(var2, var3, var4));
      }

      if (this.field_150069_a == BlockPressurePlate.Sensitivity.mobs) {
         var5 = var1.getEntitiesWithinAABB(EntityLivingBase.class, this.getSensitiveAABB(var2, var3, var4));
      }

      if (this.field_150069_a == BlockPressurePlate.Sensitivity.players) {
         var5 = var1.getEntitiesWithinAABB(EntityPlayer.class, this.getSensitiveAABB(var2, var3, var4));
      }

      if (var5 != null && !var5.isEmpty()) {
         for (Entity var7 : (Iterable<Entity>)(Iterable)var5) {
            if (!var7.method_471()) {
               return 15;
            }
         }
      }

      return 0;
   }

   public static enum Sensitivity {
      everything("everything", 0),
      mobs("mobs", 1),
      players("players", 2);

      private static final BlockPressurePlate.Sensitivity[] $VALUES = new BlockPressurePlate.Sensitivity[]{everything, mobs, players};
      private static final BlockPressurePlate.Sensitivity[] $VALUES_2 = new BlockPressurePlate.Sensitivity[]{everything, mobs, players};

      private Sensitivity(String par3, int par4) {
      }
   }
}
