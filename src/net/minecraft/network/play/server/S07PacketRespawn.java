package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

public class S07PacketRespawn extends Packet {
   private int field_149088_a;
   private EnumDifficulty field_149086_b;
   private WorldSettings.GameType field_149087_c;
   private WorldType field_149085_d;

   public S07PacketRespawn() {
   }

   public S07PacketRespawn(int par1, EnumDifficulty par2, WorldType par3, WorldSettings.GameType par4) {
      this.field_149088_a = par1;
      this.field_149086_b = par2;
      this.field_149087_c = par4;
      this.field_149085_d = par3;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleRespawn(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149088_a = data.readInt();
      this.field_149086_b = EnumDifficulty.getDifficultyEnum(data.readUnsignedByte());
      this.field_149087_c = WorldSettings.GameType.getByID(data.readUnsignedByte());
      this.field_149085_d = WorldType.parseWorldType(data.readStringFromBuffer(16));
      if (this.field_149085_d == null) {
         this.field_149085_d = WorldType.DEFAULT;
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149088_a);
      data.writeByte(this.field_149086_b.getDifficultyId());
      data.writeByte(this.field_149087_c.getID());
      data.writeStringToBuffer(this.field_149085_d.getWorldTypeName());
   }

   public int func_149082_c() {
      return this.field_149088_a;
   }

   public EnumDifficulty func_149081_d() {
      return this.field_149086_b;
   }

   public WorldSettings.GameType func_149083_e() {
      return this.field_149087_c;
   }

   public WorldType func_149080_f() {
      return this.field_149085_d;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
