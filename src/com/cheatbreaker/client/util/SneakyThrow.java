package com.cheatbreaker.client.util;

/**
 * Rethrows a checked exception without declaring it. Used where code compiled against the obfuscated jar called methods
 * whose throws clauses the obfuscator had stripped, so the exception propagates exactly as it did in the original build.
 */
public final class SneakyThrow {
   private SneakyThrow() {
   }

   @SuppressWarnings("unchecked")
   public static <T extends Throwable> RuntimeException sneakyThrow(Throwable t) throws T {
      throw (T)t;
   }
}
