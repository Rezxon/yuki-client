package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.world.EnumDifficulty;

public class C15PacketClientSettings extends Packet {
   private String lang;
   private int view;
   private EntityPlayer.EnumChatVisibility chatVisibility;
   private boolean enableColors;
   private EnumDifficulty difficulty;
   private boolean showCape;

   public C15PacketClientSettings() {
   }

   public C15PacketClientSettings(String par1, int par2, EntityPlayer.EnumChatVisibility par3, boolean par4, EnumDifficulty par5, boolean par6) {
      this.lang = par1;
      this.view = par2;
      this.chatVisibility = par3;
      this.enableColors = par4;
      this.difficulty = par5;
      this.showCape = par6;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.lang = data.readStringFromBuffer(7);
      this.view = data.readByte();
      this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility(data.readByte());
      this.enableColors = data.readBoolean();
      this.difficulty = EnumDifficulty.getDifficultyEnum(data.readByte());
      this.showCape = data.readBoolean();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.lang);
      data.writeByte(this.view);
      data.writeByte(this.chatVisibility.getChatVisibility());
      data.writeBoolean(this.enableColors);
      data.writeByte(this.difficulty.getDifficultyId());
      data.writeBoolean(this.showCape);
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processClientSettings(this);
   }

   public String getLang() {
      return this.lang;
   }

   public int getView() {
      return this.view;
   }

   public EntityPlayer.EnumChatVisibility getChatVisibility() {
      return this.chatVisibility;
   }

   public boolean isColorsEnabled() {
      return this.enableColors;
   }

   public EnumDifficulty getDifficulty() {
      return this.difficulty;
   }

   public boolean isShowCape() {
      return this.showCape;
   }

   @Override
   public String serialize() {
      return String.format(
         "lang='%s', view=%d, chat=%s, col=%b, difficulty=%s, cape=%b",
         this.lang,
         this.view,
         this.chatVisibility,
         this.enableColors,
         this.difficulty,
         this.showCape
      );
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
