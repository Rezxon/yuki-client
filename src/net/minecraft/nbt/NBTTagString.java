package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class NBTTagString extends NBTBase {
   private String data;

   public NBTTagString() {
      this.data = "";
   }

   public NBTTagString(String par1) {
      this.data = par1;
      if (par1 == null) {
         throw new IllegalArgumentException("Empty string not allowed");
      }
   }

   @Override
   public void write(DataOutput output) throws IOException {
      output.writeUTF(this.data);
   }

   @Override
   public void read(DataInput input, int depth, NBTSizeTracker sizeTracker) throws IOException {
      this.data = input.readUTF();
      sizeTracker.addSpaceRead((long)(16 * this.data.length()));
   }

   @Override
   public byte getId() {
      return 8;
   }

   @Override
   public String toString() {
      return "\"" + this.data + "\"";
   }

   @Override
   public NBTBase copy() {
      return new NBTTagString(this.data);
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!super.equals(p_equals_1_)) {
         return false;
      } else {
         NBTTagString var2 = (NBTTagString)p_equals_1_;
         return this.data == null && var2.data == null || this.data != null && this.data.equals(var2.data);
      }
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ this.data.hashCode();
   }

   @Override
   public String getString() {
      return this.data;
   }
}
