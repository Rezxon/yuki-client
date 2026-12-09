package com.cheatbreaker.client.util.font;

import com.cheatbreaker.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

public class StringCache extends Object2ObjectOpenHashMap {
   private StringCacheKey stringCacheKey = new StringCacheKey(null, 0, false);

   public CachedString method_302(String var1, int var2, boolean var3) {
      StringCacheKey.method_318(this.stringCacheKey, var1);
      StringCacheKey.method_317(this.stringCacheKey, var2);
      StringCacheKey.method_319(this.stringCacheKey, var3);
      return (CachedString)this.get(this.stringCacheKey);
   }
}
