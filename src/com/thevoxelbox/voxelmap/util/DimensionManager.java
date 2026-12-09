package com.thevoxelbox.voxelmap.util;

import com.thevoxelbox.voxelmap.interfaces.IDimensionManager;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.world.WorldProvider;

public class DimensionManager implements IDimensionManager {
   public IVoxelMap master;
   public ArrayList<Dimension> dimensions;

   public DimensionManager(IVoxelMap master) {
      this.master = master;
      this.dimensions = new ArrayList<>();
   }

   @Override
   public ArrayList<Dimension> getDimensions() {
      return this.dimensions;
   }

   @Override
   public void populateDimensions() {
      this.dimensions.clear();

      for (int var1 = -1; var1 <= 1; var1++) {
         String var2 = "notLoaded";
         WorldProvider var3 = null;

         try {
            var3 = WorldProvider.getProviderForDimension(var1);
         } catch (Exception var11) {
            var3 = null;
         }

         if (var3 != null) {
            try {
               var2 = var3.getDimensionName();
            } catch (Exception var10) {
               var2 = "failedToLoad";
            }

            Dimension var4 = new Dimension(var2, var1);
            this.dimensions.add(var4);
         }
      }

      for (Waypoint var14 : this.master.getWaypointManager().getWaypoints()) {
         for (Integer var17 : var14.dimensions) {
            if (this.getDimensionByID(var17) == null) {
               String var5 = "notLoaded";
               WorldProvider var6 = null;

               try {
                  var6 = WorldProvider.getProviderForDimension(var17);
               } catch (Exception var9) {
                  var6 = null;
               }

               if (var6 != null) {
                  try {
                     var5 = var6.getDimensionName();
                  } catch (Exception var8) {
                     var5 = "failedToLoad";
                  }

                  Dimension var7 = new Dimension(var5, var17);
                  this.dimensions.add(var7);
               }
            }
         }
      }

      Collections.sort(this.dimensions, new Comparator<Dimension>() {
         public int compare(Dimension dim1, Dimension dim2) {
            return dim1.ID - dim2.ID;
         }
      });
   }

   @Override
   public void enteredDimension(int ID) {
      Dimension var2 = this.getDimensionByID(ID);
      if (var2 == null) {
         var2 = new Dimension("notLoaded", ID);
         this.dimensions.add(var2);
         Collections.sort(this.dimensions, new Comparator<Dimension>() {
            public int compare(Dimension dim1, Dimension dim2) {
               return dim1.ID - dim2.ID;
            }
         });
      }

      if (var2.name.equals("notLoaded") || var2.name.equals("failedToLoad")) {
         try {
            var2.name = Minecraft.getMinecraft().theWorld.provider.getDimensionName();
         } catch (Exception var4) {
            var2.name = "dimension " + ID + "(" + Minecraft.getMinecraft().theWorld.provider.getClass().getSimpleName() + ")";
         }
      }
   }

   @Override
   public Dimension getDimensionByID(int ID) {
      for (Dimension var3 : this.dimensions) {
         if (var3.ID == ID) {
            return var3;
         }
      }

      return null;
   }

   public Dimension getDimensionByName(String name) {
      for (Dimension var3 : this.dimensions) {
         if (var3.name.equals(name)) {
            return var3;
         }
      }

      return null;
   }
}
