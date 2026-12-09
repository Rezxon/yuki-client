package net.minecraft.src;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;

public class RenderPlayerOF extends RenderPlayer {
   public static void register() {
      RenderManager var0 = RenderManager.instance;
      Map var1 = getMapRenderTypes(var0);
      if (var1 == null) {
         Config.warn("RenderPlayerOF init() failed: RenderManager.MapRenderTypes not found");
      } else {
         RenderPlayerOF var2 = new RenderPlayerOF();
         var2.setRenderManager(var0);
         var1.put(EntityPlayer.class, var2);
      }
   }

   public static Field[] method_181(Class var0, Class var1) {
      ArrayList var2 = new ArrayList();

      try {
         Field[] var3 = var0.getDeclaredFields();

         for (int var4 = 0; var4 < var3.length; var4++) {
            Field var5 = var3[var4];
            if (var5.getType() == var1) {
               var5.setAccessible(true);
               var2.add(var5);
            }
         }

         return (Field[])var2.toArray(new Field[var2.size()]);
      } catch (Exception var6) {
         return null;
      }
   }

   private static Map getMapRenderTypes(RenderManager rm) {
      try {
         Field[] var1 = method_181(RenderManager.class, Map.class);

         for (int var2 = 0; var2 < var1.length; var2++) {
            Field var3 = var1[var2];
            Map var4 = (Map)var3.get(rm);
            if (var4 != null) {
               Object var5 = var4.get(EntityPlayer.class);
               if (var5 instanceof RenderPlayer) {
                  return var4;
               }
            }
         }

         return null;
      } catch (Exception var6) {
         Config.warn("Error getting RenderManager.mapRenderTypes");
         Config.warn(var6.getClass().getName() + ": " + var6.getMessage());
         return null;
      }
   }
}
