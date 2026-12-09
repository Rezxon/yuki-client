package net.minecraft.client.renderer.texture;

import com.cheatbreaker.client.util.ImageTransparencyUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.item.Item;
import net.minecraft.src.Config;
import net.minecraft.src.ConnectedTextures;
import net.minecraft.src.CustomItems;
import net.minecraft.src.TextureUtils;
import net.minecraft.src.WrUpdates;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureMap extends AbstractTexture implements IIconRegister, ITickableTextureObject {
   private static final Logger logger = LogManager.getLogger();
   public static final ResourceLocation locationBlocksTexture = new ResourceLocation("textures/atlas/blocks.png");
   public static final ResourceLocation locationItemsTexture = new ResourceLocation("textures/atlas/items.png");
   private final List listAnimatedSprites = Lists.newArrayList();
   private final Map mapRegisteredSprites = Maps.newHashMap();
   private final Map mapUploadedSprites = Maps.newHashMap();
   public final int textureType;
   public final String basePath;
   private int mipmapLevels;
   private int anisotropicFiltering = 1;
   private final TextureAtlasSprite missingImage = new TextureAtlasSprite("missingno");
   public static TextureMap textureMapBlocks = null;
   public static TextureMap textureMapItems = null;
   private TextureAtlasSprite[] iconGrid = null;
   private int iconGridSize = -1;
   private int iconGridCountX = -1;
   private int mipmapLevels_2 = -1;
   private double iconGridSizeU = (double)-1;
   private double iconGridSizeV = (double)-1;
   private static final boolean ENABLE_SKIP = Boolean.parseBoolean(System.getProperty("fml.skipFirstTextureLoad", "true"));
   private boolean skipFirst_2 = false;

   public TextureMap(int par1, String par2Str) {
      this(par1, par2Str, false);
   }

   public TextureMap(int par1, String par2Str, boolean skipFirst) {
      this.textureType = par1;
      this.basePath = par2Str;
      if (this.textureType == 0) {
         textureMapBlocks = this;
      }

      if (this.textureType == 1) {
         textureMapItems = this;
      }

      this.registerIcons();
      this.skipFirst_2 = skipFirst && ENABLE_SKIP;
   }

   private void initMissingImage() {
      int[] var1;
      if ((float)this.anisotropicFiltering > 1.0F) {
         boolean var2 = true;
         boolean var3 = true;
         boolean var4 = true;
         this.missingImage.setIconWidth(32);
         this.missingImage.setIconHeight(32);
         var1 = new int[1024];
         System.arraycopy(TextureUtil.missingTextureData, 0, var1, 0, TextureUtil.missingTextureData.length);
         TextureUtil.prepareAnisotropicData(var1, 16, 16, 8);
      } else {
         var1 = TextureUtil.missingTextureData;
         this.missingImage.setIconWidth(16);
         this.missingImage.setIconHeight(16);
      }

      int[][] var5 = new int[this.mipmapLevels + 1][];
      var5[0] = var1;
      this.missingImage.setFramesTextureData(Lists.newArrayList(new int[][][]{var5}));
      this.missingImage.setIconHeight_2(0);
   }

   @Override
   public void loadTexture(IResourceManager par1ResourceManager) throws IOException {
      this.initMissingImage();
      this.deleteGlTexture();
      this.loadTextureAtlas(par1ResourceManager);
   }

   private boolean method_666(String var1) {
      if (var1.equalsIgnoreCase("grass_side_overlay")) {
         return false;
      } else if (var1.startsWith("leaves_") && !var1.endsWith("_opaque")) {
         return false;
      } else {
         for (Block var3 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
            if (var1.equals(var3.getTextureName())) {
               return var3.isOpaqueCube();
            }
         }

         for (Block var6 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
            if (!var6.isOpaqueCube() && var1.startsWith(var6.getTextureName() + "_")) {
               return false;
            }
         }

         for (Block var7 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
            if (var7.isOpaqueCube() && var1.startsWith(var7.getTextureName() + "_")) {
               return true;
            }
         }

         return false;
      }
   }

   public void loadTextureAtlas(IResourceManager par1ResourceManager) {
      Config.dbg("Loading texture map: " + this.basePath);
      WrUpdates.method_190();
      this.registerIcons();
      int var2 = Minecraft.getGLMaximumTextureSize();
      Stitcher var3 = new Stitcher(var2, var2, true, 0, this.mipmapLevels);
      this.mapUploadedSprites.clear();
      this.listAnimatedSprites.clear();
      int var4 = Integer.MAX_VALUE;
      Iterator var5 = this.mapRegisteredSprites.entrySet().iterator();

      while (var5.hasNext() && !this.skipFirst_2) {
         Entry var7 = (Entry)var5.next();
         ResourceLocation var8 = new ResourceLocation((String)var7.getKey());
         TextureAtlasSprite var6 = (TextureAtlasSprite)var7.getValue();
         ResourceLocation var9 = this.completeResourceLocation(var8, 0);
         if (var6.hasCustomLoader_2(par1ResourceManager, var8)) {
            if (!var6.load_2(par1ResourceManager, var8)) {
               var4 = Math.min(var4, Math.min(var6.getIconWidth(), var6.getIconHeight()));
               var3.addSprite(var6);
            }

            Config.dbg("Custom loader: " + var6);
         } else {
            try {
               IResource var10 = par1ResourceManager.getResource(var9);
               BufferedImage[] var11 = new BufferedImage[1 + this.mipmapLevels];
               var11[0] = ImageIO.read(var10.getInputStream());
               if (this.textureType == 0) {
                  boolean var12 = ImageTransparencyUtil.method_542(var11[0]);
                  var6.setUseAnisotropicFiltering(var12);
                  String var13 = (String)var7.getKey();
                  if (var12 && this.method_666(var13)) {
                     if ((
                           var13.equals("stone")
                              || var13.equals("cobblestone")
                              || var13.equals("dirt")
                              || var13.equals("grass_side")
                              || var13.equals("grass_top")
                        )
                        && ImageTransparencyUtil.method_543(var11[0], 200)) {
                        Minecraft var41 = Minecraft.getMinecraft();
                        var41.getResourcePackRepository().func_148527_a(Lists.newArrayList());
                        var41.gameSettings.resourcePacks.clear();
                        var41.gameSettings.saveOptions();
                        var41.refreshResources();
                        return;
                     }

                     ImageTransparencyUtil.method_541(var11[0]);
                  }
               }

               TextureMetadataSection var33 = (TextureMetadataSection)var10.getMetadata("texture");
               if (var33 != null) {
                  List var36 = var33.getListMipmaps();
                  if (!var36.isEmpty()) {
                     int var15 = var11[0].getWidth();
                     int var14 = var11[0].getHeight();
                     if (MathHelper.roundUpToPowerOfTwo(var15) != var15 || MathHelper.roundUpToPowerOfTwo(var14) != var14) {
                        throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                     }
                  }

                  for (int var40 : (Iterable<Integer>)(Iterable)var36) {
                     if (var40 > 0 && var40 < var11.length - 1 && var11[var40] == null) {
                        ResourceLocation var16 = this.completeResourceLocation(var8, var40);

                        try {
                           var11[var40] = ImageIO.read(par1ResourceManager.getResource(var16).getInputStream());
                        } catch (IOException var20) {
                           logger.error("Unable to load miplevel {} from: {}", var40, var16, var20);
                        }
                     }
                  }
               }

               AnimationMetadataSection var37 = (AnimationMetadataSection)var10.getMetadata("animation");
               var6.loadSprite(var11, var37, (float)this.anisotropicFiltering > 1.0F);
            } catch (RuntimeException var22) {
               logger.error("Unable to parse metadata from " + var9, var22);
               continue;
            } catch (IOException var23) {
               logger.error("Using missing texture, unable to load " + var9 + ", " + var23.getClass().getName());
               continue;
            }

            var4 = Math.min(var4, Math.min(var6.getIconWidth(), var6.getIconHeight()));
            var3.addSprite(var6);
         }
      }

      int var26 = MathHelper.calculateLogBaseTwo(var4);
      if (var26 < 0) {
         var26 = 0;
      }

      if (var26 < this.mipmapLevels) {
         logger.info("{}: dropping miplevel from {} to {}, because of minTexel: {}", this.basePath, this.mipmapLevels, var26, var4);
         this.mipmapLevels = var26;
      }

      Iterator var27 = this.mapRegisteredSprites.values().iterator();

      while (var27.hasNext() && !this.skipFirst_2) {
         final TextureAtlasSprite var28 = (TextureAtlasSprite)var27.next();

         try {
            var28.generateMipmaps(this.mipmapLevels);
         } catch (Throwable var19) {
            CrashReport var31 = CrashReport.makeCrashReport(var19, "Applying mipmap");
            CrashReportCategory var34 = var31.makeCategory("Sprite being mipmapped");
            var34.addCrashSectionCallable("Sprite name", new Callable() {
               public String call() {
                  return var28.getIconName();
               }
            });
            var34.addCrashSectionCallable("Sprite size", new Callable() {
               public String call() {
                  return var28.getIconWidth() + " x " + var28.getIconHeight();
               }
            });
            var34.addCrashSectionCallable("Sprite frames", new Callable() {
               public String call() {
                  return var28.getFrameCount() + " frames";
               }
            });
            var34.addCrashSection("Mipmap levels", this.mipmapLevels);
            throw new ReportedException(var31);
         }
      }

      this.missingImage.generateMipmaps(this.mipmapLevels);
      var3.addSprite(this.missingImage);
      this.skipFirst_2 = false;

      try {
         var3.doStitch();
      } catch (StitcherException var18) {
         throw var18;
      }

      Config.dbg("Texture size: " + this.basePath + ", " + var3.getCurrentWidth() + "x" + var3.getCurrentHeight());
      int var29 = var3.getCurrentWidth();
      int var30 = var3.getCurrentHeight();
      BufferedImage var32 = null;
      if (System.getProperty("saveTextureMap", "false").equalsIgnoreCase("true")) {
         var32 = this.makeDebugImage(var29, var30);
      }

      logger.info("Created: {}x{} {}-atlas", var3.getCurrentWidth(), var3.getCurrentHeight(), this.basePath);
      TextureUtil.allocateTextureImpl(
         this.getGlTextureId(), this.mipmapLevels, var3.getCurrentWidth(), var3.getCurrentHeight(), (float)this.anisotropicFiltering
      );
      HashMap var35 = Maps.newHashMap(this.mapRegisteredSprites);

      for (TextureAtlasSprite var24 : (Iterable<TextureAtlasSprite>)(Iterable)var3.getStichSlots()) {
         String var42 = var24.getIconName();
         var35.remove(var42);
         this.mapUploadedSprites.put(var42, var24);

         try {
            TextureUtil.uploadTextureMipmap(
               var24.getFrameTextureData(0), var24.getIconWidth(), var24.getIconHeight(), var24.getOriginX(), var24.getOriginY(), false, false
            );
            if (var32 != null) {
               this.addDebugSprite(var24, var32);
            }
         } catch (Throwable var21) {
            CrashReport var44 = CrashReport.makeCrashReport(var21, "Stitching texture atlas");
            CrashReportCategory var17 = var44.makeCategory("Texture being stitched together");
            var17.addCrashSection("Atlas path", this.basePath);
            var17.addCrashSection("Sprite", var24);
            throw new ReportedException(var44);
         }

         if (var24.hasAnimationMetadata()) {
            this.listAnimatedSprites.add(var24);
         } else {
            var24.clearFramesTextureData();
         }
      }

      for (TextureAtlasSprite var25 : (Iterable<TextureAtlasSprite>)(Iterable)var35.values()) {
         var25.copyFrom(this.missingImage);
      }

      if (var32 != null) {
         this.writeDebugImage(var32, "debug_" + this.basePath.replace('/', '_') + ".png");
      }
   }

   private ResourceLocation completeResourceLocation(ResourceLocation var1, int var2) {
      return this.isAbsoluteLocation(var1)
         ? (
            var2 == 0
               ? new ResourceLocation(var1.getResourceDomain(), var1.getResourcePath() + ".png")
               : new ResourceLocation(var1.getResourceDomain(), var1.getResourcePath() + "mipmap" + var2 + ".png")
         )
         : (
            var2 == 0
               ? new ResourceLocation(var1.getResourceDomain(), String.format("%s/%s%s", this.basePath, var1.getResourcePath(), ".png"))
               : new ResourceLocation(var1.getResourceDomain(), String.format("%s/mipmaps/%s.%d%s", this.basePath, var1.getResourcePath(), var2, ".png"))
         );
   }

   private void registerIcons() {
      this.mapRegisteredSprites.clear();
      if (this.textureType == 0) {
         for (Block var2 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
            if (var2.getMaterial() != Material.air) {
               var2.registerIcons(this);
            }
         }

         Minecraft.getMinecraft().renderGlobal.registerDestroyBlockIcons(this);
         RenderManager.instance.updateIcons(this);
         ConnectedTextures.updateIcons(this);
      }

      if (this.textureType == 1) {
         CustomItems.updateIcons(this);
      }

      for (Item var4 : (Iterable<Item>)(Iterable)Item.itemRegistry) {
         if (var4 != null && var4.getSpriteNumber() == this.textureType) {
            var4.registerIcons(this);
         }
      }
   }

   public TextureAtlasSprite getAtlasSprite(String par1Str) {
      TextureAtlasSprite var2 = (TextureAtlasSprite)this.mapUploadedSprites.get(par1Str);
      if (var2 == null) {
         var2 = this.missingImage;
      }

      return var2;
   }

   public void updateAnimations() {
      TextureUtil.bindTexture(this.getGlTextureId());

      for (TextureAtlasSprite var2 : (Iterable<TextureAtlasSprite>)(Iterable)this.listAnimatedSprites) {
         if (this.textureType == 0 ? this.isTerrainAnimationActive(var2) : this.textureType != 1 || this.isItemAnimationActive(var2)) {
            var2.updateAnimation();
         }
      }
   }

   private boolean isItemAnimationActive(TextureAtlasSprite ts) {
      return ts != TextureUtils.iconClock && ts != TextureUtils.iconCompass ? Config.method_374() : true;
   }

   @Override
   public IIcon registerIcon(String par1Str) {
      if (par1Str == null) {
         throw new IllegalArgumentException("Name cannot be null!");
      } else if (par1Str.indexOf(92) != -1 && !this.isAbsoluteLocationPath(par1Str)) {
         throw new IllegalArgumentException("Name cannot contain slashes!");
      } else {
         Object var2 = (TextureAtlasSprite)this.mapRegisteredSprites.get(par1Str);
         if (var2 == null) {
            if (this.textureType == 1) {
               if ("clock".equals(par1Str)) {
                  var2 = new TextureClock(par1Str);
               } else if ("compass".equals(par1Str)) {
                  var2 = new TextureCompass(par1Str);
               } else {
                  var2 = new TextureAtlasSprite(par1Str);
               }
            } else {
               var2 = new TextureAtlasSprite(par1Str);
            }

            this.mapRegisteredSprites.put(par1Str, var2);
            if (var2 instanceof TextureAtlasSprite) {
               TextureAtlasSprite var3 = (TextureAtlasSprite)var2;
               var3.setIconHeight_2(this.mapRegisteredSprites.size());
            }
         }

         return (IIcon)var2;
      }
   }

   public int getTextureType() {
      return this.textureType;
   }

   @Override
   public void tick() {
      this.updateAnimations();
   }

   public void setMipmapLevels(int var1) {
      this.mipmapLevels = var1;
   }

   public void setAnisotropicFiltering(int var1) {
      this.anisotropicFiltering = var1;
   }

   public TextureAtlasSprite method_668(String var1) {
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(var1);
   }

   public boolean setTextureEntry_2(String name, TextureAtlasSprite entry) {
      if (!this.mapRegisteredSprites.containsKey(name)) {
         this.mapRegisteredSprites.put(name, entry);
         entry.setIconHeight_2(this.mapRegisteredSprites.size());
         return true;
      } else {
         return false;
      }
   }

   private boolean isAbsoluteLocation(ResourceLocation loc) {
      String var2 = loc.getResourcePath();
      return this.isAbsoluteLocationPath(var2);
   }

   private boolean isAbsoluteLocationPath(String resPath) {
      String var2 = resPath.toLowerCase();
      return var2.startsWith("mcpatcher/") || var2.startsWith("optifine/");
   }

   public TextureAtlasSprite method_667(String var1) {
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(var1);
   }

   private int getStandardTileSize(Collection icons) {
      int[] var2 = new int[16];

      for (TextureAtlasSprite var6 : (Iterable<TextureAtlasSprite>)(Iterable)icons) {
         if (var6 != null) {
            int var4 = TextureUtils.method_600(var6.getWidth());
            int var5 = TextureUtils.method_600(var6.getHeight());
            int var7 = Math.max(var4, var5);
            if (var7 < var2.length) {
               var2[var7]++;
            }
         }
      }

      int var10 = 4;
      int var11 = 0;

      for (int var8 = 0; var8 < var2.length; var8++) {
         int var9 = var2[var8];
         if (var9 > var11) {
            var10 = var8;
            var11 = var9;
         }
      }

      if (var10 < 4) {
         var10 = 4;
      }

      return TextureUtils.method_599(var10);
   }

   private void updateIconGrid(int sheetWidth, int sheetHeight) {
      this.iconGridCountX = -1;
      this.mipmapLevels_2 = -1;
      this.iconGrid = null;
      if (this.iconGridSize > 0) {
         this.iconGridCountX = sheetWidth / this.iconGridSize;
         this.mipmapLevels_2 = sheetHeight / this.iconGridSize;
         this.iconGrid = new TextureAtlasSprite[this.iconGridCountX * this.mipmapLevels_2];
         this.iconGridSizeU = 1.0 / (double)this.iconGridCountX;
         this.iconGridSizeV = 1.0 / (double)this.mipmapLevels_2;

         for (TextureAtlasSprite var4 : (Iterable<TextureAtlasSprite>)(Iterable)this.mapUploadedSprites.values()) {
            double var5 = 0.6818182F * 0.7333333275053237 / (double)sheetWidth;
            double var7 = 2.1176472F * 0.23611109860149496 / (double)sheetHeight;
            double var9 = (double)Math.min(var4.method_313(), var4.method_311()) + var5;
            double var11 = (double)Math.min(var4.method_310(), var4.method_312()) + var7;
            double var13 = (double)Math.max(var4.method_313(), var4.method_311()) - var5;
            double var15 = (double)Math.max(var4.method_310(), var4.method_312()) - var7;
            int var17 = (int)(var9 / this.iconGridSizeU);
            int var18 = (int)(var11 / this.iconGridSizeV);
            int var19 = (int)(var13 / this.iconGridSizeU);
            int var20 = (int)(var15 / this.iconGridSizeV);

            for (int var21 = var17; var21 <= var19; var21++) {
               if (var21 >= 0 && var21 < this.iconGridCountX) {
                  for (int var22 = var18; var22 <= var20; var22++) {
                     if (var22 >= 0 && var22 < this.iconGridCountX) {
                        int var23 = var22 * this.iconGridCountX + var21;
                        this.iconGrid[var23] = var4;
                     } else {
                        Config.warn("Invalid grid V: " + var22 + ", icon: " + var4.getIconName());
                     }
                  }
               } else {
                  Config.warn("Invalid grid U: " + var21 + ", icon: " + var4.getIconName());
               }
            }
         }
      }
   }

   public TextureAtlasSprite getIconByUV(double u, double v) {
      if (this.iconGrid == null) {
         return null;
      } else {
         int var5 = (int)(u / this.iconGridSizeU);
         int var6 = (int)(v / this.iconGridSizeV);
         int var7 = var6 * this.iconGridCountX + var5;
         return var7 >= 0 && var7 <= this.iconGrid.length ? this.iconGrid[var7] : null;
      }
   }

   public TextureAtlasSprite getMissingSprite() {
      return this.missingImage;
   }

   public int getMaxTextureIndex() {
      return this.mapRegisteredSprites.size();
   }

   private boolean isTerrainAnimationActive(TextureAtlasSprite ts) {
      return ts == TextureUtils.iconWaterStill || ts == TextureUtils.iconWaterFlow
         ? Config.method_393()
         : (
            ts != TextureUtils.iconLavaStill && ts != TextureUtils.iconLavaFlow
               ? (
                  ts != TextureUtils.iconFireLayer0 && ts != TextureUtils.iconFireLayer1
                     ? (ts == TextureUtils.iconPortal ? Config.method_372() : Config.method_418())
                     : Config.method_402()
               )
               : Config.method_415()
         );
   }

   public void loadTextureSafe(IResourceManager rm) {
      try {
         this.loadTexture(rm);
      } catch (IOException var3) {
         Config.warn("Error loading texture map: " + this.basePath);
         var3.printStackTrace();
      }
   }

   private BufferedImage makeDebugImage(int sheetWidth, int sheetHeight) {
      BufferedImage var3 = new BufferedImage(sheetWidth, sheetHeight, 2);
      Graphics2D var4 = var3.createGraphics();
      var4.setPaint(new Color(255, 255, 0));
      var4.fillRect(0, 0, var3.getWidth(), var3.getHeight());
      return var3;
   }

   private void addDebugSprite(TextureAtlasSprite ts, BufferedImage image) {
      if (ts.getFrameCount() < 1) {
         Config.warn("Debug sprite has no data: " + ts.getIconName());
      } else {
         int[] var3 = ts.getFrameTextureData(0)[0];
         image.setRGB(ts.getOriginX(), ts.getOriginY(), ts.getIconWidth(), ts.getIconHeight(), var3, 0, ts.getIconWidth());
      }
   }

   private void writeDebugImage(BufferedImage image, String pngPath) {
      try {
         ImageIO.write(image, "png", new File(Config.getMinecraft().mcDataDir, pngPath));
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }
}
