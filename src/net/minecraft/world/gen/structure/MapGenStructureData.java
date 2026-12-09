package net.minecraft.world.gen.structure;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSavedData;

public class MapGenStructureData extends WorldSavedData {
   private NBTTagCompound field_143044_a = new NBTTagCompound();

   public MapGenStructureData(String par1) {
      super(par1);
   }

   @Override
   public void readFromNBT(NBTTagCompound par1) {
      this.field_143044_a = par1.getCompoundTag("Features");
   }

   @Override
   public void writeToNBT(NBTTagCompound par1) {
      par1.setTag("Features", this.field_143044_a);
   }

   public void func_143043_a(NBTTagCompound par1, int par2, int par3) {
      this.field_143044_a.setTag(func_143042_b(par2, par3), par1);
   }

   public static String func_143042_b(int par1, int par2) {
      return "[" + par1 + "," + par2 + "]";
   }

   public NBTTagCompound func_143041_a() {
      return this.field_143044_a;
   }
}
