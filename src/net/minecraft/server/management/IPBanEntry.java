package net.minecraft.server.management;

import com.google.gson.JsonObject;
import java.util.Date;

public class IPBanEntry extends BanEntry {
   public IPBanEntry(String par1) {
      this(par1, (Date)null, (String)null, (Date)null, (String)null);
   }

   public IPBanEntry(String par1, Date par2, String par3, Date par4, String par5) {
      super(par1, par2, par3, par4, par5);
   }

   public IPBanEntry(JsonObject par1) {
      super(func_152647_b(par1), par1);
   }

   private static String func_152647_b(JsonObject par1) {
      return par1.has("ip") ? par1.get("ip").getAsString() : null;
   }

   @Override
   public void onSerialization(JsonObject data) {
      if (this.getValue() != null) {
         data.addProperty("ip", (String)this.getValue());
         super.onSerialization(data);
      }
   }
}
