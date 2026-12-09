package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.world.World;

public class C02PacketUseEntity extends Packet {
   private int entityId;
   private C02PacketUseEntity.Action action;

   public C02PacketUseEntity() {
   }

   public C02PacketUseEntity(Entity par1, C02PacketUseEntity.Action par2) {
      this.entityId = par1.getEntityId();
      this.action = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.entityId = data.readInt();
      this.action = C02PacketUseEntity.Action.ACTIONS[data.readByte() % C02PacketUseEntity.Action.ACTIONS.length];
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.entityId);
      data.writeByte(this.action.id);
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processUseEntity(this);
   }

   public Entity getEntityFromWorld(World worldIn) {
      return worldIn.getEntityByID(this.entityId);
   }

   public C02PacketUseEntity.Action getAction() {
      return this.action;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }

   public static enum Action {
      INTERACT("INTERACT", 0, 0),
      ATTACK("ATTACK", 1, 1);

      private static final C02PacketUseEntity.Action[] ACTIONS = new C02PacketUseEntity.Action[values().length];
      private final int id;
      private static final C02PacketUseEntity.Action[] $VALUES = new C02PacketUseEntity.Action[]{INTERACT, ATTACK};
      private static final C02PacketUseEntity.Action[] $VALUES_2 = new C02PacketUseEntity.Action[]{INTERACT, ATTACK};

      private Action(String par3, int par4, int par5) {
         this.id = par5;
      }

      static {
         for (C02PacketUseEntity.Action var3 : values()) {
            ACTIONS[var3.id] = var3;
         }
      }
   }
}
