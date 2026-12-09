package net.minecraft.client.audio;

import com.google.common.collect.Maps;
import java.util.Map;

public enum SoundCategory {
   MASTER("master", 0),
   MUSIC("music", 1),
   RECORDS("record", 2),
   WEATHER("weather", 3),
   BLOCKS("block", 4),
   MOBS("hostile", 5),
   ANIMALS("neutral", 6),
   PLAYERS("player", 7),
   AMBIENT("ambient", 8);

   private static final Map field_147168_j = Maps.newHashMap();
   private static final Map field_147169_k = Maps.newHashMap();
   private final String categoryName;
   private final int categoryId;

   private SoundCategory(String par3, int par4) {
      this.categoryName = par3;
      this.categoryId = par4;
   }

   public String getCategoryName() {
      return this.categoryName;
   }

   public int getCategoryId() {
      return this.categoryId;
   }

   public static SoundCategory func_147154_a(String par1) {
      return (SoundCategory)field_147168_j.get(par1);
   }

   static {
      for (SoundCategory var3 : values()) {
         if (field_147168_j.containsKey(var3.getCategoryName()) || field_147169_k.containsKey(var3.getCategoryId())) {
            throw new Error("Clash in Sound Category ID & Name pools! Cannot insert " + var3);
         }

         field_147168_j.put(var3.getCategoryName(), var3);
         field_147169_k.put(var3.getCategoryId(), var3);
      }
   }
}
