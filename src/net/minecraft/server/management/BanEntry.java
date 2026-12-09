package net.minecraft.server.management;

import com.google.gson.JsonObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class BanEntry extends UserListEntry {
   public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
   public final Date banStartDate;
   public final String bannedBy;
   public final Date banEndDate;
   public final String reason;

   public BanEntry(Object par1, Date par2, String par3, Date par4, String par5) {
      super(par1);
      this.banStartDate = par2 == null ? new Date() : par2;
      this.bannedBy = par3 == null ? "(Unknown)" : par3;
      this.banEndDate = par4;
      this.reason = par5 == null ? "Banned by an operator." : par5;
   }

   public BanEntry(Object par1, JsonObject par2) {
      super(par1, par2);

      Date var3;
      try {
         var3 = par2.has("created") ? dateFormat.parse(par2.get("created").getAsString()) : new Date();
      } catch (ParseException var7) {
         var3 = new Date();
      }

      this.banStartDate = var3;
      this.bannedBy = par2.has("source") ? par2.get("source").getAsString() : "(Unknown)";

      Date var4;
      try {
         var4 = par2.has("expires") ? dateFormat.parse(par2.get("expires").getAsString()) : null;
      } catch (ParseException var6) {
         var4 = null;
      }

      this.banEndDate = var4;
      this.reason = par2.has("reason") ? par2.get("reason").getAsString() : "Banned by an operator.";
   }

   public Date getBanEndDate() {
      return this.banEndDate;
   }

   public String getBanReason() {
      return this.reason;
   }

   @Override
   public boolean hasBanExpired() {
      return this.banEndDate == null ? false : this.banEndDate.before(new Date());
   }

   @Override
   public void onSerialization(JsonObject data) {
      data.addProperty("created", dateFormat.format(this.banStartDate));
      data.addProperty("source", this.bannedBy);
      data.addProperty("expires", this.banEndDate == null ? "forever" : dateFormat.format(this.banEndDate));
      data.addProperty("reason", this.reason);
   }
}
