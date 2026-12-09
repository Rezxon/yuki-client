package net.minecraft.client.resources;

import com.cheatbreaker.client.custom.RetryingTextureDownload;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.CapeUtils;
import net.minecraft.util.ResourceLocation;

public class SkinManager {
   public static final ResourceLocation DEFAULT_SKIN = new ResourceLocation("textures/entity/steve.png");
   private static final ExecutorService THREAD_POOL = new ThreadPoolExecutor(0, 2, 1L, TimeUnit.MINUTES, new LinkedBlockingQueue<>());
   private final TextureManager textureManager;
   private final File skinCacheDir;
   private final MinecraftSessionService sessionService;
   private final LoadingCache skinCacheLoader;
   /** Client-thread map of registered spoof downloads, used to prevent duplicate work. */
   private final Map<ResourceLocation, RetryingTextureDownload> spoofDownloads = new HashMap<ResourceLocation, RetryingTextureDownload>();

   public SkinManager(TextureManager par1, File par2, MinecraftSessionService par3) {
      this.textureManager = par1;
      this.skinCacheDir = par2;
      this.sessionService = par3;
      this.skinCacheLoader = CacheBuilder.newBuilder().expireAfterAccess(15L, TimeUnit.SECONDS).build(new CacheLoader() {
         public Map func_152786_a(GameProfile par1) {
            return Minecraft.getMinecraft().getSessionService().getTextures(par1, false);
         }

         @Override
         public Object load(Object p_load_1_) {
            return this.func_152786_a((GameProfile)p_load_1_);
         }
      });
   }

   public ResourceLocation loadSkin(MinecraftProfileTexture var1, Type var2) {
      return this.loadSkin(var1, var2, (SkinManager.SkinAvailableCallback)null);
   }

   public ResourceLocation loadSkin(MinecraftProfileTexture var1, final Type var2, final SkinManager.SkinAvailableCallback var3) {
      final ResourceLocation var4 = new ResourceLocation("skins/" + var1.getHash());
      ITextureObject var5 = this.textureManager.getTexture(var4);
      if (var5 != null) {
         if (var3 != null) {
            var3.onSkinAvailable(var2, var4);
         }
      } else {
         File var6 = new File(this.skinCacheDir, var1.getHash().substring(0, 2));
         File var7 = new File(var6, var1.getHash());
         final ImageBufferDownload var8 = var2 == Type.SKIN ? new ImageBufferDownload() : null;
         ThreadDownloadImageData var9 = new ThreadDownloadImageData(var7, var1.getUrl(), DEFAULT_SKIN, new IImageBuffer() {
            @Override
            public BufferedImage parseUserSkin(BufferedImage par1) {
               if (var8 != null) {
                  par1 = var8.parseUserSkin(par1);
               }

               return par1;
            }

            @Override
            public void func_152634_a() {
               if (var8 != null) {
                  var8.func_152634_a();
               }

               if (var3 != null) {
                  var3.onSkinAvailable(var2, var4);
               }
            }
         });
         this.textureManager.loadTexture(var4, var9);
      }

      return var4;
   }

   public ResourceLocation loadFallbackSkin(String name, SkinAvailableCallback callback) {
      return this.loadFallbackSkin(name, null, null, callback);
   }

   public ResourceLocation loadFallbackSkin(String name, String uuid, SkinAvailableCallback callback) {
      return this.loadFallbackSkin(name, uuid, null, callback);
   }

   /**
    * Last-resort skin lookup by IGN/UUID. Mojang's legacy skins.minecraft.net
    * host no longer resolves, and name-to-UUID lookups can fail for renamed or
    * rare accounts even when the skin is still served by a mirror. Several
    * providers are tried with retries; a successful PNG is cached locally so
    * the next launch has the real skin immediately instead of Steve.
    */
   public ResourceLocation loadFallbackSkin(String name, String uuid, String expectedSha256,
                                            final SkinAvailableCallback callback) {
      final String cleanName = sanitizeSkinName(name);
      if (cleanName == null) return DEFAULT_SKIN;
      final String cleanUuid = cleanUuid(uuid);
      final String cacheKey = safeKey(cleanUuid == null ? cleanName : cleanUuid);
      final ResourceLocation location = new ResourceLocation("skins/spoof/name/" + cacheKey);
      final List<String> urls = nameSkinUrls(cleanName, cleanUuid);
      final File cacheFile = new File(new File(this.skinCacheDir, "spoof"), cacheKey + ".png");
      this.loadRetrying(location, cacheFile, urls, DEFAULT_SKIN, Type.SKIN, callback, expectedSha256);
      return location;
   }

   /**
    * Preferred spoof-skin loader: try the supplied/Mojang texture URL first,
    * then the name/UUID mirrors. The classic ImageBufferDownload parser is
    * ALWAYS attached for Type.SKIN so 64x32 and 64x64 PNGs match ModelBiped's
    * fixed 64x32 UV layout (including hat/sleeve/leg overlays).
    */
   public ResourceLocation loadSpoofSkin(MinecraftProfileTexture texture, String name, String uuid,
                                         SkinAvailableCallback callback) {
      return this.loadSpoofSkin(texture, name, uuid, null, callback);
   }

   public ResourceLocation loadSpoofSkin(MinecraftProfileTexture texture, String name, String uuid,
                                         String expectedSha256, SkinAvailableCallback callback) {
      String cleanName = sanitizeSkinName(name);
      String cleanUuid = cleanUuid(uuid);
      String hash = texture == null ? null : texture.getHash();
      if (hash == null || hash.length() == 0) {
         return this.loadFallbackSkin(name, uuid, expectedSha256, callback);
      }
      final String cacheKey = safeKey(hash);
      final ResourceLocation location = new ResourceLocation("skins/spoof/" + cacheKey);
      final List<String> urls = new ArrayList<String>();
      if (texture.getUrl() != null) urls.add(texture.getUrl());
      urls.addAll(nameSkinUrls(cleanName, cleanUuid));
      final File cacheFile = new File(new File(this.skinCacheDir, "spoof"), cacheKey + ".png");
      this.loadRetrying(location, cacheFile, urls, DEFAULT_SKIN, Type.SKIN, callback, expectedSha256);
      return location;
   }

   /** Mojang/Supabase capes need the same retry/cache treatment as skins. */
   public ResourceLocation loadSpoofCape(MinecraftProfileTexture texture, SkinAvailableCallback callback) {
      return this.loadSpoofCape(texture, null, callback);
   }

   public ResourceLocation loadSpoofCape(MinecraftProfileTexture texture, String expectedSha256,
                                         SkinAvailableCallback callback) {
      if (texture == null || texture.getUrl() == null) return null;
      String hash = texture.getHash();
      if (hash == null || hash.length() == 0) hash = Integer.toHexString(texture.getUrl().hashCode());
      final String cacheKey = "cape_" + safeKey(hash);
      final ResourceLocation location = new ResourceLocation("skins/spoof/" + cacheKey);
      final List<String> urls = new ArrayList<String>();
      urls.add(texture.getUrl());
      final File cacheFile = new File(new File(this.skinCacheDir, "spoof"), cacheKey + ".png");
      this.loadRetrying(location, cacheFile, urls, null, Type.CAPE, callback, expectedSha256);
      return location;
   }

   private void loadRetrying(final ResourceLocation location, final File cacheFile, final List<String> urls,
                             final ResourceLocation fallback, final Type type, final SkinAvailableCallback callback,
                             final String expectedSha256) {
      final Minecraft mc = Minecraft.getMinecraft();
      if (mc == null) return;
      mc.addScheduledTask(new Runnable() {
         @Override
         public void run() {
            try {
               ITextureObject existing = SkinManager.this.textureManager.getTexture(location);
               if (existing instanceof RetryingTextureDownload) {
                  RetryingTextureDownload retry = (RetryingTextureDownload) existing;
                  if (Boolean.TRUE.equals(retry.imageFound)) {
                     if (callback != null) callback.onSkinAvailable(type, location);
                     return;
                  }
                  // A previous attempt is still running: reuse it instead of
                  // starting another HTTP burst for the same texture.
                  if (!retry.isFinished()) return;
                  SkinManager.this.textureManager.deleteTexture(location);
               }

               IImageBuffer buffer;
               if (type == Type.SKIN) {
                  final ImageBufferDownload skinBuffer = new ImageBufferDownload();
                  buffer = new IImageBuffer() {
                     @Override
                     public BufferedImage parseUserSkin(BufferedImage input) {
                        return skinBuffer.parseUserSkin(input);
                     }

                     @Override
                     public void func_152634_a() {
                        skinBuffer.func_152634_a();
                        if (callback != null) callback.onSkinAvailable(type, location);
                     }
                  };
               } else if (type == Type.CAPE) {
                  buffer = new IImageBuffer() {
                     @Override
                     public BufferedImage parseUserSkin(BufferedImage input) {
                        return CapeUtils.parseCape(input);
                     }

                     @Override
                     public void func_152634_a() {
                        if (callback != null) callback.onSkinAvailable(type, location);
                     }
                  };
               } else {
                  buffer = null;
               }

               RetryingTextureDownload image = new RetryingTextureDownload(
                     cacheFile, fallback, buffer, expectedSha256, type == Type.SKIN,
                     urls.toArray(new String[urls.size()]));
               SkinManager.this.spoofDownloads.put(location, image);
               SkinManager.this.textureManager.loadTexture(location, image);
            } catch (Throwable t) {
               System.out.println("[SkinManager] spoof texture failed for " + location + ": " + t);
            }
         }
      });
   }

   private static List<String> nameSkinUrls(String cleanName, String cleanUuid) {
      List<String> urls = new ArrayList<String>();
      if (cleanName != null) {
         String encoded;
         try {
            encoded = URLEncoder.encode(cleanName, "UTF-8");
         } catch (Exception ignored) {
            encoded = cleanName;
         }
         urls.add("https://mc-heads.net/skin/" + encoded + ".png");
      }
      if (cleanUuid != null) urls.add("https://crafatar.com/skins/" + cleanUuid);
      return urls;
   }

   private static String cleanUuid(String uuid) {
      if (uuid == null) return null;
      String clean = uuid.replace("-", "").toLowerCase();
      return clean.length() == 32 ? clean : null;
   }

   private static String safeKey(String value) {
      if (value == null) return "unknown";
      String safe = value.replaceAll("[^A-Za-z0-9_.-]", "");
      return safe.length() == 0 ? "unknown" : safe;
   }

   private static String sanitizeSkinName(String name) {
      if (name == null) return null;
      String clean = net.minecraft.util.StringUtils.stripControlCodes(name).trim();
      String safe = clean.replaceAll("[^A-Za-z0-9_.-]", "").toLowerCase();
      return safe.isEmpty() ? null : safe;
   }

   public void func_152790_a(final GameProfile par1, final SkinManager.SkinAvailableCallback par2, final boolean par3) {
      THREAD_POOL.submit(new Runnable() {
         @Override
         public void run() {
            final HashMap var1 = Maps.newHashMap();
            final Minecraft mc = Minecraft.getMinecraft();
            final net.minecraft.util.Session session = mc == null ? null : mc.getSession();
            // The local player's Session profile starts with no "textures" property.
            // Compare by id defensively (a null session/profile must not NPE and kill
            // the whole skin load) instead of calling .equals on possibly-null data.
            final boolean isLocal = par1 != null && par1.getId() != null
               && session != null && session.getProfile() != null
               && par1.getId().equals(session.getProfile().getId());

            try {
               var1.putAll(SkinManager.this.sessionService.getTextures(par1, par3));
            } catch (InsecureTextureException var3) {
               // The profile carries an unsigned textures property (common with
               // offline/custom auth) - fall through to the unsigned lookups below.
            } catch (Throwable t) {
               // Network/DNS failures must not prevent the fallback or the Steve
               // default from being applied.
            }

            // Local player: always ask Mojang for the textured profile by UUID and
            // retry with secure-texture checks disabled. This is the path that gives
            // a freshly signed-in Microsoft account its own skin and cape.
            if (isLocal && !var1.containsKey(Type.SKIN)) {
               try {
                  var1.putAll(SkinManager.this.sessionService.getTextures(
                     SkinManager.this.sessionService.fillProfileProperties(par1, false), false));
               } catch (Throwable t) {
               }
               if (!var1.containsKey(Type.SKIN) && par1.getId() != null) {
                  var1.putAll(fetchTexturesDirect(par1.getId()));
               }
            }

            if (mc == null) return;
            mc.addScheduledTask(new Runnable() {
               @Override
               public void run() {
                  if (var1.containsKey(Type.SKIN)) {
                     SkinManager.this.loadSkin((MinecraftProfileTexture)var1.get(Type.SKIN), Type.SKIN, par2);
                  }

                  if (var1.containsKey(Type.CAPE)) {
                     SkinManager.this.loadSkin((MinecraftProfileTexture)var1.get(Type.CAPE), Type.CAPE, par2);
                  }

                  if (isLocal && !var1.containsKey(Type.SKIN)) {
                     String fallbackName = par1 == null ? null : par1.getName();
                     if ((fallbackName == null || fallbackName.isEmpty()) && session != null) {
                        fallbackName = session.getUsername();
                     }
                     if (fallbackName != null && !fallbackName.isEmpty()) {
                        SkinManager.this.loadFallbackSkin(fallbackName, par2);
                     }
                  }
               }
            });
         }
      });
   }

   /** Deterministic Mojang texture lookup by UUID, independent of Session properties. */
   private Map<Type, MinecraftProfileTexture> fetchTexturesDirect(UUID uuid) {
      Map<Type, MinecraftProfileTexture> out = new HashMap<Type, MinecraftProfileTexture>();
      HttpURLConnection con = null;
      try {
         con = (HttpURLConnection)new URL("https://sessionserver.mojang.com/session/minecraft/profile/"
            + uuid.toString().replace("-", "")).openConnection();
         con.setConnectTimeout(8000);
         con.setReadTimeout(8000);
         if (con.getResponseCode() / 100 != 2) return out;
         JsonElement root = new JsonParser().parse(readAll(con.getInputStream()));
         if (root == null || !root.isJsonObject()) return out;
         JsonElement props = root.getAsJsonObject().get("properties");
         if (props == null || !props.isJsonArray()) return out;

         for (JsonElement property : props.getAsJsonArray()) {
            JsonObject propertyObject = property.getAsJsonObject();
            JsonElement name = propertyObject.get("name");
            JsonElement value = propertyObject.get("value");
            if (name == null || value == null || !"textures".equals(name.getAsString())) continue;
            String decoded = new String(Base64.getDecoder().decode(value.getAsString()), "UTF-8");
            JsonElement payload = new JsonParser().parse(decoded);
            if (payload == null || !payload.isJsonObject()) continue;
            JsonElement textures = payload.getAsJsonObject().get("textures");
            if (textures == null || !textures.isJsonObject()) continue;
            JsonObject textureObject = textures.getAsJsonObject();

            if (textureObject.has("SKIN") && textureObject.get("SKIN").isJsonObject()) {
               JsonObject skin = textureObject.getAsJsonObject("SKIN");
               JsonElement url = skin.get("url");
               if (url != null) out.put(Type.SKIN, new MinecraftProfileTexture(url.getAsString(), textureMetadata(skin)));
            }
            if (textureObject.has("CAPE") && textureObject.get("CAPE").isJsonObject()) {
               JsonObject cape = textureObject.getAsJsonObject("CAPE");
               JsonElement url = cape.get("url");
               if (url != null) out.put(Type.CAPE, new MinecraftProfileTexture(url.getAsString(), textureMetadata(cape)));
            }
         }
      } catch (Throwable t) {
         System.out.println("[SkinManager] direct texture lookup failed: " + t);
      } finally {
         if (con != null) con.disconnect();
      }
      return out;
   }

   private static Map<String, String> textureMetadata(JsonObject textureObject) {
      Map<String, String> metadata = new HashMap<String, String>();
      JsonElement raw = textureObject.get("metadata");
      if (raw != null && raw.isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : raw.getAsJsonObject().entrySet()) {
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
         byte[] buffer = new byte[4096];
         int read;
         while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
         return new String(out.toByteArray(), "UTF-8");
      } finally {
         in.close();
      }
   }

   public Map loadSkinFromCache(GameProfile var1) {
      return (Map)this.skinCacheLoader.getUnchecked(var1);
   }

   public interface SkinAvailableCallback {
      void onSkinAvailable(Type skinPart, ResourceLocation skinLoc);
   }
}
