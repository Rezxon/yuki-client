package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.ScorePlayerTeam;

public class S3EPacketTeams extends Packet {
   private String field_149320_a = "";
   private String field_149318_b = "";
   private String field_149319_c = "";
   private String field_149316_d = "";
   private Collection field_149317_e = new ArrayList();
   private int field_149314_f;
   private int field_149315_g;

   public S3EPacketTeams() {
   }

   public S3EPacketTeams(ScorePlayerTeam par1, int par2) {
      this.field_149320_a = par1.getRegisteredName();
      this.field_149314_f = par2;
      if (par2 == 0 || par2 == 2) {
         this.field_149318_b = par1.func_96669_c();
         this.field_149319_c = par1.getColorPrefix();
         this.field_149316_d = par1.getColorSuffix();
         this.field_149315_g = par1.func_98299_i();
      }

      if (par2 == 0) {
         this.field_149317_e.addAll(par1.getMembershipCollection());
      }
   }

   public S3EPacketTeams(ScorePlayerTeam par1, Collection par2, int par3) {
      if (par3 != 3 && par3 != 4) {
         throw new IllegalArgumentException("Method must be join or leave for player constructor");
      } else if (par2 != null && !par2.isEmpty()) {
         this.field_149314_f = par3;
         this.field_149320_a = par1.getRegisteredName();
         this.field_149317_e.addAll(par2);
      } else {
         throw new IllegalArgumentException("Players cannot be null/empty");
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149320_a = data.readStringFromBuffer(16);
      this.field_149314_f = data.readByte();
      if (this.field_149314_f == 0 || this.field_149314_f == 2) {
         this.field_149318_b = data.readStringFromBuffer(32);
         this.field_149319_c = data.readStringFromBuffer(16);
         this.field_149316_d = data.readStringFromBuffer(16);
         this.field_149315_g = data.readByte();
      }

      if (this.field_149314_f == 0 || this.field_149314_f == 3 || this.field_149314_f == 4) {
         short var2 = data.readShort();

         for (int var3 = 0; var3 < var2; var3++) {
            this.field_149317_e.add(data.readStringFromBuffer(40));
         }
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.field_149320_a);
      data.writeByte(this.field_149314_f);
      if (this.field_149314_f == 0 || this.field_149314_f == 2) {
         data.writeStringToBuffer(this.field_149318_b);
         data.writeStringToBuffer(this.field_149319_c);
         data.writeStringToBuffer(this.field_149316_d);
         data.writeByte(this.field_149315_g);
      }

      if (this.field_149314_f == 0 || this.field_149314_f == 3 || this.field_149314_f == 4) {
         data.writeShort(this.field_149317_e.size());

         for (String var3 : (Iterable<String>)(Iterable)this.field_149317_e) {
            data.writeStringToBuffer(var3);
         }
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleTeams(this);
   }

   public String func_149312_c() {
      return this.field_149320_a;
   }

   public String func_149306_d() {
      return this.field_149318_b;
   }

   public String func_149311_e() {
      return this.field_149319_c;
   }

   public String func_149309_f() {
      return this.field_149316_d;
   }

   public Collection func_149310_g() {
      return this.field_149317_e;
   }

   public int func_149307_h() {
      return this.field_149314_f;
   }

   public int func_149308_i() {
      return this.field_149315_g;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
