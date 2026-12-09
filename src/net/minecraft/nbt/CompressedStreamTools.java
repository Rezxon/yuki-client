package net.minecraft.nbt;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;

public class CompressedStreamTools {
   public static NBTTagCompound readCompressed(InputStream par1) throws IOException {
      DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(par1)));

      NBTTagCompound var2;
      try {
         var2 = func_152456_a(var1, NBTSizeTracker.INFINITE);
      } finally {
         var1.close();
      }

      return var2;
   }

   public static void writeCompressed(NBTTagCompound par1, OutputStream par2) throws IOException {
      DataOutputStream var2 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(par2)));

      try {
         write(par1, var2);
      } finally {
         var2.close();
      }
   }

   public static NBTTagCompound decompress(byte[] var0, NBTSizeTracker var1) throws IOException {
      DataInputStream var2 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var0))));

      NBTTagCompound var3;
      try {
         var3 = func_152456_a(var2, var1);
      } finally {
         var2.close();
      }

      return var3;
   }

   public static byte[] compress(NBTTagCompound par1) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      DataOutputStream var2 = new DataOutputStream(new GZIPOutputStream(var1));

      try {
         write(par1, var2);
      } finally {
         var2.close();
      }

      return var1.toByteArray();
   }

   public static void safeWrite(NBTTagCompound par1, File par2) throws IOException {
      File var2 = new File(par2.getAbsolutePath() + "_tmp");
      if (var2.exists()) {
         var2.delete();
      }

      write(par1, var2);
      if (par2.exists()) {
         par2.delete();
      }

      if (par2.exists()) {
         throw new IOException("Failed to delete " + par2);
      } else {
         var2.renameTo(par2);
      }
   }

   public static void write(NBTTagCompound par1, File par2) throws IOException {
      DataOutputStream var2 = new DataOutputStream(new FileOutputStream(par2));

      try {
         write(par1, var2);
      } finally {
         var2.close();
      }
   }

   public static NBTTagCompound read(File par1) throws IOException {
      return readFromFile(par1, NBTSizeTracker.INFINITE);
   }

   public static NBTTagCompound readFromFile(File var0, NBTSizeTracker var1) throws IOException {
      if (!var0.exists()) {
         return null;
      } else {
         DataInputStream var2 = new DataInputStream(new FileInputStream(var0));

         NBTTagCompound var3;
         try {
            var3 = func_152456_a(var2, var1);
         } finally {
            var2.close();
         }

         return var3;
      }
   }

   public static NBTTagCompound read(DataInputStream par1) throws IOException {
      return func_152456_a(par1, NBTSizeTracker.INFINITE);
   }

   public static NBTTagCompound func_152456_a(DataInput par1, NBTSizeTracker par2) throws IOException {
      NBTBase var2 = func_152455_a(par1, 0, par2);
      if (var2 instanceof NBTTagCompound) {
         return (NBTTagCompound)var2;
      } else {
         throw new IOException("Root tag must be a named compound tag");
      }
   }

   public static void write(NBTTagCompound par1, DataOutput par2) throws IOException {
      writeTag(par1, par2);
   }

   private static void writeTag(NBTBase var0, DataOutput var1) throws IOException {
      var1.writeByte(var0.getId());
      if (var0.getId() != 0) {
         var1.writeUTF("");
         var0.write(var1);
      }
   }

   private static NBTBase func_152455_a(DataInput par1, int par2, NBTSizeTracker par3) throws IOException {
      byte var3 = par1.readByte();
      if (var3 == 0) {
         return new NBTTagEnd();
      } else {
         par1.readUTF();
         NBTBase var4 = NBTBase.createNewByType(var3);

         try {
            var4.read(par1, par2, par3);
            return var4;
         } catch (IOException var8) {
            CrashReport var6 = CrashReport.makeCrashReport(var8, "Loading NBT data");
            CrashReportCategory var7 = var6.makeCategory("NBT Tag");
            var7.addCrashSection("Tag name", "[UNNAMED TAG]");
            var7.addCrashSection("Tag type", var3);
            throw new ReportedException(var6);
         }
      }
   }
}
