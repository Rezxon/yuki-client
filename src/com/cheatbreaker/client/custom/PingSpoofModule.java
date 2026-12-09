package com.cheatbreaker.client.custom;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Client-side ping spoofing.
 *
 * "/pingspoof &lt;Player&gt; &lt;Min-Max&gt;" makes the player's displayed ping oscillate
 * randomly inside the given range every ~6-7 seconds. Only local rendering is
 * affected (tab list, custom scoreboard, local /ping replies); keep-alive
 * latency packets sent to the server are never modified.
 */
public class PingSpoofModule {
   /** player name (lowercase) -> {min, max, current, lastChangeMillis} */
   private static final Map<String, long[]> PINGS = new ConcurrentHashMap<>();
   /** player name (lowercase) -> last real ping observed */
   private static final Map<String, Integer> LAST_REAL = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final Pattern PING_TEXT = Pattern.compile("(?i)(ping[^0-9]{0,16})(\\d+)(ms?)");

   public static void setPing(String player, int min, int max) {
      if (player == null || player.isEmpty()) return;
      int lo = Math.max(0, Math.min(min, max));
      int hi = Math.max(0, Math.max(min, max));
      PINGS.put(player.toLowerCase(), new long[]{lo, hi, -1L, 0L, 6500L});
   }

   public static void clearPing(String player) {
      if (player == null) return;
      PINGS.remove(player.toLowerCase());
      LAST_REAL.remove(player.toLowerCase());
   }

   /** Remove every ping spoof (Corgi parity: /pingspoof reset all). */
   public static void clearAll() {
      PINGS.clear();
      LAST_REAL.clear();
   }

   public static boolean hasPing(String player) {
      return player != null && PINGS.containsKey(player.toLowerCase());
   }

   public static int getRealPing(String player) {
      Integer v = LAST_REAL.get(player == null ? "" : player.toLowerCase());
      return v == null ? 0 : v;
   }

   /**
    * Oscillating displayed ping for a player. Re-rolls inside the configured
    * range every 6-7 seconds (randomised interval).
    */
   public static int displayedPing(String player, int realPing) {
      String key = player == null ? "" : player.toLowerCase();
      LAST_REAL.put(key, realPing);
      long[] state = PINGS.get(key);
      if (state == null) return realPing;

      int lo = (int) state[0];
      int hi = (int) state[1];
      long now = System.currentTimeMillis();
      long last = state[3];
      if (state[2] < 0L || last == 0L || now - last >= nextInterval(state)) {
         int span = hi - lo;
         int value = span <= 0 ? lo : lo + RNG.nextInt(span + 1);
         state[2] = value;
         state[3] = now;
         state[4] = 6000L + RNG.nextInt(1001); // 6000-7000 ms
      }
      return (int) state[2];
   }

   private static long nextInterval(long[] state) {
      return state.length > 4 && state[4] > 0 ? state[4] : 6500L;
   }

   /** Rewrite "ping ... 123ms" style scoreboard text using the spoofed value. */
   public static String spoofedPingText(String text, String playerName) {
      if (text == null || !hasPing(playerName)) return text;
      Matcher m = PING_TEXT.matcher(text);
      StringBuffer sb = new StringBuffer();
      boolean found = false;
      while (m.find()) {
         found = true;
         int real = 0;
         try {
            real = Integer.parseInt(m.group(2));
         } catch (NumberFormatException ignored) {
         }
         int disp = displayedPing(playerName, real);
         m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + disp + m.group(3)));
      }
      m.appendTail(sb);
      return found ? sb.toString() : text;
   }
}
