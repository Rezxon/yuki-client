package net.minecraft.network.play.server;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class S22PacketMultiBlockChange extends Packet {
   private static final Logger logger_2 = LogManager.getLogger();
   private ChunkCoordIntPair field_148925_b;
   private byte[] field_148926_c;
   private int field_148924_d;

   public S22PacketMultiBlockChange() {
   }

   public S22PacketMultiBlockChange(int par1, short[] par2, Chunk par3) {
      this.field_148925_b = new ChunkCoordIntPair(par3.xPosition, par3.zPosition);
      this.field_148924_d = par1;
      int var4 = 4 * par1;

      try {
         ByteArrayOutputStream var5 = new ByteArrayOutputStream(var4);
         DataOutputStream var6 = new DataOutputStream(var5);

         for (int var7 = 0; var7 < par1; var7++) {
            int var8 = par2[var7] >> 12 & 15;
            int var9 = par2[var7] >> 8 & 15;
            int var10 = par2[var7] & 255;
            var6.writeShort(par2[var7]);
            var6.writeShort((short)((Block.getIdFromBlock(par3.getBlock(var8, var10, var9)) & 4095) << 4 | par3.getBlockMetadata(var8, var10, var9) & 15));
         }

         this.field_148926_c = var5.toByteArray();
         if (this.field_148926_c.length != var4) {
            throw new RuntimeException("Expected length " + var4 + " doesn't match received length " + this.field_148926_c.length);
         }
      } catch (IOException var11) {
         logger_2.error("Couldn't create bulk block update packet", var11);
         this.field_148926_c = null;
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148925_b = new ChunkCoordIntPair(data.readInt(), data.readInt());
      this.field_148924_d = data.readShort() & '\uffff';
      int var2 = data.readInt();
      if (var2 > 0) {
         this.field_148926_c = new byte[var2];
         data.readBytes(this.field_148926_c);
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_148925_b.chunkXPos);
      data.writeInt(this.field_148925_b.chunkZPos);
      data.writeShort((short)this.field_148924_d);
      if (this.field_148926_c != null) {
         data.writeInt(this.field_148926_c.length);
         data.writeBytes(this.field_148926_c);
      } else {
         data.writeInt(0);
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleMultiBlockChange(this);
   }

   @Override
   public String serialize() {
      return String.format("xc=%d, zc=%d, count=%d", this.field_148925_b.chunkXPos, this.field_148925_b.chunkZPos, this.field_148924_d);
   }

   public ChunkCoordIntPair func_148920_c() {
      return this.field_148925_b;
   }

   public byte[] func_148921_d() {
      return this.field_148926_c;
   }

   public int func_148922_e() {
      return this.field_148924_d;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
