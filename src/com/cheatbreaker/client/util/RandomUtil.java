package com.cheatbreaker.client.util;

import java.util.Random;

public class RandomUtil {
   private static final Random random = new Random();

   public static int method_162(int var0, int var1) {
      return random.nextInt(var1 + 1 - var0) + var0;
   }
}
