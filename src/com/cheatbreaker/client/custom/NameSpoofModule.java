package com.cheatbreaker.client.custom;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.src.CapeUtils;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;

/**
 * Client-side name spoofing.
 *
 * "/namespoof &lt;Real&gt; &lt;Spoofed&gt;" (or "/ns") makes the player whose real IGN
 * is {@code Real} render with the display name {@code Spoofed} in the tab list,
 * over-head name tags, scoreboards, GUI/chest titles, item tooltips and chat.
 * Rendered text uses a case-insensitive substring match, so "Results: Real"
 * is rewritten too. Chat keeps the plain spoofed IGN: any {@code &3}-style
 * colour codes are stripped there. {@code /namespoof resetall} clears every
 * spoof at once.
 *
 * The spoofed name inherits the target IGN's Mojang skin + cape by resolving
 * the real profile UUID through the session service (fillProfileProperties)
 * and loading the returned textures.
 *
 * Configuration is cached locally in {@code config/namespoofs.json}, so it
 * survives restarts and launcher updates without shipping any credentials.
 */
public class NameSpoofModule {

   /** real name (lowercase) -> formatted display name */
   public static final Map<String, String> SPOOFS = new ConcurrentHashMap<>();
   /** real name (lowercase) -> target IGN whose skin is inherited */
   private static final Map<String, String> TARGETS = new ConcurrentHashMap<>();
   /** real name (lowercase) -> skin ResourceLocation inherited from the target IGN */
   private static final Map<String, ResourceLocation> SKINS = new ConcurrentHashMap<>();
   /** real name (lowercase) -> cape ResourceLocation inherited from the target IGN */
   private static final Map<String, ResourceLocation> CAPES = new ConcurrentHashMap<>();
   /** real name (lowercase) -> target currently being resolved, for stale-result rejection */
   private static final Map<String, String> IN_FLIGHT = new ConcurrentHashMap<>();
   /** target IGN/UUID (lowercase) -> Supabase skin metadata from config/skins.json */
   private static final Map<String, SkinEntry> REMOTE_SKINS = new ConcurrentHashMap<>();
   /** ResourceLocation reference counts so shared textures are not deleted early. */
   private static final Map<ResourceLocation, Integer> TEXTURE_REFS = new ConcurrentHashMap<>();
   private static final ExecutorService EXEC = Executors.newFixedThreadPool(2, new java.util.concurrent.ThreadFactory() {
      private int seq;

      @Override
      public synchronized Thread newThread(Runnable r) {
         Thread t = new Thread(r, "YukiNameSpoof-" + (++seq));
         t.setDaemon(true);
         return t;
      }
   });
   private static volatile boolean loaded;
   /** Chat uses word boundaries; rendered GUI/tooltip text uses plain substring matching. */
   private static volatile NamePatternCache chatPatternCache;
   private static volatile NamePatternCache renderedPatternCache;

   private static final class NamePatternCache {
      private final String signature;
      private final Pattern pattern;

      private NamePatternCache(String signature, Pattern pattern) {
         this.signature = signature;
         this.pattern = pattern;
      }
   }

   /** One Supabase-resolved skin/cape assignment (classic model only). */
   private static final class SkinEntry {
      private final String targetName;
      private final String targetUuid;
      private final String skinUrl;
      private final String skinSha256;
      private final String capeUrl;

      private SkinEntry(JsonObject o) {
         this.targetName = string(o, "targetName");
         this.targetUuid = string(o, "targetUuid");
         this.skinUrl = string(o, "skinUrl");
         this.skinSha256 = string(o, "skinSha256");
         this.capeUrl = string(o, "capeUrl");
      }

      private static String string(JsonObject o, String key) {
         if (o == null || !o.has(key) || o.get(key).isJsonNull()) return null;
         return o.get(key).getAsString();
      }
   }

   private static boolean isFormatCode(char c) {
      return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')
            || c == 'k' || c == 'l' || c == 'm' || c == 'n' || c == 'o' || c == 'r';
   }

   /** Translate '&' colour codes to the section sign used by the font renderer. */
   public static String format(String raw) {
      if (raw == null) return null;
      StringBuilder sb = new StringBuilder(raw.length());
      for (int i = 0; i < raw.length(); i++) {
         char c = raw.charAt(i);
         if (c == '&' && i + 1 < raw.length()) {
            char e = Character.toLowerCase(raw.charAt(i + 1));
            if (isFormatCode(e)) {
               sb.append('\u00a7').append(e);
               i++;
            } else {
               sb.append(c);
            }
         } else {
            sb.append(c);
         }
      }
      return sb.toString();
   }

   /**
    * The plain IGN to use for texture lookup. Strips both '&amp;x' input codes and
    * already-formatted '§x' codes, so "&amp;3Xahh" inherits Xahh's skin/cape while
    * still rendering blue. IGNs cannot contain spaces, so extra display text is
    * dropped from the lookup target.
    */
   private static String stripCodes(String s) {
      if (s == null) return null;
      StringBuilder sb = new StringBuilder(s.length());
      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         if ((c == '&' || c == '\u00a7') && i + 1 < s.length()) {
            char e = Character.toLowerCase(s.charAt(i + 1));
            if (isFormatCode(e)) {
               i++;
               continue;
            }
         }
         sb.append(c);
      }
      String cleaned = StringUtils.stripControlCodes(sb.toString()).trim();
      int space = cleaned.indexOf(' ');
      return space > 0 ? cleaned.substring(0, space) : cleaned;
   }

   /** Display name for a real IGN (already colour-formatted), or the IGN itself. */
   public static String getDisplayName(String realName) {
      if (realName == null) return null;
      ensureLoaded();
      String spoofed = SPOOFS.get(realName.toLowerCase());
      return spoofed == null ? realName : spoofed;
   }

   public static boolean hasSpoof(String realName) {
      if (realName == null) return false;
      ensureLoaded();
      return SPOOFS.containsKey(realName.toLowerCase());
   }

   /** Skin to render for a player whose real IGN is {@code realName}, or null. */
   public static ResourceLocation getSpoofedSkin(String realName) {
      if (realName == null) return null;
      ensureLoaded();
      return SKINS.get(realName.toLowerCase());
   }

   /** Cape to render for a player whose real IGN is {@code realName}, or null. */
   public static ResourceLocation getSpoofedCape(String realName) {
      if (realName == null) return null;
      ensureLoaded();
      return CAPES.get(realName.toLowerCase());
   }

   // ------------------------------------------------------------------
   // chat rewriting
   // ------------------------------------------------------------------

   /**
    * Rewrite an incoming chat component so spoofed players are shown with the
    * plain spoofed IGN. No colour or reset style is injected: the component's
    * original server-provided style and colour codes are preserved.
    */
   public static IChatComponent rewriteChat(IChatComponent component) {
      if (component == null) return null;
      ensureLoaded();
      if (SPOOFS.isEmpty()) return component;
      try {
         return rewriteComponent(component);
      } catch (Throwable t) {
         System.out.println("[NameSpoof] chat rewrite failed: " + t);
         return component;
      }
   }

   private static IChatComponent rewriteComponent(IChatComponent component) {
      if (component == null) return null;

      if (component instanceof ChatComponentText) {
         return rewriteTextComponent((ChatComponentText)component);
      }

      if (component instanceof ChatComponentTranslation) {
         ChatComponentTranslation translation = (ChatComponentTranslation)component;
         Object[] args = translation.getFormatArgs();
         Object[] rewrittenArgs = new Object[args.length];
         for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof IChatComponent) {
               rewrittenArgs[i] = rewriteComponent((IChatComponent)arg);
            } else if (arg != null) {
               String rewritten = replacePlainOccurrence(String.valueOf(arg));
               ChatComponentText replacement = rewritten.equals(String.valueOf(arg))
                  ? null
                  : new ChatComponentText(rewritten);
               if (replacement != null) replacement.setChatStyle(translation.getChatStyle().createShallowCopy());
               rewrittenArgs[i] = replacement == null ? arg : replacement;
            } else {
               rewrittenArgs[i] = null;
            }
         }

         ChatComponentTranslation copy = new ChatComponentTranslation(translation.getKey(), rewrittenArgs);
         copy.setChatStyle(translation.getChatStyle().createShallowCopy());
         appendRewrittenSiblings(copy, translation.getSiblings());
         return copy;
      }

      IChatComponent copy = component.createCopy();
      List siblings = copy.getSiblings();
      if (siblings != null) {
         for (int i = 0; i < siblings.size(); i++) {
            Object sibling = siblings.get(i);
            if (sibling instanceof IChatComponent) {
               siblings.set(i, rewriteComponent((IChatComponent)sibling));
            }
         }
      }
      return copy;
   }

   private static IChatComponent rewriteTextComponent(ChatComponentText text) {
      String original = text.getChatComponentText_TextValue();
      ChatComponentText copy = new ChatComponentText(replacePlainOccurrence(original));
      copy.setChatStyle(text.getChatStyle().createShallowCopy());
      appendRewrittenSiblings(copy, text.getSiblings());
      return copy;
   }

   private static void appendRewrittenSiblings(IChatComponent parent, List siblings) {
      if (siblings == null) return;
      for (Object sibling : siblings) {
         if (sibling instanceof IChatComponent) {
            parent.appendSibling(rewriteComponent((IChatComponent)sibling));
         }
      }
   }

   /**
    * Replace real IGNs anywhere in rendered GUI text with the coloured spoofed
    * IGN. This is used by FontRenderer so inventories, item hover tooltips,
    * tab list, scoreboards and nametags all show the same spoofed name.
    *
    * The style active before each name is restored immediately after the
    * inserted name, so only the name itself takes the spoof colour.
    */
   public static String spoofRenderedText(String raw) {
      return replaceOccurrence(raw, false);
   }

   /** Apply rendered-text spoofing to every line of a hover tooltip. */
   public static List spoofRenderedLines(List lines) {
      if (lines == null) return null;
      ensureLoaded();
      if (SPOOFS.isEmpty()) return lines;
      List result = new ArrayList(lines.size());
      for (Object line : lines) {
         String value = line instanceof String ? (String)line : line == null ? null : String.valueOf(line);
         result.add(spoofRenderedText(value));
      }
      return result;
   }

   /** Replace real IGNs with their plain spoofed IGN while preserving every existing colour code. */
   private static String replacePlainOccurrence(String raw) {
      return replaceOccurrence(raw, true);
   }

   private static String replaceOccurrence(String raw, boolean plainOnly) {
      if (raw == null || raw.isEmpty()) return raw;
      ensureLoaded();
      if (SPOOFS.isEmpty()) return raw;
      Pattern pattern = getNamePattern(plainOnly);
      if (pattern == null) return raw;

      Matcher matcher = pattern.matcher(raw);
      StringBuffer result = new StringBuffer();
      while (matcher.find()) {
         String real = matcher.group(1);
         String replacement = plainOnly
            ? plainSpoofFor(real)
            : formattedSpoofFor(real, raw, matcher.start(), matcher.end());
         if (replacement == null) replacement = real;
         matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
      }
      matcher.appendTail(result);
      return result.toString();
   }

   private static Pattern getNamePattern(boolean plainOnly) {
      NamePatternCache cached = plainOnly ? chatPatternCache : renderedPatternCache;
      String signature = patternSignature();
      if (cached != null && cached.signature.equals(signature)) return cached.pattern;

      List<String> names = new ArrayList<>();
      for (String key : SPOOFS.keySet()) {
         String real = stripCodes(key);
         if (real != null && !real.isEmpty()) names.add(real);
      }
      if (names.isEmpty()) return null;

      Collections.sort(names, new Comparator<String>() {
         @Override
         public int compare(String a, String b) {
            int byLength = b.length() - a.length();
            return byLength != 0 ? byLength : a.compareToIgnoreCase(b);
         }
      });

      // Chat keeps word boundaries so we never rewrite unrelated words.
      // Rendered GUI/title/tooltip text uses a plain substring match so names
      // embedded in "Results: <Player>" (even mid-token) are replaced too.
      StringBuilder pattern = new StringBuilder("(?i)");
      if (plainOnly) pattern.append("(?<![A-Za-z0-9_])");
      pattern.append('(');
      for (int i = 0; i < names.size(); i++) {
         if (i > 0) pattern.append('|');
         pattern.append(Pattern.quote(names.get(i)));
      }
      pattern.append(')');
      if (plainOnly) pattern.append("(?![A-Za-z0-9_])");
      Pattern compiled = Pattern.compile(pattern.toString());
      if (plainOnly) {
         chatPatternCache = new NamePatternCache(signature, compiled);
      } else {
         renderedPatternCache = new NamePatternCache(signature, compiled);
      }
      return compiled;
   }

   private static String patternSignature() {
      List<String> keys = new ArrayList<>(SPOOFS.keySet());
      Collections.sort(keys, String.CASE_INSENSITIVE_ORDER);
      StringBuilder sb = new StringBuilder();
      for (String key : keys) {
         sb.append(key.toLowerCase()).append('\u0000');
      }
      return sb.toString();
   }

   /** Coloured spoof replacement plus the style that was active before the name. */
   private static String formattedSpoofFor(String real, String raw, int start, int end) {
      String spoof = SPOOFS.get(real.toLowerCase());
      if (spoof == null) {
         for (Map.Entry<String, String> entry : SPOOFS.entrySet()) {
            if (stripCodes(entry.getKey()).equalsIgnoreCase(real)) {
               spoof = entry.getValue();
               break;
            }
         }
      }
      if (spoof == null) return null;
      spoof = format(spoof);
      if (isAlreadyFormattedOccurrence(raw, start, end, spoof)) return null;
      return spoof + activeStyleAt(raw, start);
   }

   /** Avoid re-colouring a name that getDisplayName() already formatted. */
   private static boolean isAlreadyFormattedOccurrence(String raw, int start, int end, String spoof) {
      String plain = stripCodes(spoof);
      int nameIndex = spoof.toLowerCase().indexOf(plain.toLowerCase());
      if (nameIndex <= 0) return false;
      String prefix = spoof.substring(0, nameIndex);
      String suffix = spoof.substring(nameIndex + plain.length());
      if (start < prefix.length()) return false;
      if (!raw.regionMatches(true, start - prefix.length(), prefix, 0, prefix.length())) return false;
      if (end + suffix.length() > raw.length()) return false;
      return raw.regionMatches(true, end, suffix, 0, suffix.length());
   }

   /** Format codes active at {@code end}; emitted after an injected name. */
   private static String activeStyleAt(String raw, int end) {
      String color = null;
      boolean obfuscated = false;
      boolean bold = false;
      boolean strike = false;
      boolean underline = false;
      boolean italic = false;

      for (int i = 0; i + 1 < end; i++) {
         if (raw.charAt(i) != '\u00a7') continue;
         char code = Character.toLowerCase(raw.charAt(++i));
         if (code >= '0' && code <= '9' || code >= 'a' && code <= 'f') {
            color = "\u00a7" + code;
         } else if (code == 'k') {
            obfuscated = true;
         } else if (code == 'l') {
            bold = true;
         } else if (code == 'm') {
            strike = true;
         } else if (code == 'n') {
            underline = true;
         } else if (code == 'o') {
            italic = true;
         } else if (code == 'r') {
            color = null;
            obfuscated = false;
            bold = false;
            strike = false;
            underline = false;
            italic = false;
         }
      }

      StringBuilder restore = new StringBuilder();
      if (color == null && !obfuscated && !bold && !strike && !underline && !italic) {
         return "\u00a7r";
      }
      if (color != null) restore.append(color);
      if (obfuscated) restore.append("\u00a7k");
      if (bold) restore.append("\u00a7l");
      if (strike) restore.append("\u00a7m");
      if (underline) restore.append("\u00a7n");
      if (italic) restore.append("\u00a7o");
      return restore.toString();
   }

   /** Plain spoofed IGN for a real IGN (or an already-spoofed display name). */
   private static String plainSpoofFor(String raw) {
      String cleaned = stripCodes(raw);
      if (cleaned == null || cleaned.isEmpty()) return null;
      String spoof = SPOOFS.get(cleaned.toLowerCase());
      if (spoof == null) {
         for (String value : SPOOFS.values()) {
            if (stripCodes(value).equalsIgnoreCase(cleaned)) {
               spoof = value;
               break;
            }
         }
      }
      if (spoof == null) return null;
      String plain = stripCodes(spoof);
      return plain == null || plain.isEmpty() ? cleaned : plain;
   }

   public static void setSpoof(String realName, String spoofedName) {
      if (realName == null || spoofedName == null || realName.isEmpty() || spoofedName.isEmpty()) return;
      ensureLoaded();
      String key = realName.toLowerCase();
      String target = stripCodes(spoofedName);
      String previous = TARGETS.put(key, target);
      SPOOFS.put(key, format(spoofedName));
      if (target != null && target.equals(previous) && IN_FLIGHT.get(key) == null
            && (SKINS.containsKey(key) || REMOTE_SKINS.containsKey(target.toLowerCase()))) {
         persist();
         return;
      }
      clearResolved(key);
      resolveFor(key, realName, target);
      persist();
   }

   public static void clearSpoof(String realName) {
      if (realName == null) return;
      ensureLoaded();
      String key = realName.toLowerCase();
      SPOOFS.remove(key);
      TARGETS.remove(key);
      clearResolved(key);
      persist();
   }

   /** Remove every name spoof (/namespoof clear, /namespoof resetall). */
   public static void clearAll() {
      ensureLoaded();
      for (String key : new ArrayList<String>(SPOOFS.keySet())) {
         clearResolved(key);
      }
      SPOOFS.clear();
      TARGETS.clear();
      SKINS.clear();
      CAPES.clear();
      persist();
   }

   /** Choose Supabase metadata when present, otherwise fall back to direct Mojang lookup. */
   private static void resolveFor(String key, String realName, String target) {
      if (target == null || target.isEmpty()) return;
      SkinEntry remote = REMOTE_SKINS.get(target.toLowerCase());
      if (remote != null && remote.skinUrl != null) {
         applyRemoteSkin(key, realName, target, remote);
      } else {
         inheritSkin(realName, target);
      }
   }

   private static void clearResolved(String key) {
      IN_FLIGHT.remove(key);
      setResolvedSkin(key, null);
      setResolvedCape(key, null);
   }

   private static void setResolvedSkin(String key, ResourceLocation location) {
      ResourceLocation old = location == null ? SKINS.remove(key) : SKINS.put(key, location);
      if (old != null && old != location) releaseTexture(old);
      if (location != null) retainTexture(location);
   }

   private static void setResolvedCape(String key, ResourceLocation location) {
      ResourceLocation old = location == null ? CAPES.remove(key) : CAPES.put(key, location);
      if (old != null && old != location) releaseTexture(old);
      if (location != null) retainTexture(location);
   }

   private static boolean isDefaultSkin(ResourceLocation loc) {
      return loc == null || "textures/entity/steve.png".equals(loc.getResourcePath());
   }

   private static synchronized void retainTexture(ResourceLocation loc) {
      if (isDefaultSkin(loc)) return;
      Integer count = TEXTURE_REFS.get(loc);
      TEXTURE_REFS.put(loc, count == null ? 1 : count + 1);
   }

   private static synchronized void releaseTexture(ResourceLocation loc) {
      if (isDefaultSkin(loc)) return;
      Integer count = TEXTURE_REFS.get(loc);
      if (count == null) return;
      if (count <= 1) {
         TEXTURE_REFS.remove(loc);
         try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null) mc.getTextureManager().deleteTexture(loc);
         } catch (Throwable ignored) {
         }
      } else {
         TEXTURE_REFS.put(loc, count - 1);
      }
   }

   /** Validate an IGN: letters, digits and underscore, max 16 chars. */
   public static boolean isValidPlayerName(String name) {
      return name != null && name.matches("[A-Za-z0-9_]{1,16}");
   }

   /** Load a Supabase-resolved skin/cape without any client-side Mojang lookup. */
   private static void applyRemoteSkin(final String key, final String realName, final String target,
                                       final SkinEntry remote) {
      final String tag = "supabase:" + target;
      clearResolved(key);
      String previous = IN_FLIGHT.put(key, tag);
      if (tag.equals(previous)) return;
      final Minecraft mc = Minecraft.getMinecraft();
      if (mc == null) {
         IN_FLIGHT.remove(key, tag);
         return;
      }
      mc.addScheduledTask(new Runnable() {
         @Override
         public void run() {
            try {
               if (!target.equals(TARGETS.get(key))) return;
               SkinManager sm = mc.getSkinManager();
               Map<String, String> meta = new HashMap<String, String>();
               meta.put("model", "classic");
               MinecraftProfileTexture skinTexture = new MinecraftProfileTexture(remote.skinUrl, meta);
               setResolvedSkin(key, sm.loadSpoofSkin(skinTexture, target, remote.targetUuid,
                     remote.skinSha256, skinCallback(key, target)));
               if (remote.capeUrl != null) {
                  MinecraftProfileTexture capeTexture = new MinecraftProfileTexture(remote.capeUrl, meta);
                  setResolvedCape(key, sm.loadSpoofCape(capeTexture, capeCallback(key, target)));
               }
               System.out.println("[NameSpoof] Supabase skin applied for " + target
                     + " (uuid=" + remote.targetUuid + ")");
            } catch (Throwable t) {
               System.out.println("[NameSpoof] remote skin failed for " + target + ": " + t);
            } finally {
               IN_FLIGHT.remove(key, tag);
            }
         }
      });
   }

   /**
    * Resolve the target IGN's profile (real UUID + textures) and load its
    * skin/cape, caching the ResourceLocations against the real player name.
    * Direct Mojang lookup is the fallback when Supabase has no metadata.
    */
   public static void inheritSkin(final String realName, final String targetName) {
      final String cleanTarget = stripCodes(targetName);
      if (realName == null || cleanTarget == null || cleanTarget.isEmpty()) return;
      final String key = realName.toLowerCase();
      final String tag = "mojang:" + cleanTarget;

      SkinEntry remote = REMOTE_SKINS.get(cleanTarget.toLowerCase());
      if (remote != null && remote.skinUrl != null) {
         applyRemoteSkin(key, realName, cleanTarget, remote);
         return;
      }

      clearResolved(key);
      String previous = IN_FLIGHT.put(key, tag);
      if (tag.equals(previous)) return;

      // Put a parsed name-based skin in place immediately. ImageBufferDownload
      // normalization is mandatory: raw 64x64 PNGs distort on ModelBiped.
      queueFallbackSkin(key, cleanTarget, null);

      EXEC.submit(new Runnable() {
         @Override
         public void run() {
            final Map<Type, MinecraftProfileTexture> found = new HashMap<Type, MinecraftProfileTexture>();
            String uuidHex = null;
            try {
               UUID uuid = resolveUuid(cleanTarget);
               if (uuid != null) {
                  uuidHex = uuid.toString().replace("-", "");
                  found.putAll(fetchTextures(uuid));
                  if (found.isEmpty()) {
                     Minecraft mc = Minecraft.getMinecraft();
                     if (mc != null) {
                        GameProfile gp = mc.getSessionService()
                              .fillProfileProperties(new GameProfile(uuid, cleanTarget), false);
                        Map<Type, MinecraftProfileTexture> viaAuthlib = mc.getSessionService().getTextures(gp, false);
                        if (viaAuthlib != null) found.putAll(viaAuthlib);
                     }
                  }
               } else {
                  System.out.println("[NameSpoof] no UUID for target " + cleanTarget);
               }
            } catch (Throwable t) {
               System.out.println("[NameSpoof] texture lookup failed for " + cleanTarget + ": " + t);
            }

            inheritOptifineCape(key, cleanTarget);

            final boolean hasSkin = found.containsKey(Type.SKIN);
            final boolean hasCape = found.containsKey(Type.CAPE);
            final String finalUuid = uuidHex;
            final Minecraft mcFinal = Minecraft.getMinecraft();
            if (mcFinal == null) {
               IN_FLIGHT.remove(key, tag);
               return;
            }
            mcFinal.addScheduledTask(new Runnable() {
               @Override
               public void run() {
                  try {
                     if (!cleanTarget.equals(TARGETS.get(key))) return;
                     SkinManager sm = mcFinal.getSkinManager();
                     if (hasSkin) {
                        setResolvedSkin(key, sm.loadSpoofSkin(found.get(Type.SKIN), cleanTarget, finalUuid,
                              skinCallback(key, cleanTarget)));
                     } else {
                        queueFallbackSkin(key, cleanTarget, finalUuid);
                     }
                     if (hasCape && CAPES.get(key) == null) {
                        setResolvedCape(key, sm.loadSpoofCape(found.get(Type.CAPE),
                              capeCallback(key, cleanTarget)));
                     }
                     System.out.println("[NameSpoof] resolved " + cleanTarget + " -> skin=" + hasSkin + " cape=" + hasCape);
                  } catch (Throwable t) {
                     System.out.println("[NameSpoof] texture load failed: " + t);
                  } finally {
                     IN_FLIGHT.remove(key, tag);
                  }
               }
            });
         }
      });
   }

   private static SkinManager.SkinAvailableCallback skinCallback(final String key) {
      return skinCallback(key, null);
   }

   private static SkinManager.SkinAvailableCallback skinCallback(final String key, final String expectedTarget) {
      return new SkinManager.SkinAvailableCallback() {
         @Override
         public void onSkinAvailable(Type skinPart, ResourceLocation skinLoc) {
            if (skinPart != Type.SKIN) return;
            if (expectedTarget != null && !expectedTarget.equals(TARGETS.get(key))) return;
            setResolvedSkin(key, skinLoc);
         }
      };
   }

   private static SkinManager.SkinAvailableCallback capeCallback(final String key) {
      return capeCallback(key, null);
   }

   private static SkinManager.SkinAvailableCallback capeCallback(final String key, final String expectedTarget) {
      return new SkinManager.SkinAvailableCallback() {
         @Override
         public void onSkinAvailable(Type skinPart, ResourceLocation capeLoc) {
            if (skinPart != Type.CAPE) return;
            if (expectedTarget != null && !expectedTarget.equals(TARGETS.get(key))) return;
            setResolvedCape(key, capeLoc);
         }
      };
   }

   private static void queueFallbackSkin(final String key, final String target, final String uuid) {
      try {
         if (!target.equals(TARGETS.get(key))) return;
         Minecraft mc = Minecraft.getMinecraft();
         if (mc == null) return;
         ResourceLocation location = mc.getSkinManager().loadFallbackSkin(target, uuid, skinCallback(key, target));
         setResolvedSkin(key, location);
      } catch (Throwable t) {
         System.out.println("[NameSpoof] name fallback failed for " + target + ": " + t);
      }
   }

   /** Resolve a current IGN to its Mojang UUID (name history is handled by Mojang). */
   public static UUID resolveUuid(String name) throws Exception {
      Exception last = null;
      for (int attempt = 0; attempt < 3; attempt++) {
         HttpURLConnection con = null;
         try {
            con = (HttpURLConnection) new URL(
                  "https://api.mojang.com/users/profiles/minecraft/" + name).openConnection();
            con.setConnectTimeout(6000);
            con.setReadTimeout(8000);
            int status = con.getResponseCode();
            if (status == 404) return null;
            if (status / 100 != 2) throw new IOException("HTTP " + status);
            JsonElement root = new JsonParser().parse(readAll(con.getInputStream()));
            if (root == null || !root.isJsonObject()) return null;
            JsonElement id = root.getAsJsonObject().get("id");
            if (id == null) return null;
            String raw = id.getAsString().replace("-", "");
            if (raw.length() != 32) return null;
            return UUID.fromString(raw.substring(0, 8) + "-" + raw.substring(8, 12) + "-"
                  + raw.substring(12, 16) + "-" + raw.substring(16, 20) + "-" + raw.substring(20));
         } catch (Exception e) {
            last = e;
            sleepQuietly(400L * (attempt + 1));
         } finally {
            if (con != null) con.disconnect();
         }
      }
      if (last != null) throw last;
      return null;
   }

   /** Read the signed texture payload from the profile UUID and decode SKIN/CAPE URLs. */
   public static Map<Type, MinecraftProfileTexture> fetchTextures(UUID uuid) throws Exception {
      Map<Type, MinecraftProfileTexture> out = new HashMap<Type, MinecraftProfileTexture>();
      Exception last = null;
      for (int attempt = 0; attempt < 3; attempt++) {
         HttpURLConnection con = null;
         try {
            con = (HttpURLConnection) new URL("https://sessionserver.mojang.com/session/minecraft/profile/"
                  + uuid.toString().replace("-", "")).openConnection();
            con.setConnectTimeout(6000);
            con.setReadTimeout(8000);
            int status = con.getResponseCode();
            if (status == 404) return out;
            if (status / 100 != 2) throw new IOException("HTTP " + status);
            JsonElement root = new JsonParser().parse(readAll(con.getInputStream()));
            if (root == null || !root.isJsonObject()) return out;
            JsonElement props = root.getAsJsonObject().get("properties");
            if (props == null || !props.isJsonArray()) return out;
            for (JsonElement p : props.getAsJsonArray()) {
               JsonObject po = p.getAsJsonObject();
               JsonElement name = po.get("name");
               JsonElement value = po.get("value");
               if (name == null || value == null || !"textures".equals(name.getAsString())) continue;
               String decoded = new String(Base64.getDecoder().decode(value.getAsString()), "UTF-8");
               JsonElement payload = new JsonParser().parse(decoded);
               if (payload == null || !payload.isJsonObject()) continue;
               JsonElement textures = payload.getAsJsonObject().get("textures");
               if (textures == null || !textures.isJsonObject()) continue;
               JsonObject tex = textures.getAsJsonObject();
               if (tex.has("SKIN") && tex.get("SKIN").isJsonObject()) {
                  JsonObject skinObj = tex.getAsJsonObject("SKIN");
                  JsonElement url = skinObj.get("url");
                  if (url != null) out.put(Type.SKIN, new MinecraftProfileTexture(url.getAsString(), textureMetadata(skinObj)));
               }
               if (tex.has("CAPE") && tex.get("CAPE").isJsonObject()) {
                  JsonObject capeObj = tex.getAsJsonObject("CAPE");
                  JsonElement url = capeObj.get("url");
                  if (url != null) out.put(Type.CAPE, new MinecraftProfileTexture(url.getAsString(), textureMetadata(capeObj)));
               }
            }
            return out;
         } catch (Exception e) {
            last = e;
            out.clear();
            sleepQuietly(400L * (attempt + 1));
         } finally {
            if (con != null) con.disconnect();
         }
      }
      if (last != null) throw last;
      return out;
   }

   private static void sleepQuietly(long millis) {
      try {
         Thread.sleep(millis);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      }
   }

   /** Preserve Mojang texture metadata when loading spoofed skins and capes. */
   private static Map<String, String> textureMetadata(JsonObject textureObject) {
      Map<String, String> metadata = new HashMap<String, String>();
      JsonElement meta = textureObject.get("metadata");
      if (meta != null && meta.isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : meta.getAsJsonObject().entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isJsonNull()) {
               metadata.put(entry.getKey(), entry.getValue().getAsString());
            }
         }
      }
      return metadata;
   }

   private static String readAll(InputStream in) throws Exception {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      try {
         byte[] buf = new byte[4096];
         int n;
         while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
         return new String(out.toByteArray(), "UTF-8");
      } finally {
         in.close();
      }
   }

   // ------------------------------------------------------------------
   // persistence
   // ------------------------------------------------------------------

   /**
    * OptiFine capes live at s.optifine.net/capes/&lt;name&gt;.png and are not part
    * of the Mojang profile, so fetch the target's cape by name and prefer it.
    */
   private static void inheritOptifineCape(final String key, final String targetName) {
      try {
         final Minecraft mc = Minecraft.getMinecraft();
         if (mc == null) return;
         final String safeName = targetName.toLowerCase();
         final ResourceLocation rl = new ResourceLocation("spoofcape/" + safeName);
         final java.io.File cacheFile = new java.io.File(
               new java.io.File(mc.mcDataDir, "skins/spoof"), "cape_optifine_" + safeName + ".png");
         final String[] urls = new String[]{
               "https://s.optifine.net/capes/" + targetName + ".png",
               "http://s.optifine.net/capes/" + targetName + ".png",
         };
         mc.addScheduledTask(new Runnable() {
            @Override
            public void run() {
               try {
                  TextureManager tm = mc.getTextureManager();
                  ITextureObject existing = tm.getTexture(rl);
                  if (!targetName.equals(TARGETS.get(key))) return;
                  if (existing instanceof ThreadDownloadImageData) {
                     RetryingTextureDownload retry = (RetryingTextureDownload) existing;
                     if (Boolean.TRUE.equals(retry.imageFound)) {
                        setResolvedCape(key, rl);
                        return;
                     }
                     if (!retry.isFinished()) return;
                     tm.deleteTexture(rl);
                  }
                  RetryingTextureDownload img = new RetryingTextureDownload(cacheFile, null, new IImageBuffer() {
                     @Override
                     public BufferedImage parseUserSkin(BufferedImage in) {
                        return CapeUtils.parseCape(in);
                     }

                     @Override
                     public void func_152634_a() {
                        if (targetName.equals(TARGETS.get(key))) setResolvedCape(key, rl);
                     }
                  }, urls);
                  tm.loadTexture(rl, img);
               } catch (Throwable t) {
                  System.out.println("[NameSpoof] optifine cape failed for " + targetName + ": " + t);
               }
            }
         });
      } catch (Throwable t) {
         System.out.println("[NameSpoof] optifine cape failed for " + targetName + ": " + t);
      }
   }

   private static File configDir() {
      Minecraft mc = Minecraft.getMinecraft();
      return mc == null ? new File("config") : new File(mc.mcDataDir, "config");
   }

   private static File localFile() {
      return new File(configDir(), "namespoofs.json");
   }

   private static void ensureLoaded() {
      if (loaded) return;
      loaded = true;
      // Supabase metadata is launcher-owned and read-only here. Load it before
      // the spoof config so resolveFor() can skip Mojang lookups entirely.
      try {
         File skins = new File(configDir(), "skins.json");
         if (skins.isFile()) loadRemoteSkins(readFile(skins));
      } catch (Throwable t) {
         System.out.println("[NameSpoof] skins.json load failed: " + t);
      }
      try {
         File f = localFile();
         if (f.isFile()) {
            applyJson(readFile(f));
         }
      } catch (Throwable ignored) {
      }
   }

   private static void loadRemoteSkins(String json) {
      JsonElement root = new JsonParser().parse(json);
      if (root == null || !root.isJsonObject()) return;
      JsonElement array = root.getAsJsonObject().get("skins");
      if (array == null || !array.isJsonArray()) return;
      REMOTE_SKINS.clear();
      for (JsonElement element : array.getAsJsonArray()) {
         if (element == null || !element.isJsonObject()) continue;
         SkinEntry entry = new SkinEntry(element.getAsJsonObject());
         if (entry.skinUrl == null) continue;
         if (entry.targetName != null) REMOTE_SKINS.put(entry.targetName.toLowerCase(), entry);
         if (entry.targetUuid != null) REMOTE_SKINS.put(entry.targetUuid.toLowerCase(), entry);
      }
      System.out.println("[NameSpoof] loaded " + REMOTE_SKINS.size() / 2 + " Supabase skin entries");
   }

   private static void applyJson(String json) {
      try {
         JsonElement root = new JsonParser().parse(json);
         if (root == null || !root.isJsonObject()) return;
         for (Map.Entry<String, JsonElement> e : root.getAsJsonObject().entrySet()) {
            try {
               JsonObject v = e.getValue().getAsJsonObject();
               String name = v.has("name") ? v.get("name").getAsString() : null;
               String target = stripCodes(v.has("target") ? v.get("target").getAsString() : name);
               if (name == null || name.isEmpty()) continue;
               String key = e.getKey().toLowerCase();
               if (SPOOFS.containsKey(key)) continue;
               SPOOFS.put(key, format(name));
               if (target != null && !target.isEmpty()) {
                  TARGETS.put(key, target);
                  resolveFor(key, e.getKey(), target);
               }
            } catch (Throwable ignored) {
            }
         }
      } catch (Throwable ignored) {
      }
   }

   private static String toJson() {
      JsonObject root = new JsonObject();
      for (Map.Entry<String, String> e : SPOOFS.entrySet()) {
         JsonObject v = new JsonObject();
         v.addProperty("name", e.getValue());
         String target = TARGETS.get(e.getKey());
         if (target != null) v.addProperty("target", target);
         root.add(e.getKey(), v);
      }
      return root.toString();
   }

   private static void persist() {
      final String json = toJson();
      try {
         writeFile(localFile(), json);
      } catch (Throwable ignored) {
      }
   }

   private static String readFile(File f) throws Exception {
      InputStream in = new FileInputStream(f);
      try {
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] buf = new byte[4096];
         int n;
         while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
         return new String(out.toByteArray(), "UTF-8");
      } finally {
         in.close();
      }
   }

   private static void writeFile(File f, String text) throws Exception {
      File parent = f.getParentFile();
      if (parent != null && !parent.isDirectory()) parent.mkdirs();
      OutputStream out = new FileOutputStream(f);
      try {
         out.write(text.getBytes("UTF-8"));
      } finally {
         out.close();
      }
   }

}
