package net.minecraft.client.audio;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.Source;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

public class SoundManager {
   private static final Marker LOG_MARKER = MarkerManager.getMarker("SOUNDS");
   private static final Logger logger = LogManager.getLogger();
   private final SoundHandler sndHandler;
   private final GameSettings options;
   public SoundManager.SoundSystemStarterThread sndSystem;
   private boolean loaded;
   private int playTime = 0;
   private final Map playingSounds = HashBiMap.create();
   private final Map invPlayingSounds = ((BiMap)this.playingSounds).inverse();
   private Map playingSoundPoolEntries = Maps.newHashMap();
   private final Multimap categorySounds = HashMultimap.create();
   private final List tickableSounds = Lists.newArrayList();
   private final Map delayedSounds = Maps.newHashMap();
   private final Map playingSoundsStopTime = Maps.newHashMap();

   public SoundManager(SoundHandler par1, GameSettings par2) {
      this.sndHandler = par1;
      this.options = par2;

      try {
         SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
         SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
      } catch (SoundSystemException var4) {
         logger.error(LOG_MARKER, "Error linking with the LibraryJavaSound plug-in", var4);
      }
   }

   public void reloadSoundSystem() {
      this.unloadSoundSystem();
      this.loadSoundSystem();
   }

   private synchronized void loadSoundSystem() {
      if (!this.loaded) {
         try {
            new Thread(new Runnable() {
               @Override
               public void run() {
                  SoundManager.this.sndSystem = SoundManager.this.new SoundSystemStarterThread(null);
                  SoundManager.this.loaded = true;
                  SoundManager.this.sndSystem.setMasterVolume(SoundManager.this.options.getSoundLevel(SoundCategory.MASTER));
                  SoundManager.logger.info(SoundManager.LOG_MARKER, "Sound engine started");
               }
            }, "Sound Library Loader").start();
         } catch (RuntimeException var2) {
            logger.error(LOG_MARKER, "Error starting SoundSystem. Turning off sounds & music", var2);
            this.options.setSoundLevel(SoundCategory.MASTER, 0.0F);
            this.options.saveOptions();
         }
      }
   }

   private float getSoundCategoryVolume(SoundCategory var1) {
      return var1 != null && var1 != SoundCategory.MASTER ? this.options.getSoundLevel(var1) : 1.0F;
   }

   public void setSoundCategoryVolume(SoundCategory var1, float var2) {
      if (this.loaded) {
         if (var1 == SoundCategory.MASTER) {
            this.sndSystem.setMasterVolume(var2);
         } else {
            for (String var4 : (Iterable<String>)(Iterable)this.categorySounds.get(var1)) {
               ISound var5 = (ISound)this.playingSounds.get(var4);
               float var6 = this.getNormalizedVolume(var5, (SoundPoolEntry)this.playingSoundPoolEntries.get(var5), var1);
               if (var6 <= 0.0F) {
                  this.stopSound(var5);
               } else {
                  this.sndSystem.setVolume(var4, var6);
               }
            }
         }
      }
   }

   public void unloadSoundSystem() {
      if (this.loaded) {
         this.stopAllSounds();
         this.sndSystem.cleanup();
         this.loaded = false;
      }
   }

   public void stopAllSounds() {
      if (this.loaded) {
         for (String var2 : (Iterable<String>)(Iterable)this.playingSounds.keySet()) {
            this.sndSystem.stop(var2);
         }

         this.playingSounds.clear();
         this.delayedSounds.clear();
         this.tickableSounds.clear();
         this.categorySounds.clear();
         this.playingSoundPoolEntries.clear();
         this.playingSoundsStopTime.clear();
      }
   }

   public void updateAllSounds() {
      this.playTime++;

      for (ITickableSound var3 : (Iterable<ITickableSound>)(Iterable)this.tickableSounds) {
         var3.update();
         if (var3.isDonePlaying()) {
            this.stopSound(var3);
         } else {
            String var2 = (String)this.invPlayingSounds.get(var3);
            this.sndSystem
               .setVolume(
                  var2,
                  this.getNormalizedVolume(
                     var3, (SoundPoolEntry)this.playingSoundPoolEntries.get(var3), this.sndHandler.getSound(var3.getSoundLocation()).getSoundCategory()
                  )
               );
            this.sndSystem.setPitch(var2, this.getNormalizedPitch(var3, (SoundPoolEntry)this.playingSoundPoolEntries.get(var3)));
            this.sndSystem.setPosition(var2, var3.getXPosF(), var3.getYPosF(), var3.getZPosF());
         }
      }

      Iterator var9 = this.playingSounds.entrySet().iterator();

      while (var9.hasNext()) {
         Entry var4 = (Entry)var9.next();
         String var10 = (String)var4.getKey();
         ISound var11 = (ISound)var4.getValue();
         if (!this.sndSystem.playing(var10)) {
            int var5 = (Integer)this.playingSoundsStopTime.get(var10);
            if (var5 <= this.playTime) {
               int var6 = var11.getRepeatDelay();
               if (var11.canRepeat() && var6 > 0) {
                  this.delayedSounds.put(var11, this.playTime + var6);
               }

               var9.remove();
               logger.debug(LOG_MARKER, "Removed channel {} because it's not playing anymore", var10);
               this.sndSystem.removeSource(var10);
               this.playingSoundsStopTime.remove(var10);
               this.playingSoundPoolEntries.remove(var11);

               try {
                  this.categorySounds.remove(this.sndHandler.getSound(var11.getSoundLocation()).getSoundCategory(), var10);
               } catch (RuntimeException var8) {
               }

               if (var11 instanceof ITickableSound) {
                  this.tickableSounds.remove(var11);
               }
            }
         }
      }

      Iterator var13 = this.delayedSounds.entrySet().iterator();

      while (var13.hasNext()) {
         Entry var14 = (Entry)var13.next();
         if (this.playTime >= (Integer)var14.getValue()) {
            ISound var12 = (ISound)var14.getKey();
            if (var12 instanceof ITickableSound) {
               ((ITickableSound)var12).update();
            }

            this.playSound(var12);
            var13.remove();
         }
      }
   }

   public boolean isSoundPlaying(ISound var1) {
      if (!this.loaded) {
         return false;
      } else {
         String var2 = (String)this.invPlayingSounds.get(var1);
         return var2 == null
            ? false
            : this.sndSystem.playing(var2) || this.playingSoundsStopTime.containsKey(var2) && (Integer)this.playingSoundsStopTime.get(var2) <= this.playTime;
      }
   }

   public void stopSound(ISound var1) {
      if (this.loaded) {
         String var2 = (String)this.invPlayingSounds.get(var1);
         if (var2 != null) {
            this.sndSystem.stop(var2);
         }
      }
   }

   public void playSound(ISound var1) {
      if (this.loaded) {
         if (this.sndSystem.getMasterVolume() <= 0.0F) {
            logger.debug(LOG_MARKER, "Skipped playing soundEvent: {}, master volume was zero", var1.getSoundLocation());
         } else {
            SoundEventAccessorComposite var2 = this.sndHandler.getSound(var1.getSoundLocation());
            if (var2 == null) {
               logger.warn(LOG_MARKER, "Unable to play unknown soundEvent: {}", var1.getSoundLocation());
            } else {
               SoundPoolEntry var3 = var2.func_148720_g();
               if (var3 == SoundHandler.missing_sound) {
                  logger.warn(LOG_MARKER, "Unable to play empty soundEvent: {}", var2.getSoundEventLocation());
               } else {
                  float var4 = var1.getVolume();
                  float var5 = (float)16;
                  if (var4 > 1.0F) {
                     var5 *= var4;
                  }

                  SoundCategory var6 = var2.getSoundCategory();
                  float var7 = this.getNormalizedVolume(var1, var3, var6);
                  double var8 = (double)this.getNormalizedPitch(var1, var3);
                  ResourceLocation var10 = var3.getSoundPoolEntryLocation();
                  if (var7 == 0.0F) {
                     logger.debug(LOG_MARKER, "Skipped playing sound {}, volume was zero.", var10);
                  } else {
                     boolean var11 = var1.canRepeat() && var1.getRepeatDelay() == 0;
                     String var12 = UUID.randomUUID().toString();
                     if (var3.isStreamingSound()) {
                        this.sndSystem
                           .newStreamingSource(
                              false,
                              var12,
                              getURLForSoundResource(var10),
                              var10.toString(),
                              var11,
                              var1.getXPosF(),
                              var1.getYPosF(),
                              var1.getZPosF(),
                              var1.getAttenuationType().getTypeInt(),
                              var5
                           );
                     } else {
                        this.sndSystem
                           .newSource(
                              false,
                              var12,
                              getURLForSoundResource(var10),
                              var10.toString(),
                              var11,
                              var1.getXPosF(),
                              var1.getYPosF(),
                              var1.getZPosF(),
                              var1.getAttenuationType().getTypeInt(),
                              var5
                           );
                     }

                     logger.debug(
                        LOG_MARKER, "Playing sound {} for event {} as channel {}", var3.getSoundPoolEntryLocation(), var2.getSoundEventLocation(), var12
                     );
                     this.sndSystem.setPitch(var12, (float)var8);
                     this.sndSystem.setVolume(var12, var7);
                     this.sndSystem.play(var12);
                     this.playingSoundsStopTime.put(var12, this.playTime + 20);
                     this.playingSounds.put(var12, var1);
                     this.playingSoundPoolEntries.put(var1, var3);
                     if (var6 != SoundCategory.MASTER) {
                        this.categorySounds.put(var6, var12);
                     }

                     if (var1 instanceof ITickableSound) {
                        this.tickableSounds.add((ITickableSound)var1);
                     }
                  }
               }
            }
         }
      }
   }

   public void playSound(String string, float f) {
      if (this.loaded) {
         ResourceLocation var3 = new ResourceLocation("client/sound/" + string + ".ogg");
         String var4 = UUID.randomUUID().toString();
         this.sndSystem
            .newStreamingSource(false, var4, getURLForSoundResource(var3), var3.toString(), false, 0.0F, 0.0F, 0.0F, 0, SoundSystemConfig.getDefaultRolloff());
         this.sndSystem.setPitch(var4, 1.0F);
         this.sndSystem.setVolume(var4, 1.0F * f);
         this.sndSystem.play(var4);
      }
   }

   private float getNormalizedPitch(ISound var1, SoundPoolEntry var2) {
      return (float)MathHelper.clamp_double((double)var1.getPitch() * var2.getPitch(), 2.0 * 0.25, (double)2);
   }

   private float getNormalizedVolume(ISound var1, SoundPoolEntry var2, SoundCategory var3) {
      return (float)MathHelper.clamp_double((double)var1.getVolume() * var2.getVolume() * (double)this.getSoundCategoryVolume(var3), 0.0, 1.0);
   }

   public void pauseAllSounds() {
      for (String var2 : (Iterable<String>)(Iterable)this.playingSounds.keySet()) {
         logger.debug(LOG_MARKER, "Pausing channel {}", var2);
         this.sndSystem.pause(var2);
      }
   }

   public void resumeAllSounds() {
      for (String var2 : (Iterable<String>)(Iterable)this.playingSounds.keySet()) {
         logger.debug(LOG_MARKER, "Resuming channel {}", var2);
         this.sndSystem.play(var2);
      }
   }

   public void method_430(byte[] var1, AudioFormat var2) {
      String var3 = UUID.randomUUID().toString();
      this.sndSystem
         .rawDataStream(
            var2,
            true,
            var3,
            (float)Minecraft.getMinecraft().thePlayer.posX,
            (float)Minecraft.getMinecraft().thePlayer.posY,
            (float)Minecraft.getMinecraft().thePlayer.posZ,
            1,
            SoundSystemConfig.getDefaultRolloff()
         );
      this.sndSystem.play(var3);
   }

   public void playDelayedSound(ISound var1, int var2) {
      this.delayedSounds.put(var1, this.playTime + var2);
   }

   private static URL getURLForSoundResource(final ResourceLocation var0) {
      String var1 = String.format("%s:%s:%s", "mcsounddomain", var0.getResourceDomain(), var0.getResourcePath());
      URLStreamHandler var2 = new URLStreamHandler() {
         @Override
         public URLConnection openConnection(URL p_openConnection_1_) {
            return new URLConnection(p_openConnection_1_) {
               @Override
               public void connect() {
               }

               @Override
               public InputStream getInputStream() throws IOException {
                  return Minecraft.getMinecraft().getResourceManager().getResource(var0).getInputStream();
               }
            };
         }
      };

      try {
         return new URL((URL)null, var1, var2);
      } catch (MalformedURLException var4) {
         throw new Error("TODO: Sanely handle url exception! :D");
      }
   }

   public void setListener(EntityPlayer var1, float var2) {
      if (this.loaded && var1 != null) {
         float var3 = var1.prevRotationPitch + (var1.rotationPitch - var1.prevRotationPitch) * var2;
         float var4 = var1.prevRotationYaw + (var1.rotationYaw - var1.prevRotationYaw) * var2;
         double var5 = var1.prevPosX + (var1.posX - var1.prevPosX) * (double)var2;
         double var7 = var1.prevPosY + (var1.posY - var1.prevPosY) * (double)var2;
         double var9 = var1.prevPosZ + (var1.posZ - var1.prevPosZ) * (double)var2;
         float var11 = MathHelper.cos((var4 + (float)90) * 0.1923077F * 0.09075712F);
         float var12 = MathHelper.sin((var4 + (float)90) * 0.53731346F * 0.032482516F);
         float var13 = MathHelper.cos(-var3 * 1.7F * 0.010266642F);
         float var14 = MathHelper.sin(-var3 * 0.005970863F * 2.9230769F);
         float var15 = MathHelper.cos((-var3 + (float)90) * 2.2F * 0.007933315F);
         float var16 = MathHelper.sin((-var3 + (float)90) * 0.0021331802F * 8.181818F);
         float var17 = var11 * var13;
         float var18 = var12 * var13;
         float var19 = var11 * var15;
         float var20 = var12 * var15;
         this.sndSystem.setListenerPosition((float)var5, (float)var7, (float)var9);
         this.sndSystem.setListenerOrientation(var17, var14, var18, var19, var16, var20);
      }
   }

   public class SoundSystemStarterThread extends SoundSystem {
      private SoundSystemStarterThread() {
      }

      @Override
      public boolean playing(String p_playing_1_) {
         Object var3 = SoundSystemConfig.THREAD_SYNC;
         synchronized (SoundSystemConfig.THREAD_SYNC) {
            if (this.soundLibrary == null) {
               return false;
            } else {
               boolean var10000;
               try {
                  Source var4 = this.soundLibrary.getSources().get(p_playing_1_);
                  var10000 = var4 == null ? false : var4.playing() || var4.paused() || var4.preLoad;
               } catch (Exception var6) {
                  var6.printStackTrace();
                  return false;
               }

               return var10000;
            }
         }
      }

      public SoundSystemStarterThread(Object par2) {
         this();
      }
   }
}
