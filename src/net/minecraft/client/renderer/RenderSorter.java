package net.minecraft.client.renderer;

import java.util.Comparator;
import net.minecraft.entity.EntityLivingBase;

public class RenderSorter implements Comparator {
   private EntityLivingBase baseEntity;

   public RenderSorter(EntityLivingBase par1) {
      this.baseEntity = par1;
   }

   public int compare(WorldRenderer p_compare_1_, WorldRenderer p_compare_2_) {
      if (p_compare_1_.isInFrustum && !p_compare_2_.isInFrustum) {
         return 1;
      } else if (p_compare_2_.isInFrustum && !p_compare_1_.isInFrustum) {
         return -1;
      } else {
         double var3 = (double)p_compare_1_.distanceToEntitySquared(this.baseEntity);
         double var5 = (double)p_compare_2_.distanceToEntitySquared(this.baseEntity);
         return var3 < var5 ? 1 : (var3 > var5 ? -1 : (p_compare_1_.chunkIndex < p_compare_2_.chunkIndex ? 1 : -1));
      }
   }

   @Override
   public int compare(Object p_compare_1_, Object p_compare_2_) {
      return this.compare((WorldRenderer)p_compare_1_, (WorldRenderer)p_compare_2_);
   }
}
