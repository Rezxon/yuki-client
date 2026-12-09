package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NBTTagCompound extends NBTBase {
   private static final Logger logger = LogManager.getLogger();
   private Map tagMap = new HashMap();

   @Override
   public void write(DataOutput output) throws IOException {
      for (String var3 : (Iterable<String>)(Iterable)this.tagMap.keySet()) {
         NBTBase var4 = (NBTBase)this.tagMap.get(var3);
         writeEntry(var3, var4, output);
      }

      output.writeByte(0);
   }

   @Override
   public void read(DataInput input, int depth, NBTSizeTracker sizeTracker) throws IOException {
      if (depth > 512) {
         throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
      } else {
         this.tagMap.clear();

         byte var4;
         while ((var4 = readType(input, sizeTracker)) != 0) {
            String var5 = readKey(input, sizeTracker);
            sizeTracker.addSpaceRead((long)(16 * var5.length()));
            NBTBase var6 = readNBT(var4, var5, input, depth + 1, sizeTracker);
            this.tagMap.put(var5, var6);
         }
      }
   }

   public Set getKeySet() {
      return this.tagMap.keySet();
   }

   @Override
   public byte getId() {
      return 10;
   }

   public void setTag(String key, NBTBase value) {
      this.tagMap.put(key, value);
   }

   public void setByte(String key, byte value) {
      this.tagMap.put(key, new NBTTagByte(value));
   }

   public void setShort(String key, short value) {
      this.tagMap.put(key, new NBTTagShort(value));
   }

   public void setInteger(String key, int value) {
      this.tagMap.put(key, new NBTTagInt(value));
   }

   public void setLong(String key, long value) {
      this.tagMap.put(key, new NBTTagLong(value));
   }

   public void setFloat(String key, float value) {
      this.tagMap.put(key, new NBTTagFloat(value));
   }

   public void setDouble(String key, double value) {
      this.tagMap.put(key, new NBTTagDouble(value));
   }

   public void setString(String key, String value) {
      this.tagMap.put(key, new NBTTagString(value));
   }

   public void setByteArray(String key, byte[] value) {
      this.tagMap.put(key, new NBTTagByteArray(value));
   }

   public void setIntArray(String key, int[] value) {
      this.tagMap.put(key, new NBTTagIntArray(value));
   }

   public void setBoolean(String key, boolean value) {
      this.setByte(key, (byte)(value ? 1 : 0));
   }

   public NBTBase getTag(String key) {
      return (NBTBase)this.tagMap.get(key);
   }

   public byte getTagId(String key) {
      NBTBase var2 = (NBTBase)this.tagMap.get(key);
      return var2 != null ? var2.getId() : 0;
   }

   public boolean hasKey(String key) {
      return this.tagMap.containsKey(key);
   }

   public boolean hasKey(String key, int type) {
      byte var3 = this.getTagId(key);
      return var3 == type ? true : (type != 99 ? false : var3 == 1 || var3 == 2 || var3 == 3 || var3 == 4 || var3 == 5 || var3 == 6);
   }

   public byte getByte(String key) {
      try {
         return !this.tagMap.containsKey(key) ? 0 : ((NBTBase.NBTPrimitive)this.tagMap.get(key)).getByte();
      } catch (ClassCastException var3) {
         return 0;
      }
   }

   public short getShort(String key) {
      try {
         return !this.tagMap.containsKey(key) ? 0 : ((NBTBase.NBTPrimitive)this.tagMap.get(key)).getShort();
      } catch (ClassCastException var3) {
         return 0;
      }
   }

   public int getInteger(String key) {
      try {
         return !this.tagMap.containsKey(key) ? 0 : ((NBTBase.NBTPrimitive)this.tagMap.get(key)).getInt();
      } catch (ClassCastException var3) {
         return 0;
      }
   }

   public long getLong(String key) {
      try {
         return !this.tagMap.containsKey(key) ? 0L : ((NBTBase.NBTPrimitive)this.tagMap.get(key)).getLong();
      } catch (ClassCastException var3) {
         return 0L;
      }
   }

   public float getFloat(String key) {
      try {
         return !this.tagMap.containsKey(key) ? 0.0F : ((NBTBase.NBTPrimitive)this.tagMap.get(key)).getFloat();
      } catch (ClassCastException var3) {
         return 0.0F;
      }
   }

   public double getDouble(String key) {
      try {
         return !this.tagMap.containsKey(key) ? 0.0 : ((NBTBase.NBTPrimitive)this.tagMap.get(key)).getDouble();
      } catch (ClassCastException var3) {
         return 0.0;
      }
   }

   public String getString(String key) {
      try {
         return !this.tagMap.containsKey(key) ? "" : ((NBTBase)this.tagMap.get(key)).getString();
      } catch (ClassCastException var3) {
         return "";
      }
   }

   public byte[] getByteArray(String key) {
      try {
         return !this.tagMap.containsKey(key) ? new byte[0] : ((NBTTagByteArray)this.tagMap.get(key)).getByteArray();
      } catch (ClassCastException var3) {
         throw new ReportedException(this.createCrashReport(key, 7, var3));
      }
   }

   public int[] getIntArray(String key) {
      try {
         return !this.tagMap.containsKey(key) ? new int[0] : ((NBTTagIntArray)this.tagMap.get(key)).getIntArray();
      } catch (ClassCastException var3) {
         throw new ReportedException(this.createCrashReport(key, 11, var3));
      }
   }

   public NBTTagCompound getCompoundTag(String key) {
      try {
         return !this.tagMap.containsKey(key) ? new NBTTagCompound() : (NBTTagCompound)this.tagMap.get(key);
      } catch (ClassCastException var3) {
         throw new ReportedException(this.createCrashReport(key, 10, var3));
      }
   }

   public NBTTagList getTagList(String key, int type) {
      try {
         if (this.getTagId(key) != 9) {
            return new NBTTagList();
         } else {
            NBTTagList var3 = (NBTTagList)this.tagMap.get(key);
            return var3.tagCount() > 0 && var3.getTagType() != type ? new NBTTagList() : var3;
         }
      } catch (ClassCastException var4) {
         throw new ReportedException(this.createCrashReport(key, 9, var4));
      }
   }

   public boolean getBoolean(String key) {
      return this.getByte(key) != 0;
   }

   public void removeTag(String key) {
      this.tagMap.remove(key);
   }

   @Override
   public String toString() {
      String var1 = "{";

      for (String var2 : (Iterable<String>)(Iterable)this.tagMap.keySet()) {
         var1 = var1 + var2 + ':' + this.tagMap.get(var2) + ',';
      }

      return var1 + "}";
   }

   public boolean hasNoTags() {
      return this.tagMap.isEmpty();
   }

   private CrashReport createCrashReport(final String par1, final int par2, ClassCastException par3) {
      CrashReport var4 = CrashReport.makeCrashReport(par3, "Reading NBT data");
      CrashReportCategory var5 = var4.makeCategoryDepth("Corrupt NBT tag", 1);
      var5.addCrashSectionCallable("Tag type found", new Callable() {
         public String call() {
            return NBTBase.NBT_TYPES[((NBTBase)NBTTagCompound.this.tagMap.get(par1)).getId()];
         }
      });
      var5.addCrashSectionCallable("Tag type expected", new Callable() {
         public String call() {
            return NBTBase.NBT_TYPES[par2];
         }
      });
      var5.addCrashSection("Tag name", par1);
      return var4;
   }

   @Override
   public NBTBase copy() {
      NBTTagCompound var1 = new NBTTagCompound();

      for (String var3 : (Iterable<String>)(Iterable)this.tagMap.keySet()) {
         var1.setTag(var3, ((NBTBase)this.tagMap.get(var3)).copy());
      }

      return var1;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (super.equals(p_equals_1_)) {
         NBTTagCompound var2 = (NBTTagCompound)p_equals_1_;
         return this.tagMap.entrySet().equals(var2.tagMap.entrySet());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ this.tagMap.hashCode();
   }

   private static void writeEntry(String name, NBTBase data, DataOutput output) throws IOException {
      output.writeByte(data.getId());
      if (data.getId() != 0) {
         output.writeUTF(name);
         data.write(output);
      }
   }

   private static byte readType(DataInput input, NBTSizeTracker sizeTracker) throws IOException {
      return input.readByte();
   }

   private static String readKey(DataInput input, NBTSizeTracker sizeTracker) throws IOException {
      return input.readUTF();
   }

   public static NBTBase readNBT(byte id, String key, DataInput input, int depth, NBTSizeTracker sizeTracker) {
      NBTBase var5 = NBTBase.createNewByType(id);

      try {
         var5.read(input, depth, sizeTracker);
         return var5;
      } catch (IOException var9) {
         CrashReport var7 = CrashReport.makeCrashReport(var9, "Loading NBT data");
         CrashReportCategory var8 = var7.makeCategory("NBT Tag");
         var8.addCrashSection("Tag name", key);
         var8.addCrashSection("Tag type", id);
         throw new ReportedException(var7);
      }
   }
}
