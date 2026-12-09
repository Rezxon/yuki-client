package net.minecraft.network.play.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S0CPacketSpawnPlayer extends Packet {
   private int field_148957_a;
   private GameProfile field_148955_b;
   private int field_148956_c;
   private int field_148953_d;
   private int field_148954_e;
   private byte field_148951_f;
   private byte field_148952_g;
   private int field_148959_h;
   private DataWatcher field_148960_i;
   private List field_148958_j;

   public S0CPacketSpawnPlayer() {
   }

   public S0CPacketSpawnPlayer(EntityPlayer par1) {
      this.field_148957_a = par1.getEntityId();
      this.field_148955_b = par1.getGameProfile();
      this.field_148956_c = MathHelper.floor_double(par1.posX * (double)32);
      this.field_148953_d = MathHelper.floor_double(par1.posY * (double)32);
      this.field_148954_e = MathHelper.floor_double(par1.posZ * (double)32);
      this.field_148951_f = (byte)((int)(par1.rotationYaw * (float)256 / (float)360));
      this.field_148952_g = (byte)((int)(par1.rotationPitch * (float)256 / (float)360));
      ItemStack var2 = par1.inventory.getCurrentItem();
      this.field_148959_h = var2 == null ? 0 : Item.getIdFromItem(var2.getItem());
      this.field_148960_i = par1.getDataWatcher();
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148957_a = data.readVarIntFromBuffer();
      UUID var2 = UUID.fromString(data.readStringFromBuffer(36));
      this.field_148955_b = new GameProfile(var2, data.readStringFromBuffer(16));
      int var3 = data.readVarIntFromBuffer();

      for (int var4 = 0; var4 < var3; var4++) {
         String var5 = data.readStringFromBuffer(32767);
         String var6 = data.readStringFromBuffer(32767);
         String var7 = data.readStringFromBuffer(32767);
         this.field_148955_b.getProperties().put(var5, new Property(var5, var6, var7));
      }

      this.field_148956_c = data.readInt();
      this.field_148953_d = data.readInt();
      this.field_148954_e = data.readInt();
      this.field_148951_f = data.readByte();
      this.field_148952_g = data.readByte();
      this.field_148959_h = data.readShort();
      this.field_148958_j = DataWatcher.readWatchedListFromPacketBuffer(data);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.field_148957_a);
      UUID var2 = this.field_148955_b.getId();
      data.writeStringToBuffer(var2 == null ? "" : var2.toString());
      data.writeStringToBuffer(this.field_148955_b.getName());
      data.writeVarIntToBuffer(this.field_148955_b.getProperties().size());

      for (Property var4 : this.field_148955_b.getProperties().values()) {
         data.writeStringToBuffer(var4.getName());
         data.writeStringToBuffer(var4.getValue());
         data.writeStringToBuffer(var4.getSignature());
      }

      data.writeInt(this.field_148956_c);
      data.writeInt(this.field_148953_d);
      data.writeInt(this.field_148954_e);
      data.writeByte(this.field_148951_f);
      data.writeByte(this.field_148952_g);
      data.writeShort(this.field_148959_h);
      this.field_148960_i.func_151509_a(data);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSpawnPlayer(this);
   }

   public List func_148944_c() {
      if (this.field_148958_j == null) {
         this.field_148958_j = this.field_148960_i.getAllWatched();
      }

      return this.field_148958_j;
   }

   @Override
   public String serialize() {
      return String.format(
         "id=%d, gameProfile='%s', x=%.2f, y=%.2f, z=%.2f, carried=%d",
         this.field_148957_a,
         this.field_148955_b,
         (float)this.field_148956_c / (float)32,
         (float)this.field_148953_d / (float)32,
         (float)this.field_148954_e / (float)32,
         this.field_148959_h
      );
   }

   public int func_148943_d() {
      return this.field_148957_a;
   }

   public GameProfile func_148948_e() {
      return this.field_148955_b;
   }

   public int func_148942_f() {
      return this.field_148956_c;
   }

   public int func_148949_g() {
      return this.field_148953_d;
   }

   public int func_148946_h() {
      return this.field_148954_e;
   }

   public byte func_148941_i() {
      return this.field_148951_f;
   }

   public byte func_148945_j() {
      return this.field_148952_g;
   }

   public int func_148947_k() {
      return this.field_148959_h;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
