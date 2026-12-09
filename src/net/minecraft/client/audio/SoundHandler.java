package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.gui.IUpdatePlayerListBox;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SoundHandler implements IUpdatePlayerListBox, IResourceManagerReloadListener {
   private static final Logger logger = LogManager.getLogger();
   private static final Gson field_147699_c = new GsonBuilder().registerTypeAdapter(SoundList.class, new SoundListSerializer()).create();
   private static final ParameterizedType field_147696_d = new ParameterizedType() {
      @Override
      public Type[] getActualTypeArguments() {
         return new Type[]{String.class, SoundList.class};
      }

      @Override
      public Type getRawType() {
         return Map.class;
      }

      @Override
      public Type getOwnerType() {
         return null;
      }
   };
   public static final SoundPoolEntry missing_sound = new SoundPoolEntry(new ResourceLocation("meta:missing_sound"), 0.0, 0.0, false);
   private final SoundRegistry sndRegistry = new SoundRegistry();
   public final SoundManager sndManager;
   private final IResourceManager mcResourceManager;

   public SoundHandler(IResourceManager par1, GameSettings par2) {
      this.mcResourceManager = par1;
      this.sndManager = new SoundManager(this, par2);
   }

   @Override
   public void onResourceManagerReload(IResourceManager par1) {
      this.sndManager.reloadSoundSystem();
      this.sndRegistry.clearMap();

      for (String var3 : (Iterable<String>)(Iterable)par1.getResourceDomains()) {
         try {
            for (IResource var6 : (Iterable<IResource>)(Iterable)par1.getAllResources(new ResourceLocation(var3, "sounds.json"))) {
               try {
                  Map var7 = field_147699_c.fromJson(new InputStreamReader(var6.getInputStream()), field_147696_d);

                  for (Entry var9 : (Iterable<Entry>)(Iterable)var7.entrySet()) {
                     this.loadSoundResource(new ResourceLocation(var3, (String)var9.getKey()), (SoundList)var9.getValue());
                  }
               } catch (RuntimeException var10) {
                  logger.warn("Invalid sounds.json", var10);
               }
            }
         } catch (IOException var11) {
         }
      }
   }

   private void loadSoundResource(ResourceLocation var1, SoundList var2) {
      SoundEventAccessorComposite var3;
      if (this.sndRegistry.containsKey(var1) && !var2.canReplaceExisting()) {
         var3 = (SoundEventAccessorComposite)this.sndRegistry.getObject(var1);
      } else {
         logger.debug("Registered/replaced new sound event location {}", var1);
         var3 = new SoundEventAccessorComposite(var1, 1.0, 1.0, var2.getSoundCategory());
         this.sndRegistry.registerSound(var3);
      }

      for (final SoundList.SoundEntry var5 : (Iterable<SoundList.SoundEntry>)(Iterable)var2.getSoundList()) {
         String var6 = var5.getSoundEntryName();
         ResourceLocation var7 = new ResourceLocation(var6);
         final String var8 = var6.contains(":") ? var7.getResourceDomain() : var1.getResourceDomain();
         Object var9;
         switch (SoundHandler.SwitchType.$SwitchMap$net$minecraft$client$audio$SoundList$SoundEntry$Type[var5.getSoundEntryType().ordinal()]) {
            case 1:
               ResourceLocation var10 = new ResourceLocation(var8, "sounds/" + var7.getResourcePath() + ".ogg");

               try {
                  this.mcResourceManager.getResource(var10);
               } catch (FileNotFoundException var12) {
                  logger.warn("File {} does not exist, cannot add it to event {}", var10, var1);
                  continue;
               } catch (IOException var13) {
                  logger.warn("Could not load sound file " + var10 + ", cannot add it to event " + var1, var13);
                  continue;
               }

               var9 = new SoundEventAccessor(
                  new SoundPoolEntry(var10, (double)var5.getSoundEntryPitch(), (double)var5.getSoundEntryVolume(), var5.isStreaming()),
                  var5.getSoundEntryWeight()
               );
               break;
            case 2:
               var9 = new ISoundEventAccessor() {
                  public final ResourceLocation field_148726_a = new ResourceLocation(var8, var5.getSoundEntryName());

                  @Override
                  public int func_148721_a() {
                     SoundEventAccessorComposite var1 = (SoundEventAccessorComposite)SoundHandler.this.sndRegistry.getObject(this.field_148726_a);
                     return var1 == null ? 0 : var1.func_148721_a();
                  }

                  public SoundPoolEntry func_148720_g() {
                     SoundEventAccessorComposite var1 = (SoundEventAccessorComposite)SoundHandler.this.sndRegistry.getObject(this.field_148726_a);
                     return var1 == null ? SoundHandler.missing_sound : var1.func_148720_g();
                  }
               };
               break;
            default:
               throw new IllegalStateException("IN YOU FACE");
         }

         var3.addSoundToEventPool((ISoundEventAccessor)var9);
      }
   }

   public SoundEventAccessorComposite getSound(ResourceLocation var1) {
      return (SoundEventAccessorComposite)this.sndRegistry.getObject(var1);
   }

   public void playSound(ISound par1) {
      this.sndManager.playSound(par1);
   }

   public void playDelayedSound(ISound par1, int par2) {
      this.sndManager.playDelayedSound(par1, par2);
   }

   public void setListener(EntityPlayer var1, float var2) {
      this.sndManager.setListener(var1, var2);
   }

   public void pauseSounds() {
      this.sndManager.pauseAllSounds();
   }

   public void stopSounds() {
      this.sndManager.stopAllSounds();
   }

   public void unloadSounds() {
      this.sndManager.unloadSoundSystem();
   }

   @Override
   public void update() {
      this.sndManager.updateAllSounds();
   }

   public void resumeSounds() {
      this.sndManager.resumeAllSounds();
   }

   public void setSoundLevel(SoundCategory par1, float par2) {
      if (par1 == SoundCategory.MASTER && par2 <= 0.0F) {
         this.stopSounds();
      }

      this.sndManager.setSoundCategoryVolume(par1, par2);
   }

   public void stopSound(ISound var1) {
      this.sndManager.stopSound(var1);
   }

   public SoundEventAccessorComposite getRandomSoundFromCategories(SoundCategory... var1) {
      ArrayList var2 = Lists.newArrayList();

      for (ResourceLocation var4 : (Iterable<ResourceLocation>)(Iterable)this.sndRegistry.getKeys()) {
         SoundEventAccessorComposite var5 = (SoundEventAccessorComposite)this.sndRegistry.getObject(var4);
         if (ArrayUtils.contains(var1, var5.getSoundCategory())) {
            var2.add(var5);
         }
      }

      return var2.isEmpty() ? null : (SoundEventAccessorComposite)var2.get(new Random().nextInt(var2.size()));
   }

   public boolean isSoundPlaying(ISound var1) {
      return this.sndManager.isSoundPlaying(var1);
   }

   public static final class SwitchType {
      public static final int[] $SwitchMap$net$minecraft$client$audio$SoundList$SoundEntry$Type = new int[SoundList.SoundEntry.Type.values().length];

      static {
         try {
            $SwitchMap$net$minecraft$client$audio$SoundList$SoundEntry$Type[SoundList.SoundEntry.Type.FILE.ordinal()] = 1;
         } catch (NoSuchFieldError var2) {
         }

         try {
            $SwitchMap$net$minecraft$client$audio$SoundList$SoundEntry$Type[SoundList.SoundEntry.Type.SOUND_EVENT.ordinal()] = 2;
         } catch (NoSuchFieldError var1) {
         }
      }
   }
}
