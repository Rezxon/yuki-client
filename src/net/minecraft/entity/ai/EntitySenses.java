package net.minecraft.entity.ai;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

public class EntitySenses {
   public EntityLiving entityObj;
   public List seenEntities = new ArrayList();
   public List unseenEntities = new ArrayList();

   public EntitySenses(EntityLiving par1) {
      this.entityObj = par1;
   }

   public void clearSensingCache() {
      this.seenEntities.clear();
      this.unseenEntities.clear();
   }

   public boolean canSee(Entity par1) {
      if (this.seenEntities.contains(par1)) {
         return true;
      } else if (this.unseenEntities.contains(par1)) {
         return false;
      } else {
         this.entityObj.worldObj.theProfiler.startSection("canSee");
         boolean var2 = this.entityObj.canEntityBeSeen(par1);
         this.entityObj.worldObj.theProfiler.endSection();
         if (var2) {
            this.seenEntities.add(par1);
         } else {
            this.unseenEntities.add(par1);
         }

         return var2;
      }
   }
}
