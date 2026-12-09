package com.cheatbreaker.client.util.cbagent;

public class CBAgentResources {
   @CBAgentByteArrayReference
   public static native byte[] getBytesNative(String var0);

   @CBAgentBooleanReference
   public static native boolean existsBytesNative(String var0);

   public static boolean existsBytes(String string) {
      boolean var1 = false;

      try {
         var1 = existsBytesNative(string);
      } catch (UnsatisfiedLinkError var3) {
      }

      return var1;
   }
}
