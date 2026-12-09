package net.minecraft.client.resources;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mcpacks.async.AsyncPackIndexer;
import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenWorking;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.ResourceLocation;

public class ResourcePackRepository {
   public static final FileFilter resourcePackFilter = new FileFilter() {
      @Override
      public boolean accept(File p_accept_1_) {
         boolean var2 = p_accept_1_.isFile() && p_accept_1_.getName().endsWith(".zip");
         boolean var3 = p_accept_1_.isDirectory() && new File(p_accept_1_, "pack.mcmeta").isFile();
         return var2 || var3;
      }
   };
   private final File dirResourcepacks;
   public final IResourcePack rprDefaultResourcePack;
   private final File field_148534_e;
   public final IMetadataSerializer rprMetadataSerializer;
   private IResourcePack field_148532_f;
   private boolean field_148533_g;
   private List repositoryEntriesAll = new java.util.concurrent.CopyOnWriteArrayList();
   private List repositoryEntries = new java.util.concurrent.CopyOnWriteArrayList();

   public ResourcePackRepository(File par1, File par2, IResourcePack par3, IMetadataSerializer par4, GameSettings par5) {
      this.dirResourcepacks = par1;
      this.field_148534_e = par2;
      this.rprDefaultResourcePack = par3;
      this.rprMetadataSerializer = par4;
      this.fixDirResourcepacks();
      this.updateRepositoryEntriesAll();

      for (String var7 : (Iterable<String>)(Iterable)par5.resourcePacks) {
         for (ResourcePackRepository.Entry var9 : (Iterable<ResourcePackRepository.Entry>)(Iterable)this.repositoryEntriesAll) {
            if (var9.getResourcePackName().equals(var7)) {
               this.repositoryEntries.add(var9);
               break;
            }
         }
      }
   }

   private void fixDirResourcepacks() {
      if (!this.dirResourcepacks.isDirectory()) {
         this.dirResourcepacks.delete();
         this.dirResourcepacks.mkdirs();
      }
   }

   private List getResourcePackFiles() {
      return AsyncPackIndexer.scanAndIndex(this.dirResourcepacks);
   }

   public synchronized void updateRepositoryEntriesAll() {
      ArrayList var1 = Lists.newArrayList();

      for (File var3 : (Iterable<File>)(Iterable)this.getResourcePackFiles()) {
         ResourcePackRepository.Entry var4 = new ResourcePackRepository.Entry(this, var3, null);
         if (!this.repositoryEntriesAll.contains(var4)) {
            try {
               var4.updateResourcePack();
               var1.add(var4);
            } catch (Exception var6) {
               var1.remove(var4);
            }
         } else {
            int var5 = this.repositoryEntriesAll.indexOf(var4);
            if (var5 > -1 && var5 < this.repositoryEntriesAll.size()) {
               var1.add(this.repositoryEntriesAll.get(var5));
            }
         }
      }

      this.repositoryEntriesAll.removeAll(var1);

      for (ResourcePackRepository.Entry var8 : (Iterable<ResourcePackRepository.Entry>)(Iterable)this.repositoryEntriesAll) {
         var8.closeResourcePack();
      }

      this.repositoryEntriesAll = new java.util.concurrent.CopyOnWriteArrayList(var1);
   }

   public List getRepositoryEntriesAll() {
      return ImmutableList.copyOf(this.repositoryEntriesAll);
   }

   public List getRepositoryEntries() {
      return ImmutableList.copyOf(this.repositoryEntries);
   }

   public synchronized void func_148527_a(List par1) {
      this.repositoryEntries.clear();
      this.repositoryEntries.addAll(par1);
   }

   public File getDirResourcepacks() {
      return this.dirResourcepacks;
   }

   public void obtainResourcePack(String var1) {
      String var2 = var1.substring(var1.lastIndexOf("/") + 1);
      if (var2.contains("?")) {
         var2 = var2.substring(0, var2.indexOf("?"));
      }

      if (var2.endsWith(".zip")) {
         File var3 = new File(this.field_148534_e, var2.replaceAll("\\W", ""));
         this.func_148529_f();
         this.func_148528_a(var1, var3);
      }
   }

   private void func_148528_a(String par1, File par2) {
      HashMap var3 = Maps.newHashMap();
      GuiScreenWorking var4 = new GuiScreenWorking();
      var3.put("X-Minecraft-Username", Minecraft.getMinecraft().getSession().getUsername());
      var3.put("X-Minecraft-UUID", Minecraft.getMinecraft().getSession().getPlayerID());
      var3.put("X-Minecraft-Version", "1.7.10");
      this.field_148533_g = true;
      Minecraft.getMinecraft().displayGuiScreen(var4);
      HttpUtil.downloadResourcePack(par2, par1, new HttpUtil.DownloadListener() {
         @Override
         public void onDownloadComplete(File var1) {
            if (ResourcePackRepository.this.field_148533_g) {
               ResourcePackRepository.this.field_148533_g = false;
               ResourcePackRepository.this.field_148532_f = new FileResourcePack(var1);
               Minecraft.getMinecraft().scheduleResourcesRefresh();
            }
         }
      }, var3, 52428800, var4, Minecraft.getMinecraft().getProxy());
   }

   public IResourcePack getResourcePackInstance() {
      return this.field_148532_f;
   }

   public void func_148529_f() {
      this.field_148532_f = null;
      this.field_148533_g = false;
   }

   public static class Entry {
      public final ResourcePackRepository field_110525_a;
      private final File resourcePackFile;
      private IResourcePack reResourcePack;
      private PackMetadataSection rePackMetadataSection;
      private BufferedImage texturePackIcon;
      private ResourceLocation locationTexturePackIcon;
      private static final AtomicInteger THREAD_ID = new AtomicInteger();
      private static final ExecutorService POOL = Executors.newFixedThreadPool(
         Math.max(2, Math.min(8, Runtime.getRuntime().availableProcessors())), new ThreadFactory() {
            @Override
            public Thread newThread(Runnable var1) {
               Thread var2 = new Thread(var1, "FastPacks-Loader-" + ResourcePackRepository.Entry.THREAD_ID.incrementAndGet());
               var2.setDaemon(true);
               return var2;
            }
         }
      );
      private static final ConcurrentHashMap<String, Future<ResourcePackRepository.Entry.Loaded>> PENDING = new ConcurrentHashMap<>();
      private static final Set<String> SEEN = Collections.newSetFromMap(new ConcurrentHashMap<>());

      private Entry(ResourcePackRepository outer, File par2) {
         this.field_110525_a = outer;
         this.resourcePackFile = par2;
      }

      public Entry(ResourcePackRepository outer, File par2, Object par3) {
         this(outer, par2);

         try {
            prefetch(this.field_110525_a, par2);
         } catch (Throwable var5) {
         }
      }

      private static String key(File var0) {
         return String.format("%s:%s:%d", var0.getName(), var0.isDirectory() ? "folder" : "zip", var0.lastModified());
      }

      private static ResourcePackRepository.Entry.Loaded load(ResourcePackRepository var0, File var1) throws Exception {
         Object var2 = var1.isDirectory() ? new FolderResourcePack(var1) : new FileResourcePack(var1);
         PackMetadataSection var3 = (PackMetadataSection)((IResourcePack)var2).getPackMetadata(var0.rprMetadataSerializer, "pack");
         BufferedImage var4 = null;

         try {
            var4 = ((IResourcePack)var2).getPackImage();
         } catch (Exception var7) {
         }

         if (var4 == null) {
            var4 = var0.rprDefaultResourcePack.getPackImage();
         }

         if (var2 instanceof Closeable) {
            try {
               ((Closeable)var2).close();
            } catch (IOException var6) {
            }
         }

         return new ResourcePackRepository.Entry.Loaded((IResourcePack)var2, var3, var4);
      }

      private static void prefetch(final ResourcePackRepository var0, File var1) {
         String var2 = key(var1);
         if (!SEEN.contains(var2) && !PENDING.containsKey(var2)) {
            File var3 = var1.getParentFile();
            if (var3 != null) {
               File[] var4 = var3.listFiles(ResourcePackRepository.resourcePackFilter);
               if (var4 != null) {
                  for (final File var8 : var4) {
                     String var9 = key(var8);
                     if (!SEEN.contains(var9) && !PENDING.containsKey(var9)) {
                        FutureTask var10 = new FutureTask<>(new Callable<ResourcePackRepository.Entry.Loaded>() {
                           public ResourcePackRepository.Entry.Loaded call() throws Exception {
                              return ResourcePackRepository.Entry.load(var0, var8);
                           }
                        });
                        if (PENDING.putIfAbsent(var9, var10) == null) {
                           POOL.execute(var10);
                        }
                     }
                  }
               }
            }
         }
      }

      public void updateResourcePack() throws IOException {
         String var1 = key(this.resourcePackFile);
         Future var2 = PENDING.remove(var1);

         ResourcePackRepository.Entry.Loaded var3;
         try {
            var3 = var2 != null ? (ResourcePackRepository.Entry.Loaded)var2.get() : load(this.field_110525_a, this.resourcePackFile);
         } catch (ExecutionException var6) {
            Throwable var5 = var6.getCause();
            throw var5 instanceof RuntimeException ? (RuntimeException)var5 : new RuntimeException(var5);
         } catch (InterruptedException var7) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(var7);
         } catch (RuntimeException var8) {
            throw var8;
         } catch (Exception var9) {
            throw new RuntimeException(var9);
         }

         this.reResourcePack = var3.pack;
         this.rePackMetadataSection = var3.meta;
         this.texturePackIcon = var3.image;
         SEEN.add(var1);
      }

      public void bindTexturePackIcon(TextureManager par1) {
         if (this.locationTexturePackIcon == null) {
            this.locationTexturePackIcon = par1.getDynamicTextureLocation("texturepackicon", new DynamicTexture(this.texturePackIcon));
         }

         par1.bindTexture(this.locationTexturePackIcon);
      }

      public void closeResourcePack() {
         if (this.reResourcePack instanceof Closeable) {
            try {
               ((Closeable)this.reResourcePack).close();
            } catch (IOException var2) {
            }
         }
      }

      public IResourcePack getResourcePack() {
         return this.reResourcePack;
      }

      public String getResourcePackName() {
         return this.reResourcePack.getPackName();
      }

      public String getTexturePackDescription() {
         return this.rePackMetadataSection == null
            ? EnumChatFormatting.RED + "Invalid pack.mcmeta (or missing 'pack' section)"
            : this.rePackMetadataSection.func_152805_a().getFormattedText();
      }

      @Override
      public boolean equals(Object p_equals_1_) {
         return this == p_equals_1_ || p_equals_1_ instanceof ResourcePackRepository.Entry && this.toString().equals(p_equals_1_.toString());
      }

      @Override
      public int hashCode() {
         return this.toString().hashCode();
      }

      @Override
      public String toString() {
         return key(this.resourcePackFile);
      }

      private static final class Loaded {
         public final IResourcePack pack;
         public final PackMetadataSection meta;
         public final BufferedImage image;

         public Loaded(IResourcePack var1, PackMetadataSection var2, BufferedImage var3) {
            this.pack = var1;
            this.meta = var2;
            this.image = var3;
         }
      }
   }
}
