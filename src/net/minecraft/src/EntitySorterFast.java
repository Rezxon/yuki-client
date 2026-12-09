package net.minecraft.src;

import java.util.Comparator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;

public class EntitySorterFast implements Comparator {
   private Entity entity;

   public EntitySorterFast(Entity par1Entity) {
      this.entity = par1Entity;
   }

   public void prepareToSort(WorldRenderer[] renderers, int countWorldRenderers) {
      for (int var3 = 0; var3 < countWorldRenderers; var3++) {
         WorldRenderer var4 = renderers[var3];
         var4.updateDistanceToEntitySquared(this.entity);
      }
   }

   public int compare(WorldRenderer par1WorldRenderer, WorldRenderer par2WorldRenderer) {
      float var3 = par1WorldRenderer.sortDistanceToEntitySquared;
      float var4 = par2WorldRenderer.sortDistanceToEntitySquared;
      return var3 == var4 ? 0 : (var3 > var4 ? 1 : -1);
   }

   @Override
   public int compare(Object par1Obj, Object par2Obj) {
      return this.compare((WorldRenderer)par1Obj, (WorldRenderer)par2Obj);
   }
}
