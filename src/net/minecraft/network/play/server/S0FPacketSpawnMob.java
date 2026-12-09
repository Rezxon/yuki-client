package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S0FPacketSpawnMob extends Packet {
   private int field_149042_a;
   private int field_149040_b;
   private int field_149041_c;
   private int field_149038_d;
   private int field_149039_e;
   private int field_149036_f;
   private int field_149037_g;
   private int field_149047_h;
   private byte field_149048_i;
   private byte field_149045_j;
   private byte field_149046_k;
   private DataWatcher field_149043_l;
   private List field_149044_m;

   public S0FPacketSpawnMob() {
   }

   public S0FPacketSpawnMob(EntityLivingBase par1) {
      this.field_149042_a = par1.getEntityId();
      this.field_149040_b = (byte)EntityList.getEntityID(par1);
      this.field_149041_c = par1.myEntitySize.multiplyBy32AndRound(par1.posX);
      this.field_149038_d = MathHelper.floor_double(par1.posY * (double)32);
      this.field_149039_e = par1.myEntitySize.multiplyBy32AndRound(par1.posZ);
      this.field_149048_i = (byte)((int)(par1.rotationYaw * (float)256 / (float)360));
      this.field_149045_j = (byte)((int)(par1.rotationPitch * (float)256 / (float)360));
      this.field_149046_k = (byte)((int)(par1.rotationYawHead * (float)256 / (float)360));
      double var2 = 3.052173881404567 * 1.2777778F;
      double var4 = par1.motionX;
      double var6 = par1.motionY;
      double var8 = par1.motionZ;
      if (var4 < -var2) {
         var4 = -var2;
      }

      if (var6 < -var2) {
         var6 = -var2;
      }

      if (var8 < -var2) {
         var8 = -var2;
      }

      if (var4 > var2) {
         var4 = var2;
      }

      if (var6 > var2) {
         var6 = var2;
      }

      if (var8 > var2) {
         var8 = var2;
      }

      this.field_149036_f = (int)(var4 * (double)8000);
      this.field_149037_g = (int)(var6 * (double)8000);
      this.field_149047_h = (int)(var8 * (double)8000);
      this.field_149043_l = par1.getDataWatcher();
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149042_a = data.readVarIntFromBuffer();
      this.field_149040_b = data.readByte() & 255;
      this.field_149041_c = data.readInt();
      this.field_149038_d = data.readInt();
      this.field_149039_e = data.readInt();
      this.field_149048_i = data.readByte();
      this.field_149045_j = data.readByte();
      this.field_149046_k = data.readByte();
      this.field_149036_f = data.readShort();
      this.field_149037_g = data.readShort();
      this.field_149047_h = data.readShort();
      this.field_149044_m = DataWatcher.readWatchedListFromPacketBuffer(data);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.field_149042_a);
      data.writeByte(this.field_149040_b & 0xFF);
      data.writeInt(this.field_149041_c);
      data.writeInt(this.field_149038_d);
      data.writeInt(this.field_149039_e);
      data.writeByte(this.field_149048_i);
      data.writeByte(this.field_149045_j);
      data.writeByte(this.field_149046_k);
      data.writeShort(this.field_149036_f);
      data.writeShort(this.field_149037_g);
      data.writeShort(this.field_149047_h);
      this.field_149043_l.func_151509_a(data);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSpawnMob(this);
   }

   public List func_149027_c() {
      if (this.field_149044_m == null) {
         this.field_149044_m = this.field_149043_l.getAllWatched();
      }

      return this.field_149044_m;
   }

   @Override
   public String serialize() {
      return String.format(
         "id=%d, type=%d, x=%.2f, y=%.2f, z=%.2f, xd=%.2f, yd=%.2f, zd=%.2f",
         this.field_149042_a,
         this.field_149040_b,
         (float)this.field_149041_c / (float)32,
         (float)this.field_149038_d / (float)32,
         (float)this.field_149039_e / (float)32,
         (float)this.field_149036_f / (float)8000,
         (float)this.field_149037_g / (float)8000,
         (float)this.field_149047_h / (float)8000
      );
   }

   public int func_149024_d() {
      return this.field_149042_a;
   }

   public int func_149025_e() {
      return this.field_149040_b;
   }

   public int func_149023_f() {
      return this.field_149041_c;
   }

   public int func_149034_g() {
      return this.field_149038_d;
   }

   public int func_149029_h() {
      return this.field_149039_e;
   }

   public int func_149026_i() {
      return this.field_149036_f;
   }

   public int func_149033_j() {
      return this.field_149037_g;
   }

   public int func_149031_k() {
      return this.field_149047_h;
   }

   public byte func_149028_l() {
      return this.field_149048_i;
   }

   public byte func_149030_m() {
      return this.field_149045_j;
   }

   public byte func_149032_n() {
      return this.field_149046_k;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
