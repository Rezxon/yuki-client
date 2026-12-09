package net.minecraft.world.gen.structure;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MapGenStructureIO {
   private static final Logger logger = LogManager.getLogger();
   private static Map field_143040_a = new HashMap();
   private static Map field_143038_b = new HashMap();
   private static Map field_143039_c = new HashMap();
   private static Map field_143037_d = new HashMap();

   private static void registerStructure(Class var0, String var1) {
      field_143040_a.put(var1, var0);
      field_143038_b.put(var0, var1);
   }

   public static void registerStructureComponent(Class var0, String var1) {
      field_143039_c.put(var1, var0);
      field_143037_d.put(var0, var1);
   }

   public static String func_143033_a(StructureStart par1) {
      return (String)field_143038_b.get(par1.getClass());
   }

   public static String func_143036_a(StructureComponent par1) {
      return (String)field_143037_d.get(par1.getClass());
   }

   public static StructureStart func_143035_a(NBTTagCompound par1, World par2) {
      StructureStart var2 = null;

      try {
         Class var3 = (Class)field_143040_a.get(par1.getString("id"));
         if (var3 != null) {
            var2 = (StructureStart)var3.newInstance();
         }
      } catch (Exception var4) {
         logger.warn("Failed Start with id " + par1.getString("id"));
         var4.printStackTrace();
      }

      if (var2 != null) {
         var2.func_143020_a(par2, par1);
      } else {
         logger.warn("Skipping Structure with id " + par1.getString("id"));
      }

      return var2;
   }

   public static StructureComponent func_143032_b(NBTTagCompound par1, World par2) {
      StructureComponent var2 = null;

      try {
         Class var3 = (Class)field_143039_c.get(par1.getString("id"));
         if (var3 != null) {
            var2 = (StructureComponent)var3.newInstance();
         }
      } catch (Exception var4) {
         logger.warn("Failed Piece with id " + par1.getString("id"));
         var4.printStackTrace();
      }

      if (var2 != null) {
         var2.func_143009_a(par2, par1);
      } else {
         logger.warn("Skipping Piece with id " + par1.getString("id"));
      }

      return var2;
   }

   static {
      registerStructure(StructureMineshaftStart.class, "Mineshaft");
      registerStructure(MapGenVillage.Start.class, "Village");
      registerStructure(MapGenNetherBridge.Start.class, "Fortress");
      registerStructure(MapGenStronghold.Start.class, "Stronghold");
      registerStructure(MapGenScatteredFeature.Start.class, "Temple");
      StructureMineshaftPieces.registerStructurePieces();
      StructureVillagePieces.registerVillagePieces();
      StructureNetherBridgePieces.registerNetherFortressPieces();
      StructureStrongholdPieces.registerStrongholdPieces();
      ComponentScatteredFeaturePieces.registerScatteredFeaturePieces();
   }
}
