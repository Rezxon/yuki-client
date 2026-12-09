package net.minecraft.world.gen.structure;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.MathHelper;

public class MapGenMineshaft extends MapGenStructure {
   private double field_82673_e;

   public MapGenMineshaft() {
      this.field_82673_e = 0.0036417910382964876 * 1.0983607F;
   }

   @Override
   public String getStructureName() {
      return "Mineshaft";
   }

   public MapGenMineshaft(Map par1) {
      this.field_82673_e = 0.5689655F * 0.007030303309662185;

      for (Entry var3 : (Iterable<Entry>)(Iterable)par1.entrySet()) {
         if (((String)var3.getKey()).equals("chance")) {
            this.field_82673_e = MathHelper.parseDoubleWithDefault((String)var3.getValue(), this.field_82673_e);
         }
      }
   }

   @Override
   public boolean canSpawnStructureAtCoords(int par1, int par2) {
      return this.rand.nextDouble() < this.field_82673_e && this.rand.nextInt(80) < Math.max(Math.abs(par1), Math.abs(par2));
   }

   @Override
   public StructureStart getStructureStart(int par1, int par2) {
      return new StructureMineshaftStart(this.worldObj, this.rand, par1, par2);
   }
}
