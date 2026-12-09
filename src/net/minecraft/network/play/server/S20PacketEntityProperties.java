package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S20PacketEntityProperties extends Packet {
   private int field_149445_a;
   private final List field_149444_b = new ArrayList();

   public S20PacketEntityProperties() {
   }

   public S20PacketEntityProperties(int par1, Collection par2) {
      this.field_149445_a = par1;

      for (IAttributeInstance var4 : (Iterable<IAttributeInstance>)(Iterable)par2) {
         this.field_149444_b
            .add(new S20PacketEntityProperties.Snapshot(var4.getAttribute().getAttributeUnlocalizedName(), var4.getBaseValue(), var4.func_111122_c()));
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149445_a = data.readInt();
      int var2 = data.readInt();

      for (int var3 = 0; var3 < var2; var3++) {
         String var4 = data.readStringFromBuffer(64);
         double var5 = data.readDouble();
         ArrayList var7 = new ArrayList();
         short var8 = data.readShort();

         for (int var9 = 0; var9 < var8; var9++) {
            UUID var10 = new UUID(data.readLong(), data.readLong());
            var7.add(new AttributeModifier(var10, "Unknown synced attribute modifier", data.readDouble(), data.readByte()));
         }

         this.field_149444_b.add(new S20PacketEntityProperties.Snapshot(var4, var5, var7));
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149445_a);
      data.writeInt(this.field_149444_b.size());

      for (S20PacketEntityProperties.Snapshot var3 : (Iterable<S20PacketEntityProperties.Snapshot>)(Iterable)this.field_149444_b) {
         data.writeStringToBuffer(var3.func_151409_a());
         data.writeDouble(var3.func_151410_b());
         data.writeShort(var3.func_151408_c().size());

         for (AttributeModifier var5 : (Iterable<AttributeModifier>)(Iterable)var3.func_151408_c()) {
            data.writeLong(var5.getID().getMostSignificantBits());
            data.writeLong(var5.getID().getLeastSignificantBits());
            data.writeDouble(var5.getAmount());
            data.writeByte(var5.getOperation());
         }
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityProperties(this);
   }

   public int func_149442_c() {
      return this.field_149445_a;
   }

   public List func_149441_d() {
      return this.field_149444_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }

   public class Snapshot {
      private final String field_151412_b;
      private final double field_151413_c;
      private final Collection field_151411_d;

      public Snapshot(String par2, double par3, Collection par4) {
         this.field_151412_b = par2;
         this.field_151413_c = par3;
         this.field_151411_d = par4;
      }

      public String func_151409_a() {
         return this.field_151412_b;
      }

      public double func_151410_b() {
         return this.field_151413_c;
      }

      public Collection func_151408_c() {
         return this.field_151411_d;
      }
   }
}
