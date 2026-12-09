package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

public class NBTTagByteArray extends NBTBase {
   private byte[] byteArray;

   public NBTTagByteArray() {
   }

   public NBTTagByteArray(byte[] par1) {
      this.byteArray = par1;
   }

   @Override
   public void write(DataOutput output) throws IOException {
      output.writeInt(this.byteArray.length);
      output.write(this.byteArray);
   }

   @Override
   public void read(DataInput input, int depth, NBTSizeTracker sizeTracker) throws IOException {
      int var4 = input.readInt();
      sizeTracker.addSpaceRead((long)(8 * var4));
      this.byteArray = new byte[var4];
      input.readFully(this.byteArray);
   }

   @Override
   public byte getId() {
      return 7;
   }

   @Override
   public String toString() {
      return "[" + this.byteArray.length + " bytes]";
   }

   @Override
   public NBTBase copy() {
      byte[] var1 = new byte[this.byteArray.length];
      System.arraycopy(this.byteArray, 0, var1, 0, this.byteArray.length);
      return new NBTTagByteArray(var1);
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      return super.equals(p_equals_1_) ? Arrays.equals(this.byteArray, ((NBTTagByteArray)p_equals_1_).byteArray) : false;
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ Arrays.hashCode(this.byteArray);
   }

   public byte[] getByteArray() {
      return this.byteArray;
   }
}
