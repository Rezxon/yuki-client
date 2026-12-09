package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class S21PacketChunkData extends Packet {
   private int field_149284_a;
   private int field_149282_b;
   private int field_149283_c;
   private int field_149280_d;
   private byte[] field_149281_e;
   private byte[] field_149278_f;
   private boolean field_149279_g;
   private int field_149285_h;
   private static byte[] field_149286_i = new byte[196864];

   public S21PacketChunkData() {
   }

   public S21PacketChunkData(Chunk par1, boolean par2, int par3) {
      this.field_149284_a = par1.xPosition;
      this.field_149282_b = par1.zPosition;
      this.field_149279_g = par2;
      S21PacketChunkData.Extracted var4 = func_149269_a(par1, par2, par3);
      Deflater var5 = new Deflater(-1);
      this.field_149280_d = var4.field_150281_c;
      this.field_149283_c = var4.field_150280_b;

      try {
         this.field_149278_f = var4.field_150282_a;
         var5.setInput(var4.field_150282_a, 0, var4.field_150282_a.length);
         var5.finish();
         this.field_149281_e = new byte[var4.field_150282_a.length];
         this.field_149285_h = var5.deflate(this.field_149281_e);
      } finally {
         var5.end();
      }
   }

   public static int func_149275_c() {
      return 196864;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149284_a = data.readInt();
      this.field_149282_b = data.readInt();
      this.field_149279_g = data.readBoolean();
      this.field_149283_c = data.readShort();
      this.field_149280_d = data.readShort();
      this.field_149285_h = data.readInt();
      if (field_149286_i.length < this.field_149285_h) {
         field_149286_i = new byte[this.field_149285_h];
      }

      data.readBytes(field_149286_i, 0, this.field_149285_h);
      int var2 = 0;

      for (int var3 = 0; var3 < 16; var3++) {
         var2 += this.field_149283_c >> var3 & 1;
      }

      int var11 = 12288 * var2;
      if (this.field_149279_g) {
         var11 += 256;
      }

      this.field_149278_f = new byte[var11];
      Inflater var4 = new Inflater();
      var4.setInput(field_149286_i, 0, this.field_149285_h);

      try {
         var4.inflate(this.field_149278_f);
      } catch (DataFormatException var9) {
         throw new IOException("Bad compressed data format");
      } finally {
         var4.end();
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149284_a);
      data.writeInt(this.field_149282_b);
      data.writeBoolean(this.field_149279_g);
      data.writeShort((short)(this.field_149283_c & 65535));
      data.writeShort((short)(this.field_149280_d & 65535));
      data.writeInt(this.field_149285_h);
      data.writeBytes(this.field_149281_e, 0, this.field_149285_h);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleChunkData(this);
   }

   @Override
   public String serialize() {
      return String.format(
         "x=%d, z=%d, full=%b, sects=%d, add=%d, size=%d",
         this.field_149284_a,
         this.field_149282_b,
         this.field_149279_g,
         this.field_149283_c,
         this.field_149280_d,
         this.field_149285_h
      );
   }

   public byte[] func_149272_d() {
      return this.field_149278_f;
   }

   public static S21PacketChunkData.Extracted func_149269_a(Chunk par1, boolean par2, int par3) {
      int var3 = 0;
      ExtendedBlockStorage[] var4 = par1.getBlockStorageArray();
      int var5 = 0;
      S21PacketChunkData.Extracted var6 = new S21PacketChunkData.Extracted();
      byte[] var7 = field_149286_i;
      if (par2) {
         par1.sendUpdates = true;
      }

      for (int var8 = 0; var8 < var4.length; var8++) {
         if (var4[var8] != null && (!par2 || !var4[var8].isEmpty()) && (par3 & 1 << var8) != 0) {
            var6.field_150280_b |= 1 << var8;
            if (var4[var8].getBlockMSBArray() != null) {
               var6.field_150281_c |= 1 << var8;
               var5++;
            }
         }
      }

      for (int var11 = 0; var11 < var4.length; var11++) {
         if (var4[var11] != null && (!par2 || !var4[var11].isEmpty()) && (par3 & 1 << var11) != 0) {
            byte[] var9 = var4[var11].getBlockLSBArray();
            System.arraycopy(var9, 0, var7, var3, var9.length);
            var3 += var9.length;
         }
      }

      for (int var12 = 0; var12 < var4.length; var12++) {
         if (var4[var12] != null && (!par2 || !var4[var12].isEmpty()) && (par3 & 1 << var12) != 0) {
            NibbleArray var16 = var4[var12].getMetadataArray();
            System.arraycopy(var16.data, 0, var7, var3, var16.data.length);
            var3 += var16.data.length;
         }
      }

      for (int var13 = 0; var13 < var4.length; var13++) {
         if (var4[var13] != null && (!par2 || !var4[var13].isEmpty()) && (par3 & 1 << var13) != 0) {
            NibbleArray var17 = var4[var13].getBlocklightArray();
            System.arraycopy(var17.data, 0, var7, var3, var17.data.length);
            var3 += var17.data.length;
         }
      }

      if (!par1.worldObj.provider.hasNoSky) {
         for (int var14 = 0; var14 < var4.length; var14++) {
            if (var4[var14] != null && (!par2 || !var4[var14].isEmpty()) && (par3 & 1 << var14) != 0) {
               NibbleArray var18 = var4[var14].getSkylightArray();
               System.arraycopy(var18.data, 0, var7, var3, var18.data.length);
               var3 += var18.data.length;
            }
         }
      }

      if (var5 > 0) {
         for (int var15 = 0; var15 < var4.length; var15++) {
            if (var4[var15] != null && (!par2 || !var4[var15].isEmpty()) && var4[var15].getBlockMSBArray() != null && (par3 & 1 << var15) != 0) {
               NibbleArray var19 = var4[var15].getBlockMSBArray();
               System.arraycopy(var19.data, 0, var7, var3, var19.data.length);
               var3 += var19.data.length;
            }
         }
      }

      if (par2) {
         byte[] var10 = par1.getBiomeArray();
         System.arraycopy(var10, 0, var7, var3, var10.length);
         var3 += var10.length;
      }

      var6.field_150282_a = new byte[var3];
      System.arraycopy(var7, 0, var6.field_150282_a, 0, var3);
      return var6;
   }

   public int func_149273_e() {
      return this.field_149284_a;
   }

   public int func_149271_f() {
      return this.field_149282_b;
   }

   public int func_149276_g() {
      return this.field_149283_c;
   }

   public int func_149270_h() {
      return this.field_149280_d;
   }

   public boolean func_149274_i() {
      return this.field_149279_g;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }

   public static class Extracted {
      public byte[] field_150282_a;
      public int field_150280_b;
      public int field_150281_c;
   }
}
