package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NBTTagList extends NBTBase {
   private List tagList = new ArrayList();
   private byte tagType = 0;

   @Override
   public void write(DataOutput output) throws IOException {
      if (!this.tagList.isEmpty()) {
         this.tagType = ((NBTBase)this.tagList.get(0)).getId();
      } else {
         this.tagType = 0;
      }

      output.writeByte(this.tagType);
      output.writeInt(this.tagList.size());

      for (int var2 = 0; var2 < this.tagList.size(); var2++) {
         ((NBTBase)this.tagList.get(var2)).write(output);
      }
   }

   @Override
   public void read(DataInput input, int depth, NBTSizeTracker sizeTracker) throws IOException {
      if (depth > 512) {
         throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
      } else {
         sizeTracker.addSpaceRead(8L);
         this.tagType = input.readByte();
         int var4 = input.readInt();
         this.tagList = new ArrayList();

         for (int var5 = 0; var5 < var4; var5++) {
            NBTBase var6 = NBTBase.createNewByType(this.tagType);
            var6.read(input, depth + 1, sizeTracker);
            this.tagList.add(var6);
         }
      }
   }

   @Override
   public byte getId() {
      return 9;
   }

   @Override
   public String toString() {
      String var1 = "[";
      int var2 = 0;

      for (NBTBase var4 : (Iterable<NBTBase>)(Iterable)this.tagList) {
         var1 = var1 + "" + var2 + ':' + var4 + ',';
         var2++;
      }

      return var1 + "]";
   }

   public void appendTag(NBTBase par1) {
      if (this.tagType == 0) {
         this.tagType = par1.getId();
      } else if (this.tagType != par1.getId()) {
         System.err.println("WARNING: Adding mismatching tag types to tag list");
         return;
      }

      this.tagList.add(par1);
   }

   public void setTag(int i, NBTBase par2) {
      if (i >= 0 && i < this.tagList.size()) {
         if (this.tagType == 0) {
            this.tagType = par2.getId();
         } else if (this.tagType != par2.getId()) {
            System.err.println("WARNING: Adding mismatching tag types to tag list");
            return;
         }

         this.tagList.set(i, par2);
      } else {
         System.err.println("WARNING: index out of bounds to set tag in tag list");
      }
   }

   public NBTBase removeTag(int i) {
      return (NBTBase)this.tagList.remove(i);
   }

   public NBTTagCompound getCompoundTagAt(int i) {
      if (i >= 0 && i < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(i);
         return var2.getId() == 10 ? (NBTTagCompound)var2 : new NBTTagCompound();
      } else {
         return new NBTTagCompound();
      }
   }

   public int[] getIntArrayAt(int i) {
      if (i >= 0 && i < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(i);
         return var2.getId() == 11 ? ((NBTTagIntArray)var2).getIntArray() : new int[0];
      } else {
         return new int[0];
      }
   }

   public double getDoubleAt(int i) {
      if (i >= 0 && i < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(i);
         return var2.getId() == 6 ? ((NBTTagDouble)var2).getDouble() : 0.0;
      } else {
         return 0.0;
      }
   }

   public float getFloatAt(int i) {
      if (i >= 0 && i < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(i);
         return var2.getId() == 5 ? ((NBTTagFloat)var2).getFloat() : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public String getStringTagAt(int i) {
      if (i >= 0 && i < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(i);
         return var2.getId() == 8 ? var2.getString() : var2.toString();
      } else {
         return "";
      }
   }

   public int tagCount() {
      return this.tagList.size();
   }

   @Override
   public NBTBase copy() {
      NBTTagList var1 = new NBTTagList();
      var1.tagType = this.tagType;

      for (NBTBase var3 : (Iterable<NBTBase>)(Iterable)this.tagList) {
         NBTBase var4 = var3.copy();
         var1.tagList.add(var4);
      }

      return var1;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (super.equals(p_equals_1_)) {
         NBTTagList var2 = (NBTTagList)p_equals_1_;
         if (this.tagType == var2.tagType) {
            return this.tagList.equals(var2.tagList);
         }
      }

      return false;
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ this.tagList.hashCode();
   }

   public int getTagType() {
      return this.tagType;
   }
}
